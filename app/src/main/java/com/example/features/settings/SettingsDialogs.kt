package com.example.features.settings

import android.graphics.Color as AndroidColor
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Colorize
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.QuranFontOption
import com.example.ui.theme.themeColorPresets
import java.util.Locale
import kotlin.math.roundToInt

@Composable
internal fun UserNameDialog(
    initialName: String,
    onSave: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var input by remember(initialName) { mutableStateOf(initialName) }
    val previewName = input.trim().ifBlank { "User" }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Nama Sapaan") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    label = { Text("Nama") },
                    placeholder = { Text("User") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_username_input")
                )
                Text(
                    text = "Pratinjau: Selamat Pagi, $previewName",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(previewName) },
                modifier = Modifier.testTag("settings_username_save_btn")
            ) {
                Text("Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        }
    )
}

@Composable
internal fun ThemeColorDialog(
    useCustomColor: Boolean,
    currentArgb: Long,
    onSelectPreset: (Long) -> Unit,
    onOpenCustomPicker: () -> Unit,
    onDismiss: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Warna Tema") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Pilih warna aksen aplikasi:",
                    style = MaterialTheme.typography.bodySmall,
                    color = cs.onSurfaceVariant
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(themeColorPresets, key = { it.name }) { preset ->
                        val isSelected = useCustomColor && currentArgb == preset.argb
                        val swatchColor = Color(preset.argb)
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .clickable { onSelectPreset(preset.argb) }
                                .testTag("theme_swatch_${preset.name.lowercase()}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(swatchColor)
                                    .border(
                                        width = if (isSelected) 2.5.dp else 1.dp,
                                        color = if (isSelected) cs.onSurface else Color.White.copy(alpha = 0.6f),
                                        shape = CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = "Warna ${preset.name} aktif",
                                        tint = if (swatchColor.luminance() > 0.45f) Color(0xFF0F172A) else Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
                OutlinedButton(
                    onClick = onOpenCustomPicker,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("theme_custom_picker_btn")
                ) {
                    Icon(Icons.Rounded.Colorize, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Warna Bebas (Hue / HEX)")
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Selesai") }
        }
    )
}

@Composable
internal fun CustomColorPickerDialog(
    initialArgb: Long,
    onApply: (Long, String) -> Unit,
    onDismiss: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val initialHsv = remember(initialArgb) {
        FloatArray(3).also { AndroidColor.colorToHSV(initialArgb.toInt(), it) }
    }
    var hue by remember { mutableFloatStateOf(initialHsv[0]) }
    var saturation by remember { mutableFloatStateOf(initialHsv[1].coerceIn(0.30f, 1.0f)) }
    var brightness by remember { mutableFloatStateOf(initialHsv[2].coerceIn(0.45f, 0.90f)) }
    val previewArgb = remember(hue, saturation, brightness) {
        val rgb = AndroidColor.HSVToColor(floatArrayOf(hue, saturation, brightness))
        (0xFF000000L or (rgb.toLong() and 0xFFFFFFL))
    }
    val previewHex = remember(previewArgb) {
        String.format(Locale.US, "#%06X", 0xFFFFFFL and previewArgb)
    }
    var hexInput by remember { mutableStateOf(previewHex) }

    val hueSpectrum = remember {
        listOf(
            Color.Red, Color.Yellow, Color.Green,
            Color.Cyan, Color.Blue, Color.Magenta, Color.Red
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Warna Bebas (HEX)") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(previewArgb)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = previewHex,
                        style = MaterialTheme.typography.titleMedium,
                        color = if (Color(previewArgb).luminance() > 0.45f) Color(0xFF0F172A) else Color.White
                    )
                }

                Text("Corak (Hue)", style = MaterialTheme.typography.labelMedium, color = cs.onSurfaceVariant)
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(CircleShape)
                ) {
                    drawRoundRect(
                        brush = Brush.horizontalGradient(hueSpectrum),
                        cornerRadius = CornerRadius(size.height / 2f, size.height / 2f)
                    )
                }
                Slider(
                    value = hue,
                    onValueChange = {
                        hue = it
                        val rgb = AndroidColor.HSVToColor(floatArrayOf(hue, saturation, brightness))
                        hexInput = String.format(Locale.US, "#%06X", 0xFFFFFF and rgb)
                    },
                    valueRange = 0f..360f
                )

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Kepekatan", style = MaterialTheme.typography.labelMedium, color = cs.onSurfaceVariant)
                    Text("${(saturation * 100).roundToInt()}%", style = MaterialTheme.typography.labelSmall, color = cs.primary)
                }
                Slider(
                    value = saturation,
                    onValueChange = {
                        saturation = it
                        val rgb = AndroidColor.HSVToColor(floatArrayOf(hue, saturation, brightness))
                        hexInput = String.format(Locale.US, "#%06X", 0xFFFFFF and rgb)
                    },
                    valueRange = 0.25f..1.0f
                )

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Kecerahan", style = MaterialTheme.typography.labelMedium, color = cs.onSurfaceVariant)
                    Text("${(brightness * 100).roundToInt()}%", style = MaterialTheme.typography.labelSmall, color = cs.primary)
                }
                Slider(
                    value = brightness,
                    onValueChange = {
                        brightness = it
                        val rgb = AndroidColor.HSVToColor(floatArrayOf(hue, saturation, brightness))
                        hexInput = String.format(Locale.US, "#%06X", 0xFFFFFF and rgb)
                    },
                    valueRange = 0.45f..0.90f
                )

                OutlinedTextField(
                    value = hexInput,
                    onValueChange = { raw ->
                        val cleaned = raw.uppercase(Locale.US).take(7)
                        hexInput = cleaned
                        if (Regex("^#[0-9A-F]{6}$").matches(cleaned)) {
                            runCatching {
                                val parsed = AndroidColor.parseColor(cleaned)
                                val outHsv = FloatArray(3)
                                AndroidColor.colorToHSV(parsed, outHsv)
                                hue = outHsv[0]
                                saturation = outHsv[1].coerceIn(0.25f, 1.0f)
                                brightness = outHsv[2].coerceIn(0.45f, 0.90f)
                            }
                        }
                    },
                    label = { Text("Kode HEX") },
                    placeholder = { Text("#0A7E78") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("theme_custom_hex_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onApply(previewArgb, previewHex) },
                modifier = Modifier.testTag("theme_custom_apply_btn")
            ) {
                Text("Terapkan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        }
    )
}

@Composable
internal fun GlassEffectDialog(
    glassIntensity: Float,
    smoothAnimations: Boolean,
    liteMode: Boolean,
    onGlassIntensityChange: (Float) -> Unit,
    onSmoothAnimationsChange: (Boolean) -> Unit,
    onLiteModeChange: (Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Efek Kaca & Animasi") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Mode Ringan", style = MaterialTheme.typography.bodyMedium)
                        Text(
                            "Matikan efek transparan & animasi untuk performa lebih ringan",
                            style = MaterialTheme.typography.labelSmall,
                            color = cs.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = liteMode,
                        onCheckedChange = onLiteModeChange,
                        modifier = Modifier.testTag("settings_dialog_lite_mode_switch")
                    )
                }
                HorizontalDivider(color = cs.outlineVariant.copy(alpha = 0.45f))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Intensitas Liquid Glass",
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (liteMode) cs.onSurfaceVariant else cs.onSurface
                    )
                    Text(
                        if (liteMode) "Off" else "${(glassIntensity * 100).roundToInt()}%",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (liteMode) cs.onSurfaceVariant else cs.primary
                    )
                }
                Slider(
                    value = glassIntensity,
                    onValueChange = onGlassIntensityChange,
                    enabled = !liteMode,
                    valueRange = 0.25f..1.0f,
                    modifier = Modifier.testTag("settings_glass_slider")
                )
                HorizontalDivider(color = cs.outlineVariant.copy(alpha = 0.45f))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "Animasi Halus & Aurora",
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (liteMode) cs.onSurfaceVariant else cs.onSurface
                        )
                        Text(
                            if (liteMode) "Otomatis mati saat Mode Ringan aktif" else "Matikan untuk hemat baterai",
                            style = MaterialTheme.typography.labelSmall,
                            color = cs.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = if (liteMode) false else smoothAnimations,
                        onCheckedChange = onSmoothAnimationsChange,
                        enabled = !liteMode,
                        modifier = Modifier.testTag("settings_smooth_anim_switch")
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Selesai") }
        }
    )
}

@Composable
internal fun ArabicFontDialog(
    currentFontKey: String,
    currentFontSizeSp: Float,
    onSelectFont: (String) -> Unit,
    onFontSizeChange: (Float) -> Unit,
    onDismiss: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val activeFont = QuranFontOption.fromKey(currentFontKey)
    val previewSizeSp = (currentFontSizeSp + activeFont.sizeOffsetSp).coerceAtLeast(16f)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Font & Ukuran Arab") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Live Arabic preview
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(cs.primary.copy(alpha = 0.08f))
                        .padding(horizontal = 14.dp, vertical = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Text(
                            text = "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِيْمِ",
                            fontFamily = activeFont.fontFamily,
                            fontSize = previewSizeSp.sp,
                            lineHeight = (previewSizeSp * activeFont.lineHeightMultiplier).sp,
                            color = cs.onSurface,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                // Font size slider
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Ukuran Teks", style = MaterialTheme.typography.labelLarge, color = cs.onSurfaceVariant)
                    Text("${currentFontSizeSp.roundToInt()} sp", style = MaterialTheme.typography.labelLarge, color = cs.primary)
                }
                Slider(
                    value = currentFontSizeSp,
                    onValueChange = { onFontSizeChange(it.roundToInt().toFloat()) },
                    valueRange = 18f..38f,
                    steps = 9,
                    modifier = Modifier.testTag("settings_quran_size_slider")
                )

                HorizontalDivider(color = cs.outlineVariant.copy(alpha = 0.45f))

                // Arabic font selection (LPMQ IsepMisbah)
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    QuranFontOption.entries.forEach { option ->
                        val isSelected = activeFont == option
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (isSelected) cs.primary.copy(alpha = 0.12f) else Color.Transparent
                                )
                                .clickable { onSelectFont(option.key) }
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                                .testTag("settings_quran_font_${option.key}"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = option.label,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                                ),
                                color = if (isSelected) cs.primary else cs.onSurface
                            )
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = "Font ${option.label} aktif",
                                    tint = cs.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Selesai") }
        }
    )
}
