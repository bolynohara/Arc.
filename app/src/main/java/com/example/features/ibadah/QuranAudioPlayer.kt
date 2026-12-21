package com.example.features.ibadah

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale

enum class QuranReciter(
    val key: String,
    val displayName: String,
    val style: String,
    val everyAyahFolder: String
) {
    ALAFASY(
        key = "alafasy",
        displayName = "Mishary Rashid Alafasy",
        style = "Merdu & populer • 128 kbps",
        everyAyahFolder = "Alafasy_128kbps"
    ),
    SUDAIS(
        key = "sudais",
        displayName = "Abdurrahman As-Sudais",
        style = "Imam Masjidil Haram • 192 kbps",
        everyAyahFolder = "Abdurrahmaan_As-Sudais_192kbps"
    ),
    SHURAIM(
        key = "shuraim",
        displayName = "Saud Ash-Shuraim",
        style = "Tegas & tartil • 128 kbps",
        everyAyahFolder = "Saood_ash-Shuraym_128kbps"
    ),
    HUSARY(
        key = "husary",
        displayName = "Mahmoud Khalil Al-Husary",
        style = "Jelas untuk belajar tajwid • 128 kbps",
        everyAyahFolder = "Husary_128kbps"
    ),
    GHAMDI(
        key = "ghamdi",
        displayName = "Saad Al-Ghamdi",
        style = "Tenang & hemat kuota • 40 kbps",
        everyAyahFolder = "Ghamadi_40kbps"
    ),
    ABDUL_BASIT(
        key = "abdul_basit",
        displayName = "Abdul Basit (Murattal)",
        style = "Klasik & syahdu • 192 kbps",
        everyAyahFolder = "Abdul_Basit_Murattal_192kbps"
    );

    fun ayahUrl(surahNumber: Int, ayahNumber: Int): String {
        val code = String.format(Locale.US, "%03d%03d", surahNumber, ayahNumber)
        return "https://everyayah.com/data/$everyAyahFolder/$code.mp3"
    }

    companion object {
        fun fromKey(key: String?): QuranReciter {
            return entries.firstOrNull { it.key == key } ?: ALAFASY
        }
    }
}

data class QuranPlaybackState(
    val isPlaying: Boolean = false,
    val isLoading: Boolean = false,
    val surahNumber: Int? = null,
    val ayahNumber: Int? = null,
    val totalAyat: Int = 0,
    val autoAdvance: Boolean = false,
    val reciterKey: String = QuranReciter.ALAFASY.key,
    val errorMessage: String? = null
)

object QuranAudioPlayer {
    private const val AUDIO_CACHE_DIR = "quran_audio"
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private var mediaPlayer: MediaPlayer? = null
    private var requestToken = 0

    private val _state = MutableStateFlow(QuranPlaybackState())
    val state: StateFlow<QuranPlaybackState> = _state.asStateFlow()

    private fun cacheFile(context: Context, reciter: QuranReciter, surahNumber: Int, ayahNumber: Int): File {
        val dir = File(File(context.applicationContext.filesDir, AUDIO_CACHE_DIR), reciter.key)
        if (!dir.exists()) dir.mkdirs()
        val code = String.format(Locale.US, "%03d%03d", surahNumber, ayahNumber)
        return File(dir, "$code.mp3")
    }

    fun isAyahCached(context: Context, reciter: QuranReciter, surahNumber: Int, ayahNumber: Int): Boolean {
        val f = cacheFile(context, reciter, surahNumber, ayahNumber)
        return f.exists() && f.length() > 2_048L
    }

    fun stop() {
        requestToken++
        val old = mediaPlayer
        mediaPlayer = null
        if (old != null) {
            runCatching { old.setOnPreparedListener(null) }
            runCatching { old.setOnCompletionListener(null) }
            runCatching { old.setOnErrorListener(null) }
            runCatching { if (old.isPlaying) old.stop() }
            runCatching { old.release() }
        }
        _state.value = QuranPlaybackState(reciterKey = _state.value.reciterKey)
    }

    fun toggleAyah(
        context: Context,
        surahNumber: Int,
        ayahNumber: Int,
        totalAyat: Int,
        reciter: QuranReciter,
        autoAdvance: Boolean
    ) {
        val cur = _state.value
        val sameAyah = cur.surahNumber == surahNumber && cur.ayahNumber == ayahNumber && cur.reciterKey == reciter.key
        if (sameAyah && (cur.isPlaying || cur.isLoading)) {
            stop()
            return
        }
        playAyah(context, surahNumber, ayahNumber, totalAyat, reciter, autoAdvance)
    }

    fun playPreview(context: Context, reciter: QuranReciter) {
        val cur = _state.value
        if (cur.reciterKey == reciter.key && cur.surahNumber == 1 && cur.ayahNumber == 1 && (cur.isPlaying || cur.isLoading)) {
            stop()
            return
        }
        playAyah(context, surahNumber = 1, ayahNumber = 1, totalAyat = 7, reciter = reciter, autoAdvance = false)
    }

    fun playAyah(
        context: Context,
        surahNumber: Int,
        ayahNumber: Int,
        totalAyat: Int,
        reciter: QuranReciter,
        autoAdvance: Boolean
    ) {
        val appCtx = context.applicationContext
        stop()
        val token = ++requestToken

        _state.value = QuranPlaybackState(
            isPlaying = false,
            isLoading = true,
            surahNumber = surahNumber,
            ayahNumber = ayahNumber,
            totalAyat = totalAyat,
            autoAdvance = autoAdvance,
            reciterKey = reciter.key,
            errorMessage = null
        )

        val local = cacheFile(appCtx, reciter, surahNumber, ayahNumber)
        if (local.exists() && local.length() > 2_048L) {
            startMediaPlayer(appCtx, local.absolutePath, token, surahNumber, ayahNumber, totalAyat, reciter, autoAdvance)
            return
        }

        // Stream immediately while also caching in background for offline replay
        val url = reciter.ayahUrl(surahNumber, ayahNumber)
        startMediaPlayer(appCtx, url, token, surahNumber, ayahNumber, totalAyat, reciter, autoAdvance)
        scope.launch {
            cacheAyahInBackground(appCtx, url, local)
        }
    }

    private suspend fun cacheAyahInBackground(context: Context, urlStr: String, target: File) {
        withContext(Dispatchers.IO) {
            if (target.exists() && target.length() > 2_048L) return@withContext
            runCatching {
                val temp = File(target.parentFile, "${target.name}.tmp")
                val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 8_000
                    readTimeout = 20_000
                    setRequestProperty("User-Agent", "Arc-Android/1.0")
                }
                try {
                    if (conn.responseCode in 200..299) {
                        conn.inputStream.use { input ->
                            temp.outputStream().use { output -> input.copyTo(output) }
                        }
                        if (temp.length() > 2_048L) {
                            if (target.exists()) target.delete()
                            temp.renameTo(target)
                        } else {
                            temp.delete()
                        }
                    }
                } finally {
                    conn.disconnect()
                }
            }
        }
    }

    private fun startMediaPlayer(
        context: Context,
        source: String,
        token: Int,
        surahNumber: Int,
        ayahNumber: Int,
        totalAyat: Int,
        reciter: QuranReciter,
        autoAdvance: Boolean
    ) {
        runCatching {
            val mp = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                )
                setDataSource(source)
                setOnPreparedListener { player ->
                    if (token != requestToken) {
                        runCatching { player.release() }
                        return@setOnPreparedListener
                    }
                    runCatching {
                        player.start()
                        _state.value = _state.value.copy(isPlaying = true, isLoading = false, errorMessage = null)
                    }.onFailure {
                        stop()
                        _state.value = _state.value.copy(
                            isPlaying = false,
                            isLoading = false,
                            errorMessage = "Gagal memutar audio ayat."
                        )
                    }
                }
                setOnCompletionListener {
                    if (token != requestToken) return@setOnCompletionListener
                    if (autoAdvance && ayahNumber < totalAyat) {
                        playAyah(context, surahNumber, ayahNumber + 1, totalAyat, reciter, autoAdvance = true)
                    } else {
                        stop()
                    }
                }
                setOnErrorListener { mp, _, _ ->
                    if (token != requestToken) {
                        runCatching { mp.release() }
                        return@setOnErrorListener true
                    }
                    mediaPlayer = null
                    runCatching { mp.release() }
                    _state.value = _state.value.copy(
                        isPlaying = false,
                        isLoading = false,
                        errorMessage = "Gagal memutar audio. Periksa koneksi internet Anda."
                    )
                    true
                }
                prepareAsync()
            }
            mediaPlayer = mp
        }.onFailure {
            _state.value = _state.value.copy(
                isPlaying = false,
                isLoading = false,
                errorMessage = "Gagal memulai pemutar audio Al-Qur'an."
            )
        }
    }
}
