package com.example.core.notifications

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.Ringtone
import android.media.RingtoneManager
import android.net.Uri
import android.os.Handler
import android.os.Looper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

enum class AdzanSoundOption(
    val key: String,
    val label: String,
    val subtitle: String,
    val remoteUrl: String? = null
) {
    MAKKAH(
        key = "makkah",
        label = "Adzan Makkah",
        subtitle = "Masjidil Haram • Bisa diunduh offline",
        remoteUrl = "https://islamdownload.net/wp-content/uploads-by-id/123801/mecca_56_22.mp3"
    ),
    MADINAH(
        key = "madinah",
        label = "Adzan Madinah",
        subtitle = "Masjid Nabawi • Bisa diunduh offline",
        remoteUrl = "https://islamdownload.net/wp-content/uploads-by-id/123801/adan_madinah_32_16.mp3"
    ),
    MAKKAH_2(
        key = "makkah_2",
        label = "Adzan Haramain 2",
        subtitle = "Variasi Makkah • Bisa diunduh offline",
        remoteUrl = "https://islamdownload.net/wp-content/uploads-by-id/123801/Mecca-Adzan-2.mp3"
    ),
    CUSTOM(
        key = "custom",
        label = "File Audio Sendiri",
        subtitle = "Pilih MP3/audio adzan dari penyimpanan HP (offline)"
    ),
    ALARM_SYSTEM(
        key = "alarm_system",
        label = "Nada Alarm Sistem",
        subtitle = "Offline • Nada alarm bawaan perangkat"
    ),
    NOTIF_SYSTEM(
        key = "notif_system",
        label = "Nada Notifikasi Sistem",
        subtitle = "Offline • Nada notifikasi singkat bawaan"
    ),
    SILENT(
        key = "silent",
        label = "Senyap (Teks Saja)",
        subtitle = "Tampilkan notifikasi tanpa suara"
    );

    companion object {
        fun fromKey(key: String?): AdzanSoundOption {
            return entries.firstOrNull { it.key == key } ?: MAKKAH
        }
    }
}

object AdzanAudioManager {
    private const val CACHE_DIR = "adzan_cache"
    private const val CUSTOM_FILE_NAME = "custom_adzan.mp3"

    private var mediaPlayer: MediaPlayer? = null
    private var ringtone: Ringtone? = null
    private var requestToken = 0
    private val mainHandler = Handler(Looper.getMainLooper())
    private var autoStopRunnable: Runnable? = null

    private val _playingKey = MutableStateFlow<String?>(null)
    val playingKey: StateFlow<String?> = _playingKey.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private fun cacheDir(context: Context): File {
        return File(context.applicationContext.filesDir, CACHE_DIR).apply {
            if (!exists()) mkdirs()
        }
    }

    fun cacheFileFor(context: Context, option: AdzanSoundOption): File? {
        return when (option) {
            AdzanSoundOption.CUSTOM -> File(cacheDir(context), CUSTOM_FILE_NAME)
            AdzanSoundOption.MAKKAH, AdzanSoundOption.MADINAH, AdzanSoundOption.MAKKAH_2 -> {
                File(cacheDir(context), "${option.key}.mp3")
            }
            else -> null
        }
    }

    fun isCached(context: Context, option: AdzanSoundOption): Boolean {
        return when (option) {
            AdzanSoundOption.ALARM_SYSTEM,
            AdzanSoundOption.NOTIF_SYSTEM,
            AdzanSoundOption.SILENT -> true
            else -> {
                val file = cacheFileFor(context, option)
                file != null && file.exists() && file.length() > 1_024L
            }
        }
    }

    suspend fun saveCustomAudio(context: Context, sourceUri: Uri): Result<String> =
        withContext(Dispatchers.IO) {
            runCatching {
                val target = File(cacheDir(context), CUSTOM_FILE_NAME)
                val temp = File(cacheDir(context), "$CUSTOM_FILE_NAME.tmp")
                context.contentResolver.openInputStream(sourceUri)?.use { input ->
                    temp.outputStream().use { output ->
                        input.copyTo(output)
                    }
                } ?: throw IllegalStateException("Tidak dapat membuka file audio.")
                if (temp.length() < 1_024L) {
                    temp.delete()
                    throw IllegalStateException("File audio terlalu kecil atau tidak valid.")
                }
                if (target.exists()) target.delete()
                temp.renameTo(target)
                "File audio adzan tersimpan untuk alarm offline"
            }
        }

    suspend fun downloadOption(context: Context, option: AdzanSoundOption): Result<File> =
        withContext(Dispatchers.IO) {
            val urlStr = option.remoteUrl
                ?: return@withContext Result.failure(IllegalArgumentException("Pilihan ini tidak memerlukan unduhan."))
            val target = cacheFileFor(context, option)
                ?: return@withContext Result.failure(IllegalStateException("Folder cache tidak tersedia."))
            if (target.exists() && target.length() > 10_000L) {
                return@withContext Result.success(target)
            }
            runCatching {
                val temp = File(cacheDir(context), "${option.key}.tmp")
                val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 10_000
                    readTimeout = 25_000
                    instanceFollowRedirects = true
                    setRequestProperty("User-Agent", "Arc-Android/1.0")
                }
                try {
                    if (conn.responseCode !in 200..299) {
                        throw IllegalStateException("Gagal mengunduh adzan (HTTP ${conn.responseCode})")
                    }
                    conn.inputStream.use { input ->
                        temp.outputStream().use { output ->
                            input.copyTo(output)
                        }
                    }
                    if (temp.length() < 10_000L) {
                        temp.delete()
                        throw IllegalStateException("File audio adzan tidak lengkap.")
                    }
                    if (target.exists()) target.delete()
                    temp.renameTo(target)
                    target
                } finally {
                    conn.disconnect()
                }
            }
        }

    fun stop() {
        requestToken++
        autoStopRunnable?.let { mainHandler.removeCallbacks(it) }
        autoStopRunnable = null
        val oldMp = mediaPlayer
        mediaPlayer = null
        if (oldMp != null) {
            runCatching { oldMp.setOnPreparedListener(null) }
            runCatching { oldMp.setOnCompletionListener(null) }
            runCatching { oldMp.setOnErrorListener(null) }
            runCatching { if (oldMp.isPlaying) oldMp.stop() }
            runCatching { oldMp.release() }
        }
        val oldRingtone = ringtone
        ringtone = null
        runCatching { oldRingtone?.stop() }
        _isLoading.value = false
        _playingKey.value = null
    }

    /**
     * Play the selected adzan option for a live prayer alarm or settings preview.
     * Falls back seamlessly to the system alarm tone if offline and not yet cached.
     */
    fun play(
        context: Context,
        option: AdzanSoundOption,
        isAlarm: Boolean = false,
        maxDurationMs: Long = if (isAlarm) 240_000L else 60_000L,
        onError: ((String) -> Unit)? = null
    ) {
        val appCtx = context.applicationContext
        stop()

        if (option == AdzanSoundOption.SILENT) return

        val attrs = AudioAttributes.Builder()
            .setUsage(if (isAlarm) AudioAttributes.USAGE_ALARM else AudioAttributes.USAGE_MEDIA)
            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
            .build()

        when (option) {
            AdzanSoundOption.ALARM_SYSTEM -> playSystemTone(appCtx, RingtoneManager.TYPE_ALARM, option.key, maxDurationMs)
            AdzanSoundOption.NOTIF_SYSTEM -> playSystemTone(appCtx, RingtoneManager.TYPE_NOTIFICATION, option.key, maxDurationMs)
            AdzanSoundOption.CUSTOM -> {
                val file = cacheFileFor(appCtx, option)
                if (file != null && file.exists() && file.length() > 1_024L) {
                    playDataSource(file.absolutePath, option.key, attrs, maxDurationMs) {
                        if (isAlarm) playSystemTone(appCtx, RingtoneManager.TYPE_ALARM, option.key, maxDurationMs)
                        else onError?.invoke("Gagal memutar file audio custom.")
                    }
                } else {
                    if (isAlarm) playSystemTone(appCtx, RingtoneManager.TYPE_ALARM, option.key, maxDurationMs)
                    else onError?.invoke("Belum ada file audio custom dipilih.")
                }
            }
            AdzanSoundOption.MAKKAH, AdzanSoundOption.MADINAH, AdzanSoundOption.MAKKAH_2 -> {
                val cached = cacheFileFor(appCtx, option)
                val source = if (cached != null && cached.exists() && cached.length() > 10_000L) {
                    cached.absolutePath
                } else {
                    option.remoteUrl
                }
                if (source != null) {
                    playDataSource(source, option.key, attrs, maxDurationMs) {
                        if (isAlarm) {
                            playSystemTone(appCtx, RingtoneManager.TYPE_ALARM, option.key, maxDurationMs)
                        } else {
                            onError?.invoke("Koneksi gagal. Unduh adzan saat online atau pilih nada offline.")
                        }
                    }
                } else if (isAlarm) {
                    playSystemTone(appCtx, RingtoneManager.TYPE_ALARM, option.key, maxDurationMs)
                }
            }
            AdzanSoundOption.SILENT -> Unit
        }
    }

    private fun playSystemTone(context: Context, type: Int, key: String, maxDurationMs: Long) {
        val uri = RingtoneManager.getDefaultUri(type)
            ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            ?: return
        runCatching {
            val r = RingtoneManager.getRingtone(context, uri)
            ringtone = r
            _playingKey.value = key
            r?.play()
            scheduleAutoStop(maxDurationMs)
        }.onFailure {
            stop()
        }
    }

    private fun playDataSource(
        dataSource: String,
        key: String,
        attrs: AudioAttributes,
        maxDurationMs: Long,
        onFailure: () -> Unit
    ) {
        val token = ++requestToken
        _isLoading.value = true
        _playingKey.value = key
        runCatching {
            val mp = MediaPlayer().apply {
                setAudioAttributes(attrs)
                setDataSource(dataSource)
                setOnPreparedListener { player ->
                    if (token != requestToken) {
                        runCatching { player.release() }
                        return@setOnPreparedListener
                    }
                    runCatching {
                        _isLoading.value = false
                        player.start()
                        scheduleAutoStop(maxDurationMs)
                    }.onFailure {
                        stop()
                        onFailure()
                    }
                }
                setOnCompletionListener {
                    if (token != requestToken) return@setOnCompletionListener
                    stop()
                }
                setOnErrorListener { player, _, _ ->
                    if (token != requestToken) {
                        runCatching { player.release() }
                        return@setOnErrorListener true
                    }
                    stop()
                    onFailure()
                    true
                }
                prepareAsync()
            }
            mediaPlayer = mp
        }.onFailure {
            stop()
            onFailure()
        }
    }

    private fun scheduleAutoStop(delayMs: Long) {
        autoStopRunnable?.let { mainHandler.removeCallbacks(it) }
        val r = Runnable { stop() }
        autoStopRunnable = r
        mainHandler.postDelayed(r, delayMs)
    }
}
