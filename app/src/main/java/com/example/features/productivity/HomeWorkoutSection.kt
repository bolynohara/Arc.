package com.example.features.productivity

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddTask
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.data.AgendaItem
import com.example.ui.theme.IncomeEmerald
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.LiquidGlassBadge
import com.example.ui.theme.LiquidGlassCard
import com.example.ui.theme.WarningAmber
import kotlinx.coroutines.delay

data class HomeWorkoutExercise(
    val id: String,
    val name: String,
    val muscleGroup: String,
    val target: String,
    val tip: String,
    val kcalEstimate: Int
)

data class WorkoutPreset(
    val title: String,
    val durationLabel: String,
    val exercisesSummary: String
)

object HomeWorkoutData {
    val exercises: List<HomeWorkoutExercise> = listOf(
        HomeWorkoutExercise("push_up", "Push Up", "Dada & Trisep", "3 × 12 rep", "Jaga tubuh lurus, siku 45°", 35),
        HomeWorkoutExercise("squat", "Squat", "Paha & Glutes", "3 × 15 rep", "Turun perlahan, lutut sejajar jari kaki", 40),
        HomeWorkoutExercise("plank", "Plank", "Inti (Core)", "3 × 45 dtk", "Kencangkan perut, jangan melengkung", 25),
        HomeWorkoutExercise("lunges", "Lunges", "Kaki & Keseimbangan", "3 × 12/kaki", "Tegakkan badan, lutut belakang hampir sentuh lantai", 38),
        HomeWorkoutExercise("sit_up", "Sit Up", "Perut", "3 × 15 rep", "Angkat bahu perlahan tanpa menarik leher", 28),
        HomeWorkoutExercise("jumping_jack", "Jumping Jack", "Kardio", "3 × 30 dtk", "Ritme konsisten untuk pemanasan & kardio", 32),
        HomeWorkoutExercise("mountain_climber", "Mountain Climber", "Kardio & Core", "3 × 30 dtk", "Tarik lutut cepat ke arah dada", 36),
        HomeWorkoutExercise("burpees", "Burpees", "Full Body", "3 × 10 rep", "Turun plank, push up ringan, lalu lompat", 50),
        HomeWorkoutExercise("glute_bridge", "Glute Bridge", "Punggung & Glutes", "3 × 15 rep", "Tahan 2 detik di posisi puncak", 24),
        HomeWorkoutExercise("wall_sit", "Wall Sit", "Daya Tahan Paha", "3 × 40 dtk", "Sandar punggung rapat, lutut sudut 90°", 22),
        HomeWorkoutExercise("tricep_dips", "Tricep Dips", "Trisep", "3 × 12 rep", "Gunakan kursi kokoh, siku mengarah belakang", 26),
        HomeWorkoutExercise("high_knees", "High Knees", "Kardio", "3 × 30 dtk", "Angkat lutut setinggi pinggul bergantian", 34)
    )

    val presets: List<WorkoutPreset> = listOf(
        WorkoutPreset("WO Full Body", "15 mnt", "Push Up 3×12, Squat 3×15, Plank 3×45 dtk, Jumping Jack 3×30 dtk"),
        WorkoutPreset("WO Upper Body", "12 mnt", "Push Up 3×12, Tricep Dips 3×12, Plank 3×45 dtk, Mountain Climber 3×30 dtk"),
        WorkoutPreset("WO Lower Body", "12 mnt", "Squat 3×15, Lunges 3×12/kaki, Glute Bridge 3×15, Wall Sit 3×40 dtk")
    )
}

@Composable
fun HomeWorkoutSection(
    onScheduleToAgenda: (AgendaItem) -> Unit,
    initiallyExpanded: Boolean = true
) {
    val cs = MaterialTheme.colorScheme
    var expanded by remember { mutableStateOf(initiallyExpanded) }
    var checkedIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var restSecondsLeft by remember { mutableIntStateOf(0) }
    var restDuration by remember { mutableIntStateOf(45) }
    var timerRunning by remember { mutableStateOf(false) }

    LaunchedEffect(timerRunning, restSecondsLeft) {
        if (timerRunning && restSecondsLeft > 0) {
            delay(1000L)
            restSecondsLeft -= 1
            if (restSecondsLeft == 0) timerRunning = false
        }
    }

    val totalExercises = HomeWorkoutData.exercises.size
    val doneCount = checkedIds.size
    val progress = doneCount.toFloat() / totalExercises.toFloat()
    val kcalDone = remember(checkedIds) {
        HomeWorkoutData.exercises.filter { it.id in checkedIds }.sumOf { it.kcalEstimate }
    }

    LiquidGlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("wo_section_card"),
        padding = 14.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .minimumInteractiveComponentSize()
                .clickable { expanded = !expanded },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(WarningAmber.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.FitnessCenter,
                    contentDescription = "Workout Rumahan",
                    tint = WarningAmber,
                    modifier = Modifier.size(22.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Workout Rumahan",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = cs.onSurface
                    )
                    LiquidGlassBadge(text = "WO", color = WarningAmber)
                }
                Text(
                    text = "$doneCount/$totalExercises selesai • ±$kcalDone kkal",
                    style = MaterialTheme.typography.labelSmall,
                    color = cs.onSurfaceVariant
                )
            }
            Icon(
                imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                contentDescription = if (expanded) "Tutup daftar workout" else "Buka daftar workout",
                tint = cs.onSurfaceVariant
            )
        }

        Spacer(Modifier.height(8.dp))
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(CircleShape),
            color = if (doneCount == totalExercises) IncomeEmerald else WarningAmber,
            trackColor = WarningAmber.copy(alpha = 0.16f),
            strokeCap = StrokeCap.Round
        )

        AnimatedVisibility(visible = expanded) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Quick Presets to add directly to Agenda (category WO)
                Text(
                    text = "Jadwalkan Paket ke Agenda",
                    style = MaterialTheme.typography.labelLarge,
                    color = cs.onSurface
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(HomeWorkoutData.presets) { preset ->
                        FilterChip(
                            selected = false,
                            onClick = {
                                onScheduleToAgenda(
                                    AgendaItem(
                                        title = "${preset.title} (${preset.durationLabel})",
                                        description = preset.exercisesSummary,
                                        dateMillis = System.currentTimeMillis(),
                                        timeLabel = "06:30",
                                        category = "WO",
                                        reminderEnabled = true
                                    )
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    Icons.Rounded.AddTask,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            label = { Text("${preset.title} • ${preset.durationLabel}", maxLines = 1) },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("wo_preset_${preset.title.lowercase().replace(' ', '_')}")
                        )
                    }
                }

                // Rest Timer Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(cs.surface.copy(alpha = 0.6f))
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Rounded.Timer, contentDescription = null, tint = cs.primary, modifier = Modifier.size(18.dp))
                        Text(
                            text = if (restSecondsLeft > 0) "Istirahat: ${restSecondsLeft} dtk" else "Timer Istirahat",
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            color = cs.onSurface
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        listOf(30, 45, 60).forEach { sec ->
                            TextButton(
                                onClick = {
                                    restDuration = sec
                                    restSecondsLeft = sec
                                    timerRunning = true
                                },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Text("${sec}s", fontSize = 12.sp)
                            }
                        }
                        if (timerRunning || restSecondsLeft > 0) {
                            IconButton(
                                onClick = {
                                    timerRunning = false
                                    restSecondsLeft = 0
                                }
                            ) {
                                Icon(Icons.Rounded.Refresh, contentDescription = "Reset timer istirahat", modifier = Modifier.size(18.dp))
                            }
                        } else {
                            IconButton(
                                onClick = {
                                    restSecondsLeft = restDuration
                                    timerRunning = true
                                }
                            ) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = "Mulai timer istirahat", modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }

                HorizontalDivider(color = cs.outlineVariant.copy(alpha = 0.30f))

                // Exercise List
                HomeWorkoutData.exercises.forEachIndexed { idx, ex ->
                    val isDone = ex.id in checkedIds
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                checkedIds = if (isDone) checkedIds - ex.id else checkedIds + ex.id
                            }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        IconButton(
                            onClick = {
                                checkedIds = if (isDone) checkedIds - ex.id else checkedIds + ex.id
                            }
                        ) {
                            Icon(
                                imageVector = if (isDone) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                contentDescription = if (isDone) "Batalkan ${ex.name}" else "Tandai ${ex.name} selesai",
                                tint = if (isDone) IncomeEmerald else cs.onSurfaceVariant
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = ex.name,
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        textDecoration = if (isDone) TextDecoration.LineThrough else TextDecoration.None
                                    ),
                                    fontWeight = FontWeight.SemiBold,
                                    color = cs.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = ex.target,
                                    fontFamily = InterFontFamily,
                                    fontSize = 11.sp,
                                    color = cs.primary,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                            Text(
                                text = "${ex.muscleGroup} • ${ex.tip}",
                                style = MaterialTheme.typography.labelSmall,
                                color = cs.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(
                            onClick = {
                                onScheduleToAgenda(
                                    AgendaItem(
                                        title = "WO: ${ex.name}",
                                        description = "${ex.target} • ${ex.muscleGroup}. ${ex.tip}",
                                        dateMillis = System.currentTimeMillis(),
                                        timeLabel = "06:30",
                                        category = "WO",
                                        reminderEnabled = true
                                    )
                                )
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AddTask,
                                contentDescription = "Jadwalkan ${ex.name} ke Agenda",
                                tint = cs.primary,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }
                    if (idx < HomeWorkoutData.exercises.lastIndex) {
                        HorizontalDivider(color = cs.outlineVariant.copy(alpha = 0.20f))
                    }
                }

                if (checkedIds.isNotEmpty()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(
                            onClick = { checkedIds = emptySet() },
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Spacer(Modifier.width(4.dp))
                            Text("Reset Checklist WO")
                        }
                    }
                }
            }
        }
    }
}
