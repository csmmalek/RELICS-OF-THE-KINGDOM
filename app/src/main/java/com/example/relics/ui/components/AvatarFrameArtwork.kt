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
import androidx.compose.foundation.layout.offset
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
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
    AvatarFrameId.GOLD_CROWN -> R.drawable.frame_3d_gold_crown
    AvatarFrameId.ARCANE_VIOLET -> R.drawable.frame_3d_arcane_violet
    AvatarFrameId.ICE_CRYSTAL -> R.drawable.frame_3d_ice_crystal
    AvatarFrameId.NATURE_BLOSSOM -> R.drawable.frame_3d_nature_blossom
    AvatarFrameId.FLAME_DRAGON -> R.drawable.frame_3d_flame_dragon
    AvatarFrameId.LUNAR_CRESCENT -> R.drawable.frame_3d_lunar_crescent
    AvatarFrameId.WINGED_SAPPHIRE -> R.drawable.frame_3d_winged_sapphire
    AvatarFrameId.CYBER_PRISM -> R.drawable.frame_3d_cyber_prism
    AvatarFrameId.COSMIC_VORTEX -> R.drawable.frame_3d_cosmic_vortex
    AvatarFrameId.GOLDEN_AMETHYST -> R.drawable.frame_3d_golden_amethyst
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
    val innerPadding = if (parsedFrame != null) (size * 0.16f).coerceAtLeast(4.dp) else 2.dp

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
                    width = 1.6.dp,
                    color = if (parsedFrame == null) RoyalColors.Gold.copy(alpha = 0.72f) else Color.White.copy(alpha = 0.25f),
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
        pulse = 0.72f
    } else {
        val transition = rememberInfiniteTransition(label = "frame_${frameId.name}")
        val animPhase by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(3800, easing = LinearEasing), RepeatMode.Restart),
            label = "phase"
        )
        val animPulse by transition.animateFloat(
            initialValue = 0.35f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(1300), RepeatMode.Reverse),
            label = "pulse"
        )
        phase = animPhase
        pulse = animPulse
    }

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        // 1) Back-layer Sculpted 3D Aura Glow & Rotating Elemental Halo
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val minDim = minOf(size.width, size.height)
            val ringRadius = minDim * 0.42f
            val strokeW = (minDim * 0.082f).coerceAtLeast(2.5f)
            val (auraPrimary, auraSecondary) = when (frameId) {
                AvatarFrameId.GOLD_CROWN -> Color(0xFFFFD84D) to Color(0xFFFF8C1A)
                AvatarFrameId.ARCANE_VIOLET -> Color(0xFFD55CFF) to Color(0xFF6236FF)
                AvatarFrameId.ICE_CRYSTAL -> Color(0xFF42E2FF) to Color(0xFF1976FF)
                AvatarFrameId.NATURE_BLOSSOM -> Color(0xFF42F58D) to Color(0xFFFFDF6B)
                AvatarFrameId.FLAME_DRAGON -> Color(0xFFFF4D2E) to Color(0xFFFFB300)
                AvatarFrameId.LUNAR_CRESCENT -> Color(0xFFFFE47A) to Color(0xFF9C4DFF)
                AvatarFrameId.WINGED_SAPPHIRE -> Color(0xFF4CC9F0) to Color(0xFFFFD166)
                AvatarFrameId.CYBER_PRISM -> Color(0xFF00F5FF) to Color(0xFFFF2EC4)
                AvatarFrameId.COSMIC_VORTEX -> Color(0xFF38B6FF) to Color(0xFFDF52FF)
                AvatarFrameId.GOLDEN_AMETHYST -> Color(0xFFFFC947) to Color(0xFFB54CFF)
            }

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color.Transparent, auraPrimary.copy(alpha = 0.28f * pulse), Color.Transparent),
                    center = Offset(cx, cy),
                    radius = (ringRadius + strokeW * 1.4f).coerceAtLeast(1f)
                ),
                radius = ringRadius + strokeW * 1.4f,
                center = Offset(cx, cy)
            )
            drawCircle(
                brush = Brush.sweepGradient(listOf(auraPrimary, auraSecondary, auraPrimary)),
                radius = ringRadius,
                center = Offset(cx, cy),
                style = Stroke(width = strokeW * 0.72f),
                alpha = 0.28f + 0.22f * pulse
            )
        }

        // 2) Crisp Sculpted 3D PNG Frame Ring from User's 10-Frame Sheet
        Image(
            painter = painterResource(avatarFrameDrawableRes(frameId)),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    if (!reduceMotion && frameId == AvatarFrameId.COSMIC_VORTEX) {
                        val s = 0.99f + 0.025f * pulse
                        scaleX = s
                        scaleY = s
                    }
                }
        )

        // 3) Specular Glint Sweep & Orbiting Motes Overlay
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val minDim = minOf(size.width, size.height)
            val ringRadius = minDim * 0.42f
            val strokeW = (minDim * 0.065f).coerceAtLeast(2f)

            val glintColor = when (frameId) {
                AvatarFrameId.GOLD_CROWN -> Color(0xFFFFF6B8)
                AvatarFrameId.ARCANE_VIOLET -> Color(0xFFEFB8FF)
                AvatarFrameId.ICE_CRYSTAL -> Color(0xFFD6FAFF)
                AvatarFrameId.NATURE_BLOSSOM -> Color(0xFFCEFFD9)
                AvatarFrameId.FLAME_DRAGON -> Color(0xFFFFCE54)
                AvatarFrameId.LUNAR_CRESCENT -> Color(0xFFFFF3B0)
                AvatarFrameId.WINGED_SAPPHIRE -> Color(0xFFC2F3FF)
                AvatarFrameId.CYBER_PRISM -> Color(0xFF72FFFF)
                AvatarFrameId.COSMIC_VORTEX -> Color(0xFFF3B8FF)
                AvatarFrameId.GOLDEN_AMETHYST -> Color(0xFFFFE599)
            }

            rotate(degrees = phase * 360f, pivot = Offset(cx, cy)) {
                drawArc(
                    color = glintColor.copy(alpha = 0.78f * pulse),
                    startAngle = -24f,
                    sweepAngle = 48f,
                    useCenter = false,
                    topLeft = Offset(cx - ringRadius, cy - ringRadius),
                    size = Size(ringRadius * 2f, ringRadius * 2f),
                    style = Stroke(width = strokeW * 0.55f, cap = StrokeCap.Round)
                )
            }
            if (frameId == AvatarFrameId.ARCANE_VIOLET ||
                frameId == AvatarFrameId.ICE_CRYSTAL ||
                frameId == AvatarFrameId.CYBER_PRISM ||
                frameId == AvatarFrameId.COSMIC_VORTEX
            ) {
                rotate(degrees = -phase * 360f, pivot = Offset(cx, cy)) {
                    drawArc(
                        color = Color.White.copy(alpha = 0.65f * pulse),
                        startAngle = 140f,
                        sweepAngle = 40f,
                        useCenter = false,
                        topLeft = Offset(cx - ringRadius, cy - ringRadius),
                        size = Size(ringRadius * 2f, ringRadius * 2f),
                        style = Stroke(width = strokeW * 0.42f, cap = StrokeCap.Round)
                    )
                }
            }

            val particleCount = when (frameId) {
                AvatarFrameId.FLAME_DRAGON, AvatarFrameId.COSMIC_VORTEX -> 8
                AvatarFrameId.GOLD_CROWN, AvatarFrameId.ICE_CRYSTAL, AvatarFrameId.GOLDEN_AMETHYST -> 7
                else -> 6
            }
            for (i in 0 until particleCount) {
                val drift = (phase + i / particleCount.toFloat()) % 1f
                val ang = (phase * 360f + i * (360f / particleCount)) * PI / 180.0
                val px = cx + cos(ang).toFloat() * (ringRadius + strokeW * 0.52f)
                val py = if (frameId == AvatarFrameId.FLAME_DRAGON) {
                    cy + sin(ang).toFloat() * (ringRadius + strokeW * 0.42f) - drift * strokeW * 1.4f
                } else {
                    cy + sin(ang).toFloat() * (ringRadius + strokeW * 0.52f)
                }
                val moteAlpha = if (frameId == AvatarFrameId.FLAME_DRAGON || frameId == AvatarFrameId.ICE_CRYSTAL) {
                    (1f - drift).coerceIn(0f, 1f) * 0.9f
                } else {
                    0.75f * pulse
                }
                drawCircle(
                    color = glintColor.copy(alpha = moteAlpha),
                    radius = (minDim * 0.026f).coerceAtLeast(1.4f),
                    center = Offset(px, py)
                )
            }
        }
    }
}
