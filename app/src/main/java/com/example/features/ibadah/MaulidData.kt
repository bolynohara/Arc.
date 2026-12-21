package com.example.features.ibadah

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.util.concurrent.ConcurrentHashMap

enum class MaulidKitab(
    val title: String,
    val author: String,
    val subtitle: String,
    val assetFile: String,
    val expectedCount: Int
) {
    SIMTUDDUROR(
        title = "Simtudduror",
        author = "Habib Ali bin Muhammad Al-Habsyi",
        subtitle = "Teks lengkap 17 fasal • Arab, Latin & arti ringkas",
        assetFile = "simtudduror.json",
        expectedCount = 17
    ),
    BARZANJI(
        title = "Al-Barzanji",
        author = "Syaikh Ja'far bin Hasan Al-Barzanji",
        subtitle = "Teks lengkap 20 bagian • rawi 1–18, qiyam & doa",
        assetFile = "barzanji.json",
        expectedCount = 20
    ),
    DIBAI(
        title = "Ad-Diba'i",
        author = "Imam Abdurrahman Ad-Diba'i",
        subtitle = "Teks lengkap 29 fasal • Arab, Latin & arti ringkas",
        assetFile = "dibai.json",
        expectedCount = 29
    ),
    DHIYAUL_LAMI(
        title = "Dhiyaul Lami'",
        author = "Habib Umar bin Muhammad bin Hafidz",
        subtitle = "Teks lengkap 11 bagian • 12 bait pembuka hingga doa",
        assetFile = "dhiyaul_lami.json",
        expectedCount = 11
    ),
    BURDAH(
        title = "Qasidah Burdah",
        author = "Imam Syarafuddin Al-Bushiri",
        subtitle = "Teks lengkap 10 fasal • Arab & Latin penuh",
        assetFile = "burdah.json",
        expectedCount = 10
    ),
    SYARAFUL_ANAM(
        title = "Syaraful Anam",
        author = "Imam Ibnu Jauzi",
        subtitle = "Teks lengkap 38 bagian • maulid klasik Nusantara",
        assetFile = "syaraful_anam.json",
        expectedCount = 38
    ),
    SHALAWAT(
        title = "Shalawat & Qasidah",
        author = "Tradisi Majelis Nusantara",
        subtitle = "25 pilihan • Badar, Ya Hanana, Qamarun & lainnya",
        assetFile = "shalawat.json",
        expectedCount = 25
    )
}

data class MaulidSectionItem(
    val id: String,
    val kitab: MaulidKitab,
    val fashalLabel: String,
    val title: String,
    val arabic: String,
    val latin: String,
    val translation: String
) {
    val isMahalulQiyam: Boolean
        get() = fashalLabel.contains("qiyam", ignoreCase = true) ||
            title.contains("qiyam", ignoreCase = true) ||
            title.contains("asyraqal", ignoreCase = true)
}

object MaulidRepository {
    private val cache = ConcurrentHashMap<MaulidKitab, List<MaulidSectionItem>>()

    suspend fun loadKitab(context: Context, kitab: MaulidKitab): List<MaulidSectionItem> {
        cache[kitab]?.let { return it }
        return withContext(Dispatchers.IO) {
            val loaded = runCatching {
                val jsonText = context.assets.open("maulid/${kitab.assetFile}")
                    .bufferedReader(Charsets.UTF_8)
                    .use { it.readText() }
                val arr = JSONArray(jsonText)
                buildList(arr.length()) {
                    for (i in 0 until arr.length()) {
                        val obj = arr.getJSONObject(i)
                        add(
                            MaulidSectionItem(
                                id = obj.optString("id", "${kitab.name.lowercase()}_$i"),
                                kitab = kitab,
                                fashalLabel = obj.optString("fashalLabel", "Bagian ${i + 1}"),
                                title = obj.optString("title", "Bagian ${i + 1}"),
                                arabic = obj.optString("arabic", ""),
                                latin = obj.optString("latin", ""),
                                translation = obj.optString("translation", "")
                            )
                        )
                    }
                }
            }.getOrDefault(emptyList())
            if (loaded.isNotEmpty()) {
                cache[kitab] = loaded
            }
            loaded
        }
    }

    suspend fun loadAll(context: Context): List<MaulidSectionItem> = withContext(Dispatchers.IO) {
        MaulidKitab.entries.flatMap { loadKitab(context, it) }
    }
}
