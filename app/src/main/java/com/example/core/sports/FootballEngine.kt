package com.example.core.sports

import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

data class FootballLeague(
    val slug: String,
    val name: String,
    val shortName: String
)

data class FootballTeam(
    val id: String,
    val name: String,
    val shortName: String,
    val abbreviation: String,
    val logoUrl: String,
    val score: String,
    val colorHex: String
)

data class BroadcastChannel(
    val name: String,
    val type: String, // "TV", "Streaming", "Global"
    val isIndonesian: Boolean = true
)

data class H2HMatchItem(
    val id: String,
    val dateMillis: Long,
    val competition: String,
    val homeName: String,
    val awayName: String,
    val homeScore: Int,
    val awayScore: Int,
    val winnerSide: Int // 1 = current match's home team won, -1 = away team won, 0 = draw
)

data class TeamRecentMatch(
    val dateMillis: Long,
    val opponent: String,
    val scoreText: String,
    val result: String, // "W", "D", "L"
    val isHome: Boolean,
    val competition: String
)

data class HeadToHeadData(
    val totalMatches: Int,
    val homeWins: Int,
    val draws: Int,
    val awayWins: Int,
    val homeGoals: Int,
    val awayGoals: Int,
    val homeCleanSheets: Int,
    val awayCleanSheets: Int,
    val headline: String = "",
    val pastMatches: List<H2HMatchItem> = emptyList(),
    val homeForm: List<String> = emptyList(), // e.g. ["W","D","W","L","W"]
    val awayForm: List<String> = emptyList(),
    val homeRecord: String = "",
    val awayRecord: String = "",
    val homeRecentMatches: List<TeamRecentMatch> = emptyList(),
    val awayRecentMatches: List<TeamRecentMatch> = emptyList()
)

data class FootballMatch(
    val id: String,
    val leagueSlug: String,
    val leagueName: String,
    val kickoffMillis: Long,
    val statusState: String, // "pre", "in", "post"
    val statusDetail: String, // e.g., "45'", "HT", "FT", "Scheduled"
    val isLive: Boolean,
    val isFinished: Boolean,
    val venue: String,
    val home: FootballTeam,
    val away: FootballTeam,
    val broadcasts: List<BroadcastChannel> = emptyList()
)

data class MatchKeyEvent(
    val minute: String,
    val type: String, // goal, yellow, red, sub, other
    val description: String,
    val isHome: Boolean?
)

data class MatchStatRow(
    val label: String,
    val homeValue: String,
    val awayValue: String,
    val homeFraction: Float
)

data class LineupPlayer(
    val name: String,
    val shortName: String,
    val jersey: String,
    val positionAbbr: String,
    val positionName: String,
    val isStarter: Boolean,
    val formationPlace: Int, // 1..11 when available, 99 otherwise
    val subbedIn: Boolean = false,
    val subbedOut: Boolean = false,
    val goals: Int = 0,
    val assists: Int = 0,
    val saves: Int = 0,
    val shotsOnTarget: Int = 0,
    val yellowCards: Int = 0,
    val redCards: Int = 0,
    val isCaptain: Boolean = false,
    val rating: Double? = null,
    val isMotm: Boolean = false,
    val ratingSummary: String = ""
)

data class TeamLineup(
    val teamId: String,
    val teamName: String,
    val shortName: String,
    val logoUrl: String,
    val colorHex: String,
    val formation: String,
    val starters: List<LineupPlayer>,
    val substitutes: List<LineupPlayer>
)

data class FootballMatchDetail(
    val match: FootballMatch,
    val venue: String,
    val referee: String,
    val attendance: String,
    val events: List<MatchKeyEvent>,
    val stats: List<MatchStatRow>,
    val homeLineup: TeamLineup?,
    val awayLineup: TeamLineup?,
    val broadcasts: List<BroadcastChannel> = match.broadcasts,
    val h2h: HeadToHeadData? = null
)

data class MatchFetchResult(
    val matches: List<FootballMatch>,
    val isFallbackNearest: Boolean = false,
    val note: String = ""
)

data class StandingRow(
    val rank: Int,
    val teamName: String,
    val shortName: String,
    val logoUrl: String,
    val played: Int,
    val wins: Int,
    val draws: Int,
    val losses: Int,
    val goalDiff: Int,
    val points: Int,
    val zoneColorHex: String
)

object FootballEngine {

    const val ALL_LEAGUES_SLUG = "all"

    val LEAGUES: List<FootballLeague> = listOf(
        FootballLeague(ALL_LEAGUES_SLUG, "Semua Liga Top", "Semua"),
        FootballLeague("eng.1", "Premier League", "EPL"),
        FootballLeague("esp.1", "LaLiga", "LaLiga"),
        FootballLeague("ita.1", "Serie A", "Serie A"),
        FootballLeague("ger.1", "Bundesliga", "Bundesliga"),
        FootballLeague("fra.1", "Ligue 1", "Ligue 1"),
        FootballLeague("uefa.champions", "UEFA Champions League", "UCL"),
        FootballLeague("uefa.europa", "UEFA Europa League", "UEL"),
        FootballLeague("uefa.europa.conf", "Conference League", "UECL"),
        FootballLeague("ned.1", "Eredivisie", "Eredivisie"),
        FootballLeague("por.1", "Primeira Liga", "Portugal"),
        FootballLeague("usa.1", "MLS", "MLS"),
        FootballLeague("idn.1", "Liga 1 Indonesia", "Liga 1")
    )

    private val TOP_AGGREGATE_SLUGS = listOf(
        "eng.1",
        "esp.1",
        "ita.1",
        "ger.1",
        "fra.1",
        "uefa.champions",
        "uefa.europa",
        "uefa.europa.conf",
        "ned.1",
        "idn.1"
    )

    private val logoCache = object : LruCache<String, ImageBitmap>(100) {}

    fun formatDateParam(millis: Long): String {
        val fmt = SimpleDateFormat("yyyyMMdd", Locale.US)
        return fmt.format(Date(millis))
    }

    fun formatKickoffLocal(millis: Long): String {
        if (millis <= 0L) return "--:--"
        val fmt = SimpleDateFormat("HH:mm", Locale.getDefault())
        return fmt.format(Date(millis))
    }

    fun formatShortDateLocal(millis: Long): String {
        if (millis <= 0L) return ""
        val fmt = SimpleDateFormat("EEE, d MMM", Locale.forLanguageTag("id-ID"))
        return fmt.format(Date(millis))
    }

    fun formatFullDateLocal(millis: Long): String {
        if (millis <= 0L) return "-"
        val fmt = SimpleDateFormat("EEE, d MMM yyyy • HH:mm", Locale.forLanguageTag("id-ID"))
        return fmt.format(Date(millis))
    }

    private fun parseIsoUtcMillis(raw: String): Long {
        if (raw.isBlank()) return 0L
        val patterns = listOf(
            "yyyy-MM-dd'T'HH:mm:ss'Z'",
            "yyyy-MM-dd'T'HH:mm'Z'",
            "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'"
        )
        for (p in patterns) {
            val fmt = SimpleDateFormat(p, Locale.US).apply {
                timeZone = TimeZone.getTimeZone("UTC")
            }
            val parsed = runCatching { fmt.parse(raw)?.time }.getOrNull()
            if (parsed != null) return parsed
        }
        return 0L
    }

    private fun httpGetString(urlStr: String, timeoutMs: Int = 10_000): String {
        val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            instanceFollowRedirects = true
            connectTimeout = timeoutMs
            readTimeout = timeoutMs
            setRequestProperty("User-Agent", "Mozilla/5.0 (Android) HarmoniApp/1.0")
            setRequestProperty("Accept", "application/json")
        }
        return try {
            val code = conn.responseCode
            if (code !in 200..299) {
                throw IllegalStateException("HTTP $code")
            }
            conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        } finally {
            conn.disconnect()
        }
    }

    private fun formatDateParamUtc(millis: Long): String {
        val fmt = SimpleDateFormat("yyyyMMdd", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        return fmt.format(Date(millis))
    }

    private fun localStartOfDayMillis(dayOffset: Int): Long {
        return Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, dayOffset)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    private fun isSameLocalDay(millis: Long, targetDayOffset: Int): Boolean {
        if (millis <= 0L) return false
        val target = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 12)
            add(Calendar.DAY_OF_YEAR, targetDayOffset)
        }
        val cal = Calendar.getInstance().apply { timeInMillis = millis }
        return cal.get(Calendar.YEAR) == target.get(Calendar.YEAR) &&
            cal.get(Calendar.DAY_OF_YEAR) == target.get(Calendar.DAY_OF_YEAR)
    }

    private fun buildUtcRangeParam(startDayOffset: Int, endDayOffset: Int): String {
        val startMs = localStartOfDayMillis(startDayOffset)
        // Include end of target day (+24h) converted to UTC so late-night WIB/local fixtures are never clipped
        val endMs = localStartOfDayMillis(endDayOffset + 1)
        return "${formatDateParamUtc(startMs)}-${formatDateParamUtc(endMs)}"
    }

    private fun sortMatches(list: List<FootballMatch>): List<FootballMatch> {
        return list.distinctBy { "${it.leagueSlug}_${it.id}" }
            .sortedWith(
                compareBy<FootballMatch> {
                    when {
                        it.isLive -> 0
                        !it.isFinished -> 1
                        else -> 2
                    }
                }.thenBy { it.kickoffMillis }
            )
    }

    /**
     * Timezone-accurate match fetcher for Today, Tomorrow, and Upcoming days:
     * 1. Queries ESPN with a UTC-padded window `[day-1 .. day+1]` and filters strictly by the
     *    user's local calendar day so midnight/WIB timezone shifts never drop matches.
     * 2. If empty on a selected day:
     *    - For today/tomorrow/future (`selectedDayOffset >= 0`), searches FORWARD `[day .. day+7]`
     *      and excludes past finished games so users always see upcoming fixtures.
     *    - For past days (`selectedDayOffset < 0`), searches nearby `[day-3 .. day+1]`.
     * 3. Finally falls back to ESPN's default active matchweek if needed (e.g., far future/shifted clock).
     */
    suspend fun fetchMatchesSmart(
        leagueSlug: String,
        dateParam: String,
        selectedDayOffset: Int,
        forceNearestWeek: Boolean = false
    ): Result<MatchFetchResult> = withContext(Dispatchers.IO) {
        runCatching {
            val slugs = if (leagueSlug == ALL_LEAGUES_SLUG) TOP_AGGREGATE_SLUGS else listOf(leagueSlug)
            var lastError: Throwable? = null

            suspend fun querySlugs(querySuffix: String): List<FootballMatch> {
                val results = coroutineScope {
                    slugs.map { slug ->
                        async {
                            try {
                                fetchSingleLeagueMatches(slug, querySuffix)
                            } catch (t: Throwable) {
                                lastError = t
                                emptyList()
                            }
                        }
                    }.awaitAll()
                }
                return sortMatches(results.flatten())
            }

            if (!forceNearestWeek) {
                // Step 1: Query UTC-padded window covering full local day in ANY timezone (WIB/WITA/WIT/PST/etc.)
                val dayWindowParam = buildUtcRangeParam(selectedDayOffset - 1, selectedDayOffset + 1)
                val windowMatches = querySlugs("?dates=$dayWindowParam")
                val exactLocalDay = sortMatches(
                    windowMatches.filter { isSameLocalDay(it.kickoffMillis, selectedDayOffset) }
                )
                if (exactLocalDay.isNotEmpty()) {
                    return@runCatching MatchFetchResult(exactLocalDay, isFallbackNearest = false)
                }

                // Step 2: Smart directional fallback (never show yesterday's matches when asking for Tomorrow/future!)
                if (selectedDayOffset >= 0) {
                    val forwardParam = buildUtcRangeParam(selectedDayOffset, selectedDayOffset + 7)
                    val forwardMatches = querySlugs("?dates=$forwardParam")
                    val targetStartMs = localStartOfDayMillis(selectedDayOffset)
                    val upcomingOnly = sortMatches(
                        forwardMatches.filter { it.isLive || (it.kickoffMillis >= targetStartMs && !it.isFinished) }
                    )
                    if (upcomingOnly.isNotEmpty()) {
                        val dayLabel = when (selectedDayOffset) {
                            0 -> "hari ini"
                            1 -> "besok"
                            else -> formatShortDateLocal(targetStartMs)
                        }
                        return@runCatching MatchFetchResult(
                            matches = upcomingOnly,
                            isFallbackNearest = true,
                            note = "Belum ada laga tepat $dayLabel — menampilkan jadwal mendatang terdekat (7 hari ke depan)"
                        )
                    }
                } else {
                    val recentParam = buildUtcRangeParam(selectedDayOffset - 3, selectedDayOffset + 1)
                    val recentMatches = querySlugs("?dates=$recentParam")
                    if (recentMatches.isNotEmpty()) {
                        return@runCatching MatchFetchResult(
                            matches = recentMatches,
                            isFallbackNearest = true,
                            note = "Tidak ada laga tepat di tanggal ini — menampilkan hasil terdekat"
                        )
                    }
                }
            } else {
                // "Pekan Ini" mode: show 7 days forward from today (plus live & today's matches)
                val weekParam = buildUtcRangeParam(0, 7)
                val weekMatches = querySlugs("?dates=$weekParam")
                val startOfToday = localStartOfDayMillis(0)
                val filteredWeek = sortMatches(
                    weekMatches.filter { it.isLive || it.kickoffMillis >= startOfToday }
                )
                if (filteredWeek.isNotEmpty()) {
                    return@runCatching MatchFetchResult(
                        matches = filteredWeek,
                        isFallbackNearest = true,
                        note = "Menampilkan jadwal hari ini & 7 hari ke depan"
                    )
                }
            }

            // Step 3: ESPN default active matchweek (handles far future dates / shifted clocks)
            val activeWeek = querySlugs("")
            if (activeWeek.isNotEmpty()) {
                return@runCatching MatchFetchResult(
                    matches = activeWeek,
                    isFallbackNearest = true,
                    note = "Menampilkan matchweek aktif terbaru"
                )
            }

            if (lastError != null) {
                throw lastError!!
            }

            MatchFetchResult(emptyList(), isFallbackNearest = false)
        }
    }

    private fun fetchSingleLeagueMatches(leagueSlug: String, querySuffix: String): List<FootballMatch> {
        val url = "https://site.api.espn.com/apis/site/v2/sports/soccer/$leagueSlug/scoreboard$querySuffix"
        val jsonText = httpGetString(url)
        val root = JSONObject(jsonText)
        val defaultLeagueName = LEAGUES.firstOrNull { it.slug == leagueSlug }?.name ?: leagueSlug
        val leagueName = root.optJSONArray("leagues")
            ?.optJSONObject(0)
            ?.optString("name")
            ?.takeIf { it.isNotBlank() }
            ?: defaultLeagueName

        val events = root.optJSONArray("events") ?: return emptyList()
        val matches = ArrayList<FootballMatch>(events.length())

        for (i in 0 until events.length()) {
            val ev = events.optJSONObject(i) ?: continue
            val comp = ev.optJSONArray("competitions")?.optJSONObject(0) ?: continue
            val competitors = comp.optJSONArray("competitors") ?: continue
            if (competitors.length() < 2) continue

            var homeObj: JSONObject? = null
            var awayObj: JSONObject? = null
            for (c in 0 until competitors.length()) {
                val item = competitors.optJSONObject(c) ?: continue
                when (item.optString("homeAway").lowercase(Locale.US)) {
                    "home" -> homeObj = item
                    "away" -> awayObj = item
                }
            }
            if (homeObj == null || awayObj == null) {
                homeObj = competitors.optJSONObject(0)
                awayObj = competitors.optJSONObject(1)
            }
            if (homeObj == null || awayObj == null) continue

            val statusObj = ev.optJSONObject("status") ?: comp.optJSONObject("status")
            val typeObj = statusObj?.optJSONObject("type")
            val state = typeObj?.optString("state", "pre").orEmpty().lowercase(Locale.US)
            val displayClock = statusObj?.optString("displayClock").orEmpty()
            val shortDetail = typeObj?.optString("shortDetail").orEmpty()
            val statusDetail = when {
                state == "in" && displayClock.isNotBlank() -> {
                    if (shortDetail.equals("HT", true)) "HT" else displayClock
                }
                shortDetail.isNotBlank() -> shortDetail
                state == "post" -> "FT"
                else -> "NS"
            }

            val dateRaw = comp.optString("date").ifBlank { ev.optString("date") }
            val venue = comp.optJSONObject("venue")?.optString("fullName").orEmpty()
            val apiBroadcasts = parseBroadcastNames(comp)
            val broadcasts = resolveBroadcastChannels(leagueSlug, apiBroadcasts)

            matches.add(
                FootballMatch(
                    id = ev.optString("id"),
                    leagueSlug = leagueSlug,
                    leagueName = leagueName,
                    kickoffMillis = parseIsoUtcMillis(dateRaw),
                    statusState = state,
                    statusDetail = statusDetail,
                    isLive = state == "in",
                    isFinished = state == "post",
                    venue = venue,
                    home = parseTeam(homeObj),
                    away = parseTeam(awayObj),
                    broadcasts = broadcasts
                )
            )
        }
        return matches
    }

    private fun parseBroadcastNames(comp: JSONObject?): List<String> {
        if (comp == null) return emptyList()
        val found = LinkedHashSet<String>()

        fun readArray(arr: JSONArray?) {
            if (arr == null) return
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val media = obj.optJSONObject("media")
                val shortName = media?.optString("shortName").orEmpty()
                if (shortName.isNotBlank()) found.add(shortName)
                val names = obj.optJSONArray("names")
                if (names != null) {
                    for (n in 0 until names.length()) {
                        val s = names.optString(n).trim()
                        if (s.isNotBlank()) found.add(s)
                    }
                }
            }
        }

        readArray(comp.optJSONArray("geoBroadcasts"))
        readArray(comp.optJSONArray("broadcasts"))
        return found.toList()
    }

    /**
     * Combines official Indonesian broadcast partners by competition (e.g. Vidio, Indosiar,
     * SCTV, Moji, Vision+, beIN Sports) with any live global broadcaster metadata returned by ESPN.
     */
    fun resolveBroadcastChannels(leagueSlug: String, apiNames: List<String>): List<BroadcastChannel> {
        val list = ArrayList<BroadcastChannel>()
        val officialId: List<BroadcastChannel> = when (leagueSlug) {
            "idn.1" -> listOf(
                BroadcastChannel("Indosiar", "TV", isIndonesian = true),
                BroadcastChannel("Vidio", "Streaming", isIndonesian = true)
            )
            "eng.1" -> listOf(
                BroadcastChannel("Vidio", "Streaming", isIndonesian = true),
                BroadcastChannel("SCTV / Moji", "TV", isIndonesian = true)
            )
            "uefa.champions", "uefa.europa", "uefa.europa.conf" -> listOf(
                BroadcastChannel("Vidio", "Streaming", isIndonesian = true),
                BroadcastChannel("SCTV", "TV", isIndonesian = true),
                BroadcastChannel("beIN Sports", "TV", isIndonesian = true)
            )
            "ita.1" -> listOf(
                BroadcastChannel("Vidio", "Streaming", isIndonesian = true)
            )
            "esp.1" -> listOf(
                BroadcastChannel("beIN Sports", "TV", isIndonesian = true),
                BroadcastChannel("Vidio", "Streaming", isIndonesian = true)
            )
            "ger.1" -> listOf(
                BroadcastChannel("Vision+", "Streaming", isIndonesian = true),
                BroadcastChannel("RCTI / iNews", "TV", isIndonesian = true)
            )
            "fra.1" -> listOf(
                BroadcastChannel("beIN Sports", "TV", isIndonesian = true),
                BroadcastChannel("Vidio", "Streaming", isIndonesian = true)
            )
            "ned.1" -> listOf(
                BroadcastChannel("Vidio", "Streaming", isIndonesian = true)
            )
            else -> emptyList()
        }
        list.addAll(officialId)

        // Append unique live broadcasters from ESPN API
        val existingLower = list.map { it.name.lowercase(Locale.US) }.toHashSet()
        apiNames.take(3).forEach { raw ->
            val clean = raw.trim()
            if (clean.isNotBlank() && existingLower.add(clean.lowercase(Locale.US))) {
                list.add(BroadcastChannel(clean, "Global", isIndonesian = false))
            }
        }
        return list
    }

    private fun parseTeam(compObj: JSONObject): FootballTeam {
        val team = compObj.optJSONObject("team") ?: JSONObject()
        val displayName = team.optString("displayName").ifBlank { team.optString("name", "Tim") }
        val shortName = team.optString("shortDisplayName").ifBlank { displayName }
        val abbr = team.optString("abbreviation").ifBlank {
            shortName.take(3).uppercase(Locale.US)
        }
        val logo = team.optString("logo").ifBlank {
            team.optJSONArray("logos")?.optJSONObject(0)?.optString("href").orEmpty()
        }
        val color = team.optString("color").ifBlank { "334155" }
        val score = compObj.optString("score").ifBlank { "-" }
        return FootballTeam(
            id = team.optString("id"),
            name = displayName,
            shortName = shortName,
            abbreviation = abbr,
            logoUrl = logo,
            score = score,
            colorHex = color
        )
    }

    suspend fun fetchMatchDetail(match: FootballMatch): Result<FootballMatchDetail> =
        withContext(Dispatchers.IO) {
            runCatching {
                val url = "https://site.api.espn.com/apis/site/v2/sports/soccer/${match.leagueSlug}/summary?event=${match.id}"
                val root = JSONObject(httpGetString(url))

                val gameInfo = root.optJSONObject("gameInfo")
                val venue = gameInfo?.optJSONObject("venue")?.optString("fullName")
                    ?.takeIf { it.isNotBlank() } ?: match.venue
                val attendanceRaw = gameInfo?.optInt("attendance", 0) ?: 0
                val attendance = if (attendanceRaw > 0) {
                    "%,d penonton".format(Locale.US, attendanceRaw).replace(',', '.')
                } else ""
                val referee = gameInfo?.optJSONArray("officials")
                    ?.optJSONObject(0)
                    ?.optString("displayName")
                    .orEmpty()

                val eventsList = parseKeyEvents(root.optJSONArray("keyEvents"), match)
                val statsList = parseMatchStats(root.optJSONObject("boxscore"), match)
                val (homeLineup, awayLineup) = parseRosters(root.optJSONArray("rosters"), eventsList, match)

                val headerComp = root.optJSONObject("header")
                    ?.optJSONArray("competitions")
                    ?.optJSONObject(0)
                val detailBroadcasts = resolveBroadcastChannels(
                    match.leagueSlug,
                    parseBroadcastNames(headerComp) + match.broadcasts.filter { !it.isIndonesian }.map { it.name }
                )
                val h2hData = parseHeadToHead(root, headerComp, match)

                FootballMatchDetail(
                    match = match,
                    venue = venue,
                    referee = referee,
                    attendance = attendance,
                    events = eventsList,
                    stats = statsList,
                    homeLineup = homeLineup,
                    awayLineup = awayLineup,
                    broadcasts = detailBroadcasts,
                    h2h = h2hData
                )
            }
        }

    private fun parseHeadToHead(
        root: JSONObject,
        headerComp: JSONObject?,
        match: FootballMatch
    ): HeadToHeadData {
        val pastList = ArrayList<H2HMatchItem>()
        val seenKeys = HashSet<String>()

        fun normalizeName(raw: String): String = raw.lowercase(Locale.US).trim()

        fun teamMatchesCurrentHome(id: String, name: String): Boolean {
            if (id.isNotBlank() && match.home.id.isNotBlank() && id == match.home.id) return true
            val n = normalizeName(name)
            return n.isNotBlank() && (
                n == normalizeName(match.home.name) ||
                    n == normalizeName(match.home.shortName) ||
                    n.contains(normalizeName(match.home.shortName))
                )
        }

        fun teamMatchesCurrentAway(id: String, name: String): Boolean {
            if (id.isNotBlank() && match.away.id.isNotBlank() && id == match.away.id) return true
            val n = normalizeName(name)
            return n.isNotBlank() && (
                n == normalizeName(match.away.name) ||
                    n == normalizeName(match.away.shortName) ||
                    n.contains(normalizeName(match.away.shortName))
                )
        }

        fun parseGameObject(ev: JSONObject, defaultLeague: String) {
            val id = ev.optString("id")
            val dateRaw = ev.optString("date").ifBlank { ev.optString("gameDate") }
            val dateMs = parseIsoUtcMillis(dateRaw)
            val dedupKey = if (id.isNotBlank()) "id_$id" else "dt_${dateRaw}_${ev.optString("name")}"
            if (!seenKeys.add(dedupKey)) return
            // Skip the current match itself if not finished yet
            if (id.isNotBlank() && id == match.id && !match.isFinished) return

            val comp = ev.optJSONArray("competitions")?.optJSONObject(0) ?: ev
            val competitors = comp.optJSONArray("competitors")
            if (competitors != null && competitors.length() >= 2) {
                var hObj = competitors.optJSONObject(0) ?: return
                var aObj = competitors.optJSONObject(1) ?: return
                for (c in 0 until competitors.length()) {
                    val item = competitors.optJSONObject(c) ?: continue
                    when (item.optString("homeAway").lowercase(Locale.US)) {
                        "home" -> hObj = item
                        "away" -> aObj = item
                    }
                }
                val hScore = hObj.optString("score").toIntOrNull()
                    ?: hObj.optJSONObject("score")?.optString("displayValue")?.toIntOrNull()
                    ?: return
                val aScore = aObj.optString("score").toIntOrNull()
                    ?: aObj.optJSONObject("score")?.optString("displayValue")?.toIntOrNull()
                    ?: return

                val hTeamObj = hObj.optJSONObject("team")
                val aTeamObj = aObj.optJSONObject("team")
                val hId = hObj.optString("id").ifBlank { hTeamObj?.optString("id").orEmpty() }
                val aId = aObj.optString("id").ifBlank { aTeamObj?.optString("id").orEmpty() }
                val hName = hTeamObj?.optString("shortDisplayName")
                    ?.takeIf { it.isNotBlank() }
                    ?: hTeamObj?.optString("displayName")
                    ?: hObj.optString("displayName", "Home")
                val aName = aTeamObj?.optString("shortDisplayName")
                    ?.takeIf { it.isNotBlank() }
                    ?: aTeamObj?.optString("displayName")
                    ?: aObj.optString("displayName", "Away")

                val winnerSide = when {
                    hScore == aScore -> 0
                    hScore > aScore -> {
                        if (teamMatchesCurrentHome(hId, hName)) 1
                        else if (teamMatchesCurrentAway(hId, hName)) -1
                        else 0
                    }
                    else -> {
                        if (teamMatchesCurrentHome(aId, aName)) 1
                        else if (teamMatchesCurrentAway(aId, aName)) -1
                        else 0
                    }
                }

                val compLabel = ev.optString("leagueName")
                    .ifBlank { ev.optJSONObject("league")?.optString("abbreviation").orEmpty() }
                    .ifBlank { ev.optJSONObject("league")?.optString("name").orEmpty() }
                    .ifBlank { defaultLeague }

                pastList.add(
                    H2HMatchItem(
                        id = id.ifBlank { dedupKey },
                        dateMillis = dateMs,
                        competition = compLabel,
                        homeName = hName,
                        awayName = aName,
                        homeScore = hScore,
                        awayScore = aScore,
                        winnerSide = winnerSide
                    )
                )
            } else {
                // Simplified ESPN headToHeadGames event format (homeTeamScore/awayTeamScore + gameResult)
                val hScoreStr = ev.optString("homeTeamScore")
                val aScoreStr = ev.optString("awayTeamScore")
                val hScore = hScoreStr.toIntOrNull() ?: return
                val aScore = aScoreStr.toIntOrNull() ?: return
                val scoreText = ev.optString("score")
                val hName = ev.optString("homeTeamName")
                    .ifBlank { ev.optString("atVs").substringAfter("vs ").substringAfter("@ ") }
                    .ifBlank { match.home.shortName }
                val aName = ev.optString("awayTeamName")
                    .ifBlank { ev.optString("opponentName") }
                    .ifBlank { match.away.shortName }
                val hId = ev.optString("homeTeamId")
                val winnerSide = when {
                    hScore == aScore -> 0
                    hScore > aScore -> if (teamMatchesCurrentHome(hId, hName)) 1 else -1
                    else -> if (teamMatchesCurrentHome(hId, hName)) -1 else 1
                }
                val compLabel = ev.optString("leagueName")
                    .ifBlank { defaultLeague }
                pastList.add(
                    H2HMatchItem(
                        id = id.ifBlank { "${dedupKey}_$scoreText" },
                        dateMillis = dateMs,
                        competition = compLabel,
                        homeName = hName,
                        awayName = aName,
                        homeScore = hScore,
                        awayScore = aScore,
                        winnerSide = winnerSide
                    )
                )
            }
        }

        // 1) Parse headToHeadGames (supports both wrapper { team, events } and flat event objects)
        val h2hArr = root.optJSONArray("headToHeadGames")
        if (h2hArr != null) {
            for (i in 0 until h2hArr.length()) {
                val item = h2hArr.optJSONObject(i) ?: continue
                val nestedEvents = item.optJSONArray("events")
                if (nestedEvents != null) {
                    for (e in 0 until nestedEvents.length()) {
                        val ev = nestedEvents.optJSONObject(e) ?: continue
                        parseGameObject(ev, match.leagueName)
                    }
                } else {
                    parseGameObject(item, match.leagueName)
                }
            }
        }

        // 2) Parse seasonseries / seasonSeries
        var headline = ""
        val seriesArr = root.optJSONArray("seasonseries") ?: root.optJSONArray("seasonSeries")
        if (seriesArr != null) {
            for (i in 0 until seriesArr.length()) {
                val sObj = seriesArr.optJSONObject(i) ?: continue
                if (headline.isBlank()) {
                    headline = sObj.optString("summary").ifBlank { sObj.optString("headline") }
                }
                val events = sObj.optJSONArray("events") ?: continue
                for (e in 0 until events.length()) {
                    val ev = events.optJSONObject(e) ?: continue
                    parseGameObject(ev, match.leagueName)
                }
            }
        }

        val sortedPast = pastList.sortedByDescending { it.dateMillis }

        var homeWins = 0
        var draws = 0
        var awayWins = 0
        var homeGoals = 0
        var awayGoals = 0
        var homeCleanSheets = 0
        var awayCleanSheets = 0

        sortedPast.forEach { g ->
            when (g.winnerSide) {
                1 -> homeWins++
                -1 -> awayWins++
                else -> draws++
            }
            val currentHomeWasHome = teamMatchesCurrentHome("", g.homeName)
            val currentHomeG = if (currentHomeWasHome) g.homeScore else g.awayScore
            val currentAwayG = if (currentHomeWasHome) g.awayScore else g.homeScore
            homeGoals += currentHomeG
            awayGoals += currentAwayG
            if (currentAwayG == 0) homeCleanSheets++
            if (currentHomeG == 0) awayCleanSheets++
        }

        // 3) Parse team form & overall season records from header.competitions[0].competitors
        var homeForm = emptyList<String>()
        var awayForm = emptyList<String>()
        var homeRecord = ""
        var awayRecord = ""

        val headerCompetitors = headerComp?.optJSONArray("competitors")
        if (headerCompetitors != null) {
            for (c in 0 until headerCompetitors.length()) {
                val item = headerCompetitors.optJSONObject(c) ?: continue
                val isHome = item.optString("homeAway").equals("home", ignoreCase = true) ||
                    item.optString("id") == match.home.id
                val formStr = item.optString("form").uppercase(Locale.US)
                    .filter { it == 'W' || it == 'D' || it == 'L' || it == 'T' }
                    .map { if (it == 'T') "D" else it.toString() }
                val recArr = item.optJSONArray("records") ?: item.optJSONArray("record")
                var recSummary = ""
                if (recArr != null) {
                    for (r in 0 until recArr.length()) {
                        val recObj = recArr.optJSONObject(r) ?: continue
                        val nm = recObj.optString("name").lowercase(Locale.US)
                        val sum = recObj.optString("summary")
                        if (sum.isNotBlank() && (nm == "overall" || nm == "all splits" || recSummary.isBlank())) {
                            recSummary = sum
                        }
                    }
                }
                if (isHome) {
                    if (formStr.isNotEmpty()) homeForm = formStr
                    if (recSummary.isNotBlank()) homeRecord = recSummary
                } else {
                    if (formStr.isNotEmpty()) awayForm = formStr
                    if (recSummary.isNotBlank()) awayRecord = recSummary
                }
            }
        }

        // 4) Parse lastFiveGames for each team
        val homeRecent = ArrayList<TeamRecentMatch>()
        val awayRecent = ArrayList<TeamRecentMatch>()
        val lastFiveArr = root.optJSONArray("lastFiveGames")
        if (lastFiveArr != null) {
            for (i in 0 until lastFiveArr.length()) {
                val obj = lastFiveArr.optJSONObject(i) ?: continue
                val teamId = obj.optJSONObject("team")?.optString("id").orEmpty()
                val isHomeTeam = when {
                    teamId.isNotBlank() && teamId == match.home.id -> true
                    teamId.isNotBlank() && teamId == match.away.id -> false
                    else -> i == 0
                }
                val targetList = if (isHomeTeam) homeRecent else awayRecent
                val events = obj.optJSONArray("events") ?: continue
                for (e in 0 until events.length()) {
                    val ev = events.optJSONObject(e) ?: continue
                    val rawResult = ev.optString("gameResult").uppercase(Locale.US)
                    val resCode = when {
                        rawResult.startsWith("W") -> "W"
                        rawResult.startsWith("L") -> "L"
                        else -> "D"
                    }
                    val dateMs = parseIsoUtcMillis(ev.optString("gameDate").ifBlank { ev.optString("date") })
                    val opponent = ev.optJSONObject("opponent")?.optString("shortDisplayName")
                        ?.takeIf { it.isNotBlank() }
                        ?: ev.optJSONObject("opponent")?.optString("displayName")
                        ?: ev.optString("atVs", "Lawan")
                    val scoreTxt = ev.optString("score").ifBlank { "-" }
                    val isHomeGame = ev.optString("homeTeamId") == teamId ||
                        ev.optString("atVs").startsWith("vs", ignoreCase = true)
                    val compName = ev.optString("leagueName")
                        .ifBlank { ev.optJSONObject("league")?.optString("abbreviation").orEmpty() }
                    targetList.add(
                        TeamRecentMatch(
                            dateMillis = dateMs,
                            opponent = opponent,
                            scoreText = scoreTxt,
                            result = resCode,
                            isHome = isHomeGame,
                            competition = compName
                        )
                    )
                }
            }
        }

        // Fill form chips from lastFiveGames if header form was missing
        if (homeForm.isEmpty() && homeRecent.isNotEmpty()) {
            homeForm = homeRecent.take(5).map { it.result }
        }
        if (awayForm.isEmpty() && awayRecent.isNotEmpty()) {
            awayForm = awayRecent.take(5).map { it.result }
        }

        return HeadToHeadData(
            totalMatches = sortedPast.size,
            homeWins = homeWins,
            draws = draws,
            awayWins = awayWins,
            homeGoals = homeGoals,
            awayGoals = awayGoals,
            homeCleanSheets = homeCleanSheets,
            awayCleanSheets = awayCleanSheets,
            headline = headline,
            pastMatches = sortedPast.take(10),
            homeForm = homeForm.take(5),
            awayForm = awayForm.take(5),
            homeRecord = homeRecord,
            awayRecord = awayRecord,
            homeRecentMatches = homeRecent.take(5),
            awayRecentMatches = awayRecent.take(5)
        )
    }

    private fun parseRosters(
        rostersArr: JSONArray?,
        events: List<MatchKeyEvent>,
        match: FootballMatch
    ): Pair<TeamLineup?, TeamLineup?> {
        if (rostersArr == null || rostersArr.length() == 0) return null to null
        var homeLineup: TeamLineup? = null
        var awayLineup: TeamLineup? = null

        for (i in 0 until rostersArr.length()) {
            val rObj = rostersArr.optJSONObject(i) ?: continue
            val homeAway = rObj.optString("homeAway").lowercase(Locale.US)
            val teamObj = rObj.optJSONObject("team")
            val teamId = teamObj?.optString("id").orEmpty()
            val isHomeTeam = when {
                homeAway == "home" -> true
                homeAway == "away" -> false
                teamId.isNotBlank() && teamId == match.home.id -> true
                teamId.isNotBlank() && teamId == match.away.id -> false
                else -> i == 0
            }
            val fallbackTeam = if (isHomeTeam) match.home else match.away
            val formation = rObj.optString("formation").trim()
            val playersArr = rObj.optJSONArray("roster") ?: JSONArray()

            val starters = ArrayList<LineupPlayer>()
            val substitutes = ArrayList<LineupPlayer>()

            for (p in 0 until playersArr.length()) {
                val pObj = playersArr.optJSONObject(p) ?: continue
                val athlete = pObj.optJSONObject("athlete") ?: continue
                val fullName = athlete.optString("displayName")
                    .ifBlank { athlete.optString("fullName") }
                    .ifBlank { athlete.optString("shortName", "Pemain") }
                val shortName = athlete.optString("shortName")
                    .takeIf { it.isNotBlank() }
                    ?: shortenPlayerName(fullName)
                val jersey = pObj.optString("jersey")
                    .ifBlank { athlete.optString("jersey") }
                    .ifBlank { "-" }
                val posObj = pObj.optJSONObject("position") ?: athlete.optJSONObject("position")
                val posAbbr = posObj?.optString("abbreviation").orEmpty().ifBlank { "-" }
                val posName = posObj?.optString("displayName").orEmpty().ifBlank { posAbbr }
                val isStarter = pObj.optBoolean("starter", false)
                val formationPlace = pObj.optInt("formationPlace", 99).let { if (it <= 0) 99 else it }
                val subbedIn = pObj.optBoolean("subbedIn", false)
                val subbedOut = pObj.optBoolean("subbedOut", false)
                val isCaptain = pObj.optBoolean("captain", false)

                // Match goals / cards from real keyEvents text
                val lastName = fullName.trim().substringAfterLast(' ')
                var goals = 0
                var yellows = 0
                var reds = 0
                if (lastName.length >= 3) {
                    events.forEach { ev ->
                        if (ev.isHome == isHomeTeam && ev.description.contains(lastName, ignoreCase = true)) {
                            when (ev.type) {
                                "goal" -> goals++
                                "yellow" -> yellows++
                                "red" -> reds++
                            }
                        }
                    }
                }

                // Also read player-level stats if ESPN provides them
                var assists = 0
                var saves = 0
                var shotsOnTarget = 0
                var totalShots = 0
                var fouls = 0
                var tackles = 0
                var interceptions = 0
                var apiRating: Double? = null
                val pStats = pObj.optJSONArray("stats")
                if (pStats != null) {
                    for (s in 0 until pStats.length()) {
                        val st = pStats.optJSONObject(s) ?: continue
                        val stName = st.optString("name").lowercase(Locale.US)
                        val stVal = st.optInt("value", 0)
                        when (stName) {
                            "totalgoals", "goals" -> if (stVal > goals) goals = stVal
                            "goalassists", "assists" -> if (stVal > assists) assists = stVal
                            "saves" -> saves = stVal
                            "shotsontarget" -> shotsOnTarget = stVal
                            "totalshots" -> totalShots = stVal
                            "foulscommitted" -> fouls = stVal
                            "tackles", "tackleswon" -> tackles = stVal
                            "interceptions" -> interceptions = stVal
                            "yellowcards" -> if (stVal > yellows) yellows = stVal
                            "redcards" -> if (stVal > reds) reds = stVal
                            "rating", "matchrating" -> {
                                val d = st.optDouble("value", Double.NaN)
                                if (!d.isNaN() && d in 1.0..10.0) apiRating = d
                            }
                        }
                    }
                }

                // Compute data-driven post-match / live rating strictly from real stats & result
                val computedRating: Double?
                val ratingSummary: String
                if (match.isFinished || match.isLive) {
                    if (apiRating != null) {
                        computedRating = apiRating
                        ratingSummary = "Rating resmi pertandingan"
                    } else if (!isStarter && !subbedIn) {
                        computedRating = null
                        ratingSummary = "Tidak bermain"
                    } else {
                        val homeScoreInt = match.home.score.toIntOrNull()
                        val awayScoreInt = match.away.score.toIntOrNull()
                        val ownScore = if (isHomeTeam) homeScoreInt else awayScoreInt
                        val oppScore = if (isHomeTeam) awayScoreInt else homeScoreInt
                        val posOrd = positionOrder(posAbbr)

                        var score = if (isStarter) 6.5 else 6.1
                        val reasons = ArrayList<String>()

                        if (goals > 0) {
                            score += goals * 1.1
                            reasons.add("+${goals} gol")
                        }
                        if (assists > 0) {
                            score += assists * 0.65
                            reasons.add("+${assists} assist")
                        }
                        if (shotsOnTarget > 0) score += (shotsOnTarget * 0.22).coerceAtMost(0.8)
                        else if (totalShots > 0) score += (totalShots * 0.06).coerceAtMost(0.3)

                        if (posOrd == 0 && saves > 0) {
                            score += (saves * 0.30).coerceAtMost(1.5)
                            reasons.add("$saves penyelamatan")
                        }
                        if (tackles > 0 || interceptions > 0) {
                            score += ((tackles + interceptions) * 0.08).coerceAtMost(0.6)
                        }

                        if (oppScore != null) {
                            if (oppScore == 0 && (posOrd == 0 || posOrd == 1) && isStarter) {
                                score += 0.55
                                reasons.add("Clean sheet")
                            } else if (oppScore > 0 && (posOrd == 0 || posOrd == 1)) {
                                score -= (oppScore * 0.22).coerceAtMost(0.9)
                            }
                        }

                        if (ownScore != null && oppScore != null && match.isFinished) {
                            when {
                                ownScore > oppScore -> score += 0.35
                                ownScore < oppScore -> score -= 0.25
                            }
                        }

                        if (fouls > 0) score -= (fouls * 0.07).coerceAtMost(0.35)
                        if (yellows > 0) {
                            score -= yellows * 0.35
                            reasons.add("${yellows}x kuning")
                        }
                        if (reds > 0) {
                            score -= reds * 1.4
                            reasons.add("Kartu merah")
                        }

                        computedRating = (kotlin.math.round(score.coerceIn(3.5, 9.9) * 10.0) / 10.0)
                        ratingSummary = if (reasons.isNotEmpty()) {
                            reasons.joinToString(" • ")
                        } else if (match.isLive) {
                            "Rating sementara (live)"
                        } else {
                            "Performa stabil sepanjang laga"
                        }
                    }
                } else {
                    computedRating = null
                    ratingSummary = ""
                }

                val player = LineupPlayer(
                    name = fullName,
                    shortName = shortName,
                    jersey = jersey,
                    positionAbbr = posAbbr,
                    positionName = posName,
                    isStarter = isStarter,
                    formationPlace = formationPlace,
                    subbedIn = subbedIn,
                    subbedOut = subbedOut,
                    goals = goals,
                    assists = assists,
                    saves = saves,
                    shotsOnTarget = shotsOnTarget,
                    yellowCards = yellows,
                    redCards = reds,
                    isCaptain = isCaptain,
                    rating = computedRating,
                    ratingSummary = ratingSummary
                )
                if (isStarter) starters.add(player) else substitutes.add(player)
            }

            // Sort starters tactically: formationPlace ascending, then GK -> DEF -> MID -> FWD
            val sortedStarters = starters.sortedWith(
                compareBy<LineupPlayer> { it.formationPlace }
                    .thenBy { positionOrder(it.positionAbbr) }
            )
            val sortedSubs = substitutes.sortedWith(
                compareByDescending<LineupPlayer> { it.subbedIn }
                    .thenBy { positionOrder(it.positionAbbr) }
            )

            val inferredFormation = if (formation.isNotBlank()) {
                formation
            } else {
                inferFormation(sortedStarters)
            }

            val logo = teamObj?.optString("logo")
                ?.takeIf { it.isNotBlank() }
                ?: fallbackTeam.logoUrl
            val color = teamObj?.optString("color")
                ?.takeIf { it.isNotBlank() }
                ?: fallbackTeam.colorHex

            val lineup = TeamLineup(
                teamId = teamId.ifBlank { fallbackTeam.id },
                teamName = teamObj?.optString("displayName")?.takeIf { it.isNotBlank() } ?: fallbackTeam.name,
                shortName = teamObj?.optString("shortDisplayName")?.takeIf { it.isNotBlank() } ?: fallbackTeam.shortName,
                logoUrl = logo,
                colorHex = color,
                formation = inferredFormation,
                starters = sortedStarters,
                substitutes = sortedSubs
            )

            if (isHomeTeam) homeLineup = lineup else awayLineup = lineup
        }

        // Tag single Man of the Match (MOTM) once the match is finished
        if (match.isFinished) {
            val allRated = buildList {
                homeLineup?.let { addAll(it.starters); addAll(it.substitutes) }
                awayLineup?.let { addAll(it.starters); addAll(it.substitutes) }
            }.filter { it.rating != null }
            val top = allRated.maxByOrNull { it.rating ?: 0.0 }
            if (top != null && (top.rating ?: 0.0) >= 6.8) {
                fun markMotm(lineup: TeamLineup?): TeamLineup? {
                    if (lineup == null) return null
                    return lineup.copy(
                        starters = lineup.starters.map {
                            if (it.name == top.name && it.jersey == top.jersey) it.copy(isMotm = true) else it
                        },
                        substitutes = lineup.substitutes.map {
                            if (it.name == top.name && it.jersey == top.jersey) it.copy(isMotm = true) else it
                        }
                    )
                }
                homeLineup = markMotm(homeLineup)
                awayLineup = markMotm(awayLineup)
            }
        }

        return homeLineup to awayLineup
    }

    private fun shortenPlayerName(fullName: String): String {
        val parts = fullName.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
        return if (parts.size <= 1) fullName else parts.last()
    }

    private fun positionOrder(abbr: String): Int {
        val u = abbr.uppercase(Locale.US)
        return when {
            u == "G" || u == "GK" -> 0
            u.contains("D") || u == "LB" || u == "RB" || u == "CB" || u == "SW" -> 1
            u.contains("M") || u == "DM" || u == "CM" || u == "AM" || u == "LM" || u == "RM" -> 2
            else -> 3
        }
    }

    private fun inferFormation(starters: List<LineupPlayer>): String {
        if (starters.size < 10) return ""
        val def = starters.count { positionOrder(it.positionAbbr) == 1 }
        val mid = starters.count { positionOrder(it.positionAbbr) == 2 }
        val fwd = starters.count { positionOrder(it.positionAbbr) == 3 }
        return if (def + mid + fwd in 9..10) "$def-$mid-$fwd" else "4-3-3"
    }

    private fun parseKeyEvents(arr: JSONArray?, match: FootballMatch): List<MatchKeyEvent> {
        if (arr == null) return emptyList()
        val list = ArrayList<MatchKeyEvent>(arr.length())
        for (i in 0 until arr.length()) {
            val ev = arr.optJSONObject(i) ?: continue
            val typeText = ev.optJSONObject("type")?.optString("text").orEmpty().lowercase(Locale.US)
            val mappedType = when {
                typeText.contains("goal") || typeText.contains("penalty - scored") -> "goal"
                typeText.contains("yellow") -> "yellow"
                typeText.contains("red") -> "red"
                typeText.contains("sub") -> "sub"
                else -> continue
            }
            val minute = ev.optJSONObject("clock")?.optString("displayValue").orEmpty().ifBlank { "-" }
            val text = ev.optString("text").ifBlank { ev.optString("shortText") }
            val teamId = ev.optJSONObject("team")?.optString("id").orEmpty()
            val isHome = when {
                teamId.isNotBlank() && teamId == match.home.id -> true
                teamId.isNotBlank() && teamId == match.away.id -> false
                else -> null
            }
            list.add(
                MatchKeyEvent(
                    minute = minute,
                    type = mappedType,
                    description = text.ifBlank { typeText.replaceFirstChar { it.uppercase() } },
                    isHome = isHome
                )
            )
        }
        return list
    }

    private fun parseMatchStats(boxscore: JSONObject?, match: FootballMatch): List<MatchStatRow> {
        val teams = boxscore?.optJSONArray("teams") ?: return emptyList()
        if (teams.length() < 2) return emptyList()

        val first = teams.optJSONObject(0) ?: return emptyList()
        val second = teams.optJSONObject(1) ?: return emptyList()
        val firstId = first.optJSONObject("team")?.optString("id").orEmpty()
        val homeObj = if (firstId == match.home.id) first else second
        val awayObj = if (firstId == match.home.id) second else first

        val homeStats = extractStatsMap(homeObj.optJSONArray("statistics"))
        val awayStats = extractStatsMap(awayObj.optJSONArray("statistics"))

        val specs = listOf(
            "possessionPct" to "Penguasaan Bola (%)",
            "totalShots" to "Total Tembakan",
            "shotsOnTarget" to "Tepat Sasaran",
            "wonCorners" to "Tendangan Sudut",
            "foulsCommitted" to "Pelanggaran",
            "yellowCards" to "Kartu Kuning",
            "redCards" to "Kartu Merah",
            "totalPasses" to "Total Umpan",
            "accuratePasses" to "Umpan Akurat",
            "saves" to "Penyelamatan"
        )

        val rows = ArrayList<MatchStatRow>()
        for ((key, label) in specs) {
            val hStr = homeStats[key] ?: continue
            val aStr = awayStats[key] ?: continue
            val hVal = hStr.replace("%", "").toFloatOrNull() ?: 0f
            val aVal = aStr.replace("%", "").toFloatOrNull() ?: 0f
            val sum = hVal + aVal
            val frac = if (sum <= 0f) 0.5f else (hVal / sum).coerceIn(0f, 1f)
            rows.add(MatchStatRow(label, hStr, aStr, frac))
        }
        return rows
    }

    private fun extractStatsMap(arr: JSONArray?): Map<String, String> {
        if (arr == null) return emptyMap()
        val map = HashMap<String, String>(arr.length())
        for (i in 0 until arr.length()) {
            val item = arr.optJSONObject(i) ?: continue
            val name = item.optString("name")
            val valStr = item.optString("displayValue")
            if (name.isNotBlank() && valStr.isNotBlank()) {
                map[name] = valStr
            }
        }
        return map
    }

    suspend fun fetchStandings(leagueSlug: String): Result<List<StandingRow>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val slug = if (leagueSlug == ALL_LEAGUES_SLUG) "eng.1" else leagueSlug
                val url = "https://site.api.espn.com/apis/v2/sports/soccer/$slug/standings"
                val root = JSONObject(httpGetString(url))
                val entries = root.optJSONArray("children")
                    ?.optJSONObject(0)
                    ?.optJSONObject("standings")
                    ?.optJSONArray("entries")
                    ?: root.optJSONObject("standings")?.optJSONArray("entries")
                    ?: return@runCatching emptyList()

                val rows = ArrayList<StandingRow>(entries.length())
                for (i in 0 until entries.length()) {
                    val entry = entries.optJSONObject(i) ?: continue
                    val team = entry.optJSONObject("team") ?: continue
                    val statsArr = entry.optJSONArray("stats") ?: JSONArray()
                    val statMap = HashMap<String, Double>()
                    for (s in 0 until statsArr.length()) {
                        val st = statsArr.optJSONObject(s) ?: continue
                        val name = st.optString("name")
                        if (name.isNotBlank() && st.has("value")) {
                            statMap[name] = st.optDouble("value", 0.0)
                        }
                    }
                    val noteColor = entry.optJSONObject("note")?.optString("color").orEmpty()
                    val logo = team.optJSONArray("logos")?.optJSONObject(0)?.optString("href").orEmpty()
                    rows.add(
                        StandingRow(
                            rank = (statMap["rank"]?.toInt() ?: (i + 1)),
                            teamName = team.optString("displayName").ifBlank { team.optString("name") },
                            shortName = team.optString("shortDisplayName").ifBlank { team.optString("abbreviation") },
                            logoUrl = logo,
                            played = statMap["gamesPlayed"]?.toInt() ?: 0,
                            wins = statMap["wins"]?.toInt() ?: 0,
                            draws = statMap["ties"]?.toInt() ?: 0,
                            losses = statMap["losses"]?.toInt() ?: 0,
                            goalDiff = statMap["pointDifferential"]?.toInt() ?: 0,
                            points = statMap["points"]?.toInt() ?: 0,
                            zoneColorHex = noteColor
                        )
                    )
                }
                rows.sortedBy { it.rank }
            }
        }

    suspend fun loadTeamLogo(url: String): ImageBitmap? {
        if (url.isBlank()) return null
        logoCache.get(url)?.let { return it }
        return withContext(Dispatchers.IO) {
            runCatching {
                val conn = (URL(url).openConnection() as HttpURLConnection).apply {
                    instanceFollowRedirects = true
                    connectTimeout = 6_000
                    readTimeout = 6_000
                    setRequestProperty("User-Agent", "Mozilla/5.0 (Android) HarmoniApp/1.0")
                }
                try {
                    if (conn.responseCode !in 200..299) return@runCatching null
                    val bytes = conn.inputStream.use { it.readBytes() }
                    val bmp = BitmapFactory.decodeByteArray(bytes, 0, bytes.size) ?: return@runCatching null
                    val img = bmp.asImageBitmap()
                    logoCache.put(url, img)
                    img
                } finally {
                    conn.disconnect()
                }
            }.getOrNull()
        }
    }
}
