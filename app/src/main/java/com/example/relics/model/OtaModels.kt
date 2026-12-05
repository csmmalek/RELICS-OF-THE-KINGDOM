package com.example.relics.model

import androidx.compose.runtime.Immutable
import kotlinx.serialization.Serializable

object OtaConstants {
    const val DEFAULT_GITHUB_OWNER = "csmmalek"
    const val DEFAULT_GITHUB_REPO = "RELICS-OF-THE-KINGDOM"
    const val DEFAULT_GITHUB_BRANCH = "main"
    const val DEFAULT_GITHUB_PATH = "public/live-content.json"
    const val DEFAULT_GITHUB_OTA_URL =
        "https://raw.githubusercontent.com/$DEFAULT_GITHUB_OWNER/$DEFAULT_GITHUB_REPO/$DEFAULT_GITHUB_BRANCH/$DEFAULT_GITHUB_PATH"
}

@Serializable
@Immutable
data class GithubPublishConfig(
    val owner: String = OtaConstants.DEFAULT_GITHUB_OWNER,
    val repo: String = OtaConstants.DEFAULT_GITHUB_REPO,
    val branch: String = OtaConstants.DEFAULT_GITHUB_BRANCH,
    val path: String = OtaConstants.DEFAULT_GITHUB_PATH
)

@Serializable
@Immutable
data class RemoteChapterMeta(
    val chapter: Int,
    val nameAr: String,
    val nameEn: String
)

@Serializable
enum class RemoteObstaclePreset {
    NONE,
    ICE,
    CRATES,
    LOCKS,
    ICE_AND_LOCKS,
    STONES_AND_SEALS,
    MONSTERS_AND_FIRE,
    WATER_AND_CHESTS,
    HAZARD_GAUNTLET;

    companion object {
        fun safeParse(raw: String?): RemoteObstaclePreset =
            entries.firstOrNull { it.name == raw } ?: ICE_AND_LOCKS
    }
}

@Serializable
@Immutable
data class RemoteLevelSpec(
    val number: Int,
    val chapter: Int,
    val nameAr: String? = null,
    val nameEn: String? = null,
    val rows: Int? = null,
    val cols: Int? = null,
    val shapeKind: BoardShapeKind? = null,
    val gravityDirection: GravityDirection? = null,
    val moves: Int? = null,
    val timeLimitSeconds: Int? = null,
    val nightmareScenario: NightmareScenario? = null,
    val coinReward: Int? = null,
    val startingSpecials: Int? = null,
    val isTreasureRush: Boolean? = null,
    val isBossStage: Boolean? = null,
    val obstaclePreset: RemoteObstaclePreset? = null,
    val obstacleCount: Int? = null,
    val goals: List<LevelGoal>? = null,
    val starThresholds: List<Int>? = null
)

@Serializable
@Immutable
data class RemoteAppUpdate(
    val latestVersion: String,
    val minRequiredVersion: String? = null,
    val forceUpdate: Boolean? = null,
    val titleAr: String? = null,
    val titleEn: String? = null,
    val notesAr: String? = null,
    val notesEn: String? = null,
    val downloadUrl: String? = null
)

@Serializable
@Immutable
data class RemoteConfigOverride(
    val guestMaxLevel: Int? = null,
    val globalCoinMultiplier: Int? = null,
    val announcementAr: String? = null,
    val announcementEn: String? = null,
    val seasonTitleAr: String? = null,
    val seasonTitleEn: String? = null,
    val maintenanceMode: Boolean? = null
)

@Serializable
enum class EventUiIconPreset {
    CROWN,
    DRAGON,
    CRYSTAL,
    FLAME,
    TREASURE,
    CASTLE,
    STAR;

    companion object {
        fun safeParse(raw: String?): EventUiIconPreset =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: CROWN
    }
}

@Serializable
enum class EventUiHeroArtwork {
    COURTYARD,
    KINGDOM_MAP,
    ROYAL_KING,
    EMERALD_QUEEN,
    BASTION_KNIGHT,
    COURT_SORCERESS,
    DRAGON_WARDEN;

    companion object {
        fun safeParse(raw: String?): EventUiHeroArtwork =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: DRAGON_WARDEN
    }
}

@Serializable
@Immutable
data class FeaturedCampaignTier(
    val id: String,
    val titleAr: String,
    val titleEn: String,
    val goalKind: String = "WIN_LEVELS",
    val targetCount: Int = 3,
    val rewardCoins: Int = 500,
    val rewardPowerUp: String = "ROYAL_HAMMER",
    val rewardPowerUpCount: Int = 1,
    val highlightBadgeAr: String? = null,
    val highlightBadgeEn: String? = null
)

@Serializable
@Immutable
data class FeaturedCampaignCardBlock(
    val titleAr: String,
    val titleEn: String,
    val bodyAr: String,
    val bodyEn: String,
    val badgeAr: String? = null,
    val badgeEn: String? = null
)

@Serializable
@Immutable
data class FeaturedCampaignSpec(
    val id: String,
    val active: Boolean = true,
    val badgeAr: String = "حدث موسمي كبير",
    val badgeEn: String = "Major Seasonal Event",
    val titleAr: String,
    val titleEn: String,
    val subtitleAr: String = "",
    val subtitleEn: String = "",
    val storyAr: String = "",
    val storyEn: String = "",
    val scheduleLabelAr: String = "",
    val scheduleLabelEn: String = "",
    val ctaLabelAr: String = "دخول الحدث الكبير",
    val ctaLabelEn: String = "Enter Major Event",
    val accentColorHex: String = "#F2C14E",
    val secondaryColorHex: String = "#4CC9F0",
    val surfaceTintHex: String = "#142354",
    val iconPreset: EventUiIconPreset = EventUiIconPreset.CROWN,
    val heroArtwork: EventUiHeroArtwork = EventUiHeroArtwork.DRAGON_WARDEN,
    val heroImageUrl: String? = null,
    val featuredLevelNumbers: List<Int> = emptyList(),
    val tiers: List<FeaturedCampaignTier> = emptyList(),
    val cards: List<FeaturedCampaignCardBlock> = emptyList()
)

@Serializable
enum class OtaPatchMode {
    FULL,
    INCREMENTAL
}

@Serializable
@Immutable
data class RemoteLiveContentPayload(
    val schemaVersion: Int = 1,
    val contentRevision: Int = 1,
    val updatedAtIso: String? = null,
    val patchMode: OtaPatchMode = OtaPatchMode.FULL,
    val appUpdate: RemoteAppUpdate? = null,
    val liveConfigOverride: RemoteConfigOverride? = null,
    val featuredCampaign: FeaturedCampaignSpec? = null,
    val featuredCampaigns: List<FeaturedCampaignSpec> = emptyList(),
    val chapters: List<RemoteChapterMeta> = emptyList(),
    val levels: List<RemoteLevelSpec> = emptyList(),
    val editableLevels: List<EditableLevelSpec> = emptyList(),
    val events: List<LiveEvent> = emptyList(),
    val milestoneRewards: List<MilestoneReward> = emptyList()
)

enum class OtaSyncPhase {
    IDLE,
    SYNCING,
    SYNCED,
    OFFLINE,
    ERROR
}

enum class OtaSourceLabel {
    GITHUB,
    BUNDLED,
    CACHE,
    LOCAL_FILE,
    NONE
}

@Immutable
data class OtaDiffSummary(
    val previousRevision: Int,
    val newRevision: Int,
    val addedLevelNumbers: List<Int> = emptyList(),
    val updatedLevelNumbers: List<Int> = emptyList(),
    val addedEventIds: List<String> = emptyList(),
    val updatedEventIds: List<String> = emptyList(),
    val addedChapters: List<Int> = emptyList(),
    val addedMilestones: List<Int> = emptyList(),
    val hasConfigChanges: Boolean = false,
    val hasFeaturedCampaignChange: Boolean = false,
    val addedCampaignIds: List<String> = emptyList(),
    val updatedCampaignIds: List<String> = emptyList(),
    val payloadBytes: Long = 0L,
    val isIncrementalPatch: Boolean = false
) {
    val totalLevelChanges: Int
        get() = (addedLevelNumbers + updatedLevelNumbers).distinct().size

    val totalEventChanges: Int
        get() = (addedEventIds + updatedEventIds).distinct().size

    val totalCampaignChanges: Int
        get() = (addedCampaignIds + updatedCampaignIds).distinct().size

    val totalExtraChanges: Int
        get() = addedChapters.size + addedMilestones.size

    val totalChangedItems: Int
        get() = totalLevelChanges + totalEventChanges + totalExtraChanges +
            (if (hasConfigChanges) 1 else 0) +
            maxOf(totalCampaignChanges, if (hasFeaturedCampaignChange) 1 else 0)
}

@Immutable
data class PendingOtaUpdate(
    val incomingPayload: RemoteLiveContentPayload,
    val mergedPayload: RemoteLiveContentPayload,
    val source: OtaSourceLabel,
    val diff: OtaDiffSummary,
    val eTag: String? = null
)

@Immutable
data class StagedInternalUpdate(
    val fileName: String,
    val fileSizeBytes: Long,
    val incomingPayload: RemoteLiveContentPayload,
    val diff: OtaDiffSummary,
    val warnings: List<String> = emptyList()
)

@Immutable
data class OtaClientState(
    val phase: OtaSyncPhase = OtaSyncPhase.IDLE,
    val feedUrl: String = OtaConstants.DEFAULT_GITHUB_OTA_URL,
    val revision: Int = 0,
    val lastSyncedAtMs: Long? = null,
    val sourceLabel: OtaSourceLabel = OtaSourceLabel.NONE,
    val errorMessage: String? = null,
    val appUpdate: RemoteAppUpdate? = null,
    val hasNewerAppVersion: Boolean = false,
    val remoteLevelsCount: Int = 0,
    val remoteEventsCount: Int = 0,
    val pendingUpdate: PendingOtaUpdate? = null,
    val isApplyingUpdate: Boolean = false,
    val lastDownloadBytes: Long = 0L
)

fun compareSemver(a: String, b: String): Int {
    val pa = a.removePrefix("v").removePrefix("V").split('.').map { it.toIntOrNull() ?: 0 }
    val pb = b.removePrefix("v").removePrefix("V").split('.').map { it.toIntOrNull() ?: 0 }
    val len = maxOf(pa.size, pb.size, 3)
    for (i in 0 until len) {
        val da = pa.getOrElse(i) { 0 }
        val db = pb.getOrElse(i) { 0 }
        if (da > db) return 1
        if (da < db) return -1
    }
    return 0
}
