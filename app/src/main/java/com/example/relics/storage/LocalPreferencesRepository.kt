package com.example.relics.storage

import android.content.Context
import android.content.SharedPreferences
import com.example.relics.model.GameSettings
import com.example.relics.model.GithubPublishConfig
import com.example.relics.model.OtaConstants
import com.example.relics.model.PlayerProfile
import com.example.relics.model.PowerUpType
import com.example.relics.model.RemoteLiveContentPayload
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class LocalPreferencesRepository(context: Context) {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    val json: Json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        isLenient = true
    }

    private fun profileKeyForAccount(uid: String?): String {
        val cleanUid = uid?.trim()?.takeIf { it.isNotEmpty() }
        return if (cleanUid == null) {
            KEY_PROFILE_GUEST
        } else {
            "${KEY_PROFILE_UID_PREFIX}${cleanUid}_v1"
        }
    }

    fun migrateLegacyProfileIfNeeded(initialUid: String?) {
        val legacyRaw = prefs.getString(KEY_PROFILE, null) ?: return
        val targetKey = profileKeyForAccount(initialUid)
        prefs.edit().apply {
            if (!prefs.contains(targetKey)) {
                putString(targetKey, legacyRaw)
            }
            remove(KEY_PROFILE)
        }.apply()
    }

    fun hasSavedProfileForAccount(uid: String?): Boolean =
        prefs.contains(profileKeyForAccount(uid))

    fun loadProfileForAccount(uid: String?): PlayerProfile {
        val key = profileKeyForAccount(uid)
        val raw = prefs.getString(key, null) ?: return migrateProfileIfNeeded(defaultProfile(), uid)
        val decoded = runCatching { json.decodeFromString<PlayerProfile>(raw) }.getOrElse { defaultProfile() }
        val migrated = migrateProfileIfNeeded(decoded, uid)
        if (migrated != decoded) {
            saveProfileForAccount(uid, migrated)
        }
        return migrated
    }

    fun migrateProfileIfNeeded(profile: PlayerProfile, uidSeed: String? = null): PlayerProfile {
        var next = profile
        if (next.economySchemaVersion < 2) {
            val legacyCoins = maxOf(0, next.coins)
            val migratedRa = maxOf(next.raBalance, legacyCoins)
            next = next.copy(
                coins = migratedRa,
                raBalance = migratedRa,
                economySchemaVersion = 2,
                legacyCoinsMigrated = legacyCoins
            )
        } else if (next.coins != next.raBalance) {
            val synced = maxOf(next.raBalance, 0)
            next = next.copy(coins = synced, raBalance = synced)
        }
        val rawCode = next.playerCode.trim()
        if (!com.example.relics.model.isSevenDigitNumericCode(rawCode)) {
            val seed = uidSeed?.takeIf { it.isNotBlank() } ?: rawCode.ifBlank { null }
            val sevenDigit = com.example.relics.model.generateDeterministicPlayerCode(seed)
            next = next.copy(
                playerCode = sevenDigit,
                legacyPlayerCode = next.legacyPlayerCode.ifBlank { rawCode }
            )
        }
        return next
    }

    fun saveProfileForAccount(uid: String?, profile: PlayerProfile) {
        val key = profileKeyForAccount(uid)
        runCatching {
            prefs.edit().putString(key, json.encodeToString(profile)).apply()
        }
    }

    fun loadProfile(): PlayerProfile = loadProfileForAccount(null)

    fun saveProfile(profile: PlayerProfile) {
        saveProfileForAccount(null, profile)
    }

    fun loadSettings(): GameSettings {
        val raw = prefs.getString(KEY_SETTINGS, null) ?: return GameSettings()
        return runCatching { json.decodeFromString<GameSettings>(raw) }.getOrElse { GameSettings() }
    }

    fun saveSettings(settings: GameSettings) {
        runCatching {
            prefs.edit().putString(KEY_SETTINGS, json.encodeToString(settings)).apply()
        }
    }

    fun loadOtaFeedUrl(): String {
        val saved = prefs.getString(KEY_OTA_URL, null)?.trim().orEmpty()
        return if (saved.startsWith("http://", ignoreCase = true) || saved.startsWith("https://", ignoreCase = true)) {
            saved
        } else {
            OtaConstants.DEFAULT_GITHUB_OTA_URL
        }
    }

    fun saveOtaFeedUrl(url: String): String {
        val clean = url.trim()
        val safe = if (clean.startsWith("http://", ignoreCase = true) || clean.startsWith("https://", ignoreCase = true)) {
            clean
        } else {
            OtaConstants.DEFAULT_GITHUB_OTA_URL
        }
        prefs.edit().putString(KEY_OTA_URL, safe).apply()
        return safe
    }

    fun loadCachedOtaPayload(): RemoteLiveContentPayload? {
        val raw = prefs.getString(KEY_OTA_CACHE, null) ?: return null
        return runCatching { json.decodeFromString<RemoteLiveContentPayload>(raw) }.getOrNull()
    }

    fun saveCachedOtaPayload(payload: RemoteLiveContentPayload) {
        runCatching {
            prefs.edit().putString(KEY_OTA_CACHE, json.encodeToString(payload)).apply()
        }
    }

    fun loadLastSeenOtaRevision(): Int = prefs.getInt(KEY_OTA_SEEN_REV, 0)

    fun saveLastSeenOtaRevision(revision: Int) {
        prefs.edit().putInt(KEY_OTA_SEEN_REV, revision).apply()
    }

    fun loadOtaEtag(): String? = prefs.getString(KEY_OTA_ETAG, null)?.takeIf { it.isNotBlank() }

    fun saveOtaEtag(etag: String?) {
        if (etag.isNullOrBlank()) {
            prefs.edit().remove(KEY_OTA_ETAG).apply()
        } else {
            prefs.edit().putString(KEY_OTA_ETAG, etag.trim()).apply()
        }
    }

    fun loadDismissedOtaRevision(): Int = prefs.getInt(KEY_OTA_DISMISSED_REV, 0)

    fun saveDismissedOtaRevision(revision: Int) {
        prefs.edit().putInt(KEY_OTA_DISMISSED_REV, revision).apply()
    }

    /** رمز GitHub الإداري في ملف منفصل مستثنى من النسخ الاحتياطي (راجع res/xml/backup_rules.xml). */
    private val secretPrefs by lazy {
        context.applicationContext.getSharedPreferences(SECRET_PREFS_NAME, Context.MODE_PRIVATE)
    }

    fun loadAdminGithubPat(): String {
        val legacy = prefs.getString(KEY_ADMIN_GH_PAT, null)?.trim().orEmpty()
        if (legacy.isNotEmpty()) {
            // ترحيل من الملف القديم القابل للنسخ الاحتياطي مرة واحدة
            secretPrefs.edit().putString(KEY_ADMIN_GH_PAT, legacy).apply()
            prefs.edit().remove(KEY_ADMIN_GH_PAT).apply()
        }
        return secretPrefs.getString(KEY_ADMIN_GH_PAT, null)?.trim().orEmpty()
    }

    fun saveAdminGithubPat(token: String) {
        val clean = token.trim()
        prefs.edit().remove(KEY_ADMIN_GH_PAT).apply()
        if (clean.isEmpty()) {
            secretPrefs.edit().remove(KEY_ADMIN_GH_PAT).apply()
        } else {
            secretPrefs.edit().putString(KEY_ADMIN_GH_PAT, clean).apply()
        }
    }

    fun loadGithubPublishConfig(): GithubPublishConfig {
        val raw = prefs.getString(KEY_ADMIN_GH_CFG, null) ?: return GithubPublishConfig()
        return runCatching { json.decodeFromString<GithubPublishConfig>(raw) }.getOrElse { GithubPublishConfig() }
    }

    fun saveGithubPublishConfig(config: GithubPublishConfig) {
        runCatching {
            prefs.edit().putString(KEY_ADMIN_GH_CFG, json.encodeToString(config)).apply()
        }
    }

    fun exportBackupJson(profile: PlayerProfile, settings: GameSettings): String {
        val wrapper = mapOf(
            "schema" to "relics_backup_v1",
            "exportedAtMs" to System.currentTimeMillis().toString(),
            "profile" to json.encodeToString(profile),
            "settings" to json.encodeToString(settings)
        )
        return json.encodeToString(wrapper)
    }

    fun restoreBackupJson(rawJson: String, targetUid: String? = null): Result<Pair<PlayerProfile, GameSettings>> = runCatching {
        val wrapper = json.decodeFromString<Map<String, String>>(rawJson)
        require(wrapper["schema"] == "relics_backup_v1") { "Invalid backup schema" }
        val profRaw = wrapper["profile"] ?: error("Missing profile payload")
        val setRaw = wrapper["settings"] ?: error("Missing settings payload")
        val decodedProfile = json.decodeFromString<PlayerProfile>(profRaw)
        val restoredSettings = json.decodeFromString<GameSettings>(setRaw)
        require(decodedProfile.highestUnlockedLevel >= 1) { "Invalid profile level" }
        require(decodedProfile.coins >= 0) { "Invalid coins value" }
        val restoredProfile = migrateProfileIfNeeded(decodedProfile, targetUid)
        saveProfileForAccount(targetUid, restoredProfile)
        saveSettings(restoredSettings)
        restoredProfile to restoredSettings
    }

    companion object {
        private const val PREFS_NAME = "relics_kingdom_prefs_v1"
        private const val SECRET_PREFS_NAME = "relics_admin_secrets"
        private const val KEY_PROFILE = "relics_kingdom_profile_v1"
        private const val KEY_PROFILE_GUEST = "relics_kingdom_profile_guest_v1"
        private const val KEY_PROFILE_UID_PREFIX = "relics_kingdom_profile_uid_"
        private const val KEY_SETTINGS = "relics_kingdom_settings_v1"
        private const val KEY_OTA_URL = "relics_github_ota_url_v1"
        private const val KEY_OTA_CACHE = "relics_github_ota_cache_v1"
        private const val KEY_OTA_SEEN_REV = "relics_github_ota_seen_rev_v1"
        private const val KEY_OTA_ETAG = "relics_github_ota_etag_v1"
        private const val KEY_OTA_DISMISSED_REV = "relics_github_ota_dismissed_rev_v1"
        private const val KEY_ADMIN_GH_PAT = "relics_admin_gh_pat_v1"
        private const val KEY_ADMIN_GH_CFG = "relics_admin_gh_cfg_v1"

        fun defaultProfile(): PlayerProfile = PlayerProfile(
            powerUps = mapOf(
                PowerUpType.ROYAL_HAMMER to 2,
                PowerUpType.SIEGE_BOMB to 1,
                PowerUpType.LIGHTNING_SWORD to 1,
                PowerUpType.KINGS_SEAL to 1
            )
        )
    }
}
