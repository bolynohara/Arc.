package com.example.core.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == ACTION_STOP_ADZAN) {
            AdzanAudioManager.stop()
            return
        }

        val title = intent.getStringExtra(EXTRA_TITLE) ?: "Pengingat Arc."
        val message = intent.getStringExtra(EXTRA_MESSAGE) ?: "Waktunya menjalankan aktivitas Anda."
        val channelId = intent.getStringExtra(EXTRA_CHANNEL) ?: NotificationHelper.CHANNEL_REMINDER
        val notifId = intent.getIntExtra(EXTRA_ID, (System.currentTimeMillis() and 0x7FFF).toInt())
        val playAdzan = intent.getBooleanExtra(EXTRA_PLAY_ADZAN, false)
        val adzanKey = intent.getStringExtra(EXTRA_ADZAN_KEY)
        val soundOption = AdzanSoundOption.fromKey(adzanKey)

        val shouldPlaySound = playAdzan && soundOption != AdzanSoundOption.SILENT
        NotificationHelper.showNotification(
            context = context,
            notificationId = notifId,
            title = title,
            message = message,
            channelId = if (shouldPlaySound) NotificationHelper.CHANNEL_PRAYER_ADZAN else channelId,
            withStopAdzanAction = shouldPlaySound
        )

        if (shouldPlaySound) {
            AdzanAudioManager.play(
                context = context.applicationContext,
                option = soundOption,
                isAlarm = true
            )
        }
    }

    companion object {
        const val ACTION_STOP_ADZAN = "com.example.action.STOP_ADZAN"
        const val EXTRA_TITLE = "extra_title"
        const val EXTRA_MESSAGE = "extra_message"
        const val EXTRA_CHANNEL = "extra_channel"
        const val EXTRA_ID = "extra_id"
        const val EXTRA_PLAY_ADZAN = "extra_play_adzan"
        const val EXTRA_ADZAN_KEY = "extra_adzan_key"
    }
}
