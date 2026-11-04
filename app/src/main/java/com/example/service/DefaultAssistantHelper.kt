package com.example.service

import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.util.Log

object DefaultAssistantHelper {
    private const val TAG = "DefaultAssistantHelper"

    /**
     * Attempts to open Android's Voice Input / Default Assistant Settings screen.
     */
    fun openDefaultAssistantSettings(context: Context) {
        val intentList = listOf(
            Intent(Settings.ACTION_VOICE_INPUT_SETTINGS),
            Intent("android.settings.VOICE_INPUT_SETTINGS"),
            Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS),
            Intent(Settings.ACTION_SETTINGS)
        )

        for (intent in intentList) {
            try {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(intent)
                return
            } catch (e: Exception) {
                Log.w(TAG, "Failed intent ${intent.action}: ${e.message}")
            }
        }
    }
}
