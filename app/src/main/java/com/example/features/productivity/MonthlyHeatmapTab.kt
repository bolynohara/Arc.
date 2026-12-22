package com.example.features.productivity

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsRun
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.HarmoniViewModel
import com.example.core.data.ActivityRecord
import com.example.core.data.HabitItem
import com.example.core.fitness.HabitStreakEngine
import com.example.ui.theme.IncomeEmerald
import com.example.ui.theme.LiquidGlassBadge
import com.example.ui.theme.LiquidGlassCard
import com.example.ui.theme.WarningAmber
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

private val WorkoutHeatColor = Color(0xFFFC4C02)

private enum class HeatmapLayer(val label: String) {
    COMBINED("Gabungan"),
    HABITS("Kebiasaan"),
    WORKOUT("Workout")
}

private data class DayHeatmapData(
    val dateKey: String,
    val dayNumber: String,
    val shortMonth: String,
    val fullLabel: String,
    val isToday: Boolean,
    val completedHabits: List<HabitItem>,
    val totalHabits: Int,
    val habitScore: Float, // 0..1
    val workouts: List<ActivityRecord>,
    val workoutMinutes: Int,
    val workoutDistanceKm: Double,
    val workoutCalories: Int,
    val workoutScore: Float, // 0..1 based on daily active intensity (60m = 1.0)
    val combinedScore: Float // 0..1 weighted blend of habit & workout intensity
) {
    fun scoreFor(layer: HeatmapLayer): Float = when (layer) {
        HeatmapLayer.COMBINED -> combinedScore
        HeatmapLayer.HABITS -> habitScore
        HeatmapLayer.WORKOUT -> workoutScore
    }

    fun levelFor(layer: HeatmapLayer): Int {
        val s = scoreFor(layer)
        return when {
            s <= 0f -> 0
            s < 0.28f -> 1
            s < 0.56f -> 2
            s < 0.85f -> 3
            else -> 4
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MonthlyHeatmapTab(
    viewModel: HarmoniViewModel,
    bottomPadding: Dp,
    onOpenHabits: () -> Unit,
    onOpenActivities: () -> Unit
) {
    val habits by viewModel.habits.collectAsStateWithLifecycle()
    val completions by viewModel.habitCompletions.collectAsStateWithLifecycle()
    val activities by viewModel.activities.collectAsStateWithLifecycle()
    val cs = MaterialTheme.colorScheme

    var layer by remember { mutableStateOf(HeatmapLayer.COMBINED) }
    var periodOffset by remember { mutableIntStateOf(0) } // 0 = last 30 days, 1 = 30..59 days ago, etc.

    val todayKey = remember { HabitStreakEngine.todayKey() }
    val completionsByHabit = remember(completions) {
        HabitStreakEngine.groupCompletionsByHabit(completions)
    }

    val activitiesByDateKey = remember(activities) {
        val keyFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        activities.groupBy { rec -> keyFmt.format(Date(rec.startedAtMillis)) }
    }

    val days30 = remember(periodOffset, habits, completionsByHabit, activitiesByDateKey, todayKey) {
        val keyFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val monthFmt = SimpleDateFormat("MMM", Locale.forLanguageTag("id-ID"))
        val fullFmt = SimpleDateFormat("EEE, d MMM yyyy", Locale.forLanguageTag("id-ID"))

        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            add(Calendar.DAY_OF_YEAR, -(periodOffset * 30 + 29))
        }

        List(30) { idx ->
            val date = cal.time
            val key = keyFmt.format(date)
            val completedList = habits.filter { h -> completionsByHabit[h.id]?.contains(key) == true }
            val habitScore = if (habits.isEmpty()) 0f else {
                (completedList.size.toFloat() / habits.size.toFloat()).coerceIn(0f, 1f)
            }
            val dayWorkouts = activitiesByDateKey[key].orEmpty()
            val workoutSec = dayWorkouts.sumOf { it.durationSeconds }
            val workoutMin = (workoutSec / 60L).toInt()
            val workoutKm = dayWorkouts.sumOf { it.distanceMeters } / 1000.0
            val workoutCal = dayWorkouts.sumOf { it.caloriesBurned }

            // 60+ active minutes (or 10km equivalent) fills workout intensity to 100%
            val workoutScore = when {
                dayWorkouts.isEmpty() -> 0f
                workoutMin <= 0 -> 0.25f
                else -> (workoutMin / 60f).coerceIn(0.22f, 1f)
            }

            val combinedScore = when {
                habits.isEmpty() -> workoutScore
                dayWorkouts.isEmpty() -> habitScore * 0.72f
                completedList.isEmpty() -> workoutScore * 0.72f
                else -> (habitScore * 0.55f + workoutScore * 0.45f).coerceIn(0f, 1f)
            }

            val isToday = key == todayKey
            val data = DayHeatmapData(
                dateKey = key,
                dayNumber = cal.get(Calendar.DAY_OF_MONTH).toString(),
                shortMonth = monthFmt.format(date),
                fullLabel = if (isToday) "Hari ini • ${fullFmt.format(date)}" else fullFmt.format(date),
                isToday = isToday,
                completedHabits = completedList,
                totalHabits = habits.size,
                habitScore = habitScore,
                workouts = dayWorkouts,
                workoutMinutes = workoutMin,
                workoutDistanceKm = workoutKm,
                workoutCalories = workoutCal,
                workoutScore = workoutScore,
                combinedScore = combinedScore
            )
            if (idx < 29) cal.add(Calendar.DAY_OF_YEAR, 1)
            data
        }
    }

    var selectedDateKey by remember(periodOffset) {
        mutableStateOf(days30.last().dateKey)
    }

    val selectedDay = remember(days30, selectedDateKey) {
        days30.firstOrNull { it.dateKey == selectedDateKey } ?: days30.last()
    }

    val periodLabel = remember(days30, periodOffset) {
        val first = days30.first()
        val last = days30.last()
        val range = "${first.dayNumber} ${first.shortMonth} – ${last.dayNumber} ${last.shortMonth}"
        if (periodOffset == 0) "30 Hari Terakhir ($range)" else range
    }

    val activeDaysCount = remember(days30, layer) { days30.count { it.levelFor(layer) > 0 } }
    val totalWorkoutCount = remember(days30) { days30.sumOf { it.workouts.size } }
    val totalWorkoutMinutes = remember(days30) { days30.sumOf { it.workoutMinutes } }
    val totalHabitChecks = remember(days30) { days30.sumOf { it.completedHabits.size } }
    val avgIntensityPct = remember(days30, layer) {
        (days30.map { it.scoreFor(layer) }.average() * 100.0).roundToInt()
    }
    val levelCounts = remember(days30, layer) {
        IntArray(5) { lvl -> days30.count { it.levelFor(layer) == lvl } }
    }

    val accentColor = when (layer) {
        HeatmapLayer.COMBINED -> cs.primary
        HeatmapLayer.HABITS -> IncomeEmerald
        HeatmapLayer.WORKOUT -> WorkoutHeatColor
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = bottomPadding + 92.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Layer filter chips
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HeatmapLayer.entries.forEach { item ->
                    FilterChip(
                        selected = layer == item,
                        onClick = { layer = item },
                        label = { Text(item.label, maxLines = 1) },
                        modifier = Modifier.testTag("heatmap_layer_${item.name.lowercase()}")
                    )
                }
            }
        }

        // Hero KPI overview card
        item {
            LiquidGlassCard(modifier = Modifier.fillMaxWidth(), tintColor = accentColor) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Peta Aktivitas 30 Hari",
                            style = MaterialTheme.typography.titleMedium,
                            color = cs.onSurface
                        )
                        Text(
                            text = "$activeDaysCount dari 30 hari aktif • Rata-rata $avgIntensityPct%",
                            style = MaterialTheme.typography.bodySmall,
                            color = cs.onSurfaceVariant
                        )
                    }
                    LiquidGlassBadge(
                        text = "$activeDaysCount/30 hr",
                        color = accentColor,
                        icon = Icons.Rounded.CalendarMonth
                    )
                }
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HeatmapMiniStat(
                        label = "Check-in",
                        value = totalHabitChecks.toString(),
                        accent = IncomeEmerald,
                        modifier = Modifier.weight(1f)
                    )
                    HeatmapMiniStat(
                        label = "Workout",
                        value = "${totalWorkoutCount}x",
                        accent = WorkoutHeatColor,
                        modifier = Modifier.weight(1f)
                    )
                    HeatmapMiniStat(
                        label = "Durasi",
                        value = if (totalWorkoutMinutes >= 60) {
                            "${totalWorkoutMinutes / 60}j ${totalWorkoutMinutes % 60}m"
                        } else {
                            "${totalWorkoutMinutes}m"
                        },
                        accent = WarningAmber,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // 30-day interactive heatmap grid (6 columns x 5 rows)
        item {
            LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(
                        onClick = { periodOffset++ },
                        modifier = Modifier.testTag("heatmap_prev_period")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                            contentDescription = "30 hari sebelumnya"
                        )
                    }
                    Text(
                        text = periodLabel,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = cs.onSurface,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    IconButton(
                        onClick = { if (periodOffset > 0) periodOffset-- },
                        enabled = periodOffset > 0,
                        modifier = Modifier.testTag("heatmap_next_period")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = "30 hari berikutnya"
                        )
                    }
                }

                Spacer(Modifier.height(6.dp))

                val rows = remember(days30) { days30.chunked(6) }
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    rows.forEach { rowDays ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            rowDays.forEach { day ->
                                val level = day.levelFor(layer)
                                val isSelected = day.dateKey == selectedDay.dateKey
                                val cellBg = when (level) {
                                    0 -> cs.onSurface.copy(alpha = 0.07f)
                                    1 -> accentColor.copy(alpha = 0.24f)
                                    2 -> accentColor.copy(alpha = 0.48f)
                                    3 -> accentColor.copy(alpha = 0.74f)
                                    else -> accentColor
                                }
                                val textColor = if (level >= 3) Color.White else cs.onSurface

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1.05f)
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(cellBg)
                                        .border(
                                            width = when {
                                                isSelected -> 2.dp
                                                day.isToday -> 1.2.dp
                                                else -> 0.dp
                                            },
                                            color = when {
                                                isSelected -> cs.onSurface
                                                day.isToday -> accentColor
                                                else -> Color.Transparent
                                            },
                                            shape = RoundedCornerShape(10.dp)
                                        )
                                        .clickable { selectedDateKey = day.dateKey }
                                        .testTag("heatmap_cell_${day.dateKey}"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(1.dp)
                                    ) {
                                        Text(
                                            text = day.dayNumber,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = if (day.isToday || isSelected) FontWeight.Bold else FontWeight.Medium,
                                            color = textColor
                                        )
                                        if (layer == HeatmapLayer.COMBINED && (day.workouts.isNotEmpty() || day.completedHabits.isNotEmpty())) {
                                            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                                if (day.completedHabits.isNotEmpty()) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(4.dp)
                                                            .clip(CircleShape)
                                                            .background(if (level >= 3) Color.White else IncomeEmerald)
                                                    )
                                                }
                                                if (day.workouts.isNotEmpty()) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(4.dp)
                                                            .clip(CircleShape)
                                                            .background(if (level >= 3) Color.White else WorkoutHeatColor)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (layer == HeatmapLayer.COMBINED) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            LegendDot(color = IncomeEmerald, label = "Kebiasaan")
                            LegendDot(color = WorkoutHeatColor, label = "Workout")
                        }
                    } else {
                        Spacer(Modifier.width(1.dp))
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("0", style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
                        listOf(0.07f, 0.24f, 0.48f, 0.74f, 1f).forEachIndexed { idx, alpha ->
                            Box(
                                modifier = Modifier
                                    .size(11.dp)
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(if (idx == 0) cs.onSurface.copy(alpha = alpha) else accentColor.copy(alpha = alpha))
                            )
                        }
                        Text("Maks", style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
                    }
                }
            }
        }

        // Stacked 30-day intensity distribution bar
        item {
            LiquidGlassCard(modifier = Modifier.fillMaxWidth(), padding = 14.dp) {
                Text(
                    text = "Distribusi Intensitas (${layer.label})",
                    style = MaterialTheme.typography.titleSmall,
                    color = cs.onSurface
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(12.dp)
                        .clip(CircleShape),
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    val palette = listOf(
                        cs.onSurface.copy(alpha = 0.12f),
                        accentColor.copy(alpha = 0.28f),
                        accentColor.copy(alpha = 0.52f),
                        accentColor.copy(alpha = 0.76f),
                        accentColor
                    )
                    for (lvl in 0..4) {
                        val c = levelCounts[lvl]
                        if (c > 0) {
                            Box(
                                modifier = Modifier
                                    .weight(c.toFloat())
                                    .fillMaxSize()
                                    .background(palette[lvl])
                            )
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Kosong: ${levelCounts[0]}", style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
                    Text("Ringan: ${levelCounts[1]}", style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
                    Text("Sedang: ${levelCounts[2]}", style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
                    Text("Tinggi: ${levelCounts[3] + levelCounts[4]}", style = MaterialTheme.typography.labelSmall, color = accentColor, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        // Selected day breakdown detail card
        item {
            LiquidGlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("heatmap_day_detail_card"),
                tintColor = if (selectedDay.levelFor(layer) > 0) accentColor else null
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = selectedDay.fullLabel,
                        style = MaterialTheme.typography.titleMedium,
                        color = cs.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                    LiquidGlassBadge(
                        text = "${(selectedDay.scoreFor(layer) * 100f).roundToInt()}%",
                        color = accentColor,
                        icon = Icons.Rounded.LocalFireDepartment
                    )
                }

                Spacer(Modifier.height(10.dp))

                // Habits breakdown
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = IncomeEmerald, modifier = Modifier.size(16.dp))
                    Text(
                        text = "Kebiasaan: ${selectedDay.completedHabits.size}/${selectedDay.totalHabits}",
                        style = MaterialTheme.typography.labelLarge,
                        color = cs.onSurface
                    )
                }
                Spacer(Modifier.height(6.dp))
                if (selectedDay.completedHabits.isEmpty()) {
                    Text(
                        text = if (selectedDay.totalHabits == 0) {
                            "Belum ada kebiasaan terdaftar."
                        } else {
                            "Belum ada kebiasaan diselesaikan di hari ini."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = cs.onSurfaceVariant
                    )
                } else {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        selectedDay.completedHabits.forEach { habit ->
                            LiquidGlassBadge(text = habit.title, color = IncomeEmerald)
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))

                // Workouts breakdown
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.AutoMirrored.Rounded.DirectionsRun, contentDescription = null, tint = WorkoutHeatColor, modifier = Modifier.size(16.dp))
                    Text(
                        text = "Workout & GPS: ${selectedDay.workouts.size} sesi (${selectedDay.workoutMinutes} mnt)",
                        style = MaterialTheme.typography.labelLarge,
                        color = cs.onSurface
                    )
                }
                Spacer(Modifier.height(6.dp))
                if (selectedDay.workouts.isEmpty()) {
                    Text(
                        text = "Belum ada workout tercatat di hari ini.",
                        style = MaterialTheme.typography.bodySmall,
                        color = cs.onSurfaceVariant
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        selectedDay.workouts.forEach { rec ->
                            val mins = (rec.durationSeconds / 60L).toInt()
                            val km = rec.distanceMeters / 1000.0
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(WorkoutHeatColor.copy(alpha = 0.10f))
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Rounded.FitnessCenter, contentDescription = null, tint = WorkoutHeatColor, modifier = Modifier.size(16.dp))
                                    Column {
                                        Text(
                                            text = rec.title.ifBlank { rec.sportType },
                                            style = MaterialTheme.typography.labelLarge,
                                            color = cs.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = buildString {
                                                append(rec.sportType)
                                                if (km > 0.05) append(" • ${String.format(Locale.US, "%.2f", km)} km")
                                                if (rec.caloriesBurned > 0) append(" • ${rec.caloriesBurned} kkal")
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = cs.onSurfaceVariant
                                        )
                                    }
                                }
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Icon(Icons.Rounded.Timer, contentDescription = null, tint = WorkoutHeatColor, modifier = Modifier.size(13.dp))
                                    Text(
                                        text = "${mins}m",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = WorkoutHeatColor
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onOpenHabits,
                        modifier = Modifier.weight(1f).testTag("heatmap_goto_habits")
                    ) {
                        Text("Buka Kebiasaan", maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = onOpenActivities,
                        modifier = Modifier.weight(1f).testTag("heatmap_goto_workouts")
                    ) {
                        Text("Buka Aktivitas", maxLines = 1)
                    }
                }
            }
        }
    }
}

@Composable
private fun HeatmapMiniStat(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(accent.copy(alpha = 0.11f))
            .border(1.dp, accent.copy(alpha = 0.25f), RoundedCornerShape(14.dp))
            .padding(vertical = 10.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = accent,
            maxLines = 1
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = cs.onSurfaceVariant,
            maxLines = 1
        )
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
