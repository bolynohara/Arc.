package com.example.features.ibadah

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import kotlin.coroutines.coroutineContext

object QuranOfflineRepository {
    private const val CACHE_DIR_NAME = "quran_cache"
    private const val API_BASE_URL = "https://equran.id/api/v2/surat/"

    private fun cacheDir(context: Context): File {
        return File(context.filesDir, CACHE_DIR_NAME).apply {
            if (!exists()) mkdirs()
        }
    }

    private fun surahFile(context: Context, surahNumber: Int): File {
        return File(cacheDir(context), "surah_$surahNumber.json")
    }

    private val SURAH_FILE_REGEX = Regex("^surah_(\\d+)\\.json$")

    suspend fun getCachedSurahNumbers(context: Context): Set<Int> = withContext(Dispatchers.IO) {
        val dir = cacheDir(context)
        val files = dir.listFiles() ?: return@withContext emptySet()
        files.mapNotNull { file ->
            val match = SURAH_FILE_REGEX.matchEntire(file.name)
            val num = match?.groupValues?.getOrNull(1)?.toIntOrNull()
            if (num != null && num in 1..114 && file.length() > 10L) num else null
        }.toSet()
    }

    fun hasBundledFullSurah(surah: SurahInfo): Boolean {
        return surah.ayat.isNotEmpty() && surah.ayat.size >= surah.ayahCount
    }

    suspend fun loadCachedAyat(context: Context, surahNumber: Int): List<Ayah>? =
        withContext(Dispatchers.IO) {
            if (surahNumber !in 1..114) return@withContext null
            val file = surahFile(context, surahNumber)
            if (!file.exists() || file.length() < 10L) return@withContext null
            runCatching {
                val arr = JSONArray(file.readText(Charsets.UTF_8))
                buildList(arr.length()) {
                    for (i in 0 until arr.length()) {
                        val obj = arr.getJSONObject(i)
                        add(
                            Ayah(
                                number = obj.getInt("n"),
                                arabic = obj.getString("a"),
                                latin = obj.optString("l", ""),
                                translation = obj.optString("t", "")
                            )
                        )
                    }
                }.takeIf { it.isNotEmpty() }
            }.getOrNull()
        }

    suspend fun fetchAndCacheSurah(context: Context, surahNumber: Int): Result<List<Ayah>> =
        withContext(Dispatchers.IO) {
            if (surahNumber !in 1..114) {
                return@withContext Result.failure(IllegalArgumentException("Nomor surah tidak valid"))
            }
            runCatching {
                val url = URL("$API_BASE_URL$surahNumber")
                val conn = (url.openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 8_000
                    readTimeout = 15_000
                    setRequestProperty("Accept", "application/json")
                    setRequestProperty("User-Agent", "Arc-Android/1.0")
                }
                try {
                    val code = conn.responseCode
                    if (code !in 200..299) {
                        throw IllegalStateException("Server mengembalikan kode $code")
                    }
                    val body = conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
                    val root = JSONObject(body)
                    val data = root.optJSONObject("data")
                        ?: throw IllegalStateException("Format data Al-Qur'an tidak valid")
                    val ayatJson = data.optJSONArray("ayat")
                        ?: throw IllegalStateException("Daftar ayat tidak ditemukan")
                    if (ayatJson.length() == 0) {
                        throw IllegalStateException("Ayat kosong")
                    }

                    val parsed = mutableListOf<Ayah>()
                    val compactJson = JSONArray()
                    for (i in 0 until ayatJson.length()) {
                        val item = ayatJson.getJSONObject(i)
                        val num = item.getInt("nomorAyat")
                        val arab = item.getString("teksArab").trim()
                        val latin = item.optString("teksLatin", "").trim()
                        val indo = item.optString("teksIndonesia", "").trim()
                        parsed.add(Ayah(num, arab, latin, indo))
                        compactJson.put(
                            JSONObject().apply {
                                put("n", num)
                                put("a", arab)
                                put("l", latin)
                                put("t", indo)
                            }
                        )
                    }

                    val target = surahFile(context, surahNumber)
                    val tmp = File(target.parentFile, "${target.name}.tmp")
                    tmp.writeText(compactJson.toString(), Charsets.UTF_8)
                    if (!tmp.renameTo(target)) {
                        target.writeText(compactJson.toString(), Charsets.UTF_8)
                        tmp.delete()
                    }
                    parsed
                } finally {
                    conn.disconnect()
                }
            }
        }

    suspend fun downloadAllSurahs(
        context: Context,
        alreadyCached: Set<Int>,
        onProgress: (done: Int, total: Int, currentName: String) -> Unit
    ): Result<Int> = withContext(Dispatchers.IO) {
        val all = QuranData.surahs
        var downloadedCount = 0
        var lastError: Throwable? = null
        val total = all.size

        for ((index, surah) in all.withIndex()) {
            coroutineContext.ensureActive()
            if (alreadyCached.contains(surah.number)) {
                withContext(Dispatchers.Main) {
                    onProgress(index + 1, total, surah.name)
                }
                continue
            }
            withContext(Dispatchers.Main) {
                onProgress(index, total, surah.name)
            }
            val res = fetchAndCacheSurah(context, surah.number)
            res.onSuccess {
                downloadedCount++
            }.onFailure { err ->
                lastError = err
            }
            withContext(Dispatchers.Main) {
                onProgress(index + 1, total, surah.name)
            }
        }

        val cachedNow = getCachedSurahNumbers(context).size
        if (cachedNow < total && lastError != null && downloadedCount == 0) {
            Result.failure(lastError ?: IllegalStateException("Gagal mengunduh surah"))
        } else {
            Result.success(downloadedCount)
        }
    }
}
