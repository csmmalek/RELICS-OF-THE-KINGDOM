package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.SoundPool
import com.example.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlin.random.Random

enum class SoundEffect {
    UI_CLICK,
    UI_PRESS,
    PANEL_OPEN,
    PANEL_CLOSE,
    LEVEL_SELECT,
    SETTINGS_TOGGLE,
    PIECE_SELECT,
    VALID_SWAP,
    INVALID_SWAP,
    MATCH_3,
    MATCH_4,
    MATCH_5,
    PIECE_LAND,
    CASCADE_COMBO,
    POWERUP_HAMMER,
    POWERUP_BOMB,
    POWERUP_LIGHTNING,
    POWERUP_SEAL,
    VICTORY,
    DEFEAT,
    REWARD_COLLECT,
    ICE_BREAK,
    CRATE_BREAK,
    RELIC_UNLOCK
}

class SoundEngine(private val context: Context) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val soundIds = mutableMapOf<SoundEffect, Int>()

    @Volatile
    private var soundPool: SoundPool? = null

    @Volatile
    private var musicPlayer: MediaPlayer? = null

    @Volatile
    private var masterVolume: Float = 0.85f

    @Volatile
    private var musicVolume: Float = 0.65f

    @Volatile
    private var sfxVolume: Float = 0.90f

    @Volatile
    private var musicEnabled: Boolean = true

    @Volatile
    private var sfxEnabled: Boolean = true

    @Volatile
    private var isResumed: Boolean = true

    @Volatile
    private var released: Boolean = false

    private var lastMatchPlayTimeMs = 0L

    init {
        scope.launch {
            if (!released) {
                safeInitSoundPool()
            }
            if (!released) {
                safeStartMusicLoop()
            }
        }
    }

    private fun safeInitSoundPool() {
        try {
            val attrs = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()

            val pool = SoundPool.Builder()
                .setMaxStreams(8)
                .setAudioAttributes(attrs)
                .build()
            soundPool = pool

            val rawMap = mapOf(
                SoundEffect.UI_CLICK to R.raw.sfx_ui_click,
                SoundEffect.UI_PRESS to R.raw.sfx_ui_press,
                SoundEffect.PANEL_OPEN to R.raw.sfx_panel_open,
                SoundEffect.PANEL_CLOSE to R.raw.sfx_panel_close,
                SoundEffect.LEVEL_SELECT to R.raw.sfx_level_select,
                SoundEffect.SETTINGS_TOGGLE to R.raw.sfx_settings_toggle,
                SoundEffect.PIECE_SELECT to R.raw.sfx_piece_select,
                SoundEffect.VALID_SWAP to R.raw.sfx_valid_swap,
                SoundEffect.INVALID_SWAP to R.raw.sfx_invalid_swap,
                SoundEffect.MATCH_3 to R.raw.sfx_match_3,
                SoundEffect.MATCH_4 to R.raw.sfx_match_4,
                SoundEffect.MATCH_5 to R.raw.sfx_match_5,
                SoundEffect.PIECE_LAND to R.raw.sfx_piece_land,
                SoundEffect.CASCADE_COMBO to R.raw.sfx_cascade_combo,
                SoundEffect.POWERUP_HAMMER to R.raw.sfx_hammer,
                SoundEffect.POWERUP_BOMB to R.raw.sfx_bomb,
                SoundEffect.POWERUP_LIGHTNING to R.raw.sfx_lightning,
                SoundEffect.POWERUP_SEAL to R.raw.sfx_seal,
                SoundEffect.VICTORY to R.raw.sfx_victory,
                SoundEffect.DEFEAT to R.raw.sfx_defeat,
                SoundEffect.REWARD_COLLECT to R.raw.sfx_reward,
                SoundEffect.ICE_BREAK to R.raw.sfx_ice_break,
                SoundEffect.CRATE_BREAK to R.raw.sfx_crate_break,
                SoundEffect.RELIC_UNLOCK to R.raw.sfx_reward
            )

            rawMap.forEach { (effect, resId) ->
                if (released) return
                runCatching {
                    soundIds[effect] = pool.load(context, resId, 1)
                }
            }
        } catch (_: Throwable) {
            soundPool = null
        }
    }

    private fun safeStartMusicLoop() {
        try {
            val player = MediaPlayer.create(context, R.raw.music_royal_kingdom) ?: return
            if (released) {
                player.release()
                return
            }
            player.isLooping = true
            musicPlayer = player
            applyMusicGain()
            if (musicEnabled && isResumed) {
                player.start()
            }
        } catch (_: Throwable) {
            musicPlayer = null
        }
    }

    fun updateAudioConfig(
        master: Float,
        music: Float,
        sfx: Float,
        musicOn: Boolean,
        sfxOn: Boolean
    ) {
        masterVolume = master.coerceIn(0f, 1f)
        musicVolume = music.coerceIn(0f, 1f)
        sfxVolume = sfx.coerceIn(0f, 1f)
        musicEnabled = musicOn
        sfxEnabled = sfxOn
        applyMusicGain()
    }

    fun play(effect: SoundEffect, pitchBoost: Float = 1.0f) {
        if (!sfxEnabled || !isResumed || released) return
        val pool = soundPool ?: return
        val id = soundIds[effect] ?: return
        val effectiveVol = (masterVolume * sfxVolume).coerceIn(0f, 1f)
        if (effectiveVol <= 0.01f) return

        val now = System.currentTimeMillis()
        if ((effect == SoundEffect.PIECE_LAND || effect == SoundEffect.MATCH_3) && now - lastMatchPlayTimeMs < 45L) {
            return
        }
        if (effect == SoundEffect.MATCH_3 || effect == SoundEffect.PIECE_LAND) {
            lastMatchPlayTimeMs = now
        }

        try {
            val jitter = 1.0f + (Random.nextFloat() - 0.5f) * 0.08f
            val rate = (pitchBoost * jitter).coerceIn(0.65f, 1.85f)
            pool.play(id, effectiveVol, effectiveVol, 1, 0, rate)
        } catch (_: Throwable) {
        }
    }

    fun onResume() {
        isResumed = true
        applyMusicGain()
    }

    fun onPause() {
        isResumed = false
        try {
            val player = musicPlayer ?: return
            if (player.isPlaying) {
                player.pause()
            }
        } catch (_: Throwable) {
        }
    }

    fun release() {
        released = true
        scope.cancel()
        try {
            musicPlayer?.let { player ->
                if (player.isPlaying) player.stop()
                player.release()
            }
        } catch (_: Throwable) {
        }
        musicPlayer = null
        try {
            soundPool?.release()
        } catch (_: Throwable) {
        }
        soundPool = null
    }

    private fun applyMusicGain() {
        val player = musicPlayer ?: return
        val gain = if (musicEnabled && isResumed && !released) {
            (masterVolume * musicVolume * 0.55f).coerceIn(0f, 1f)
        } else {
            0f
        }
        try {
            player.setVolume(gain, gain)
            if (musicEnabled && isResumed && !released && gain > 0.005f) {
                if (!player.isPlaying) player.start()
            } else if (player.isPlaying) {
                player.pause()
            }
        } catch (_: Throwable) {
        }
    }
}
