package com.example.features.finance

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DocumentScanner
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.HarmoniViewModel
import com.example.core.data.FinanceRecord
import com.example.core.data.SavingsGoal
import com.example.core.utils.Formatters
import com.example.features.productivity.EmptyGlassState
import com.example.ui.theme.ExpenseRose
import com.example.ui.theme.HarmoniTabTransition
import com.example.ui.theme.IncomeEmerald
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.LiquidGlassBadge
import com.example.ui.theme.LiquidGlassCard
import com.example.ui.theme.LiquidGlassSegmentedTabs
import kotlinx.coroutines.launch
import java.io.File
import kotlin.math.pow

@Composable
fun FinanceScreen(
    viewModel: HarmoniViewModel,
    contentPadding: PaddingValues
) {
    val subTab by viewModel.financeSubTab.collectAsStateWithLifecycle()
    val cs = MaterialTheme.colorScheme
    var showAddFinance by remember { mutableStateOf(false) }
    var showAddSavings by remember { mutableStateOf(false) }
    var initialSavingsCategory by remember { mutableStateOf<SavingsCategory?>(null) }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isLandscape = maxWidth >= 560.dp
        val tabs = listOf("Catat", "Nabung", "Hitung", "Struk")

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
                        text = "Keuangan",
                        style = MaterialTheme.typography.titleLarge,
                        color = cs.onSurface,
                        maxLines = 1
                    )
                    LiquidGlassSegmentedTabs(
                        tabs = tabs,
                        selectedIndex = subTab,
                        onSelect = { viewModel.setFinanceSubTab(it) },
                        tagPrefix = "fin_tab",
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(8.dp))
            } else {
                Text(
                    text = "Keuangan",
                    style = MaterialTheme.typography.headlineMedium,
                    color = cs.onSurface
                )
                Spacer(Modifier.height(10.dp))
                LiquidGlassSegmentedTabs(
                    tabs = tabs,
                    selectedIndex = subTab,
                    onSelect = { viewModel.setFinanceSubTab(it) },
                    tagPrefix = "fin_tab"
                )
                Spacer(Modifier.height(12.dp))
            }
            HarmoniTabTransition(
                targetIndex = subTab,
                label = "fin_content",
                modifier = Modifier.weight(1f)
            ) { index ->
                when (index) {
                    0 -> FinanceTrackerTab(viewModel, contentPadding.calculateBottomPadding())
                    1 -> SavingsTab(
                        viewModel = viewModel,
                        bottomPadding = contentPadding.calculateBottomPadding(),
                        onQuickCreateCategory = { cat ->
                            initialSavingsCategory = cat
                            showAddSavings = true
                        }
                    )
                    2 -> FinanceCalculatorsTab(contentPadding.calculateBottomPadding())
                    else -> UmkmReceiptTab(viewModel, contentPadding.calculateBottomPadding())
                }
            }
        }

        if (subTab == 0 || subTab == 1) {
            FloatingActionButton(
                onClick = {
                    if (subTab == 0) {
                        showAddFinance = true
                    } else {
                        initialSavingsCategory = null
                        showAddSavings = true
                    }
                },
                containerColor = cs.primary,
                contentColor = cs.onPrimary,
                shape = CircleShape,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 20.dp, bottom = contentPadding.calculateBottomPadding() + 16.dp)
                    .testTag("fin_fab_add")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Tambah catatan keuangan")
            }
        }
    }

    if (showAddFinance) {
        AddFinanceDialog(
            onDismiss = { showAddFinance = false },
            onSave = {
                viewModel.saveFinanceRecord(it)
                showAddFinance = false
            }
        )
    }

    if (showAddSavings) {
        AddSavingsDialog(
            initialCategory = initialSavingsCategory,
            onDismiss = {
                showAddSavings = false
                initialSavingsCategory = null
            },
            onSave = {
                viewModel.saveSavingsGoal(it)
                showAddSavings = false
                initialSavingsCategory = null
            }
        )
    }
}

@Composable
private fun FinanceTrackerTab(viewModel: HarmoniViewModel, bottomPadding: Dp) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val records by viewModel.finances.collectAsStateWithLifecycle()
    val cs = MaterialTheme.colorScheme
    var filterType by remember { mutableIntStateOf(0) } // 0 Semua, 1 Masuk, 2 Keluar
    var isScanning by remember { mutableStateOf(false) }
    var scannedReceipt by remember { mutableStateOf<ParsedReceipt?>(null) }
    var tempCameraUri by remember { mutableStateOf<Uri?>(null) }

    fun processScannedImage(uri: Uri) {
        if (isScanning) return
        isScanning = true
        scope.launch {
            val res = ReceiptOcrParser.scanReceiptFromUri(context, uri)
            isScanning = false
            res.onSuccess { parsed ->
                scannedReceipt = parsed
            }.onFailure { err ->
                Toast.makeText(
                    context,
                    err.message ?: "Gagal membaca struk. Pastikan teks terlihat jelas.",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) processScannedImage(uri)
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val uri = tempCameraUri
        if (success && uri != null) {
            processScannedImage(uri)
        }
    }

    fun launchCameraCapture() {
        runCatching {
            val dir = File(context.cacheDir, "receipts").apply { if (!exists()) mkdirs() }
            val photoFile = File(dir, "scan_temp.jpg")
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", photoFile)
            tempCameraUri = uri
            cameraLauncher.launch(uri)
        }.onFailure {
            Toast.makeText(context, "Tidak dapat membuka kamera perangkat.", Toast.LENGTH_SHORT).show()
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) launchCameraCapture()
        else Toast.makeText(context, "Izin kamera diperlukan untuk memotret struk.", Toast.LENGTH_SHORT).show()
    }

    val totalIncome = remember(records) { records.filter { it.isIncome }.sumOf { it.amount } }
    val totalExpense = remember(records) { records.filter { !it.isIncome }.sumOf { it.amount } }
    val balance = totalIncome - totalExpense
    val totalFlow = (totalIncome + totalExpense).coerceAtLeast(1L)

    val filtered = remember(records, filterType) {
        when (filterType) {
            1 -> records.filter { it.isIncome }
            2 -> records.filter { !it.isIncome }
            else -> records
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = bottomPadding + 92.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Donut Chart
                    Canvas(modifier = Modifier.size(84.dp)) {
                        val stroke = Stroke(width = 12.dp.toPx(), cap = StrokeCap.Round)
                        if (records.isEmpty()) {
                            drawArc(
                                color = cs.primary.copy(alpha = 0.2f),
                                startAngle = 0f,
                                sweepAngle = 360f,
                                useCenter = false,
                                style = stroke
                            )
                        } else {
                            val incSweep = (totalIncome.toFloat() / totalFlow.toFloat()) * 360f
                            val expSweep = 360f - incSweep
                            drawArc(
                                color = IncomeEmerald,
                                startAngle = -90f,
                                sweepAngle = incSweep,
                                useCenter = false,
                                style = stroke
                            )
                            drawArc(
                                color = ExpenseRose,
                                startAngle = -90f + incSweep,
                                sweepAngle = expSweep,
                                useCenter = false,
                                style = stroke
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Total Saldo", style = MaterialTheme.typography.labelMedium, color = cs.onSurfaceVariant)
                        Text(
                            text = Formatters.rupiah(balance),
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            color = cs.onSurface
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Column {
                                Text("Pemasukan", style = MaterialTheme.typography.labelSmall, color = IncomeEmerald)
                                Text(Formatters.rupiah(totalIncome), fontFamily = InterFontFamily, fontSize = 12.sp, color = cs.onSurface)
                            }
                            Column {
                                Text("Pengeluaran", style = MaterialTheme.typography.labelSmall, color = ExpenseRose)
                                Text(Formatters.rupiah(totalExpense), fontFamily = InterFontFamily, fontSize = 12.sp, color = cs.onSurface)
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            MonthlyFinanceChartCard(records = records)
            Spacer(Modifier.height(10.dp))
            // Scan Struk Card (E-Wallet, Perbankan, Outlet like Alfamart)
            LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(cs.primary.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isScanning) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = cs.primary)
                        } else {
                            Icon(Icons.Rounded.DocumentScanner, contentDescription = null, tint = cs.primary)
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            if (isScanning) "Membaca struk secara offline..." else "Scan Struk Otomatis",
                            style = MaterialTheme.typography.titleMedium,
                            color = cs.onSurface
                        )
                        Text(
                            "E-Wallet (GoPay/DANA/OVO/ShopeePay), m-Banking, & struk outlet (Alfamart/Indomaret)",
                            style = MaterialTheme.typography.labelSmall,
                            color = cs.onSurfaceVariant
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        enabled = !isScanning,
                        modifier = Modifier.weight(1f).testTag("scan_struk_gallery_btn")
                    ) {
                        Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Galeri / Screenshot", maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = {
                            val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
                            if (granted) launchCameraCapture()
                            else cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                        },
                        enabled = !isScanning,
                        modifier = Modifier.testTag("scan_struk_camera_btn")
                    ) {
                        Icon(Icons.Rounded.CameraAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Kamera")
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
            ) {
                FilterChip(selected = filterType == 0, onClick = { filterType = 0 }, label = { Text("Semua") })
                FilterChip(selected = filterType == 1, onClick = { filterType = 1 }, label = { Text("Masuk") })
                FilterChip(selected = filterType == 2, onClick = { filterType = 2 }, label = { Text("Keluar") })
            }
        }

        if (filtered.isEmpty()) {
            item {
                EmptyGlassState(
                    icon = Icons.Rounded.AccountBalanceWallet,
                    title = "Belum ada transaksi",
                    subtitle = "Catat pemasukan dan pengeluaran harian Anda untuk memantau arus kas secara offline."
                )
            }
        }

        items(filtered, key = { it.id }) { rec ->
            val col = if (rec.isIncome) IncomeEmerald else ExpenseRose
            LiquidGlassCard(modifier = Modifier.fillMaxWidth(), padding = 13.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(col.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            if (rec.isIncome) Icons.Rounded.ArrowDownward else Icons.Rounded.ArrowUpward,
                            contentDescription = null,
                            tint = col
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(rec.title, style = MaterialTheme.typography.titleMedium, color = cs.onSurface)
                        Text("${rec.category} • ${Formatters.compactDate(rec.dateMillis)}", style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
                    }
                    Text(
                        text = (if (rec.isIncome) "+" else "-") + Formatters.rupiah(rec.amount),
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        color = col
                    )
                    IconButton(onClick = { viewModel.deleteFinanceRecord(rec) }) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Hapus transaksi", tint = cs.onSurfaceVariant, modifier = Modifier.size(19.dp))
                    }
                }
            }
        }
    }

    scannedReceipt?.let { parsed ->
        AddFinanceDialog(
            prefill = parsed,
            onDismiss = { scannedReceipt = null },
            onSave = {
                viewModel.saveFinanceRecord(it)
                scannedReceipt = null
                Toast.makeText(context, "Hasil scan struk disimpan!", Toast.LENGTH_SHORT).show()
            }
        )
    }
}

@Composable
private fun SavingsTab(
    viewModel: HarmoniViewModel,
    bottomPadding: Dp,
    onQuickCreateCategory: (SavingsCategory) -> Unit
) {
    val goals by viewModel.savings.collectAsStateWithLifecycle()
    val cs = MaterialTheme.colorScheme
    var activeAdjustGoal by remember { mutableStateOf<Pair<SavingsGoal, Boolean>?>(null) }
    var filterCategoryIdx by remember { mutableIntStateOf(-1) } // -1 = Semua

    val totalSaved = remember(goals) { goals.sumOf { it.currentAmount } }
    val totalTarget = remember(goals) { goals.sumOf { it.targetAmount }.coerceAtLeast(1L) }

    val activeFilterCategories = remember(goals) {
        goals.map { it.accentIndex }.distinct().map { SavingsCategories.fromIndex(it) }
    }
    val filteredGoals = remember(goals, filterCategoryIdx) {
        if (filterCategoryIdx < 0) goals else goals.filter { it.accentIndex == filterCategoryIdx }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = bottomPadding + 92.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Quick Template Categories (Beli Motor, Beli Rumah, Menikah, etc.)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Pilih Kategori Target Impian",
                    style = MaterialTheme.typography.labelLarge,
                    color = cs.onSurface
                )
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
                ) {
                    items(SavingsCategories.quickTemplates) { cat ->
                        FilterChip(
                            selected = false,
                            onClick = { onQuickCreateCategory(cat) },
                            leadingIcon = {
                                Icon(
                                    imageVector = cat.icon,
                                    contentDescription = null,
                                    tint = cat.accent,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            label = { Text(cat.label, maxLines = 1) },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("savings_template_${cat.index}")
                        )
                    }
                }
            }
        }

        if (goals.isNotEmpty()) {
            item {
                LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text("Total Tabungan Terkumpul", style = MaterialTheme.typography.labelMedium, color = cs.onSurfaceVariant)
                    Text(
                        Formatters.rupiah(totalSaved),
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 24.sp,
                        color = cs.primary
                    )
                    Text(
                        "Dari total target ${Formatters.rupiah(totalTarget)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = cs.onSurfaceVariant
                    )
                }
            }

            if (activeFilterCategories.size > 1) {
                item {
                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
                    ) {
                        item {
                            FilterChip(
                                selected = filterCategoryIdx < 0,
                                onClick = { filterCategoryIdx = -1 },
                                label = { Text("Semua") }
                            )
                        }
                        items(activeFilterCategories) { cat ->
                            FilterChip(
                                selected = filterCategoryIdx == cat.index,
                                onClick = { filterCategoryIdx = cat.index },
                                leadingIcon = {
                                    Icon(cat.icon, contentDescription = null, tint = cat.accent, modifier = Modifier.size(16.dp))
                                },
                                label = { Text(cat.label, maxLines = 1) }
                            )
                        }
                    }
                }
            }
        } else {
            item {
                EmptyGlassState(
                    icon = Icons.Rounded.Savings,
                    title = "Mulai target menabung",
                    subtitle = "Ketuk kategori impian di atas (Beli Motor, Beli Rumah, Menikah, dll.) atau tombol + di kanan bawah."
                )
            }
        }

        items(filteredGoals, key = { it.id }) { goal ->
            val category = SavingsCategories.fromIndex(goal.accentIndex)
            val progress = (goal.currentAmount.toFloat() / goal.targetAmount.coerceAtLeast(1L).toFloat()).coerceIn(0f, 1f)
            val remaining = (goal.targetAmount - goal.currentAmount).coerceAtLeast(0L)
            val barColor = if (remaining == 0L) IncomeEmerald else category.accent
            LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(category.accent.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = category.icon,
                            contentDescription = category.label,
                            tint = category.accent,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(goal.name, style = MaterialTheme.typography.titleMedium, color = cs.onSurface)
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            LiquidGlassBadge(text = category.label, color = category.accent)
                            if (goal.targetDateLabel.isNotBlank()) {
                                Text(
                                    text = "Target: ${goal.targetDateLabel}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = cs.onSurfaceVariant
                                )
                            }
                        }
                    }
                    LiquidGlassBadge(text = "${(progress * 100).toInt()}%", color = barColor)
                    IconButton(onClick = { viewModel.deleteSavingsGoal(goal) }) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Hapus target", tint = cs.onSurfaceVariant)
                    }
                }
                Spacer(Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxWidth().height(9.dp).clip(CircleShape),
                    strokeCap = StrokeCap.Round,
                    color = barColor,
                    trackColor = category.accent.copy(alpha = 0.14f)
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            "${Formatters.rupiah(goal.currentAmount)} / ${Formatters.rupiah(goal.targetAmount)}",
                            fontFamily = InterFontFamily,
                            fontSize = 12.sp,
                            color = cs.onSurface
                        )
                        Text(
                            if (remaining == 0L) "Target Tercapai!" else "Kurang ${Formatters.rupiah(remaining)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (remaining == 0L) IncomeEmerald else cs.onSurfaceVariant
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { activeAdjustGoal = goal to false }) {
                            Icon(Icons.Rounded.Remove, contentDescription = null, modifier = Modifier.size(16.dp))
                            Text("Tarik")
                        }
                        Button(onClick = { activeAdjustGoal = goal to true }) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Text("Setor")
                        }
                    }
                }
            }
        }
    }

    activeAdjustGoal?.let { (goal, isDeposit) ->
        var amountStr by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { activeAdjustGoal = null },
            title = { Text(if (isDeposit) "Setor ke ${goal.name}" else "Tarik dari ${goal.name}") },
            text = {
                OutlinedTextField(
                    value = amountStr,
                    onValueChange = { amountStr = it },
                    label = { Text("Nominal (Rp)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    val amt = Formatters.parseLongSafe(amountStr)
                    if (amt > 0) viewModel.adjustSavingsGoal(goal, if (isDeposit) amt else -amt)
                    activeAdjustGoal = null
                }) { Text("Konfirmasi") }
            },
            dismissButton = { TextButton(onClick = { activeAdjustGoal = null }) { Text("Batal") } }
        )
    }
}

@Composable
private fun FinanceCalculatorsTab(bottomPadding: Dp) {
    val cs = MaterialTheme.colorScheme
    var mode by remember { mutableIntStateOf(0) } // 0 Cicilan, 1 Zakat, 2 Diskon/PPN, 3 Proyeksi, 4 Margin

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = bottomPadding + 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            LiquidGlassSegmentedTabs(
                tabs = listOf("Cicilan", "Zakat", "Diskon", "Proyeksi", "Margin"),
                selectedIndex = mode,
                onSelect = { mode = it },
                tagPrefix = "fincalc"
            )
        }

        item {
            when (mode) {
                0 -> LoanCalculatorCard()
                1 -> ZakatCalculatorCard()
                2 -> DiscountTaxCard()
                3 -> SavingsProjectionCard()
                else -> MarginCalculatorCard()
            }
        }
    }
}

@Composable
private fun LoanCalculatorCard() {
    var principalStr by remember { mutableStateOf("100000000") }
    var rateStr by remember { mutableStateOf("8") }
    var monthsStr by remember { mutableStateOf("60") }

    val p = Formatters.parseDoubleSafe(principalStr)
    val annualRate = Formatters.parseDoubleSafe(rateStr) / 100.0
    val n = Formatters.parseDoubleSafe(monthsStr).coerceAtLeast(1.0)
    val r = annualRate / 12.0
    val monthly = if (r == 0.0) p / n else p * (r * (1 + r).pow(n)) / ((1 + r).pow(n) - 1)
    val totalPay = monthly * n
    val totalInterest = (totalPay - p).coerceAtLeast(0.0)

    LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
        Text("Kalkulator Cicilan / KPR (Anuitas)", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(value = principalStr, onValueChange = { principalStr = it }, label = { Text("Jumlah Pinjaman (Rp)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(value = rateStr, onValueChange = { rateStr = it }, label = { Text("Bunga/thn (%)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
            OutlinedTextField(value = monthsStr, onValueChange = { monthsStr = it }, label = { Text("Tenor (bulan)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
        }
        Spacer(Modifier.height(14.dp))
        ResultRow("Cicilan per Bulan", Formatters.rupiah(monthly.toLong()), MaterialTheme.colorScheme.primary)
        ResultRow("Total Bunga", Formatters.rupiah(totalInterest.toLong()), ExpenseRose)
        ResultRow("Total Pembayaran", Formatters.rupiah(totalPay.toLong()), MaterialTheme.colorScheme.onSurface)
    }
}

@Composable
private fun ZakatCalculatorCard() {
    var wealthStr by remember { mutableStateOf("100000000") }
    var goldPriceStr by remember { mutableStateOf("1500000") }
    val wealth = Formatters.parseLongSafe(wealthStr)
    val goldPrice = Formatters.parseLongSafe(goldPriceStr)
    val nisab = goldPrice * 85L
    val obligatory = wealth >= nisab && nisab > 0L
    val zakat = if (obligatory) (wealth * 25L) / 1000L else 0L

    LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
        Text("Kalkulator Zakat Maal (2,5%)", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(value = wealthStr, onValueChange = { wealthStr = it }, label = { Text("Total Harta Tersimpan (Rp)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(value = goldPriceStr, onValueChange = { goldPriceStr = it }, label = { Text("Harga Emas / gram (Rp)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(14.dp))
        ResultRow("Nisab (85 gr emas)", Formatters.rupiah(nisab), MaterialTheme.colorScheme.onSurfaceVariant)
        ResultRow("Status", if (obligatory) "Wajib Zakat" else "Belum Mencapai Nisab", if (obligatory) IncomeEmerald else MaterialTheme.colorScheme.onSurfaceVariant)
        ResultRow("Zakat yang Dibayar", Formatters.rupiah(zakat), MaterialTheme.colorScheme.primary)
    }
}

@Composable
private fun DiscountTaxCard() {
    var priceStr by remember { mutableStateOf("250000") }
    var discStr by remember { mutableStateOf("20") }
    var taxStr by remember { mutableStateOf("11") }

    val price = Formatters.parseDoubleSafe(priceStr)
    val disc = Formatters.parseDoubleSafe(discStr) / 100.0
    val tax = Formatters.parseDoubleSafe(taxStr) / 100.0
    val saved = price * disc
    val afterDisc = price - saved
    val taxAmt = afterDisc * tax
    val finalPrice = afterDisc + taxAmt

    LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
        Text("Hitung Diskon & PPN", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(value = priceStr, onValueChange = { priceStr = it }, label = { Text("Harga Awal (Rp)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(value = discStr, onValueChange = { discStr = it }, label = { Text("Diskon (%)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
            OutlinedTextField(value = taxStr, onValueChange = { taxStr = it }, label = { Text("PPN / Pajak (%)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
        }
        Spacer(Modifier.height(14.dp))
        ResultRow("Hemat Diskon", Formatters.rupiah(saved.toLong()), IncomeEmerald)
        ResultRow("Pajak (PPN)", Formatters.rupiah(taxAmt.toLong()), ExpenseRose)
        ResultRow("Harga Akhir", Formatters.rupiah(finalPrice.toLong()), MaterialTheme.colorScheme.primary)
    }
}

@Composable
private fun SavingsProjectionCard() {
    var monthlyStr by remember { mutableStateOf("500000") }
    var rateStr by remember { mutableStateOf("5") }
    var yearsStr by remember { mutableStateOf("5") }

    val m = Formatters.parseDoubleSafe(monthlyStr)
    val r = Formatters.parseDoubleSafe(rateStr) / 100.0 / 12.0
    val n = (Formatters.parseDoubleSafe(yearsStr) * 12.0).coerceAtLeast(1.0)
    val future = if (r == 0.0) m * n else m * (((1 + r).pow(n) - 1) / r)
    val deposited = m * n
    val profit = (future - deposited).coerceAtLeast(0.0)

    LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
        Text("Proyeksi Nabung Rutin", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(value = monthlyStr, onValueChange = { monthlyStr = it }, label = { Text("Setoran Bulanan (Rp)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(value = rateStr, onValueChange = { rateStr = it }, label = { Text("Imbal Hasil/thn (%)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
            OutlinedTextField(value = yearsStr, onValueChange = { yearsStr = it }, label = { Text("Durasi (tahun)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
        }
        Spacer(Modifier.height(14.dp))
        ResultRow("Total Disetor", Formatters.rupiah(deposited.toLong()), MaterialTheme.colorScheme.onSurfaceVariant)
        ResultRow("Estimasi Imbal Hasil", Formatters.rupiah(profit.toLong()), IncomeEmerald)
        ResultRow("Nilai Akhir", Formatters.rupiah(future.toLong()), MaterialTheme.colorScheme.primary)
    }
}

@Composable
private fun MarginCalculatorCard() {
    var costStr by remember { mutableStateOf("50000") }
    var sellStr by remember { mutableStateOf("75000") }
    val cost = Formatters.parseDoubleSafe(costStr)
    val sell = Formatters.parseDoubleSafe(sellStr)
    val profit = sell - cost
    val marginPct = if (sell > 0) (profit / sell) * 100 else 0.0
    val markupPct = if (cost > 0) (profit / cost) * 100 else 0.0

    LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
        Text("Margin & Untung Dagang", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(value = costStr, onValueChange = { costStr = it }, label = { Text("Harga Modal / HPP (Rp)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(value = sellStr, onValueChange = { sellStr = it }, label = { Text("Harga Jual (Rp)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(14.dp))
        ResultRow("Laba Bersih", Formatters.rupiah(profit.toLong()), if (profit >= 0) IncomeEmerald else ExpenseRose)
        ResultRow("Margin Laba", String.format(java.util.Locale.US, "%.1f%%", marginPct), MaterialTheme.colorScheme.primary)
        ResultRow("Markup", String.format(java.util.Locale.US, "%.1f%%", markupPct), MaterialTheme.colorScheme.onSurface)
    }
}

@Composable
private fun ResultRow(label: String, value: String, valueColor: Color) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, fontFamily = InterFontFamily, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = valueColor)
    }
}

@Composable
private fun AddFinanceDialog(
    onDismiss: () -> Unit,
    onSave: (FinanceRecord) -> Unit,
    prefill: ParsedReceipt? = null
) {
    var title by remember(prefill) { mutableStateOf(prefill?.title.orEmpty()) }
    var amountStr by remember(prefill) { mutableStateOf(prefill?.amount?.takeIf { it > 0L }?.toString().orEmpty()) }
    var isIncome by remember(prefill) { mutableStateOf(prefill?.isIncome ?: false) }
    val expCats = listOf("Makan", "Transport", "Belanja", "Tagihan", "Sedekah")
    val incCats = listOf("Gaji", "Bonus", "Usaha", "Investasi", "Lainnya")
    var category by remember(prefill) {
        mutableStateOf(
            prefill?.suggestedCategory?.takeIf { it in expCats || it in incCats }
                ?: if (prefill?.isIncome == true) "Lainnya" else "Makan"
        )
    }
    var note by remember(prefill) { mutableStateOf(prefill?.note.orEmpty()) }
    val activeCats = if (isIncome) incCats else expCats

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(if (prefill != null) "Hasil Scan Struk" else "Catat Transaksi")
                if (prefill != null) {
                    val badgeText = listOf(prefill.sourceType.label, prefill.providerName)
                        .filter { it.isNotBlank() }
                        .distinct()
                        .joinToString(" • ")
                    Spacer(Modifier.height(4.dp))
                    LiquidGlassBadge(text = badgeText, color = IncomeEmerald)
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = !isIncome, onClick = { isIncome = false; if (category !in expCats) category = expCats.first() }, label = { Text("Pengeluaran") })
                    FilterChip(selected = isIncome, onClick = { isIncome = true; if (category !in incCats) category = incCats.first() }, label = { Text("Pemasukan") })
                }
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Keterangan") }, singleLine = true, modifier = Modifier.fillMaxWidth().testTag("fin_title_input"))
                OutlinedTextField(value = amountStr, onValueChange = { amountStr = it }, label = { Text("Nominal (Rp)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth().testTag("fin_amount_input"))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    activeCats.take(3).forEach { c ->
                        FilterChip(selected = category == c, onClick = { category = c }, label = { Text(c) })
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    activeCats.drop(3).forEach { c ->
                        FilterChip(selected = category == c, onClick = { category = c }, label = { Text(c) })
                    }
                }
                OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("Catatan (opsional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                if (prefill != null && prefill.rawTextPreview.isNotBlank()) {
                    Text(
                        text = "Teks terbaca: ${prefill.rawTextPreview.lines().take(3).joinToString(" | ")}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amt = Formatters.parseLongSafe(amountStr)
                    if (amt > 0) {
                        onSave(
                            FinanceRecord(
                                title = title.ifBlank { category },
                                amount = amt,
                                isIncome = isIncome,
                                category = category,
                                note = note.trim()
                            )
                        )
                    }
                },
                modifier = Modifier.testTag("fin_save_btn")
            ) { Text("Simpan") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}

@Composable
private fun AddSavingsDialog(
    initialCategory: SavingsCategory? = null,
    onDismiss: () -> Unit,
    onSave: (SavingsGoal) -> Unit
) {
    val startCat = initialCategory ?: SavingsCategories.all.first()
    var selectedCat by remember { mutableStateOf(startCat) }
    var name by remember { mutableStateOf(startCat.defaultGoalName) }
    var targetStr by remember {
        mutableStateOf(if (startCat.suggestedTarget > 0L) startCat.suggestedTarget.toString() else "")
    }
    var initialStr by remember { mutableStateOf("0") }
    var targetDateLabel by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Target Tabungan Baru") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Kategori", style = MaterialTheme.typography.labelLarge)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(SavingsCategories.all) { cat ->
                        FilterChip(
                            selected = selectedCat.index == cat.index,
                            onClick = {
                                val prevDefaultName = selectedCat.defaultGoalName
                                val prevDefaultTarget = if (selectedCat.suggestedTarget > 0L) selectedCat.suggestedTarget.toString() else ""
                                selectedCat = cat
                                if (name.isBlank() || name == prevDefaultName) {
                                    name = cat.defaultGoalName
                                }
                                if (targetStr.isBlank() || targetStr == prevDefaultTarget) {
                                    targetStr = if (cat.suggestedTarget > 0L) cat.suggestedTarget.toString() else ""
                                }
                            },
                            leadingIcon = {
                                Icon(cat.icon, contentDescription = null, tint = cat.accent, modifier = Modifier.size(16.dp))
                            },
                            label = { Text(cat.label, maxLines = 1) },
                            modifier = Modifier.testTag("savings_dialog_cat_${cat.index}")
                        )
                    }
                }
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nama target (cth: Beli Motor)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("savings_name_input")
                )
                OutlinedTextField(
                    value = targetStr,
                    onValueChange = { targetStr = it },
                    label = { Text("Target nominal (Rp)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("savings_target_input")
                )
                OutlinedTextField(
                    value = initialStr,
                    onValueChange = { initialStr = it },
                    label = { Text("Saldo awal (Rp)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = targetDateLabel,
                    onValueChange = { targetDateLabel = it },
                    label = { Text("Target waktu (opsional, cth: Des 2027)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val target = Formatters.parseLongSafe(targetStr)
                    val init = Formatters.parseLongSafe(initialStr)
                    if (name.isNotBlank() && target > 0) {
                        onSave(
                            SavingsGoal(
                                name = name.trim(),
                                targetAmount = target,
                                currentAmount = init,
                                targetDateLabel = targetDateLabel.trim(),
                                accentIndex = selectedCat.index
                            )
                        )
                    }
                },
                modifier = Modifier.testTag("savings_save_btn")
            ) { Text("Simpan") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}
