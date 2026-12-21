package com.example.features.finance

import android.content.Context
import android.net.Uri
import com.example.core.data.FinanceRecord
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStreamReader
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class CsvImportResult(
    val importedRecords: List<FinanceRecord>,
    val skippedRows: Int
)

object FinanceCsvHelper {
    private val exportDateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US)
    private val importDateFormats = listOf(
        SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US),
        SimpleDateFormat("yyyy-MM-dd", Locale.US),
        SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.US),
        SimpleDateFormat("dd/MM/yyyy", Locale.US),
        SimpleDateFormat("dd-MM-yyyy", Locale.US)
    )

    suspend fun exportToUri(
        context: Context,
        uri: Uri,
        records: List<FinanceRecord>
    ): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            val sb = StringBuilder()
            // UTF-8 BOM so Microsoft Excel in Indonesia opens characters cleanly
            sb.append('\uFEFF')
            sb.append("Tanggal,Keterangan,Tipe,Kategori,Nominal,Catatan\n")
            records.forEach { rec ->
                val date = exportDateFormat.format(Date(rec.dateMillis))
                val type = if (rec.isIncome) "Pemasukan" else "Pengeluaran"
                sb.append(escapeCsv(date)).append(',')
                    .append(escapeCsv(rec.title)).append(',')
                    .append(escapeCsv(type)).append(',')
                    .append(escapeCsv(rec.category)).append(',')
                    .append(rec.amount).append(',')
                    .append(escapeCsv(rec.note))
                    .append('\n')
            }
            context.contentResolver.openOutputStream(uri)?.use { out ->
                out.write(sb.toString().toByteArray(Charsets.UTF_8))
                out.flush()
            } ?: throw IllegalStateException("Tidak dapat membuka file tujuan untuk menyimpan CSV.")
            records.size
        }
    }

    suspend fun importFromUri(
        context: Context,
        uri: Uri
    ): Result<CsvImportResult> = withContext(Dispatchers.IO) {
        runCatching {
            val lines = mutableListOf<String>()
            context.contentResolver.openInputStream(uri)?.use { input ->
                BufferedReader(InputStreamReader(input, Charsets.UTF_8)).use { reader ->
                    reader.forEachLine { raw ->
                        val cleaned = raw.removePrefix("\uFEFF").trim()
                        if (cleaned.isNotEmpty()) lines.add(cleaned)
                    }
                }
            } ?: throw IllegalStateException("Tidak dapat membaca file CSV yang dipilih.")

            if (lines.isEmpty()) {
                throw IllegalStateException("File CSV kosong.")
            }

            val delimiter = if (lines.first().count { it == ';' } > lines.first().count { it == ',' }) ';' else ','
            val firstCols = parseCsvLine(lines.first(), delimiter).map { it.lowercase(Locale.US) }
            val hasHeader = firstCols.any {
                it.contains("nominal") || it.contains("amount") || it.contains("keterangan") || it.contains("tanggal") || it.contains("tipe")
            }
            val dataLines = if (hasHeader) lines.drop(1) else lines

            val records = mutableListOf<FinanceRecord>()
            var skipped = 0

            dataLines.forEach { line ->
                val cols = parseCsvLine(line, delimiter)
                if (cols.size < 4) {
                    skipped++
                    return@forEach
                }

                // Support standard format: Tanggal, Keterangan, Tipe, Kategori, Nominal, Catatan
                val dateStr = cols.getOrNull(0).orEmpty().trim()
                val title = cols.getOrNull(1).orEmpty().trim()
                val typeStr = cols.getOrNull(2).orEmpty().trim().lowercase(Locale.US)
                val category = cols.getOrNull(3).orEmpty().trim().ifBlank { "Lainnya" }
                val amountRaw = cols.getOrNull(4) ?: cols.getOrNull(3).orEmpty()
                val note = cols.getOrNull(5).orEmpty().trim()

                val amount = parseAmount(amountRaw)
                if (amount <= 0L) {
                    skipped++
                    return@forEach
                }

                val isIncome = typeStr.contains("masuk") ||
                    typeStr.contains("income") ||
                    typeStr.contains("kredit") ||
                    typeStr.contains("credit") ||
                    typeStr == "+"

                val millis = parseDateMillis(dateStr)

                records.add(
                    FinanceRecord(
                        title = title.ifBlank { category },
                        amount = amount,
                        isIncome = isIncome,
                        category = category,
                        note = note,
                        dateMillis = millis
                    )
                )
            }

            CsvImportResult(importedRecords = records, skippedRows = skipped)
        }
    }

    private fun escapeCsv(value: String): String {
        val needsQuote = value.contains(',') || value.contains('"') || value.contains('\n') || value.contains(';')
        if (!needsQuote) return value
        return "\"" + value.replace("\"", "\"\"") + "\""
    }

    private fun parseCsvLine(line: String, delimiter: Char): List<String> {
        val result = mutableListOf<String>()
        val current = StringBuilder()
        var inQuotes = false
        var i = 0
        while (i < line.length) {
            val ch = line[i]
            when {
                ch == '"' -> {
                    if (inQuotes && i + 1 < line.length && line[i + 1] == '"') {
                        current.append('"')
                        i++
                    } else {
                        inQuotes = !inQuotes
                    }
                }
                ch == delimiter && !inQuotes -> {
                    result.add(current.toString())
                    current.setLength(0)
                }
                else -> current.append(ch)
            }
            i++
        }
        result.add(current.toString())
        return result
    }

    private fun parseAmount(raw: String): Long {
        val cleaned = raw.trim()
            .replace("Rp", "", ignoreCase = true)
            .replace("IDR", "", ignoreCase = true)
            .replace(" ", "")
            .replace(".", "")
            .replace(",", ".")
        val asDouble = cleaned.toDoubleOrNull()
        return if (asDouble != null && asDouble > 0) asDouble.toLong()
        else raw.replace(Regex("[^0-9]"), "").toLongOrNull() ?: 0L
    }

    private fun parseDateMillis(raw: String): Long {
        if (raw.isBlank()) return System.currentTimeMillis()
        importDateFormats.forEach { fmt ->
            val parsed = runCatching { fmt.parse(raw) }.getOrNull()
            if (parsed != null) return parsed.time
        }
        return System.currentTimeMillis()
    }
}
