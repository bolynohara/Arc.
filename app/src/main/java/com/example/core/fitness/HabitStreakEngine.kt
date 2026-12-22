package com.example.core.fitness

import com.example.core.data.HabitCompletion
import com.example.core.data.HabitItem
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class HabitDayInfo(
    val dateKey: String,
    val shortDayLetter: String,
    val dayNumber: String,
    val fullLabel: String,
    val isToday: Boolean
)

data class HabitStats(
    val currentStreak: Int,
    val longestStreak: Int,
    val completedThisWeek: Int,
    val completedLast30Days: Int,
    val completionRate30d: Float
)

data class OverallHabitSummary(
    val totalHabits: Int,
    val completedToday: Int,
    val todayFraction: Float,
    val currentOverallStreak: Int,
    val longestOverallStreak: Int,
    val weeklyConsistencyPercent: Int,
    val heatmapLevels: List<Pair<String, Float>> // 28 days oldest -> newest
)

object HabitStreakEngine {

    private fun newKeyFormat(): SimpleDateFormat =
        SimpleDateFormat("yyyy-MM-dd", Locale.US)

    private fun newFullLabelFormat(): SimpleDateFormat =
        SimpleDateFormat("EEE, d MMM", Locale.forLanguageTag("id-ID"))

    fun todayKey(): String = dateKeyForDaysAgo(0)

    fun dateKeyForDaysAgo(daysAgo: Int): String {
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            add(Calendar.DAY_OF_YEAR, -daysAgo)
        }
        return newKeyFormat().format(cal.time)
    }

    fun lastNDaysKeys(days: Int): List<String> {
        val fmt = newKeyFormat()
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            add(Calendar.DAY_OF_YEAR, -(days - 1))
        }
        return List(days) { idx ->
            val key = fmt.format(cal.time)
            if (idx < days - 1) cal.add(Calendar.DAY_OF_YEAR, 1)
            key
        }
    }

    fun last7DaysInfo(): List<HabitDayInfo> {
        val keyFmt = newKeyFormat()
        val fullFmt = newFullLabelFormat()
        val today = todayKey()
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            add(Calendar.DAY_OF_YEAR, -6)
        }
        return List(7) { idx ->
            val key = keyFmt.format(cal.time)
            val letter = when (cal.get(Calendar.DAY_OF_WEEK)) {
                Calendar.MONDAY -> "S"
                Calendar.TUESDAY -> "S"
                Calendar.WEDNESDAY -> "R"
                Calendar.THURSDAY -> "K"
                Calendar.FRIDAY -> "J"
                Calendar.SATURDAY -> "S"
                else -> "M"
            }
            val dayNum = cal.get(Calendar.DAY_OF_MONTH).toString()
            val label = if (key == today) "Hari ini" else fullFmt.format(cal.time)
            val info = HabitDayInfo(
                dateKey = key,
                shortDayLetter = letter,
                dayNumber = dayNum,
                fullLabel = label,
                isToday = key == today
            )
            if (idx < 6) cal.add(Calendar.DAY_OF_YEAR, 1)
            info
        }
    }

    fun groupCompletionsByHabit(completions: List<HabitCompletion>): Map<Int, Set<String>> {
        if (completions.isEmpty()) return emptyMap()
        val map = HashMap<Int, MutableSet<String>>()
        completions.forEach { c ->
            map.getOrPut(c.habitId) { HashSet() }.add(c.dateKey)
        }
        return map
    }

    /**
     * Forgiving daily streak: counts consecutive days ending today, or ending yesterday
     * if today hasn't been checked off yet so active streaks stay visible until midnight.
     */
    fun currentStreak(completedDates: Set<String>, today: String = todayKey()): Int {
        if (completedDates.isEmpty()) return 0
        val fmt = newKeyFormat()
        val parsedToday = runCatching { fmt.parse(today) }.getOrNull() ?: Date()
        val cal = Calendar.getInstance().apply {
            time = parsedToday
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        val startKey = fmt.format(cal.time)
        if (!completedDates.contains(startKey)) {
            cal.add(Calendar.DAY_OF_YEAR, -1)
            val yesterdayKey = fmt.format(cal.time)
            if (!completedDates.contains(yesterdayKey)) return 0
        }

        var streak = 0
        while (completedDates.contains(fmt.format(cal.time))) {
            streak++
            cal.add(Calendar.DAY_OF_YEAR, -1)
        }
        return streak
    }

    fun longestStreak(completedDates: Set<String>): Int {
        if (completedDates.isEmpty()) return 0
        val fmt = newKeyFormat()
        val sortedDays = completedDates.mapNotNull { key ->
            runCatching {
                val d = fmt.parse(key) ?: return@mapNotNull null
                val c = Calendar.getInstance().apply {
                    time = d
                    set(Calendar.HOUR_OF_DAY, 12)
                    set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }
                c.timeInMillis / 86_400_000L
            }.getOrNull()
        }.distinct().sorted()

        if (sortedDays.isEmpty()) return 0
        var best = 1
        var run = 1
        for (i in 1 until sortedDays.size) {
            if (sortedDays[i] == sortedDays[i - 1] + 1L) {
                run++
                if (run > best) best = run
            } else {
                run = 1
            }
        }
        return best
    }

    fun computeHabitStats(
        completedDates: Set<String>,
        last7Keys: List<String>,
        last30Keys: List<String>,
        today: String = todayKey()
    ): HabitStats {
        val current = currentStreak(completedDates, today)
        val best = longestStreak(completedDates)
        val weekCount = last7Keys.count { completedDates.contains(it) }
        val monthCount = last30Keys.count { completedDates.contains(it) }
        val rate = if (last30Keys.isEmpty()) 0f else (monthCount.toFloat() / last30Keys.size.toFloat()).coerceIn(0f, 1f)
        return HabitStats(
            currentStreak = current,
            longestStreak = best,
            completedThisWeek = weekCount,
            completedLast30Days = monthCount,
            completionRate30d = rate
        )
    }

    fun computeOverallSummary(
        habits: List<HabitItem>,
        completionsByHabit: Map<Int, Set<String>>,
        today: String = todayKey()
    ): OverallHabitSummary {
        val last28 = lastNDaysKeys(28)
        val last7 = last28.takeLast(7)

        if (habits.isEmpty()) {
            return OverallHabitSummary(
                totalHabits = 0,
                completedToday = 0,
                todayFraction = 0f,
                currentOverallStreak = 0,
                longestOverallStreak = 0,
                weeklyConsistencyPercent = 0,
                heatmapLevels = last28.map { it to 0f }
            )
        }

        val activeIds = habits.map { it.id }.toSet()
        val anyCompletedDates = HashSet<String>()
        activeIds.forEach { id ->
            completionsByHabit[id]?.let { anyCompletedDates.addAll(it) }
        }

        val doneToday = habits.count { h -> completionsByHabit[h.id]?.contains(today) == true }
        val todayFraction = (doneToday.toFloat() / habits.size.toFloat()).coerceIn(0f, 1f)

        val heatmap = last28.map { dateKey ->
            val count = habits.count { h -> completionsByHabit[h.id]?.contains(dateKey) == true }
            dateKey to (count.toFloat() / habits.size.toFloat()).coerceIn(0f, 1f)
        }

        val weeklyTotalChecks = last7.sumOf { key ->
            habits.count { h -> completionsByHabit[h.id]?.contains(key) == true }
        }
        val weeklyTargetChecks = habits.sumOf { it.targetDaysPerWeek.coerceIn(1, 7) }.coerceAtLeast(1)
        val weeklyPct = ((weeklyTotalChecks.toFloat() / weeklyTargetChecks.toFloat()) * 100f)
            .toInt()
            .coerceIn(0, 100)

        return OverallHabitSummary(
            totalHabits = habits.size,
            completedToday = doneToday,
            todayFraction = todayFraction,
            currentOverallStreak = currentStreak(anyCompletedDates, today),
            longestOverallStreak = longestStreak(anyCompletedDates),
            weeklyConsistencyPercent = weeklyPct,
            heatmapLevels = heatmap
        )
    }
}
