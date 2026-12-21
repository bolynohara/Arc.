package com.example.features.ibadah

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.HarmoniViewModel
import com.example.core.data.WorldClockEntry
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.LiquidGlassCard
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

private val CURATED_WORLD_CLOCKS: List<WorldClockEntry> = listOf(
    WorldClockEntry("Jakarta (WIB)", "Asia/Jakarta"),
    WorldClockEntry("Bandung (WIB)", "Asia/Jakarta"),
    WorldClockEntry("Surabaya (WIB)", "Asia/Jakarta"),
    WorldClockEntry("Medan (WIB)", "Asia/Jakarta"),
    WorldClockEntry("Makassar (WITA)", "Asia/Makassar"),
    WorldClockEntry("Denpasar / Bali (WITA)", "Asia/Makassar"),
    WorldClockEntry("Balikpapan (WITA)", "Asia/Makassar"),
    WorldClockEntry("Jayapura (WIT)", "Asia/Jayapura"),
    WorldClockEntry("Ambon (WIT)", "Asia/Jayapura"),
    WorldClockEntry("Makkah (AST)", "Asia/Riyadh"),
    WorldClockEntry("Madinah (AST)", "Asia/Riyadh"),
    WorldClockEntry("Dubai (GST)", "Asia/Dubai"),
    WorldClockEntry("Doha (AST)", "Asia/Qatar"),
    WorldClockEntry("Istanbul (TRT)", "Europe/Istanbul"),
    WorldClockEntry("Kairo (EET)", "Africa/Cairo"),
    WorldClockEntry("Kuala Lumpur (MYT)", "Asia/Kuala_Lumpur"),
    WorldClockEntry("Singapura (SGT)", "Asia/Singapore"),
    WorldClockEntry("Bangkok (ICT)", "Asia/Bangkok"),
    WorldClockEntry("Hong Kong (HKT)", "Asia/Hong_Kong"),
    WorldClockEntry("Taipei (CST)", "Asia/Taipei"),
    WorldClockEntry("Beijing (CST)", "Asia/Shanghai"),
    WorldClockEntry("Seoul (KST)", "Asia/Seoul"),
    WorldClockEntry("Tokyo (JST)", "Asia/Tokyo"),
    WorldClockEntry("Perth (AWST)", "Australia/Perth"),
    WorldClockEntry("Sydney (AEST)", "Australia/Sydney"),
    WorldClockEntry("Melbourne (AEST)", "Australia/Melbourne"),
    WorldClockEntry("Auckland (NZST)", "Pacific/Auckland"),
    WorldClockEntry("London (GMT/BST)", "Europe/London"),
    WorldClockEntry("Amsterdam (CET)", "Europe/Amsterdam"),
    WorldClockEntry("Paris (CET)", "Europe/Paris"),
    WorldClockEntry("Berlin (CET)", "Europe/Berlin"),
    WorldClockEntry("Madrid (CET)", "Europe/Madrid"),
    WorldClockEntry("Roma (CET)", "Europe/Rome"),
    WorldClockEntry("Moskow (MSK)", "Europe/Moscow"),
    WorldClockEntry("New York (EST)", "America/New_York"),
    WorldClockEntry("Toronto (EST)", "America/Toronto"),
    WorldClockEntry("Chicago (CST)", "America/Chicago"),
    WorldClockEntry("Los Angeles (PST)", "America/Los_Angeles"),
    WorldClockEntry("Sao Paulo (BRT)", "America/Sao_Paulo")
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorldClockCard(
    viewModel: HarmoniViewModel,
    now: Calendar
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val zones = settings.worldClocks
    val cs = MaterialTheme.colorScheme

    var isEditing by remember { mutableStateOf(false) }
    var showAddSheet by remember { mutableStateOf(false) }
    var renameIndex by remember { mutableStateOf<Int?>(null) }
    var renameDraft by remember { mutableStateOf("") }

    val localOffsetMs = remember(now.timeInMillis / 60_000L) {
        TimeZone.getDefault().getOffset(now.timeInMillis)
    }
    val localDayKey = remember(now.get(Calendar.DAY_OF_YEAR), now.get(Calendar.YEAR)) {
        now.get(Calendar.YEAR) * 1000 + now.get(Calendar.DAY_OF_YEAR)
    }

    LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Rounded.Public, contentDescription = null, tint = cs.primary)
                Text(
                    text = "Jam Dunia",
                    style = MaterialTheme.typography.titleMedium,
                    color = cs.onSurface
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(
                    onClick = { isEditing = !isEditing },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("world_clock_edit_btn")
                ) {
                    Icon(
                        imageVector = if (isEditing) Icons.Rounded.Check else Icons.Rounded.Edit,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(if (isEditing) "Selesai" else "Atur")
                }
                IconButton(
                    onClick = { showAddSheet = true },
                    modifier = Modifier.testTag("world_clock_add_btn")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Tambah kota jam dunia",
                        tint = cs.primary
                    )
                }
            }
        }

        Spacer(Modifier.height(4.dp))

        if (zones.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "Belum ada kota di daftar Jam Dunia.",
                    style = MaterialTheme.typography.bodySmall,
                    color = cs.onSurfaceVariant
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(
                        onClick = { showAddSheet = true },
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text("Tambah Kota")
                    }
                    TextButton(
                        onClick = { viewModel.resetWorldClocks() },
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text("Muat Default")
                    }
                }
            }
        } else {
            zones.forEachIndexed { idx, entry ->
                val tz = remember(entry.timeZoneId) { TimeZone.getTimeZone(entry.timeZoneId) }
                val fmt = remember(entry.timeZoneId) {
                    SimpleDateFormat("HH:mm", Locale.US).apply { timeZone = tz }
                }
                val offsetDiffLabel = remember(entry.timeZoneId, now.timeInMillis / 60_000L, localOffsetMs) {
                    val diffMinutes = (tz.getOffset(now.timeInMillis) - localOffsetMs) / 60_000
                    when {
                        diffMinutes == 0 -> "Sama dengan lokal"
                        diffMinutes % 60 == 0 -> {
                            val hrs = diffMinutes / 60
                            if (hrs > 0) "+$hrs jam" else "$hrs jam"
                        }
                        else -> {
                            val sign = if (diffMinutes > 0) "+" else "-"
                            val absMin = kotlin.math.abs(diffMinutes)
                            "$sign${absMin / 60}j ${absMin % 60}m"
                        }
                    }
                }
                val dayRelation = remember(entry.timeZoneId, now.timeInMillis / 60_000L, localDayKey) {
                    val remoteCal = Calendar.getInstance(tz).apply { timeInMillis = now.timeInMillis }
                    val remoteKey = remoteCal.get(Calendar.YEAR) * 1000 + remoteCal.get(Calendar.DAY_OF_YEAR)
                    when {
                        remoteKey > localDayKey -> " • Besok"
                        remoteKey < localDayKey -> " • Kemarin"
                        else -> ""
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .then(
                            if (isEditing) {
                                Modifier
                                    .minimumInteractiveComponentSize()
                                    .clickable {
                                        renameIndex = idx
                                        renameDraft = entry.label
                                    }
                            } else {
                                Modifier
                            }
                        )
                        .padding(vertical = 6.dp, horizontal = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = entry.label,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            color = cs.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "$offsetDiffLabel$dayRelation",
                            style = MaterialTheme.typography.labelSmall,
                            color = cs.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                    if (isEditing) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { viewModel.moveWorldClock(idx, -1) },
                                enabled = idx > 0
                            ) {
                                Icon(
                                    Icons.Rounded.ArrowUpward,
                                    contentDescription = "Geser ke atas",
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            IconButton(
                                onClick = { viewModel.moveWorldClock(idx, 1) },
                                enabled = idx < zones.lastIndex
                            ) {
                                Icon(
                                    Icons.Rounded.ArrowDownward,
                                    contentDescription = "Geser ke bawah",
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            IconButton(
                                onClick = { viewModel.removeWorldClock(idx) },
                                modifier = Modifier.testTag("world_clock_delete_$idx")
                            ) {
                                Icon(
                                    Icons.Rounded.DeleteOutline,
                                    contentDescription = "Hapus ${entry.label}",
                                    tint = cs.error,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    } else {
                        Text(
                            text = fmt.format(now.time),
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 16.sp,
                            color = cs.onSurface
                        )
                    }
                }
                if (idx < zones.lastIndex) {
                    HorizontalDivider(color = cs.outlineVariant.copy(alpha = 0.24f))
                }
            }

            if (isEditing) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Ketuk nama kota untuk mengubah label.",
                    style = MaterialTheme.typography.labelSmall,
                    color = cs.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
                BoxRowResetDefault(
                    onReset = {
                        viewModel.resetWorldClocks()
                        isEditing = false
                    }
                )
            }
        }
    }

    if (showAddSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        var query by remember { mutableStateOf("") }
        var selectedOption by remember { mutableStateOf<WorldClockEntry?>(null) }
        var customLabel by remember { mutableStateOf("") }
        var manualMode by remember { mutableStateOf(false) }
        var manualUtcOffset by remember { mutableStateOf(7) }

        val allTimezoneChoices = remember(query) {
            val q = query.trim().lowercase(Locale.US)
            if (q.isBlank()) {
                CURATED_WORLD_CLOCKS
            } else {
                val curatedMatches = CURATED_WORLD_CLOCKS.filter {
                    it.label.lowercase(Locale.US).contains(q) ||
                        it.timeZoneId.lowercase(Locale.US).contains(q)
                }
                val curatedIds = curatedMatches.map { "${it.label}|${it.timeZoneId}" }.toSet()
                val extraMatches = TimeZone.getAvailableIDs()
                    .filter { it.contains('/') && it.lowercase(Locale.US).contains(q) }
                    .take(40)
                    .map { tzId ->
                        val city = tzId.substringAfterLast('/').replace('_', ' ')
                        WorldClockEntry(city, tzId)
                    }
                    .filter { "${it.label}|${it.timeZoneId}" !in curatedIds }
                curatedMatches + extraMatches
            }
        }

        ModalBottomSheet(
            onDismissRequest = { showAddSheet = false },
            sheetState = sheetState
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Tambah Jam Dunia",
                    style = MaterialTheme.typography.titleLarge,
                    color = cs.onSurface
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = !manualMode,
                        onClick = { manualMode = false },
                        label = { Text("Pilih Kota / Zona") },
                        modifier = Modifier.testTag("world_clock_mode_search")
                    )
                    FilterChip(
                        selected = manualMode,
                        onClick = {
                            manualMode = true
                            selectedOption = null
                        },
                        label = { Text("Lokasi Kustom") },
                        modifier = Modifier.testTag("world_clock_mode_manual")
                    )
                }

                if (manualMode) {
                    val tzId = remember(manualUtcOffset) {
                        val sign = if (manualUtcOffset >= 0) "+" else ""
                        "GMT$sign$manualUtcOffset"
                    }
                    OutlinedTextField(
                        value = customLabel,
                        onValueChange = { customLabel = it },
                        label = { Text("Nama Lokasi Kustom") },
                        placeholder = { Text("Contoh: Rumah Ortu, Kantor Cabang, Kota") },
                        supportingText = { Text("Zona waktu: UTC${if (manualUtcOffset >= 0) "+$manualUtcOffset" else "$manualUtcOffset"}") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("world_clock_manual_label_input")
                    )
                    Text(
                        text = "Pilih Offset UTC",
                        style = MaterialTheme.typography.labelLarge,
                        color = cs.onSurface
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items((-12..14).toList()) { offset ->
                            FilterChip(
                                selected = manualUtcOffset == offset,
                                onClick = { manualUtcOffset = offset },
                                label = { Text(if (offset >= 0) "UTC+$offset" else "UTC$offset", maxLines = 1) }
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        Button(
                            onClick = {
                                if (customLabel.isNotBlank()) {
                                    viewModel.addWorldClock(customLabel, tzId)
                                    showAddSheet = false
                                }
                            },
                            enabled = customLabel.isNotBlank(),
                            modifier = Modifier.testTag("world_clock_manual_save_btn")
                        ) {
                            Text("Simpan Lokasi")
                        }
                    }
                } else {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                        placeholder = { Text("Cari kota atau zona waktu (mis. Seoul, Europe/Rome)") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("world_clock_search_input")
                    )

                    if (selectedOption != null) {
                        val chosen = selectedOption!!
                        OutlinedTextField(
                            value = customLabel,
                            onValueChange = { customLabel = it },
                            label = { Text("Label Tampilan") },
                            supportingText = { Text("Zona: ${chosen.timeZoneId}") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("world_clock_label_input")
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)
                        ) {
                            TextButton(onClick = { selectedOption = null }) {
                                Text("Pilih Ulang")
                            }
                            Button(
                                onClick = {
                                    viewModel.addWorldClock(customLabel.ifBlank { chosen.label }, chosen.timeZoneId)
                                    showAddSheet = false
                                },
                                modifier = Modifier.testTag("world_clock_confirm_add_btn")
                            ) {
                                Text("Simpan Kota")
                            }
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 360.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            items(allTimezoneChoices) { option ->
                                val previewFmt = remember(option.timeZoneId) {
                                    SimpleDateFormat("HH:mm", Locale.US).apply {
                                        timeZone = TimeZone.getTimeZone(option.timeZoneId)
                                    }
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .minimumInteractiveComponentSize()
                                        .clickable {
                                            selectedOption = option
                                            customLabel = option.label
                                        }
                                        .padding(horizontal = 8.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = option.label,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = cs.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = option.timeZoneId,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = cs.onSurfaceVariant,
                                            maxLines = 1
                                        )
                                    }
                                    Text(
                                        text = previewFmt.format(now.time),
                                        fontFamily = InterFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        color = cs.primary
                                    )
                                }
                                HorizontalDivider(color = cs.outlineVariant.copy(alpha = 0.20f))
                            }
                        }
                    }
                }
            }
        }
    }

    val targetIdx = renameIndex
    if (targetIdx != null && targetIdx in zones.indices) {
        AlertDialog(
            onDismissRequest = { renameIndex = null },
            title = { Text("Ubah Label Kota") },
            text = {
                OutlinedTextField(
                    value = renameDraft,
                    onValueChange = { renameDraft = it },
                    label = { Text("Label Jam Dunia") },
                    singleLine = true,
                    supportingText = { Text(zones[targetIdx].timeZoneId) },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.renameWorldClock(targetIdx, renameDraft)
                        renameIndex = null
                    }
                ) {
                    Text("Simpan")
                }
            },
            dismissButton = {
                TextButton(onClick = { renameIndex = null }) {
                    Text("Batal")
                }
            }
        )
    }
}

@Composable
private fun BoxRowResetDefault(onReset: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.End
    ) {
        TextButton(
            onClick = onReset,
            modifier = Modifier
                .heightIn(min = 48.dp)
                .testTag("world_clock_reset_btn")
        ) {
            Icon(Icons.Rounded.RestartAlt, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text("Reset Default")
        }
    }
}
