package com.example.core.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val title = intent.getStringExtra(EXTRA_TITLE) ?: "Pengingat Arc."
        val message = intent.getStringExtra(EXTRA_MESSAGE) ?: "Waktunya menjalankan aktivitas Anda."
        val channelId = intent.getStringExtra(EXTRA_CHANNEL) ?: NotificationHelper.CHANNEL_REMINDER
        val notifId = intent.getIntExtra(EXTRA_ID, (System.currentTimeMillis() and 0x7FFF).toInt())
        NotificationHelper.showNotification(context, notifId, title, message, channelId)
    }

    companion object {
        const val EXTRA_TITLE = "extra_title"
        const val EXTRA_MESSAGE = "extra_message"
        const val EXTRA_CHANNEL = "extra_channel"
        const val EXTRA_ID = "extra_id"
    }
}
