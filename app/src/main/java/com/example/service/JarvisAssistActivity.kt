package com.example.service

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import com.example.MainActivity

/**
 * Trampoline activity responding to android.intent.action.ASSIST.
 * When Android triggers the default digital assistant (e.g. hold Power button or Home button),
 * this activity starts MainActivity with EXTRA_START_LISTENING so JARVIS begins listening immediately.
 */
class JarvisAssistActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            val launchIntent = Intent(this, MainActivity::class.java).apply {
                action = Intent.ACTION_ASSIST
                putExtra(MainActivity.EXTRA_START_LISTENING, true)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            }
            startActivity(launchIntent)
        } catch (_: Exception) {
        }
        finish()
    }
}
