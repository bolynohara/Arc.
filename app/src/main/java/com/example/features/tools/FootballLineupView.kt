package com.example.features.tools

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.sports.LineupPlayer
import com.example.core.sports.TeamLineup
import com.example.ui.theme.ExpenseRose
import com.example.ui.theme.IncomeEmerald
import com.example.ui.theme.LiquidGlassBadge
import com.example.ui.theme.WarningAmber
import java.util.Locale
import kotlin.math.roundToInt

private fun ratingColor(rating: Double): Color = when {
    rating >= 8.0 -> Color(0xFF0EA5E9) // Elite Cyan/Blue (FotMob style)
    rating >= 7.0 -> Color(0xFF10B981) // Good Emerald
    rating >= 6.0 -> Color(0xFFF59E0B) // Average Amber
    else -> Color(0xFFEF4444)          // Low Rose
}

private fun parseTeamColor(hex: String, fallback: Color): Color {
    if (hex.isBlank()) return fallback
    return runCatching {
        Color(android.graphics.Color.parseColor("#${hex.removePrefix("#")}"))
    }.getOrDefault(fallback)
}

/**
 * Splits a team's starting 11 into tactical rows from GK (index 0) -> FWD (last index)
 * matching any standard formation string like "4-3-3", "4-2-3-1", "3-4-2-1", "3-5-2".
 */
private fun buildFormationRows(lineup: TeamLineup): List<List<LineupPlayer>> {
    val starters = lineup.starters
    if (starters.isEmpty()) return emptyList()

    val parsedLines = lineup.formation
        .split("-")
        .mapNotNull { it.trim().toIntOrNull() }
        .filter { it in 1..6 }

    val rowSizes = if (parsedLines.isNotEmpty() && parsedLines.sum() + 1 <= starters.size + 1) {
        listOf(1) + parsedLines
    } else {
        // Fallback tactical split: 1 GK + remainder in 3 balanced rows
        val outfield = (starters.size - 1).coerceAtLeast(0)
        when (outfield) {
            10 -> listOf(1, 4, 3, 3)
            9 -> listOf(1, 4, 3, 2)
            8 -> listOf(1, 3, 3, 2)
            else -> listOf(1, outfield.coerceAtLeast(1))
        }
    }

    val rows = ArrayList<List<LineupPlayer>>(rowSizes.size)
    var cursor = 0
    for (count in rowSizes) {
        if (cursor >= starters.size) break
        val end = (cursor + count).coerceAtMost(starters.size)
        rows.add(starters.subList(cursor, end))
        cursor = end
    }
    if (cursor < starters.size) {
        val last = rows.lastOrNull().orEmpty() + starters.subList(cursor, starters.size)
        if (rows.isEmpty()) rows.add(last) else rows[rows.lastIndex] = last
    }
    return rows
}

@Composable
fun MatchLineupSection(
    homeLineup: TeamLineup?,
    awayLineup: TeamLineup?,
    isFinished: Boolean,
    isLive: Boolean
) {
    val cs = MaterialTheme.colorScheme
    if (homeLineup == null && awayLineup == null) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "Susunan pemain belum tersedia",
                style = MaterialTheme.typography.titleSmall,
                color = cs.onSurface
            )
            Text(
                text = "Lineup resmi biasanya dirilis sekitar 1 jam sebelum kick-off pertandingan.",
                style = MaterialTheme.typography.bodySmall,
                color = cs.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
        return
    }

    var selectedSide by remember { mutableIntStateOf(0) } // 0 Home, 1 Away
    var selectedPlayer by remember { mutableStateOf<Pair<LineupPlayer, Color>?>(null) }

    val activeLineup = if (selectedSide == 0) homeLineup ?: awayLineup!! else awayLineup ?: homeLineup!!
    val teamColor = parseTeamColor(
        activeLineup.colorHex,
        if (selectedSide == 0) cs.primary else cs.secondary
    )

    // Find MOTM across both teams once finished
    val motmPlayer = remember(homeLineup, awayLineup, isFinished) {
        if (!isFinished) null else {
            val all = buildList {
                homeLineup?.let { l -> (l.starters + l.substitutes).forEach { add(it to l.shortName) } }
                awayLineup?.let { l -> (l.starters + l.substitutes).forEach { add(it to l.shortName) } }
            }
            all.firstOrNull { it.first.isMotm }
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // MOTM Banner for finished matches
        motmPlayer?.let { (player, teamShort) ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(WarningAmber.copy(alpha = 0.14f))
                    .border(1.dp, WarningAmber.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(WarningAmber),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Star, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Pemain Terbaik (MOTM)",
                        style = MaterialTheme.typography.labelSmall,
                        color = WarningAmber,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${player.name} • $teamShort",
                        style = MaterialTheme.typography.labelLarge,
                        color = cs.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                player.rating?.let { r ->
                    PlayerRatingBadge(rating = r, isMotm = true)
                }
            }
        }

        // Team Switcher Chips with Formation Tags
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            homeLineup?.let { h ->
                FilterChip(
                    selected = selectedSide == 0,
                    onClick = {
                        selectedSide = 0
                        selectedPlayer = null
                    },
                    label = {
                        Text(
                            "${h.shortName}${if (h.formation.isNotBlank()) " (${h.formation})" else ""}",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("lineup_team_home")
                )
            }
            awayLineup?.let { a ->
                FilterChip(
                    selected = selectedSide == 1,
                    onClick = {
                        selectedSide = 1
                        selectedPlayer = null
                    },
                    label = {
                        Text(
                            "${a.shortName}${if (a.formation.isNotBlank()) " (${a.formation})" else ""}",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("lineup_team_away")
                )
            }
        }

        // Rating legend notice when finished/live
        if (isFinished || isLive) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isLive) "Rating sementara (live)" else "Rating pemain pasca laga",
                    style = MaterialTheme.typography.labelSmall,
                    color = cs.onSurfaceVariant
                )
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                    RatingLegendPill("8+", Color(0xFF0EA5E9))
                    RatingLegendPill("7+", Color(0xFF10B981))
                    RatingLegendPill("6+", Color(0xFFF59E0B))
                    RatingLegendPill("<6", Color(0xFFEF4444))
                }
            }
        }

        // Tactical Formation Pitch
        TacticalPitchCard(
            lineup = activeLineup,
            teamColor = teamColor,
            onSelectPlayer = { p -> selectedPlayer = p to teamColor }
        )

        // Selected player detail popover card
        selectedPlayer?.let { (player, accent) ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(accent.copy(alpha = 0.12f))
                    .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "#${player.jersey} ${player.name}${if (player.isCaptain) " (C)" else ""}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = cs.onSurface
                        )
                        Text(
                            text = "${player.positionName} • ${if (player.isStarter) "Starter" else "Cadangan"}",
                            style = MaterialTheme.typography.labelSmall,
                            color = cs.onSurfaceVariant
                        )
                    }
                    player.rating?.let { r ->
                        PlayerRatingBadge(rating = r, isMotm = player.isMotm)
                    }
                }
                if (player.ratingSummary.isNotBlank()) {
                    Text(
                        text = player.ratingSummary,
                        style = MaterialTheme.typography.bodySmall,
                        color = cs.onSurface.copy(alpha = 0.85f)
                    )
                }
                val tags = buildList {
                    if (player.goals > 0) add("Gol: ${player.goals}")
                    if (player.assists > 0) add("Assist: ${player.assists}")
                    if (player.saves > 0) add("Save: ${player.saves}")
                    if (player.shotsOnTarget > 0) add("Shot on target: ${player.shotsOnTarget}")
                    if (player.yellowCards > 0) add("Kuning: ${player.yellowCards}")
                    if (player.redCards > 0) add("Merah: ${player.redCards}")
                    if (player.subbedOut) add("Diganti keluar")
                    if (player.subbedIn) add("Masuk pengganti")
                }
                if (tags.isNotEmpty()) {
                    Text(
                        text = tags.joinToString(" • "),
                        style = MaterialTheme.typography.labelSmall,
                        color = cs.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        // Substitutes / Bench List
        if (activeLineup.substitutes.isNotEmpty()) {
            Spacer(Modifier.height(2.dp))
            Text(
                text = "Pemain Cadangan (${activeLineup.substitutes.size})",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = cs.onSurface
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(cs.surfaceContainerHigh.copy(alpha = 0.55f))
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                activeLineup.substitutes.forEachIndexed { idx, sub ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .clickable { selectedPlayer = sub to teamColor }
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(26.dp)
                                .clip(CircleShape)
                                .background(teamColor.copy(alpha = 0.16f))
                                .border(1.dp, teamColor.copy(alpha = 0.35f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = sub.jersey,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = cs.onSurface
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = sub.name,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium,
                                color = cs.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = sub.positionAbbr,
                                style = MaterialTheme.typography.labelSmall,
                                color = cs.onSurfaceVariant
                            )
                        }
                        if (sub.subbedIn) {
                            Icon(
                                Icons.Rounded.SwapHoriz,
                                contentDescription = "Masuk",
                                tint = IncomeEmerald,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        sub.rating?.let { r ->
                            PlayerRatingBadge(rating = r, isMotm = sub.isMotm)
                        }
                    }
                    if (idx < activeLineup.substitutes.lastIndex) {
                        HorizontalDivider(color = cs.outlineVariant.copy(alpha = 0.2f))
                    }
                }
            }
        }
    }
}

@Composable
private fun TacticalPitchCard(
    lineup: TeamLineup,
    teamColor: Color,
    onSelectPlayer: (LineupPlayer) -> Unit
) {
    val rows = remember(lineup) { buildFormationRows(lineup) }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .height(370.dp)
            .clip(RoundedCornerShape(18.dp))
            .border(1.5.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(18.dp))
    ) {
        val widthPx = constraints.maxWidth.toFloat().coerceAtLeast(1f)
        val heightPx = constraints.maxHeight.toFloat().coerceAtLeast(1f)

        // Emerald striped football pitch canvas
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stripeCount = 8
            val stripeH = size.height / stripeCount
            for (i in 0 until stripeCount) {
                drawRect(
                    color = if (i % 2 == 0) Color(0xFF155E3D) else Color(0xFF196B46),
                    topLeft = Offset(0f, i * stripeH),
                    size = Size(size.width, stripeH)
                )
            }
            val lineColor = Color.White.copy(alpha = 0.42f)
            val stroke = Stroke(width = 1.6.dp.toPx())
            val pad = 10.dp.toPx()

            // Outer boundary
            drawRect(
                color = lineColor,
                topLeft = Offset(pad, pad),
                size = Size(size.width - pad * 2f, size.height - pad * 2f),
                style = stroke
            )
            // Top attacking halfway line + center arc
            val topArcR = size.width * 0.14f
            drawArc(
                color = lineColor,
                startAngle = 0f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = Offset(size.width / 2f - topArcR, pad - topArcR),
                size = Size(topArcR * 2f, topArcR * 2f),
                style = stroke
            )
            // Bottom 18-yard penalty box
            val boxW = size.width * 0.56f
            val boxH = size.height * 0.18f
            drawRect(
                color = lineColor,
                topLeft = Offset((size.width - boxW) / 2f, size.height - pad - boxH),
                size = Size(boxW, boxH),
                style = stroke
            )
            // Bottom 6-yard goal box
            val sixW = size.width * 0.28f
            val sixH = size.height * 0.07f
            drawRect(
                color = lineColor,
                topLeft = Offset((size.width - sixW) / 2f, size.height - pad - sixH),
                size = Size(sixW, sixH),
                style = stroke
            )
            // Penalty spot
            drawCircle(
                color = lineColor,
                radius = 2.5.dp.toPx(),
                center = Offset(size.width / 2f, size.height - pad - boxH * 0.65f)
            )
            // Penalty arc
            val pArcR = size.width * 0.10f
            drawArc(
                color = lineColor,
                startAngle = 210f,
                sweepAngle = 120f,
                useCenter = false,
                topLeft = Offset(size.width / 2f - pArcR, size.height - pad - boxH - pArcR * 0.45f),
                size = Size(pArcR * 2f, pArcR * 2f),
                style = stroke
            )
        }

        // Formation badge in top-right corner of the pitch
        if (lineup.formation.isNotBlank()) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(14.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.42f))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = lineup.formation,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }

        // Place tactical player nodes row by row (GK at bottom -> FWD near top)
        val totalRows = rows.size.coerceAtLeast(1)
        val nodeW = 66.dp
        val nodeH = 60.dp

        rows.forEachIndexed { rowIdx, rowPlayers ->
            // rowIdx 0 (GK) -> yFrac ~0.88; last row (FWD) -> yFrac ~0.16
            val yFrac = if (totalRows == 1) 0.5f else {
                0.88f - (rowIdx.toFloat() / (totalRows - 1).toFloat()) * 0.72f
            }
            val count = rowPlayers.size.coerceAtLeast(1)
            rowPlayers.forEachIndexed { colIdx, player ->
                val xFrac = (colIdx + 1).toFloat() / (count + 1).toFloat()
                val offsetX = (xFrac * widthPx).roundToInt() - with(androidx.compose.ui.platform.LocalDensity.current) { (nodeW / 2).roundToPx() }
                val offsetY = (yFrac * heightPx).roundToInt() - with(androidx.compose.ui.platform.LocalDensity.current) { (nodeH / 2).roundToPx() }

                PitchPlayerNode(
                    player = player,
                    jerseyColor = teamColor,
                    onClick = { onSelectPlayer(player) },
                    modifier = Modifier
                        .offset { IntOffset(offsetX, offsetY) }
                        .width(nodeW)
                        .height(nodeH)
                )
            }
        }
    }
}

@Composable
private fun PitchPlayerNode(
    player: LineupPlayer,
    jerseyColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clickable(onClick = onClick)
            .testTag("pitch_player_${player.jersey}"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(contentAlignment = Alignment.Center) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(jerseyColor)
                    .border(
                        width = if (player.isMotm) 2.2.dp else 1.5.dp,
                        color = if (player.isMotm) WarningAmber else Color.White,
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = player.jersey,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1
                )
            }
            // Post-match rating pill pinned at top-right of jersey
            player.rating?.let { r ->
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 12.dp, y = (-6).dp)
                        .clip(CircleShape)
                        .background(ratingColor(r))
                        .border(0.8.dp, Color.White, CircleShape)
                        .padding(horizontal = 4.dp, vertical = 1.dp)
                ) {
                    Text(
                        text = String.format(Locale.US, "%.1f", r),
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        lineHeight = 9.sp
                    )
                }
            }
            // Card / Goal micro indicator at bottom-left
            if (player.redCards > 0 || player.yellowCards > 0 || player.goals > 0) {
                val badgeBg = when {
                    player.redCards > 0 -> ExpenseRose
                    player.goals > 0 -> IncomeEmerald
                    else -> WarningAmber
                }
                val txt = when {
                    player.goals > 0 -> "G${if (player.goals > 1) player.goals else ""}"
                    player.redCards > 0 -> "R"
                    else -> "Y"
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .offset(x = (-8).dp, y = 4.dp)
                        .clip(CircleShape)
                        .background(badgeBg)
                        .border(0.8.dp, Color.White, CircleShape)
                        .padding(horizontal = 3.dp, vertical = 0.5.dp)
                ) {
                    Text(txt, fontSize = 7.sp, fontWeight = FontWeight.Bold, color = Color.White, lineHeight = 8.sp)
                }
            }
        }
        Spacer(Modifier.height(2.dp))
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(4.dp))
                .background(Color.Black.copy(alpha = 0.56f))
                .padding(horizontal = 4.dp, vertical = 1.dp)
        ) {
            Text(
                text = player.shortName.substringAfterLast(' ').take(10),
                fontSize = 8.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                lineHeight = 10.sp
            )
        }
    }
}

@Composable
fun PlayerRatingBadge(rating: Double, isMotm: Boolean = false) {
    val bg = ratingColor(rating)
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(bg)
            .padding(horizontal = 7.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        if (isMotm) {
            Icon(
                Icons.Rounded.Star,
                contentDescription = "Man of the Match",
                tint = Color.White,
                modifier = Modifier.size(11.dp)
            )
        }
        Text(
            text = String.format(Locale.US, "%.1f", rating),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.ExtraBold,
            color = Color.White
        )
    }
}

@Composable
private fun RatingLegendPill(label: String, color: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(4.dp))
            .background(color)
            .padding(horizontal = 4.dp, vertical = 1.dp)
    ) {
        Text(label, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color.White)
    }
}
