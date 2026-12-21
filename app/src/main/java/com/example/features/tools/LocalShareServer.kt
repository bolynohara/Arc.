package com.example.features.tools

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.provider.OpenableColumns
import androidx.core.content.FileProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.io.OutputStream
import java.net.Inet4Address
import java.net.NetworkInterface
import java.net.ServerSocket
import java.net.Socket
import java.net.URLDecoder
import java.net.URLEncoder
import java.util.Locale
import java.util.UUID
import java.util.concurrent.CopyOnWriteArrayList

data class SharedOutgoingFile(
    val id: String,
    val uri: Uri,
    val name: String,
    val sizeBytes: Long,
    val mimeType: String
)

data class ReceivedIncomingFile(
    val id: String,
    val file: File,
    val name: String,
    val sizeBytes: Long,
    val receivedAtMillis: Long = System.currentTimeMillis()
)

class LocalShareServer(private val context: Context) {

    private var serverSocket: ServerSocket? = null
    private var serverJob: Job? = null
    private val scope = CoroutineScope(Dispatchers.IO)

    private val outgoingList = CopyOnWriteArrayList<SharedOutgoingFile>()
    private val incomingList = CopyOnWriteArrayList<ReceivedIncomingFile>()

    private val _isRunning = MutableStateFlow(false)
    val isRunning: StateFlow<Boolean> = _isRunning.asStateFlow()

    private val _serverUrl = MutableStateFlow("")
    val serverUrl: StateFlow<String> = _serverUrl.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _outgoingFiles = MutableStateFlow<List<SharedOutgoingFile>>(emptyList())
    val outgoingFiles: StateFlow<List<SharedOutgoingFile>> = _outgoingFiles.asStateFlow()

    private val _incomingFiles = MutableStateFlow<List<ReceivedIncomingFile>>(emptyList())
    val incomingFiles: StateFlow<List<ReceivedIncomingFile>> = _incomingFiles.asStateFlow()

    private val _statusLog = MutableStateFlow("Siap berbagi file lintas perangkat (Android, iOS, macOS, Windows, Linux).")
    val statusLog: StateFlow<String> = _statusLog.asStateFlow()

    fun addOutgoingUris(uris: List<Uri>) {
        if (uris.isEmpty()) return
        val cr = context.contentResolver
        val added = uris.mapNotNull { uri ->
            val info = queryUriMeta(uri) ?: return@mapNotNull null
            if (outgoingList.any { it.uri == uri }) return@mapNotNull null
            SharedOutgoingFile(
                id = UUID.randomUUID().toString().take(8),
                uri = uri,
                name = info.first,
                sizeBytes = info.second,
                mimeType = cr.getType(uri) ?: "application/octet-stream"
            )
        }
        if (added.isNotEmpty()) {
            outgoingList.addAll(added)
            _outgoingFiles.value = outgoingList.toList()
            _statusLog.value = "${added.size} file ditambahkan untuk dibagikan."
        }
    }

    fun removeOutgoingFile(id: String) {
        outgoingList.removeAll { it.id == id }
        _outgoingFiles.value = outgoingList.toList()
    }

    fun removeIncomingFile(id: String) {
        val target = incomingList.firstOrNull { it.id == id } ?: return
        incomingList.remove(target)
        runCatching { target.file.delete() }
        _incomingFiles.value = incomingList.toList()
    }

    fun start() {
        if (_isRunning.value) return
        _errorMessage.value = null

        val ip = detectLocalIpv4()
        if (ip == null) {
            _errorMessage.value = "Tidak menemukan jaringan Wi-Fi atau Hotspot aktif. Hubungkan perangkat ke Wi-Fi yang sama terlebih dahulu."
            return
        }

        val socket = openAvailablePort()
        if (socket == null) {
            _errorMessage.value = "Gagal membuka port jaringan lokal (8765–8775)."
            return
        }

        serverSocket = socket
        val url = "http://$ip:${socket.localPort}"
        _serverUrl.value = url
        _isRunning.value = true
        _statusLog.value = "Server aktif di $url"

        serverJob = scope.launch {
            while (!socket.isClosed) {
                try {
                    val client = socket.accept()
                    launch { handleClient(client) }
                } catch (_: Exception) {
                    break
                }
            }
            _isRunning.value = false
        }
    }

    fun stop() {
        runCatching { serverSocket?.close() }
        serverSocket = null
        serverJob?.cancel()
        serverJob = null
        _isRunning.value = false
        _serverUrl.value = ""
        _statusLog.value = "Server dihentikan."
    }

    private fun openAvailablePort(): ServerSocket? {
        for (port in 8765..8775) {
            try {
                return ServerSocket(port)
            } catch (_: Exception) {
                // try next port
            }
        }
        return runCatching { ServerSocket(0) }.getOrNull()
    }

    private fun handleClient(socket: Socket) {
        socket.soTimeout = 30_000
        try {
            socket.use { s ->
                val input = BufferedInputStream(s.getInputStream())
                val output = BufferedOutputStream(s.getOutputStream())

                val requestLine = readAsciiLine(input) ?: return
                val parts = requestLine.split(" ")
                if (parts.size < 2) return
                val method = parts[0].uppercase(Locale.US)
                val fullPath = parts[1]

                val headers = mutableMapOf<String, String>()
                while (true) {
                    val line = readAsciiLine(input) ?: break
                    if (line.isEmpty()) break
                    val idx = line.indexOf(':')
                    if (idx > 0) {
                        headers[line.substring(0, idx).trim().lowercase(Locale.US)] =
                            line.substring(idx + 1).trim()
                    }
                }

                val pathOnly = fullPath.substringBefore('?')
                val query = fullPath.substringAfter('?', "")

                when {
                    method == "OPTIONS" -> sendSimple(output, 204, "No Content", "text/plain", "")
                    method == "GET" && (pathOnly == "/" || pathOnly == "/index.html") -> {
                        sendSimple(output, 200, "OK", "text/html; charset=utf-8", buildWebPortalHtml())
                    }
                    method == "GET" && pathOnly == "/api/files" -> {
                        val json = outgoingList.joinToString(prefix = "[", postfix = "]") { f ->
                            """{"id":"${escapeJson(f.id)}","name":"${escapeJson(f.name)}","size":${f.sizeBytes}}"""
                        }
                        sendSimple(output, 200, "OK", "application/json; charset=utf-8", json)
                    }
                    method == "GET" && pathOnly.startsWith("/files/") -> {
                        val id = pathOnly.removePrefix("/files/").trim()
                        val item = outgoingList.firstOrNull { it.id == id }
                        if (item == null) {
                            sendSimple(output, 404, "Not Found", "text/plain; charset=utf-8", "File tidak ditemukan.")
                        } else {
                            sendFileStream(output, item)
                        }
                    }
                    (method == "PUT" || method == "POST") && pathOnly == "/upload" -> {
                        handleUploadStream(input, output, headers, query)
                    }
                    else -> sendSimple(output, 404, "Not Found", "text/plain; charset=utf-8", "Endpoint tidak ditemukan.")
                }
            }
        } catch (_: Exception) {
            // client closed or timeout
        }
    }

    private fun sendFileStream(output: BufferedOutputStream, file: SharedOutgoingFile) {
        val encodedName = URLEncoder.encode(file.name, "UTF-8").replace("+", "%20")
        val header = buildString {
            append("HTTP/1.1 200 OK\r\n")
            append("Content-Type: ${file.mimeType}\r\n")
            if (file.sizeBytes >= 0) append("Content-Length: ${file.sizeBytes}\r\n")
            append("Content-Disposition: attachment; filename=\"${file.name.replace("\"", "_")}\"; filename*=UTF-8''$encodedName\r\n")
            append("Connection: close\r\n\r\n")
        }
        output.write(header.toByteArray(Charsets.UTF_8))
        val stream = context.contentResolver.openInputStream(file.uri) ?: return
        stream.use { ins ->
            val buf = ByteArray(16 * 1024)
            while (true) {
                val read = ins.read(buf)
                if (read <= 0) break
                output.write(buf, 0, read)
            }
        }
        output.flush()
        _statusLog.value = "Mengirim: ${file.name}"
    }

    private fun handleUploadStream(
        input: BufferedInputStream,
        output: BufferedOutputStream,
        headers: Map<String, String>,
        query: String
    ) {
        val contentLength = headers["content-length"]?.toLongOrNull() ?: -1L
        if (contentLength <= 0L) {
            sendSimple(output, 400, "Bad Request", "application/json", """{"ok":false,"error":"Ukuran file kosong"}""")
            return
        }
        val params = query.split("&").mapNotNull { kv ->
            val idx = kv.indexOf('=')
            if (idx <= 0) null
            else URLDecoder.decode(kv.substring(0, idx), "UTF-8") to URLDecoder.decode(kv.substring(idx + 1), "UTF-8")
        }.toMap()

        val rawName = params["name"].orEmpty().ifBlank { "file_${System.currentTimeMillis()}" }
        val safeName = rawName.replace(Regex("[\\\\/:*?\"<>|]"), "_").take(120)

        val dir = File(context.cacheDir, "localshare")
        if (!dir.exists()) dir.mkdirs()
        val targetFile = File(dir, "${System.currentTimeMillis()}_$safeName")

        var remaining = contentLength
        FileOutputStream(targetFile).use { fos ->
            val buf = ByteArray(16 * 1024)
            while (remaining > 0L) {
                val toRead = minOf(buf.size.toLong(), remaining).toInt()
                val read = input.read(buf, 0, toRead)
                if (read <= 0) break
                fos.write(buf, 0, read)
                remaining -= read
            }
        }

        val entry = ReceivedIncomingFile(
            id = UUID.randomUUID().toString().take(8),
            file = targetFile,
            name = safeName,
            sizeBytes = targetFile.length()
        )
        incomingList.add(0, entry)
        _incomingFiles.value = incomingList.toList()
        _statusLog.value = "Diterima: $safeName (${formatBytes(targetFile.length())})"

        sendSimple(output, 200, "OK", "application/json; charset=utf-8", """{"ok":true,"name":"${escapeJson(safeName)}"}""")
    }

    private fun sendSimple(
        output: OutputStream,
        code: Int,
        reason: String,
        contentType: String,
        body: String
    ) {
        val bytes = body.toByteArray(Charsets.UTF_8)
        val header = buildString {
            append("HTTP/1.1 $code $reason\r\n")
            append("Content-Type: $contentType\r\n")
            append("Content-Length: ${bytes.size}\r\n")
            append("Access-Control-Allow-Origin: *\r\n")
            append("Access-Control-Allow-Methods: GET, POST, PUT, OPTIONS\r\n")
            append("Access-Control-Allow-Headers: Content-Type\r\n")
            append("Connection: close\r\n\r\n")
        }
        output.write(header.toByteArray(Charsets.UTF_8))
        if (bytes.isNotEmpty()) output.write(bytes)
        output.flush()
    }

    private fun readAsciiLine(input: InputStream): String? {
        val sb = StringBuilder()
        while (true) {
            val ch = input.read()
            if (ch == -1) return if (sb.isEmpty()) null else sb.toString()
            if (ch == '\n'.code) break
            if (ch != '\r'.code) sb.append(ch.toChar())
            if (sb.length > 8192) break
        }
        return sb.toString()
    }

    private fun queryUriMeta(uri: Uri): Pair<String, Long>? {
        val cr = context.contentResolver
        return try {
            cr.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE), null, null, null)?.use { c ->
                if (c.moveToFirst()) {
                    val nameIdx = c.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    val sizeIdx = c.getColumnIndex(OpenableColumns.SIZE)
                    val name = if (nameIdx >= 0 && !c.isNull(nameIdx)) c.getString(nameIdx) else "file_${System.currentTimeMillis()}"
                    val size = if (sizeIdx >= 0 && !c.isNull(sizeIdx)) c.getLong(sizeIdx) else -1L
                    name to size
                } else null
            } ?: (uri.lastPathSegment?.substringAfterLast('/') ?: "file") to -1L
        } catch (_: Exception) {
            (uri.lastPathSegment?.substringAfterLast('/') ?: "file") to -1L
        }
    }

    private fun escapeJson(value: String): String =
        value.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "")

    private fun buildWebPortalHtml(): String = """
<!doctype html>
<html lang="id">
<head>
<meta charset="utf-8"/>
<meta name="viewport" content="width=device-width,initial-scale=1"/>
<title>Arc. Local Share</title>
<style>
  :root{color-scheme:light dark;--bg:#0f172a;--card:#1e293b;--line:#334155;--text:#f8fafc;--muted:#94a3b8;--accent:#0ea5e9;}
  @media(prefers-color-scheme:light){:root{--bg:#f1f5f9;--card:#ffffff;--line:#e2e8f0;--text:#0f172a;--muted:#64748b;--accent:#0a7e78;}}
  *{box-sizing:border-box}
  body{margin:0;padding:24px 16px;font-family:-apple-system,BlinkMacSystemFont,'Segoe UI',Roboto,sans-serif;background:var(--bg);color:var(--text);}
  .wrap{max-width:640px;margin:0 auto;}
  .brand{display:flex;align-items:center;justify-content:space-between;margin-bottom:18px;}
  h1{margin:0;font-size:26px;letter-spacing:-0.5px;}
  .pill{font-size:12px;padding:5px 10px;border-radius:999px;background:color-mix(in srgb,var(--accent) 18%,transparent);color:var(--accent);font-weight:600;}
  .card{background:var(--card);border:1px solid var(--line);border-radius:20px;padding:18px;margin-bottom:14px;}
  h2{margin:0 0 8px;font-size:16px;}
  p.sub{margin:0 0 12px;font-size:13px;color:var(--muted);}
  .drop{border:2px dashed var(--line);border-radius:16px;padding:22px;text-align:center;cursor:pointer;}
  .drop:hover{border-color:var(--accent);}
  .btn{display:inline-flex;align-items:center;justify-content:center;background:var(--accent);color:#fff;border:none;border-radius:12px;padding:10px 16px;font-weight:600;font-size:14px;cursor:pointer;text-decoration:none;}
  .file{display:flex;align-items:center;justify-content:space-between;gap:10px;padding:10px 12px;border:1px solid var(--line);border-radius:14px;margin-top:8px;}
  .fname{font-weight:600;font-size:14px;word-break:break-all;}
  .fsize{font-size:12px;color:var(--muted);}
  .bar{height:8px;background:var(--line);border-radius:99px;overflow:hidden;margin-top:10px;display:none;}
  .fill{height:100%;width:0%;background:var(--accent);transition:width .15s;}
  #msg{font-size:13px;margin-top:8px;color:var(--muted);}
</style>
</head>
<body>
<div class="wrap">
  <div class="brand">
    <h1>Arc. Share</h1>
    <span class="pill">LAN Cepat • Lintas OS</span>
  </div>

  <div class="card">
    <h2>Kirim File ke HP Android</h2>
    <p class="sub">Pilih atau seret file dari Laptop, Mac, iPhone, iPad, atau HP lain di Wi-Fi yang sama.</p>
    <div class="drop" onclick="document.getElementById('picker').click()">
      <input id="picker" type="file" multiple style="display:none"/>
      <button type="button" class="btn">Pilih File untuk Dikirim</button>
      <div class="bar" id="bar"><div class="fill" id="fill"></div></div>
      <div id="msg"></div>
    </div>
  </div>

  <div class="card">
    <h2>File Tersedia dari HP</h2>
    <p class="sub">Ketuk Unduh untuk menyimpan langsung ke perangkat ini.</p>
    <div id="list">Memuat daftar...</div>
  </div>
</div>
<script>
function fmt(b){if(b<0)return'-';if(b<1024)return b+' B';if(b<1048576)return(b/1024).toFixed(1)+' KB';return(b/1048576).toFixed(2)+' MB';}
async function load(){
  const r=await fetch('/api/files');const arr=await r.json();
  const el=document.getElementById('list');
  if(!arr.length){el.innerHTML='<p class="sub">Belum ada file yang dibagikan dari HP Android.</p>';return;}
  el.innerHTML=arr.map(f=>`<div class="file"><div><div class="fname">${'$'}{f.name}</div><div class="fsize">${'$'}{fmt(f.size)}</div></div><a class="btn" href="/files/${'$'}{f.id}" download>Unduh</a></div>`).join('');
}
document.getElementById('picker').addEventListener('change',async(e)=>{
  const files=Array.from(e.target.files||[]);
  if(!files.length)return;
  const bar=document.getElementById('bar'),fill=document.getElementById('fill'),msg=document.getElementById('msg');
  bar.style.display='block';
  for(let i=0;i<files.length;i++){
    const f=files[i];
    msg.textContent='Mengirim '+f.name+' ('+(i+1)+'/'+files.length+')...';
    fill.style.width='15%';
    await fetch('/upload?name='+encodeURIComponent(f.name),{method:'PUT',body:f});
    fill.style.width=Math.round(((i+1)/files.length)*100)+'%';
  }
  msg.textContent='Selesai! '+files.length+' file berhasil diterima di HP Android.';
  e.target.value='';
});
load();setInterval(load,4000);
</script>
</body>
</html>
""".trimIndent()

    companion object {
        fun detectLocalIpv4(): String? {
            return runCatching {
                val candidates = mutableListOf<Pair<Int, String>>()
                val interfaces = NetworkInterface.getNetworkInterfaces() ?: return null
                while (interfaces.hasMoreElements()) {
                    val nif = interfaces.nextElement()
                    if (!nif.isUp || nif.isLoopback) continue
                    val name = nif.name.lowercase(Locale.US)
                    val priority = when {
                        name.startsWith("wlan") -> 1
                        name.startsWith("ap") || name.startsWith("swlan") -> 2
                        name.startsWith("en") || name.startsWith("eth") -> 3
                        else -> 5
                    }
                    val addrs = nif.inetAddresses
                    while (addrs.hasMoreElements()) {
                        val addr = addrs.nextElement()
                        if (!addr.isLoopbackAddress && addr is Inet4Address && addr.isSiteLocalAddress) {
                            candidates.add(priority to addr.hostAddress.orEmpty())
                        }
                    }
                }
                candidates.minByOrNull { it.first }?.second?.takeIf { it.isNotBlank() }
            }.getOrNull()
        }

        fun formatBytes(bytes: Long): String {
            if (bytes < 0) return "-"
            return when {
                bytes < 1024 -> "$bytes B"
                bytes < 1024 * 1024 -> String.format(Locale.US, "%.1f KB", bytes / 1024.0)
                bytes < 1024 * 1024 * 1024 -> String.format(Locale.US, "%.2f MB", bytes / (1024.0 * 1024.0))
                else -> String.format(Locale.US, "%.2f GB", bytes / (1024.0 * 1024.0 * 1024.0))
            }
        }

        suspend fun saveReceivedToDownloads(context: Context, item: ReceivedIncomingFile): Result<String> =
            withContext(Dispatchers.IO) {
                runCatching {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        val values = ContentValues().apply {
                            put(MediaStore.Downloads.DISPLAY_NAME, item.name)
                            put(MediaStore.Downloads.RELATIVE_PATH, "${Environment.DIRECTORY_DOWNLOADS}/ArcShare")
                            put(MediaStore.Downloads.IS_PENDING, 1)
                        }
                        val resolver = context.contentResolver
                        val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                            ?: throw IllegalStateException("Gagal membuat file di folder Downloads.")
                        resolver.openOutputStream(uri)?.use { out ->
                            item.file.inputStream().use { ins -> ins.copyTo(out) }
                        } ?: throw IllegalStateException("Gagal menulis file.")
                        values.clear()
                        values.put(MediaStore.Downloads.IS_PENDING, 0)
                        resolver.update(uri, values, null, null)
                        "Tersimpan di Downloads/ArcShare/${item.name}"
                    } else {
                        val dir = File(context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS), "ArcShare")
                        if (!dir.exists()) dir.mkdirs()
                        val dst = File(dir, item.name)
                        item.file.copyTo(dst, overwrite = true)
                        "Tersimpan: ${dst.name}"
                    }
                }
            }

        suspend fun shareReceivedFile(context: Context, item: ReceivedIncomingFile): Result<Unit> =
            withContext(Dispatchers.IO) {
                runCatching {
                    val uri = FileProvider.getUriForFile(
                        context,
                        "${context.packageName}.fileprovider",
                        item.file
                    )
                    withContext(Dispatchers.Main) {
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "*/*"
                            putExtra(Intent.EXTRA_STREAM, uri)
                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        }
                        context.startActivity(Intent.createChooser(intent, "Bagikan ${item.name}"))
                    }
                }
            }
    }
}
