package com.example.service

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.hardware.camera2.CameraManager
import android.os.BatteryManager
import android.content.IntentFilter
import android.provider.CalendarContract
import android.provider.ContactsContract
import android.provider.MediaStore
import android.media.AudioManager
import android.provider.Settings
import android.util.Log
import androidx.core.content.ContextCompat
import com.example.data.JarvisDatabase
import com.example.data.model.FeedbackEntity
import com.example.data.model.NoteEntity
import com.example.data.model.ReminderEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import org.json.JSONObject

interface JarvisActionCallback {
    fun onScrollVideo(direction: String)
    fun onOpenVideoHub()
    fun onOpenNetflixHub()
    fun onOpenCapCutStudio(editPrompt: String = "") {}
    fun onOpenAccountLogin() {}
}

/**
 * Executes predefined SAFE application tools for JARVIS.
 * Strictly prevents execution of arbitrary shell, python, or javascript code.
 */
class JarvisToolManager(
    private val context: Context,
    val termuxManager: TermuxPythonManager = TermuxPythonManager(context)
) {
    private val tag = "JarvisToolManager"
    private val db = JarvisDatabase.getInstance(context)
    val superpowersManager = JarvisSuperpowersManager(context)
    var actionCallback: JarvisActionCallback? = null
    var onTorchChanged: ((Boolean) -> Unit)? = null

    suspend fun executeTool(toolName: String, args: Map<String, Any?>, language: String = "en"): ToolExecutionResult = withContext(Dispatchers.IO) {
        val normLang = language.lowercase()
        val isHindi = normLang.startsWith("hi")
        val isUrdu = normLang.startsWith("ur")
        val isPunjabi = normLang.startsWith("pa")
        try {
            when (toolName.lowercase()) {
                "get_current_time" -> {
                    val sdf = SimpleDateFormat("h:mm a", Locale.getDefault())
                    val time = sdf.format(Date())
                    val timezone = TimeZone.getDefault().displayName
                    val spoken = when {
                        isHindi -> "अभी का समय $time है।"
                        isUrdu -> "اس وقت $time ہو رہے ہیں۔"
                        isPunjabi -> "ہن $time وجے نیں۔"
                        else -> "The current time is $time ($timezone)."
                    }
                    ToolExecutionResult(
                        spokenConfirmation = spoken,
                        displayMessage = "Current Time: $time",
                        data = mapOf("time" to time)
                    )
                }

                "get_current_date" -> {
                    val sdf = SimpleDateFormat("EEEE, MMMM d, yyyy", Locale.getDefault())
                    val date = sdf.format(Date())
                    val spoken = when {
                        isHindi -> "आज की तारीख $date है।"
                        isUrdu -> "آج کی تاریخ $date ہے۔"
                        isPunjabi -> "اج دی تاریخ $date اے۔"
                        else -> "Today is $date."
                    }
                    ToolExecutionResult(
                        spokenConfirmation = spoken,
                        displayMessage = "Date: $date",
                        data = mapOf("date" to date)
                    )
                }

                "open_google" -> {
                    openUrl("https://www.google.com")
                    val spoken = if (isHindi) "गूगल खोला जा रहा है।" else "Opening Google for you."
                    ToolExecutionResult(
                        spokenConfirmation = spoken,
                        displayMessage = "Launched Google",
                        actionType = "APP_LAUNCH"
                    )
                }

                "open_youtube" -> {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com")).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    try {
                        context.startActivity(intent)
                    } catch (e: Exception) {
                        openUrl("https://www.youtube.com")
                    }
                    val spoken = if (isHindi) "यूट्यूब खोला जा रहा है।" else "Opening YouTube."
                    ToolExecutionResult(
                        spokenConfirmation = spoken,
                        displayMessage = "Launched YouTube",
                        actionType = "APP_LAUNCH"
                    )
                }

                "search_google" -> {
                    val query = args["query"]?.toString() ?: ""
                    if (query.isNotBlank()) {
                        val encoded = Uri.encode(query)
                        openUrl("https://www.google.com/search?q=$encoded")
                        val spoken = if (isHindi) "गूगल पर '$query' खोजा जा रहा है।" else "Searching Google for $query."
                        ToolExecutionResult(
                            spokenConfirmation = spoken,
                            displayMessage = "Google Search: \"$query\"",
                            actionType = "SEARCH"
                        )
                    } else {
                        val spoken = if (isHindi) "आप क्या खोजना चाहते हैं?" else "What would you like me to search for?"
                        ToolExecutionResult(
                            spokenConfirmation = spoken,
                            displayMessage = "Google Search query missing",
                            isError = true
                        )
                    }
                }

                "get_weather" -> {
                    val rawCity = args["city"]?.toString() ?: args["location"]?.toString() ?: ""
                    val city = rawCity.trim().takeIf { it.isNotBlank() && !it.equals("your location", true) && !it.equals("आपके स्थान", true) }
                        ?: Locale.getDefault().displayCountry.ifBlank { "New Delhi" }
                    fetchLiveWeather(city, isHindi, isUrdu, isPunjabi)
                }

                "get_location" -> {
                    val locale = Locale.getDefault()
                    val country = locale.displayCountry
                    val spoken = when {
                        isHindi -> "आपकी वर्तमान लोकेशन $country है।"
                        isUrdu -> "آپ کا موجودہ مقام $country ہے۔"
                        isPunjabi -> "تہاڈا موجودہ مقام $country اے۔"
                        else -> "Your device locale indicates you are in $country (${locale.country})."
                    }
                    ToolExecutionResult(
                        spokenConfirmation = spoken,
                        displayMessage = "Location context: $country",
                        data = mapOf("country" to country)
                    )
                }

                "create_note" -> {
                    val content = args["content"]?.toString() ?: args["text"]?.toString() ?: ""
                    if (content.isNotBlank()) {
                        db.noteDao().insertNote(NoteEntity(content = content))
                        val spoken = when {
                            isHindi -> "मैंने आपका नोट सुरक्षित कर लिया है: $content।"
                            isUrdu -> "میں نے آپ کا نوٹ محفوظ کر لیا ہے: $content۔"
                            isPunjabi -> "میں تہاڈا نوٹ محفوظ کر لیا اے: $content۔"
                            else -> "I have noted that down: $content."
                        }
                        ToolExecutionResult(
                            spokenConfirmation = spoken,
                            displayMessage = "Note saved: \"$content\"",
                            actionType = "NOTE_SAVED"
                        )
                    } else {
                        val spoken = when {
                            isHindi -> "नोट खाली था।"
                            isUrdu -> "نوٹ خالی تھا۔"
                            else -> "The note content was empty."
                        }
                        ToolExecutionResult(
                            spokenConfirmation = spoken,
                            displayMessage = "Empty note",
                            isError = true
                        )
                    }
                }

                "read_notes" -> {
                    val notes = db.noteDao().getRecentNotes()
                    if (notes.isEmpty()) {
                        val spoken = when {
                            isHindi -> "आपके पास अभी कोई नोट नहीं है।"
                            isUrdu -> "آپ کے پاس ابھی کوئی محفوظ نوٹ نہیں ہے۔"
                            isPunjabi -> "تہاڈے کول ہلے کوئی نوٹ نہیں اے۔"
                            else -> "You don't have any notes saved yet."
                        }
                        ToolExecutionResult(
                            spokenConfirmation = spoken,
                            displayMessage = "No notes found"
                        )
                    } else {
                        val notesList = notes.mapIndexed { index, note -> "${index + 1}: ${note.content}" }.joinToString(". ")
                        val spoken = when {
                            isHindi -> "आपके हालिया नोट्स हैं: $notesList।"
                            isUrdu -> "آپ کے حالیہ نوٹس یہ ہیں: $notesList۔"
                            isPunjabi -> "تہاڈے حالیہ نوٹس ایہہ نیں: $notesList۔"
                            else -> "Here are your recent notes: $notesList."
                        }
                        ToolExecutionResult(
                            spokenConfirmation = spoken,
                            displayMessage = "Found ${notes.size} note(s)",
                            data = mapOf("notes" to notes.map { it.content })
                        )
                    }
                }

                "create_reminder" -> {
                    val title = args["title"]?.toString() ?: args["content"]?.toString() ?: "Reminder"
                    val minutes = (args["minutes"]?.toString()?.toIntOrNull() ?: 10).coerceAtLeast(1)
                    val triggerTime = System.currentTimeMillis() + (minutes * 60 * 1000L)
                    val reminderId = db.reminderDao().insertReminder(
                        ReminderEntity(
                            title = title,
                            triggerTime = triggerTime
                        )
                    )
                    try {
                        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? android.app.AlarmManager
                        val intent = Intent(context, JarvisAlarmReceiver::class.java).apply {
                            putExtra(JarvisAlarmReceiver.EXTRA_REMINDER_ID, reminderId)
                            putExtra(JarvisAlarmReceiver.EXTRA_TITLE, title)
                        }
                        val pendingIntent = android.app.PendingIntent.getBroadcast(
                            context,
                            reminderId.toInt(),
                            intent,
                            android.app.PendingIntent.FLAG_UPDATE_CURRENT or android.app.PendingIntent.FLAG_IMMUTABLE
                        )
                        if (alarmManager != null) {
                            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
                                alarmManager.setExactAndAllowWhileIdle(android.app.AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent)
                            } else {
                                alarmManager.setExact(android.app.AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent)
                            }
                        }
                    } catch (e: Exception) {
                        Log.w(tag, "Alarm scheduling: ${e.message}")
                    }

                    val spoken = when {
                        isHindi -> "$minutes मिनट में '$title' का रिमाइंडर सेट कर दिया गया है।"
                        isUrdu -> "$minutes منٹ میں '$title' کا ریمائنڈر سیٹ کر دیا گیا ہے۔"
                        isPunjabi -> "$minutes منٹ وچ '$title' دا ریمائنڈر لا دتا گیا اے۔"
                        else -> "Reminder set for '$title' in $minutes minutes."
                    }
                    ToolExecutionResult(
                        spokenConfirmation = spoken,
                        displayMessage = "Reminder: \"$title\" in $minutes min",
                        actionType = "REMINDER_SET"
                    )
                }

                "calculate" -> {
                    val expression = args["expression"]?.toString() ?: ""
                    val result = evaluateSafeExpression(expression)
                    val spoken = when {
                        isHindi -> "इसका उत्तर $result है।"
                        isUrdu -> "اس کا جواب $result ہے۔"
                        isPunjabi -> "ایہدا جواب $result اے۔"
                        else -> "The result is $result."
                    }
                    ToolExecutionResult(
                        spokenConfirmation = spoken,
                        displayMessage = "Calc: $expression = $result",
                        data = mapOf("result" to result)
                    )
                }

                "open_calendar" -> {
                    val intent = Intent(Intent.ACTION_VIEW).apply {
                        data = CalendarContract.CONTENT_URI.buildUpon().appendPath("time").build()
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    try {
                        context.startActivity(intent)
                    } catch (e: Exception) {
                        openUrl("https://calendar.google.com")
                    }
                    ToolExecutionResult(
                        spokenConfirmation = "Opening your calendar.",
                        displayMessage = "Opened Calendar",
                        actionType = "APP_LAUNCH"
                    )
                }

                "run_termux_python_app" -> {
                    val prompt = args["prompt"]?.toString() ?: args["app_name"]?.toString() ?: "Web Application"
                    val appState = termuxManager.startPythonApp(prompt)
                    val isUrdu = language.lowercase().startsWith("ur") || prompt.any { it in '\u0600'..'\u06FF' }
                    val spoken = when {
                        isUrdu -> "آپ کی ${appState.appName} تیار ہے اور بیک گراؤنڈ میں پائتھن پر پورٹ ${appState.port} پر کامیابی سے چل رہی ہے۔"
                        isHindi -> "आपकी ${appState.appName} तैयार है और बैकग्राउंड में पायथन पर पोर्ट ${appState.port} पर चल रही है।"
                        else -> "Your ${appState.appName} is ready and running in the background on Python port ${appState.port}."
                    }
                    ToolExecutionResult(
                        spokenConfirmation = spoken,
                        displayMessage = "Termux Python: ${appState.appName} (Port ${appState.port})",
                        actionType = "TERMUX_PYTHON_STARTED",
                        data = mapOf("url" to appState.serverUrl, "port" to appState.port, "name" to appState.appName)
                    )
                }

                "stop_termux_python" -> {
                    termuxManager.stopPythonApp()
                    val isUrdu = language.lowercase().startsWith("ur")
                    val spoken = when {
                        isUrdu -> "بیک گراؤنڈ سے پائتھن سرور کامیابی سے بند کر دیا گیا ہے۔"
                        isHindi -> "बैकग्राउंड से पायथन सर्वर सफलतापूर्वक बंद कर दिया गया है।"
                        else -> "Python background server has been successfully stopped."
                    }
                    ToolExecutionResult(
                        spokenConfirmation = spoken,
                        displayMessage = "Termux Python Stopped",
                        actionType = "TERMUX_PYTHON_STOPPED"
                    )
                }

                "open_termux_app" -> {
                    termuxManager.openInBrowser()
                    val isUrdu = language.lowercase().startsWith("ur")
                    val spoken = when {
                        isUrdu -> "ویب سائٹ کھولی جا رہی ہے۔"
                        isHindi -> "वेबसाइट खोली जा रही है।"
                        else -> "Opening Python web app in browser."
                    }
                    ToolExecutionResult(
                        spokenConfirmation = spoken,
                        displayMessage = "Opened Python Web App",
                        actionType = "APP_LAUNCH"
                    )
                }

                "set_voice_gender" -> {
                    val rawGender = (args["gender"] as? String)?.lowercase() ?: "male"
                    val isFemale = rawGender.contains("female") || rawGender.contains("زنانی") || rawGender.contains("عورت") || rawGender.contains("फीमेल")
                    val isUrdu = language.lowercase().startsWith("ur")
                    val targetGender = if (isFemale) "FEMALE" else "MALE"
                    val spoken = when {
                        isUrdu -> if (isFemale) "فی میل وائس منتخب کر لی گئی ہے۔ فرمائیے، میں آپ کی کیا مدد کر سکتی ہوں؟" else "میل وائس منتخب کر لی گئی ہے۔ میں آپ کے احکامات کے لیے تیار ہوں۔"
                        isHindi -> if (isFemale) "फीमेल वॉयस चुन ली गई है। बताइए, मैं आपकी क्या मदद कर सकती हूँ?" else "मेल वॉयस चुन ली गई है। मैं आपके आदेश के लिए तैयार हूँ।"
                        else -> if (isFemale) "Female voice selected. Ready to assist you." else "Male voice selected. Ready for your instructions, sir."
                    }
                    ToolExecutionResult(
                        spokenConfirmation = spoken,
                        displayMessage = if (isFemale) "Voice Gender: Female (فی میل وائس)" else "Voice Gender: Male (میل وائس)",
                        actionType = "VOICE_GENDER_CHANGED",
                        data = mapOf("gender" to targetGender)
                    )
                }

                "set_language" -> {
                    val rawLang = (args["language"] as? String)?.lowercase() ?: "auto"
                    val code = when {
                        rawLang.contains("auto") || rawLang.contains("خودکار") || rawLang.contains("ملٹی") || rawLang.contains("multiple") -> "auto"
                        rawLang.contains("punjabi") || rawLang.contains("پنجابی") || rawLang.contains("पंजाबी") -> "pa"
                        rawLang.contains("urdu") || rawLang.contains("اردو") -> "ur"
                        rawLang.contains("hindi") || rawLang.contains("हिंदी") -> "hi"
                        else -> "en"
                    }
                    val spoken = when (code) {
                        "auto" -> "Smart Multilingual Mode activated. I will dynamically mirror whichever language you speak."
                        "pa" -> "پنجابی زبان چن لئی گئی اے۔ ہن میں پنجابی چ گل کراں گا۔"
                        "ur" -> "اردو زبان منتخب کر لی گئی ہے۔ اب میں اردو میں جواب دوں گا۔"
                        "hi" -> "हिंदी भाषा चुन ली गई है। अब मैं आपसे हिंदी में बात करूँगा।"
                        else -> "English language mode activated. I will respond to you in English."
                    }
                    ToolExecutionResult(
                        spokenConfirmation = spoken,
                        displayMessage = "Language: $code",
                        actionType = "LANGUAGE_CHANGED",
                        data = mapOf("language" to code)
                    )
                }

                "open_feedback" -> {
                    val isUrdu = language.lowercase().startsWith("ur")
                    val isHindi = language.lowercase().startsWith("hi")
                    val isPunjabi = language.lowercase().startsWith("pa")
                    val spoken = when {
                        isUrdu -> "فیڈ بیک اور رائے کا فارم کھولا جا رہا ہے۔ براہ کرم اپنی قیمتی رائے درج کریں۔"
                        isPunjabi -> "فیڈ بیک فارم کھولیا جا رہیا اے۔ اپنی قیمتی رائے ضرور دیو۔"
                        isHindi -> "फीडबैक फॉर्म खोला जा रहा है। कृपया अपनी बहुमूल्य प्रतिक्रिया दर्ज करें।"
                        else -> "Opening feedback form. Please share your rating and suggestions."
                    }
                    ToolExecutionResult(
                        spokenConfirmation = spoken,
                        displayMessage = "FEEDBACK_FORM",
                        actionType = "OPEN_FEEDBACK"
                    )
                }

                "submit_feedback" -> {
                    val rating = (args["rating"] as? Number)?.toInt() ?: 5
                    val comment = args["comment"]?.toString() ?: "User Feedback"
                    val category = args["category"]?.toString() ?: "Voice & Language"
                    db.feedbackDao().insertFeedback(
                        FeedbackEntity(
                            rating = rating.coerceIn(1, 5),
                            category = category,
                            comment = comment,
                            language = language,
                            voiceGender = "MALE"
                        )
                    )
                    val isUrdu = language.lowercase().startsWith("ur")
                    val isHindi = language.lowercase().startsWith("hi")
                    val spoken = when {
                        isUrdu -> "آپ کی $rating سٹار ریٹنگ اور رائے کامیابی سے محفوظ کر لی گئی ہے۔ بہت شکریہ!"
                        isHindi -> "आपकी $rating स्टार रेटिंग और प्रतिक्रिया दर्ज कर ली गई है। बहुत धन्यवाद!"
                        else -> "Your $rating-star feedback has been successfully recorded. Thank you!"
                    }
                    ToolExecutionResult(
                        spokenConfirmation = spoken,
                        displayMessage = "Feedback Recorded: $rating Stars",
                        actionType = "FEEDBACK_SUBMITTED"
                    )
                }

                "search_and_navigate_product", "hunt_product", "find_product", "shop_product" -> {
                    val query = args["product"]?.toString()
                        ?: args["query"]?.toString()
                        ?: args["name"]?.toString()
                        ?: ""
                    val website = args["website"]?.toString() ?: args["store"]?.toString() ?: ""
                    val shouldNavigate = (args["navigate"]?.toString() ?: "true").toBoolean()
                    performProductHuntAndNavigate(query, website, shouldNavigate, language)
                }

                "open_any_app", "open_app" -> {
                    val appName = args["app_name"]?.toString()
                        ?: args["name"]?.toString()
                        ?: args["app"]?.toString()
                        ?: ""
                    launchAppByName(appName, language)
                }

                "search_in_app", "search_app" -> {
                    val appName = args["app_name"]?.toString() ?: args["app"]?.toString() ?: ""
                    val query = args["query"]?.toString() ?: args["q"]?.toString() ?: ""
                    performSearchInApp(appName, query, language)
                }

                "scroll_video", "scroll_the_video", "next_video", "scroll_screen" -> {
                    val direction = args["direction"]?.toString() ?: "down"
                    performScrollVideo(direction, language)
                }

                "send_video", "share_video" -> {
                    val recipient = args["recipient"]?.toString() ?: args["contact"]?.toString() ?: ""
                    val title = args["video_title"]?.toString() ?: args["title"]?.toString() ?: "Trending Video"
                    val url = args["video_url"]?.toString() ?: args["url"]?.toString() ?: "https://www.youtube.com/shorts"
                    val message = args["message"]?.toString() ?: ""
                    performSendVideo(recipient, title, url, message, language)
                }

                "call_contact", "make_call", "call" -> {
                    val contactName = args["name"]?.toString()
                        ?: args["contact"]?.toString()
                        ?: args["recipient"]?.toString()
                        ?: ""
                    performCallContact(contactName, language)
                }

                "open_video_hub", "open_reels", "open_video" -> {
                    actionCallback?.onOpenVideoHub()
                    val isUrdu = language.lowercase().startsWith("ur")
                    val isHindi = language.lowercase().startsWith("hi")
                    val spoken = when {
                        isHindi -> "वीडियो प्लेयर और रील्स हब खोला जा रहा है।"
                        isUrdu -> "ویڈیو پلیئر اور ریلز ہب کھولا جا رہا ہے۔"
                        else -> "Opening Video & Reels Hub."
                    }
                    ToolExecutionResult(
                        spokenConfirmation = spoken,
                        displayMessage = "VIDEO_HUB_OPENED",
                        actionType = "OPEN_VIDEO_HUB"
                    )
                }

                "toggle_flashlight", "turn_on_flashlight", "turn_off_flashlight", "flashlight", "torch" -> {
                    val enabled = args["enabled"]?.toString()?.toBooleanStrictOrNull()
                        ?: (!toolName.contains("off"))
                    toggleFlashlight(enabled, language)
                }

                "get_battery_status", "battery_status", "battery", "device_status" -> {
                    getBatteryStatus(language)
                }

                "open_netflix", "launch_netflix" -> {
                    performLaunchNetflix(language)
                }

                "search_netflix", "netflix_search" -> {
                    val query = args["query"]?.toString()
                        ?: args["movie"]?.toString()
                        ?: args["show"]?.toString()
                        ?: args["title"]?.toString()
                        ?: ""
                    performNetflixSearch(query, language)
                }

                "open_netflix_hub", "netflix_hub", "entertainment_hub" -> {
                    actionCallback?.onOpenNetflixHub()
                    val isUrdu = language.lowercase().startsWith("ur")
                    val isHindi = language.lowercase().startsWith("hi")
                    val spoken = when {
                        isUrdu -> "نیٹ فلکس اور انٹرٹینمنٹ ہب کھولا جا رہا ہے۔ بہترین فلموں اور سیریز کا لطف اٹھائیں۔"
                        isHindi -> "नेटफ्लिक्स और एंटरटेनमेंट हब खोला जा रहा है। फिल्मों और शोज़ का आनंद लें।"
                        else -> "Opening Netflix & Entertainment Hub."
                    }
                    ToolExecutionResult(
                        spokenConfirmation = spoken,
                        displayMessage = "NETFLIX_HUB_OPENED",
                        actionType = "OPEN_NETFLIX_HUB"
                    )
                }

                "recommend_netflix", "netflix_recommendation", "what_to_watch" -> {
                    val genre = args["genre"]?.toString() ?: "popular"
                    recommendNetflixTitles(genre, language)
                }

                "adjust_volume", "set_volume", "volume_control" -> {
                    val direction = args["direction"]?.toString() ?: "up"
                    adjustVolume(direction, language)
                }

                "open_wifi_settings", "open_wifi" -> {
                    openDeviceSetting("wifi", language)
                }

                "open_bluetooth_settings", "open_bluetooth" -> {
                    openDeviceSetting("bluetooth", language)
                }

                "open_capcut_studio", "capcut_ai_edit", "capcut_edit" -> {
                    val editPrompt = args["edit_prompt"]?.toString()
                        ?: args["prompt"]?.toString()
                        ?: args["style"]?.toString()
                        ?: ""
                    actionCallback?.onOpenCapCutStudio(editPrompt)
                    val spoken = when {
                        isUrdu -> "کیپ کٹ AI ایڈٹنگ اسٹوڈیو کھولا جا رہا ہے۔ آپ اپنی مرضی کی ویڈیو یا فوٹو ایڈٹنگ یہاں تیار کر کے براہ راست کیپ کٹ میں کھول سکتے ہیں۔"
                        isHindi -> "CapCut AI एडिटिंग स्टूडियो खोला जा रहा है। आप यहाँ किसी भी स्टाइल का एडिट प्लान बनाकर सीधे CapCut में खोल सकते हैं।"
                        else -> "Opening CapCut AI Editing Studio with all video and photo editing presets."
                    }
                    ToolExecutionResult(
                        spokenConfirmation = spoken,
                        displayMessage = "CAPCUT_STUDIO_OPENED",
                        actionType = "CAPCUT_AI_EDIT"
                    )
                }

                "open_account_login", "switch_account", "login_system" -> {
                    actionCallback?.onOpenAccountLogin()
                    val spoken = when {
                        isUrdu -> "اکاؤنٹ اور لاگ ان سینٹر کھولا جا رہا ہے۔"
                        isHindi -> "लॉगिन और अकाउंट सेंटर खोला जा रहा है।"
                        else -> "Opening JARVIS Account & Login Center."
                    }
                    ToolExecutionResult(
                        spokenConfirmation = spoken,
                        displayMessage = "ACCOUNT_LOGIN_OPENED",
                        actionType = "OPEN_ACCOUNT_LOGIN"
                    )
                }

                else -> {
                    // 30 Cutting-Edge AI Superpower Features
                    val superpowerResult = superpowersManager.execute(toolName, args, language)
                    if (superpowerResult != null) {
                        return@withContext superpowerResult
                    }

                    // Check custom commands saved by user
                    val customCommands = db.customCommandDao().getCommandList()
                    val match = customCommands.find { it.triggerPhrase.equals(toolName, ignoreCase = true) }
                    if (match != null) {
                        openUrl(match.targetUrl)
                        ToolExecutionResult(
                            spokenConfirmation = "Executing custom command: ${match.triggerPhrase}.",
                            displayMessage = "Custom command: ${match.targetUrl}",
                            actionType = "CUSTOM_COMMAND"
                        )
                    } else {
                        ToolExecutionResult(
                            spokenConfirmation = "I am unable to perform that action.",
                            displayMessage = "Unknown tool: $toolName",
                            isError = true
                        )
                    }
                }
            }
        } catch (e: Exception) {
            Log.e(tag, "Tool execution failed for $toolName: ${e.message}", e)
            ToolExecutionResult(
                spokenConfirmation = "There was an error executing that request.",
                displayMessage = "Error: ${e.message}",
                isError = true
            )
        }
    }

    private fun performProductHuntAndNavigate(
        query: String,
        specifiedStore: String,
        navigateNow: Boolean,
        language: String
    ): ToolExecutionResult {
        val isHindi = language.lowercase().startsWith("hi")
        val isUrdu = language.lowercase().startsWith("ur")
        val isPunjabi = language.lowercase().startsWith("pa")

        val cleanQuery = query.trim()
        if (cleanQuery.isBlank()) {
            val spoken = when {
                isUrdu -> "براہ کرم بتائیں کہ آپ کون سا پروڈکٹ ڈھونڈنا چاہتے ہیں؟"
                isPunjabi -> "دسو کہ تسیں کہڑا پروڈکٹ لبھنا چاہندے او؟"
                isHindi -> "कृपया बताएं कि आप कौन सा प्रोडक्ट खोजना चाहते हैं?"
                else -> "Please specify which product you would like me to find."
            }
            return ToolExecutionResult(spokenConfirmation = spoken, displayMessage = "Product query missing", isError = true)
        }

        val encoded = Uri.encode(cleanQuery)
        val lowerStore = specifiedStore.lowercase().trim()

        val amazonUrl = "https://www.amazon.com/s?k=$encoded"
        val darazUrl = "https://www.daraz.pk/catalog/?q=$encoded"
        val aliExpressUrl = "https://www.aliexpress.com/wholesale?SearchText=$encoded"
        val googleShoppingUrl = "https://www.google.com/search?tbm=shop&q=$encoded"
        val ebayUrl = "https://www.ebay.com/sch/i.html?_nkw=$encoded"
        val walmartUrl = "https://www.walmart.com/search?q=$encoded"

        val (targetStoreName, targetUrl) = when {
            lowerStore.contains("daraz") || lowerStore.contains("دراز") -> "Daraz" to darazUrl
            lowerStore.contains("amazon") || lowerStore.contains("ایمازون") || lowerStore.contains("अमेज़न") -> "Amazon" to amazonUrl
            lowerStore.contains("aliexpress") || lowerStore.contains("علی ایکسپریس") -> "AliExpress" to aliExpressUrl
            lowerStore.contains("ebay") || lowerStore.contains("ای بے") -> "eBay" to ebayUrl
            lowerStore.contains("walmart") || lowerStore.contains("وال مارٹ") -> "Walmart" to walmartUrl
            lowerStore.contains("google") || lowerStore.contains("گوگل") -> "Google Shopping" to googleShoppingUrl
            isUrdu || isPunjabi -> "Daraz" to darazUrl
            isHindi -> "Amazon" to amazonUrl
            else -> "Amazon" to amazonUrl
        }

        if (navigateNow) {
            try {
                openUrl(targetUrl)
            } catch (e: Exception) {
                Log.w(tag, "Navigation intent failed: ${e.message}")
            }
        }

        val spoken = when {
            isUrdu -> "میں نے '$cleanQuery' کے لیے $targetStoreName پر بہترین ڈیلز تلاش کر لی ہیں اور آپ کو براہ راست ویب سائٹ پر لے جا رہا ہوں۔"
            isPunjabi -> "میں '$cleanQuery' لئی $targetStoreName تے لبھ لیا اے، ویب سائٹ کھول رہیا ہاں۔"
            isHindi -> "मैंने '$cleanQuery' के लिए $targetStoreName पर सर्वश्रेष्ठ विकल्प खोज लिए हैं और आपको सीधे वेबसाइट पर ले जा रहा हूँ।"
            else -> "I found '$cleanQuery' on $targetStoreName. Navigating you directly to the website now."
        }

        val display = "AI Hunter: \"$cleanQuery\" on $targetStoreName"

        return ToolExecutionResult(
            spokenConfirmation = spoken,
            displayMessage = display,
            actionType = "PRODUCT_HUNTED",
            data = mapOf(
                "query" to cleanQuery,
                "site" to targetStoreName,
                "url" to targetUrl,
                "amazonUrl" to amazonUrl,
                "darazUrl" to darazUrl,
                "aliExpressUrl" to aliExpressUrl,
                "googleShoppingUrl" to googleShoppingUrl,
                "ebayUrl" to ebayUrl
            )
        )
    }

    private fun launchAppByName(rawName: String, language: String): ToolExecutionResult {
        val isHindi = language.lowercase().startsWith("hi")
        val isUrdu = language.lowercase().startsWith("ur")
        val appName = rawName.trim().lowercase()

        if (appName.isBlank()) {
            val spoken = if (isHindi) "कृपया वह ऐप बताएं जिसे आप खोलना चाहते हैं।" else if (isUrdu) "براہ کرم اس ایپ کا نام بتائیں جو آپ کھولنا چاہتے ہیں۔" else "Please state the name of the app you would like me to open."
            return ToolExecutionResult(spokenConfirmation = spoken, displayMessage = "App name missing", isError = true)
        }

        val pm = context.packageManager

        // Known direct system/app packages & intent actions
        when {
            appName.contains("camera") || appName.contains("कैमरा") || appName.contains("کیمرہ") -> {
                val intent = Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                try {
                    context.startActivity(intent)
                    val spoken = if (isHindi) "कैमरा खोला जा रहा है।" else if (isUrdu) "کیمرہ کھولا جا رہا ہے۔" else "Opening Camera."
                    return ToolExecutionResult(spokenConfirmation = spoken, displayMessage = "Opened Camera", actionType = "APP_LAUNCH")
                } catch (e: Exception) {
                    Log.w(tag, "Camera intent fallback: ${e.message}")
                }
            }

            appName.contains("setting") || appName.contains("सेटिंग") || appName.contains("سیٹنگ") -> {
                val intent = Intent(Settings.ACTION_SETTINGS).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(intent)
                val spoken = if (isHindi) "डिवाइस सेटिंग्स खोली जा रही हैं।" else if (isUrdu) "سیٹنگز کھولی جا رہی ہیں۔" else "Opening Settings."
                return ToolExecutionResult(spokenConfirmation = spoken, displayMessage = "Opened Settings", actionType = "APP_LAUNCH")
            }

            appName.contains("contact") || appName.contains("कांटेक्ट") || appName.contains("رابطے") -> {
                val intent = Intent(Intent.ACTION_VIEW, ContactsContract.Contacts.CONTENT_URI).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(intent)
                val spoken = if (isHindi) "कांटेक्ट्स खोले जा रहे हैं।" else if (isUrdu) "رابطے کھولے جا رہے ہیں۔" else "Opening Contacts."
                return ToolExecutionResult(spokenConfirmation = spoken, displayMessage = "Opened Contacts", actionType = "APP_LAUNCH")
            }

            appName.contains("dialer") || appName.contains("फोन") || appName.contains("phone") || appName.contains("ڈائلر") -> {
                val intent = Intent(Intent.ACTION_DIAL).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(intent)
                val spoken = if (isHindi) "फोन डायलर खोला जा रहा है।" else if (isUrdu) "فون ڈائلر کھولا جا رہا ہے۔" else "Opening Phone Dialer."
                return ToolExecutionResult(spokenConfirmation = spoken, displayMessage = "Opened Phone", actionType = "APP_LAUNCH")
            }

            appName.contains("gallery") || appName.contains("गैलरी") || appName.contains("photos") || appName.contains("फ़ोटो") || appName.contains("تصاویر") -> {
                val intent = Intent(Intent.ACTION_VIEW).apply {
                    type = "image/*"
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                try {
                    context.startActivity(intent)
                    val spoken = if (isHindi) "गैलरी खोली जा रही है।" else if (isUrdu) "گیلری کھولی جا رہی ہے۔" else "Opening Gallery."
                    return ToolExecutionResult(spokenConfirmation = spoken, displayMessage = "Opened Gallery", actionType = "APP_LAUNCH")
                } catch (e: Exception) {
                    Log.w(tag, "Gallery intent fallback: ${e.message}")
                }
            }

            appName.contains("whatsapp") || appName.contains("व्हाट्सएप") || appName.contains("واٹس") -> {
                val intent = pm.getLaunchIntentForPackage("com.whatsapp")
                if (intent != null) {
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    context.startActivity(intent)
                    val spoken = if (isHindi) "व्हाट्सएप खोला जा रहा है।" else if (isUrdu) "واٹس ایپ کھولا جا رہا ہے۔" else "Opening WhatsApp."
                    return ToolExecutionResult(spokenConfirmation = spoken, displayMessage = "Opened WhatsApp", actionType = "APP_LAUNCH")
                }
            }

            appName.contains("youtube") || appName.contains("यूट्यूब") || appName.contains("یوٹیوب") -> {
                val intent = pm.getLaunchIntentForPackage("com.google.android.youtube")
                if (intent != null) {
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    context.startActivity(intent)
                } else {
                    openUrl("https://www.youtube.com")
                }
                val spoken = if (isHindi) "यूट्यूब खोला जा रहा है।" else if (isUrdu) "یوٹیوب کھولا جا رہا ہے۔" else "Opening YouTube."
                return ToolExecutionResult(spokenConfirmation = spoken, displayMessage = "Opened YouTube", actionType = "APP_LAUNCH")
            }

            appName.contains("instagram") || appName.contains("insta") || appName.contains("इंस्टाग्राम") || appName.contains("انسٹا") -> {
                val intent = pm.getLaunchIntentForPackage("com.instagram.android")
                if (intent != null) {
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    context.startActivity(intent)
                } else {
                    openUrl("https://www.instagram.com")
                }
                val spoken = if (isHindi) "इंस्टाग्राम खोला जा रहा है।" else if (isUrdu) "انسٹاگرام کھولا جا رہا ہے۔" else "Opening Instagram."
                return ToolExecutionResult(spokenConfirmation = spoken, displayMessage = "Opened Instagram", actionType = "APP_LAUNCH")
            }

            appName.contains("facebook") || appName.contains("फेसबुक") || appName.contains("فیس بک") -> {
                val intent = pm.getLaunchIntentForPackage("com.facebook.katana")
                if (intent != null) {
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    context.startActivity(intent)
                } else {
                    openUrl("https://www.facebook.com")
                }
                val spoken = if (isHindi) "फेसबुक खोला जा रहा है।" else if (isUrdu) "فیس بک کھولا جا رہا ہے۔" else "Opening Facebook."
                return ToolExecutionResult(spokenConfirmation = spoken, displayMessage = "Opened Facebook", actionType = "APP_LAUNCH")
            }

            appName.contains("chrome") || appName.contains("क्रोम") || appName.contains("کروم") || appName.contains("browser") || appName.contains("ब्राउज़र") -> {
                val intent = pm.getLaunchIntentForPackage("com.android.chrome")
                if (intent != null) {
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    context.startActivity(intent)
                } else {
                    openUrl("https://www.google.com")
                }
                val spoken = if (isHindi) "ब्राउज़र खोला जा रहा है।" else if (isUrdu) "براؤزر کھولا جا رہا ہے۔" else "Opening Browser."
                return ToolExecutionResult(spokenConfirmation = spoken, displayMessage = "Opened Chrome", actionType = "APP_LAUNCH")
            }

            appName.contains("map") || appName.contains("मैप्स") || appName.contains("نقشہ") -> {
                val intent = pm.getLaunchIntentForPackage("com.google.android.apps.maps")
                if (intent != null) {
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    context.startActivity(intent)
                } else {
                    openUrl("https://maps.google.com")
                }
                val spoken = if (isHindi) "गूगल मैप्स खोला जा रहा है।" else if (isUrdu) "گوگل میپس کھولا جا رہا ہے۔" else "Opening Google Maps."
                return ToolExecutionResult(spokenConfirmation = spoken, displayMessage = "Opened Maps", actionType = "APP_LAUNCH")
            }

            appName.contains("spotify") || appName.contains("स्पॉटिफ़ाई") -> {
                val intent = pm.getLaunchIntentForPackage("com.spotify.music")
                if (intent != null) {
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    context.startActivity(intent)
                } else {
                    openUrl("https://open.spotify.com")
                }
                val spoken = if (isHindi) "स्पॉटिफ़ाई खोला जा रहा है।" else "Opening Spotify."
                return ToolExecutionResult(spokenConfirmation = spoken, displayMessage = "Opened Spotify", actionType = "APP_LAUNCH")
            }

            appName.contains("tiktok") || appName.contains("tik tok") || appName.contains("talk") || appName.contains("टिकटॉक") || appName.contains("ٹک ٹاک") || appName.contains("that talk") -> {
                val intent = pm.getLaunchIntentForPackage("com.zhiliaoapp.musically")
                    ?: pm.getLaunchIntentForPackage("com.ss.android.ugc.trill")
                if (intent != null) {
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    context.startActivity(intent)
                } else {
                    openUrl("https://www.tiktok.com")
                }
                val spoken = if (isHindi) "टिकटॉक (TikTok) खोला जा रहा है।" else if (isUrdu) "ٹک ٹاک کھولا جا رہا ہے۔" else "Opening TikTok."
                return ToolExecutionResult(spokenConfirmation = spoken, displayMessage = "Opened TikTok", actionType = "APP_LAUNCH")
            }

            appName.contains("snapchat") || appName.contains("स्नैपचैट") || appName.contains("سنیپ") -> {
                val intent = pm.getLaunchIntentForPackage("com.snapchat.android")
                if (intent != null) {
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    context.startActivity(intent)
                } else {
                    openUrl("https://www.snapchat.com")
                }
                val spoken = if (isHindi) "स्नैपचैट खोला जा रहा है।" else if (isUrdu) "سنیپ چیٹ کھولا جا رہا ہے۔" else "Opening Snapchat."
                return ToolExecutionResult(spokenConfirmation = spoken, displayMessage = "Opened Snapchat", actionType = "APP_LAUNCH")
            }

            appName.contains("netflix") || appName.contains("نیٹ فلکس") || appName.contains("नेटफ्लिक्स") || appName.contains("nflx") -> {
                return performLaunchNetflix(language)
            }
        }

        // Generic dynamic installed packages query
        try {
            val mainIntent = Intent(Intent.ACTION_MAIN, null).apply {
                addCategory(Intent.CATEGORY_LAUNCHER)
            }
            val resolveInfos = pm.queryIntentActivities(mainIntent, 0)
            for (ri in resolveInfos) {
                val label = ri.loadLabel(pm).toString()
                val pkg = ri.activityInfo.packageName
                if (label.equals(appName, ignoreCase = true) ||
                    label.contains(appName, ignoreCase = true) ||
                    appName.contains(label, ignoreCase = true) ||
                    pkg.contains(appName, ignoreCase = true)) {

                    val launchIntent = pm.getLaunchIntentForPackage(pkg)
                    if (launchIntent != null) {
                        launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        context.startActivity(launchIntent)
                        val spoken = if (isHindi) "$label ऐप खोली जा रही है।" else if (isUrdu) "$label ایپ کھولی جا رہی ہے۔" else "Opening $label."
                        return ToolExecutionResult(
                            spokenConfirmation = spoken,
                            displayMessage = "Launched $label",
                            actionType = "APP_LAUNCH",
                            data = mapOf("package" to pkg, "label" to label)
                        )
                    }
                }
            }
        } catch (e: Exception) {
            Log.e(tag, "Failed to query installed apps: ${e.message}")
        }

        // Fallback: Open Play Store search or Web for the app
        val marketIntent = Intent(Intent.ACTION_VIEW, Uri.parse("market://search?q=${Uri.encode(rawName)}")).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(marketIntent)
        } catch (e: Exception) {
            openUrl("https://play.google.com/store/search?q=${Uri.encode(rawName)}")
        }
        val spoken = if (isHindi) "यह ऐप डिवाइस में नहीं मिली, प्ले स्टोर पर खोजा जा रहा है।" else if (isUrdu) "یہ ایپ نہیں ملی، پلے اسٹور پر تلاش کی جا رہی ہے۔" else "App not installed on device. Searching Google Play Store for $rawName."
        return ToolExecutionResult(
            spokenConfirmation = spoken,
            displayMessage = "Searched Play Store: $rawName",
            actionType = "APP_LAUNCH"
        )
    }

    private fun performSearchInApp(appName: String, query: String, language: String): ToolExecutionResult {
        val isHindi = language.lowercase().startsWith("hi")
        val isUrdu = language.lowercase().startsWith("ur")
        val cleanApp = appName.trim().lowercase()
        val cleanQuery = query.trim()

        if (cleanQuery.isBlank()) {
            val spoken = if (isHindi) "आप क्या सर्च करना चाहते हैं?" else if (isUrdu) "آپ کیا تلاش کرنا چاہتے ہیں؟" else "What would you like me to search for?"
            return ToolExecutionResult(spokenConfirmation = spoken, displayMessage = "Query missing", isError = true)
        }

        if (cleanApp.contains("netflix") || cleanApp.contains("نیٹ فلکس") || cleanApp.contains("नेटफ्लिक्स") || cleanApp.contains("nflx")) {
            return performNetflixSearch(cleanQuery, language)
        }

        if (cleanApp.contains("youtube") || cleanApp.contains("यूट्यूब") || cleanApp.contains("یوٹیوب") || cleanApp.contains("video") || cleanApp.contains("वीडियो")) {
            val encoded = Uri.encode(cleanQuery)
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com/results?search_query=$encoded")).apply {
                setPackage("com.google.android.youtube")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            try {
                context.startActivity(intent)
            } catch (e: Exception) {
                openUrl("https://www.youtube.com/results?search_query=$encoded")
            }
            val spoken = if (isHindi) "यूट्यूब पर '$cleanQuery' खोजा जा रहा है।" else if (isUrdu) "یوٹیوب پر '$cleanQuery' تلاش کیا جا رہا ہے۔" else "Searching YouTube for '$cleanQuery'."
            return ToolExecutionResult(
                spokenConfirmation = spoken,
                displayMessage = "YouTube Search: $cleanQuery",
                actionType = "SEARCH"
            )
        }

        if (cleanApp.contains("play store") || cleanApp.contains("प्ले स्टोर") || cleanApp.contains("پلے اسٹور")) {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("market://search?q=${Uri.encode(cleanQuery)}")).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            try {
                context.startActivity(intent)
            } catch (e: Exception) {
                openUrl("https://play.google.com/store/search?q=${Uri.encode(cleanQuery)}")
            }
            val spoken = if (isHindi) "प्ले स्टोर पर '$cleanQuery' खोजा जा रहा है।" else "Searching Play Store for '$cleanQuery'."
            return ToolExecutionResult(spokenConfirmation = spoken, displayMessage = "Play Store: $cleanQuery", actionType = "SEARCH")
        }

        if (cleanApp.contains("map") || cleanApp.contains("मैप") || cleanApp.contains("نقشہ")) {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=${Uri.encode(cleanQuery)}")).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            try {
                context.startActivity(intent)
            } catch (e: Exception) {
                openUrl("https://maps.google.com/?q=${Uri.encode(cleanQuery)}")
            }
            val spoken = if (isHindi) "मैप्स पर '$cleanQuery' खोजा जा रहा है।" else "Searching Maps for '$cleanQuery'."
            return ToolExecutionResult(spokenConfirmation = spoken, displayMessage = "Maps Search: $cleanQuery", actionType = "SEARCH")
        }

        // Default to Google search
        val encoded = Uri.encode(cleanQuery)
        openUrl("https://www.google.com/search?q=$encoded")
        val spoken = if (isHindi) "'$cleanQuery' खोजा जा रहा है।" else if (isUrdu) "'$cleanQuery' تلاش کیا جا رہا ہے۔" else "Searching for '$cleanQuery'."
        return ToolExecutionResult(
            spokenConfirmation = spoken,
            displayMessage = "Search: $cleanQuery",
            actionType = "SEARCH"
        )
    }

    private fun performScrollVideo(direction: String, language: String): ToolExecutionResult {
        val isHindi = language.lowercase().startsWith("hi")
        val isUrdu = language.lowercase().startsWith("ur")
        val isUp = direction.equals("up", ignoreCase = true) ||
                   direction.equals("previous", ignoreCase = true) ||
                   direction.equals("back", ignoreCase = true)

        // Notify in-app Video Hub
        actionCallback?.onScrollVideo(if (isUp) "up" else "down")

        // Dispatch system-wide accessibility gesture (for YouTube Shorts, Instagram Reels, TikTok, etc.)
        val gestureSuccess = if (isUp) {
            JarvisAccessibilityService.scrollUp()
        } else {
            JarvisAccessibilityService.scrollDown()
        }

        val isServiceActive = JarvisAccessibilityService.isServiceEnabled()
        val spoken = when {
            gestureSuccess -> if (isHindi) "वीडियो स्क्रॉल कर दिया गया है।" else if (isUrdu) "ویڈیو اسکرول کر دی گئی ہے۔" else "Video scrolled to next."
            isServiceActive -> if (isHindi) "अगला वीडियो स्क्रॉल किया गया।" else "Next video scrolled."
            else -> {
                actionCallback?.onOpenVideoHub()
                if (isHindi) "वीडियो स्क्रॉल कर दिया गया है। अन्य ऐप्स में स्क्रॉलिंग के लिए एक्सेसिबिलिटी चालू करें।"
                else if (isUrdu) "ویڈیو اسکرول کر دی گئی۔ تمام ایپس میں اسکرول کے لیے سیٹنگز سے ایکسیسیبلٹی آن کریں۔"
                else "Video scrolled in video hub. For YouTube Shorts and Reels, enable Jarvis Accessibility Service in Settings."
            }
        }

        return ToolExecutionResult(
            spokenConfirmation = spoken,
            displayMessage = if (isUp) "SCROLL_VIDEO_UP" else "SCROLL_VIDEO_DOWN",
            actionType = "SCROLL_VIDEO",
            data = mapOf("direction" to if (isUp) "up" else "down", "gestureSuccess" to gestureSuccess)
        )
    }

    private fun performSendVideo(
        recipient: String,
        title: String,
        url: String,
        customMessage: String,
        language: String
    ): ToolExecutionResult {
        val isHindi = language.lowercase().startsWith("hi")
        val isUrdu = language.lowercase().startsWith("ur")

        val effectiveUrl = if (url.isBlank()) "https://www.youtube.com/shorts" else url
        val shareBody = buildString {
            if (customMessage.isNotBlank()) append(customMessage).append("\n\n")
            append("🎬 ").append(title).append("\n")
            append(effectiveUrl)
        }

        val isWhatsApp = recipient.contains("whatsapp", ignoreCase = true) ||
                         recipient.contains("व्हाट्सएप") ||
                         recipient.contains("واٹس")

        if (isWhatsApp) {
            val waIntent = Intent(Intent.ACTION_VIEW).apply {
                data = Uri.parse("https://api.whatsapp.com/send?text=${Uri.encode(shareBody)}")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            try {
                context.startActivity(waIntent)
            } catch (e: Exception) {
                shareGeneralText(shareBody)
            }
        } else {
            shareGeneralText(shareBody)
        }

        val spoken = when {
            isHindi -> "यह वीडियो सेंड करने के लिए शेयर ऑप्शन खोल दिया गया है।"
            isUrdu -> "ویڈیو بھیجنے کے لیے شیئر کا آپشن کھول دیا گیا ہے۔"
            else -> "Opening share options to send this video."
        }

        return ToolExecutionResult(
            spokenConfirmation = spoken,
            displayMessage = "Sent Video: $title",
            actionType = "SHARE_VIDEO",
            data = mapOf("title" to title, "url" to effectiveUrl)
        )
    }

    private fun performCallContact(name: String, language: String): ToolExecutionResult {
        val isHindi = language.lowercase().startsWith("hi")
        val isUrdu = language.lowercase().startsWith("ur")
        val cleanName = name.trim()

        if (cleanName.isBlank()) {
            val intent = Intent(Intent.ACTION_DIAL).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
            context.startActivity(intent)
            val spoken = if (isHindi) "फोन डायलर खोला जा रहा है।" else if (isUrdu) "فون ڈائلر کھولا جا رہا ہے۔" else "Opening phone dialer."
            return ToolExecutionResult(spokenConfirmation = spoken, displayMessage = "Open Dialer", actionType = "CALL")
        }

        var matchedName: String? = null
        var matchedNumber: String? = null

        try {
            val hasContactsPermission = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.READ_CONTACTS
            ) == PackageManager.PERMISSION_GRANTED

            if (hasContactsPermission) {
                val projection = arrayOf(
                    ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
                    ContactsContract.CommonDataKinds.Phone.NUMBER
                )
                val cursor = context.contentResolver.query(
                    ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                    projection,
                    "${ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME} LIKE ?",
                    arrayOf("%$cleanName%"),
                    null
                )
                cursor?.use {
                    if (it.moveToFirst()) {
                        matchedName = it.getString(it.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME))
                        matchedNumber = it.getString(it.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.NUMBER))
                    }
                }
            }
        } catch (e: Exception) {
            Log.e(tag, "Contacts query failed: ${e.message}")
        }

        if (matchedNumber != null) {
            val hasCallPermission = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CALL_PHONE
            ) == PackageManager.PERMISSION_GRANTED

            val intent = if (hasCallPermission) {
                Intent(Intent.ACTION_CALL, Uri.parse("tel:${Uri.encode(matchedNumber)}"))
            } else {
                Intent(Intent.ACTION_DIAL, Uri.parse("tel:${Uri.encode(matchedNumber)}"))
            }.apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }

            try {
                context.startActivity(intent)
                val target = matchedName ?: cleanName
                val spoken = when {
                    isHindi -> "$target को कॉल लगाया जा रहा है ($matchedNumber)।"
                    isUrdu -> "$target کو کال ملائی جا رہی ہے ($matchedNumber)۔"
                    else -> "Calling $target at $matchedNumber."
                }
                return ToolExecutionResult(
                    spokenConfirmation = spoken,
                    displayMessage = "Calling $target ($matchedNumber)",
                    actionType = "CALL",
                    data = mapOf("name" to target, "number" to matchedNumber)
                )
            } catch (e: Exception) {
                Log.e(tag, "Failed to launch call intent: ${e.message}")
            }
        }

        // Fallback: Open dialer with contact name
        val dialIntent = Intent(Intent.ACTION_DIAL).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(dialIntent)
        val spoken = when {
            isHindi -> "कांटेक्ट्स में '$cleanName' नहीं मिला। डायलर खोला जा रहा है।"
            isUrdu -> "رابطوں میں '$cleanName' نہیں ملا۔ ڈائلر کھولا جا رہا ہے۔"
            else -> "Contact '$cleanName' not found. Opening phone dialer."
        }
        return ToolExecutionResult(
            spokenConfirmation = spoken,
            displayMessage = "Contact Not Found: $cleanName",
            actionType = "CALL"
        )
    }

    private fun shareGeneralText(text: String) {
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val chooser = Intent.createChooser(sendIntent, "Send Video").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(chooser)
        } catch (e: Exception) {
            Log.e(tag, "Failed to launch share chooser: ${e.message}")
        }
    }

    private fun openUrl(url: String) {
        val fixedUrl = if (!url.startsWith("http://") && !url.startsWith("https://")) {
            "https://$url"
        } else {
            url
        }
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(fixedUrl)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }

    /**
     * Safely evaluates basic math expressions without any script engines or eval.
     */
    private fun evaluateSafeExpression(expr: String): String {
        try {
            val cleaned = expr.replace(" ", "")
                .replace("x", "*")
                .replace("X", "*")
                .replace("dividedby", "/")
                .replace("plus", "+")
                .replace("minus", "-")
                .replace("times", "*")

            // Simple tokens evaluation
            // Handles + - * / and percentages
            if (cleaned.contains("%of")) {
                val parts = cleaned.split("%of")
                val pct = parts[0].toDoubleOrNull() ?: 0.0
                val total = parts[1].toDoubleOrNull() ?: 0.0
                return formatNumber((pct / 100.0) * total)
            }

            // Simple parser
            val result = SimpleMathParser.evaluate(cleaned)
            return formatNumber(result)
        } catch (e: Exception) {
            return "Unable to calculate expression."
        }
    }

    private fun formatNumber(value: Double): String {
        return if (value == value.toLong().toDouble()) {
            value.toLong().toString()
        } else {
            String.format(java.util.Locale.US, "%.2f", value).trimEnd('0').trimEnd('.')
        }
    }

    fun toggleFlashlight(enabled: Boolean, language: String): ToolExecutionResult {
        val isHindi = language.lowercase().startsWith("hi")
        val isUrdu = language.lowercase().startsWith("ur")
        return try {
            val cameraManager = context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager
            val cameraId = cameraManager?.cameraIdList?.firstOrNull()
            if (cameraId != null) {
                cameraManager.setTorchMode(cameraId, enabled)
                onTorchChanged?.invoke(enabled)
                val spoken = if (enabled) {
                    if (isHindi) "फ्लैशलाइट चालू कर दी गई है।" else if (isUrdu) "ٹارچ آن کر دی گئی ہے۔" else "Flashlight turned on."
                } else {
                    if (isHindi) "फ्लैशलाइट बंद कर दी गई है।" else if (isUrdu) "ٹارچ بند کر دی گئی ہے۔" else "Flashlight turned off."
                }
                ToolExecutionResult(
                    spokenConfirmation = spoken,
                    displayMessage = if (enabled) "Torch: ON 🔦" else "Torch: OFF",
                    actionType = "DEVICE_CONTROL",
                    data = mapOf("torch" to enabled)
                )
            } else {
                ToolExecutionResult(
                    spokenConfirmation = if (isHindi) "फ्लैशलाइट हार्डवेयर उपलब्ध नहीं है।" else "Flashlight hardware unavailable.",
                    displayMessage = "Torch Unavailable",
                    isError = true
                )
            }
        } catch (e: Exception) {
            Log.e(tag, "Failed to toggle flashlight: ${e.message}")
            ToolExecutionResult(
                spokenConfirmation = if (isHindi) "फ्लैशलाइट नियंत्रित नहीं की जा सकी।" else "Unable to toggle flashlight.",
                displayMessage = "Torch Error: ${e.message}",
                isError = true
            )
        }
    }

    fun getBatteryStatus(language: String): ToolExecutionResult {
        val isHindi = language.lowercase().startsWith("hi")
        val isUrdu = language.lowercase().startsWith("ur")
        val ifilter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        val batteryStatus: Intent? = context.registerReceiver(null, ifilter)
        val level = batteryStatus?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = batteryStatus?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
        val pct = if (level >= 0 && scale > 0) ((level.toFloat() / scale.toFloat()) * 100).toInt() else 100
        val status = batteryStatus?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL

        val spoken = if (isHindi) {
            "डिवाइस की बैटरी $pct प्रतिशत है" + (if (isCharging) " और वर्तमान में चार्ज हो रही है।" else "।")
        } else if (isUrdu) {
            "ڈیوائس کی بیٹری $pct فیصد ہے" + (if (isCharging) " اور فی الحال چارج ہو رہی ہے۔" else "۔")
        } else {
            "Battery is at $pct percent" + (if (isCharging) " and currently charging." else ".")
        }
        return ToolExecutionResult(
            spokenConfirmation = spoken,
            displayMessage = "Battery: $pct%" + (if (isCharging) " ⚡ Charging" else ""),
            actionType = "DEVICE_STATUS",
            data = mapOf("level" to pct, "isCharging" to isCharging)
        )
    }

    fun performLaunchNetflix(language: String): ToolExecutionResult {
        val isHindi = language.lowercase().startsWith("hi")
        val isUrdu = language.lowercase().startsWith("ur")
        val pm = context.packageManager
        val intent = pm.getLaunchIntentForPackage("com.netflix.mediaclient")
            ?: pm.getLaunchIntentForPackage("com.netflix.ninja")

        if (intent != null) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        } else {
            openUrl("https://www.netflix.com")
        }

        val spoken = when {
            isUrdu -> "نیٹ فلکس کھولا جا رہا ہے۔ بہترین فلموں اور سیریز کا لطف اٹھائیں۔"
            isHindi -> "नेटफ्लिक्स खोला जा रहा है। फिल्मों और शोज़ का आनंद लें।"
            else -> "Opening Netflix for you, sir. Enjoy your entertainment."
        }
        return ToolExecutionResult(
            spokenConfirmation = spoken,
            displayMessage = "Opened Netflix 🍿",
            actionType = "APP_LAUNCH"
        )
    }

    fun performNetflixSearch(query: String, language: String): ToolExecutionResult {
        val isHindi = language.lowercase().startsWith("hi")
        val isUrdu = language.lowercase().startsWith("ur")
        val encoded = Uri.encode(query.trim())
        val deepLinkUri = Uri.parse("nflx://www.netflix.com/search?q=$encoded")
        val netflixIntent = Intent(Intent.ACTION_VIEW, deepLinkUri).apply {
            setPackage("com.netflix.mediaclient")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(netflixIntent)
        } catch (e: Exception) {
            openUrl("https://www.netflix.com/search?q=$encoded")
        }

        val spoken = when {
            isUrdu -> "نیٹ فلکس پر '$query' تلاش کیا جا رہا ہے۔"
            isHindi -> "नेटफ्लिक्स पर '$query' खोजा जा रहा है।"
            else -> "Searching Netflix for '$query'."
        }
        return ToolExecutionResult(
            spokenConfirmation = spoken,
            displayMessage = "Netflix: $query",
            actionType = "SEARCH"
        )
    }

    fun recommendNetflixTitles(genre: String, language: String): ToolExecutionResult {
        val isHindi = language.lowercase().startsWith("hi")
        val isUrdu = language.lowercase().startsWith("ur")
        val g = genre.lowercase()

        val recommendations = when {
            g.contains("sci") || g.contains("fantasy") ->
                listOf("Stranger Things", "DARK", "Black Mirror", "3 Body Problem")
            g.contains("action") || g.contains("thrill") ->
                listOf("Squid Game", "Money Heist", "Extraction 2", "The Night Agent")
            g.contains("urdu") || g.contains("hindi") || g.contains("pakistan") || g.contains("drama") ->
                listOf("Resurrection: Ertugrul", "Sacred Games", "Delhi Crime", "Railway Men")
            g.contains("crime") || g.contains("mystery") ->
                listOf("Breaking Bad", "Wednesday", "Narcos", "Mindhunter")
            else ->
                listOf("Stranger Things", "Wednesday", "Squid Game", "Money Heist", "Ertugrul")
        }

        val recList = recommendations.joinToString(", ")
        val spoken = when {
            isUrdu -> "نیٹ فلکس پر یہ شاندار ٹائٹلز تجویز کیے جا رہے ہیں: $recList۔ آپ ان میں سے کوئی بھی نام بول کر پلے کروا سکتے ہیں۔"
            isHindi -> "नेटफ्लिक्स पर आपके लिए ये बेहतरीन सुझाव हैं: $recList। आप किसी का भी नाम बोलकर सर्च कर सकते हैं।"
            else -> "Top Netflix recommendations for you, sir: $recList. Say any title to play or search."
        }

        return ToolExecutionResult(
            spokenConfirmation = spoken,
            displayMessage = "Netflix Picks: $recList",
            actionType = "RECOMMENDATION",
            data = mapOf("titles" to recommendations)
        )
    }

    fun adjustVolume(direction: String, language: String): ToolExecutionResult {
        val isHindi = language.lowercase().startsWith("hi")
        val isUrdu = language.lowercase().startsWith("ur")
        val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
        val action = direction.lowercase()

        val spoken = when {
            action.contains("up") || action.contains("बढ़ा") || action.contains("تیز") || action.contains("زیادہ") -> {
                am?.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_RAISE, AudioManager.FLAG_SHOW_UI)
                if (isUrdu) "آواز بڑھا دی گئی ہے۔" else if (isHindi) "वॉल्यूम बढ़ा दिया गया है।" else "Volume raised."
            }
            action.contains("down") || action.contains("कम") || action.contains("آہستہ") || action.contains("کم") -> {
                am?.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_LOWER, AudioManager.FLAG_SHOW_UI)
                if (isUrdu) "آواز کم کر دی گئی ہے۔" else if (isHindi) "वॉल्यूम कम कर दिया गया है।" else "Volume lowered."
            }
            action.contains("mute") || action.contains("म्यूट") || action.contains("میوٹ") || action.contains("بند") -> {
                am?.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_MUTE, AudioManager.FLAG_SHOW_UI)
                if (isUrdu) "آواز میوٹ کر دی گئی ہے۔" else if (isHindi) "वॉल्यूम म्यूट कर दिया गया है।" else "Audio muted."
            }
            else -> {
                am?.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_RAISE, AudioManager.FLAG_SHOW_UI)
                "Volume adjusted."
            }
        }

        return ToolExecutionResult(
            spokenConfirmation = spoken,
            displayMessage = "Volume: $direction",
            actionType = "DEVICE_CONTROL"
        )
    }

    fun openDeviceSetting(settingType: String, language: String): ToolExecutionResult {
        val isHindi = language.lowercase().startsWith("hi")
        val isUrdu = language.lowercase().startsWith("ur")
        val action = when (settingType.lowercase()) {
            "wifi", "wi-fi", "وائی فائی" -> Settings.ACTION_WIFI_SETTINGS
            "bluetooth", "بلوٹوتھ" -> Settings.ACTION_BLUETOOTH_SETTINGS
            "display", "brightness", "ڈسپلے" -> Settings.ACTION_DISPLAY_SETTINGS
            "sound", "volume", "آواز" -> Settings.ACTION_SOUND_SETTINGS
            else -> Settings.ACTION_SETTINGS
        }
        val intent = Intent(action).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
        try {
            context.startActivity(intent)
        } catch (e: Exception) {
            context.startActivity(Intent(Settings.ACTION_SETTINGS).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) })
        }
        val label = settingType.replaceFirstChar { it.uppercase() }
        val spoken = if (isUrdu) "$label سیٹنگز کھولی جا رہی ہیں۔" else if (isHindi) "$label सेटिंग्स खोली जा रही हैं।" else "Opening $label settings."
        return ToolExecutionResult(
            spokenConfirmation = spoken,
            displayMessage = "Opened $label Settings",
            actionType = "DEVICE_CONTROL"
        )
    }

    private fun fetchLiveWeather(
        city: String,
        isHindi: Boolean,
        isUrdu: Boolean,
        isPunjabi: Boolean
    ): ToolExecutionResult {
        try {
            val encodedCity = URLEncoder.encode(city, "UTF-8")
            val geoUrl = URL("https://geocoding-api.open-meteo.com/v1/search?name=$encodedCity&count=1&language=en&format=json")
            val geoConn = (geoUrl.openConnection() as HttpURLConnection).apply {
                connectTimeout = 5000
                readTimeout = 5000
            }
            if (geoConn.responseCode == 200) {
                val geoBody = geoConn.inputStream.bufferedReader().use { it.readText() }
                val firstPlace = JSONObject(geoBody).optJSONArray("results")?.optJSONObject(0)
                if (firstPlace != null) {
                    val lat = firstPlace.getDouble("latitude")
                    val lon = firstPlace.getDouble("longitude")
                    val resolvedName = firstPlace.optString("name").ifBlank { city }
                    val weatherUrl = URL(
                        "https://api.open-meteo.com/v1/forecast?latitude=$lat&longitude=$lon&current=temperature_2m,relative_humidity_2m,wind_speed_10m,weather_code"
                    )
                    val wConn = (weatherUrl.openConnection() as HttpURLConnection).apply {
                        connectTimeout = 5000
                        readTimeout = 5000
                    }
                    if (wConn.responseCode == 200) {
                        val wBody = wConn.inputStream.bufferedReader().use { it.readText() }
                        val current = JSONObject(wBody).optJSONObject("current")
                        if (current != null) {
                            val temp = current.optDouble("temperature_2m", 0.0)
                            val humidity = current.optInt("relative_humidity_2m", 0)
                            val wind = current.optDouble("wind_speed_10m", 0.0)
                            val code = current.optInt("weather_code", 0)
                            val condition = describeWmoWeatherCode(code)
                            val spoken = when {
                                isHindi -> "$resolvedName में इस समय मौसम $condition है, तापमान $temp डिग्री सेल्सियस और नमी $humidity प्रतिशत है।"
                                isUrdu -> "$resolvedName میں اس وقت موسم $condition ہے، درجہ حرارت $temp ڈگری سینٹی گریڈ اور نمی $humidity فیصد ہے۔"
                                isPunjabi -> "$resolvedName وچ اس ویلے موسم $condition اے، درجہ حرارت $temp ڈگری سینٹی گریڈ اے۔"
                                else -> "Live weather in $resolvedName: $condition, ${temp}°C, humidity $humidity%, wind $wind km/h."
                            }
                            return ToolExecutionResult(
                                spokenConfirmation = spoken,
                                displayMessage = "Weather ($resolvedName): ${temp}°C, $condition",
                                data = mapOf(
                                    "city" to resolvedName,
                                    "temperature" to temp,
                                    "humidity" to humidity,
                                    "windSpeed" to wind,
                                    "condition" to condition
                                ),
                                actionType = "WEATHER"
                            )
                        }
                    }
                }
            }
        } catch (e: Exception) {
            Log.w(tag, "Live weather fetch failed for $city: ${e.message}")
        }

        val unavailableMsg = when {
            isHindi -> "$city के लिए लाइव मौसम डेटा अभी प्राप्त नहीं हो सका। कृपया इंटरनेट कनेक्शन जांचें।"
            isUrdu -> "$city کے لیے لائیو موسم کی تفصیل فی الحال دستیاب نہیں۔ براہ کرم انٹرنیٹ چیک کریں۔"
            isPunjabi -> "$city لئی لائیو موسم دی معلومات ہن دستیاب نہیں، انٹرنیٹ چیک کرو۔"
            else -> "Live weather for $city is currently unavailable. Please check your internet connection."
        }
        return ToolExecutionResult(
            spokenConfirmation = unavailableMsg,
            displayMessage = "Weather Unavailable ($city)",
            isError = true,
            actionType = "WEATHER"
        )
    }

    private fun describeWmoWeatherCode(code: Int): String {
        return when (code) {
            0 -> "Clear sky"
            1, 2, 3 -> "Partly cloudy"
            45, 48 -> "Foggy"
            51, 53, 55 -> "Drizzle"
            61, 63, 65 -> "Rain"
            71, 73, 75 -> "Snow"
            80, 81, 82 -> "Rain showers"
            95, 96, 99 -> "Thunderstorm"
            else -> "Cloudy"
        }
    }
}

data class ToolExecutionResult(
    val spokenConfirmation: String,
    val displayMessage: String,
    val isError: Boolean = false,
    val actionType: String? = null,
    val data: Map<String, Any?> = emptyMap()
)

class SimpleMathParser(private val str: String) {
    private var pos = -1
    private var ch = 0

    private fun nextChar() {
        ch = if (++pos < str.length) str[pos].code else -1
    }

    private fun eat(charToEat: Int): Boolean {
        while (ch == ' '.code) nextChar()
        if (ch == charToEat) {
            nextChar()
            return true
        }
        return false
    }

    fun parse(): Double {
        nextChar()
        val x = parseExpression()
        if (pos < str.length) throw RuntimeException("Unexpected character: " + ch.toChar())
        return x
    }

    private fun parseExpression(): Double {
        var x = parseTerm()
        while (true) {
            if (eat('+'.code)) x += parseTerm()
            else if (eat('-'.code)) x -= parseTerm()
            else return x
        }
    }

    private fun parseTerm(): Double {
        var x = parseFactor()
        while (true) {
            if (eat('*'.code)) x *= parseFactor()
            else if (eat('/'.code)) {
                val divisor = parseFactor()
                if (divisor == 0.0) throw ArithmeticException("Division by zero")
                x /= divisor
            } else return x
        }
    }

    private fun parseFactor(): Double {
        if (eat('+'.code)) return parseFactor()
        if (eat('-'.code)) return -parseFactor()

        var x: Double
        val startPos = pos
        if (eat('('.code)) {
            x = parseExpression()
            eat(')'.code)
        } else if ((ch in '0'.code..'9'.code) || ch == '.'.code) {
            while ((ch in '0'.code..'9'.code) || ch == '.'.code) nextChar()
            x = str.substring(startPos, pos).toDouble()
        } else {
            throw RuntimeException("Unexpected character: " + ch.toChar())
        }

        if (eat('^'.code)) x = Math.pow(x, parseFactor())
        return x
    }

    companion object {
        fun evaluate(expr: String): Double {
            return SimpleMathParser(expr).parse()
        }
    }
}
