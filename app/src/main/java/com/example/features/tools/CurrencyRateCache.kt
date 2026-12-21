package com.example.features.tools

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

data class CachedCurrencyRates(
    /** Map of currency code -> how many IDR equal 1 unit of that currency (e.g. USD -> 16000.0). */
    val idrPerUnit: Map<String, Double>,
    val updatedAtLabel: String
)

object CurrencyRateCache {
    private const val CACHE_FILE = "fx_rates_idr_cache.json"
    private const val API_URL = "https://open.er-api.com/v6/latest/IDR"

    private fun cacheFile(context: Context): File = File(context.filesDir, CACHE_FILE)

    suspend fun loadCached(context: Context): CachedCurrencyRates? = withContext(Dispatchers.IO) {
        val file = cacheFile(context)
        if (!file.exists() || file.length() < 10L) return@withContext null
        runCatching {
            val root = JSONObject(file.readText(Charsets.UTF_8))
            val updatedLabel = root.optString("updated", "")
            val ratesObj = root.getJSONObject("idrPerUnit")
            val map = mutableMapOf<String, Double>()
            ratesObj.keys().forEach { code ->
                val v = ratesObj.optDouble(code, 0.0)
                if (v > 0.0) map[code] = v
            }
            if (map.isEmpty()) null else CachedCurrencyRates(map, updatedLabel)
        }.getOrNull()
    }

    suspend fun fetchAndCache(context: Context): Result<CachedCurrencyRates> = withContext(Dispatchers.IO) {
        runCatching {
            val conn = (URL(API_URL).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 8_000
                readTimeout = 12_000
                setRequestProperty("Accept", "application/json")
                setRequestProperty("User-Agent", "Arc-Android/1.0")
            }
            try {
                val code = conn.responseCode
                if (code !in 200..299) {
                    throw IllegalStateException("Server kurs mengembalikan kode $code")
                }
                val body = conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
                val root = JSONObject(body)
                if (root.optString("result") != "success") {
                    throw IllegalStateException("Data kurs tidak tersedia")
                }
                val ratesJson = root.getJSONObject("rates")
                val idrPerUnit = mutableMapOf<String, Double>("IDR" to 1.0)
                val savedRates = JSONObject().put("IDR", 1.0)

                ratesJson.keys().forEach { curCode ->
                    val perIdr = ratesJson.optDouble(curCode, 0.0)
                    if (perIdr > 0.0) {
                        val valueInIdr = if (curCode == "IDR") 1.0 else 1.0 / perIdr
                        idrPerUnit[curCode] = valueInIdr
                        savedRates.put(curCode, valueInIdr)
                    }
                }

                val rawUtc = root.optString("time_last_update_utc", "")
                val shortDate = rawUtc.split(" ").take(4).joinToString(" ").ifBlank { "Hari ini" }
                val payload = JSONObject().apply {
                    put("updated", shortDate)
                    put("idrPerUnit", savedRates)
                }
                cacheFile(context).writeText(payload.toString(), Charsets.UTF_8)
                CachedCurrencyRates(idrPerUnit, shortDate)
            } finally {
                conn.disconnect()
            }
        }
    }
}
