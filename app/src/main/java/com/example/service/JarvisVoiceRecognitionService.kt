package com.example.service

import android.content.Intent
import android.speech.RecognitionService

/**
 * Underlying RecognitionService companion for VoiceInteractionService.
 */
class JarvisVoiceRecognitionService : RecognitionService() {
    override fun onStartListening(recognizerIntent: Intent?, listener: Callback?) {
    }

    override fun onCancel(listener: Callback?) {
    }

    override fun onStopListening(listener: Callback?) {
    }
}
