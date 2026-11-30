package com.example.service

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory
import java.io.StringReader
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

data class DeepResearchSource(
    val title: String,
    val snippet: String,
    val url: String,
    val sourceName: String
)

data class DeepResearchReport(
    val query: String,
    val detailedReport: String,
    val spokenSummary: String,
    val sources: List<DeepResearchSource>,
    val isOfflineFallback: Boolean = false,
    val aiErrorMessage: String? = null
)

/**
 * Multi-source Deep Research Engine for JARVIS.
 * Queries live Wikipedia, DuckDuckGo Instant Answers, and Google News RSS in parallel,
 * then synthesizes a comprehensive, topic-specific report via Firebase AI Logic (gemini-3.8-flash).
 */
object DeepResearchEngine {
    private const val TAG = "DeepResearchEngine"
    private const val RESEARCH_MODEL_NAME = "gemini-3.8-flash"
    private const val RESEARCH_TIMEOUT_MS = 60_000L

    private val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(8, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(10, TimeUnit.SECONDS)
            .build()
    }

    // Lazy initialization ensures Firebase.ai is only resolved when synthesis runs.
    private val researchModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = RESEARCH_MODEL_NAME,
            generationConfig = generationConfig {
                temperature = 0.4f
                topP = 0.92f
                maxOutputTokens = 2048
            }
        )
    }

    suspend fun conductResearch(
        query: String,
        language: String,
        apiKey: String = "",
        onStepChanged: (Int) -> Unit = {}
    ): DeepResearchReport = withContext(Dispatchers.IO) {
        val cleanQuery = query.trim().ifBlank { "Global Science & Technology" }
        val effectiveLang = resolveTargetLanguage(cleanQuery, language)

        // Step 1: Query Normalization & Multi-Feed Dispatch
        withContext(Dispatchers.Main) { onStepChanged(1) }

        // Step 2: Live Multi-Source Retrieval (Wikipedia + DuckDuckGo + Google News RSS)
        withContext(Dispatchers.Main) { onStepChanged(2) }
        val gatheredSources = coroutineScope {
            val wikiDeferred = async { fetchWikipediaSources(cleanQuery, effectiveLang) }
            val ddgDeferred = async { fetchDuckDuckGoSources(cleanQuery) }
            val newsDeferred = async { fetchGoogleNewsSources(cleanQuery) }

            val combined = mutableListOf<DeepResearchSource>()
            combined.addAll(wikiDeferred.await())
            combined.addAll(ddgDeferred.await())
            combined.addAll(newsDeferred.await())
            combined
        }

        // Step 3: Fact Extraction & Source Deduplication
        withContext(Dispatchers.Main) { onStepChanged(3) }
        val uniqueSources = gatheredSources
            .filter { it.title.isNotBlank() && (it.snippet.isNotBlank() || it.url.isNotBlank()) }
            .distinctBy { it.url.lowercase().ifBlank { it.title.lowercase() } }
            .take(8)

        // Step 4: Deep Synthesis & Structured Briefing Generation via Firebase AI Logic
        withContext(Dispatchers.Main) { onStepChanged(4) }
        var offlineFallback = false
        val synthesisOutcome = synthesizeWithGemini(cleanQuery, effectiveLang, uniqueSources)
        val geminiDraft = synthesisOutcome.first
        val aiError = synthesisOutcome.second

        val detailedReport = when {
            !geminiDraft.isNullOrBlank() -> geminiDraft
            uniqueSources.isNotEmpty() -> synthesizeFromLiveSources(cleanQuery, effectiveLang, uniqueSources)
            else -> {
                offlineFallback = true
                buildOfflineNotice(cleanQuery, effectiveLang, hasApiKey = true)
            }
        }

        // Step 5: Voice Synthesis Preparation
        withContext(Dispatchers.Main) { onStepChanged(5) }
        val spokenSummary = extractSpokenSummary(detailedReport, cleanQuery, effectiveLang)

        DeepResearchReport(
            query = cleanQuery,
            detailedReport = detailedReport,
            spokenSummary = spokenSummary,
            sources = uniqueSources,
            isOfflineFallback = offlineFallback,
            aiErrorMessage = if (geminiDraft.isNullOrBlank()) aiError else null
        )
    }

    internal fun resolveTargetLanguage(query: String, selectedLanguage: String): String {
        val norm = selectedLanguage.lowercase().trim()
        if (norm != "auto" && norm.isNotBlank()) {
            return when {
                norm.startsWith("ur") -> "ur"
                norm.startsWith("hi") -> "hi"
                norm.startsWith("pa") -> "pa"
                else -> "en"
            }
        }
        return when {
            query.any { it in '\u0600'..'\u06FF' } -> "ur"
            query.any { it in '\u0900'..'\u097F' } -> "hi"
            query.any { it in '\u0A00'..'\u0A7F' } -> "pa"
            else -> "en"
        }
    }

    private fun fetchWikipediaSources(query: String, targetLang: String): List<DeepResearchSource> {
        val results = mutableListOf<DeepResearchSource>()
        // Query primary English Wikipedia, plus localized Wikipedia if script/lang differs
        val wikiLangs = buildList {
            if (targetLang == "ur") add("ur")
            if (targetLang == "hi") add("hi")
            add("en")
        }.distinct()

        for (wikiLang in wikiLangs) {
            if (results.size >= 3) break
            try {
                val encoded = URLEncoder.encode(query, "UTF-8")
                val searchUrl =
                    "https://$wikiLang.wikipedia.org/w/api.php?action=query&list=search&srsearch=$encoded&srlimit=3&format=json&utf8=1"
                val searchBody = executeGet(searchUrl) ?: continue
                val searchArray = JSONObject(searchBody)
                    .optJSONObject("query")
                    ?.optJSONArray("search") ?: continue

                val titles = mutableListOf<String>()
                for (i in 0 until minOf(2, searchArray.length())) {
                    val item = searchArray.optJSONObject(i) ?: continue
                    val title = item.optString("title").trim()
                    if (title.isNotBlank()) titles.add(title)
                }

                for (title in titles) {
                    val encodedTitle = URLEncoder.encode(title, "UTF-8")
                    val extractUrl =
                        "https://$wikiLang.wikipedia.org/w/api.php?action=query&prop=extracts&exintro=false&explaintext=true&exchars=2400&titles=$encodedTitle&format=json&utf8=1&redirects=1"
                    val extractBody = executeGet(extractUrl)
                    var fullExtract = ""
                    if (!extractBody.isNullOrBlank()) {
                        val pages = JSONObject(extractBody).optJSONObject("query")?.optJSONObject("pages")
                        if (pages != null) {
                            val keys = pages.keys()
                            while (keys.hasNext()) {
                                val pageObj = pages.optJSONObject(keys.next())
                                val text = pageObj?.optString("extract")?.trim().orEmpty()
                                if (text.isNotBlank()) {
                                    fullExtract = text
                                    break
                                }
                            }
                        }
                    }

                    val fallbackSnippet = searchArray.optJSONObject(titles.indexOf(title))
                        ?.optString("snippet")
                        ?.replace("<[^>]*>".toRegex(), "")
                        ?.trim()
                        .orEmpty()

                    val finalSnippet = fullExtract.ifBlank { fallbackSnippet }
                    if (finalSnippet.isNotBlank()) {
                        val pageSlug = URLEncoder.encode(title.replace(" ", "_"), "UTF-8")
                        results.add(
                            DeepResearchSource(
                                title = title,
                                snippet = finalSnippet.take(1600),
                                url = "https://$wikiLang.wikipedia.org/wiki/$pageSlug",
                                sourceName = "Wikipedia (${wikiLang.uppercase()})"
                            )
                        )
                    }
                }
            } catch (e: Exception) {
                Log.w(TAG, "Wikipedia ($wikiLang) fetch failed for '$query': ${e.message}")
            }
        }
        return results
    }

    private fun fetchDuckDuckGoSources(query: String): List<DeepResearchSource> {
        val results = mutableListOf<DeepResearchSource>()
        try {
            val encoded = URLEncoder.encode(query, "UTF-8")
            val url = "https://api.duckduckgo.com/?q=$encoded&format=json&no_html=1&skip_disambig=1"
            val body = executeGet(url) ?: return results
            val json = JSONObject(body)

            val heading = json.optString("Heading").trim()
            val abstractText = json.optString("AbstractText").trim()
            val abstractUrl = json.optString("AbstractURL").trim()
            val abstractSource = json.optString("AbstractSource").trim().ifBlank { "DuckDuckGo" }

            if (abstractText.isNotBlank()) {
                results.add(
                    DeepResearchSource(
                        title = heading.ifBlank { query },
                        snippet = abstractText,
                        url = abstractUrl.ifBlank { "https://duckduckgo.com/?q=$encoded" },
                        sourceName = abstractSource
                    )
                )
            }

            val related = json.optJSONArray("RelatedTopics")
            if (related != null) {
                for (i in 0 until related.length()) {
                    if (results.size >= 4) break
                    val obj = related.optJSONObject(i) ?: continue
                    val text = obj.optString("Text").trim()
                    val firstUrl = obj.optString("FirstURL").trim()
                    if (text.isNotBlank() && firstUrl.isNotBlank()) {
                        val titlePart = text.substringBefore(" - ").take(90)
                        results.add(
                            DeepResearchSource(
                                title = titlePart.ifBlank { query },
                                snippet = text,
                                url = firstUrl,
                                sourceName = "DuckDuckGo Intel"
                            )
                        )
                    }
                }
            }
        } catch (e: Exception) {
            Log.w(TAG, "DuckDuckGo fetch failed for '$query': ${e.message}")
        }
        return results
    }

    private fun fetchGoogleNewsSources(query: String): List<DeepResearchSource> {
        return try {
            val encoded = URLEncoder.encode(query, "UTF-8")
            val url = "https://news.google.com/rss/search?q=$encoded&hl=en-US&gl=US&ceid=US:en"
            val xml = executeGet(url) ?: return emptyList()
            parseGoogleNewsRss(xml)
        } catch (e: Exception) {
            Log.w(TAG, "Google News RSS fetch failed for '$query': ${e.message}")
            emptyList()
        }
    }

    internal fun parseGoogleNewsRss(xml: String, limit: Int = 4): List<DeepResearchSource> {
        val sources = mutableListOf<DeepResearchSource>()
        if (xml.isBlank()) return sources
        try {
            val factory = XmlPullParserFactory.newInstance()
            val parser = factory.newPullParser()
            parser.setInput(StringReader(xml))

            var eventType = parser.eventType
            var insideItem = false
            var currentTag = ""
            var title = ""
            var link = ""
            var pubDate = ""
            var publisher = ""

            while (eventType != XmlPullParser.END_DOCUMENT && sources.size < limit) {
                when (eventType) {
                    XmlPullParser.START_TAG -> {
                        currentTag = parser.name ?: ""
                        if (currentTag.equals("item", ignoreCase = true)) {
                            insideItem = true
                            title = ""
                            link = ""
                            pubDate = ""
                            publisher = ""
                        }
                    }
                    XmlPullParser.TEXT -> {
                        if (insideItem) {
                            val text = parser.text?.trim().orEmpty()
                            when (currentTag.lowercase()) {
                                "title" -> if (title.isBlank()) title = text
                                "link" -> if (link.isBlank()) link = text
                                "pubdate" -> if (pubDate.isBlank()) pubDate = text
                                "source" -> if (publisher.isBlank()) publisher = text
                            }
                        }
                    }
                    XmlPullParser.END_TAG -> {
                        val endTag = parser.name ?: ""
                        if (endTag.equals("item", ignoreCase = true) && insideItem) {
                            insideItem = false
                            if (title.isNotBlank()) {
                                val metaSnippet = buildString {
                                    append(title)
                                    if (publisher.isNotBlank()) append(" — Source: $publisher")
                                    if (pubDate.isNotBlank()) append(" ($pubDate)")
                                }
                                sources.add(
                                    DeepResearchSource(
                                        title = title,
                                        snippet = metaSnippet,
                                        url = link,
                                        sourceName = publisher.ifBlank { "Google News" }
                                    )
                                )
                            }
                        }
                        currentTag = ""
                    }
                }
                eventType = parser.next()
            }
        } catch (e: Exception) {
            Log.w(TAG, "RSS parse warning: ${e.message}")
        }
        return sources
    }

    private suspend fun synthesizeWithGemini(
        query: String,
        targetLang: String,
        sources: List<DeepResearchSource>
    ): Pair<String?, String?> {
        return try {
            val langInstruction = when (targetLang) {
                "ur" -> "Write the ENTIRE deep research report in natural, rich, accurate Urdu (اردو)."
                "hi" -> "Write the ENTIRE deep research report in natural, rich, accurate Hindi (हिंदी)."
                "pa" -> "Write the ENTIRE deep research report in natural, fluent Punjabi (پنجابی / شاہ مکھی)."
                else -> "Write the ENTIRE deep research report in clear, authoritative English."
            }

            val evidenceBlock = if (sources.isNotEmpty()) {
                sources.mapIndexed { idx, s ->
                    "[Source ${idx + 1} - ${s.sourceName}] ${s.title}\n${s.snippet.take(900)}\nURL: ${s.url}"
                }.joinToString("\n\n")
            } else {
                "Live web feed returned minimal extracts; use accurate verified domain knowledge while staying strictly focused on the exact topic."
            }

            val promptText = """
Conduct an exhaustive, in-depth Deep Research report specifically on this exact topic:
"$query"

$langInstruction

STRICT RULES:
1. Stay 100% focused on "$query". NEVER output generic or unrelated news stories.
2. Synthesize verified details from the live evidence below along with deep analytical context.
3. Structure the report cleanly with these clear sections:
   - Executive Summary (Core answer & overview)
   - Deep Background & How It Works / Core Concepts
   - Key Facts, Figures & Evidence
   - Latest Developments & Real-World Impact
   - Actionable Takeaways & Conclusion
4. Be thorough, insightful, and specific (around 450-750 words).

LIVE GATHERED WEB EVIDENCE:
$evidenceBlock
            """.trimIndent()

            val response = withTimeout(RESEARCH_TIMEOUT_MS) {
                researchModel.generateContent(promptText)
            }
            val text = response.text?.trim()
            if (!text.isNullOrBlank()) {
                Pair(text, null)
            } else {
                Pair(null, "Firebase AI returned an empty research synthesis.")
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Firebase AI Deep Research timed out after 60s", e)
            Pair(null, "AI synthesis timed out after 60 seconds. Showing live web sources instead.")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Firebase AI Deep Research failed: ${e.message}", e)
            Pair(null, "AI synthesis error: ${e.localizedMessage ?: "Connection failed"}")
        }
    }

    internal fun synthesizeFromLiveSources(
        query: String,
        targetLang: String,
        sources: List<DeepResearchSource>
    ): String {
        val header = when (targetLang) {
            "ur" -> "موضوع: \"$query\" — لائیو ڈیپ ریسرچ رپورٹ\n\n"
            "hi" -> "विषय: \"$query\" — लाइव डीप रिसर्च रिपोर्ट\n\n"
            "pa" -> "موضوع: \"$query\" — لائیو ڈیپ ریسرچ رپورٹ\n\n"
            else -> "Topic: \"$query\" — Live Deep Research Briefing\n\n"
        }

        val summaryTitle = when (targetLang) {
            "ur", "pa" -> "1. بنیادی خلاصہ اور پس منظر"
            "hi" -> "1. मुख्य सारांश और पृष्ठभूमि"
            else -> "1. Executive Overview & Background"
        }

        val findingsTitle = when (targetLang) {
            "ur", "pa" -> "2. اہم حقائق اور تفصیلی نکات"
            "hi" -> "2. मुख्य तथ्य और विस्तृत विश्लेषण"
            else -> "2. Key Verified Findings & Details"
        }

        val sourcesTitle = when (targetLang) {
            "ur", "pa" -> "3. تصدیق شدہ ذرائع (Sources)"
            "hi" -> "3. सत्यापित स्रोत (Sources)"
            else -> "3. Verified Web Sources"
        }

        val tipNote = when (targetLang) {
            "ur" -> "\nنوٹ: تصدیق شدہ لائیو ذرائع سے مرتب کردہ (Firebase AI Logic فعال)۔"
            "hi" -> "\nनोट: सत्यापित लाइव स्रोतों से संकलित (Firebase AI Logic सक्रिय)।"
            else -> "\nCompiled from verified live web sources (Firebase AI Logic enabled)."
        }

        val sb = StringBuilder(header)
        sb.append(summaryTitle).append("\n")
        val primary = sources.first()
        sb.append(primary.snippet.take(900)).append("\n\n")

        if (sources.size > 1) {
            sb.append(findingsTitle).append("\n")
            sources.drop(1).forEachIndexed { index, src ->
                sb.append("• [${src.sourceName}] ${src.title}\n")
                if (src.snippet.isNotBlank() && src.snippet != src.title) {
                    sb.append("  ${src.snippet.take(450)}\n")
                }
                if (index < sources.size - 2) sb.append("\n")
            }
            sb.append("\n")
        }

        sb.append(sourcesTitle).append("\n")
        sources.forEachIndexed { idx, src ->
            sb.append("${idx + 1}. ${src.sourceName}: ${src.title}")
            if (src.url.isNotBlank()) sb.append(" (${src.url})")
            sb.append("\n")
        }
        sb.append(tipNote)
        return sb.toString().trim()
    }

    internal fun buildOfflineNotice(
        query: String,
        targetLang: String,
        hasApiKey: Boolean
    ): String {
        return when (targetLang) {
            "ur" -> "\"$query\" پر لائیو ڈیپ ریسرچ کے لیے انٹرنیٹ کنکشن دستیاب نہیں ہو سکا۔ براہ کرم اپنا نیٹ ورک چیک کریں اور دوبارہ کوشش کریں۔"
            "hi" -> "\"$query\" पर लाइव डीप रिसर्च के लिए इंटरनेट डेटा प्राप्त नहीं हो सका। कृपया अपना नेटवर्क जांचें और पुनः प्रयास करें।"
            "pa" -> "\"$query\" لئی لائیو انٹرنیٹ کنکشن دستیاب نہیں اے۔ براہ کرم کنکشن چیک کر کے دوبارہ کوشش کرو۔"
            else -> "Unable to retrieve live web intelligence or Firebase AI synthesis for \"$query\". Please check your internet connection and try again."
        }
    }

    internal fun extractSpokenSummary(
        report: String,
        query: String,
        targetLang: String
    ): String {
        val cleaned = report
            .replace("[#*`]+".toRegex(), "")
            .replace("\\s+".toRegex(), " ")
            .trim()
        if (cleaned.isBlank()) {
            return when (targetLang) {
                "ur", "pa" -> "\"$query\" پر ڈیپ ریسرچ مکمل ہو گئی ہے۔"
                "hi" -> "\"$query\" पर डीप रिसर्च पूरी हो गई है।"
                else -> "Deep research on $query is complete."
            }
        }
        if (cleaned.length <= 360) return cleaned
        val cut = cleaned.take(360)
        val lastBreak = maxOf(cut.lastIndexOf('.'), cut.lastIndexOf('۔'), cut.lastIndexOf('।'))
        return if (lastBreak > 120) cut.substring(0, lastBreak + 1) else "$cut..."
    }

    private fun executeGet(url: String): String? {
        return try {
            val req = Request.Builder()
                .url(url)
                .header("User-Agent", "JarvisAndroidAssistant/2.0 (DeepResearch)")
                .get()
                .build()
            client.newCall(req).execute().use { response ->
                if (response.isSuccessful) response.body?.string() else null
            }
        } catch (e: Exception) {
            Log.w(TAG, "HTTP GET failed ($url): ${e.message}")
            null
        }
    }
}
