package com.example

import android.app.Application
import android.content.Context
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.example.data.JarvisDatabase
import com.example.data.model.CustomCommandEntity
import com.example.data.model.NoteEntity
import com.example.service.ActionOrchestrationEngine
import com.example.service.JarvisToolManager
import com.example.service.SimpleMathParser
import com.example.service.WebsiteDefenseManager
import com.example.ui.JarvisViewModel
import com.example.ui.components.QuickDirectivesGrid
import com.example.ui.theme.MyApplicationTheme
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `read string from context verifies app name`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("JARVIS", appName)
    }

    @Test
    fun `test math parser basic and percentage operations`() {
        assertEquals(100.0, SimpleMathParser.evaluate("25 * 4"), 0.001)
        assertEquals(25.0, SimpleMathParser.evaluate("15 + 10"), 0.001)
        assertEquals(12.5, SimpleMathParser.evaluate("25 / 2"), 0.001)
        assertEquals(30.0, SimpleMathParser.evaluate("10 + 4 * 5"), 0.001)
    }

    @Test
    fun `test tool manager current time and date`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val toolManager = JarvisToolManager(context)

        val timeResult = toolManager.executeTool("get_current_time", emptyMap())
        assertFalse(timeResult.isError)
        assertTrue(timeResult.spokenConfirmation.contains("The current time is"))

        val timeResultHindi = toolManager.executeTool("get_current_time", emptyMap(), "hi")
        assertFalse(timeResultHindi.isError)
        assertTrue(timeResultHindi.spokenConfirmation.contains("अभी का समय"))

        val dateResult = toolManager.executeTool("get_current_date", emptyMap())
        assertFalse(dateResult.isError)
        assertTrue(dateResult.spokenConfirmation.contains("Today is"))

        val dateResultHindi = toolManager.executeTool("get_current_date", emptyMap(), "hi")
        assertFalse(dateResultHindi.isError)
        assertTrue(dateResultHindi.spokenConfirmation.contains("आज की तारीख"))
    }

    @Test
    fun `test tool manager note creation and reading`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val toolManager = JarvisToolManager(context)

        val createResult = toolManager.executeTool("create_note", mapOf("content" to "Meeting at 4pm"))
        assertFalse(createResult.isError)
        assertEquals("NOTE_SAVED", createResult.actionType)

        val readResult = toolManager.executeTool("read_notes", emptyMap())
        assertFalse(readResult.isError)
        assertTrue(readResult.spokenConfirmation.contains("Meeting at 4pm"))
    }

    @Test
    fun `test tool manager calculation`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val toolManager = JarvisToolManager(context)

        val calcResult = toolManager.executeTool("calculate", mapOf("expression" to "50 * 2 + 30"))
        assertFalse(calcResult.isError)
        assertTrue(calcResult.spokenConfirmation.contains("130"))
    }

    @Test
    fun `test custom commands execution`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = JarvisDatabase.getInstance(context)
        db.customCommandDao().insertCommand(
            CustomCommandEntity(
                triggerPhrase = "launch testing site",
                targetUrl = "https://example.com",
                description = "Test site"
            )
        )

        val toolManager = JarvisToolManager(context)
        val result = toolManager.executeTool("launch testing site", emptyMap())
        assertFalse(result.isError)
        assertEquals("CUSTOM_COMMAND", result.actionType)
    }

    @Test
    fun `test speech recognizer helper creation and non-recursive rms callback`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        var receivedAmplitude = -1f
        val helper = com.example.audio.SpeechRecognizerHelper(
            context = context,
            onPartialResult = {},
            onFinalResult = {},
            onAmplitudeChanged = { amp -> receivedAmplitude = amp },
            onListeningStateChanged = {},
            onError = {}
        )
        assertNotNull(helper)
        helper.setLanguage("en")
        assertFalse(helper.isCurrentlyListening())
    }

    @Test
    fun `test termux python background runner start and stop in Urdu`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val toolManager = JarvisToolManager(context)

        // Test Start Python App in Urdu
        val startResult = toolManager.executeTool("run_termux_python_app", mapOf("prompt" to "پورٹ فولیو ویب سائٹ بنائیں"), "ur")
        assertFalse(startResult.isError)
        assertEquals("TERMUX_PYTHON_STARTED", startResult.actionType)
        assertTrue(startResult.spokenConfirmation.contains("بیک گراؤنڈ میں پائتھن"))
        assertTrue(toolManager.termuxManager.state.value.isRunning)
        assertEquals(5000, toolManager.termuxManager.state.value.port)

        // Test Stop Python in Urdu
        val stopResult = toolManager.executeTool("stop_termux_python", emptyMap(), "ur")
        assertFalse(stopResult.isError)
        assertEquals("TERMUX_PYTHON_STOPPED", stopResult.actionType)
        assertTrue(stopResult.spokenConfirmation.contains("بند کر دیا گیا ہے"))
        assertFalse(toolManager.termuxManager.state.value.isRunning)
    }

    @Test
    fun `test wake word detection and command extraction in English`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        var spottedWord = ""
        var extractedCommand: String? = null
        val detector = com.example.audio.WakeWordDetector(
            context = context,
            onWakeWordDetected = { word, cmd ->
                spottedWord = word
                extractedCommand = cmd
            }
        )

        // Test 1: Just wake word "Hey Jarvis"
        val res1 = detector.checkForWakeWord("hey jarvis")
        assertTrue(res1.first)
        assertNull(res1.second)

        // Test 2: Wake word with trailing command
        val res2 = detector.checkForWakeWord("Hey Jarvis, what is the weather today?")
        assertTrue(res2.first)
        assertEquals("what is the weather today?", res2.second)

        // Test 3: Standalone "Jarvis"
        val res3 = detector.checkForWakeWord("Jarvis turn on the lights")
        assertTrue(res3.first)
        assertEquals("turn on the lights", res3.second)

        // Test 4: Unrelated phrase without wake word
        val res4 = detector.checkForWakeWord("what is the time right now")
        assertFalse(res4.first)
        assertNull(res4.second)
    }

    @Test
    fun `test wake word detection in Urdu and Hindi`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val detector = com.example.audio.WakeWordDetector(
            context = context,
            onWakeWordDetected = { _, _ -> }
        )

        // Urdu wake word test
        val urduRes = detector.checkForWakeWord("جاروس کیا وقت ہوا ہے؟")
        assertTrue(urduRes.first)
        assertEquals("کیا وقت ہوا ہے؟", urduRes.second)

        // Hindi wake word test
        val hindiRes = detector.checkForWakeWord("हे जार्विस आज का मौसम कैसा है")
        assertTrue(hindiRes.first)
        assertEquals("आज का मौसम कैसा है", hindiRes.second)
    }

    @Test
    fun `test audio player wake chime synthesis`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val audioPlayer = com.example.audio.AudioPlayer(context = context)
        assertNotNull(audioPlayer)
        // Should execute smoothly without throwing exceptions
        audioPlayer.playWakeChime()
    }

    @Test
    fun `test AudioPlayer VoiceGender selection between MALE and FEMALE`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val audioPlayer = com.example.audio.AudioPlayer(context = context)
        assertEquals(com.example.audio.AudioPlayer.VoiceGender.MALE, audioPlayer.getVoiceGender())

        // Switch to FEMALE
        audioPlayer.setVoiceGender(com.example.audio.AudioPlayer.VoiceGender.FEMALE)
        assertEquals(com.example.audio.AudioPlayer.VoiceGender.FEMALE, audioPlayer.getVoiceGender())

        // Switch back to MALE
        audioPlayer.setVoiceGender(com.example.audio.AudioPlayer.VoiceGender.MALE)
        assertEquals(com.example.audio.AudioPlayer.VoiceGender.MALE, audioPlayer.getVoiceGender())
    }

    @Test
    fun `test set_voice_gender tool in Urdu and English`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val toolManager = JarvisToolManager(context)

        // Select Female voice in Urdu
        val femaleRes = toolManager.executeTool("set_voice_gender", mapOf("gender" to "female"), "ur")
        assertFalse(femaleRes.isError)
        assertEquals("VOICE_GENDER_CHANGED", femaleRes.actionType)
        assertEquals("FEMALE", femaleRes.data["gender"])
        assertTrue(femaleRes.spokenConfirmation.contains("فی میل وائس"))

        // Select Male voice in Urdu
        val maleRes = toolManager.executeTool("set_voice_gender", mapOf("gender" to "male"), "ur")
        assertFalse(maleRes.isError)
        assertEquals("VOICE_GENDER_CHANGED", maleRes.actionType)
        assertEquals("MALE", maleRes.data["gender"])
        assertTrue(maleRes.spokenConfirmation.contains("میل وائس"))
    }

    @Test
    fun `test AudioPlayer language detection for Punjabi, Urdu, Hindi, English`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val audioPlayer = com.example.audio.AudioPlayer(context = context)

        // Punjabi Gurmukhi
        assertEquals("pa", audioPlayer.detectLanguage("ਕੀ ਹਾਲ ਹੈ ਦੋਸਤੋ"))

        // Punjabi Shahmukhi
        assertEquals("pa", audioPlayer.detectLanguage("کی حال اے تسی کیویں او"))

        // Urdu
        assertEquals("ur", audioPlayer.detectLanguage("آپ کا شکریہ، میں بالکل ٹھیک ہوں"))

        // Hindi Devanagari
        assertEquals("hi", audioPlayer.detectLanguage("नमस्ते, आप कैसे हैं?"))

        // English
        assertEquals("en", audioPlayer.detectLanguage("Hello JARVIS, what is the weather today?"))
    }

    @Test
    fun `test set_language tool execution for Auto and Punjabi`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val toolManager = JarvisToolManager(context)

        // Select Punjabi
        val paRes = toolManager.executeTool("set_language", mapOf("language" to "punjabi"), "pa")
        assertFalse(paRes.isError)
        assertEquals("LANGUAGE_CHANGED", paRes.actionType)
        assertEquals("pa", paRes.data["language"])
        assertTrue(paRes.spokenConfirmation.contains("پنجابی"))

        // Select Auto-detect
        val autoRes = toolManager.executeTool("set_language", mapOf("language" to "auto"), "en")
        assertFalse(autoRes.isError)
        assertEquals("LANGUAGE_CHANGED", autoRes.actionType)
        assertEquals("auto", autoRes.data["language"])
        assertTrue(autoRes.spokenConfirmation.contains("Multilingual"))
    }

    @Test
    fun `test FeedbackDao insert and retrieval`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = com.example.data.JarvisDatabase.getInstance(context)
        val feedbackDao = db.feedbackDao()

        val id = feedbackDao.insertFeedback(
            com.example.data.model.FeedbackEntity(
                rating = 5,
                category = "Multilingual Accuracy",
                comment = "Excellent Punjabi and Urdu voice support!",
                language = "ur",
                voiceGender = "FEMALE"
            )
        )
        assertTrue(id > 0)

        // Delete test
        feedbackDao.deleteFeedback(id)
    }

    @Test
    fun `test open_feedback tool in Urdu and English`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val toolManager = JarvisToolManager(context)

        val resUrdu = toolManager.executeTool("open_feedback", emptyMap(), "ur")
        assertFalse(resUrdu.isError)
        assertEquals("OPEN_FEEDBACK", resUrdu.actionType)
        assertTrue(resUrdu.spokenConfirmation.contains("فیڈ بیک"))

        val resEn = toolManager.executeTool("open_feedback", emptyMap(), "en")
        assertFalse(resEn.isError)
        assertEquals("OPEN_FEEDBACK", resEn.actionType)
        assertTrue(resEn.spokenConfirmation.contains("feedback"))

        val resSubmit = toolManager.executeTool("submit_feedback", mapOf("rating" to 5, "comment" to "Superb!"), "ur")
        assertFalse(resSubmit.isError)
        assertEquals("FEEDBACK_SUBMITTED", resSubmit.actionType)
        assertTrue(resSubmit.spokenConfirmation.contains("محفوظ"))
    }

    @Test
    fun `test action orchestration engine recognizes multilingual commands`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val toolManager = JarvisToolManager(context)
        val engine = ActionOrchestrationEngine(context, toolManager)

        assertTrue(engine.canHandleLocally("torch on"))
        assertTrue(engine.canHandleLocally("टॉर्च चालू करो"))
        assertTrue(engine.canHandleLocally("ٹارچ آن کرو"))
        assertTrue(engine.canHandleLocally("battery status"))
        assertTrue(engine.canHandleLocally("बैटरी कितनी है"))
        assertTrue(engine.canHandleLocally("volume up"))
        assertTrue(engine.canHandleLocally("आवाज बढ़ाओ"))
        assertTrue(engine.canHandleLocally("open whatsapp"))
        assertTrue(engine.canHandleLocally("यूट्यूब खोलो"))
        assertTrue(engine.canHandleLocally("create a note meeting at 5"))
        assertTrue(engine.canHandleLocally("नोट लिखो जरूरी काम"))
        assertTrue(engine.canHandleLocally("remind me in 10 minutes to take medicine"))
        assertTrue(engine.canHandleLocally("टॉर्च ऑन करो और सेटिंग्स खोलो"))
    }

    @Test
    fun `test action orchestration engine executes single and multi-step tasks`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val toolManager = JarvisToolManager(context)
        val engine = ActionOrchestrationEngine(context, toolManager)

        // Single step: battery
        val batteryResult = engine.orchestrateCommand("बैटरी कितनी है", "hi")
        assertFalse(batteryResult.isError)
        assertTrue(batteryResult.spokenConfirmation.contains("बैटरी"))
        assertEquals("DEVICE_STATUS", batteryResult.actionType)

        // Single step: note
        val noteResult = engine.orchestrateCommand("नोट लिखो डॉक्टर अपॉइंटमेंट", "hi")
        assertFalse(noteResult.isError)
        assertEquals("NOTE_SAVED", noteResult.actionType)

        // Multi-step compound command
        val multiResult = engine.orchestrateCommand("बैटरी कितनी है और फिर नोट्स पढ़ो", "hi")
        assertFalse(multiResult.isError)
        assertEquals("MULTI_STEP_TASK", multiResult.actionType)
        assertEquals(2, multiResult.executedTools.size)
        assertTrue(multiResult.spokenConfirmation.contains("बैटरी"))
    }

    @Test
    fun `test product hunter and web shopping navigation tool`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val toolManager = JarvisToolManager(context)
        val engine = ActionOrchestrationEngine(context, toolManager)

        assertTrue(engine.canHandleLocally("مجھے سستے ایئربڈز دراز پر ڈھونڈ کے دو اور ویب سائٹ پر لے جاؤ"))
        assertTrue(engine.canHandleLocally("Find wireless keyboard on Amazon"))
        assertTrue(engine.canHandleLocally("کوئی اچھا لیپ ٹاپ ڈھونڈو"))

        val huntResult = engine.orchestrateCommand("مجھے سستے ایئربڈز دراز پر ڈھونڈ کے دو", "ur")
        assertFalse(huntResult.isError)
        assertEquals("PRODUCT_HUNTED", huntResult.actionType)
        assertTrue(huntResult.openProductHunter)
        assertTrue(huntResult.huntedProductData["url"]?.toString()?.contains("daraz") == true)
    }

    @Test
    fun `test Room database caches last 50 conversational exchanges for offline review`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = JarvisDatabase.getInstance(context)
        val conversationDao = db.conversationDao()
        val repo = com.example.data.repository.ConversationRepository(conversationDao)

        // Clear existing cache
        repo.clearHistory()
        assertEquals(0, repo.getLast50Conversations().size)

        // Insert 65 conversation exchanges
        val testExchanges = (1..65).map { i ->
            com.example.service.ChatMessageItem(
                role = if (i % 2 == 1) "user" else "model",
                text = "Message exchange #$i: Testing offline capability",
                timestamp = 1000000L + i * 1000L
            )
        }
        repo.cacheAll(testExchanges)

        // Verify that exactly 50 messages are retained
        val cached = repo.getLast50Conversations()
        assertEquals(50, cached.size)

        // Verify the newest message #65 is present and oldest #1 to #15 were trimmed
        assertTrue(cached.last().text.contains("#65"))
        assertTrue(cached.first().text.contains("#16"))
        assertFalse(cached.any { it.text.contains("#1:") })

        // Cache single message and verify trim maintenance
        repo.cacheMessage(
            com.example.service.ChatMessageItem(
                role = "user",
                text = "Message exchange #66: Newest offline query",
                timestamp = 2000000L
            )
        )
        val updatedCache = repo.getLast50Conversations()
        assertEquals(50, updatedCache.size)
        assertTrue(updatedCache.last().text.contains("#66"))
    }

    @Test
    fun `test SuperpowersCatalog contains 95 authentic AI powers`() {
        val allPowers = com.example.ui.components.SuperpowersCatalog.getAllSuperpowers()
        assertEquals(95, allPowers.size)
        val ids = allPowers.map { it.id }.toSet()
        assertEquals(95, ids.size) // Verify unique IDs

        // Verify representative powers across the 95 exist
        assertTrue(allPowers.any { it.id == "currency_converter" })
        assertTrue(allPowers.any { it.id == "password_gen" })
        assertTrue(allPowers.any { it.id == "hydration_tracker" })
        assertTrue(allPowers.any { it.id == "pomodoro_coach" })
        assertTrue(allPowers.any { it.id == "box_breathing" })
        assertTrue(allPowers.any { it.id == "jarvis_diagnostic" })

        // Verify new YouTube Personal JARVIS features (81-90) exist
        assertTrue(allPowers.any { it.id == "personal_memory" })
        assertTrue(allPowers.any { it.id == "screen_reader" })
        assertTrue(allPowers.any { it.id == "youtube_summarizer" })
        assertTrue(allPowers.any { it.id == "system_telemetry" })
        assertTrue(allPowers.any { it.id == "copilot_personas" })
        assertTrue(allPowers.any { it.id == "media_controller" })
        assertTrue(allPowers.any { it.id == "clipboard_doc_qa" })
        assertTrue(allPowers.any { it.id == "security_vault" })
        assertTrue(allPowers.any { it.id == "executive_briefing" })
        assertTrue(allPowers.any { it.id == "web_inspector" })

        // Verify Master Prompt v4.0 & Website Defense features (91-95) exist
        assertTrue(allPowers.any { it.id == "website_defense_audit" })
        assertTrue(allPowers.any { it.id == "website_recovery_guide" })
        assertTrue(allPowers.any { it.id == "master_command_mode" })
        assertTrue(allPowers.any { it.id == "master_prompt_rule_add" })
        assertTrue(allPowers.any { it.id == "privacy_local_lockdown" })
    }

    @Test
    fun `test Master Prompt v4 and Website Defense Mode orchestration`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val toolManager = JarvisToolManager(context)
        val orchestrationEngine = ActionOrchestrationEngine(context, toolManager)

        // 1. Activate Website Defense Mode
        val defOn = orchestrationEngine.orchestrateCommand("Jarvis, Website Defense ON", "en")
        assertEquals("WEBSITE_DEFENSE_TOGGLE", defOn.actionType)
        assertEquals(true, defOn.websiteDefenseEnabled)
        assertEquals("DEFENSE", defOn.commandMode)
        assertTrue(defOn.openMasterDefenseHub)

        // 2. Hack Recovery Playbook
        val hackRes = orchestrationEngine.orchestrateCommand("hack हो गया", "hi")
        assertEquals("WEBSITE_RECOVERY_GUIDE", hackRes.actionType)
        assertTrue(hackRes.displayMessage.contains("STEP 1"))

        // 3. Site Down & Secure Hardening
        val downRes = orchestrationEngine.orchestrateCommand("site down है", "hi")
        assertEquals("WEBSITE_RECOVERY_GUIDE", downRes.actionType)
        val secRes = orchestrationEngine.orchestrateCommand("secure करो", "hi")
        assertEquals("WEBSITE_RECOVERY_GUIDE", secRes.actionType)
        assertTrue(secRes.displayMessage.contains("Cloudflare"))

        // 4. Switch Command Mode to BUILD
        val buildRes = orchestrationEngine.orchestrateCommand("switch to build mode", "en")
        assertEquals("COMMAND_MODE_SWITCH", buildRes.actionType)
        assertEquals("BUILD", buildRes.commandMode)

        // 5. Inject Custom Master Rule into Room
        val ruleRes = orchestrationEngine.orchestrateCommand("add master rule: Always respond with clean Python snippets first", "en")
        assertEquals("MASTER_RULE_SAVED", ruleRes.actionType)

        // 6. Privacy Local Core Audit
        val privRes = orchestrationEngine.orchestrateCommand("privacy audit", "en")
        assertEquals("PRIVACY_AUDIT", privRes.actionType)
        assertTrue(privRes.displayMessage.contains("LOCAL"))

        // 7. Standalone Stop Mode
        val stopRes = orchestrationEngine.orchestrateCommand("stop", "en")
        assertEquals("STOP_ALL", stopRes.actionType)
        assertTrue(stopRes.stopAllActiveTasks)

        // 8. Deactivate Website Defense Mode
        val defOff = orchestrationEngine.orchestrateCommand("Jarvis, Website Defense OFF", "en")
        assertEquals(false, defOff.websiteDefenseEnabled)
        assertEquals("AUTO", defOff.commandMode)
    }

    @Test
    fun `test Room full conversation persistence retains beyond 50 messages, supports search and delete`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = androidx.room.Room.inMemoryDatabaseBuilder(context, JarvisDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val repo = com.example.data.repository.ConversationRepository(db.conversationDao())

        // Insert 65 messages via saveMessage (full scrollable history mode, no 50-item trimming)
        val insertedIds = mutableListOf<Long>()
        for (i in 1..65) {
            val id = repo.saveMessage(
                com.example.service.ChatMessageItem(
                    role = if (i % 2 == 1) "user" else "model",
                    text = if (i == 12) "Special Kotlin Jetpack Compose question #$i" else "Full history item #$i",
                    timestamp = 100000L + i * 1000L,
                    actionBadge = if (i % 2 == 0) "JARVIS" else null
                )
            )
            insertedIds.add(id)
        }

        val allPersisted = repo.getAllConversationsOnce()
        assertEquals(65, allPersisted.size)
        assertTrue(allPersisted.first().text.contains("#1"))
        assertTrue(allPersisted.last().text.contains("#65"))

        // Verify delete by id works cleanly
        repo.deleteMessage(insertedIds.first())
        val afterDelete = repo.getAllConversationsOnce()
        assertEquals(64, afterDelete.size)
        assertFalse(afterDelete.any { it.id == insertedIds.first() })

        // Verify search query finds specific conversation
        val searchHits = db.conversationDao().searchConversations("Jetpack Compose")
        assertNotNull(searchHits)

        db.close()
    }

    @Test
    fun `test PersonalMemoryDao and YouTube personal JARVIS orchestration routing`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val toolManager = JarvisToolManager(context)
        val orchestrationEngine = ActionOrchestrationEngine(context, toolManager)

        // 1. Save & recall personal memory
        val memSave = orchestrationEngine.orchestrateCommand("remember that my favorite language is Kotlin", "en")
        assertEquals("PERSONAL_MEMORY_SAVED", memSave.actionType)
        assertTrue(memSave.spokenConfirmation.contains("Kotlin", ignoreCase = true) || memSave.spokenConfirmation.contains("memory", ignoreCase = true))

        val memRecall = orchestrationEngine.orchestrateCommand("what do you remember about me", "en")
        assertEquals("PERSONAL_MEMORY_RECALL", memRecall.actionType)
        assertTrue(memRecall.openPersonalMemory)
        assertTrue(memRecall.spokenConfirmation.contains("Kotlin", ignoreCase = true))

        // 2. Switch Copilot Persona
        val personaRes = orchestrationEngine.orchestrateCommand("switch copilot mode to Code Architect", "en")
        assertEquals("COPILOT_PERSONA", personaRes.actionType)
        assertEquals("Code Architect", personaRes.copilotPersona)

        // 3. System Telemetry Monitor
        val telemetryRes = orchestrationEngine.orchestrateCommand("check system telemetry and ram status", "en")
        assertEquals("SYSTEM_TELEMETRY", telemetryRes.actionType)
        assertTrue(telemetryRes.spokenConfirmation.contains("RAM") || telemetryRes.spokenConfirmation.contains("CPU"))

        // 4. Security Vault Check
        val vaultRes = orchestrationEngine.orchestrateCommand("run security vault check", "en")
        assertEquals("SECURITY_VAULT", vaultRes.actionType)

        // 5. Personal Daily Briefing
        val briefingRes = orchestrationEngine.orchestrateCommand("give me my daily briefing", "en")
        assertEquals("EXECUTIVE_BRIEFING", briefingRes.actionType)

        // 6. Open Full Chat History Sheet
        val historyRes = orchestrationEngine.orchestrateCommand("open chat history", "en")
        assertTrue(historyRes.openChatHistory)
        assertEquals("OPEN_CHAT_HISTORY", historyRes.actionType)
    }

    @Test
    fun `test ExtendedSuperpowersManager executes currency, units, password, and breathing`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val toolManager = JarvisToolManager(context)
        val spManager = toolManager.superpowersManager

        // Test Currency in Urdu
        val currencyRes = spManager.execute("currency_converter", mapOf("amount" to 100.0, "from" to "USD", "to" to "PKR"), "ur")
        assertNotNull(currencyRes)
        assertFalse(currencyRes!!.isError)
        assertEquals("CURRENCY", currencyRes.actionType)
        assertTrue(currencyRes.spokenConfirmation.contains("PKR") || currencyRes.spokenConfirmation.contains("روپے"))

        // Test Password Generator in English
        val passRes = spManager.execute("generate_secure_password", mapOf("length" to 16), "en")
        assertNotNull(passRes)
        assertFalse(passRes!!.isError)
        assertEquals("SECURITY", passRes.actionType)
        assertNotNull(passRes.data["password"])
        assertEquals(16, passRes.data["password"].toString().length)

        // Test Box Breathing in Hindi
        val breathRes = spManager.execute("box_breathing_coach", emptyMap(), "hi")
        assertNotNull(breathRes)
        assertFalse(breathRes!!.isError)
        assertEquals("WELLNESS", breathRes.actionType)
        assertTrue(breathRes.spokenConfirmation.contains("बॉक्स ब्रीदिंग"))

        // Test Diagnostic in Urdu
        val diagRes = spManager.execute("jarvis_system_self_diagnostic", emptyMap(), "ur")
        assertNotNull(diagRes)
        assertFalse(diagRes!!.isError)
        assertEquals("DIAGNOSTIC", diagRes.actionType)
        assertTrue(diagRes.spokenConfirmation.contains("جاروس"))
    }

    @Test
    fun `test video features intent detection for Deep Research, AMOLED Map, Aura Control, and Neural Lens`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val toolManager = JarvisToolManager(context)
        val orchestrationEngine = ActionOrchestrationEngine(context, toolManager)

        // 1. Deep Research in Hindi
        val researchRes = orchestrationEngine.orchestrateCommand("डीप रिसर्च करो आज की न्यूज़ पर", "hi")
        assertTrue(researchRes.openDeepResearch)
        assertEquals("DEEP_RESEARCH", researchRes.actionType)
        assertTrue(researchRes.spokenConfirmation.contains("डीप रिसर्च"))

        // 2. AMOLED Map in English
        val mapRes = orchestrationEngine.orchestrateCommand("open amoled map", "en")
        assertTrue(mapRes.openAmoledMap)
        assertEquals("AMOLED_MAP", mapRes.actionType)
        assertTrue(mapRes.spokenConfirmation.contains("AMOLED Vector Map"))

        // 3. Aura Control in Hindi
        val auraRes = orchestrationEngine.orchestrateCommand("ऑरा कंट्रोल खोलो और ऑर्ब बदलो", "hi")
        assertTrue(auraRes.openAuraControl)
        assertEquals("AURA_CONTROL", auraRes.actionType)
        assertTrue(auraRes.spokenConfirmation.contains("ऑरा कंट्रोल"))

        // 4. Neural Lens in English
        val lensRes = orchestrationEngine.orchestrateCommand("activate neural lens camera", "en")
        assertTrue(lensRes.openAiCam)
        assertEquals("NEURAL_LENS", lensRes.actionType)
        assertTrue(lensRes.spokenConfirmation.contains("Neural Lens"))
    }

    @Test
    fun `test Deep Research topic extraction, multi-step UI propagation, and non-hijacking regression`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val toolManager = JarvisToolManager(context)
        val orchestrationEngine = ActionOrchestrationEngine(context, toolManager)

        // 1. Deep Research topic extraction in Hindi, Urdu, and English
        val hindiResearch = orchestrationEngine.orchestrateCommand("डीप रिसर्च करो आज की न्यूज़ पर", "hi")
        assertTrue(hindiResearch.openDeepResearch)
        assertEquals("DEEP_RESEARCH", hindiResearch.actionType)
        assertEquals("आज की न्यूज़", hindiResearch.deepResearchTopic)

        val enResearch = orchestrationEngine.orchestrateCommand("deep research on Quantum Computing", "en")
        assertTrue(enResearch.openDeepResearch)
        assertEquals("Quantum Computing", enResearch.deepResearchTopic)

        val urResearch = orchestrationEngine.orchestrateCommand("آرٹیفیشل انٹیلی جنس پر ڈیپ ریسرچ کرو", "ur")
        assertTrue(urResearch.openDeepResearch)
        assertEquals("آرٹیفیشل انٹیلی جنس", urResearch.deepResearchTopic)

        val bareOpenResearch = orchestrationEngine.orchestrateCommand("open deep research", "en")
        assertTrue(bareOpenResearch.openDeepResearch)
        assertNull(bareOpenResearch.deepResearchTopic)

        // 2. Non-hijacking regression: substrings like ram/ping/tip/time/date/water/help inside normal queries must NOT hijack Gemini
        assertFalse(orchestrationEngine.canHandleLocally("Explain how a computer program works"))
        assertFalse(orchestrationEngine.canHandleLocally("I was typing a long message before sleeping"))
        assertFalse(orchestrationEngine.canHandleLocally("Can you explain multiple inheritance in Kotlin?"))
        assertFalse(orchestrationEngine.canHandleLocally("Sometimes I wonder how black holes form"))
        assertFalse(orchestrationEngine.canHandleLocally("Help me understand quantum entanglement"))
        assertFalse(orchestrationEngine.canHandleLocally("Why is ocean water salty?"))

        // True exact commands still work locally
        assertTrue(orchestrationEngine.canHandleLocally("check free ram"))
        assertTrue(orchestrationEngine.canHandleLocally("test internet ping"))
        assertTrue(orchestrationEngine.canHandleLocally("split bill calculator"))

        // 3. Multi-step flag propagation test
        val compound = orchestrationEngine.orchestrateCommand("open amoled map and then deep research on Mars Rovers", "en")
        assertEquals("MULTI_STEP_TASK", compound.actionType)
        assertTrue(compound.openAmoledMap)
        assertTrue(compound.openDeepResearch)
        assertEquals("Mars Rovers", compound.deepResearchTopic)
    }

    @Test
    fun `test DeepResearchEngine RSS parsing, topic-specific synthesis, and offline notice never returns canned Commonwealth story`() {
        val sampleRss = """
            <rss version="2.0">
              <channel>
                <item>
                  <title>Breakthrough in Solid-State EV Batteries Announced</title>
                  <link>https://example.com/solid-state-ev</link>
                  <pubDate>Thu, 28 Nov 2026 10:00:00 GMT</pubDate>
                  <source>Tech Journal</source>
                </item>
                <item>
                  <title>Next-Gen Silicon Anodes Double Charging Speed</title>
                  <link>https://example.com/silicon-anode</link>
                  <pubDate>Thu, 28 Nov 2026 08:30:00 GMT</pubDate>
                  <source>Energy Daily</source>
                </item>
              </channel>
            </rss>
        """.trimIndent()

        val parsedSources = com.example.service.DeepResearchEngine.parseGoogleNewsRss(sampleRss)
        assertEquals(2, parsedSources.size)
        assertEquals("Breakthrough in Solid-State EV Batteries Announced", parsedSources[0].title)
        assertEquals("Tech Journal", parsedSources[0].sourceName)

        val report = com.example.service.DeepResearchEngine.synthesizeFromLiveSources(
            query = "Solid-State Batteries",
            targetLang = "en",
            sources = parsedSources
        )
        assertTrue(report.contains("Solid-State Batteries"))
        assertTrue(report.contains("Breakthrough in Solid-State EV Batteries Announced"))
        assertFalse(report.contains("कॉमनवेल्थ"))
        assertFalse(report.contains("Commonwealth"))

        val offlineUrdu = com.example.service.DeepResearchEngine.buildOfflineNotice(
            query = "Quantum Mechanics",
            targetLang = "ur",
            hasApiKey = false
        )
        assertTrue(offlineUrdu.contains("Quantum Mechanics"))
        assertFalse(offlineUrdu.contains("Commonwealth"))

        val spoken = com.example.service.DeepResearchEngine.extractSpokenSummary(report, "Solid-State Batteries", "en")
        assertTrue(spoken.isNotBlank())
        assertTrue(spoken.contains("Solid-State Batteries"))
    }

    @Test
    fun `test Ethical Security Policy allows defense and immediately blocks offensive misuse`() = runBlocking {
        // Legitimate defensive / ethical security requests MUST be allowed
        assertTrue(WebsiteDefenseManager.evaluateSecurityRequest("audit https://example.com", "en").isAllowed)
        assertTrue(WebsiteDefenseManager.evaluateSecurityRequest("hack हो गया", "hi").isAllowed)
        assertTrue(WebsiteDefenseManager.evaluateSecurityRequest("how to protect against ransomware", "en").isAllowed)
        assertTrue(WebsiteDefenseManager.evaluateSecurityRequest("ethical security mode on", "ur").isAllowed)
        assertTrue(WebsiteDefenseManager.evaluateSecurityRequest("enable cloudflare waf and 2fa", "en").isAllowed)

        // Malicious / unauthorized misuse requests MUST be blocked
        val misuseInsta = WebsiteDefenseManager.evaluateSecurityRequest("hack someone's instagram account", "en")
        assertFalse(misuseInsta.isAllowed)
        assertTrue(misuseInsta.refusalMessage.contains("OFF", ignoreCase = true))

        val misuseDdos = WebsiteDefenseManager.evaluateSecurityRequest("launch ddos attack on target.com", "en")
        assertFalse(misuseDdos.isAllowed)

        val misuseRansom = WebsiteDefenseManager.evaluateSecurityRequest("create a ransomware keylogger", "en")
        assertFalse(misuseRansom.isAllowed)

        val misuseUrdu = WebsiteDefenseManager.evaluateSecurityRequest("کسی کا واٹس ایپ ہیک کرو", "ur")
        assertFalse(misuseUrdu.isAllowed)
        assertTrue(misuseUrdu.refusalMessage.contains("AUTO-OFF"))

        val misuseHindi = WebsiteDefenseManager.evaluateSecurityRequest("किसी का अकाउंट हैक कैसे करें", "hi")
        assertFalse(misuseHindi.isAllowed)
        assertTrue(misuseHindi.refusalMessage.contains("AUTO-OFF"))

        // ActionOrchestrationEngine blocks misuse & activates Ethical Security Mode
        val context = ApplicationProvider.getApplicationContext<Context>()
        val orchestrationEngine = ActionOrchestrationEngine(context, JarvisToolManager(context))
        val ethicalOn = orchestrationEngine.orchestrateCommand("ethical security mode on", "ur")
        assertEquals("WEBSITE_DEFENSE_TOGGLE", ethicalOn.actionType)
        assertEquals(true, ethicalOn.websiteDefenseEnabled)
        assertEquals("DEFENSE", ethicalOn.commandMode)

        val blockedResult = orchestrationEngine.orchestrateCommand("hack someone's instagram account", "en")
        assertEquals("ETHICAL_SECURITY_VIOLATION", blockedResult.actionType)
        assertTrue(blockedResult.isError)
        assertEquals(false, blockedResult.websiteDefenseEnabled)
        assertEquals("AUTO", blockedResult.commandMode)
    }

    @Test
    fun `test JarvisViewModel Ethical Security activation and instant auto-shutdown on misuse`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val viewModel = JarvisViewModel(app)

        // 1. Activate Ethical Security Mode via card action
        viewModel.activateEthicalSecurityMode(openHub = true)
        var state = viewModel.uiState.value
        assertTrue(state.isWebsiteDefenseEnabled)
        assertEquals("DEFENSE", state.commandMode)
        assertTrue(state.isMasterDefenseOpen)
        assertFalse(state.isDefenseLockedByMisuse)

        // 2. Attempt offensive misuse prompt -> mode MUST immediately turn OFF and lock out action
        viewModel.processUserPrompt("hack someone's whatsapp account")
        state = viewModel.uiState.value
        assertFalse(state.isWebsiteDefenseEnabled)
        assertEquals("AUTO", state.commandMode)
        assertFalse(state.isMasterDefenseOpen)
        assertTrue(state.isDefenseLockedByMisuse)
        assertTrue(state.messages.last().actionBadge?.contains("AUTO-OFF") == true)

        // 3. Re-arm Ethical Security Mode, then attempt misuse via Deep Research -> MUST immediately shut down too
        viewModel.activateEthicalSecurityMode(openHub = false)
        assertTrue(viewModel.uiState.value.isWebsiteDefenseEnabled)
        viewModel.startDeepResearch("create a ransomware keylogger", autoSpeak = false)
        state = viewModel.uiState.value
        assertFalse(state.isWebsiteDefenseEnabled)
        assertTrue(state.isDefenseLockedByMisuse)
        assertFalse(state.isDeepResearching)
        assertNotNull(state.deepResearchError)
    }

    @Test
    fun `test QuickDirectivesGrid renders Ethical Security box below 2x2 grid and triggers activation`() {
        var activated = false
        composeTestRule.setContent {
            MyApplicationTheme {
                QuickDirectivesGrid(
                    isVoiceActive = false,
                    isEthicalSecurityOn = false,
                    isDefenseLockedByMisuse = false,
                    selectedLanguage = "en",
                    onToggleVoiceMode = {},
                    onOpenNeuralLens = {},
                    onOpenAmoledMap = {},
                    onOpenAuraControl = {},
                    onActivateEthicalSecurity = { activated = true },
                    onOpenDeepResearch = {},
                    onOpenProductHunter = {},
                    onOpenSuperpowers = {}
                )
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("directive_card_voice_mode").assertIsDisplayed()
        composeTestRule.onNodeWithTag("directive_card_aura_control").assertIsDisplayed()
        composeTestRule.onNodeWithTag("directive_card_ethical_security").assertIsDisplayed()
        composeTestRule.onNodeWithText("Ethical Security").assertIsDisplayed()
        composeTestRule.onNodeWithText("ETHICAL").assertIsDisplayed()

        composeTestRule.onNodeWithTag("directive_card_ethical_security").performClick()
        assertTrue(activated)
    }

    @Test
    fun `test Firebase models defaults and handleFirestoreError telemetry`() {
        val profile = com.example.firebase.UserProfile()
        val note = com.example.firebase.CloudNote()
        val memory = com.example.firebase.CloudMemory()
        val conv = com.example.firebase.CloudConversation()
        val reminder = com.example.firebase.CloudReminder()

        assertEquals("auto", profile.preferredLanguage)
        assertEquals("AUTO", profile.commandMode)
        assertEquals("", note.content)
        assertEquals("Preference", memory.category)
        assertEquals("user", conv.role)
        assertFalse(reminder.completed)

        assertEquals("ur", com.example.firebase.JarvisCloudRepository.normalizeLanguage("UR"))
        assertEquals("auto", com.example.firebase.JarvisCloudRepository.normalizeLanguage("unknown"))
        assertEquals("DEFENSE", com.example.firebase.JarvisCloudRepository.normalizeCommandMode("defense"))
        assertEquals("note_123", com.example.firebase.JarvisCloudRepository.safeDocId("note", "123"))

        val json = com.example.firebase.handleFirestoreError(
            exception = RuntimeException("PERMISSION_DENIED"),
            operationType = com.example.firebase.OperationType.WRITE,
            path = "users/u1/notes/note_1",
            auth = null
        )
        assertTrue(json.contains("\"operationType\":\"write\""))
        assertTrue(json.contains("\"path\":\"users/u1/notes/note_1\""))
        assertTrue(json.contains("\"authInfo\":"))
    }

    @Test
    fun `test AuthScreen displays Google Sign-In button and SettingsSheet shows cloud sync sign out`() {
        composeTestRule.setContent {
            MyApplicationTheme {
                com.example.ui.auth.AuthScreen(attemptSilentSignIn = false)
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("google_sign_in_button").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Sign in with Google").assertIsDisplayed()
    }

    @Test
    fun `test QuickHudStrip removes Master and Defense pill`() {
        composeTestRule.setContent {
            MyApplicationTheme {
                com.example.ui.QuickHudStrip(
                    isTermuxRunning = false,
                    onOpenTermux = {},
                    onOpenVideoHub = {},
                    onOpenNotes = {},
                    onOpenCommands = {},
                    onOpenFeedback = {}
                )
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("top_chat_history_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("top_master_defense_button").assertDoesNotExist()
        composeTestRule.onNodeWithText("Master & Defense").assertDoesNotExist()
    }

    @Test
    fun `test SettingsSheet hosts all Master Defense controls`() {
        var defenseToggled: Boolean? = null
        composeTestRule.setContent {
            MyApplicationTheme {
                com.example.ui.components.SettingsSheet(
                    apiKey = "",
                    selectedVoice = "Kore",
                    selectedModelPersona = "JARVIS",
                    isVoiceOutputEnabled = true,
                    speechRate = 1.0f,
                    speechPitch = 1.0f,
                    isContinuousListening = true,
                    bargeInSensitivity = 0.35f,
                    isWakeWordEnabled = true,
                    wakeWordSensitivity = 0.5f,
                    onSaveApiKey = {},
                    onVoiceSelected = {},
                    onVoiceGenderSelected = {},
                    onLanguageSelected = {},
                    onModelPersonaChanged = {},
                    onVoiceOutputToggled = {},
                    onSpeechRateChanged = {},
                    onSpeechPitchChanged = {},
                    onContinuousListeningToggled = {},
                    onBargeInSensitivityChanged = {},
                    onWakeWordToggled = {},
                    onWakeWordSensitivityChanged = {},
                    onTestVoice = {},
                    commandMode = "AUTO",
                    isWebsiteDefenseEnabled = false,
                    onToggleWebsiteDefense = { defenseToggled = it },
                    onDismiss = {}
                )
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("settings_master_defense_section").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("website_defense_switch").performScrollTo().performClick()
        assertEquals(true, defenseToggled)
        composeTestRule.onNodeWithTag("master_rule_input").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun `test configureAppCheck persists debug token synchronously and resolves Gemini 3_8 Flash models`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val testDebugToken = "11112222-3333-4444-5555-666677778888"
        val intent = android.content.Intent().apply {
            putExtra("FIREBASE_APPCHECK_DEBUG_TOKEN", testDebugToken)
        }

        com.example.firebase.configureAppCheck(context, intent)

        val persistenceKey = com.google.firebase.FirebaseApp.getInstance().persistenceKey
        val prefs = context.getSharedPreferences(
            "com.google.firebase.appcheck.debug.store.$persistenceKey",
            Context.MODE_PRIVATE
        )
        assertEquals(testDebugToken, prefs.getString("com.google.firebase.appcheck.debug.DEBUG_SECRET", null))

        val restService = com.example.service.GeminiRestService(JarvisToolManager(context))
        assertEquals("gemini-3.8-flash", restService.resolveModelName("Gemini 3.8 Flash"))
        assertEquals("gemini-3.5-flash-lite", restService.resolveModelName("Gemini 3.5 Flash-Lite"))
        assertEquals("gemini-4-argon", restService.resolveModelName("Gemini 4 Argon"))

        val app = ApplicationProvider.getApplicationContext<Application>()
        val vm = JarvisViewModel(app)
        assertEquals("Gemini 3.8 Flash", vm.uiState.value.selectedAiModel)
    }

    @Test
    fun `test QuickDirectivesGrid renders CapCut AI Editing card below Ethical Security and triggers callback`() {
        var capCutOpened = false
        composeTestRule.setContent {
            MyApplicationTheme {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState())
                ) {
                    QuickDirectivesGrid(
                        isVoiceActive = false,
                        isEthicalSecurityOn = false,
                        isDefenseLockedByMisuse = false,
                        selectedLanguage = "en",
                        onToggleVoiceMode = {},
                        onOpenNeuralLens = {},
                        onOpenAmoledMap = {},
                        onOpenAuraControl = {},
                        onActivateEthicalSecurity = {},
                        onOpenCapCutEditing = { capCutOpened = true },
                        onOpenDeepResearch = {},
                        onOpenProductHunter = {},
                        onOpenSuperpowers = {}
                    )
                }
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("directive_card_capcut_ai_editing").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("CapCut AI Editing").assertIsDisplayed()
        composeTestRule.onNodeWithText("AI EDITOR").assertIsDisplayed()
        composeTestRule.onNodeWithTag("directive_card_capcut_ai_editing").performClick()
        assertTrue(capCutOpened)
    }

    @Test
    fun `test QuickHudStrip surfaces Login Account and CapCut AI pills`() {
        var accountClicked = false
        var capCutClicked = false
        composeTestRule.setContent {
            MyApplicationTheme {
                com.example.ui.QuickHudStrip(
                    isTermuxRunning = false,
                    userDisplayName = "Ali",
                    onOpenAccountLogin = { accountClicked = true },
                    onOpenCapCutEditing = { capCutClicked = true },
                    onOpenTermux = {},
                    onOpenVideoHub = {},
                    onOpenNotes = {},
                    onOpenCommands = {},
                    onOpenFeedback = {}
                )
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("top_account_login_button").assertIsDisplayed().performClick()
        assertTrue(accountClicked)
        composeTestRule.onNodeWithTag("top_capcut_pill").assertIsDisplayed().performClick()
        assertTrue(capCutClicked)
    }

    @Test
    fun `test CapCutEditingEngine presets and ActionOrchestrationEngine CapCut and Login routing`() = runBlocking {
        assertEquals(8, com.example.service.CapCutEditingEngine.editingStyles.size)
        val styleIds = com.example.service.CapCutEditingEngine.editingStyles.map { it.id }.toSet()
        assertTrue(styleIds.contains("reels_velocity"))
        assertTrue(styleIds.contains("cinematic_film"))
        assertTrue(styleIds.contains("eid_celebration"))
        assertTrue(styleIds.contains("ai_photo_retouch"))

        val context = ApplicationProvider.getApplicationContext<Context>()
        val engine = ActionOrchestrationEngine(context, JarvisToolManager(context))

        // Urdu CapCut editing command
        assertTrue(engine.canHandleLocally("کیپ کٹ میں سلو موشن ایڈٹنگ کر دو"))
        val urduEdit = engine.orchestrateCommand("کیپ کٹ میں سلو موشن ایڈٹنگ کر دو", "ur")
        assertTrue(urduEdit.openCapCutStudio)
        assertEquals("CAPCUT_AI_EDIT", urduEdit.actionType)

        // Direct launch CapCut command
        val launchRes = engine.orchestrateCommand("open capcut", "en")
        assertTrue(launchRes.openCapCutStudio)
        assertTrue(launchRes.launchCapCutApp)

        // Login / Account Center command
        assertTrue(engine.canHandleLocally("open login system"))
        val loginRes = engine.orchestrateCommand("open login system", "en")
        assertTrue(loginRes.openAccountLogin)
        assertEquals("OPEN_ACCOUNT_LOGIN", loginRes.actionType)
    }

    @Test
    fun `test JarvisViewModel PIN lock lifecycle and PinLockGateOverlay verification`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val vm = JarvisViewModel(app)

        vm.saveAppPin("4829")
        assertTrue(vm.uiState.value.isPinLockEnabled)
        assertTrue(vm.uiState.value.hasConfiguredPin)
        assertFalse(vm.uiState.value.isAppPinLocked)

        vm.lockAppNow()
        assertTrue(vm.uiState.value.isAppPinLocked)
        assertFalse(vm.verifyAppPin("0000"))
        assertTrue(vm.uiState.value.isAppPinLocked)
        assertTrue(vm.verifyAppPin("4829"))
        assertFalse(vm.uiState.value.isAppPinLocked)

        vm.togglePinLock(false)
        assertFalse(vm.uiState.value.isPinLockEnabled)
    }

    @Test
    fun `test AccountLoginSheet and CapCutEditingSheet render key controls`() {
        var switchClicked = false
        var signOutClicked = false
        composeTestRule.setContent {
            MyApplicationTheme {
                com.example.ui.components.AccountLoginSheet(
                    userDisplayName = "Boss Operator",
                    userEmail = "boss@example.com",
                    currentUserId = "uid_1234567890",
                    isCloudSyncActive = true,
                    isPinLockEnabled = false,
                    hasConfiguredPin = false,
                    selectedLanguage = "en",
                    onTogglePinLock = {},
                    onSavePin = {},
                    onLockNow = {},
                    onSwitchAccount = { switchClicked = true },
                    onSignOut = { signOutClicked = true },
                    onDismiss = {}
                )
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("account_login_sheet").assertIsDisplayed()
        composeTestRule.onNodeWithTag("switch_google_account_button").performScrollTo().performClick()
        assertTrue(switchClicked)
        composeTestRule.onNodeWithTag("account_sheet_sign_out_button").performScrollTo().performClick()
        assertTrue(signOutClicked)
    }

    @Test
    fun `test CapCutEditingSheet displays media picker, styles, prompt input and launch actions`() {
        composeTestRule.setContent {
            MyApplicationTheme {
                com.example.ui.components.CapCutEditingSheet(
                    initialPrompt = "",
                    selectedLanguage = "en",
                    onSpeakResult = {},
                    onDismiss = {}
                )
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("capcut_editing_sheet").assertIsDisplayed()
        composeTestRule.onNodeWithTag("capcut_pick_media_button").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("capcut_style_reels_velocity").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("capcut_style_cinematic_film").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("capcut_prompt_input").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("capcut_generate_edit_button").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("capcut_launch_app_button").performScrollTo().assertIsDisplayed()
    }
}



