package com.example.relics.firebase

import android.content.Context
import com.example.R
import com.example.relics.data.AvatarCatalog
import com.example.relics.data.AvatarFrameCatalog
import com.example.relics.data.LevelCatalog
import com.example.relics.model.AccountStatus
import com.example.relics.model.ChatMessage
import com.example.relics.model.Clan
import com.example.relics.model.CloudUserProfile
import com.example.relics.model.EventCategory
import com.example.relics.model.EventGoalKind
import com.example.relics.model.Friendship
import com.example.relics.model.GameConfig
import com.example.relics.model.GiftCodeSpec
import com.example.relics.model.LiveEvent
import com.example.relics.model.PlayerProfile
import com.example.relics.model.PowerUpType
import com.example.relics.model.PublicMailItem
import com.example.relics.model.PublicPlayerCard
import com.example.relics.model.SupportReportItem
import com.example.relics.model.generateDeterministicPlayerCode
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.MetadataChanges
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.util.UUID

class KingdomRepository(context: Context) {
    private val appContext = context.applicationContext

    private val db: FirebaseFirestore? by lazy {
        if (!AuthHelper.isFirebaseConfigured(appContext)) null
        else runCatching {
            val dbId = appContext.getString(R.string.firestore_database_id)
            FirebaseFirestore.getInstance(dbId)
        }.getOrNull()
    }

    private fun requireDb(): FirebaseFirestore =
        db ?: throw IllegalStateException("Firebase is not configured in this build.")

    private fun requireUserId(): String =
        AuthHelper.safeCurrentUser()?.uid
            ?: throw IllegalStateException("User must be signed in before accessing Firestore.")

    fun pairKey(uidA: String, uidB: String): String =
        if (uidA <= uidB) "${uidA}_${uidB}" else "${uidB}_${uidA}"

    private fun randomShortId(len: Int): String =
        UUID.randomUUID().toString().replace("-", "").take(len)

    fun observeMyUserProfile(uid: String): Flow<CloudUserProfile?> = callbackFlow {
        val firestore = db
        if (firestore == null) {
            trySend(null)
            awaitClose { }
            return@callbackFlow
        }
        val path = "users/$uid"
        val reg = firestore.collection("users").document(uid)
            .addSnapshotListener(MetadataChanges.EXCLUDE) { snap, err ->
                if (err != null) {
                    if (AuthHelper.safeCurrentUser()?.uid == uid) {
                        FirestoreErrorHandler.formatAndLog(err, FirestoreOpType.GET, path)
                    }
                    return@addSnapshotListener
                }
                val parsed = snap?.let { CloudUserProfile.fromDocument(it) }
                trySend(parsed)
            }
        awaitClose { reg.remove() }
    }

    fun observeGameConfig(uid: String): Flow<GameConfig> = callbackFlow {
        val firestore = db ?: run { trySend(GameConfig.DEFAULT); awaitClose { }; return@callbackFlow }
        val path = "config/gameSettings"
        val reg = firestore.collection("config").document("gameSettings")
            .addSnapshotListener(MetadataChanges.EXCLUDE) { snap, err ->
                if (err != null) {
                    if (AuthHelper.safeCurrentUser()?.uid == uid) {
                        FirestoreErrorHandler.formatAndLog(err, FirestoreOpType.GET, path)
                    }
                    return@addSnapshotListener
                }
                val cfg = snap?.let { GameConfig.fromDocument(it) } ?: GameConfig.DEFAULT
                trySend(cfg)
            }
        awaitClose { reg.remove() }
    }

    fun observePublicLeaderboard(uid: String): Flow<List<PublicPlayerCard>> = callbackFlow {
        val firestore = db ?: run { trySend(emptyList()); awaitClose { }; return@callbackFlow }
        val path = "players"
        val q: Query = firestore.collection("players")
            .whereEqualTo("publicVisible", true)
            .limit(100)
        val reg = q.addSnapshotListener(MetadataChanges.EXCLUDE) { snap, err ->
            if (err != null) {
                if (AuthHelper.safeCurrentUser()?.uid == uid) {
                    FirestoreErrorHandler.formatAndLog(err, FirestoreOpType.LIST, path)
                }
                return@addSnapshotListener
            }
            val list = snap?.documents?.mapNotNull { PublicPlayerCard.fromDocument(it) }
                .orEmpty()
                .sortedWith(
                    compareByDescending<PublicPlayerCard> { it.totalStars }
                        .thenByDescending { it.bestScore }
                        .thenByDescending { it.highestUnlockedLevel }
                )
            trySend(list)
        }
        awaitClose { reg.remove() }
    }

    fun observeActiveEvents(uid: String): Flow<List<LiveEvent>> = callbackFlow {
        val firestore = db ?: run { trySend(emptyList()); awaitClose { }; return@callbackFlow }
        val path = "events"
        val q = firestore.collection("events").whereEqualTo("activeFlag", true)
        val reg = q.addSnapshotListener(MetadataChanges.EXCLUDE) { snap, err ->
            if (err != null) {
                if (AuthHelper.safeCurrentUser()?.uid == uid) {
                    FirestoreErrorHandler.formatAndLog(err, FirestoreOpType.LIST, path)
                }
                return@addSnapshotListener
            }
            val list = snap?.documents?.mapNotNull { LiveEvent.fromDocument(it) }
                .orEmpty()
                .sortedBy { it.category }
            trySend(list)
        }
        awaitClose { reg.remove() }
    }

    fun observeAllEventsAdmin(uid: String): Flow<List<LiveEvent>> = callbackFlow {
        val firestore = db ?: run { trySend(emptyList()); awaitClose { }; return@callbackFlow }
        val path = "events"
        val reg = firestore.collection("events").addSnapshotListener(MetadataChanges.EXCLUDE) { snap, err ->
            if (err != null) {
                if (AuthHelper.safeCurrentUser()?.uid == uid) {
                    FirestoreErrorHandler.formatAndLog(err, FirestoreOpType.LIST, path)
                }
                return@addSnapshotListener
            }
            val list = snap?.documents?.mapNotNull { LiveEvent.fromDocument(it) }
                .orEmpty()
                .sortedByDescending { it.updatedAtMs }
            trySend(list)
        }
        awaitClose { reg.remove() }
    }

    fun observeAllUsersAdmin(uid: String): Flow<List<CloudUserProfile>> = callbackFlow {
        val firestore = db ?: run { trySend(emptyList()); awaitClose { }; return@callbackFlow }
        val path = "users"
        val reg = firestore.collection("users").limit(100)
            .addSnapshotListener(MetadataChanges.EXCLUDE) { snap, err ->
                if (err != null) {
                    if (AuthHelper.safeCurrentUser()?.uid == uid) {
                        FirestoreErrorHandler.formatAndLog(err, FirestoreOpType.LIST, path)
                    }
                    return@addSnapshotListener
                }
                val list = snap?.documents?.mapNotNull { CloudUserProfile.fromDocument(it) }
                    .orEmpty()
                    .sortedByDescending { it.totalStars }
                trySend(list)
            }
        awaitClose { reg.remove() }
    }

    fun observeMyFriendships(uid: String): Flow<List<Friendship>> = callbackFlow {
        val firestore = db ?: run { trySend(emptyList()); awaitClose { }; return@callbackFlow }
        val path = "friendships"
        val q = firestore.collection("friendships").whereArrayContains("memberUids", uid)
        val reg = q.addSnapshotListener(MetadataChanges.EXCLUDE) { snap, err ->
            if (err != null) {
                if (AuthHelper.safeCurrentUser()?.uid == uid) {
                    FirestoreErrorHandler.formatAndLog(err, FirestoreOpType.LIST, path)
                }
                return@addSnapshotListener
            }
            val list = snap?.documents?.mapNotNull { Friendship.fromDocument(it) }.orEmpty()
            trySend(list)
        }
        awaitClose { reg.remove() }
    }

    fun observeFriendMessages(chatId: String, uid: String): Flow<List<ChatMessage>> = callbackFlow {
        val firestore = db ?: run { trySend(emptyList()); awaitClose { }; return@callbackFlow }
        val path = "friendChats/$chatId/messages"
        val q = firestore.collection("friendChats").document(chatId).collection("messages")
            .whereArrayContains("memberUids", uid)
        val reg = q.addSnapshotListener(MetadataChanges.EXCLUDE) { snap, err ->
            if (err != null) {
                if (AuthHelper.safeCurrentUser()?.uid == uid) {
                    FirestoreErrorHandler.formatAndLog(err, FirestoreOpType.LIST, path)
                }
                return@addSnapshotListener
            }
            val list = snap?.documents?.mapNotNull { ChatMessage.fromDocument(it) }
                .orEmpty()
                .sortedBy { it.createdAtMs }
            trySend(list)
        }
        awaitClose { reg.remove() }
    }

    fun observeOpenClans(uid: String): Flow<List<Clan>> = callbackFlow {
        val firestore = db ?: run { trySend(emptyList()); awaitClose { }; return@callbackFlow }
        val path = "clans"
        val q = firestore.collection("clans").whereEqualTo("openToJoin", true).limit(50)
        val reg = q.addSnapshotListener(MetadataChanges.EXCLUDE) { snap, err ->
            if (err != null) {
                if (AuthHelper.safeCurrentUser()?.uid == uid) {
                    FirestoreErrorHandler.formatAndLog(err, FirestoreOpType.LIST, path)
                }
                return@addSnapshotListener
            }
            val list = snap?.documents?.mapNotNull { Clan.fromDocument(it) }
                .orEmpty()
                .sortedByDescending { it.totalStars }
            trySend(list)
        }
        awaitClose { reg.remove() }
    }

    fun observeMyClans(uid: String): Flow<List<Clan>> = callbackFlow {
        val firestore = db ?: run { trySend(emptyList()); awaitClose { }; return@callbackFlow }
        val path = "clans"
        val q = firestore.collection("clans").whereArrayContains("memberUids", uid)
        val reg = q.addSnapshotListener(MetadataChanges.EXCLUDE) { snap, err ->
            if (err != null) {
                if (AuthHelper.safeCurrentUser()?.uid == uid) {
                    FirestoreErrorHandler.formatAndLog(err, FirestoreOpType.LIST, path)
                }
                return@addSnapshotListener
            }
            val list = snap?.documents?.mapNotNull { Clan.fromDocument(it) }.orEmpty()
            trySend(list)
        }
        awaitClose { reg.remove() }
    }

    fun observeClanMessages(clanId: String, uid: String): Flow<List<ChatMessage>> = callbackFlow {
        val firestore = db ?: run { trySend(emptyList()); awaitClose { }; return@callbackFlow }
        val path = "clans/$clanId/messages"
        val q = firestore.collection("clans").document(clanId).collection("messages")
            .whereArrayContains("memberUids", uid)
        val reg = q.addSnapshotListener(MetadataChanges.EXCLUDE) { snap, err ->
            if (err != null) {
                if (AuthHelper.safeCurrentUser()?.uid == uid) {
                    FirestoreErrorHandler.formatAndLog(err, FirestoreOpType.LIST, path)
                }
                return@addSnapshotListener
            }
            val list = snap?.documents?.mapNotNull { ChatMessage.fromDocument(it) }
                .orEmpty()
                .sortedBy { it.createdAtMs }
            trySend(list)
        }
        awaitClose { reg.remove() }
    }

    suspend fun syncProfileToCloud(
        profile: PlayerProfile,
        fallbackDisplayName: String,
        clanId: String? = null,
        clanName: String? = null
    ): CloudUserProfile? {
        var path = "users"
        try {
            val uid = requireUserId()
            val userRef = requireDb().collection("users").document(uid)
            val playerRef = requireDb().collection("players").document(uid)
            path = userRef.path

            val safeName = (profile.displayName.trim().ifBlank { fallbackDisplayName.trim() }.ifBlank { "Royal Hero" }).take(40)
            val safeAvatar = AvatarCatalog.normalizeAvatarId(profile.equippedAvatarId).take(50)
            val safeFrame = profile.equippedFrameId?.trim()?.take(50) ?: ""
            val maxCatalogLevel = maxOf(200, LevelCatalog.levelCatalog.size)
            val safeLevel = profile.highestUnlockedLevel.coerceIn(1, maxCatalogLevel)
            val totalStars = profile.totalStars.coerceIn(0, minOf(3000, maxCatalogLevel * 3))
            val bestScore = profile.bestTotalScore.coerceIn(0, 100_000_000)
            val unlockedAvatars = AvatarCatalog.computeUnlockedAvatars(profile).take(20)
            val xpTotal = AvatarFrameCatalog.computeXpProgress(profile).totalXp.coerceIn(0, 100_000_000)
            val safeFrameShards = profile.frameShards.entries.associate { (k, v) -> k to v.coerceIn(0, 500) }
            val safeUnlockedFrames = profile.unlockedFrames.take(12)
            val safeClaimedFrameRewards = profile.claimedFrameRewardIds.take(200)
            val safeBlockedUids = profile.blockedUids.take(100)

            val safePowerUps = PowerUpType.ALL.associate { pu ->
                pu.name to (profile.powerUps[pu] ?: 0).coerceIn(0, 99999)
            }
            val safeStarsMap = profile.levelStars.entries.associate { (k, v) ->
                k.toString() to v.coerceIn(0, 3)
            }
            val safeScoresMap = profile.levelBestScores.entries.associate { (k, v) ->
                k.toString() to v.coerceIn(0, 100_000_000)
            }
            val safeRelicsMap = profile.relicLevels.entries.associate { (k, v) ->
                k to v.coerceIn(1, 3)
            }

            val existingUserSnap = userRef.get().await()
            val existingPlayerSnap = playerRef.get().await()

            val existingClanId = existingUserSnap.getString("clanId")?.takeIf { it.isNotBlank() }
            val existingClanName = existingUserSnap.getString("clanName")?.takeIf { it.isNotBlank() }
            val effectiveClanId = clanId?.trim()?.takeIf { it.isNotBlank() }?.take(128) ?: existingClanId
            val effectiveClanName = clanName?.trim()?.takeIf { it.isNotBlank() }?.take(40) ?: existingClanName
            val effectivePlayerCode = existingUserSnap.getString("playerCode")?.takeIf { it.isNotBlank() }
                ?: profile.playerCode.trim().takeIf { it.isNotBlank() }
                ?: generateDeterministicPlayerCode(uid)

            if (!existingUserSnap.exists()) {
                val createUserMap = hashMapOf<String, Any>(
                    "userId" to uid,
                    "playerCode" to effectivePlayerCode,
                    "displayName" to safeName,
                    "nameLocked" to profile.nameLocked,
                    "nameChangeCards" to profile.nameChangeCards.coerceIn(0, 999),
                    "bannedUntilEpochMs" to 0L,
                    "banReason" to "",
                    "readPublicMailIds" to profile.readPublicMailIds.take(200),
                    "claimedPublicMailIds" to profile.claimedPublicMailIds.take(200),
                    "redeemedGiftCodes" to profile.redeemedGiftCodes.take(200),
                    "equippedAvatarId" to safeAvatar,
                    "equippedFrameId" to safeFrame,
                    "xp" to xpTotal,
                    "unlockedFrames" to safeUnlockedFrames,
                    "frameShards" to safeFrameShards,
                    "claimedFrameRewardIds" to safeClaimedFrameRewards,
                    "publicVisible" to profile.profilePublicVisible,
                    "blockedUids" to safeBlockedUids,
                    "highestUnlockedLevel" to safeLevel,
                    "coins" to profile.coins.coerceIn(0, 10_000_000),
                    "totalStars" to totalStars,
                    "bestScore" to bestScore,
                    "nightmaresCleared" to profile.clearedNightmares.size.coerceIn(0, 100),
                    "totalPiecesMatched" to profile.totalPiecesMatched.coerceIn(0, 1_000_000_000),
                    "totalSpecialsForged" to profile.totalSpecialsForged.coerceIn(0, 1_000_000_000),
                    "totalObstaclesBroken" to profile.totalObstaclesBroken.coerceIn(0, 1_000_000_000),
                    "totalLevelsWon" to profile.totalLevelsWon.coerceIn(0, 1_000_000),
                    "dailyStreakDay" to profile.dailyStreakDay.coerceIn(1, 7),
                    "lastDailyClaimEpochDay" to profile.lastDailyClaimEpochDay,
                    "accountStatus" to "ACTIVE",
                    "powerUps" to safePowerUps,
                    "levelStars" to safeStarsMap,
                    "levelBestScores" to safeScoresMap,
                    "relicLevels" to safeRelicsMap,
                    "equippedRelicIds" to profile.equippedRelicIds.take(5),
                    "unlockedAvatars" to unlockedAvatars,
                    "claimedQuestIds" to profile.claimedQuestIds.take(50),
                    "claimedAchievementIds" to profile.claimedAchievementIds.take(80),
                    "claimedEventIds" to profile.claimedEventIds.take(100),
                    "skippedLevels" to profile.skippedLevels.take(500),
                    "clearedNightmares" to profile.clearedNightmares.map { it.name }.take(100),
                    "claimedMilestoneLevels" to profile.claimedMilestoneLevels.take(100),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                effectiveClanId?.let { createUserMap["clanId"] = it }
                effectiveClanName?.let { createUserMap["clanName"] = it }
                userRef.set(createUserMap).await()
            } else {
                val status = existingUserSnap.getString("accountStatus") ?: "ACTIVE"
                val bannedUntil = (existingUserSnap.get("bannedUntilEpochMs") as? Number)?.toLong() ?: 0L
                val isCurrentlyBanned = status == "SUSPENDED" || bannedUntil > System.currentTimeMillis()
                if (!isCurrentlyBanned) {
                    val updateUserMap = hashMapOf<String, Any>(
                        "playerCode" to effectivePlayerCode,
                        "displayName" to safeName,
                        "nameLocked" to (existingUserSnap.getBoolean("nameLocked") ?: profile.nameLocked),
                        "nameChangeCards" to profile.nameChangeCards.coerceIn(0, 999),
                        "readPublicMailIds" to profile.readPublicMailIds.take(200),
                        "claimedPublicMailIds" to profile.claimedPublicMailIds.take(200),
                        "redeemedGiftCodes" to profile.redeemedGiftCodes.take(200),
                        "equippedAvatarId" to safeAvatar,
                        "equippedFrameId" to safeFrame,
                        "xp" to xpTotal,
                        "unlockedFrames" to safeUnlockedFrames,
                        "frameShards" to safeFrameShards,
                        "claimedFrameRewardIds" to safeClaimedFrameRewards,
                        "publicVisible" to profile.profilePublicVisible,
                        "blockedUids" to safeBlockedUids,
                        "highestUnlockedLevel" to safeLevel,
                        "coins" to profile.coins.coerceIn(0, 10_000_000),
                        "totalStars" to totalStars,
                        "bestScore" to bestScore,
                        "nightmaresCleared" to profile.clearedNightmares.size.coerceIn(0, 100),
                        "totalPiecesMatched" to profile.totalPiecesMatched.coerceIn(0, 1_000_000_000),
                        "totalSpecialsForged" to profile.totalSpecialsForged.coerceIn(0, 1_000_000_000),
                        "totalObstaclesBroken" to profile.totalObstaclesBroken.coerceIn(0, 1_000_000_000),
                        "totalLevelsWon" to profile.totalLevelsWon.coerceIn(0, 1_000_000),
                        "dailyStreakDay" to profile.dailyStreakDay.coerceIn(1, 7),
                        "lastDailyClaimEpochDay" to profile.lastDailyClaimEpochDay,
                        "powerUps" to safePowerUps,
                        "levelStars" to safeStarsMap,
                        "levelBestScores" to safeScoresMap,
                        "relicLevels" to safeRelicsMap,
                        "equippedRelicIds" to profile.equippedRelicIds.take(5),
                        "unlockedAvatars" to unlockedAvatars,
                        "claimedQuestIds" to profile.claimedQuestIds.take(50),
                        "claimedAchievementIds" to profile.claimedAchievementIds.take(80),
                        "claimedEventIds" to profile.claimedEventIds.take(100),
                        "skippedLevels" to profile.skippedLevels.take(500),
                        "clearedNightmares" to profile.clearedNightmares.map { it.name }.take(100),
                        "claimedMilestoneLevels" to profile.claimedMilestoneLevels.take(100),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                    effectiveClanId?.let { updateUserMap["clanId"] = it }
                    effectiveClanName?.let { updateUserMap["clanName"] = it }
                    userRef.update(updateUserMap).await()
                }
            }

            path = playerRef.path
            if (!existingPlayerSnap.exists()) {
                val createPlayerMap = hashMapOf<String, Any>(
                    "userId" to uid,
                    "playerCode" to effectivePlayerCode,
                    "displayName" to safeName,
                    "equippedAvatarId" to safeAvatar,
                    "equippedFrameId" to safeFrame,
                    "xp" to xpTotal,
                    "totalStars" to totalStars,
                    "bestScore" to bestScore,
                    "highestUnlockedLevel" to safeLevel,
                    "nightmaresCleared" to profile.clearedNightmares.size.coerceIn(0, 100),
                    "accountStatus" to "ACTIVE",
                    "publicVisible" to profile.profilePublicVisible,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                effectiveClanId?.let { createPlayerMap["clanId"] = it }
                effectiveClanName?.let { createPlayerMap["clanName"] = it }
                playerRef.set(createPlayerMap).await()
            } else {
                val pStatus = existingPlayerSnap.getString("accountStatus") ?: "ACTIVE"
                if (pStatus != "SUSPENDED") {
                    val updatePlayerMap = hashMapOf<String, Any>(
                        "playerCode" to effectivePlayerCode,
                        "displayName" to safeName,
                        "equippedAvatarId" to safeAvatar,
                        "equippedFrameId" to safeFrame,
                        "xp" to xpTotal,
                        "totalStars" to totalStars,
                        "bestScore" to bestScore,
                        "highestUnlockedLevel" to safeLevel,
                        "nightmaresCleared" to profile.clearedNightmares.size.coerceIn(0, 100),
                        "publicVisible" to profile.profilePublicVisible,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                    effectiveClanId?.let { updatePlayerMap["clanId"] = it }
                    effectiveClanName?.let { updatePlayerMap["clanName"] = it }
                    playerRef.update(updatePlayerMap).await()
                }
            }

            path = userRef.path
            val latest = userRef.get().await()
            return CloudUserProfile.fromDocument(latest)
        } catch (e: Exception) {
            FirestoreErrorHandler.formatAndLog(e, FirestoreOpType.WRITE, path)
            throw e
        }
    }

    suspend fun updateIdentity(
        displayName: String,
        avatarId: String,
        frameId: String? = null,
        nameLocked: Boolean? = null,
        nameChangeCards: Int? = null
    ) {
        var path = "users"
        try {
            val uid = requireUserId()
            val safeName = displayName.trim().take(40)
            require(safeName.isNotEmpty()) { "Display name cannot be empty" }
            val safeAvatar = AvatarCatalog.normalizeAvatarId(avatarId).take(50)
            val safeFrame = frameId?.trim()?.take(50) ?: ""

            val userRef = requireDb().collection("users").document(uid)
            path = userRef.path
            if (userRef.get().await().exists()) {
                val userPatch = hashMapOf<String, Any>(
                    "displayName" to safeName,
                    "equippedAvatarId" to safeAvatar,
                    "equippedFrameId" to safeFrame,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                nameLocked?.let { userPatch["nameLocked"] = it }
                nameChangeCards?.let { userPatch["nameChangeCards"] = it.coerceIn(0, 999) }
                userRef.update(userPatch).await()
            }

            val playerRef = requireDb().collection("players").document(uid)
            path = playerRef.path
            if (playerRef.get().await().exists()) {
                playerRef.update(
                    mapOf(
                        "displayName" to safeName,
                        "equippedAvatarId" to safeAvatar,
                        "equippedFrameId" to safeFrame,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
        } catch (e: Exception) {
            FirestoreErrorHandler.formatAndLog(e, FirestoreOpType.UPDATE, path)
            throw e
        }
    }

    suspend fun updateProfilePrivacy(publicVisible: Boolean) {
        var path = "users"
        try {
            val uid = requireUserId()
            val userRef = requireDb().collection("users").document(uid)
            path = userRef.path
            if (userRef.get().await().exists()) {
                userRef.update(mapOf("publicVisible" to publicVisible, "updatedAt" to FieldValue.serverTimestamp())).await()
            }
            val playerRef = requireDb().collection("players").document(uid)
            path = playerRef.path
            if (playerRef.get().await().exists()) {
                playerRef.update(mapOf("publicVisible" to publicVisible, "updatedAt" to FieldValue.serverTimestamp())).await()
            }
        } catch (e: Exception) {
            FirestoreErrorHandler.formatAndLog(e, FirestoreOpType.UPDATE, path)
            throw e
        }
    }

    suspend fun updateBlockedUids(blockedUids: List<String>) {
        val uid = requireUserId()
        val path = "users/$uid"
        try {
            val userRef = requireDb().collection("users").document(uid)
            if (userRef.get().await().exists()) {
                userRef.update(
                    mapOf(
                        "blockedUids" to blockedUids.distinct().take(100),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
        } catch (e: Exception) {
            FirestoreErrorHandler.formatAndLog(e, FirestoreOpType.UPDATE, path)
            throw e
        }
    }

    suspend fun sendFriendRequest(myCard: PublicPlayerCard, targetCard: PublicPlayerCard) {
        var path = "friendships"
        try {
            val uid = requireUserId()
            require(uid != targetCard.userId) { "Cannot add yourself as friend" }
            val pairId = pairKey(uid, targetCard.userId)
            val docRef = requireDb().collection("friendships").document(pairId)
            path = docRef.path
            if (docRef.get().await().exists()) return

            docRef.set(
                mapOf(
                    "requesterUid" to uid,
                    "recipientUid" to targetCard.userId,
                    "memberUids" to listOf(uid, targetCard.userId),
                    "requesterName" to myCard.displayName.trim().ifBlank { "Hero" }.take(40),
                    "recipientName" to targetCard.displayName.trim().ifBlank { "Friend" }.take(40),
                    "requesterAvatarId" to myCard.equippedAvatarId.trim().ifBlank { "avatar_prince" }.take(50),
                    "recipientAvatarId" to targetCard.equippedAvatarId.trim().ifBlank { "avatar_prince" }.take(50),
                    "status" to "PENDING",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        } catch (e: Exception) {
            FirestoreErrorHandler.formatAndLog(e, FirestoreOpType.CREATE, path)
            throw e
        }
    }

    suspend fun acceptFriendRequest(friendshipId: String) {
        val path = "friendships/$friendshipId"
        try {
            requireUserId()
            require(friendshipId.isNotBlank()) { "Invalid friendship ID" }
            requireDb().collection("friendships").document(friendshipId).update(
                mapOf(
                    "status" to "ACCEPTED",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        } catch (e: Exception) {
            FirestoreErrorHandler.formatAndLog(e, FirestoreOpType.UPDATE, path)
            throw e
        }
    }

    suspend fun removeFriendship(friendshipId: String) {
        val path = "friendships/$friendshipId"
        try {
            requireUserId()
            requireDb().collection("friendships").document(friendshipId).delete().await()
        } catch (e: Exception) {
            FirestoreErrorHandler.formatAndLog(e, FirestoreOpType.DELETE, path)
            throw e
        }
    }

    suspend fun sendFriendMessage(
        chatId: String,
        myCard: PublicPlayerCard,
        memberUids: List<String>,
        text: String
    ) {
        var path = "friendChats/$chatId/messages"
        try {
            val uid = requireUserId()
            val trimmed = text.trim().take(400)
            require(trimmed.isNotEmpty()) { "Message cannot be empty" }
            require(memberUids.size == 2 && uid in memberUids) { "Invalid chat members" }
            val msgId = "msg_${randomShortId(16)}"
            val docRef = requireDb().collection("friendChats").document(chatId).collection("messages").document(msgId)
            path = docRef.path
            docRef.set(
                mapOf(
                    "senderUid" to uid,
                    "senderName" to myCard.displayName.trim().ifBlank { "Hero" }.take(40),
                    "senderAvatarId" to myCard.equippedAvatarId.trim().ifBlank { "avatar_prince" }.take(50),
                    "text" to trimmed,
                    "memberUids" to memberUids,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
        } catch (e: Exception) {
            FirestoreErrorHandler.formatAndLog(e, FirestoreOpType.CREATE, path)
            throw e
        }
    }

    suspend fun createClan(
        myCard: PublicPlayerCard,
        name: String,
        description: String,
        emblemId: String,
        openToJoin: Boolean = true
    ): String {
        var path = "clans"
        try {
            val uid = requireUserId()
            val cleanName = name.trim().take(32)
            require(cleanName.length >= 2) { "Group name must be at least 2 characters" }
            val cleanDesc = description.trim().take(160)
            val clanId = "clan_${randomShortId(14)}"
            val docRef = requireDb().collection("clans").document(clanId)
            path = docRef.path

            docRef.set(
                mapOf(
                    "name" to cleanName,
                    "description" to cleanDesc,
                    "emblemId" to emblemId.trim().ifBlank { "avatar_knight" }.take(50),
                    "ownerUid" to uid,
                    "memberUids" to listOf(uid),
                    "memberCount" to 1,
                    "totalStars" to myCard.totalStars.coerceIn(0, 100_000),
                    "openToJoin" to openToJoin,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            path = "users/$uid"
            requireDb().collection("users").document(uid).update(
                mapOf("clanId" to clanId, "clanName" to cleanName, "updatedAt" to FieldValue.serverTimestamp())
            ).await()

            path = "players/$uid"
            requireDb().collection("players").document(uid).update(
                mapOf("clanId" to clanId, "clanName" to cleanName, "updatedAt" to FieldValue.serverTimestamp())
            ).await()

            return clanId
        } catch (e: Exception) {
            FirestoreErrorHandler.formatAndLog(e, FirestoreOpType.CREATE, path)
            throw e
        }
    }

    suspend fun joinClan(clan: Clan, myCard: PublicPlayerCard) {
        var path = "clans/${clan.id}"
        try {
            val uid = requireUserId()
            require(clan.id.isNotBlank()) { "Invalid clan ID" }
            if (uid in clan.memberUids) return
            require(clan.memberUids.size < 30) { "Group is full" }
            val nextMembers = (clan.memberUids + uid).distinct()
            val nextStars = (clan.totalStars + myCard.totalStars).coerceIn(0, 100_000)

            requireDb().collection("clans").document(clan.id).update(
                mapOf(
                    "memberUids" to nextMembers,
                    "memberCount" to nextMembers.size,
                    "totalStars" to nextStars,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            path = "users/$uid"
            requireDb().collection("users").document(uid).update(
                mapOf("clanId" to clan.id, "clanName" to clan.name.take(40), "updatedAt" to FieldValue.serverTimestamp())
            ).await()

            path = "players/$uid"
            requireDb().collection("players").document(uid).update(
                mapOf("clanId" to clan.id, "clanName" to clan.name.take(40), "updatedAt" to FieldValue.serverTimestamp())
            ).await()
        } catch (e: Exception) {
            FirestoreErrorHandler.formatAndLog(e, FirestoreOpType.UPDATE, path)
            throw e
        }
    }

    suspend fun leaveClan(clan: Clan, myCard: PublicPlayerCard) {
        var path = "clans/${clan.id}"
        try {
            val uid = requireUserId()
            require(clan.id.isNotBlank()) { "Invalid clan ID" }
            val clanRef = requireDb().collection("clans").document(clan.id)

            if (clan.ownerUid == uid) {
                clanRef.delete().await()
            } else {
                val nextMembers = clan.memberUids.filter { it != uid }
                val nextStars = maxOf(0, clan.totalStars - myCard.totalStars)
                clanRef.update(
                    mapOf(
                        "memberUids" to nextMembers,
                        "memberCount" to nextMembers.size,
                        "totalStars" to nextStars,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            path = "users/$uid"
            requireDb().collection("users").document(uid).update(
                mapOf("clanId" to "", "clanName" to "", "updatedAt" to FieldValue.serverTimestamp())
            ).await()

            path = "players/$uid"
            requireDb().collection("players").document(uid).update(
                mapOf("clanId" to "", "clanName" to "", "updatedAt" to FieldValue.serverTimestamp())
            ).await()
        } catch (e: Exception) {
            FirestoreErrorHandler.formatAndLog(e, FirestoreOpType.UPDATE, path)
            throw e
        }
    }

    suspend fun sendClanMessage(
        clanId: String,
        myCard: PublicPlayerCard,
        memberUids: List<String>,
        text: String
    ) {
        var path = "clans/$clanId/messages"
        try {
            val uid = requireUserId()
            val trimmed = text.trim().take(400)
            require(trimmed.isNotEmpty()) { "Message cannot be empty" }
            val safeMembers = (if (uid in memberUids) memberUids else memberUids + uid).distinct().take(30)
            val msgId = "msg_${randomShortId(16)}"
            val docRef = requireDb().collection("clans").document(clanId).collection("messages").document(msgId)
            path = docRef.path
            docRef.set(
                mapOf(
                    "senderUid" to uid,
                    "senderName" to myCard.displayName.trim().ifBlank { "Hero" }.take(40),
                    "senderAvatarId" to myCard.equippedAvatarId.trim().ifBlank { "avatar_prince" }.take(50),
                    "text" to trimmed,
                    "memberUids" to safeMembers,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
        } catch (e: Exception) {
            FirestoreErrorHandler.formatAndLog(e, FirestoreOpType.CREATE, path)
            throw e
        }
    }

    // --- Developer Control Panel Admin Operations ---

    suspend fun adminSaveConfig(config: GameConfig) {
        val path = "config/gameSettings"
        try {
            requireUserId()
            val docRef = requireDb().collection("config").document("gameSettings")
            val payload = hashMapOf<String, Any>(
                "guestMaxLevel" to config.guestMaxLevel.coerceIn(1, maxOf(200, LevelCatalog.levelCatalog.size)),
                "globalCoinMultiplier" to config.globalCoinMultiplier.coerceIn(1, 5),
                "announcementAr" to config.announcementAr.take(180),
                "announcementEn" to config.announcementEn.take(180),
                "seasonTitleAr" to config.seasonTitleAr.trim().ifBlank { "الموسم الأول" }.take(80),
                "seasonTitleEn" to config.seasonTitleEn.trim().ifBlank { "Season 1" }.take(80),
                "maintenanceMode" to config.maintenanceMode,
                "otaFeedUrl" to config.otaFeedUrl.trim().take(300),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (docRef.get().await().exists()) {
                docRef.update(payload).await()
            } else {
                docRef.set(payload).await()
            }
        } catch (e: Exception) {
            FirestoreErrorHandler.formatAndLog(e, FirestoreOpType.WRITE, path)
            throw e
        }
    }

    suspend fun adminUpsertEvent(event: LiveEvent) {
        var path = "events"
        try {
            requireUserId()
            val titleAr = event.titleAr.trim().take(80)
            val titleEn = event.titleEn.trim().take(80)
            require(titleAr.length >= 2 && titleEn.length >= 2) { "Event title must be at least 2 characters" }
            val eventId = event.id.trim().ifBlank { "evt_${randomShortId(12)}" }
            val docRef = requireDb().collection("events").document(eventId)
            path = docRef.path
            val existing = docRef.get().await()

            val common = hashMapOf<String, Any>(
                "titleAr" to titleAr,
                "titleEn" to titleEn,
                "descriptionAr" to event.descriptionAr.take(200),
                "descriptionEn" to event.descriptionEn.take(200),
                "category" to EventCategory.safeParse(event.category).name,
                "goalKind" to EventGoalKind.safeParse(event.goalKind).name,
                "targetCount" to event.targetCount.coerceIn(1, 100_000),
                "rewardCoins" to event.rewardCoins.coerceIn(0, 100_000),
                "rewardPowerUp" to (event.rewardPowerUp.trim().ifBlank { "NONE" }),
                "activeFlag" to event.activeFlag,
                "scheduleLabel" to event.scheduleLabel.trim().ifBlank { "24h" }.take(60),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (!existing.exists()) {
                common["createdAt"] = FieldValue.serverTimestamp()
                docRef.set(common).await()
            } else {
                docRef.update(common).await()
            }
        } catch (e: Exception) {
            FirestoreErrorHandler.formatAndLog(e, FirestoreOpType.WRITE, path)
            throw e
        }
    }

    suspend fun adminDeleteEvent(eventId: String) {
        val path = "events/$eventId"
        try {
            requireUserId()
            require(eventId.isNotBlank()) { "Invalid event ID" }
            requireDb().collection("events").document(eventId).delete().await()
        } catch (e: Exception) {
            FirestoreErrorHandler.formatAndLog(e, FirestoreOpType.DELETE, path)
            throw e
        }
    }

    suspend fun adminSeedDefaultEvents() {
        val defaults = listOf(
            LiveEvent(
                id = "evt_daily_crown_sprint",
                titleAr = "سباق التاج اليومي",
                titleEn = "Daily Crown Sprint",
                descriptionAr = "طابق ١٢٠ قطعة اليوم للحصول على مكافأة ملكية",
                descriptionEn = "Match 120 pieces today for a royal bounty",
                category = "DAILY",
                goalKind = "MATCH_PIECES",
                targetCount = 120,
                rewardCoins = 180,
                rewardPowerUp = "ROYAL_HAMMER",
                activeFlag = true,
                scheduleLabel = "Daily • 24h"
            ),
            LiveEvent(
                id = "evt_weekly_star_crusade",
                titleAr = "حملة النجوم الأسبوعية",
                titleEn = "Weekly Star Crusade",
                descriptionAr = "اجمع ١٨ نجمة في خريطة المملكة هذا الأسبوع",
                descriptionEn = "Earn 18 stars across the Kingdom Map this week",
                category = "WEEKLY",
                goalKind = "COLLECT_STARS",
                targetCount = 18,
                rewardCoins = 420,
                rewardPowerUp = "SIEGE_BOMB",
                activeFlag = true,
                scheduleLabel = "Weekly • 7d"
            ),
            LiveEvent(
                id = "evt_seasonal_king_valor",
                titleAr = "موسم بسالة الملك",
                titleEn = "Season of King's Valor",
                descriptionAr = "تجاوز مرحلتين من إنقاذ الملك لفتح جائزة الموسم",
                descriptionEn = "Complete 2 King's Rescue stages for the seasonal chest",
                category = "SEASONAL",
                goalKind = "CLEAR_NIGHTMARES",
                targetCount = 2,
                rewardCoins = 850,
                rewardPowerUp = "KINGS_SEAL",
                activeFlag = true,
                scheduleLabel = "Season 1"
            )
        )
        for (evt in defaults) {
            adminUpsertEvent(evt)
        }
    }

    suspend fun adminUpdatePlayerAccount(
        targetUser: CloudUserProfile,
        newCoins: Int,
        newHighestLevel: Int,
        newStatus: AccountStatus,
        powerUpGift: Int = 0
    ) {
        adminUpdateFullPlayerProfile(
            targetUser = targetUser,
            newPlayerCode = targetUser.playerCode,
            newDisplayName = targetUser.displayName,
            newAvatarId = targetUser.equippedAvatarId,
            newFrameId = targetUser.equippedFrameId,
            newCoins = newCoins,
            newHighestLevel = newHighestLevel,
            newStatus = newStatus,
            newNameChangeCards = targetUser.nameChangeCards,
            powerUpGift = powerUpGift
        )
    }

    suspend fun adminUpdateFullPlayerProfile(
        targetUser: CloudUserProfile,
        newPlayerCode: String,
        newDisplayName: String,
        newAvatarId: String,
        newFrameId: String?,
        newCoins: Int,
        newHighestLevel: Int,
        newStatus: AccountStatus,
        newNameChangeCards: Int,
        powerUpGift: Int = 0
    ) {
        var path = "users/${targetUser.userId}"
        try {
            requireUserId()
            val safeUid = targetUser.userId
            require(safeUid.isNotBlank()) { "Invalid target userId" }
            val safeCode = newPlayerCode.trim().uppercase().take(16)
                .ifBlank { targetUser.playerCode.ifBlank { generateDeterministicPlayerCode(safeUid) } }
            val safeName = newDisplayName.trim().take(40).ifBlank { targetUser.displayName.ifBlank { "Royal Hero" } }
            val safeAvatar = AvatarCatalog.normalizeAvatarId(newAvatarId).take(50)
            val safeFrame = newFrameId?.trim()?.take(50) ?: ""
            val safeCards = newNameChangeCards.coerceIn(0, 999)
            val updatedPowerUps = PowerUpType.ALL.associate { pu ->
                pu.name to maxOf(0, (targetUser.powerUps[pu.name] ?: 0) + powerUpGift)
            }
            val safeCoins = newCoins.coerceIn(0, 10_000_000)
            val safeLevel = newHighestLevel.coerceIn(1, maxOf(200, LevelCatalog.levelCatalog.size))

            requireDb().collection("users").document(safeUid).update(
                mapOf(
                    "playerCode" to safeCode,
                    "displayName" to safeName,
                    "equippedAvatarId" to safeAvatar,
                    "equippedFrameId" to safeFrame,
                    "coins" to safeCoins,
                    "highestUnlockedLevel" to safeLevel,
                    "accountStatus" to newStatus.name,
                    "nameChangeCards" to safeCards,
                    "powerUps" to updatedPowerUps,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            path = "players/$safeUid"
            val playerDoc = requireDb().collection("players").document(safeUid)
            if (playerDoc.get().await().exists()) {
                playerDoc.update(
                    mapOf(
                        "playerCode" to safeCode,
                        "displayName" to safeName,
                        "equippedAvatarId" to safeAvatar,
                        "equippedFrameId" to safeFrame,
                        "highestUnlockedLevel" to safeLevel,
                        "accountStatus" to newStatus.name,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
        } catch (e: Exception) {
            FirestoreErrorHandler.formatAndLog(e, FirestoreOpType.UPDATE, path)
            throw e
        }
    }

    suspend fun adminApplyTimedBan(
        targetUid: String,
        durationMs: Long?,
        reason: String
    ) {
        var path = "users/$targetUid"
        try {
            requireUserId()
            require(targetUid.isNotBlank()) { "Invalid target UID" }
            val now = System.currentTimeMillis()
            val banUntil = if (durationMs == null || durationMs <= 0L) 0L else now + durationMs
            val nextStatus = if (banUntil > now) AccountStatus.SUSPENDED.name else AccountStatus.ACTIVE.name
            val cleanReason = if (banUntil > now) reason.trim().take(200) else ""

            requireDb().collection("users").document(targetUid).update(
                mapOf(
                    "accountStatus" to nextStatus,
                    "bannedUntilEpochMs" to banUntil,
                    "banReason" to cleanReason,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            path = "players/$targetUid"
            val playerDoc = requireDb().collection("players").document(targetUid)
            if (playerDoc.get().await().exists()) {
                playerDoc.update(
                    mapOf(
                        "accountStatus" to nextStatus,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
        } catch (e: Exception) {
            FirestoreErrorHandler.formatAndLog(e, FirestoreOpType.UPDATE, path)
            throw e
        }
    }

    suspend fun adminBroadcastGiftToAllUsers(
        coinsBonus: Int,
        powerUpBonus: PowerUpType?,
        powerUpQty: Int,
        nameCardBonus: Int,
        mailTitleAr: String,
        mailTitleEn: String,
        mailBodyAr: String,
        mailBodyEn: String,
        senderEmail: String
    ): Int {
        var path = "users"
        try {
            requireUserId()
            val snap = requireDb().collection("users").limit(200).get().await()
            val batch = requireDb().batch()
            var count = 0
            for (doc in snap.documents) {
                val curCoins = (doc.get("coins") as? Number)?.toInt() ?: 0
                val curCards = (doc.get("nameChangeCards") as? Number)?.toInt() ?: 0
                val curPower = ((doc.get("powerUps") as? Map<*, *>)?.entries?.mapNotNull { (k, v) ->
                    val key = k as? String ?: return@mapNotNull null
                    val value = (v as? Number)?.toInt() ?: return@mapNotNull null
                    key to value
                }?.toMap() ?: emptyMap()).toMutableMap()
                if (powerUpBonus != null && powerUpQty > 0) {
                    curPower[powerUpBonus.name] = (curPower[powerUpBonus.name] ?: 0) + powerUpQty
                }
                batch.update(
                    doc.reference,
                    mapOf(
                        "coins" to (curCoins + coinsBonus.coerceAtLeast(0)).coerceAtMost(10_000_000),
                        "nameChangeCards" to (curCards + nameCardBonus.coerceAtLeast(0)).coerceAtMost(999),
                        "powerUps" to curPower,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                count++
            }
            if (count > 0) {
                batch.commit().await()
            }
            if (mailTitleAr.isNotBlank() || mailTitleEn.isNotBlank()) {
                path = "publicMail"
                adminPublishPublicMail(
                    PublicMailItem(
                        titleAr = mailTitleAr.ifBlank { mailTitleEn },
                        titleEn = mailTitleEn.ifBlank { mailTitleAr },
                        bodyAr = mailBodyAr.ifBlank { mailBodyEn },
                        bodyEn = mailBodyEn.ifBlank { mailBodyAr },
                        category = "REWARD",
                        senderEmail = senderEmail
                    )
                )
            }
            return count
        } catch (e: Exception) {
            FirestoreErrorHandler.formatAndLog(e, FirestoreOpType.WRITE, path)
            throw e
        }
    }

    // --- Public Royal Mail, Gift Codes & Support/Hacker Reports ---

    fun observePublicMail(uid: String): Flow<List<PublicMailItem>> = callbackFlow {
        val firestore = db ?: run { trySend(emptyList()); awaitClose { }; return@callbackFlow }
        val path = "publicMail"
        val reg = firestore.collection("publicMail")
            .whereArrayContainsAny("audience", listOf("ALL", uid))
            .limit(40)
            .addSnapshotListener(MetadataChanges.EXCLUDE) { snap, err ->
                if (err != null) {
                    if (AuthHelper.safeCurrentUser()?.uid == uid) {
                        FirestoreErrorHandler.formatAndLog(err, FirestoreOpType.LIST, path)
                    }
                    return@addSnapshotListener
                }
                val list = snap?.documents?.mapNotNull { PublicMailItem.fromDocument(it) }
                    .orEmpty()
                    .filter { it.targetUid == null || it.targetUid == uid }
                    .sortedByDescending { it.createdAtMs }
                trySend(list)
            }
        awaitClose { reg.remove() }
    }

    suspend fun adminPublishPublicMail(mail: PublicMailItem) {
        var path = "publicMail"
        try {
            requireUserId()
            val id = mail.id.trim().ifBlank { "mail_${randomShortId(12)}" }
            val docRef = requireDb().collection("publicMail").document(id)
            path = docRef.path
            val cleanTarget = mail.targetUid?.trim()?.takeIf { it.isNotBlank() }
            val audience = if (cleanTarget == null) listOf("ALL") else listOf(cleanTarget)
            val payload = hashMapOf<String, Any>(
                "titleAr" to mail.titleAr.trim().take(100),
                "titleEn" to mail.titleEn.trim().take(100),
                "bodyAr" to mail.bodyAr.trim().take(500),
                "bodyEn" to mail.bodyEn.trim().take(500),
                "category" to mail.category.trim().ifBlank { "NOTICE" },
                "rewardCoins" to mail.rewardCoins.coerceIn(0, 100_000),
                "rewardPowerUp" to mail.rewardPowerUp.trim().ifBlank { "NONE" },
                "rewardPowerUpCount" to mail.rewardPowerUpCount.coerceIn(0, 20),
                "rewardNameChangeCards" to mail.rewardNameChangeCards.coerceIn(0, 10),
                "audience" to audience,
                "senderEmail" to mail.senderEmail.trim().take(80),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            mail.promoCode?.trim()?.takeIf { it.isNotBlank() }?.let { payload["promoCode"] = it.uppercase().take(32) }
            cleanTarget?.let { payload["targetUid"] = it }
            docRef.set(payload).await()
        } catch (e: Exception) {
            FirestoreErrorHandler.formatAndLog(e, FirestoreOpType.CREATE, path)
            throw e
        }
    }

    suspend fun adminDeletePublicMail(mailId: String) {
        val path = "publicMail/$mailId"
        try {
            requireUserId()
            requireDb().collection("publicMail").document(mailId).delete().await()
        } catch (e: Exception) {
            FirestoreErrorHandler.formatAndLog(e, FirestoreOpType.DELETE, path)
            throw e
        }
    }

    fun observeGiftCodesAdmin(uid: String): Flow<List<GiftCodeSpec>> = callbackFlow {
        val firestore = db ?: run { trySend(emptyList()); awaitClose { }; return@callbackFlow }
        val path = "giftCodes"
        val reg = firestore.collection("giftCodes")
            .limit(60)
            .addSnapshotListener(MetadataChanges.EXCLUDE) { snap, err ->
                if (err != null) {
                    if (AuthHelper.safeCurrentUser()?.uid == uid) {
                        FirestoreErrorHandler.formatAndLog(err, FirestoreOpType.LIST, path)
                    }
                    return@addSnapshotListener
                }
                val list = snap?.documents?.mapNotNull { GiftCodeSpec.fromDocument(it) }
                    .orEmpty()
                    .sortedByDescending { it.createdAtMs }
                trySend(list)
            }
        awaitClose { reg.remove() }
    }

    suspend fun adminUpsertGiftCode(spec: GiftCodeSpec) {
        val cleanCode = spec.code.trim().uppercase().replace(" ", "")
        require(cleanCode.length in 3..24) { "Code must be 3-24 characters" }
        val path = "giftCodes/$cleanCode"
        try {
            requireUserId()
            val docRef = requireDb().collection("giftCodes").document(cleanCode)
            val existing = docRef.get().await()
            val payload = hashMapOf<String, Any>(
                "code" to cleanCode,
                "rewardCoins" to spec.rewardCoins.coerceIn(0, 500_000),
                "rewardPowerUps" to spec.rewardPowerUps.mapValues { (_, v) -> v.coerceIn(0, 50) },
                "rewardNameChangeCards" to spec.rewardNameChangeCards.coerceIn(0, 20),
                "maxUses" to spec.maxUses.coerceIn(1, 1_000_000),
                "active" to spec.active,
                "expiresAtMs" to spec.expiresAtMs,
                "noteAr" to spec.noteAr.trim().take(120),
                "noteEn" to spec.noteEn.trim().take(120),
                "createdBy" to spec.createdBy.trim().take(80),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (!existing.exists()) {
                payload["usedCount"] = 0
                payload["createdAt"] = FieldValue.serverTimestamp()
                docRef.set(payload).await()
            } else {
                docRef.update(payload).await()
            }
        } catch (e: Exception) {
            FirestoreErrorHandler.formatAndLog(e, FirestoreOpType.WRITE, path)
            throw e
        }
    }

    suspend fun adminDeleteGiftCode(codeId: String) {
        val path = "giftCodes/$codeId"
        try {
            requireUserId()
            requireDb().collection("giftCodes").document(codeId).delete().await()
        } catch (e: Exception) {
            FirestoreErrorHandler.formatAndLog(e, FirestoreOpType.DELETE, path)
            throw e
        }
    }

    suspend fun redeemGiftCodeAtomic(rawCode: String): GiftCodeSpec {
        val cleanCode = rawCode.trim().uppercase().replace(" ", "")
        require(cleanCode.length >= 3) { "Invalid gift code" }
        val uid = requireUserId()
        val path = "giftCodes/$cleanCode"
        try {
            val firestore = requireDb()
            val codeRef = firestore.collection("giftCodes").document(cleanCode)
            val userRef = firestore.collection("users").document(uid)
            val now = System.currentTimeMillis()
            return firestore.runTransaction { tx ->
                val codeSnap = tx.get(codeRef)
                val spec = GiftCodeSpec.fromDocument(codeSnap) ?: error("CODE_NOT_FOUND")
                require(spec.active) { "CODE_INACTIVE" }
                require(spec.expiresAtMs == 0L || spec.expiresAtMs > now) { "CODE_EXPIRED" }
                require(spec.usedCount < spec.maxUses) { "CODE_LIMIT_REACHED" }

                val userSnap = tx.get(userRef)
                val redeemedList = (userSnap.get("redeemedGiftCodes") as? List<*>)
                    ?.mapNotNull { it as? String } ?: emptyList()
                require(cleanCode !in redeemedList) { "CODE_ALREADY_REDEEMED" }

                tx.update(codeRef, mapOf(
                    "usedCount" to spec.usedCount + 1,
                    "updatedAt" to FieldValue.serverTimestamp()
                ))
                tx.update(userRef, mapOf(
                    "redeemedGiftCodes" to (redeemedList + cleanCode).takeLast(200),
                    "updatedAt" to FieldValue.serverTimestamp()
                ))
                spec
            }.await()
        } catch (e: Exception) {
            FirestoreErrorHandler.formatAndLog(e, FirestoreOpType.WRITE, path)
            throw e
        }
    }

    fun observeMySupportReports(uid: String): Flow<List<SupportReportItem>> = callbackFlow {
        val firestore = db ?: run { trySend(emptyList()); awaitClose { }; return@callbackFlow }
        val path = "supportReports"
        val reg = firestore.collection("supportReports")
            .whereEqualTo("reporterUid", uid)
            .limit(30)
            .addSnapshotListener(MetadataChanges.EXCLUDE) { snap, err ->
                if (err != null) {
                    if (AuthHelper.safeCurrentUser()?.uid == uid) {
                        FirestoreErrorHandler.formatAndLog(err, FirestoreOpType.LIST, path)
                    }
                    return@addSnapshotListener
                }
                val list = snap?.documents?.mapNotNull { SupportReportItem.fromDocument(it) }
                    .orEmpty()
                    .sortedByDescending { it.createdAtMs }
                trySend(list)
            }
        awaitClose { reg.remove() }
    }

    fun observeAllSupportReportsAdmin(uid: String): Flow<List<SupportReportItem>> = callbackFlow {
        val firestore = db ?: run { trySend(emptyList()); awaitClose { }; return@callbackFlow }
        val path = "supportReports"
        val reg = firestore.collection("supportReports")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(80)
            .addSnapshotListener(MetadataChanges.EXCLUDE) { snap, err ->
                if (err != null) {
                    if (AuthHelper.safeCurrentUser()?.uid == uid) {
                        FirestoreErrorHandler.formatAndLog(err, FirestoreOpType.LIST, path)
                    }
                    return@addSnapshotListener
                }
                val list = snap?.documents?.mapNotNull { SupportReportItem.fromDocument(it) }.orEmpty()
                trySend(list)
            }
        awaitClose { reg.remove() }
    }

    suspend fun submitSupportReport(
        playerCode: String,
        playerName: String,
        category: String,
        targetPlayerCode: String,
        subject: String,
        message: String
    ) {
        val uid = requireUserId()
        val id = "rep_${randomShortId(12)}"
        val path = "supportReports/$id"
        try {
            val cleanMsg = message.trim().take(800)
            require(cleanMsg.length >= 4) { "Message too short" }
            requireDb().collection("supportReports").document(id).set(
                mapOf(
                    "reporterUid" to uid,
                    "reporterPlayerCode" to playerCode.trim().take(20),
                    "reporterName" to playerName.trim().take(40),
                    "category" to category.trim().ifBlank { "SUPPORT" }.take(20),
                    "targetPlayerCode" to targetPlayerCode.trim().uppercase().take(20),
                    "subject" to subject.trim().take(100),
                    "message" to cleanMsg,
                    "status" to "OPEN",
                    "adminReply" to "",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        } catch (e: Exception) {
            FirestoreErrorHandler.formatAndLog(e, FirestoreOpType.CREATE, path)
            throw e
        }
    }

    suspend fun adminResolveSupportReport(
        reportId: String,
        newStatus: String,
        adminReply: String
    ) {
        val path = "supportReports/$reportId"
        try {
            requireUserId()
            requireDb().collection("supportReports").document(reportId).update(
                mapOf(
                    "status" to newStatus.trim().ifBlank { "RESOLVED" },
                    "adminReply" to adminReply.trim().take(400),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        } catch (e: Exception) {
            FirestoreErrorHandler.formatAndLog(e, FirestoreOpType.UPDATE, path)
            throw e
        }
    }
}
