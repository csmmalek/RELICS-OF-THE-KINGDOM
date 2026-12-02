package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.i18n.GameLanguage
import com.example.model.GameSettings
import com.example.model.GraphicsQuality
import com.example.model.NightmareScenario
import com.example.model.PlayerProfile
import com.example.model.PowerUpType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.match3Store: DataStore<Preferences> by preferencesDataStore(name = "relics_match3_prefs")

class GameDataStore(private val context: Context) {

    private object Keys {
        val HIGHEST_UNLOCKED = intPreferencesKey("highest_unlocked_level")
        val LEVEL_STARS = stringSetPreferencesKey("level_stars")
        val LEVEL_SCORES = stringSetPreferencesKey("level_best_scores")
        val SKIPPED_LEVELS = stringSetPreferencesKey("skipped_levels")
        val CLEARED_NIGHTMARES = stringSetPreferencesKey("cleared_nightmares")
        val COINS = intPreferencesKey("coins")
        val POWERUP_HAMMER = intPreferencesKey("pu_hammer")
        val POWERUP_BOMB = intPreferencesKey("pu_bomb")
        val POWERUP_LIGHTNING = intPreferencesKey("pu_lightning")
        val POWERUP_SEAL = intPreferencesKey("pu_seal")

        val DAILY_STREAK_DAY = intPreferencesKey("daily_streak_day")
        val LAST_DAILY_EPOCH = longPreferencesKey("last_daily_epoch")
        val TOTAL_MATCHED = intPreferencesKey("total_matched")
        val TOTAL_SPECIALS = intPreferencesKey("total_specials")
        val TOTAL_OBSTACLES = intPreferencesKey("total_obstacles")
        val TOTAL_WINS = intPreferencesKey("total_wins")
        val CLAIMED_QUESTS = stringSetPreferencesKey("claimed_quests")
        val CLAIMED_ACHIEVEMENTS = stringSetPreferencesKey("claimed_achievements")
        val RELIC_LEVELS = stringSetPreferencesKey("hall_relic_levels")
        val EQUIPPED_RELICS = stringPreferencesKey("hall_equipped_relics")

        val MASTER_VOL = floatPreferencesKey("master_volume")
        val MUSIC_VOL = floatPreferencesKey("music_volume")
        val SFX_VOL = floatPreferencesKey("sfx_volume")
        val MUSIC_ON = booleanPreferencesKey("music_enabled")
        val SFX_ON = booleanPreferencesKey("sfx_enabled")
        val VIBRATION_ON = booleanPreferencesKey("vibration_enabled")
        val LANGUAGE = stringPreferencesKey("language_code")
        val QUALITY = stringPreferencesKey("graphics_quality")
        val DISPLAY_NAME = stringPreferencesKey("player_display_name")
        val EQUIPPED_AVATAR = stringPreferencesKey("equipped_avatar_id")
        val UNLOCKED_AVATARS = stringSetPreferencesKey("unlocked_avatars")
        val CLAIMED_EVENTS = stringSetPreferencesKey("claimed_events")
    }

    val profileFlow: Flow<PlayerProfile> = context.match3Store.data.map { prefs ->
        val starsMap = parseIntMap(prefs[Keys.LEVEL_STARS])
        val scoresMap = parseIntMap(prefs[Keys.LEVEL_SCORES])
        val skipped = (prefs[Keys.SKIPPED_LEVELS] ?: emptySet()).mapNotNull { it.toIntOrNull() }.toSet()
        val nightmares = (prefs[Keys.CLEARED_NIGHTMARES] ?: emptySet()).mapNotNull { name ->
            runCatching { NightmareScenario.valueOf(name) }.getOrNull()
        }.toSet()

        val powerUps = mapOf(
            PowerUpType.ROYAL_HAMMER to (prefs[Keys.POWERUP_HAMMER] ?: 3),
            PowerUpType.SIEGE_BOMB to (prefs[Keys.POWERUP_BOMB] ?: 3),
            PowerUpType.LIGHTNING_SWORD to (prefs[Keys.POWERUP_LIGHTNING] ?: 3),
            PowerUpType.KINGS_SEAL to (prefs[Keys.POWERUP_SEAL] ?: 2)
        )

        val rawRelics = parseStringIntMap(prefs[Keys.RELIC_LEVELS])
        val relicLevels = if (rawRelics.isEmpty()) mapOf("relic_crown_regent" to 1) else rawRelics
        val rawEquipped = prefs[Keys.EQUIPPED_RELICS]
        val equipped = if (rawEquipped == null) {
            listOf("relic_crown_regent")
        } else if (rawEquipped.isBlank()) {
            emptyList()
        } else {
            rawEquipped.split(",").filter { it.isNotBlank() && relicLevels.containsKey(it) }.take(2)
        }

        PlayerProfile(
            highestUnlockedLevel = (prefs[Keys.HIGHEST_UNLOCKED] ?: 1).coerceIn(1, LevelCatalog.levels.size),
            levelStars = starsMap,
            levelBestScores = scoresMap,
            skippedLevels = skipped,
            clearedNightmares = nightmares,
            coins = prefs[Keys.COINS] ?: 220,
            powerUps = powerUps,
            dailyStreakDay = (prefs[Keys.DAILY_STREAK_DAY] ?: 1).coerceIn(1, 7),
            lastDailyClaimEpochDay = prefs[Keys.LAST_DAILY_EPOCH] ?: -1L,
            totalPiecesMatched = prefs[Keys.TOTAL_MATCHED] ?: 0,
            totalSpecialsForged = prefs[Keys.TOTAL_SPECIALS] ?: 0,
            totalObstaclesBroken = prefs[Keys.TOTAL_OBSTACLES] ?: 0,
            totalLevelsWon = prefs[Keys.TOTAL_WINS] ?: 0,
            claimedQuestIds = prefs[Keys.CLAIMED_QUESTS] ?: emptySet(),
            claimedAchievementIds = prefs[Keys.CLAIMED_ACHIEVEMENTS] ?: emptySet(),
            relicLevels = relicLevels,
            equippedRelicIds = equipped,
            displayName = prefs[Keys.DISPLAY_NAME] ?: "",
            equippedAvatarId = prefs[Keys.EQUIPPED_AVATAR] ?: "avatar_prince",
            unlockedAvatars = (prefs[Keys.UNLOCKED_AVATARS] ?: setOf("avatar_prince")) + "avatar_prince",
            claimedEventIds = prefs[Keys.CLAIMED_EVENTS] ?: emptySet()
        )
    }

    val settingsFlow: Flow<GameSettings> = context.match3Store.data.map { prefs ->
        val lang = when (prefs[Keys.LANGUAGE]) {
            GameLanguage.ENGLISH.code -> GameLanguage.ENGLISH
            else -> GameLanguage.ARABIC
        }
        val quality = when (prefs[Keys.QUALITY]) {
            GraphicsQuality.LOW.name -> GraphicsQuality.LOW
            GraphicsQuality.MEDIUM.name -> GraphicsQuality.MEDIUM
            else -> GraphicsQuality.HIGH
        }
        GameSettings(
            masterVolume = prefs[Keys.MASTER_VOL] ?: 0.85f,
            musicVolume = prefs[Keys.MUSIC_VOL] ?: 0.65f,
            sfxVolume = prefs[Keys.SFX_VOL] ?: 0.90f,
            musicEnabled = prefs[Keys.MUSIC_ON] ?: true,
            sfxEnabled = prefs[Keys.SFX_ON] ?: true,
            vibrationEnabled = prefs[Keys.VIBRATION_ON] ?: true,
            language = lang,
            graphicsQuality = quality
        )
    }

    suspend fun saveProfile(profile: PlayerProfile) {
        context.match3Store.edit { prefs ->
            prefs[Keys.HIGHEST_UNLOCKED] = profile.highestUnlockedLevel
            prefs[Keys.LEVEL_STARS] = profile.levelStars.entries.map { "${it.key}:${it.value}" }.toSet()
            prefs[Keys.LEVEL_SCORES] = profile.levelBestScores.entries.map { "${it.key}:${it.value}" }.toSet()
            prefs[Keys.SKIPPED_LEVELS] = profile.skippedLevels.map { it.toString() }.toSet()
            prefs[Keys.CLEARED_NIGHTMARES] = profile.clearedNightmares.map { it.name }.toSet()
            prefs[Keys.COINS] = profile.coins
            prefs[Keys.POWERUP_HAMMER] = profile.powerUps[PowerUpType.ROYAL_HAMMER] ?: 0
            prefs[Keys.POWERUP_BOMB] = profile.powerUps[PowerUpType.SIEGE_BOMB] ?: 0
            prefs[Keys.POWERUP_LIGHTNING] = profile.powerUps[PowerUpType.LIGHTNING_SWORD] ?: 0
            prefs[Keys.POWERUP_SEAL] = profile.powerUps[PowerUpType.KINGS_SEAL] ?: 0
            prefs[Keys.DAILY_STREAK_DAY] = profile.dailyStreakDay
            prefs[Keys.LAST_DAILY_EPOCH] = profile.lastDailyClaimEpochDay
            prefs[Keys.TOTAL_MATCHED] = profile.totalPiecesMatched
            prefs[Keys.TOTAL_SPECIALS] = profile.totalSpecialsForged
            prefs[Keys.TOTAL_OBSTACLES] = profile.totalObstaclesBroken
            prefs[Keys.TOTAL_WINS] = profile.totalLevelsWon
            prefs[Keys.CLAIMED_QUESTS] = profile.claimedQuestIds
            prefs[Keys.CLAIMED_ACHIEVEMENTS] = profile.claimedAchievementIds
            prefs[Keys.RELIC_LEVELS] = profile.relicLevels.entries.map { "${it.key}:${it.value}" }.toSet()
            prefs[Keys.EQUIPPED_RELICS] = profile.equippedRelicIds.joinToString(",")
            prefs[Keys.DISPLAY_NAME] = profile.displayName
            prefs[Keys.EQUIPPED_AVATAR] = profile.equippedAvatarId
            prefs[Keys.UNLOCKED_AVATARS] = profile.unlockedAvatars + "avatar_prince"
            prefs[Keys.CLAIMED_EVENTS] = profile.claimedEventIds
        }
    }

    suspend fun saveSettings(settings: GameSettings) {
        context.match3Store.edit { prefs ->
            prefs[Keys.MASTER_VOL] = settings.masterVolume
            prefs[Keys.MUSIC_VOL] = settings.musicVolume
            prefs[Keys.SFX_VOL] = settings.sfxVolume
            prefs[Keys.MUSIC_ON] = settings.musicEnabled
            prefs[Keys.SFX_ON] = settings.sfxEnabled
            prefs[Keys.VIBRATION_ON] = settings.vibrationEnabled
            prefs[Keys.LANGUAGE] = settings.language.code
            prefs[Keys.QUALITY] = settings.graphicsQuality.name
        }
    }

    suspend fun resetSettingsToDefaults() {
        saveSettings(GameSettings())
    }

    private fun parseIntMap(entries: Set<String>?): Map<Int, Int> {
        if (entries.isNullOrEmpty()) return emptyMap()
        return entries.mapNotNull { entry ->
            val parts = entry.split(":")
            val key = parts.getOrNull(0)?.toIntOrNull()
            val value = parts.getOrNull(1)?.toIntOrNull()
            if (key != null && value != null) key to value else null
        }.toMap()
    }

    private fun parseStringIntMap(entries: Set<String>?): Map<String, Int> {
        if (entries.isNullOrEmpty()) return emptyMap()
        return entries.mapNotNull { entry ->
            val parts = entry.split(":")
            val key = parts.getOrNull(0)
            val value = parts.getOrNull(1)?.toIntOrNull()
            if (!key.isNullOrBlank() && value != null) key to value else null
        }.toMap()
    }
}
