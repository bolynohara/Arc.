package com.example.features.ibadah

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.FormatListBulleted
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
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
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.LiquidGlassBadge
import com.example.ui.theme.LiquidGlassCard
import com.example.ui.theme.QuranFontOption
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MaulidSection(
    viewModel: HarmoniViewModel,
    bottomPadding: Dp
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val cs = MaterialTheme.colorScheme

    var selectedKitab by remember { mutableStateOf<MaulidKitab?>(null) }
    var query by remember { mutableStateOf("") }
    var allLoadedItems by remember { mutableStateOf<List<MaulidSectionItem>?>(null) }
    var isSearchingAll by remember { mutableStateOf(false) }

    val activeFont = remember(settings.quranFontKey) {
        QuranFontOption.fromKey(settings.quranFontKey)
    }
    val arabicFontSize = (settings.maulidFontSizeSp + activeFont.sizeOffsetSp).coerceAtLeast(18f)
    val arabicLineHeight = (arabicFontSize * activeFont.lineHeightMultiplier).sp
    var showMaulidSettings by remember { mutableStateOf(false) }

    if (showMaulidSettings) {
        ArabicReadingSettingsSheet(
            title = "Pengaturan Baca Maulid",
            arabicFontFamily = activeFont.fontFamily,
            fontSizeSp = settings.maulidFontSizeSp,
            lineHeightMultiplier = activeFont.lineHeightMultiplier,
            showLatin = settings.maulidShowLatin,
            showTranslation = settings.maulidShowTranslation,
            lineByLine = settings.maulidLineByLine,
            previewArabic = "صَلَّى اللّٰهُ عَلٰى مُحَمَّدٍ",
            onLineByLineChange = { lbl ->
                viewModel.setMaulidPrefs(settings.maulidFontSizeSp, lbl, settings.maulidShowLatin, settings.maulidShowTranslation)
            },
            onFontSizeChange = { size ->
                viewModel.setMaulidPrefs(size, settings.maulidLineByLine, settings.maulidShowLatin, settings.maulidShowTranslation)
            },
            onShowLatinChange = { show ->
                viewModel.setMaulidPrefs(settings.maulidFontSizeSp, settings.maulidLineByLine, show, settings.maulidShowTranslation)
            },
            onShowTranslationChange = { show ->
                viewModel.setMaulidPrefs(settings.maulidFontSizeSp, settings.maulidLineByLine, settings.maulidShowLatin, show)
            },
            onDismiss = { showMaulidSettings = false }
        )
    }

    // Reader mode for a selected Kitab
    val currentKitab = selectedKitab
    if (currentKitab != null) {
        BackHandler { selectedKitab = null }
        DisposableEffect(Unit) {
            viewModel.setInReaderView(true)
            onDispose { viewModel.setInReaderView(false) }
        }
        val listState = rememberLazyListState()
        var kitabItems by remember(currentKitab) { mutableStateOf<List<MaulidSectionItem>>(emptyList()) }
        var isLoading by remember(currentKitab) { mutableStateOf(true) }
        var showFashalSheet by remember { mutableStateOf(false) }

        LaunchedEffect(currentKitab) {
            isLoading = true
            kitabItems = MaulidRepository.loadKitab(context, currentKitab)
            isLoading = false
            listState.scrollToItem(0)
        }

        val qiyamIndex = remember(kitabItems) {
            kitabItems.indexOfFirst { it.isMahalulQiyam }
        }
        val kitabs = MaulidKitab.entries
        val idx = kitabs.indexOf(currentKitab)
        val prevKitab = kitabs.getOrNull(idx - 1)
        val nextKitab = kitabs.getOrNull(idx + 1)

        if (showFashalSheet && kitabItems.isNotEmpty()) {
            ModalBottomSheet(
                onDismissRequest = { showFashalSheet = false },
                sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
                containerColor = cs.surfaceContainerHigh
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Daftar Fashal • ${currentKitab.title}",
                                style = MaterialTheme.typography.titleMedium,
                                color = cs.onSurface
                            )
                            Text(
                                text = "${kitabItems.size} bagian lengkap offline",
                                style = MaterialTheme.typography.labelSmall,
                                color = cs.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { showFashalSheet = false }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Tutup daftar fashal")
                        }
                    }
                    HorizontalDivider(color = cs.outlineVariant.copy(alpha = 0.5f))
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 460.dp),
                        contentPadding = PaddingValues(vertical = 8.dp)
                    ) {
                        itemsIndexed(kitabItems, key = { _, it -> it.id }) { itemIdx, item ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 52.dp)
                                    .clickable {
                                        showFashalSheet = false
                                        scope.launch {
                                            // Offset +2 for header card + quick-jump bar
                                            listState.animateScrollToItem(itemIdx + 2)
                                        }
                                    }
                                    .padding(horizontal = 20.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = "${itemIdx + 1}.",
                                    fontFamily = InterFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (item.isMahalulQiyam) cs.primary else cs.onSurfaceVariant
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.title,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = if (item.isMahalulQiyam) FontWeight.Bold else FontWeight.Medium,
                                        color = if (item.isMahalulQiyam) cs.primary else cs.onSurface,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = item.fashalLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = cs.onSurfaceVariant
                                    )
                                }
                                if (item.isMahalulQiyam) {
                                    LiquidGlassBadge(text = "Qiyam", color = cs.primary)
                                }
                            }
                        }
                    }
                }
            }
        }

        LazyColumn(
            state = listState,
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
                            onClick = { selectedKitab = null },
                            modifier = Modifier.testTag("maulid_back_btn")
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Kembali")
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = currentKitab.title,
                                style = MaterialTheme.typography.titleLarge,
                                color = cs.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = currentKitab.author,
                                style = MaterialTheme.typography.labelSmall,
                                color = cs.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(
                            onClick = { showMaulidSettings = true },
                            modifier = Modifier.testTag("maulid_settings_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Tune,
                                contentDescription = "Pengaturan bacaan maulid",
                                tint = cs.primary
                            )
                        }
                        LiquidGlassBadge(
                            text = "${if (isLoading) currentKitab.expectedCount else kitabItems.size} Bagian",
                            color = cs.primary
                        )
                    }
                }
            }

            item {
                if (!isLoading && kitabItems.isNotEmpty()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            onClick = { showFashalSheet = true },
                            shape = RoundedCornerShape(14.dp),
                            color = cs.surfaceContainerHigh,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("maulid_fashal_picker_btn")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Rounded.FormatListBulleted,
                                    contentDescription = null,
                                    tint = cs.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    "Daftar Fashal",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = cs.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        if (qiyamIndex >= 0) {
                            Surface(
                                onClick = {
                                    scope.launch {
                                        listState.animateScrollToItem(qiyamIndex + 2)
                                    }
                                },
                                shape = RoundedCornerShape(14.dp),
                                color = cs.primary.copy(alpha = 0.14f),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("maulid_jump_qiyam_btn")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        Icons.Rounded.Star,
                                        contentDescription = null,
                                        tint = cs.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        "Mahalul Qiyam",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = cs.primary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (isLoading) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 48.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            CircularProgressIndicator(color = cs.primary)
                            Text(
                                "Memuat teks lengkap ${currentKitab.title}...",
                                style = MaterialTheme.typography.bodySmall,
                                color = cs.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(kitabItems, key = { it.id }) { section ->
                    MaulidItemCard(
                        item = section,
                        arabicFontFamily = activeFont.fontFamily,
                        arabicFontSizeSp = arabicFontSize,
                        arabicLineHeight = arabicLineHeight,
                        lineByLine = settings.maulidLineByLine,
                        showLatin = settings.maulidShowLatin,
                        showTranslation = settings.maulidShowTranslation,
                        onCopy = {
                            val formatted = formatMaulidText(section)
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            clipboard.setPrimaryClip(ClipData.newPlainText(section.title, formatted))
                            Toast.makeText(context, "${section.title} disalin", Toast.LENGTH_SHORT).show()
                        },
                        onShare = {
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, section.title)
                                putExtra(Intent.EXTRA_TEXT, formatMaulidText(section))
                            }
                            context.startActivity(Intent.createChooser(shareIntent, "Bagikan ${section.title}"))
                        }
                    )
                }

                // Prev / Next Kitab navigation
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (prevKitab != null) {
                            OutlinedButton(
                                onClick = { selectedKitab = prevKitab },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                            ) {
                                Icon(Icons.Rounded.ChevronLeft, contentDescription = null)
                                Text(prevKitab.title, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        } else {
                            Spacer(Modifier.weight(1f))
                        }
                        if (nextKitab != null) {
                            OutlinedButton(
                                onClick = { selectedKitab = nextKitab },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                            ) {
                                Text(nextKitab.title, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Icon(Icons.Rounded.ChevronRight, contentDescription = null)
                            }
                        } else {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
        }
        return
    }

    // Lazily load all kitabs when user starts typing a search query
    val q = query.trim().lowercase()
    LaunchedEffect(q) {
        if (q.isNotEmpty() && allLoadedItems == null) {
            isSearchingAll = true
            allLoadedItems = MaulidRepository.loadAll(context)
            isSearchingAll = false
        }
    }

    val matchingItems = remember(q, allLoadedItems) {
        val pool = allLoadedItems.orEmpty()
        if (q.isEmpty()) emptyList()
        else pool.filter { item ->
            item.title.lowercase().contains(q) ||
                item.fashalLabel.lowercase().contains(q) ||
                item.kitab.title.lowercase().contains(q) ||
                item.kitab.author.lowercase().contains(q) ||
                item.latin.lowercase().contains(q) ||
                item.translation.lowercase().contains(q)
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWide = maxWidth >= 560.dp
        val columns = if (isWide) 2 else 1

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = bottomPadding + 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        placeholder = { Text("Cari Simtudduror, Syaraful Anam, qasidah...") },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                        trailingIcon = {
                            if (query.isNotEmpty()) {
                                IconButton(
                                    onClick = { query = "" },
                                    modifier = Modifier.testTag("maulid_search_clear")
                                ) {
                                    Icon(Icons.Rounded.Close, contentDescription = "Hapus pencarian")
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("maulid_search_input")
                    )
                    Surface(
                        onClick = { showMaulidSettings = true },
                        shape = RoundedCornerShape(16.dp),
                        color = cs.surfaceContainerHigh,
                        modifier = Modifier
                            .size(52.dp)
                            .testTag("maulid_list_settings_btn")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Rounded.Tune,
                                contentDescription = "Pengaturan font & tampilan maulid",
                                tint = cs.primary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }

            if (q.isNotEmpty()) {
                if (isSearchingAll) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = cs.primary)
                        }
                    }
                } else if (matchingItems.isEmpty()) {
                    item {
                        LiquidGlassCard(modifier = Modifier.fillMaxWidth(), padding = 24.dp) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.Search,
                                    contentDescription = null,
                                    tint = cs.onSurfaceVariant,
                                    modifier = Modifier.size(36.dp)
                                )
                                Text("Bacaan maulid tidak ditemukan", style = MaterialTheme.typography.titleMedium)
                                TextButton(onClick = { query = "" }) {
                                    Text("Reset Pencarian")
                                }
                            }
                        }
                    }
                } else {
                    items(matchingItems, key = { it.id }) { section ->
                        MaulidItemCard(
                            item = section,
                            arabicFontFamily = activeFont.fontFamily,
                            arabicFontSizeSp = arabicFontSize,
                            arabicLineHeight = arabicLineHeight,
                            lineByLine = settings.maulidLineByLine,
                            showLatin = settings.maulidShowLatin,
                            showTranslation = settings.maulidShowTranslation,
                            onCopy = {
                                val formatted = formatMaulidText(section)
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                clipboard.setPrimaryClip(ClipData.newPlainText(section.title, formatted))
                                Toast.makeText(context, "${section.title} disalin", Toast.LENGTH_SHORT).show()
                            },
                            onShare = {
                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_SUBJECT, section.title)
                                    putExtra(Intent.EXTRA_TEXT, formatMaulidText(section))
                                }
                                context.startActivity(Intent.createChooser(shareIntent, "Bagikan ${section.title}"))
                            }
                        )
                    }
                }
            } else {
                val rows = MaulidKitab.entries.chunked(columns)
                items(rows) { rowKitabs ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        rowKitabs.forEach { kitab ->
                            LiquidGlassCard(
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("maulid_kitab_${kitab.name.lowercase()}"),
                                padding = 16.dp,
                                onClick = { selectedKitab = kitab }
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(cs.primary.copy(alpha = 0.14f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.AutoStories,
                                            contentDescription = null,
                                            tint = cs.primary,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = kitab.title,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = cs.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = kitab.author,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = cs.primary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Spacer(Modifier.height(2.dp))
                                        Text(
                                            text = kitab.subtitle,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = cs.onSurfaceVariant,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.Rounded.ChevronRight,
                                        contentDescription = "Buka ${kitab.title}",
                                        tint = cs.onSurfaceVariant
                                    )
                                }
                                Spacer(Modifier.height(8.dp))
                                LiquidGlassBadge(
                                    text = "${kitab.expectedCount} Bagian • Lengkap Offline",
                                    color = cs.secondary
                                )
                            }
                        }
                        if (rowKitabs.size < columns) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MaulidItemCard(
    item: MaulidSectionItem,
    arabicFontFamily: FontFamily,
    arabicFontSizeSp: Float,
    arabicLineHeight: TextUnit,
    lineByLine: Boolean,
    showLatin: Boolean,
    showTranslation: Boolean,
    onCopy: () -> Unit,
    onShare: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val arabicLines = remember(item.arabic, lineByLine) {
        if (!lineByLine) emptyList()
        else splitMaulidIntoLines(item.arabic)
    }

    LiquidGlassCard(modifier = Modifier.fillMaxWidth(), padding = 16.dp) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                LiquidGlassBadge(
                    text = "${item.kitab.title} • ${item.fashalLabel}",
                    color = if (item.isMahalulQiyam) cs.tertiary else cs.primary
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = cs.onSurface
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onCopy, modifier = Modifier.testTag("maulid_copy_${item.id}")) {
                    Icon(
                        imageVector = Icons.Rounded.ContentCopy,
                        contentDescription = "Salin ${item.title}",
                        tint = cs.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
                IconButton(onClick = onShare, modifier = Modifier.testTag("maulid_share_${item.id}")) {
                    Icon(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = "Bagikan ${item.title}",
                        tint = cs.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            if (lineByLine && arabicLines.isNotEmpty()) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    arabicLines.forEachIndexed { idx, line ->
                        Text(
                            text = line,
                            fontFamily = arabicFontFamily,
                            fontSize = arabicFontSizeSp.sp,
                            lineHeight = arabicLineHeight,
                            color = cs.onSurface,
                            textAlign = TextAlign.Right,
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (idx < arabicLines.lastIndex) {
                            HorizontalDivider(color = cs.outlineVariant.copy(alpha = 0.16f))
                        }
                    }
                }
            } else {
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
        }

        if (showLatin && item.latin.isNotBlank()) {
            Spacer(Modifier.height(12.dp))
            HorizontalDivider(color = cs.outlineVariant.copy(alpha = 0.35f))
            Spacer(Modifier.height(10.dp))
            Text(
                text = item.latin,
                style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic),
                color = cs.primary
            )
        }

        if (showTranslation && item.translation.isNotBlank()) {
            Spacer(Modifier.height(8.dp))
            Text(
                text = item.translation,
                style = MaterialTheme.typography.bodyMedium,
                color = cs.onSurfaceVariant
            )
        }
    }
}

private fun splitMaulidIntoLines(text: String): List<String> {
    val rawLines = text
        .replace("۝", "۝\n")
        .replace("۞", "\n۞ ")
        .replace(" • ", "\n")
        .replace("\r\n", "\n")
        .split('\n')
        .map { it.trim() }
        .filter { it.isNotEmpty() }

    if (rawLines.size >= 2) return rawLines

    // Fallback: split very long single-paragraph Arabic text on natural poetic delimiters
    val parts = text.split(Regex("(?<=[،؛.!؟])\\s+"))
        .map { it.trim() }
        .filter { it.isNotEmpty() }
    return if (parts.size >= 2) parts else listOf(text.trim())
}

private fun formatMaulidText(item: MaulidSectionItem): String {
    return buildString {
        append(item.kitab.title).append(" — ").append(item.title)
        append(" (").append(item.fashalLabel).append(")\n\n")
        append(item.arabic)
        if (item.latin.isNotBlank()) {
            append("\n\n").append(item.latin)
        }
        if (item.translation.isNotBlank()) {
            append("\n\nRingkasan / Arti: ").append(item.translation)
        }
    }
}
