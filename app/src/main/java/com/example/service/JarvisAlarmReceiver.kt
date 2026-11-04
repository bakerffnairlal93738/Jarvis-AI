package com.example.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.RingtoneManager
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R
import com.example.data.JarvisDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * BroadcastReceiver triggered by AlarmManager to post real notifications
 * when user reminders/alarms expire.
 */
class JarvisAlarmReceiver : BroadcastReceiver() {
    private val tag = "JarvisAlarmReceiver"

    override fun onReceive(context: Context, intent: Intent) {
        val reminderId = intent.getLongExtra(EXTRA_REMINDER_ID, -1L)
        val title = intent.getStringExtra(EXTRA_TITLE) ?: "Reminder"

        Log.d(tag, "Received alarm trigger for reminder #$reminderId: $title")

        showReminderNotification(context, reminderId, title)

        if (reminderId > 0) {
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val db = JarvisDatabase.getInstance(context)
                    db.reminderDao().markCompleted(reminderId)
                } catch (e: Exception) {
                    Log.w(tag, "Failed to update reminder status: ${e.message}")
                }
            }
        }
    }

    private fun showReminderNotification(context: Context, reminderId: Long, title: String) {
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channelId = "jarvis_reminders_channel"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "JARVIS Reminders & Alarms",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notifies when scheduled JARVIS reminders and tasks are due"
                enableVibration(true)
                enableLights(true)
            }
            notificationManager.createNotificationChannel(channel)
        }

        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("OPEN_REMINDERS", true)
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            reminderId.toInt(),
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val defaultSound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("JARVIS Alert • Reminder Due")
            .setContentText(title)
            .setStyle(NotificationCompat.BigTextStyle().bigText("⏰ $title\nScheduled by JARVIS Personal Assistant."))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setSound(defaultSound)
            .setVibrate(longArrayOf(0, 300, 200, 300))
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        notificationManager.notify(reminderId.toInt().coerceAtLeast(1001), notification)
    }

    companion object {
        const val EXTRA_REMINDER_ID = "com.example.service.EXTRA_REMINDER_ID"
        const val EXTRA_TITLE = "com.example.service.EXTRA_TITLE"
    }
}
