package com.example.relics.storage

import android.content.Context
import com.example.relics.model.EditableLevelSpec
import com.example.relics.model.EventCategory
import com.example.relics.model.EventGoalKind
import com.example.relics.model.EventUiHeroArtwork
import com.example.relics.model.EventUiIconPreset
import com.example.relics.model.FeaturedCampaignCardBlock
import com.example.relics.model.FeaturedCampaignSpec
import com.example.relics.model.FeaturedCampaignTier
import com.example.relics.model.GameLanguage
import com.example.relics.model.LevelGoal
import com.example.relics.model.LiveEvent
import com.example.relics.model.MilestoneReward
import com.example.relics.model.OtaConstants
import com.example.relics.model.OtaDiffSummary
import com.example.relics.model.OtaPatchMode
import com.example.relics.model.OtaSourceLabel
import com.example.relics.model.PendingOtaUpdate
import com.example.relics.model.RemoteAppUpdate
import com.example.relics.model.RemoteChapterMeta
import com.example.relics.model.RemoteConfigOverride
import com.example.relics.model.RemoteLevelSpec
import com.example.relics.model.RemoteLiveContentPayload
import com.example.relics.model.RemoteObstaclePreset
import com.example.relics.model.StagedInternalUpdate
import android.util.Base64
import com.example.relics.model.GithubPublishConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

data class OtaFetchResult(
    val payload: RemoteLiveContentPayload,
    val source: OtaSourceLabel
)

sealed interface OtaCheckResult {
    data class UpToDate(val eTag: String?) : OtaCheckResult
    data class UpdateAvailable(val pending: PendingOtaUpdate) : OtaCheckResult
}

sealed interface InternalUpdateParseResult {
    data class Success(val staged: StagedInternalUpdate) : InternalUpdateParseResult
    data class Failure(val reasonAr: String, val reasonEn: String) : InternalUpdateParseResult
}

class GithubOtaService(
    private val context: Context,
    private val prefs: LocalPreferencesRepository
) {
    private val validPowerUpNames = setOf("NONE", "ROYAL_HAMMER", "SIEGE_BOMB", "LIGHTNING_SWORD", "KINGS_SEAL")

    fun loadBundledPayload(): RemoteLiveContentPayload? = runCatching {
        val bundledRaw = context.assets.open("live-content.json").bufferedReader().use { it.readText() }
        parseAndSanitize(bundledRaw)
    }.getOrNull()

    fun parseAndSanitize(rawJson: String): RemoteLiveContentPayload? {
        val parsed = runCatching {
            prefs.json.decodeFromString<RemoteLiveContentPayload>(rawJson)
        }.getOrNull() ?: return null
        return sanitizePayload(parsed)
    }

    private fun sanitizeHexColor(raw: String?, fallback: String): String {
        val candidate = raw?.trim().orEmpty()
        return if (Regex("^#[0-9A-Fa-f]{6}([0-9A-Fa-f]{2})?$").matches(candidate)) candidate else fallback
    }

    private fun sanitizeFeaturedCampaign(raw: FeaturedCampaignSpec?): FeaturedCampaignSpec? {
        raw ?: return null
        val tAr = raw.titleAr.trim().take(80)
        val tEn = raw.titleEn.trim().take(80)
        if (tAr.isBlank() && tEn.isBlank()) return null

        val cleanTiers = raw.tiers.mapIndexedNotNull { idx, tier ->
            val tierAr = tier.titleAr.trim().take(80)
            val tierEn = tier.titleEn.trim().take(80)
            if (tierAr.isBlank() && tierEn.isBlank()) null
            else FeaturedCampaignTier(
                id = tier.id.trim().ifBlank { "tier_${idx + 1}" }.take(60),
                titleAr = tierAr.ifBlank { tierEn },
                titleEn = tierEn.ifBlank { tierAr },
                goalKind = EventGoalKind.safeParse(tier.goalKind).name,
                targetCount = tier.targetCount.coerceIn(1, 100_000),
                rewardCoins = tier.rewardCoins.coerceIn(0, 100_000),
                rewardPowerUp = if (tier.rewardPowerUp in validPowerUpNames) tier.rewardPowerUp else "ROYAL_HAMMER",
                rewardPowerUpCount = tier.rewardPowerUpCount.coerceIn(1, 10),
                highlightBadgeAr = tier.highlightBadgeAr?.trim()?.take(40)?.ifBlank { null },
                highlightBadgeEn = tier.highlightBadgeEn?.trim()?.take(40)?.ifBlank { null }
            )
        }.take(16)

        val cleanCards = raw.cards.mapNotNull { card ->
            val cTitleAr = card.titleAr.trim().take(80)
            val cTitleEn = card.titleEn.trim().take(80)
            if (cTitleAr.isBlank() && cTitleEn.isBlank()) null
            else FeaturedCampaignCardBlock(
                titleAr = cTitleAr.ifBlank { cTitleEn },
                titleEn = cTitleEn.ifBlank { cTitleAr },
                bodyAr = card.bodyAr.trim().ifBlank { card.bodyEn.trim() }.take(300),
                bodyEn = card.bodyEn.trim().ifBlank { card.bodyAr.trim() }.take(300),
                badgeAr = card.badgeAr?.trim()?.take(40)?.ifBlank { null },
                badgeEn = card.badgeEn?.trim()?.take(40)?.ifBlank { null }
            )
        }.take(10)

        return FeaturedCampaignSpec(
            id = raw.id.trim().ifBlank { "featured_event" }.take(64),
            active = raw.active,
            badgeAr = raw.badgeAr.trim().ifBlank { "حدث موسمي كبير" }.take(50),
            badgeEn = raw.badgeEn.trim().ifBlank { "Major Seasonal Event" }.take(50),
            titleAr = tAr.ifBlank { tEn },
            titleEn = tEn.ifBlank { tAr },
            subtitleAr = raw.subtitleAr.trim().ifBlank { raw.subtitleEn.trim() }.take(140),
            subtitleEn = raw.subtitleEn.trim().ifBlank { raw.subtitleAr.trim() }.take(140),
            storyAr = raw.storyAr.trim().ifBlank { raw.storyEn.trim() }.take(400),
            storyEn = raw.storyEn.trim().ifBlank { raw.storyAr.trim() }.take(400),
            scheduleLabelAr = raw.scheduleLabelAr.trim().ifBlank { raw.scheduleLabelEn.trim() }.take(80),
            scheduleLabelEn = raw.scheduleLabelEn.trim().ifBlank { raw.scheduleLabelAr.trim() }.take(80),
            ctaLabelAr = raw.ctaLabelAr.trim().ifBlank { "دخول الحدث الكبير" }.take(45),
            ctaLabelEn = raw.ctaLabelEn.trim().ifBlank { "Enter Major Event" }.take(45),
            accentColorHex = sanitizeHexColor(raw.accentColorHex, "#F2C14E"),
            secondaryColorHex = sanitizeHexColor(raw.secondaryColorHex, "#4CC9F0"),
            surfaceTintHex = sanitizeHexColor(raw.surfaceTintHex, "#142354"),
            iconPreset = raw.iconPreset,
            heroArtwork = raw.heroArtwork,
            heroImageUrl = raw.heroImageUrl?.trim()?.takeIf {
                it.startsWith("https://", ignoreCase = true)
            }?.take(400),
            featuredLevelNumbers = raw.featuredLevelNumbers.filter { it in 1..1000 }.distinct().take(24),
            tiers = cleanTiers,
            cards = cleanCards
        )
    }

    fun sanitizePayload(raw: RemoteLiveContentPayload): RemoteLiveContentPayload {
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

        val cleanEditableLevels = raw.editableLevels.mapNotNull { ed ->
            if (ed.number !in 1..9999) null
            else {
                val normalized = ed.copy(
                    cellMask = LevelValidator.resolveCellMask(ed),
                    updatedAtMs = if (ed.updatedAtMs > 0L) ed.updatedAtMs else System.currentTimeMillis()
                )
                if (LevelValidator.validate(normalized).isValid) normalized else null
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

        val singleCampaign = sanitizeFeaturedCampaign(raw.featuredCampaign)
        val cleanCampaignList = raw.featuredCampaigns.mapNotNull { sanitizeFeaturedCampaign(it) }
            .distinctBy { it.id }

        return RemoteLiveContentPayload(
            schemaVersion = raw.schemaVersion.coerceIn(1, 10),
            contentRevision = raw.contentRevision.coerceAtLeast(1),
            updatedAtIso = raw.updatedAtIso?.take(40),
            patchMode = raw.patchMode,
            appUpdate = cleanUpdate,
            liveConfigOverride = cleanConfig,
            featuredCampaign = singleCampaign,
            featuredCampaigns = cleanCampaignList,
            chapters = cleanChapters,
            levels = cleanLevels,
            editableLevels = cleanEditableLevels,
            events = cleanEvents,
            milestoneRewards = cleanMilestones
        )
    }

    fun computeDiff(
        current: RemoteLiveContentPayload?,
        incoming: RemoteLiveContentPayload,
        payloadBytes: Long
    ): OtaDiffSummary {
        val baseRemoteLevels = current?.levels?.associateBy { it.number }.orEmpty()
        val baseEditableLevels = current?.editableLevels?.associateBy { it.number }.orEmpty()
        val baseEvents = current?.events?.associateBy { it.id }.orEmpty()
        val baseChapters = current?.chapters?.associateBy { it.chapter }.orEmpty()
        val baseMilestones = current?.milestoneRewards?.associateBy { it.level }.orEmpty()

        val addedLevels = mutableListOf<Int>()
        val updatedLevels = mutableListOf<Int>()

        incoming.levels.forEach { lv ->
            val prev = baseRemoteLevels[lv.number]
            if (prev == null && !baseEditableLevels.containsKey(lv.number)) {
                addedLevels.add(lv.number)
            } else if (prev != lv) {
                updatedLevels.add(lv.number)
            }
        }
        incoming.editableLevels.forEach { ed ->
            val prev = baseEditableLevels[ed.number]
            if (prev == null && !baseRemoteLevels.containsKey(ed.number)) {
                if (ed.number !in addedLevels) addedLevels.add(ed.number)
            } else if (prev != ed) {
                if (ed.number !in updatedLevels) updatedLevels.add(ed.number)
            }
        }

        val addedEvents = mutableListOf<String>()
        val updatedEvents = mutableListOf<String>()
        incoming.events.forEach { ev ->
            val prev = baseEvents[ev.id]
            if (prev == null) addedEvents.add(ev.id)
            else if (prev != ev) updatedEvents.add(ev.id)
        }

        val addedChapters = incoming.chapters
            .filter { baseChapters[it.chapter] != it }
            .map { it.chapter }
            .sorted()

        val addedMilestones = incoming.milestoneRewards
            .filter { baseMilestones[it.level] != it }
            .map { it.level }
            .sorted()

        val baseCampaignsMap = linkedMapOf<String, FeaturedCampaignSpec>().apply {
            current?.featuredCampaign?.let { put(it.id, it) }
            current?.featuredCampaigns?.forEach { put(it.id, it) }
        }
        val incomingCampaignsList = buildList {
            incoming.featuredCampaign?.let { add(it) }
            addAll(incoming.featuredCampaigns)
        }.distinctBy { it.id }

        val addedCampaigns = mutableListOf<String>()
        val updatedCampaigns = mutableListOf<String>()
        incomingCampaignsList.forEach { camp ->
            val prev = baseCampaignsMap[camp.id]
            if (prev == null) addedCampaigns.add(camp.id)
            else if (prev != camp) updatedCampaigns.add(camp.id)
        }

        val hasConfigChanges = incoming.liveConfigOverride != null &&
            incoming.liveConfigOverride != current?.liveConfigOverride
        val hasFeaturedCampaignChange = addedCampaigns.isNotEmpty() || updatedCampaigns.isNotEmpty()

        return OtaDiffSummary(
            previousRevision = current?.contentRevision ?: 0,
            newRevision = incoming.contentRevision,
            addedLevelNumbers = addedLevels.sorted(),
            updatedLevelNumbers = updatedLevels.sorted(),
            addedEventIds = addedEvents,
            updatedEventIds = updatedEvents,
            addedChapters = addedChapters,
            addedMilestones = addedMilestones,
            hasConfigChanges = hasConfigChanges,
            hasFeaturedCampaignChange = hasFeaturedCampaignChange,
            addedCampaignIds = addedCampaigns,
            updatedCampaignIds = updatedCampaigns,
            payloadBytes = payloadBytes,
            isIncrementalPatch = incoming.patchMode == OtaPatchMode.INCREMENTAL
        )
    }

    fun mergePayloads(
        base: RemoteLiveContentPayload?,
        incoming: RemoteLiveContentPayload,
        forceIncrementalMerge: Boolean = (incoming.patchMode == OtaPatchMode.INCREMENTAL)
    ): RemoteLiveContentPayload {
        if (base == null || !forceIncrementalMerge) {
            return incoming.copy(patchMode = OtaPatchMode.FULL)
        }

        val mergedChapters = linkedMapOf<Int, RemoteChapterMeta>().apply {
            base.chapters.forEach { put(it.chapter, it) }
            incoming.chapters.forEach { put(it.chapter, it) }
        }
        val mergedRemoteLevels = linkedMapOf<Int, RemoteLevelSpec>().apply {
            base.levels.forEach { put(it.number, it) }
            incoming.levels.forEach { put(it.number, it) }
        }
        val mergedEditableLevels = linkedMapOf<Int, EditableLevelSpec>().apply {
            base.editableLevels.forEach { put(it.number, it) }
            incoming.editableLevels.forEach { put(it.number, it) }
        }
        val mergedEvents = linkedMapOf<String, LiveEvent>().apply {
            base.events.forEach { put(it.id, it) }
            incoming.events.forEach { put(it.id, it) }
        }
        val mergedMilestones = linkedMapOf<Int, MilestoneReward>().apply {
            base.milestoneRewards.forEach { put(it.level, it) }
            incoming.milestoneRewards.forEach { put(it.level, it) }
        }

        val mergedConfig = when {
            incoming.liveConfigOverride == null -> base.liveConfigOverride
            base.liveConfigOverride == null -> incoming.liveConfigOverride
            else -> RemoteConfigOverride(
                guestMaxLevel = incoming.liveConfigOverride.guestMaxLevel ?: base.liveConfigOverride.guestMaxLevel,
                globalCoinMultiplier = incoming.liveConfigOverride.globalCoinMultiplier ?: base.liveConfigOverride.globalCoinMultiplier,
                announcementAr = incoming.liveConfigOverride.announcementAr ?: base.liveConfigOverride.announcementAr,
                announcementEn = incoming.liveConfigOverride.announcementEn ?: base.liveConfigOverride.announcementEn,
                seasonTitleAr = incoming.liveConfigOverride.seasonTitleAr ?: base.liveConfigOverride.seasonTitleAr,
                seasonTitleEn = incoming.liveConfigOverride.seasonTitleEn ?: base.liveConfigOverride.seasonTitleEn,
                maintenanceMode = incoming.liveConfigOverride.maintenanceMode ?: base.liveConfigOverride.maintenanceMode
            )
        }

        val mergedCampaignsMap = linkedMapOf<String, FeaturedCampaignSpec>().apply {
            base.featuredCampaign?.let { put(it.id, it) }
            base.featuredCampaigns.forEach { put(it.id, it) }
            incoming.featuredCampaign?.let { put(it.id, it) }
            incoming.featuredCampaigns.forEach { put(it.id, it) }
        }
        val primaryCampaign = incoming.featuredCampaign
            ?: incoming.featuredCampaigns.firstOrNull()
            ?: base.featuredCampaign

        return RemoteLiveContentPayload(
            schemaVersion = maxOf(base.schemaVersion, incoming.schemaVersion),
            contentRevision = maxOf(incoming.contentRevision, base.contentRevision + 1),
            updatedAtIso = incoming.updatedAtIso ?: base.updatedAtIso,
            patchMode = OtaPatchMode.FULL,
            appUpdate = incoming.appUpdate ?: base.appUpdate,
            liveConfigOverride = mergedConfig,
            featuredCampaign = primaryCampaign,
            featuredCampaigns = mergedCampaignsMap.values.toList(),
            chapters = mergedChapters.values.sortedBy { it.chapter },
            levels = mergedRemoteLevels.values.sortedBy { it.number },
            editableLevels = mergedEditableLevels.values.sortedBy { it.number },
            events = mergedEvents.values.toList(),
            milestoneRewards = mergedMilestones.values.sortedBy { it.level }
        )
    }

    fun parseInternalUpdateFile(
        rawJson: String,
        currentPayload: RemoteLiveContentPayload?,
        fileName: String,
        fileSizeBytes: Long?
    ): InternalUpdateParseResult {
        val trimmed = rawJson.trim()
        if (trimmed.isEmpty()) {
            return InternalUpdateParseResult.Failure(
                reasonAr = "ملف التحديث فارغ.",
                reasonEn = "Update file is empty."
            )
        }

        val byteCount = fileSizeBytes ?: trimmed.toByteArray(Charsets.UTF_8).size.toLong()
        val warnings = mutableListOf<String>()

        // 1. Try RemoteLiveContentPayload (full or INCREMENTAL patch)
        val asPayload = runCatching { prefs.json.decodeFromString<RemoteLiveContentPayload>(trimmed) }.getOrNull()
        if (asPayload != null && (
                asPayload.levels.isNotEmpty() ||
                    asPayload.editableLevels.isNotEmpty() ||
                    asPayload.events.isNotEmpty() ||
                    asPayload.chapters.isNotEmpty() ||
                    asPayload.milestoneRewards.isNotEmpty() ||
                    asPayload.liveConfigOverride != null ||
                    asPayload.featuredCampaign != null ||
                    asPayload.featuredCampaigns.isNotEmpty() ||
                    asPayload.appUpdate != null
                )
        ) {
            asPayload.editableLevels.forEach { ed ->
                val v = LevelValidator.validate(ed)
                if (!v.isValid) {
                    return InternalUpdateParseResult.Failure(
                        reasonAr = "خطأ في المرحلة #${ed.number}: ${v.errorsAr.firstOrNull().orEmpty()}",
                        reasonEn = "Invalid level #${ed.number}: ${v.errorsEn.firstOrNull().orEmpty()}"
                    )
                }
                warnings.addAll(v.warningsAr)
            }
            val sanitized = sanitizePayload(asPayload)
            val diff = computeDiff(currentPayload, sanitized, byteCount)
            return InternalUpdateParseResult.Success(
                StagedInternalUpdate(
                    fileName = fileName,
                    fileSizeBytes = byteCount,
                    incomingPayload = sanitized,
                    diff = diff,
                    warnings = warnings.distinct()
                )
            )
        }

        // 2. Try List<EditableLevelSpec>
        val asLevelList = runCatching { prefs.json.decodeFromString<List<EditableLevelSpec>>(trimmed) }.getOrNull()
        if (asLevelList != null && asLevelList.isNotEmpty()) {
            val bad = asLevelList.map { it to LevelValidator.validate(it) }.firstOrNull { !it.second.isValid }
            if (bad != null) {
                return InternalUpdateParseResult.Failure(
                    reasonAr = "خطأ في المرحلة #${bad.first.number}: ${bad.second.errorsAr.firstOrNull().orEmpty()}",
                    reasonEn = "Invalid level #${bad.first.number}: ${bad.second.errorsEn.firstOrNull().orEmpty()}"
                )
            }
            val wrapped = sanitizePayload(
                RemoteLiveContentPayload(
                    contentRevision = (currentPayload?.contentRevision ?: 1) + 1,
                    patchMode = OtaPatchMode.INCREMENTAL,
                    editableLevels = asLevelList
                )
            )
            val diff = computeDiff(currentPayload, wrapped, byteCount)
            return InternalUpdateParseResult.Success(
                StagedInternalUpdate(
                    fileName = fileName,
                    fileSizeBytes = byteCount,
                    incomingPayload = wrapped,
                    diff = diff
                )
            )
        }

        // 3. Try single EditableLevelSpec
        val asSingleLevel = runCatching { prefs.json.decodeFromString<EditableLevelSpec>(trimmed) }.getOrNull()
        if (asSingleLevel != null && asSingleLevel.number >= 1) {
            val validation = LevelValidator.validate(asSingleLevel)
            if (!validation.isValid) {
                return InternalUpdateParseResult.Failure(
                    reasonAr = "فشل التحقق للمرحلة #${asSingleLevel.number}: ${validation.errorsAr.firstOrNull().orEmpty()}",
                    reasonEn = "Level #${asSingleLevel.number} failed validation: ${validation.errorsEn.firstOrNull().orEmpty()}"
                )
            }
            val wrapped = sanitizePayload(
                RemoteLiveContentPayload(
                    contentRevision = (currentPayload?.contentRevision ?: 1) + 1,
                    patchMode = OtaPatchMode.INCREMENTAL,
                    editableLevels = listOf(asSingleLevel)
                )
            )
            val diff = computeDiff(currentPayload, wrapped, byteCount)
            return InternalUpdateParseResult.Success(
                StagedInternalUpdate(
                    fileName = fileName,
                    fileSizeBytes = byteCount,
                    incomingPayload = wrapped,
                    diff = diff,
                    warnings = validation.warningsAr
                )
            )
        }

        // 4. Try standalone FeaturedCampaignSpec (Major Event UI screen JSON)
        val asCampaign = runCatching { prefs.json.decodeFromString<FeaturedCampaignSpec>(trimmed) }.getOrNull()
        if (asCampaign != null && (asCampaign.titleAr.isNotBlank() || asCampaign.titleEn.isNotBlank())) {
            val wrapped = sanitizePayload(
                RemoteLiveContentPayload(
                    contentRevision = (currentPayload?.contentRevision ?: 1) + 1,
                    patchMode = OtaPatchMode.INCREMENTAL,
                    featuredCampaign = asCampaign,
                    featuredCampaigns = listOf(asCampaign)
                )
            )
            if (wrapped.featuredCampaign != null) {
                val diff = computeDiff(currentPayload, wrapped, byteCount)
                return InternalUpdateParseResult.Success(
                    StagedInternalUpdate(
                        fileName = fileName,
                        fileSizeBytes = byteCount,
                        incomingPayload = wrapped,
                        diff = diff
                    )
                )
            }
        }

        // 5. Try List<FeaturedCampaignSpec>
        val asCampaignList = runCatching { prefs.json.decodeFromString<List<FeaturedCampaignSpec>>(trimmed) }.getOrNull()
        if (asCampaignList != null && asCampaignList.isNotEmpty()) {
            val wrapped = sanitizePayload(
                RemoteLiveContentPayload(
                    contentRevision = (currentPayload?.contentRevision ?: 1) + 1,
                    patchMode = OtaPatchMode.INCREMENTAL,
                    featuredCampaign = asCampaignList.firstOrNull(),
                    featuredCampaigns = asCampaignList
                )
            )
            if (wrapped.featuredCampaigns.isNotEmpty()) {
                val diff = computeDiff(currentPayload, wrapped, byteCount)
                return InternalUpdateParseResult.Success(
                    StagedInternalUpdate(
                        fileName = fileName,
                        fileSizeBytes = byteCount,
                        incomingPayload = wrapped,
                        diff = diff
                    )
                )
            }
        }

        return InternalUpdateParseResult.Failure(
            reasonAr = "صيغة ملف التحديث JSON غير مدعومة (استخدم live-content.json أو ملف واجهة حدث كبير أو مرحلة).",
            reasonEn = "Unsupported JSON update format (expected live-content.json, FeaturedCampaignSpec, or EditableLevelSpec)."
        )
    }

    suspend fun checkRemoteFeedForUpdate(
        preferredUrl: String,
        currentPayload: RemoteLiveContentPayload?,
        lastETag: String?
    ): OtaCheckResult = withContext(Dispatchers.IO) {
        val cleanUrl = preferredUrl.trim().ifBlank { OtaConstants.DEFAULT_GITHUB_OTA_URL }
        val response = downloadJsonConditional(cleanUrl, timeoutMs = 7500, ifNoneMatch = lastETag)
        if (response.notModified) {
            return@withContext OtaCheckResult.UpToDate(response.eTag ?: lastETag)
        }
        val parsed = parseAndSanitize(response.body) ?: error("Invalid remote live-content JSON")
        val diff = computeDiff(currentPayload, parsed, response.byteCount)
        val merged = mergePayloads(currentPayload, parsed)

        val currentRev = currentPayload?.contentRevision ?: 0
        val hasNewContent = parsed.contentRevision > currentRev || diff.totalChangedItems > 0

        if (!hasNewContent) {
            OtaCheckResult.UpToDate(response.eTag)
        } else {
            OtaCheckResult.UpdateAvailable(
                PendingOtaUpdate(
                    incomingPayload = parsed,
                    mergedPayload = merged,
                    source = OtaSourceLabel.GITHUB,
                    diff = diff,
                    eTag = response.eTag
                )
            )
        }
    }

    suspend fun fetchLiveContent(preferredUrl: String): OtaFetchResult = withContext(Dispatchers.IO) {
        val cleanUrl = preferredUrl.trim().ifBlank { OtaConstants.DEFAULT_GITHUB_OTA_URL }
        var lastError: Throwable? = null

        runCatching {
            val response = downloadJsonConditional(cleanUrl, timeoutMs = 7500, ifNoneMatch = null)
            val parsed = parseAndSanitize(response.body) ?: error("Invalid remote live-content JSON")
            prefs.saveCachedOtaPayload(parsed)
            response.eTag?.let { prefs.saveOtaEtag(it) }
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

    private data class ConditionalDownload(
        val notModified: Boolean,
        val body: String,
        val eTag: String?,
        val byteCount: Long
    )

    private fun downloadJsonConditional(
        urlString: String,
        timeoutMs: Int,
        ifNoneMatch: String?
    ): ConditionalDownload {
        val sep = if ('?' in urlString) "&" else "?"
        val busted = "$urlString${sep}_cb=${System.currentTimeMillis() / 15000L}"
        val conn = (URL(busted).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = timeoutMs
            readTimeout = timeoutMs
            useCaches = false
            setRequestProperty("Accept", "application/json")
            if (!ifNoneMatch.isNullOrBlank()) {
                setRequestProperty("If-None-Match", ifNoneMatch)
            }
        }
        try {
            val code = conn.responseCode
            val eTag = conn.getHeaderField("ETag")
            if (code == HttpURLConnection.HTTP_NOT_MODIFIED) {
                return ConditionalDownload(notModified = true, body = "", eTag = eTag, byteCount = 0L)
            }
            if (code !in 200..299) throw IllegalStateException("HTTP $code")
            val text = BufferedReader(InputStreamReader(conn.inputStream)).use { it.readText() }
            return ConditionalDownload(
                notModified = false,
                body = text,
                eTag = eTag,
                byteCount = text.toByteArray(Charsets.UTF_8).size.toLong()
            )
        } finally {
            conn.disconnect()
        }
    }

    suspend fun publishLiveContentToGithub(
        pat: String,
        payload: RemoteLiveContentPayload,
        commitMessage: String,
        config: GithubPublishConfig = GithubPublishConfig()
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val cleanPat = pat.trim()
            require(cleanPat.isNotEmpty()) { "GitHub Personal Access Token is required" }
            val owner = config.owner.trim().ifBlank { OtaConstants.DEFAULT_GITHUB_OWNER }
            val repo = config.repo.trim().ifBlank { OtaConstants.DEFAULT_GITHUB_REPO }
            val branch = config.branch.trim().ifBlank { OtaConstants.DEFAULT_GITHUB_BRANCH }
            val path = config.path.trim().trimStart('/').ifBlank { OtaConstants.DEFAULT_GITHUB_PATH }

            val apiBase = "https://api.github.com/repos/$owner/$repo/contents/$path"
            var currentSha: String? = null
            val getConn = (URL("$apiBase?ref=$branch").openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 10_000
                readTimeout = 10_000
                setRequestProperty("Authorization", "Bearer $cleanPat")
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("X-GitHub-Api-Version", "2022-11-28")
                setRequestProperty("User-Agent", "RelicsOfTheKingdom-Admin")
            }
            try {
                val getCode = getConn.responseCode
                if (getCode in 200..299) {
                    val getBody = BufferedReader(InputStreamReader(getConn.inputStream)).use { it.readText() }
                    currentSha = JSONObject(getBody).optString("sha").takeIf { it.isNotBlank() }
                } else if (getCode != 404) {
                    val errText = getConn.errorStream?.let { BufferedReader(InputStreamReader(it)).use { r -> r.readText() } }.orEmpty()
                    error("GitHub GET HTTP $getCode: ${errText.take(180)}")
                }
            } finally {
                getConn.disconnect()
            }

            val sanitized = sanitizePayload(payload).copy(
                patchMode = OtaPatchMode.FULL,
                updatedAtIso = java.time.Instant.now().toString()
            )
            val prettyJson = kotlinx.serialization.json.Json {
                prettyPrint = true
                encodeDefaults = true
                ignoreUnknownKeys = true
            }.encodeToString(sanitized)
            val encodedBase64 = Base64.encodeToString(prettyJson.toByteArray(Charsets.UTF_8), Base64.NO_WRAP)

            val putPayload = JSONObject().apply {
                put("message", commitMessage.trim().ifBlank { "Update live content rev #${sanitized.contentRevision}" })
                put("content", encodedBase64)
                put("branch", branch)
                if (!currentSha.isNullOrBlank()) {
                    put("sha", currentSha)
                }
            }.toString()

            val putConn = (URL(apiBase).openConnection() as HttpURLConnection).apply {
                requestMethod = "PUT"
                connectTimeout = 12_000
                readTimeout = 12_000
                doOutput = true
                setRequestProperty("Authorization", "Bearer $cleanPat")
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("Content-Type", "application/json; charset=utf-8")
                setRequestProperty("X-GitHub-Api-Version", "2022-11-28")
                setRequestProperty("User-Agent", "RelicsOfTheKingdom-Admin")
            }
            try {
                OutputStreamWriter(putConn.outputStream, Charsets.UTF_8).use { writer ->
                    writer.write(putPayload)
                    writer.flush()
                }
                val putCode = putConn.responseCode
                if (putCode !in 200..299) {
                    val errText = putConn.errorStream?.let { BufferedReader(InputStreamReader(it)).use { r -> r.readText() } }.orEmpty()
                    error("GitHub PUT HTTP $putCode: ${errText.take(200)}")
                }
                val respText = BufferedReader(InputStreamReader(putConn.inputStream)).use { it.readText() }
                val commitSha = JSONObject(respText).optJSONObject("commit")?.optString("sha")?.take(7).orEmpty()
                prefs.saveCachedOtaPayload(sanitized)
                prefs.saveOtaEtag(null)
                "Rev #${sanitized.contentRevision} committed ($commitSha)"
            } finally {
                putConn.disconnect()
            }
        }
    }

    companion object {
        fun buildAiUpdatePromptTemplate(language: GameLanguage, nextRevision: Int): String {
            val header = if (language == GameLanguage.AR) {
                """
                أنشئ لي ملف تحديث JSON صالح للعبة Relics of the Kingdom بصيغة INCREMENTAL لإضافته مباشرة عبر خيار (ملف تحديث داخلي) أو رفعه إلى public/live-content.json.
                المحتوى المطلوب: [اكتب هنا ما تريده مثل: واجهة حدث صيد التنين + 3 مراحل جديدة 201..203 + جوائز]
                التزم تماماً بهذه البنية والأسماء (لا تضف تعليقات داخل JSON):
                """.trimIndent()
            } else {
                """
                Generate a valid INCREMENTAL JSON update file for Relics of the Kingdom ready for Internal Update File import or public/live-content.json.
                Requested content: [Describe your major event UI / levels / rewards here]
                Follow this exact JSON schema (no comments inside JSON):
                """.trimIndent()
            }

            val templateJson = """
{
  "schemaVersion": 1,
  "contentRevision": $nextRevision,
  "patchMode": "INCREMENTAL",
  "featuredCampaigns": [
    {
      "id": "dragon_festival_s1",
      "active": true,
      "badgeAr": "حدث موسمي كبير",
      "badgeEn": "Major Seasonal Event",
      "titleAr": "مهرجان التنين الذهبي",
      "titleEn": "Golden Dragon Festival",
      "subtitleAr": "اكسر الجواهر واحصل على كنوز التنين الحصرية",
      "subtitleEn": "Match royal relics to unlock Dragon vaults",
      "storyAr": "استيقظ التنين الحارس فوق القلعة السماوية حاملاً صناديق نادرة.",
      "storyEn": "The Celestial Dragon awakens above the keep bearing rare treasure vaults.",
      "scheduleLabelAr": "متاح هذا الأسبوع",
      "scheduleLabelEn": "Live This Week",
      "ctaLabelAr": "دخول الحدث الكبير",
      "ctaLabelEn": "Enter Major Event",
      "accentColorHex": "#F2C14E",
      "secondaryColorHex": "#4CC9F0",
      "surfaceTintHex": "#142354",
      "iconPreset": "DRAGON",
      "heroArtwork": "DRAGON_WARDEN",
      "heroImageUrl": null,
      "featuredLevelNumbers": [201, 202],
      "tiers": [
        {
          "id": "tier_1",
          "titleAr": "الفوز بـ 3 مراحل",
          "titleEn": "Win 3 Stages",
          "goalKind": "WIN_LEVELS",
          "targetCount": 3,
          "rewardCoins": 500,
          "rewardPowerUp": "ROYAL_HAMMER",
          "rewardPowerUpCount": 1,
          "highlightBadgeAr": "المكافأة 1",
          "highlightBadgeEn": "Tier 1"
        }
      ],
      "cards": [
        {
          "titleAr": "قواعد الحدث",
          "titleEn": "Event Rules",
          "bodyAr": "كل فوز يحتسب تلقائياً في مسار الجوائز أعلاه.",
          "bodyEn": "Every victory automatically advances the reward track above.",
          "badgeAr": "ميزة جديدة",
          "badgeEn": "New Feature"
        }
      ]
    }
  ],
  "levels": [
    {
      "number": 201,
      "chapter": 11,
      "nameAr": "بوابة التنين",
      "nameEn": "Dragon Gate",
      "moves": 25,
      "obstaclePreset": "MONSTERS_AND_FIRE",
      "obstacleCount": 12,
      "coinReward": 700,
      "isBossStage": true
    }
  ],
  "events": [
    {
      "id": "evt_dragon_1",
      "titleAr": "تحدي 500 جوهرة",
      "titleEn": "Match 500 Gems",
      "descriptionAr": "اجمع 500 جوهرة خلال الحدث",
      "descriptionEn": "Match 500 gems during the festival",
      "category": "SEASONAL",
      "goalKind": "MATCH_PIECES",
      "targetCount": 500,
      "rewardCoins": 600,
      "rewardPowerUp": "SIEGE_BOMB",
      "activeFlag": true
    }
  ]
}
            """.trimIndent()
            return "$header\n\n$templateJson"
        }
    }
}
