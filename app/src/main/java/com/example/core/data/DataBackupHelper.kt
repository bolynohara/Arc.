package com.example.core.data

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.OutputStreamWriter
import java.nio.charset.StandardCharsets
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/**
 * Local backup exporter for Notes, Tasks, and Finance records using Storage Access Framework URIs.
 * Writes UTF-8 JSON (pretty-printed) or UTF-8 BOM CSV compatible with Excel / Google Sheets.
 */
object DataBackupHelper {

    private fun isoFormat(): SimpleDateFormat =
        SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }

    private fun displayDateFormat(): SimpleDateFormat =
        SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())

    suspend fun exportAllToJson(
        context: Context,
        uri: Uri,
        notes: List<NoteItem>,
        tasks: List<TaskItem>,
        finances: List<FinanceRecord>
    ): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            val iso = isoFormat()
            val root = JSONObject().apply {
                put("app", "Arc.")
                put("schemaVersion", 1)
                put("exportedAtIso", iso.format(Date()))
                put(
                    "counts",
                    JSONObject().apply {
                        put("notes", notes.size)
                        put("tasks", tasks.size)
                        put("finances", finances.size)
                        put("total", notes.size + tasks.size + finances.size)
                    }
                )
                put(
                    "notes",
                    JSONArray().apply {
                        notes.forEach { n ->
                            put(
                                JSONObject().apply {
                                    put("id", n.id)
                                    put("title", n.title)
                                    put("content", n.content)
                                    put("colorTag", n.colorTag)
                                    put("isPinned", n.isPinned)
                                    put("updatedAt", n.updatedAt)
                                    put("updatedAtIso", iso.format(Date(n.updatedAt)))
                                }
                            )
                        }
                    }
                )
                put(
                    "tasks",
                    JSONArray().apply {
                        tasks.forEach { t ->
                            put(
                                JSONObject().apply {
                                    put("id", t.id)
                                    put("title", t.title)
                                    put("priority", t.priority)
                                    put("dueDateLabel", t.dueDateLabel)
                                    put("reminderEnabled", t.reminderEnabled)
                                    put("isCompleted", t.isCompleted)
                                    put("createdAt", t.createdAt)
                                    put("createdAtIso", iso.format(Date(t.createdAt)))
                                }
                            )
                        }
                    }
                )
                put(
                    "finances",
                    JSONArray().apply {
                        finances.forEach { f ->
                            put(
                                JSONObject().apply {
                                    put("id", f.id)
                                    put("title", f.title)
                                    put("amount", f.amount)
                                    put("isIncome", f.isIncome)
                                    put("type", if (f.isIncome) "Pemasukan" else "Pengeluaran")
                                    put("category", f.category)
                                    put("note", f.note)
                                    put("dateMillis", f.dateMillis)
                                    put("dateIso", iso.format(Date(f.dateMillis)))
                                }
                            )
                        }
                    }
                )
            }

            val stream = context.contentResolver.openOutputStream(uri)
                ?: throw IllegalStateException("Tidak dapat membuka lokasi file untuk menyimpan backup JSON.")
            stream.use { out ->
                OutputStreamWriter(out, StandardCharsets.UTF_8).use { writer ->
                    writer.write(root.toString(2))
                    writer.flush()
                }
            }
            notes.size + tasks.size + finances.size
        }
    }

    suspend fun exportAllToCsv(
        context: Context,
        uri: Uri,
        notes: List<NoteItem>,
        tasks: List<TaskItem>,
        finances: List<FinanceRecord>
    ): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            val dateFmt = displayDateFormat()
            val sb = StringBuilder()
            // UTF-8 BOM so spreadsheet apps open Indonesian characters properly
            sb.append('\uFEFF')
            sb.appendLine(
                "Tipe,ID,Judul,Detail_Catatan,Nominal,Arus_Keuangan,Kategori_Prioritas,Status,Pengingat,Pinned_ColorTag,Tanggal"
            )

            notes.forEach { n ->
                sb.appendLine(
                    listOf(
                        "Catatan",
                        n.id.toString(),
                        escapeCsv(n.title),
                        escapeCsv(n.content),
                        "",
                        "",
                        "",
                        "",
                        "",
                        escapeCsv("pinned=${n.isPinned};tag=${n.colorTag}"),
                        escapeCsv(dateFmt.format(Date(n.updatedAt)))
                    ).joinToString(",")
                )
            }

            tasks.forEach { t ->
                sb.appendLine(
                    listOf(
                        "Tugas",
                        t.id.toString(),
                        escapeCsv(t.title),
                        escapeCsv(t.dueDateLabel),
                        "",
                        "",
                        escapeCsv(t.priority),
                        if (t.isCompleted) "Selesai" else "Belum",
                        if (t.reminderEnabled) "Aktif" else "Nonaktif",
                        "",
                        escapeCsv(dateFmt.format(Date(t.createdAt)))
                    ).joinToString(",")
                )
            }

            finances.forEach { f ->
                sb.appendLine(
                    listOf(
                        "Keuangan",
                        f.id.toString(),
                        escapeCsv(f.title),
                        escapeCsv(f.note),
                        f.amount.toString(),
                        if (f.isIncome) "Pemasukan" else "Pengeluaran",
                        escapeCsv(f.category),
                        "",
                        "",
                        "",
                        escapeCsv(dateFmt.format(Date(f.dateMillis)))
                    ).joinToString(",")
                )
            }

            val stream = context.contentResolver.openOutputStream(uri)
                ?: throw IllegalStateException("Tidak dapat membuka lokasi file untuk menyimpan backup CSV.")
            stream.use { out ->
                OutputStreamWriter(out, StandardCharsets.UTF_8).use { writer ->
                    writer.write(sb.toString())
                    writer.flush()
                }
            }
            notes.size + tasks.size + finances.size
        }
    }

    private fun escapeCsv(value: String): String {
        val neutralized = if (value.isNotEmpty() && value[0] in charArrayOf('=', '+', '-', '@')) {
            "'$value"
        } else {
            value
        }
        val needsQuotes = neutralized.contains(',') ||
            neutralized.contains('"') ||
            neutralized.contains('\n') ||
            neutralized.contains('\r')
        return if (needsQuotes) {
            "\"${neutralized.replace("\"", "\"\"")}\""
        } else {
            neutralized
        }
    }
}
