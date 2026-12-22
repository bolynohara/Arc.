package com.example.features.ibadah

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.HarmoniViewModel
import com.example.core.utils.Formatters
import com.example.core.utils.HijriCalendar
import com.example.core.utils.HijriDate
import com.example.core.utils.JavaneseCalendar
import com.example.core.utils.JavaneseDate
import com.example.core.utils.RamadhanCountdown
import com.example.ui.theme.IncomeEmerald
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.LiquidGlassBadge
import com.example.ui.theme.LiquidGlassCard
import com.example.ui.theme.LiquidGlassSegmentedTabs
import com.example.ui.theme.LpmqIsepMisbahFontFamily
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun TimeAndHijriCalendarSection(
    viewModel: HarmoniViewModel,
    bottomPadding: Dp,
    isTabVisibleProvider: () -> Boolean = { true }
) {
    val agenda by viewModel.agenda.collectAsStateWithLifecycle()
    val cs = MaterialTheme.colorScheme

    var now by remember { mutableStateOf(Calendar.getInstance()) }
    var calendarMode by remember { mutableIntStateOf(0) } // 0: Hijriah, 1: Masehi
    var hijriMonthOffset by remember { mutableIntStateOf(0) }
    var gregorianMonthOffset by remember { mutableIntStateOf(0) }
    var hijriAdjustment by remember { mutableIntStateOf(0) } // -1, 0, +1
    var selectedDateMillis by remember { mutableStateOf(Calendar.getInstance().timeInMillis) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(60_000L)
            if (isTabVisibleProvider()) {
                now = Calendar.getInstance()
            }
        }
    }

    val todayKey = remember(now.get(Calendar.DAY_OF_YEAR)) { Formatters.dayKey(now.timeInMillis) }
    val agendaCountByDay = remember(agenda) {
        agenda.groupingBy { Formatters.dayKey(it.dateMillis) }.eachCount()
    }
    val hijriNow = remember(now.get(Calendar.DAY_OF_YEAR), hijriAdjustment) {
        HijriCalendar.fromCalendar(now, hijriAdjustment)
    }
    val jawaNow = remember(now.get(Calendar.DAY_OF_YEAR), hijriAdjustment) {
        JavaneseCalendar.fromCalendar(now, hijriAdjustment)
    }
    val ramadhanCountdown = remember(now.timeInMillis / 60_000L, hijriAdjustment) {
        HijriCalendar.calculateRamadhanCountdown(now, hijriAdjustment)
    }
    val upcomingEvents = remember(now.get(Calendar.DAY_OF_YEAR), hijriAdjustment) {
        HijriCalendar.upcomingEvents(now, hijriAdjustment)
    }
    val upcomingWetons = remember(now.get(Calendar.DAY_OF_YEAR), hijriAdjustment) {
        JavaneseCalendar.upcomingSpecialWetons(now, hijriAdjustment)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = bottomPadding + 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Live Ramadhan Countdown Hero Card
        item {
            RamadhanCountdownHeroCard(
                countdown = ramadhanCountdown,
                hijriAdjustment = hijriAdjustment,
                onAdjustChange = { hijriAdjustment = it }
            )
        }

        // 2. Live Analog + Digital Clock (isolated 1-second tick so calendar never recomposes every second)
        item {
            LiveCalendarClockCard(
                hijriLabel = hijriNow.formatted,
                wetonLabel = "${jawaNow.weton} • Neptu ${jawaNow.neptu}",
                isTabVisibleProvider = isTabVisibleProvider
            )
        }

        // 3. Calendar mode switch (Hijriah / Masehi)
        item {
            LiquidGlassSegmentedTabs(
                tabs = listOf("Kalender Hijriah", "Kalender Masehi"),
                selectedIndex = calendarMode,
                onSelect = { calendarMode = it },
                tagPrefix = "calendar_mode"
            )
        }

        // 4. Interactive Dual Monthly Calendar
        item {
            if (calendarMode == 0) {
                HijriMonthCalendarCard(
                    hijriNow = hijriNow,
                    monthOffset = hijriMonthOffset,
                    hijriAdjustment = hijriAdjustment,
                    todayKey = todayKey,
                    selectedDayKey = Formatters.dayKey(selectedDateMillis),
                    agendaCountByDay = agendaCountByDay,
                    onPrevMonth = { hijriMonthOffset-- },
                    onNextMonth = { hijriMonthOffset++ },
                    onJumpToday = {
                        hijriMonthOffset = 0
                        selectedDateMillis = now.timeInMillis
                    },
                    onSelectDay = { selectedDateMillis = it }
                )
            } else {
                GregorianMonthCalendarCard(
                    monthOffset = gregorianMonthOffset,
                    hijriAdjustment = hijriAdjustment,
                    todayKey = todayKey,
                    selectedDayKey = Formatters.dayKey(selectedDateMillis),
                    agendaCountByDay = agendaCountByDay,
                    onPrevMonth = { gregorianMonthOffset-- },
                    onNextMonth = { gregorianMonthOffset++ },
                    onJumpToday = {
                        gregorianMonthOffset = 0
                        selectedDateMillis = now.timeInMillis
                    },
                    onSelectDay = { selectedDateMillis = it }
                )
            }
        }

        // 5. Selected Day Detail Card
        item {
            val selCal = remember(selectedDateMillis) {
                Calendar.getInstance().apply { timeInMillis = selectedDateMillis }
            }
            val selHijri = remember(selectedDateMillis, hijriAdjustment) {
                HijriCalendar.fromCalendar(selCal, hijriAdjustment)
            }
            val selJawa = remember(selectedDateMillis, hijriAdjustment) {
                JavaneseCalendar.fromCalendar(selCal, hijriAdjustment)
            }
            val selEvents = remember(selHijri) { HijriCalendar.eventsOn(selHijri) }
            val sunnahNote = remember(selHijri, selCal) { HijriCalendar.sunnahNoteFor(selHijri, selCal) }
            val selKey = Formatters.dayKey(selectedDateMillis)
            val selAgendaCount = agendaCountByDay[selKey] ?: 0

            LiquidGlassCard(modifier = Modifier.fillMaxWidth(), padding = 14.dp) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(cs.primary.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.CalendarMonth, contentDescription = null, tint = cs.primary)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = selHijri.formatted,
                            style = MaterialTheme.typography.titleMedium,
                            color = cs.primary
                        )
                        Text(
                            text = Formatters.fullIndonesianDate(selCal),
                            style = MaterialTheme.typography.bodySmall,
                            color = cs.onSurfaceVariant
                        )
                    }
                    if (selAgendaCount > 0) {
                        LiquidGlassBadge(text = "$selAgendaCount Agenda", color = cs.secondary)
                    }
                }

                Spacer(Modifier.height(10.dp))
                HorizontalDivider(color = cs.outlineVariant.copy(alpha = 0.35f))
                Spacer(Modifier.height(8.dp))

                // Kalender Jawa Detail Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Kalender Jawa • ${selJawa.formatted}",
                            style = MaterialTheme.typography.labelSmall,
                            color = cs.onSurfaceVariant
                        )
                        Text(
                            text = "Weton: ${selJawa.weton}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = cs.onSurface
                        )
                        Text(
                            text = "Neptu ${selJawa.neptu} (${selJawa.dayName} ${selJawa.dayNeptu} + ${selJawa.pasaran} ${selJawa.pasaranNeptu})",
                            style = MaterialTheme.typography.labelSmall,
                            color = cs.onSurfaceVariant
                        )
                    }
                    LiquidGlassBadge(text = selJawa.pasaran, color = cs.tertiary)
                }

                if (sunnahNote != null || selEvents.isNotEmpty()) {
                    Spacer(Modifier.height(10.dp))
                    HorizontalDivider(color = cs.outlineVariant.copy(alpha = 0.35f))
                    Spacer(Modifier.height(8.dp))
                    if (sunnahNote != null) {
                        LiquidGlassBadge(text = sunnahNote, color = IncomeEmerald)
                    }
                    selEvents.forEach { ev ->
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = ev.title,
                            style = MaterialTheme.typography.titleSmall,
                            color = cs.onSurface
                        )
                        Text(
                            text = ev.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = cs.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // 5b. Siklus Pasaran 5 Hari & Weton Istimewa
        item {
            val selectedDayCal = remember(selectedDateMillis) {
                Calendar.getInstance().apply { timeInMillis = selectedDateMillis }
            }
            val pasaranDays = remember(selectedDateMillis, hijriAdjustment) {
                JavaneseCalendar.nextPasaranDays(selectedDayCal, count = 5, hijriDayOffset = hijriAdjustment)
            }
            LiquidGlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("javanese_pasaran_card"),
                padding = 14.dp
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Siklus Pasaran Jawa",
                        style = MaterialTheme.typography.titleMedium,
                        color = cs.onSurface
                    )
                    LiquidGlassBadge(text = "5 Hari", color = cs.tertiary)
                }
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    pasaranDays.forEachIndexed { idx, (cal, jDate) ->
                        val isToday = Formatters.dayKey(cal.timeInMillis) == todayKey
                        val isSelected = idx == 0
                        val isKliwon = jDate.pasaran == "Kliwon"
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    when {
                                        isToday -> cs.primary
                                        isSelected -> cs.primary.copy(alpha = 0.16f)
                                        isKliwon -> cs.tertiary.copy(alpha = 0.14f)
                                        else -> cs.surface.copy(alpha = 0.55f)
                                    }
                                )
                                .border(
                                    width = if (isSelected && !isToday) 1.dp else 0.dp,
                                    color = if (isSelected && !isToday) cs.primary else Color.Transparent,
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable { selectedDateMillis = cal.timeInMillis }
                                .padding(vertical = 8.dp, horizontal = 2.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = jDate.dayName.take(3),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isToday) cs.onPrimary.copy(alpha = 0.85f) else cs.onSurfaceVariant,
                                maxLines = 1
                            )
                            Text(
                                text = "${cal.get(Calendar.DAY_OF_MONTH)}",
                                fontFamily = InterFontFamily,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isToday) cs.onPrimary else cs.onSurface
                            )
                            Text(
                                text = jDate.pasaran,
                                fontFamily = InterFontFamily,
                                fontSize = 10.sp,
                                fontWeight = if (isKliwon || isToday) FontWeight.SemiBold else FontWeight.Medium,
                                color = when {
                                    isToday -> cs.onPrimary
                                    isKliwon -> cs.tertiary
                                    else -> cs.primary
                                },
                                maxLines = 1
                            )
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                HorizontalDivider(color = cs.outlineVariant.copy(alpha = 0.30f))
                Spacer(Modifier.height(6.dp))
                upcomingWetons.forEachIndexed { idx, weton ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { selectedDateMillis = weton.targetCal.timeInMillis }
                            .padding(horizontal = 6.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = weton.title,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = cs.onSurface
                            )
                            Text(
                                text = "${Formatters.compactDate(weton.targetCal.timeInMillis)} • ${weton.jawaDate.formatted}",
                                style = MaterialTheme.typography.labelSmall,
                                color = cs.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        val label = when (weton.daysRemaining) {
                            0 -> "Hari ini"
                            1 -> "Besok"
                            else -> "${weton.daysRemaining} hari"
                        }
                        LiquidGlassBadge(
                            text = label,
                            color = if (weton.daysRemaining == 0) cs.tertiary else cs.secondary
                        )
                    }
                    if (idx < upcomingWetons.lastIndex) {
                        HorizontalDivider(color = cs.outlineVariant.copy(alpha = 0.22f))
                    }
                }
            }
        }

        // 6. Upcoming Islamic Holidays
        item {
            LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.Event, contentDescription = null, tint = cs.primary)
                    Text(
                        text = "Hari Besar & Momen Islam",
                        style = MaterialTheme.typography.titleMedium,
                        color = cs.onSurface
                    )
                }
                Spacer(Modifier.height(8.dp))
                upcomingEvents.forEachIndexed { idx, upcoming ->
                    val isRamadhanEvent = upcoming.event.id == "ramadhan_1"
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (isRamadhanEvent) cs.primary.copy(alpha = 0.10f)
                                else Color.Transparent
                            )
                            .clickable {
                                selectedDateMillis = upcoming.targetCal.timeInMillis
                            }
                            .padding(horizontal = 8.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = upcoming.event.title,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (isRamadhanEvent || upcoming.event.isMajor) FontWeight.SemiBold else FontWeight.Normal,
                                color = if (isRamadhanEvent) cs.primary else cs.onSurface
                            )
                            Text(
                                text = "${upcoming.targetHijri.formatted} • Est. ${Formatters.compactDate(upcoming.targetCal.timeInMillis)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = cs.onSurfaceVariant
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        val badgeLabel = when (upcoming.daysRemaining) {
                            0 -> "Hari ini"
                            1 -> "Besok"
                            else -> "${upcoming.daysRemaining} hari"
                        }
                        LiquidGlassBadge(
                            text = badgeLabel,
                            color = if (isRamadhanEvent) cs.primary else if (upcoming.daysRemaining <= 14) IncomeEmerald else cs.secondary
                        )
                    }
                    if (idx < upcomingEvents.lastIndex) {
                        HorizontalDivider(color = cs.outlineVariant.copy(alpha = 0.28f))
                    }
                }
            }
        }

        // 7. Customizable World Clock
        item {
            WorldClockCard(viewModel = viewModel, now = now)
        }
    }
}

@Composable
private fun LiveCalendarClockCard(
    hijriLabel: String,
    wetonLabel: String,
    isTabVisibleProvider: () -> Boolean = { true }
) {
    val cs = MaterialTheme.colorScheme
    var tickNow by remember { mutableStateOf(Calendar.getInstance()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(1000L)
            if (isTabVisibleProvider()) {
                tickNow = Calendar.getInstance()
            }
        }
    }
    val dateLabel = remember(tickNow.get(Calendar.DAY_OF_YEAR), tickNow.get(Calendar.YEAR)) {
        Formatters.fullIndonesianDate(tickNow)
    }

    LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            val h = tickNow.get(Calendar.HOUR)
            val m = tickNow.get(Calendar.MINUTE)
            val s = tickNow.get(Calendar.SECOND)
            Canvas(modifier = Modifier.size(84.dp)) {
                val center = Offset(size.width / 2f, size.height / 2f)
                val r = size.minDimension / 2f - 4.dp.toPx()
                drawCircle(color = cs.primary.copy(alpha = 0.12f), radius = r, center = center)
                drawCircle(color = cs.primary.copy(alpha = 0.4f), radius = r, center = center, style = Stroke(2.dp.toPx()))
                for (i in 0 until 12) {
                    val ang = (i * 30.0 - 90.0) * PI / 180.0
                    val p1 = Offset(center.x + (cos(ang) * r * 0.80f).toFloat(), center.y + (sin(ang) * r * 0.80f).toFloat())
                    val p2 = Offset(center.x + (cos(ang) * r * 0.92f).toFloat(), center.y + (sin(ang) * r * 0.92f).toFloat())
                    drawLine(color = cs.onSurface.copy(alpha = 0.55f), start = p1, end = p2, strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round)
                }
                val hAng = ((h * 30 + m * 0.5) - 90.0) * PI / 180.0
                drawLine(cs.onSurface, center, Offset(center.x + (cos(hAng) * r * 0.48f).toFloat(), center.y + (sin(hAng) * r * 0.48f).toFloat()), 3.5.dp.toPx(), StrokeCap.Round)
                val mAng = ((m * 6 + s * 0.1) - 90.0) * PI / 180.0
                drawLine(cs.onSurface, center, Offset(center.x + (cos(mAng) * r * 0.68f).toFloat(), center.y + (sin(mAng) * r * 0.68f).toFloat()), 2.5.dp.toPx(), StrokeCap.Round)
                val sAng = ((s * 6) - 90.0) * PI / 180.0
                drawLine(cs.primary, center, Offset(center.x + (cos(sAng) * r * 0.78f).toFloat(), center.y + (sin(sAng) * r * 0.78f).toFloat()), 1.5.dp.toPx(), StrokeCap.Round)
                drawCircle(color = cs.primary, radius = 3.5.dp.toPx(), center = center)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = Formatters.clockTimeWithSec(tickNow),
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 26.sp,
                    color = cs.onSurface
                )
                Text(
                    text = dateLabel,
                    style = MaterialTheme.typography.bodyMedium,
                    color = cs.onSurfaceVariant
                )
                Spacer(Modifier.height(6.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LiquidGlassBadge(text = hijriLabel, color = cs.primary)
                }
                Spacer(Modifier.height(4.dp))
                LiquidGlassBadge(
                    text = wetonLabel,
                    color = cs.tertiary
                )
            }
        }
    }
}

@Composable
private fun RamadhanCountdownHeroCard(
    countdown: RamadhanCountdown,
    hijriAdjustment: Int,
    onAdjustChange: (Int) -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val estDate = remember(countdown.targetCal.timeInMillis) {
        Formatters.fullIndonesianDate(countdown.targetCal)
    }

    LiquidGlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("ramadhan_countdown_card"),
        padding = 0.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            cs.primary.copy(alpha = 0.22f),
                            cs.secondary.copy(alpha = 0.14f),
                            cs.tertiary.copy(alpha = 0.10f)
                        )
                    )
                )
                .padding(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(cs.primary.copy(alpha = 0.18f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Rounded.NightsStay,
                                contentDescription = null,
                                tint = cs.primary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Column {
                            Text(
                                text = if (countdown.isRamadhan) {
                                    "Ramadhan ${countdown.targetHijriYear - 1} H"
                                } else {
                                    "Menuju Ramadhan ${countdown.targetHijriYear} H"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = cs.onSurface
                            )
                            Text(
                                text = if (countdown.isRamadhan) {
                                    "Hari ke-${countdown.currentRamadhanDay} dari 30 • ${countdown.daysUntilEid} hari menuju Idul Fitri"
                                } else {
                                    "Est. $estDate"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = cs.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Text(
                        text = if (countdown.isRamadhan) "رَمَضَانُ" else "مَرْحَبًا",
                        fontFamily = LpmqIsepMisbahFontFamily,
                        fontSize = 20.sp,
                        color = cs.primary
                    )
                }

                // Live countdown tiles
                if (!countdown.isRamadhan) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CountdownUnitTile("${countdown.days}", "Hari", Modifier.weight(1f))
                        CountdownUnitTile(countdown.hours.toString().padStart(2, '0'), "Jam", Modifier.weight(1f))
                        CountdownUnitTile(countdown.minutes.toString().padStart(2, '0'), "Menit", Modifier.weight(1f))
                        CountdownUnitTile(countdown.seconds.toString().padStart(2, '0'), "Detik", Modifier.weight(1f))
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CountdownUnitTile("${countdown.currentRamadhanDay}", "Hari Ke-", Modifier.weight(1f))
                        CountdownUnitTile("${(30 - countdown.currentRamadhanDay).coerceAtLeast(0)}", "Sisa Hari", Modifier.weight(1f))
                        CountdownUnitTile("${countdown.daysUntilEid}", "Ke Syawal", Modifier.weight(1f))
                    }
                }

                LinearProgressIndicator(
                    progress = { countdown.progressToTarget },
                    color = cs.primary,
                    trackColor = cs.surface.copy(alpha = 0.5f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(CircleShape)
                )

                // Subtle Kemenag rukyat adjustment row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Koreksi hisab (±1 hr)",
                        style = MaterialTheme.typography.labelSmall,
                        color = cs.onSurfaceVariant
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(-1 to "-1", 0 to "0", 1 to "+1").forEach { (offset, label) ->
                            FilterChip(
                                selected = hijriAdjustment == offset,
                                onClick = { onAdjustChange(offset) },
                                label = { Text(label, maxLines = 1) },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("hijri_adjust_${offset + 1}")
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CountdownUnitTile(value: String, label: String, modifier: Modifier = Modifier) {
    val cs = MaterialTheme.colorScheme
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(cs.surface.copy(alpha = 0.72f))
            .border(1.dp, cs.primary.copy(alpha = 0.16f), RoundedCornerShape(14.dp))
            .padding(vertical = 10.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 22.sp,
            color = cs.primary
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = cs.onSurfaceVariant
        )
    }
}

@Composable
private fun HijriMonthCalendarCard(
    hijriNow: HijriDate,
    monthOffset: Int,
    hijriAdjustment: Int,
    todayKey: String,
    selectedDayKey: String,
    agendaCountByDay: Map<String, Int>,
    onPrevMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onJumpToday: () -> Unit,
    onSelectDay: (Long) -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val totalMonths = hijriNow.year * 12 + (hijriNow.month - 1) + monthOffset
    val displayYear = totalMonths / 12
    val displayMonth = (totalMonths % 12) + 1
    val daysInMonth = HijriCalendar.daysInMonth(displayYear, displayMonth)
    val firstDayCal = remember(displayYear, displayMonth, hijriAdjustment) {
        HijriCalendar.toCalendar(HijriDate(1, displayMonth, displayYear), hijriAdjustment)
    }
    val lastDayCal = remember(displayYear, displayMonth, daysInMonth, hijriAdjustment) {
        HijriCalendar.toCalendar(HijriDate(daysInMonth, displayMonth, displayYear), hijriAdjustment)
    }
    val firstDayOfWeek = firstDayCal.get(Calendar.DAY_OF_WEEK) - 1 // 0 = Sun
    val dayHeaders = listOf("Min", "Sen", "Sel", "Rab", "Kam", "Jum", "Sab")
    val masehiRangeLabel = remember(firstDayCal.timeInMillis, lastDayCal.timeInMillis) {
        val fmt = SimpleDateFormat("MMM yyyy", Locale.forLanguageTag("id-ID"))
        val start = fmt.format(firstDayCal.time)
        val end = fmt.format(lastDayCal.time)
        if (start == end) start else "$start – $end"
    }

    LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onPrevMonth, modifier = Modifier.testTag("hijri_prev_month")) {
                Icon(Icons.Rounded.ChevronLeft, contentDescription = "Bulan Hijriyah sebelumnya")
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                Text(
                    text = "${HijriCalendar.monthNames[displayMonth - 1]} $displayYear H",
                    style = MaterialTheme.typography.titleLarge,
                    color = if (displayMonth == 9) cs.primary else cs.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = masehiRangeLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = cs.onSurfaceVariant
                )
            }
            IconButton(onClick = onNextMonth, modifier = Modifier.testTag("hijri_next_month")) {
                Icon(Icons.Rounded.ChevronRight, contentDescription = "Bulan Hijriyah berikutnya")
            }
        }
        if (monthOffset != 0) {
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                TextButton(onClick = onJumpToday, modifier = Modifier.heightIn(min = 48.dp)) {
                    Icon(Icons.Rounded.Today, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Kembali ke Hari Ini")
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            dayHeaders.forEach { d ->
                Text(
                    text = d,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (d == "Min" || d == "Jum") cs.primary else cs.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        val totalCells = firstDayOfWeek + daysInMonth
        val weeks = (totalCells + 6) / 7
        for (w in 0 until weeks) {
            Row(modifier = Modifier.fillMaxWidth()) {
                for (c in 0 until 7) {
                    val dayNum = (w * 7 + c) - firstDayOfWeek + 1
                    if (dayNum in 1..daysInMonth) {
                        val hDate = HijriDate(dayNum, displayMonth, displayYear)
                        val gCal = remember(displayYear, displayMonth, dayNum, hijriAdjustment) {
                            HijriCalendar.toCalendar(hDate, hijriAdjustment)
                        }
                        val key = Formatters.dayKey(gCal.timeInMillis)
                        val jDate = remember(gCal.timeInMillis, hijriAdjustment) {
                            JavaneseCalendar.fromCalendar(gCal, hijriAdjustment)
                        }
                        val isToday = key == todayKey
                        val isSelected = key == selectedDayKey
                        val hasAgenda = (agendaCountByDay[key] ?: 0) > 0
                        val hasEvent = HijriCalendar.eventsOn(hDate).isNotEmpty()
                        val isAyyamulBidh = dayNum in 13..15 && displayMonth != 9

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(0.80f)
                                .padding(1.5.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    when {
                                        isToday -> cs.primary
                                        isSelected -> cs.primary.copy(alpha = 0.16f)
                                        hasEvent -> cs.tertiary.copy(alpha = 0.12f)
                                        else -> Color.Transparent
                                    }
                                )
                                .border(
                                    width = if (isSelected && !isToday) 1.dp else 0.dp,
                                    color = if (isSelected && !isToday) cs.primary else Color.Transparent,
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .clickable { onSelectDay(gCal.timeInMillis) },
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(0.dp)
                            ) {
                                Text(
                                    text = "$dayNum",
                                    fontFamily = InterFontFamily,
                                    fontSize = 12.sp,
                                    lineHeight = 13.sp,
                                    fontWeight = if (isToday || hasEvent) FontWeight.Bold else FontWeight.Medium,
                                    color = when {
                                        isToday -> cs.onPrimary
                                        hasEvent -> cs.tertiary
                                        else -> cs.onSurface
                                    }
                                )
                                Text(
                                    text = "${gCal.get(Calendar.DAY_OF_MONTH)} ${jDate.pasaranShort}",
                                    fontFamily = InterFontFamily,
                                    fontSize = 8.sp,
                                    lineHeight = 10.sp,
                                    maxLines = 1,
                                    color = when {
                                        isToday -> cs.onPrimary.copy(alpha = 0.85f)
                                        jDate.pasaran == "Kliwon" -> cs.tertiary
                                        else -> cs.onSurfaceVariant
                                    }
                                )
                                if (hasAgenda || hasEvent || isAyyamulBidh) {
                                    Row(
                                        modifier = Modifier.padding(top = 1.dp),
                                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        if (hasEvent) {
                                            Box(
                                                modifier = Modifier
                                                    .size(4.dp)
                                                    .clip(CircleShape)
                                                    .background(if (isToday) cs.onPrimary else cs.tertiary)
                                            )
                                        }
                                        if (isAyyamulBidh) {
                                            Box(
                                                modifier = Modifier
                                                    .size(4.dp)
                                                    .clip(CircleShape)
                                                    .background(if (isToday) cs.onPrimary else IncomeEmerald)
                                            )
                                        }
                                        if (hasAgenda) {
                                            Box(
                                                modifier = Modifier
                                                    .size(4.dp)
                                                    .clip(CircleShape)
                                                    .background(if (isToday) cs.onPrimary else cs.primary)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CalendarLegendDot(color = cs.tertiary, label = "Hari Besar")
            CalendarLegendDot(color = IncomeEmerald, label = "Ayyamul Bidh")
            CalendarLegendDot(color = cs.primary, label = "Agenda")
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = "Pasaran: Lg Legi • Ph Pahing • Pn Pon • Wg Wage • Kl Kliwon",
            style = MaterialTheme.typography.labelSmall,
            color = cs.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun GregorianMonthCalendarCard(
    monthOffset: Int,
    hijriAdjustment: Int,
    todayKey: String,
    selectedDayKey: String,
    agendaCountByDay: Map<String, Int>,
    onPrevMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onJumpToday: () -> Unit,
    onSelectDay: (Long) -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val displayCal = remember(monthOffset) {
        Calendar.getInstance().apply {
            set(Calendar.DAY_OF_MONTH, 1)
            add(Calendar.MONTH, monthOffset)
        }
    }
    val daysInMonth = displayCal.getActualMaximum(Calendar.DAY_OF_MONTH)
    val firstDayOfWeek = displayCal.get(Calendar.DAY_OF_WEEK) - 1
    val dayHeaders = listOf("Min", "Sen", "Sel", "Rab", "Kam", "Jum", "Sab")

    LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onPrevMonth) {
                Icon(Icons.Rounded.ChevronLeft, contentDescription = "Bulan lalu")
            }
            Text(
                text = Formatters.monthYear(displayCal),
                style = MaterialTheme.typography.titleLarge,
                color = cs.onSurface
            )
            IconButton(onClick = onNextMonth) {
                Icon(Icons.Rounded.ChevronRight, contentDescription = "Bulan depan")
            }
        }
        if (monthOffset != 0) {
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                TextButton(onClick = onJumpToday, modifier = Modifier.heightIn(min = 48.dp)) {
                    Icon(Icons.Rounded.Today, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Kembali ke Hari Ini")
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            dayHeaders.forEach { d ->
                Text(
                    text = d,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (d == "Min" || d == "Jum") cs.primary else cs.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        val totalCells = firstDayOfWeek + daysInMonth
        val weeks = (totalCells + 6) / 7
        for (w in 0 until weeks) {
            Row(modifier = Modifier.fillMaxWidth()) {
                for (c in 0 until 7) {
                    val dayNum = (w * 7 + c) - firstDayOfWeek + 1
                    if (dayNum in 1..daysInMonth) {
                        val cellCal = (displayCal.clone() as Calendar).apply {
                            set(Calendar.DAY_OF_MONTH, dayNum)
                        }
                        val cellHijri = remember(cellCal.timeInMillis, hijriAdjustment) {
                            HijriCalendar.fromCalendar(cellCal, hijriAdjustment)
                        }
                        val cellJawa = remember(cellCal.timeInMillis, hijriAdjustment) {
                            JavaneseCalendar.fromCalendar(cellCal, hijriAdjustment)
                        }
                        val key = Formatters.dayKey(cellCal.timeInMillis)
                        val isToday = key == todayKey
                        val isSelected = key == selectedDayKey
                        val hasAgenda = (agendaCountByDay[key] ?: 0) > 0
                        val hasEvent = HijriCalendar.eventsOn(cellHijri).isNotEmpty()
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(0.80f)
                                .padding(1.5.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    when {
                                        isToday -> cs.primary
                                        isSelected -> cs.primary.copy(alpha = 0.16f)
                                        hasEvent -> cs.tertiary.copy(alpha = 0.12f)
                                        else -> Color.Transparent
                                    }
                                )
                                .border(
                                    width = if (isSelected && !isToday) 1.dp else 0.dp,
                                    color = if (isSelected && !isToday) cs.primary else Color.Transparent,
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .clickable { onSelectDay(cellCal.timeInMillis) },
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(0.dp)
                            ) {
                                Text(
                                    text = "$dayNum",
                                    fontFamily = InterFontFamily,
                                    fontSize = 12.sp,
                                    lineHeight = 13.sp,
                                    fontWeight = if (isToday) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isToday) cs.onPrimary else cs.onSurface
                                )
                                Text(
                                    text = "${cellHijri.day} ${cellJawa.pasaranShort}",
                                    fontFamily = InterFontFamily,
                                    fontSize = 8.sp,
                                    lineHeight = 10.sp,
                                    maxLines = 1,
                                    color = when {
                                        isToday -> cs.onPrimary.copy(alpha = 0.85f)
                                        cellJawa.pasaran == "Kliwon" -> cs.tertiary
                                        else -> cs.primary.copy(alpha = 0.85f)
                                    }
                                )
                                if (hasAgenda || hasEvent) {
                                    Box(
                                        modifier = Modifier
                                            .padding(top = 1.dp)
                                            .size(4.dp)
                                            .clip(CircleShape)
                                            .background(if (isToday) cs.onPrimary else if (hasEvent) cs.tertiary else cs.primary)
                                    )
                                }
                            }
                        }
                    } else {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Pasaran: Lg Legi • Ph Pahing • Pn Pon • Wg Wage • Kl Kliwon",
            style = MaterialTheme.typography.labelSmall,
            color = cs.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun CalendarLegendDot(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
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
