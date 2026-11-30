package com.example.service

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import com.example.data.JarvisDatabase
import com.example.data.model.NoteEntity
import com.example.data.model.ReminderEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

/**
 * Definition of an approved, executable tool in JARVIS.
 */
data class JarvisToolDefinition(
    val id: String,
    val name: String,
    val description: String,
    val requiredPermissions: List<String> = emptyList(),
    val requiresConfirmation: Boolean = false
)

/**
 * Result of an individual or compound action execution.
 */
data class OrchestrationResult(
    val spokenConfirmation: String,
    val displayMessage: String,
    val actionType: String? = null,
    val isError: Boolean = false,
    val requiresUserAction: Boolean = false,
    val executedTools: List<String> = emptyList(),
    val stepResults: List<ToolExecutionResult> = emptyList(),
    val torchState: Boolean? = null,
    val voiceGender: String? = null,
    val languageCode: String? = null,
    val openVideoHub: Boolean = false,
    val openNetflixHub: Boolean = false,
    val openFeedback: Boolean = false,
    val openProductHunter: Boolean = false,
    val huntedProductData: Map<String, Any?> = emptyMap(),
    val openDeepResearch: Boolean = false,
    val deepResearchTopic: String? = null,
    val openAmoledMap: Boolean = false,
    val openAuraControl: Boolean = false,
    val openAiCam: Boolean = false,
    val openChatHistory: Boolean = false,
    val openPersonalMemory: Boolean = false,
    val copilotPersona: String? = null,
    val commandMode: String? = null,
    val websiteDefenseEnabled: Boolean? = null,
    val openMasterDefenseHub: Boolean = false,
    val stopAllActiveTasks: Boolean = false,
    val openCapCutStudio: Boolean = false,
    val capCutEditPrompt: String? = null,
    val launchCapCutApp: Boolean = false,
    val openAccountLogin: Boolean = false
)

/**
 * Central Action Orchestration Engine for JARVIS.
 * Transforms voice & text commands into verified, executable tasks across Android features and apps.
 */
class ActionOrchestrationEngine(
    private val context: Context,
    private val toolManager: JarvisToolManager
) {
    private val tag = "ActionOrchestration"
    private val db = JarvisDatabase.getInstance(context)

    // Central approved Tool Registry
    val toolRegistry = listOf(
        JarvisToolDefinition("toggle_flashlight", "Flashlight / Torch", "Turn the device torch on or off"),
        JarvisToolDefinition("get_battery_status", "Battery Status", "Read current battery percentage and charging status"),
        JarvisToolDefinition("adjust_volume", "Volume Control", "Raise, lower, or mute device audio volume"),
        JarvisToolDefinition("open_any_app", "Open Application", "Launch any installed or system application by name"),
        JarvisToolDefinition("search_in_app", "In-App Search", "Search for content in YouTube, Play Store, or Maps"),
        JarvisToolDefinition("create_note", "Save Note", "Save user-dictated notes to local secure database"),
        JarvisToolDefinition("read_notes", "Read Notes", "Read aloud recent saved notes"),
        JarvisToolDefinition("create_reminder", "Schedule Reminder", "Schedule timed alarm reminders with notifications"),
        JarvisToolDefinition("calculate", "Math Calculator", "Evaluate safe arithmetic expressions"),
        JarvisToolDefinition("get_current_time", "Current Time", "Get current formatted system time"),
        JarvisToolDefinition("get_current_date", "Current Date", "Get current formatted date"),
        JarvisToolDefinition("get_weather", "Weather Forecast", "Check current weather status"),
        JarvisToolDefinition("get_location", "Location Context", "Get device location context"),
        JarvisToolDefinition("open_wifi_settings", "Wi-Fi Settings", "Open Android Wi-Fi network settings"),
        JarvisToolDefinition("open_bluetooth_settings", "Bluetooth Settings", "Open Android Bluetooth settings"),
        JarvisToolDefinition("open_netflix", "Open Netflix", "Launch Netflix application or web"),
        JarvisToolDefinition("search_netflix", "Search Netflix", "Search Netflix for movies, shows, or genres"),
        JarvisToolDefinition("open_netflix_hub", "Netflix Hub", "Open in-app Netflix entertainment catalog"),
        JarvisToolDefinition("recommend_netflix", "Netflix Recommendations", "Suggest top movies and series"),
        JarvisToolDefinition("open_video_hub", "Video Hub & Reels", "Open trending video feed with voice scrolling"),
        JarvisToolDefinition("scroll_video", "Scroll Video", "Scroll up or down in video reels"),
        JarvisToolDefinition("send_video", "Share Video", "Share video links via WhatsApp or messaging"),
        JarvisToolDefinition("call_contact", "Call / Dial Contact", "Open dialer or initiate phone call to contact"),
        JarvisToolDefinition("run_termux_python_app", "Termux Python Web App", "Generate and run Python web application"),
        JarvisToolDefinition("stop_termux_python", "Stop Termux Python", "Stop background Python web server"),
        JarvisToolDefinition("open_termux_app", "Open Python Web App", "Open running Python application in browser"),
        JarvisToolDefinition("set_voice_gender", "Voice Gender", "Switch between Male and Female voice synthesized tones"),
        JarvisToolDefinition("set_language", "Language Selection", "Switch between Auto, English, Urdu, Punjabi, and Hindi"),
        JarvisToolDefinition("open_feedback", "Feedback Form", "Open feedback submission sheet"),
        JarvisToolDefinition("submit_feedback", "Submit Feedback", "Record user rating and feedback"),
        JarvisToolDefinition("search_and_navigate_product", "AI Product Hunter", "Find products across top e-commerce websites and directly navigate to the store"),

        // 30 Authentic YouTube AI Assistant & JARVIS Superpowers
        JarvisToolDefinition("wikipedia_search", "Wikipedia Instant Research", "Live encyclopedic knowledge search with spoken audio summary"),
        JarvisToolDefinition("launch_app", "Launch Any App by Name", "Instantly open WhatsApp, Instagram, Chrome, Spotify, Camera or any app"),
        JarvisToolDefinition("iron_man_protocol", "Protocol Red / Stealth Mode", "Mute system audio, activate stealth mode, and defensive grid"),
        JarvisToolDefinition("volume_control", "Volume Controller", "Hardware media volume control: up, down, mute, or exact percent"),
        JarvisToolDefinition("screen_brightness", "Screen Brightness", "System display brightness adjuster"),
        JarvisToolDefinition("toggle_wifi_bluetooth", "Wireless Controller", "Manage Wi-Fi and Bluetooth connectivity controls"),
        JarvisToolDefinition("camera_snap", "Camera Snap & Selfie", "Voice-activated camera snap and front selfie ready"),
        JarvisToolDefinition("hardware_thermal_audit", "Hardware Thermal Audit", "Real-time battery temperature, health, voltage and charging state"),
        JarvisToolDefinition("internet_speed_ping", "Internet Ping & Speed", "Measure network ping latency in ms and test connection quality"),
        JarvisToolDefinition("morse_code_sos", "Morse Code Flashlight SOS", "Transmit rhythmic SOS emergency strobe beacon (··· --- ···)"),
        JarvisToolDefinition("fake_rescue_call", "Fake Rescue Call", "Simulate incoming urgent phone call with ringtone to excuse from meetings"),
        JarvisToolDefinition("where_am_i_gps", "GPS Location & Telemetry", "Pinpoint current GPS location on live Google Maps"),
        JarvisToolDefinition("global_news_headlines", "Global Real-Time News", "Top breaking tech, science, and world news headlines"),
        JarvisToolDefinition("voice_audio_memo", "Voice Memo & Dictation", "Record, transcribe, and archive voice notes in database"),
        JarvisToolDefinition("send_whatsapp_message", "WhatsApp Direct Messenger", "Send voice WhatsApp message directly to any contact"),
        JarvisToolDefinition("youtube_search_play", "YouTube Direct Search & Play", "Search and play any query, song, or video on YouTube"),
        JarvisToolDefinition("calendar_schedule", "Calendar Event Scheduler", "Schedule events and meetings in Android system Calendar"),
        JarvisToolDefinition("set_voice_alarm", "Voice Alarm Clock", "Set system wake-up alarm with custom time and message"),
        JarvisToolDefinition("start_countdown_timer", "Countdown Timer", "Start customizable minute and second countdown timer"),
        JarvisToolDefinition("storage_ram_analyzer", "Storage & RAM Memory Analyzer", "Scan available internal storage and free RAM"),
        JarvisToolDefinition("network_ip_inspector", "Network & IP Inspector", "Check local and gateway IP addresses and connection security"),
        JarvisToolDefinition("scientific_math_solver", "Scientific Math Solver", "Evaluate arithmetic equations and scientific formulas"),
        JarvisToolDefinition("voice_persona_modulation", "Voice Persona Modulation", "Switch vocal profile between British Jarvis, Friday, and Deep Bass"),
        JarvisToolDefinition("morning_briefing", "Good Morning JARVIS Protocol", "Executive morning briefing with battery, notes, and greeting"),
        JarvisToolDefinition("translate_phrase", "Live Speech Interpreter", "Real-time speech translator across Urdu, Hindi, English, and Arabic"),
        JarvisToolDefinition("generate_qr_code", "QR Code Generator", "Generate and share QR codes for links, text, or contacts"),
        JarvisToolDefinition("dnd_focus_mode", "Do Not Disturb Focus Mode", "Silence non-essential notifications with DND focus mode"),
        JarvisToolDefinition("polish_rambler_speech", "Rambler Speech Polisher", "Transform messy rambler dictation into structured executive action items"),
        JarvisToolDefinition("lookup_dictionary", "Dictionary & Etymology", "Instant word definitions, synonyms, and pronunciation"),
        JarvisToolDefinition("flip_coin_or_dice", "Random Decision Maker", "Flip a coin (Heads/Tails) or roll a 6-sided dice"),
        // 10 YouTube Personal JARVIS Assistant Features (81-90)
        JarvisToolDefinition("remember_personal_memory", "Long-Term Personal Memory", "Store and recall user profile, preferences, and facts in Room DB"),
        JarvisToolDefinition("read_active_screen", "Active Screen Context Reader", "Read visible text on screen using Android Accessibility Service"),
        JarvisToolDefinition("summarize_youtube_video", "YouTube Video Summarizer", "Inspect YouTube video links and summarize topics"),
        JarvisToolDefinition("system_telemetry_monitor", "System Telemetry Monitor", "Audit CPU cores, RAM, free Storage, Battery temp, and Network"),
        JarvisToolDefinition("switch_copilot_persona", "Specialized Copilot Personas", "Switch between Butler, Code Architect, Language Tutor, Study Buddy, Interview & Fitness Coach"),
        JarvisToolDefinition("media_playback_control", "Spotify & Media Controller", "Control music playback (play, pause, next, previous) and launch Spotify"),
        JarvisToolDefinition("analyze_clipboard_document", "Document & Clipboard Q&A", "Extract stats, URLs, emails, and summary from clipboard text"),
        JarvisToolDefinition("security_vault_check", "Biometric Security Vault", "Verify device lockscreen PIN/biometric encryption status"),
        JarvisToolDefinition("personal_daily_briefing", "Personal Executive Briefing", "Combine saved memories, reminders, notes, and battery into daily briefing"),
        JarvisToolDefinition("inspect_web_article", "Web Article Inspector", "Inspect webpage titles and metadata for URLs"),
        // 5 Master Prompt v4.0 & Website Defense Superpowers (91-95)
        JarvisToolDefinition("website_defense_audit", "Website Defense Security Audit", "Audit HTTPS, latency, and CSP/HSTS/X-Frame headers on user website"),
        JarvisToolDefinition("website_recovery_guide", "Website Recovery & Hardening", "Emergency downtime/hack recovery and Cloudflare/SSL/2FA setup playbook"),
        JarvisToolDefinition("master_command_mode", "Master Prompt Command Modes", "Switch JARVIS output between Quick, Detail, Build, Termux, and Defense modes"),
        JarvisToolDefinition("master_prompt_rule_add", "Master Prompt Custom Rules", "Inject expandable priority rules into JARVIS Master Prompt v4.0"),
        JarvisToolDefinition("privacy_local_lockdown", "Privacy & Local Storage Audit", "Verify local-only Room DB storage and personal API isolation"),
        JarvisToolDefinition("open_capcut_studio", "CapCut AI Editing Studio", "Create pro CapCut video & photo edit blueprints and launch CapCut"),
        JarvisToolDefinition("open_account_login", "Account & Login Center", "Manage Google Sign-In session, switch accounts, PIN lock, or sign out")
    )

    /**
     * Determines whether the given command can be executed locally as a task.
     */
    fun canHandleLocally(prompt: String): Boolean {
        val cleaned = cleanPrompt(prompt)
        val lower = cleaned.lowercase()

        // Multi-step compound command indicator
        if (hasCompoundConnectors(cleaned)) {
            val steps = splitCompoundCommand(cleaned)
            return steps.isNotEmpty() && steps.any { canHandleSingleLocally(it) }
        }

        return canHandleSingleLocally(cleaned)
    }

    private fun canHandleSingleLocally(prompt: String): Boolean {
        val lower = prompt.lowercase().trim()

        // Deep Research
        if (containsAny(lower, "deep research", "ڈیپ ریسرچ", "डीप रिसर्च", "research news", "latest news research")) return true

        // AMOLED Map & Weather Radar
        if (containsAny(lower, "amoled map", "vector map", "radar map", "नक्शा", "میپ", "نقشہ")) return true

        // Aura Control & Holographic Orb Customization
        if (containsAny(lower, "aura control", "orb customization", "change orb", "ऑरा कंट्रोल", "ऑर्ब", "آرب", "اورا کنٹرول")) return true

        // Neural Lens & Camera Object Scan
        if (containsAny(lower, "neural lens", "camera scan", "स्कैन", "लेंस", "لینز", "کیمرہ اسکین")) return true

        // CapCut AI Video & Photo Editing Studio
        if (isCapCutEditingRequest(lower)) return true

        // Account & Login System
        if (isAccountLoginRequest(lower)) return true

        // AI Product Hunter & Web Shopping Navigator
        if (containsAny(lower,
            "product", "پروڈکٹ", "پروڈکٹس", "ڈھونڈ", "ڈھونڈو", "تلاش کرو", "خریدنا ہے", "خریدیں", "سستا", "سستی", "سستے",
            "ایمازون", "دراز", "علی ایکسپریس", "شاپنگ", "مارکیٹ", "ویب سائٹ سے", "ویب سائٹ پر لے جاؤ", "ویب سائٹ پر",
            "amazon", "daraz", "aliexpress", "shopping", "shop for", "find product", "search product", "find me a", "find me", "buy", "price of",
            "प्रोडक्ट", "खोजो", "सस्ता", "अमेज़न", "शॉपिंग", "दुकान", "खरीदना", "वेबसाइट पर ले जाओ"
        ) && !lower.contains("netflix") && !lower.contains("youtube") && !lower.contains("video")) return true

        // Flashlight / Torch
        if (containsAny(lower, "torch", "flashlight", "टॉर्च", "ٹارچ", "फ्लैशलाइट", "चराग")) return true

        // Battery
        if (containsAny(lower, "battery", "बैटरी", "بیٹری", "चार्जिंग", "charging", "device status")) return true

        // Volume
        if (containsAny(lower, "volume", "आवाज बढ़ा", "आवाज़ बढ़ा", "आवाज कम", "वॉल्यूम", "آواز تیز", "آواز کم", "والیوم", "mute", "unmute")) return true

        // App Launch
        if (lower.startsWith("open ") || lower.startsWith("launch ") ||
            containsAny(lower, "खोलो", "खोल दो", "चलाओ", "کھولو", "کھول دو", "اوپن کر", "اوپن کرو", "open app")) return true

        // Search in app
        if ((containsAny(lower, "youtube", "यूट्यूब", "یوٹیوب", "netflix", "नेटफ्लिक्स", "نیٹ فلکس") &&
             containsAny(lower, "search", "सर्च", "खोजो", "سرچ", "تلاش")) ||
            (containsAny(lower, " पर ", " میں ", " per ") && containsAny(lower, "सर्च", "سرچ", "search"))) return true

        // Notes
        if (containsAny(lower, "create a note", "create note", "take note", "save note", "note down", "नोट लिखो", "नोट बनाओ", "याद रखना", "نوٹ لکھو", "read notes", "read my notes", "show notes", "मेरे नोट्स", "نوٹس پڑھو")) return true

        // Reminders / Alarm
        if (containsAny(lower, "remind me", "set reminder", "set alarm", "alarm", "अलार्म", "रिमाइंडर", "याद दिलाना", "یاد دہانی")) return true

        // Calculator
        if (lower.startsWith("calculate ") || containsAny(lower, "हिसाब करो", "जोड़ो", "गुणा करो", "کैलकुलेट", "कैलकुलेट") ||
            isMathExpression(prompt)) return true

        // Time / Date
        if (containsAny(lower, "current time", "what time", "time is it", "समय क्या हुआ", "टाइम क्या है", "وقت کیا ہوا", "ٹائم کیا",
                "current date", "what is the date", "today's date", "todays date", "तारीख क्या है", "आज की तारीख", "تاریخ کیا ہے")) return true

        // Weather / Location
        if (containsAny(lower, "weather", "मौसम", "موسم", "my location", "where am i", "मेरी लोकेशन", "میری لوکیشن")) return true

        // Settings
        if (containsAny(lower, "wifi", "wi-fi", "bluetooth", "वाईफाई", "ब्लूटूथ", "وائی فائی", "بلوٹوتھ", "open settings", "settings", "सेटिंग्स", "سیٹنگز")) return true

        // Netflix / Video Hub
        if (containsAny(lower, "netflix", "नेटफ्लिक्स", "نیٹ فلکس", "video hub", "वीडियो हब", "ریلس", "reels", "scroll down", "next video")) return true

        // Termux / Python
        if (containsAny(lower, "termux", "ٹرمکس", "टर्मक्स") ||
            (containsAny(lower, "python", "پائتھن", "पायथन") && containsAny(lower, "run", "start", "stop", "server", "app", "بناؤ", "چلاؤ", "بند", "बनाओ", "बंद"))) return true

        // Calling / Contact
        if (lower.startsWith("call ") || containsAny(lower, "कॉल लगाओ", "कॉल करो", "फोन मिलाओ", "فون ملاؤ", "کال کرو", "کال لگاؤ", "dial")) return true

        // Voice / Language / Feedback / Standby
        if (containsAny(lower, "voice gender", "female voice", "male voice", "زنانی آواز", "مردانہ آواز", "फीमेल वॉयस", "मेल वॉयस",
                "speak in punjabi", "speak in urdu", "speak in hindi", "speak in english",
                "اردو بولو", "हिंदी बोलो", "پنجابی بولو", "انگلش بولو",
                "feedback", "فیڈ بیک", "फीडबैक", "rate app",
                "sleep", "so jao", "wake up", "jaag jao", "stop listening", "सो जाओ", "जाग जाओ", "سو جاؤ", "جاگ جاؤ")) return true

        // Help / Identity (only explicit assistant help, not "help me understand quantum computing")
        if (lower == "help" || lower == "help me" ||
            containsAny(lower, "who are you", "what can you do", "तुम कौन हो", "आप क्या कर सकते", "मदद करो", "مدد کرو", "کون ہو", "کیا کر سکتے")) return true

        // Authentic JARVIS Superpowers
        if (containsAny(lower,
            "wikipedia", "wiki", "ویکیپیڈیا", "विकिपीडिया", "open app", "ایپ کھولو", "ऐप खोलो",
            "protocol red", "red protocol", "stealth mode", "اسٹیلتھ موڈ", "پروٹوکول ریڈ", "प्रोटोकॉल रेड",
            "brightness", "برائٹنس", "روشنائی", "ब्राइटनेस",
            "selfie", "camera snap", "take a picture", "سیلفی", "تصویر کھینچو", "फोटो खींचो",
            "thermal", "battery health", "حرارت", "تھرمل", "डिवाइस तापमान",
            "ping", "internet speed", "latency", "لیٹنسی", "پنگ", "इंटरनेट स्पीड",
            "morse", "strobe", "مورس کوڈ", "ایس او ایس", "मोर्स कोड",
            "fake call", "rescue call", "ریسکیو کال", "جھوٹی کال", "मीटिंग से निकालो",
            "gps location", "headlines", "news headlines", "breaking news", "خبریں", "تازہ ترین خبر", "ताज़ा ख़बरें",
            "voice memo", "record memo", "میمو ریکارڈ", "وائس میمو", "वॉइस मेमो",
            "whatsapp", "واٹس ایپ", "व्हाट्सएप", "youtube", "یوٹیوب", "यूट्यूब",
            "calendar", "کैलेंडर", "کیلنڈر", "timer", "ٹائمر", "टाइमर",
            "storage", "free ram", "check ram", "ram usage", "free memory", "memory usage", "سٹوریج", "रैम", "स्टोरेज",
            "ip address", "my ip", "آئی پی", "نیٹ ورک آئی پی", "आईपी एड्रेस",
            "persona", "voice style", "good morning", "morning briefing", "صبح بخیر", "शुभ प्रभात",
            "translate", "ترجمہ کرو", "ترجمہ", "अनुवाद",
            "qr code", "کیو آر", "क्यूआर", "dnd", "do not disturb", "focus mode", "ڈو ناٹ ڈسٹرب", "فوکس موڈ", "डू नॉट डिस्टर्ब",
            "polish", "rambler", "define", "meaning of", "مطلب بتاؤ", "کا معنی", "का अर्थ",
            "flip a coin", "toss coin", "toss a coin", "coin flip", "roll a dice", "roll dice", "سکہ اچھالو", "पासा",
            "currency", "convert usd", "کرنسی", "करंसी", "generate password", "create password", "پاس ورڈ", "पासवर्ड",
            "drink water", "water tracker", "hydration", "پانی پی لیا", "पानी पिया",
            "pomodoro", "پومودورو", "पोमोडोरो", "clipboard", "کلپ بورڈ", "क्लिपबोर्ड",
            "split bill", "tip calculator", "calculate tip", "بل تقسیم", "बिल बाटो",
            "box breathing", "سانس کی ورزش", "बॉक्स ब्रीदिंग",
            "summarize text", "tldr", "خلاصہ کرو", "sleep cycle", "نیند کا وقت", "स्लीप साइकिल",
            "siren", "emergency whistle", "سائرن", "सायरन", "diagnostic", "self check", "سسٹم چیک", "डायग्नोस्टिक",
            "remember that", "what do you remember", "recall memory", "recall personal memory", "show personal memories", "memory vault", "personal memory hub", "ذاتی میموری والٹ", "یاد رکھو کہ", "याद रखो कि",
            "read my screen", "read screen", "summarize screen", "اسکرین پڑھو", "स्क्रीन पढ़ो",
            "summarize youtube", "youtube summary", "ویڈیو کا خلاصہ", "वीडियो सारांश",
            "telemetry", "system telemetry", "ٹیلی میٹری", "टेलीमेट्री",
            "copilot", "code architect", "language tutor", "study buddy", "interview coach", "fitness coach", "کوپائلٹ", "कोपायलट",
            "next track", "previous track", "pause music", "play music", "spotify", "اسپاٹیفائی", "स्पॉटिफाई",
            "analyze clipboard", "document qa", "inspect document", "کلپ بورڈ تجزیہ",
            "security vault", "lock audit", "check security", "سیکیورٹی والٹ", "सिक्योरिटी वॉल्ट",
            "daily briefing", "personal briefing", "executive briefing", "ذاتی بریفنگ", "दैनिक ब्रीफिंग",
            "inspect webpage", "inspect url", "inspect link", "ویب انسپکٹر",
            "chat history", "conversation history", "show history", "چیٹ ہسٹری", "پچھلی بات چیت", "चैट हिस्ट्री",
            "website defense", "open defense hub", "defense hub", "master prompt", "command center",
            "ethical security", "ethical hacking mode", "cyber defense", "ایتھیکل سیکیورٹی", "ایتھیکل ہیکنگ", "سائبر ڈیفنس", "एथिकल सिक्योरिटी", "साइबर डिफेंस",
            "attack check", "check website security", "scan my site", "audit website",
            "site down", "website down", "hack हो गया", "hack ho gaya", "website hacked", "ہیک ہو گیا",
            "secure करो", "secure my site", "secure website", "security report", "report बनाओ", "رپورٹ بناؤ",
            "quick mode", "detail mode", "build mode", "termux mode", "auto mode",
            "add master rule", "master rule", "نیا اصول شامل", "नया नियम जोड़ो",
            "privacy audit", "privacy status", "پرائیویسی آڈٹ", "प्राइवेसी ऑडिट"
        )) return true

        if (lower == "stop" || lower == "रुको" || lower == "روکو") return true

        return false
    }

    /**
     * Executes single or multi-step command and returns verified orchestration result.
     */
    suspend fun orchestrateCommand(rawPrompt: String, language: String): OrchestrationResult = withContext(Dispatchers.IO) {
        val cleaned = cleanPrompt(rawPrompt)
        val policyCheck = WebsiteDefenseManager.evaluateSecurityRequest(cleaned, language)
        if (!policyCheck.isAllowed) {
            return@withContext OrchestrationResult(
                spokenConfirmation = policyCheck.refusalMessage,
                displayMessage = "🚫 ${policyCheck.shortBanner}",
                actionType = "ETHICAL_SECURITY_VIOLATION",
                isError = true,
                websiteDefenseEnabled = false,
                commandMode = "AUTO"
            )
        }
        val isHindi = language.lowercase().startsWith("hi") || cleaned.any { it in '\u0900'..'\u097F' }
        val isUrdu = language.lowercase().startsWith("ur") || cleaned.any { it in '\u0600'..'\u06FF' }

        // Check if multi-step compound command
        if (hasCompoundConnectors(cleaned)) {
            val steps = splitCompoundCommand(cleaned)
            if (steps.size > 1) {
                return@withContext executeMultiStep(steps, language, isHindi, isUrdu)
            }
        }

        // Single step execution
        executeSingleCommand(cleaned, language, isHindi, isUrdu)
    }

    private suspend fun executeMultiStep(
        steps: List<String>,
        language: String,
        isHindi: Boolean,
        isUrdu: Boolean
    ): OrchestrationResult {
        val executedTools = mutableListOf<String>()
        val stepResults = mutableListOf<ToolExecutionResult>()
        val spokenParts = mutableListOf<String>()
        val displayParts = mutableListOf<String>()

        var torchState: Boolean? = null
        var voiceGender: String? = null
        var languageCode: String? = null
        var openVideoHub = false
        var openNetflixHub = false
        var openFeedback = false
        var openProductHunter = false
        var huntedProductData: Map<String, Any?> = emptyMap()
        var openDeepResearch = false
        var deepResearchTopic: String? = null
        var openAmoledMap = false
        var openAuraControl = false
        var openAiCam = false
        var openChatHistory = false
        var openPersonalMemory = false
        var copilotPersona: String? = null
        var commandMode: String? = null
        var websiteDefenseEnabled: Boolean? = null
        var openMasterDefenseHub = false
        var stopAllActiveTasks = false
        var openCapCutStudio = false
        var capCutEditPrompt: String? = null
        var launchCapCutApp = false
        var openAccountLogin = false
        var anyError = false

        for (step in steps) {
            val stepCleaned = cleanPrompt(step)
            if (stepCleaned.isBlank()) continue

            val res = executeSingleCommand(stepCleaned, language, isHindi, isUrdu)
            executedTools.addAll(res.executedTools)
            stepResults.addAll(res.stepResults)

            if (res.isError) anyError = true
            if (res.torchState != null) torchState = res.torchState
            if (res.voiceGender != null) voiceGender = res.voiceGender
            if (res.languageCode != null) languageCode = res.languageCode
            if (res.openVideoHub) openVideoHub = true
            if (res.openNetflixHub) openNetflixHub = true
            if (res.openFeedback) openFeedback = true
            if (res.openProductHunter) openProductHunter = true
            if (res.huntedProductData.isNotEmpty()) huntedProductData = res.huntedProductData
            if (res.openDeepResearch) openDeepResearch = true
            if (!res.deepResearchTopic.isNullOrBlank()) deepResearchTopic = res.deepResearchTopic
            if (res.openAmoledMap) openAmoledMap = true
            if (res.openAuraControl) openAuraControl = true
            if (res.openAiCam) openAiCam = true
            if (res.openChatHistory) openChatHistory = true
            if (res.openPersonalMemory) openPersonalMemory = true
            if (res.copilotPersona != null) copilotPersona = res.copilotPersona
            if (res.commandMode != null) commandMode = res.commandMode
            if (res.websiteDefenseEnabled != null) websiteDefenseEnabled = res.websiteDefenseEnabled
            if (res.openMasterDefenseHub) openMasterDefenseHub = true
            if (res.stopAllActiveTasks) stopAllActiveTasks = true
            if (res.openCapCutStudio) openCapCutStudio = true
            if (!res.capCutEditPrompt.isNullOrBlank()) capCutEditPrompt = res.capCutEditPrompt
            if (res.launchCapCutApp) launchCapCutApp = true
            if (res.openAccountLogin) openAccountLogin = true

            spokenParts.add(res.spokenConfirmation)
            displayParts.add(res.displayMessage)
        }

        val connector = if (isHindi) " और फिर " else if (isUrdu) " اور پھر " else " and "
        val unifiedSpoken = spokenParts.joinToString(connector)
        val unifiedDisplay = displayParts.joinToString(" • ")

        return OrchestrationResult(
            spokenConfirmation = unifiedSpoken,
            displayMessage = unifiedDisplay,
            actionType = "MULTI_STEP_TASK",
            isError = anyError,
            executedTools = executedTools,
            stepResults = stepResults,
            torchState = torchState,
            voiceGender = voiceGender,
            languageCode = languageCode,
            openVideoHub = openVideoHub,
            openNetflixHub = openNetflixHub,
            openFeedback = openFeedback,
            openProductHunter = openProductHunter,
            huntedProductData = huntedProductData,
            openDeepResearch = openDeepResearch,
            deepResearchTopic = deepResearchTopic,
            openAmoledMap = openAmoledMap,
            openAuraControl = openAuraControl,
            openAiCam = openAiCam,
            openChatHistory = openChatHistory,
            openPersonalMemory = openPersonalMemory,
            copilotPersona = copilotPersona,
            commandMode = commandMode,
            websiteDefenseEnabled = websiteDefenseEnabled,
            openMasterDefenseHub = openMasterDefenseHub,
            stopAllActiveTasks = stopAllActiveTasks,
            openCapCutStudio = openCapCutStudio,
            capCutEditPrompt = capCutEditPrompt,
            launchCapCutApp = launchCapCutApp,
            openAccountLogin = openAccountLogin
        )
    }

    private suspend fun executeSingleCommand(
        prompt: String,
        language: String,
        isHindi: Boolean,
        isUrdu: Boolean
    ): OrchestrationResult {
        val lower = prompt.lowercase().trim()

        // A. Deep Research
        if (containsAny(lower, "deep research", "ڈیپ ریسرچ", "डीप रिसर्च", "research news", "latest news research")) {
            val extractedTopic = extractDeepResearchTopic(prompt)
            val topicSuffix = if (!extractedTopic.isNullOrBlank()) " ($extractedTopic)" else ""
            val spoken = when {
                isHindi -> if (extractedTopic != null) {
                    "डीप रिसर्च हब खोला जा रहा है और \"$extractedTopic\" पर विस्तृत लाइव रिसर्च शुरू की जा रही है।"
                } else {
                    "डीप रिसर्च हब खोला जा रहा है। लाइव समाचार और तथ्य तैयार किए जा रहे हैं।"
                }
                isUrdu -> if (extractedTopic != null) {
                    "ڈیپ ریسرچ کھولا جا رہا ہے اور \"$extractedTopic\" پر مکمل لائیو تحقیق شروع کی جا رہی ہے۔"
                } else {
                    "ڈیپ ریسرچ ہب کھولا جا رہا ہے، لائیو خبریں اور تحقیق تیار ہو رہی ہے۔"
                }
                else -> if (extractedTopic != null) {
                    "Launching JARVIS Deep Research on \"$extractedTopic\"."
                } else {
                    "Launching JARVIS Deep Research. Live intelligence synthesis active."
                }
            }
            return OrchestrationResult(
                spokenConfirmation = spoken,
                displayMessage = "JARVIS Deep Research Active$topicSuffix",
                actionType = "DEEP_RESEARCH",
                openDeepResearch = true,
                deepResearchTopic = extractedTopic
            )
        }

        // B. AMOLED Vector Map
        if (containsAny(lower, "amoled map", "vector map", "radar map", "नक्शा", "میپ", "نقشہ")) {
            return OrchestrationResult(
                spokenConfirmation = if (isHindi) "AMOLED वेक्टर मैप और वेदर रडार खोला जा रहा है।" else if (isUrdu) "ویکٹر میپ اور ویدر راڈار کھولا جا رہا ہے۔" else "Opening AMOLED Vector Map and Weather Radar.",
                displayMessage = "AMOLED Vector Map Active",
                actionType = "AMOLED_MAP",
                openAmoledMap = true
            )
        }

        // C. Aura Control & Holographic Orb Customization
        if (containsAny(lower, "aura control", "orb customization", "change orb", "ऑर्ब", "آرب", "اورا کنٹرول")) {
            return OrchestrationResult(
                spokenConfirmation = if (isHindi) "ऑरा कंट्रोल पैनल खोला जा रहा है। आप अपने ऑर्ब का रंग, साइज़ और स्टाइल कस्टमाइज़ कर सकते हैं।" else if (isUrdu) "اورا کنٹرول پینل کھولا جا رہا ہے جہاں آپ آرب کا رنگ، سائز اور اسٹائل تبدیل کر سکتے ہیں۔" else "Opening Aura Control panel. Customizing JARVIS holographic presence.",
                displayMessage = "Aura Control Active",
                actionType = "AURA_CONTROL",
                openAuraControl = true
            )
        }

        // D. Neural Lens & Object Camera Scan
        if (containsAny(lower, "neural lens", "camera scan", "स्कैन", "लेंस", "لینز", "کیمرہ اسکین")) {
            return OrchestrationResult(
                spokenConfirmation = if (isHindi) "जार्विस न्यूरल लेंस एक्टिवेट हो रहा है। ऑब्जेक्ट स्कैनिंग शुरू की जा रही है।" else if (isUrdu) "جاروس نیورل لینز فعال ہو رہا ہے۔ کیمرہ اسکیننگ شروع کی جا رہی ہے۔" else "Activating JARVIS Neural Lens. Visual reasoning is now active.",
                displayMessage = "Neural Lens Vision Active",
                actionType = "NEURAL_LENS",
                openAiCam = true
            )
        }

        // D2. CapCut AI Editing Studio
        if (isCapCutEditingRequest(lower)) {
            val shouldLaunch = containsAny(lower, "open capcut", "launch capcut", "کیپ کٹ کھولو", "کیپ کٹ اوپن", "कैपकट खोलो") || lower == "capcut"
            val editGoal = extractCapCutEditPrompt(prompt)
            val spoken = when {
                isHindi -> if (shouldLaunch) {
                    "CapCut AI एडिटिंग स्टूडियो और CapCut ऐप खोला जा रहा है।"
                } else {
                    "CapCut AI एडिटिंग स्टूडियो खोला जा रहा है। आपके लिए पूरा एडिट प्लान तैयार किया जा रहा है।"
                }
                isUrdu -> if (shouldLaunch) {
                    "کیپ کٹ AI ایڈٹنگ اسٹوڈیو اور کیپ کٹ ایپ کھولی جا رہی ہے۔"
                } else {
                    "کیپ کٹ AI ایڈٹنگ اسٹوڈیو کھولا جا رہا ہے۔ آپ کے حکم کے مطابق ایڈٹنگ پلان تیار کیا جا رہا ہے۔"
                }
                else -> if (shouldLaunch) {
                    "Opening CapCut AI Editing Studio and launching CapCut."
                } else {
                    "Opening CapCut AI Editing Studio and preparing your edit blueprint."
                }
            }
            return OrchestrationResult(
                spokenConfirmation = spoken,
                displayMessage = "🎬 CAPCUT AI STUDIO",
                actionType = "CAPCUT_AI_EDIT",
                executedTools = listOf("open_capcut_studio"),
                openCapCutStudio = true,
                capCutEditPrompt = editGoal,
                launchCapCutApp = shouldLaunch
            )
        }

        // D3. Account & Login Center
        if (isAccountLoginRequest(lower)) {
            val spoken = when {
                isHindi -> "जार्विस लॉगिन और अकाउंट सेंटर खोला जा रहा है।"
                isUrdu -> "جاروس لاگ ان اور اکاؤنٹ سینٹر کھولا جا رہا ہے۔"
                else -> "Opening JARVIS Account & Login Center."
            }
            return OrchestrationResult(
                spokenConfirmation = spoken,
                displayMessage = "🔐 ACCOUNT & LOGIN CENTER",
                actionType = "OPEN_ACCOUNT_LOGIN",
                executedTools = listOf("open_account_login"),
                openAccountLogin = true
            )
        }

        // E. Room Chat History Drawer
        if (containsAny(lower, "chat history", "conversation history", "show history", "چیٹ ہسٹری", "پچھلی بات چیت", "चैट हिस्ट्री")) {
            return OrchestrationResult(
                spokenConfirmation = if (isHindi) "आपकी पूरी चैट हिस्ट्री और पिछली बातचीत खोली जा रही है।" else if (isUrdu) "آپ کی مکمل چیٹ ہسٹری اور پچھلی گفتگو کھولی جا رہی ہے۔" else "Opening your full Room-persisted chat history.",
                displayMessage = "ROOM CHAT HISTORY OPENED",
                actionType = "OPEN_CHAT_HISTORY",
                openChatHistory = true
            )
        }

        // F. YouTube Personal JARVIS Features (Priority Routing before generic open/youtube/note)
        if (containsAny(lower, "memory vault", "open memory", "personal memory hub", "ذاتی میموری والٹ")) {
            return OrchestrationResult(
                spokenConfirmation = if (isHindi) "पर्सनल मेमोरी और टेलीमेट्री हब खोला जा रहा है।" else if (isUrdu) "پرسنل میموری والٹ اور ٹیلی میٹری ہب کھولا جا رہا ہے۔" else "Opening Personal Memory Vault and Copilot Hub.",
                displayMessage = "PERSONAL MEMORY HUB",
                actionType = "OPEN_PERSONAL_MEMORY",
                openPersonalMemory = true
            )
        }

        if (containsAny(lower, "remember that", "یاد رکھو کہ", "یاد رکھنا کہ", "याद रखो कि", "save personal memory")) {
            val fact = prompt
                .replaceFirst("(?i)^(remember that|save personal memory|یاد رکھو کہ|یاد رکھنا کہ|یاद रखो कि|याद रखो)[\\s:]*".toRegex(), "")
                .trim()
                .ifBlank { prompt }
            val res = toolManager.superpowersManager.execute("remember_personal_memory", mapOf("content" to fact), language)
            if (res != null) {
                return OrchestrationResult(
                    res.spokenConfirmation,
                    res.displayMessage,
                    res.actionType,
                    executedTools = listOf("remember_personal_memory"),
                    stepResults = listOf(res)
                )
            }
        }

        if (containsAny(lower, "what do you remember", "recall memory", "recall personal memory", "show personal memories", "میرے بارے میں کیا یاد ہے", "ذاتی یادداشت دکھاؤ", "मेरी यादें बताओ")) {
            val res = toolManager.superpowersManager.execute("recall_personal_memory", emptyMap(), language)
            if (res != null) {
                return OrchestrationResult(
                    res.spokenConfirmation,
                    res.displayMessage,
                    res.actionType,
                    executedTools = listOf("recall_personal_memory"),
                    stepResults = listOf(res),
                    openPersonalMemory = true
                )
            }
        }

        if (containsAny(lower, "read my screen", "read screen", "summarize screen", "اسکرین پڑھو", "स्क्रीन पढ़ो")) {
            val res = toolManager.superpowersManager.execute("read_active_screen", emptyMap(), language)
            if (res != null) {
                return OrchestrationResult(
                    res.spokenConfirmation,
                    res.displayMessage,
                    res.actionType,
                    executedTools = listOf("read_active_screen"),
                    stepResults = listOf(res)
                )
            }
        }

        if (containsAny(lower, "summarize youtube", "youtube summary", "ویڈیو کا خلاصہ", "वीडियो सारांश")) {
            val q = prompt.replaceFirst("(?i)(summarize youtube video|summarize youtube|youtube summary|ویڈیو کا خلاصہ|वीडियो सारांश)[\\s:]*".toRegex(), "").trim()
            val res = toolManager.superpowersManager.execute("summarize_youtube_video", mapOf("url" to q, "query" to q), language)
            if (res != null) {
                return OrchestrationResult(
                    res.spokenConfirmation,
                    res.displayMessage,
                    res.actionType,
                    executedTools = listOf("summarize_youtube_video"),
                    stepResults = listOf(res)
                )
            }
        }

        if (containsAny(lower, "telemetry", "system telemetry", "ٹیلی میٹری", "टेलीमेट्री")) {
            val res = toolManager.superpowersManager.execute("system_telemetry_monitor", emptyMap(), language)
            if (res != null) {
                return OrchestrationResult(
                    res.spokenConfirmation,
                    res.displayMessage,
                    res.actionType,
                    executedTools = listOf("system_telemetry_monitor"),
                    stepResults = listOf(res)
                )
            }
        }

        if (containsAny(lower, "copilot", "code architect", "language tutor", "study buddy", "interview coach", "fitness coach", "کوپائلٹ", "कोपायलट")) {
            val persona = when {
                lower.contains("code") || lower.contains("architect") -> "Code Architect"
                lower.contains("language") || lower.contains("tutor") -> "Language Tutor"
                lower.contains("study") -> "Study Buddy"
                lower.contains("interview") -> "Interview Coach"
                lower.contains("fitness") -> "Fitness Coach"
                else -> "JARVIS"
            }
            val res = toolManager.superpowersManager.execute("switch_copilot_persona", mapOf("persona" to persona), language)
            if (res != null) {
                return OrchestrationResult(
                    res.spokenConfirmation,
                    res.displayMessage,
                    res.actionType,
                    executedTools = listOf("switch_copilot_persona"),
                    stepResults = listOf(res),
                    copilotPersona = persona
                )
            }
        }

        if (containsAny(lower, "next track", "previous track", "pause music", "play music", "spotify", "media next", "media pause", "اسپاٹیفائی", "स्पॉटिफाई")) {
            val cmd = when {
                lower.contains("next") || lower.contains("skip") -> "next"
                lower.contains("prev") || lower.contains("back") -> "previous"
                lower.contains("pause") || lower.contains("stop") -> "pause"
                lower.contains("spotify") -> "spotify play"
                else -> "play"
            }
            val res = toolManager.superpowersManager.execute("media_playback_control", mapOf("command" to cmd), language)
            if (res != null) {
                return OrchestrationResult(
                    res.spokenConfirmation,
                    res.displayMessage,
                    res.actionType,
                    executedTools = listOf("media_playback_control"),
                    stepResults = listOf(res)
                )
            }
        }

        if (containsAny(lower, "analyze clipboard", "document qa", "inspect document", "کلپ بورڈ تجزیہ")) {
            val res = toolManager.superpowersManager.execute("analyze_clipboard_document", emptyMap(), language)
            if (res != null) {
                return OrchestrationResult(
                    res.spokenConfirmation,
                    res.displayMessage,
                    res.actionType,
                    executedTools = listOf("analyze_clipboard_document"),
                    stepResults = listOf(res)
                )
            }
        }

        if (containsAny(lower, "security vault", "lock audit", "check security", "سیکیورٹی والٹ", "सिक्योरिटी वॉल्ट")) {
            val res = toolManager.superpowersManager.execute("security_vault_check", emptyMap(), language)
            if (res != null) {
                return OrchestrationResult(
                    res.spokenConfirmation,
                    res.displayMessage,
                    res.actionType,
                    executedTools = listOf("security_vault_check"),
                    stepResults = listOf(res)
                )
            }
        }

        if (containsAny(lower, "daily briefing", "personal briefing", "executive briefing", "ذاتی بریفنگ", "दैनिक ब्रीफिंग")) {
            val res = toolManager.superpowersManager.execute("personal_daily_briefing", emptyMap(), language)
            if (res != null) {
                return OrchestrationResult(
                    res.spokenConfirmation,
                    res.displayMessage,
                    res.actionType,
                    executedTools = listOf("personal_daily_briefing"),
                    stepResults = listOf(res)
                )
            }
        }

        if (containsAny(lower, "inspect webpage", "inspect url", "inspect link", "ویب انسپکٹر")) {
            val res = toolManager.superpowersManager.execute("inspect_web_article", mapOf("url" to prompt), language)
            if (res != null) {
                return OrchestrationResult(
                    res.spokenConfirmation,
                    res.displayMessage,
                    res.actionType,
                    executedTools = listOf("inspect_web_article"),
                    stepResults = listOf(res)
                )
            }
        }

        // G. JARVIS Master Prompt v4.0 Modes & Website Defense Mode
        if (containsAny(lower, "open defense hub", "defense hub", "master prompt", "command center", "ماسٹر پرامپٹ", "डिफेंस हब")) {
            return OrchestrationResult(
                spokenConfirmation = if (isHindi) "जार्विस मास्टर प्रॉम्प्ट और वेबसाइट डिफेंस कमांड सेंटर खोला जा रहा है।" else if (isUrdu) "جاروس ماسٹر پرامپٹ اور ویب سائٹ ڈیفنس کمانڈ سینٹر کھولا جا رہا ہے۔" else "Opening JARVIS Master Prompt v4.0 & Website Defense Command Center.",
                displayMessage = "MASTER PROMPT & DEFENSE HUB OPENED",
                actionType = "OPEN_MASTER_DEFENSE_HUB",
                openMasterDefenseHub = true
            )
        }

        if (containsAny(lower, "website defense on", "ویب سائٹ ڈیفنس آن", "वेबसाइट डिफेंस ऑन", "activate website defense",
                "ethical security", "ethical hacking mode", "cyber defense", "ایتھیکل سیکیورٹی", "ایتھیکل ہیکنگ", "سائبر ڈیفنس", "एथिकल सिक्योरिटी", "साइबर डिफेंस") &&
            !containsAny(lower, "off", "بند", "آف", "बंद", "ऑफ", "deactivate")) {
            val confirm = if (isHindi) "एथिकल सिक्योरिटी व डिफेंस मोड ON हो गया है। यह केवल सुरक्षित जांच और रक्षा के लिए है; दुरुपयोग होने पर यह तुरंत बंद हो जाएगा।" else if (isUrdu) "ایتھیکل سیکیورٹی اور ڈیفنس موڈ آن ہو گیا ہے۔ یہ صرف قانونی تحفظ کے لیے ہے؛ غلط استعمال پر فوراً بند ہو جائے گا۔" else "Ethical Security & Defense Mode ON. Strictly for authorized defense and protection — any misuse triggers instant auto-shutdown."
            return OrchestrationResult(
                spokenConfirmation = confirm,
                displayMessage = "🛡️ ETHICAL SECURITY MODE: ON",
                actionType = "WEBSITE_DEFENSE_TOGGLE",
                websiteDefenseEnabled = true,
                commandMode = "DEFENSE",
                openMasterDefenseHub = true
            )
        }

        if (containsAny(lower, "website defense off", "ویب سائٹ ڈیفنس آف", "वेबसाइट डिफेंस ऑफ", "deactivate website defense", "ethical security off", "ایتھیکل سیکیورٹی بند")) {
            val confirm = if (isHindi) "एथिकल सिक्योरिटी डिफेंस मोड OFF कर दिया गया है।" else if (isUrdu) "ایتھیکل سیکیورٹی ڈیفنس موڈ بند کر دیا گیا ہے۔" else "Ethical Security Defense Mode deactivated. Returning to Auto Master Mode."
            return OrchestrationResult(
                spokenConfirmation = confirm,
                displayMessage = "🛡️ ETHICAL SECURITY MODE: OFF",
                actionType = "WEBSITE_DEFENSE_TOGGLE",
                websiteDefenseEnabled = false,
                commandMode = "AUTO"
            )
        }

        if (containsAny(lower, "attack check", "check website security", "scan my site", "audit website", "سیکیورٹی اسکین", "अटैक चेक")) {
            val res = toolManager.superpowersManager.execute("website_defense_audit", mapOf("url" to prompt), language)
            if (res != null) {
                return OrchestrationResult(
                    res.spokenConfirmation,
                    res.displayMessage,
                    res.actionType,
                    executedTools = listOf("website_defense_audit"),
                    stepResults = listOf(res),
                    websiteDefenseEnabled = true
                )
            }
        }

        if (containsAny(lower, "hack हो गया", "hack ho gaya", "website hacked", "ہیک ہو گیا", "defacement")) {
            val res = toolManager.superpowersManager.execute("website_recovery_guide", mapOf("mode" to "hack", "url" to prompt), language)
            if (res != null) {
                return OrchestrationResult(
                    res.spokenConfirmation,
                    res.displayMessage,
                    res.actionType,
                    executedTools = listOf("website_recovery_guide"),
                    stepResults = listOf(res),
                    websiteDefenseEnabled = true
                )
            }
        }

        if (containsAny(lower, "site down", "website down", "سائٹ ڈاؤن", "साइट डाउन")) {
            val res = toolManager.superpowersManager.execute("website_recovery_guide", mapOf("mode" to "down", "url" to prompt), language)
            if (res != null) {
                return OrchestrationResult(
                    res.spokenConfirmation,
                    res.displayMessage,
                    res.actionType,
                    executedTools = listOf("website_recovery_guide"),
                    stepResults = listOf(res),
                    websiteDefenseEnabled = true
                )
            }
        }

        if (containsAny(lower, "secure करो", "secure my site", "secure website", "ویب سائٹ محفوظ", "वेबसाइट सिक्योर")) {
            val res = toolManager.superpowersManager.execute("website_recovery_guide", mapOf("mode" to "secure", "url" to prompt), language)
            if (res != null) {
                return OrchestrationResult(
                    res.spokenConfirmation,
                    res.displayMessage,
                    res.actionType,
                    executedTools = listOf("website_recovery_guide"),
                    stepResults = listOf(res),
                    websiteDefenseEnabled = true
                )
            }
        }

        if (containsAny(lower, "security report", "report बनाओ", "رپورٹ بناؤ")) {
            val extractedUrl = WebsiteDefenseManager.normalizeUrl(prompt)
            val res = if (extractedUrl.isNotBlank()) {
                toolManager.superpowersManager.execute("website_defense_audit", mapOf("url" to extractedUrl), language)
            } else {
                toolManager.superpowersManager.execute("website_recovery_guide", mapOf("mode" to "secure", "url" to ""), language)
            }
            if (res != null) {
                return OrchestrationResult(
                    res.spokenConfirmation,
                    res.displayMessage,
                    res.actionType,
                    executedTools = listOf("website_defense_audit"),
                    stepResults = listOf(res),
                    openMasterDefenseHub = extractedUrl.isBlank()
                )
            }
        }

        if (containsAny(lower, "quick mode", "detail mode", "build mode", "termux mode", "auto mode", "switch to quick", "switch to detail", "switch to build", "switch to termux")) {
            val targetMode = when {
                lower.contains("quick") -> "QUICK"
                lower.contains("detail") -> "DETAIL"
                lower.contains("build") -> "BUILD"
                lower.contains("termux") -> "TERMUX"
                else -> "AUTO"
            }
            val res = toolManager.superpowersManager.execute("master_command_mode", mapOf("mode" to targetMode), language)
            if (res != null) {
                return OrchestrationResult(
                    res.spokenConfirmation,
                    res.displayMessage,
                    res.actionType,
                    executedTools = listOf("master_command_mode"),
                    stepResults = listOf(res),
                    commandMode = targetMode
                )
            }
        }

        if (containsAny(lower, "add master rule", "master rule", "نیا اصول شامل", "नया नियम जोड़ो")) {
            val ruleText = prompt
                .replaceFirst("(?i)^(add master rule|master rule|نیا اصول شامل کرو|نیا اصول|नया नियम जोड़ो)[\\s:]*".toRegex(), "")
                .trim()
            val res = toolManager.superpowersManager.execute("master_prompt_rule_add", mapOf("rule" to ruleText), language)
            if (res != null) {
                return OrchestrationResult(
                    res.spokenConfirmation,
                    res.displayMessage,
                    res.actionType,
                    executedTools = listOf("master_prompt_rule_add"),
                    stepResults = listOf(res)
                )
            }
        }

        if (containsAny(lower, "privacy audit", "privacy status", "پرائیویسی آڈٹ", "प्राइवेसी ऑडिट")) {
            val res = toolManager.superpowersManager.execute("privacy_local_lockdown", emptyMap(), language)
            if (res != null) {
                return OrchestrationResult(
                    res.spokenConfirmation,
                    res.displayMessage,
                    res.actionType,
                    executedTools = listOf("privacy_local_lockdown"),
                    stepResults = listOf(res)
                )
            }
        }

        if (lower == "stop" || lower == "रुको" || lower == "روکو") {
            toolManager.termuxManager.stopPythonApp()
            val stopMsg = if (isHindi) "ठीक है — सभी सक्रिय कार्य और आउटपुट तुरंत रोक दिए गए हैं।" else if (isUrdu) "ٹھیک ہے — تمام فعال کام فوری روک دیے گئے ہیں۔" else "Confirmed — stopping all active output and background tasks immediately."
            return OrchestrationResult(
                spokenConfirmation = stopMsg,
                displayMessage = "🔴 STOP MODE ENGAGED",
                actionType = "STOP_ALL",
                stopAllActiveTasks = true
            )
        }

        // 1. Flashlight / Torch
        if (containsAny(lower, "torch", "flashlight", "टॉर्च", "ٹارچ", "लाइट", "फ्लैशलाइट", "चराग")) {
            val isOff = containsAny(lower, "off", "band", "बंद", "روکو", "بند")
            val enable = !isOff
            val toolRes = toolManager.toggleFlashlight(enable, language)
            return OrchestrationResult(
                spokenConfirmation = toolRes.spokenConfirmation,
                displayMessage = toolRes.displayMessage,
                actionType = "DEVICE_CONTROL",
                isError = toolRes.isError,
                executedTools = listOf("toggle_flashlight"),
                stepResults = listOf(toolRes),
                torchState = enable
            )
        }

        // 2. Battery & Device Status
        if (containsAny(lower, "battery", "बैटरी", "بیٹری", "चार्जिंग", "charging", "device status")) {
            val toolRes = toolManager.getBatteryStatus(language)
            return OrchestrationResult(
                spokenConfirmation = toolRes.spokenConfirmation,
                displayMessage = toolRes.displayMessage,
                actionType = "DEVICE_STATUS",
                executedTools = listOf("get_battery_status"),
                stepResults = listOf(toolRes)
            )
        }

        // 3. Volume Adjustment
        if (containsAny(lower, "volume", "आवाज", "आवाज़", "वॉल्यूम", "آواز", "والیوم", "mute", "unmute")) {
            val direction = when {
                containsAny(lower, "up", "बढ़ा", "increase", "raise", "تیز", "زیادہ") -> "up"
                containsAny(lower, "down", "कम", "decrease", "lower", "آہستہ", "کم") -> "down"
                containsAny(lower, "mute", "म्यूट", "میوٹ", "silent") -> "mute"
                else -> "up"
            }
            val toolRes = toolManager.adjustVolume(direction, language)
            return OrchestrationResult(
                spokenConfirmation = toolRes.spokenConfirmation,
                displayMessage = toolRes.displayMessage,
                actionType = "DEVICE_CONTROL",
                executedTools = listOf("adjust_volume"),
                stepResults = listOf(toolRes)
            )
        }

        // 4. Wi-Fi / Bluetooth / System Settings
        if (containsAny(lower, "wifi", "wi-fi", "وائی فائی", "वाईफाई")) {
            val toolRes = toolManager.openDeviceSetting("wifi", language)
            return OrchestrationResult(
                spokenConfirmation = toolRes.spokenConfirmation,
                displayMessage = toolRes.displayMessage,
                actionType = "DEVICE_CONTROL",
                executedTools = listOf("open_wifi_settings"),
                stepResults = listOf(toolRes)
            )
        }

        if (containsAny(lower, "bluetooth", "بلوٹوتھ", "ब्लूटूथ")) {
            val toolRes = toolManager.openDeviceSetting("bluetooth", language)
            return OrchestrationResult(
                spokenConfirmation = toolRes.spokenConfirmation,
                displayMessage = toolRes.displayMessage,
                actionType = "DEVICE_CONTROL",
                executedTools = listOf("open_bluetooth_settings"),
                stepResults = listOf(toolRes)
            )
        }

        if (containsAny(lower, "settings", "सेटिंग्स", "سیٹنگز") && !lower.contains("wifi") && !lower.contains("bluetooth")) {
            val toolRes = toolManager.openDeviceSetting("settings", language)
            return OrchestrationResult(
                spokenConfirmation = toolRes.spokenConfirmation,
                displayMessage = toolRes.displayMessage,
                actionType = "DEVICE_CONTROL",
                executedTools = listOf("open_device_setting"),
                stepResults = listOf(toolRes)
            )
        }

        // 4b. AI Product Hunter & Web Shopping Navigator (Direct store navigation & product discovery)
        if (containsAny(lower,
            "product", "پروڈکٹ", "پروڈکٹس", "ڈھونڈ", "ڈھونڈو", "تلاش کرو", "خریدنا ہے", "سستا", "سستی", "سستے",
            "ایمازون", "دراز", "علی ایکسپریس", "شاپنگ", "مارکیٹ", "ویب سائٹ سے", "ویب سائٹ پر لے جاؤ", "ویب سائٹ پر",
            "amazon", "daraz", "aliexpress", "shopping", "shop for", "find product", "search product", "find me a", "find me ", "buy ", "price of",
            "प्रोडक्ट", "खोजो", "सस्ता", "अमेज़न", "शॉपिंग", "दुकान", "खरीदना", "वेबसाइट पर ले जाओ"
        ) && !lower.contains("netflix") && !lower.contains("youtube") && !lower.contains("video")) {

            val targetStore = when {
                containsAny(lower, "daraz", "دراز") -> "Daraz"
                containsAny(lower, "amazon", "ایمازون", "अमेज़न") -> "Amazon"
                containsAny(lower, "aliexpress", "علی ایکسپریس") -> "AliExpress"
                containsAny(lower, "ebay", "ای بے") -> "eBay"
                containsAny(lower, "walmart", "وال مارٹ") -> "Walmart"
                containsAny(lower, "google shopping", "گوگل شاپنگ") -> "Google Shopping"
                else -> ""
            }

            var cleanProduct = prompt
                .replaceFirst("(?i)(hey jarvis|ok jarvis|jarvis|सुनो जार्विस|जारوس|جاوید)[,\\s:]*".toRegex(), "")
                .replaceFirst("(?i)(find me a|find me|search product|search for|look for|buy on|buy|shop for|find deals on|best price for|price of)[\\s:]*".toRegex(), "")
                .replaceFirst("(?i)(مجھے|کوئی|اس طرح کا|پروڈکٹ|کسی ویب سائٹ سے|ویب سائٹ سے|ڈھونڈ کے دو|ڈھونڈو|تلاش کرو|خریدنا ہے|پر لے جاؤ|اور اس کی ویب سائٹ پر لے جاؤ|ویب سائٹ پر لے جاؤ|سستا|سستے|سستی|دراز سے|ایمازون سے|علی ایکسپریس سے)[\\s:]*".toRegex(), "")
                .replaceFirst("(?i)(प्रोडक्ट|ढूंढो|खोजो|खरीदना है|वेबसाइट से|वेबसाइट पर ले जाओ|सस्ता|सस्ते)[\\s:]*".toRegex(), "")
                .replaceFirst("(?i)(on amazon|on daraz|on aliexpress|on ebay|on walmart|per daraz|per amazon|دراز پر|ایمازون پر|علی ایکسپریس پر|ویب سائٹ پر|ویب سائٹ سے)[\\s:]*".toRegex(), "")
                .trim()

            if (cleanProduct.isBlank() || cleanProduct.length < 2) {
                cleanProduct = prompt.replaceFirst("(?i)(find|search|ڈھونڈو|تلاش کرو)[\\s:]*".toRegex(), "").trim()
            }
            if (cleanProduct.isBlank()) {
                cleanProduct = "Smart Gadgets"
            }

            val toolRes = toolManager.executeTool(
                "search_and_navigate_product",
                mapOf(
                    "product" to cleanProduct,
                    "website" to targetStore,
                    "navigate" to true
                ),
                language
            )

            return OrchestrationResult(
                spokenConfirmation = toolRes.spokenConfirmation,
                displayMessage = toolRes.displayMessage,
                actionType = "PRODUCT_HUNTED",
                executedTools = listOf("search_and_navigate_product"),
                stepResults = listOf(toolRes),
                openProductHunter = true,
                huntedProductData = toolRes.data
            )
        }

        // 5. Netflix Hub, Search, Recommendation, Open
        if (containsAny(lower, "netflix", "नेटफ्लिक्स", "نیٹ فلکس")) {
            return when {
                containsAny(lower, "hub", "हब", "catalog", "browse") -> {
                    val toolRes = toolManager.executeTool("open_netflix_hub", emptyMap(), language)
                    OrchestrationResult(
                        spokenConfirmation = toolRes.spokenConfirmation,
                        displayMessage = toolRes.displayMessage,
                        actionType = "OPEN_NETFLIX_HUB",
                        executedTools = listOf("open_netflix_hub"),
                        openNetflixHub = true
                    )
                }
                containsAny(lower, "recommend", "suggest", "what to watch", "सुझाव", "کون سی فلم") -> {
                    val genre = if (lower.contains("action")) "action" else if (lower.contains("sci")) "sci-fi" else "popular"
                    val toolRes = toolManager.recommendNetflixTitles(genre, language)
                    OrchestrationResult(
                        spokenConfirmation = toolRes.spokenConfirmation,
                        displayMessage = toolRes.displayMessage,
                        actionType = "RECOMMENDATION",
                        executedTools = listOf("recommend_netflix")
                    )
                }
                containsAny(lower, "search", "सर्च", "खोजो", "تلاش") -> {
                    val q = prompt.replaceFirst("(?i)(netflix per|on netflix|नेटफ्लिक्स पर|نیٹ فلکس پر|search for|search|سर्च करो|खोजो|تلاش کرو)\\s*".toRegex(), "").trim()
                    val toolRes = toolManager.performNetflixSearch(q.ifBlank { "trending" }, language)
                    OrchestrationResult(
                        spokenConfirmation = toolRes.spokenConfirmation,
                        displayMessage = toolRes.displayMessage,
                        actionType = "SEARCH",
                        executedTools = listOf("search_netflix")
                    )
                }
                else -> {
                    val toolRes = toolManager.performLaunchNetflix(language)
                    OrchestrationResult(
                        spokenConfirmation = toolRes.spokenConfirmation,
                        displayMessage = toolRes.displayMessage,
                        actionType = "APP_LAUNCH",
                        executedTools = listOf("open_netflix")
                    )
                }
            }
        }

        // 6. Video Hub & Reels
        if (containsAny(lower, "video hub", "ویڈیو ہب", "वीडियो हब", "reels", "ریلس", "रील्स")) {
            val toolRes = toolManager.executeTool("open_video_hub", emptyMap(), language)
            return OrchestrationResult(
                spokenConfirmation = toolRes.spokenConfirmation,
                displayMessage = toolRes.displayMessage,
                actionType = "OPEN_VIDEO_HUB",
                executedTools = listOf("open_video_hub"),
                openVideoHub = true
            )
        }

        if (containsAny(lower, "scroll down", "next video", "अगला वीडियो", "نیچے کرو", "اگلی ویڈیو")) {
            val toolRes = toolManager.executeTool("scroll_video", mapOf("direction" to "down"), language)
            return OrchestrationResult(
                spokenConfirmation = toolRes.spokenConfirmation,
                displayMessage = toolRes.displayMessage,
                actionType = "SCROLL_VIDEO",
                executedTools = listOf("scroll_video")
            )
        }

        // 7. Notes: Save & Read
        if (containsAny(lower, "read notes", "show notes", "मेरे नोट्स", "नोट्स पढ़ो", "نوٹس پڑھو", "read my notes")) {
            val toolRes = toolManager.executeTool("read_notes", emptyMap(), language)
            return OrchestrationResult(
                spokenConfirmation = toolRes.spokenConfirmation,
                displayMessage = toolRes.displayMessage,
                actionType = "READ_NOTES",
                executedTools = listOf("read_notes")
            )
        }

        if (containsAny(lower, "create a note", "create note", "take note", "save note", "note down", "नोट लिखो", "नोट बनाओ", "याद रखना", "نوٹ لکھو")) {
            val content = prompt.replaceFirst("(?i)(create a note|create note|take note|save note|note down|नोट लिखो|नोट बनाओ|याद रखना|نوٹ لکھو)[\\s:]*".toRegex(), "").trim()
            val finalContent = content.ifBlank { "Important reminder" }
            val toolRes = toolManager.executeTool("create_note", mapOf("content" to finalContent), language)
            return OrchestrationResult(
                spokenConfirmation = toolRes.spokenConfirmation,
                displayMessage = toolRes.displayMessage,
                actionType = "NOTE_SAVED",
                executedTools = listOf("create_note")
            )
        }

        // 8. Reminders & Timers
        if (containsAny(lower, "remind me", "reminder", "alarm", "अलार्म", "रिमाइंडर", "याद दिलाना", "یاد دہانی")) {
            val minutes = extractMinutes(lower)
            val title = extractReminderTitle(prompt)
            scheduleExactAlarm(title, minutes)
            val spoken = if (isHindi) {
                "$minutes मिनट में '$title' का अलार्म/रिमाइंडर सेट कर दिया गया है।"
            } else if (isUrdu) {
                "$minutes منٹ میں '$title' کی یاد دہانی اور الارم لگا دیا گیا ہے۔"
            } else {
                "Alarm reminder set for '$title' in $minutes minutes."
            }
            return OrchestrationResult(
                spokenConfirmation = spoken,
                displayMessage = "⏰ Reminder: \"$title\" in $minutes min",
                actionType = "REMINDER_SET",
                executedTools = listOf("create_reminder")
            )
        }

        // 9. Calculator & Math
        if (lower.startsWith("calculate ") || containsAny(lower, "हिसाब करो", "जोड़ो", "गुणा करो", "کैलकुलेट") || isMathExpression(prompt)) {
            val expr = prompt.replaceFirst("(?i)(calculate|हिसाब करो|जोड़ो|गुणा करो|कैलकुलेट)[\\s:]*".toRegex(), "").trim()
            val finalExpr = expr.ifBlank { "0" }
            val toolRes = toolManager.executeTool("calculate", mapOf("expression" to finalExpr), language)
            return OrchestrationResult(
                spokenConfirmation = toolRes.spokenConfirmation,
                displayMessage = toolRes.displayMessage,
                actionType = "CALCULATION",
                executedTools = listOf("calculate")
            )
        }

        // 10. Time & Date
        if (containsAny(lower, "current time", "what time", "समय क्या हुआ", "टाइम क्या है", "وقت کیا ہوا", "ٹائم")) {
            val toolRes = toolManager.executeTool("get_current_time", emptyMap(), language)
            return OrchestrationResult(
                spokenConfirmation = toolRes.spokenConfirmation,
                displayMessage = toolRes.displayMessage,
                actionType = "TIME",
                executedTools = listOf("get_current_time")
            )
        }

        if (containsAny(lower, "current date", "what is the date", "today's date", "तारीख क्या है", "आज की तारीख", "تاریخ کیا ہے")) {
            val toolRes = toolManager.executeTool("get_current_date", emptyMap(), language)
            return OrchestrationResult(
                spokenConfirmation = toolRes.spokenConfirmation,
                displayMessage = toolRes.displayMessage,
                actionType = "DATE",
                executedTools = listOf("get_current_date")
            )
        }

        // 11. Weather & Location
        if (containsAny(lower, "weather", "मौसम", "موسم")) {
            val city = if (lower.contains(" in ")) prompt.substringAfter(" in ").trim() else if (isHindi) "आपके स्थान" else "your location"
            val toolRes = toolManager.executeTool("get_weather", mapOf("city" to city), language)
            return OrchestrationResult(
                spokenConfirmation = toolRes.spokenConfirmation,
                displayMessage = toolRes.displayMessage,
                actionType = "WEATHER",
                executedTools = listOf("get_weather")
            )
        }

        if (containsAny(lower, "location", "मेरी लोकेशन", "میری لوکیشن", "where am i")) {
            val toolRes = toolManager.executeTool("get_location", emptyMap(), language)
            return OrchestrationResult(
                spokenConfirmation = toolRes.spokenConfirmation,
                displayMessage = toolRes.displayMessage,
                actionType = "LOCATION",
                executedTools = listOf("get_location")
            )
        }

        // 12. App Launching (YouTube, WhatsApp, Camera, Settings, Maps, Chrome, etc.)
        if (lower.startsWith("open ") || lower.startsWith("launch ") ||
            containsAny(lower, "खोलो", "खोल दो", "चलाओ", "کھولو", "کھول دو", "اوپن کر", "اوپن کرو")) {
            val rawApp = prompt.replaceFirst("(?i)^(open|launch)\\s+".toRegex(), "")
                .replaceFirst("(?i)\\s*(खोलो|खोल दो|चलाओ|کھولو|کھول دو|اوپن کر دو|اوپن کرو|app open kar do)$".toRegex(), "")
                .trim()
            val toolRes = toolManager.executeTool("open_any_app", mapOf("app_name" to rawApp), language)
            return OrchestrationResult(
                spokenConfirmation = toolRes.spokenConfirmation,
                displayMessage = toolRes.displayMessage,
                actionType = "APP_LAUNCH",
                isError = toolRes.isError,
                executedTools = listOf("open_any_app")
            )
        }

        // 13. In-App Search (YouTube / Google)
        if (containsAny(lower, "youtube", "यूट्यूब", "یوٹیوب") && containsAny(lower, "search", "सर्च", "खोजो", "سرچ", "تلاش")) {
            val q = prompt.replaceFirst("(?i)(यूट्यूब पर|یوٹیوب پر|on youtube|youtube per)\\s*".toRegex(), "")
                .replaceFirst("(?i)(सर्च करो|सर्च|खोजो|search for|search|تلاش کرو|سرچ کرو|سرچ)\\s*".toRegex(), "")
                .trim()
            val toolRes = toolManager.executeTool("search_in_app", mapOf("app_name" to "youtube", "query" to q.ifBlank { "trending" }), language)
            return OrchestrationResult(
                spokenConfirmation = toolRes.spokenConfirmation,
                displayMessage = toolRes.displayMessage,
                actionType = "SEARCH",
                executedTools = listOf("search_in_app")
            )
        }

        // 14. Calling / Contact
        if (lower.startsWith("call ") || containsAny(lower, "कॉल लगाओ", "कॉल करो", "فون ملاؤ", "کال کرو", "کال لگاؤ")) {
            val name = prompt.replaceFirst("(?i)^(call|make a call to)\\s+".toRegex(), "")
                .replaceFirst("(?i)\\s*(को)?\\s*(कॉल लगाओ|कॉल करो|फोन मिलाओ|کال لگاؤ|کال کرو)$".toRegex(), "")
                .trim()
            val toolRes = toolManager.executeTool("call_contact", mapOf("name" to name), language)
            return OrchestrationResult(
                spokenConfirmation = toolRes.spokenConfirmation,
                displayMessage = toolRes.displayMessage,
                actionType = "CALL",
                executedTools = listOf("call_contact")
            )
        }

        // 15. Voice Gender Switch
        if (containsAny(lower, "female voice", "زنانی آواز", "फीमेल वॉयस", "लड़की की आवाज")) {
            val toolRes = toolManager.executeTool("set_voice_gender", mapOf("gender" to "female"), language)
            return OrchestrationResult(
                spokenConfirmation = toolRes.spokenConfirmation,
                displayMessage = toolRes.displayMessage,
                actionType = "VOICE_GENDER_CHANGED",
                executedTools = listOf("set_voice_gender"),
                voiceGender = "FEMALE"
            )
        }
        if (containsAny(lower, "male voice", "مردانہ آواز", "मेल वॉयस", "लड़के की आवाज")) {
            val toolRes = toolManager.executeTool("set_voice_gender", mapOf("gender" to "male"), language)
            return OrchestrationResult(
                spokenConfirmation = toolRes.spokenConfirmation,
                displayMessage = toolRes.displayMessage,
                actionType = "VOICE_GENDER_CHANGED",
                executedTools = listOf("set_voice_gender"),
                voiceGender = "MALE"
            )
        }

        // 16. Language Switch
        if (containsAny(lower, "speak in punjabi", "پنجابی بولو", "पंजाबी बोलो")) {
            val toolRes = toolManager.executeTool("set_language", mapOf("language" to "pa"), language)
            return OrchestrationResult(toolRes.spokenConfirmation, toolRes.displayMessage, "LANGUAGE_CHANGED", languageCode = "pa")
        }
        if (containsAny(lower, "speak in urdu", "اردو بولو", "उर्दू बोलो")) {
            val toolRes = toolManager.executeTool("set_language", mapOf("language" to "ur"), language)
            return OrchestrationResult(toolRes.spokenConfirmation, toolRes.displayMessage, "LANGUAGE_CHANGED", languageCode = "ur")
        }
        if (containsAny(lower, "speak in hindi", "हिंदी बोलो", "ہندی بولو")) {
            val toolRes = toolManager.executeTool("set_language", mapOf("language" to "hi"), language)
            return OrchestrationResult(toolRes.spokenConfirmation, toolRes.displayMessage, "LANGUAGE_CHANGED", languageCode = "hi")
        }
        if (containsAny(lower, "speak in english", "انگلش بولو", "अंग्रेजी बोलो")) {
            val toolRes = toolManager.executeTool("set_language", mapOf("language" to "en"), language)
            return OrchestrationResult(toolRes.spokenConfirmation, toolRes.displayMessage, "LANGUAGE_CHANGED", languageCode = "en")
        }

        // 17. Feedback
        if (containsAny(lower, "feedback", "فیڈ بیک", "رائے", "فीडबैक", "प्रतिक्रिया", "rating", "rate app")) {
            val toolRes = toolManager.executeTool("open_feedback", emptyMap(), language)
            return OrchestrationResult(toolRes.spokenConfirmation, toolRes.displayMessage, "OPEN_FEEDBACK", openFeedback = true)
        }

        // 18. Standby / Sleep / Wake up
        if (containsAny(lower, "sleep", "so jao", "सो जाओ", "سو جاؤ", "stop listening")) {
            val spoken = if (isHindi) "स्टैंडबाय मोड सक्रिय। जब भी ज़रूरत हो, टैप करें या 'Hey Jarvis' बोलें।" else "Standby mode activated. Tap the reactor or say 'Hey Jarvis' whenever you need me."
            return OrchestrationResult(spoken, "STANDBY", "STANDBY")
        }
        if (containsAny(lower, "wake up", "jaag jao", "जाग जाओ", "جاگ جاؤ")) {
            val spoken = if (isHindi) "सभी सिस्टम ऑनलाइन हैं। जार्विस तैयार है।" else "All systems online. JARVIS is ready for your orders, sir."
            return OrchestrationResult(spoken, "ONLINE", "ONLINE")
        }

        // 19. Identity & Capabilities (Smart Offline Assistant Fallback)
        if (lower == "help" || lower == "help me" ||
            containsAny(lower, "who are you", "what can you do", "तुम कौन हो", "आप क्या कर सकते", "मदद करो", "مدد کرو", "کون ہو", "کیا کر سکتے")) {
            val spoken = if (isHindi) {
                "मैं जार्विस (JARVIS) हूँ — आपका स्वायत्त एआई पर्सनल असिस्टेंट। मैं ऐप्स खोल सकता हूँ, टॉर्च ऑन/ऑफ कर सकता हूँ, अलार्म और रिमाइंडर लगा सकता हूँ, नोट्स लिख सकता हूँ, वॉल्यूम नियंत्रित कर सकता हूँ और आपके आदेशों का पालन कर सकता हूँ।"
            } else if (isUrdu) {
                "میں جاروس ہوں — آپ کا خودمختار پرسنل اے آئی اسسٹنٹ۔ میں ایپس کھول سکتا ہوں، ٹارچ کنٹرول کر سکتا ہوں، الارم اور نوٹس محفوظ کر سکتا ہوں، اور مکمل وائس احکامات انجام دے سکتا ہوں۔"
            } else {
                "I am JARVIS — your Autonomous AI Personal Assistant Mark VII. I can control device hardware like the flashlight and volume, open applications, search media, schedule alarms, save notes, and execute complex multi-step tasks."
            }
            return OrchestrationResult(spoken, "JARVIS Core Capabilities", "CAPABILITIES")
        }

        // 20. 30 Cutting-Edge AI Superpower Tools Routing
        val superpowerResult = routeSuperpowerCommand(lower, prompt, language)
        if (superpowerResult != null) {
            return superpowerResult
        }

        // Fallback for general queries without API key
        val genericReply = if (isHindi) {
            "जार्विस ने आपका आदेश प्राप्त कर लिया है: '$prompt'।"
        } else if (isUrdu) {
            "جاروس نے آپ کا پیغام وصول کر لیا ہے: '$prompt'۔"
        } else {
            "I have acknowledged your command: '$prompt'."
        }
        return OrchestrationResult(genericReply, "Command Acknowledged", "ACKNOWLEDGED")
    }

    private fun scheduleExactAlarm(title: String, minutes: Int) {
        val triggerTime = System.currentTimeMillis() + (minutes * 60 * 1000L)
        val reminderId = System.currentTimeMillis()

        // Insert into Room DB
        kotlinx.coroutines.CoroutineScope(Dispatchers.IO).launch {
            try {
                db.reminderDao().insertReminder(
                    ReminderEntity(
                        id = 0,
                        title = title,
                        triggerTime = triggerTime,
                        isCompleted = false
                    )
                )
            } catch (e: Exception) {
                Log.w(tag, "Failed to save reminder: ${e.message}")
            }
        }

        // Schedule AlarmManager
        try {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager
            val intent = Intent(context, JarvisAlarmReceiver::class.java).apply {
                putExtra(JarvisAlarmReceiver.EXTRA_REMINDER_ID, reminderId)
                putExtra(JarvisAlarmReceiver.EXTRA_TITLE, title)
            }
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                reminderId.toInt(),
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            if (alarmManager != null) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent)
                } else {
                    alarmManager.setExact(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent)
                }
            }
        } catch (e: Exception) {
            Log.e(tag, "Alarm scheduling error: ${e.message}", e)
        }
    }

    private fun extractHour(lower: String): Int {
        val timeRegex = "(\\d{1,2})[:.](\\d{2})".toRegex()
        val match = timeRegex.find(lower)
        if (match != null) {
            val h = match.groupValues[1].toIntOrNull() ?: 7
            val isPm = lower.contains("pm") || lower.contains("شام")
            return if (isPm && h < 12) h + 12 else h
        }
        val hourRegex = "(\\d{1,2})\\s*(am|pm|بجے|बजे)".toRegex()
        val hMatch = hourRegex.find(lower)
        if (hMatch != null) {
            val h = hMatch.groupValues[1].toIntOrNull() ?: 7
            val isPm = lower.contains("pm") || lower.contains("شام")
            return if (isPm && h < 12) h + 12 else h
        }
        return 7
    }

    private fun extractMinutes(lower: String): Int {
        // e.g. "in 5 minutes", "10 minute baad", "10 min"
        val regex = "(\\d+)\\s*(min|minute|मिनट|منٹ)".toRegex()
        val match = regex.find(lower)
        if (match != null) {
            return match.groupValues[1].toIntOrNull()?.coerceAtLeast(1) ?: 5
        }
        return 5
    }

    private fun extractReminderTitle(prompt: String): String {
        return prompt.replaceFirst("(?i)(remind me to|set reminder for|remind me in \\d+ minutes to|अलार्म लगाओ|रिमाइंडर लगाओ|याद दिलाना|یاد دہانی)[\\s:]*".toRegex(), "")
            .replaceFirst("(?i)(\\d+\\s*(minute|min|मिनट|منٹ)\\s*(baad|बाद|بعد)?)\\s*".toRegex(), "")
            .trim()
            .ifBlank { "Task Reminder" }
    }

    private fun isMathExpression(prompt: String): Boolean {
        val trimmed = prompt.trim()
        val mathChars = trimmed.filter { it in "0123456789+-*/().^ " }
        return mathChars.length == trimmed.length && trimmed.any { it in "+-*/" } && trimmed.any { it.isDigit() }
    }

    private fun hasCompoundConnectors(prompt: String): Boolean {
        val lower = prompt.lowercase()
        return containsAny(lower, " and then ", " then ", " और फिर ", " اور پھر ", " aur phr ", " aur phir ", " के बाद ", " and also ", " te pher ")
    }

    private fun splitCompoundCommand(prompt: String): List<String> {
        val splitRegex = "(?i)\\s*(and then|aur phr|aur phir|اور پھر|और फिर|then|के बाद|te pher|\\band\\b|\\baur\\b|\\bاور\\b|\\bऔर\\b)\\s*".toRegex()
        return prompt.split(splitRegex).map { it.trim() }.filter { it.isNotBlank() }
    }

    private fun cleanPrompt(prompt: String): String {
        return prompt.trim()
            .replaceFirst("(?i)^(hey\\s+jarvis|ok\\s+jarvis|jarvis|hello\\s+jarvis|सुनो\\s+जार्विस|जार्विस|او\\s+جاوید|جاویز|جاوید|جاروس|hey|hello|hi)[,\\s:]*".toRegex(), "")
            .trim()
    }

    internal fun extractDeepResearchTopic(prompt: String): String? {
        var cleaned = cleanPrompt(prompt)
            .replace("(?i)(latest news research|research news|deep research|डीप रिसर्च|ڈیپ ریسرچ)".toRegex(), " ")
            .replace("(?i)(open|launch|start|please|karo|kardo|kar do|batao|bataiye|khole|kholo|खोलो|करो|कीजिए|बताओ|کھولو|کرو|بتاؤ|شروع کرو)".toRegex(), " ")
            .replace("(?i)(\\babout\\b|\\bon\\b|\\bfor\\b|\\bof\\b|\\bregarding\\b|\\bper\\b|\\bpar\\b|ke bare mein|ke baare mein|کے بارے میں|کے متعلق|پر|के बारे में|पर)".toRegex(), " ")
            .replace("[,:;?!।۔]+".toRegex(), " ")
            .replace("\\s+".toRegex(), " ")
            .trim()
        // If only tiny filler words remain, return null so UI opens ready for user input
        if (cleaned.length < 2) return null
        return cleaned
    }

    private fun isCapCutEditingRequest(lower: String): Boolean {
        return containsAny(
            lower,
            "capcut", "cap cut", "کیپ کٹ", "कैपकट",
            "ایڈٹنگ", "ویڈیو ایڈٹ", "فوٹو ایڈٹ",
            "edit video", "video edit", "video editing", "edit my video", "edit reel",
            "photo edit", "edit photo", "color grade", "velocity edit", "reels edit",
            "cinematic edit", "slow mo edit",
            "वीडियो एडिट", "फोटो एडिट", "रील्स एडिट", "एडिटिंग"
        )
    }

    private fun isAccountLoginRequest(lower: String): Boolean {
        return containsAny(
            lower,
            "open login", "login system", "account center", "account login",
            "switch account", "account settings", "sign out", "pin lock",
            "لاگ ان", "اکاؤنٹ کھولو", "اکاؤنٹ بدلو", "اکاؤنٹ سیٹنگ",
            "लॉगिन", "अकाउंट सेंटर"
        )
    }

    internal fun extractCapCutEditPrompt(prompt: String): String? {
        val cleaned = cleanPrompt(prompt)
            .replace("(?i)^(open|launch|start)\\s+(capcut|cap cut)\\s*".toRegex(), "")
            .replace("(?i)^(کیپ کٹ کھولو|کیپ کٹ اوپن|कैपकट खोलो)\\s*".toRegex(), "")
            .trim()
        return cleaned.takeIf { it.length >= 4 }
    }

    private fun containsAny(text: String, vararg targets: String): Boolean {
        for (target in targets) {
            if (target.isEmpty()) continue
            val isPureAscii = target.all { it.code < 128 }
            if (isPureAscii) {
                val core = target.trim()
                if (core.isEmpty()) continue
                val regex = Regex("(?<![a-zA-Z0-9])${Regex.escape(core)}(?![a-zA-Z0-9])", RegexOption.IGNORE_CASE)
                if (regex.containsMatchIn(text)) return true
            } else {
                if (text.contains(target, ignoreCase = true)) return true
            }
        }
        return false
    }

    private suspend fun routeSuperpowerCommand(
        lower: String,
        prompt: String,
        language: String
    ): OrchestrationResult? {
        val spManager = toolManager.superpowersManager

        // 1. Wikipedia Instant Research
        if (containsAny(lower, "wikipedia", "wiki", "ویکیپیڈیا", "विकिपीडिया")) {
            val topic = prompt.replace("(?i)(search|on|wikipedia|wiki|ویکیپیڈیا|विकिपीडिया|پہ|تلاش|کے بارے میں)".toRegex(), "").trim().ifBlank { "Albert Einstein" }
            val res = spManager.execute("wikipedia_search", mapOf("query" to topic), language)
            if (res != null) return OrchestrationResult(res.spokenConfirmation, res.displayMessage, res.actionType, executedTools = listOf("wikipedia_search"), stepResults = listOf(res))
        }

        // 2. Launch Any App by Name
        if (lower.startsWith("open app ") || lower.startsWith("launch ") || containsAny(lower, "ایپ کھولو", "ऐप खोलो")) {
            val app = prompt.replace("(?i)(open app|launch|ایپ کھولو|ऐप खोलो|کھولو)".toRegex(), "").trim().ifBlank { "WhatsApp" }
            val res = spManager.execute("launch_app", mapOf("app_name" to app), language)
            if (res != null) return OrchestrationResult(res.spokenConfirmation, res.displayMessage, res.actionType, executedTools = listOf("launch_app"), stepResults = listOf(res))
        }

        // 3. Iron Man Protocol Red / Stealth Mode
        if (containsAny(lower, "protocol red", "red protocol", "stealth mode", "پروٹوکول ریڈ", "اسٹیلتھ موڈ", "प्रोटोकॉल रेड")) {
            val res = spManager.execute("iron_man_protocol", emptyMap(), language)
            if (res != null) return OrchestrationResult(res.spokenConfirmation, res.displayMessage, res.actionType, executedTools = listOf("iron_man_protocol"), stepResults = listOf(res))
        }

        // 4. Volume Controller
        if (containsAny(lower, "volume", "sound", "والیوم", "वॉल्यूम", "آواز تیز", "آواز کم")) {
            val numRegex = "\\d+".toRegex()
            val level = numRegex.find(lower)?.value?.toIntOrNull() ?: 70
            val action = if (lower.contains("mute") || lower.contains("بند")) "mute" else if (lower.contains("max") || lower.contains("فل")) "max" else if (lower.contains("up") || lower.contains("تیز") || lower.contains("बढ़ाओ")) "up" else if (lower.contains("down") || lower.contains("کم") || lower.contains("घटाओ")) "down" else "set"
            val res = spManager.execute("volume_control", mapOf("level" to level, "action" to action), language)
            if (res != null) return OrchestrationResult(res.spokenConfirmation, res.displayMessage, res.actionType, executedTools = listOf("volume_control"), stepResults = listOf(res))
        }

        // 5. Screen Brightness
        if (containsAny(lower, "brightness", "برائٹنس", "روشنائی", "ब्राइटनेस")) {
            val numRegex = "\\d+".toRegex()
            val percent = numRegex.find(lower)?.value?.toIntOrNull() ?: 60
            val res = spManager.execute("screen_brightness", mapOf("percent" to percent), language)
            if (res != null) return OrchestrationResult(res.spokenConfirmation, res.displayMessage, res.actionType, executedTools = listOf("screen_brightness"), stepResults = listOf(res))
        }

        // 6. Wi-Fi & Bluetooth Controller
        if (containsAny(lower, "wifi", "bluetooth", "وائی فائی", "بلوٹوتھ", "वाईफाई", "ब्लूटूथ")) {
            val type = if (lower.contains("blue") || lower.contains("بلوٹوتھ") || lower.contains("ब्लूटूथ")) "bluetooth" else "wifi"
            val res = spManager.execute("toggle_wifi_bluetooth", mapOf("type" to type), language)
            if (res != null) return OrchestrationResult(res.spokenConfirmation, res.displayMessage, res.actionType, executedTools = listOf("toggle_wifi_bluetooth"), stepResults = listOf(res))
        }

        // 7. Take Camera Snap / Selfie
        if (containsAny(lower, "selfie", "camera snap", "take a picture", "سیلفی", "تصویر کھینچو", "फोटो खींचो")) {
            val mode = if (lower.contains("selfie") || lower.contains("سیلفی") || lower.contains("front")) "front" else "rear"
            val res = spManager.execute("camera_snap", mapOf("mode" to mode), language)
            if (res != null) return OrchestrationResult(res.spokenConfirmation, res.displayMessage, res.actionType, executedTools = listOf("camera_snap"), stepResults = listOf(res))
        }

        // 8. Hardware Thermal & Battery Health Audit
        if (containsAny(lower, "thermal", "battery health", "temperature", "حرارت", "تھرمل", "डिवाइस तापमान")) {
            val res = spManager.execute("hardware_thermal_audit", emptyMap(), language)
            if (res != null) return OrchestrationResult(res.spokenConfirmation, res.displayMessage, res.actionType, executedTools = listOf("hardware_thermal_audit"), stepResults = listOf(res))
        }

        // 9. Internet Ping & Speed Test
        if (containsAny(lower, "ping", "internet speed", "latency", "لیٹنسی", "پنگ", "इंटरनेट स्पीड")) {
            val res = spManager.execute("internet_speed_ping", emptyMap(), language)
            if (res != null) return OrchestrationResult(res.spokenConfirmation, res.displayMessage, res.actionType, executedTools = listOf("internet_speed_ping"), stepResults = listOf(res))
        }

        // 10. Morse Code Flashlight SOS Strobe
        if (containsAny(lower, "morse", "strobe", "مورس کوڈ", "ایس او ایس", "मोर्स कोड")) {
            val res = spManager.execute("morse_code_sos", emptyMap(), language)
            if (res != null) return OrchestrationResult(res.spokenConfirmation, res.displayMessage, res.actionType, executedTools = listOf("morse_code_sos"), stepResults = listOf(res))
        }

        // 11. Fake Rescue Call
        if (containsAny(lower, "fake call", "rescue call", "ریسکیو کال", "جھوٹی کال", "मीटिंग से निकालो")) {
            val res = spManager.execute("fake_rescue_call", emptyMap(), language)
            if (res != null) return OrchestrationResult(res.spokenConfirmation, res.displayMessage, res.actionType, executedTools = listOf("fake_rescue_call"), stepResults = listOf(res))
        }

        // 12. Where Am I? (GPS Geolocation)
        if (containsAny(lower, "where am i", "my location", "gps location", "میں کہاں ہوں", "میرا مقام", "मेरी लोकेशन")) {
            val res = spManager.execute("where_am_i_gps", emptyMap(), language)
            if (res != null) return OrchestrationResult(res.spokenConfirmation, res.displayMessage, res.actionType, executedTools = listOf("where_am_i_gps"), stepResults = listOf(res))
        }

        // 13. Global Real-Time News Headlines
        if (containsAny(lower, "headlines", "news", "خبریں", "تازہ ترین خبر", "ताज़ा ख़बरें")) {
            val cat = if (lower.contains("tech")) "Technology" else if (lower.contains("world") || lower.contains("دنیا")) "World" else "General"
            val res = spManager.execute("global_news_headlines", mapOf("category" to cat), language)
            if (res != null) return OrchestrationResult(res.spokenConfirmation, res.displayMessage, res.actionType, executedTools = listOf("global_news_headlines"), stepResults = listOf(res))
        }

        // 14. Voice Audio Memo
        if (containsAny(lower, "voice memo", "record memo", "میمو ریکارڈ", "وائس میمو", "वॉइस मेमो")) {
            val memo = prompt.replace("(?i)(voice memo|record memo|memo|میمو ریکارڈ|وائس میمو|वॉइस मेमो)".toRegex(), "").trim().ifBlank { "Important meeting action points recorded by JARVIS" }
            val res = spManager.execute("voice_audio_memo", mapOf("text" to memo), language)
            if (res != null) return OrchestrationResult(res.spokenConfirmation, res.displayMessage, res.actionType, executedTools = listOf("voice_audio_memo"), stepResults = listOf(res))
        }

        // 15. WhatsApp Direct Message
        if (containsAny(lower, "whatsapp", "واٹس ایپ", "व्हाट्सएप")) {
            val msg = prompt.substringAfter("whatsapp", "").substringAfter("واٹس ایپ", "").substringAfter("व्हाट्सएप", "").trim()
            val res = spManager.execute("send_whatsapp_message", mapOf("message" to msg), language)
            if (res != null) return OrchestrationResult(res.spokenConfirmation, res.displayMessage, res.actionType, executedTools = listOf("send_whatsapp_message"), stepResults = listOf(res))
        }

        // 16. YouTube Search & Auto-Play
        if (containsAny(lower, "youtube", "یوٹیوب", "यूट्यूब")) {
            val query = prompt.replace("(?i)(play|search|on|youtube|یوٹیوب|यूट्यूब|چلاؤ|کھولو)".toRegex(), "").trim().ifBlank { "trending technology" }
            val res = spManager.execute("youtube_search_play", mapOf("query" to query), language)
            if (res != null) return OrchestrationResult(res.spokenConfirmation, res.displayMessage, res.actionType, executedTools = listOf("youtube_search_play"), stepResults = listOf(res))
        }

        // 17. Calendar Event Scheduler
        if (containsAny(lower, "schedule", "calendar", "شیڈول", "کیلنڈر", "कैलेंडर")) {
            val title = prompt.replace("(?i)(schedule|calendar|شیڈول|کیلنڈر|کैलेंडर|میٹنگ|meeting)".toRegex(), "").trim().ifBlank { "AI Strategy Meeting" }
            val res = spManager.execute("calendar_schedule", mapOf("title" to title), language)
            if (res != null) return OrchestrationResult(res.spokenConfirmation, res.displayMessage, res.actionType, executedTools = listOf("calendar_schedule"), stepResults = listOf(res))
        }

        // 18. Voice Alarm Clock
        if (containsAny(lower, "alarm", "الارم", "अलार्म")) {
            val hour = extractHour(lower)
            val minutes = extractMinutes(lower)
            val res = spManager.execute("set_voice_alarm", mapOf("hour" to hour, "minutes" to minutes), language)
            if (res != null) return OrchestrationResult(res.spokenConfirmation, res.displayMessage, res.actionType, executedTools = listOf("set_voice_alarm"), stepResults = listOf(res))
        }

        // 19. Countdown Timer
        if (containsAny(lower, "timer", "ٹائمر", "टाइमर")) {
            val min = extractMinutes(lower)
            val res = spManager.execute("start_countdown_timer", mapOf("minutes" to min), language)
            if (res != null) return OrchestrationResult(res.spokenConfirmation, res.displayMessage, res.actionType, executedTools = listOf("start_countdown_timer"), stepResults = listOf(res))
        }

        // 20. Storage & RAM Analyzer
        if (containsAny(lower, "storage", "ram", "memory", "میموری", "سٹوریج", "रैम", "स्टोरेज")) {
            val res = spManager.execute("storage_ram_analyzer", emptyMap(), language)
            if (res != null) return OrchestrationResult(res.spokenConfirmation, res.displayMessage, res.actionType, executedTools = listOf("storage_ram_analyzer"), stepResults = listOf(res))
        }

        // 21. Network & IP Inspector
        if (containsAny(lower, "ip address", "my ip", "آئی پی", "نیٹ ورک آئی پی", "आईपी एड्रेस")) {
            val res = spManager.execute("network_ip_inspector", emptyMap(), language)
            if (res != null) return OrchestrationResult(res.spokenConfirmation, res.displayMessage, res.actionType, executedTools = listOf("network_ip_inspector"), stepResults = listOf(res))
        }

        // 22. Scientific Math Solver
        if (containsAny(lower, "calculate", "math", "حساب", "जोड़ो", "गुणा") || (lower.contains("+") || lower.contains("*") || lower.contains("/"))) {
            val exp = prompt.replace("(?i)(calculate|what is|math|حساب|بتاؤ)".toRegex(), "").trim()
            if (exp.isNotBlank()) {
                val res = spManager.execute("scientific_math_solver", mapOf("expression" to exp), language)
                if (res != null) return OrchestrationResult(res.spokenConfirmation, res.displayMessage, res.actionType, executedTools = listOf("scientific_math_solver"), stepResults = listOf(res))
            }
        }

        // 23. Voice Persona Modulation
        if (containsAny(lower, "persona", "voice style", "آواز کا انداز", "आवाज़ प्रोफाइल")) {
            val persona = if (lower.contains("friday") || lower.contains("female")) "Friday AI" else if (lower.contains("bass")) "Deep Bass" else "British Jarvis"
            val res = spManager.execute("voice_persona_modulation", mapOf("persona" to persona), language)
            if (res != null) return OrchestrationResult(res.spokenConfirmation, res.displayMessage, res.actionType, executedTools = listOf("voice_persona_modulation"), stepResults = listOf(res))
        }

        // 24. Good Morning JARVIS Protocol
        if (containsAny(lower, "good morning", "morning", "صبح بخیر", "शुभ प्रभात", "بریفنگ")) {
            val res = spManager.execute("morning_briefing", emptyMap(), language)
            if (res != null) return OrchestrationResult(res.spokenConfirmation, res.displayMessage, res.actionType, executedTools = listOf("morning_briefing"), stepResults = listOf(res))
        }

        // 25. Multilingual Translation
        if (containsAny(lower, "translate", "ترجمہ کرو", "ترجمہ", "अनुवाद")) {
            val phrase = prompt.substringAfter("translate", "").substringAfter("ترجمہ", "").trim()
            val target = if (lower.contains("urdu") || lower.contains("اردو")) "urdu" else if (lower.contains("hindi") || lower.contains("हिंदी")) "hindi" else if (lower.contains("arabic") || lower.contains("عربی")) "arabic" else "english"
            val res = spManager.execute("translate_phrase", mapOf("text" to phrase, "target_language" to target), language)
            if (res != null) return OrchestrationResult(res.spokenConfirmation, res.displayMessage, res.actionType, executedTools = listOf("translate_phrase"), stepResults = listOf(res))
        }

        // 26. QR Code Generator
        if (containsAny(lower, "qr code", "کیو آر", "क्यूआर")) {
            val payload = prompt.substringAfter("qr", "").substringAfter("کیو آر", "").trim().ifBlank { "https://google.com" }
            val res = spManager.execute("generate_qr_code", mapOf("text" to payload), language)
            if (res != null) return OrchestrationResult(res.spokenConfirmation, res.displayMessage, res.actionType, executedTools = listOf("generate_qr_code"), stepResults = listOf(res))
        }

        // 27. Do Not Disturb (DND) / Focus Mode
        if (containsAny(lower, "dnd", "do not disturb", "focus mode", "ڈو ناٹ ڈسٹرب", "فوکس موڈ", "डू नॉट डिस्टर्ब")) {
            val res = spManager.execute("dnd_focus_mode", emptyMap(), language)
            if (res != null) return OrchestrationResult(res.spokenConfirmation, res.displayMessage, res.actionType, executedTools = listOf("dnd_focus_mode"), stepResults = listOf(res))
        }

        // 28. Rambler Speech Polisher
        if (containsAny(lower, "polish", "rambler", "میمو بناؤ", "نوٹ بناؤ") && lower.contains(" ")) {
            val text = prompt.substringAfter(" ").trim()
            val res = spManager.execute("polish_rambler_speech", mapOf("text" to text), language)
            if (res != null) return OrchestrationResult(res.spokenConfirmation, res.displayMessage, res.actionType, executedTools = listOf("polish_rambler_speech"), stepResults = listOf(res))
        }

        // 29. Dictionary
        if (containsAny(lower, "define ", "meaning of", "مطلب بتاؤ", "کا معنی", "का अर्थ")) {
            val word = prompt.replace("(?i)(define|meaning of|what is|مطلب بتاؤ|کا معنی|का अर्थ)".toRegex(), "").trim()
            val res = spManager.execute("lookup_dictionary", mapOf("word" to word), language)
            if (res != null) return OrchestrationResult(res.spokenConfirmation, res.displayMessage, res.actionType, executedTools = listOf("lookup_dictionary"), stepResults = listOf(res))
        }

        // 30. Coin Flip / Dice Roller
        if (containsAny(lower, "flip a coin", "toss coin", "toss a coin", "coin flip", "roll a dice", "roll dice", "سکہ اچھالو", "पासा")) {
            val res = spManager.execute("flip_coin_or_dice", mapOf("type" to (if (lower.contains("dice") || lower.contains("पासा")) "dice" else "coin")), language)
            if (res != null) return OrchestrationResult(res.spokenConfirmation, res.displayMessage, res.actionType, executedTools = listOf("flip_coin_or_dice"), stepResults = listOf(res))
        }

        // 31. Currency Converter
        if (containsAny(lower, "currency", "convert usd", "کرنسی", "ڈالر", "روپے", "करंसी")) {
            val res = spManager.execute("currency_converter", emptyMap(), language)
            if (res != null) return OrchestrationResult(res.spokenConfirmation, res.displayMessage, res.actionType, executedTools = listOf("currency_converter"), stepResults = listOf(res))
        }

        // 34. Password Generator
        if (containsAny(lower, "generate password", "create password", "password", "پاس ورڈ", "पासवर्ड")) {
            val res = spManager.execute("generate_secure_password", emptyMap(), language)
            if (res != null) return OrchestrationResult(res.spokenConfirmation, res.displayMessage, res.actionType, executedTools = listOf("generate_secure_password"), stepResults = listOf(res))
        }

        // 39. Water Hydration
        if (containsAny(lower, "drink water", "water tracker", "hydration", "پانی پی لیا", "पानी पिया")) {
            val res = spManager.execute("hydration_water_tracker", emptyMap(), language)
            if (res != null) return OrchestrationResult(res.spokenConfirmation, res.displayMessage, res.actionType, executedTools = listOf("hydration_water_tracker"), stepResults = listOf(res))
        }

        // 44. Pomodoro Focus
        if (containsAny(lower, "pomodoro", "پومودورو", "पोमोडोरो")) {
            val res = spManager.execute("pomodoro_focus_coach", emptyMap(), language)
            if (res != null) return OrchestrationResult(res.spokenConfirmation, res.displayMessage, res.actionType, executedTools = listOf("pomodoro_focus_coach"), stepResults = listOf(res))
        }

        // 45. Read Clipboard
        if (containsAny(lower, "clipboard", "کلپ بورڈ", "क्लिपबोर्ड")) {
            val res = spManager.execute("read_clipboard_content", emptyMap(), language)
            if (res != null) return OrchestrationResult(res.spokenConfirmation, res.displayMessage, res.actionType, executedTools = listOf("read_clipboard_content"), stepResults = listOf(res))
        }

        // 50. Split Bill / Tip
        if (containsAny(lower, "split bill", "tip calculator", "calculate tip", "بل تقسیم", "बिल बाटो")) {
            val res = spManager.execute("bill_tip_splitter", emptyMap(), language)
            if (res != null) return OrchestrationResult(res.spokenConfirmation, res.displayMessage, res.actionType, executedTools = listOf("bill_tip_splitter"), stepResults = listOf(res))
        }

        // 58. Box Breathing
        if (containsAny(lower, "box breathing", "سانس کی ورزش", "बॉक्स ब्रीदिंग")) {
            val res = spManager.execute("box_breathing_coach", emptyMap(), language)
            if (res != null) return OrchestrationResult(res.spokenConfirmation, res.displayMessage, res.actionType, executedTools = listOf("box_breathing_coach"), stepResults = listOf(res))
        }

        // 60. Summarize Text
        if (containsAny(lower, "summarize text", "خلاصہ کرو", "संक्षेप", "tldr")) {
            val res = spManager.execute("text_tldr_summarizer", mapOf("text" to prompt), language)
            if (res != null) return OrchestrationResult(res.spokenConfirmation, res.displayMessage, res.actionType, executedTools = listOf("text_tldr_summarizer"), stepResults = listOf(res))
        }

        // 70. Sleep Calculator
        if (containsAny(lower, "sleep cycle", "نیند کا وقت", "स्लीप साइकिल")) {
            val res = spManager.execute("sleep_cycle_calculator", emptyMap(), language)
            if (res != null) return OrchestrationResult(res.spokenConfirmation, res.displayMessage, res.actionType, executedTools = listOf("sleep_cycle_calculator"), stepResults = listOf(res))
        }

        // 72. Emergency Siren
        if (containsAny(lower, "siren", "whistle", "سائرن", "सायरन")) {
            val res = spManager.execute("emergency_whistle_siren", emptyMap(), language)
            if (res != null) return OrchestrationResult(res.spokenConfirmation, res.displayMessage, res.actionType, executedTools = listOf("emergency_whistle_siren"), stepResults = listOf(res))
        }

        // 80. Diagnostic Sweep
        if (containsAny(lower, "diagnostic", "self check", "سسٹم چیک", "डायग्नोस्टिक")) {
            val res = spManager.execute("jarvis_system_self_diagnostic", emptyMap(), language)
            if (res != null) return OrchestrationResult(res.spokenConfirmation, res.displayMessage, res.actionType, executedTools = listOf("jarvis_system_self_diagnostic"), stepResults = listOf(res))
        }

        return null
    }
}
