package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.i18n.GameLanguage
import com.example.model.GameSettings
import com.example.model.GraphicsQuality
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
        val COINS = intPreferencesKey("coins")
        val POWERUP_HAMMER = intPreferencesKey("pu_hammer")
        val POWERUP_BOMB = intPreferencesKey("pu_bomb")
        val POWERUP_LIGHTNING = intPreferencesKey("pu_lightning")
        val POWERUP_SEAL = intPreferencesKey("pu_seal")

        val MASTER_VOL = floatPreferencesKey("master_volume")
        val MUSIC_VOL = floatPreferencesKey("music_volume")
        val SFX_VOL = floatPreferencesKey("sfx_volume")
        val MUSIC_ON = booleanPreferencesKey("music_enabled")
        val SFX_ON = booleanPreferencesKey("sfx_enabled")
        val VIBRATION_ON = booleanPreferencesKey("vibration_enabled")
        val LANGUAGE = stringPreferencesKey("language_code")
        val QUALITY = stringPreferencesKey("graphics_quality")
    }

    val profileFlow: Flow<PlayerProfile> = context.match3Store.data.map { prefs ->
        val starsMap = parseIntMap(prefs[Keys.LEVEL_STARS])
        val scoresMap = parseIntMap(prefs[Keys.LEVEL_SCORES])
        val powerUps = mapOf(
            PowerUpType.ROYAL_HAMMER to (prefs[Keys.POWERUP_HAMMER] ?: 3),
            PowerUpType.SIEGE_BOMB to (prefs[Keys.POWERUP_BOMB] ?: 3),
            PowerUpType.LIGHTNING_SWORD to (prefs[Keys.POWERUP_LIGHTNING] ?: 3),
            PowerUpType.KINGS_SEAL to (prefs[Keys.POWERUP_SEAL] ?: 2)
        )
        PlayerProfile(
            highestUnlockedLevel = (prefs[Keys.HIGHEST_UNLOCKED] ?: 1).coerceIn(1, LevelCatalog.levels.size),
            levelStars = starsMap,
            levelBestScores = scoresMap,
            coins = prefs[Keys.COINS] ?: 150,
            powerUps = powerUps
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
            prefs[Keys.COINS] = profile.coins
            prefs[Keys.POWERUP_HAMMER] = profile.powerUps[PowerUpType.ROYAL_HAMMER] ?: 0
            prefs[Keys.POWERUP_BOMB] = profile.powerUps[PowerUpType.SIEGE_BOMB] ?: 0
            prefs[Keys.POWERUP_LIGHTNING] = profile.powerUps[PowerUpType.LIGHTNING_SWORD] ?: 0
            prefs[Keys.POWERUP_SEAL] = profile.powerUps[PowerUpType.KINGS_SEAL] ?: 0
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
}
