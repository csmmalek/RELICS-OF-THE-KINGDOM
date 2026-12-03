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
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.relics.model.AvatarFrameId
import com.example.relics.ui.theme.RoyalColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@DrawableRes
fun avatarFrameDrawableRes(frameId: AvatarFrameId): Int = when (frameId) {
    AvatarFrameId.GOLD_CROWN -> R.drawable.kit_frame_royal_gold
    AvatarFrameId.ARCANE_VIOLET -> R.drawable.kit_frame_arcane_purple
    AvatarFrameId.ICE_CRYSTAL -> R.drawable.kit_frame_frozen_crystal
    AvatarFrameId.NATURE_BLOSSOM -> R.drawable.kit_frame_nature_blossom
    AvatarFrameId.FLAME_DRAGON -> R.drawable.kit_frame_inferno_dragon
}

@Composable
fun AnimatedAvatarWithFrame(
    @DrawableRes avatarRes: Int,
    frameId: String?,
    size: Dp,
    reduceMotion: Boolean,
    contentDescription: String?,
    modifier: Modifier = Modifier
) {
    val parsedFrame = AvatarFrameId.safeParse(frameId)
    val innerPadding = if (parsedFrame != null) (size * 0.145f).coerceAtLeast(4.dp) else 2.dp

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(avatarRes),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .clip(CircleShape)
                .border(
                    width = 1.5.dp,
                    color = if (parsedFrame == null) RoyalColors.Gold.copy(alpha = 0.7f) else Color.White.copy(alpha = 0.25f),
                    shape = CircleShape
                )
        )
        if (parsedFrame != null) {
            AnimatedFrameOverlay(
                frameId = parsedFrame,
                reduceMotion = reduceMotion,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@Composable
fun AnimatedFramePreviewRing(
    frameId: AvatarFrameId,
    size: Dp,
    reduceMotion: Boolean,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        // Transparent cutout center from evenOdd path + VectorDrawable frame
        AnimatedFrameOverlay(
            frameId = frameId,
            reduceMotion = reduceMotion,
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
fun AnimatedFrameOverlay(
    frameId: AvatarFrameId,
    reduceMotion: Boolean,
    modifier: Modifier = Modifier
) {
    val phase: Float
    val pulse: Float
    if (reduceMotion) {
        phase = 0.25f
        pulse = 0.6f
    } else {
        val transition = rememberInfiniteTransition(label = "frame_${frameId.name}")
        val animPhase by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(4200, easing = LinearEasing), RepeatMode.Restart),
            label = "phase"
        )
        val animPulse by transition.animateFloat(
            initialValue = 0.35f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(1500), RepeatMode.Reverse),
            label = "pulse"
        )
        phase = animPhase
        pulse = animPulse
    }

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        // Ambient aura glow behind the sculpted vector frame
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val minDim = minOf(size.width, size.height)
            val ringRadius = minDim * 0.43f
            val strokeW = (minDim * 0.08f).coerceAtLeast(2.5f)
            val auraColor = when (frameId) {
                AvatarFrameId.GOLD_CROWN -> RoyalColors.GoldBright
                AvatarFrameId.ARCANE_VIOLET -> RoyalColors.Amethyst
                AvatarFrameId.ICE_CRYSTAL -> RoyalColors.Cyan
                AvatarFrameId.NATURE_BLOSSOM -> RoyalColors.Emerald
                AvatarFrameId.FLAME_DRAGON -> RoyalColors.Crimson
            }
            drawCircle(
                color = auraColor.copy(alpha = 0.22f * pulse),
                radius = ringRadius + strokeW * 0.55f,
                center = Offset(cx, cy),
                style = Stroke(width = strokeW * 1.35f)
            )
        }

        // Crisp transparent-center kit VectorDrawable frame
        Image(
            painter = painterResource(avatarFrameDrawableRes(frameId)),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxSize()
        )

        // Dynamic rotating specular glint & orbiting particles on top of the frame
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val minDim = minOf(size.width, size.height)
            val ringRadius = minDim * 0.425f
            val strokeW = (minDim * 0.065f).coerceAtLeast(2f)

            val glintColor = when (frameId) {
                AvatarFrameId.GOLD_CROWN -> Color(0xFFFFF8CC)
                AvatarFrameId.ARCANE_VIOLET -> Color(0xFFEBD0FF)
                AvatarFrameId.ICE_CRYSTAL -> Color(0xFFE6FAFF)
                AvatarFrameId.NATURE_BLOSSOM -> Color(0xFFCEFFD9)
                AvatarFrameId.FLAME_DRAGON -> RoyalColors.GoldBright
            }

            // Orbiting specular arc sweep along frame ring
            rotate(degrees = phase * 360f, pivot = Offset(cx, cy)) {
                drawArc(
                    color = glintColor.copy(alpha = 0.78f * pulse),
                    startAngle = -20f,
                    sweepAngle = 44f,
                    useCenter = false,
                    topLeft = Offset(cx - ringRadius, cy - ringRadius),
                    size = Size(ringRadius * 2f, ringRadius * 2f),
                    style = Stroke(width = strokeW * 0.55f, cap = StrokeCap.Round)
                )
            }

            // Orbiting energy sparkles / motes
            val particleCount = when (frameId) {
                AvatarFrameId.FLAME_DRAGON -> 7
                AvatarFrameId.GOLD_CROWN, AvatarFrameId.ICE_CRYSTAL -> 6
                else -> 5
            }
            for (i in 0 until particleCount) {
                val drift = (phase + i / particleCount.toFloat()) % 1f
                val ang = (phase * 360f + i * (360f / particleCount)) * PI / 180.0
                val px = cx + cos(ang).toFloat() * (ringRadius + strokeW * 0.55f)
                val py = if (frameId == AvatarFrameId.FLAME_DRAGON) {
                    cy + sin(ang).toFloat() * (ringRadius + strokeW * 0.45f) - drift * strokeW * 1.4f
                } else {
                    cy + sin(ang).toFloat() * (ringRadius + strokeW * 0.55f)
                }
                val moteAlpha = if (frameId == AvatarFrameId.FLAME_DRAGON || frameId == AvatarFrameId.ICE_CRYSTAL) {
                    (1f - drift).coerceIn(0f, 1f) * 0.9f
                } else {
                    0.72f * pulse
                }
                drawCircle(
                    color = glintColor.copy(alpha = moteAlpha),
                    radius = (minDim * 0.024f).coerceAtLeast(1.4f),
                    center = Offset(px, py)
                )
            }
        }
    }
}
