package com.example.relics.firebase

import android.content.Context
import android.os.Build
import com.example.relics.model.CardRarity
import com.example.relics.model.PackType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

data class PulledAlbumCardResult(
    val cardId: String,
    val rarity: CardRarity,
    val isNew: Boolean,
    val shardsAwarded: Int
)

data class RpcPackOpenResult(
    val packType: PackType,
    val pulledCards: List<PulledAlbumCardResult>,
    val totalShardsAwarded: Int,
    val raBalance: Int,
    val rsBalance: Int,
    val relicShards: Int
)

data class RpcBootstrapResult(
    val playerCode: String,
    val legacyPlayerCode: String,
    val raBalance: Int,
    val rsBalance: Int,
    val migratedNow: Boolean
)

class FunctionsClient(private val context: Context) {
    private val appContext = context.applicationContext
    private val json = Json { ignoreUnknownKeys = true; isLenient = true }

    @Volatile
    var customEndpointOverride: String? = null

    private fun resolveEndpoint(): String {
        customEndpointOverride?.trim()?.takeIf { it.isNotEmpty() }?.let { return it }
        val isEmu = (Build.FINGERPRINT.contains("generic") ||
            Build.MODEL.contains("Emulator") ||
            Build.MODEL.contains("Android SDK built for")) &&
            com.example.BuildConfig.DEBUG
        return if (isEmu && useLocalFunctionsEmulator) EMULATOR_RPC_URL else PROD_RPC_URL
    }

    @Volatile
    var useLocalFunctionsEmulator: Boolean = false

    suspend fun callAction(
        action: String,
        payload: JsonObject = buildJsonObject { },
        idempotencyKey: String? = null
    ): Result<JsonObject> = withContext(Dispatchers.IO) {
        runCatching {
            val user = AuthHelper.safeCurrentUser(appContext)
                ?: throw IllegalStateException("UNAUTHENTICATED")
            val token = user.getIdToken(false).await()?.token
                ?.takeIf { it.isNotBlank() }
                ?: throw IllegalStateException("MISSING_ID_TOKEN")

            val reqBody = buildJsonObject {
                put("action", JsonPrimitive(action))
                if (!idempotencyKey.isNullOrBlank()) {
                    put("idempotencyKey", JsonPrimitive(idempotencyKey))
                }
                put("payload", payload)
            }.toString()

            val endpoint = resolveEndpoint()
            if (endpoint.contains("REPLACE_ME")) throw IllegalStateException("RPC_URL_NOT_CONFIGURED")
            val url = URL(endpoint)
            val conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 10_000
                readTimeout = 15_000
                doOutput = true
                setRequestProperty("Content-Type", "application/json; charset=utf-8")
                setRequestProperty("Authorization", "Bearer $token")
            }

            OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use { writer ->
                writer.write(reqBody)
            }

            val status = conn.responseCode
            val stream = if (status in 200..299) conn.inputStream else (conn.errorStream ?: conn.inputStream)
            val raw = BufferedReader(InputStreamReader(stream, Charsets.UTF_8)).use { it.readText() }
            val contentType = conn.contentType.orEmpty()
            conn.disconnect()

            val looksJson = contentType.contains("json", ignoreCase = true)
            if (!looksJson) {
                // HTML error pages (proxy, captive portal, 5xx) must never reach the JSON parser
                throw IllegalStateException("SERVER_ERROR_$status")
            }
            val root = try {
                json.parseToJsonElement(raw).jsonObject
            } catch (e: Exception) {
                throw IllegalStateException("INVALID_SERVER_RESPONSE_$status")
            }
            val ok = root["ok"]?.jsonPrimitive?.booleanOrNull == true
            if (!ok) {
                val errCode = root["error"]?.jsonPrimitive?.content ?: "RPC_HTTP_$status"
                throw IllegalStateException(errCode)
            }
            root["data"]?.jsonObject ?: buildJsonObject { }
        }
    }

    suspend fun bootstrapPlayerProfile(displayName: String): Result<RpcBootstrapResult> =
        callAction(
            action = "bootstrapPlayerProfile",
            payload = buildJsonObject {
                put("displayName", JsonPrimitive(displayName.trim().take(40)))
            }
        ).map { data ->
            RpcBootstrapResult(
                playerCode = data["playerCode"]?.jsonPrimitive?.content.orEmpty(),
                legacyPlayerCode = data["legacyPlayerCode"]?.jsonPrimitive?.content.orEmpty(),
                raBalance = data["raBalance"]?.jsonPrimitive?.intOrNull ?: 0,
                rsBalance = data["rsBalance"]?.jsonPrimitive?.intOrNull ?: 0,
                migratedNow = data["migratedNow"]?.jsonPrimitive?.booleanOrNull == true
            )
        }

    suspend fun updatePlayerDisplayName(displayName: String, payWithRa: Boolean = false): Result<JsonObject> =
        callAction(
            action = "updatePlayerDisplayName",
            payload = buildJsonObject {
                put("displayName", JsonPrimitive(displayName.trim().take(40)))
                put("payWith", JsonPrimitive(if (payWithRa) "RA" else "CARD"))
            }
        )

    suspend fun recordLevelVictory(
        levelNumber: Int,
        stars: Int,
        score: Int,
        piecesMatched: Int,
        specialsForged: Int,
        obstaclesBroken: Int,
        coinBonusPercent: Int,
        nightmareScenario: String?,
        idempotencyKey: String
    ): Result<JsonObject> = callAction(
        action = "recordLevelVictory",
        idempotencyKey = idempotencyKey,
        payload = buildJsonObject {
            put("levelNumber", JsonPrimitive(levelNumber))
            put("stars", JsonPrimitive(stars))
            put("score", JsonPrimitive(score))
            put("piecesMatched", JsonPrimitive(piecesMatched))
            put("specialsForged", JsonPrimitive(specialsForged))
            put("obstaclesBroken", JsonPrimitive(obstaclesBroken))
            put("coinBonusPercent", JsonPrimitive(coinBonusPercent))
            if (!nightmareScenario.isNullOrBlank()) {
                put("nightmareScenario", JsonPrimitive(nightmareScenario))
            }
        }
    )

    suspend fun claimReward(
        rewardType: String,
        targetId: String,
        idempotencyKey: String,
        extraFields: Map<String, JsonElement> = emptyMap()
    ): Result<JsonObject> = callAction(
        action = "claimReward",
        idempotencyKey = idempotencyKey,
        payload = buildJsonObject {
            put("rewardType", JsonPrimitive(rewardType))
            put("targetId", JsonPrimitive(targetId))
            extraFields.forEach { (k, v) -> put(k, v) }
        }
    )

    suspend fun purchaseStoreOffer(offerId: String, idempotencyKey: String): Result<JsonObject> =
        callAction(
            action = "purchaseStoreOffer",
            idempotencyKey = idempotencyKey,
            payload = buildJsonObject {
                put("offerId", JsonPrimitive(offerId))
            }
        )

    suspend fun upgradeRelic(relicId: String, idempotencyKey: String): Result<JsonObject> =
        callAction(
            action = "upgradeRelic",
            idempotencyKey = idempotencyKey,
            payload = buildJsonObject {
                put("relicId", JsonPrimitive(relicId))
            }
        )

    suspend fun toggleEquipRelic(relicId: String): Result<JsonObject> =
        callAction(
            action = "toggleEquipRelic",
            payload = buildJsonObject {
                put("relicId", JsonPrimitive(relicId))
            }
        )

    suspend fun consumeGameplayPowerUp(powerUpName: String): Result<JsonObject> =
        callAction(
            action = "consumeGameplayPowerUp",
            payload = buildJsonObject {
                put("powerUp", JsonPrimitive(powerUpName))
            }
        )

    suspend fun openAlbumPack(packType: PackType, idempotencyKey: String): Result<RpcPackOpenResult> =
        callAction(
            action = "openAlbumPack",
            idempotencyKey = idempotencyKey,
            payload = buildJsonObject {
                put("packType", JsonPrimitive(packType.name))
            }
        ).map { parsePackResult(packType, it) }

    suspend fun craftAlbumCard(cardId: String, idempotencyKey: String): Result<JsonObject> =
        callAction(
            action = "craftAlbumCard",
            idempotencyKey = idempotencyKey,
            payload = buildJsonObject {
                put("cardId", JsonPrimitive(cardId))
            }
        )

    suspend fun proposeCardTrade(
        recipientUid: String,
        offeredCardId: String,
        requestedCardId: String
    ): Result<JsonObject> = callAction(
        action = "proposeCardTrade",
        payload = buildJsonObject {
            put("recipientUid", JsonPrimitive(recipientUid))
            put("offeredCardId", JsonPrimitive(offeredCardId))
            put("requestedCardId", JsonPrimitive(requestedCardId))
        }
    )

    suspend fun respondCardTrade(tradeId: String, accept: Boolean): Result<JsonObject> =
        callAction(
            action = "respondCardTrade",
            payload = buildJsonObject {
                put("tradeId", JsonPrimitive(tradeId))
                put("accept", JsonPrimitive(accept))
            }
        )

    suspend fun adminUpdatePlayerEconomy(
        targetUid: String,
        raDelta: Int,
        rsDelta: Int,
        shardsDelta: Int,
        accountStatus: String? = null,
        highestUnlockedLevel: Int? = null,
        nameCardsDelta: Int = 0,
        powerUpDeltas: Map<String, Int> = emptyMap(),
        displayName: String? = null,
        bannedUntilEpochMs: Long? = null,
        banReason: String? = null,
        reason: String = ""
    ): Result<JsonObject> = callAction(
        action = "adminAction",
        payload = buildJsonObject {
            put("subAction", JsonPrimitive("UPDATE_PLAYER_ECONOMY"))
            put("targetUid", JsonPrimitive(targetUid))
            put("raDelta", JsonPrimitive(raDelta))
            put("rsDelta", JsonPrimitive(rsDelta))
            put("shardsDelta", JsonPrimitive(shardsDelta))
            put("nameCardsDelta", JsonPrimitive(nameCardsDelta))
            if (powerUpDeltas.isNotEmpty()) {
                put("powerUpDeltas", buildJsonObject { powerUpDeltas.forEach { (k, v) -> put(k, JsonPrimitive(v)) } })
            }
            if (!accountStatus.isNullOrBlank()) put("accountStatus", JsonPrimitive(accountStatus))
            if (highestUnlockedLevel != null) put("highestUnlockedLevel", JsonPrimitive(highestUnlockedLevel))
            if (!displayName.isNullOrBlank()) put("displayName", JsonPrimitive(displayName))
            if (bannedUntilEpochMs != null) put("bannedUntilEpochMs", JsonPrimitive(bannedUntilEpochMs))
            if (banReason != null) put("banReason", JsonPrimitive(banReason))
            if (reason.isNotBlank()) put("reason", JsonPrimitive(reason))
        }
    )

    suspend fun adminBroadcastGift(
        broadcastId: String,
        raBonus: Int,
        nameCardBonus: Int,
        powerUpName: String?,
        powerUpQty: Int
    ): Result<JsonObject> = callAction(
        action = "adminAction",
        payload = buildJsonObject {
            put("subAction", JsonPrimitive("BROADCAST_GIFT"))
            put("broadcastId", JsonPrimitive(broadcastId))
            put("raBonus", JsonPrimitive(raBonus))
            put("nameCardBonus", JsonPrimitive(nameCardBonus))
            if (!powerUpName.isNullOrBlank()) {
                put("powerUpName", JsonPrimitive(powerUpName))
                put("powerUpQty", JsonPrimitive(powerUpQty))
            }
        }
    )

    suspend fun adminUpsertGiftCode(spec: com.example.relics.model.GiftCodeSpec): Result<JsonObject> = callAction(
        action = "adminAction",
        payload = buildJsonObject {
            put("subAction", JsonPrimitive("UPSERT_GIFT_CODE"))
            put("code", JsonPrimitive(spec.code.trim().uppercase().replace(" ", "")))
            put("rewardCoins", JsonPrimitive(spec.rewardCoins))
            put("rewardRs", JsonPrimitive(spec.rewardRs))
            put("rewardRelicShards", JsonPrimitive(spec.rewardRelicShards))
            put("rewardXp", JsonPrimitive(spec.rewardXp))
            put("rewardPassXp", JsonPrimitive(spec.rewardPassXp))
            put("rewardNameChangeCards", JsonPrimitive(spec.rewardNameChangeCards))
            put("rewardFrameId", JsonPrimitive(spec.rewardFrameId.trim()))
            put("rewardPackType", JsonPrimitive(spec.rewardPackType.trim().uppercase()))
            put("rewardPowerUps", buildJsonObject {
                spec.rewardPowerUps.forEach { (k, v) -> put(k, JsonPrimitive(v)) }
            })
            put("maxUses", JsonPrimitive(spec.maxUses))
            put("active", JsonPrimitive(spec.active))
            put("expiresAtMs", JsonPrimitive(spec.expiresAtMs))
            put("noteAr", JsonPrimitive(spec.noteAr))
            put("noteEn", JsonPrimitive(spec.noteEn))
        }
    )

    suspend fun adminDeleteGiftCode(code: String): Result<JsonObject> = callAction(
        action = "adminAction",
        payload = buildJsonObject {
            put("subAction", JsonPrimitive("DELETE_GIFT_CODE"))
            put("code", JsonPrimitive(code.trim().uppercase().replace(" ", "")))
        }
    )

    suspend fun recordLevelDefeat(levelNumber: Int): Result<JsonObject> = callAction(
        action = "recordLevelDefeat",
        payload = buildJsonObject { put("levelNumber", JsonPrimitive(levelNumber)) }
    )

    suspend fun giftPassPremium(targetPlayerCode: String, idempotencyKey: String): Result<JsonObject> = callAction(
        action = "giftPassPremium",
        idempotencyKey = idempotencyKey,
        payload = buildJsonObject {
            put("targetPlayerCode", JsonPrimitive(targetPlayerCode.trim()))
            put("idempotencyKey", JsonPrimitive(idempotencyKey))
        }
    )

    suspend fun adminSeedSeason01All(): Result<JsonObject> = callAction(
        action = "adminAction",
        payload = buildJsonObject {
            put("subAction", JsonPrimitive("SEED_SEASON_01_ALL"))
        }
    )

    suspend fun adminPublishLevelBatch(
        batchId: String,
        startLevel: Int,
        count: Int = 10
    ): Result<JsonObject> = callAction(
        action = "adminAction",
        payload = buildJsonObject {
            put("subAction", JsonPrimitive("PUBLISH_LEVEL_BATCH"))
            put("batchId", JsonPrimitive(batchId))
            put("levels", buildJsonArray {
                for (i in 0 until count) {
                    val lvl = startLevel + i
                    add(buildJsonObject {
                        put("levelNumber", JsonPrimitive(lvl))
                        put("moves", JsonPrimitive(22 + (lvl % 9)))
                        put("targetScore", JsonPrimitive(2500 + lvl * 120))
                        put("isBossStage", JsonPrimitive(lvl % 10 == 0))
                    })
                }
            })
        }
    )

    suspend fun adminRollbackLevelBatch(batchId: String): Result<JsonObject> = callAction(
        action = "adminAction",
        payload = buildJsonObject {
            put("subAction", JsonPrimitive("ROLLBACK_LEVEL_BATCH"))
            put("batchId", JsonPrimitive(batchId))
        }
    )

    fun parsePackResult(fallbackType: PackType, data: JsonObject): RpcPackOpenResult {
        val rawArr = (data["pulledCards"] as? JsonArray).orEmpty()
        val cards = rawArr.mapNotNull { el ->
            val obj = el as? JsonObject ?: return@mapNotNull null
            val cardId = obj["cardId"]?.jsonPrimitive?.content ?: return@mapNotNull null
            val rarity = CardRarity.safeParse(obj["rarity"]?.jsonPrimitive?.content)
            val isNew = obj["isNew"]?.jsonPrimitive?.booleanOrNull ?: true
            val shards = obj["shardsAwarded"]?.jsonPrimitive?.intOrNull ?: 0
            PulledAlbumCardResult(cardId, rarity, isNew, shards)
        }
        return RpcPackOpenResult(
            packType = PackType.safeParse(data["packType"]?.jsonPrimitive?.content ?: fallbackType.name),
            pulledCards = cards,
            totalShardsAwarded = data["totalShardsAwarded"]?.jsonPrimitive?.intOrNull ?: cards.sumOf { it.shardsAwarded },
            raBalance = data["raBalance"]?.jsonPrimitive?.intOrNull ?: 0,
            rsBalance = data["rsBalance"]?.jsonPrimitive?.intOrNull ?: 0,
            relicShards = data["relicShards"]?.jsonPrimitive?.intOrNull ?: 0
        )
    }

    companion object {
        private const val PROD_RPC_URL = "https://relics-rpc.csmcom.workers.dev"
        private const val EMULATOR_RPC_URL = "http://10.0.2.2:5001/gen-lang-client-0408081149/us-central1/relicsRpc"

        @Suppress("unused")
        private fun anyToJson(v: Any?): JsonElement = when (v) {
            null -> JsonNull
            is Number -> JsonPrimitive(v)
            is Boolean -> JsonPrimitive(v)
            else -> JsonPrimitive(v.toString())
        }
    }
}
