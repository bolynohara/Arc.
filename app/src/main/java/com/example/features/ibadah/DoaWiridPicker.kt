package com.example.features.ibadah

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.LiquidGlassBadge
import com.example.ui.theme.LiquidGlassCard

enum class DoaSubFilter(val label: String) {
    ALL("Semua"),
    HOME_SLEEP("Rumah & Tidur"),
    WORSHIP_FOOD("Ibadah & Makan"),
    STUDY_HEART("Belajar & Hati"),
    GENERAL("Umum")
}

enum class WiridSubFilter(val label: String) {
    ALL("Semua"),
    AFTER_PRAYER("Ba'da Solat"),
    MORNING_EVENING("Pagi & Petang"),
    SHALAWAT("Shalawat"),
    SELECTED("Pilihan")
}

private val homeSleepIds = setOf(
    "doa_sebelum_tidur",
    "doa_bangun_tidur",
    "doa_keluar_rumah",
    "doa_masuk_rumah",
    "doa_naik_kendaraan",
    "doa_safar",
    "doa_masuk_wc",
    "doa_keluar_wc",
    "doa_bercermin",
    "doa_berpakaian"
)

private val worshipFoodIds = setOf(
    "doa_qunut",
    "doa_sesudah_adzan",
    "doa_sebelum_makan",
    "doa_sesudah_makan",
    "doa_masuk_masjid",
    "doa_keluar_masjid",
    "doa_sebelum_wudhu",
    "doa_sesudah_wudhu",
    "doa_buka_puasa",
    "doa_khatam_quran",
    "doa_tahlil_ringkas"
)

private val studyHeartIds = setOf(
    "doa_ilmu",
    "doa_lapang_hati",
    "doa_sebelum_belajar",
    "doa_sesudah_belajar",
    "doa_keteguhan_hati",
    "doa_rezeki_halal",
    "doa_anak_sholeh"
)

private val afterPrayerWiridIds = setOf(
    "wirid_istighfar",
    "wirid_tahlil_pendek",
    "wirid_ajirna",
    "wirid_salam",
    "wirid_ayat_kursi",
    "wirid_subhanallah",
    "wirid_alhamdulillah",
    "wirid_allahuakbar",
    "wirid_tahlil_100",
    "wirid_tahlil_penutup"
)

private val morningEveningWiridIds = setOf(
    "wirid_dzikir_pagi",
    "wirid_dzikir_petang",
    "wirid_bismillahilladzi",
    "wirid_radhitu_billahi",
    "wirid_audzu_bikalimatillah",
    "wirid_ya_hayyu",
    "wirid_hasbunallah"
)

private val shalawatWiridIds = setOf(
    "wirid_sayyidul_istighfar_dzikir",
    "wirid_shalawat_nariyah",
    "wirid_shalawat_tibbil_qulub",
    "wirid_shalawat_munjiyat"
)

fun matchesDoaSubFilter(item: DevotionalItem, filter: DoaSubFilter): Boolean {
    return when (filter) {
        DoaSubFilter.ALL -> true
        DoaSubFilter.HOME_SLEEP -> item.id in homeSleepIds
        DoaSubFilter.WORSHIP_FOOD -> item.id in worshipFoodIds
        DoaSubFilter.STUDY_HEART -> item.id in studyHeartIds
        DoaSubFilter.GENERAL -> {
            item.category == DevotionalCategory.DOA &&
                item.id !in homeSleepIds &&
                item.id !in worshipFoodIds &&
                item.id !in studyHeartIds
        }
    }
}

fun matchesWiridSubFilter(item: DevotionalItem, filter: WiridSubFilter): Boolean {
    return when (filter) {
        WiridSubFilter.ALL -> true
        WiridSubFilter.AFTER_PRAYER -> item.id in afterPrayerWiridIds
        WiridSubFilter.MORNING_EVENING -> item.id in morningEveningWiridIds
        WiridSubFilter.SHALAWAT -> item.id in shalawatWiridIds
        WiridSubFilter.SELECTED -> {
            item.category == DevotionalCategory.WIRID &&
                item.id !in afterPrayerWiridIds &&
                item.id !in morningEveningWiridIds &&
                item.id !in shalawatWiridIds
        }
    }
}

@Composable
fun CompactDevotionalTile(
    index: Int,
    item: DevotionalItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    LiquidGlassCard(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .testTag("doa_tile_${item.id}"),
        shape = RoundedCornerShape(18.dp),
        padding = 12.dp,
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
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
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = cs.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (item.reference.isNotBlank()) {
                        Text(
                            text = item.reference,
                            style = MaterialTheme.typography.labelSmall,
                            color = cs.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                    }
                    if (item.targetCount > 0) {
                        LiquidGlassBadge(
                            text = "${item.targetCount}x",
                            color = cs.secondary
                        )
                    }
                }
            }
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = "Buka ${item.title}",
                tint = cs.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DevotionalPickerSheet(
    title: String,
    items: List<DevotionalItem>,
    selectedItemId: String?,
    onSelect: (DevotionalItem) -> Unit,
    onDismiss: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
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
                        text = title,
                        style = MaterialTheme.typography.titleLarge,
                        color = cs.onSurface
                    )
                    Text(
                        text = "${items.size} pilihan bacaan",
                        style = MaterialTheme.typography.labelSmall,
                        color = cs.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("doa_picker_close")
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = "Tutup daftar pilihan")
                }
            }

            Spacer(Modifier.height(6.dp))
            HorizontalDivider(color = cs.outlineVariant.copy(alpha = 0.5f))

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 460.dp),
                contentPadding = PaddingValues(vertical = 8.dp)
            ) {
                itemsIndexed(items, key = { _, item -> item.id }) { index, item ->
                    val isSelected = item.id == selectedItemId
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .background(
                                if (isSelected) cs.primary.copy(alpha = 0.10f)
                                else cs.surfaceContainerHigh
                            )
                            .clickable {
                                onSelect(item)
                                onDismiss()
                            }
                            .padding(horizontal = 20.dp, vertical = 10.dp)
                            .testTag("doa_picker_item_${item.id}"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "${index + 1}.",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = InterFontFamily,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = if (isSelected) cs.primary else cs.onSurfaceVariant
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                                ),
                                color = if (isSelected) cs.primary else cs.onSurface,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (item.reference.isNotBlank() || item.targetCount > 0) {
                                val subtitle = buildString {
                                    if (item.reference.isNotBlank()) append(item.reference)
                                    if (item.targetCount > 0) {
                                        if (isNotEmpty()) append(" • ")
                                        append("${item.targetCount}x")
                                    }
                                }
                                Text(
                                    text = subtitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = cs.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = "Sedang dipilih",
                                tint = cs.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
