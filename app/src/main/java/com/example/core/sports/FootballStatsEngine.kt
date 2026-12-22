package com.example.core.sports

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale

data class StatLeaderEntry(
    val rank: Int,
    val playerName: String,
    val teamName: String,
    val teamLogoUrl: String,
    val headshotUrl: String,
    val valueText: String,
    val numericValue: Double,
    val subtitle: String // e.g. "24 laga • 0.8/laga"
)

data class StatLeaderCategory(
    val key: String,
    val title: String,
    val shortTitle: String,
    val unitLabel: String,
    val entries: List<StatLeaderEntry>,
    val isTeamStat: Boolean = false
)

data class LeagueStatsBundle(
    val leagueSlug: String,
    val playerCategories: List<StatLeaderCategory>,
    val teamCategories: List<StatLeaderCategory>
)

/**
 * Fetches real league player leaders (Top Scorers, Top Assists, Cards, Shots, Saves, Clean Sheets)
 * plus team rankings (Best Attack, Best Defense, Goal Difference, Most Wins) from ESPN endpoints.
 */
object FootballStatsEngine {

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
            if (code !in 200..299) throw IllegalStateException("HTTP $code")
            conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        } finally {
            conn.disconnect()
        }
    }

    private fun localizeCategory(rawKey: String, rawDisplay: String): Triple<String, String, String> {
        val k = rawKey.lowercase(Locale.US)
        val d = rawDisplay.lowercase(Locale.US)
        return when {
            k.contains("goal") && !k.contains("against") && !k.contains("assist") ->
                Triple("Top Skor", "Skor", "Gol")
            k.contains("assist") || d.contains("assist") ->
                Triple("Top Assist", "Assist", "Assist")
            k.contains("shotsontarget") || d.contains("on target") ->
                Triple("Tembakan Tepat Sasaran", "SoT", "SoT")
            k.contains("shot") || d.contains("shots") ->
                Triple("Tembakan Terbanyak", "Tembakan", "Shot")
            k.contains("yellow") || d.contains("yellow") ->
                Triple("Kartu Kuning", "Kuning", "KK")
            k.contains("red") || d.contains("red") ->
                Triple("Kartu Merah", "Merah", "KM")
            k.contains("cleansheet") || d.contains("clean sheet") || k.contains("shutout") ->
                Triple("Clean Sheet", "CS", "CS")
            k.contains("save") || d.contains("save") ->
                Triple("Penyelamatan Kiper", "Saves", "Save")
            k.contains("pass") || d.contains("pass") ->
                Triple("Umpan Akurat", "Umpan", "Pass")
            k.contains("tackle") || d.contains("tackle") ->
                Triple("Tekel Terbanyak", "Tekel", "Tekel")
            k.contains("foul") || d.contains("foul") ->
                Triple("Pelanggaran", "Foul", "Foul")
            k.contains("rating") || d.contains("rating") ->
                Triple("Rating Tertinggi", "Rating", "Rtg")
            k.contains("contribution") ->
                Triple("Kontribusi Gol", "G+A", "G+A")
            else -> Triple(rawDisplay.ifBlank { rawKey }, rawDisplay.take(10).ifBlank { rawKey.take(10) }, "")
        }
    }

    private fun parsePlayerCategories(root: JSONObject): List<StatLeaderCategory> {
        val rawArr: JSONArray? = root.optJSONArray("stats")
            ?: root.optJSONArray("leaders")
            ?: root.optJSONArray("categories")
        if (rawArr == null || rawArr.length() == 0) return emptyList()

        val categories = ArrayList<StatLeaderCategory>()
        val seenKeys = HashSet<String>()

        for (i in 0 until rawArr.length()) {
            val catObj = rawArr.optJSONObject(i) ?: continue
            val rawKey = catObj.optString("name").ifBlank { catObj.optString("abbreviation") }
            val rawDisplay = catObj.optString("displayName").ifBlank { catObj.optString("shortDisplayName") }
            val leadersArr = catObj.optJSONArray("leaders") ?: continue
            if (leadersArr.length() == 0) continue

            val (title, shortTitle, unitLabel) = localizeCategory(rawKey, rawDisplay)
            val normKey = rawKey.lowercase(Locale.US).ifBlank { title.lowercase(Locale.US) }
            if (!seenKeys.add(normKey)) continue

            val entries = ArrayList<StatLeaderEntry>(leadersArr.length())
            for (j in 0 until leadersArr.length().coerceAtMost(20)) {
                val item = leadersArr.optJSONObject(j) ?: continue
                val athlete = item.optJSONObject("athlete") ?: continue
                val playerName = athlete.optString("displayName")
                    .ifBlank { athlete.optString("fullName") }
                    .ifBlank { athlete.optString("shortName", "Pemain") }
                val headshot = athlete.optJSONObject("headshot")?.optString("href").orEmpty()
                val teamObj = item.optJSONObject("team") ?: athlete.optJSONObject("team")
                val teamName = teamObj?.optString("shortDisplayName")
                    ?.takeIf { it.isNotBlank() }
                    ?: teamObj?.optString("displayName")
                    ?: teamObj?.optString("abbreviation")
                    ?: ""
                val teamLogo = teamObj?.optJSONArray("logos")?.optJSONObject(0)?.optString("href")
                    ?.takeIf { it.isNotBlank() }
                    ?: teamObj?.optString("logo").orEmpty()

                val numVal = item.optDouble("value", Double.NaN).takeIf { !it.isNaN() }
                    ?: item.optString("displayValue").toDoubleOrNull()
                    ?: 0.0
                val valText = item.optString("shortDisplayValue")
                    .ifBlank { item.optString("displayValue") }
                    .ifBlank {
                        if (numVal % 1.0 == 0.0) numVal.toInt().toString()
                        else String.format(Locale.US, "%.1f", numVal)
                    }
                    .replace(Regex("[^0-9.,-]"), "")
                    .ifBlank {
                        if (numVal % 1.0 == 0.0) numVal.toInt().toString()
                        else String.format(Locale.US, "%.1f", numVal)
                    }

                // Read appearances / extra detail if available
                var appearances = 0
                val statsArr = item.optJSONArray("statistics")
                if (statsArr != null) {
                    for (s in 0 until statsArr.length()) {
                        val st = statsArr.optJSONObject(s) ?: continue
                        val nm = st.optString("name").lowercase(Locale.US)
                        if (nm == "appearances" || nm == "gamesplayed") {
                            appearances = st.optInt("value", 0)
                        }
                    }
                }
                val subtitle = buildString {
                    if (appearances > 0) append("$appearances laga")
                    if (appearances > 0 && numVal > 0 && (unitLabel == "Gol" || unitLabel == "Assist")) {
                        val perGame = numVal / appearances
                        append(" • ")
                        append(String.format(Locale.US, "%.2f", perGame))
                        append("/laga")
                    }
                }

                entries.add(
                    StatLeaderEntry(
                        rank = j + 1,
                        playerName = playerName,
                        teamName = teamName,
                        teamLogoUrl = teamLogo,
                        headshotUrl = headshot,
                        valueText = valText,
                        numericValue = numVal,
                        subtitle = subtitle
                    )
                )
            }

            if (entries.isNotEmpty()) {
                categories.add(
                    StatLeaderCategory(
                        key = normKey,
                        title = title,
                        shortTitle = shortTitle,
                        unitLabel = unitLabel,
                        entries = entries,
                        isTeamStat = false
                    )
                )
            }
        }

        // Sort so Top Skor & Top Assist always appear first
        val priority = listOf("Top Skor", "Top Assist", "Rating Tertinggi", "Tembakan Tepat Sasaran", "Tembakan Terbanyak", "Clean Sheet", "Penyelamatan Kiper", "Kartu Kuning", "Kartu Merah")
        return categories.sortedBy { cat ->
            val idx = priority.indexOf(cat.title)
            if (idx >= 0) idx else 100
        }
    }

    private fun parseTeamCategoriesFromStandings(root: JSONObject): List<StatLeaderCategory> {
        val entries = root.optJSONArray("children")
            ?.optJSONObject(0)
            ?.optJSONObject("standings")
            ?.optJSONArray("entries")
            ?: root.optJSONObject("standings")?.optJSONArray("entries")
            ?: return emptyList()

        data class TeamStatRow(
            val name: String,
            val logoUrl: String,
            val played: Int,
            val wins: Int,
            val goalsFor: Int,
            val goalsAgainst: Int,
            val goalDiff: Int,
            val points: Int
        )

        val rows = ArrayList<TeamStatRow>(entries.length())
        for (i in 0 until entries.length()) {
            val entry = entries.optJSONObject(i) ?: continue
            val team = entry.optJSONObject("team") ?: continue
            val statsArr = entry.optJSONArray("stats") ?: continue
            val map = HashMap<String, Double>()
            for (s in 0 until statsArr.length()) {
                val st = statsArr.optJSONObject(s) ?: continue
                val n = st.optString("name")
                if (n.isNotBlank() && st.has("value")) map[n] = st.optDouble("value", 0.0)
            }
            rows.add(
                TeamStatRow(
                    name = team.optString("shortDisplayName").ifBlank { team.optString("displayName") },
                    logoUrl = team.optJSONArray("logos")?.optJSONObject(0)?.optString("href").orEmpty(),
                    played = map["gamesPlayed"]?.toInt() ?: 0,
                    wins = map["wins"]?.toInt() ?: 0,
                    goalsFor = map["pointsFor"]?.toInt() ?: 0,
                    goalsAgainst = map["pointsAgainst"]?.toInt() ?: 0,
                    goalDiff = map["pointDifferential"]?.toInt() ?: 0,
                    points = map["points"]?.toInt() ?: 0
                )
            )
        }
        if (rows.isEmpty()) return emptyList()

        fun buildCat(
            key: String,
            title: String,
            shortTitle: String,
            unit: String,
            sorted: List<TeamStatRow>,
            valueSelector: (TeamStatRow) -> Int,
            formatVal: (Int) -> String = { it.toString() },
            subSelector: (TeamStatRow) -> String
        ): StatLeaderCategory {
            return StatLeaderCategory(
                key = key,
                title = title,
                shortTitle = shortTitle,
                unitLabel = unit,
                entries = sorted.take(10).mapIndexed { idx, r ->
                    val v = valueSelector(r)
                    StatLeaderEntry(
                        rank = idx + 1,
                        playerName = r.name,
                        teamName = "${r.played} laga • ${r.points} poin",
                        teamLogoUrl = r.logoUrl,
                        headshotUrl = "",
                        valueText = formatVal(v),
                        numericValue = v.toDouble(),
                        subtitle = subSelector(r)
                    )
                },
                isTeamStat = true
            )
        }

        val attack = buildCat(
            key = "team_goals_for",
            title = "Serangan Terbaik (Gol)",
            shortTitle = "Gol Tim",
            unit = "Gol",
            sorted = rows.sortedByDescending { it.goalsFor },
            valueSelector = { it.goalsFor },
            subSelector = { r ->
                val avg = if (r.played > 0) r.goalsFor.toFloat() / r.played else 0f
                "Rata-rata ${String.format(Locale.US, "%.2f", avg)} gol/laga"
            }
        )

        val defense = buildCat(
            key = "team_goals_against",
            title = "Pertahanan Terbaik",
            shortTitle = "Defensif",
            unit = "Kebobolan",
            sorted = rows.sortedWith(compareBy<TeamStatRow> { it.goalsAgainst }.thenByDescending { it.played }),
            valueSelector = { it.goalsAgainst },
            subSelector = { r ->
                val avg = if (r.played > 0) r.goalsAgainst.toFloat() / r.played else 0f
                "Rata-rata ${String.format(Locale.US, "%.2f", avg)} kebobolan/laga"
            }
        )

        val gd = buildCat(
            key = "team_goal_diff",
            title = "Selisih Gol Terbaik",
            shortTitle = "Selisih Gol",
            unit = "SG",
            sorted = rows.sortedByDescending { it.goalDiff },
            valueSelector = { it.goalDiff },
            formatVal = { if (it > 0) "+$it" else it.toString() },
            subSelector = { r -> "Memasukkan ${r.goalsFor} • Kebobolan ${r.goalsAgainst}" }
        )

        val wins = buildCat(
            key = "team_wins",
            title = "Kemenangan Terbanyak",
            shortTitle = "Menang",
            unit = "M",
            sorted = rows.sortedWith(compareByDescending<TeamStatRow> { it.wins }.thenByDescending { it.points }),
            valueSelector = { it.wins },
            subSelector = { r ->
                val pct = if (r.played > 0) (r.wins * 100) / r.played else 0
                "Win rate $pct%"
            }
        )

        return listOf(attack, defense, gd, wins)
    }

    suspend fun fetchLeagueStats(leagueSlug: String): Result<LeagueStatsBundle> =
        withContext(Dispatchers.IO) {
            runCatching {
                val slug = if (leagueSlug == FootballEngine.ALL_LEAGUES_SLUG) "eng.1" else leagueSlug

                // 1) Try player statistics / leaderboards from ESPN web & site APIs
                val statUrls = listOf(
                    "https://site.web.api.espn.com/apis/site/v2/sports/soccer/$slug/statistics",
                    "https://site.api.espn.com/apis/site/v2/sports/soccer/$slug/statistics"
                )
                var playerCats = emptyList<StatLeaderCategory>()
                var statError: Throwable? = null
                for (url in statUrls) {
                    try {
                        val root = JSONObject(httpGetString(url))
                        val parsed = parsePlayerCategories(root)
                        if (parsed.isNotEmpty()) {
                            playerCats = parsed
                            break
                        }
                    } catch (t: Throwable) {
                        statError = t
                    }
                }

                // 2) Always fetch real team ranking stats derived from ESPN standings
                var teamCats = emptyList<StatLeaderCategory>()
                try {
                    val standingsUrl = "https://site.api.espn.com/apis/v2/sports/soccer/$slug/standings"
                    val standingsRoot = JSONObject(httpGetString(standingsUrl))
                    teamCats = parseTeamCategoriesFromStandings(standingsRoot)
                } catch (_: Throwable) {
                    // keep empty if unavailable
                }

                if (playerCats.isEmpty() && teamCats.isEmpty() && statError != null) {
                    throw statError!!
                }

                LeagueStatsBundle(
                    leagueSlug = slug,
                    playerCategories = playerCats,
                    teamCategories = teamCats
                )
            }
        }
}
