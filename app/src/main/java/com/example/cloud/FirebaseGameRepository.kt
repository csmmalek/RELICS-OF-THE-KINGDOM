package com.example.cloud

import android.content.Context
import com.example.R
import com.example.data.AvatarCatalog
import com.example.data.LevelCatalog
import com.example.model.AccountStatus
import com.example.model.ChatMessage
import com.example.model.Clan
import com.example.model.CloudUserProfile
import com.example.model.EventCategory
import com.example.model.EventGoalKind
import com.example.model.Friendship
import com.example.model.FriendshipStatus
import com.example.model.GameConfig
import com.example.model.LiveEvent
import com.example.model.PlayerProfile
import com.example.model.PowerUpType
import com.example.model.PublicPlayerCard
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID

class FirebaseGameRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

    private fun <T> Flow<T>.guardStream(op: OperationType, path: String, uid: String): Flow<T> =
        catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val root = firestoreError ?: (error as? Exception)
            if (root != null && auth.currentUser?.uid == uid) {
                handleFirestoreError(root, op, path)
            }
            throw error
        }

    fun observeMyUserProfile(uid: String): Flow<CloudUserProfile?> =
        db.collection("users").document(uid)
            .snapshots()
            .map { snap ->
                if (snap.exists()) {
                    snap.toObject(CloudUserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                } else null
            }
            .guardStream(OperationType.GET, "users/$uid", uid)

    fun observeGameConfig(uid: String): Flow<GameConfig> =
        db.collection("config").document("gameSettings")
            .snapshots()
            .map { snap ->
                if (snap.exists()) {
                    snap.toObject(GameConfig::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        ?: GameConfig()
                } else GameConfig()
            }
            .guardStream(OperationType.GET, "config/gameSettings", uid)

    fun observePublicLeaderboard(uid: String): Flow<List<PublicPlayerCard>> =
        db.collection("players")
            .whereEqualTo("publicVisible", true)
            .limit(100)
            .snapshots()
            .map { snap ->
                snap.toObjects(PublicPlayerCard::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedWith(
                        compareByDescending<PublicPlayerCard> { it.totalStars }
                            .thenByDescending { it.bestScore }
                            .thenByDescending { it.highestUnlockedLevel }
                    )
            }
            .guardStream(OperationType.LIST, "players", uid)

    fun observeActiveEvents(uid: String): Flow<List<LiveEvent>> =
        db.collection("events")
            .whereEqualTo("activeFlag", true)
            .snapshots()
            .map { snap ->
                snap.toObjects(LiveEvent::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedBy { it.category }
            }
            .guardStream(OperationType.LIST, "events", uid)

    fun observeAllEventsAdmin(uid: String): Flow<List<LiveEvent>> =
        db.collection("events")
            .snapshots()
            .map { snap ->
                snap.toObjects(LiveEvent::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.updatedAt?.seconds ?: 0L }
            }
            .guardStream(OperationType.LIST, "events", uid)

    fun observeAllUsersAdmin(uid: String): Flow<List<CloudUserProfile>> =
        db.collection("users")
            .limit(100)
            .snapshots()
            .map { snap ->
                snap.toObjects(CloudUserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.totalStars }
            }
            .guardStream(OperationType.LIST, "users", uid)

    fun observeMyFriendships(uid: String): Flow<List<Friendship>> =
        db.collection("friendships")
            .whereArrayContains("memberUids", uid)
            .snapshots()
            .map { snap ->
                snap.toObjects(Friendship::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
            .guardStream(OperationType.LIST, "friendships", uid)

    fun observeFriendMessages(chatId: String, uid: String): Flow<List<ChatMessage>> =
        db.collection("friendChats").document(chatId).collection("messages")
            .whereArrayContains("memberUids", uid)
            .snapshots()
            .map { snap ->
                snap.toObjects(ChatMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedBy { it.createdAt?.toDate()?.time ?: 0L }
            }
            .guardStream(OperationType.LIST, "friendChats/$chatId/messages", uid)

    fun observeOpenClans(uid: String): Flow<List<Clan>> =
        db.collection("clans")
            .whereEqualTo("openToJoin", true)
            .limit(50)
            .snapshots()
            .map { snap ->
                snap.toObjects(Clan::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.totalStars }
            }
            .guardStream(OperationType.LIST, "clans", uid)

    fun observeMyClans(uid: String): Flow<List<Clan>> =
        db.collection("clans")
            .whereArrayContains("memberUids", uid)
            .snapshots()
            .map { snap ->
                snap.toObjects(Clan::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
            .guardStream(OperationType.LIST, "clans", uid)

    fun observeClanMessages(clanId: String, uid: String): Flow<List<ChatMessage>> =
        db.collection("clans").document(clanId).collection("messages")
            .whereArrayContains("memberUids", uid)
            .snapshots()
            .map { snap ->
                snap.toObjects(ChatMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedBy { it.createdAt?.toDate()?.time ?: 0L }
            }
            .guardStream(OperationType.LIST, "clans/$clanId/messages", uid)

    suspend fun syncProfileToCloud(
        profile: PlayerProfile,
        fallbackDisplayName: String,
        clanId: String? = null,
        clanName: String? = null
    ): Result<CloudUserProfile?> {
        var path = "users"
        return try {
            val uid = requireUserId()
            val userRef = db.collection("users").document(uid)
            val playerRef = db.collection("players").document(uid)
            path = userRef.path

            val safeName = (profile.displayName.ifBlank { fallbackDisplayName }).trim()
                .ifBlank { "Royal Hero" }.take(40)
            val safeAvatar = profile.equippedAvatarId.ifBlank { "avatar_prince" }.take(50)
            val safeLevel = profile.highestUnlockedLevel.coerceIn(1, LevelCatalog.levels.size)
            val unlockedAvatars = AvatarCatalog.computeUnlockedAvatars(profile).toList().take(20)
            val safePowerUps = PowerUpType.entries.associate { it.name to (profile.powerUps[it] ?: 0).coerceAtLeast(0).toLong() }
            val safeStarsMap = profile.levelStars.entries.associate { it.key.toString() to it.value.coerceIn(0, 3).toLong() }
            val safeScoresMap = profile.levelBestScores.entries.associate { it.key.toString() to it.value.coerceAtLeast(0).toLong() }
            val safeRelicsMap = profile.relicLevels.entries.associate { it.key to it.value.coerceIn(1, 3).toLong() }

            val existingUserSnap = userRef.get().await()
            val existingPlayerSnap = playerRef.get().await()

            val effectiveClanId = clanId?.takeIf { it.isNotBlank() }?.take(128)
                ?: existingUserSnap.getString("clanId")?.takeIf { it.isNotBlank() }
            val effectiveClanName = clanName?.takeIf { it.isNotBlank() }?.take(40)
                ?: existingUserSnap.getString("clanName")?.takeIf { it.isNotBlank() }

            if (!existingUserSnap.exists()) {
                val createUserMap = mutableMapOf<String, Any>(
                    "userId" to uid,
                    "displayName" to safeName,
                    "equippedAvatarId" to safeAvatar,
                    "highestUnlockedLevel" to safeLevel.toLong(),
                    "coins" to profile.coins.coerceIn(0, 10_000_000).toLong(),
                    "totalStars" to profile.totalStars.coerceIn(0, 300).toLong(),
                    "bestScore" to profile.bestTotalScore.coerceIn(0, 100_000_000).toLong(),
                    "nightmaresCleared" to profile.clearedNightmares.size.coerceIn(0, 30).toLong(),
                    "totalPiecesMatched" to profile.totalPiecesMatched.coerceAtLeast(0).toLong(),
                    "totalSpecialsForged" to profile.totalSpecialsForged.coerceAtLeast(0).toLong(),
                    "totalObstaclesBroken" to profile.totalObstaclesBroken.coerceAtLeast(0).toLong(),
                    "totalLevelsWon" to profile.totalLevelsWon.coerceAtLeast(0).toLong(),
                    "dailyStreakDay" to profile.dailyStreakDay.coerceIn(1, 7).toLong(),
                    "lastDailyClaimEpochDay" to profile.lastDailyClaimEpochDay,
                    "accountStatus" to AccountStatus.ACTIVE.name,
                    "powerUps" to safePowerUps,
                    "levelStars" to safeStarsMap,
                    "levelBestScores" to safeScoresMap,
                    "relicLevels" to safeRelicsMap,
                    "equippedRelicIds" to profile.equippedRelicIds.take(5),
                    "unlockedAvatars" to unlockedAvatars,
                    "claimedQuestIds" to profile.claimedQuestIds.toList().take(50),
                    "claimedAchievementIds" to profile.claimedAchievementIds.toList().take(50),
                    "claimedEventIds" to profile.claimedEventIds.toList().take(100),
                    "skippedLevels" to profile.skippedLevels.map { it.toLong() }.take(30),
                    "clearedNightmares" to profile.clearedNightmares.map { it.name }.take(20),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (effectiveClanId != null) createUserMap["clanId"] = effectiveClanId
                if (effectiveClanName != null) createUserMap["clanName"] = effectiveClanName
                userRef.set(createUserMap).await()
            } else {
                val status = existingUserSnap.getString("accountStatus") ?: AccountStatus.ACTIVE.name
                if (status != AccountStatus.SUSPENDED.name) {
                    val updateUserMap = mutableMapOf<String, Any>(
                        "displayName" to safeName,
                        "equippedAvatarId" to safeAvatar,
                        "highestUnlockedLevel" to safeLevel.toLong(),
                        "coins" to profile.coins.coerceIn(0, 10_000_000).toLong(),
                        "totalStars" to profile.totalStars.coerceIn(0, 300).toLong(),
                        "bestScore" to profile.bestTotalScore.coerceIn(0, 100_000_000).toLong(),
                        "nightmaresCleared" to profile.clearedNightmares.size.coerceIn(0, 30).toLong(),
                        "totalPiecesMatched" to profile.totalPiecesMatched.coerceAtLeast(0).toLong(),
                        "totalSpecialsForged" to profile.totalSpecialsForged.coerceAtLeast(0).toLong(),
                        "totalObstaclesBroken" to profile.totalObstaclesBroken.coerceAtLeast(0).toLong(),
                        "totalLevelsWon" to profile.totalLevelsWon.coerceAtLeast(0).toLong(),
                        "dailyStreakDay" to profile.dailyStreakDay.coerceIn(1, 7).toLong(),
                        "lastDailyClaimEpochDay" to profile.lastDailyClaimEpochDay,
                        "powerUps" to safePowerUps,
                        "levelStars" to safeStarsMap,
                        "levelBestScores" to safeScoresMap,
                        "relicLevels" to safeRelicsMap,
                        "equippedRelicIds" to profile.equippedRelicIds.take(5),
                        "unlockedAvatars" to unlockedAvatars,
                        "claimedQuestIds" to profile.claimedQuestIds.toList().take(50),
                        "claimedAchievementIds" to profile.claimedAchievementIds.toList().take(50),
                        "claimedEventIds" to profile.claimedEventIds.toList().take(100),
                        "skippedLevels" to profile.skippedLevels.map { it.toLong() }.take(30),
                        "clearedNightmares" to profile.clearedNightmares.map { it.name }.take(20),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                    if (effectiveClanId != null) updateUserMap["clanId"] = effectiveClanId
                    if (effectiveClanName != null) updateUserMap["clanName"] = effectiveClanName
                    userRef.update(updateUserMap).await()
                }
            }

            path = playerRef.path
            if (!existingPlayerSnap.exists()) {
                val createPlayerMap = mutableMapOf<String, Any>(
                    "userId" to uid,
                    "displayName" to safeName,
                    "equippedAvatarId" to safeAvatar,
                    "totalStars" to profile.totalStars.coerceIn(0, 300).toLong(),
                    "bestScore" to profile.bestTotalScore.coerceIn(0, 100_000_000).toLong(),
                    "highestUnlockedLevel" to safeLevel.toLong(),
                    "nightmaresCleared" to profile.clearedNightmares.size.coerceIn(0, 30).toLong(),
                    "accountStatus" to AccountStatus.ACTIVE.name,
                    "publicVisible" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (effectiveClanId != null) createPlayerMap["clanId"] = effectiveClanId
                if (effectiveClanName != null) createPlayerMap["clanName"] = effectiveClanName
                playerRef.set(createPlayerMap).await()
            } else {
                val pStatus = existingPlayerSnap.getString("accountStatus") ?: AccountStatus.ACTIVE.name
                if (pStatus != AccountStatus.SUSPENDED.name) {
                    val updatePlayerMap = mutableMapOf<String, Any>(
                        "displayName" to safeName,
                        "equippedAvatarId" to safeAvatar,
                        "totalStars" to profile.totalStars.coerceIn(0, 300).toLong(),
                        "bestScore" to profile.bestTotalScore.coerceIn(0, 100_000_000).toLong(),
                        "highestUnlockedLevel" to safeLevel.toLong(),
                        "nightmaresCleared" to profile.clearedNightmares.size.coerceIn(0, 30).toLong(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                    if (effectiveClanId != null) updatePlayerMap["clanId"] = effectiveClanId
                    if (effectiveClanName != null) updatePlayerMap["clanName"] = effectiveClanName
                    playerRef.update(updatePlayerMap).await()
                }
            }

            val latest = userRef.get().await()
                .toObject(CloudUserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            Result.success(latest)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun updateIdentity(displayName: String, avatarId: String): Result<Unit> {
        var path = "users"
        return try {
            val uid = requireUserId()
            val safeName = displayName.trim().take(40)
            require(safeName.isNotEmpty()) { "Display name cannot be empty" }
            val safeAvatar = avatarId.trim().take(50)
            require(safeAvatar.isNotEmpty()) { "Avatar ID cannot be empty" }

            val userRef = db.collection("users").document(uid)
            path = userRef.path
            userRef.update(
                mapOf(
                    "displayName" to safeName,
                    "equippedAvatarId" to safeAvatar,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            val playerRef = db.collection("players").document(uid)
            path = playerRef.path
            playerRef.update(
                mapOf(
                    "displayName" to safeName,
                    "equippedAvatarId" to safeAvatar,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun sendFriendRequest(myCard: PublicPlayerCard, targetCard: PublicPlayerCard): Result<Unit> {
        var path = "friendships"
        return try {
            val uid = requireUserId()
            require(uid != targetCard.userId) { "Cannot add yourself as friend" }
            val pairId = pairKey(uid, targetCard.userId)
            val docRef = db.collection("friendships").document(pairId)
            path = docRef.path
            val existing = docRef.get().await()
            if (existing.exists()) return Result.success(Unit)

            val payload = mapOf(
                "requesterUid" to uid,
                "recipientUid" to targetCard.userId,
                "memberUids" to listOf(uid, targetCard.userId),
                "requesterName" to myCard.displayName.ifBlank { "Hero" }.take(40),
                "recipientName" to targetCard.displayName.ifBlank { "Friend" }.take(40),
                "requesterAvatarId" to myCard.equippedAvatarId.ifBlank { "avatar_prince" }.take(50),
                "recipientAvatarId" to targetCard.equippedAvatarId.ifBlank { "avatar_prince" }.take(50),
                "status" to FriendshipStatus.PENDING.name,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun acceptFriendRequest(friendshipId: String): Result<Unit> {
        var path = "friendships/$friendshipId"
        return try {
            requireUserId()
            require(friendshipId.isNotBlank())
            val docRef = db.collection("friendships").document(friendshipId)
            path = docRef.path
            docRef.update(
                mapOf(
                    "status" to FriendshipStatus.ACCEPTED.name,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun removeFriendship(friendshipId: String): Result<Unit> {
        var path = "friendships/$friendshipId"
        return try {
            requireUserId()
            val docRef = db.collection("friendships").document(friendshipId)
            path = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun sendFriendMessage(
        chatId: String,
        myCard: PublicPlayerCard,
        memberUids: List<String>,
        text: String
    ): Result<Unit> {
        var path = "friendChats/$chatId/messages"
        return try {
            val uid = requireUserId()
            val trimmed = text.trim().take(400)
            require(trimmed.isNotEmpty()) { "Message cannot be empty" }
            require(memberUids.size == 2 && uid in memberUids)
            val msgId = "msg_${UUID.randomUUID().toString().replace("-", "").take(16)}"
            val docRef = db.collection("friendChats").document(chatId).collection("messages").document(msgId)
            path = docRef.path
            docRef.set(
                mapOf(
                    "senderUid" to uid,
                    "senderName" to myCard.displayName.ifBlank { "Hero" }.take(40),
                    "senderAvatarId" to myCard.equippedAvatarId.ifBlank { "avatar_prince" }.take(50),
                    "text" to trimmed,
                    "memberUids" to memberUids,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun createClan(
        myCard: PublicPlayerCard,
        name: String,
        description: String,
        emblemId: String,
        openToJoin: Boolean = true
    ): Result<String> {
        var path = "clans"
        return try {
            val uid = requireUserId()
            val cleanName = name.trim().take(32)
            require(cleanName.length >= 2) { "Clan name must be at least 2 characters" }
            val cleanDesc = description.trim().take(160)
            val clanId = "clan_${UUID.randomUUID().toString().replace("-", "").take(14)}"
            val docRef = db.collection("clans").document(clanId)
            path = docRef.path
            docRef.set(
                mapOf(
                    "name" to cleanName,
                    "description" to cleanDesc,
                    "emblemId" to emblemId.ifBlank { "avatar_knight" }.take(50),
                    "ownerUid" to uid,
                    "memberUids" to listOf(uid),
                    "memberCount" to 1L,
                    "totalStars" to myCard.totalStars.coerceIn(0L, 10_000L),
                    "openToJoin" to openToJoin,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            db.collection("users").document(uid).update(
                mapOf("clanId" to clanId, "clanName" to cleanName, "updatedAt" to FieldValue.serverTimestamp())
            ).await()
            db.collection("players").document(uid).update(
                mapOf("clanId" to clanId, "clanName" to cleanName, "updatedAt" to FieldValue.serverTimestamp())
            ).await()
            Result.success(clanId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun joinClan(clan: Clan, myCard: PublicPlayerCard): Result<Unit> {
        var path = "clans/${clan.id}"
        return try {
            val uid = requireUserId()
            require(clan.id.isNotBlank())
            if (uid in clan.memberUids) return Result.success(Unit)
            require(clan.memberUids.size < 30) { "Clan is full" }
            val nextMembers = (clan.memberUids + uid).distinct()
            val nextStars = (clan.totalStars + myCard.totalStars).coerceIn(0L, 10_000L)
            val clanRef = db.collection("clans").document(clan.id)
            path = clanRef.path
            clanRef.update(
                mapOf(
                    "memberUids" to nextMembers,
                    "memberCount" to nextMembers.size.toLong(),
                    "totalStars" to nextStars,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            db.collection("users").document(uid).update(
                mapOf("clanId" to clan.id, "clanName" to clan.name.take(40), "updatedAt" to FieldValue.serverTimestamp())
            ).await()
            db.collection("players").document(uid).update(
                mapOf("clanId" to clan.id, "clanName" to clan.name.take(40), "updatedAt" to FieldValue.serverTimestamp())
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun leaveClan(clan: Clan, myCard: PublicPlayerCard): Result<Unit> {
        var path = "clans/${clan.id}"
        return try {
            val uid = requireUserId()
            require(clan.id.isNotBlank())
            val clanRef = db.collection("clans").document(clan.id)
            path = clanRef.path
            if (clan.ownerUid == uid) {
                clanRef.delete().await()
            } else {
                val nextMembers = clan.memberUids.filterNot { it == uid }
                val nextStars = (clan.totalStars - myCard.totalStars).coerceAtLeast(0L)
                clanRef.update(
                    mapOf(
                        "memberUids" to nextMembers,
                        "memberCount" to nextMembers.size.toLong(),
                        "totalStars" to nextStars,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            db.collection("users").document(uid).update(
                mapOf("clanId" to "", "clanName" to "", "updatedAt" to FieldValue.serverTimestamp())
            ).await()
            db.collection("players").document(uid).update(
                mapOf("clanId" to "", "clanName" to "", "updatedAt" to FieldValue.serverTimestamp())
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun sendClanMessage(
        clanId: String,
        myCard: PublicPlayerCard,
        memberUids: List<String>,
        text: String
    ): Result<Unit> {
        var path = "clans/$clanId/messages"
        return try {
            val uid = requireUserId()
            val trimmed = text.trim().take(400)
            require(trimmed.isNotEmpty()) { "Message cannot be empty" }
            val safeMembers = (if (uid in memberUids) memberUids else memberUids + uid).distinct().take(30)
            val msgId = "msg_${UUID.randomUUID().toString().replace("-", "").take(16)}"
            val docRef = db.collection("clans").document(clanId).collection("messages").document(msgId)
            path = docRef.path
            docRef.set(
                mapOf(
                    "senderUid" to uid,
                    "senderName" to myCard.displayName.ifBlank { "Hero" }.take(40),
                    "senderAvatarId" to myCard.equippedAvatarId.ifBlank { "avatar_prince" }.take(50),
                    "text" to trimmed,
                    "memberUids" to safeMembers,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    // --- Developer Control Panel Admin Operations ---

    suspend fun adminSaveConfig(config: GameConfig): Result<Unit> {
        val path = "config/gameSettings"
        return try {
            requireUserId()
            val docRef = db.collection("config").document("gameSettings")
            val payload = mapOf(
                "guestMaxLevel" to config.guestMaxLevel.coerceIn(1L, 30L),
                "globalCoinMultiplier" to config.globalCoinMultiplier.coerceIn(1L, 5L),
                "announcementAr" to config.announcementAr.take(180),
                "announcementEn" to config.announcementEn.take(180),
                "seasonTitleAr" to config.seasonTitleAr.ifBlank { "الموسم الأول" }.take(80),
                "seasonTitleEn" to config.seasonTitleEn.ifBlank { "Season 1" }.take(80),
                "maintenanceMode" to config.maintenanceMode,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            val existing = docRef.get().await()
            if (existing.exists()) docRef.update(payload).await() else docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun adminUpsertEvent(event: LiveEvent): Result<Unit> {
        var path = "events"
        return try {
            requireUserId()
            val titleAr = event.titleAr.trim().take(80)
            val titleEn = event.titleEn.trim().take(80)
            require(titleAr.length >= 2 && titleEn.length >= 2) { "Event title must be at least 2 characters" }
            val eventId = event.id.takeIf { it.isNotBlank() }
                ?: "evt_${UUID.randomUUID().toString().replace("-", "").take(12)}"
            val docRef = db.collection("events").document(eventId)
            path = docRef.path
            val existing = docRef.get().await()
            if (!existing.exists()) {
                docRef.set(
                    mapOf(
                        "titleAr" to titleAr,
                        "titleEn" to titleEn,
                        "descriptionAr" to event.descriptionAr.take(200),
                        "descriptionEn" to event.descriptionEn.take(200),
                        "category" to EventCategory.safeParse(event.category).name,
                        "goalKind" to EventGoalKind.safeParse(event.goalKind).name,
                        "targetCount" to event.targetCount.coerceIn(1L, 100_000L),
                        "rewardCoins" to event.rewardCoins.coerceIn(0L, 100_000L),
                        "rewardPowerUp" to event.rewardPowerUp.ifBlank { "NONE" },
                        "activeFlag" to event.activeFlag,
                        "scheduleLabel" to event.scheduleLabel.ifBlank { "24h" }.take(60),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.update(
                    mapOf(
                        "titleAr" to titleAr,
                        "titleEn" to titleEn,
                        "descriptionAr" to event.descriptionAr.take(200),
                        "descriptionEn" to event.descriptionEn.take(200),
                        "category" to EventCategory.safeParse(event.category).name,
                        "goalKind" to EventGoalKind.safeParse(event.goalKind).name,
                        "targetCount" to event.targetCount.coerceIn(1L, 100_000L),
                        "rewardCoins" to event.rewardCoins.coerceIn(0L, 100_000L),
                        "rewardPowerUp" to event.rewardPowerUp.ifBlank { "NONE" },
                        "activeFlag" to event.activeFlag,
                        "scheduleLabel" to event.scheduleLabel.ifBlank { "24h" }.take(60),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun adminDeleteEvent(eventId: String): Result<Unit> {
        val path = "events/$eventId"
        return try {
            requireUserId()
            require(eventId.isNotBlank())
            db.collection("events").document(eventId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun adminSeedDefaultEvents(): Result<Unit> {
        val defaults = listOf(
            LiveEvent(
                id = "evt_daily_crown_sprint",
                titleAr = "سباق التاج اليومي",
                titleEn = "Daily Crown Sprint",
                descriptionAr = "طابق ١٢٠ قطعة اليوم للحصول على مكافأة ملكية",
                descriptionEn = "Match 120 pieces today for a royal bounty",
                category = EventCategory.DAILY.name,
                goalKind = EventGoalKind.MATCH_PIECES.name,
                targetCount = 120L,
                rewardCoins = 180L,
                rewardPowerUp = PowerUpType.ROYAL_HAMMER.name,
                activeFlag = true,
                scheduleLabel = "Daily • 24h"
            ),
            LiveEvent(
                id = "evt_weekly_star_crusade",
                titleAr = "حملة النجوم الأسبوعية",
                titleEn = "Weekly Star Crusade",
                descriptionAr = "اجمع ١٨ نجمة في خريطة المملكة هذا الأسبوع",
                descriptionEn = "Earn 18 stars across the Kingdom Map this week",
                category = EventCategory.WEEKLY.name,
                goalKind = EventGoalKind.COLLECT_STARS.name,
                targetCount = 18L,
                rewardCoins = 420L,
                rewardPowerUp = PowerUpType.SIEGE_BOMB.name,
                activeFlag = true,
                scheduleLabel = "Weekly • 7d"
            ),
            LiveEvent(
                id = "evt_seasonal_king_valor",
                titleAr = "موسم بسالة الملك",
                titleEn = "Season of King's Valor",
                descriptionAr = "تجاوز كابوسين من كوابيس الملك لفتح جائزة الموسم",
                descriptionEn = "Survive 2 King's Nightmares for the seasonal chest",
                category = EventCategory.SEASONAL.name,
                goalKind = EventGoalKind.CLEAR_NIGHTMARES.name,
                targetCount = 2L,
                rewardCoins = 850L,
                rewardPowerUp = PowerUpType.KINGS_SEAL.name,
                activeFlag = true,
                scheduleLabel = "Season 1"
            )
        )
        for (evt in defaults) {
            val res = adminUpsertEvent(evt)
            if (res.isFailure) return res
        }
        return Result.success(Unit)
    }

    suspend fun adminUpdatePlayerAccount(
        targetUser: CloudUserProfile,
        newCoins: Long,
        newHighestLevel: Long,
        newStatus: AccountStatus,
        powerUpGift: Int = 0
    ): Result<Unit> {
        var path = "users/${targetUser.userId}"
        return try {
            requireUserId()
            val safeUid = targetUser.userId
            require(safeUid.isNotBlank())
            val updatedPowerUps = PowerUpType.entries.associate { pu ->
                pu.name to ((targetUser.powerUps[pu.name] ?: 0L) + powerUpGift).coerceAtLeast(0L)
            }
            val safeCoins = newCoins.coerceIn(0L, 10_000_000L)
            val safeLevel = newHighestLevel.coerceIn(1L, LevelCatalog.levels.size.toLong())

            db.collection("users").document(safeUid).update(
                mapOf(
                    "coins" to safeCoins,
                    "highestUnlockedLevel" to safeLevel,
                    "accountStatus" to newStatus.name,
                    "powerUps" to updatedPowerUps,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            path = "players/$safeUid"
            val playerDoc = db.collection("players").document(safeUid)
            if (playerDoc.get().await().exists()) {
                playerDoc.update(
                    mapOf(
                        "highestUnlockedLevel" to safeLevel,
                        "accountStatus" to newStatus.name,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    companion object {
        fun pairKey(uidA: String, uidB: String): String =
            if (uidA <= uidB) "${uidA}_${uidB}" else "${uidB}_${uidA}"
    }
}
