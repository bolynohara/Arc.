package com.example.features.productivity

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsRun
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.HarmoniViewModel
import com.example.core.data.HabitItem
import com.example.core.fitness.HabitDayInfo
import com.example.core.fitness.HabitStats
import com.example.core.fitness.HabitStreakEngine
import com.example.core.fitness.OverallHabitSummary
import com.example.ui.theme.IncomeEmerald
import com.example.ui.theme.LiquidGlassBadge
import com.example.ui.theme.LiquidGlassCard
import com.example.ui.theme.LocalLiquidGlassConfig
import com.example.ui.theme.WarningAmber

private val HabitPalette = listOf(
    Color(0xFFFC4C02), // Streak Ember
    Color(0xFF10B981), // Emerald
    Color(0xFF0EA5E9), // Sky
    Color(0xFF8B5CF6), // Violet
    Color(0xFFEC4899), // Rose
    Color(0xFFF59E0B)  // Amber
)

private val HabitCategories = listOf(
    "Kesehatan",
    "Ibadah",
    "Olahraga",
    "Belajar",
    "Kerja",
    "Pribadi"
)

private data class HabitTemplate(
    val title: String,
    val category: String,
    val colorIndex: Int,
    val timeLabel: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
)

private val HabitTemplates = listOf(
    HabitTemplate("Minum Air 2L", "Kesehatan", 2, "08:00", Icons.Rounded.WaterDrop),
    HabitTemplate("Olahraga 30 Menit", "Olahraga", 0, "06:30", Icons.AutoMirrored.Rounded.DirectionsRun),
    HabitTemplate("Tilawah Harian", "Ibadah", 1, "05:15", Icons.Rounded.AutoStories),
    HabitTemplate("Baca 20 Halaman", "Belajar", 3, "20:00", Icons.Rounded.MenuBook),
    HabitTemplate("Tidur Sebelum 23:00", "Pribadi", 4, "22:45", Icons.Rounded.Bedtime)
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HabitStreakTab(
    viewModel: HarmoniViewModel,
    bottomPadding: Dp,
    onOpenAddDialog: () -> Unit
) {
    val habits by viewModel.habits.collectAsStateWithLifecycle()
    val completions by viewModel.habitCompletions.collectAsStateWithLifecycle()
    val cs = MaterialTheme.colorScheme

    val days7 = remember { HabitStreakEngine.last7DaysInfo() }
    val last7Keys = remember(days7) { days7.map { it.dateKey } }
    val last30Keys = remember { HabitStreakEngine.lastNDaysKeys(30) }
    val todayKey = remember { HabitStreakEngine.todayKey() }

    var selectedDateKey by remember { mutableStateOf(todayKey) }
    var statusFilter by remember { mutableIntStateOf(0) } // 0 Semua, 1 Belum, 2 Selesai
    var editingHabit by remember { mutableStateOf<HabitItem?>(null) }
    var detailHabit by remember { mutableStateOf<HabitItem?>(null) }

    val completionsByHabit = remember(completions) {
        HabitStreakEngine.groupCompletionsByHabit(completions)
    }

    val overall = remember(habits, completionsByHabit, todayKey) {
        HabitStreakEngine.computeOverallSummary(habits, completionsByHabit, todayKey)
    }

    val habitStatsMap = remember(habits, completionsByHabit, last7Keys, last30Keys, todayKey) {
        habits.associate { habit ->
            val dates = completionsByHabit[habit.id].orEmpty()
            habit.id to HabitStreakEngine.computeHabitStats(dates, last7Keys, last30Keys, todayKey)
        }
    }

    val selectedDayInfo = remember(days7, selectedDateKey) {
        days7.firstOrNull { it.dateKey == selectedDateKey } ?: days7.last()
    }

    val filteredHabits = remember(habits, completionsByHabit, selectedDateKey, statusFilter) {
        when (statusFilter) {
            1 -> habits.filter { completionsByHabit[it.id]?.contains(selectedDateKey) != true }
            2 -> habits.filter { completionsByHabit[it.id]?.contains(selectedDateKey) == true }
            else -> habits
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = bottomPadding + 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Hero Summary Card
        item {
            HabitHeroSummaryCard(summary = overall)
        }

        // 28-Day Consistency Heatmap
        if (habits.isNotEmpty()) {
            item {
                HabitHeatmapCard(
                    levels = overall.heatmapLevels,
                    weeklyConsistencyPercent = overall.weeklyConsistencyPercent
                )
            }
        }

        // Interactive 7-day strip (backfill up to 6 days ago or check today)
        item {
            HabitDayStripCard(
                days = days7,
                selectedDateKey = selectedDateKey,
                habits = habits,
                completionsByHabit = completionsByHabit,
                onSelectDay = { selectedDateKey = it }
            )
        }

        if (habits.isNotEmpty()) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (selectedDayInfo.isToday) "Target Hari Ini" else "Log ${selectedDayInfo.fullLabel}",
                        style = MaterialTheme.typography.titleMedium,
                        color = cs.onSurface
                    )
                    Text(
                        text = "${habits.count { completionsByHabit[it.id]?.contains(selectedDateKey) == true }}/${habits.size}",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = cs.primary
                    )
                }
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = statusFilter == 0,
                        onClick = { statusFilter = 0 },
                        label = { Text("Semua") },
                        modifier = Modifier.testTag("habit_filter_all")
                    )
                    FilterChip(
                        selected = statusFilter == 1,
                        onClick = { statusFilter = 1 },
                        label = { Text("Belum") },
                        modifier = Modifier.testTag("habit_filter_pending")
                    )
                    FilterChip(
                        selected = statusFilter == 2,
                        onClick = { statusFilter = 2 },
                        label = { Text("Selesai") },
                        modifier = Modifier.testTag("habit_filter_done")
                    )
                }
            }
        }

        if (habits.isEmpty()) {
            item {
                LiquidGlassCard(modifier = Modifier.fillMaxWidth(), padding = 22.dp) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(cs.primary.copy(alpha = 0.14f))
                                .border(1.dp, cs.primary.copy(alpha = 0.28f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocalFireDepartment,
                                contentDescription = null,
                                tint = cs.primary,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                        Text(
                            text = "Bangun Streak Harianmu",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = cs.onSurface,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "Catat kebiasaan kecil setiap hari untuk menjaga konsistensi bersama aktivitas olahraga dan tugasmu.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = cs.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Start
                        ) {
                            Text(
                                text = "Mulai cepat dari template:",
                                style = MaterialTheme.typography.labelLarge,
                                color = cs.primary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            HabitTemplates.forEachIndexed { idx, tpl ->
                                val harmonizedAccent = when (idx % 3) {
                                    0 -> cs.primary
                                    1 -> cs.secondary
                                    else -> cs.tertiary
                                }
                                Surface(
                                    onClick = {
                                        viewModel.saveHabit(
                                            HabitItem(
                                                title = tpl.title,
                                                category = tpl.category,
                                                colorIndex = tpl.colorIndex,
                                                targetDaysPerWeek = 7,
                                                timeLabel = tpl.timeLabel
                                            )
                                        )
                                    },
                                    shape = RoundedCornerShape(16.dp),
                                    color = cs.surfaceContainerHigh.copy(alpha = 0.65f),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .minimumInteractiveComponentSize()
                                        .border(
                                            width = 1.dp,
                                            color = harmonizedAccent.copy(alpha = 0.24f),
                                            shape = RoundedCornerShape(16.dp)
                                        )
                                        .testTag("habit_template_$idx")
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(38.dp)
                                                .clip(CircleShape)
                                                .background(harmonizedAccent.copy(alpha = 0.14f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = tpl.icon,
                                                contentDescription = null,
                                                tint = harmonizedAccent,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                        Column(
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            Text(
                                                text = tpl.title,
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.SemiBold,
                                                color = cs.onSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "${tpl.category} • ${tpl.timeLabel}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = cs.onSurfaceVariant,
                                                maxLines = 1
                                            )
                                        }
                                        Box(
                                            modifier = Modifier
                                                .size(30.dp)
                                                .clip(CircleShape)
                                                .background(harmonizedAccent.copy(alpha = 0.14f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Add,
                                                contentDescription = "Tambah ${tpl.title}",
                                                tint = harmonizedAccent,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Button(
                            onClick = onOpenAddDialog,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("habit_empty_add_btn")
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Buat Kebiasaan Sendiri")
                        }
                    }
                }
            }
        } else if (filteredHabits.isEmpty()) {
            item {
                EmptyGlassState(
                    icon = Icons.Rounded.Check,
                    title = if (statusFilter == 1) "Semua kebiasaan selesai!" else "Belum ada kebiasaan yang dicentang",
                    subtitle = if (statusFilter == 1) {
                        "Kerja bagus! Semua target untuk ${selectedDayInfo.fullLabel.lowercase()} telah tercapai."
                    } else {
                        "Ketuk lingkaran centang pada kebiasaan untuk mulai menyalakan streak harianmu."
                    }
                )
            }
        } else {
            items(filteredHabits, key = { it.id }) { habit ->
                val completedDates = completionsByHabit[habit.id].orEmpty()
                val isDoneOnSelected = completedDates.contains(selectedDateKey)
                val stats = habitStatsMap[habit.id] ?: HabitStats(0, 0, 0, 0, 0f)
                val accent = HabitPalette[habit.colorIndex.coerceIn(0, HabitPalette.lastIndex)]

                HabitStreakItemCard(
                    habit = habit,
                    accent = accent,
                    isCompleted = isDoneOnSelected,
                    stats = stats,
                    days7 = days7,
                    completedDates = completedDates,
                    onToggle = {
                        viewModel.setHabitCompleted(habit.id, selectedDateKey, !isDoneOnSelected)
                    },
                    onClickDetail = { detailHabit = habit }
                )
            }
        }
    }

    detailHabit?.let { habit ->
        val completedDates = completionsByHabit[habit.id].orEmpty()
        val stats = habitStatsMap[habit.id] ?: HabitStats(0, 0, 0, 0, 0f)
        val accent = HabitPalette[habit.colorIndex.coerceIn(0, HabitPalette.lastIndex)]
        HabitDetailDialog(
            habit = habit,
            accent = accent,
            stats = stats,
            onDismiss = { detailHabit = null },
            onEdit = {
                detailHabit = null
                editingHabit = habit
            },
            onDelete = {
                viewModel.deleteHabit(habit)
                detailHabit = null
            },
            isDoneToday = completedDates.contains(todayKey),
            onToggleToday = {
                viewModel.setHabitCompleted(habit.id, todayKey, !completedDates.contains(todayKey))
            }
        )
    }

    editingHabit?.let { habit ->
        AddEditHabitDialog(
            initialHabit = habit,
            onDismiss = { editingHabit = null },
            onSave = { updated ->
                viewModel.updateHabit(updated)
                editingHabit = null
            }
        )
    }
}

@Composable
private fun HabitHeroSummaryCard(summary: OverallHabitSummary) {
    val cs = MaterialTheme.colorScheme
    val config = LocalLiquidGlassConfig.current
    val smooth = !config.liteMode && config.smoothAnimations
    val animatedProgress by animateFloatAsState(
        targetValue = summary.todayFraction,
        animationSpec = if (smooth) spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessLow) else spring(),
        label = "habit_today_ring"
    )
    val streakActive = summary.currentOverallStreak > 0
    val flameColor = if (streakActive) HabitPalette[0] else cs.onSurfaceVariant

    LiquidGlassCard(
        modifier = Modifier.fillMaxWidth(),
        tintColor = if (streakActive) HabitPalette[0] else cs.primary
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier.size(84.dp),
                contentAlignment = Alignment.Center
            ) {
                val trackColor = cs.onSurface.copy(alpha = 0.12f)
                val ringColor = if (summary.todayFraction >= 1f && summary.totalHabits > 0) IncomeEmerald else flameColor
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokeWidth = 8.dp.toPx()
                    val inset = strokeWidth / 2f
                    val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
                    drawArc(
                        color = trackColor,
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = Offset(inset, inset),
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                    if (animatedProgress > 0f) {
                        drawArc(
                            color = ringColor,
                            startAngle = -90f,
                            sweepAngle = 360f * animatedProgress.coerceIn(0f, 1f),
                            useCenter = false,
                            topLeft = Offset(inset, inset),
                            size = arcSize,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                        )
                    }
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = if (summary.totalHabits == 0) "0%" else "${(summary.todayFraction * 100).toInt()}%",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = cs.onSurface
                    )
                    Text(
                        text = "${summary.completedToday}/${summary.totalHabits}",
                        style = MaterialTheme.typography.labelSmall,
                        color = cs.onSurfaceVariant
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocalFireDepartment,
                        contentDescription = null,
                        tint = flameColor,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = "${summary.currentOverallStreak} Hari Beruntun",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = cs.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = when {
                        summary.totalHabits == 0 -> "Tambahkan kebiasaan pertamamu untuk memulai streak."
                        summary.completedToday == summary.totalHabits -> "Semua target hari ini tuntas! Pertahankan ritmemu."
                        summary.completedToday > 0 -> "Tinggal ${summary.totalHabits - summary.completedToday} kebiasaan lagi untuk hari sempurna."
                        else -> "Tandai minimal 1 kebiasaan agar streak tetap menyala."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = cs.onSurfaceVariant
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LiquidGlassBadge(
                        text = "Rekor ${summary.longestOverallStreak} hr",
                        color = WarningAmber,
                        icon = Icons.Rounded.EmojiEvents
                    )
                    LiquidGlassBadge(
                        text = "7h: ${summary.weeklyConsistencyPercent}%",
                        color = IncomeEmerald,
                        icon = Icons.Rounded.TrendingUp
                    )
                }
            }
        }
    }
}

@Composable
private fun HabitHeatmapCard(
    levels: List<Pair<String, Float>>,
    weeklyConsistencyPercent: Int
) {
    val cs = MaterialTheme.colorScheme
    val weeks = remember(levels) { levels.chunked(7) }

    LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Konsistensi 28 Hari",
                    style = MaterialTheme.typography.titleMedium,
                    color = cs.onSurface
                )
                Text(
                    text = "4 minggu terakhir",
                    style = MaterialTheme.typography.labelSmall,
                    color = cs.onSurfaceVariant
                )
            }
            Text(
                text = "$weeklyConsistencyPercent% minggu ini",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = cs.primary
            )
        }
        Spacer(Modifier.height(10.dp))
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            weeks.forEach { week ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    week.forEach { (_, intensity) ->
                        val cellColor = when {
                            intensity <= 0f -> cs.onSurface.copy(alpha = 0.08f)
                            intensity < 0.35f -> cs.primary.copy(alpha = 0.28f)
                            intensity < 0.7f -> cs.primary.copy(alpha = 0.56f)
                            intensity < 1f -> cs.primary.copy(alpha = 0.80f)
                            else -> cs.primary
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1.45f)
                                .clip(RoundedCornerShape(6.dp))
                                .background(cellColor)
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Kurang", style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
            Spacer(Modifier.width(6.dp))
            listOf(0.08f, 0.28f, 0.56f, 0.80f, 1f).forEach { alpha ->
                val col = if (alpha < 0.1f) cs.onSurface.copy(alpha = alpha) else cs.primary.copy(alpha = alpha)
                Box(
                    modifier = Modifier
                        .size(11.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(col)
                )
                Spacer(Modifier.width(3.dp))
            }
            Text("Penuh", style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
        }
    }
}

@Composable
private fun HabitDayStripCard(
    days: List<HabitDayInfo>,
    selectedDateKey: String,
    habits: List<HabitItem>,
    completionsByHabit: Map<Int, Set<String>>,
    onSelectDay: (String) -> Unit
) {
    val cs = MaterialTheme.colorScheme
    LiquidGlassCard(modifier = Modifier.fillMaxWidth(), padding = 10.dp) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            days.forEach { day ->
                val selected = day.dateKey == selectedDateKey
                val doneCount = habits.count { h -> completionsByHabit[h.id]?.contains(day.dateKey) == true }
                val allDone = habits.isNotEmpty() && doneCount == habits.size
                val someDone = doneCount > 0

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            when {
                                selected -> cs.primary.copy(alpha = 0.16f)
                                else -> Color.Transparent
                            }
                        )
                        .border(
                            width = if (selected) 1.2.dp else 0.dp,
                            color = if (selected) cs.primary else Color.Transparent,
                            shape = RoundedCornerShape(14.dp)
                        )
                        .clickable { onSelectDay(day.dateKey) }
                        .padding(vertical = 8.dp)
                        .testTag("habit_day_${day.dateKey}"),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = day.shortDayLetter,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (selected) cs.primary else cs.onSurfaceVariant
                    )
                    Text(
                        text = day.dayNumber,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = if (selected || day.isToday) FontWeight.Bold else FontWeight.Medium,
                        color = if (selected) cs.primary else cs.onSurface
                    )
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(
                                when {
                                    allDone -> IncomeEmerald
                                    someDone -> HabitPalette[0]
                                    else -> cs.onSurface.copy(alpha = 0.14f)
                                }
                            )
                    )
                }
            }
        }
    }
}

@Composable
private fun HabitStreakItemCard(
    habit: HabitItem,
    accent: Color,
    isCompleted: Boolean,
    stats: HabitStats,
    days7: List<HabitDayInfo>,
    completedDates: Set<String>,
    onToggle: () -> Unit,
    onClickDetail: () -> Unit
) {
    val cs = MaterialTheme.colorScheme

    LiquidGlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("habit_card_${habit.id}"),
        tintColor = if (isCompleted) accent else null,
        padding = 12.dp,
        onClick = onClickDetail
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // 48dp accessible touch target for check button
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(48.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onToggle)
                    .testTag("habit_check_${habit.id}"),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(if (isCompleted) accent else Color.Transparent)
                        .border(
                            width = 2.dp,
                            color = if (isCompleted) accent else accent.copy(alpha = 0.55f),
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (isCompleted) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = "Batalkan selesai ${habit.title}",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = habit.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = cs.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(8.dp))
                    LiquidGlassBadge(
                        text = "${stats.currentStreak} hr",
                        color = if (stats.currentStreak > 0) HabitPalette[0] else cs.onSurfaceVariant,
                        icon = Icons.Rounded.LocalFireDepartment
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LiquidGlassBadge(text = habit.category, color = accent)
                    if (habit.timeLabel.isNotBlank()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Schedule,
                                contentDescription = null,
                                tint = cs.onSurfaceVariant,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = habit.timeLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = cs.onSurfaceVariant
                            )
                        }
                    }
                    Text(
                        text = "Rekor ${stats.longestStreak}",
                        style = MaterialTheme.typography.labelSmall,
                        color = cs.onSurfaceVariant
                    )
                }

                Spacer(Modifier.height(2.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        days7.forEach { day ->
                            val done = completedDates.contains(day.dateKey)
                            Box(
                                modifier = Modifier
                                    .size(18.dp)
                                    .clip(RoundedCornerShape(5.dp))
                                    .background(if (done) accent else cs.onSurface.copy(alpha = 0.08f))
                                    .border(
                                        width = if (day.isToday && !done) 1.dp else 0.dp,
                                        color = if (day.isToday && !done) accent.copy(alpha = 0.6f) else Color.Transparent,
                                        shape = RoundedCornerShape(5.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = day.shortDayLetter,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (done) Color.White else cs.onSurfaceVariant
                                )
                            }
                        }
                    }
                    Text(
                        text = "${stats.completedThisWeek}/${habit.targetDaysPerWeek} mgg",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = if (stats.completedThisWeek >= habit.targetDaysPerWeek) IncomeEmerald else cs.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun HabitDetailDialog(
    habit: HabitItem,
    accent: Color,
    stats: HabitStats,
    isDoneToday: Boolean,
    onToggleToday: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .clip(CircleShape)
                        .background(accent)
                )
                Text(
                    text = habit.title,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HabitStatBox(
                        label = "Streak Aktif",
                        value = "${stats.currentStreak} hr",
                        accent = HabitPalette[0],
                        modifier = Modifier.weight(1f)
                    )
                    HabitStatBox(
                        label = "Rekor Terbaik",
                        value = "${stats.longestStreak} hr",
                        accent = WarningAmber,
                        modifier = Modifier.weight(1f)
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Konsistensi 30 Hari", style = MaterialTheme.typography.labelMedium, color = cs.onSurfaceVariant)
                        Text(
                            "${stats.completedLast30Days}/30 (${(stats.completionRate30d * 100).toInt()}%)",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = accent
                        )
                    }
                    LinearProgressIndicator(
                        progress = { stats.completionRate30d },
                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
                        strokeCap = StrokeCap.Round,
                        color = accent,
                        trackColor = accent.copy(alpha = 0.14f)
                    )
                }
                Text(
                    text = "Target: ${habit.targetDaysPerWeek} hari/minggu • Kategori: ${habit.category}" +
                        if (habit.timeLabel.isNotBlank()) " • Jam: ${habit.timeLabel}" else "",
                    style = MaterialTheme.typography.bodySmall,
                    color = cs.onSurfaceVariant
                )
                Button(
                    onClick = onToggleToday,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (isDoneToday) "Batalkan Check-in Hari Ini" else "Tandai Selesai Hari Ini")
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onEdit,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Edit")
                    }
                    OutlinedButton(
                        onClick = onDelete,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = null, tint = cs.error, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Hapus", color = cs.error)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Tutup") }
        }
    )
}

@Composable
private fun HabitStatBox(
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
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = accent)
        Text(label, style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
    }
}

@Composable
fun AddEditHabitDialog(
    initialHabit: HabitItem? = null,
    onDismiss: () -> Unit,
    onSave: (HabitItem) -> Unit
) {
    var title by remember(initialHabit) { mutableStateOf(initialHabit?.title.orEmpty()) }
    var category by remember(initialHabit) { mutableStateOf(initialHabit?.category ?: "Kesehatan") }
    var colorIndex by remember(initialHabit) { mutableIntStateOf(initialHabit?.colorIndex ?: 0) }
    var targetDays by remember(initialHabit) { mutableIntStateOf(initialHabit?.targetDaysPerWeek ?: 7) }
    var timeLabel by remember(initialHabit) { mutableStateOf(initialHabit?.timeLabel.orEmpty()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initialHabit == null) "Kebiasaan Baru" else "Edit Kebiasaan") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Nama kebiasaan") },
                    placeholder = { Text("Cth: Lari pagi 20 menit") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("habit_title_input")
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(HabitCategories) { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat, maxLines = 1) }
                        )
                    }
                }
                OutlinedTextField(
                    value = timeLabel,
                    onValueChange = { timeLabel = it },
                    label = { Text("Waktu target (opsional, HH:mm)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Target / minggu", style = MaterialTheme.typography.bodyMedium)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { if (targetDays > 1) targetDays-- },
                            modifier = Modifier.testTag("habit_target_minus")
                        ) {
                            Icon(Icons.Rounded.Remove, contentDescription = "Kurangi target")
                        }
                        Text(
                            text = "$targetDays hr",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        IconButton(
                            onClick = { if (targetDays < 7) targetDays++ },
                            modifier = Modifier.testTag("habit_target_plus")
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = "Tambah target")
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HabitPalette.forEachIndexed { idx, col ->
                        val selected = colorIndex == idx
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .clickable { colorIndex = idx }
                                .testTag("habit_color_$idx"),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(col.copy(alpha = if (selected) 1f else 0.35f))
                                    .border(
                                        width = if (selected) 2.5.dp else 0.dp,
                                        color = if (selected) MaterialTheme.colorScheme.onSurface else Color.Transparent,
                                        shape = CircleShape
                                    )
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val clean = title.trim()
                    if (clean.isNotEmpty()) {
                        val item = (initialHabit ?: HabitItem(title = clean)).copy(
                            title = clean,
                            category = category,
                            colorIndex = colorIndex,
                            targetDaysPerWeek = targetDays.coerceIn(1, 7),
                            timeLabel = timeLabel.trim()
                        )
                        onSave(item)
                    }
                },
                modifier = Modifier.testTag("habit_save_btn")
            ) {
                Text("Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        }
    )
}
