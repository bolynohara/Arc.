package com.example.features.finance

import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.border
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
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
import com.example.core.data.FinanceRecord
import com.example.core.utils.Formatters
import com.example.ui.theme.ExpenseRose
import com.example.ui.theme.IncomeEmerald
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.LiquidGlassCard
import kotlinx.coroutines.launch
import kotlin.math.abs

@Composable
fun UmkmReceiptTab(
    viewModel: HarmoniViewModel,
    bottomPadding: Dp
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val cs = MaterialTheme.colorScheme

    var customerName by remember { mutableStateOf("") }
    var tokenCode by remember { mutableStateOf("") }
    var paymentMethod by remember { mutableStateOf("Tunai") }
    var extraDiscountStr by remember { mutableStateOf("0") }
    var taxPctStr by remember { mutableStateOf("0") }
    var paidStr by remember { mutableStateOf("50000") }
    var nowMillis by remember { mutableStateOf(System.currentTimeMillis()) }

    val items = remember {
        mutableStateListOf(
            ReceiptItem(1L, "Minyak Goreng 1L", 2, 18000L),
            ReceiptItem(2L, "Gula Pasir 1kg", 1, 16500L),
            ReceiptItem(3L, "Indomie Goreng", 5, 3500L, discount = 1500L)
        )
    }

    var showStoreDialog by remember { mutableStateOf(false) }
    var showAddItemDialog by remember { mutableStateOf(false) }
    var isExporting by remember { mutableStateOf(false) }

    val receiptNumber = remember(settings.receiptCounter, nowMillis) {
        UmkmReceiptGenerator.formatReceiptNumber(settings.receiptCounter, nowMillis)
    }

    val receipt = remember(
        settings.storeName,
        settings.storeAddress,
        settings.storePhone,
        settings.cashierName,
        settings.receiptFooter,
        receiptNumber,
        nowMillis,
        customerName,
        paymentMethod,
        items.toList(),
        extraDiscountStr,
        taxPctStr,
        paidStr,
        tokenCode
    ) {
        UmkmReceiptData(
            storeName = settings.storeName,
            storeAddress = settings.storeAddress,
            storePhone = settings.storePhone,
            receiptNumber = receiptNumber,
            dateMillis = nowMillis,
            cashierName = settings.cashierName,
            customerName = customerName.trim(),
            paymentMethod = paymentMethod,
            items = items.toList(),
            extraDiscount = Formatters.parseLongSafe(extraDiscountStr),
            taxPercent = Formatters.parseDoubleSafe(taxPctStr).coerceIn(0.0, 50.0),
            paidAmount = Formatters.parseLongSafe(paidStr),
            footerNote = settings.receiptFooter,
            tokenCode = tokenCode.trim()
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = bottomPadding + 32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Store Profile Card
        item {
            LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(13.dp))
                                .background(cs.primary.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Storefront, contentDescription = null, tint = cs.primary)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = settings.storeName,
                                style = MaterialTheme.typography.titleMedium,
                                color = cs.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = settings.storeAddress.ifBlank { "Atur alamat & info toko UMKM" },
                                style = MaterialTheme.typography.labelSmall,
                                color = cs.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    OutlinedButton(
                        onClick = { showStoreDialog = true },
                        modifier = Modifier.testTag("receipt_edit_store_btn")
                    ) {
                        Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Toko")
                    }
                }
            }
        }

        // Items Builder
        item {
            LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Daftar Barang (${receipt.totalQty} pcs)",
                        style = MaterialTheme.typography.titleMedium,
                        color = cs.onSurface
                    )
                    Button(
                        onClick = { showAddItemDialog = true },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.testTag("receipt_add_item_btn")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Barang")
                    }
                }
                Spacer(Modifier.height(6.dp))
                if (items.isEmpty()) {
                    Text(
                        "Belum ada barang. Ketuk + Barang untuk menambahkan produk belanja.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = cs.onSurfaceVariant
                    )
                } else {
                    items.forEach { item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = cs.onSurface)
                                val discText = if (item.discount > 0) " (Disc ${Formatters.rupiah(item.discount)})" else ""
                                Text(
                                    "${item.quantity} x ${Formatters.rupiah(item.unitPrice)}$discText",
                                    fontFamily = InterFontFamily,
                                    fontSize = 11.sp,
                                    color = cs.onSurfaceVariant
                                )
                            }
                            Text(
                                Formatters.rupiah(item.lineSubtotal.coerceAtLeast(0L)),
                                fontFamily = InterFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp,
                                color = cs.onSurface
                            )
                            IconButton(onClick = { items.remove(item) }) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Hapus barang", tint = cs.onSurfaceVariant, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }

        // Payment Details Card
        item {
            LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                Text("Pembayaran & Diskon", style = MaterialTheme.typography.titleMedium, color = cs.onSurface)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = customerName,
                    onValueChange = { customerName = it },
                    label = { Text("Nama Pelanggan (opsional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = extraDiscountStr,
                        onValueChange = { extraDiscountStr = it },
                        label = { Text("Diskon (Rp)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = taxPctStr,
                        onValueChange = { taxPctStr = it },
                        label = { Text("PPN (%)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Tunai", "QRIS", "Transfer", "Debit").forEach { method ->
                        FilterChip(
                            selected = paymentMethod == method,
                            onClick = {
                                paymentMethod = method
                                if (method != "Tunai") paidStr = receipt.grandTotal.toString()
                            },
                            label = { Text(method) }
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = paidStr,
                        onValueChange = { paidStr = it },
                        label = { Text("Nominal Bayar (Rp)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f).testTag("receipt_paid_input")
                    )
                    TextButton(onClick = { paidStr = receipt.grandTotal.toString() }) {
                        Text("Uang Pas")
                    }
                }
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = tokenCode,
                    onValueChange = { tokenCode = it },
                    label = { Text("Kode Token / SN (opsional)") },
                    placeholder = { Text("Contoh: 1234-5678-9012-3456-7890") },
                    leadingIcon = { Icon(Icons.Rounded.Bolt, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    trailingIcon = {
                        if (tokenCode.isNotBlank()) {
                            TextButton(
                                onClick = { tokenCode = UmkmReceiptGenerator.formatTokenCode(tokenCode) }
                            ) {
                                Text("Format 4", fontSize = 11.sp)
                            }
                        }
                    },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("receipt_token_input")
                )
                Text(
                    text = "Cocok untuk token listrik PLN, voucher pulsa, atau nomor seri produk digital.",
                    style = MaterialTheme.typography.labelSmall,
                    color = cs.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp, start = 4.dp)
                )
            }
        }

        // Authentic Alfamart-Style Thermal Receipt Preview
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Rounded.ReceiptLong, contentDescription = null, tint = cs.primary, modifier = Modifier.size(18.dp))
                    Text("Pratinjau Struk", style = MaterialTheme.typography.titleMedium, color = cs.onSurface)
                }
                TextButton(onClick = {
                    nowMillis = System.currentTimeMillis()
                    viewModel.incrementReceiptCounter()
                    Toast.makeText(context, "Nomor struk baru dibuat", Toast.LENGTH_SHORT).show()
                }) {
                    Text("No. Baru")
                }
            }
            Spacer(Modifier.height(4.dp))
            ThermalReceiptPreviewCard(receipt = receipt)
        }

        // Action Buttons: Save PNG, Share Image, Catat ke Keuangan
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        if (items.isEmpty() || isExporting) return@Button
                        isExporting = true
                        scope.launch {
                            val res = UmkmReceiptGenerator.saveReceiptToGallery(context, receipt)
                            isExporting = false
                            res.onSuccess { msg ->
                                viewModel.incrementReceiptCounter()
                                nowMillis = System.currentTimeMillis()
                                Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                            }.onFailure { err ->
                                Toast.makeText(context, err.message ?: "Gagal menyimpan struk", Toast.LENGTH_LONG).show()
                            }
                        }
                    },
                    enabled = items.isNotEmpty() && !isExporting,
                    modifier = Modifier.weight(1f).testTag("receipt_save_png_btn")
                ) {
                    if (isExporting) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = cs.onPrimary)
                    } else {
                        Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                    Spacer(Modifier.width(6.dp))
                    Text("Simpan PNG")
                }
                Button(
                    onClick = {
                        if (items.isEmpty() || isExporting) return@Button
                        isExporting = true
                        scope.launch {
                            val res = UmkmReceiptGenerator.shareReceiptImage(context, receipt)
                            isExporting = false
                            res.onFailure { err ->
                                Toast.makeText(context, err.message ?: "Gagal membagikan struk", Toast.LENGTH_LONG).show()
                            }
                        }
                    },
                    enabled = items.isNotEmpty() && !isExporting,
                    modifier = Modifier.weight(1f).testTag("receipt_share_png_btn")
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Bagikan")
                }
            }
            Spacer(Modifier.height(8.dp))
            OutlinedButton(
                onClick = {
                    if (receipt.grandTotal > 0L) {
                        viewModel.saveFinanceRecord(
                            FinanceRecord(
                                title = "Penjualan ${receipt.receiptNumber}${if (receipt.customerName.isNotBlank()) " - ${receipt.customerName}" else ""}",
                                amount = receipt.grandTotal,
                                isIncome = true,
                                category = "Usaha",
                                note = "${receipt.totalQty} item (${receipt.paymentMethod})"
                            )
                        )
                        Toast.makeText(context, "Total struk dicatat sebagai Pemasukan", Toast.LENGTH_SHORT).show()
                    }
                },
                enabled = receipt.grandTotal > 0L,
                modifier = Modifier.fillMaxWidth().testTag("receipt_record_income_btn")
            ) {
                Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Catat Total ke Pemasukan Keuangan")
            }
        }
    }

    if (showStoreDialog) {
        EditStoreDialog(
            currentName = settings.storeName,
            currentAddress = settings.storeAddress,
            currentPhone = settings.storePhone,
            currentCashier = settings.cashierName,
            currentFooter = settings.receiptFooter,
            onDismiss = { showStoreDialog = false },
            onSave = { name, addr, phone, cashier, footer ->
                viewModel.saveStoreProfile(name, addr, phone, cashier, footer)
                showStoreDialog = false
            }
        )
    }

    if (showAddItemDialog) {
        AddReceiptItemDialog(
            onDismiss = { showAddItemDialog = false },
            onAdd = { name, qty, price, disc ->
                items.add(ReceiptItem(System.currentTimeMillis(), name, qty, price, disc))
                showAddItemDialog = false
            }
        )
    }
}

@Composable
private fun ThermalReceiptPreviewCard(receipt: UmkmReceiptData) {
    val paperWhite = Color.White
    val inkDark = Color(0xFF111827)
    val inkMuted = Color(0xFF4B5563)
    val dash = "-".repeat(64)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("receipt_preview_card")
    ) {
        // Top serrated tear edge
        SerratedEdge(color = paperWhite, isTop = true)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(paperWhite)
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = receipt.storeName.uppercase(),
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = inkDark,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            if (receipt.storeAddress.isNotBlank()) {
                Text(
                    text = receipt.storeAddress,
                    fontFamily = InterFontFamily,
                    fontSize = 11.sp,
                    color = inkMuted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            if (receipt.storePhone.isNotBlank()) {
                Text(
                    text = "Telp/WA: ${receipt.storePhone}",
                    fontFamily = InterFontFamily,
                    fontSize = 11.sp,
                    color = inkMuted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            Text(
                text = dash,
                fontFamily = InterFontFamily,
                fontSize = 11.sp,
                color = inkDark,
                textAlign = TextAlign.Center,
                maxLines = 1,
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
            )
            ReceiptLine("Tgl", UmkmReceiptGenerator.formatReceiptDateTime(receipt.dateMillis), inkDark)
            ReceiptLine("No. Struk", receipt.receiptNumber, inkDark)
            ReceiptLine("Kasir", receipt.cashierName, inkDark)
            if (receipt.customerName.isNotBlank()) {
                ReceiptLine("Pelanggan", receipt.customerName, inkDark)
            }
            Text(
                text = dash,
                fontFamily = InterFontFamily,
                fontSize = 11.sp,
                color = inkDark,
                textAlign = TextAlign.Center,
                maxLines = 1,
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
            )
            if (receipt.items.isEmpty()) {
                Text(
                    text = "(Daftar barang kosong)",
                    fontFamily = InterFontFamily,
                    fontSize = 11.sp,
                    color = inkMuted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                receipt.items.forEach { item ->
                    Text(
                        text = item.name,
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                        color = inkDark
                    )
                    ReceiptLine(
                        "  ${item.quantity} x ${Formatters.rupiah(item.unitPrice, false)}",
                        Formatters.rupiah(item.quantity * item.unitPrice, false),
                        inkDark
                    )
                    if (item.discount > 0L) {
                        ReceiptLine(
                            "  Diskon Item",
                            "-${Formatters.rupiah(item.discount, false)}",
                            ExpenseRose
                        )
                    }
                    Spacer(Modifier.height(2.dp))
                }
            }
            Text(
                text = dash,
                fontFamily = InterFontFamily,
                fontSize = 11.sp,
                color = inkDark,
                textAlign = TextAlign.Center,
                maxLines = 1,
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
            )
            ReceiptLine("Total Item", "${receipt.totalQty} pcs", inkDark)
            ReceiptLine("Subtotal", Formatters.rupiah(receipt.subtotal), inkDark)
            if (receipt.extraDiscount > 0L) {
                ReceiptLine("Diskon", "-${Formatters.rupiah(receipt.extraDiscount)}", ExpenseRose)
            }
            if (receipt.taxPercent > 0.0) {
                ReceiptLine("PPN (${receipt.taxPercent}%)", Formatters.rupiah(receipt.taxAmount), inkDark)
            }
            Spacer(Modifier.height(4.dp))
            ReceiptLine("TOTAL BELANJA", Formatters.rupiah(receipt.grandTotal), inkDark, bold = true, large = true)
            ReceiptLine(receipt.paymentMethod.uppercase(), Formatters.rupiah(receipt.paidAmount), inkDark)
            if (receipt.paidAmount >= receipt.grandTotal) {
                ReceiptLine("KEMBALI", Formatters.rupiah(receipt.changeAmount), IncomeEmerald, bold = true)
            } else {
                ReceiptLine("KURANG BAYAR", Formatters.rupiah(receipt.shortageAmount), ExpenseRose, bold = true)
            }
            if (receipt.tokenCode.isNotBlank()) {
                val context = LocalContext.current
                Spacer(Modifier.height(8.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFFF3F4F6))
                        .border(1.dp, inkDark.copy(alpha = 0.75f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "KODE TOKEN / SN",
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            color = inkMuted
                        )
                        IconButton(
                            onClick = {
                                val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                cb.setPrimaryClip(ClipData.newPlainText("Kode Token", receipt.tokenCode))
                                Toast.makeText(context, "Kode token disalin", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier.testTag("receipt_copy_token_btn")
                        ) {
                            Icon(
                                Icons.Rounded.ContentCopy,
                                contentDescription = "Salin kode token",
                                tint = inkDark,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    Text(
                        text = receipt.tokenCode,
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        letterSpacing = 1.sp,
                        color = inkDark,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Spacer(Modifier.height(2.dp))
            }
            Text(
                text = dash,
                fontFamily = InterFontFamily,
                fontSize = 11.sp,
                color = inkDark,
                textAlign = TextAlign.Center,
                maxLines = 1,
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
            )
            Text(
                text = receipt.footerNote.ifBlank { "Terima kasih atas kunjungan Anda!" },
                fontFamily = InterFontFamily,
                fontSize = 11.sp,
                color = inkMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(6.dp))
            // Barcode visual
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(34.dp)
                    .padding(horizontal = 24.dp)
            ) {
                val slots = 56
                val unitW = size.width / slots
                var hash = receipt.receiptNumber.hashCode()
                for (i in 0 until slots) {
                    val drawBar = when {
                        i == 0 || i == 2 || i == slots - 1 || i == slots - 3 -> true
                        i == 1 || i == slots - 2 -> false
                        else -> {
                            hash = hash * 1103515245 + 12345 + i * 31
                            (abs(hash) % 10) < 5
                        }
                    }
                    if (drawBar) {
                        drawRect(
                            color = inkDark,
                            topLeft = Offset(i * unitW, 0f),
                            size = Size(unitW * 0.85f, size.height)
                        )
                    }
                }
            }
            Text(
                text = receipt.receiptNumber,
                fontFamily = InterFontFamily,
                fontSize = 10.sp,
                color = inkMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
        // Bottom serrated tear edge
        SerratedEdge(color = paperWhite, isTop = false)
    }
}

@Composable
private fun SerratedEdge(color: Color, isTop: Boolean) {
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(9.dp)
    ) {
        val toothW = 14.dp.toPx()
        val path = Path().apply {
            if (isTop) {
                moveTo(0f, size.height)
                var x = 0f
                var up = true
                while (x < size.width) {
                    val nextX = (x + toothW / 2f).coerceAtMost(size.width)
                    lineTo(nextX, if (up) 0f else size.height)
                    x = nextX
                    up = !up
                }
                lineTo(size.width, size.height)
                close()
            } else {
                moveTo(0f, 0f)
                lineTo(size.width, 0f)
                var x = size.width
                var down = true
                while (x > 0f) {
                    val nextX = (x - toothW / 2f).coerceAtLeast(0f)
                    lineTo(nextX, if (down) size.height else 0f)
                    x = nextX
                    down = !down
                }
                close()
            }
        }
        drawPath(path, color)
    }
}

@Composable
private fun ReceiptLine(
    left: String,
    right: String,
    color: Color,
    bold: Boolean = false,
    large: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = left,
            fontFamily = InterFontFamily,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
            fontSize = if (large) 14.sp else 11.5.sp,
            color = color
        )
        Text(
            text = right,
            fontFamily = InterFontFamily,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
            fontSize = if (large) 14.sp else 11.5.sp,
            color = color
        )
    }
}

@Composable
private fun EditStoreDialog(
    currentName: String,
    currentAddress: String,
    currentPhone: String,
    currentCashier: String,
    currentFooter: String,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, String) -> Unit
) {
    var name by remember { mutableStateOf(currentName) }
    var addr by remember { mutableStateOf(currentAddress) }
    var phone by remember { mutableStateOf(currentPhone) }
    var cashier by remember { mutableStateOf(currentCashier) }
    var footer by remember { mutableStateOf(currentFooter) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Profil Toko UMKM") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nama Toko") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = addr, onValueChange = { addr = it }, label = { Text("Alamat Toko") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("No. Telepon / WA") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = cashier, onValueChange = { cashier = it }, label = { Text("Nama Kasir") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = footer, onValueChange = { footer = it }, label = { Text("Pesan Bawah Struk") }, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(onClick = { onSave(name, addr, phone, cashier, footer) }) { Text("Simpan") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}

@Composable
private fun AddReceiptItemDialog(
    onDismiss: () -> Unit,
    onAdd: (String, Int, Long, Long) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var qtyStr by remember { mutableStateOf("1") }
    var priceStr by remember { mutableStateOf("") }
    var discStr by remember { mutableStateOf("0") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Tambah Barang") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nama Barang") }, singleLine = true, modifier = Modifier.fillMaxWidth().testTag("receipt_item_name_input"))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = qtyStr, onValueChange = { qtyStr = it }, label = { Text("Qty") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(0.6f))
                    OutlinedTextField(value = priceStr, onValueChange = { priceStr = it }, label = { Text("Harga Satuan") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1.4f).testTag("receipt_item_price_input"))
                }
                OutlinedTextField(value = discStr, onValueChange = { discStr = it }, label = { Text("Diskon Item (Rp, opsional)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val qty = Formatters.parseLongSafe(qtyStr).toInt().coerceAtLeast(1)
                    val price = Formatters.parseLongSafe(priceStr)
                    val disc = Formatters.parseLongSafe(discStr)
                    if (name.isNotBlank() && price > 0L) {
                        onAdd(name.trim(), qty, price, disc)
                    }
                },
                modifier = Modifier.testTag("receipt_item_save_btn")
            ) { Text("Tambah") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}
