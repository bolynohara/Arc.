package com.example.features.finance

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Typeface
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import com.example.core.utils.Formatters
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

data class ReceiptItem(
    val id: Long,
    val name: String,
    val quantity: Int,
    val unitPrice: Long,
    val discount: Long = 0L
) {
    val lineSubtotal: Long get() = (quantity * unitPrice) - discount
}

data class UmkmReceiptData(
    val storeName: String,
    val storeAddress: String,
    val storePhone: String,
    val receiptNumber: String,
    val dateMillis: Long,
    val cashierName: String,
    val customerName: String,
    val paymentMethod: String,
    val items: List<ReceiptItem>,
    val extraDiscount: Long,
    val taxPercent: Double,
    val paidAmount: Long,
    val footerNote: String,
    val tokenCode: String = ""
) {
    val totalQty: Int get() = items.sumOf { it.quantity }
    val subtotal: Long get() = items.sumOf { it.lineSubtotal.coerceAtLeast(0L) }
    val afterDiscount: Long get() = (subtotal - extraDiscount).coerceAtLeast(0L)
    val taxAmount: Long get() = ((afterDiscount * taxPercent) / 100.0).toLong()
    val grandTotal: Long get() = afterDiscount + taxAmount
    val changeAmount: Long get() = (paidAmount - grandTotal).coerceAtLeast(0L)
    val shortageAmount: Long get() = (grandTotal - paidAmount).coerceAtLeast(0L)
}

object UmkmReceiptGenerator {

    fun formatReceiptNumber(counter: Int, dateMillis: Long = System.currentTimeMillis()): String {
        val datePart = SimpleDateFormat("yyMMdd", Locale.US).format(Date(dateMillis))
        return String.format(Locale.US, "STR-%s-%03d", datePart, counter.coerceAtLeast(1))
    }

    fun formatReceiptDateTime(dateMillis: Long): String {
        return SimpleDateFormat("dd/MM/yyyy  HH:mm:ss", Locale.US).format(Date(dateMillis))
    }

    fun formatTokenCode(raw: String): String {
        val cleaned = raw.uppercase(Locale.US).filter { it.isLetterOrDigit() }
        if (cleaned.isEmpty()) return ""
        return cleaned.chunked(4).joinToString("-")
    }

    /**
     * Renders a crisp 900px-wide Alfamart-style thermal receipt bitmap with serrated tear edges,
     * centered store header, monospaced aligned item lines, totals breakdown, and barcode.
     */
    fun renderReceiptBitmap(receipt: UmkmReceiptData): Bitmap {
        val width = 900
        val padX = 56f
        val contentWidth = width - padX * 2f

        val inkDark = Color.rgb(18, 22, 28)
        val inkMuted = Color.rgb(75, 85, 99)
        val paperBg = Color.WHITE
        val outerBg = Color.rgb(232, 237, 242)

        val monoNormal = Typeface.MONOSPACE
        val monoBold = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)

        val storePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = inkDark
            typeface = monoBold
            textSize = 36f
            textAlign = Paint.Align.CENTER
        }
        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = inkDark
            typeface = monoNormal
            textSize = 24f
            textAlign = Paint.Align.LEFT
        }
        val boldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = inkDark
            typeface = monoBold
            textSize = 26f
            textAlign = Paint.Align.LEFT
        }
        val mutedCenterPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = inkMuted
            typeface = monoNormal
            textSize = 21f
            textAlign = Paint.Align.CENTER
        }
        val dividerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = inkDark
            typeface = monoNormal
            textSize = 22f
            textAlign = Paint.Align.CENTER
        }

        val wrappedAddress = wrapText(receipt.storeAddress, mutedCenterPaint, contentWidth)
        val wrappedFooter = wrapText(
            receipt.footerNote.ifBlank { "Terima kasih atas kunjungan Anda!" },
            mutedCenterPaint,
            contentWidth
        )

        // Calculate exact total height
        var calcY = 92f // top margin + serrated top
        calcY += 46f // store name
        calcY += wrappedAddress.size * 28f
        if (receipt.storePhone.isNotBlank()) calcY += 30f
        calcY += 36f // divider
        calcY += 32f * 3 // date, no, kasir
        if (receipt.customerName.isNotBlank()) calcY += 32f
        calcY += 34f // divider
        receipt.items.forEach { item ->
            calcY += 31f // item name
            calcY += 31f // qty x price ... subtotal
            if (item.discount > 0L) calcY += 28f
            calcY += 8f
        }
        calcY += 34f // divider
        calcY += 32f // Total Item
        calcY += 32f // Subtotal
        if (receipt.extraDiscount > 0L) calcY += 32f
        if (receipt.taxPercent > 0.0) calcY += 32f
        calcY += 12f
        calcY += 42f // TOTAL BELANJA
        calcY += 34f // Bayar
        calcY += 34f // Kembali / Kurang
        val formattedToken = receipt.tokenCode.trim()
        val tokenLines = if (formattedToken.isNotBlank()) {
            wrapText(formattedToken, Paint(boldPaint).apply { textSize = 30f }, contentWidth - 40f)
        } else emptyList()
        if (tokenLines.isNotEmpty()) {
            calcY += 68f + tokenLines.size * 38f
        }
        calcY += 36f // divider
        calcY += wrappedFooter.size * 28f
        calcY += 18f
        calcY += 26f // note line
        calcY += 96f // barcode + code
        calcY += 90f // bottom padding + serrated tear

        val height = calcY.toInt().coerceAtLeast(600)
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // Subtle outer border canvas for crisp contrast in galleries
        canvas.drawColor(outerBg)

        val paperLeft = 24f
        val paperRight = width - 24f
        val paperTop = 28f
        val paperBottom = height - 28f
        val toothW = 24f
        val toothH = 14f

        val paperPath = Path().apply {
            moveTo(paperLeft, paperTop + toothH)
            var x = paperLeft
            var up = true
            while (x < paperRight) {
                val nextX = (x + toothW / 2f).coerceAtMost(paperRight)
                lineTo(nextX, if (up) paperTop else paperTop + toothH)
                x = nextX
                up = !up
            }
            lineTo(paperRight, paperBottom - toothH)
            x = paperRight
            up = true
            while (x > paperLeft) {
                val nextX = (x - toothW / 2f).coerceAtLeast(paperLeft)
                lineTo(nextX, if (up) paperBottom else paperBottom - toothH)
                x = nextX
                up = !up
            }
            close()
        }

        val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(26, 15, 23, 42)
            style = Paint.Style.FILL
        }
        canvas.save()
        canvas.translate(0f, 6f)
        canvas.drawPath(paperPath, shadowPaint)
        canvas.restore()

        val paperPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = paperBg
            style = Paint.Style.FILL
        }
        canvas.drawPath(paperPath, paperPaint)

        val centerX = width / 2f
        val dashedLine = "-".repeat(48)
        var y = 92f

        // Header
        canvas.drawText(receipt.storeName.uppercase(Locale.getDefault()).take(26), centerX, y, storePaint)
        y += 38f
        wrappedAddress.forEach { line ->
            canvas.drawText(line, centerX, y, mutedCenterPaint)
            y += 28f
        }
        if (receipt.storePhone.isNotBlank()) {
            canvas.drawText("Telp/WA: ${receipt.storePhone}", centerX, y, mutedCenterPaint)
            y += 30f
        }
        y += 10f
        canvas.drawText(dashedLine, centerX, y, dividerPaint)
        y += 34f

        // Meta
        drawKeyValue(canvas, "Tgl", formatReceiptDateTime(receipt.dateMillis), padX, width - padX, y, bodyPaint)
        y += 32f
        drawKeyValue(canvas, "No. Struk", receipt.receiptNumber, padX, width - padX, y, bodyPaint)
        y += 32f
        drawKeyValue(canvas, "Kasir", receipt.cashierName, padX, width - padX, y, bodyPaint)
        y += 32f
        if (receipt.customerName.isNotBlank()) {
            drawKeyValue(canvas, "Pelanggan", receipt.customerName, padX, width - padX, y, bodyPaint)
            y += 32f
        }
        canvas.drawText(dashedLine, centerX, y, dividerPaint)
        y += 34f

        // Items
        receipt.items.forEach { item ->
            canvas.drawText(item.name.take(36), padX, y, boldPaint)
            y += 31f
            val qtyPrice = "${item.quantity} x ${Formatters.rupiah(item.unitPrice, false)}"
            val subText = Formatters.rupiah(item.quantity * item.unitPrice, false)
            drawKeyValue(canvas, "  $qtyPrice", subText, padX, width - padX, y, bodyPaint)
            y += 31f
            if (item.discount > 0L) {
                drawKeyValue(canvas, "  Diskon Item", "-${Formatters.rupiah(item.discount, false)}", padX, width - padX, y, bodyPaint)
                y += 28f
            }
            y += 8f
        }
        canvas.drawText(dashedLine, centerX, y, dividerPaint)
        y += 34f

        // Totals
        drawKeyValue(canvas, "Total Item", "${receipt.totalQty} pcs", padX, width - padX, y, bodyPaint)
        y += 32f
        drawKeyValue(canvas, "Subtotal", Formatters.rupiah(receipt.subtotal), padX, width - padX, y, bodyPaint)
        y += 32f
        if (receipt.extraDiscount > 0L) {
            drawKeyValue(canvas, "Diskon", "-${Formatters.rupiah(receipt.extraDiscount)}", padX, width - padX, y, bodyPaint)
            y += 32f
        }
        if (receipt.taxPercent > 0.0) {
            val taxLabel = "PPN (${formatPct(receipt.taxPercent)}%)"
            drawKeyValue(canvas, taxLabel, Formatters.rupiah(receipt.taxAmount), padX, width - padX, y, bodyPaint)
            y += 32f
        }
        y += 10f
        val grandPaint = Paint(boldPaint).apply { textSize = 31f }
        drawKeyValue(canvas, "TOTAL BELANJA", Formatters.rupiah(receipt.grandTotal), padX, width - padX, y, grandPaint)
        y += 40f
        drawKeyValue(canvas, receipt.paymentMethod.uppercase(Locale.getDefault()), Formatters.rupiah(receipt.paidAmount), padX, width - padX, y, bodyPaint)
        y += 34f
        if (receipt.paidAmount >= receipt.grandTotal) {
            drawKeyValue(canvas, "KEMBALI", Formatters.rupiah(receipt.changeAmount), padX, width - padX, y, boldPaint)
        } else {
            drawKeyValue(canvas, "KURANG BAYAR", Formatters.rupiah(receipt.shortageAmount), padX, width - padX, y, boldPaint)
        }
        if (tokenLines.isNotEmpty()) {
            y += 22f
            val boxTop = y
            val boxHeight = 46f + tokenLines.size * 38f
            val boxPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(245, 247, 250)
                style = Paint.Style.FILL
            }
            val boxBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = inkDark
                style = Paint.Style.STROKE
                strokeWidth = 2.5f
            }
            canvas.drawRoundRect(padX, boxTop, width - padX, boxTop + boxHeight, 12f, 12f, boxPaint)
            canvas.drawRoundRect(padX, boxTop, width - padX, boxTop + boxHeight, 12f, 12f, boxBorder)
            val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = inkMuted
                typeface = monoBold
                textSize = 18f
                textAlign = Paint.Align.CENTER
            }
            val tokenPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = inkDark
                typeface = monoBold
                textSize = 30f
                textAlign = Paint.Align.CENTER
            }
            var ty = boxTop + 28f
            canvas.drawText("KODE TOKEN / SN", centerX, ty, labelPaint)
            ty += 38f
            tokenLines.forEach { tLine ->
                canvas.drawText(tLine, centerX, ty, tokenPaint)
                ty += 38f
            }
            y = boxTop + boxHeight + 12f
        }
        y += 36f
        canvas.drawText(dashedLine, centerX, y, dividerPaint)
        y += 34f

        // Footer
        wrappedFooter.forEach { line ->
            canvas.drawText(line, centerX, y, mutedCenterPaint)
            y += 28f
        }
        y += 6f
        canvas.drawText("Dicetak offline melalui Arc.", centerX, y, mutedCenterPaint)
        y += 28f

        // Decorative deterministic barcode from receipt number
        drawBarcode(canvas, receipt.receiptNumber, padX + 60f, width - padX - 60f, y, 54f, inkDark)
        y += 78f
        canvas.drawText(receipt.receiptNumber, centerX, y, mutedCenterPaint)

        return bitmap
    }

    private fun drawKeyValue(
        canvas: Canvas,
        leftText: String,
        rightText: String,
        leftX: Float,
        rightX: Float,
        y: Float,
        paint: Paint
    ) {
        val leftPaint = Paint(paint).apply { textAlign = Paint.Align.LEFT }
        val rightPaint = Paint(paint).apply { textAlign = Paint.Align.RIGHT }
        canvas.drawText(leftText, leftX, y, leftPaint)
        canvas.drawText(rightText, rightX, y, rightPaint)
    }

    private fun drawBarcode(
        canvas: Canvas,
        seed: String,
        startX: Float,
        endX: Float,
        topY: Float,
        barHeight: Float,
        color: Int
    ) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color
            style = Paint.Style.FILL
        }
        val totalW = endX - startX
        val slots = 64
        val unitW = totalW / slots
        var hash = seed.hashCode()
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
                val x = startX + i * unitW
                canvas.drawRect(x, topY, x + unitW * 0.88f, topY + barHeight, paint)
            }
        }
    }

    private fun wrapText(text: String, paint: Paint, maxWidth: Float): List<String> {
        if (text.isBlank()) return emptyList()
        val words = text.trim().split(Regex("\\s+"))
        val lines = mutableListOf<String>()
        var current = ""
        for (w in words) {
            val candidate = if (current.isEmpty()) w else "$current $w"
            if (paint.measureText(candidate) <= maxWidth) {
                current = candidate
            } else {
                if (current.isNotEmpty()) lines.add(current)
                current = w
            }
        }
        if (current.isNotEmpty()) lines.add(current)
        return lines
    }

    private fun formatPct(pct: Double): String {
        return if (pct == pct.toLong().toDouble()) pct.toLong().toString()
        else String.format(Locale.US, "%.1f", pct)
    }

    suspend fun saveReceiptToGallery(context: Context, receipt: UmkmReceiptData): Result<String> =
        withContext(Dispatchers.IO) {
            runCatching {
                val bitmap = renderReceiptBitmap(receipt)
                val filename = "Struk_${receipt.receiptNumber}.png"

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    val values = ContentValues().apply {
                        put(MediaStore.Images.Media.DISPLAY_NAME, filename)
                        put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                        put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/Arc")
                        put(MediaStore.Images.Media.IS_PENDING, 1)
                    }
                    val resolver = context.contentResolver
                    val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                        ?: throw IllegalStateException("Tidak dapat membuat file gambar di Galeri.")
                    resolver.openOutputStream(uri)?.use { out ->
                        bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
                    } ?: throw IllegalStateException("Gagal menulis file gambar.")
                    values.clear()
                    values.put(MediaStore.Images.Media.IS_PENDING, 0)
                    resolver.update(uri, values, null, null)
                    "Disimpan ke Galeri/Pictures/Arc/$filename"
                } else {
                    val dir = File(context.getExternalFilesDir(Environment.DIRECTORY_PICTURES), "Arc")
                    if (!dir.exists()) dir.mkdirs()
                    val file = File(dir, filename)
                    FileOutputStream(file).use { out ->
                        bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
                    }
                    "Disimpan: ${file.name}"
                }
            }
        }

    suspend fun shareReceiptImage(context: Context, receipt: UmkmReceiptData): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching {
                val bitmap = renderReceiptBitmap(receipt)
                val cacheDir = File(context.cacheDir, "receipts")
                if (!cacheDir.exists()) cacheDir.mkdirs()
                val file = File(cacheDir, "struk_${receipt.receiptNumber}.png")
                FileOutputStream(file).use { out ->
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
                }
                val uri = FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    file
                )
                withContext(Dispatchers.Main) {
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "image/png"
                        putExtra(Intent.EXTRA_STREAM, uri)
                        val tokenSuffix = if (receipt.tokenCode.isNotBlank()) "\nKode Token/SN: ${receipt.tokenCode.trim()}" else ""
                        putExtra(Intent.EXTRA_TEXT, "Struk Belanja ${receipt.storeName} (${receipt.receiptNumber}) - Total ${Formatters.rupiah(receipt.grandTotal)}$tokenSuffix")
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }
                    context.startActivity(Intent.createChooser(intent, "Bagikan Struk Keuangan"))
                }
            }
        }
}
