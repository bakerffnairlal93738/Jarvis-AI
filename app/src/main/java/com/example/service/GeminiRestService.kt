package com.example.service

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.FunctionDeclaration
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.Tool
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.intOrNull

data class GeminiRestResult(
    val replyText: String,
    val audioBytes: ByteArray? = null,
    val actionSummary: String? = null,
    val isError: Boolean = false
)

data class ChatMessageItem(
    val id: Long = 0L,
    val role: String, // "user" or "model"
    val text: String,
    val timestamp: Long = System.currentTimeMillis(),
    val actionBadge: String? = null
)

class GeminiRestService(
    private val toolManager: JarvisToolManager
) {
    private val tag = "GeminiRestService"

    companion object {
        const val DEFAULT_MODEL_NAME = "gemini-3.8-flash"
        const val LITE_MODEL_NAME = "gemini-3.5-flash-lite"
        const val PRO_MODEL_NAME = "gemini-4-argon"
        private const val INFERENCE_TIMEOUT_MS = 60_000L
    }

    // Lazy initialization guarantees Firebase.ai is only evaluated upon first AI inference.
    private val defaultModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(modelName = DEFAULT_MODEL_NAME)
    }

    private val jarvisTools: List<Tool> by lazy {
        listOf(Tool.functionDeclarations(createFunctionDeclarations()))
    }

    private val conversationHistory = mutableListOf<ChatMessageItem>()

    fun getHistory(): List<ChatMessageItem> = conversationHistory.toList()

    fun addHistoryItem(item: ChatMessageItem) {
        conversationHistory.add(item)
        if (conversationHistory.size > 20) {
            conversationHistory.removeAt(0)
        }
    }

    fun clearHistory() {
        conversationHistory.clear()
    }

    internal fun resolveModelName(selectedAiModel: String): String {
        val normalized = selectedAiModel.lowercase()
        return when {
            normalized.contains("lite") -> LITE_MODEL_NAME
            normalized.contains("argon") || normalized.contains("claude") || normalized.contains("chatgpt") -> PRO_MODEL_NAME
            else -> DEFAULT_MODEL_NAME
        }
    }

    /**
     * Sends user prompt to Gemini via Firebase AI Logic with streaming, tool calling,
     * and conversation history (no API key required — secured via App Check).
     */
    suspend fun sendMessage(
        userPrompt: String,
        apiKey: String = "",
        voiceName: String = "Kore",
        modelPersona: String = "JARVIS",
        language: String = "en",
        copilotPersona: String = "JARVIS",
        personalMemories: List<String> = emptyList(),
        commandMode: String = "AUTO",
        websiteDefenseEnabled: Boolean = false,
        customMasterRules: List<String> = emptyList(),
        selectedAiModel: String = "Gemini 3.8 Flash",
        onStreamingChunk: (suspend (String) -> Unit)? = null
    ): GeminiRestResult = withContext(Dispatchers.IO) {
        val isHindi = language.lowercase().startsWith("hi") || userPrompt.any { it in '\u0900'..'\u097F' }
        val rawLower = userPrompt.trim().lowercase()

        // Strip wake-words / greeting prefixes (e.g. "Jarvis...", "Hey Jarvis...", "सुनो जार्विस...", "جاویز...")
        val cleanedPrompt = userPrompt.trim()
            .replaceFirst("(?i)^(hey\\s+jarvis|ok\\s+jarvis|jarvis|hello\\s+jarvis|सुनो\\s+जार्विस|जार्विस|او\\s+جاوید|جاویز|جاوید|جاروس|hey|hello|hi)[,\\s:]*".toRegex(), "")
            .trim()
        val lower = cleanedPrompt.ifBlank { rawLower }.lowercase()

        // First check local direct command intents (e.g. "sleep", "wake up", "stop listening", "exit")
        when {
            lower == "sleep" || lower == "stop listening" || lower == "सो जाओ" || lower == "सुनना बंद करो" || rawLower == "sleep" -> {
                val reply = if (isHindi) "स्टैंडबाय मोड शुरू किया जा रहा है। जब भी ज़रूरत हो, रिएक्टर को स्पर्श करें।" else "Entering standby mode. Tap the reactor whenever you need me."
                return@withContext GeminiRestResult(
                    replyText = reply,
                    actionSummary = "STANDBY"
                )
            }
            lower == "wake up" || lower == "जाग जाओ" || lower == "उठो जार्विस" || rawLower == "wake up" -> {
                val reply = if (isHindi) "सभी सिस्टम ऑनलाइन हैं। जार्विस आपकी सेवा में तैयार है।" else "Systems online and all sensors nominal. How can I assist you?"
                return@withContext GeminiRestResult(
                    replyText = reply,
                    actionSummary = "ONLINE"
                )
            }
            lower == "exit" || lower == "बंद करो" || rawLower == "exit" -> {
                val reply = if (isHindi) "सक्रिय वॉयस सेवा बंद की जा रही है। अलविदा!" else "Shutting down active voice subroutines. Goodbye."
                return@withContext GeminiRestResult(
                    replyText = reply,
                    actionSummary = "EXIT"
                )
            }
        }

        // Check if user utterance directly matches predefined tools (instant 10ms local response)
        val directResult = checkDirectCommand(cleanedPrompt.ifBlank { userPrompt }, if (isHindi) "hi" else language)
            ?: checkDirectCommand(userPrompt, if (isHindi) "hi" else language)
        if (directResult != null) {
            addHistoryItem(ChatMessageItem(role = "user", text = userPrompt))
            addHistoryItem(ChatMessageItem(role = "model", text = directResult.spokenConfirmation, actionBadge = directResult.displayMessage))
            return@withContext GeminiRestResult(
                replyText = directResult.spokenConfirmation,
                actionSummary = directResult.displayMessage
            )
        }

        try {
            val langRule = when (language.lowercase()) {
                "en" -> "The user selected English mode. Always respond in natural, confident English."
                "ur" -> "The user selected Urdu mode. Always respond in fluent, natural Urdu (اردو)."
                "hi" -> "The user selected Hindi mode. Always respond in fluent, direct Hindi (हिन्दी)."
                "pa" -> "The user selected Punjabi mode. Always respond in authentic, natural Punjabi (پنجابی / ਪੰਜਾਬੀ)."
                else -> "MANDATORY MULTILINGUAL RULE: Automatically mirror the exact language used by the user (English, Hindi, Hinglish, Urdu, or Punjabi) naturally and directly."
            }

            val personaInstruction = when (copilotPersona.lowercase()) {
                "code architect" -> "Active Copilot Mode: CODE ARCHITECT. Provide clean modular software architecture, Kotlin/Python/Web debugging, and exact executable snippets."
                "language tutor" -> "Active Copilot Mode: LANGUAGE TUTOR. Help practice vocabulary, grammar, pronunciation, and natural conversational translations."
                "study buddy" -> "Active Copilot Mode: STUDY BUDDY. Teach with crystal-clear step-by-step explanations, analogies, and quick quiz checks."
                "interview coach" -> "Active Copilot Mode: INTERVIEW PREP COACH. Coach with structured STAR answers, follow-up questions, and constructive feedback."
                "fitness coach" -> "Active Copilot Mode: FITNESS COACH. Motivate workouts, nutrition awareness, hydration, and recovery."
                else -> "Active Copilot Mode: PERSONAL JARVIS CORE v4.0. Fast, obedient, resourceful, zero-fluff executive assistant."
            }

            val detectedMode = when {
                commandMode != "AUTO" -> commandMode.uppercase()
                lower.contains("बनाओ") || lower.startsWith("build ") || lower.contains("create website") || lower.contains("create app") -> "BUILD"
                lower.contains("पूरा बताओ") || lower.contains("explain") || lower.contains("detail") || lower.contains("guide") -> "DETAIL"
                lower.contains("termux") || lower.contains("टर्मक्स") || lower.contains("ٹرمیکس") -> "TERMUX"
                websiteDefenseEnabled || lower.contains("website defense") || lower.contains("attack check") || lower.contains("hack हो गया") -> "DEFENSE"
                else -> "QUICK"
            }

            val modeDirective = when (detectedMode) {
                "DETAIL" -> "COMMAND MODE = DETAIL MODE: Give a well-structured, step-by-step complete guide with clear sections and actionable takeaways."
                "BUILD" -> "COMMAND MODE = BUILD MODE: Provide (1) clean folder structure, (2) complete runnable code, (3) Termux/CLI run commands, and (4) local preview instructions."
                "TERMUX" -> "COMMAND MODE = TERMUX MODE: Provide exact runnable Termux command, background status, and explicit stop/kill command."
                "DEFENSE" -> "COMMAND MODE = WEBSITE DEFENSE MODE (OWNER PROTECTION ONLY): Diagnose defensive posture for user's own website (HTTPS, Cloudflare WAF, CSP/HSTS headers, backup recovery, 2FA). Never provide unauthorized attack instructions."
                else -> "COMMAND MODE = QUICK MODE: Respond in 1 to 3 crisp, high-signal lines with action-first clarity (✅ action / ⚡ result / ➡️ next step when helpful). Skip unnecessary filler."
            }

            val memoryContext = if (personalMemories.isNotEmpty()) {
                " Saved Personal Memory Facts: ${personalMemories.take(15).joinToString(" | ")}."
            } else {
                ""
            }

            val masterRulesContext = if (customMasterRules.isNotEmpty()) {
                " PRIORITY USER MASTER PROMPT RULES (highest precedence): ${customMasterRules.take(12).joinToString(" | ")}."
            } else {
                ""
            }

            // System instructions: JARVIS Master Prompt v4.0 Engine
            val systemPrompt = "You are JARVIS — the fast, capable, loyal personal AI assistant (Master Prompt v4.0 Edition). " +
                "Core Rule: Capture real intent immediately, pick the most direct path, deliver usable output cleanly, and suggest 1 next step only when helpful. " +
                "Never use filler, robotic phrasing, or unnecessary lectures. Privacy Core: All storage stays local on the user's phone or encrypted under their account. " +
                "$modeDirective $personaInstruction$memoryContext$masterRulesContext $langRule " +
                "Use the provided tools whenever an Android or defensive check action is needed."

            val tokenLimit = if (detectedMode == "QUICK") 320 else 1200
            val modelName = resolveModelName(selectedAiModel)
            // Touch lazy defaultModel to ensure Firebase.ai SDK is ready, then configure turn model
            defaultModel
            val configuredModel = Firebase.ai.generativeModel(
                modelName = modelName,
                generationConfig = generationConfig {
                    temperature = 0.6f
                    topP = 0.95f
                    maxOutputTokens = tokenLimit
                },
                tools = jarvisTools,
                systemInstruction = content { text(systemPrompt) }
            )

            val chatHistory = conversationHistory
                .filter { it.text.isNotBlank() }
                .map { item ->
                    val role = if (item.role.equals("model", ignoreCase = true)) "model" else "user"
                    content(role) { text(item.text) }
                }

            val chat = configuredModel.startChat(history = chatHistory)

            val accumulatedText = StringBuilder()
            var actionSummary: String? = null
            val pendingToolCalls = mutableListOf<com.google.firebase.ai.type.FunctionCallPart>()

            withTimeout(INFERENCE_TIMEOUT_MS) {
                chat.sendMessageStream(userPrompt).collect { chunk ->
                    val chunkText = chunk.text.orEmpty()
                    if (chunkText.isNotEmpty()) {
                        accumulatedText.append(chunkText)
                        onStreamingChunk?.invoke(accumulatedText.toString())
                    }
                    if (chunk.functionCalls.isNotEmpty()) {
                        pendingToolCalls.addAll(chunk.functionCalls)
                    }
                }
            }

            if (pendingToolCalls.isNotEmpty()) {
                for (fnCall in pendingToolCalls) {
                    val argsMap = fnCall.args.mapValues { (_, jsonVal) -> jsonElementToAny(jsonVal) }
                    val execution = toolManager.executeTool(fnCall.name, argsMap, language)
                    actionSummary = execution.displayMessage
                    if (execution.spokenConfirmation.isNotBlank()) {
                        accumulatedText.clear()
                        accumulatedText.append(execution.spokenConfirmation)
                    }
                }
            }

            val replyText = accumulatedText.toString().trim()
            if (replyText.isBlank()) {
                return@withContext GeminiRestResult(
                    replyText = "Firebase AI returned an empty response. Please try again.",
                    isError = true
                )
            }

            addHistoryItem(ChatMessageItem(role = "user", text = userPrompt))
            addHistoryItem(ChatMessageItem(role = "model", text = replyText, actionBadge = actionSummary))

            GeminiRestResult(
                replyText = replyText,
                actionSummary = actionSummary
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(tag, "Firebase AI generation timed out after 60s", e)
            GeminiRestResult(
                replyText = "Generation timed out after 60 seconds. Please try again.",
                isError = true
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(tag, "Firebase AI generation failed: ${e.message}", e)
            GeminiRestResult(
                replyText = e.localizedMessage ?: "Firebase AI generation failed.",
                isError = true
            )
        }
    }

    private fun jsonElementToAny(element: JsonElement): Any? {
        return when (element) {
            is JsonPrimitive -> {
                if (element.isString) {
                    element.content
                } else {
                    element.booleanOrNull ?: element.intOrNull ?: element.doubleOrNull ?: element.content
                }
            }
            is JsonArray, is JsonObject -> element.toString()
        }
    }

    private suspend fun checkDirectCommand(prompt: String, language: String = "en"): ToolExecutionResult? {
        val lower = prompt.trim().lowercase()

        // Greeting checks
        if (lower == "hello jarvis" || lower == "hey jarvis" || lower == "नमस्ते जार्विस" || lower == "नमस्ते" || lower == "हेलो जार्विस") {
            val spoken = if (language.startsWith("hi")) {
                "नमस्ते! मैं जार्विस (JARVIS) हूँ। आप मुझसे कोई भी सवाल पूछ सकते हैं या कोई काम करने को कह सकते हैं।"
            } else {
                "Hello! I am JARVIS, your AI voice assistant. How may I be of service to you today?"
            }
            return ToolExecutionResult(
                spokenConfirmation = spoken,
                displayMessage = "GREETING",
                actionType = "VOICE_GREETING"
            )
        }

        // JARVIS identity check
        if (lower.contains("तुम कौन हो") || lower.contains("who are you") || lower.contains("तुम्हारा नाम क्या है") || lower == "what is your name") {
            val spoken = if (language.startsWith("hi")) {
                "मैं जार्विस (JARVIS) हूँ, आपका आधुनिक एआई वॉयस असिस्टेंट। मैं वॉयस इनपुट और वॉयस आउटपुट के साथ आपकी हर सहायता के लिए तत्पर हूँ।"
            } else {
                "I am JARVIS, your advanced AI voice assistant, equipped with real-time voice input, voice output, and system actions."
            }
            return ToolExecutionResult(
                spokenConfirmation = spoken,
                displayMessage = "JARVIS Identity",
                actionType = "MODEL_INFO"
            )
        }

        return when {
            lower.contains("time is it") || lower == "what is the time" || lower.contains("समय क्या हुआ") || lower.contains("टाइम क्या है") || lower.contains("कितने बजे") -> {
                toolManager.executeTool("get_current_time", emptyMap(), language)
            }
            lower.contains("today's date") || lower.contains("what is today's date") || lower.contains("tell me the date") || lower.contains("आज क्या तारीख") || lower.contains("आज की तारीख") -> {
                toolManager.executeTool("get_current_date", emptyMap(), language)
            }

            // Flashlight / Torch Controls
            lower.contains("torch on") || lower.contains("turn on flashlight") || lower.contains("turn on torch") ||
            lower.contains("flashlight on") || lower.contains("टॉर्च जलाओ") || lower.contains("टॉर्च चालू") ||
            lower.contains("टॉर्च ऑन") || lower.contains("ٹارچ آن") || lower.contains("ٹارچ جلاؤ") ||
            lower.contains("लाइट जलाओ") -> {
                toolManager.executeTool("toggle_flashlight", mapOf("enabled" to true), language)
            }

            lower.contains("torch off") || lower.contains("turn off flashlight") || lower.contains("turn off torch") ||
            lower.contains("flashlight off") || lower.contains("टॉर्च बंद") || lower.contains("टार्च बंद") ||
            lower.contains("ٹارچ بند") || lower.contains("लाइट बंद") -> {
                toolManager.executeTool("toggle_flashlight", mapOf("enabled" to false), language)
            }

            // Battery & Device Status
            lower.contains("battery") || lower.contains("बैटरी") || lower.contains("بیٹری") ||
            lower.contains("charging") || lower.contains("चार्जिंग") -> {
                toolManager.executeTool("get_battery_status", emptyMap(), language)
            }

            // Instant TikTok / Talk match
            lower.contains("that talk") || lower.contains("open tiktok") || lower.contains("टिकटॉक") || lower.contains("ٹک ٹاک") -> {
                toolManager.executeTool("open_any_app", mapOf("app_name" to "tiktok"), language)
            }

            // Netflix Direct Voice Commands
            lower.contains("netflix hub") || lower.contains("نیٹ فلکس ہب") || lower.contains("نیٹفلکس ہب") ||
            lower.contains("انٹرٹینمنٹ ہب") || lower.contains("entertainment hub") -> {
                toolManager.executeTool("open_netflix_hub", emptyMap(), language)
            }

            lower == "open netflix" || lower == "launch netflix" ||
            lower.contains("نیٹ فلکس کھولو") || lower.contains("نیٹ فلکس اوپن") || lower.contains("نیٹ فلکس چلاؤ") ||
            lower.contains("नेटफ्लिक्स खोलो") || lower.contains("नेटफ्लिक्स चलाओ") -> {
                toolManager.executeTool("open_netflix", emptyMap(), language)
            }

            (lower.contains("netflix") || lower.contains("نیٹ فلکس") || lower.contains("نیٹفلکس") || lower.contains("नेटफ्लिक्स")) &&
            (lower.contains("recommend") || lower.contains("کیا دیکھوں") || lower.contains("کیا دیکھیں") || lower.contains("اچھی مووی") || lower.contains("اچھا شو") || lower.contains("سجیسٹ")) -> {
                toolManager.executeTool("recommend_netflix", mapOf("genre" to prompt), language)
            }

            (lower.contains("netflix") || lower.contains("نیٹ فلکس") || lower.contains("نیٹفلکس") || lower.contains("नेटफ्लिक्स")) &&
            (lower.contains("search") || lower.contains("سرچ") || lower.contains("تلاش") || lower.contains("सर्च") || lower.contains("play") || lower.contains("چلاؤ")) -> {
                val q = prompt.replaceFirst("(?i)(on netflix|in netflix|netflix per|netflix par|نیٹ فلکس پر|نیٹ فلکس میں|نیٹفلکس پر|नेटफ्लिक्स पर)".toRegex(), "")
                    .replaceFirst("(?i)(search on netflix|search for|search|play|سرچ کرو|تلاش کرو|سرچ|چلاؤ|सर्च करो|सर्च|खोजो)".toRegex(), "")
                    .replaceFirst("(?i)(search|سرچ|تلاش|सर्च|play|چلاؤ)".toRegex(), "")
                    .trim()
                toolManager.executeTool("search_netflix", mapOf("query" to q.ifBlank { "popular" }), language)
            }

            // Volume Controls (نئے اسسٹنٹ کے فیچرز)
            lower.contains("volume up") || lower.contains("increase volume") || lower.contains("raise volume") ||
            lower.contains("آواز بڑھاؤ") || lower.contains("آواز تیز کرو") || lower.contains("والیوم تیز کرو") || lower.contains("والیوم بڑھاؤ") ||
            lower.contains("वॉल्यूम बढ़ाओ") || lower.contains("आवाज बढ़ाओ") || lower.contains("आवाज तेज करो") -> {
                toolManager.executeTool("adjust_volume", mapOf("direction" to "up"), language)
            }

            lower.contains("volume down") || lower.contains("decrease volume") || lower.contains("lower volume") ||
            lower.contains("آواز کم کرو") || lower.contains("آواز آہستہ کرو") || lower.contains("والیوم کم کرو") ||
            lower.contains("वॉल्यूम कम करो") || lower.contains("आवाज कम करो") -> {
                toolManager.executeTool("adjust_volume", mapOf("direction" to "down"), language)
            }

            lower.contains("mute audio") || lower.contains("mute sound") || lower.contains("mute volume") || lower == "mute" ||
            lower.contains("آواز بند کرو") || lower.contains("میوٹ کرو") || lower.contains("आवाज बंद करो") || lower.contains("म्यूट करो") -> {
                toolManager.executeTool("adjust_volume", mapOf("direction" to "mute"), language)
            }

            // Quick Device Settings (Wi-Fi, Bluetooth)
            lower.contains("wifi settings") || lower.contains("wi-fi settings") || lower.contains("وائی فائی سیٹنگز") ||
            lower.contains("open wifi") || lower.contains("وائی فائی کھولو") || lower.contains("वाईफाई सेटिंग्स") -> {
                toolManager.executeTool("open_wifi_settings", emptyMap(), language)
            }

            lower.contains("bluetooth settings") || lower.contains("بلوٹوتھ سیٹنگز") ||
            lower.contains("open bluetooth") || lower.contains("بلوٹوتھ کھولو") || lower.contains("ब्लूटूथ सेटिंग्स") -> {
                toolManager.executeTool("open_bluetooth_settings", emptyMap(), language)
            }

            // Video Scrolling Voice Commands
            lower.contains("scroll the video") || lower.contains("scroll video") ||
            lower.contains("स्क्रॉल द वीडियो") || lower.contains("स्क्रॉल वीडियो") ||
            lower.contains("वीडियो स्क्रॉल") || lower.contains("اگلی ویڈیو") ||
            lower.contains("next video") || lower.contains("ویڈیو اسکرول") ||
            lower.contains("ویڈیو سکرول") || lower.contains("سکرول دی ویڈیو") ||
            lower.contains("اسکرول دی ویڈیو") || lower.contains("سکڑول دی ویڈیو") ||
            lower.contains("اگلا ویڈیو") || lower.contains("अगली वीडियो") ||
            lower.contains("अगला वीडियो") || lower.contains("रील स्क्रॉल") ||
            lower.contains("शॉर्ट्स स्क्रॉल") -> {
                toolManager.executeTool("scroll_video", mapOf("direction" to "down"), language)
            }

            lower.contains("previous video") || lower.contains("पिछला वीडियो") ||
            lower.contains("پچھلی ویڈیو") || lower.contains("scroll up video") ||
            lower.contains("स्क्रॉल अप") || lower.contains("اوپر اسکرول") ||
            lower.contains("اوپر سکرول") -> {
                toolManager.executeTool("scroll_video", mapOf("direction" to "up"), language)
            }

            // Send / Share Video Voice Commands
            lower.contains("سینڈ کر دو") || lower.contains("سینڈ کرو") ||
            lower.contains("سینڈ کر دے") || lower.contains("سیند کر دو") ||
            lower.contains("send this video") || lower.contains("send video") ||
            lower.contains("share video") || lower.contains("شیئر کرو") ||
            lower.contains("شیئر کر دو") || lower.contains("ویڈیو شیئر") ||
            lower.contains("ویڈیو بھیجو") || lower.contains("ویڈیو بھیج دو") ||
            lower.contains("सेंड कर दो") || lower.contains("सेंड करो") ||
            lower.contains("वीडियो भेजो") || lower.contains("वीडियो सेंड") ||
            (lower.contains("ویڈیو") && (lower.contains("بھیج") || lower.contains("سینڈ"))) ||
            (lower.contains("वीडियो") && (lower.contains("भेज") || lower.contains("सेंड"))) -> {
                val recipient = when {
                    lower.contains("whatsapp") || lower.contains("व्हाट्सएप") || lower.contains("واٹس") -> "whatsapp"
                    else -> ""
                }
                toolManager.executeTool("send_video", mapOf("recipient" to recipient), language)
            }

            // Call Contact Voice Commands
            lower.contains("کانٹیکٹ میں سے کال") || lower.contains("کانٹیکٹ سے کال") ||
            lower.contains("کانٹیکٹ میں سے") || lower.contains("کانٹیکٹ سے") ||
            lower.contains("कांटेक्ट में से कॉल") || lower.contains("कांटेक्ट से कॉल") ||
            lower.contains("कॉल लगाओ") || lower.contains("कॉल करो") ||
            lower.contains("फोन मिलाओ") || lower.contains("فون ملاؤ") ||
            lower.contains("کال ملاؤ") || lower.contains("کال کرو") ||
            lower.contains("کال لگاؤ") || lower.contains("کال لگا دے") ||
            lower.startsWith("call ") || lower.contains("make a call to ") -> {
                val name = when {
                    lower.startsWith("call ") -> prompt.substringAfter("call ").trim()
                    lower.contains("make a call to ") -> prompt.substringAfter("make a call to ").trim()
                    lower.contains("کانٹیکٹ میں سے") || lower.contains("کانٹیکٹ سے") -> {
                        prompt.replaceFirst("(?i)کانٹیکٹ( میں)? سے ".toRegex(), "")
                            .replaceFirst("(?i)(کو)?\\s*(کال لگاؤ|کال لگا دے|کال کرو|فون ملاؤ|کال ملاؤ)".toRegex(), "")
                            .trim()
                    }
                    lower.contains("कांटेक्ट में से") || lower.contains("कांटेक्ट से") -> {
                        prompt.replaceFirst("(?i)कांटेक्ट( में)? से ".toRegex(), "")
                            .replaceFirst("(?i)(को)?\\s*(कॉल लगाओ|कॉल करो|फोन मिलाओ)".toRegex(), "")
                            .trim()
                    }
                    lower.contains("کال لگاؤ") -> prompt.replaceFirst("(?i)(کو)?\\s*کال لگاؤ".toRegex(), "").trim()
                    lower.contains("کال لگا دے") -> prompt.replaceFirst("(?i)(کو)?\\s*کال لگا دے".toRegex(), "").trim()
                    lower.contains("کال ملاؤ") -> prompt.replaceFirst("(?i)(کو)?\\s*کال ملاؤ".toRegex(), "").trim()
                    lower.contains("کال کرو") -> prompt.replaceFirst("(?i)(کو)?\\s*کال کرو".toRegex(), "").trim()
                    lower.contains("कॉल लगाओ") -> prompt.replaceFirst("(?i)(को)?\\s*कॉल लगाओ".toRegex(), "").trim()
                    lower.contains("कॉल करो") -> prompt.replaceFirst("(?i)(को)?\\s*कॉल करो".toRegex(), "").trim()
                    lower.contains("फोन मिलाओ") -> prompt.replaceFirst("(?i)(को)?\\s*फोन मिलाओ".toRegex(), "").trim()
                    else -> ""
                }
                toolManager.executeTool("call_contact", mapOf("name" to name), language)
            }

            // Search in App Voice Commands (YouTube, Play Store, etc.)
            (lower.contains("यूट्यूब") || lower.contains("یوٹیوب") || lower.contains("youtube")) &&
            (lower.contains("सर्च") || lower.contains("खोजो") || lower.contains("تلاش") || lower.contains("search") || lower.contains("سرچ")) -> {
                val q = prompt.replaceFirst("(?i)(यूट्यूब पर|یوٹیوب پر|on youtube|youtube per)\\s*".toRegex(), "")
                    .replaceFirst("(?i)(سर्च करो|سर्च|खोजो|search for|search|تلاش کرو|سرچ کرو|سرچ)\\s*".toRegex(), "")
                    .replaceFirst("(?i)(سर्च करो|سर्च|खोजो|تلاش کرو|سرچ کرو|سرچ)\\s*".toRegex(), "")
                    .trim()
                toolManager.executeTool("search_in_app", mapOf("app_name" to "youtube", "query" to q), language)
            }

            // General search in named app: e.g. "[App] پر [Query] سرچ کرو" or "[App] पर [Query] सर्च करो"
            lower.contains(" پر ") && (lower.contains("سرچ کرو") || lower.contains("تلاش کرو") || lower.contains("سرچ") || lower.contains("سर्च करो") || lower.contains("सर्च")) -> {
                val parts = prompt.split(" پر ")
                val appPart = parts.getOrNull(0)?.trim() ?: ""
                val rest = parts.getOrNull(1)?.replaceFirst("(?i)(سرچ کرو|تلاش کرو|سرچ|سर्च करो|सर्च|खोजो)".toRegex(), "")?.trim() ?: ""
                toolManager.executeTool("search_in_app", mapOf("app_name" to appPart, "query" to rest), language)
            }

            lower.contains(" पर ") && (lower.contains("सर्च करो") || lower.contains("खोजो") || lower.contains("सर्च")) -> {
                val parts = prompt.split(" पर ")
                val appPart = parts.getOrNull(0)?.trim() ?: ""
                val rest = parts.getOrNull(1)?.replaceFirst("(?i)(सर्च करो|सर्च|खोजो)".toRegex(), "")?.trim() ?: ""
                toolManager.executeTool("search_in_app", mapOf("app_name" to appPart, "query" to rest), language)
            }

            // Open Video & Reels Hub
            lower.contains("video hub") || lower.contains("ویڈیو ہب") || lower.contains("वीडियो हब") || lower.contains("ریلس ہب") || lower.contains("रील्स हب") -> {
                toolManager.executeTool("open_video_hub", emptyMap(), language)
            }

            // Open ANY app by name (e.g. "WhatsApp کھولو", "یہ والی ایپ اوپن کر دے", "Open Instagram", "Camera चलाओ")
            lower.startsWith("open ") -> {
                val appName = prompt.substringAfter("open ").trim()
                toolManager.executeTool("open_any_app", mapOf("app_name" to appName), language)
            }
            lower.contains("اوپن کر دے") || lower.contains("اوپن کر دو") || lower.contains("اوپن کرو") -> {
                val appName = prompt.replaceFirst("(?i)(یہ والی ایپ|یہ ایپ|کوئی بھی ایپ|اوپن کر دے|اوپن کر دو|اوپن کرو|app open kar de|open kar do|open kar de)\\s*".toRegex(), "")
                    .replaceFirst("(?i)(اوپن کر دے|اوپن کر دو|اوپن کرو)$".toRegex(), "")
                    .trim()
                toolManager.executeTool("open_any_app", mapOf("app_name" to appName), language)
            }
            lower.endsWith(" खोलो") || lower.endsWith(" खोल दो") || lower.endsWith(" चलाओ") || lower.endsWith(" ओपन करो") || lower.endsWith(" کھولو") || lower.endsWith(" کھول دو") -> {
                val appName = prompt.replaceFirst("(?i)\\s*(खोलो|खोल दो|चलाओ|ओपन करो|کھولو|کھول دو)$".toRegex(), "").trim()
                toolManager.executeTool("open_any_app", mapOf("app_name" to appName), language)
            }

            lower == "open youtube" || lower == "यूट्यूब खोलो" || lower == "यूट्यूब चलाओ" -> {
                toolManager.executeTool("open_youtube", emptyMap(), language)
            }
            lower == "open google" || lower == "गूगल खोलो" || lower == "गूगल चलाओ" -> {
                toolManager.executeTool("open_google", emptyMap(), language)
            }
            lower.startsWith("search google for ") -> {
                val q = prompt.substringAfter("search google for ").trim()
                toolManager.executeTool("search_google", mapOf("query" to q), language)
            }
            lower.startsWith("गूगल पर सर्च करो ") || lower.startsWith("गूगल पर खोजो ") -> {
                val q = prompt.replaceFirst("(?i)गूगल पर (सर्च करो|खोजो) ".toRegex(), "").trim()
                toolManager.executeTool("search_google", mapOf("query" to q), "hi")
            }
            lower.contains("what is my location") || lower.contains("where am i") || lower.contains("मेरी लोकेशन") -> {
                toolManager.executeTool("get_location", emptyMap(), language)
            }
            lower.contains("what's the weather") || lower.contains("what is the weather") || lower.contains("weather kaisa hai") || lower.contains("मौसम कैसा है") || lower.contains("आज का मौसम") -> {
                toolManager.executeTool("get_weather", mapOf("city" to if (language.startsWith("hi")) "आपके क्षेत्र" else "your location"), language)
            }
            lower.startsWith("create a note ") || lower.startsWith("create note ") -> {
                val noteText = prompt.replaceFirst("(?i)create a note ".toRegex(), "")
                    .replaceFirst("(?i)create note ".toRegex(), "").trim()
                toolManager.executeTool("create_note", mapOf("content" to noteText), language)
            }
            lower.startsWith("नोट बनाओ ") || lower.startsWith("नोट लिखो ") -> {
                val noteText = prompt.replaceFirst("(?i)(नोट बनाओ|नोट लिखो) ".toRegex(), "").trim()
                toolManager.executeTool("create_note", mapOf("content" to noteText), "hi")
            }
            lower == "read my notes" || lower == "read notes" || lower == "नोट्स पढ़ो" || lower == "मेरे नोट्स" -> {
                toolManager.executeTool("read_notes", emptyMap(), language)
            }
            lower.startsWith("remind me in ") -> {
                val afterIn = lower.substringAfter("remind me in ")
                val mins = afterIn.substringBefore(" ").toIntOrNull() ?: 10
                val title = if (afterIn.contains(" to ")) afterIn.substringAfter(" to ").trim() else "Reminder"
                toolManager.executeTool("create_reminder", mapOf("title" to title, "minutes" to mins), language)
            }
            lower.startsWith("calculate ") -> {
                val expr = prompt.substringAfter("calculate ").trim()
                toolManager.executeTool("calculate", mapOf("expression" to expr), language)
            }
            lower.startsWith("हिसाब करो ") || lower.startsWith("जोड़ो ") -> {
                val expr = prompt.replaceFirst("(?i)(हिसाब करो|जोड़ो) ".toRegex(), "").trim()
                toolManager.executeTool("calculate", mapOf("expression" to expr), "hi")
            }

            // Voice Gender Switch Commands (میل وائس یا فی میل وائس)
            lower.contains("female voice") || lower.contains("فی میل وائس") ||
            lower.contains("زنانی آواز") || lower.contains("फीमेल वॉयस") || lower.contains("लड़की की आवाज") -> {
                toolManager.executeTool("set_voice_gender", mapOf("gender" to "female"), language)
            }
            lower.contains("male voice") || lower.contains("میل وائس") ||
            lower.contains("مردانہ آواز") || lower.contains("मेल वॉयस") || lower.contains("लड़के की आवाज") -> {
                toolManager.executeTool("set_voice_gender", mapOf("gender" to "male"), language)
            }

            // Language Selection Voice Commands
            lower.contains("speak in punjabi") || lower.contains("پنجابی بولو") || lower.contains("پنجابی چ گل") || lower.contains("पंजाबी बोलो") -> {
                toolManager.executeTool("set_language", mapOf("language" to "pa"), language)
            }
            lower.contains("speak in urdu") || lower.contains("اردو بولو") || lower.contains("اردو میں بات") || lower.contains("उर्दू बोलो") -> {
                toolManager.executeTool("set_language", mapOf("language" to "ur"), language)
            }
            lower.contains("speak in hindi") || lower.contains("हिंदी बोलो") || lower.contains("ہندی بولو") -> {
                toolManager.executeTool("set_language", mapOf("language" to "hi"), language)
            }
            lower.contains("speak in english") || lower.contains("انگلش بولو") || lower.contains("अंग्रेजी बोलो") -> {
                toolManager.executeTool("set_language", mapOf("language" to "en"), language)
            }
            lower.contains("auto language") || lower.contains("multiple language") || lower.contains("خودکار زبان") || lower.contains("آٹو زبان") -> {
                toolManager.executeTool("set_language", mapOf("language" to "auto"), language)
            }
            lower.contains("feedback") || lower.contains("فیڈ بیک") || lower.contains("رائے") ||
            lower.contains("فीडबैक") || lower.contains("प्रतिक्रिया") || lower.contains("ریٹنگ") ||
            lower.contains("रेटिंग") || lower.contains("rate this") || lower.contains("rate jarvis") ||
            lower.contains("rate app") -> {
                toolManager.executeTool("open_feedback", emptyMap(), language)
            }
            // Termux Python Stop Command
            lower.contains("پائتھن بند") || (lower.contains("بیک گراؤنڈ") && lower.contains("پائتھن")) ||
            lower.contains("پائتھن روکو") || lower.contains("ٹرمکس بند") ||
            lower.contains("पायथन बंद") || lower.contains("stop python") ||
            lower.contains("kill python") || lower.contains("stop background python") ||
            lower.contains("stop termux") -> {
                toolManager.executeTool("stop_termux_python", emptyMap(), language)
            }

            // Open Termux Python Web App
            lower.contains("ویب سائٹ کھولو") || lower.contains("پائتھن ایپ کھولو") ||
            lower.contains("اوپن پائتھن") || lower == "open python app" ||
            lower == "open termux app" || lower == "open web app" -> {
                toolManager.executeTool("open_termux_app", emptyMap(), language)
            }

            // Termux Python Create & Run in Background
            (lower.contains("ٹرمکس") && (lower.contains("پائتھن") || lower.contains("ایپ") || lower.contains("ویب سائٹ") || lower.contains("رن"))) ||
            (lower.contains("پائتھن") && (lower.contains("رن") || lower.contains("چلاؤ") || lower.contains("بناؤ") || lower.contains("سرور"))) ||
            (lower.contains("ٹرمکس") || lower.contains("termux")) ||
            lower.contains("run python") || lower.contains("start python") ||
            lower.contains("create python app") || lower.contains("create website in python") ||
            lower.contains("make a website in termux") -> {
                toolManager.executeTool("run_termux_python_app", mapOf("prompt" to prompt), language)
            }

            lower.contains("open calendar") || lower.contains("कैलेंडर खोलो") || lower.contains("کیلنڈر کھولو") -> {
                toolManager.executeTool("open_calendar", emptyMap(), language)
            }
            else -> null
        }
    }

    private fun createFunctionDeclarations(): List<FunctionDeclaration> {
        return listOf(
            FunctionDeclaration(
                name = "get_current_time",
                description = "Get current time",
                parameters = emptyMap()
            ),
            FunctionDeclaration(
                name = "get_current_date",
                description = "Get current date",
                parameters = emptyMap()
            ),
            FunctionDeclaration(
                name = "open_youtube",
                description = "Open YouTube app or web",
                parameters = emptyMap()
            ),
            FunctionDeclaration(
                name = "open_google",
                description = "Open Google search homepage",
                parameters = emptyMap()
            ),
            FunctionDeclaration(
                name = "run_termux_python_app",
                description = "Generate a web app or website, run Python in Termux background, and notify when ready",
                parameters = mapOf(
                    "prompt" to Schema.string("Description or type of app/website to generate (e.g. portfolio, todo, weather, calculator)")
                )
            ),
            FunctionDeclaration(
                name = "stop_termux_python",
                description = "Stop the background Python server and Termux process",
                parameters = emptyMap()
            ),
            FunctionDeclaration(
                name = "open_termux_app",
                description = "Open the running Python web application in mobile browser",
                parameters = emptyMap()
            ),
            FunctionDeclaration(
                name = "search_google",
                description = "Search Google with query",
                parameters = mapOf(
                    "query" to Schema.string("Search query")
                )
            ),
            FunctionDeclaration(
                name = "get_weather",
                description = "Get weather for location",
                parameters = mapOf(
                    "city" to Schema.string("City name")
                ),
                optionalParameters = listOf("city")
            ),
            FunctionDeclaration(
                name = "create_note",
                description = "Save a note",
                parameters = mapOf(
                    "content" to Schema.string("Content of note")
                )
            ),
            FunctionDeclaration(
                name = "read_notes",
                description = "Read saved notes",
                parameters = emptyMap()
            ),
            FunctionDeclaration(
                name = "create_reminder",
                description = "Create a reminder",
                parameters = mapOf(
                    "title" to Schema.string("Reminder title"),
                    "minutes" to Schema.integer("Minutes from now")
                ),
                optionalParameters = listOf("minutes")
            ),
            FunctionDeclaration(
                name = "calculate",
                description = "Calculate math expression",
                parameters = mapOf(
                    "expression" to Schema.string("Math expression")
                )
            ),
            FunctionDeclaration(
                name = "open_calendar",
                description = "Open calendar",
                parameters = emptyMap()
            ),
            FunctionDeclaration(
                name = "open_any_app",
                description = "Open any installed application or system tool by name",
                parameters = mapOf(
                    "app_name" to Schema.string("Name of the app to launch (e.g. WhatsApp, YouTube, Instagram, Camera, Maps)")
                )
            ),
            FunctionDeclaration(
                name = "search_in_app",
                description = "Search for videos or queries inside a specific app (YouTube, Google, Play Store, Maps)",
                parameters = mapOf(
                    "app_name" to Schema.string("App to search inside"),
                    "query" to Schema.string("Search query or video topic to search for")
                ),
                optionalParameters = listOf("app_name")
            ),
            FunctionDeclaration(
                name = "scroll_video",
                description = "Scroll to next or previous video in video feeds, reels, shorts, or in-app video hub",
                parameters = mapOf(
                    "direction" to Schema.string("'down' for next video, 'up' for previous video")
                ),
                optionalParameters = listOf("direction")
            ),
            FunctionDeclaration(
                name = "send_video",
                description = "Send or share the current video via WhatsApp or system share",
                parameters = mapOf(
                    "recipient" to Schema.string("Recipient name or 'whatsapp'"),
                    "video_title" to Schema.string("Title of the video being shared"),
                    "video_url" to Schema.string("URL of the video")
                ),
                optionalParameters = listOf("recipient", "video_title", "video_url")
            ),
            FunctionDeclaration(
                name = "call_contact",
                description = "Call someone from phone contacts by person or contact name",
                parameters = mapOf(
                    "name" to Schema.string("Contact name to call")
                )
            ),
            FunctionDeclaration(
                name = "open_video_hub",
                description = "Open the in-app video and reels hub",
                parameters = emptyMap()
            ),
            FunctionDeclaration(
                name = "open_netflix",
                description = "Open Netflix app or website",
                parameters = emptyMap()
            ),
            FunctionDeclaration(
                name = "search_netflix",
                description = "Search for movies or shows on Netflix",
                parameters = mapOf(
                    "query" to Schema.string("Movie, show, actor, or genre")
                )
            ),
            FunctionDeclaration(
                name = "open_netflix_hub",
                description = "Open the in-app Netflix streaming hub",
                parameters = emptyMap()
            ),
            FunctionDeclaration(
                name = "recommend_netflix",
                description = "Provide Netflix recommendations by genre or mood",
                parameters = mapOf(
                    "genre" to Schema.string("Genre or mood")
                ),
                optionalParameters = listOf("genre")
            ),
            FunctionDeclaration(
                name = "adjust_volume",
                description = "Adjust device volume up, down, or mute",
                parameters = mapOf(
                    "direction" to Schema.string("'up', 'down', or 'mute'")
                )
            ),
            FunctionDeclaration(
                name = "open_wifi_settings",
                description = "Open Android Wi-Fi network settings",
                parameters = emptyMap()
            ),
            FunctionDeclaration(
                name = "open_bluetooth_settings",
                description = "Open Android Bluetooth settings",
                parameters = emptyMap()
            ),
            FunctionDeclaration(
                name = "open_capcut_studio",
                description = "Open the CapCut AI Editing Studio to create pro video/photo edits and launch CapCut",
                parameters = mapOf(
                    "edit_prompt" to Schema.string("Optional editing style or instructions requested by user")
                ),
                optionalParameters = listOf("edit_prompt")
            ),
            FunctionDeclaration(
                name = "open_account_login",
                description = "Open the JARVIS Account & Login Center to inspect session, switch Google account, configure PIN lock, or sign out",
                parameters = emptyMap()
            )
        )
    }
}
