package com.example.features.ibadah

import androidx.compose.animation.AnimatedContent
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.HarmoniTabTransition
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.LiquidGlassBadge
import com.example.ui.theme.LiquidGlassCard
import com.example.ui.theme.LiquidGlassSegmentedTabs
import com.example.ui.theme.LocalLiquidGlassConfig
import com.example.ui.theme.LpmqIsepMisbahFontFamily

@Composable
fun TajwidMakhrajSection(bottomPadding: Dp) {
    var innerTab by remember { mutableIntStateOf(0) }
    val innerTabs = remember { listOf("Hukum Tajwid", "Makhraj Huruf", "Sifat Huruf") }

    Column(modifier = Modifier.fillMaxSize()) {
        LiquidGlassSegmentedTabs(
            tabs = innerTabs,
            selectedIndex = innerTab,
            onSelect = { innerTab = it },
            tagPrefix = "tajwid_inner_tab"
        )
        Spacer(Modifier.height(10.dp))
        HarmoniTabTransition(
            targetIndex = innerTab,
            label = "tajwid_inner_content",
            modifier = Modifier.weight(1f)
        ) { tab ->
            when (tab) {
                0 -> TajwidRulesTab(bottomPadding)
                1 -> MakhrajHurufTab(bottomPadding)
                else -> SifatHurufTab(bottomPadding)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TajwidRulesTab(bottomPadding: Dp) {
    val cs = MaterialTheme.colorScheme
    val isDark = LocalLiquidGlassConfig.current.isDark
    var selectedCategory by remember { mutableStateOf("Semua") }
    var searchQuery by remember { mutableStateOf("") }

    val filtered = remember(selectedCategory, searchQuery) {
        TajwidCatalog.guides.filter { guide ->
            val matchCat = selectedCategory == "Semua" || guide.category == selectedCategory
            val matchQuery = searchQuery.isBlank() ||
                guide.name.contains(searchQuery, ignoreCase = true) ||
                guide.explanation.contains(searchQuery, ignoreCase = true) ||
                guide.category.contains(searchQuery, ignoreCase = true) ||
                guide.exampleLatin.contains(searchQuery, ignoreCase = true)
            matchCat && matchQuery
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = bottomPadding + 24.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            LiquidGlassCard(
                modifier = Modifier.fillMaxWidth(),
                tintColor = cs.primaryContainer.copy(alpha = 0.5f)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(cs.primary.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.MenuBook, contentDescription = null, tint = cs.primary)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Panduan Tajwid Lengkap",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = cs.onSurface
                        )
                        Text(
                            text = "Kode warna selaras dengan tampilan Al-Qur'an. Pelajari hukum bacaan, panjang harakat, dan contohnya.",
                            style = MaterialTheme.typography.labelSmall,
                            color = cs.onSurfaceVariant
                        )
                    }
                }
            }
        }

        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Cari hukum tajwid (mis. ikhfa, mad, qalqalah)...") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchQuery.isNotBlank()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Hapus pencarian")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("tajwid_search_input")
            )
            Spacer(Modifier.height(8.dp))
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
            ) {
                items(TajwidCatalog.categories) { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat) },
                        modifier = Modifier.minimumInteractiveComponentSize()
                    )
                }
            }
        }

        items(filtered, key = { it.id }) { guide ->
            val accent = if (isDark) guide.accentDark else guide.accentLight
            LiquidGlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("tajwid_rule_${guide.id}"),
                padding = 16.dp
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(accent)
                            )
                            Text(
                                text = guide.name,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = cs.onSurface,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            LiquidGlassBadge(text = guide.category, color = accent)
                            LiquidGlassBadge(text = guide.duration, color = cs.primary)
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = accent.copy(alpha = if (isDark) 0.16f else 0.10f)
                    ) {
                        Text(
                            text = guide.arabicName,
                            fontFamily = LpmqIsepMisbahFontFamily,
                            fontSize = 19.sp,
                            color = accent,
                            textAlign = TextAlign.End,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))
                Text(
                    text = guide.explanation,
                    style = MaterialTheme.typography.bodyMedium,
                    color = cs.onSurface
                )

                Spacer(Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = accent.copy(alpha = if (isDark) 0.14f else 0.08f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, accent.copy(alpha = 0.24f), RoundedCornerShape(14.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                            Text(
                                text = TajwidEngine.annotate(guide.exampleArabic, isDark),
                                fontFamily = LpmqIsepMisbahFontFamily,
                                fontSize = 24.sp,
                                lineHeight = 40.sp,
                                color = cs.onSurface,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        Text(
                            text = guide.exampleLatin,
                            style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
                            color = accent,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text(
                            text = guide.exampleNote,
                            style = MaterialTheme.typography.labelSmall,
                            color = cs.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))
                Text(
                    text = "Huruf Pemicu:",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = cs.onSurfaceVariant
                )
                Spacer(Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    guide.letters.forEach { letter ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = cs.surfaceVariant.copy(alpha = 0.55f)
                        ) {
                            Text(
                                text = letter,
                                fontFamily = if (letter.any { it.code in 0x0600..0x06FF }) LpmqIsepMisbahFontFamily else InterFontFamily,
                                fontSize = if (letter.length <= 2) 18.sp else 12.sp,
                                color = cs.onSurface,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))
                HorizontalDivider(color = cs.outlineVariant.copy(alpha = 0.25f))
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Cara Baca: ${guide.howToRead}",
                    style = MaterialTheme.typography.labelMedium,
                    color = cs.onSurfaceVariant
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MakhrajHurufTab(bottomPadding: Dp) {
    val cs = MaterialTheme.colorScheme
    val isDark = LocalLiquidGlassConfig.current.isDark
    var selectedGroup by remember { mutableStateOf<MakhrajGroup?>(null) }
    var selectedLetter by remember { mutableStateOf(MakhrajCatalog.letters.first()) }

    val filteredLetters = remember(selectedGroup) {
        if (selectedGroup == null) MakhrajCatalog.letters
        else MakhrajCatalog.letters.filter { it.group == selectedGroup }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = bottomPadding + 24.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Selected letter detailed card
        item {
            val gColor = if (isDark) selectedLetter.group.colorDark else selectedLetter.group.colorLight
            LiquidGlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("makhraj_detail_card"),
                tintColor = gColor.copy(alpha = if (isDark) 0.16f else 0.08f),
                padding = 16.dp
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(68.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(gColor.copy(alpha = 0.18f))
                            .border(1.5.dp, gColor.copy(alpha = 0.45f), RoundedCornerShape(18.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = selectedLetter.letter,
                            fontFamily = LpmqIsepMisbahFontFamily,
                            fontSize = 36.sp,
                            color = gColor
                        )
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "${selectedLetter.name}",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = cs.onSurface
                            )
                            Text(
                                text = selectedLetter.arabicName,
                                fontFamily = LpmqIsepMisbahFontFamily,
                                fontSize = 18.sp,
                                color = gColor
                            )
                        }
                        LiquidGlassBadge(
                            text = "${selectedLetter.group.label} (${selectedLetter.group.area})",
                            color = gColor
                        )
                        Text(
                            text = selectedLetter.subMakhraj,
                            style = MaterialTheme.typography.labelMedium,
                            color = cs.onSurface
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "Sifat Huruf: ${selectedLetter.sifat}",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = cs.onSurface
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Tips Pelafalan: ${selectedLetter.tip}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = cs.onSurface.copy(alpha = 0.88f)
                )
                Spacer(Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = cs.surfaceContainerHigh,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, cs.outlineVariant.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Contoh Bacaan", style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
                            Text(
                                text = selectedLetter.exampleLatin,
                                style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
                                fontWeight = FontWeight.Medium,
                                color = cs.onSurface
                            )
                        }
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                            Text(
                                text = selectedLetter.exampleArabic,
                                fontFamily = LpmqIsepMisbahFontFamily,
                                fontSize = 22.sp,
                                color = gColor
                            )
                        }
                    }
                }
            }
        }

        // Group filter chips
        item {
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
            ) {
                item {
                    FilterChip(
                        selected = selectedGroup == null,
                        onClick = { selectedGroup = null },
                        label = { Text("Semua (29)") },
                        modifier = Modifier.minimumInteractiveComponentSize()
                    )
                }
                items(MakhrajGroup.entries) { group ->
                    FilterChip(
                        selected = selectedGroup == group,
                        onClick = {
                            selectedGroup = group
                            MakhrajCatalog.letters.firstOrNull { it.group == group }?.let { selectedLetter = it }
                        },
                        label = { Text(group.label) },
                        modifier = Modifier.minimumInteractiveComponentSize()
                    )
                }
            }
        }

        // Interactive Hijaiyah Grid
        item {
            LiquidGlassCard(modifier = Modifier.fillMaxWidth(), padding = 14.dp) {
                Text(
                    text = "Pilih Huruf Hijaiyah",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = cs.onSurface
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Ketuk huruf untuk melihat tempat keluar suara (makhraj), sifat, dan tips pengucapannya.",
                    style = MaterialTheme.typography.labelSmall,
                    color = cs.onSurfaceVariant
                )
                Spacer(Modifier.height(10.dp))
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        filteredLetters.forEach { item ->
                            val isSelected = selectedLetter.letter == item.letter
                            val color = if (isDark) item.group.colorDark else item.group.colorLight
                            Surface(
                                onClick = { selectedLetter = item },
                                shape = RoundedCornerShape(14.dp),
                                color = if (isSelected) color.copy(alpha = 0.24f) else cs.surface.copy(alpha = 0.6f),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .size(54.dp)
                                    .border(
                                        width = if (isSelected) 2.dp else 1.dp,
                                        color = if (isSelected) color else cs.outlineVariant.copy(alpha = 0.35f),
                                        shape = RoundedCornerShape(14.dp)
                                    )
                                    .testTag("makhraj_letter_${item.name.lowercase().replace(' ', '_')}")
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxSize(),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Text(
                                        text = item.letter,
                                        fontFamily = LpmqIsepMisbahFontFamily,
                                        fontSize = 22.sp,
                                        color = if (isSelected) color else cs.onSurface
                                    )
                                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                        Text(
                                            text = item.name.take(4),
                                            style = MaterialTheme.typography.labelSmall,
                                            fontSize = 9.sp,
                                            color = if (isSelected) color else cs.onSurfaceVariant,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 5 Main Makharijul Huruf Overview Cards
        item {
            Text(
                text = "5 Kelompok Makharijul Huruf",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = cs.onSurface,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        items(MakhrajGroup.entries) { group ->
            val gColor = if (isDark) group.colorDark else group.colorLight
            LiquidGlassCard(
                modifier = Modifier.fillMaxWidth(),
                padding = 14.dp,
                onClick = {
                    selectedGroup = group
                    MakhrajCatalog.letters.firstOrNull { it.group == group }?.let { selectedLetter = it }
                }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(gColor)
                        )
                        Column {
                            Text(
                                text = group.label,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = cs.onSurface
                            )
                            Text(
                                text = group.area,
                                style = MaterialTheme.typography.labelSmall,
                                color = gColor
                            )
                        }
                    }
                    Text(
                        text = group.arabic,
                        fontFamily = LpmqIsepMisbahFontFamily,
                        fontSize = 22.sp,
                        color = gColor
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = group.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = cs.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun SifatHurufTab(bottomPadding: Dp) {
    val cs = MaterialTheme.colorScheme
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = bottomPadding + 24.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            LiquidGlassCard(
                modifier = Modifier.fillMaxWidth(),
                tintColor = cs.secondaryContainer.copy(alpha = 0.45f)
            ) {
                Text(
                    text = "Sifatul Huruf (Karakter Suara)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = cs.onSurface
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Makhraj menentukan tempat keluarnya huruf, sedangkan Sifat menentukan karakter bunyi (nafas, ketebalan, pantulan, atau desisan) agar huruf tidak tertukar.",
                    style = MaterialTheme.typography.bodySmall,
                    color = cs.onSurfaceVariant
                )
            }
        }

        items(MakhrajCatalog.sifatList) { item ->
            LiquidGlassCard(modifier = Modifier.fillMaxWidth(), padding = 14.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = cs.onSurface
                        )
                        if (item.opposite != null) {
                            Text(
                                text = "Lawan sifat: ${item.opposite}",
                                style = MaterialTheme.typography.labelSmall,
                                color = cs.primary
                            )
                        } else {
                            Text(
                                text = "Sifat tunggal (tidak berlawanan)",
                                style = MaterialTheme.typography.labelSmall,
                                color = cs.onSurfaceVariant
                            )
                        }
                    }
                    Text(
                        text = item.arabic,
                        fontFamily = LpmqIsepMisbahFontFamily,
                        fontSize = 20.sp,
                        color = cs.primary
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = item.explanation,
                    style = MaterialTheme.typography.bodyMedium,
                    color = cs.onSurfaceVariant
                )
                Spacer(Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = cs.primary.copy(alpha = 0.1f)
                ) {
                    Text(
                        text = "Huruf: ${item.letters}",
                        fontFamily = if (item.letters.any { it.code in 0x0600..0x06FF }) LpmqIsepMisbahFontFamily else InterFontFamily,
                        fontSize = 15.sp,
                        color = cs.primary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }
        }
    }
}

/**
 * Compact scrollable legend bar displayed inside Al-Qur'an Surah reader when Warna Tajwid is ON.
 */
@Composable
fun TajwidLegendStrip(
    onOpenFullGuide: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    val isDark = LocalLiquidGlassConfig.current.isDark
    var inspectedRule by remember { mutableStateOf<TajwidRuleType?>(null) }

    if (inspectedRule != null) {
        val r = inspectedRule!!
        val rColor = r.color(isDark)
        AlertDialog(
            onDismissRequest = { inspectedRule = null },
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .clip(CircleShape)
                            .background(rColor)
                    )
                    Text(r.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    LiquidGlassBadge(text = "${r.category} • ${r.harakat}", color = rColor)
                    Text(r.summary, style = MaterialTheme.typography.bodyMedium, color = cs.onSurface)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    inspectedRule = null
                    onOpenFullGuide()
                }) {
                    Text("Buka Panduan Lengkap")
                }
            },
            dismissButton = {
                TextButton(onClick = { inspectedRule = null }) {
                    Text("Tutup")
                }
            }
        )
    }

    LazyRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically
    ) {
        items(TajwidEngine.legendRules) { rule ->
            val rColor = rule.color(isDark)
            Row(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { inspectedRule = rule }
                    .padding(horizontal = 2.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(rColor)
                )
                Text(
                    text = rule.shortName,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Medium,
                    color = rColor,
                    maxLines = 1
                )
            }
        }
        item {
            Row(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onOpenFullGuide)
                    .padding(horizontal = 2.dp, vertical = 6.dp)
                    .testTag("quran_open_tajwid_guide_btn"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = cs.primary,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = "Pelajari Lengkap",
                    style = MaterialTheme.typography.labelSmall,
                    color = cs.primary,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )
            }
        }
    }
}

/**
 * Interactive per-ayah Tajwid & Makhraj breakdown sheet inside Al-Qur'an reader.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AyahTajwidMakhrajSheet(
    surahName: String,
    ayah: Ayah,
    arabicFontFamily: FontFamily,
    onOpenFullGuide: () -> Unit,
    onDismiss: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val isDark = LocalLiquidGlassConfig.current.isDark
    val detectedRules = remember(ayah.arabic) { TajwidEngine.analyzeAyah(ayah.arabic) }
    val uniqueLetters = remember(ayah.arabic) { TajwidEngine.extractUniqueLetters(ayah.arabic) }
    var selectedLetter by remember(ayah.arabic) { mutableStateOf(uniqueLetters.firstOrNull()) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = cs.surfaceContainerHigh
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Tajwid & Makhraj",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = cs.onSurface
                    )
                    Text(
                        text = "QS. $surahName : Ayat ${ayah.number}",
                        style = MaterialTheme.typography.labelMedium,
                        color = cs.primary
                    )
                }
                TextButton(onClick = {
                    onDismiss()
                    onOpenFullGuide()
                }) {
                    Text("Panduan")
                }
            }

            // Highlighted Ayah Card
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = cs.surface.copy(alpha = 0.72f),
                modifier = Modifier.fillMaxWidth()
            ) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Text(
                        text = TajwidEngine.annotate(ayah.arabic, isDark),
                        fontFamily = arabicFontFamily,
                        fontSize = 24.sp,
                        lineHeight = 42.sp,
                        color = cs.onSurface,
                        textAlign = TextAlign.Right,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp)
                    )
                }
            }

            // Detected Tajwid Rules
            Text(
                text = "Hukum Tajwid Terdeteksi (${detectedRules.size})",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = cs.onSurface
            )

            if (detectedRules.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = cs.surfaceVariant.copy(alpha = 0.4f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Ayat ini didominasi bacaan Mad Thabi'i dan Izhar dasar. Tetap jaga kejelasan makhraj setiap huruf.",
                        style = MaterialTheme.typography.bodySmall,
                        color = cs.onSurfaceVariant,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            } else {
                detectedRules.forEach { d ->
                    val rColor = d.rule.color(isDark)
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = rColor.copy(alpha = if (isDark) 0.14f else 0.08f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, rColor.copy(alpha = 0.3f), RoundedCornerShape(14.dp))
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(rColor)
                                    )
                                    Text(
                                        text = d.rule.title,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = rColor,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Text(
                                    text = d.snippet,
                                    fontFamily = LpmqIsepMisbahFontFamily,
                                    fontSize = 20.sp,
                                    color = cs.onSurface
                                )
                            }
                            Text(
                                text = "${d.rule.harakat} • ${d.detail}",
                                style = MaterialTheme.typography.bodySmall,
                                color = cs.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            HorizontalDivider(color = cs.outlineVariant.copy(alpha = 0.3f))

            // Makhraj letters in this ayah
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(Icons.Rounded.RecordVoiceOver, contentDescription = null, tint = cs.primary, modifier = Modifier.size(18.dp))
                Text(
                    text = "Makhraj Huruf pada Ayat Ini",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = cs.onSurface
                )
            }

            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    uniqueLetters.forEach { letter ->
                        val isSelected = selectedLetter?.letter == letter.letter
                        val lColor = if (isDark) letter.group.colorDark else letter.group.colorLight
                        Surface(
                            onClick = { selectedLetter = letter },
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) lColor.copy(alpha = 0.24f) else cs.surface.copy(alpha = 0.6f),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .border(
                                    width = if (isSelected) 1.5.dp else 1.dp,
                                    color = if (isSelected) lColor else cs.outlineVariant.copy(alpha = 0.3f),
                                    shape = RoundedCornerShape(12.dp)
                                )
                        ) {
                            Text(
                                text = letter.letter,
                                fontFamily = LpmqIsepMisbahFontFamily,
                                fontSize = 21.sp,
                                color = if (isSelected) lColor else cs.onSurface,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            selectedLetter?.let { letter ->
                val lColor = if (isDark) letter.group.colorDark else letter.group.colorLight
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = cs.surface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, lColor.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "${letter.name} (${letter.letter})",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = lColor
                            )
                            LiquidGlassBadge(text = letter.group.label, color = lColor)
                        }
                        Text(
                            text = "Makhraj: ${letter.subMakhraj}",
                            style = MaterialTheme.typography.labelMedium,
                            color = cs.onSurface
                        )
                        Text(
                            text = "Sifat: ${letter.sifat}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Medium,
                            color = cs.onSurface.copy(alpha = 0.88f)
                        )
                        Text(
                            text = letter.tip,
                            style = MaterialTheme.typography.bodySmall,
                            color = cs.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
