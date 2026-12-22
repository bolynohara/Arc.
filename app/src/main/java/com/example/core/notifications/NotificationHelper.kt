package com.example.core.notifications

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R

object NotificationHelper {
    const val CHANNEL_PRAYER = "harmoni_prayer_channel"
    const val CHANNEL_PRAYER_ADZAN = "harmoni_prayer_adzan_channel"
    const val CHANNEL_REMINDER = "harmoni_reminder_channel"
    const val CHANNEL_SPORTS = "harmoni_sports_channel"

    fun createChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val prayerChannel = NotificationChannel(
                CHANNEL_PRAYER,
                context.getString(R.string.notif_channel_prayer_name),
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = context.getString(R.string.notif_channel_prayer_desc)
            }
            // Dedicated silent-notification channel so custom Adzan audio plays cleanly without overlapping default chime
            val prayerAdzanChannel = NotificationChannel(
                CHANNEL_PRAYER_ADZAN,
                "Alarm Adzan Solat",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Alarm otomatis waktu solat dengan suara adzan pilihan"
                setSound(null, null)
                enableVibration(true)
            }
            val reminderChannel = NotificationChannel(
                CHANNEL_REMINDER,
                context.getString(R.string.notif_channel_reminder_name),
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = context.getString(R.string.notif_channel_reminder_desc)
            }
            val sportsChannel = NotificationChannel(
                CHANNEL_SPORTS,
                "Notifikasi Sepak Bola",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Pengingat kick-off dan notifikasi gol langsung pertandingan yang diikuti"
                enableVibration(true)
            }
            manager.createNotificationChannel(prayerChannel)
            manager.createNotificationChannel(prayerAdzanChannel)
            manager.createNotificationChannel(reminderChannel)
            manager.createNotificationChannel(sportsChannel)
        }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun showNotification(
        context: Context,
        notificationId: Int,
        title: String,
        message: String,
        channelId: String = CHANNEL_REMINDER,
        withStopAdzanAction: Boolean = false
    ) {
        if (!hasNotificationPermission(context)) return
        createChannels(context)
        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentIntent = PendingIntent.getActivity(
            context,
            notificationId,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val isPrayer = channelId == CHANNEL_PRAYER || channelId == CHANNEL_PRAYER_ADZAN
        val isHigh = isPrayer || channelId == CHANNEL_SPORTS
        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(if (isHigh) NotificationCompat.PRIORITY_HIGH else NotificationCompat.PRIORITY_DEFAULT)
            .setCategory(if (withStopAdzanAction) NotificationCompat.CATEGORY_ALARM else NotificationCompat.CATEGORY_REMINDER)
            .setAutoCancel(true)
            .setContentIntent(contentIntent)

        if (withStopAdzanAction) {
            val stopIntent = Intent(context, ReminderReceiver::class.java).apply {
                action = ReminderReceiver.ACTION_STOP_ADZAN
                putExtra(ReminderReceiver.EXTRA_ID, notificationId)
            }
            val stopPendingIntent = PendingIntent.getBroadcast(
                context,
                notificationId + 5000,
                stopIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            builder.addAction(
                R.drawable.ic_notification,
                "Matikan Adzan",
                stopPendingIntent
            )
            builder.setDeleteIntent(stopPendingIntent)
        }

        runCatching {
            NotificationManagerCompat.from(context).notify(notificationId, builder.build())
        }
    }

    fun scheduleReminder(
        context: Context,
        requestCode: Int,
        triggerAtMillis: Long,
        title: String,
        message: String,
        channelId: String = CHANNEL_REMINDER,
        playAdzan: Boolean = false,
        adzanSoundKey: String = AdzanSoundOption.MAKKAH.key,
        exactAlarm: Boolean = false
    ) {
        if (triggerAtMillis <= System.currentTimeMillis()) return
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra(ReminderReceiver.EXTRA_TITLE, title)
            putExtra(ReminderReceiver.EXTRA_MESSAGE, message)
            putExtra(ReminderReceiver.EXTRA_CHANNEL, if (playAdzan) CHANNEL_PRAYER_ADZAN else channelId)
            putExtra(ReminderReceiver.EXTRA_ID, requestCode)
            putExtra(ReminderReceiver.EXTRA_PLAY_ADZAN, playAdzan)
            putExtra(ReminderReceiver.EXTRA_ADZAN_KEY, adzanSoundKey)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        runCatching {
            val canExact = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                alarmManager.canScheduleExactAlarms()
            } else {
                true
            }
            if (exactAlarm && canExact) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAtMillis,
                    pendingIntent
                )
            } else {
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAtMillis,
                    pendingIntent
                )
            }
        }
    }

    fun cancelReminder(context: Context, requestCode: Int) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, ReminderReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pendingIntent != null) {
            alarmManager.cancel(pendingIntent)
            pendingIntent.cancel()
        }
    }
}
