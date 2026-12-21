package com.example.features.tools

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.HarmoniViewModel
import com.example.core.utils.Formatters
import com.example.ui.theme.ExpenseRose
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.LiquidGlassCard
import com.example.ui.theme.LiquidGlassSegmentedTabs
import com.example.ui.theme.LocalLiquidGlassConfig
import kotlinx.coroutines.launch
import java.util.Locale

@Composable
fun CalculatorTab(viewModel: HarmoniViewModel, bottomPadding: Dp) {
    val history by viewModel.calcHistory.collectAsStateWithLifecycle()
    val cs = MaterialTheme.colorScheme
    val isDark = LocalLiquidGlassConfig.current.isDark

    var expression by remember { mutableStateOf("") }
    var scientific by remember { mutableStateOf(false) }
    var showHistory by remember { mutableStateOf(false) }

    val preview = remember(expression) {
        if (expression.isBlank()) "0"
        else runCatching { MathEvaluator.formatResult(MathEvaluator.evaluate(expression)) }.getOrDefault("")
    }

    val basicRows = listOf(
        listOf("C", "(", ")", "⌫"),
        listOf("7", "8", "9", "÷"),
        listOf("4", "5", "6", "×"),
        listOf("1", "2", "3", "−"),
        listOf("0", ".", "%", "+"),
        listOf("π", "e", "^", "=")
    )
    val sciRow = listOf("sin(", "cos(", "tan(", "√(", "log(", "ln(")

    fun onKey(key: String) {
        when (key) {
            "C" -> expression = ""
            "⌫" -> if (expression.isNotEmpty()) expression = expression.dropLast(1)
            "=" -> {
                if (expression.isNotBlank()) {
                    val res = runCatching { MathEvaluator.formatResult(MathEvaluator.evaluate(expression)) }.getOrDefault("Error")
                    if (res != "Error") {
                        viewModel.addCalcHistory(expression, res)
                        expression = res
                    }
                }
            }
            else -> expression += key
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = bottomPadding + 24.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilterChip(selected = !scientific, onClick = { scientific = false }, label = { Text("Dasar") })
                        FilterChip(selected = scientific, onClick = { scientific = true }, label = { Text("Ilmiah") })
                    }
                    IconButton(onClick = { showHistory = !showHistory }, modifier = Modifier.testTag("calc_history_toggle")) {
                        Icon(Icons.Rounded.History, contentDescription = "Riwayat hitung", tint = if (showHistory) cs.primary else cs.onSurfaceVariant)
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = expression.ifBlank { "0" },
                    fontFamily = InterFontFamily,
                    fontSize = 26.sp,
                    color = cs.onSurface,
                    textAlign = TextAlign.End,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.fillMaxWidth().testTag("calc_expression")
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = if (expression.isBlank()) "" else "= $preview",
                    fontFamily = InterFontFamily,
                    fontSize = 18.sp,
                    color = cs.primary,
                    textAlign = TextAlign.End,
                    modifier = Modifier.fillMaxWidth().testTag("calc_preview")
                )
            }
        }

        if (showHistory) {
            item {
                LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Riwayat (${history.size})", style = MaterialTheme.typography.titleMedium)
                        TextButton(onClick = { viewModel.clearCalcHistory() }) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                            Text("Hapus")
                        }
                    }
                    if (history.isEmpty()) {
                        Text("Belum ada riwayat perhitungan.", style = MaterialTheme.typography.bodyMedium, color = cs.onSurfaceVariant)
                    } else {
                        history.take(10).forEach { h ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { expression = h.result }
                                    .padding(vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(h.expression, fontFamily = InterFontFamily, color = cs.onSurfaceVariant, fontSize = 13.sp, modifier = Modifier.weight(1f))
                                Text("= ${h.result}", fontFamily = InterFontFamily, fontWeight = FontWeight.Bold, color = cs.primary, fontSize = 14.sp)
                            }
                        }
                    }
                }
            }
        }

        if (scientific) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    sciRow.forEach { fn ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(cs.secondary.copy(alpha = 0.16f))
                                .clickable { onKey(fn) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = fn.removeSuffix("("),
                                fontFamily = InterFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                color = cs.secondary,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }
        }

        items(basicRows) { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                row.forEach { key ->
                    val isOp = key in listOf("÷", "×", "−", "+", "^")
                    val isEq = key == "="
                    val isClear = key == "C"
                    val bg = when {
                        isEq -> cs.primary
                        isClear -> ExpenseRose.copy(alpha = 0.18f)
                        isOp -> cs.primary.copy(alpha = 0.16f)
                        isDark -> Color.White.copy(alpha = 0.09f)
                        else -> Color.White.copy(alpha = 0.72f)
                    }
                    val fg = when {
                        isEq -> cs.onPrimary
                        isClear -> ExpenseRose
                        isOp -> cs.primary
                        else -> cs.onSurface
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(58.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(bg)
                            .clickable { onKey(key) }
                            .testTag("calc_key_$key"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = key,
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 20.sp,
                            color = fg
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun UnitConverterTab(bottomPadding: Dp) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val cs = MaterialTheme.colorScheme
    val categories = ConverterCatalog.categories

    var catIdx by remember { mutableIntStateOf(0) }
    var fromIdx by remember(catIdx) { mutableIntStateOf(if (catIdx == 0) 1 else 0) } // USD -> IDR by default for Mata Uang
    var toIdx by remember(catIdx) { mutableIntStateOf(if (catIdx == 0) 0 else 1.coerceAtMost(categories[catIdx].units.lastIndex)) }
    var inputStr by remember { mutableStateOf("1") }
    var showFromMenu by remember { mutableStateOf(false) }
    var showToMenu by remember { mutableStateOf(false) }
    var showCategoryDialog by remember { mutableStateOf(false) }

    var cachedRates by remember { mutableStateOf<CachedCurrencyRates?>(null) }
    var isRefreshingRates by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        cachedRates = CurrencyRateCache.loadCached(context)
    }

    val cat = categories[catIdx]
    val isCurrencyMode = cat.name == "Mata Uang"
    val activeUnits = remember(cat, cachedRates) {
        if (isCurrencyMode) ConverterCatalog.resolveCurrencyUnits(cachedRates?.idrPerUnit) else cat.units
    }
    val fromUnit = activeUnits[fromIdx.coerceIn(0, activeUnits.lastIndex)]
    val toUnit = activeUnits[toIdx.coerceIn(0, activeUnits.lastIndex)]
    val isBaseMode = cat.specialType == SpecialConversionType.NUMBER_BASE
    val numericValue = Formatters.parseDoubleSafe(inputStr)

    val formattedResult = remember(cat, activeUnits, fromIdx, toIdx, inputStr, numericValue) {
        if (isBaseMode) {
            ConverterCatalog.convertBase(inputStr, fromUnit.radix, toUnit.radix)
        } else {
            ConverterCatalog.formatValue(
                ConverterCatalog.convertNumeric(cat, fromIdx, toIdx, numericValue, overrideUnits = activeUnits),
                isCurrency = isCurrencyMode
            )
        }
    }

    fun copyToClipboard(text: String, label: String) {
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        cm.setPrimaryClip(ClipData.newPlainText(label, text))
        Toast.makeText(context, "Disalin: $text", Toast.LENGTH_SHORT).show()
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = bottomPadding + 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${cat.name} • ${cat.units.size} satuan",
                        style = MaterialTheme.typography.titleMedium,
                        color = cs.onSurface
                    )
                    Text(
                        text = cat.subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = cs.onSurfaceVariant
                    )
                }
                OutlinedButton(
                    onClick = { showCategoryDialog = true },
                    modifier = Modifier.testTag("conv_all_categories_btn")
                ) {
                    Icon(Icons.Rounded.Apps, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Semua (${categories.size})")
                }
            }
            Spacer(Modifier.height(8.dp))
            LiquidGlassSegmentedTabs(
                tabs = categories.map { it.name },
                selectedIndex = catIdx,
                onSelect = {
                    catIdx = it
                    if (categories[it].specialType == SpecialConversionType.NUMBER_BASE) {
                        inputStr = inputStr.substringBefore(".").filter { ch -> ch.isDigit() }.ifEmpty { "255" }
                    }
                },
                tagPrefix = "conv_cat"
            )
        }

        item {
            LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                Text("Dari", style = MaterialTheme.typography.labelMedium, color = cs.onSurfaceVariant)
                Box {
                    OutlinedButton(onClick = { showFromMenu = true }, modifier = Modifier.fillMaxWidth()) {
                        Text(fromUnit.label, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    DropdownMenu(expanded = showFromMenu, onDismissRequest = { showFromMenu = false }) {
                        activeUnits.forEachIndexed { idx, u ->
                            DropdownMenuItem(text = { Text(u.label) }, onClick = { fromIdx = idx; showFromMenu = false })
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = inputStr,
                    onValueChange = { inputStr = it },
                    label = {
                        Text(if (isBaseMode) "Nilai (${fromUnit.label})" else "Nilai")
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = if (isBaseMode) KeyboardType.Text else KeyboardType.Decimal
                    ),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("conv_input")
                )

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                    IconButton(onClick = {
                        val tmp = fromIdx
                        fromIdx = toIdx
                        toIdx = tmp
                    }) {
                        Icon(Icons.Rounded.SwapVert, contentDescription = "Tukar satuan", tint = cs.primary)
                    }
                }

                Text("Ke", style = MaterialTheme.typography.labelMedium, color = cs.onSurfaceVariant)
                Box {
                    OutlinedButton(onClick = { showToMenu = true }, modifier = Modifier.fillMaxWidth()) {
                        Text(toUnit.label, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    DropdownMenu(expanded = showToMenu, onDismissRequest = { showToMenu = false }) {
                        activeUnits.forEachIndexed { idx, u ->
                            DropdownMenuItem(text = { Text(u.label) }, onClick = { toIdx = idx; showToMenu = false })
                        }
                    }
                }
                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(
                        onClick = { copyToClipboard(formattedResult, toUnit.label) },
                        modifier = Modifier.testTag("conv_copy_result_btn")
                    ) {
                        Icon(Icons.Rounded.ContentCopy, contentDescription = "Salin hasil konversi", tint = cs.primary)
                    }
                    Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                        Text(
                            text = formattedResult,
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 24.sp,
                            color = cs.primary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.testTag("conv_result"),
                            textAlign = TextAlign.End
                        )
                        Text(
                            text = toUnit.label,
                            style = MaterialTheme.typography.labelMedium,
                            color = cs.onSurfaceVariant,
                            textAlign = TextAlign.End
                        )
                    }
                }
                if (isCurrencyMode) {
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (cachedRates != null) {
                                "Kurs live • ${cachedRates!!.updatedAtLabel} • ExchangeRate-API"
                            } else {
                                "Kurs referensi offline (ketuk perbarui untuk kurs terbaru)."
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = cs.onSurfaceVariant,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(Modifier.width(8.dp))
                        OutlinedButton(
                            onClick = {
                                if (!isRefreshingRates) {
                                    isRefreshingRates = true
                                    scope.launch {
                                        val res = CurrencyRateCache.fetchAndCache(context)
                                        isRefreshingRates = false
                                        res.onSuccess { updated ->
                                            cachedRates = updated
                                            Toast.makeText(context, "Kurs mata uang diperbarui!", Toast.LENGTH_SHORT).show()
                                        }.onFailure { err ->
                                            Toast.makeText(
                                                context,
                                                err.message ?: "Gagal memperbarui kurs. Menggunakan kurs offline.",
                                                Toast.LENGTH_LONG
                                            ).show()
                                        }
                                    }
                                }
                            },
                            enabled = !isRefreshingRates,
                            modifier = Modifier.testTag("conv_refresh_rates_btn")
                        ) {
                            if (isRefreshingRates) {
                                CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp)
                            } else {
                                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                            }
                            Spacer(Modifier.width(4.dp))
                            Text(if (isRefreshingRates) "Memuat" else "Perbarui")
                        }
                    }
                } else if (cat.specialType == SpecialConversionType.SHOE_SIZE) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "*Estimasi konversi umum berdasarkan panjang kaki (bisa berbeda tipis tiap merek).",
                        style = MaterialTheme.typography.labelSmall,
                        color = cs.onSurfaceVariant
                    )
                }
            }
        }

        // All units live comparison card
        item {
            LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    "Semua Hasil (${cat.name})",
                    style = MaterialTheme.typography.titleMedium,
                    color = cs.onSurface
                )
                Text(
                    "Ketuk baris untuk menyalin nilai.",
                    style = MaterialTheme.typography.labelSmall,
                    color = cs.onSurfaceVariant
                )
                Spacer(Modifier.height(8.dp))
                activeUnits.forEachIndexed { idx, unit ->
                    val valStr = if (isBaseMode) {
                        ConverterCatalog.convertBase(inputStr, fromUnit.radix, unit.radix)
                    } else {
                        ConverterCatalog.formatValue(
                            ConverterCatalog.convertNumeric(cat, fromIdx, idx, numericValue, overrideUnits = activeUnits),
                            isCurrency = isCurrencyMode
                        )
                    }
                    val isTarget = idx == toIdx
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isTarget) cs.primary.copy(alpha = 0.12f) else Color.Transparent)
                            .clickable { copyToClipboard(valStr, unit.label) }
                            .padding(horizontal = 8.dp, vertical = 9.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = unit.label,
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (isTarget) cs.primary else cs.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = valStr,
                            fontFamily = InterFontFamily,
                            fontWeight = if (isTarget) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 13.sp,
                            color = if (isTarget) cs.primary else cs.onSurface,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }

    if (showCategoryDialog) {
        var catSearch by remember { mutableStateOf("") }
        val matched = remember(catSearch) {
            if (catSearch.isBlank()) categories.withIndex().toList()
            else categories.withIndex().filter { (_, c) ->
                c.name.contains(catSearch, ignoreCase = true) ||
                    c.subtitle.contains(catSearch, ignoreCase = true) ||
                    c.units.any { it.label.contains(catSearch, ignoreCase = true) }
            }
        }
        AlertDialog(
            onDismissRequest = { showCategoryDialog = false },
            title = { Text("Pilih Kategori Konversi (${categories.size})") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = catSearch,
                        onValueChange = { catSearch = it },
                        placeholder = { Text("Cari kategori atau satuan...") },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("conv_category_search")
                    )
                    LazyColumn(modifier = Modifier.height(300.dp)) {
                        items(matched, key = { it.index }) { (idx, c) ->
                            val selected = idx == catIdx
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (selected) cs.primary.copy(alpha = 0.14f) else Color.Transparent)
                                    .clickable {
                                        catIdx = idx
                                        if (c.specialType == SpecialConversionType.NUMBER_BASE) {
                                            inputStr = inputStr.substringBefore(".").filter { ch -> ch.isDigit() }.ifEmpty { "255" }
                                        }
                                        showCategoryDialog = false
                                    }
                                    .padding(horizontal = 10.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        c.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = if (selected) cs.primary else cs.onSurface
                                    )
                                    Text(
                                        "${c.subtitle} • ${c.units.size} satuan",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = cs.onSurfaceVariant
                                    )
                                }
                                if (selected) {
                                    Text("Aktif", style = MaterialTheme.typography.labelMedium, color = cs.primary)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showCategoryDialog = false }) { Text("Tutup") }
            }
        )
    }
}
