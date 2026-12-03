package com.example.relics.audio

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

enum class HapticKind {
    TAP,
    SWAP,
    MATCH3,
    CASCADE,
    SPECIAL,
    EXPLOSION,
    VICTORY,
    DEFEAT,
    ERROR
}

class HapticsManager(context: Context) {
    private val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        (context.applicationContext.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager)?.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        context.applicationContext.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }

    @Volatile
    var enabled: Boolean = true

    fun trigger(kind: HapticKind) {
        if (!enabled) return
        val v = vibrator ?: return
        if (!v.hasVibrator()) return
        runCatching {
            val effect = when (kind) {
                HapticKind.TAP -> VibrationEffect.createOneShot(14L, 65)
                HapticKind.SWAP -> VibrationEffect.createOneShot(20L, 90)
                HapticKind.MATCH3 -> VibrationEffect.createOneShot(28L, 120)
                HapticKind.CASCADE -> VibrationEffect.createWaveform(longArrayOf(0, 22, 30, 32), -1)
                HapticKind.SPECIAL -> VibrationEffect.createWaveform(longArrayOf(0, 26, 25, 45), -1)
                HapticKind.EXPLOSION -> VibrationEffect.createWaveform(longArrayOf(0, 40, 20, 60), -1)
                HapticKind.VICTORY -> VibrationEffect.createWaveform(longArrayOf(0, 30, 40, 30, 40, 75), -1)
                HapticKind.DEFEAT -> VibrationEffect.createWaveform(longArrayOf(0, 55, 40, 80), -1)
                HapticKind.ERROR -> VibrationEffect.createWaveform(longArrayOf(0, 25, 25, 25), -1)
            }
            v.vibrate(effect)
        }
    }
}
