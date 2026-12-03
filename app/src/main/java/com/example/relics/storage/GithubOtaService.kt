package com.example.relics.storage

import android.content.Context
import com.example.relics.model.EventCategory
import com.example.relics.model.EventGoalKind
import com.example.relics.model.LevelGoal
import com.example.relics.model.LiveEvent
import com.example.relics.model.MilestoneReward
import com.example.relics.model.OtaConstants
import com.example.relics.model.OtaSourceLabel
import com.example.relics.model.PowerUpType
import com.example.relics.model.RemoteAppUpdate
import com.example.relics.model.RemoteChapterMeta
import com.example.relics.model.RemoteConfigOverride
import com.example.relics.model.RemoteLevelSpec
import com.example.relics.model.RemoteLiveContentPayload
import com.example.relics.model.RemoteObstaclePreset
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL

data class OtaFetchResult(
    val payload: RemoteLiveContentPayload,
    val source: OtaSourceLabel
)

class GithubOtaService(
    private val context: Context,
    private val prefs: LocalPreferencesRepository
) {
    private val validPowerUpNames = setOf("NONE", "ROYAL_HAMMER", "SIEGE_BOMB", "LIGHTNING_SWORD", "KINGS_SEAL")

    fun parseAndSanitize(rawJson: String): RemoteLiveContentPayload? {
        val parsed = runCatching {
            prefs.json.decodeFromString<RemoteLiveContentPayload>(rawJson)
        }.getOrNull() ?: return null
        return sanitizePayload(parsed)
    }

    private fun sanitizePayload(raw: RemoteLiveContentPayload): RemoteLiveContentPayload {
        val cleanUpdate = raw.appUpdate?.let { au ->
            if (au.latestVersion.isBlank()) null
            else RemoteAppUpdate(
                latestVersion = au.latestVersion.trim().take(24),
                minRequiredVersion = au.minRequiredVersion?.trim()?.take(24),
                forceUpdate = au.forceUpdate == true,
                titleAr = au.titleAr?.take(80),
                titleEn = au.titleEn?.take(80),
                notesAr = au.notesAr?.take(320),
                notesEn = au.notesEn?.take(320),
                downloadUrl = au.downloadUrl?.takeIf {
                    it.startsWith("http://", true) || it.startsWith("https://", true)
                }?.take(300)
            )
        }

        val cleanConfig = raw.liveConfigOverride?.let { cfg ->
            RemoteConfigOverride(
                guestMaxLevel = cfg.guestMaxLevel?.coerceIn(1, 1000),
                globalCoinMultiplier = cfg.globalCoinMultiplier?.coerceIn(1, 5),
                announcementAr = cfg.announcementAr?.take(180),
                announcementEn = cfg.announcementEn?.take(180),
                seasonTitleAr = cfg.seasonTitleAr?.take(80),
                seasonTitleEn = cfg.seasonTitleEn?.take(80),
                maintenanceMode = cfg.maintenanceMode
            )
        }

        val cleanChapters = raw.chapters.mapNotNull { ch ->
            if (ch.chapter !in 1..50 || (ch.nameAr.isBlank() && ch.nameEn.isBlank())) null
            else RemoteChapterMeta(
                chapter = ch.chapter,
                nameAr = ch.nameAr.ifBlank { ch.nameEn }.take(80),
                nameEn = ch.nameEn.ifBlank { ch.nameAr }.take(80)
            )
        }

        val cleanLevels = raw.levels.mapNotNull { lv ->
            if (lv.number !in 1..1000) null
            else {
                val safeGoals = lv.goals?.mapNotNull { g ->
                    if (g.pieceType == null && g.obstacleKind == null) null
                    else LevelGoal(g.pieceType, g.obstacleKind, g.targetCount.coerceIn(1, 999999))
                }?.take(4)?.takeIf { it.isNotEmpty() }

                val safeThresholds = lv.starThresholds?.takeIf { it.size >= 3 }?.let { st ->
                    val s1 = st[0].coerceIn(500, 500_000)
                    val s2 = st[1].coerceIn(s1 + 500, 750_000)
                    val s3 = st[2].coerceIn(s2 + 500, 1_000_000)
                    listOf(s1, s2, s3)
                }

                RemoteLevelSpec(
                    number = lv.number,
                    chapter = lv.chapter.coerceIn(1, 50),
                    nameAr = lv.nameAr?.take(80),
                    nameEn = lv.nameEn?.take(80),
                    rows = (lv.rows ?: 9).coerceIn(6, 9),
                    cols = (lv.cols ?: 9).coerceIn(6, 9),
                    shapeKind = lv.shapeKind,
                    gravityDirection = lv.gravityDirection,
                    moves = (lv.moves ?: 26).coerceIn(10, 60),
                    timeLimitSeconds = lv.timeLimitSeconds?.coerceIn(30, 300)
                        ?: if (lv.nightmareScenario != null) 125 else null,
                    nightmareScenario = lv.nightmareScenario,
                    coinReward = (lv.coinReward ?: 450).coerceIn(50, 10_000),
                    startingSpecials = (lv.startingSpecials ?: 0).coerceIn(0, 6),
                    isTreasureRush = lv.isTreasureRush == true,
                    isBossStage = lv.isBossStage == true,
                    obstaclePreset = lv.obstaclePreset ?: RemoteObstaclePreset.ICE_AND_LOCKS,
                    obstacleCount = (lv.obstacleCount ?: 10).coerceIn(0, 24),
                    goals = safeGoals,
                    starThresholds = safeThresholds
                )
            }
        }

        val cleanEvents = raw.events.mapIndexedNotNull { idx, ev ->
            val tAr = ev.titleAr.trim().take(80)
            val tEn = ev.titleEn.trim().take(80)
            if (tAr.isBlank() && tEn.isBlank()) null
            else LiveEvent(
                id = ev.id.trim().ifBlank { "gh_evt_${idx + 1}" }.take(80),
                titleAr = tAr.ifBlank { tEn },
                titleEn = tEn.ifBlank { tAr },
                descriptionAr = ev.descriptionAr.take(200),
                descriptionEn = ev.descriptionEn.take(200),
                category = EventCategory.safeParse(ev.category).name,
                goalKind = EventGoalKind.safeParse(ev.goalKind).name,
                targetCount = ev.targetCount.coerceIn(1, 100_000),
                rewardCoins = ev.rewardCoins.coerceIn(0, 100_000),
                rewardPowerUp = if (ev.rewardPowerUp in validPowerUpNames) ev.rewardPowerUp else "ROYAL_HAMMER",
                activeFlag = ev.activeFlag,
                scheduleLabel = ev.scheduleLabel.ifBlank { "GITHUB LIVE" }.take(60)
            )
        }

        val cleanMilestones = raw.milestoneRewards.mapNotNull { ms ->
            if (ms.level !in 5..1000) null
            else MilestoneReward(
                level = ms.level,
                coins = ms.coins.coerceIn(50, 50_000),
                powerUps = ms.powerUps.mapValues { (_, v) -> v.coerceIn(1, 10) },
                titleAr = ms.titleAr.ifBlank { "كنز المرحلة ${ms.level}" }.take(80),
                titleEn = ms.titleEn.ifBlank { "Level ${ms.level} Vault" }.take(80)
            )
        }

        return RemoteLiveContentPayload(
            schemaVersion = raw.schemaVersion.coerceIn(1, 10),
            contentRevision = raw.contentRevision.coerceAtLeast(1),
            updatedAtIso = raw.updatedAtIso?.take(40),
            appUpdate = cleanUpdate,
            liveConfigOverride = cleanConfig,
            chapters = cleanChapters,
            levels = cleanLevels,
            events = cleanEvents,
            milestoneRewards = cleanMilestones
        )
    }

    suspend fun fetchLiveContent(preferredUrl: String): OtaFetchResult = withContext(Dispatchers.IO) {
        val cleanUrl = preferredUrl.trim().ifBlank { OtaConstants.DEFAULT_GITHUB_OTA_URL }
        var lastError: Throwable? = null

        runCatching {
            val raw = downloadJsonString(cleanUrl, timeoutMs = 7500)
            val parsed = parseAndSanitize(raw) ?: error("Invalid remote live-content JSON")
            prefs.saveCachedOtaPayload(parsed)
            return@withContext OtaFetchResult(parsed, OtaSourceLabel.GITHUB)
        }.onFailure { lastError = it }

        // Fallback to bundled assets/live-content.json
        runCatching {
            val bundledRaw = context.assets.open("live-content.json").bufferedReader().use { it.readText() }
            val parsed = parseAndSanitize(bundledRaw) ?: error("Invalid bundled live-content.json")
            prefs.saveCachedOtaPayload(parsed)
            return@withContext OtaFetchResult(parsed, OtaSourceLabel.BUNDLED)
        }.onFailure { if (lastError == null) lastError = it }

        throw lastError ?: IllegalStateException("Failed to sync live content")
    }

    private fun downloadJsonString(urlString: String, timeoutMs: Int): String {
        val sep = if ('?' in urlString) "&" else "?"
        val busted = "$urlString${sep}_cb=${System.currentTimeMillis() / 15000L}"
        val conn = (URL(busted).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = timeoutMs
            readTimeout = timeoutMs
            useCaches = false
            setRequestProperty("Accept", "application/json")
        }
        try {
            val code = conn.responseCode
            if (code !in 200..299) throw IllegalStateException("HTTP $code")
            return BufferedReader(InputStreamReader(conn.inputStream)).use { it.readText() }
        } finally {
            conn.disconnect()
        }
    }
}
