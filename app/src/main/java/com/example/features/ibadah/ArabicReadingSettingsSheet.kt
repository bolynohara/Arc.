package com.example.features.ibadah

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.InterFontFamily
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArabicReadingSettingsSheet(
    title: String,
    arabicFontFamily: FontFamily,
    fontSizeSp: Float,
    lineHeightMultiplier: Float,
    showLatin: Boolean,
    showTranslation: Boolean,
    onFontSizeChange: (Float) -> Unit,
    onShowLatinChange: (Boolean) -> Unit,
    onShowTranslationChange: (Boolean) -> Unit,
    onDismiss: () -> Unit,
    // Optional: Quran Per Ayat / Per Surah
    readingMode: Int? = null,
    onReadingModeChange: ((Int) -> Unit)? = null,
    // Optional: Maulid Per Baris
    lineByLine: Boolean? = null,
    onLineByLineChange: ((Boolean) -> Unit)? = null,
    // Optional: Quran Tajwid Highlighting
    showTajwid: Boolean? = null,
    onShowTajwidChange: ((Boolean) -> Unit)? = null,
    previewArabic: String = "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِيْمِ"
) {
    val cs = MaterialTheme.colorScheme
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = cs.surfaceContainerHigh
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = cs.onSurface
            )

            // Live Arabic Preview Box
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = cs.surface.copy(alpha = 0.7f),
                modifier = Modifier.fillMaxWidth()
            ) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Text(
                        text = previewArabic,
                        fontFamily = arabicFontFamily,
                        fontSize = fontSizeSp.sp,
                        lineHeight = (fontSizeSp * lineHeightMultiplier).sp,
                        color = cs.primary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 14.dp)
                    )
                }
            }

            if (readingMode != null && onReadingModeChange != null) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Mode Tampilan",
                        style = MaterialTheme.typography.labelLarge,
                        color = cs.onSurface
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = readingMode == 0,
                            onClick = { onReadingModeChange(0) },
                            label = { Text("Per Ayat") },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("reading_mode_per_ayat")
                        )
                        FilterChip(
                            selected = readingMode == 1,
                            onClick = { onReadingModeChange(1) },
                            label = { Text("Per Surah (Mushaf)") },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("reading_mode_per_surah")
                        )
                    }
                }
            }

            // Font size slider
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Ukuran Font Arab",
                        style = MaterialTheme.typography.labelLarge,
                        color = cs.onSurface
                    )
                    Text(
                        text = "${fontSizeSp.roundToInt()} sp",
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = cs.primary
                    )
                }
                Slider(
                    value = fontSizeSp.coerceIn(18f, 44f),
                    onValueChange = onFontSizeChange,
                    valueRange = 18f..44f,
                    modifier = Modifier.testTag("reading_font_slider")
                )
            }

            HorizontalDivider(color = cs.outlineVariant.copy(alpha = 0.35f))

            if (lineByLine != null && onLineByLineChange != null) {
                ReadingToggleRow(
                    title = "Tampilan Per Baris",
                    subtitle = "Pisahkan bait/kalimat Arab per baris agar nyaman dibaca bersama",
                    checked = lineByLine,
                    onCheckedChange = onLineByLineChange,
                    testTag = "reading_toggle_line_by_line"
                )
            }

            if (showTajwid != null && onShowTajwidChange != null) {
                ReadingToggleRow(
                    title = "Warna Tajwid",
                    subtitle = if (showTajwid) "Hukum tajwid ditandai warna (Ghunnah, Idgham, Iqlab, Ikhfa', Qalqalah, Mad)" else "Teks Arab satu warna tanpa penanda tajwid",
                    checked = showTajwid,
                    onCheckedChange = onShowTajwidChange,
                    testTag = "reading_toggle_tajwid"
                )
            }

            ReadingToggleRow(
                title = "Tampilkan Latin",
                subtitle = "Transliterasi bacaan untuk membantu pelafalan",
                checked = showLatin,
                onCheckedChange = onShowLatinChange,
                testTag = "reading_toggle_latin"
            )

            ReadingToggleRow(
                title = "Tampilkan Arti",
                subtitle = if (showTranslation) "Terjemahan/ringkasan sedang ditampilkan" else "Arti disembunyikan untuk fokus baca Arab",
                checked = showTranslation,
                onCheckedChange = onShowTranslationChange,
                testTag = "reading_toggle_translation"
            )

            Spacer(Modifier.height(2.dp))
        }
    }
}

@Composable
private fun ReadingToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    val cs = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                color = cs.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = cs.onSurfaceVariant
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag)
        )
    }
}
