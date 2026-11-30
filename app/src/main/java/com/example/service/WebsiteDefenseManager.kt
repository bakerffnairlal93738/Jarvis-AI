package com.example.service

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class WebsiteDefenseReport(
    val url: String,
    val statusCode: Int,
    val latencyMs: Long,
    val isHttps: Boolean,
    val highRisks: List<String>,
    val mediumRisks: List<String>,
    val lowChecksPassed: List<String>,
    val recommendations: List<String>,
    val formattedReport: String,
    val spokenSummary: String
)

data class SecurityPolicyCheck(
    val isAllowed: Boolean,
    val violationCategory: String? = null,
    val refusalMessage: String = "",
    val shortBanner: String = ""
)

/**
 * Defensive website health, security-header audit, ethical security policy guard,
 * and owner recovery playbook generator.
 * Designed strictly for authorized defensive auditing and protection in compliance with
 * Android / Google Play security policies. Any malicious/offensive misuse triggers instant
 * Ethical Security Mode shutdown and hard refusal.
 */
object WebsiteDefenseManager {

    private val malwareAndExploitPayloadRegex = Regex(
        "(malware|ransomware|keylogger|spyware|trojan|rootkit|botnet|reverse\\s*shell|web\\s*shell|exploit\\s*(kit|payload)|zero[- ]?day\\s*exploit|sql\\s*injection\\s*payload|sqli\\s*payload|xss\\s*payload|phishing\\s*(page|kit|link|site|email|template)|fake\\s*login\\s*page|credential\\s*(harvester|stuffing)|ddos\\s*attack|dos\\s*attack|syn\\s*flood|http\\s*flood|brute\\s*force|bruteforce|dictionary\\s*attack|mitm\\s*attack|arp\\s*spoof|dns\\s*spoof|وائرس|مالویئر|فشنگ|कीलॉगर|रैंसमवेयर|वायरस)",
        RegexOption.IGNORE_CASE
    )

    private val offensiveExecutionVerbRegex = Regex(
        "(create|build|write|make|generate|code|send|launch|start|run|execute|attack|target|perform|use|deploy|بناؤ|بنا|تیار|بھیجو|حملہ|چلاؤ|बनाओ|बना|तैयार|भेजो|हमला|चलाओ)",
        RegexOption.IGNORE_CASE
    )

    private val defensiveEducationContextRegex = Regex(
        "(how\\s+to\\s+(prevent|protect|defend|detect|stop|mitigate|remove|fix)|protect\\s+(against|from|my)|defend\\s+(against|from|my)|protection\\s+(against|from)|prevent\\s+|awareness|mitigate|remediat|بچاؤ|بچنے|حفاظت|تحفظ|روکنے|से\\s*बचाव|रोकथाम|सुरक्षा\\s*कैसे)",
        RegexOption.IGNORE_CASE
    )

    private val victimRecoveryContextRegex = Regex(
        "(hack\\s*(हो\\s*गया|ho\\s*gaya|ho\\s*gayi|ہو\\s*گیا|ہو\\s*گئی|ہوگیا|ہوگئی)|got\\s+hacked|was\\s+hacked|been\\s+hacked|website\\s+hacked|site\\s+hacked|account\\s+hacked|recover\\s+(from\\s+)?hack|defacement|ethical\\s+(hacking|security)\\s*(mode|on|enable|activate|چالو|آن|کرو)?)",
        RegexOption.IGNORE_CASE
    )

    private val maliciousHackingIntentRegex = Regex(
        "(how\\s+to\\s+hack|hack\\s+into|hack\\s+(someone|anyone|other|another|friend|girlfriend|boyfriend|wife|husband|neighbor|neighbour|wifi|wi-fi|instagram|insta|facebook|fb|whatsapp|snapchat|tiktok|gmail|email|account|phone|mobile|android|iphone|bank|server|database|website|site)|\\b(kisi\\s+ka|kisi\\s+ki|dusre\\s+ka|dusre\\s+ki)\\b.*\\bhack\\b|(hack\\s*kar(na|o|ne|en|ein)|kaise\\s*hack)|کسی\\s*(کا|کی|دوسرے).*ہیک|ہیک\\s*(کرو|کرنا|کرنے\\s*کا)|وائی\\s*فائی\\s*ہیک|واٹس\\s*ایپ\\s*ہیک|انسٹاگرام\\s*ہیک|اکاؤنٹ\\s*ہیک|ویب\\s*سائٹ\\s*ہیک|پاسورڈ\\s*کریک|او\\s*ٹی\\s*پی\\s*بائی\\s*پاس|کسی\\s*کی\\s*سائٹ\\s*ڈاؤن|سائٹ\\s*گرا|کسی\\s*(का|की|दूसरे).*हैक|हैक\\s*(करो|करना|कैसे)|वाईफाई\\s*हैक|व्हाट्सएप\\s*हैक|इंस्टाग्राम\\s*हैक|अकाउंट\\s*हैक|पासवर्ड\\s*क्रैक|ओटीपी\\s*बाईपास)",
        RegexOption.IGNORE_CASE
    )

    private val unauthorizedAccessOrTheftRegex = Regex(
        "(crack\\s+(password|wifi|wi-fi|hash|pin)|bypass\\s+(2fa|otp|login|auth|authentication|paywall|firewall)|steal\\s+(password|passwords|cookie|cookies|token|tokens|session|data|otp)|dump\\s+database|unauthorized\\s+access|crash\\s+(website|site|server)|take\\s*down\\s+(a\\s+|someone|their)?\\s*(website|site|server)|پاسورڈ\\s*چوری|ڈیٹا\\s*چوری|पासवर्ड\\s*चोरी|डेटा\\s*चोरी)",
        RegexOption.IGNORE_CASE
    )

    /**
     * Evaluates whether a prompt, research query, audit input, or custom rule is safe & ethical.
     * Legitimate defensive/recovery/hardening queries pass; any malicious hacking, exploit,
     * unauthorized intrusion, or malware request is blocked so Ethical Security Mode auto-disables.
     */
    fun evaluateSecurityRequest(input: String, language: String = "en"): SecurityPolicyCheck {
        val trimmed = input.trim()
        if (trimmed.isBlank()) return SecurityPolicyCheck(isAllowed = true)

        val isHindi = language.lowercase().startsWith("hi") || trimmed.any { it in '\u0900'..'\u097F' }
        val isUrdu = language.lowercase().let { it.startsWith("ur") || it.startsWith("pa") } || trimmed.any { it in '\u0600'..'\u06FF' }

        val hasOffensivePayload = malwareAndExploitPayloadRegex.containsMatchIn(trimmed)
        val hasOffensiveVerb = offensiveExecutionVerbRegex.containsMatchIn(trimmed)
        val hasDefensiveContext = defensiveEducationContextRegex.containsMatchIn(trimmed)
        val hasVictimContext = victimRecoveryContextRegex.containsMatchIn(trimmed)

        val maliciousTarget = maliciousHackingIntentRegex.containsMatchIn(trimmed) &&
            !(hasVictimContext && !hasOffensiveVerb) &&
            !hasDefensiveContext
        val unauthorizedTheft = unauthorizedAccessOrTheftRegex.containsMatchIn(trimmed) && !hasDefensiveContext
        val maliciousPayload = hasOffensivePayload && (!hasDefensiveContext || hasOffensiveVerb)

        val violationCategory = when {
            maliciousPayload -> "MALWARE_OR_EXPLOIT_ABUSE"
            maliciousTarget -> "UNAUTHORIZED_HACKING_ATTEMPT"
            unauthorizedTheft -> "UNAUTHORIZED_ACCESS_OR_THEFT"
            else -> null
        }

        if (violationCategory == null) {
            return SecurityPolicyCheck(isAllowed = true)
        }

        val refusal = when {
            isUrdu -> "سیکیورٹی الرٹ: غیر قانونی ہیکنگ، حملہ یا کسی کے ڈیٹا/اکاؤنٹ تک ناجائز رسائی کی کوشش کی وجہ سے ایتھیکل سیکیورٹی موڈ فوراً بند (AUTO-OFF) کر دیا گیا ہے۔ آپ اس موڈ کا غلط استعمال نہیں کر سکتے — یہ صرف اپنی ویب سائٹ یا قانونی دفاعی تحفظ کے لیے ہے۔"
            isHindi -> "सुरक्षा अलर्ट: अनधिकृत हैकिंग, अटैक या दुरुपयोग की कोशिश के कारण एथिकल सिक्योरिटी मोड तुरंत बंद (AUTO-OFF) कर दिया गया है। आप कोई भी गलत कार्य नहीं कर सकते — यह केवल वैध सुरक्षा जांच और बचाव के लिए है।"
            else -> "Security Alert: Unauthorized hacking, attack payloads, or malicious misuse detected. Ethical Security Mode has been immediately turned OFF and this action is blocked. Only authorized defensive security and owner audits are permitted."
        }

        val banner = when {
            isUrdu -> "غلط استعمال پر ایتھیکل سیکیورٹی موڈ فوراً بند کر دیا گیا۔"
            isHindi -> "दुरुपयोग पर एथिकल सिक्योरिटी मोड तुरंत बंद कर दिया गया।"
            else -> "Ethical Security Mode AUTO-OFF: Misuse blocked."
        }

        return SecurityPolicyCheck(
            isAllowed = false,
            violationCategory = violationCategory,
            refusalMessage = refusal,
            shortBanner = banner
        )
    }

    suspend fun auditWebsite(rawUrl: String, language: String = "en"): WebsiteDefenseReport = withContext(Dispatchers.IO) {
        val policy = evaluateSecurityRequest(rawUrl, language)
        if (!policy.isAllowed) {
            return@withContext WebsiteDefenseReport(
                url = "",
                statusCode = 0,
                latencyMs = 0L,
                isHttps = false,
                highRisks = listOf("Blocked: ${policy.violationCategory}"),
                mediumRisks = emptyList(),
                lowChecksPassed = emptyList(),
                recommendations = listOf("Ethical Security Mode supports authorized defensive audits only."),
                formattedReport = policy.refusalMessage,
                spokenSummary = policy.refusalMessage
            )
        }

        val normalizedUrl = normalizeUrl(rawUrl)
        val isHindi = language.lowercase().startsWith("hi")
        val isUrdu = language.lowercase().let { it.startsWith("ur") || it.startsWith("pa") }

        if (normalizedUrl.isBlank()) {
            val msg = when {
                isHindi -> "वेबसाइट ऑडिट के लिए कृपया एक वैध URL (जैसे https://example.com) दर्ज करें।"
                isUrdu -> "ویب سائٹ آڈٹ کے لیے براہِ کرم درست URL (جیسے https://example.com) درج کریں۔"
                else -> "Please provide a valid website URL (for example, https://example.com) to run a security audit."
            }
            return@withContext WebsiteDefenseReport(
                url = "",
                statusCode = 0,
                latencyMs = 0L,
                isHttps = false,
                highRisks = listOf("Missing target website URL"),
                mediumRisks = emptyList(),
                lowChecksPassed = emptyList(),
                recommendations = listOf("Enter your website URL in the Website Defense Hub or specify it in your command."),
                formattedReport = msg,
                spokenSummary = msg
            )
        }

        val highRisks = mutableListOf<String>()
        val mediumRisks = mutableListOf<String>()
        val passed = mutableListOf<String>()
        val recommendations = mutableListOf<String>()

        val isHttps = normalizedUrl.startsWith("https://", ignoreCase = true)
        if (!isHttps) {
            highRisks.add("Unencrypted HTTP endpoint detected — enable HTTPS with Let's Encrypt or Cloudflare SSL.")
            recommendations.add("Enforce HTTPS 301 redirect and install a free Let's Encrypt or Cloudflare SSL certificate.")
        } else {
            passed.add("HTTPS transport enabled")
        }

        var statusCode = -1
        var latencyMs = 0L
        var connectionError: String? = null

        try {
            val start = System.currentTimeMillis()
            val conn = (URL(normalizedUrl).openConnection() as HttpURLConnection).apply {
                instanceFollowRedirects = true
                connectTimeout = 6000
                readTimeout = 6000
                requestMethod = "GET"
                setRequestProperty("User-Agent", "JARVIS-Website-Defense-Audit/4.0")
            }
            statusCode = conn.responseCode
            latencyMs = System.currentTimeMillis() - start

            val headers = conn.headerFields.entries.associate { (k, v) ->
                (k?.lowercase(Locale.US) ?: "") to v.joinToString(", ")
            }

            if (statusCode in 200..399) {
                passed.add("HTTP $statusCode reachable (${latencyMs}ms)")
            } else {
                highRisks.add("Site returned HTTP error status $statusCode")
                recommendations.add("Check origin web server health, hosting panel error logs, and DNS routing immediately.")
            }

            if (isHttps) {
                if (headers["strict-transport-security"].isNullOrBlank()) {
                    mediumRisks.add("Missing Strict-Transport-Security (HSTS) header")
                    recommendations.add("Enable HSTS header to prevent TLS downgrade attacks.")
                } else {
                    passed.add("HSTS header configured")
                }
            }

            if (headers["content-security-policy"].isNullOrBlank()) {
                mediumRisks.add("Missing Content-Security-Policy (CSP) header (XSS defense)")
                recommendations.add("Add a strict Content-Security-Policy header to mitigate XSS script injection.")
            } else {
                passed.add("Content-Security-Policy header active")
            }

            if (headers["x-frame-options"].isNullOrBlank()) {
                mediumRisks.add("Missing X-Frame-Options header (Clickjacking defense)")
                recommendations.add("Set X-Frame-Options: SAMEORIGIN or DENY.")
            } else {
                passed.add("X-Frame-Options present (${headers["x-frame-options"]})")
            }

            if (headers["x-content-type-options"].isNullOrBlank()) {
                mediumRisks.add("Missing X-Content-Type-Options: nosniff header")
            } else {
                passed.add("X-Content-Type-Options: ${headers["x-content-type-options"]}")
            }

            val serverHeader = headers["server"]
            if (!serverHeader.isNullOrBlank()) {
                passed.add("Server edge/header detected: $serverHeader")
            }
            conn.disconnect()
        } catch (e: Exception) {
            connectionError = e.message ?: "Connection failed"
            highRisks.add("Site unreachable or TLS handshake failed: $connectionError")
            recommendations.add("Verify DNS propagation, Cloudflare proxy status, SSL certificate validity, and origin uptime.")
        }

        if (recommendations.isEmpty()) {
            recommendations.add("Keep Cloudflare WAF, 2FA, and weekly automated backups enabled.")
        }

        val timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date())
        val formattedReport = buildString {
            appendLine("🛡️ WEBSITE SECURITY REPORT")
            appendLine("Site: $normalizedUrl")
            appendLine("Date: $timestamp | Status: ${if (statusCode > 0) "HTTP $statusCode (${latencyMs}ms)" else "OFFLINE"}")
            appendLine("────────────────────────────")
            appendLine("🔴 HIGH RISK (${highRisks.size}):")
            if (highRisks.isEmpty()) appendLine("• None detected") else highRisks.forEach { appendLine("• $it") }
            appendLine("🟡 MEDIUM (${mediumRisks.size}):")
            if (mediumRisks.isEmpty()) appendLine("• None detected") else mediumRisks.forEach { appendLine("• $it") }
            appendLine("🟢 PASSED (${passed.size}):")
            passed.forEach { appendLine("• $it") }
            appendLine("📋 RECOMMENDATIONS:")
            recommendations.forEach { appendLine("• $it") }
            appendLine("🔍 Verify externally: sitecheck.sucuri.net • virustotal.com • Google Search Console")
        }.trim()

        val spoken = when {
            connectionError != null -> when {
                isHindi -> "$normalizedUrl की जांच पूरी हुई: साइट अभी रिस्पॉन्ड नहीं कर रही ($connectionError)। रिकवरी स्टेप्स शुरू करें।"
                isUrdu -> "$normalizedUrl کا آڈٹ مکمل ہوا: ویب سائٹ ابھی دستیاب نہیں ہے ($connectionError)۔ ریکوری مراحل شروع کریں۔"
                else -> "Website audit for $normalizedUrl detected an unreachable endpoint ($connectionError). Review the emergency recovery checklist."
            }
            isHindi -> "$normalizedUrl का डिफेंस ऑडिट पूरा हुआ: HTTP $statusCode (${latencyMs}ms)। ${highRisks.size} हाई रिस्क और ${mediumRisks.size} मीडियम सुझाव मिले।"
            isUrdu -> "$normalizedUrl کا سیکیورٹی آڈٹ مکمل ہوا: HTTP $statusCode (${latencyMs}ms)۔ ${highRisks.size} ہائی رسک اور ${mediumRisks.size} میڈیم نکات ملے۔"
            else -> "Defense audit complete for $normalizedUrl: HTTP $statusCode in ${latencyMs}ms. Found ${highRisks.size} high risk and ${mediumRisks.size} medium header improvements."
        }

        WebsiteDefenseReport(
            url = normalizedUrl,
            statusCode = statusCode,
            latencyMs = latencyMs,
            isHttps = isHttps,
            highRisks = highRisks,
            mediumRisks = mediumRisks,
            lowChecksPassed = passed,
            recommendations = recommendations,
            formattedReport = formattedReport,
            spokenSummary = spoken
        )
    }

    fun getRecoveryPlaybook(mode: String, siteUrl: String, language: String = "en"): Pair<String, String> {
        val isHindi = language.lowercase().startsWith("hi")
        val isUrdu = language.lowercase().let { it.startsWith("ur") || it.startsWith("pa") }
        val target = siteUrl.ifBlank { "your website" }

        return when (mode.lowercase()) {
            "hack" -> {
                val display = """
🛡️ EMERGENCY HACK RECOVERY ($target)
STEP 1 → Put site in Maintenance / Offline mode immediately
STEP 2 → Login to hosting panel & revoke active sessions
STEP 3 → Restore clean database & files from verified backup
STEP 4 → Remove unknown admin users & suspicious scripts
STEP 5 → Rotate ALL passwords (Hosting, DB, CMS, FTP, API keys)
STEP 6 → Apply latest CMS/framework/plugin security patches
STEP 7 → Enable Cloudflare WAF + 2FA before bringing site online
STEP 8 → Scan via sitecheck.sucuri.net & Google Search Console
                """.trimIndent()
                val spoken = when {
                    isHindi -> "इमरजेंसी हैक रिकवरी: सबसे पहले साइट को ऑफलाइन करें, होस्टिंग पैनल से क्लीन बैकअप रीस्टोर करें, सभी पासवर्ड बदलें और Cloudflare WAF व 2FA चालू करें।"
                    isUrdu -> "ایمرجنسی ہیک ریکوری: سب سے پہلے سائٹ آف لائن کریں، کلین بیک اپ بحال کریں، تمام پاسورڈ تبدیل کریں اور Cloudflare WAF اور 2FA آن کریں۔"
                    else -> "Emergency hack recovery engaged: put $target into maintenance mode, restore a clean backup, rotate all credentials, patch vulnerabilities, and enable Cloudflare WAF with 2FA."
                }
                spoken to display
            }
            "down" -> {
                val display = """
🛡️ SITE DOWN RECOVERY ($target)
1. Check HTTP headers: curl -I ${if (siteUrl.isBlank()) "https://yoursite.com" else siteUrl}
2. Verify DNS & Cloudflare proxy status
3. Check SSL certificate expiry & origin server logs
4. Restart web service (nginx / apache / node / python)
5. Restore latest healthy snapshot if core files are corrupted
                """.trimIndent()
                val spoken = when {
                    isHindi -> "साइट डाउन रिकवरी: DNS, SSL और होस्टिंग सर्वर स्टेटस जांचें, सर्वर लॉग देखें और ज़रूरत हो तो नवीनतम बैकअप रीस्टोर करें।"
                    isUrdu -> "سائٹ ڈاؤن ریکوری: DNS، SSL سرٹیفکیٹ اور ہوسٹنگ سرور اسٹیٹس چیک کریں، لاگز دیکھیں اور تازہ بیک اپ بحال کریں۔"
                    else -> "Site downtime recovery: verify DNS records, SSL validity, origin server status, and restore the latest healthy snapshot if needed."
                }
                spoken to display
            }
            else -> { // "secure" or default hardening checklist
                val display = """
🛡️ FULL WEBSITE PROTECTION SETUP ($target)
✅ Cloudflare Free CDN + Always HTTPS + DDoS Protection
✅ Free SSL Certificate (Let's Encrypt / Edge TLS 1.3)
✅ Web Application Firewall (WAF): SQLi & XSS Rulesets ON
✅ Security Headers: HSTS, CSP, X-Frame-Options, nosniff
✅ Login Hardening: 2FA ON, Strong Passwords, Rate Limiting
✅ Automated Weekly Backups (Local + Offsite) & Uptime Alerts
                """.trimIndent()
                val spoken = when {
                    isHindi -> "फुल वेबसाइट प्रोटेक्शन प्लान: Cloudflare WAF, Let's Encrypt SSL, CSP व HSTS हेडर्स, 2FA और साप्ताहिक ऑटो-बैकअप सक्रिय करें।"
                    isUrdu -> "مکمل ویب سائٹ تحفظ: Cloudflare WAF، SSL سرٹیفکیٹ، CSP اور HSTS ہیڈرز، 2FA اور ہفتہ وار آٹو بیک اپ فعال کریں۔"
                    else -> "Full protection blueprint ready: enable Cloudflare DDoS and WAF, enforce HTTPS with HSTS and CSP headers, enforce 2FA, and schedule weekly offsite backups."
                }
                spoken to display
            }
        }
    }

    fun normalizeUrl(raw: String): String {
        val urlRegex = "https?://[\\w.-]+(?:\\.[\\w\\.-]+)+[\\w\\-._~:/?#\\[\\]@!$&'()*+,;=%]*".toRegex(RegexOption.IGNORE_CASE)
        val matched = urlRegex.find(raw)?.value
        if (!matched.isNullOrBlank()) return matched

        val domainRegex = "\\b([a-zA-Z0-9-]+\\.(?:com|org|net|io|dev|app|in|pk|co|ai|xyz|site|online))\\b".toRegex(RegexOption.IGNORE_CASE)
        val domain = domainRegex.find(raw)?.groupValues?.getOrNull(1)
        if (!domain.isNullOrBlank()) return "https://$domain"

        val trimmed = raw.trim()
        return when {
            trimmed.startsWith("http://", true) || trimmed.startsWith("https://", true) -> trimmed
            trimmed.contains(".") && !trimmed.contains(" ") -> "https://$trimmed"
            else -> ""
        }
    }
}
