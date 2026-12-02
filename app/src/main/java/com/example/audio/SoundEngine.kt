package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.SoundPool
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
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
    REWARD_COLLECT
}

class SoundEngine(private val context: Context) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val soundIds = mutableMapOf<SoundEffect, Int>()
    private val sampleRate = 22050

    @Volatile
    private var soundPool: SoundPool? = null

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
    private var musicTrack: AudioTrack? = null

    private var musicThread: Thread? = null

    @Volatile
    private var keepMusicRunning = false

    @Volatile
    private var released = false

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

            val dir = File(context.cacheDir, "kingdom_sfx").apply { mkdirs() }
            SoundEffect.entries.forEach { effect ->
                if (released) return
                val pcm = synthesizeEffect(effect)
                val file = File(dir, "${effect.name.lowercase()}.wav")
                writeWavFile(file, pcm, sampleRate)
                soundIds[effect] = pool.load(file.absolutePath, 1)
            }
        } catch (_: Throwable) {
            soundPool = null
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
            val track = musicTrack
            if (track != null && track.state == AudioTrack.STATE_INITIALIZED) {
                track.setVolume(0f)
            }
        } catch (_: Throwable) {
        }
    }

    fun release() {
        released = true
        keepMusicRunning = false
        scope.cancel()
        musicThread?.interrupt()
        musicThread = null
        try {
            val track = musicTrack
            if (track != null && track.state == AudioTrack.STATE_INITIALIZED) {
                track.stop()
            }
            track?.release()
        } catch (_: Throwable) {
        }
        musicTrack = null
        try {
            soundPool?.release()
        } catch (_: Throwable) {
        }
        soundPool = null
    }

    private fun applyMusicGain() {
        val gain = if (musicEnabled && isResumed && !released) {
            (masterVolume * musicVolume * 0.40f).coerceIn(0f, 1f)
        } else {
            0f
        }
        try {
            val track = musicTrack
            if (track != null && track.state == AudioTrack.STATE_INITIALIZED) {
                track.setVolume(gain)
            }
        } catch (_: Throwable) {
        }
    }

    private fun safeStartMusicLoop() {
        try {
            val rawMinBuf = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            )
            if (rawMinBuf <= 0) return
            val minBuf = rawMinBuf.coerceAtLeast(4096)

            val loopPcm = synthesizeRoyalMusicLoop()
            if (released) return

            val attrs = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                .build()

            val format = AudioFormat.Builder()
                .setSampleRate(sampleRate)
                .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                .build()

            val track = AudioTrack.Builder()
                .setAudioAttributes(attrs)
                .setAudioFormat(format)
                .setBufferSizeInBytes(minBuf)
                .setTransferMode(AudioTrack.MODE_STREAM)
                .build()

            if (track.state != AudioTrack.STATE_INITIALIZED) {
                track.release()
                return
            }

            musicTrack = track
            keepMusicRunning = true
            applyMusicGain()
            track.play()

            musicThread = Thread {
                val chunkSize = 2048
                var offset = 0
                while (keepMusicRunning && !released && !Thread.currentThread().isInterrupted) {
                    if (!musicEnabled || !isResumed || masterVolume <= 0.01f || musicVolume <= 0.01f) {
                        try {
                            Thread.sleep(120)
                        } catch (_: InterruptedException) {
                            break
                        }
                        continue
                    }
                    try {
                        val end = (offset + chunkSize).coerceAtMost(loopPcm.size)
                        val written = track.write(loopPcm, offset, end - offset)
                        if (written < 0) break
                        offset = if (end >= loopPcm.size) 0 else end
                    } catch (_: Throwable) {
                        break
                    }
                }
            }.apply {
                isDaemon = true
                name = "KingdomMusicLoop"
                start()
            }
        } catch (_: Throwable) {
            musicTrack = null
            keepMusicRunning = false
        }
    }

    private fun synthesizeRoyalMusicLoop(): ShortArray {
        val durationSec = 8.0
        val totalSamples = (sampleRate * durationSec).toInt()
        val buffer = DoubleArray(totalSamples)

        val chordNotes = listOf(
            Triple(0.0, 146.83, 2.0),
            Triple(0.25, 220.00, 1.7),
            Triple(0.50, 293.66, 1.5),
            Triple(0.75, 349.23, 1.25),
            Triple(1.00, 440.00, 1.0),
            Triple(1.50, 349.23, 0.7),
            Triple(2.0, 130.81, 2.0),
            Triple(2.25, 196.00, 1.7),
            Triple(2.50, 261.63, 1.5),
            Triple(2.75, 329.63, 1.25),
            Triple(3.00, 392.00, 1.0),
            Triple(3.50, 329.63, 0.7),
            Triple(4.0, 116.54, 2.0),
            Triple(4.25, 174.61, 1.7),
            Triple(4.50, 233.08, 1.5),
            Triple(4.75, 293.66, 1.25),
            Triple(5.00, 349.23, 1.0),
            Triple(5.50, 293.66, 0.7),
            Triple(6.0, 110.00, 2.0),
            Triple(6.25, 164.81, 1.7),
            Triple(6.50, 220.00, 1.5),
            Triple(6.75, 261.63, 1.25),
            Triple(7.00, 329.63, 1.0),
            Triple(7.50, 293.66, 0.5)
        )

        for ((startSec, freq, dur) in chordNotes) {
            val startIdx = (startSec * sampleRate).toInt()
            val len = (dur * sampleRate).toInt()
            for (i in 0 until len) {
                val idx = (startIdx + i) % totalSamples
                val t = i.toDouble() / sampleRate
                val attack = (t / 0.025).coerceAtMost(1.0)
                val decay = exp(-t * 2.6)
                val tone = 0.65 * sin(2.0 * PI * freq * t) +
                    0.25 * sin(2.0 * PI * freq * 2.0 * t) * exp(-t * 4.0) +
                    0.10 * sin(2.0 * PI * freq * 3.0 * t) * exp(-t * 6.0)
                buffer[idx] += tone * attack * decay * 0.22
            }
        }

        return ShortArray(totalSamples) { i ->
            (buffer[i].coerceIn(-0.95, 0.95) * Short.MAX_VALUE).toInt().toShort()
        }
    }

    private fun synthesizeEffect(effect: SoundEffect): ShortArray {
        return when (effect) {
            SoundEffect.UI_CLICK -> toneSweep(680.0, 920.0, 0.06, 0.45)
            SoundEffect.UI_PRESS -> toneSweep(520.0, 640.0, 0.05, 0.40)
            SoundEffect.PANEL_OPEN -> arpeggio(listOf(392.0, 523.25, 659.25), 0.05, 0.12, 0.38)
            SoundEffect.PANEL_CLOSE -> arpeggio(listOf(659.25, 523.25, 392.0), 0.04, 0.10, 0.35)
            SoundEffect.LEVEL_SELECT -> arpeggio(listOf(440.0, 554.37, 659.25), 0.06, 0.14, 0.45)
            SoundEffect.SETTINGS_TOGGLE -> toneSweep(580.0, 820.0, 0.07, 0.42)
            SoundEffect.PIECE_SELECT -> toneSweep(740.0, 980.0, 0.055, 0.35)
            SoundEffect.VALID_SWAP -> toneSweep(420.0, 660.0, 0.11, 0.40)
            SoundEffect.INVALID_SWAP -> arpeggio(listOf(280.0, 210.0), 0.07, 0.12, 0.45)
            SoundEffect.MATCH_3 -> arpeggio(listOf(523.25, 659.25, 783.99), 0.045, 0.18, 0.50)
            SoundEffect.MATCH_4 -> arpeggio(listOf(523.25, 659.25, 783.99, 1046.5), 0.045, 0.22, 0.58)
            SoundEffect.MATCH_5 -> arpeggio(listOf(523.25, 659.25, 783.99, 1046.5, 1318.5), 0.05, 0.28, 0.65)
            SoundEffect.PIECE_LAND -> toneSweep(260.0, 150.0, 0.06, 0.30)
            SoundEffect.CASCADE_COMBO -> arpeggio(listOf(587.33, 739.99, 880.0, 1174.66), 0.04, 0.22, 0.56)
            SoundEffect.POWERUP_HAMMER -> impactThud(190.0, 55.0, 0.22, 0.72)
            SoundEffect.POWERUP_BOMB -> impactThud(140.0, 38.0, 0.38, 0.80)
            SoundEffect.POWERUP_LIGHTNING -> lightningCrack(0.32, 0.65)
            SoundEffect.POWERUP_SEAL -> arpeggio(listOf(440.0, 659.25, 880.0, 1318.5, 1760.0), 0.05, 0.32, 0.62)
            SoundEffect.VICTORY -> arpeggio(listOf(523.25, 659.25, 783.99, 1046.5, 1318.5), 0.09, 0.45, 0.65)
            SoundEffect.DEFEAT -> arpeggio(listOf(392.0, 349.23, 311.13, 261.63), 0.12, 0.35, 0.58)
            SoundEffect.REWARD_COLLECT -> arpeggio(listOf(880.0, 1174.66, 1567.98), 0.055, 0.20, 0.52)
        }
    }

    private fun toneSweep(fStart: Double, fEnd: Double, durSec: Double, amp: Double): ShortArray {
        val count = (sampleRate * durSec).toInt()
        return ShortArray(count) { i ->
            val p = i.toDouble() / count
            val t = i.toDouble() / sampleRate
            val freq = fStart + (fEnd - fStart) * p
            val env = (t / 0.01).coerceAtMost(1.0) * exp(-t * 14.0)
            val s = (0.75 * sin(2.0 * PI * freq * t) + 0.25 * sin(4.0 * PI * freq * t)) * env * amp
            (s.coerceIn(-0.98, 0.98) * Short.MAX_VALUE).toInt().toShort()
        }
    }

    private fun arpeggio(freqs: List<Double>, stepSec: Double, tailSec: Double, amp: Double): ShortArray {
        val totalSec = freqs.size * stepSec + tailSec
        val count = (sampleRate * totalSec).toInt()
        val buf = DoubleArray(count)
        freqs.forEachIndexed { idx, freq ->
            val start = (idx * stepSec * sampleRate).toInt()
            for (i in start until count) {
                val t = (i - start).toDouble() / sampleRate
                val env = (t / 0.008).coerceAtMost(1.0) * exp(-t * 8.5)
                buf[i] += (0.7 * sin(2.0 * PI * freq * t) + 0.3 * sin(4.0 * PI * freq * t)) * env * amp
            }
        }
        return ShortArray(count) { i ->
            (buf[i].coerceIn(-0.98, 0.98) * Short.MAX_VALUE).toInt().toShort()
        }
    }

    private fun impactThud(fStart: Double, fEnd: Double, durSec: Double, amp: Double): ShortArray {
        val count = (sampleRate * durSec).toInt()
        var seed = 1337
        return ShortArray(count) { i ->
            val t = i.toDouble() / sampleRate
            val p = i.toDouble() / count
            val freq = fStart * (1.0 - p) + fEnd * p
            seed = (seed * 1103515245 + 12345) and 0x7fffffff
            val noise = ((seed.toDouble() / 0x7fffffff) * 2.0 - 1.0) * exp(-t * 18.0) * 0.45
            val body = sin(2.0 * PI * freq * t) * exp(-t * 10.0) * 0.85
            val sample = (body + noise) * amp
            (sample.coerceIn(-0.98, 0.98) * Short.MAX_VALUE).toInt().toShort()
        }
    }

    private fun lightningCrack(durSec: Double, amp: Double): ShortArray {
        val count = (sampleRate * durSec).toInt()
        var seed = 4242
        return ShortArray(count) { i ->
            val t = i.toDouble() / sampleRate
            seed = (seed * 1103515245 + 12345) and 0x7fffffff
            val noise = ((seed.toDouble() / 0x7fffffff) * 2.0 - 1.0)
            val shimmer = sin(2.0 * PI * (1200.0 - 650.0 * (t / durSec)) * t)
            val env = (t / 0.006).coerceAtMost(1.0) * exp(-t * 11.0)
            val sample = (0.55 * noise + 0.45 * shimmer) * env * amp
            (sample.coerceIn(-0.98, 0.98) * Short.MAX_VALUE).toInt().toShort()
        }
    }

    private fun writeWavFile(file: File, pcm: ShortArray, rate: Int) {
        val byteData = ByteArray(pcm.size * 2)
        ByteBuffer.wrap(byteData).order(ByteOrder.LITTLE_ENDIAN).asShortBuffer().put(pcm)
        val totalDataLen = byteData.size + 36
        val header = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN).apply {
            put("RIFF".toByteArray())
            putInt(totalDataLen)
            put("WAVE".toByteArray())
            put("fmt ".toByteArray())
            putInt(16)
            putShort(1)
            putShort(1)
            putInt(rate)
            putInt(rate * 2)
            putShort(2)
            putShort(16)
            put("data".toByteArray())
            putInt(byteData.size)
        }.array()

        FileOutputStream(file).use { out ->
            out.write(header)
            out.write(byteData)
        }
    }
}
