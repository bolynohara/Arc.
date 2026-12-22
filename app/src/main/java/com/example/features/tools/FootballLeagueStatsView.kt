package com.example.features.tools

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Leaderboard
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.sports.FootballEngine
import com.example.core.sports.LeagueStatsBundle
import com.example.core.sports.StatLeaderCategory
import com.example.core.sports.StatLeaderEntry
import com.example.ui.theme.ExpenseRose
import com.example.ui.theme.IncomeEmerald
import com.example.ui.theme.LiquidGlassBadge
import com.example.ui.theme.LiquidGlassCard
import com.example.ui.theme.WarningAmber

private fun categoryAccentColor(cat: StatLeaderCategory): Color {
    return when {
        cat.title.contains("Skor", true) || cat.title.contains("Serangan", true) -> IncomeEmerald
        cat.title.contains("Assist", true) -> Color(0xFF06B6D4)
        cat.title.contains("Kuning", true) -> WarningAmber
        cat.title.contains("Merah", true) -> ExpenseRose
        cat.title.contains("Pertahanan", true) || cat.title.contains("Clean", true) || cat.title.contains("Penyelamatan", true) -> Color(0xFF3B82F6)
        else -> Color(0xFF8B5CF6)
    }
}

@Composable
fun FootballLeagueStatsSection(
    bundle: LeagueStatsBundle?,
    leagueName: String
) {
    val cs = MaterialTheme.colorScheme
    if (bundle == null || (bundle.playerCategories.isEmpty() && bundle.teamCategories.isEmpty())) {
        LiquidGlassCard(modifier = Modifier.fillMaxWidth(), padding = 20.dp) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Rounded.Leaderboard, contentDescription = null, tint = cs.onSurfaceVariant, modifier = Modifier.size(30.dp))
                Text("Statistik liga belum tersedia", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = cs.onSurface)
                Text(
                    "Coba pilih liga top seperti Premier League, LaLiga, Serie A, Bundesliga, atau Ligue 1.",
                    style = MaterialTheme.typography.bodySmall,
                    color = cs.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }
        return
    }

    val hasPlayers = bundle.playerCategories.isNotEmpty()
    val hasTeams = bundle.teamCategories.isNotEmpty()
    var groupMode by remember(bundle.leagueSlug, hasPlayers) {
        mutableIntStateOf(if (hasPlayers) 0 else 1) // 0 = Pemain, 1 = Klub
    }
    val activeCategories = if (groupMode == 0 && hasPlayers) bundle.playerCategories else bundle.teamCategories
    var selectedCatIdx by remember(bundle.leagueSlug, groupMode) { mutableIntStateOf(0) }

    LaunchedEffect(activeCategories.size) {
        if (selectedCatIdx >= activeCategories.size) selectedCatIdx = 0
    }

    val activeCat = activeCategories.getOrNull(selectedCatIdx) ?: return
    val accent = categoryAccentColor(activeCat)
    val maxVal = remember(activeCat) {
        activeCat.entries.maxOfOrNull { kotlin.math.abs(it.numericValue) }?.takeIf { it > 0.0 } ?: 1.0
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("football_league_stats_section"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Pemain vs Klub switcher
        if (hasPlayers && hasTeams) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChip(
                    selected = groupMode == 0,
                    onClick = { groupMode = 0 },
                    leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    label = { Text("Pemain (${bundle.playerCategories.size})") },
                    modifier = Modifier.testTag("stats_group_players")
                )
                FilterChip(
                    selected = groupMode == 1,
                    onClick = { groupMode = 1 },
                    leadingIcon = { Icon(Icons.Rounded.Shield, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    label = { Text("Klub (${bundle.teamCategories.size})") },
                    modifier = Modifier.testTag("stats_group_teams")
                )
            }
        } else if (!hasPlayers && hasTeams) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(cs.primary.copy(alpha = 0.09f))
                    .padding(horizontal = 12.dp, vertical = 7.dp)
            ) {
                Text(
                    text = "Leaderboard individu tidak tersedia untuk $leagueName — menampilkan statistik klub dari klasemen resmi.",
                    style = MaterialTheme.typography.labelSmall,
                    color = cs.onSurfaceVariant
                )
            }
        }

        // Category selector pills (Top Skor, Top Assist, Kuning, Merah, Clean Sheet, Saves, etc.)
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            itemsIndexed(activeCategories) { idx, cat ->
                FilterChip(
                    selected = idx == selectedCatIdx,
                    onClick = { selectedCatIdx = idx },
                    label = { Text(cat.shortTitle, maxLines = 1) },
                    modifier = Modifier.testTag("stats_cat_${cat.key}")
                )
            }
        }

        // #1 Leader Podium Card
        activeCat.entries.firstOrNull()?.let { leader ->
            LeaderHeroCard(
                category = activeCat,
                leader = leader,
                accent = accent
            )
        }

        // Full Ranked Leaderboard Table
        LiquidGlassCard(modifier = Modifier.fillMaxWidth(), padding = 10.dp) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = activeCat.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = cs.onSurface
                    )
                    if (activeCat.unitLabel.isNotBlank()) {
                        LiquidGlassBadge(text = activeCat.unitLabel, color = accent)
                    }
                }
                HorizontalDivider(color = cs.outlineVariant.copy(alpha = 0.35f), modifier = Modifier.padding(vertical = 4.dp))
                activeCat.entries.forEachIndexed { idx, entry ->
                    StatLeaderRowItem(
                        entry = entry,
                        accent = accent,
                        progressFraction = (kotlin.math.abs(entry.numericValue) / maxVal).toFloat().coerceIn(0.05f, 1f)
                    )
                    if (idx < activeCat.entries.lastIndex) {
                        HorizontalDivider(color = cs.outlineVariant.copy(alpha = 0.16f))
                    }
                }
            }
        }
    }
}

@Composable
private fun LeaderHeroCard(
    category: StatLeaderCategory,
    leader: StatLeaderEntry,
    accent: Color
) {
    val cs = MaterialTheme.colorScheme
    val avatar by produceState<ImageBitmap?>(initialValue = null, key1 = leader.headshotUrl.ifBlank { leader.teamLogoUrl }) {
        value = FootballEngine.loadTeamLogo(leader.headshotUrl.ifBlank { leader.teamLogoUrl })
    }
    LiquidGlassCard(
        modifier = Modifier.fillMaxWidth(),
        tintColor = accent,
        padding = 12.dp
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.16f))
                    .border(2.dp, accent, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                if (avatar != null) {
                    Image(
                        bitmap = avatar!!,
                        contentDescription = leader.playerName,
                        contentScale = if (leader.headshotUrl.isNotBlank()) ContentScale.Crop else ContentScale.Fit,
                        modifier = Modifier.size(46.dp).clip(CircleShape)
                    )
                } else {
                    Text(
                        text = leader.playerName.take(2).uppercase(),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = accent
                    )
                }
            }

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = WarningAmber, modifier = Modifier.size(14.dp))
                    Text(
                        text = "Pemimpin ${category.title}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = accent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = leader.playerName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = cs.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                val meta = listOfNotNull(
                    leader.teamName.takeIf { it.isNotBlank() },
                    leader.subtitle.takeIf { it.isNotBlank() }
                ).joinToString(" • ")
                if (meta.isNotBlank()) {
                    Text(
                        text = meta,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                        color = cs.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = leader.valueText,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = accent
                )
                if (category.unitLabel.isNotBlank()) {
                    Text(
                        text = category.unitLabel,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = cs.onSurfaceVariant,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun StatLeaderRowItem(
    entry: StatLeaderEntry,
    accent: Color,
    progressFraction: Float
) {
    val cs = MaterialTheme.colorScheme
    val logo by produceState<ImageBitmap?>(initialValue = null, key1 = entry.teamLogoUrl) {
        value = FootballEngine.loadTeamLogo(entry.teamLogoUrl)
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(22.dp)
                .clip(CircleShape)
                .background(if (entry.rank == 1) WarningAmber.copy(alpha = 0.22f) else cs.onSurface.copy(alpha = 0.06f)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = entry.rank.toString(),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = if (entry.rank == 1) WarningAmber else cs.onSurfaceVariant
            )
        }
        if (logo != null) {
            Image(
                bitmap = logo!!,
                contentDescription = entry.teamName,
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(22.dp)
            )
        } else {
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = entry.teamName.ifBlank { entry.playerName }.take(1).uppercase(),
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    fontWeight = FontWeight.Bold,
                    color = accent
                )
            }
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = entry.playerName,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
                color = cs.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            val sub = listOfNotNull(
                entry.teamName.takeIf { it.isNotBlank() },
                entry.subtitle.takeIf { it.isNotBlank() }
            ).joinToString(" • ")
            if (sub.isNotBlank()) {
                Text(
                    text = sub,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = cs.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .clip(CircleShape)
                    .background(cs.onSurface.copy(alpha = 0.06f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progressFraction)
                        .height(3.dp)
                        .clip(CircleShape)
                        .background(accent.copy(alpha = 0.78f))
                )
            }
        }
        Spacer(Modifier.width(2.dp))
        Text(
            text = entry.valueText,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.ExtraBold,
            color = if (entry.rank <= 3) accent else cs.onSurface,
            textAlign = TextAlign.End,
            modifier = Modifier.width(36.dp)
        )
    }
}
