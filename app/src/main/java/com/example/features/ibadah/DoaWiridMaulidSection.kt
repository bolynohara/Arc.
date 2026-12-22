package com.example.features.ibadah

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.FormatListBulleted
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.HarmoniViewModel
import com.example.ui.theme.IncomeEmerald
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.LiquidGlassBadge
import com.example.ui.theme.LiquidGlassCard
import com.example.ui.theme.QuranFontOption

@Composable
fun DoaWiridSection(
    viewModel: HarmoniViewModel,
    bottomPadding: Dp
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val cs = MaterialTheme.colorScheme

    var selectedCategory by remember { mutableStateOf(DevotionalCategory.DOA) }
    var doaSubFilter by remember { mutableStateOf(DoaSubFilter.ALL) }
    var wiridSubFilter by remember { mutableStateOf(WiridSubFilter.ALL) }
    var query by remember { mutableStateOf("") }
    var selectedItemId by remember { mutableStateOf<String?>(null) }
    var showAllExpanded by remember { mutableStateOf(false) }
    var showPickerSheet by remember { mutableStateOf(false) }
    var showDoaSettingsSheet by remember { mutableStateOf(false) }
    val counters = remember { mutableStateMapOf<String, Int>() }

    val activeFont = remember(settings.quranFontKey) {
        QuranFontOption.fromKey(settings.quranFontKey)
    }
    val arabicFontSize = (settings.doaFontSizeSp + activeFont.sizeOffsetSp).coerceAtLeast(18f)
    val arabicLineHeight = (arabicFontSize * activeFont.lineHeightMultiplier).sp

    val categoryCounts = remember {
        DevotionalCategory.entries.associateWith { cat ->
            DoaWiridMaulidData.items.count { it.category == cat }
        }
    }

    val filteredItems = remember(selectedCategory, doaSubFilter, wiridSubFilter, query) {
        val q = query.trim().lowercase()
        DoaWiridMaulidData.items.filter { item ->
            if (q.isNotEmpty()) {
                item.title.lowercase().contains(q) ||
                    item.latin.lowercase().contains(q) ||
                    item.translation.lowercase().contains(q) ||
                    item.reference.lowercase().contains(q)
            } else {
                item.category == selectedCategory && when (selectedCategory) {
                    DevotionalCategory.DOA -> matchesDoaSubFilter(item, doaSubFilter)
                    DevotionalCategory.WIRID -> matchesWiridSubFilter(item, wiridSubFilter)
                    DevotionalCategory.DOA_SOLAT -> true
                }
            }
        }
    }

    val pickerTitle = when {
        query.isNotBlank() -> "Hasil Pencarian"
        selectedCategory == DevotionalCategory.DOA && doaSubFilter != DoaSubFilter.ALL -> doaSubFilter.label
        selectedCategory == DevotionalCategory.WIRID && wiridSubFilter != WiridSubFilter.ALL -> wiridSubFilter.label
        else -> selectedCategory.label
    }

    val copyItem: (DevotionalItem) -> Unit = { item ->
        val formatted = formatDevotionalText(item)
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText(item.title, formatted))
        Toast.makeText(context, "${item.title} disalin", Toast.LENGTH_SHORT).show()
    }

    val shareItem: (DevotionalItem) -> Unit = { item ->
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, item.title)
            putExtra(Intent.EXTRA_TEXT, formatDevotionalText(item))
        }
        context.startActivity(Intent.createChooser(shareIntent, "Bagikan ${item.title}"))
    }

    if (showPickerSheet) {
        DevotionalPickerSheet(
            title = pickerTitle,
            items = filteredItems,
            selectedItemId = selectedItemId,
            onSelect = { item -> selectedItemId = item.id },
            onDismiss = { showPickerSheet = false }
        )
    }

    if (showDoaSettingsSheet) {
        ArabicReadingSettingsSheet(
            title = "Pengaturan Baca Doa & Wirid",
            arabicFontFamily = activeFont.fontFamily,
            fontSizeSp = settings.doaFontSizeSp,
            lineHeightMultiplier = activeFont.lineHeightMultiplier,
            showLatin = settings.doaShowLatin,
            showTranslation = settings.doaShowTranslation,
            previewArabic = "رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً",
            onFontSizeChange = { size ->
                viewModel.setDoaPrefs(size, settings.doaShowLatin, settings.doaShowTranslation)
            },
            onShowLatinChange = { show ->
                viewModel.setDoaPrefs(settings.doaFontSizeSp, show, settings.doaShowTranslation)
            },
            onShowTranslationChange = { show ->
                viewModel.setDoaPrefs(settings.doaFontSizeSp, settings.doaShowLatin, show)
            },
            onDismiss = { showDoaSettingsSheet = false }
        )
    }

    // Focused single-item reader so users don't have to scroll past other prayers
    val activeIndex = selectedItemId?.let { id -> filteredItems.indexOfFirst { it.id == id } } ?: -1
    if (activeIndex >= 0) {
        val activeItem = filteredItems[activeIndex]
        val prevItem = filteredItems.getOrNull(activeIndex - 1)
        val nextItem = filteredItems.getOrNull(activeIndex + 1)
        val currentCount = counters[activeItem.id] ?: 0

        BackHandler { selectedItemId = null }
        DisposableEffect(Unit) {
            viewModel.setInReaderView(true)
            onDispose { viewModel.setInReaderView(false) }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = bottomPadding + 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                LiquidGlassCard(modifier = Modifier.fillMaxWidth(), padding = 10.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        IconButton(
                            onClick = { selectedItemId = null },
                            modifier = Modifier.testTag("doa_reader_back")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Kembali ke daftar bacaan"
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = activeItem.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = cs.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${activeIndex + 1} / ${filteredItems.size} • $pickerTitle",
                                style = MaterialTheme.typography.labelSmall,
                                color = cs.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(
                            onClick = { showDoaSettingsSheet = true },
                            modifier = Modifier.testTag("doa_reader_settings_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Tune,
                                contentDescription = "Pengaturan font & arti doa",
                                tint = cs.primary
                            )
                        }
                        Surface(
                            onClick = { showPickerSheet = true },
                            shape = RoundedCornerShape(14.dp),
                            color = cs.primary.copy(alpha = 0.12f),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("doa_reader_picker_btn")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = "Pilih",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = cs.primary
                                )
                                Icon(
                                    imageVector = Icons.Rounded.KeyboardArrowDown,
                                    contentDescription = "Pilih bacaan lain",
                                    tint = cs.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }

            item(key = activeItem.id) {
                DevotionalItemCard(
                    index = activeIndex + 1,
                    item = activeItem,
                    arabicFontFamily = activeFont.fontFamily,
                    arabicFontSizeSp = arabicFontSize,
                    arabicLineHeight = arabicLineHeight,
                    showLatin = settings.doaShowLatin,
                    showTranslation = settings.doaShowTranslation,
                    count = currentCount,
                    onIncrementCount = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        counters[activeItem.id] = currentCount + 1
                    },
                    onResetCount = { counters[activeItem.id] = 0 },
                    onCopy = { copyItem(activeItem) },
                    onShare = { shareItem(activeItem) }
                )
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (prevItem != null) {
                        OutlinedButton(
                            onClick = { selectedItemId = prevItem.id },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("doa_prev_btn")
                        ) {
                            Icon(Icons.Rounded.ChevronLeft, contentDescription = null)
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "Sebelumnya",
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    } else {
                        Spacer(Modifier.weight(1f))
                    }
                    if (nextItem != null) {
                        OutlinedButton(
                            onClick = { selectedItemId = nextItem.id },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("doa_next_btn")
                        ) {
                            Text(
                                text = "Berikutnya",
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.width(4.dp))
                            Icon(Icons.Rounded.ChevronRight, contentDescription = null)
                        }
                    } else {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
        return
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWide = maxWidth >= 560.dp
        val columns = if (isWide) 2 else 1

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = bottomPadding + 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Minimal search + view toggle + category/topic choices (no settings icon)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = query,
                            onValueChange = {
                                query = it
                                selectedItemId = null
                            },
                            placeholder = { Text("Cari doa atau wirid...") },
                            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                            trailingIcon = {
                                if (query.isNotEmpty()) {
                                    IconButton(
                                        onClick = { query = "" },
                                        modifier = Modifier.testTag("doa_search_clear")
                                    ) {
                                        Icon(Icons.Rounded.Close, contentDescription = "Hapus pencarian")
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("doa_search_input")
                        )
                        Surface(
                            onClick = { showDoaSettingsSheet = true },
                            shape = RoundedCornerShape(16.dp),
                            color = cs.surfaceContainerHigh,
                            modifier = Modifier
                                .size(52.dp)
                                .testTag("doa_list_settings_btn")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Tune,
                                    contentDescription = "Pengaturan font & arti doa",
                                    tint = cs.primary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Surface(
                            onClick = { showAllExpanded = !showAllExpanded },
                            shape = RoundedCornerShape(16.dp),
                            color = if (showAllExpanded) cs.primaryContainer else cs.surfaceContainerHigh,
                            modifier = Modifier
                                .size(52.dp)
                                .testTag("doa_view_mode_toggle")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (showAllExpanded) {
                                        Icons.AutoMirrored.Rounded.FormatListBulleted
                                    } else {
                                        Icons.Rounded.ViewAgenda
                                    },
                                    contentDescription = if (showAllExpanded) {
                                        "Tampilkan daftar ringkas"
                                    } else {
                                        "Tampilkan semua bacaan lengkap"
                                    },
                                    tint = if (showAllExpanded) cs.onPrimaryContainer else cs.onSurfaceVariant,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(DevotionalCategory.entries, key = { it.name }) { category ->
                            val count = categoryCounts[category] ?: 0
                            val chipLabel = when (category) {
                                DevotionalCategory.DOA -> "Doa Harian ($count)"
                                DevotionalCategory.DOA_SOLAT -> "Doa Solat ($count)"
                                DevotionalCategory.WIRID -> "Wirid & Dzikir ($count)"
                            }
                            FilterChip(
                                selected = selectedCategory == category && query.isBlank(),
                                onClick = {
                                    selectedCategory = category
                                    doaSubFilter = DoaSubFilter.ALL
                                    wiridSubFilter = WiridSubFilter.ALL
                                    selectedItemId = null
                                    if (query.isNotBlank()) query = ""
                                },
                                label = { Text(chipLabel, maxLines = 1) },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("doa_cat_${category.name.lowercase()}")
                            )
                        }
                    }

                    if (query.isBlank() && selectedCategory == DevotionalCategory.DOA) {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(DoaSubFilter.entries, key = { it.name }) { filter ->
                                val count = DoaWiridMaulidData.items.count {
                                    it.category == DevotionalCategory.DOA && matchesDoaSubFilter(it, filter)
                                }
                                FilterChip(
                                    selected = doaSubFilter == filter,
                                    onClick = { doaSubFilter = filter },
                                    label = { Text("${filter.label} ($count)", maxLines = 1) },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("doa_sub_${filter.name.lowercase()}")
                                )
                            }
                        }
                    } else if (query.isBlank() && selectedCategory == DevotionalCategory.WIRID) {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(WiridSubFilter.entries, key = { it.name }) { filter ->
                                val count = DoaWiridMaulidData.items.count {
                                    it.category == DevotionalCategory.WIRID && matchesWiridSubFilter(it, filter)
                                }
                                FilterChip(
                                    selected = wiridSubFilter == filter,
                                    onClick = { wiridSubFilter = filter },
                                    label = { Text("${filter.label} ($count)", maxLines = 1) },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("wirid_sub_${filter.name.lowercase()}")
                                )
                            }
                        }
                    }
                }
            }

            if (filteredItems.isEmpty()) {
                item {
                    LiquidGlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        padding = 24.dp
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = null,
                                tint = cs.onSurfaceVariant,
                                modifier = Modifier.size(36.dp)
                            )
                            Text(
                                text = "Bacaan tidak ditemukan",
                                style = MaterialTheme.typography.titleMedium,
                                color = cs.onSurface
                            )
                            Text(
                                text = "Coba kata kunci lain.",
                                style = MaterialTheme.typography.bodySmall,
                                color = cs.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                            TextButton(onClick = { query = "" }) {
                                Text("Reset Pencarian")
                            }
                        }
                    }
                }
            } else if (!showAllExpanded) {
                // Quick jump bar + compact selectable list (1-col portrait, 2-col landscape)
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${filteredItems.size} pilihan • ketuk untuk membaca",
                            style = MaterialTheme.typography.labelMedium,
                            color = cs.onSurfaceVariant
                        )
                        TextButton(
                            onClick = { showPickerSheet = true },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("doa_quick_picker_btn")
                        ) {
                            Text("Pilih Cepat")
                            Icon(
                                imageVector = Icons.Rounded.KeyboardArrowDown,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                val rows = filteredItems.withIndex().toList().chunked(columns)
                itemsIndexed(rows, key = { _, row -> row.first().value.id }) { _, row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        row.forEach { (idx, item) ->
                            CompactDevotionalTile(
                                index = idx + 1,
                                item = item,
                                onClick = { selectedItemId = item.id },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (row.size < columns) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
            } else {
                // Expanded full-scroll reading mode
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Mode baca lengkap (${filteredItems.size})",
                            style = MaterialTheme.typography.labelMedium,
                            color = cs.onSurfaceVariant
                        )
                        TextButton(
                            onClick = { showPickerSheet = true },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("doa_quick_picker_expanded_btn")
                        ) {
                            Text("Pilih Cepat")
                            Icon(
                                imageVector = Icons.Rounded.KeyboardArrowDown,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                itemsIndexed(filteredItems, key = { _, item -> item.id }) { index, item ->
                    val currentCount = counters[item.id] ?: 0
                    DevotionalItemCard(
                        index = index + 1,
                        item = item,
                        arabicFontFamily = activeFont.fontFamily,
                        arabicFontSizeSp = arabicFontSize,
                        arabicLineHeight = arabicLineHeight,
                        showLatin = settings.doaShowLatin,
                        showTranslation = settings.doaShowTranslation,
                        count = currentCount,
                        onIncrementCount = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            counters[item.id] = currentCount + 1
                        },
                        onResetCount = { counters[item.id] = 0 },
                        onCopy = { copyItem(item) },
                        onShare = { shareItem(item) }
                    )
                }
            }
        }
    }
}

@Composable
private fun DevotionalItemCard(
    index: Int,
    item: DevotionalItem,
    arabicFontFamily: FontFamily,
    arabicFontSizeSp: Float,
    arabicLineHeight: TextUnit,
    showLatin: Boolean,
    showTranslation: Boolean,
    count: Int,
    onIncrementCount: () -> Unit,
    onResetCount: () -> Unit,
    onCopy: () -> Unit,
    onShare: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val targetReached = item.targetCount > 0 && count >= item.targetCount

    LiquidGlassCard(
        modifier = Modifier.fillMaxWidth(),
        padding = 16.dp
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(cs.primary.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = index.toString(),
                    style = MaterialTheme.typography.labelLarge.copy(fontFamily = InterFontFamily),
                    color = cs.primary
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = cs.onSurface
                )
                if (item.reference.isNotBlank()) {
                    Spacer(Modifier.height(4.dp))
                    LiquidGlassBadge(text = item.reference, color = cs.secondary)
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Text(
                text = item.arabic,
                fontFamily = arabicFontFamily,
                fontSize = arabicFontSizeSp.sp,
                lineHeight = arabicLineHeight,
                color = cs.onSurface,
                textAlign = TextAlign.Right,
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (showLatin && item.latin.isNotBlank()) {
            Spacer(Modifier.height(10.dp))
            Text(
                text = item.latin,
                style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic),
                color = cs.primary
            )
        }

        if (showTranslation && item.translation.isNotBlank()) {
            Spacer(Modifier.height(6.dp))
            Text(
                text = item.translation,
                style = MaterialTheme.typography.bodyMedium,
                color = cs.onSurfaceVariant
            )
        }

        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            if (item.targetCount > 0) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    val accent = if (targetReached) IncomeEmerald else cs.primary
                    Row(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(accent.copy(alpha = if (targetReached) 0.18f else 0.12f))
                            .border(
                                width = 1.dp,
                                color = accent.copy(alpha = 0.4f),
                                shape = RoundedCornerShape(14.dp)
                            )
                            .clickable(onClick = onIncrementCount)
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                            .testTag("wirid_counter_${item.id}"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = if (targetReached) Icons.Rounded.CheckCircle else Icons.Rounded.TouchApp,
                            contentDescription = "Hitung dzikir ${item.title}",
                            tint = accent,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "$count / ${item.targetCount}",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = InterFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = accent
                        )
                    }
                    if (count > 0) {
                        IconButton(
                            onClick = onResetCount,
                            modifier = Modifier.testTag("wirid_reset_${item.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = "Reset hitungan ${item.title}",
                                tint = cs.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            } else {
                Spacer(Modifier.width(1.dp))
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onCopy,
                    modifier = Modifier.testTag("doa_copy_${item.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ContentCopy,
                        contentDescription = "Salin ${item.title}",
                        tint = cs.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
                IconButton(
                    onClick = onShare,
                    modifier = Modifier.testTag("doa_share_${item.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = "Bagikan ${item.title}",
                        tint = cs.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

private fun formatDevotionalText(item: DevotionalItem): String {
    return buildString {
        append(item.title)
        if (item.reference.isNotBlank()) {
            append(" (").append(item.reference).append(")")
        }
        append("\n\n")
        append(item.arabic)
        if (item.latin.isNotBlank()) {
            append("\n\n").append(item.latin)
        }
        if (item.translation.isNotBlank()) {
            append("\n\nArtinya: ").append(item.translation)
        }
    }
}
