package com.example.relics.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.relics.storage.CloudMediaPackManager
import kotlin.math.roundToInt

enum class CloudSprite { ORB_IDLE, ROCKET_TAKEOFF, TNT_FUSE }
private data class SpriteCell(val x: Int, val y: Int, val width: Int, val height: Int)

@Composable
fun CloudSpriteAnimation(
    sprite: CloudSprite,
    @DrawableRes fallbackRes: Int,
    modifier: Modifier = Modifier,
    reduceMotion: Boolean = false
) {
    val path: String
    val fps: Int
    val frames: List<SpriteCell>
    when (sprite) {
        CloudSprite.ORB_IDLE -> {
            path = "ui/anim_orb_idle.webp"; fps = 6
            frames = listOf(SpriteCell(14,22,99,86), SpriteCell(144,22,98,87), SpriteCell(271,23,97,86), SpriteCell(398,21,99,87))
        }
        CloudSprite.ROCKET_TAKEOFF -> {
            path = "ui/anim_rocket_takeoff.webp"; fps = 12
            frames = (0..7).map { i -> SpriteCell((i % 4) * 128, (i / 4) * 128, 128, 128) }
        }
        CloudSprite.TNT_FUSE -> {
            path = "ui/anim_tnt_fuse.webp"; fps = 9
            frames = listOf(
                SpriteCell(27,38,74,71), SpriteCell(155,20,75,89), SpriteCell(283,21,74,88), SpriteCell(411,23,74,86),
                SpriteCell(27,149,74,88), SpriteCell(154,151,76,86), SpriteCell(273,149,93,88), SpriteCell(411,150,74,87)
            )
        }
    }
    val context = LocalContext.current
    val pack by CloudMediaPackManager.state.collectAsStateWithLifecycle()
    val bitmap by produceState<ImageBitmap?>(null, pack.installed, path) {
        value = if (pack.installed) CloudMediaPackManager.loadBitmap(context, path) else null
    }
    if (bitmap == null) {
        Image(painter = painterResource(fallbackRes), contentDescription = null, modifier = modifier)
    } else {
        val transition = rememberInfiniteTransition(label = "${sprite.name}Frames")
        val phase by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween((frames.size * 1000 / fps).coerceAtLeast(1), easing = LinearEasing), RepeatMode.Restart),
            label = "${sprite.name}Frame"
        )
        val frameIndex = if (reduceMotion) 0 else (phase * frames.size).toInt().coerceIn(0, frames.lastIndex)
        val frame = frames[frameIndex]
        Canvas(modifier) {
            val bmp = bitmap ?: return@Canvas
            val scale = minOf(size.width / frame.width, size.height / frame.height)
            val dstWidth = (frame.width * scale).roundToInt().coerceAtLeast(1)
            val dstHeight = (frame.height * scale).roundToInt().coerceAtLeast(1)
            drawImage(
                image = bmp,
                srcOffset = IntOffset(frame.x, frame.y),
                srcSize = IntSize(frame.width, frame.height),
                dstOffset = IntOffset(((size.width - dstWidth) / 2f).roundToInt(), ((size.height - dstHeight) / 2f).roundToInt()),
                dstSize = IntSize(dstWidth, dstHeight)
            )
        }
    }
}
