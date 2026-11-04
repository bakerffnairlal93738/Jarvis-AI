package com.example.ui

import android.app.Application
import android.content.Context
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.example.audio.AudioPlayer
import com.example.audio.AudioRecorder
import com.example.audio.SpeechRecognizerHelper
import com.example.data.JarvisDatabase
import com.example.data.JarvisPreferencesManager
import com.example.data.model.CustomCommandEntity
import com.example.data.model.FeedbackEntity
import com.example.data.model.NoteEntity
import com.example.data.model.ReminderEntity
import com.example.data.repository.ConversationRepository
import com.example.data.model.HuntedProductInfo
import com.example.data.model.ProductStoreLink
import com.example.audio.WakeWordDetector
import com.example.service.ActionOrchestrationEngine
import com.example.service.ChatMessageItem
import com.example.service.GeminiLiveService
import com.example.service.GeminiRestService
import com.example.service.JarvisActionCallback
import com.example.service.JarvisBackgroundService
import com.example.service.JarvisToolManager
import com.example.service.MissedCallDetector
import com.example.service.TermuxPythonAppState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AssistantStatus {
    READY,
    CONNECTING,
    LISTENING,
    THINKING,
    SPEAKING,
    INTERRUPTED,
    DISCONNECTED,
    RECONNECTING,
    ERROR
}

data class JarvisUiState(
    val status: AssistantStatus = AssistantStatus.READY,
    val amplitude: Float = 0f,
    val isSpeaking: Boolean = false,
    val isMuted: Boolean = false,
    val isConversationActive: Boolean = false,
    val isContinuousListening: Boolean = true,
    val isWakeWordEnabled: Boolean = true,
    val isWakeWordListening: Boolean = false,
    val wakeWordSensitivity: Float = 0.5f,
    val lastWakeWordSpotted: String? = null,
    val selectedLanguage: String = "auto", // "auto", "en", "ur", "pa", "hi"
    val selectedMode: String = "UNIFIED", // Unified Gemini Live + JARVIS engine
    val selectedVoiceGender: String = "MALE", // "MALE" or "FEMALE"
    val selectedVoice: String = "Kore",
    val bargeInSensitivity: Float = 0.35f,
    val liveUserSpeech: String = "",
    val messages: List<ChatMessageItem> = emptyList(),
    val notes: List<NoteEntity> = emptyList(),
    val reminders: List<ReminderEntity> = emptyList(),
    val customCommands: List<CustomCommandEntity> = emptyList(),
    val errorMessage: String? = null,
    val apiKey: String = "",
    val selectedModelPersona: String = "JARVIS", // "JARVIS", "Gemini Live"
    val selectedAiModel: String = "Gemini 2.5 Flash",
    val isVoiceOutputEnabled: Boolean = true,
    val speechVolume: Float = 1.0f,
    val speechRate: Float = 1.2f,
    val speechPitch: Float = 1.05f,
    val isNoiseSuppressionEnabled: Boolean = true,
    val noiseSuppressionLevel: Float = 0.70f,
    val isRunInBackgroundEnabled: Boolean = true,
    val isMissedCallAlertEnabled: Boolean = true,
    val termuxState: TermuxPythonAppState = TermuxPythonAppState(),
    val isTermuxSheetOpen: Boolean = false,
    val isSettingsOpen: Boolean = false,
    val isCommandsOpen: Boolean = false,
    val isNotesOpen: Boolean = false,
    val isFeedbackOpen: Boolean = false,
    val isVideoHubOpen: Boolean = false,
    val isNetflixHubOpen: Boolean = false,
    val isAiCamOpen: Boolean = false,
    val isTorchOn: Boolean = false,
    val activeVideoScrollTrigger: Long = 0L,
    val activeVideoDirection: String = "down",
    val feedbackList: List<FeedbackEntity> = emptyList(),
    val feedbackSubmittedMessage: String? = null,
    val isProductHunterOpen: Boolean = false,
    val activeHuntedProduct: com.example.data.model.HuntedProductInfo? = null,
    val isDefaultAssistantSheetOpen: Boolean = false,
    val isFeaturesHubOpen: Boolean = false,
    val isAuraControlOpen: Boolean = false,
    val isDeepResearchOpen: Boolean = false,
    val isAmoledMapOpen: Boolean = false,
    val orbType: String = "ENERGY",
    val orbSize: Float = 185f,
    val orbColorHue: Float = 180f,
    val isAuraBorderMode: Boolean = false,
    val showVoiceSpectrum: Boolean = true,
    val launcherIdentity: String = "ARC_REACTOR",
    val isHapticFeedbackEnabled: Boolean = true
)

class JarvisViewModel(application: Application) : AndroidViewModel(application) {
    private val tag = "JarvisViewModel"
    private val database = JarvisDatabase.getInstance(application)
    val conversationRepository = ConversationRepository(database.conversationDao())
    private val toolManager = JarvisToolManager(application)
    private val restService = GeminiRestService(toolManager)
    val orchestrationEngine = ActionOrchestrationEngine(application, toolManager)

    private val prefsManager = JarvisPreferencesManager(application)

    private val _uiState = MutableStateFlow(JarvisUiState())
    val uiState: StateFlow<JarvisUiState> = _uiState.asStateFlow()

    private var audioRecorder: AudioRecorder? = null
    private var audioPlayer: AudioPlayer? = null
    private var speechRecognizerHelper: SpeechRecognizerHelper? = null
    private var liveService: GeminiLiveService? = null
    private var wakeWordDetector: WakeWordDetector? = null

    init {
        // Load persistent settings from JarvisPreferencesManager
        val savedKey = prefsManager.apiKey
        val savedVoice = prefsManager.selectedVoice
        val savedVoiceGender = prefsManager.selectedVoiceGender
        val savedLang = prefsManager.selectedLanguage
        val savedPersona = prefsManager.selectedModelPersona
        val savedAiModel = prefsManager.selectedAiModel
        val savedMode = prefsManager.selectedMode
        val savedVoiceOutput = prefsManager.isVoiceOutputEnabled
        val savedVolume = prefsManager.speechVolume
        val savedRate = prefsManager.speechRate
        val savedPitch = prefsManager.speechPitch
        val savedContinuous = prefsManager.isContinuousListening
        val savedBargeIn = prefsManager.bargeInSensitivity
        val savedWakeWord = prefsManager.isWakeWordEnabled
        val savedWakeWordSensitivity = prefsManager.wakeWordSensitivity
        val savedNoiseSuppression = prefsManager.isNoiseSuppressionEnabled
        val savedNoiseLevel = prefsManager.noiseSuppressionLevel
        val savedRunInBackground = prefsManager.isRunInBackgroundEnabled
        val savedMissedCallAlert = prefsManager.isMissedCallAlertEnabled
        val savedHistory = prefsManager.getConversationHistory()
        val savedOrbType = prefsManager.orbType
        val savedOrbSize = prefsManager.orbSize
        val savedOrbHue = prefsManager.orbColorHue
        val savedAuraBorder = prefsManager.isAuraBorderMode
        val savedSpectrum = prefsManager.showVoiceSpectrum
        val savedIdentity = prefsManager.launcherIdentity
        val savedHaptics = prefsManager.isHapticFeedbackEnabled

        _uiState.update {
            it.copy(
                apiKey = savedKey,
                selectedVoice = savedVoice,
                selectedVoiceGender = savedVoiceGender,
                selectedLanguage = savedLang,
                selectedModelPersona = savedPersona,
                selectedAiModel = savedAiModel,
                selectedMode = savedMode,
                isVoiceOutputEnabled = savedVoiceOutput,
                speechVolume = savedVolume,
                speechRate = savedRate,
                speechPitch = savedPitch,
                isContinuousListening = savedContinuous,
                bargeInSensitivity = savedBargeIn,
                isWakeWordEnabled = savedWakeWord,
                wakeWordSensitivity = savedWakeWordSensitivity,
                isNoiseSuppressionEnabled = savedNoiseSuppression,
                noiseSuppressionLevel = savedNoiseLevel,
                isRunInBackgroundEnabled = savedRunInBackground,
                isMissedCallAlertEnabled = savedMissedCallAlert,
                messages = savedHistory,
                orbType = savedOrbType,
                orbSize = savedOrbSize,
                orbColorHue = savedOrbHue,
                isAuraBorderMode = savedAuraBorder,
                showVoiceSpectrum = savedSpectrum,
                launcherIdentity = savedIdentity,
                isHapticFeedbackEnabled = savedHaptics
            )
        }

        // Hydrate last 50 conversational exchanges from Room database for offline accessibility
        viewModelScope.launch(Dispatchers.IO) {
            val cachedHistory = conversationRepository.getLast50Conversations()
            if (cachedHistory.isNotEmpty()) {
                _uiState.update { it.copy(messages = cachedHistory) }
            } else if (savedHistory.isNotEmpty()) {
                conversationRepository.cacheAll(savedHistory)
            }
        }

        if (savedRunInBackground || savedMissedCallAlert) {
            JarvisBackgroundService.startService(application)
        }

        setupAudioComponents()
        // Apply saved preferences to components
        audioPlayer?.setSpeechVolume(savedVolume)
        audioPlayer?.setSpeechRate(savedRate)
        audioPlayer?.setSpeechPitch(savedPitch)
        audioPlayer?.setLanguage(savedLang)
        audioPlayer?.isVoiceOutputEnabled = savedVoiceOutput
        audioPlayer?.setVoiceGender(if (savedVoiceGender.equals("FEMALE", ignoreCase = true)) AudioPlayer.VoiceGender.FEMALE else AudioPlayer.VoiceGender.MALE)
        audioRecorder?.setBargeInSensitivity(savedBargeIn)
        audioRecorder?.setNoiseSuppression(savedNoiseSuppression, savedNoiseLevel)
        wakeWordDetector?.sensitivity = savedWakeWordSensitivity
        wakeWordDetector?.languageCode = savedLang

        // Seed Gemini conversation history
        for (item in savedHistory) {
            restService.addHistoryItem(item)
        }

        observeDatabase()
        observeTermuxState()

        toolManager.actionCallback = object : JarvisActionCallback {
            override fun onScrollVideo(direction: String) {
                viewModelScope.launch(Dispatchers.Main) {
                    _uiState.update {
                        it.copy(
                            activeVideoScrollTrigger = System.currentTimeMillis(),
                            activeVideoDirection = direction
                        )
                    }
                }
            }

            override fun onOpenVideoHub() {
                viewModelScope.launch(Dispatchers.Main) {
                    _uiState.update { it.copy(isVideoHubOpen = true) }
                }
            }

            override fun onOpenNetflixHub() {
                viewModelScope.launch(Dispatchers.Main) {
                    _uiState.update { it.copy(isNetflixHubOpen = true) }
                }
            }
        }

        toolManager.onTorchChanged = { isOn ->
            viewModelScope.launch(Dispatchers.Main) {
                _uiState.update { it.copy(isTorchOn = isOn) }
            }
        }

        if (_uiState.value.isWakeWordEnabled) {
            wakeWordDetector?.startSpotting()
        }
    }

    private fun setupAudioComponents() {
        val app = getApplication<Application>()

        // Audio Player (24kHz PCM for Gemini Live + TTS)
        audioPlayer = AudioPlayer(
            context = app,
            onPlaybackStarted = {
                _uiState.update { it.copy(isSpeaking = true, status = AssistantStatus.SPEAKING) }
                audioRecorder?.isAssistantSpeaking = true
            },
            onPlaybackFinished = {
                _uiState.update { it.copy(isSpeaking = false) }
                audioRecorder?.isAssistantSpeaking = false
                handlePlaybackEnded()
            },
            onAmplitude = { amp ->
                if (_uiState.value.isSpeaking) {
                    _uiState.update { it.copy(amplitude = amp) }
                }
            }
        )

        // Audio Recorder (16kHz PCM for Gemini Live)
        audioRecorder = AudioRecorder(
            sampleRate = 16000,
            onAudioChunk = { chunk ->
                if (!_uiState.value.isMuted) {
                    liveService?.sendAudioChunk(chunk)
                }
            },
            onAmplitude = { amp ->
                if (!_uiState.value.isSpeaking) {
                    _uiState.update { it.copy(amplitude = amp) }
                }
            },
            onBargeInDetected = {
                handleBargeIn()
            }
        )

        // Gemini Live Service (WebSocket)
        liveService = GeminiLiveService(
            toolManager = toolManager,
            onAudioOutputReceived = { pcmChunk ->
                audioPlayer?.enqueueAudioChunk(pcmChunk, viewModelScope)
            },
            onTranscriptReceived = { text, isUser ->
                viewModelScope.launch(Dispatchers.Main) {
                    val role = if (isUser) "user" else "model"
                    val currentList = _uiState.value.messages.toMutableList()
                    val badge = if (text.startsWith("[ACTION]")) text.removePrefix("[ACTION] ").trim() else null
                    currentList.add(ChatMessageItem(role = role, text = text, actionBadge = badge))
                    _uiState.update { it.copy(messages = currentList) }
                    persistMessages(currentList)
                }
            },
            onStatusChanged = { connState ->
                viewModelScope.launch(Dispatchers.Main) {
                    val newStatus = when (connState) {
                        GeminiLiveService.ConnectionState.CONNECTED -> {
                            if (audioRecorder?.isCurrentlyRecording() == true) AssistantStatus.LISTENING else AssistantStatus.READY
                        }
                        GeminiLiveService.ConnectionState.CONNECTING -> AssistantStatus.CONNECTING
                        GeminiLiveService.ConnectionState.RECONNECTING -> AssistantStatus.RECONNECTING
                        GeminiLiveService.ConnectionState.DISCONNECTED -> AssistantStatus.DISCONNECTED
                        GeminiLiveService.ConnectionState.ERROR -> AssistantStatus.ERROR
                    }
                    _uiState.update { it.copy(status = newStatus) }
                }
            },
            onInterrupted = {
                handleBargeIn()
            }
        )

        // Speech Recognizer (multilingual STT for Assistant mode)
        speechRecognizerHelper = SpeechRecognizerHelper(
            context = app,
            onPartialResult = { partial ->
                _uiState.update { it.copy(liveUserSpeech = partial) }
            },
            onFinalResult = { finalResult ->
                _uiState.update { it.copy(liveUserSpeech = "") }
                processUserPrompt(finalResult)
            },
            onAmplitudeChanged = { amp ->
                if (!_uiState.value.isSpeaking) {
                    _uiState.update { it.copy(amplitude = amp) }
                }
            },
            onListeningStateChanged = { listening ->
                _uiState.update {
                    it.copy(status = if (listening) AssistantStatus.LISTENING else AssistantStatus.READY)
                }
            },
            onError = { errMsg ->
                _uiState.update { it.copy(errorMessage = errMsg, status = AssistantStatus.ERROR) }
            }
        )

        // Wake Word Spotter for hands-free JARVIS initiation
        wakeWordDetector = WakeWordDetector(
            context = app,
            onWakeWordDetected = { wakeWord, trailingCommand ->
                handleWakeWordTriggered(wakeWord, trailingCommand)
            },
            onSpotterStateChanged = { spotting ->
                _uiState.update { it.copy(isWakeWordListening = spotting) }
            },
            onError = { errMsg ->
                Log.w(tag, "WakeWord error: $errMsg")
            }
        ).apply {
            isEnabled = _uiState.value.isWakeWordEnabled
            sensitivity = _uiState.value.wakeWordSensitivity
            languageCode = _uiState.value.selectedLanguage
        }
    }

    private fun observeDatabase() {
        viewModelScope.launch {
            database.noteDao().getAllNotes().collect { notes ->
                _uiState.update { it.copy(notes = notes) }
            }
        }
        viewModelScope.launch {
            database.reminderDao().getAllReminders().collect { reminders ->
                _uiState.update { it.copy(reminders = reminders) }
            }
        }
        viewModelScope.launch {
            database.customCommandDao().getAllCommands().collect { commands ->
                _uiState.update { it.copy(customCommands = commands) }
            }
        }
        viewModelScope.launch {
            database.feedbackDao().getAllFeedback().collect { feedback ->
                _uiState.update { it.copy(feedbackList = feedback) }
            }
        }
    }

    /**
     * Start/Stop primary hands-free conversation session (Unified Gemini Live + JARVIS).
     * Single tap starts continuous hands-free dialogue.
     * Another tap on the red stop button ends the session.
     */
    fun toggleConversationSession() {
        val currentState = _uiState.value
        if (currentState.isSpeaking) {
            handleBargeIn()
            return
        }

        if (currentState.isConversationActive || currentState.status == AssistantStatus.LISTENING || currentState.status == AssistantStatus.CONNECTING) {
            stopConversationSession()
        } else {
            startConversationSession()
        }
    }

    // Keep toggleLiveSession as an alias for UI callers
    fun toggleLiveSession() {
        toggleConversationSession()
    }

    fun startAssistListening() {
        if (!_uiState.value.isConversationActive) {
            startConversationSession()
        }
    }

    fun startConversationSession() {
        wakeWordDetector?.pauseSpotting()
        _uiState.update { it.copy(isConversationActive = true, status = AssistantStatus.LISTENING) }
        speechRecognizerHelper?.isContinuousMode = true
        speechRecognizerHelper?.setLanguage(_uiState.value.selectedLanguage)
        speechRecognizerHelper?.startListening()
    }

    fun stopConversationSession() {
        _uiState.update {
            it.copy(
                isConversationActive = false,
                status = AssistantStatus.READY,
                isSpeaking = false,
                amplitude = 0f,
                liveUserSpeech = ""
            )
        }
        speechRecognizerHelper?.isContinuousMode = false
        speechRecognizerHelper?.stopListening()
        audioRecorder?.stopRecording()
        liveService?.disconnect()
        audioPlayer?.stopPlayback()
        if (_uiState.value.isWakeWordEnabled) {
            wakeWordDetector?.resumeSpotting()
        }
    }

    fun stopSession() {
        stopConversationSession()
    }

    /**
     * Interruption / Barge-in: immediately stops playback, clears audio buffer, and resumes listening.
     */
    fun handleBargeIn() {
        audioPlayer?.stopPlayback()
        _uiState.update {
            it.copy(
                isSpeaking = false,
                status = AssistantStatus.INTERRUPTED,
                amplitude = 0f
            )
        }

        viewModelScope.launch {
            delay(300)
            if (_uiState.value.isConversationActive) {
                _uiState.update { it.copy(status = AssistantStatus.LISTENING) }
                speechRecognizerHelper?.isContinuousMode = true
                speechRecognizerHelper?.startListening()
            } else {
                _uiState.update { it.copy(status = AssistantStatus.READY) }
                if (_uiState.value.isWakeWordEnabled) {
                    wakeWordDetector?.resumeSpotting()
                }
            }
        }
    }

    private fun handlePlaybackEnded() {
        if (_uiState.value.isConversationActive) {
            // Keep the hands-free conversation active! Automatically resume listening
            _uiState.update { it.copy(status = AssistantStatus.LISTENING, isSpeaking = false) }
            viewModelScope.launch {
                delay(350L) // Breather delay so mic doesn't capture speaker echo
                if (_uiState.value.isConversationActive) {
                    speechRecognizerHelper?.isContinuousMode = true
                    speechRecognizerHelper?.startListening()
                }
            }
        } else {
            _uiState.update { it.copy(status = AssistantStatus.READY, isSpeaking = false) }
            if (_uiState.value.isWakeWordEnabled) {
                wakeWordDetector?.resumeSpotting()
            }
        }
    }

    /**
     * Complete action pipeline:
     * User speech/text → ActionOrchestrationEngine local execution OR Gemini API → Visual confirmation + Spoken aloud through speakers.
     */
    fun processUserPrompt(prompt: String) {
        if (prompt.isBlank()) return

        val userMessages = _uiState.value.messages + ChatMessageItem(role = "user", text = prompt)
        _uiState.update {
            it.copy(
                status = AssistantStatus.THINKING,
                messages = userMessages
            )
        }
        persistMessages(userMessages)

        viewModelScope.launch {
            val currentLang = _uiState.value.selectedLanguage

            // 1. Direct local task execution via ActionOrchestrationEngine (Instant, Verified, Offline-Safe)
            if (orchestrationEngine.canHandleLocally(prompt)) {
                val orchResult = orchestrationEngine.orchestrateCommand(prompt, currentLang)

                // Sync UI state with executed action effects
                if (orchResult.torchState != null) {
                    _uiState.update { it.copy(isTorchOn = orchResult.torchState) }
                }
                if (orchResult.voiceGender != null) {
                    setVoiceGender(orchResult.voiceGender, speakConfirmation = false)
                }
                if (orchResult.languageCode != null) {
                    setLanguage(orchResult.languageCode, speakConfirmation = false)
                }
                if (orchResult.openVideoHub) {
                    openVideoHub(true)
                }
                if (orchResult.openNetflixHub) {
                    openNetflixHub(true)
                }
                if (orchResult.openFeedback) {
                    openFeedback(true)
                }
                if (orchResult.openDeepResearch) {
                    openDeepResearch(true)
                }
                if (orchResult.openAmoledMap) {
                    openAmoledMap(true)
                }
                if (orchResult.openAuraControl) {
                    openAuraControl(true)
                }
                if (orchResult.openAiCam) {
                    openAiCam(true)
                }
                if (orchResult.openProductHunter || orchResult.actionType == "PRODUCT_HUNTED") {
                    val q = orchResult.huntedProductData["query"]?.toString() ?: prompt
                    val s = orchResult.huntedProductData["site"]?.toString() ?: "Store"
                    val u = orchResult.huntedProductData["url"]?.toString() ?: ""
                    val amz = orchResult.huntedProductData["amazonUrl"]?.toString() ?: ""
                    val drz = orchResult.huntedProductData["darazUrl"]?.toString() ?: ""
                    val ali = orchResult.huntedProductData["aliExpressUrl"]?.toString() ?: ""
                    val ggl = orchResult.huntedProductData["googleShoppingUrl"]?.toString() ?: ""
                    val eb = orchResult.huntedProductData["ebayUrl"]?.toString() ?: ""

                    val alternatives = listOf(
                        ProductStoreLink("Daraz", drz),
                        ProductStoreLink("Amazon", amz),
                        ProductStoreLink("AliExpress", ali),
                        ProductStoreLink("Google Shopping", ggl),
                        ProductStoreLink("eBay", eb)
                    ).filter { it.url.isNotBlank() }

                    _uiState.update {
                        it.copy(
                            isProductHunterOpen = true,
                            activeHuntedProduct = HuntedProductInfo(
                                query = q,
                                selectedStore = s,
                                storeUrl = u,
                                alternativeStores = alternatives
                            )
                        )
                    }
                }

                val finalMessages = _uiState.value.messages + ChatMessageItem(
                    role = "model",
                    text = orchResult.spokenConfirmation,
                    actionBadge = orchResult.displayMessage
                )
                _uiState.update {
                    it.copy(
                        status = AssistantStatus.SPEAKING,
                        messages = finalMessages
                    )
                }
                persistMessages(finalMessages)

                audioPlayer?.setLanguage(_uiState.value.selectedLanguage)
                audioPlayer?.speakResponse(orchResult.spokenConfirmation, viewModelScope)
                return@launch
            }

            // 2. Generative dialogue: Call Gemini API if API key is configured
            val key = _uiState.value.apiKey
            if (key.isNotBlank()) {
                val result = restService.sendMessage(
                    userPrompt = prompt,
                    apiKey = key,
                    voiceName = _uiState.value.selectedVoice,
                    modelPersona = _uiState.value.selectedModelPersona,
                    language = currentLang
                )

                if (!result.isError) {
                    if (result.actionSummary?.contains("Voice Gender:") == true) {
                        val g = if (result.actionSummary.contains("Female")) "FEMALE" else "MALE"
                        setVoiceGender(g, speakConfirmation = false)
                    }
                    if (result.actionSummary?.contains("Language:") == true) {
                        val code = result.actionSummary.substringAfter("Language:").trim()
                        setLanguage(code, speakConfirmation = false)
                    }
                    if (result.actionSummary?.contains("FEEDBACK", ignoreCase = true) == true) {
                        openFeedback(true)
                    }
                    if (result.actionSummary?.contains("OPEN_VIDEO_HUB", ignoreCase = true) == true ||
                        result.actionSummary?.contains("VIDEO_HUB_OPENED", ignoreCase = true) == true) {
                        openVideoHub(true)
                    }
                    if (result.actionSummary?.contains("SCROLL_VIDEO", ignoreCase = true) == true) {
                        val dir = if (result.actionSummary.contains("UP", ignoreCase = true)) "up" else "down"
                        _uiState.update { it.copy(activeVideoScrollTrigger = System.currentTimeMillis(), activeVideoDirection = dir) }
                    }

                    val finalMessages = _uiState.value.messages + ChatMessageItem(
                        role = "model",
                        text = result.replyText,
                        actionBadge = result.actionSummary
                    )
                    _uiState.update {
                        it.copy(
                            status = AssistantStatus.SPEAKING,
                            messages = finalMessages
                        )
                    }
                    persistMessages(finalMessages)

                    audioPlayer?.setLanguage(_uiState.value.selectedLanguage)
                    audioPlayer?.speakResponse(result.replyText, viewModelScope)
                    return@launch
                }
            }

            // 3. Fallback to ActionOrchestrationEngine (handles offline assistant responses, capabilities, etc.)
            val fallbackResult = orchestrationEngine.orchestrateCommand(prompt, currentLang)
            val finalMessages = _uiState.value.messages + ChatMessageItem(
                role = "model",
                text = fallbackResult.spokenConfirmation,
                actionBadge = fallbackResult.displayMessage
            )
            _uiState.update {
                it.copy(
                    status = AssistantStatus.SPEAKING,
                    messages = finalMessages
                )
            }
            persistMessages(finalMessages)

            audioPlayer?.setLanguage(_uiState.value.selectedLanguage)
            audioPlayer?.speakResponse(fallbackResult.spokenConfirmation, viewModelScope)
        }
    }

    fun executeTextCommand(command: String) {
        processUserPrompt(command)
    }

    fun setModelPersona(persona: String) {
        _uiState.update { it.copy(selectedModelPersona = persona) }
        prefsManager.selectedModelPersona = persona
    }

    fun toggleVoiceOutput() {
        val newEnabled = !_uiState.value.isVoiceOutputEnabled
        _uiState.update { it.copy(isVoiceOutputEnabled = newEnabled) }
        audioPlayer?.isVoiceOutputEnabled = newEnabled
        prefsManager.isVoiceOutputEnabled = newEnabled
    }

    fun setSpeechVolume(volume: Float) {
        val clamped = volume.coerceIn(0.05f, 1.0f)
        _uiState.update { it.copy(speechVolume = clamped) }
        audioPlayer?.setSpeechVolume(clamped)
        prefsManager.speechVolume = clamped
    }

    fun setSpeechRate(rate: Float) {
        _uiState.update { it.copy(speechRate = rate) }
        audioPlayer?.setSpeechRate(rate)
        prefsManager.speechRate = rate
    }

    fun setSpeechPitch(pitch: Float) {
        _uiState.update { it.copy(speechPitch = pitch) }
        audioPlayer?.setSpeechPitch(pitch)
        prefsManager.speechPitch = pitch
    }

    fun cycleSpeechRate() {
        val current = _uiState.value.speechRate
        val next = when {
            current < 1.1f -> 1.25f
            current < 1.4f -> 1.5f
            else -> 1.0f
        }
        setSpeechRate(next)
    }

    fun openAiCam(open: Boolean) {
        _uiState.update { it.copy(isAiCamOpen = open) }
    }

    fun toggleTorch() {
        val next = !_uiState.value.isTorchOn
        viewModelScope.launch {
            toolManager.toggleFlashlight(next, _uiState.value.selectedLanguage)
            _uiState.update { it.copy(isTorchOn = next) }
        }
    }

    fun openProductHunter(open: Boolean) {
        _uiState.update { it.copy(isProductHunterOpen = open) }
    }

    fun openDefaultAssistantSheet(open: Boolean) {
        _uiState.update { it.copy(isDefaultAssistantSheetOpen = open) }
    }

    fun openFeaturesHub(open: Boolean) {
        _uiState.update { it.copy(isFeaturesHubOpen = open) }
    }

    fun openAuraControl(open: Boolean) {
        _uiState.update { it.copy(isAuraControlOpen = open) }
    }

    fun openDeepResearch(open: Boolean) {
        _uiState.update { it.copy(isDeepResearchOpen = open) }
    }

    fun openAmoledMap(open: Boolean) {
        _uiState.update { it.copy(isAmoledMapOpen = open) }
    }

    fun updateAuraSettings(
        orbType: String,
        orbSize: Float,
        colorHue: Float,
        auraBorder: Boolean,
        spectrum: Boolean,
        identity: String,
        haptics: Boolean
    ) {
        prefsManager.orbType = orbType
        prefsManager.orbSize = orbSize
        prefsManager.orbColorHue = colorHue
        prefsManager.isAuraBorderMode = auraBorder
        prefsManager.showVoiceSpectrum = spectrum
        prefsManager.launcherIdentity = identity
        prefsManager.isHapticFeedbackEnabled = haptics

        _uiState.update {
            it.copy(
                orbType = orbType,
                orbSize = orbSize,
                orbColorHue = colorHue,
                isAuraBorderMode = auraBorder,
                showVoiceSpectrum = spectrum,
                launcherIdentity = identity,
                isHapticFeedbackEnabled = haptics,
                errorMessage = "Aura customization saved successfully!"
            )
        }
    }

    fun huntAndNavigateProduct(product: String, preferredStore: String? = null) {
        viewModelScope.launch {
            val currentLang = _uiState.value.selectedLanguage
            val args = mutableMapOf<String, Any?>("product" to product, "navigate" to true)
            if (!preferredStore.isNullOrBlank()) {
                args["website"] = preferredStore
            }
            val res = toolManager.executeTool("search_and_navigate_product", args, currentLang)

            val q = res.data["query"]?.toString() ?: product
            val s = res.data["site"]?.toString() ?: (preferredStore ?: "Store")
            val u = res.data["url"]?.toString() ?: ""
            val amz = res.data["amazonUrl"]?.toString() ?: ""
            val drz = res.data["darazUrl"]?.toString() ?: ""
            val ali = res.data["aliExpressUrl"]?.toString() ?: ""
            val ggl = res.data["googleShoppingUrl"]?.toString() ?: ""
            val eb = res.data["ebayUrl"]?.toString() ?: ""

            val alternatives = listOf(
                ProductStoreLink("Daraz", drz),
                ProductStoreLink("Amazon", amz),
                ProductStoreLink("AliExpress", ali),
                ProductStoreLink("Google Shopping", ggl),
                ProductStoreLink("eBay", eb)
            ).filter { it.url.isNotBlank() }

            val finalMessages = _uiState.value.messages + ChatMessageItem(
                role = "model",
                text = res.spokenConfirmation,
                actionBadge = res.displayMessage
            )

            _uiState.update {
                it.copy(
                    isProductHunterOpen = true,
                    activeHuntedProduct = HuntedProductInfo(
                        query = q,
                        selectedStore = s,
                        storeUrl = u,
                        alternativeStores = alternatives
                    ),
                    messages = finalMessages,
                    status = AssistantStatus.SPEAKING
                )
            }
            persistMessages(finalMessages)

            audioPlayer?.setLanguage(currentLang)
            audioPlayer?.speakResponse(res.spokenConfirmation, viewModelScope)
        }
    }

    fun commitCurrentSpeech() {
        val text = _uiState.value.liveUserSpeech.trim()
        if (text.isNotBlank()) {
            _uiState.update { it.copy(liveUserSpeech = "") }
            speechRecognizerHelper?.stopListening()
            processUserPrompt(text)
        }
    }

    fun stopSpeaking() {
        audioPlayer?.stopPlayback()
        _uiState.update { it.copy(isSpeaking = false, status = AssistantStatus.READY) }
        if (_uiState.value.isWakeWordEnabled) {
            wakeWordDetector?.resumeSpotting()
        }
    }

    fun toggleMute() {
        val newMuted = !_uiState.value.isMuted
        _uiState.update { it.copy(isMuted = newMuted) }
    }

    fun setLanguage(langCode: String, speakConfirmation: Boolean = false) {
        _uiState.update { it.copy(selectedLanguage = langCode) }
        audioPlayer?.setLanguage(langCode)
        speechRecognizerHelper?.setLanguage(langCode)
        wakeWordDetector?.languageCode = langCode
        prefsManager.selectedLanguage = langCode

        if (speakConfirmation) {
            val confirm = when (langCode.lowercase()) {
                "auto" -> "Smart Multilingual Mode enabled. I will mirror whatever language you speak: English, Urdu, Punjabi, or Hindi."
                "en" -> "English language selected. Ready for your instructions, sir."
                "ur" -> "اردو زبان منتخب کر لی گئی ہے۔ فرمائیے، میں آپ کی کیا مدد کر سکتا ہوں؟"
                "pa" -> "پنجابی زبان چن لئی گئی اے۔ دسو کیہڑا کم کرنا اے؟"
                "hi" -> "हिंदी भाषा चुन ली गई है। बताइए, मैं आपकी क्या सहायता कर सकता हूँ?"
                else -> "$langCode language selected."
            }
            audioPlayer?.speakResponse(confirm, viewModelScope)
        }
    }

    fun setMode(mode: String) {
        stopSession()
        _uiState.update { it.copy(selectedMode = mode) }
        prefsManager.selectedMode = mode
    }

    fun setVoice(voice: String) {
        _uiState.update { it.copy(selectedVoice = voice) }
        liveService?.setVoice(voice)
        prefsManager.selectedVoice = voice
    }

    fun setVoiceGender(gender: String, speakConfirmation: Boolean = true) {
        val normalized = if (gender.equals("FEMALE", ignoreCase = true)) "FEMALE" else "MALE"
        val targetVoice = if (normalized == "FEMALE") "Aoede" else "Kore"
        val targetPitch = if (normalized == "FEMALE") 1.25f else 0.92f

        _uiState.update {
            it.copy(
                selectedVoiceGender = normalized,
                selectedVoice = targetVoice,
                speechPitch = targetPitch
            )
        }
        audioPlayer?.setVoiceGender(if (normalized == "FEMALE") AudioPlayer.VoiceGender.FEMALE else AudioPlayer.VoiceGender.MALE)
        audioPlayer?.setSpeechPitch(targetPitch)
        liveService?.setVoice(targetVoice)

        prefsManager.selectedVoiceGender = normalized
        prefsManager.selectedVoice = targetVoice
        prefsManager.speechPitch = targetPitch

        if (speakConfirmation) {
            val sampleText = when (_uiState.value.selectedLanguage) {
                "ur" -> if (normalized == "FEMALE") {
                    "فی میل وائس منتخب کر لی گئی ہے۔ فرمائیے، میں آپ کی کیا مدد کر سکتی ہوں؟"
                } else {
                    "میل وائس منتخب کر لی گئی ہے۔ میں آپ کے احکامات کے لیے تیار ہوں۔"
                }
                "hi" -> if (normalized == "FEMALE") {
                    "फीमेल वॉयस चुन ली गई है। बताइए, मैं आपकी क्या मदद कर सकती हूँ?"
                } else {
                    "मेल वॉयस चुन ली गई है। मैं आपके आदेश के लिए तैयार हूँ।"
                }
                else -> if (normalized == "FEMALE") {
                    "Female voice selected. Ready to assist you."
                } else {
                    "Male voice selected. Ready for your instructions, sir."
                }
            }
            audioPlayer?.setLanguage(_uiState.value.selectedLanguage)
            audioPlayer?.speakResponse(sampleText, viewModelScope)
        }
    }

    fun setBargeInSensitivity(sensitivity: Float) {
        _uiState.update { it.copy(bargeInSensitivity = sensitivity) }
        audioRecorder?.setBargeInSensitivity(sensitivity)
        prefsManager.bargeInSensitivity = sensitivity
    }

    fun setContinuousListening(enabled: Boolean) {
        _uiState.update { it.copy(isContinuousListening = enabled) }
        prefsManager.isContinuousListening = enabled
    }

    fun toggleNoiseSuppression(enabled: Boolean) {
        _uiState.update { it.copy(isNoiseSuppressionEnabled = enabled) }
        audioRecorder?.setNoiseSuppression(enabled, _uiState.value.noiseSuppressionLevel)
        prefsManager.isNoiseSuppressionEnabled = enabled
    }

    fun setNoiseSuppressionLevel(level: Float) {
        val clamped = level.coerceIn(0.1f, 1.0f)
        _uiState.update { it.copy(noiseSuppressionLevel = clamped) }
        audioRecorder?.setNoiseSuppression(_uiState.value.isNoiseSuppressionEnabled, clamped)
        prefsManager.noiseSuppressionLevel = clamped
    }

    fun updateApiKey(newKey: String) {
        val trimmed = newKey.trim()
        _uiState.update { it.copy(apiKey = trimmed) }
        prefsManager.apiKey = trimmed
    }

    fun setSelectedAiModel(model: String) {
        _uiState.update { it.copy(selectedAiModel = model) }
        prefsManager.selectedAiModel = model
    }

    fun toggleRunInBackground(enabled: Boolean) {
        _uiState.update { it.copy(isRunInBackgroundEnabled = enabled) }
        prefsManager.isRunInBackgroundEnabled = enabled
        if (enabled) {
            JarvisBackgroundService.startService(getApplication())
        } else {
            // Stop service completely, and sync missed call alert state
            _uiState.update { it.copy(isMissedCallAlertEnabled = false) }
            prefsManager.isMissedCallAlertEnabled = false
            JarvisBackgroundService.stopService(getApplication())
        }
    }

    fun toggleMissedCallAlert(enabled: Boolean) {
        _uiState.update { it.copy(isMissedCallAlertEnabled = enabled) }
        prefsManager.isMissedCallAlertEnabled = enabled
        if (enabled) {
            // When turning ON missed call alert, start background service
            _uiState.update { it.copy(isRunInBackgroundEnabled = true) }
            prefsManager.isRunInBackgroundEnabled = true
            JarvisBackgroundService.startService(getApplication())
        } else {
            // When user turns OFF missed call alert, completely stop background execution as requested
            _uiState.update { it.copy(isRunInBackgroundEnabled = false) }
            prefsManager.isRunInBackgroundEnabled = false
            JarvisBackgroundService.stopService(getApplication())
        }
    }

    fun testMissedCallAlert() {
        MissedCallDetector.handleMissedCall(getApplication(), "+92 300 1234567")
    }

    fun requestBatteryOptimization(context: Context) {
        JarvisBackgroundService.requestBatteryOptimizationExemption(context)
    }

    fun replayMessageSpeech(text: String) {
        audioPlayer?.setLanguage(_uiState.value.selectedLanguage)
        audioPlayer?.speakResponse(text, viewModelScope)
    }

    fun openSettings(open: Boolean) {
        _uiState.update { it.copy(isSettingsOpen = open) }
    }

    fun openCommands(open: Boolean) {
        _uiState.update { it.copy(isCommandsOpen = open) }
    }

    fun openNotes(open: Boolean) {
        _uiState.update { it.copy(isNotesOpen = open) }
    }

    fun openFeedback(open: Boolean) {
        _uiState.update { it.copy(isFeedbackOpen = open) }
    }

    fun submitFeedback(rating: Int, category: String, comment: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val entity = FeedbackEntity(
                rating = rating.coerceIn(1, 5),
                category = category,
                comment = comment.trim(),
                language = _uiState.value.selectedLanguage,
                voiceGender = _uiState.value.selectedVoiceGender
            )
            database.feedbackDao().insertFeedback(entity)
            _uiState.update {
                it.copy(
                    isFeedbackOpen = false,
                    feedbackSubmittedMessage = "Thank you! Your feedback has been received."
                )
            }

            val thanksMsg = when (_uiState.value.selectedLanguage) {
                "ur" -> "آپ کی رائے اور فیڈ بیک کا بہت بہت شکریہ! اس سے مجھے مزید بہتر بنانے میں مدد ملے گی۔"
                "pa" -> "تہاڈے فیڈ بیک دا بہت بہت شکریہ! ایہدے نال مینوں ہور چنگا بنان چ مدد ملے گی۔"
                "hi" -> "आपकी प्रतिक्रिया के लिए बहुत धन्यवाद! इससे मुझे और बेहतर बनने में मदद मिलेगी।"
                else -> "Thank you for your valuable feedback! It helps improve my neural capabilities."
            }
            audioPlayer?.speakResponse(thanksMsg, viewModelScope)
        }
    }

    fun deleteFeedback(id: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            database.feedbackDao().deleteFeedback(id)
        }
    }

    fun clearFeedbackSubmittedMessage() {
        _uiState.update { it.copy(feedbackSubmittedMessage = null) }
    }

    fun addCustomCommand(trigger: String, url: String, desc: String) {
        viewModelScope.launch(Dispatchers.IO) {
            database.customCommandDao().insertCommand(
                CustomCommandEntity(triggerPhrase = trigger, targetUrl = url, description = desc)
            )
        }
    }

    fun deleteCustomCommand(command: CustomCommandEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            database.customCommandDao().deleteCommand(command)
        }
    }

    fun testCustomCommand(command: CustomCommandEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            val res = toolManager.executeTool(command.triggerPhrase, emptyMap(), _uiState.value.selectedLanguage)
            audioPlayer?.speakResponse(res.spokenConfirmation, viewModelScope)
        }
    }

    fun deleteNote(note: NoteEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            database.noteDao().deleteNote(note)
        }
    }

    fun deleteReminder(reminder: ReminderEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            database.reminderDao().deleteReminder(reminder)
        }
    }

    fun readNotesAloud() {
        viewModelScope.launch(Dispatchers.IO) {
            val res = toolManager.executeTool("read_notes", emptyMap(), _uiState.value.selectedLanguage)
            audioPlayer?.speakResponse(res.spokenConfirmation, viewModelScope)
        }
    }

    fun clearErrorMessage() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    private fun observeTermuxState() {
        viewModelScope.launch {
            toolManager.termuxManager.state.collect { tState ->
                _uiState.update { it.copy(termuxState = tState) }
            }
        }
    }

    fun openTermuxSheet(open: Boolean) {
        _uiState.update { it.copy(isTermuxSheetOpen = open) }
    }

    fun startTermuxPython(prompt: String) {
        processUserPrompt("ٹرمکس میں پائتھن ایپ بناؤ: $prompt")
    }

    fun stopTermuxPython() {
        processUserPrompt("بیک گراؤنڈ سے پائتھن بند کر دو")
    }

    fun openTermuxWebApp() {
        toolManager.termuxManager.openInBrowser()
    }

    fun toggleWakeWord(enabled: Boolean) {
        _uiState.update { it.copy(isWakeWordEnabled = enabled) }
        wakeWordDetector?.isEnabled = enabled
        prefsManager.isWakeWordEnabled = enabled
        if (enabled) {
            if (_uiState.value.status == AssistantStatus.READY) {
                wakeWordDetector?.startSpotting()
            }
        } else {
            wakeWordDetector?.stopSpotting()
        }
    }

    fun setWakeWordSensitivity(sensitivity: Float) {
        _uiState.update { it.copy(wakeWordSensitivity = sensitivity) }
        wakeWordDetector?.sensitivity = sensitivity
        prefsManager.wakeWordSensitivity = sensitivity
    }

    private fun handleWakeWordTriggered(wakeWord: String, trailingCommand: String?) {
        viewModelScope.launch(Dispatchers.Main) {
            // Futuristic sonic acknowledgment chime
            audioPlayer?.playWakeChime()

            _uiState.update {
                it.copy(
                    lastWakeWordSpotted = wakeWord,
                    isConversationActive = true,
                    status = AssistantStatus.LISTENING
                )
            }
            speechRecognizerHelper?.isContinuousMode = true

            if (!trailingCommand.isNullOrBlank()) {
                // Immediate hands-free command in one breath
                processUserPrompt(trailingCommand)
            } else {
                // Standby wake up: voice greeting acknowledging user
                val greeting = when (_uiState.value.selectedLanguage) {
                    "ur" -> "جی، فرمائیے؟"
                    "hi" -> "जी, बताइए?"
                    else -> "Online, sir. How can I help you?"
                }
                val currentMessages = _uiState.value.messages.toMutableList()
                currentMessages.add(ChatMessageItem(role = "user", text = wakeWord))
                currentMessages.add(ChatMessageItem(role = "model", text = greeting))
                _uiState.update {
                    it.copy(messages = currentMessages, status = AssistantStatus.SPEAKING)
                }
                persistMessages(currentMessages)
                audioPlayer?.setLanguage(_uiState.value.selectedLanguage)
                audioPlayer?.speakResponse(greeting, viewModelScope)
            }
        }
    }

    private fun persistMessages(messages: List<ChatMessageItem>) {
        val last50 = messages.takeLast(50)
        prefsManager.saveConversationHistory(last50)
        viewModelScope.launch(Dispatchers.IO) {
            conversationRepository.cacheAll(last50)
        }
    }

    fun clearConversationHistory() {
        _uiState.update { it.copy(messages = emptyList()) }
        prefsManager.clearConversationHistory()
        viewModelScope.launch(Dispatchers.IO) {
            conversationRepository.clearHistory()
        }
    }

    fun openVideoHub(open: Boolean) {
        _uiState.update { it.copy(isVideoHubOpen = open) }
    }

    fun scrollVideo(direction: String = "down") {
        viewModelScope.launch {
            toolManager.executeTool("scroll_video", mapOf("direction" to direction), _uiState.value.selectedLanguage)
        }
    }

    fun sendCurrentVideo(title: String, url: String, recipient: String = "") {
        viewModelScope.launch {
            toolManager.executeTool(
                "send_video",
                mapOf("video_title" to title, "video_url" to url, "recipient" to recipient),
                _uiState.value.selectedLanguage
            )
        }
    }

    fun callContact(name: String) {
        processUserPrompt("कॉल लगाओ $name")
    }

    fun searchInApp(appName: String, query: String) {
        processUserPrompt("$appName पर $query सर्च करो")
    }

    fun openAnyApp(appName: String) {
        processUserPrompt("$appName खोलो")
    }

    fun openNetflixHub(open: Boolean) {
        _uiState.update { it.copy(isNetflixHubOpen = open) }
    }

    fun searchNetflix(query: String) {
        viewModelScope.launch {
            toolManager.executeTool("search_netflix", mapOf("query" to query), _uiState.value.selectedLanguage)
        }
    }

    fun openNetflixApp() {
        viewModelScope.launch {
            toolManager.executeTool("open_netflix", emptyMap(), _uiState.value.selectedLanguage)
        }
    }

    override fun onCleared() {
        super.onCleared()
        audioRecorder?.stopRecording()
        audioPlayer?.release()
        speechRecognizerHelper?.stopListening()
        wakeWordDetector?.stopSpotting()
        liveService?.disconnect()
    }
}
