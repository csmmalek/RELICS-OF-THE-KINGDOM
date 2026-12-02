package com.example.model

import androidx.annotation.DrawableRes
import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class AccountStatus {
    ACTIVE,
    VIP,
    SUSPENDED;

    companion object {
        fun safeParse(raw: String?): AccountStatus =
            entries.firstOrNull { it.name == raw } ?: ACTIVE
    }
}

enum class EventCategory {
    DAILY,
    WEEKLY,
    SEASONAL;

    companion object {
        fun safeParse(raw: String?): EventCategory =
            entries.firstOrNull { it.name == raw } ?: DAILY
    }
}

enum class EventGoalKind {
    WIN_LEVELS,
    COLLECT_STARS,
    CLEAR_NIGHTMARES,
    MATCH_PIECES;

    companion object {
        fun safeParse(raw: String?): EventGoalKind =
            entries.firstOrNull { it.name == raw } ?: WIN_LEVELS
    }
}

enum class FriendshipStatus {
    PENDING,
    ACCEPTED;

    companion object {
        fun safeParse(raw: String?): FriendshipStatus =
            entries.firstOrNull { it.name == raw } ?: PENDING
    }
}

enum class AvatarUnlockKind {
    DEFAULT,
    REACH_LEVEL,
    CLEAR_NIGHTMARES,
    TOTAL_STARS
}

data class KingdomAvatar(
    val id: String,
    @DrawableRes val drawableRes: Int,
    val unlockKind: AvatarUnlockKind,
    val unlockTarget: Int
)

@Keep
@IgnoreExtraProperties
data class CloudUserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val equippedAvatarId: String = "avatar_prince",
    val highestUnlockedLevel: Long = 1L,
    val coins: Long = 220L,
    val totalStars: Long = 0L,
    val bestScore: Long = 0L,
    val nightmaresCleared: Long = 0L,
    val totalPiecesMatched: Long = 0L,
    val totalSpecialsForged: Long = 0L,
    val totalObstaclesBroken: Long = 0L,
    val totalLevelsWon: Long = 0L,
    val dailyStreakDay: Long = 1L,
    val lastDailyClaimEpochDay: Long = -1L,
    val accountStatus: String = AccountStatus.ACTIVE.name,
    val powerUps: Map<String, Long> = emptyMap(),
    val levelStars: Map<String, Long> = emptyMap(),
    val levelBestScores: Map<String, Long> = emptyMap(),
    val relicLevels: Map<String, Long> = emptyMap(),
    val equippedRelicIds: List<String> = emptyList(),
    val unlockedAvatars: List<String> = listOf("avatar_prince"),
    val claimedQuestIds: List<String> = emptyList(),
    val claimedAchievementIds: List<String> = emptyList(),
    val claimedEventIds: List<String> = emptyList(),
    val skippedLevels: List<Long> = emptyList(),
    val clearedNightmares: List<String> = emptyList(),
    val clanId: String? = null,
    val clanName: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PublicPlayerCard(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val equippedAvatarId: String = "avatar_prince",
    val totalStars: Long = 0L,
    val bestScore: Long = 0L,
    val highestUnlockedLevel: Long = 1L,
    val nightmaresCleared: Long = 0L,
    val accountStatus: String = AccountStatus.ACTIVE.name,
    val publicVisible: Boolean = true,
    val clanId: String? = null,
    val clanName: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class GameConfig(
    @DocumentId val id: String = "",
    val guestMaxLevel: Long = 2L,
    val globalCoinMultiplier: Long = 1L,
    val announcementAr: String = "",
    val announcementEn: String = "",
    val seasonTitleAr: String = "الموسم الأول: تاج النور",
    val seasonTitleEn: String = "Season 1: Crown of Light",
    val maintenanceMode: Boolean = false,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class LiveEvent(
    @DocumentId val id: String = "",
    val titleAr: String = "",
    val titleEn: String = "",
    val descriptionAr: String = "",
    val descriptionEn: String = "",
    val category: String = EventCategory.DAILY.name,
    val goalKind: String = EventGoalKind.WIN_LEVELS.name,
    val targetCount: Long = 1L,
    val rewardCoins: Long = 100L,
    val rewardPowerUp: String = "NONE",
    val activeFlag: Boolean = true,
    val scheduleLabel: String = "24h",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Friendship(
    @DocumentId val id: String = "",
    val requesterUid: String = "",
    val recipientUid: String = "",
    val memberUids: List<String> = emptyList(),
    val requesterName: String = "",
    val recipientName: String = "",
    val requesterAvatarId: String = "avatar_prince",
    val recipientAvatarId: String = "avatar_prince",
    val status: String = FriendshipStatus.PENDING.name,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Clan(
    @DocumentId val id: String = "",
    val name: String = "",
    val description: String = "",
    val emblemId: String = "avatar_knight",
    val ownerUid: String = "",
    val memberUids: List<String> = emptyList(),
    val memberCount: Long = 1L,
    val totalStars: Long = 0L,
    val openToJoin: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ChatMessage(
    @DocumentId val id: String = "",
    val senderUid: String = "",
    val senderName: String = "",
    val senderAvatarId: String = "avatar_prince",
    val text: String = "",
    val memberUids: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null
)

sealed interface CloudUiState<out T> {
    data object Loading : CloudUiState<Nothing>
    data class Success<T>(val data: T) : CloudUiState<T>
    data class Error(val message: String) : CloudUiState<Nothing>
}
