package com.example.ui

import android.app.ActivityManager
import android.app.Application
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Environment
import android.os.StatFs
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
import com.example.data.model.PersonalMemoryEntity
import com.example.data.model.ReminderEntity
import com.example.data.repository.ConversationRepository
import com.example.data.model.HuntedProductInfo
import com.example.data.model.ProductStoreLink
import com.example.audio.WakeWordDetector
import com.example.firebase.JarvisCloudRepository
import com.example.service.ActionOrchestrationEngine
import com.example.service.CapCutEditingEngine
import com.example.service.ChatMessageItem
import com.example.service.DeepResearchEngine
import com.example.service.DeepResearchSource
import com.example.service.GeminiLiveService
import com.example.service.GeminiRestService
import com.example.service.JarvisActionCallback
import com.example.service.JarvisBackgroundService
import com.example.service.JarvisToolManager
import com.example.service.MissedCallDetector
import com.example.service.OrchestrationResult
import com.example.service.TermuxPythonAppState
import com.example.service.WebsiteDefenseManager
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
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
    val selectedAiModel: String = "Gemini 3.8 Flash",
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
    val isChatHistoryOpen: Boolean = false,
    val isPersonalMemoryOpen: Boolean = false,
    val personalMemories: List<PersonalMemoryEntity> = emptyList(),
    val activeCopilotPersona: String = "JARVIS",
    val telemetrySummary: String = "Tap Refresh to scan CPU, RAM, Storage & Battery",
    val orbType: String = "ENERGY",
    val orbSize: Float = 185f,
    val orbColorHue: Float = 180f,
    val isAuraBorderMode: Boolean = false,
    val showVoiceSpectrum: Boolean = true,
    val launcherIdentity: String = "ARC_REACTOR",
    val isHapticFeedbackEnabled: Boolean = true,
    val commandMode: String = "AUTO", // "AUTO", "QUICK", "DETAIL", "BUILD", "TERMUX", "DEFENSE"
    val isWebsiteDefenseEnabled: Boolean = false,
    val isDefenseLockedByMisuse: Boolean = false,
    val monitoredWebsiteUrl: String = "",
    val isMasterDefenseOpen: Boolean = false,
    val isDefenseScanning: Boolean = false,
    val lastDefenseReport: String = "",
    val deepResearchQuery: String = "",
    val isDeepResearching: Boolean = false,
    val deepResearchStep: Int = 0,
    val deepResearchResult: String? = null,
    val deepResearchSources: List<DeepResearchSource> = emptyList(),
    val deepResearchError: String? = null,
    val currentUserId: String? = null,
    val userDisplayName: String? = null,
    val userEmail: String? = null,
    val isCloudSyncActive: Boolean = false,
    val isCapCutStudioOpen: Boolean = false,
    val capCutInitialPrompt: String = "",
    val isAccountLoginOpen: Boolean = false,
    val isPinLockEnabled: Boolean = false,
    val hasConfiguredPin: Boolean = false,
    val isAppPinLocked: Boolean = false
)

class JarvisViewModel(
    application: Application,
    private val cloudRepository: JarvisCloudRepository? = null,
    private val currentUserId: String? = null,
    private val userDisplayName: String? = null,
    private val userEmail: String? = null
) : AndroidViewModel(application) {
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
    private var deepResearchJob: Job? = null

    private val syncedNoteIds = ConcurrentHashMap.newKeySet<Long>()
    private val syncedReminderIds = ConcurrentHashMap.newKeySet<Long>()
    private val cloudPulledNoteContents = ConcurrentHashMap.newKeySet<String>()
    private val cloudPulledReminderKeys = ConcurrentHashMap.newKeySet<String>()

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
        val savedCommandMode = prefsManager.commandMode
        val savedDefenseEnabled = prefsManager.isWebsiteDefenseEnabled
        val savedMonitoredUrl = prefsManager.monitoredWebsiteUrl
        val savedPinEnabled = prefsManager.isPinLockEnabled
        val savedPin = prefsManager.appAccessPin
        val hasSavedPin = savedPin.length == 4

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
                isHapticFeedbackEnabled = savedHaptics,
                commandMode = savedCommandMode,
                isWebsiteDefenseEnabled = savedDefenseEnabled,
                monitoredWebsiteUrl = savedMonitoredUrl,
                currentUserId = currentUserId,
                userDisplayName = userDisplayName,
                userEmail = userEmail,
                isCloudSyncActive = (cloudRepository != null && !currentUserId.isNullOrBlank()),
                isPinLockEnabled = savedPinEnabled && hasSavedPin,
                hasConfiguredPin = hasSavedPin,
                isAppPinLocked = savedPinEnabled && hasSavedPin
            )
        }

        // Hydrate full persistent chat history from Room database (migrating legacy prefs once if DB is empty)
        viewModelScope.launch(Dispatchers.IO) {
            if (savedHistory.isNotEmpty()) {
                conversationRepository.syncAllIfEmpty(savedHistory)
            }
            val roomHistory = conversationRepository.getAllConversationsOnce()
            if (roomHistory.isNotEmpty()) {
                _uiState.update { it.copy(messages = roomHistory) }
            }
        }
        refreshSystemTelemetry()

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
        observeCloudSync(savedLang, savedCommandMode)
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

            override fun onOpenCapCutStudio(editPrompt: String) {
                viewModelScope.launch(Dispatchers.Main) {
                    openCapCutStudio(true, editPrompt)
                }
            }

            override fun onOpenAccountLogin() {
                viewModelScope.launch(Dispatchers.Main) {
                    openAccountLogin(true)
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
                    val badge = if (text.startsWith("[ACTION]")) text.removePrefix("[ACTION] ").trim() else null
                    val newMsg = ChatMessageItem(role = role, text = text, actionBadge = badge)
                    _uiState.update { it.copy(messages = it.messages + newMsg) }
                    persistNewMessage(newMsg)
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
                if (cloudRepository != null) {
                    viewModelScope.launch(Dispatchers.IO) {
                        for (note in notes) {
                            if (note.id > 0L && syncedNoteIds.add(note.id)) {
                                if (!cloudPulledNoteContents.remove(note.content.trim())) {
                                    cloudRepository.saveNote(note)
                                }
                            }
                        }
                    }
                }
            }
        }
        viewModelScope.launch {
            database.reminderDao().getAllReminders().collect { reminders ->
                _uiState.update { it.copy(reminders = reminders) }
                if (cloudRepository != null) {
                    viewModelScope.launch(Dispatchers.IO) {
                        for (rem in reminders) {
                            if (rem.id > 0L && syncedReminderIds.add(rem.id)) {
                                val key = "${rem.title.trim()}|${rem.triggerTime}"
                                if (!cloudPulledReminderKeys.remove(key)) {
                                    cloudRepository.saveReminder(rem)
                                }
                            }
                        }
                    }
                }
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
        viewModelScope.launch {
            conversationRepository.allConversations.collect { persistedMessages ->
                _uiState.update { it.copy(messages = persistedMessages) }
                prefsManager.saveConversationHistory(persistedMessages.takeLast(50))
            }
        }
        viewModelScope.launch {
            database.personalMemoryDao().getAllMemories().collect { memories ->
                _uiState.update { it.copy(personalMemories = memories) }
            }
        }
    }

    private fun observeCloudSync(initialLang: String, initialMode: String) {
        val repo = cloudRepository ?: return
        if (currentUserId.isNullOrBlank()) return

        viewModelScope.launch(Dispatchers.IO) {
            repo.upsertUserProfile(
                displayName = userDisplayName,
                email = userEmail,
                preferredLanguage = initialLang,
                commandMode = initialMode
            ).onFailure { err ->
                Log.w(tag, "Cloud profile upsert deferred: ${err.message}")
            }
        }

        var reconciledNotes = false
        viewModelScope.launch(Dispatchers.IO) {
            repo.observeNotes()
                .catch { e ->
                    if (e is CancellationException) throw e
                    Log.e(tag, "Notes cloud stream error: ${e.message}", e)
                }
                .collect { cloudNotes ->
                    val localNotes = database.noteDao().getRecentNotes()
                    val localContents = localNotes.map { it.content.trim() }.toSet()
                    for (cn in cloudNotes) {
                        val clean = cn.content.trim()
                        if (clean.isNotBlank() && clean !in localContents) {
                            cloudPulledNoteContents.add(clean)
                            database.noteDao().insertNote(
                                NoteEntity(
                                    content = clean,
                                    timestamp = cn.createdAt?.toDate()?.time ?: System.currentTimeMillis()
                                )
                            )
                        }
                    }
                    if (!reconciledNotes) {
                        reconciledNotes = true
                        val cloudContents = cloudNotes.map { it.content.trim() }.toSet()
                        for (local in localNotes) {
                            if (local.content.trim() !in cloudContents) {
                                repo.saveNote(local)
                            }
                        }
                    }
                }
        }

        var reconciledMemories = false
        viewModelScope.launch(Dispatchers.IO) {
            repo.observeMemories()
                .catch { e ->
                    if (e is CancellationException) throw e
                    Log.e(tag, "Memories cloud stream error: ${e.message}", e)
                }
                .collect { cloudMemories ->
                    val localMemories = database.personalMemoryDao().getAllMemoriesOnce()
                    val localKeys = localMemories.map { "${it.memoryKey.trim()}|${it.category.trim()}|${it.content.trim()}" }.toSet()
                    for (cm in cloudMemories) {
                        val sig = "${cm.memoryKey.trim()}|${cm.category.trim()}|${cm.content.trim()}"
                        if (cm.content.isNotBlank() && sig !in localKeys) {
                            database.personalMemoryDao().insertMemory(
                                PersonalMemoryEntity(
                                    memoryKey = cm.memoryKey,
                                    category = cm.category,
                                    content = cm.content,
                                    updatedAt = cm.updatedAt?.toDate()?.time ?: System.currentTimeMillis()
                                )
                            )
                        }
                    }
                    if (!reconciledMemories) {
                        reconciledMemories = true
                        val cloudKeys = cloudMemories.map { "${it.memoryKey.trim()}|${it.category.trim()}|${it.content.trim()}" }.toSet()
                        for (local in localMemories) {
                            val sig = "${local.memoryKey.trim()}|${local.category.trim()}|${local.content.trim()}"
                            if (sig !in cloudKeys) {
                                repo.saveMemory(local)
                            }
                        }
                    }
                }
        }

        var reconciledConversations = false
        viewModelScope.launch(Dispatchers.IO) {
            repo.observeConversations(limit = 50)
                .catch { e ->
                    if (e is CancellationException) throw e
                    Log.e(tag, "Conversations cloud stream error: ${e.message}", e)
                }
                .collect { cloudMessages ->
                    val localMessages = conversationRepository.getAllConversationsOnce()
                    val localSigs = localMessages.map { "${it.role}|${it.text.trim()}|${it.timestamp}" }.toSet()
                    for (cm in cloudMessages) {
                        val sig = "${cm.role}|${cm.text.trim()}|${cm.clientTimestamp}"
                        if (cm.text.isNotBlank() && sig !in localSigs) {
                            conversationRepository.saveMessage(
                                ChatMessageItem(
                                    role = cm.role,
                                    text = cm.text,
                                    timestamp = if (cm.clientTimestamp > 0L) cm.clientTimestamp else System.currentTimeMillis(),
                                    actionBadge = cm.actionBadge
                                )
                            )
                        }
                    }
                    if (!reconciledConversations) {
                        reconciledConversations = true
                        val cloudSigs = cloudMessages.map { "${it.role}|${it.text.trim()}|${it.clientTimestamp}" }.toSet()
                        for (local in localMessages.takeLast(50)) {
                            val sig = "${local.role}|${local.text.trim()}|${local.timestamp}"
                            if (sig !in cloudSigs) {
                                repo.saveConversationMessage(local)
                            }
                        }
                    }
                }
        }

        var reconciledReminders = false
        viewModelScope.launch(Dispatchers.IO) {
            repo.observeReminders()
                .catch { e ->
                    if (e is CancellationException) throw e
                    Log.e(tag, "Reminders cloud stream error: ${e.message}", e)
                }
                .collect { cloudReminders ->
                    val localReminders = database.reminderDao().getAllReminders().first()
                    val localKeys = localReminders.map { "${it.title.trim()}|${it.triggerTime}" }.toSet()
                    for (cr in cloudReminders) {
                        val key = "${cr.title.trim()}|${cr.triggerTime}"
                        if (cr.title.isNotBlank() && key !in localKeys) {
                            cloudPulledReminderKeys.add(key)
                            database.reminderDao().insertReminder(
                                ReminderEntity(
                                    title = cr.title,
                                    triggerTime = cr.triggerTime,
                                    isCompleted = cr.completed,
                                    createdAt = cr.createdAt?.toDate()?.time ?: System.currentTimeMillis()
                                )
                            )
                        }
                    }
                    if (!reconciledReminders) {
                        reconciledReminders = true
                        val cloudKeys = cloudReminders.map { "${it.title.trim()}|${it.triggerTime}" }.toSet()
                        for (local in localReminders) {
                            val key = "${local.title.trim()}|${local.triggerTime}"
                            if (key !in cloudKeys) {
                                repo.saveReminder(local)
                            }
                        }
                    }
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

        val currentLang = _uiState.value.selectedLanguage
        val policyCheck = WebsiteDefenseManager.evaluateSecurityRequest(prompt, currentLang)
        if (!policyCheck.isAllowed) {
            enforceSecurityMisuseShutdown(policyCheck, userPromptToLog = prompt)
            return
        }

        val userMsg = ChatMessageItem(role = "user", text = prompt)
        val userMessages = _uiState.value.messages + userMsg
        _uiState.update {
            it.copy(
                status = AssistantStatus.THINKING,
                errorMessage = null,
                messages = userMessages
            )
        }
        persistNewMessage(userMsg)

        viewModelScope.launch {

            // 1. Direct local task execution via ActionOrchestrationEngine (Instant, Verified, Offline-Safe)
            if (orchestrationEngine.canHandleLocally(prompt)) {
                val orchResult = orchestrationEngine.orchestrateCommand(prompt, currentLang)

                applyOrchestrationResult(orchResult, prompt)

                val modelMsg = ChatMessageItem(
                    role = "model",
                    text = orchResult.spokenConfirmation,
                    actionBadge = orchResult.displayMessage
                )
                val finalMessages = _uiState.value.messages + modelMsg
                _uiState.update {
                    it.copy(
                        status = AssistantStatus.SPEAKING,
                        messages = finalMessages
                    )
                }
                persistNewMessage(modelMsg)

                audioPlayer?.setLanguage(_uiState.value.selectedLanguage)
                audioPlayer?.speakResponse(orchResult.spokenConfirmation, viewModelScope)
                return@launch
            }

            // 2. Generative dialogue: Always invoke Gemini via Firebase AI Logic (secured by App Check, no API key required)
            val allMems = _uiState.value.personalMemories
            val memoryContextList = allMems.filter { !it.category.equals("MasterRule", true) }.map { "[${it.category}] ${it.content}" }
            val customRulesList = allMems.filter { it.category.equals("MasterRule", true) }.map { it.content }
            val result = restService.sendMessage(
                userPrompt = prompt,
                apiKey = _uiState.value.apiKey,
                voiceName = _uiState.value.selectedVoice,
                modelPersona = _uiState.value.selectedModelPersona,
                language = currentLang,
                copilotPersona = _uiState.value.activeCopilotPersona,
                personalMemories = memoryContextList,
                commandMode = _uiState.value.commandMode,
                websiteDefenseEnabled = _uiState.value.isWebsiteDefenseEnabled,
                customMasterRules = customRulesList,
                selectedAiModel = _uiState.value.selectedAiModel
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
                if (result.actionSummary?.contains("CAPCUT_STUDIO_OPENED", ignoreCase = true) == true) {
                    openCapCutStudio(true, prompt)
                }
                if (result.actionSummary?.contains("ACCOUNT_LOGIN_OPENED", ignoreCase = true) == true) {
                    openAccountLogin(true)
                }

                val modelMsg = ChatMessageItem(
                    role = "model",
                    text = result.replyText,
                    actionBadge = result.actionSummary
                )
                val finalMessages = _uiState.value.messages + modelMsg
                _uiState.update {
                    it.copy(
                        status = AssistantStatus.SPEAKING,
                        errorMessage = null,
                        messages = finalMessages
                    )
                }
                persistNewMessage(modelMsg)

                audioPlayer?.setLanguage(_uiState.value.selectedLanguage)
                audioPlayer?.speakResponse(result.replyText, viewModelScope)
            } else {
                // Surface real Firebase AI Logic / App Check / network errors transparently to user
                val errorMsg = ChatMessageItem(
                    role = "model",
                    text = result.replyText,
                    actionBadge = "⚠️ AI ERROR"
                )
                val finalMessages = _uiState.value.messages + errorMsg
                _uiState.update {
                    it.copy(
                        status = AssistantStatus.ERROR,
                        errorMessage = result.replyText,
                        messages = finalMessages
                    )
                }
                persistNewMessage(errorMsg)
            }
        }
    }

    private fun applyOrchestrationResult(orchResult: OrchestrationResult, originalPrompt: String) {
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
            val topic = orchResult.deepResearchTopic
            if (!topic.isNullOrBlank()) {
                startDeepResearch(topic, autoSpeak = true)
            }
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
        if (orchResult.openChatHistory) {
            openChatHistory(true)
        }
        if (orchResult.openPersonalMemory) {
            openPersonalMemory(true)
        }
        if (orchResult.openCapCutStudio) {
            openCapCutStudio(true, orchResult.capCutEditPrompt.orEmpty())
            if (orchResult.launchCapCutApp) {
                CapCutEditingEngine.launchCapCut(getApplication())
            }
        }
        if (orchResult.openAccountLogin) {
            openAccountLogin(true)
        }
        if (orchResult.copilotPersona != null) {
            setCopilotPersona(orchResult.copilotPersona)
        }
        if (orchResult.commandMode != null) {
            setCommandMode(orchResult.commandMode)
        }
        if (orchResult.websiteDefenseEnabled != null) {
            toggleWebsiteDefense(orchResult.websiteDefenseEnabled)
        }
        if (orchResult.openMasterDefenseHub) {
            openMasterDefenseHub(true)
        }
        if (orchResult.stopAllActiveTasks) {
            audioPlayer?.stopPlayback()
        }
        if (orchResult.openProductHunter || orchResult.actionType == "PRODUCT_HUNTED") {
            val q = orchResult.huntedProductData["query"]?.toString() ?: originalPrompt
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
    }

    fun startDeepResearch(query: String, autoSpeak: Boolean = true) {
        val cleanQuery = query.trim()
        if (cleanQuery.isBlank()) {
            _uiState.update {
                it.copy(deepResearchError = "Please enter a topic or question to research.")
            }
            return
        }

        val policyCheck = WebsiteDefenseManager.evaluateSecurityRequest(cleanQuery, _uiState.value.selectedLanguage)
        if (!policyCheck.isAllowed) {
            deepResearchJob?.cancel()
            _uiState.update {
                it.copy(
                    isDeepResearching = false,
                    deepResearchResult = null,
                    deepResearchSources = emptyList(),
                    deepResearchError = policyCheck.refusalMessage
                )
            }
            enforceSecurityMisuseShutdown(policyCheck, closeSheets = true)
            return
        }

        deepResearchJob?.cancel()
        _uiState.update {
            it.copy(
                deepResearchQuery = cleanQuery,
                isDeepResearching = true,
                deepResearchStep = 1,
                deepResearchResult = null,
                deepResearchSources = emptyList(),
                deepResearchError = null
            )
        }

        deepResearchJob = viewModelScope.launch {
            try {
                val report = DeepResearchEngine.conductResearch(
                    query = cleanQuery,
                    language = _uiState.value.selectedLanguage,
                    apiKey = _uiState.value.apiKey,
                    onStepChanged = { step ->
                        _uiState.update { it.copy(deepResearchStep = step) }
                    }
                )
                _uiState.update {
                    it.copy(
                        isDeepResearching = false,
                        deepResearchStep = 5,
                        deepResearchResult = report.detailedReport,
                        deepResearchSources = report.sources,
                        deepResearchError = report.aiErrorMessage
                    )
                }
                if (autoSpeak) {
                    audioPlayer?.setLanguage(_uiState.value.selectedLanguage)
                    audioPlayer?.speakResponse(report.spokenSummary, viewModelScope)
                }
            } catch (ce: CancellationException) {
                throw ce
            } catch (e: Exception) {
                Log.e(tag, "Deep research failed: ${e.message}", e)
                _uiState.update {
                    it.copy(
                        isDeepResearching = false,
                        deepResearchError = "Deep research error: ${e.message ?: "Unknown error"}"
                    )
                }
            }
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
        setVoiceOutputEnabled(!_uiState.value.isVoiceOutputEnabled)
    }

    fun setVoiceOutputEnabled(enabled: Boolean) {
        _uiState.update { it.copy(isVoiceOutputEnabled = enabled) }
        audioPlayer?.isVoiceOutputEnabled = enabled
        prefsManager.isVoiceOutputEnabled = enabled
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

    fun openChatHistory(open: Boolean) {
        _uiState.update { it.copy(isChatHistoryOpen = open) }
    }

    fun openCapCutStudio(open: Boolean, initialPrompt: String = "") {
        _uiState.update {
            it.copy(
                isCapCutStudioOpen = open,
                capCutInitialPrompt = if (open) initialPrompt else ""
            )
        }
    }

    fun openAccountLogin(open: Boolean) {
        _uiState.update { it.copy(isAccountLoginOpen = open) }
    }

    fun togglePinLock(enabled: Boolean) {
        val hasPin = prefsManager.appAccessPin.length == 4
        val nextEnabled = enabled && hasPin
        prefsManager.isPinLockEnabled = nextEnabled
        _uiState.update {
            it.copy(
                isPinLockEnabled = nextEnabled,
                hasConfiguredPin = hasPin,
                isAppPinLocked = if (!nextEnabled) false else it.isAppPinLocked
            )
        }
    }

    fun saveAppPin(pin: String) {
        val clean = pin.filter { it.isDigit() }.take(4)
        if (clean.length == 4) {
            prefsManager.appAccessPin = clean
            prefsManager.isPinLockEnabled = true
            _uiState.update {
                it.copy(
                    isPinLockEnabled = true,
                    hasConfiguredPin = true,
                    isAppPinLocked = false
                )
            }
        }
    }

    fun lockAppNow() {
        if (prefsManager.isPinLockEnabled && prefsManager.appAccessPin.length == 4) {
            _uiState.update { it.copy(isAppPinLocked = true, isAccountLoginOpen = false) }
        }
    }

    fun verifyAppPin(enteredPin: String): Boolean {
        val saved = prefsManager.appAccessPin
        return if (saved.isNotBlank() && enteredPin == saved) {
            _uiState.update { it.copy(isAppPinLocked = false) }
            true
        } else {
            false
        }
    }

    fun openPersonalMemory(open: Boolean) {
        if (open) {
            refreshSystemTelemetry()
        }
        _uiState.update { it.copy(isPersonalMemoryOpen = open) }
    }

    fun setCopilotPersona(persona: String) {
        _uiState.update { it.copy(activeCopilotPersona = persona) }
    }

    fun addPersonalMemory(key: String, category: String, content: String) {
        if (content.isBlank()) return
        viewModelScope.launch(Dispatchers.IO) {
            val entity = PersonalMemoryEntity(
                memoryKey = key.ifBlank { "Fact" },
                category = category.ifBlank { "Preference" },
                content = content.trim()
            )
            val insertedId = database.personalMemoryDao().insertMemory(entity)
            cloudRepository?.saveMemory(entity.copy(id = insertedId))
        }
    }

    fun deletePersonalMemory(id: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            database.personalMemoryDao().deleteMemoryById(id)
            cloudRepository?.deleteMemory(id)
        }
    }

    fun openMasterDefenseHub(open: Boolean) {
        _uiState.update { it.copy(isMasterDefenseOpen = open) }
    }

    fun activateEthicalSecurityMode(openHub: Boolean = true) {
        prefsManager.isWebsiteDefenseEnabled = true
        prefsManager.commandMode = "DEFENSE"
        viewModelScope.launch(Dispatchers.IO) {
            cloudRepository?.updateUserPreferences(commandMode = "DEFENSE")
        }
        _uiState.update {
            it.copy(
                isWebsiteDefenseEnabled = true,
                isDefenseLockedByMisuse = false,
                commandMode = "DEFENSE",
                isMasterDefenseOpen = openHub,
                errorMessage = null
            )
        }
        val lang = _uiState.value.selectedLanguage
        val spoken = when {
            lang.startsWith("ur", true) || lang.startsWith("pa", true) ->
                "ایتھیکل سیکیورٹی موڈ آن کر دیا گیا ہے۔ یہ صرف قانونی تحفظ اور اپنی سائٹ کے آڈٹ کے لیے ہے۔"
            lang.startsWith("hi", true) ->
                "एथिकल सिक्योरिटी मोड चालू कर दिया गया है। यह केवल सुरक्षित रक्षा और आपकी वेबसाइट ऑडिट के लिए है।"
            else ->
                "Ethical Security Mode activated. Authorized defensive auditing and protection ready."
        }
        audioPlayer?.setLanguage(lang)
        audioPlayer?.speakResponse(spoken, viewModelScope)
    }

    private fun enforceSecurityMisuseShutdown(
        policyCheck: com.example.service.SecurityPolicyCheck,
        userPromptToLog: String? = null,
        closeSheets: Boolean = true
    ) {
        prefsManager.isWebsiteDefenseEnabled = false
        prefsManager.commandMode = "AUTO"
        viewModelScope.launch(Dispatchers.IO) {
            cloudRepository?.updateUserPreferences(commandMode = "AUTO")
        }

        val newMessages = mutableListOf<ChatMessageItem>()
        if (!userPromptToLog.isNullOrBlank()) {
            val uMsg = ChatMessageItem(role = "user", text = userPromptToLog)
            newMessages.add(uMsg)
            persistNewMessage(uMsg)
        }
        val blockMsg = ChatMessageItem(
            role = "model",
            text = policyCheck.refusalMessage,
            actionBadge = "🛡️ AUTO-OFF: MISUSE BLOCKED"
        )
        newMessages.add(blockMsg)
        persistNewMessage(blockMsg)

        _uiState.update {
            it.copy(
                isWebsiteDefenseEnabled = false,
                isDefenseLockedByMisuse = true,
                commandMode = "AUTO",
                isMasterDefenseOpen = if (closeSheets) false else it.isMasterDefenseOpen,
                isDeepResearchOpen = if (closeSheets) false else it.isDeepResearchOpen,
                isDefenseScanning = false,
                lastDefenseReport = policyCheck.refusalMessage,
                errorMessage = policyCheck.shortBanner,
                status = AssistantStatus.READY,
                messages = it.messages + newMessages
            )
        }
        audioPlayer?.setLanguage(_uiState.value.selectedLanguage)
        audioPlayer?.speakResponse(policyCheck.refusalMessage, viewModelScope)
    }

    fun setCommandMode(mode: String) {
        val normalized = mode.uppercase().trim()
        prefsManager.commandMode = normalized
        _uiState.update { it.copy(commandMode = normalized) }
        viewModelScope.launch(Dispatchers.IO) {
            cloudRepository?.updateUserPreferences(commandMode = normalized)
        }
    }

    fun toggleWebsiteDefense(enabled: Boolean) {
        prefsManager.isWebsiteDefenseEnabled = enabled
        val nextCommandMode = when {
            enabled -> "DEFENSE"
            _uiState.value.commandMode == "DEFENSE" -> "AUTO"
            else -> _uiState.value.commandMode
        }
        prefsManager.commandMode = nextCommandMode
        _uiState.update {
            it.copy(
                isWebsiteDefenseEnabled = enabled,
                isDefenseLockedByMisuse = if (enabled) false else it.isDefenseLockedByMisuse,
                commandMode = nextCommandMode
            )
        }
        viewModelScope.launch(Dispatchers.IO) {
            cloudRepository?.updateUserPreferences(commandMode = nextCommandMode)
        }
    }

    fun addMasterPromptRule(ruleContent: String) {
        if (ruleContent.isBlank()) return
        val policyCheck = WebsiteDefenseManager.evaluateSecurityRequest(ruleContent, _uiState.value.selectedLanguage)
        if (!policyCheck.isAllowed) {
            enforceSecurityMisuseShutdown(policyCheck, userPromptToLog = ruleContent)
            return
        }
        addPersonalMemory("MasterRule", "MasterRule", ruleContent.trim())
    }

    fun runWebsiteDefenseAudit(url: String) {
        val trimmed = url.trim()
        val policyCheck = WebsiteDefenseManager.evaluateSecurityRequest(trimmed, _uiState.value.selectedLanguage)
        if (!policyCheck.isAllowed) {
            enforceSecurityMisuseShutdown(policyCheck, userPromptToLog = trimmed)
            return
        }
        if (trimmed.isNotBlank()) {
            prefsManager.monitoredWebsiteUrl = trimmed
        }
        _uiState.update { it.copy(monitoredWebsiteUrl = trimmed, isDefenseScanning = true) }
        viewModelScope.launch {
            val report = WebsiteDefenseManager.auditWebsite(trimmed, _uiState.value.selectedLanguage)
            _uiState.update {
                it.copy(
                    isDefenseScanning = false,
                    isWebsiteDefenseEnabled = true,
                    isDefenseLockedByMisuse = false,
                    lastDefenseReport = report.formattedReport
                )
            }
            prefsManager.isWebsiteDefenseEnabled = true
            audioPlayer?.setLanguage(_uiState.value.selectedLanguage)
            audioPlayer?.speakResponse(report.spokenSummary, viewModelScope)
        }
    }

    fun triggerEmergencyStopAll() {
        viewModelScope.launch {
            audioPlayer?.stopPlayback()
            toolManager.termuxManager.stopPythonApp()
            stopConversationSession()
            _uiState.update { it.copy(errorMessage = "All JARVIS voice & background tasks stopped.") }
        }
    }

    fun refreshSystemTelemetry() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val app = getApplication<Application>()
                val actManager = app.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
                val memInfo = ActivityManager.MemoryInfo()
                actManager?.getMemoryInfo(memInfo)
                val freeRamMb = memInfo.availMem / (1024 * 1024)
                val totalRamMb = (memInfo.totalMem / (1024 * 1024)).coerceAtLeast(1L)
                val statFs = StatFs(Environment.getDataDirectory().path)
                val freeGb = (statFs.availableBlocksLong * statFs.blockSizeLong) / (1024.0 * 1024.0 * 1024.0)
                val bStatus = app.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
                val battery = bStatus?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: 85
                val cores = Runtime.getRuntime().availableProcessors()
                val summary = "CPU: $cores Cores | RAM Free: $freeRamMb/$totalRamMb MB | Storage Free: ${String.format("%.1f", freeGb)} GB | Battery: $battery%"
                _uiState.update { it.copy(telemetrySummary = summary) }
            } catch (e: Exception) {
                Log.w(tag, "Telemetry refresh failed: ${e.message}")
            }
        }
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

            val huntMsg = ChatMessageItem(
                role = "model",
                text = res.spokenConfirmation,
                actionBadge = res.displayMessage
            )
            val finalMessages = _uiState.value.messages + huntMsg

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
            persistNewMessage(huntMsg)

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
        viewModelScope.launch(Dispatchers.IO) {
            cloudRepository?.updateUserPreferences(preferredLanguage = langCode)
        }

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
            syncedNoteIds.remove(note.id)
            cloudRepository?.deleteNote(note.id)
        }
    }

    fun deleteReminder(reminder: ReminderEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            database.reminderDao().deleteReminder(reminder)
            syncedReminderIds.remove(reminder.id)
            cloudRepository?.deleteReminder(reminder.id)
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
                val userWakeMsg = ChatMessageItem(role = "user", text = wakeWord)
                val greetingMsg = ChatMessageItem(role = "model", text = greeting)
                val currentMessages = _uiState.value.messages + userWakeMsg + greetingMsg
                _uiState.update {
                    it.copy(messages = currentMessages, status = AssistantStatus.SPEAKING)
                }
                viewModelScope.launch(Dispatchers.IO) {
                    val userId = conversationRepository.saveMessage(userWakeMsg)
                    val greetId = conversationRepository.saveMessage(greetingMsg)
                    cloudRepository?.saveConversationMessage(userWakeMsg.copy(id = userId))
                    cloudRepository?.saveConversationMessage(greetingMsg.copy(id = greetId))
                }
                audioPlayer?.setLanguage(_uiState.value.selectedLanguage)
                audioPlayer?.speakResponse(greeting, viewModelScope)
            }
        }
    }

    private fun persistNewMessage(message: ChatMessageItem) {
        viewModelScope.launch(Dispatchers.IO) {
            val insertedId = conversationRepository.saveMessage(message)
            cloudRepository?.saveConversationMessage(message.copy(id = insertedId))
        }
    }

    fun deleteConversationMessage(id: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            conversationRepository.deleteMessage(id)
            cloudRepository?.deleteConversationMessage(id)
        }
    }

    fun clearConversationHistory() {
        _uiState.update { it.copy(messages = emptyList()) }
        prefsManager.clearConversationHistory()
        viewModelScope.launch(Dispatchers.IO) {
            conversationRepository.clearHistory()
            cloudRepository?.clearAllConversations()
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
