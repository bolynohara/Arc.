package com.example.core.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.core.data.SettingsStore
import com.example.core.utils.PrayerTimeCalculator
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import java.util.Calendar

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED &&
            intent.action != "android.intent.action.QUICKBOOT_POWERON"
        ) return

        val pendingResult = goAsync()
        Thread {
            try {
                val settings = runBlocking { SettingsStore(context.applicationContext).settingsFlow.first() }
                if (!settings.notifGlobalEnabled) return@Thread

                val city = PrayerTimeCalculator.resolveActiveLocation(
                    cityId = settings.selectedCityId,
                    useCustomLocation = settings.useCustomLocation,
                    village = settings.customVillage,
                    district = settings.customDistrict,
                    regency = settings.customRegency,
                    province = settings.customProvince,
                    latitude = settings.customLatitude,
                    longitude = settings.customLongitude,
                    utcOffsetHours = settings.customUtcOffset
                )
                val schedule = PrayerTimeCalculator.calculate(city)
                val now = System.currentTimeMillis()

                schedule.entries.forEachIndexed { idx, entry ->
                    val reqCode = 1000 + idx
                    if (settings.prayerNotifs.contains(entry.name)) {
                        val cal = Calendar.getInstance().apply {
                            set(Calendar.HOUR_OF_DAY, entry.hour)
                            set(Calendar.MINUTE, entry.minute)
                            set(Calendar.SECOND, 0)
                            set(Calendar.MILLISECOND, 0)
                        }
                        if (cal.timeInMillis <= now) cal.add(Calendar.DAY_OF_YEAR, 1)
                        val isTerbit = entry.name.equals("Terbit", ignoreCase = true)
                        NotificationHelper.scheduleReminder(
                            context = context.applicationContext,
                            requestCode = reqCode,
                            triggerAtMillis = cal.timeInMillis,
                            title = if (isTerbit) "Waktu Terbit (Syuruq)" else "Waktu Solat ${entry.name}",
                            message = if (isTerbit) {
                                "Matahari telah terbit (${entry.formatted}) untuk ${city.fullRegionLabel}."
                            } else {
                                "Telah masuk waktu ${entry.name} (${entry.formatted}) untuk ${city.fullRegionLabel}."
                            },
                            channelId = NotificationHelper.CHANNEL_PRAYER,
                            playAdzan = !isTerbit && settings.prayerAlarmEnabled,
                            adzanSoundKey = settings.adzanSoundKey,
                            exactAlarm = settings.prayerAlarmEnabled
                        )
                    }
                }
            } finally {
                pendingResult.finish()
            }
        }.start()
    }
}
