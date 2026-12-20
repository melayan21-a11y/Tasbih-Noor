package com.example.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.data.model.AsmaUlHusnaRepository

class DhikrReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val isDailyName = intent.getBooleanExtra(EXTRA_IS_DAILY_NAME, false)
        val notificationId = intent.getIntExtra(EXTRA_NOTIFICATION_ID, NOTIFICATION_ID)

        val (title, message) = if (isDailyName) {
            val todayName = AsmaUlHusnaRepository.nameOfTheDay()
            "Name of the Day: ${todayName.transliteration} (${todayName.arabic})" to
                "${todayName.meaning} — ${todayName.dailyPractice} Tap to recite ${todayName.dhikrTranslit} (${todayName.suggestedCount}×)."
        } else {
            val reminderTitle = intent.getStringExtra(EXTRA_TITLE) ?: "Time for Daily Dhikr"
            val reminderMessage = intent.getStringExtra(EXTRA_MESSAGE) ?: "Keep your tongue moist with the remembrance of Allah."
            reminderTitle to reminderMessage
        }

        showNotification(context, notificationId, title, message, isDailyName)
    }

    private fun showNotification(
        context: Context,
        notificationId: Int,
        title: String,
        message: String,
        openDailyName: Boolean
    ) {
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val channelId = "dhikr_reminders_channel"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Daily Dhikr & 99 Names Reminders",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Daily reminders for morning, evening, sleep adhkar, and the 99 Names Name of the Day."
                enableVibration(true)
            }
            notificationManager.createNotificationChannel(channel)
        }

        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            putExtra(EXTRA_OPEN_DAILY_NAME, openDailyName)
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(notificationId, notification)
    }

    companion object {
        const val NOTIFICATION_ID = 1001
        const val EXTRA_NOTIFICATION_ID = "extra_notification_id"
        const val EXTRA_TITLE = "extra_reminder_title"
        const val EXTRA_MESSAGE = "extra_reminder_message"
        const val EXTRA_IS_DAILY_NAME = "extra_is_daily_name"
        const val EXTRA_OPEN_DAILY_NAME = "extra_open_daily_name"
    }
}
