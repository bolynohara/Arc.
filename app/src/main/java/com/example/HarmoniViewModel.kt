package com.example

import android.app.Application
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.data.ActivityRecord
import com.example.core.data.AgendaItem
import com.example.core.data.AppDatabase
import com.example.core.data.CalcHistoryItem
import com.example.core.data.FinanceRecord
import com.example.core.data.HabitCompletion
import com.example.core.data.HabitItem
import com.example.core.data.HarmoniRepository
import com.example.core.data.JournalEntry
import com.example.core.data.NoteItem
import com.example.core.data.QuranBookmark
import com.example.core.data.SavingsGoal
import com.example.core.data.DEFAULT_WORLD_CLOCKS
import com.example.core.data.SettingsStore
import com.example.core.data.TaskItem
import com.example.core.data.UserSettings
import com.example.core.data.WorldClockEntry
import com.example.core.notifications.NotificationHelper
import com.example.core.utils.PrayerTimeCalculator
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.Calendar

enum class MainTab(val label: String) {
    HOME("Beranda"),
    IBADAH("Ibadah"),
    CALENDAR("Kalender"),
    PRODUCTIVITY("Agenda"),
    FINANCE("Keuangan"),
    TOOLS("Alat")
}

class HarmoniViewModel(application: Application) : AndroidViewModel(application) {
    private val appContext = application.applicationContext
    private val db = AppDatabase.getInstance(appContext)
    private val repository = HarmoniRepository(db)
    private val settingsStore = SettingsStore(appContext)

    val settings: StateFlow<UserSettings> = settingsStore.settingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserSettings())

    val agenda: StateFlow<List<AgendaItem>> = repository.agenda
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val tasks: StateFlow<List<TaskItem>> = repository.tasks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val notes: StateFlow<List<NoteItem>> = repository.notes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val journals: StateFlow<List<JournalEntry>> = repository.journals
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val savings: StateFlow<List<SavingsGoal>> = repository.savings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val finances: StateFlow<List<FinanceRecord>> = repository.finances
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val bookmarks: StateFlow<List<QuranBookmark>> = repository.bookmarks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val calcHistory: StateFlow<List<CalcHistoryItem>> = repository.calcHistory
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activities: StateFlow<List<ActivityRecord>> = repository.activities
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val habits: StateFlow<List<HabitItem>> = repository.habits
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val habitCompletions: StateFlow<List<HabitCompletion>> = repository.habitCompletions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _currentTab = MutableStateFlow(MainTab.HOME)
    val currentTab: StateFlow<MainTab> = _currentTab.asStateFlow()

    private val _navRequestId = MutableStateFlow(0)
    val navRequestId: StateFlow<Int> = _navRequestId.asStateFlow()

    private val _ibadahSubTab = MutableStateFlow(0)
    val ibadahSubTab: StateFlow<Int> = _ibadahSubTab.asStateFlow()

    private val _productivitySubTab = MutableStateFlow(0)
    val productivitySubTab: StateFlow<Int> = _productivitySubTab.asStateFlow()

    private val _financeSubTab = MutableStateFlow(0)
    val financeSubTab: StateFlow<Int> = _financeSubTab.asStateFlow()

    private val _toolsSubTab = MutableStateFlow(0)
    val toolsSubTab: StateFlow<Int> = _toolsSubTab.asStateFlow()

    private val _showSettings = MutableStateFlow(false)
    val showSettings: StateFlow<Boolean> = _showSettings.asStateFlow()

    private val _isInReaderView = MutableStateFlow(false)
    val isInReaderView: StateFlow<Boolean> = _isInReaderView.asStateFlow()

    fun navigateTo(tab: MainTab, subTab: Int? = null) {
        if (_currentTab.value != tab) {
            _isInReaderView.value = false
        }
        _currentTab.value = tab
        if (subTab != null) {
            when (tab) {
                MainTab.IBADAH -> _ibadahSubTab.value = subTab
                MainTab.PRODUCTIVITY -> _productivitySubTab.value = subTab
                MainTab.FINANCE -> _financeSubTab.value = subTab
                MainTab.TOOLS -> _toolsSubTab.value = subTab
                MainTab.HOME, MainTab.CALENDAR -> Unit
            }
        }
        _navRequestId.value++
    }

    /** Updates active tab state from user horizontal pager settling without triggering programmatic scroll-back. */
    fun syncTabFromPager(tab: MainTab) {
        if (_currentTab.value != tab) {
            _isInReaderView.value = false
            _currentTab.value = tab
        }
    }

    fun setIbadahSubTab(index: Int) { _ibadahSubTab.value = index }
    fun setProductivitySubTab(index: Int) { _productivitySubTab.value = index }
    fun setFinanceSubTab(index: Int) { _financeSubTab.value = index }
    fun setToolsSubTab(index: Int) { _toolsSubTab.value = index }
    fun setShowSettings(show: Boolean) { _showSettings.value = show }
    fun setInReaderView(inReader: Boolean) { _isInReaderView.value = inReader }

    // Settings actions
    fun setUserName(name: String) = viewModelScope.launch { settingsStore.setUserName(name) }
    fun setThemeMode(mode: ThemeMode) = viewModelScope.launch { settingsStore.setThemeMode(mode) }
    fun setDynamicColor(enabled: Boolean) = viewModelScope.launch { settingsStore.setDynamicColor(enabled) }
    fun setCustomThemeColor(argb: Long) = viewModelScope.launch { settingsStore.setCustomThemeColor(argb) }
    fun setGlassIntensity(value: Float) = viewModelScope.launch { settingsStore.setGlassIntensity(value) }
    fun setSmoothAnimations(enabled: Boolean) = viewModelScope.launch { settingsStore.setSmoothAnimations(enabled) }
    fun setLiteMode(enabled: Boolean) = viewModelScope.launch { settingsStore.setLiteMode(enabled) }
    fun setNavShowLabels(show: Boolean) = viewModelScope.launch { settingsStore.setNavShowLabels(show) }
    fun setRefreshRateEnabled(enabled: Boolean) = viewModelScope.launch { settingsStore.setRefreshRateEnabled(enabled) }
    fun setTargetRefreshRateHz(hz: Int) = viewModelScope.launch { settingsStore.setTargetRefreshRateHz(hz) }
    fun setHomeHeroBgMode(mode: String) = viewModelScope.launch { settingsStore.setHomeHeroBgMode(mode) }

    fun saveHomeHeroCustomImage(uri: Uri, onResult: (Boolean) -> Unit = {}) = viewModelScope.launch {
        val savedPath = withContext(Dispatchers.IO) {
            runCatching {
                val resolver = appContext.contentResolver
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
                if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return@runCatching null

                val maxTarget = 1080
                var sampleSize = 1
                while ((bounds.outWidth / sampleSize) > maxTarget * 1.5f ||
                    (bounds.outHeight / sampleSize) > maxTarget * 1.5f
                ) {
                    sampleSize *= 2
                }
                val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
                val decoded = resolver.openInputStream(uri)?.use {
                    BitmapFactory.decodeStream(it, null, decodeOpts)
                } ?: return@runCatching null

                val targetFile = File(appContext.filesDir, "home_hero_custom.jpg")
                FileOutputStream(targetFile).use { out ->
                    decoded.compress(Bitmap.CompressFormat.JPEG, 82, out)
                }
                decoded.recycle()
                targetFile.absolutePath
            }.getOrNull()
        }
        if (savedPath != null) {
            settingsStore.setHomeHeroCustomImagePath(savedPath)
            onResult(true)
        } else {
            onResult(false)
        }
    }

    fun clearHomeHeroCustomImage() = viewModelScope.launch {
        withContext(Dispatchers.IO) {
            runCatching { File(appContext.filesDir, "home_hero_custom.jpg").delete() }
        }
        settingsStore.setHomeHeroCustomImagePath("")
        settingsStore.setHomeHeroBgMode("minimal")
    }
    fun setPrayerReminderOffset(prayerName: String, minutesBefore: Int) = viewModelScope.launch {
        settingsStore.setPrayerReminderOffset(prayerName, minutesBefore)
        val updatedOffsets = settings.value.prayerReminderOffsets.toMutableMap().apply {
            val clamped = minutesBefore.coerceIn(0, 120)
            if (clamped <= 0) remove(prayerName) else put(prayerName, clamped)
        }
        val updated = settings.value.copy(prayerReminderOffsets = updatedOffsets)
        if (updated.notifGlobalEnabled) {
            scheduleTodayPrayerAlarms(updated)
        }
    }
    fun setNotifGlobalEnabled(enabled: Boolean) = viewModelScope.launch {
        settingsStore.setNotifGlobalEnabled(enabled)
        if (enabled) scheduleTodayPrayerAlarms(settings.value.copy(notifGlobalEnabled = true))
    }

    fun setPrayerAlarmEnabled(enabled: Boolean) = viewModelScope.launch {
        settingsStore.setPrayerAlarmEnabled(enabled)
        val updated = settings.value.copy(prayerAlarmEnabled = enabled)
        if (updated.notifGlobalEnabled) scheduleTodayPrayerAlarms(updated)
    }

    fun setAdzanSoundKey(key: String) = viewModelScope.launch {
        settingsStore.setAdzanSoundKey(key)
        val updated = settings.value.copy(adzanSoundKey = key)
        if (updated.notifGlobalEnabled) scheduleTodayPrayerAlarms(updated)
    }

    fun setQuranReciterKey(key: String) = viewModelScope.launch {
        settingsStore.setQuranReciterKey(key)
    }

    fun setSelectedCity(cityId: String) = viewModelScope.launch {
        settingsStore.setSelectedCity(cityId)
        val updated = settings.value.copy(
            selectedCityId = cityId,
            hasSelectedLocation = true,
            useCustomLocation = false
        )
        if (updated.notifGlobalEnabled) {
            scheduleTodayPrayerAlarms(updated)
        }
    }

    fun setCustomLocation(
        village: String,
        district: String,
        regency: String,
        province: String,
        latitude: Double,
        longitude: Double,
        utcOffsetHours: Double
    ) = viewModelScope.launch {
        settingsStore.setCustomLocation(village, district, regency, province, latitude, longitude, utcOffsetHours)
        val updated = settings.value.copy(
            hasSelectedLocation = true,
            useCustomLocation = true,
            customVillage = village.trim(),
            customDistrict = district.trim(),
            customRegency = regency.trim(),
            customProvince = province.trim(),
            customLatitude = latitude,
            customLongitude = longitude,
            customUtcOffset = utcOffsetHours
        )
        if (updated.notifGlobalEnabled) {
            scheduleTodayPrayerAlarms(updated)
        }
    }

    fun togglePrayerNotif(prayerName: String, enabled: Boolean) = viewModelScope.launch {
        settingsStore.togglePrayerNotif(prayerName, enabled)
        val updatedSet = settings.value.prayerNotifs.toMutableSet().apply {
            if (enabled) add(prayerName) else remove(prayerName)
        }
        val updated = settings.value.copy(prayerNotifs = updatedSet)
        if (updated.notifGlobalEnabled) {
            scheduleTodayPrayerAlarms(updated)
        }
    }

    fun addWorldClock(label: String, timeZoneId: String) = viewModelScope.launch {
        val cleanLabel = label.trim().ifBlank { timeZoneId.substringAfterLast('/').replace('_', ' ') }
        val cleanTz = timeZoneId.trim()
        if (cleanTz.isBlank()) return@launch
        val current = settings.value.worldClocks.toMutableList()
        current.add(WorldClockEntry(cleanLabel, cleanTz))
        settingsStore.setWorldClocks(current)
    }

    fun removeWorldClock(index: Int) = viewModelScope.launch {
        val current = settings.value.worldClocks.toMutableList()
        if (index in current.indices) {
            current.removeAt(index)
            settingsStore.setWorldClocks(current)
        }
    }

    fun renameWorldClock(index: Int, newLabel: String) = viewModelScope.launch {
        val current = settings.value.worldClocks.toMutableList()
        if (index in current.indices && newLabel.isNotBlank()) {
            current[index] = current[index].copy(label = newLabel.trim())
            settingsStore.setWorldClocks(current)
        }
    }

    fun moveWorldClock(index: Int, direction: Int) = viewModelScope.launch {
        val current = settings.value.worldClocks.toMutableList()
        val target = index + direction
        if (index in current.indices && target in current.indices) {
            val item = current.removeAt(index)
            current.add(target, item)
            settingsStore.setWorldClocks(current)
        }
    }

    fun resetWorldClocks() = viewModelScope.launch {
        settingsStore.setWorldClocks(DEFAULT_WORLD_CLOCKS)
    }

    fun setQuranPrefs(fontSize: Float, showLatin: Boolean, showTranslation: Boolean) =
        viewModelScope.launch { settingsStore.setQuranPrefs(fontSize, showLatin, showTranslation) }

    fun setQuranReadingMode(mode: Int) =
        viewModelScope.launch { settingsStore.setQuranReadingMode(mode) }

    fun setQuranShowTajwid(enabled: Boolean) =
        viewModelScope.launch { settingsStore.setQuranShowTajwid(enabled) }

    fun setMaulidPrefs(fontSize: Float, lineByLine: Boolean, showLatin: Boolean, showTranslation: Boolean) =
        viewModelScope.launch { settingsStore.setMaulidPrefs(fontSize, lineByLine, showLatin, showTranslation) }

    fun setDoaPrefs(fontSize: Float, showLatin: Boolean, showTranslation: Boolean) =
        viewModelScope.launch { settingsStore.setDoaPrefs(fontSize, showLatin, showTranslation) }

    fun setQuranFont(fontKey: String) =
        viewModelScope.launch { settingsStore.setQuranFont(fontKey) }

    fun setLastRead(surah: Int, ayah: Int) = viewModelScope.launch {
        settingsStore.setLastRead(surah, ayah)
    }

    fun saveStoreProfile(
        name: String,
        address: String,
        phone: String,
        cashier: String,
        footer: String
    ) = viewModelScope.launch {
        settingsStore.saveStoreProfile(name, address, phone, cashier, footer)
    }

    fun incrementReceiptCounter() = viewModelScope.launch {
        settingsStore.incrementReceiptCounter()
    }

    fun scheduleTodayPrayerAlarms(currentSettings: UserSettings = settings.value) {
        val city = PrayerTimeCalculator.resolveActiveLocation(
            cityId = currentSettings.selectedCityId,
            useCustomLocation = currentSettings.useCustomLocation,
            village = currentSettings.customVillage,
            district = currentSettings.customDistrict,
            regency = currentSettings.customRegency,
            province = currentSettings.customProvince,
            latitude = currentSettings.customLatitude,
            longitude = currentSettings.customLongitude,
            utcOffsetHours = currentSettings.customUtcOffset
        )
        val schedule = PrayerTimeCalculator.calculate(city)
        val now = System.currentTimeMillis()
        schedule.entries.forEachIndexed { idx, entry ->
            val reqCode = 1000 + idx
            if (currentSettings.prayerNotifs.contains(entry.name)) {
                val cal = Calendar.getInstance().apply {
                    set(Calendar.HOUR_OF_DAY, entry.hour)
                    set(Calendar.MINUTE, entry.minute)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }
                if (cal.timeInMillis <= now) {
                    cal.add(Calendar.DAY_OF_YEAR, 1)
                }
                val isTerbit = entry.name.equals("Terbit", ignoreCase = true)
                val useAdzan = !isTerbit && currentSettings.prayerAlarmEnabled
                NotificationHelper.scheduleReminder(
                    context = appContext,
                    requestCode = reqCode,
                    triggerAtMillis = cal.timeInMillis,
                    title = if (isTerbit) "Waktu Terbit (Syuruq)" else "Waktu Solat ${entry.name}",
                    message = if (isTerbit) {
                        "Matahari telah terbit (${entry.formatted}) untuk ${city.fullRegionLabel}. Akhir waktu Subuh."
                    } else {
                        "Telah masuk waktu ${entry.name} (${entry.formatted}) untuk ${city.fullRegionLabel}."
                    },
                    channelId = NotificationHelper.CHANNEL_PRAYER,
                    playAdzan = useAdzan,
                    adzanSoundKey = currentSettings.adzanSoundKey,
                    exactAlarm = useAdzan
                )
            } else {
                NotificationHelper.cancelReminder(appContext, reqCode)
            }

            // Custom pre-prayer reminder (e.g., 10 menit sebelum Dzuhur)
            val preReqCode = 1100 + idx
            val minutesBefore = currentSettings.prayerReminderOffsets[entry.name] ?: 0
            if (minutesBefore > 0 && currentSettings.notifGlobalEnabled) {
                val preCal = Calendar.getInstance().apply {
                    set(Calendar.HOUR_OF_DAY, entry.hour)
                    set(Calendar.MINUTE, entry.minute)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                    add(Calendar.MINUTE, -minutesBefore)
                }
                if (preCal.timeInMillis <= now) {
                    preCal.add(Calendar.DAY_OF_YEAR, 1)
                }
                NotificationHelper.scheduleReminder(
                    context = appContext,
                    requestCode = preReqCode,
                    triggerAtMillis = preCal.timeInMillis,
                    title = "$minutesBefore Menit Menuju ${entry.name}",
                    message = "Persiapkan diri untuk waktu ${entry.name} (${entry.formatted}) di ${city.fullRegionLabel}.",
                    channelId = NotificationHelper.CHANNEL_PRAYER
                )
            } else {
                NotificationHelper.cancelReminder(appContext, preReqCode)
            }
        }
    }

    fun sendTestNotification() {
        NotificationHelper.showNotification(
            context = appContext,
            notificationId = 9991,
            title = "Notifikasi Arc. Aktif",
            message = "Pengingat waktu solat, agenda harian, dan tugas Anda siap berjalan secara offline.",
            channelId = NotificationHelper.CHANNEL_REMINDER
        )
    }

    // Agenda
    fun saveAgenda(item: AgendaItem) = viewModelScope.launch {
        val id = repository.saveAgenda(item).toInt()
        if (item.reminderEnabled && settings.value.notifGlobalEnabled) {
            val parts = item.timeLabel.split(":")
            val hour = parts.getOrNull(0)?.toIntOrNull() ?: 9
            val min = parts.getOrNull(1)?.toIntOrNull() ?: 0
            val cal = Calendar.getInstance().apply {
                timeInMillis = item.dateMillis
                set(Calendar.HOUR_OF_DAY, hour)
                set(Calendar.MINUTE, min)
                set(Calendar.SECOND, 0)
            }
            NotificationHelper.scheduleReminder(
                appContext, 2000 + id, cal.timeInMillis,
                "Agenda: ${item.title}",
                item.description.ifBlank { "Jadwal Anda pukul ${item.timeLabel}." }
            )
        }
    }

    fun toggleAgendaDone(item: AgendaItem) = viewModelScope.launch {
        repository.updateAgenda(item.copy(isDone = !item.isDone))
    }

    fun deleteAgenda(item: AgendaItem) = viewModelScope.launch {
        NotificationHelper.cancelReminder(appContext, 2000 + item.id)
        repository.deleteAgenda(item)
    }

    // Tasks
    fun saveTask(item: TaskItem) = viewModelScope.launch {
        val id = repository.saveTask(item).toInt()
        if (item.reminderEnabled && settings.value.notifGlobalEnabled) {
            val cal = Calendar.getInstance().apply { add(Calendar.HOUR_OF_DAY, 1) }
            NotificationHelper.scheduleReminder(
                appContext, 3000 + id, cal.timeInMillis,
                "Tugas Harian: ${item.title}",
                "Prioritas ${item.priority} — segera selesaikan tugas Anda."
            )
        }
    }

    fun toggleTaskDone(item: TaskItem) = viewModelScope.launch {
        repository.updateTask(item.copy(isCompleted = !item.isCompleted))
    }

    fun deleteTask(item: TaskItem) = viewModelScope.launch {
        NotificationHelper.cancelReminder(appContext, 3000 + item.id)
        repository.deleteTask(item)
    }

    // Notes
    fun saveNote(item: NoteItem) = viewModelScope.launch {
        repository.saveNote(item.copy(updatedAt = System.currentTimeMillis()))
    }

    fun togglePinNote(item: NoteItem) = viewModelScope.launch {
        repository.updateNote(item.copy(isPinned = !item.isPinned))
    }

    fun deleteNote(item: NoteItem) = viewModelScope.launch { repository.deleteNote(item) }

    // Journal
    fun saveJournal(item: JournalEntry) = viewModelScope.launch { repository.saveJournal(item) }
    fun deleteJournal(item: JournalEntry) = viewModelScope.launch { repository.deleteJournal(item) }

    // Savings
    fun saveSavingsGoal(goal: SavingsGoal) = viewModelScope.launch { repository.saveSavings(goal) }
    fun adjustSavingsGoal(goal: SavingsGoal, delta: Long) = viewModelScope.launch {
        val newAmount = (goal.currentAmount + delta).coerceAtLeast(0L)
        repository.updateSavings(goal.copy(currentAmount = newAmount))
    }
    fun deleteSavingsGoal(goal: SavingsGoal) = viewModelScope.launch { repository.deleteSavings(goal) }

    // Finance
    fun saveFinanceRecord(record: FinanceRecord) = viewModelScope.launch { repository.saveFinance(record) }
    fun importFinanceRecords(records: List<FinanceRecord>) = viewModelScope.launch {
        records.forEach { repository.saveFinance(it) }
    }
    fun deleteFinanceRecord(record: FinanceRecord) = viewModelScope.launch { repository.deleteFinance(record) }

    // Quran Bookmarks
    fun toggleBookmark(surahNumber: Int, surahName: String, ayahNumber: Int, isBookmarked: Boolean) =
        viewModelScope.launch { repository.toggleBookmark(surahNumber, surahName, ayahNumber, isBookmarked) }

    // Calculator History
    fun addCalcHistory(expr: String, result: String) = viewModelScope.launch {
        repository.addCalcHistory(expr, result)
    }
    fun clearCalcHistory() = viewModelScope.launch { repository.clearCalcHistory() }

    // Strava-style GPS Activities
    fun saveActivity(item: ActivityRecord) = viewModelScope.launch { repository.saveActivity(item) }
    fun deleteActivity(item: ActivityRecord) = viewModelScope.launch { repository.deleteActivity(item) }

    // Daily Habit Streak Tracker
    fun saveHabit(item: HabitItem) = viewModelScope.launch { repository.saveHabit(item) }
    fun updateHabit(item: HabitItem) = viewModelScope.launch { repository.updateHabit(item) }
    fun deleteHabit(item: HabitItem) = viewModelScope.launch { repository.deleteHabit(item) }
    fun setHabitCompleted(habitId: Int, dateKey: String, completed: Boolean) = viewModelScope.launch {
        repository.setHabitCompleted(habitId, dateKey, completed)
    }

    fun clearAllUserData() = viewModelScope.launch { repository.clearAllUserData() }
}
