package com.example.features.finance

import android.content.Context
import android.net.Uri
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.util.Locale
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

enum class ReceiptSourceType(val label: String) {
    EWALLET("E-Wallet"),
    BANKING("Perbankan"),
    OUTLET("Struk Outlet"),
    UNKNOWN("Struk Umum")
}

data class ParsedReceipt(
    val sourceType: ReceiptSourceType,
    val providerName: String,
    val title: String,
    val amount: Long,
    val isIncome: Boolean,
    val suggestedCategory: String,
    val note: String,
    val rawTextPreview: String
)

object ReceiptOcrParser {

    suspend fun scanReceiptFromUri(context: Context, uri: Uri): Result<ParsedReceipt> =
        withContext(Dispatchers.Default) {
            runCatching {
                val image = withContext(Dispatchers.IO) {
                    InputImage.fromFilePath(context, uri)
                }
                val rawText = recognizeText(image)
                if (rawText.isBlank()) {
                    throw IllegalStateException("Tidak ada teks yang terbaca pada gambar. Coba gunakan foto/screenshot yang lebih jelas.")
                }
                parseIndonesianReceipt(rawText)
            }
        }

    private suspend fun recognizeText(image: InputImage): String {
        val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
        return suspendCancellableCoroutine { cont ->
            recognizer.process(image)
                .addOnSuccessListener { visionText ->
                    recognizer.close()
                    if (cont.isActive) cont.resume(visionText.text)
                }
                .addOnFailureListener { e ->
                    recognizer.close()
                    if (cont.isActive) cont.resumeWithException(e)
                }
        }
    }

    /**
     * Parses OCR text from Indonesian E-Wallets (GoPay, OVO, DANA, ShopeePay, LinkAja),
     * Mobile Banking (BCA, Mandiri Livin', BRImo, BNI, BSI, SeaBank, Jago, QRIS),
     * and Retail Outlet Thermal Receipts (Alfamart, Alfamidi, Indomaret, Superindo, dll.).
     */
    fun parseIndonesianReceipt(rawText: String): ParsedReceipt {
        val lines = rawText.lines().map { it.trim() }.filter { it.isNotBlank() }
        val lower = rawText.lowercase(Locale.ROOT)

        // 1. Detect Source & Provider
        val (sourceType, provider) = detectProvider(lower)

        // 2. Detect Income vs Expense
        val isIncome = lower.contains("transfer masuk") ||
            lower.contains("dana masuk") ||
            lower.contains("uang masuk") ||
            lower.contains("terima uang") ||
            lower.contains("saldo diterima") ||
            lower.contains("top up berhasil") && lower.contains("diterima") ||
            lower.contains("kredit") && !lower.contains("kartu kredit")

        // 3. Extract primary total / nominal
        val amount = extractPrimaryAmount(lines)

        // 4. Extract merchant / recipient / description
        val merchant = extractMerchantOrRecipient(lines, sourceType, provider)

        // 5. Extract category
        val category = when {
            isIncome -> "Lainnya"
            sourceType == ReceiptSourceType.OUTLET -> "Belanja"
            lower.contains("pln") || lower.contains("listrik") || lower.contains("pdam") ||
                lower.contains("bpjs") || lower.contains("pulsa") || lower.contains("paket data") ||
                lower.contains("token") || lower.contains("wifi") || lower.contains("indihome") -> "Tagihan"
            lower.contains("grabfood") || lower.contains("gofood") || lower.contains("shopeefood") ||
                lower.contains("kopi") || lower.contains("resto") || lower.contains("warung") ||
                lower.contains("cafe") || lower.contains("makan") -> "Makan"
            lower.contains("gojek") || lower.contains("goride") || lower.contains("gocar") ||
                lower.contains("grab") || lower.contains("pertamina") || lower.contains("spbu") ||
                lower.contains("parkir") || lower.contains("tol") -> "Transport"
            lower.contains("zakat") || lower.contains("infaq") || lower.contains("sedekah") ||
                lower.contains("donasi") -> "Sedekah"
            else -> "Belanja"
        }

        val title = buildString {
            if (provider.isNotBlank()) {
                append(provider)
                if (merchant.isNotBlank() && !merchant.equals(provider, ignoreCase = true)) {
                    append(" - ")
                    append(merchant)
                }
            } else if (merchant.isNotBlank()) {
                append(merchant)
            } else {
                append(sourceType.label)
            }
        }.take(60)

        val refNo = extractReference(lines)
        val noteParts = mutableListOf<String>()
        noteParts.add("Scan ${sourceType.label}")
        if (refNo.isNotBlank()) noteParts.add("Ref: $refNo")

        return ParsedReceipt(
            sourceType = sourceType,
            providerName = provider,
            title = title,
            amount = amount,
            isIncome = isIncome,
            suggestedCategory = category,
            note = noteParts.joinToString(" • "),
            rawTextPreview = lines.take(6).joinToString("\n")
        )
    }

    private fun detectProvider(lower: String): Pair<ReceiptSourceType, String> {
        // Retail Outlets
        val outlets = listOf(
            "alfamart" to "Alfamart",
            "alfamidi" to "Alfamidi",
            "indomaret" to "Indomaret",
            "super indo" to "Super Indo",
            "superindo" to "Super Indo",
            "lawson" to "Lawson",
            "familymart" to "FamilyMart",
            "hypermart" to "Hypermart",
            "circle k" to "Circle K",
            "transmart" to "Transmart",
            "mr.diy" to "MR.DIY",
            "ace hardware" to "ACE Hardware",
            "mixue" to "Mixue"
        )
        outlets.firstOrNull { lower.contains(it.first) }?.let {
            return ReceiptSourceType.OUTLET to it.second
        }

        // E-Wallets
        val ewallets = listOf(
            "gopay" to "GoPay",
            "gojek" to "GoPay",
            "dana" to "DANA",
            "ovo" to "OVO",
            "shopeepay" to "ShopeePay",
            "linkaja" to "LinkAja",
            "jenius pay" to "Jenius Pay",
            "isaku" to "i.saku",
            "astrapay" to "AstraPay"
        )
        ewallets.firstOrNull { lower.contains(it.first) }?.let {
            return ReceiptSourceType.EWALLET to it.second
        }

        // Banking
        val banks = listOf(
            "m-bca" to "BCA Mobile",
            "mybca" to "myBCA",
            "bca" to "BCA",
            "livin" to "Livin' Mandiri",
            "mandiri" to "Mandiri",
            "brimo" to "BRImo",
            "bank bri" to "BRI",
            "bri" to "BRI",
            "wondr" to "wondr BNI",
            "bni" to "BNI",
            "bank bsi" to "BSI",
            "bsi" to "BSI",
            "seabank" to "SeaBank",
            "bank jago" to "Bank Jago",
            "jago" to "Bank Jago",
            "cimb" to "CIMB Niaga",
            "permata" to "PermataBank",
            "btn" to "BTN",
            "qris" to "QRIS"
        )
        banks.firstOrNull { lower.contains(it.first) }?.let {
            return ReceiptSourceType.BANKING to it.second
        }

        // Generic retail thermal receipt cues
        if (lower.contains("total belanja") || lower.contains("harga jual") ||
            (lower.contains("tunai") && lower.contains("kembali")) ||
            lower.contains("kasir") || lower.contains("struk")
        ) {
            return ReceiptSourceType.OUTLET to "Toko Ritel"
        }

        if (lower.contains("transfer berhasil") || lower.contains("transaksi berhasil") ||
            lower.contains("rekening tujuan") || lower.contains("no. referensi")
        ) {
            return ReceiptSourceType.BANKING to "Transfer Bank"
        }

        return ReceiptSourceType.UNKNOWN to ""
    }

    private fun extractPrimaryAmount(lines: List<String>): Long {
        val priorityKeywords = listOf(
            "total belanja",
            "total bayar",
            "grand total",
            "total transaksi",
            "total pembayaran",
            "total tagihan",
            "jumlah transfer",
            "nominal transfer",
            "nominal",
            "total harga",
            "harga jual",
            "total",
            "jumlah",
            "bayar"
        )

        val ignoreKeywords = listOf("kembali", "kembalian", "diskon", "disc", "hemat", "saldo", "biaya admin", "admin", "poin", "qty", "item")

        val amountRegex = Regex("(?:rp\\.?|idr)?\\s*([0-9]{1,3}(?:[.,][0-9]{3})+(?:[.,][0-9]{2})?|[0-9]{4,9})", RegexOption.IGNORE_CASE)

        // Pass 1: Look on lines with priority keywords (and check next line for vertical layouts)
        for (keyword in priorityKeywords) {
            for (i in lines.indices) {
                val l = lines[i].lowercase(Locale.ROOT)
                if (l.contains(keyword) && ignoreKeywords.none { ign -> l.contains(ign) && !keyword.contains(ign) }) {
                    val foundHere = extractNumbers(lines[i], amountRegex)
                        .filter { it in 100L..999_999_999L }
                    if (foundHere.isNotEmpty()) return foundHere.last()

                    val nextLine = lines.getOrNull(i + 1)
                    if (nextLine != null) {
                        val foundNext = extractNumbers(nextLine, amountRegex)
                            .filter { it in 100L..999_999_999L }
                        if (foundNext.isNotEmpty()) return foundNext.first()
                    }
                }
            }
        }

        // Pass 2: Look for explicit "Rp" prefixed values
        val rpRegex = Regex("rp\\.?\\s*([0-9]{1,3}(?:[.,][0-9]{3})+(?:[.,][0-9]{2})?|[0-9]{3,9})", RegexOption.IGNORE_CASE)
        val rpCandidates = lines.flatMap { line ->
            val l = line.lowercase(Locale.ROOT)
            if (ignoreKeywords.any { l.contains(it) }) emptyList()
            else extractNumbers(line, rpRegex)
        }.filter { it in 100L..999_999_999L }
        if (rpCandidates.isNotEmpty()) return rpCandidates.maxOrNull() ?: 0L

        return 0L
    }

    private fun extractNumbers(text: String, regex: Regex): List<Long> {
        return regex.findAll(text).mapNotNull { match ->
            var token = match.groupValues[1]
            // Strip trailing decimals like ,00 or .00
            token = token.replace(Regex("[.,][0-9]{2}$"), "")
            val digitsOnly = token.replace(Regex("[^0-9]"), "")
            digitsOnly.toLongOrNull()
        }.toList()
    }

    private fun extractMerchantOrRecipient(
        lines: List<String>,
        sourceType: ReceiptSourceType,
        provider: String
    ): String {
        val labelKeys = listOf("penerima", "tujuan", "merchant", "nama merchant", "kepada", "ke ", "toko", "outlet", "pembayaran ke")
        for (i in lines.indices) {
            val l = lines[i].lowercase(Locale.ROOT)
            val matched = labelKeys.firstOrNull { l.startsWith(it) || l.contains("$it:") || l.contains("$it ") }
            if (matched != null) {
                val afterColon = lines[i].substringAfter(":", "").trim()
                if (afterColon.length in 3..40 && !afterColon.all { it.isDigit() }) return afterColon
                val next = lines.getOrNull(i + 1)?.trim().orEmpty()
                if (next.length in 3..40 && !next.lowercase(Locale.ROOT).contains("rp")) return next
            }
        }
        if (sourceType == ReceiptSourceType.OUTLET && lines.isNotEmpty()) {
            val candidate = lines.firstOrNull { line ->
                line.length in 4..34 && !line.lowercase(Locale.ROOT).contains("jl.") &&
                    !line.lowercase(Locale.ROOT).contains("telp") && line.any { it.isLetter() }
            }.orEmpty()
            if (candidate.isNotBlank() && !candidate.equals(provider, ignoreCase = true)) return candidate
        }
        return ""
    }

    private fun extractReference(lines: List<String>): String {
        val refRegex = Regex("(?:ref|no\\.?\\s*struk|no\\.?\\s*ref|id\\s*transaksi|rrn)[:\\s#]*([A-Za-z0-9\\-]{5,24})", RegexOption.IGNORE_CASE)
        lines.forEach { line ->
            val match = refRegex.find(line)
            if (match != null) return match.groupValues[1]
        }
        return ""
    }
}
