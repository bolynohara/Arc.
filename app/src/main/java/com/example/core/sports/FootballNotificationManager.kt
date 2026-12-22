package com.example.core.sports

import android.content.Context
import com.example.core.notifications.NotificationHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.abs

/**
 * Manages persisted football match alert subscriptions:
 * - Schedules real AlarmManager notifications 15 minutes before kick-off AND at kick-off.
 * - Tracks last known score per followed match and fires high-priority live goal notifications
 *   whenever a score increases during live polling.
 */
object FootballNotificationManager {
    private const val PREFS_NAME = "harmoni_football_notifs"
    private const val KEY_FOLLOWED_IDS = "followed_match_ids"
    private const val KEY_SCORE_PREFIX = "score_"
    private const val KEY_META_PREFIX = "meta_" // leagueSlug|home|away|kickoffMillis

    private val _followedIds = MutableStateFlow<Set<String>>(emptySet())
    val followedIds: StateFlow<Set<String>> = _followedIds.asStateFlow()

    @Volatile
    private var loaded = false

    private fun ensureLoaded(context: Context) {
        if (!loaded) {
            synchronized(this) {
                if (!loaded) {
                    val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                    _followedIds.value = prefs.getStringSet(KEY_FOLLOWED_IDS, emptySet()).orEmpty().toSet()
                    loaded = true
                }
            }
        }
    }

    fun getFollowedIds(context: Context): Set<String> {
        ensureLoaded(context)
        return _followedIds.value
    }

    fun matchKey(match: FootballMatch): String = "${match.leagueSlug}_${match.id}"

    fun isFollowed(context: Context, match: FootballMatch): Boolean {
        ensureLoaded(context)
        return _followedIds.value.contains(matchKey(match))
    }

    private fun requestCodeFor(key: String, offset: Int): Int {
        return 6000 + (abs(key.hashCode()) % 1500) * 2 + offset
    }

    /**
     * Toggles notifications for [match]. Returns true if now subscribed, false if unsubscribed.
     */
    fun toggleFollow(context: Context, match: FootballMatch): Boolean {
        val appCtx = context.applicationContext
        ensureLoaded(appCtx)
        val prefs = appCtx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val key = matchKey(match)
        val current = _followedIds.value.toMutableSet()

        return if (current.contains(key)) {
            current.remove(key)
            prefs.edit()
                .putStringSet(KEY_FOLLOWED_IDS, current)
                .remove("$KEY_SCORE_PREFIX$key")
                .remove("$KEY_META_PREFIX$key")
                .apply()
            _followedIds.value = current.toSet()
            NotificationHelper.cancelReminder(appCtx, requestCodeFor(key, 0))
            NotificationHelper.cancelReminder(appCtx, requestCodeFor(key, 1))
            false
        } else {
            current.add(key)
            val initialScore = "${match.home.score.toIntOrNull() ?: 0}:${match.away.score.toIntOrNull() ?: 0}"
            prefs.edit()
                .putStringSet(KEY_FOLLOWED_IDS, current)
                .putString("$KEY_SCORE_PREFIX$key", initialScore)
                .putString("$KEY_META_PREFIX$key", "${match.leagueSlug}|${match.home.shortName}|${match.away.shortName}|${match.kickoffMillis}")
                .apply()
            _followedIds.value = current.toSet()
            scheduleKickoffAlerts(appCtx, match, key)
            true
        }
    }

    private fun scheduleKickoffAlerts(context: Context, match: FootballMatch, key: String) {
        val now = System.currentTimeMillis()
        val label = "${match.home.shortName} vs ${match.away.shortName}"
        val kickoff = match.kickoffMillis
        if (kickoff <= 0L) return

        // 1) 15 minutes before kick-off
        val preKickoff = kickoff - 15L * 60L * 1000L
        if (preKickoff > now) {
            NotificationHelper.scheduleReminder(
                context = context,
                requestCode = requestCodeFor(key, 0),
                triggerAtMillis = preKickoff,
                title = "15 Menit Lagi: $label",
                message = "${match.leagueName} dimulai pukul ${FootballEngine.formatKickoffLocal(kickoff)}. Bersiaplah untuk laga ini!",
                channelId = NotificationHelper.CHANNEL_SPORTS,
                exactAlarm = false
            )
        }

        // 2) Right at kick-off
        if (kickoff > now) {
            NotificationHelper.scheduleReminder(
                context = context,
                requestCode = requestCodeFor(key, 1),
                triggerAtMillis = kickoff,
                title = "Kick-off: $label",
                message = "Pertandingan ${match.leagueName} telah dimulai! Pantau skor & notifikasi gol langsung.",
                channelId = NotificationHelper.CHANNEL_SPORTS,
                exactAlarm = false
            )
        }
    }

    /**
     * Checks live scores from the latest fetched match list and fires a high-priority
     * Android notification whenever a followed match records a new goal.
     */
    fun checkAndNotifyGoals(context: Context, latestMatches: List<FootballMatch>) {
        val appCtx = context.applicationContext
        ensureLoaded(appCtx)
        val followed = _followedIds.value
        if (followed.isEmpty() || latestMatches.isEmpty()) return

        val prefs = appCtx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val editor = prefs.edit()
        var changed = false

        latestMatches.forEach { match ->
            val key = matchKey(match)
            if (!followed.contains(key)) return@forEach

            val hScore = match.home.score.toIntOrNull() ?: return@forEach
            val aScore = match.away.score.toIntOrNull() ?: return@forEach
            val newScoreKey = "$hScore:$aScore"
            val prevRaw = prefs.getString("$KEY_SCORE_PREFIX$key", null)

            if (prevRaw == null) {
                editor.putString("$KEY_SCORE_PREFIX$key", newScoreKey)
                changed = true
                return@forEach
            }

            if (prevRaw != newScoreKey) {
                val parts = prevRaw.split(":")
                val prevH = parts.getOrNull(0)?.toIntOrNull() ?: 0
                val prevA = parts.getOrNull(1)?.toIntOrNull() ?: 0
                editor.putString("$KEY_SCORE_PREFIX$key", newScoreKey)
                changed = true

                if (hScore > prevH || aScore > prevA) {
                    val scorerSide = if (hScore > prevH) match.home.shortName else match.away.shortName
                    val minute = match.statusDetail.ifBlank { "Live" }
                    NotificationHelper.showNotification(
                        context = appCtx,
                        notificationId = 8000 + (abs(key.hashCode()) % 1000),
                        title = "GOL! ${match.home.shortName} $hScore - $aScore ${match.away.shortName}",
                        message = "$scorerSide mencetak gol ($minute) • ${match.leagueName}",
                        channelId = NotificationHelper.CHANNEL_SPORTS
                    )
                }
            }
        }

        if (changed) editor.apply()
    }
}
