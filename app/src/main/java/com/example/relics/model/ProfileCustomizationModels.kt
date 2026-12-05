package com.example.relics.model

import androidx.compose.runtime.Immutable
import kotlinx.serialization.Serializable

@Serializable
enum class AvatarFrameId {
    GOLD_CROWN,
    ARCANE_VIOLET,
    ICE_CRYSTAL,
    NATURE_BLOSSOM,
    FLAME_DRAGON,
    LUNAR_CRESCENT,
    WINGED_SAPPHIRE,
    CYBER_PRISM,
    COSMIC_VORTEX,
    GOLDEN_AMETHYST;

    companion object {
        val ALL: List<AvatarFrameId> = entries.toList()
        fun safeParse(raw: String?): AvatarFrameId? = entries.firstOrNull { it.name == raw }
    }
}

enum class FrameUnlockStatus {
    LOCKED,
    COLLECTING,
    READY_TO_UNLOCK,
    OWNED
}

enum class FrameAcquisitionRule {
    ACHIEVEMENT,
    SEASONAL_EVENT,
    WEEKLY_RANK,
    QUESTS,
    SHARD_COLLECTION
}

enum class FrameShardSourceKind {
    STARS_MILESTONE,
    LEVEL_MILESTONE,
    NIGHTMARE_CLEAR,
    QUESTS_CLAIMED,
    WEEKLY_RANK_TIER,
    MONTHLY_RANK_TIER,
    SEASON_EVENTS_CLAIMED
}

@Immutable
data class AvatarFrameDefinition(
    val id: AvatarFrameId,
    val requiredShards: Int,
    val acquisitionRule: FrameAcquisitionRule,
    val nonBuyable: Boolean = true,
    val titleAr: String,
    val titleEn: String,
    val unlockRuleAr: String,
    val unlockRuleEn: String,
    val badgeTagAr: String,
    val badgeTagEn: String
)

@Immutable
data class FrameShardSource(
    val claimId: String,
    val frameId: AvatarFrameId,
    val shards: Int,
    val kind: FrameShardSourceKind,
    val targetValue: Int,
    val titleAr: String,
    val titleEn: String
)

@Immutable
data class XpProgressInfo(
    val level: Int,
    val currentXpInLevel: Int,
    val xpRequiredForNext: Int,
    val totalXp: Int,
    val progressFraction: Float,
    val titleAr: String,
    val titleEn: String
)

@Immutable
data class LeaderboardSeasonInfo(
    val weekKey: String,
    val monthKey: String,
    val weekHoursRemaining: Long,
    val monthDaysRemaining: Long,
    val weeklyRuleAr: String,
    val weeklyRuleEn: String,
    val monthlyRuleAr: String,
    val monthlyRuleEn: String
)

@Serializable
@Immutable
data class DevAuditEntry(
    val id: String,
    val timestampMs: Long,
    val scope: String, // "LOCAL" or "CLOUD"
    val action: String,
    val detail: String,
    val actor: String
)
