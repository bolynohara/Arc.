package com.example.core.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.harmoniDataStore by preferencesDataStore(name = "harmoni_prefs")

data class WorldClockEntry(
    val label: String,
    val timeZoneId: String
)

val DEFAULT_WORLD_CLOCKS: List<WorldClockEntry> = listOf(
    WorldClockEntry("Jakarta (WIB)", "Asia/Jakarta"),
    WorldClockEntry("Makassar (WITA)", "Asia/Makassar"),
    WorldClockEntry("Jayapura (WIT)", "Asia/Jayapura"),
    WorldClockEntry("Makkah (AST)", "Asia/Riyadh"),
    WorldClockEntry("Tokyo (JST)", "Asia/Tokyo"),
    WorldClockEntry("London (GMT)", "Europe/London")
)

private fun encodeWorldClocks(list: List<WorldClockEntry>): String =
    list.joinToString("\n") { "${it.label.replace("|", " ").replace("\n", " ").trim()}|${it.timeZoneId.trim()}" }

private fun decodeWorldClocks(raw: String?): List<WorldClockEntry> {
    if (raw == null) return DEFAULT_WORLD_CLOCKS
    if (raw.isBlank()) return emptyList()
    return raw.lines().mapNotNull { line ->
        val sep = line.indexOf('|')
        if (sep <= 0 || sep >= line.lastIndex) return@mapNotNull null
        val label = line.substring(0, sep).trim()
        val tzId = line.substring(sep + 1).trim()
        if (label.isNotEmpty() && tzId.isNotEmpty()) WorldClockEntry(label, tzId) else null
    }
}

private fun encodePrayerOffsets(map: Map<String, Int>): String =
    map.entries
        .filter { it.value > 0 }
        .joinToString(",") { "${it.key}:${it.value}" }

private fun decodePrayerOffsets(raw: String?): Map<String, Int> {
    if (raw.isNullOrBlank()) return emptyMap()
    return raw.split(",").mapNotNull { part ->
        val kv = part.split(":")
        if (kv.size != 2) return@mapNotNull null
        val key = kv[0].trim()
        val min = kv[1].trim().toIntOrNull()?.coerceIn(0, 120) ?: return@mapNotNull null
        if (key.isNotEmpty() && min > 0) key to min else null
    }.toMap()
}

data class UserSettings(
    val userName: String = "User",
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val dynamicColor: Boolean = true,
    val useCustomThemeColor: Boolean = false,
    val customThemeColor: Long = 0xFF0A7E78,
    val glassIntensity: Float = 0.72f,
    val smoothAnimations: Boolean = true,
    val liteMode: Boolean = false,
    val navShowLabels: Boolean = true,
    val refreshRateEnabled: Boolean = true,
    val targetRefreshRateHz: Int = 120,
    val homeHeroBgMode: String = "minimal", // minimal, haramain, custom
    val homeHeroCustomImagePath: String = "",
    val selectedCityId: String = "ciawi_tasikmalaya",
    val hasSelectedLocation: Boolean = false,
    val useCustomLocation: Boolean = false,
    val customVillage: String = "",
    val customDistrict: String = "",
    val customRegency: String = "",
    val customProvince: String = "",
    val customLatitude: Double = -7.1636,
    val customLongitude: Double = 108.1528,
    val customUtcOffset: Double = 7.0,
    val prayerNotifs: Set<String> = setOf("Subuh", "Terbit", "Dzuhur", "Ashar", "Maghrib", "Isya"),
    val prayerReminderOffsets: Map<String, Int> = emptyMap(),
    val prayerAlarmEnabled: Boolean = true,
    val adzanSoundKey: String = "makkah",
    val quranFontSizeSp: Float = 26f,
    val quranFontKey: String = "lpmq_isep_misbah",
    val quranReciterKey: String = "alafasy",
    val quranShowLatin: Boolean = true,
    val quranShowTranslation: Boolean = true,
    val quranReadingMode: Int = 0, // 0 = Per Ayat, 1 = Per Surah
    val quranShowTajwid: Boolean = true,
    val maulidFontSizeSp: Float = 26f,
    val maulidLineByLine: Boolean = true,
    val maulidShowLatin: Boolean = true,
    val maulidShowTranslation: Boolean = true,
    val doaFontSizeSp: Float = 26f,
    val doaShowLatin: Boolean = true,
    val doaShowTranslation: Boolean = true,
    val lastReadSurah: Int = 1,
    val lastReadAyah: Int = 1,
    val notifGlobalEnabled: Boolean = true,
    val storeName: String = "TOKO BERKAH MANDIRI",
    val storeAddress: String = "Jl. Raya Ciawi, Tasikmalaya, Jawa Barat",
    val storePhone: String = "0812-3456-7890",
    val cashierName: String = "Admin",
    val receiptFooter: String = "Terima kasih telah berbelanja di toko kami!",
    val receiptCounter: Int = 1,
    val worldClocks: List<WorldClockEntry> = DEFAULT_WORLD_CLOCKS
)

class SettingsStore(private val context: Context) {
    private object Keys {
        val USER_NAME = stringPreferencesKey("user_name")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val DYNAMIC_COLOR = booleanPreferencesKey("dynamic_color")
        val USE_CUSTOM_THEME_COLOR = booleanPreferencesKey("use_custom_theme_color")
        val CUSTOM_THEME_COLOR = longPreferencesKey("custom_theme_color")
        val GLASS_INTENSITY = floatPreferencesKey("glass_intensity")
        val SMOOTH_ANIM = booleanPreferencesKey("smooth_anim")
        val LITE_MODE = booleanPreferencesKey("lite_mode")
        val NAV_SHOW_LABELS = booleanPreferencesKey("nav_show_labels")
        val REFRESH_RATE_ENABLED = booleanPreferencesKey("refresh_rate_enabled")
        val TARGET_REFRESH_RATE_HZ = intPreferencesKey("target_refresh_rate_hz")
        val HOME_HERO_BG_MODE = stringPreferencesKey("home_hero_bg_mode")
        val HOME_HERO_CUSTOM_IMAGE_PATH = stringPreferencesKey("home_hero_custom_image_path")
        val CITY_ID = stringPreferencesKey("city_id")
        val HAS_SELECTED_LOC = booleanPreferencesKey("has_selected_loc")
        val USE_CUSTOM_LOC = booleanPreferencesKey("use_custom_loc")
        val CUSTOM_VILLAGE = stringPreferencesKey("custom_village")
        val CUSTOM_DISTRICT = stringPreferencesKey("custom_district")
        val CUSTOM_REGENCY = stringPreferencesKey("custom_regency")
        val CUSTOM_PROVINCE = stringPreferencesKey("custom_province")
        val CUSTOM_LAT = doublePreferencesKey("custom_lat")
        val CUSTOM_LON = doublePreferencesKey("custom_lon")
        val CUSTOM_UTC = doublePreferencesKey("custom_utc")
        val PRAYER_NOTIFS = stringPreferencesKey("prayer_notifs")
        val PRAYER_OFFSETS = stringPreferencesKey("prayer_offsets")
        val PRAYER_ALARM_ENABLED = booleanPreferencesKey("prayer_alarm_enabled")
        val ADZAN_SOUND_KEY = stringPreferencesKey("adzan_sound_key")
        val QURAN_FONT = floatPreferencesKey("quran_font")
        val QURAN_FONT_KEY = stringPreferencesKey("quran_font_key")
        val QURAN_RECITER_KEY = stringPreferencesKey("quran_reciter_key")
        val QURAN_LATIN = booleanPreferencesKey("quran_latin")
        val QURAN_TRANS = booleanPreferencesKey("quran_trans")
        val QURAN_READING_MODE = intPreferencesKey("quran_reading_mode")
        val QURAN_TAJWID = booleanPreferencesKey("quran_tajwid")
        val MAULID_FONT = floatPreferencesKey("maulid_font")
        val MAULID_LINE_BY_LINE = booleanPreferencesKey("maulid_line_by_line")
        val MAULID_LATIN = booleanPreferencesKey("maulid_latin")
        val MAULID_TRANS = booleanPreferencesKey("maulid_trans")
        val DOA_FONT = floatPreferencesKey("doa_font")
        val DOA_LATIN = booleanPreferencesKey("doa_latin")
        val DOA_TRANS = booleanPreferencesKey("doa_trans")
        val LAST_SURAH = intPreferencesKey("last_surah")
        val LAST_AYAH = intPreferencesKey("last_ayah")
        val NOTIF_GLOBAL = booleanPreferencesKey("notif_global")
        val STORE_NAME = stringPreferencesKey("store_name")
        val STORE_ADDRESS = stringPreferencesKey("store_address")
        val STORE_PHONE = stringPreferencesKey("store_phone")
        val CASHIER_NAME = stringPreferencesKey("cashier_name")
        val RECEIPT_FOOTER = stringPreferencesKey("receipt_footer")
        val RECEIPT_COUNTER = intPreferencesKey("receipt_counter")
        val WORLD_CLOCKS = stringPreferencesKey("world_clocks")
    }

    val settingsFlow: Flow<UserSettings> = context.harmoniDataStore.data.map { prefs ->
        val mode = prefs[Keys.THEME_MODE]?.let {
            runCatching { ThemeMode.valueOf(it) }.getOrDefault(ThemeMode.SYSTEM)
        } ?: ThemeMode.SYSTEM
        val notifStr = prefs[Keys.PRAYER_NOTIFS] ?: "Subuh,Terbit,Dzuhur,Ashar,Maghrib,Isya"
        val notifSet = if (notifStr.isBlank()) emptySet() else notifStr.split(",").toSet()
        UserSettings(
            userName = prefs[Keys.USER_NAME]?.takeIf { it.isNotBlank() } ?: "User",
            themeMode = mode,
            dynamicColor = prefs[Keys.DYNAMIC_COLOR] ?: true,
            useCustomThemeColor = prefs[Keys.USE_CUSTOM_THEME_COLOR] ?: false,
            customThemeColor = prefs[Keys.CUSTOM_THEME_COLOR] ?: 0xFF0A7E78,
            glassIntensity = prefs[Keys.GLASS_INTENSITY] ?: 0.72f,
            smoothAnimations = prefs[Keys.SMOOTH_ANIM] ?: true,
            liteMode = prefs[Keys.LITE_MODE] ?: false,
            navShowLabels = prefs[Keys.NAV_SHOW_LABELS] ?: true,
            refreshRateEnabled = prefs[Keys.REFRESH_RATE_ENABLED] ?: true,
            targetRefreshRateHz = (prefs[Keys.TARGET_REFRESH_RATE_HZ] ?: 120).let {
                if (it == 60 || it == 90 || it == 120) it else 120
            },
            homeHeroBgMode = (prefs[Keys.HOME_HERO_BG_MODE] ?: "minimal").let {
                if (it == "minimal" || it == "haramain" || it == "custom") it else "minimal"
            },
            homeHeroCustomImagePath = prefs[Keys.HOME_HERO_CUSTOM_IMAGE_PATH] ?: "",
            selectedCityId = prefs[Keys.CITY_ID] ?: "ciawi_tasikmalaya",
            hasSelectedLocation = prefs[Keys.HAS_SELECTED_LOC] ?: false,
            useCustomLocation = prefs[Keys.USE_CUSTOM_LOC] ?: false,
            customVillage = prefs[Keys.CUSTOM_VILLAGE] ?: "",
            customDistrict = prefs[Keys.CUSTOM_DISTRICT] ?: "",
            customRegency = prefs[Keys.CUSTOM_REGENCY] ?: "",
            customProvince = prefs[Keys.CUSTOM_PROVINCE] ?: "",
            customLatitude = prefs[Keys.CUSTOM_LAT] ?: -7.1636,
            customLongitude = prefs[Keys.CUSTOM_LON] ?: 108.1528,
            customUtcOffset = prefs[Keys.CUSTOM_UTC] ?: 7.0,
            prayerNotifs = notifSet,
            prayerReminderOffsets = decodePrayerOffsets(prefs[Keys.PRAYER_OFFSETS]),
            prayerAlarmEnabled = prefs[Keys.PRAYER_ALARM_ENABLED] ?: true,
            adzanSoundKey = prefs[Keys.ADZAN_SOUND_KEY] ?: "makkah",
            quranFontSizeSp = prefs[Keys.QURAN_FONT] ?: 26f,
            quranFontKey = prefs[Keys.QURAN_FONT_KEY] ?: "lpmq_isep_misbah",
            quranReciterKey = prefs[Keys.QURAN_RECITER_KEY] ?: "alafasy",
            quranShowLatin = prefs[Keys.QURAN_LATIN] ?: true,
            quranShowTranslation = prefs[Keys.QURAN_TRANS] ?: true,
            quranReadingMode = prefs[Keys.QURAN_READING_MODE] ?: 0,
            quranShowTajwid = prefs[Keys.QURAN_TAJWID] ?: true,
            maulidFontSizeSp = prefs[Keys.MAULID_FONT] ?: 26f,
            maulidLineByLine = prefs[Keys.MAULID_LINE_BY_LINE] ?: true,
            maulidShowLatin = prefs[Keys.MAULID_LATIN] ?: true,
            maulidShowTranslation = prefs[Keys.MAULID_TRANS] ?: true,
            doaFontSizeSp = prefs[Keys.DOA_FONT] ?: 26f,
            doaShowLatin = prefs[Keys.DOA_LATIN] ?: true,
            doaShowTranslation = prefs[Keys.DOA_TRANS] ?: true,
            lastReadSurah = prefs[Keys.LAST_SURAH] ?: 1,
            lastReadAyah = prefs[Keys.LAST_AYAH] ?: 1,
            notifGlobalEnabled = prefs[Keys.NOTIF_GLOBAL] ?: true,
            storeName = prefs[Keys.STORE_NAME] ?: "TOKO BERKAH MANDIRI",
            storeAddress = prefs[Keys.STORE_ADDRESS] ?: "Jl. Raya Ciawi, Tasikmalaya, Jawa Barat",
            storePhone = prefs[Keys.STORE_PHONE] ?: "0812-3456-7890",
            cashierName = prefs[Keys.CASHIER_NAME] ?: "Admin",
            receiptFooter = prefs[Keys.RECEIPT_FOOTER] ?: "Terima kasih telah berbelanja di toko kami!",
            receiptCounter = prefs[Keys.RECEIPT_COUNTER] ?: 1,
            worldClocks = decodeWorldClocks(prefs[Keys.WORLD_CLOCKS])
        )
    }

    suspend fun setUserName(name: String) {
        context.harmoniDataStore.edit { it[Keys.USER_NAME] = name.trim().ifBlank { "User" } }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.harmoniDataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setDynamicColor(enabled: Boolean) {
        context.harmoniDataStore.edit {
            it[Keys.DYNAMIC_COLOR] = enabled
            if (enabled) it[Keys.USE_CUSTOM_THEME_COLOR] = false
        }
    }

    suspend fun setCustomThemeColor(argb: Long) {
        context.harmoniDataStore.edit {
            it[Keys.CUSTOM_THEME_COLOR] = argb
            it[Keys.USE_CUSTOM_THEME_COLOR] = true
            it[Keys.DYNAMIC_COLOR] = false
        }
    }

    suspend fun setGlassIntensity(value: Float) {
        context.harmoniDataStore.edit { it[Keys.GLASS_INTENSITY] = value.coerceIn(0.25f, 1.0f) }
    }

    suspend fun setSmoothAnimations(enabled: Boolean) {
        context.harmoniDataStore.edit { it[Keys.SMOOTH_ANIM] = enabled }
    }

    suspend fun setLiteMode(enabled: Boolean) {
        context.harmoniDataStore.edit { it[Keys.LITE_MODE] = enabled }
    }

    suspend fun setNavShowLabels(show: Boolean) {
        context.harmoniDataStore.edit { it[Keys.NAV_SHOW_LABELS] = show }
    }

    suspend fun setRefreshRateEnabled(enabled: Boolean) {
        context.harmoniDataStore.edit { it[Keys.REFRESH_RATE_ENABLED] = enabled }
    }

    suspend fun setTargetRefreshRateHz(hz: Int) {
        val safe = if (hz == 60 || hz == 90 || hz == 120) hz else 120
        context.harmoniDataStore.edit { it[Keys.TARGET_REFRESH_RATE_HZ] = safe }
    }

    suspend fun setHomeHeroBgMode(mode: String) {
        val safe = if (mode == "minimal" || mode == "haramain" || mode == "custom") mode else "minimal"
        context.harmoniDataStore.edit { it[Keys.HOME_HERO_BG_MODE] = safe }
    }

    suspend fun setHomeHeroCustomImagePath(path: String) {
        context.harmoniDataStore.edit {
            it[Keys.HOME_HERO_CUSTOM_IMAGE_PATH] = path
            if (path.isNotBlank()) it[Keys.HOME_HERO_BG_MODE] = "custom"
        }
    }

    suspend fun setPrayerReminderOffset(prayerName: String, minutesBefore: Int) {
        context.harmoniDataStore.edit { prefs ->
            val current = decodePrayerOffsets(prefs[Keys.PRAYER_OFFSETS]).toMutableMap()
            val clamped = minutesBefore.coerceIn(0, 120)
            if (clamped <= 0) current.remove(prayerName) else current[prayerName] = clamped
            prefs[Keys.PRAYER_OFFSETS] = encodePrayerOffsets(current)
        }
    }

    suspend fun setPrayerAlarmEnabled(enabled: Boolean) {
        context.harmoniDataStore.edit { it[Keys.PRAYER_ALARM_ENABLED] = enabled }
    }

    suspend fun setAdzanSoundKey(key: String) {
        context.harmoniDataStore.edit { it[Keys.ADZAN_SOUND_KEY] = key }
    }

    suspend fun setQuranReciterKey(key: String) {
        context.harmoniDataStore.edit { it[Keys.QURAN_RECITER_KEY] = key }
    }

    suspend fun setSelectedCity(cityId: String) {
        context.harmoniDataStore.edit {
            it[Keys.CITY_ID] = cityId
            it[Keys.HAS_SELECTED_LOC] = true
            it[Keys.USE_CUSTOM_LOC] = false
        }
    }

    suspend fun setCustomLocation(
        village: String,
        district: String,
        regency: String,
        province: String,
        latitude: Double,
        longitude: Double,
        utcOffsetHours: Double
    ) {
        context.harmoniDataStore.edit {
            it[Keys.HAS_SELECTED_LOC] = true
            it[Keys.USE_CUSTOM_LOC] = true
            it[Keys.CUSTOM_VILLAGE] = village.trim()
            it[Keys.CUSTOM_DISTRICT] = district.trim()
            it[Keys.CUSTOM_REGENCY] = regency.trim()
            it[Keys.CUSTOM_PROVINCE] = province.trim()
            it[Keys.CUSTOM_LAT] = latitude
            it[Keys.CUSTOM_LON] = longitude
            it[Keys.CUSTOM_UTC] = utcOffsetHours
        }
    }

    suspend fun togglePrayerNotif(name: String, enabled: Boolean) {
        context.harmoniDataStore.edit { prefs ->
            val current = prefs[Keys.PRAYER_NOTIFS]?.takeIf { it.isNotBlank() }?.split(",")?.toMutableSet()
                ?: mutableSetOf("Subuh", "Terbit", "Dzuhur", "Ashar", "Maghrib", "Isya")
            if (enabled) current.add(name) else current.remove(name)
            prefs[Keys.PRAYER_NOTIFS] = current.joinToString(",")
        }
    }

    suspend fun setQuranPrefs(fontSizeSp: Float, showLatin: Boolean, showTranslation: Boolean) {
        context.harmoniDataStore.edit {
            it[Keys.QURAN_FONT] = fontSizeSp
            it[Keys.QURAN_LATIN] = showLatin
            it[Keys.QURAN_TRANS] = showTranslation
        }
    }

    suspend fun setQuranReadingMode(mode: Int) {
        context.harmoniDataStore.edit {
            it[Keys.QURAN_READING_MODE] = mode.coerceIn(0, 1)
        }
    }

    suspend fun setQuranShowTajwid(enabled: Boolean) {
        context.harmoniDataStore.edit {
            it[Keys.QURAN_TAJWID] = enabled
        }
    }

    suspend fun setMaulidPrefs(
        fontSizeSp: Float,
        lineByLine: Boolean,
        showLatin: Boolean,
        showTranslation: Boolean
    ) {
        context.harmoniDataStore.edit {
            it[Keys.MAULID_FONT] = fontSizeSp.coerceIn(18f, 44f)
            it[Keys.MAULID_LINE_BY_LINE] = lineByLine
            it[Keys.MAULID_LATIN] = showLatin
            it[Keys.MAULID_TRANS] = showTranslation
        }
    }

    suspend fun setDoaPrefs(
        fontSizeSp: Float,
        showLatin: Boolean,
        showTranslation: Boolean
    ) {
        context.harmoniDataStore.edit {
            it[Keys.DOA_FONT] = fontSizeSp.coerceIn(18f, 44f)
            it[Keys.DOA_LATIN] = showLatin
            it[Keys.DOA_TRANS] = showTranslation
        }
    }

    suspend fun setQuranFont(fontKey: String) {
        context.harmoniDataStore.edit {
            it[Keys.QURAN_FONT_KEY] = fontKey
        }
    }

    suspend fun setLastRead(surah: Int, ayah: Int) {
        context.harmoniDataStore.edit {
            it[Keys.LAST_SURAH] = surah
            it[Keys.LAST_AYAH] = ayah
        }
    }

    suspend fun setNotifGlobalEnabled(enabled: Boolean) {
        context.harmoniDataStore.edit { it[Keys.NOTIF_GLOBAL] = enabled }
    }

    suspend fun saveStoreProfile(
        name: String,
        address: String,
        phone: String,
        cashier: String,
        footer: String
    ) {
        context.harmoniDataStore.edit {
            it[Keys.STORE_NAME] = name.trim().ifBlank { "TOKO UMKM" }
            it[Keys.STORE_ADDRESS] = address.trim()
            it[Keys.STORE_PHONE] = phone.trim()
            it[Keys.CASHIER_NAME] = cashier.trim().ifBlank { "Admin" }
            it[Keys.RECEIPT_FOOTER] = footer.trim()
        }
    }

    suspend fun incrementReceiptCounter() {
        context.harmoniDataStore.edit {
            val current = it[Keys.RECEIPT_COUNTER] ?: 1
            it[Keys.RECEIPT_COUNTER] = current + 1
        }
    }

    suspend fun setWorldClocks(entries: List<WorldClockEntry>) {
        context.harmoniDataStore.edit {
            it[Keys.WORLD_CLOCKS] = encodeWorldClocks(entries)
        }
    }
}
