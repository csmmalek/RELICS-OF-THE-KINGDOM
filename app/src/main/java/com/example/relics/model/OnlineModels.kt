package com.example.relics.model

import androidx.annotation.Keep
import androidx.compose.runtime.Immutable
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentSnapshot

enum class AccountStatus {
    ACTIVE,
    VIP,
    SUSPENDED;

    companion object {
        fun safeParse(raw: String?): AccountStatus = when (raw) {
            "VIP" -> VIP
            "SUSPENDED" -> SUSPENDED
            else -> ACTIVE
        }
    }
}

enum class EventCategory {
    DAILY,
    WEEKLY,
    SEASONAL;

    companion object {
        fun safeParse(raw: String?): EventCategory = when (raw) {
            "WEEKLY" -> WEEKLY
            "SEASONAL" -> SEASONAL
            else -> DAILY
        }
    }
}

enum class EventGoalKind {
    WIN_LEVELS,
    COLLECT_STARS,
    CLEAR_NIGHTMARES,
    MATCH_PIECES;

    companion object {
        fun safeParse(raw: String?): EventGoalKind = when (raw) {
            "COLLECT_STARS" -> COLLECT_STARS
            "CLEAR_NIGHTMARES" -> CLEAR_NIGHTMARES
            "MATCH_PIECES" -> MATCH_PIECES
            else -> WIN_LEVELS
        }
    }
}

enum class FriendshipStatus {
    PENDING,
    ACCEPTED;

    companion object {
        fun safeParse(raw: String?): FriendshipStatus =
            if (raw == "ACCEPTED") ACCEPTED else PENDING
    }
}

enum class AvatarUnlockKind {
    DEFAULT,
    REACH_LEVEL,
    CLEAR_NIGHTMARES,
    TOTAL_STARS
}

@Immutable
data class KingdomAvatar(
    val id: String,
    val drawableRes: Int,
    val unlockKind: AvatarUnlockKind,
    val unlockTarget: Int
)

@Keep
@Immutable
data class CloudUserProfile(
    val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val equippedAvatarId: String = "avatar_prince",
    val highestUnlockedLevel: Int = 1,
    val coins: Int = 0,
    val totalStars: Int = 0,
    val bestScore: Int = 0,
    val nightmaresCleared: Int = 0,
    val totalPiecesMatched: Int = 0,
    val totalSpecialsForged: Int = 0,
    val totalObstaclesBroken: Int = 0,
    val totalLevelsWon: Int = 0,
    val dailyStreakDay: Int = 1,
    val lastDailyClaimEpochDay: Long = 0L,
    val accountStatus: String = "ACTIVE",
    val powerUps: Map<String, Int> = emptyMap(),
    val levelStars: Map<String, Int> = emptyMap(),
    val levelBestScores: Map<String, Int> = emptyMap(),
    val relicLevels: Map<String, Int> = emptyMap(),
    val equippedRelicIds: List<String> = emptyList(),
    val unlockedAvatars: List<String> = emptyList(),
    val claimedQuestIds: List<String> = emptyList(),
    val claimedAchievementIds: List<String> = emptyList(),
    val claimedEventIds: List<String> = emptyList(),
    val skippedLevels: List<Int> = emptyList(),
    val clearedNightmares: List<String> = emptyList(),
    val claimedMilestoneLevels: List<Int> = emptyList(),
    val clanId: String? = null,
    val clanName: String? = null,
    val xp: Int = 0,
    val equippedFrameId: String? = null,
    val unlockedFrames: List<String> = emptyList(),
    val frameShards: Map<String, Int> = emptyMap(),
    val claimedFrameRewardIds: List<String> = emptyList(),
    val publicVisible: Boolean = true,
    val blockedUids: List<String> = emptyList(),
    val playerCode: String = "",
    val nameLocked: Boolean = false,
    val nameChangeCards: Int = 0,
    val bannedUntilEpochMs: Long = 0L,
    val banReason: String = "",
    val readPublicMailIds: List<String> = emptyList(),
    val claimedPublicMailIds: List<String> = emptyList(),
    val redeemedGiftCodes: List<String> = emptyList(),
    val raBalance: Int = coins,
    val rsBalance: Int = 0,
    val economySchemaVersion: Int = 2,
    val legacyCoinsMigrated: Int = 0,
    val legacyPlayerCode: String = "",
    val relicShards: Int = 0,
    val passXp: Int = 0,
    val passPremiumOwned: Boolean = false,
    val passClaimedFreeTiers: List<Int> = emptyList(),
    val passClaimedPremiumTiers: List<Int> = emptyList(),
    val albumCardCounts: Map<String, Int> = emptyMap(),
    val albumClaimedSetIds: List<String> = emptyList(),
    val albumGrandRewardClaimed: Boolean = false,
    val dailyTradesCount: Int = 0,
    val dailyTradesEpochDay: Long = 0L,
    val createdAtMs: Long = 0L,
    val updatedAtMs: Long = 0L
) {
    companion object {
        fun fromDocument(doc: DocumentSnapshot): CloudUserProfile? {
            if (!doc.exists()) return null
            val data = doc.data ?: return null
            val uid = data["userId"] as? String ?: doc.id
            val rawCode = (data["playerCode"] as? String)?.trim().orEmpty()
            val coinsVal = (data["coins"] as? Number)?.toInt() ?: 0
            val raVal = (data["raBalance"] as? Number)?.toInt() ?: coinsVal
            val passMap = data["passState"] as? Map<*, *>
            val albumMap = data["albumState"] as? Map<*, *>
            return CloudUserProfile(
                id = doc.id,
                userId = uid,
                displayName = data["displayName"] as? String ?: "Royal Hero",
                equippedAvatarId = data["equippedAvatarId"] as? String ?: "avatar_prince",
                highestUnlockedLevel = (data["highestUnlockedLevel"] as? Number)?.toInt() ?: 1,
                coins = raVal,
                totalStars = (data["totalStars"] as? Number)?.toInt() ?: 0,
                bestScore = (data["bestScore"] as? Number)?.toInt() ?: 0,
                nightmaresCleared = (data["nightmaresCleared"] as? Number)?.toInt() ?: 0,
                totalPiecesMatched = (data["totalPiecesMatched"] as? Number)?.toInt() ?: 0,
                totalSpecialsForged = (data["totalSpecialsForged"] as? Number)?.toInt() ?: 0,
                totalObstaclesBroken = (data["totalObstaclesBroken"] as? Number)?.toInt() ?: 0,
                totalLevelsWon = (data["totalLevelsWon"] as? Number)?.toInt() ?: 0,
                dailyStreakDay = (data["dailyStreakDay"] as? Number)?.toInt() ?: 1,
                lastDailyClaimEpochDay = (data["lastDailyClaimEpochDay"] as? Number)?.toLong() ?: 0L,
                accountStatus = data["accountStatus"] as? String ?: "ACTIVE",
                powerUps = toIntMap(data["powerUps"]),
                levelStars = toIntMap(data["levelStars"]),
                levelBestScores = toIntMap(data["levelBestScores"]),
                relicLevels = toIntMap(data["relicLevels"]),
                equippedRelicIds = toStringList(data["equippedRelicIds"]),
                unlockedAvatars = toStringList(data["unlockedAvatars"]),
                claimedQuestIds = toStringList(data["claimedQuestIds"]),
                claimedAchievementIds = toStringList(data["claimedAchievementIds"]),
                claimedEventIds = toStringList(data["claimedEventIds"]),
                skippedLevels = toIntList(data["skippedLevels"]),
                clearedNightmares = toStringList(data["clearedNightmares"]),
                claimedMilestoneLevels = toIntList(data["claimedMilestoneLevels"]),
                clanId = (data["clanId"] as? String)?.takeIf { it.isNotBlank() },
                clanName = (data["clanName"] as? String)?.takeIf { it.isNotBlank() },
                xp = (data["xp"] as? Number)?.toInt() ?: 0,
                equippedFrameId = (data["equippedFrameId"] as? String)?.takeIf { it.isNotBlank() },
                unlockedFrames = toStringList(data["unlockedFrames"]),
                frameShards = toIntMap(data["frameShards"]),
                claimedFrameRewardIds = toStringList(data["claimedFrameRewardIds"]),
                publicVisible = data["publicVisible"] as? Boolean ?: true,
                blockedUids = toStringList(data["blockedUids"]),
                playerCode = if (isSevenDigitNumericCode(rawCode)) rawCode else generateDeterministicPlayerCode(uid),
                nameLocked = data["nameLocked"] as? Boolean ?: false,
                nameChangeCards = (data["nameChangeCards"] as? Number)?.toInt() ?: 0,
                bannedUntilEpochMs = (data["bannedUntilEpochMs"] as? Number)?.toLong() ?: 0L,
                banReason = data["banReason"] as? String ?: "",
                readPublicMailIds = toStringList(data["readPublicMailIds"]),
                claimedPublicMailIds = toStringList(data["claimedPublicMailIds"]),
                redeemedGiftCodes = toStringList(data["redeemedGiftCodes"]),
                raBalance = raVal,
                rsBalance = (data["rsBalance"] as? Number)?.toInt() ?: 0,
                economySchemaVersion = (data["economySchemaVersion"] as? Number)?.toInt() ?: 1,
                legacyCoinsMigrated = (data["legacyCoinsMigrated"] as? Number)?.toInt() ?: 0,
                legacyPlayerCode = (data["legacyPlayerCode"] as? String)
                    ?: if (!isSevenDigitNumericCode(rawCode) && rawCode.isNotBlank()) rawCode else "",
                relicShards = (data["relicShards"] as? Number)?.toInt() ?: 0,
                passXp = (passMap?.get("xp") as? Number)?.toInt() ?: 0,
                passPremiumOwned = passMap?.get("premiumOwned") as? Boolean ?: false,
                passClaimedFreeTiers = toIntList(passMap?.get("claimedFreeTiers")),
                passClaimedPremiumTiers = toIntList(passMap?.get("claimedPremiumTiers")),
                albumCardCounts = toIntMap(albumMap?.get("ownedCounts")),
                albumClaimedSetIds = toStringList(albumMap?.get("claimedSetIds")),
                albumGrandRewardClaimed = albumMap?.get("grandRewardClaimed") as? Boolean ?: false,
                dailyTradesCount = (albumMap?.get("dailyTradesCount") as? Number)?.toInt() ?: 0,
                dailyTradesEpochDay = (albumMap?.get("dailyTradesEpochDay") as? Number)?.toLong() ?: 0L,
                createdAtMs = timestampToMs(doc, "createdAt"),
                updatedAtMs = timestampToMs(doc, "updatedAt")
            )
        }
    }
}

@Keep
@Immutable
data class PublicPlayerCard(
    val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val equippedAvatarId: String = "avatar_prince",
    val equippedFrameId: String? = null,
    val xp: Int = 0,
    val totalStars: Int = 0,
    val bestScore: Int = 0,
    val highestUnlockedLevel: Int = 1,
    val nightmaresCleared: Int = 0,
    val accountStatus: String = "ACTIVE",
    val publicVisible: Boolean = true,
    val clanId: String? = null,
    val clanName: String? = null,
    val playerCode: String = "",
    val updatedAtMs: Long = 0L
) {
    companion object {
        fun fromDocument(doc: DocumentSnapshot): PublicPlayerCard? {
            if (!doc.exists()) return null
            val data = doc.data ?: return null
            val uid = data["userId"] as? String ?: doc.id
            val rawCode = (data["playerCode"] as? String)?.trim().orEmpty()
            return PublicPlayerCard(
                id = doc.id,
                userId = uid,
                displayName = data["displayName"] as? String ?: "Royal Hero",
                equippedAvatarId = data["equippedAvatarId"] as? String ?: "avatar_prince",
                equippedFrameId = (data["equippedFrameId"] as? String)?.takeIf { it.isNotBlank() },
                xp = (data["xp"] as? Number)?.toInt() ?: 0,
                totalStars = (data["totalStars"] as? Number)?.toInt() ?: 0,
                bestScore = (data["bestScore"] as? Number)?.toInt() ?: 0,
                highestUnlockedLevel = (data["highestUnlockedLevel"] as? Number)?.toInt() ?: 1,
                nightmaresCleared = (data["nightmaresCleared"] as? Number)?.toInt() ?: 0,
                accountStatus = data["accountStatus"] as? String ?: "ACTIVE",
                publicVisible = data["publicVisible"] as? Boolean ?: true,
                clanId = (data["clanId"] as? String)?.takeIf { it.isNotBlank() },
                clanName = (data["clanName"] as? String)?.takeIf { it.isNotBlank() },
                playerCode = if (isSevenDigitNumericCode(rawCode)) rawCode else generateDeterministicPlayerCode(uid),
                updatedAtMs = timestampToMs(doc, "updatedAt")
            )
        }
    }
}

@Keep
@Immutable
data class GameConfig(
    val id: String = "gameSettings",
    val guestMaxLevel: Int = 2,
    val globalCoinMultiplier: Int = 1,
    val announcementAr: String = "",
    val announcementEn: String = "",
    val seasonTitleAr: String = "الموسم الأول: تاج النور",
    val seasonTitleEn: String = "Season 1: Crown of Light",
    val maintenanceMode: Boolean = false,
    val otaFeedUrl: String = ""
) {
    companion object {
        val DEFAULT = GameConfig()

        fun fromDocument(doc: DocumentSnapshot): GameConfig {
            if (!doc.exists()) return DEFAULT
            val data = doc.data ?: return DEFAULT
            return GameConfig(
                id = doc.id,
                guestMaxLevel = (data["guestMaxLevel"] as? Number)?.toInt() ?: DEFAULT.guestMaxLevel,
                globalCoinMultiplier = (data["globalCoinMultiplier"] as? Number)?.toInt()
                    ?: DEFAULT.globalCoinMultiplier,
                announcementAr = data["announcementAr"] as? String ?: "",
                announcementEn = data["announcementEn"] as? String ?: "",
                seasonTitleAr = (data["seasonTitleAr"] as? String)?.takeIf { it.isNotBlank() }
                    ?: DEFAULT.seasonTitleAr,
                seasonTitleEn = (data["seasonTitleEn"] as? String)?.takeIf { it.isNotBlank() }
                    ?: DEFAULT.seasonTitleEn,
                maintenanceMode = data["maintenanceMode"] as? Boolean ?: false,
                otaFeedUrl = data["otaFeedUrl"] as? String ?: ""
            )
        }
    }
}

@Keep
@kotlinx.serialization.Serializable
@Immutable
data class LiveEvent(
    val id: String = "",
    val titleAr: String = "",
    val titleEn: String = "",
    val descriptionAr: String = "",
    val descriptionEn: String = "",
    val category: String = "DAILY",
    val goalKind: String = "WIN_LEVELS",
    val targetCount: Int = 5,
    val rewardCoins: Int = 200,
    val rewardPowerUp: String = "NONE",
    val activeFlag: Boolean = true,
    val scheduleLabel: String = "Daily",
    val updatedAtMs: Long = 0L
) {
    companion object {
        fun fromDocument(doc: DocumentSnapshot): LiveEvent? {
            if (!doc.exists()) return null
            val data = doc.data ?: return null
            return LiveEvent(
                id = doc.id,
                titleAr = data["titleAr"] as? String ?: "",
                titleEn = data["titleEn"] as? String ?: "",
                descriptionAr = data["descriptionAr"] as? String ?: "",
                descriptionEn = data["descriptionEn"] as? String ?: "",
                category = data["category"] as? String ?: "DAILY",
                goalKind = data["goalKind"] as? String ?: "WIN_LEVELS",
                targetCount = (data["targetCount"] as? Number)?.toInt() ?: 1,
                rewardCoins = (data["rewardCoins"] as? Number)?.toInt() ?: 0,
                rewardPowerUp = data["rewardPowerUp"] as? String ?: "NONE",
                activeFlag = data["activeFlag"] as? Boolean ?: true,
                scheduleLabel = data["scheduleLabel"] as? String ?: "24h",
                updatedAtMs = timestampToMs(doc, "updatedAt")
            )
        }
    }
}

@Keep
@Immutable
data class Friendship(
    val id: String = "",
    val requesterUid: String = "",
    val recipientUid: String = "",
    val memberUids: List<String> = emptyList(),
    val requesterName: String = "",
    val recipientName: String = "",
    val requesterAvatarId: String = "avatar_prince",
    val recipientAvatarId: String = "avatar_prince",
    val status: String = "PENDING"
) {
    companion object {
        fun fromDocument(doc: DocumentSnapshot): Friendship? {
            if (!doc.exists()) return null
            val data = doc.data ?: return null
            return Friendship(
                id = doc.id,
                requesterUid = data["requesterUid"] as? String ?: "",
                recipientUid = data["recipientUid"] as? String ?: "",
                memberUids = toStringList(data["memberUids"]),
                requesterName = data["requesterName"] as? String ?: "Hero",
                recipientName = data["recipientName"] as? String ?: "Friend",
                requesterAvatarId = data["requesterAvatarId"] as? String ?: "avatar_prince",
                recipientAvatarId = data["recipientAvatarId"] as? String ?: "avatar_prince",
                status = data["status"] as? String ?: "PENDING"
            )
        }
    }
}

@Keep
@Immutable
data class Clan(
    val id: String = "",
    val name: String = "",
    val description: String = "",
    val emblemId: String = "avatar_knight",
    val ownerUid: String = "",
    val memberUids: List<String> = emptyList(),
    val memberCount: Int = 1,
    val totalStars: Int = 0,
    val openToJoin: Boolean = true
) {
    companion object {
        fun fromDocument(doc: DocumentSnapshot): Clan? {
            if (!doc.exists()) return null
            val data = doc.data ?: return null
            val members = toStringList(data["memberUids"])
            return Clan(
                id = doc.id,
                name = data["name"] as? String ?: "",
                description = data["description"] as? String ?: "",
                emblemId = data["emblemId"] as? String ?: "avatar_knight",
                ownerUid = data["ownerUid"] as? String ?: "",
                memberUids = members,
                memberCount = (data["memberCount"] as? Number)?.toInt() ?: members.size,
                totalStars = (data["totalStars"] as? Number)?.toInt() ?: 0,
                openToJoin = data["openToJoin"] as? Boolean ?: true
            )
        }
    }
}

@Keep
@Immutable
data class ChatMessage(
    val id: String = "",
    val senderUid: String = "",
    val senderName: String = "",
    val senderAvatarId: String = "avatar_prince",
    val text: String = "",
    val memberUids: List<String> = emptyList(),
    val createdAtMs: Long = 0L
) {
    companion object {
        fun fromDocument(doc: DocumentSnapshot): ChatMessage? {
            if (!doc.exists()) return null
            val data = doc.data ?: return null
            return ChatMessage(
                id = doc.id,
                senderUid = data["senderUid"] as? String ?: "",
                senderName = data["senderName"] as? String ?: "Hero",
                senderAvatarId = data["senderAvatarId"] as? String ?: "avatar_prince",
                text = data["text"] as? String ?: "",
                memberUids = toStringList(data["memberUids"]),
                createdAtMs = timestampToMs(doc, "createdAt")
            )
        }
    }
}

enum class TimedBanPreset(val durationMs: Long, val labelAr: String, val labelEn: String) {
    TEN_MINUTES(10L * 60L * 1000L, "١٠ دقائق", "10 Minutes"),
    ONE_DAY(24L * 60L * 60L * 1000L, "يوم واحد", "1 Day"),
    ONE_MONTH(30L * 24L * 60L * 60L * 1000L, "شهر واحد", "1 Month"),
    ONE_YEAR(365L * 24L * 60L * 60L * 1000L, "سنة واحدة", "1 Year"),
    TEN_YEARS(3650L * 24L * 60L * 60L * 1000L, "١٠ سنوات", "10 Years")
}

@Keep
@Immutable
data class GiftCodeSpec(
    val id: String = "",
    val code: String = "",
    val rewardCoins: Int = 200,
    val rewardPowerUps: Map<String, Int> = emptyMap(),
    val rewardNameChangeCards: Int = 0,
    val rewardRs: Int = 0,
    val rewardRelicShards: Int = 0,
    val rewardXp: Int = 0,
    val rewardPassXp: Int = 0,
    val rewardFrameId: String = "",
    val rewardPackType: String = "",
    val maxUses: Int = 100,
    val usedCount: Int = 0,
    val active: Boolean = true,
    val expiresAtMs: Long = 0L,
    val noteAr: String = "",
    val noteEn: String = "",
    val createdBy: String = "",
    val createdAtMs: Long = 0L
) {
    companion object {
        fun fromDocument(doc: DocumentSnapshot): GiftCodeSpec? {
            if (!doc.exists()) return null
            val data = doc.data ?: return null
            return GiftCodeSpec(
                id = doc.id,
                code = (data["code"] as? String)?.trim()?.uppercase() ?: doc.id,
                rewardCoins = (data["rewardCoins"] as? Number)?.toInt() ?: 0,
                rewardPowerUps = toIntMap(data["rewardPowerUps"]),
                rewardNameChangeCards = (data["rewardNameChangeCards"] as? Number)?.toInt() ?: 0,
                rewardRs = (data["rewardRs"] as? Number)?.toInt() ?: 0,
                rewardRelicShards = (data["rewardRelicShards"] as? Number)?.toInt() ?: 0,
                rewardXp = (data["rewardXp"] as? Number)?.toInt() ?: 0,
                rewardPassXp = (data["rewardPassXp"] as? Number)?.toInt() ?: 0,
                rewardFrameId = data["rewardFrameId"] as? String ?: "",
                rewardPackType = data["rewardPackType"] as? String ?: "",
                maxUses = (data["maxUses"] as? Number)?.toInt() ?: 100,
                usedCount = (data["usedCount"] as? Number)?.toInt() ?: 0,
                active = data["active"] as? Boolean ?: true,
                expiresAtMs = (data["expiresAtMs"] as? Number)?.toLong() ?: 0L,
                noteAr = data["noteAr"] as? String ?: "",
                noteEn = data["noteEn"] as? String ?: "",
                createdBy = data["createdBy"] as? String ?: "",
                createdAtMs = timestampToMs(doc, "createdAt")
            )
        }
    }
}

@Keep
@Immutable
data class PublicMailItem(
    val id: String = "",
    val titleAr: String = "",
    val titleEn: String = "",
    val bodyAr: String = "",
    val bodyEn: String = "",
    val category: String = "NOTICE",
    val promoCode: String? = null,
    val rewardCoins: Int = 0,
    val rewardPowerUp: String = "NONE",
    val rewardPowerUpCount: Int = 0,
    val rewardNameChangeCards: Int = 0,
    val targetUid: String? = null,
    val senderEmail: String = "",
    val createdAtMs: Long = 0L
) {
    val hasAttachableGift: Boolean
        get() = rewardCoins > 0 || (rewardPowerUp != "NONE" && rewardPowerUpCount > 0) || rewardNameChangeCards > 0

    companion object {
        fun fromDocument(doc: DocumentSnapshot): PublicMailItem? {
            if (!doc.exists()) return null
            val data = doc.data ?: return null
            return PublicMailItem(
                id = doc.id,
                titleAr = data["titleAr"] as? String ?: "",
                titleEn = data["titleEn"] as? String ?: "",
                bodyAr = data["bodyAr"] as? String ?: "",
                bodyEn = data["bodyEn"] as? String ?: "",
                category = data["category"] as? String ?: "NOTICE",
                promoCode = (data["promoCode"] as? String)?.trim()?.takeIf { it.isNotBlank() },
                rewardCoins = (data["rewardCoins"] as? Number)?.toInt() ?: 0,
                rewardPowerUp = data["rewardPowerUp"] as? String ?: "NONE",
                rewardPowerUpCount = (data["rewardPowerUpCount"] as? Number)?.toInt() ?: 0,
                rewardNameChangeCards = (data["rewardNameChangeCards"] as? Number)?.toInt() ?: 0,
                targetUid = (data["targetUid"] as? String)?.trim()?.takeIf { it.isNotBlank() },
                senderEmail = data["senderEmail"] as? String ?: "",
                createdAtMs = timestampToMs(doc, "createdAt")
            )
        }
    }
}

@Keep
@Immutable
data class SupportReportItem(
    val id: String = "",
    val reporterUid: String = "",
    val reporterPlayerCode: String = "",
    val reporterName: String = "",
    val category: String = "SUPPORT",
    val targetPlayerCode: String = "",
    val subject: String = "",
    val message: String = "",
    val status: String = "OPEN",
    val adminReply: String = "",
    val createdAtMs: Long = 0L,
    val updatedAtMs: Long = 0L
) {
    companion object {
        fun fromDocument(doc: DocumentSnapshot): SupportReportItem? {
            if (!doc.exists()) return null
            val data = doc.data ?: return null
            return SupportReportItem(
                id = doc.id,
                reporterUid = data["reporterUid"] as? String ?: "",
                reporterPlayerCode = data["reporterPlayerCode"] as? String ?: "",
                reporterName = data["reporterName"] as? String ?: "",
                category = data["category"] as? String ?: "SUPPORT",
                targetPlayerCode = data["targetPlayerCode"] as? String ?: "",
                subject = data["subject"] as? String ?: "",
                message = data["message"] as? String ?: "",
                status = data["status"] as? String ?: "OPEN",
                adminReply = data["adminReply"] as? String ?: "",
                createdAtMs = timestampToMs(doc, "createdAt"),
                updatedAtMs = timestampToMs(doc, "updatedAt")
            )
        }
    }
}

@Keep
@Immutable
data class TransactionLedgerEntry(
    val id: String = "",
    val type: String = "",
    val currency: String = "RA",
    val amount: Int = 0,
    val balanceAfterRa: Int = 0,
    val balanceAfterRs: Int = 0,
    val reason: String = "",
    val createdAtMs: Long = 0L
) {
    companion object {
        fun fromDocument(doc: DocumentSnapshot): TransactionLedgerEntry? {
            if (!doc.exists()) return null
            val data = doc.data ?: return null
            return TransactionLedgerEntry(
                id = doc.id,
                type = data["type"] as? String ?: "",
                currency = data["currency"] as? String ?: "RA",
                amount = (data["amount"] as? Number)?.toInt() ?: 0,
                balanceAfterRa = (data["balanceAfterRa"] as? Number)?.toInt() ?: 0,
                balanceAfterRs = (data["balanceAfterRs"] as? Number)?.toInt() ?: 0,
                reason = data["reason"] as? String ?: "",
                createdAtMs = timestampToMs(doc, "createdAt")
            )
        }
    }
}

@Keep
@Immutable
data class CardTradeItem(
    val id: String = "",
    val clanId: String = "",
    val proposerUid: String = "",
    val proposerName: String = "",
    val recipientUid: String = "",
    val recipientName: String = "",
    val offeredCardId: String = "",
    val offeredRarity: String = "COMMON",
    val requestedCardId: String = "",
    val requestedRarity: String = "COMMON",
    val status: String = "PENDING",
    val createdAtMs: Long = 0L
) {
    companion object {
        fun fromDocument(doc: DocumentSnapshot): CardTradeItem? {
            if (!doc.exists()) return null
            val data = doc.data ?: return null
            return CardTradeItem(
                id = doc.id,
                clanId = data["clanId"] as? String ?: "",
                proposerUid = data["proposerUid"] as? String ?: "",
                proposerName = data["proposerName"] as? String ?: "",
                recipientUid = data["recipientUid"] as? String ?: "",
                recipientName = data["recipientName"] as? String ?: "",
                offeredCardId = data["offeredCardId"] as? String ?: "",
                offeredRarity = data["offeredRarity"] as? String ?: "COMMON",
                requestedCardId = data["requestedCardId"] as? String ?: "",
                requestedRarity = data["requestedRarity"] as? String ?: "COMMON",
                status = data["status"] as? String ?: "PENDING",
                createdAtMs = timestampToMs(doc, "createdAt")
            )
        }
    }
}

enum class ChallengeMode {
    DUEL,
    COOP_ASSIST;

    companion object {
        fun safeParse(raw: String?): ChallengeMode =
            if (raw == "COOP_ASSIST") COOP_ASSIST else DUEL
    }
}

@Keep
@Immutable
data class FriendChallengeItem(
    val id: String = "",
    val creatorUid: String = "",
    val opponentUid: String = "",
    val memberUids: List<String> = emptyList(),
    val mode: String = "DUEL",
    val levelNumber: Int = 1,
    val creatorName: String = "",
    val opponentName: String = "",
    val creatorScore: Int = 0,
    val opponentScore: Int = 0,
    val creatorStars: Int = 0,
    val opponentStars: Int = 0,
    val status: String = "PENDING",
    val winnerUid: String = "",
    val helperUid: String = "",
    val note: String = "",
    val updatedAtMs: Long = 0L
) {
    companion object {
        fun fromDocument(doc: DocumentSnapshot): FriendChallengeItem? {
            if (!doc.exists()) return null
            val data = doc.data ?: return null
            return FriendChallengeItem(
                id = doc.id,
                creatorUid = data["creatorUid"] as? String ?: "",
                opponentUid = data["opponentUid"] as? String ?: "",
                memberUids = toStringList(data["memberUids"]),
                mode = data["mode"] as? String ?: "DUEL",
                levelNumber = (data["levelNumber"] as? Number)?.toInt() ?: 1,
                creatorName = data["creatorName"] as? String ?: "",
                opponentName = data["opponentName"] as? String ?: "",
                creatorScore = (data["creatorScore"] as? Number)?.toInt() ?: 0,
                opponentScore = (data["opponentScore"] as? Number)?.toInt() ?: 0,
                creatorStars = (data["creatorStars"] as? Number)?.toInt() ?: 0,
                opponentStars = (data["opponentStars"] as? Number)?.toInt() ?: 0,
                status = data["status"] as? String ?: "PENDING",
                winnerUid = data["winnerUid"] as? String ?: "",
                helperUid = data["helperUid"] as? String ?: "",
                note = data["note"] as? String ?: "",
                updatedAtMs = timestampToMs(doc, "updatedAt")
            )
        }
    }
}

@Keep
@Immutable
data class AdminAuditLogItem(
    val id: String = "",
    val actorEmail: String = "",
    val targetUid: String = "",
    val subAction: String = "",
    val raDelta: Int = 0,
    val rsDelta: Int = 0,
    val createdAtMs: Long = 0L
) {
    companion object {
        fun fromDocument(doc: DocumentSnapshot): AdminAuditLogItem? {
            if (!doc.exists()) return null
            val data = doc.data ?: return null
            return AdminAuditLogItem(
                id = doc.id,
                actorEmail = data["actorEmail"] as? String ?: "",
                targetUid = data["targetUid"] as? String ?: "",
                subAction = data["subAction"] as? String ?: "",
                raDelta = (data["raDelta"] as? Number)?.toInt() ?: 0,
                rsDelta = (data["rsDelta"] as? Number)?.toInt() ?: 0,
                createdAtMs = timestampToMs(doc, "createdAt")
            )
        }
    }
}

@Keep
@Immutable
data class LevelBatchRecord(
    val batchId: String = "",
    val status: String = "ACTIVE",
    val levelCount: Int = 0,
    val publishedBy: String = "",
    val updatedAtMs: Long = 0L
) {
    companion object {
        fun fromDocument(doc: DocumentSnapshot): LevelBatchRecord? {
            if (!doc.exists()) return null
            val data = doc.data ?: return null
            return LevelBatchRecord(
                batchId = data["batchId"] as? String ?: doc.id,
                status = data["status"] as? String ?: "ACTIVE",
                levelCount = (data["levelCount"] as? Number)?.toInt() ?: 0,
                publishedBy = data["publishedBy"] as? String ?: "",
                updatedAtMs = timestampToMs(doc, "updatedAt")
            )
        }
    }
}

fun isSevenDigitNumericCode(raw: String?): Boolean =
    raw?.trim()?.matches(Regex("^[1-9][0-9]{6}$")) == true

/**
 * Generates a pure 7-digit numeric Player ID (1000000..9999999) matching the Cloud Function.
 */
fun generateDeterministicPlayerCode(seed: String?, attempt: Int = 0): String {
    val clean = seed?.trim().orEmpty()
    if (clean.isEmpty()) {
        val rnd = java.security.SecureRandom()
        return (1_000_000 + rnd.nextInt(9_000_000)).toString()
    }
    val digest = java.security.MessageDigest.getInstance("SHA-256")
        .digest("$clean:$attempt".toByteArray(Charsets.UTF_8))
    val unsigned32 = ((digest[0].toLong() and 0xFFL) shl 24) or
        ((digest[1].toLong() and 0xFFL) shl 16) or
        ((digest[2].toLong() and 0xFFL) shl 8) or
        (digest[3].toLong() and 0xFFL)
    val codeNum = 1_000_000L + (unsigned32 % 9_000_000L)
    return codeNum.toString()
}

sealed interface CloudUiState<out T> {
    data object Loading : CloudUiState<Nothing>
    data class Success<T>(val data: T) : CloudUiState<T>
    data class Error(val message: String) : CloudUiState<Nothing>
}

private fun toStringList(raw: Any?): List<String> =
    (raw as? List<*>)?.mapNotNull { it as? String } ?: emptyList()

private fun toIntList(raw: Any?): List<Int> =
    (raw as? List<*>)?.mapNotNull { (it as? Number)?.toInt() } ?: emptyList()

private fun toIntMap(raw: Any?): Map<String, Int> {
    val map = raw as? Map<*, *> ?: return emptyMap()
    return map.entries.mapNotNull { (k, v) ->
        val key = k as? String ?: return@mapNotNull null
        val value = (v as? Number)?.toInt() ?: return@mapNotNull null
        key to value
    }.toMap()
}

private fun timestampToMs(doc: DocumentSnapshot, field: String): Long {
    val ts = doc.getTimestamp(field, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        ?: return 0L
    return ts.toDate().time
}
