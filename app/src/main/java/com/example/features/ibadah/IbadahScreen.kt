package com.example.features.ibadah

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.core.content.ContextCompat
import com.example.core.utils.DeviceLocationHelper
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.HarmoniViewModel
import com.example.core.utils.Formatters
import com.example.core.utils.HijriCalendar
import com.example.core.utils.PrayerTimeCalculator
import com.example.core.notifications.AdzanSoundOption
import com.example.ui.theme.HarmoniTabTransition
import com.example.ui.theme.IncomeEmerald
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.LpmqIsepMisbahFontFamily
import com.example.ui.theme.LiquidGlassBadge
import com.example.ui.theme.LiquidGlassCard
import com.example.ui.theme.LiquidGlassSegmentedTabs
import com.example.ui.theme.LocalLiquidGlassConfig
import com.example.ui.theme.QuranFontOption
import java.util.Calendar
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun IbadahScreen(
    viewModel: HarmoniViewModel,
    contentPadding: PaddingValues,
    isLandscape: Boolean = false
) {
    val subTab by viewModel.ibadahSubTab.collectAsStateWithLifecycle()
    val cs = MaterialTheme.colorScheme

    val tabs = remember {
        listOf("Al-Qur'an", "Jadwal Solat", "Doa & Wirid", "Maulid", "Tajwid")
    }

    Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    start = if (isLandscape) 12.dp else 16.dp,
                    end = if (isLandscape) 12.dp else 16.dp,
                    top = contentPadding.calculateTopPadding() + if (isLandscape) 4.dp else 10.dp
                )
        ) {
            if (isLandscape) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Ibadah",
                        style = MaterialTheme.typography.titleLarge,
                        color = cs.onSurface,
                        maxLines = 1
                    )
                    LiquidGlassSegmentedTabs(
                        tabs = tabs,
                        selectedIndex = subTab,
                        onSelect = { viewModel.setIbadahSubTab(it) },
                        tagPrefix = "ibadah_tab",
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(8.dp))
            } else {
                Text(
                    text = "Ibadah & Waktu",
                    style = MaterialTheme.typography.headlineMedium,
                    color = cs.onSurface
                )
                Spacer(Modifier.height(10.dp))
                LiquidGlassSegmentedTabs(
                    tabs = tabs,
                    selectedIndex = subTab,
                    onSelect = { viewModel.setIbadahSubTab(it) },
                    tagPrefix = "ibadah_tab"
                )
                Spacer(Modifier.height(12.dp))
            }

            HarmoniTabTransition(
                targetIndex = subTab,
                label = "ibadah_content",
                modifier = Modifier.weight(1f)
            ) { index ->
                when (index) {
                    0 -> QuranSection(viewModel, contentPadding.calculateBottomPadding())
                    1 -> PrayerScheduleSection(viewModel, contentPadding.calculateBottomPadding())
                    2 -> DoaWiridSection(viewModel, contentPadding.calculateBottomPadding())
                    3 -> MaulidSection(viewModel, contentPadding.calculateBottomPadding())
                    else -> TajwidMakhrajSection(contentPadding.calculateBottomPadding())
                }
            }
    }
}

@Composable
private fun QuranSection(viewModel: HarmoniViewModel, bottomPadding: androidx.compose.ui.unit.Dp) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val bookmarks by viewModel.bookmarks.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val cs = MaterialTheme.colorScheme

    var query by remember { mutableStateOf("") }
    var filterMode by remember { mutableIntStateOf(0) } // 0: Semua, 1: Tersimpan, 2: Bookmark
    var selectedSurah by remember { mutableStateOf<SurahInfo?>(null) }
    var tasbihCount by remember { mutableIntStateOf(0) }
    var tasbihTarget by remember { mutableIntStateOf(33) } // 0 = bebas (∞)
    var dzikirIdx by remember { mutableIntStateOf(0) }
    val haptic = LocalHapticFeedback.current

    var cachedSurahs by remember { mutableStateOf<Set<Int>>(emptySet()) }
    var isDownloadingAll by remember { mutableStateOf(false) }
    var downloadDone by remember { mutableIntStateOf(0) }
    var downloadTotal by remember { mutableIntStateOf(114) }
    var downloadCurrentName by remember { mutableStateOf("") }
    var downloadJob by remember { mutableStateOf<Job?>(null) }

    LaunchedEffect(Unit) {
        cachedSurahs = QuranOfflineRepository.getCachedSurahNumbers(context)
    }

    val offlineReadySet = remember(cachedSurahs) {
        cachedSurahs + QuranData.surahs
            .filter { QuranOfflineRepository.hasBundledFullSurah(it) }
            .map { it.number }
    }

    if (selectedSurah != null) {
        val surah = selectedSurah!!
        BackHandler { selectedSurah = null }
        DisposableEffect(Unit) {
            viewModel.setInReaderView(true)
            onDispose { viewModel.setInReaderView(false) }
        }
        val isBookmarked = bookmarks.any { it.surahNumber == surah.number }
        val activeFont = remember(settings.quranFontKey) { QuranFontOption.fromKey(settings.quranFontKey) }
        val arabicFontSize = (settings.quranFontSizeSp + activeFont.sizeOffsetSp).coerceAtLeast(16f)

        var displayedAyat by remember(surah.number) { mutableStateOf(surah.ayat) }
        var isLoadingAyat by remember(surah.number) { mutableStateOf(false) }
        var isLoadedComplete by remember(surah.number) {
            mutableStateOf(QuranOfflineRepository.hasBundledFullSurah(surah))
        }
        var loadError by remember(surah.number) { mutableStateOf<String?>(null) }
        var reloadTick by remember(surah.number) { mutableIntStateOf(0) }
        var showQuranSettingsSheet by remember { mutableStateOf(false) }
        var showReciterDialog by remember { mutableStateOf(false) }
        var selectedAyahForTajwid by remember(surah.number) { mutableStateOf<Ayah?>(null) }
        val readingMode = settings.quranReadingMode
        val isDark = LocalLiquidGlassConfig.current.isDark
        val activeReciter = remember(settings.quranReciterKey) { QuranReciter.fromKey(settings.quranReciterKey) }
        val audioState by QuranAudioPlayer.state.collectAsStateWithLifecycle()
        val isThisSurahPlaying = audioState.surahNumber == surah.number && (audioState.isPlaying || audioState.isLoading)

        DisposableEffect(surah.number) {
            onDispose {
                if (QuranAudioPlayer.state.value.surahNumber == surah.number) {
                    QuranAudioPlayer.stop()
                }
            }
        }

        LaunchedEffect(audioState.errorMessage) {
            audioState.errorMessage?.let { msg ->
                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            }
        }

        if (showReciterDialog) {
            QuranReciterPickerDialog(
                selectedKey = settings.quranReciterKey,
                onSelectReciter = { key -> viewModel.setQuranReciterKey(key) },
                onDismiss = { showReciterDialog = false }
            )
        }

        if (selectedAyahForTajwid != null) {
            AyahTajwidMakhrajSheet(
                surahName = surah.name,
                ayah = selectedAyahForTajwid!!,
                arabicFontFamily = activeFont.fontFamily,
                onOpenFullGuide = {
                    selectedSurah = null
                    viewModel.setIbadahSubTab(4)
                },
                onDismiss = { selectedAyahForTajwid = null }
            )
        }

        if (showQuranSettingsSheet) {
            ArabicReadingSettingsSheet(
                title = "Pengaturan Baca Al-Qur'an",
                arabicFontFamily = activeFont.fontFamily,
                fontSizeSp = settings.quranFontSizeSp,
                lineHeightMultiplier = activeFont.lineHeightMultiplier,
                showLatin = settings.quranShowLatin,
                showTranslation = settings.quranShowTranslation,
                readingMode = readingMode,
                onReadingModeChange = { viewModel.setQuranReadingMode(it) },
                showTajwid = settings.quranShowTajwid,
                onShowTajwidChange = { viewModel.setQuranShowTajwid(it) },
                onFontSizeChange = { size ->
                    viewModel.setQuranPrefs(size, settings.quranShowLatin, settings.quranShowTranslation)
                },
                onShowLatinChange = { show ->
                    viewModel.setQuranPrefs(settings.quranFontSizeSp, show, settings.quranShowTranslation)
                },
                onShowTranslationChange = { show ->
                    viewModel.setQuranPrefs(settings.quranFontSizeSp, settings.quranShowLatin, show)
                },
                onDismiss = { showQuranSettingsSheet = false }
            )
        }

        LaunchedEffect(surah.number, reloadTick) {
            viewModel.setLastRead(surah.number, 1)
            loadError = null

            val cached = QuranOfflineRepository.loadCachedAyat(context, surah.number)
            if (cached != null && cached.isNotEmpty()) {
                displayedAyat = cached
                isLoadedComplete = true
                isLoadingAyat = false
                if (!cachedSurahs.contains(surah.number)) {
                    cachedSurahs = cachedSurahs + surah.number
                }
                return@LaunchedEffect
            }

            if (QuranOfflineRepository.hasBundledFullSurah(surah) && reloadTick == 0) {
                displayedAyat = surah.ayat
                isLoadedComplete = true
                isLoadingAyat = false
                return@LaunchedEffect
            }

            isLoadingAyat = true
            val res = QuranOfflineRepository.fetchAndCacheSurah(context, surah.number)
            isLoadingAyat = false
            res.onSuccess { fetched ->
                displayedAyat = fetched
                isLoadedComplete = true
                loadError = null
                cachedSurahs = cachedSurahs + surah.number
            }.onFailure { err ->
                loadError = err.message ?: "Tidak dapat terhubung ke server Al-Qur'an. Periksa koneksi internet Anda."
            }
        }

        val prevSurah = remember(surah.number) { QuranData.surahs.getOrNull(surah.number - 2) }
        val nextSurah = remember(surah.number) { QuranData.surahs.getOrNull(surah.number) }
        val quranArabicStyle = remember(activeFont, arabicFontSize) {
            TextStyle(
                fontFamily = activeFont.fontFamily,
                fontSize = arabicFontSize.sp,
                lineHeight = (arabicFontSize * activeFont.lineHeightMultiplier).sp,
                letterSpacing = 0.sp,
                textDirection = TextDirection.Rtl,
                fontFeatureSettings = "kern, liga, clig, mark, mkmk",
                platformStyle = PlatformTextStyle(includeFontPadding = true)
            )
        }
        val mushafFullText = remember(displayedAyat) {
            displayedAyat.joinToString(separator = " ") { ayah ->
                "${ayah.arabic.trim()} ﴿${toArabicIndicDigits(ayah.number)}﴾"
            }
        }
        val mushafChunks = remember(displayedAyat) {
            displayedAyat.chunked(5).mapIndexed { idx, chunk ->
                idx to chunk.joinToString(separator = " ") { ayah ->
                    "${ayah.arabic.trim()} ﴿${toArabicIndicDigits(ayah.number)}﴾"
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = bottomPadding + 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                LiquidGlassCard(modifier = Modifier.fillMaxWidth(), padding = 12.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        IconButton(onClick = { selectedSurah = null }) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Kembali")
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                            Text(
                                text = surah.arabicName,
                                style = quranArabicStyle.copy(
                                    fontSize = (26f + activeFont.sizeOffsetSp).sp,
                                    lineHeight = ((26f + activeFont.sizeOffsetSp) * 1.7f).sp
                                ),
                                color = cs.primary
                            )
                            Text(
                                text = "${surah.name} • ${surah.meaning}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = cs.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${surah.revelation} • ${surah.ayahCount} Ayat • Juz ${surah.juz}",
                                style = MaterialTheme.typography.labelSmall,
                                color = cs.onSurfaceVariant
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { showQuranSettingsSheet = true },
                                modifier = Modifier.testTag("quran_open_settings_btn")
                            ) {
                                Icon(
                                    Icons.Rounded.Tune,
                                    contentDescription = "Pengaturan font & mode baca",
                                    tint = cs.primary
                                )
                            }
                            IconButton(
                                onClick = { viewModel.toggleBookmark(surah.number, surah.name, 1, isBookmarked) },
                                modifier = Modifier.testTag("quran_bookmark_btn")
                            ) {
                                Icon(
                                    if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                    contentDescription = "Tandai Surah",
                                    tint = if (isBookmarked) cs.primary else cs.onSurfaceVariant
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    LiquidGlassSegmentedTabs(
                        tabs = listOf("Per Ayat", "Per Surah"),
                        selectedIndex = readingMode,
                        onSelect = { viewModel.setQuranReadingMode(it) },
                        tagPrefix = "quran_mode"
                    )
                    Spacer(Modifier.height(10.dp))
                    // Audio Murottal & Qari Selector Bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(cs.primary.copy(alpha = 0.09f))
                            .border(1.dp, cs.primary.copy(alpha = 0.24f), RoundedCornerShape(16.dp))
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { showReciterDialog = true }
                                .padding(horizontal = 4.dp, vertical = 4.dp)
                                .testTag("quran_reciter_picker_btn")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.VolumeUp,
                                    contentDescription = null,
                                    tint = cs.primary,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = if (isThisSurahPlaying && audioState.ayahNumber != null) {
                                        "Memutar Ayat ${audioState.ayahNumber}/${surah.ayahCount}"
                                    } else {
                                        "Qari Murottal"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = cs.primary,
                                    maxLines = 1
                                )
                            }
                            Text(
                                text = activeReciter.displayName,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium,
                                color = cs.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (isThisSurahPlaying && audioState.ayahNumber != null) {
                            val curAyah = audioState.ayahNumber!!
                            IconButton(
                                onClick = {
                                    if (curAyah > 1) {
                                        QuranAudioPlayer.playAyah(
                                            context, surah.number, curAyah - 1, surah.ayahCount, activeReciter, autoAdvance = true
                                        )
                                    }
                                },
                                enabled = curAyah > 1
                            ) {
                                Icon(Icons.Rounded.SkipPrevious, contentDescription = "Ayat sebelumnya", tint = if (curAyah > 1) cs.primary else cs.onSurfaceVariant.copy(alpha = 0.4f))
                            }
                        }
                        Surface(
                            onClick = {
                                if (isThisSurahPlaying) {
                                    QuranAudioPlayer.stop()
                                } else {
                                    QuranAudioPlayer.playAyah(
                                        context = context,
                                        surahNumber = surah.number,
                                        ayahNumber = 1,
                                        totalAyat = surah.ayahCount,
                                        reciter = activeReciter,
                                        autoAdvance = true
                                    )
                                }
                            },
                            shape = CircleShape,
                            color = cs.primary,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("quran_play_surah_btn")
                        ) {
                            Box(
                                modifier = Modifier.size(38.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isThisSurahPlaying && audioState.isLoading) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(18.dp),
                                        strokeWidth = 2.dp,
                                        color = cs.onPrimary
                                    )
                                } else {
                                    Icon(
                                        imageVector = if (isThisSurahPlaying) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                                        contentDescription = if (isThisSurahPlaying) "Hentikan murottal" else "Putar surah",
                                        tint = cs.onPrimary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                        if (isThisSurahPlaying && audioState.ayahNumber != null) {
                            val curAyah = audioState.ayahNumber!!
                            IconButton(
                                onClick = {
                                    if (curAyah < surah.ayahCount) {
                                        QuranAudioPlayer.playAyah(
                                            context, surah.number, curAyah + 1, surah.ayahCount, activeReciter, autoAdvance = true
                                        )
                                    }
                                },
                                enabled = curAyah < surah.ayahCount
                            ) {
                                Icon(Icons.Rounded.SkipNext, contentDescription = "Ayat berikutnya", tint = if (curAyah < surah.ayahCount) cs.primary else cs.onSurfaceVariant.copy(alpha = 0.4f))
                            }
                        }
                    }
                    if (settings.quranShowTajwid) {
                        Spacer(Modifier.height(10.dp))
                        HorizontalDivider(color = cs.outlineVariant.copy(alpha = 0.25f))
                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Legenda Warna Tajwid",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = cs.onSurfaceVariant
                            )
                            Text(
                                text = "Ketuk warna untuk info",
                                style = MaterialTheme.typography.labelSmall,
                                color = cs.primary.copy(alpha = 0.85f)
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        TajwidLegendStrip(
                            onOpenFullGuide = {
                                selectedSurah = null
                                viewModel.setIbadahSubTab(4)
                            }
                        )
                    }
                }
            }

            if (isLoadingAyat) {
                item {
                    LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.5.dp)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    "Memuat Surah ${surah.name}...",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = cs.onSurface
                                )
                                Text(
                                    "Setelah dimuat, seluruh ${surah.ayahCount} ayat akan tersimpan offline otomatis.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = cs.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            } else if (loadError != null && !isLoadedComplete) {
                item {
                    LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Gagal memuat Surah ${surah.name}",
                            style = MaterialTheme.typography.titleMedium,
                            color = cs.onSurface,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = loadError ?: "Periksa koneksi internet Anda untuk mengunduh surah ini sekali saja agar bisa dibaca offline.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = cs.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(10.dp))
                        Button(
                            onClick = { reloadTick++ },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("quran_retry_load_btn")
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (displayedAyat.isNotEmpty()) "Coba Muat Lengkap (${surah.ayahCount} Ayat)" else "Coba Lagi")
                        }
                    }
                }
            } else if (isLoadedComplete) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        LiquidGlassBadge(
                            text = "Tersimpan Offline • ${displayedAyat.size} Ayat",
                            color = IncomeEmerald,
                            icon = Icons.Rounded.CloudDone
                        )
                    }
                }
            }

            if (displayedAyat.isNotEmpty()) {
                if (surah.number != 1 && surah.number != 9) {
                    item {
                        Text(
                            text = "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِيْمِ",
                            style = quranArabicStyle.copy(
                                fontSize = (arabicFontSize - 1f).coerceAtLeast(16f).sp,
                                lineHeight = ((arabicFontSize - 1f).coerceAtLeast(16f) * activeFont.lineHeightMultiplier).sp
                            ),
                            color = cs.primary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                        )
                    }
                }
                if (readingMode == 1) {
                    // Mode Per Surah: chunked into 5-ayah Mushaf blocks so long surahs (e.g. Al-Baqarah)
                    // render instantaneously without ANR, OOM, or MultiParagraph freezes.
                    item(key = "surah_mushaf_header_${surah.number}") {
                        LiquidGlassCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("quran_mushaf_card"),
                            padding = 14.dp
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    LiquidGlassBadge(
                                        text = "Per Surah • ${displayedAyat.size} Ayat",
                                        color = cs.primary
                                    )
                                    if (settings.quranShowTajwid) {
                                        LiquidGlassBadge(
                                            text = "Tajwid",
                                            color = IncomeEmerald
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = {
                                        val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                        cb.setPrimaryClip(ClipData.newPlainText(surah.name, "${surah.name}\n\n$mushafFullText"))
                                        Toast.makeText(context, "Surah ${surah.name} disalin", Toast.LENGTH_SHORT).show()
                                    }
                                ) {
                                    Icon(
                                        Icons.Rounded.ContentCopy,
                                        contentDescription = "Salin surah",
                                        tint = cs.onSurfaceVariant,
                                        modifier = Modifier.size(19.dp)
                                    )
                                }
                            }
                        }
                    }
                    items(
                        items = mushafChunks,
                        key = { (idx, _) -> "surah_mushaf_chunk_${surah.number}_$idx" }
                    ) { (_, chunkText) ->
                        LiquidGlassCard(
                            modifier = Modifier.fillMaxWidth(),
                            padding = 16.dp
                        ) {
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                if (settings.quranShowTajwid) {
                                    val annotatedChunk = remember(chunkText, isDark) {
                                        TajwidEngine.annotate(chunkText, isDark)
                                    }
                                    Text(
                                        text = annotatedChunk,
                                        style = quranArabicStyle,
                                        color = cs.onSurface,
                                        textAlign = TextAlign.Right,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                } else {
                                    Text(
                                        text = chunkText,
                                        style = quranArabicStyle,
                                        color = cs.onSurface,
                                        textAlign = TextAlign.Right,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                    }

                    if (settings.quranShowLatin || settings.quranShowTranslation) {
                        item(key = "surah_translation_${surah.number}") {
                            LiquidGlassCard(modifier = Modifier.fillMaxWidth(), padding = 16.dp) {
                                Text(
                                    text = when {
                                        settings.quranShowLatin && settings.quranShowTranslation -> "Latin & Terjemahan"
                                        settings.quranShowLatin -> "Transliterasi Latin"
                                        else -> "Terjemahan Bahasa Indonesia"
                                    },
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = cs.primary
                                )
                                Spacer(Modifier.height(10.dp))
                                displayedAyat.forEachIndexed { idx, ayah ->
                                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                        if (settings.quranShowLatin && ayah.latin.isNotBlank()) {
                                            Text(
                                                text = "${ayah.number}. ${ayah.latin}",
                                                style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic),
                                                color = cs.primary
                                            )
                                        }
                                        if (settings.quranShowTranslation && ayah.translation.isNotBlank()) {
                                            Text(
                                                text = "${if (settings.quranShowLatin) "" else "${ayah.number}. "}${ayah.translation}",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = cs.onSurfaceVariant
                                            )
                                        }
                                    }
                                    if (idx < displayedAyat.lastIndex) {
                                        HorizontalDivider(
                                            color = cs.outlineVariant.copy(alpha = 0.28f),
                                            modifier = Modifier.padding(vertical = 8.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else {
                    // Mode Per Ayat (clean structured card per ayah)
                    items(displayedAyat, key = { "${surah.number}_${it.number}" }) { ayah ->
                        val isAyahPlaying = audioState.surahNumber == surah.number &&
                            audioState.ayahNumber == ayah.number &&
                            (audioState.isPlaying || audioState.isLoading)
                        LiquidGlassCard(
                            modifier = Modifier.fillMaxWidth(),
                            tintColor = if (isAyahPlaying) cs.primary.copy(alpha = 0.14f) else null,
                            padding = 16.dp
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(if (isAyahPlaying) cs.primary else cs.primary.copy(alpha = 0.14f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "${ayah.number}",
                                            fontFamily = InterFontFamily,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (isAyahPlaying) cs.onPrimary else cs.primary,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Text(
                                        text = if (isAyahPlaying) "Memutar..." else "Ayat ${ayah.number}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (isAyahPlaying) cs.primary else cs.onSurfaceVariant,
                                        fontWeight = if (isAyahPlaying) FontWeight.SemiBold else FontWeight.Normal
                                    )
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    IconButton(
                                        onClick = {
                                            QuranAudioPlayer.toggleAyah(
                                                context = context,
                                                surahNumber = surah.number,
                                                ayahNumber = ayah.number,
                                                totalAyat = surah.ayahCount,
                                                reciter = activeReciter,
                                                autoAdvance = true
                                            )
                                        },
                                        modifier = Modifier.testTag("ayah_play_btn_${ayah.number}")
                                    ) {
                                        if (isAyahPlaying && audioState.isLoading) {
                                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                        } else {
                                            Icon(
                                                imageVector = if (isAyahPlaying) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                                                contentDescription = if (isAyahPlaying) "Hentikan ayat ${ayah.number}" else "Putar ayat ${ayah.number}",
                                                tint = if (isAyahPlaying) cs.error else cs.primary,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                    Surface(
                                        onClick = { selectedAyahForTajwid = ayah },
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (settings.quranShowTajwid) cs.primary.copy(alpha = 0.14f) else cs.surfaceVariant.copy(alpha = 0.55f),
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("ayah_tajwid_btn_${ayah.number}")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                                        ) {
                                            Icon(
                                                Icons.Rounded.RecordVoiceOver,
                                                contentDescription = "Tajwid & Makhraj ayat ${ayah.number}",
                                                tint = if (settings.quranShowTajwid) cs.primary else cs.onSurfaceVariant,
                                                modifier = Modifier.size(15.dp)
                                            )
                                            Text(
                                                text = "Tajwid",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.SemiBold,
                                                color = if (settings.quranShowTajwid) cs.primary else cs.onSurfaceVariant,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                    IconButton(
                                        onClick = {
                                            val payload = buildString {
                                                append("${surah.name} : ${ayah.number}\n\n")
                                                append(ayah.arabic)
                                                if (ayah.latin.isNotBlank()) append("\n\n").append(ayah.latin)
                                                if (ayah.translation.isNotBlank()) append("\n\nArtinya: ").append(ayah.translation)
                                            }
                                            val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                            cb.setPrimaryClip(ClipData.newPlainText("${surah.name} ${ayah.number}", payload))
                                            Toast.makeText(context, "${surah.name} ayat ${ayah.number} disalin", Toast.LENGTH_SHORT).show()
                                        }
                                    ) {
                                        Icon(
                                            Icons.Rounded.ContentCopy,
                                            contentDescription = "Salin ayat ${ayah.number}",
                                            tint = cs.onSurfaceVariant,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                            Spacer(Modifier.height(12.dp))
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                val ayahDisplay = "${ayah.arabic.trim()} ﴿${toArabicIndicDigits(ayah.number)}﴾"
                                if (settings.quranShowTajwid) {
                                    val annotatedAyah = remember(ayahDisplay, isDark) {
                                        TajwidEngine.annotate(ayahDisplay, isDark)
                                    }
                                    Text(
                                        text = annotatedAyah,
                                        style = quranArabicStyle,
                                        color = cs.onSurface,
                                        textAlign = TextAlign.Right,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                } else {
                                    Text(
                                        text = ayahDisplay,
                                        style = quranArabicStyle,
                                        color = cs.onSurface,
                                        textAlign = TextAlign.Right,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                            if ((settings.quranShowLatin && ayah.latin.isNotBlank()) ||
                                (settings.quranShowTranslation && ayah.translation.isNotBlank())
                            ) {
                                Spacer(Modifier.height(12.dp))
                                HorizontalDivider(color = cs.outlineVariant.copy(alpha = 0.28f))
                                Spacer(Modifier.height(10.dp))
                            }
                            if (settings.quranShowLatin && ayah.latin.isNotBlank()) {
                                Text(
                                    text = ayah.latin,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic),
                                    color = cs.primary
                                )
                            }
                            if (settings.quranShowTranslation && ayah.translation.isNotBlank()) {
                                Spacer(Modifier.height(if (settings.quranShowLatin && ayah.latin.isNotBlank()) 6.dp else 0.dp))
                                Text(
                                    text = ayah.translation,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = cs.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // Prev / Next Surah navigation
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { if (prevSurah != null) selectedSurah = prevSurah },
                        enabled = prevSurah != null,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.ChevronLeft, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(prevSurah?.name ?: "Awal", maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    Button(
                        onClick = { if (nextSurah != null) selectedSurah = nextSurah },
                        enabled = nextSurah != null,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(nextSurah?.name ?: "Selesai", maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Spacer(Modifier.width(4.dp))
                        Icon(Icons.Rounded.ChevronRight, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
        return
    }

    val filtered = remember(query, filterMode, bookmarks, offlineReadySet) {
        QuranData.surahs.filter { s ->
            val matchQuery = query.isBlank() ||
                s.name.contains(query, ignoreCase = true) ||
                s.meaning.contains(query, ignoreCase = true) ||
                s.number.toString() == query.trim()
            val matchFilter = when (filterMode) {
                1 -> offlineReadySet.contains(s.number)
                2 -> bookmarks.any { it.surahNumber == s.number }
                else -> true
            }
            matchQuery && matchFilter
        }
    }

    val currentDzikir = QuranData.dailyDzikir[dzikirIdx]

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = bottomPadding + 24.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Offline Download Card for all 114 surahs
        item {
            val savedCount = offlineReadySet.size
            val allSaved = savedCount >= 114
            LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = if (allSaved) Icons.Rounded.CloudDone else Icons.Rounded.CloudDownload,
                        contentDescription = null,
                        tint = if (allSaved) IncomeEmerald else cs.primary
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (allSaved) "Semua 114 Surah Siap Offline" else "Al-Qur'an 114 Surah",
                            style = MaterialTheme.typography.titleMedium,
                            color = cs.onSurface
                        )
                        Text(
                            text = if (isDownloadingAll) {
                                "Mengunduh $downloadDone/$downloadTotal • $downloadCurrentName"
                            } else {
                                "$savedCount / 114 surah tersimpan offline. Ketuk surah apa saja untuk membuka."
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = cs.onSurfaceVariant
                        )
                    }
                    if (!allSaved) {
                        if (isDownloadingAll) {
                            TextButton(onClick = {
                                downloadJob?.cancel()
                                isDownloadingAll = false
                            }) {
                                Text("Batal")
                            }
                        } else {
                            Button(
                                onClick = {
                                    isDownloadingAll = true
                                    downloadDone = cachedSurahs.size
                                    downloadTotal = 114
                                    downloadJob = scope.launch {
                                        val res = QuranOfflineRepository.downloadAllSurahs(
                                            context = context,
                                            alreadyCached = cachedSurahs
                                        ) { done, total, name ->
                                            downloadDone = done
                                            downloadTotal = total
                                            downloadCurrentName = name
                                        }
                                        cachedSurahs = QuranOfflineRepository.getCachedSurahNumbers(context)
                                        isDownloadingAll = false
                                        res.onSuccess { count ->
                                            Toast.makeText(
                                                context,
                                                "Selesai! $count surah baru tersimpan offline.",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }.onFailure { err ->
                                            Toast.makeText(
                                                context,
                                                err.message ?: "Gagal mengunduh surah. Periksa koneksi internet.",
                                                Toast.LENGTH_LONG
                                            ).show()
                                        }
                                    }
                                },
                                modifier = Modifier.testTag("quran_download_all_btn")
                            ) {
                                Text("Unduh")
                            }
                        }
                    }
                }
                if (isDownloadingAll) {
                    Spacer(Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { (downloadDone.toFloat() / downloadTotal.coerceAtLeast(1)).coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // Tasbih / Dzikir Digital Card
        item {
            val progress = if (tasbihTarget > 0) (tasbihCount % tasbihTarget).let { if (it == 0 && tasbihCount > 0) 1f else it.toFloat() / tasbihTarget } else 0f
            val cycleDone = tasbihTarget > 0 && tasbihCount > 0 && tasbihCount % tasbihTarget == 0
            val cycleNumber = if (tasbihTarget > 0) tasbihCount / tasbihTarget else 0
            val trackColor = cs.primary.copy(alpha = 0.14f)
            val ringColor = if (cycleDone) IncomeEmerald else cs.primary
            val isLite = LocalLiquidGlassConfig.current.liteMode

            LiquidGlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("quran_tasbih_card"),
                padding = 16.dp,
                onClick = {
                    val next = tasbihCount + 1
                    tasbihCount = next
                    if (tasbihTarget > 0 && next % tasbihTarget == 0) {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    } else {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    }
                }
            ) {
                // Header: Badge + Putaran on left, Reset & Next on right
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
                        LiquidGlassBadge(
                            text = "Dzikir Digital",
                            color = ringColor
                        )
                        if (cycleNumber > 0) {
                            LiquidGlassBadge(
                                text = "${cycleNumber}×",
                                color = IncomeEmerald
                            )
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { tasbihCount = 0 },
                            modifier = Modifier.testTag("quran_tasbih_reset_btn")
                        ) {
                            Icon(
                                Icons.Rounded.Refresh,
                                contentDescription = "Reset hitungan dzikir",
                                tint = cs.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        IconButton(
                            onClick = {
                                dzikirIdx = (dzikirIdx + 1) % QuranData.dailyDzikir.size
                                tasbihCount = 0
                            },
                            modifier = Modifier.testTag("quran_tasbih_next_btn")
                        ) {
                            Icon(
                                Icons.Rounded.SkipNext,
                                contentDescription = "Ganti bacaan dzikir",
                                tint = cs.primary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }

                Spacer(Modifier.height(8.dp))

                // Centered Dzikir Text (full width so long Arabic stays neat)
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Text(
                            text = currentDzikir.first,
                            fontFamily = LpmqIsepMisbahFontFamily,
                            fontSize = 28.sp,
                            lineHeight = 44.sp,
                            color = cs.primary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    Text(
                        text = currentDzikir.second,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = cs.onSurface,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = currentDzikir.third,
                        style = MaterialTheme.typography.labelSmall,
                        color = cs.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(Modifier.height(14.dp))

                // Centered Circular Progress Counter
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier.size(108.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val strokeW = 8.dp.toPx()
                            drawArc(
                                color = trackColor,
                                startAngle = 0f,
                                sweepAngle = 360f,
                                useCenter = false,
                                style = Stroke(width = strokeW, cap = StrokeCap.Round)
                            )
                            val sweep = if (tasbihTarget > 0) progress * 360f else 360f
                            if (sweep > 0f) {
                                drawArc(
                                    color = if (tasbihTarget > 0) ringColor else cs.primary.copy(alpha = 0.45f),
                                    startAngle = -90f,
                                    sweepAngle = sweep,
                                    useCenter = false,
                                    style = Stroke(width = strokeW, cap = StrokeCap.Round)
                                )
                            }
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "$tasbihCount",
                                fontFamily = InterFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 30.sp,
                                color = ringColor
                            )
                            Text(
                                text = if (tasbihTarget > 0) "/ $tasbihTarget" else "Bebas",
                                style = MaterialTheme.typography.labelSmall,
                                color = cs.onSurfaceVariant
                            )
                        }
                    }

                    Text(
                        text = if (cycleDone) {
                            "Putaran selesai • Ketuk untuk lanjut"
                        } else {
                            "${dzikirIdx + 1}/${QuranData.dailyDzikir.size} • Ketuk untuk menghitung"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (cycleDone) IncomeEmerald else cs.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(Modifier.height(12.dp))
                HorizontalDivider(color = cs.outlineVariant.copy(alpha = 0.25f))
                Spacer(Modifier.height(10.dp))

                // Evenly spaced target selector bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            if (isLite) cs.surfaceContainerHigh
                            else cs.surfaceVariant.copy(alpha = 0.45f)
                        )
                        .padding(3.dp),
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    listOf(33 to "33", 99 to "99", 100 to "100", 0 to "Bebas").forEach { (value, label) ->
                        val selected = tasbihTarget == value
                        Surface(
                            onClick = { tasbihTarget = value },
                            shape = RoundedCornerShape(11.dp),
                            color = if (selected) cs.primary else Color.Transparent,
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontFamily = InterFontFamily,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    ),
                                    color = if (selected) cs.onPrimary else cs.onSurfaceVariant,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }

        // Search Bar & Filter Chips
        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Cari surah, arti, atau nomor...") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("quran_search_input")
            )
            Spacer(Modifier.height(8.dp))
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
            ) {
                item {
                    FilterChip(selected = filterMode == 0, onClick = { filterMode = 0 }, label = { Text("Semua (114)") })
                }
                item {
                    FilterChip(selected = filterMode == 1, onClick = { filterMode = 1 }, label = { Text("Tersimpan (${offlineReadySet.size})") })
                }
                item {
                    FilterChip(selected = filterMode == 2, onClick = { filterMode = 2 }, label = { Text("Bookmark (${bookmarks.size})") })
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        "Belum ada surah yang cocok dengan filter ini.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = cs.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        items(filtered, key = { it.number }) { surah ->
            val bookmarked = bookmarks.any { it.surahNumber == surah.number }
            val isOfflineReady = offlineReadySet.contains(surah.number)
            LiquidGlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("surah_item_${surah.number}"),
                padding = 14.dp,
                onClick = { selectedSurah = surah }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(cs.primary.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${surah.number}",
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = cs.primary,
                            fontSize = 13.sp
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = surah.name,
                                style = MaterialTheme.typography.titleMedium,
                                color = cs.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (isOfflineReady) {
                                LiquidGlassBadge(text = "Offline", color = IncomeEmerald)
                            }
                        }
                        Text(
                            text = "${surah.meaning} • ${surah.ayahCount} ayat • ${surah.revelation}",
                            style = MaterialTheme.typography.labelSmall,
                            color = cs.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                    Text(
                        text = surah.arabicName,
                        fontFamily = LpmqIsepMisbahFontFamily,
                        fontSize = 21.sp,
                        color = cs.primary
                    )
                    if (bookmarked) {
                        Icon(
                            Icons.Rounded.Bookmark,
                            contentDescription = "Ditandai",
                            tint = cs.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PrayerScheduleSection(viewModel: HarmoniViewModel, bottomPadding: androidx.compose.ui.unit.Dp) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val cs = MaterialTheme.colorScheme
    var isLocating by remember { mutableStateOf(false) }
    var showEditRegionDialog by remember { mutableStateOf(false) }
    var showAdzanPicker by remember { mutableStateOf(false) }
    var reminderTargetPrayer by remember { mutableStateOf<String?>(null) }
    val activeAdzan = remember(settings.adzanSoundKey) { AdzanSoundOption.fromKey(settings.adzanSoundKey) }

    if (showAdzanPicker) {
        AdzanSoundPickerDialog(
            alarmEnabled = settings.prayerAlarmEnabled,
            selectedKey = settings.adzanSoundKey,
            onAlarmEnabledChange = { viewModel.setPrayerAlarmEnabled(it) },
            onSelectSound = { key -> viewModel.setAdzanSoundKey(key) },
            onDismiss = { showAdzanPicker = false }
        )
    }

    val now = remember { Calendar.getInstance() }
    val city = remember(
        settings.selectedCityId,
        settings.useCustomLocation,
        settings.customVillage,
        settings.customDistrict,
        settings.customRegency,
        settings.customProvince,
        settings.customLatitude,
        settings.customLongitude,
        settings.customUtcOffset
    ) {
        PrayerTimeCalculator.resolveActiveLocation(
            cityId = settings.selectedCityId,
            useCustomLocation = settings.useCustomLocation,
            village = settings.customVillage,
            district = settings.customDistrict,
            regency = settings.customRegency,
            province = settings.customProvince,
            latitude = settings.customLatitude,
            longitude = settings.customLongitude,
            utcOffsetHours = settings.customUtcOffset
        )
    }
    val schedule = remember(city) { PrayerTimeCalculator.calculate(city, now) }
    val (nextPrayer, minutesLeft) = remember(schedule) { PrayerTimeCalculator.getNextPrayer(schedule, now) }

    if (showEditRegionDialog) {
        var villageInput by remember { mutableStateOf(if (settings.useCustomLocation) settings.customVillage else "") }
        var districtInput by remember { mutableStateOf(if (settings.useCustomLocation) settings.customDistrict else "") }
        var regencyInput by remember { mutableStateOf(if (settings.useCustomLocation) settings.customRegency else "") }
        var provinceInput by remember { mutableStateOf(if (settings.useCustomLocation) settings.customProvince else "") }

        AlertDialog(
            onDismissRequest = { showEditRegionDialog = false },
            title = {
                Text(
                    "Atur Lokasi Jadwal Solat",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Lengkapi alamat wilayah (Desa, Kecamatan, Kabupaten, Provinsi) yang ditampilkan pada jadwal solat.",
                        style = MaterialTheme.typography.bodySmall,
                        color = cs.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = villageInput,
                        onValueChange = { villageInput = it },
                        label = { Text("Desa / Kelurahan") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("prayer_input_village")
                    )
                    OutlinedTextField(
                        value = districtInput,
                        onValueChange = { districtInput = it },
                        label = { Text("Kecamatan") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("prayer_input_district")
                    )
                    OutlinedTextField(
                        value = regencyInput,
                        onValueChange = { regencyInput = it },
                        label = { Text("Kabupaten / Kota") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("prayer_input_regency")
                    )
                    OutlinedTextField(
                        value = provinceInput,
                        onValueChange = { provinceInput = it },
                        label = { Text("Provinsi") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("prayer_input_province")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.setCustomLocation(
                            village = villageInput,
                            district = districtInput,
                            regency = regencyInput,
                            province = provinceInput,
                            latitude = if (settings.useCustomLocation) settings.customLatitude else city.latitude,
                            longitude = if (settings.useCustomLocation) settings.customLongitude else city.longitude,
                            utcOffsetHours = if (settings.useCustomLocation) settings.customUtcOffset else city.utcOffsetHours
                        )
                        showEditRegionDialog = false
                        Toast.makeText(context, "Lokasi jadwal solat disimpan", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.testTag("prayer_save_region_btn")
                ) {
                    Text("Simpan")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditRegionDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }

    if (reminderTargetPrayer != null) {
        val prayerName = reminderTargetPrayer!!
        val currentOffset = settings.prayerReminderOffsets[prayerName] ?: 0
        var customMinutesText by remember(prayerName) {
            mutableStateOf(if (currentOffset > 0) currentOffset.toString() else "10")
        }
        val presets = listOf(0, 5, 10, 15, 20, 30)

        AlertDialog(
            onDismissRequest = { reminderTargetPrayer = null },
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.Alarm, contentDescription = null, tint = cs.primary)
                    Text(
                        "Peringatan Sebelum $prayerName",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "Pilih berapa menit sebelum waktu $prayerName aplikasi mengirim pengingat tambahan.",
                        style = MaterialTheme.typography.bodySmall,
                        color = cs.onSurfaceVariant
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        presets.chunked(3).forEach { rowPresets ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                rowPresets.forEach { preset ->
                                    val selected = currentOffset == preset
                                    FilterChip(
                                        selected = selected,
                                        onClick = {
                                            customMinutesText = if (preset == 0) "" else preset.toString()
                                            viewModel.setPrayerReminderOffset(prayerName, preset)
                                            if (preset > 0 && !settings.prayerNotifs.contains(prayerName)) {
                                                viewModel.togglePrayerNotif(prayerName, true)
                                            }
                                            reminderTargetPrayer = null
                                            Toast.makeText(
                                                context,
                                                if (preset == 0) "Peringatan awal $prayerName dimatikan"
                                                else "Pengingat $preset menit sebelum $prayerName aktif",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        },
                                        label = {
                                            Text(
                                                text = if (preset == 0) "Mati" else "$preset mnt",
                                                maxLines = 1,
                                                softWrap = false
                                            )
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .minimumInteractiveComponentSize()
                                    )
                                }
                            }
                        }
                    }
                    HorizontalDivider(color = cs.outlineVariant.copy(alpha = 0.25f))
                    OutlinedTextField(
                        value = customMinutesText,
                        onValueChange = { raw ->
                            customMinutesText = raw.filter { it.isDigit() }.take(3)
                        },
                        label = { Text("Menit custom (1–60)") },
                        placeholder = { Text("Contoh: 10") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("prayer_offset_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val parsed = customMinutesText.toIntOrNull()?.coerceIn(0, 60) ?: 0
                        viewModel.setPrayerReminderOffset(prayerName, parsed)
                        if (parsed > 0 && !settings.prayerNotifs.contains(prayerName)) {
                            viewModel.togglePrayerNotif(prayerName, true)
                        }
                        reminderTargetPrayer = null
                        Toast.makeText(
                            context,
                            if (parsed == 0) "Peringatan awal $prayerName dimatikan"
                            else "Pengingat $parsed menit sebelum $prayerName aktif",
                            Toast.LENGTH_SHORT
                        ).show()
                    },
                    modifier = Modifier.testTag("prayer_offset_save_btn")
                ) {
                    Text("Simpan")
                }
            },
            dismissButton = {
                TextButton(onClick = { reminderTargetPrayer = null }) {
                    Text("Batal")
                }
            }
        )
    }

    fun fetchDeviceLocation() {
        if (isLocating) return
        isLocating = true
        scope.launch {
            val result = DeviceLocationHelper.fetchCurrentLocation(context)
            isLocating = false
            result.onSuccess { resolved ->
                viewModel.setCustomLocation(
                    village = resolved.village,
                    district = resolved.district,
                    regency = resolved.regency,
                    province = resolved.province,
                    latitude = resolved.latitude,
                    longitude = resolved.longitude,
                    utcOffsetHours = resolved.utcOffsetHours
                )
                Toast.makeText(
                    context,
                    "Lokasi diperbarui: ${resolved.fullLabel}",
                    Toast.LENGTH_SHORT
                ).show()
            }.onFailure { err ->
                Toast.makeText(
                    context,
                    err.message ?: "Gagal mengambil lokasi perangkat",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            fetchDeviceLocation()
        } else {
            Toast.makeText(
                context,
                "Izin lokasi diperlukan untuk memakai lokasi perangkat.",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    fun requestShareDeviceLocation() {
        val hasFine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val hasCoarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        if (hasFine || hasCoarse) {
            fetchDeviceLocation()
        } else {
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    LaunchedEffect(Unit) {
        val hasFine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val hasCoarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        if ((hasFine || hasCoarse) && !settings.useCustomLocation && DeviceLocationHelper.isLocationEnabled(context)) {
            fetchDeviceLocation()
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = bottomPadding + 24.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            LiquidGlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("prayer_city_picker")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(cs.primary.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = cs.primary)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = city.fullRegionLabel,
                            style = MaterialTheme.typography.titleMedium,
                            color = cs.onSurface,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Berikutnya: ${nextPrayer.name} (${Formatters.countdownText(minutesLeft)})",
                            style = MaterialTheme.typography.bodyMedium,
                            color = cs.onSurfaceVariant
                        )
                    }
                    if (settings.useCustomLocation) {
                        LiquidGlassBadge(text = "GPS Aktif", color = IncomeEmerald)
                    }
                }

                Spacer(Modifier.height(10.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(cs.surfaceVariant.copy(alpha = 0.35f))
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    val regionRows = listOf(
                        "Desa" to city.village.ifBlank { "-" },
                        "Kecamatan" to city.district.ifBlank { "-" },
                        "Kabupaten" to city.regency.ifBlank { "-" },
                        "Provinsi" to city.province.ifBlank { "-" }
                    )
                    regionRows.forEach { (label, value) ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                color = cs.onSurfaceVariant
                            )
                            Text(
                                text = value,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = cs.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Spacer(Modifier.height(8.dp))
                Text(
                    text = if (settings.useCustomLocation) {
                        "Koordinat GPS aktif: ${String.format(Locale.US, "%.4f", city.latitude)}, ${String.format(Locale.US, "%.4f", city.longitude)}"
                    } else {
                        "Aktifkan GPS atau atur wilayah secara manual agar jadwal solat sesuai dengan lokasi Anda."
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = cs.onSurfaceVariant
                )
                Spacer(Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { requestShareDeviceLocation() },
                        enabled = !isLocating,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("prayer_use_device_location_btn")
                    ) {
                        if (isLocating) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                                color = cs.onPrimary
                            )
                        } else {
                            Icon(Icons.Rounded.MyLocation, contentDescription = null, modifier = Modifier.size(18.dp))
                        }
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = when {
                                isLocating -> "Mencari..."
                                settings.useCustomLocation -> "Perbarui GPS"
                                else -> "Gunakan GPS"
                            },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    OutlinedButton(
                        onClick = { showEditRegionDialog = true },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("prayer_edit_region_btn")
                    ) {
                        Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Ubah Wilayah", maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }

        // Qibla Direction Card
        item {
            LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    val bearing = schedule.qiblaBearingDeg
                    Canvas(modifier = Modifier.size(64.dp)) {
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val r = size.minDimension / 2f - 4.dp.toPx()
                        drawCircle(
                            color = cs.primary.copy(alpha = 0.16f),
                            radius = r,
                            center = center
                        )
                        drawCircle(
                            color = cs.primary.copy(alpha = 0.45f),
                            radius = r,
                            center = center,
                            style = Stroke(width = 2.dp.toPx())
                        )
                        val rad = ((bearing - 90.0) * PI / 180.0)
                        val tip = Offset(
                            center.x + (cos(rad) * (r * 0.72f)).toFloat(),
                            center.y + (sin(rad) * (r * 0.72f)).toFloat()
                        )
                        drawLine(
                            color = cs.primary,
                            start = center,
                            end = tip,
                            strokeWidth = 4.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                        drawCircle(color = cs.primary, radius = 4.dp.toPx(), center = center)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(Icons.Rounded.Explore, contentDescription = null, tint = cs.primary, modifier = Modifier.size(16.dp))
                            Text("Arah Kiblat", style = MaterialTheme.typography.titleMedium, color = cs.onSurface)
                        }
                        Text(
                            text = "${String.format(Locale.US, "%.1f", bearing)}° dari Utara",
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            color = cs.primary,
                            fontSize = 16.sp
                        )
                        Text(
                            text = "Dihitung offline (standar Kemenag RI, ihtiyat +2 menit)",
                            style = MaterialTheme.typography.labelSmall,
                            color = cs.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Automatic Prayer Alarm & Adzan Sound Card
        item {
            LiquidGlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("prayer_adzan_card"),
                onClick = { showAdzanPicker = true },
                padding = 14.dp
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background((if (settings.prayerAlarmEnabled) IncomeEmerald else cs.primary).copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.VolumeUp,
                            contentDescription = null,
                            tint = if (settings.prayerAlarmEnabled) IncomeEmerald else cs.primary,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Alarm & Suara Adzan",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = cs.onSurface
                        )
                        Text(
                            text = if (settings.prayerAlarmEnabled) activeAdzan.label else "Nonaktif • Hanya notifikasi",
                            style = MaterialTheme.typography.labelSmall,
                            color = cs.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Switch(
                        checked = settings.prayerAlarmEnabled,
                        onCheckedChange = { viewModel.setPrayerAlarmEnabled(it) },
                        modifier = Modifier.testTag("prayer_adzan_switch")
                    )
                }
            }
        }

        item {
            val activeNotifCount = schedule.entries.count { settings.prayerNotifs.contains(it.name) }
            LiquidGlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("prayer_schedule_card"),
                padding = 14.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Jadwal Solat Hari Ini",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = cs.onSurface
                        )
                        Text(
                            text = "Subuh, Terbit, Dzuhur, Ashar, Maghrib & Isya",
                            style = MaterialTheme.typography.labelSmall,
                            color = cs.onSurfaceVariant
                        )
                    }
                    LiquidGlassBadge(
                        text = "$activeNotifCount/6 Aktif",
                        color = if (activeNotifCount > 0) cs.primary else cs.outline
                    )
                }

                Spacer(Modifier.height(10.dp))
                HorizontalDivider(color = cs.outlineVariant.copy(alpha = 0.28f))
                Spacer(Modifier.height(6.dp))

                schedule.entries.forEachIndexed { idx, entry ->
                    val isNext = entry.name == nextPrayer.name
                    val notifEnabled = settings.prayerNotifs.contains(entry.name)
                    val offsetMinutes = settings.prayerReminderOffsets[entry.name] ?: 0
                    val accent = when (entry.name) {
                        "Subuh" -> Color(0xFF4F46E5)
                        "Terbit" -> Color(0xFFD97706)
                        "Dzuhur" -> Color(0xFFCA8A04)
                        "Ashar" -> Color(0xFFEA580C)
                        "Maghrib" -> Color(0xFFE11D48)
                        else -> Color(0xFF7C3AED)
                    }
                    val icon = when (entry.name) {
                        "Subuh", "Maghrib" -> Icons.Rounded.WbTwilight
                        "Terbit", "Ashar" -> Icons.Rounded.WbSunny
                        "Dzuhur" -> Icons.Rounded.LightMode
                        else -> Icons.Rounded.NightsStay
                    }

                    val preTimeFormatted = if (offsetMinutes > 0) {
                        val preMins = ((entry.totalMinutes - offsetMinutes) % 1440 + 1440) % 1440
                        String.format(java.util.Locale.US, "%02d:%02d", preMins / 60, preMins % 60)
                    } else null

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                if (isNext) accent.copy(alpha = 0.10f) else Color.Transparent
                            )
                            .border(
                                width = if (isNext) 1.dp else 0.dp,
                                color = if (isNext) accent.copy(alpha = 0.34f) else Color.Transparent,
                                shape = RoundedCornerShape(14.dp)
                            )
                            .clickable { reminderTargetPrayer = entry.name }
                            .padding(start = 10.dp, end = 2.dp, top = 8.dp, bottom = if (isNext || offsetMinutes > 0) 9.dp else 8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(accent.copy(alpha = if (isNext) 0.22f else 0.13f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = entry.name,
                                    tint = accent,
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            Spacer(Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = entry.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = cs.onSurface,
                                    fontWeight = if (isNext) FontWeight.Bold else FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = entry.arabicName,
                                    style = TextStyle(
                                        fontFamily = LpmqIsepMisbahFontFamily,
                                        fontSize = 14.sp,
                                        lineHeight = 20.sp,
                                        letterSpacing = 0.sp,
                                        textDirection = TextDirection.Rtl
                                    ),
                                    color = accent,
                                    maxLines = 1
                                )
                            }

                            Text(
                                text = entry.formatted,
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontFamily = InterFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp,
                                    fontFeatureSettings = "tnum"
                                ),
                                color = if (isNext) accent else cs.onSurface,
                                maxLines = 1
                            )

                            Spacer(Modifier.width(2.dp))

                            IconButton(
                                onClick = { reminderTargetPrayer = entry.name },
                                modifier = Modifier.testTag("prayer_offset_${entry.name.lowercase()}")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Alarm,
                                    contentDescription = "Peringatan sebelum ${entry.name}",
                                    tint = if (offsetMinutes > 0) accent else cs.onSurfaceVariant.copy(alpha = 0.55f),
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            IconButton(
                                onClick = { viewModel.togglePrayerNotif(entry.name, !notifEnabled) },
                                modifier = Modifier.testTag("prayer_notif_${entry.name.lowercase()}")
                            ) {
                                Icon(
                                    imageVector = if (notifEnabled) Icons.Rounded.NotificationsActive else Icons.Rounded.NotificationsOff,
                                    contentDescription = "Pengingat ${entry.name}",
                                    tint = if (notifEnabled) accent else cs.onSurfaceVariant.copy(alpha = 0.55f),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        if (isNext || preTimeFormatted != null) {
                            Spacer(Modifier.height(6.dp))
                            FlowRow(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 50.dp, end = 10.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                if (isNext) {
                                    LiquidGlassBadge(text = "Berikutnya", color = accent)
                                }
                                if (preTimeFormatted != null) {
                                    LiquidGlassBadge(
                                        text = "Peringatan $preTimeFormatted (-$offsetMinutes mnt)",
                                        color = if (isNext) accent else cs.primary,
                                        icon = Icons.Rounded.Alarm
                                    )
                                }
                            }
                        }
                    }

                    if (idx < schedule.entries.lastIndex) {
                        HorizontalDivider(
                            color = cs.outlineVariant.copy(alpha = 0.22f),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }
        }
    }
}

private fun toArabicIndicDigits(number: Int): String {
    val arabicDigits = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')
    return number.toString().map { ch ->
        if (ch in '0'..'9') arabicDigits[ch - '0'] else ch
    }.joinToString("")
}

