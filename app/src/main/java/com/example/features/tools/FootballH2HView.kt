package com.example.features.tools

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.sports.BroadcastChannel
import com.example.core.sports.FootballEngine
import com.example.core.sports.FootballMatch
import com.example.core.sports.H2HMatchItem
import com.example.core.sports.HeadToHeadData
import com.example.core.sports.TeamRecentMatch
import com.example.ui.theme.ExpenseRose
import com.example.ui.theme.IncomeEmerald
import com.example.ui.theme.LiquidGlassBadge
import com.example.ui.theme.LiquidGlassCard
import com.example.ui.theme.WarningAmber
import java.util.Locale

private fun broadcastAccentColor(channel: BroadcastChannel): Color {
    val name = channel.name.lowercase(Locale.US)
    return when {
        name.contains("vidio") -> Color(0xFFE11D48)
        name.contains("indosiar") -> Color(0xFF0EA5E9)
        name.contains("sctv") || name.contains("moji") -> Color(0xFF2563EB)
        name.contains("vision+") -> Color(0xFFF59E0B)
        name.contains("bein") -> Color(0xFF7C3AED)
        name.contains("rcti") || name.contains("inews") -> Color(0xFF10B981)
        else -> Color(0xFF64748B)
    }
}

/**
 * Compact inline TV / Streaming broadcast strip used on match cards and the compact Match Summary tab.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BroadcastChannelsStrip(
    broadcasts: List<BroadcastChannel>,
    compact: Boolean = false,
    modifier: Modifier = Modifier
) {
    if (broadcasts.isEmpty()) return
    val cs = MaterialTheme.colorScheme

    if (compact) {
        // Ultra-compact single-line label for match list cards
        val idChannels = broadcasts.filter { it.isIndonesian }.ifEmpty { broadcasts }
        val summaryText = idChannels.take(2).joinToString(" • ") { it.name }
        Row(
            modifier = modifier,
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Tv,
                contentDescription = "Siaran TV",
                tint = cs.primary.copy(alpha = 0.85f),
                modifier = Modifier.size(12.dp)
            )
            Text(
                text = summaryText,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = cs.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    } else {
        // Full chips row for Match Detail Summary
        FlowRow(
            modifier = modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            broadcasts.take(5).forEach { ch ->
                val accent = broadcastAccentColor(ch)
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(accent.copy(alpha = 0.14f))
                        .border(0.75.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 7.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = when (ch.type) {
                            "Streaming" -> Icons.Rounded.LiveTv
                            "TV" -> Icons.Rounded.Tv
                            else -> Icons.Rounded.Public
                        },
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = ch.name,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                        fontWeight = FontWeight.Bold,
                        color = cs.onSurface,
                        maxLines = 1
                    )
                    if (ch.isIndonesian) {
                        Text(
                            text = if (ch.type == "Streaming") "OTT" else "TV",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                            fontWeight = FontWeight.SemiBold,
                            color = accent
                        )
                    }
                }
            }
        }
    }
}

/**
 * FotMob-inspired Head-to-Head historical statistics comparison tab.
 */
@Composable
fun MatchHeadToHeadSection(
    match: FootballMatch,
    h2h: HeadToHeadData?
) {
    val cs = MaterialTheme.colorScheme
    if (h2h == null || (h2h.totalMatches == 0 && h2h.homeForm.isEmpty() && h2h.awayForm.isEmpty())) {
        LiquidGlassCard(modifier = Modifier.fillMaxWidth(), padding = 18.dp) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.History,
                    contentDescription = null,
                    tint = cs.onSurfaceVariant,
                    modifier = Modifier.size(28.dp)
                )
                Text(
                    text = "Data Head-to-Head belum tersedia",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = cs.onSurface,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "ESPN belum menyediakan riwayat pertemuan langsung untuk pasangan klub ini.",
                    style = MaterialTheme.typography.bodySmall,
                    color = cs.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("football_h2h_section"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // 1) Overall H2H Record Bar
        if (h2h.totalMatches > 0) {
            LiquidGlassCard(modifier = Modifier.fillMaxWidth(), padding = 12.dp) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Head-to-Head",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = cs.onSurface
                        )
                        LiquidGlassBadge(
                            text = "${h2h.totalMatches} pertemuan",
                            color = cs.primary
                        )
                    }

                    if (h2h.headline.isNotBlank()) {
                        Text(
                            text = h2h.headline,
                            style = MaterialTheme.typography.labelSmall,
                            color = cs.onSurfaceVariant
                        )
                    }

                    // Numbers row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        H2HCountBlock(
                            count = h2h.homeWins,
                            label = match.home.shortName,
                            color = IncomeEmerald,
                            alignment = Alignment.Start,
                            modifier = Modifier.weight(1f)
                        )
                        H2HCountBlock(
                            count = h2h.draws,
                            label = "Seri",
                            color = WarningAmber,
                            alignment = Alignment.CenterHorizontally,
                            modifier = Modifier.width(68.dp)
                        )
                        H2HCountBlock(
                            count = h2h.awayWins,
                            label = match.away.shortName,
                            color = cs.secondary,
                            alignment = Alignment.End,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Segmented win/draw/win bar
                    val totalF = h2h.totalMatches.toFloat().coerceAtLeast(1f)
                    val hWeight = (h2h.homeWins / totalF).coerceAtLeast(if (h2h.homeWins > 0) 0.06f else 0f)
                    val dWeight = (h2h.draws / totalF).coerceAtLeast(if (h2h.draws > 0) 0.06f else 0f)
                    val aWeight = (h2h.awayWins / totalF).coerceAtLeast(if (h2h.awayWins > 0) 0.06f else 0f)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(CircleShape)
                            .background(cs.onSurface.copy(alpha = 0.08f)),
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        if (hWeight > 0f) {
                            Box(
                                modifier = Modifier
                                    .weight(hWeight)
                                    .fillMaxHeight()
                                    .background(IncomeEmerald)
                            )
                        }
                        if (dWeight > 0f) {
                            Box(
                                modifier = Modifier
                                    .weight(dWeight)
                                    .fillMaxHeight()
                                    .background(WarningAmber)
                            )
                        }
                        if (aWeight > 0f) {
                            Box(
                                modifier = Modifier
                                    .weight(aWeight)
                                    .fillMaxHeight()
                                    .background(cs.secondary)
                            )
                        }
                    }

                    HorizontalDivider(color = cs.outlineVariant.copy(alpha = 0.28f))

                    // Comparative stats
                    val avgHome = h2h.homeGoals.toFloat() / totalF
                    val avgAway = h2h.awayGoals.toFloat() / totalF
                    H2HComparisonStat(
                        label = "Total Gol",
                        homeText = h2h.homeGoals.toString(),
                        awayText = h2h.awayGoals.toString(),
                        homeValue = h2h.homeGoals.toFloat(),
                        awayValue = h2h.awayGoals.toFloat()
                    )
                    H2HComparisonStat(
                        label = "Rata-rata Gol / Laga",
                        homeText = String.format(Locale.US, "%.1f", avgHome),
                        awayText = String.format(Locale.US, "%.1f", avgAway),
                        homeValue = avgHome,
                        awayValue = avgAway
                    )
                    H2HComparisonStat(
                        label = "Clean Sheet H2H",
                        homeText = h2h.homeCleanSheets.toString(),
                        awayText = h2h.awayCleanSheets.toString(),
                        homeValue = h2h.homeCleanSheets.toFloat(),
                        awayValue = h2h.awayCleanSheets.toFloat()
                    )
                }
            }
        }

        // 2) Form 5 Laga Terakhir & Rekor Musim
        if (h2h.homeForm.isNotEmpty() || h2h.awayForm.isNotEmpty() || h2h.homeRecord.isNotBlank() || h2h.awayRecord.isNotBlank()) {
            LiquidGlassCard(modifier = Modifier.fillMaxWidth(), padding = 12.dp) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Performa Terkini",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = cs.onSurface
                    )
                    TeamFormRow(
                        teamName = match.home.shortName,
                        record = h2h.homeRecord,
                        form = h2h.homeForm
                    )
                    HorizontalDivider(color = cs.outlineVariant.copy(alpha = 0.22f))
                    TeamFormRow(
                        teamName = match.away.shortName,
                        record = h2h.awayRecord,
                        form = h2h.awayForm
                    )
                }
            }
        }

        // 3) Past direct meetings list
        if (h2h.pastMatches.isNotEmpty()) {
            LiquidGlassCard(modifier = Modifier.fillMaxWidth(), padding = 12.dp) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Riwayat Pertemuan Terakhir",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = cs.onSurface
                    )
                    h2h.pastMatches.forEachIndexed { idx, item ->
                        H2HPastMatchRow(item)
                        if (idx < h2h.pastMatches.lastIndex) {
                            HorizontalDivider(color = cs.outlineVariant.copy(alpha = 0.2f))
                        }
                    }
                }
            }
        }

        // 4) Last 5 Games switcher per team
        if (h2h.homeRecentMatches.isNotEmpty() || h2h.awayRecentMatches.isNotEmpty()) {
            var recentSide by remember { mutableIntStateOf(0) }
            val activeList = if (recentSide == 0) h2h.homeRecentMatches else h2h.awayRecentMatches
            LiquidGlassCard(modifier = Modifier.fillMaxWidth(), padding = 12.dp) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "5 Laga Terakhir Tim",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = cs.onSurface
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FilterChip(
                            selected = recentSide == 0,
                            onClick = { recentSide = 0 },
                            label = { Text(match.home.shortName, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            modifier = Modifier.weight(1f).testTag("h2h_recent_home")
                        )
                        FilterChip(
                            selected = recentSide == 1,
                            onClick = { recentSide = 1 },
                            label = { Text(match.away.shortName, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            modifier = Modifier.weight(1f).testTag("h2h_recent_away")
                        )
                    }
                    if (activeList.isEmpty()) {
                        Text(
                            text = "Belum ada riwayat laga terbaru.",
                            style = MaterialTheme.typography.bodySmall,
                            color = cs.onSurfaceVariant
                        )
                    } else {
                        activeList.forEachIndexed { idx, rm ->
                            RecentMatchCompactRow(rm)
                            if (idx < activeList.lastIndex) {
                                HorizontalDivider(color = cs.outlineVariant.copy(alpha = 0.18f))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun H2HCountBlock(
    count: Int,
    label: String,
    color: Color,
    alignment: Alignment.Horizontal,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, horizontalAlignment = alignment) {
        Text(
            text = count.toString(),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.ExtraBold,
            color = color
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun H2HComparisonStat(
    label: String,
    homeText: String,
    awayText: String,
    homeValue: Float,
    awayValue: Float
) {
    val cs = MaterialTheme.colorScheme
    val total = (homeValue + awayValue).let { if (it <= 0f) 1f else it }
    val hFrac = (homeValue / total).coerceIn(0.05f, 0.95f)
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(homeText, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = IncomeEmerald)
            Text(label, style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
            Text(awayText, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = cs.secondary)
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(5.dp)
                .clip(CircleShape)
                .background(cs.onSurface.copy(alpha = 0.08f))
        ) {
            Box(
                modifier = Modifier
                    .weight(hFrac)
                    .fillMaxHeight()
                    .background(IncomeEmerald)
            )
            Box(
                modifier = Modifier
                    .weight(1f - hFrac)
                    .fillMaxHeight()
                    .background(cs.secondary.copy(alpha = 0.8f))
            )
        }
    }
}

@Composable
private fun TeamFormRow(
    teamName: String,
    record: String,
    form: List<String>
) {
    val cs = MaterialTheme.colorScheme
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = teamName,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = cs.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (record.isNotBlank()) {
                Text(
                    text = "Rekor: $record",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = cs.onSurfaceVariant
                )
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            form.forEach { code ->
                val (bg, label) = when (code) {
                    "W" -> IncomeEmerald to "M"
                    "L" -> ExpenseRose to "K"
                    else -> WarningAmber to "S"
                }
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(bg),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
private fun H2HPastMatchRow(item: H2HMatchItem) {
    val cs = MaterialTheme.colorScheme
    val dotColor = when (item.winnerSide) {
        1 -> IncomeEmerald
        -1 -> cs.secondary
        else -> WarningAmber
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = if (item.dateMillis > 0L) FootballEngine.formatShortDateLocal(item.dateMillis) else "-",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = cs.onSurfaceVariant
            )
            Text(
                text = item.competition,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = cs.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
            Text(
                text = item.homeName,
                style = MaterialTheme.typography.bodySmall,
                color = cs.onSurface,
                textAlign = TextAlign.End,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(cs.onSurface.copy(alpha = 0.08f))
                    .padding(horizontal = 7.dp, vertical = 2.dp)
            ) {
                Text(
                    text = "${item.homeScore} - ${item.awayScore}",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = cs.onSurface
                )
            }
            Text(
                text = item.awayName,
                style = MaterialTheme.typography.bodySmall,
                color = cs.onSurface,
                textAlign = TextAlign.Start,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun RecentMatchCompactRow(rm: TeamRecentMatch) {
    val cs = MaterialTheme.colorScheme
    val (bg, label) = when (rm.result) {
        "W" -> IncomeEmerald to "M"
        "L" -> ExpenseRose to "K"
        else -> WarningAmber to "S"
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(20.dp)
                .clip(RoundedCornerShape(5.dp))
                .background(bg),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "${if (rm.isHome) "vs" else "@"} ${rm.opponent}",
                style = MaterialTheme.typography.bodySmall,
                color = cs.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            val meta = buildString {
                if (rm.dateMillis > 0L) append(FootballEngine.formatShortDateLocal(rm.dateMillis))
                if (rm.competition.isNotBlank()) {
                    if (isNotEmpty()) append(" • ")
                    append(rm.competition)
                }
            }
            if (meta.isNotBlank()) {
                Text(
                    text = meta,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = cs.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Text(
            text = rm.scoreText,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = cs.onSurface
        )
    }
}
