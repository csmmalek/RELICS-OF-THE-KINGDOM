package com.example.relics.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.SoundPool
import android.net.Uri
import com.example.R
import com.example.relics.model.GameSettings
import com.example.relics.storage.CloudMediaPackManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

enum class SoundEffect(val rawResId: Int) {
    UI_CLICK(R.raw.sfx_ui_click),
    UI_PRESS(R.raw.sfx_ui_press),
    PANEL_OPEN(R.raw.sfx_panel_open),
    PANEL_CLOSE(R.raw.sfx_panel_close),
    SETTINGS_TOGGLE(R.raw.sfx_settings_toggle),
    LEVEL_SELECT(R.raw.sfx_level_select),
    PIECE_SELECT(R.raw.sfx_piece_select),
    VALID_SWAP(R.raw.sfx_valid_swap),
    INVALID_SWAP(R.raw.sfx_invalid_swap),
    MATCH_3(R.raw.sfx_match_3),
    MATCH_4(R.raw.sfx_match_4),
    MATCH_5(R.raw.sfx_match_5),
    CASCADE_COMBO(R.raw.sfx_cascade_combo),
    PIECE_LAND(R.raw.sfx_piece_land),
    HAMMER(R.raw.sfx_hammer),
    BOMB(R.raw.sfx_bomb),
    LIGHTNING(R.raw.sfx_lightning),
    SEAL(R.raw.sfx_seal),
    ICE_BREAK(R.raw.sfx_ice_break),
    CRATE_BREAK(R.raw.sfx_crate_break),
    VICTORY(R.raw.sfx_victory),
    DEFEAT(R.raw.sfx_defeat),
    REWARD(R.raw.sfx_reward),
    GOAL_FLY(R.raw.ext_sfx_goal_fly),
    GOAL_COLLECT(R.raw.ext_sfx_goal_collect),
    GOAL_DONE(R.raw.ext_sfx_goal_done),
    COMBO_2(R.raw.ext_sfx_combo_2),
    COMBO_3(R.raw.ext_sfx_combo_3),
    COMBO_4(R.raw.ext_sfx_combo_4),
    FEVER_BURST(R.raw.ext_sfx_fever_burst)
}

class SoundEngine(private val context: Context) {
    private val appContext = context.applicationContext
    private val soundPool: SoundPool
    private val loadedIds = mutableMapOf<SoundEffect, Int>()
    private val readyIds = hashSetOf<Int>()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var musicPlayer: MediaPlayer? = null
    private var cloudMusicFile: java.io.File? = null
    private var settings: GameSettings = GameSettings()
    private var isMusicPausedByLifecycle = false

    init {
        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
        soundPool = SoundPool.Builder()
            .setMaxStreams(8)
            .setAudioAttributes(attrs)
            .build()
        soundPool.setOnLoadCompleteListener { _, sampleId, status ->
            if (status == 0) readyIds.add(sampleId)
        }
        SoundEffect.entries.forEach { effect ->
            runCatching {
                val id = soundPool.load(appContext, effect.rawResId, 1)
                loadedIds[effect] = id
            }
        }
        scope.launch {
            var wasInstalled = false
            CloudMediaPackManager.state.collect { pack ->
                if (pack.installed && !wasInstalled) {
                    cloudMusicFile = CloudMediaPackManager.assetFile(appContext, "audio/music_ice_loop.mp3")
                    mapOf(
                        SoundEffect.UI_CLICK to "audio/ui_click.mp3",
                        SoundEffect.PANEL_OPEN to "audio/bell_unlock.mp3",
                        SoundEffect.MATCH_3 to "audio/match_1.mp3",
                        SoundEffect.MATCH_4 to "audio/match_2.mp3",
                        SoundEffect.MATCH_5 to "audio/match_3.mp3",
                        SoundEffect.CASCADE_COMBO to "audio/combo_fire.mp3",
                        SoundEffect.HAMMER to "audio/wood_hit.mp3",
                        SoundEffect.BOMB to "audio/tnt_explode.mp3",
                        SoundEffect.LIGHTNING to "audio/rocket_launch.mp3",
                        SoundEffect.VICTORY to "audio/win_fantasy.mp3",
                        SoundEffect.REWARD to "audio/bonus.mp3"
                    ).forEach { (effect, path) ->
                        CloudMediaPackManager.assetFile(appContext, path)?.let { file ->
                            val newId = soundPool.load(file.absolutePath, 1)
                            loadedIds.put(effect, newId)?.let { previous ->
                                readyIds.remove(previous)
                                soundPool.unload(previous)
                            }
                        }
                    }
                    runCatching { musicPlayer?.release() }
                    musicPlayer = null
                    syncMusicPlayback()
                }
                wasInstalled = pack.installed
            }
        }
    }

    fun applySettings(newSettings: GameSettings) {
        settings = newSettings
        syncMusicPlayback()
    }

    fun startMusic() {
        isMusicPausedByLifecycle = false
        syncMusicPlayback()
    }

    fun onAppPause() {
        isMusicPausedByLifecycle = true
        runCatching {
            if (musicPlayer?.isPlaying == true) musicPlayer?.pause()
        }
    }

    fun onAppResume() {
        isMusicPausedByLifecycle = false
        syncMusicPlayback()
    }

    private fun syncMusicPlayback() {
        val vol = (settings.masterVolume * settings.musicVolume * 0.65f).coerceIn(0f, 1f)
        if (!settings.musicEnabled || vol <= 0.005f || isMusicPausedByLifecycle) {
            runCatching {
                if (musicPlayer?.isPlaying == true) musicPlayer?.pause()
            }
            return
        }
        val player = musicPlayer ?: runCatching {
            val cloudFile = cloudMusicFile ?: CloudMediaPackManager.assetFile(appContext, "audio/music_ice_loop.mp3")
            (if (cloudFile != null) MediaPlayer.create(appContext, Uri.fromFile(cloudFile))
            else MediaPlayer.create(appContext, R.raw.music_royal_kingdom))?.apply {
                isLooping = true
            }
        }.getOrNull().also { musicPlayer = it } ?: return

        runCatching {
            player.setVolume(vol, vol)
            if (!player.isPlaying) player.start()
        }
    }

    fun playSfx(effect: SoundEffect, pitch: Float = 1f) {
        if (!settings.sfxEnabled) return
        val vol = (settings.masterVolume * settings.sfxVolume).coerceIn(0f, 1f)
        if (vol <= 0.005f) return
        val soundId = loadedIds[effect] ?: return
        if (soundId !in readyIds) return
        val rate = pitch.coerceIn(0.6f, 1.6f)
        runCatching {
            soundPool.play(soundId, vol, vol, 1, 0, rate)
        }
    }

    fun playCombo(comboWave: Int) {
        val basePitch = (0.98f + (comboWave - 1) * 0.05f).coerceAtMost(1.30f)
        when {
            comboWave >= 4 -> {
                playSfx(SoundEffect.COMBO_4, basePitch)
                playSfx(SoundEffect.CASCADE_COMBO, basePitch)
            }
            comboWave == 3 -> playSfx(SoundEffect.COMBO_3, basePitch)
            comboWave == 2 -> playSfx(SoundEffect.COMBO_2, basePitch)
            else -> playSfx(SoundEffect.MATCH_3, 1f)
        }
    }

    fun release() {
        scope.cancel()
        runCatching { musicPlayer?.release() }
        musicPlayer = null
        runCatching { soundPool.release() }
        loadedIds.clear()
        readyIds.clear()
    }
}
