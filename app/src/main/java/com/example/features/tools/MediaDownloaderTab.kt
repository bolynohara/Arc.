package com.example.features.tools

import android.content.ClipboardManager
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Audiotrack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.HighQuality
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.example.ui.theme.ExpenseRose
import com.example.ui.theme.IncomeEmerald
import com.example.ui.theme.LiquidGlassBadge
import com.example.ui.theme.LiquidGlassCard
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.regex.Pattern

private enum class MediaPlatform(val label: String, val accent: Color) {
    TIKTOK("TikTok", Color(0xFFE11D48)),
    INSTAGRAM("Instagram", Color(0xFFC026D3))
}

private data class ResolvedMedia(
    val platform: MediaPlatform,
    val title: String,
    val author: String,
    val durationSec: Int = 0,
    val hdVideoUrl: String? = null,
    val videoUrl: String? = null,
    val audioUrl: String? = null,
    val imageUrls: List<String> = emptyList(),
    val isWatermarkFree: Boolean = true
)

private data class SavedMediaFile(
    val displayName: String,
    val uri: Uri,
    val mimeType: String,
    val locationLabel: String
)

private object MediaDownloadEngine {

    private const val UA_MOBILE =
        "Mozilla/5.0 (Linux; Android 13; Pixel 7) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/128.0.0.0 Mobile Safari/537.36"
    private const val UA_DESKTOP =
        "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/128.0.0.0 Safari/537.36"
    private const val UA_BOT =
        "TelegramBot (like TwitterBot)"

    fun extractFirstUrl(raw: String): String? {
        val matcher = Pattern.compile("https?://[^\\s]+", Pattern.CASE_INSENSITIVE).matcher(raw)
        return if (matcher.find()) matcher.group()?.trimEnd('.', ',', ')', ']') else null
    }

    fun detectPlatform(url: String): MediaPlatform? {
        val lower = url.lowercase(Locale.US)
        return when {
            lower.contains("tiktok.com") -> MediaPlatform.TIKTOK
            lower.contains("instagram.com") || lower.contains("instagr.am") -> MediaPlatform.INSTAGRAM
            else -> null
        }
    }

    suspend fun resolve(rawInput: String): Result<ResolvedMedia> = withContext(Dispatchers.IO) {
        val url = extractFirstUrl(rawInput.trim())
            ?: return@withContext Result.failure(IllegalArgumentException("Tempel tautan TikTok atau Instagram yang valid (diawali https://)."))
        val platform = detectPlatform(url)
            ?: return@withContext Result.failure(IllegalArgumentException("Saat ini hanya mendukung tautan dari TikTok dan Instagram."))

        when (platform) {
            MediaPlatform.TIKTOK -> resolveTikTok(url)
            MediaPlatform.INSTAGRAM -> resolveInstagram(url)
        }
    }

    private fun resolveTikTok(rawUrl: String): Result<ResolvedMedia> = runCatching {
        val encoded = URLEncoder.encode(rawUrl, "UTF-8")
        val apiUrl = "https://www.tikwm.com/api/?url=$encoded&hd=1"
        val body = httpGetText(apiUrl, timeoutReadMs = 20_000)
        val json = JSONObject(body)
        val code = json.optInt("code", -1)
        if (code != 0 || !json.has("data") || json.isNull("data")) {
            val msg = json.optString("msg").ifBlank { "Gagal mengambil media TikTok. Pastikan video bersifat publik." }
            throw IllegalStateException(msg)
        }
        val data = json.getJSONObject("data")
        val title = data.optString("title").ifBlank { "Video TikTok" }.trim()
        val authorObj = data.optJSONObject("author")
        val author = when {
            authorObj != null && authorObj.optString("unique_id").isNotBlank() -> "@${authorObj.optString("unique_id")}"
            authorObj != null && authorObj.optString("nickname").isNotBlank() -> authorObj.optString("nickname")
            else -> "TikTok Creator"
        }
        val duration = data.optInt("duration", 0)
        val hdPlay = normalizeTikWmUrl(data.optString("hdplay"))
        val play = normalizeTikWmUrl(data.optString("play"))
        val music = normalizeTikWmUrl(data.optString("music"))
        val images = buildList {
            val arr = data.optJSONArray("images")
            if (arr != null) {
                for (i in 0 until arr.length()) {
                    normalizeTikWmUrl(arr.optString(i))?.let { add(it) }
                }
            }
        }
        if (hdPlay == null && play == null && images.isEmpty() && music == null) {
            throw IllegalStateException("Media tidak ditemukan di tautan TikTok tersebut.")
        }
        ResolvedMedia(
            platform = MediaPlatform.TIKTOK,
            title = title,
            author = author,
            durationSec = duration,
            hdVideoUrl = hdPlay,
            videoUrl = play,
            audioUrl = music,
            imageUrls = images,
            isWatermarkFree = true
        )
    }

    private fun normalizeTikWmUrl(url: String?): String? {
        val clean = url?.trim().orEmpty()
        if (clean.isEmpty() || clean == "null") return null
        return if (clean.startsWith("http://") || clean.startsWith("https://")) clean
        else "https://www.tikwm.com$clean"
    }

    private fun resolveInstagram(rawUrl: String): Result<ResolvedMedia> = runCatching {
        if (rawUrl.contains("/stories/", ignoreCase = true)) {
            throw IllegalArgumentException(
                "Instagram Story membutuhkan login sehingga belum bisa diunduh langsung. Gunakan tautan Reels atau Post publik."
            )
        }
        val expandedUrl = if (rawUrl.contains("/share/") || rawUrl.contains("instagr.am")) {
            followRedirects(rawUrl)
        } else rawUrl
        val isReel = expandedUrl.contains("/reel", ignoreCase = true)
        val shortcode = extractInstagramShortcode(expandedUrl)
            ?: throw IllegalArgumentException("Tautan Instagram tidak dikenali. Gunakan tautan Reel, Video, atau Post publik.")

        // Strategy 1: OpenGraph / embed proxy mirrors (fast & reliable for public Reels/Posts/Carousels)
        val proxyCandidates = listOf(
            "https://www.ddinstagram.com/${if (isReel) "reel" else "p"}/$shortcode/",
            "https://www.vxinstagram.com/${if (isReel) "reel" else "p"}/$shortcode/",
            "https://www.kkinstagram.com/${if (isReel) "reel" else "p"}/$shortcode/"
        )
        for (proxyUrl in proxyCandidates) {
            val proxyHtml = runCatching {
                httpGetText(
                    urlStr = proxyUrl,
                    userAgent = UA_BOT,
                    timeoutConnectMs = 8_000,
                    timeoutReadMs = 12_000,
                    extraHeaders = mapOf(
                        "Accept" to "text/html,application/xhtml+xml",
                        "Accept-Language" to "en-US,en;q=0.9"
                    )
                )
            }.getOrNull()
            if (!proxyHtml.isNullOrBlank()) {
                val parsed = parseInstagramOpenGraph(proxyHtml, fallbackBase = proxyUrl)
                if (parsed != null) return@runCatching parsed
            }
        }

        // Strategy 2: Instagram GraphQL anonymous query (POST api/graphql with active doc_ids)
        val docIds = listOf("8845758582119845", "7950326061742207")
        for (docId in docIds) {
            val gqlBody = runCatching {
                fetchInstagramGraphQlPost(shortcode, docId)
            }.getOrNull()
            if (!gqlBody.isNullOrBlank()) {
                val parsed = parseInstagramGraphQl(gqlBody)
                if (parsed != null) return@runCatching parsed
            }
        }

        // Strategy 3: Instagram legacy GET GraphQL query_hash fallback
        val legacyGql = runCatching {
            val vars = URLEncoder.encode("{\"shortcode\":\"$shortcode\"}", "UTF-8")
            httpGetText(
                urlStr = "https://www.instagram.com/graphql/query/?query_hash=b3055c01b4b222b8a47dc12b090e4e64&variables=$vars",
                userAgent = UA_DESKTOP,
                extraHeaders = mapOf(
                    "X-IG-App-ID" to "936619743392459",
                    "X-Requested-With" to "XMLHttpRequest",
                    "Referer" to "https://www.instagram.com/p/$shortcode/"
                )
            )
        }.getOrNull()
        if (!legacyGql.isNullOrBlank()) {
            val parsed = parseInstagramGraphQl(legacyGql)
            if (parsed != null) return@runCatching parsed
        }

        // Strategy 4: Public Instagram embed pages (/embed/ & /embed/captioned/)
        val embedUrls = listOf(
            "https://www.instagram.com/reel/$shortcode/embed/",
            "https://www.instagram.com/p/$shortcode/embed/captioned/",
            "https://www.instagram.com/p/$shortcode/embed/"
        )
        for (embedUrl in embedUrls) {
            val embedHtml = runCatching {
                httpGetText(
                    urlStr = embedUrl,
                    userAgent = UA_DESKTOP,
                    extraHeaders = mapOf(
                        "Accept" to "text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8",
                        "Accept-Language" to "id-ID,id;q=0.9,en-US;q=0.8,en;q=0.7",
                        "Referer" to "https://www.instagram.com/",
                        "Sec-Fetch-Dest" to "iframe",
                        "Sec-Fetch-Mode" to "navigate"
                    )
                )
            }.getOrNull()
            if (!embedHtml.isNullOrBlank()) {
                val fromEmbed = parseInstagramEmbed(embedHtml)
                if (fromEmbed != null) return@runCatching fromEmbed
            }
        }

        // Strategy 5: Direct permalink SSR OpenGraph fallback
        val pageUrls = listOf(
            "https://www.instagram.com/${if (isReel) "reel" else "p"}/$shortcode/",
            "https://www.instagram.com/p/$shortcode/"
        )
        for (pageUrl in pageUrls) {
            val pageHtml = runCatching {
                httpGetText(
                    urlStr = pageUrl,
                    userAgent = UA_DESKTOP,
                    extraHeaders = mapOf(
                        "Accept" to "text/html,application/xhtml+xml",
                        "Accept-Language" to "en-US,en;q=0.9"
                    )
                )
            }.getOrNull()
            if (!pageHtml.isNullOrBlank()) {
                val fromOg = parseInstagramOpenGraph(pageHtml, fallbackBase = pageUrl)
                    ?: parseInstagramEmbed(pageHtml)
                if (fromOg != null) return@runCatching fromOg
            }
        }

        throw IllegalStateException(
            "Tidak dapat mengambil media dari Instagram saat ini. Pastikan postingan/Reels bersifat publik (bukan akun privat atau Story) dan coba ulang beberapa saat lagi."
        )
    }

    private fun fetchInstagramGraphQlPost(shortcode: String, docId: String): String {
        val variables = "{\"shortcode\":\"$shortcode\",\"fetch_tagged_user_count\":null,\"hoisted_comment_id\":null,\"hoisted_reply_id\":null}"
        val payload = "av=0&__d=www&__user=0&__a=1&__req=3&dpr=1&fb_api_caller_class=RelayModern" +
            "&fb_api_req_friendly_name=PolarisPostActionLoadPostQueryQuery" +
            "&variables=${URLEncoder.encode(variables, "UTF-8")}" +
            "&doc_id=$docId"
        val conn = (URL("https://www.instagram.com/api/graphql").openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            doOutput = true
            instanceFollowRedirects = true
            connectTimeout = 9_000
            readTimeout = 14_000
            setRequestProperty("User-Agent", UA_DESKTOP)
            setRequestProperty("Content-Type", "application/x-www-form-urlencoded")
            setRequestProperty("Accept", "*/*")
            setRequestProperty("Accept-Language", "en-US,en;q=0.9")
            setRequestProperty("Origin", "https://www.instagram.com")
            setRequestProperty("Referer", "https://www.instagram.com/p/$shortcode/")
            setRequestProperty("X-IG-App-ID", "936619743392459")
            setRequestProperty("X-ASBD-ID", "129477")
            setRequestProperty("X-Requested-With", "XMLHttpRequest")
            setRequestProperty("X-FB-Friendly-Name", "PolarisPostActionLoadPostQueryQuery")
        }
        return try {
            conn.outputStream.use { it.write(payload.toByteArray(Charsets.UTF_8)) }
            val stream = if (conn.responseCode in 200..299) conn.inputStream else conn.errorStream
                ?: throw IllegalStateException("HTTP ${conn.responseCode}")
            stream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        } finally {
            conn.disconnect()
        }
    }

    private fun parseInstagramGraphQl(body: String): ResolvedMedia? {
        return runCatching {
            val root = JSONObject(body)
            val data = root.optJSONObject("data") ?: return null
            val media = data.optJSONObject("xdt_shortcode_media")
                ?: data.optJSONObject("shortcode_media")
                ?: return null

            val videoUrl = media.optString("video_url").takeIf { it.startsWith("http") }
            val displayUrl = media.optString("display_url").takeIf { it.startsWith("http") }
            val imageList = linkedSetOf<String>()

            val sidecar = media.optJSONObject("edge_sidecar_to_children")?.optJSONArray("edges")
            if (sidecar != null) {
                for (i in 0 until sidecar.length()) {
                    val node = sidecar.optJSONObject(i)?.optJSONObject("node") ?: continue
                    val nodeVideo = node.optString("video_url").takeIf { it.startsWith("http") }
                    val nodeImg = node.optString("display_url").takeIf { it.startsWith("http") }
                    if (nodeVideo != null && videoUrl == null && i == 0) {
                        return ResolvedMedia(
                            platform = MediaPlatform.INSTAGRAM,
                            title = extractCaptionFromGraphQl(media, "Reels / Video Instagram"),
                            author = extractOwnerFromGraphQl(media),
                            videoUrl = nodeVideo,
                            isWatermarkFree = true
                        )
                    }
                    if (nodeImg != null) imageList.add(nodeImg)
                }
            }
            if (videoUrl == null && imageList.isEmpty() && displayUrl != null) {
                imageList.add(displayUrl)
            }
            if (videoUrl == null && imageList.isEmpty()) return null

            ResolvedMedia(
                platform = MediaPlatform.INSTAGRAM,
                title = extractCaptionFromGraphQl(
                    media,
                    if (videoUrl != null) "Reels / Video Instagram" else "Foto Instagram"
                ),
                author = extractOwnerFromGraphQl(media),
                durationSec = media.optDouble("video_duration", 0.0).toInt().coerceAtLeast(0),
                videoUrl = videoUrl,
                imageUrls = if (videoUrl == null) imageList.toList() else emptyList(),
                isWatermarkFree = true
            )
        }.getOrNull()
    }

    private fun extractOwnerFromGraphQl(media: JSONObject): String {
        val username = media.optJSONObject("owner")?.optString("username").orEmpty()
        return if (username.isNotBlank()) "@$username" else "Instagram"
    }

    private fun extractCaptionFromGraphQl(media: JSONObject, fallback: String): String {
        val edges = media.optJSONObject("edge_media_to_caption")?.optJSONArray("edges")
        val text = edges?.optJSONObject(0)?.optJSONObject("node")?.optString("text").orEmpty().trim()
        return text.ifBlank { fallback }.take(140)
    }

    private fun parseInstagramOpenGraph(html: String, fallbackBase: String): ResolvedMedia? {
        val rawVideo = extractMeta(html, "og:video:secure_url")
            ?: extractMeta(html, "og:video")
            ?: extractMeta(html, "twitter:player:stream")
        val rawImage = extractMeta(html, "og:image")
            ?: extractMeta(html, "twitter:image")
        val rawTitle = extractMeta(html, "og:description")
            ?: extractMeta(html, "og:title")
            ?: extractMeta(html, "twitter:title")
            ?: "Post Instagram"
        val authorRaw = extractMeta(html, "twitter:title") ?: ""
        val author = matchFirstGroup(authorRaw, "@([A-Za-z0-9._]+)")?.let { "@$it" } ?: "Instagram"

        val videoUrl = rawVideo?.let { resolveAbsoluteMediaUrl(unescapeUrl(it), fallbackBase) }
        val imageUrl = rawImage?.let { resolveAbsoluteMediaUrl(unescapeUrl(it), fallbackBase) }

        if (videoUrl.isNullOrBlank() && imageUrl.isNullOrBlank()) return null
        // Skip generic login/placeholder logos from blocked responses
        if (videoUrl.isNullOrBlank() && imageUrl != null &&
            (imageUrl.contains("static.cdninstagram.com") || imageUrl.contains("rsrc.php"))
        ) {
            return null
        }

        // Resolve proxy redirect URLs (e.g., ddinstagram /videos/...) to direct CDN URL when possible
        val finalVideo = videoUrl?.let { v ->
            if (v.contains("ddinstagram.com") || v.contains("vxinstagram.com") || v.contains("kkinstagram.com")) {
                followRedirects(v, userAgent = UA_BOT)
            } else v
        }
        val finalImage = imageUrl?.let { img ->
            if (img.contains("ddinstagram.com") || img.contains("vxinstagram.com") || img.contains("kkinstagram.com")) {
                followRedirects(img, userAgent = UA_BOT)
            } else img
        }

        return ResolvedMedia(
            platform = MediaPlatform.INSTAGRAM,
            title = unescapeHtml(rawTitle).trim().ifBlank {
                if (!finalVideo.isNullOrBlank()) "Reels / Video Instagram" else "Foto Instagram"
            }.take(140),
            author = author,
            videoUrl = finalVideo,
            imageUrls = if (finalVideo.isNullOrBlank() && !finalImage.isNullOrBlank()) listOf(finalImage) else emptyList(),
            isWatermarkFree = true
        )
    }

    private fun resolveAbsoluteMediaUrl(raw: String, base: String): String? {
        val clean = raw.trim()
        if (clean.isEmpty()) return null
        return if (clean.startsWith("http://") || clean.startsWith("https://")) clean
        else runCatching { URL(URL(base), clean).toString() }.getOrNull()
    }

    private fun extractInstagramShortcode(url: String): String? {
        val pattern = Pattern.compile("instagram\\.com/(?:[^/]+/)?(?:p|reel|reels|tv)/([A-Za-z0-9_-]+)", Pattern.CASE_INSENSITIVE)
        val matcher = pattern.matcher(url)
        return if (matcher.find()) matcher.group(1) else null
    }

    private fun parseInstagramEmbed(html: String): ResolvedMedia? {
        val unescaped = html
            .replace("\\\\/", "/")
            .replace("\\/", "/")
            .replace("\\u0026", "&")
            .replace("\\u0025", "%")
            .replace("\\u003d", "=")
            .replace("\\u003D", "=")
            .replace("\\u002f", "/")
            .replace("\\u002F", "/")
            .replace("\\\"", "\"")

        val videoUrl = matchFirstGroup(unescaped, "\"video_url\"\\s*:\\s*\"(https://[^\"]+)\"")
            ?: matchFirstGroup(unescaped, "\"playback_url\"\\s*:\\s*\"(https://[^\"]+)\"")
            ?: matchFirstGroup(unescaped, "\"video_versions\"\\s*:\\s*\\[\\s*\\{[^}]*\"url\"\\s*:\\s*\"(https://[^\"]+)\"")
            ?: matchFirstGroup(html, "<video[^>]+src=\"(https://[^\"]+)\"")
            ?: matchFirstGroup(html, "data-video-url=\"(https://[^\"]+)\"")

        val imageUrls = linkedSetOf<String>()
        matchFirstGroup(unescaped, "\"display_url\"\\s*:\\s*\"(https://[^\"]+)\"")
            ?.let { unescapeUrl(it) }
            ?.takeIf { !it.contains("static.cdninstagram.com") && !it.contains("rsrc.php") }
            ?.let { imageUrls.add(it) }
        if (imageUrls.isEmpty()) {
            matchFirstGroup(html, "class=\"EmbeddedMediaImage\"[^>]+src=\"(https://[^\"]+)\"")
                ?.let { imageUrls.add(unescapeUrl(it)) }
        }
        val username = matchFirstGroup(unescaped, "\"username\"\\s*:\\s*\"([A-Za-z0-9._]+)\"")
        val caption = matchFirstGroup(unescaped, "\"text\"\\s*:\\s*\"([^\"\\\\]{3,160})")
            ?.let { unescapeHtml(it) }

        if (videoUrl == null && imageUrls.isEmpty()) return null
        return ResolvedMedia(
            platform = MediaPlatform.INSTAGRAM,
            title = caption?.ifBlank { null } ?: if (videoUrl != null) "Reels / Video Instagram" else "Foto Instagram",
            author = if (!username.isNullOrBlank()) "@$username" else "Instagram",
            videoUrl = videoUrl?.let { unescapeUrl(it) },
            imageUrls = if (videoUrl == null) imageUrls.toList() else emptyList(),
            isWatermarkFree = true
        )
    }

    private fun extractMeta(html: String, property: String): String? {
        val p1 = Pattern.compile(
            "<meta[^>]+(?:property|name)=[\"']${Pattern.quote(property)}[\"'][^>]+content=[\"']([^\"']+)[\"']",
            Pattern.CASE_INSENSITIVE
        )
        val m1 = p1.matcher(html)
        if (m1.find()) return m1.group(1)

        val p2 = Pattern.compile(
            "<meta[^>]+content=[\"']([^\"']+)[\"'][^>]+(?:property|name)=[\"']${Pattern.quote(property)}[\"']",
            Pattern.CASE_INSENSITIVE
        )
        val m2 = p2.matcher(html)
        return if (m2.find()) m2.group(1) else null
    }

    private fun matchFirstGroup(text: String, regex: String): String? {
        val m = Pattern.compile(regex, Pattern.CASE_INSENSITIVE).matcher(text)
        return if (m.find()) m.group(1) else null
    }

    private fun unescapeHtml(s: String): String {
        return s.replace("&amp;", "&")
            .replace("&#38;", "&")
            .replace("&#x26;", "&")
            .replace("&#x2F;", "/")
            .replace("&#47;", "/")
            .replace("&#x3D;", "=")
            .replace("&quot;", "\"")
            .replace("&#39;", "'")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
    }

    private fun unescapeUrl(s: String): String {
        return unescapeHtml(s)
            .replace("\\\\/", "/")
            .replace("\\/", "/")
            .replace("\\u0026", "&")
            .replace("\\u0025", "%")
            .replace("\\u003d", "=")
            .replace("\\u003D", "=")
            .replace("\\u002f", "/")
            .replace("\\u002F", "/")
    }

    private fun followRedirects(urlStr: String, userAgent: String = UA_MOBILE): String {
        var current = urlStr
        repeat(5) {
            val conn = (URL(current).openConnection() as HttpURLConnection).apply {
                instanceFollowRedirects = false
                requestMethod = "GET"
                connectTimeout = 8_000
                readTimeout = 8_000
                setRequestProperty("User-Agent", userAgent)
                setRequestProperty("Accept", "*/*")
            }
            try {
                val code = conn.responseCode
                val loc = conn.getHeaderField("Location")
                if (code in 300..399 && !loc.isNullOrBlank()) {
                    current = if (loc.startsWith("http")) loc else URL(URL(current), loc).toString()
                } else {
                    return current
                }
            } finally {
                conn.disconnect()
            }
        }
        return current
    }

    private fun httpGetText(
        urlStr: String,
        userAgent: String = UA_MOBILE,
        timeoutConnectMs: Int = 10_000,
        timeoutReadMs: Int = 15_000,
        extraHeaders: Map<String, String> = emptyMap()
    ): String {
        val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            instanceFollowRedirects = true
            connectTimeout = timeoutConnectMs
            readTimeout = timeoutReadMs
            setRequestProperty("User-Agent", userAgent)
            extraHeaders.forEach { (k, v) -> setRequestProperty(k, v) }
        }
        return try {
            val stream = if (conn.responseCode in 200..299) conn.inputStream else conn.errorStream
            if (stream == null) {
                throw IllegalStateException("Tidak ada respons dari server (HTTP ${conn.responseCode}).")
            }
            stream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        } finally {
            conn.disconnect()
        }
    }

    suspend fun downloadToDownloads(
        context: Context,
        sourceUrl: String,
        platform: MediaPlatform,
        extension: String,
        mimeType: String,
        suffix: String = "",
        onProgress: (Float) -> Unit
    ): Result<SavedMediaFile> = withContext(Dispatchers.IO) {
        runCatching {
            val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
            val fileName = "arc_${platform.name.lowercase(Locale.US)}_${stamp}${suffix}.$extension"

            val conn = (URL(sourceUrl).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                instanceFollowRedirects = true
                connectTimeout = 12_000
                readTimeout = 35_000
                setRequestProperty("User-Agent", if (platform == MediaPlatform.INSTAGRAM) UA_DESKTOP else UA_MOBILE)
                if (platform == MediaPlatform.INSTAGRAM) {
                    setRequestProperty("Referer", "https://www.instagram.com/")
                }
            }
            try {
                if (conn.responseCode !in 200..299) {
                    throw IllegalStateException("Unduhan ditolak server (HTTP ${conn.responseCode}).")
                }
                val responseType = conn.contentType?.lowercase(Locale.US).orEmpty()
                if (responseType.startsWith("text/html") || responseType.startsWith("application/json")) {
                    throw IllegalStateException("Server mengembalikan halaman web bukan file media. Tautan mungkin kedaluwarsa atau privat.")
                }
                val totalBytes = conn.contentLengthLong
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    val values = ContentValues().apply {
                        put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                        put(MediaStore.Downloads.MIME_TYPE, mimeType)
                        put(MediaStore.Downloads.RELATIVE_PATH, "${Environment.DIRECTORY_DOWNLOADS}/ArcMedia")
                        put(MediaStore.Downloads.IS_PENDING, 1)
                    }
                    val resolver = context.contentResolver
                    val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                        ?: throw IllegalStateException("Gagal membuat file di folder Downloads.")
                    try {
                        resolver.openOutputStream(uri)?.use { out ->
                            conn.inputStream.use { input ->
                                copyWithProgress(input, out, totalBytes, onProgress)
                            }
                        } ?: throw IllegalStateException("Tidak dapat menulis file ke penyimpanan.")
                        values.clear()
                        values.put(MediaStore.Downloads.IS_PENDING, 0)
                        resolver.update(uri, values, null, null)
                        SavedMediaFile(
                            displayName = fileName,
                            uri = uri,
                            mimeType = mimeType,
                            locationLabel = "Downloads/ArcMedia/$fileName"
                        )
                    } catch (t: Throwable) {
                        runCatching { resolver.delete(uri, null, null) }
                        throw t
                    }
                } else {
                    val dir = File(
                        context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS) ?: context.filesDir,
                        "ArcMedia"
                    ).apply { if (!exists()) mkdirs() }
                    val file = File(dir, fileName)
                    file.outputStream().use { out ->
                        conn.inputStream.use { input ->
                            copyWithProgress(input, out, totalBytes, onProgress)
                        }
                    }
                    val uri = FileProvider.getUriForFile(
                        context,
                        "${context.packageName}.fileprovider",
                        file
                    )
                    SavedMediaFile(
                        displayName = fileName,
                        uri = uri,
                        mimeType = mimeType,
                        locationLabel = "ArcMedia/$fileName"
                    )
                }
            } finally {
                conn.disconnect()
            }
        }
    }

    private fun copyWithProgress(
        input: java.io.InputStream,
        out: java.io.OutputStream,
        totalBytes: Long,
        onProgress: (Float) -> Unit
    ) {
        val buf = ByteArray(16 * 1024)
        var read: Int
        var copied = 0L
        var lastReport = 0L
        while (input.read(buf).also { read = it } != -1) {
            out.write(buf, 0, read)
            copied += read
            if (totalBytes > 0 && copied - lastReport >= 32 * 1024) {
                lastReport = copied
                onProgress((copied.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f))
            }
        }
        out.flush()
        onProgress(1f)
    }
}

@Composable
fun MediaDownloaderTab(bottomPadding: Dp) {
    val context = LocalContext.current
    val cs = MaterialTheme.colorScheme
    val scope = rememberCoroutineScope()

    var urlInput by remember { mutableStateOf("") }
    var isFetching by remember { mutableStateOf(false) }
    var isDownloading by remember { mutableStateOf(false) }
    var downloadProgress by remember { mutableFloatStateOf(0f) }
    var downloadStatus by remember { mutableStateOf<String?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var resolved by remember { mutableStateOf<ResolvedMedia?>(null) }
    var lastSaved by remember { mutableStateOf<SavedMediaFile?>(null) }

    val detectedPlatform = remember(urlInput) {
        MediaDownloadEngine.extractFirstUrl(urlInput)?.let { MediaDownloadEngine.detectPlatform(it) }
    }

    fun fetchMedia() {
        if (isFetching || isDownloading) return
        val raw = urlInput.trim()
        if (raw.isEmpty()) {
            errorMessage = "Masukkan tautan video atau foto TikTok / Instagram terlebih dahulu."
            return
        }
        isFetching = true
        errorMessage = null
        resolved = null
        lastSaved = null
        downloadStatus = null
        scope.launch {
            val res = MediaDownloadEngine.resolve(raw)
            isFetching = false
            res.onSuccess { media ->
                resolved = media
            }.onFailure { err ->
                errorMessage = err.message ?: "Gagal mengambil data media. Periksa koneksi internet Anda."
            }
        }
    }

    fun startSingleDownload(
        url: String,
        platform: MediaPlatform,
        ext: String,
        mime: String,
        label: String
    ) {
        if (isDownloading) return
        isDownloading = true
        downloadProgress = 0f
        downloadStatus = "Mengunduh $label..."
        errorMessage = null
        scope.launch {
            val res = MediaDownloadEngine.downloadToDownloads(
                context = context,
                sourceUrl = url,
                platform = platform,
                extension = ext,
                mimeType = mime,
                onProgress = { downloadProgress = it }
            )
            isDownloading = false
            res.onSuccess { saved ->
                lastSaved = saved
                downloadStatus = "Tersimpan: ${saved.locationLabel}"
                Toast.makeText(context, "$label berhasil disimpan", Toast.LENGTH_SHORT).show()
            }.onFailure { err ->
                downloadStatus = null
                errorMessage = err.message ?: "Gagal mengunduh file."
            }
        }
    }

    fun startBatchImages(urls: List<String>, platform: MediaPlatform) {
        if (isDownloading || urls.isEmpty()) return
        isDownloading = true
        downloadProgress = 0f
        errorMessage = null
        scope.launch {
            var successCount = 0
            var lastFile: SavedMediaFile? = null
            urls.forEachIndexed { idx, imgUrl ->
                downloadStatus = "Mengunduh foto ${idx + 1} dari ${urls.size}..."
                val res = MediaDownloadEngine.downloadToDownloads(
                    context = context,
                    sourceUrl = imgUrl,
                    platform = platform,
                    extension = "jpg",
                    mimeType = "image/jpeg",
                    suffix = "_${idx + 1}",
                    onProgress = { p ->
                        downloadProgress = ((idx + p) / urls.size).coerceIn(0f, 1f)
                    }
                )
                res.onSuccess {
                    successCount++
                    lastFile = it
                }
            }
            isDownloading = false
            if (successCount > 0) {
                lastSaved = lastFile
                downloadStatus = "$successCount/${urls.size} foto tersimpan di Downloads/ArcMedia"
                Toast.makeText(context, "$successCount foto berhasil disimpan", Toast.LENGTH_SHORT).show()
            } else {
                downloadStatus = null
                errorMessage = "Gagal mengunduh foto. Periksa koneksi internet Anda."
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 2.dp, bottom = bottomPadding + 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header card
        item {
            LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0xFFE11D48).copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Download,
                            contentDescription = null,
                            tint = Color(0xFFE11D48),
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Media Downloader",
                            style = MaterialTheme.typography.titleLarge,
                            color = cs.onSurface
                        )
                        Text(
                            text = "Simpan video TikTok tanpa watermark & konten Instagram publik langsung ke Downloads/ArcMedia.",
                            style = MaterialTheme.typography.bodySmall,
                            color = cs.onSurfaceVariant
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    LiquidGlassBadge(text = "TikTok No Watermark", color = Color(0xFFE11D48))
                    LiquidGlassBadge(text = "Instagram Reels & Foto", color = Color(0xFFC026D3))
                }
            }
        }

        // Input card
        item {
            LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Tautan Media",
                        style = MaterialTheme.typography.titleSmall,
                        color = cs.onSurface
                    )
                    if (detectedPlatform != null) {
                        LiquidGlassBadge(
                            text = detectedPlatform.label,
                            color = detectedPlatform.accent
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = urlInput,
                    onValueChange = {
                        urlInput = it
                        errorMessage = null
                    },
                    placeholder = {
                        Text("Tempel tautan TikTok atau Instagram...")
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Uri,
                        imeAction = ImeAction.Search
                    ),
                    keyboardActions = KeyboardActions(onSearch = { fetchMedia() }),
                    trailingIcon = {
                        if (urlInput.isNotEmpty()) {
                            IconButton(
                                onClick = {
                                    urlInput = ""
                                    resolved = null
                                    errorMessage = null
                                    downloadStatus = null
                                    lastSaved = null
                                },
                                modifier = Modifier.testTag("downloader_clear_btn")
                            ) {
                                Icon(
                                    Icons.Rounded.Clear,
                                    contentDescription = "Hapus tautan",
                                    tint = cs.onSurfaceVariant
                                )
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("downloader_url_input")
                )
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            val clipText = cb.primaryClip?.getItemAt(0)?.coerceToText(context)?.toString().orEmpty()
                            if (clipText.isBlank()) {
                                Toast.makeText(context, "Clipboard masih kosong", Toast.LENGTH_SHORT).show()
                            } else {
                                urlInput = clipText.trim()
                                errorMessage = null
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("downloader_paste_btn")
                    ) {
                        Icon(Icons.Rounded.ContentPaste, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Tempel", maxLines = 1)
                    }
                    Button(
                        onClick = { fetchMedia() },
                        enabled = !isFetching && !isDownloading,
                        modifier = Modifier
                            .weight(1.4f)
                            .testTag("downloader_fetch_btn")
                    ) {
                        if (isFetching) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                                color = cs.onPrimary
                            )
                            Spacer(Modifier.width(8.dp))
                            Text("Memproses...")
                        } else {
                            Icon(Icons.Rounded.VideoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Ambil Media", maxLines = 1)
                        }
                    }
                }
            }
        }

        // Error feedback
        if (!errorMessage.isNullOrBlank()) {
            item {
                LiquidGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    tintColor = ExpenseRose.copy(alpha = 0.14f)
                ) {
                    Row(
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ErrorOutline,
                            contentDescription = null,
                            tint = ExpenseRose,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = errorMessage.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = cs.onSurface
                        )
                    }
                }
            }
        }

        // Resolved media card & download actions
        val media = resolved
        if (media != null) {
            item {
                LiquidGlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("downloader_result_card"),
                    tintColor = media.platform.accent.copy(alpha = 0.10f)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LiquidGlassBadge(
                            text = media.platform.label + if (media.isWatermarkFree && media.platform == MediaPlatform.TIKTOK) " • No WM" else "",
                            color = media.platform.accent
                        )
                        if (media.durationSec > 0) {
                            Text(
                                text = "${media.durationSec} dtk",
                                style = MaterialTheme.typography.labelSmall,
                                color = cs.onSurfaceVariant
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = media.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = cs.onSurface,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "Oleh ${media.author}",
                        style = MaterialTheme.typography.bodySmall,
                        color = cs.onSurfaceVariant
                    )
                    Spacer(Modifier.height(12.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (!media.hdVideoUrl.isNullOrBlank()) {
                            Button(
                                onClick = {
                                    startSingleDownload(
                                        url = media.hdVideoUrl,
                                        platform = media.platform,
                                        ext = "mp4",
                                        mime = "video/mp4",
                                        label = "Video HD Tanpa Watermark"
                                    )
                                },
                                enabled = !isDownloading,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("downloader_save_hd_btn")
                            ) {
                                Icon(Icons.Rounded.HighQuality, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("Unduh Video HD (No Watermark)")
                            }
                        }
                        if (!media.videoUrl.isNullOrBlank()) {
                            if (media.hdVideoUrl.isNullOrBlank()) {
                                Button(
                                    onClick = {
                                        startSingleDownload(
                                            url = media.videoUrl,
                                            platform = media.platform,
                                            ext = "mp4",
                                            mime = "video/mp4",
                                            label = "Video"
                                        )
                                    },
                                    enabled = !isDownloading,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("downloader_save_video_btn")
                                ) {
                                    Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text(if (media.platform == MediaPlatform.TIKTOK) "Unduh Video (No Watermark)" else "Unduh Video")
                                }
                            } else {
                                OutlinedButton(
                                    onClick = {
                                        startSingleDownload(
                                            url = media.videoUrl,
                                            platform = media.platform,
                                            ext = "mp4",
                                            mime = "video/mp4",
                                            label = "Video SD"
                                        )
                                    },
                                    enabled = !isDownloading,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("downloader_save_video_sd_btn")
                                ) {
                                    Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text("Unduh Video Hemat Kuota")
                                }
                            }
                        }
                        if (media.imageUrls.isNotEmpty()) {
                            Button(
                                onClick = { startBatchImages(media.imageUrls, media.platform) },
                                enabled = !isDownloading,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("downloader_save_images_btn")
                            ) {
                                Icon(Icons.Rounded.Image, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    if (media.imageUrls.size == 1) "Unduh Foto"
                                    else "Unduh Semua Foto (${media.imageUrls.size})"
                                )
                            }
                        }
                        if (!media.audioUrl.isNullOrBlank()) {
                            OutlinedButton(
                                onClick = {
                                    startSingleDownload(
                                        url = media.audioUrl,
                                        platform = media.platform,
                                        ext = "mp3",
                                        mime = "audio/mpeg",
                                        label = "Audio MP3"
                                    )
                                },
                                enabled = !isDownloading,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("downloader_save_audio_btn")
                            ) {
                                Icon(Icons.Rounded.Audiotrack, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("Unduh Audio MP3")
                            }
                        }
                    }

                    // Progress & saved file feedback
                    if (isDownloading || !downloadStatus.isNullOrBlank()) {
                        Spacer(Modifier.height(12.dp))
                        if (isDownloading) {
                            LinearProgressIndicator(
                                progress = { downloadProgress.coerceIn(0f, 1f) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                                color = cs.primary,
                                trackColor = cs.primary.copy(alpha = 0.14f),
                                strokeCap = StrokeCap.Round
                            )
                            Spacer(Modifier.height(6.dp))
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = if (isDownloading) Icons.Rounded.Download else Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = if (isDownloading) cs.primary else IncomeEmerald,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = if (isDownloading) {
                                    "${downloadStatus.orEmpty()} (${(downloadProgress * 100).toInt()}%)"
                                } else downloadStatus.orEmpty(),
                                style = MaterialTheme.typography.labelMedium,
                                color = cs.onSurface,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            val saved = lastSaved
                            if (!isDownloading && saved != null) {
                                OutlinedButton(
                                    onClick = {
                                        runCatching {
                                            val viewIntent = Intent(Intent.ACTION_VIEW).apply {
                                                setDataAndType(saved.uri, saved.mimeType)
                                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                            }
                                            context.startActivity(viewIntent)
                                        }.onFailure {
                                            Toast.makeText(
                                                context,
                                                "File ada di ${saved.locationLabel}",
                                                Toast.LENGTH_LONG
                                            ).show()
                                        }
                                    },
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                    modifier = Modifier.testTag("downloader_open_file_btn")
                                ) {
                                    Icon(Icons.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(15.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Buka")
                                }
                            }
                        }
                    }
                }
            }
        }

        // Info & guideline card
        item {
            LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Panduan Singkat",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = cs.onSurface
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "1. Salin tautan dari aplikasi TikTok atau Instagram.\n" +
                        "2. Ketuk tombol Tempel lalu pilih Ambil Media.\n" +
                        "3. File tersimpan otomatis ke folder Downloads/ArcMedia.\n" +
                        "Catatan: Gunakan hanya untuk konten publik dan hormati hak cipta pembuat konten.",
                    style = MaterialTheme.typography.bodySmall,
                    color = cs.onSurfaceVariant
                )
            }
        }
    }
}
