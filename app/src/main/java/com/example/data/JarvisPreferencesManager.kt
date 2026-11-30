package com.example.data

import android.content.Context
import android.content.SharedPreferences
import com.example.service.ChatMessageItem
import org.json.JSONArray
import org.json.JSONObject

/**
 * Manages persistent storage for all JARVIS settings, credentials, voice configurations,
 * and conversation history across app restarts and task clears.
 */
class JarvisPreferencesManager(context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences("jarvis_persistent_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_API_KEY = "key_gemini_api_key"
        private const val KEY_VOICE = "key_selected_voice"
        private const val KEY_VOICE_GENDER = "key_voice_gender"
        private const val KEY_LANGUAGE = "key_selected_language"
        private const val KEY_MODEL_PERSONA = "key_model_persona"
        private const val KEY_VOICE_OUTPUT_ENABLED = "key_voice_output_enabled"
        private const val KEY_SPEECH_RATE = "key_speech_rate"
        private const val KEY_SPEECH_PITCH = "key_speech_pitch"
        private const val KEY_CONTINUOUS_LISTENING = "key_continuous_listening"
        private const val KEY_BARGE_IN_SENSITIVITY = "key_barge_in_sensitivity"
        private const val KEY_WAKE_WORD_ENABLED = "key_wake_word_enabled"
        private const val KEY_WAKE_WORD_SENSITIVITY = "key_wake_word_sensitivity"
        private const val KEY_SPEECH_VOLUME = "key_speech_volume"
        private const val KEY_SELECTED_MODE = "key_selected_mode"
        private const val KEY_NOISE_SUPPRESSION_ENABLED = "key_noise_suppression_enabled"
        private const val KEY_NOISE_SUPPRESSION_LEVEL = "key_noise_suppression_level"
        private const val KEY_RUN_IN_BACKGROUND = "key_run_in_background"
        private const val KEY_MISSED_CALL_ALERT_ENABLED = "key_missed_call_alert_enabled"
        private const val KEY_SELECTED_AI_MODEL = "key_selected_ai_model"
        private const val KEY_CONVERSATION_HISTORY = "key_conversation_history"
        private const val KEY_ORB_TYPE = "key_orb_type"
        private const val KEY_ORB_SIZE = "key_orb_size"
        private const val KEY_ORB_COLOR_HUE = "key_orb_color_hue"
        private const val KEY_AURA_BORDER_MODE = "key_aura_border_mode"
        private const val KEY_SHOW_SPECTRUM = "key_show_spectrum"
        private const val KEY_LAUNCHER_IDENTITY = "key_launcher_identity"
        private const val KEY_HAPTIC_FEEDBACK = "key_haptic_feedback"
        private const val KEY_COMMAND_MODE = "key_command_mode"
        private const val KEY_WEBSITE_DEFENSE_ENABLED = "key_website_defense_enabled"
        private const val KEY_MONITORED_WEBSITE_URL = "key_monitored_website_url"
        private const val KEY_PIN_LOCK_ENABLED = "key_pin_lock_enabled"
        private const val KEY_APP_ACCESS_PIN = "key_app_access_pin"
    }

    // Optional manual API key override (Firebase AI Logic + App Check requires no API key)
    var apiKey: String
        get() = prefs.getString(KEY_API_KEY, "") ?: ""
        set(value) {
            prefs.edit().putString(KEY_API_KEY, value.trim()).commit()
        }

    var selectedVoice: String
        get() = prefs.getString(KEY_VOICE, "Kore") ?: "Kore"
        set(value) { prefs.edit().putString(KEY_VOICE, value).commit() }

    var selectedVoiceGender: String
        get() = prefs.getString(KEY_VOICE_GENDER, "MALE") ?: "MALE"
        set(value) { prefs.edit().putString(KEY_VOICE_GENDER, value).commit() }

    var selectedLanguage: String
        get() = prefs.getString(KEY_LANGUAGE, "auto") ?: "auto"
        set(value) { prefs.edit().putString(KEY_LANGUAGE, value).commit() }

    var selectedModelPersona: String
        get() = prefs.getString(KEY_MODEL_PERSONA, "JARVIS") ?: "JARVIS"
        set(value) { prefs.edit().putString(KEY_MODEL_PERSONA, value).commit() }

    var selectedAiModel: String
        get() {
            val saved = prefs.getString(KEY_SELECTED_AI_MODEL, "Gemini 3.8 Flash") ?: "Gemini 3.8 Flash"
            return if (saved.equals("Gemini 2.5 Flash", ignoreCase = true)) "Gemini 3.8 Flash" else saved
        }
        set(value) { prefs.edit().putString(KEY_SELECTED_AI_MODEL, value).commit() }

    var isVoiceOutputEnabled: Boolean
        get() = prefs.getBoolean(KEY_VOICE_OUTPUT_ENABLED, true)
        set(value) { prefs.edit().putBoolean(KEY_VOICE_OUTPUT_ENABLED, value).commit() }

    var speechRate: Float
        get() = prefs.getFloat(KEY_SPEECH_RATE, 1.2f)
        set(value) { prefs.edit().putFloat(KEY_SPEECH_RATE, value).commit() }

    var speechPitch: Float
        get() = prefs.getFloat(KEY_SPEECH_PITCH, 1.05f)
        set(value) { prefs.edit().putFloat(KEY_SPEECH_PITCH, value).commit() }

    var isContinuousListening: Boolean
        get() = prefs.getBoolean(KEY_CONTINUOUS_LISTENING, true)
        set(value) { prefs.edit().putBoolean(KEY_CONTINUOUS_LISTENING, value).commit() }

    var bargeInSensitivity: Float
        get() = prefs.getFloat(KEY_BARGE_IN_SENSITIVITY, 0.35f)
        set(value) { prefs.edit().putFloat(KEY_BARGE_IN_SENSITIVITY, value).commit() }

    var isWakeWordEnabled: Boolean
        get() = prefs.getBoolean(KEY_WAKE_WORD_ENABLED, true)
        set(value) { prefs.edit().putBoolean(KEY_WAKE_WORD_ENABLED, value).commit() }

    var wakeWordSensitivity: Float
        get() = prefs.getFloat(KEY_WAKE_WORD_SENSITIVITY, 0.5f)
        set(value) { prefs.edit().putFloat(KEY_WAKE_WORD_SENSITIVITY, value).commit() }

    var speechVolume: Float
        get() = prefs.getFloat(KEY_SPEECH_VOLUME, 1.0f)
        set(value) { prefs.edit().putFloat(KEY_SPEECH_VOLUME, value.coerceIn(0.05f, 1.0f)).commit() }

    var selectedMode: String
        get() = prefs.getString(KEY_SELECTED_MODE, "LIVE") ?: "LIVE"
        set(value) { prefs.edit().putString(KEY_SELECTED_MODE, value).commit() }

    var isNoiseSuppressionEnabled: Boolean
        get() = prefs.getBoolean(KEY_NOISE_SUPPRESSION_ENABLED, true)
        set(value) { prefs.edit().putBoolean(KEY_NOISE_SUPPRESSION_ENABLED, value).commit() }

    var noiseSuppressionLevel: Float
        get() = prefs.getFloat(KEY_NOISE_SUPPRESSION_LEVEL, 0.70f)
        set(value) { prefs.edit().putFloat(KEY_NOISE_SUPPRESSION_LEVEL, value.coerceIn(0.1f, 1.0f)).commit() }

    var isRunInBackgroundEnabled: Boolean
        get() = prefs.getBoolean(KEY_RUN_IN_BACKGROUND, true)
        set(value) { prefs.edit().putBoolean(KEY_RUN_IN_BACKGROUND, value).commit() }

    var isMissedCallAlertEnabled: Boolean
        get() = prefs.getBoolean(KEY_MISSED_CALL_ALERT_ENABLED, true)
        set(value) { prefs.edit().putBoolean(KEY_MISSED_CALL_ALERT_ENABLED, value).commit() }

    var orbType: String
        get() = prefs.getString(KEY_ORB_TYPE, "ENERGY") ?: "ENERGY"
        set(value) { prefs.edit().putString(KEY_ORB_TYPE, value).commit() }

    var orbSize: Float
        get() = prefs.getFloat(KEY_ORB_SIZE, 185f)
        set(value) { prefs.edit().putFloat(KEY_ORB_SIZE, value).commit() }

    var orbColorHue: Float
        get() = prefs.getFloat(KEY_ORB_COLOR_HUE, 180f)
        set(value) { prefs.edit().putFloat(KEY_ORB_COLOR_HUE, value).commit() }

    var isAuraBorderMode: Boolean
        get() = prefs.getBoolean(KEY_AURA_BORDER_MODE, false)
        set(value) { prefs.edit().putBoolean(KEY_AURA_BORDER_MODE, value).commit() }

    var showVoiceSpectrum: Boolean
        get() = prefs.getBoolean(KEY_SHOW_SPECTRUM, true)
        set(value) { prefs.edit().putBoolean(KEY_SHOW_SPECTRUM, value).commit() }

    var launcherIdentity: String
        get() = prefs.getString(KEY_LAUNCHER_IDENTITY, "ARC_REACTOR") ?: "ARC_REACTOR"
        set(value) { prefs.edit().putString(KEY_LAUNCHER_IDENTITY, value).commit() }

    var isHapticFeedbackEnabled: Boolean
        get() = prefs.getBoolean(KEY_HAPTIC_FEEDBACK, true)
        set(value) { prefs.edit().putBoolean(KEY_HAPTIC_FEEDBACK, value).commit() }

    var commandMode: String
        get() = prefs.getString(KEY_COMMAND_MODE, "AUTO") ?: "AUTO"
        set(value) { prefs.edit().putString(KEY_COMMAND_MODE, value).commit() }

    var isWebsiteDefenseEnabled: Boolean
        get() = prefs.getBoolean(KEY_WEBSITE_DEFENSE_ENABLED, false)
        set(value) { prefs.edit().putBoolean(KEY_WEBSITE_DEFENSE_ENABLED, value).commit() }

    var monitoredWebsiteUrl: String
        get() = prefs.getString(KEY_MONITORED_WEBSITE_URL, "") ?: ""
        set(value) { prefs.edit().putString(KEY_MONITORED_WEBSITE_URL, value.trim()).commit() }

    var isPinLockEnabled: Boolean
        get() = prefs.getBoolean(KEY_PIN_LOCK_ENABLED, false)
        set(value) { prefs.edit().putBoolean(KEY_PIN_LOCK_ENABLED, value).commit() }

    var appAccessPin: String
        get() = prefs.getString(KEY_APP_ACCESS_PIN, "") ?: ""
        set(value) { prefs.edit().putString(KEY_APP_ACCESS_PIN, value.filter { it.isDigit() }.take(4)).commit() }

    // Conversation History Persistence
    fun getConversationHistory(): List<ChatMessageItem> {
        val raw = prefs.getString(KEY_CONVERSATION_HISTORY, null) ?: return emptyList()
        val list = mutableListOf<ChatMessageItem>()
        try {
            val arr = JSONArray(raw)
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                list.add(
                    ChatMessageItem(
                        role = obj.optString("role", "user"),
                        text = obj.optString("text", ""),
                        timestamp = obj.optLong("timestamp", System.currentTimeMillis()),
                        actionBadge = if (obj.has("actionBadge")) obj.optString("actionBadge") else null
                    )
                )
            }
        } catch (e: Exception) {
            // Ignore parse errors
        }
        return list
    }

    fun saveConversationHistory(messages: List<ChatMessageItem>) {
        val arr = JSONArray()
        // Save last 60 messages for speed and longevity
        for (m in messages.takeLast(60)) {
            val obj = JSONObject().apply {
                put("role", m.role)
                put("text", m.text)
                put("timestamp", m.timestamp)
                if (m.actionBadge != null) put("actionBadge", m.actionBadge)
            }
            arr.put(obj)
        }
        prefs.edit().putString(KEY_CONVERSATION_HISTORY, arr.toString()).commit()
    }

    fun clearConversationHistory() {
        prefs.edit().remove(KEY_CONVERSATION_HISTORY).commit()
    }

    // Hydration Tracker
    fun logWater(glasses: Int): Int {
        val todayKey = "water_" + java.text.SimpleDateFormat("yyyyMMdd", java.util.Locale.US).format(java.util.Date())
        val current = prefs.getInt(todayKey, 0) + glasses
        prefs.edit().putInt(todayKey, current).commit()
        return current
    }

    fun getTodayWater(): Int {
        val todayKey = "water_" + java.text.SimpleDateFormat("yyyyMMdd", java.util.Locale.US).format(java.util.Date())
        return prefs.getInt(todayKey, 0)
    }

    // Expense & Budget Tracker
    fun logExpense(amount: Double, item: String): Double {
        val todayKey = "expense_" + java.text.SimpleDateFormat("yyyyMMdd", java.util.Locale.US).format(java.util.Date())
        val itemsKey = "expense_items_" + java.text.SimpleDateFormat("yyyyMMdd", java.util.Locale.US).format(java.util.Date())
        val currentTotal = prefs.getFloat(todayKey, 0f) + amount.toFloat()
        val currentItems = prefs.getString(itemsKey, "") ?: ""
        val newItems = if (currentItems.isBlank()) "$item ($amount)" else "$currentItems, $item ($amount)"
        prefs.edit()
            .putFloat(todayKey, currentTotal)
            .putString(itemsKey, newItems)
            .commit()
        return currentTotal.toDouble()
    }

    fun getTodayExpenses(): Pair<Double, String> {
        val todayKey = "expense_" + java.text.SimpleDateFormat("yyyyMMdd", java.util.Locale.US).format(java.util.Date())
        val itemsKey = "expense_items_" + java.text.SimpleDateFormat("yyyyMMdd", java.util.Locale.US).format(java.util.Date())
        val total = prefs.getFloat(todayKey, 0f).toDouble()
        val items = prefs.getString(itemsKey, "No expenses logged today") ?: "No expenses logged today"
        return Pair(total, items)
    }

    // Habit Tracker
    fun logHabit(habitName: String): Int {
        val streakKey = "habit_streak_" + habitName.trim().lowercase()
        val current = prefs.getInt(streakKey, 0) + 1
        prefs.edit().putInt(streakKey, current).commit()
        return current
    }

    fun getHabitStreak(habitName: String): Int {
        val streakKey = "habit_streak_" + habitName.trim().lowercase()
        return prefs.getInt(streakKey, 0)
    }
}
