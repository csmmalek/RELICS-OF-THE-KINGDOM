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
                    width = 1.6.dp,
                    color = if (parsedFrame == null) RoyalColors.Gold.copy(alpha = 0.72f) else Color.White.copy(alpha = 0.28f),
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
            val ringRadius = minDim * 0.43f
            val strokeW = (minDim * 0.085f).coerceAtLeast(2.5f)
            val (auraPrimary, auraSecondary) = when (frameId) {
                AvatarFrameId.GOLD_CROWN -> Color(0xFFFFD84D) to Color(0xFFFF8C1A)
                AvatarFrameId.ARCANE_VIOLET -> Color(0xFFD55CFF) to Color(0xFF6236FF)
                AvatarFrameId.ICE_CRYSTAL -> Color(0xFF42E2FF) to Color(0xFF1976FF)
                AvatarFrameId.NATURE_BLOSSOM -> Color(0xFF42F58D) to Color(0xFFFFDF6B)
                AvatarFrameId.FLAME_DRAGON -> Color(0xFFFF4D2E) to Color(0xFFFFB300)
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
                style = Stroke(width = strokeW * 0.9f),
                alpha = 0.35f + 0.25f * pulse
            )
        }

        // 2) Crisp Sculpted Vector Frame Ring with Transparent Cutout
        Image(
            painter = painterResource(avatarFrameDrawableRes(frameId)),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxSize()
        )

        // 3) Theme-specific Animated Crest & Particle Motes (Image-3 Inspired)
        if (frameId == AvatarFrameId.GOLD_CROWN) {
            Image(
                painter = painterResource(R.drawable.sp3d_royal_crown),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxSize(0.32f)
                    .offset(y = (-2).dp)
                    .graphicsLayer {
                        if (!reduceMotion) {
                            val s = 0.96f + 0.08f * pulse
                            scaleX = s
                            scaleY = s
                        }
                    }
            )
        }

        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val minDim = minOf(size.width, size.height)
            val ringRadius = minDim * 0.425f
            val strokeW = (minDim * 0.068f).coerceAtLeast(2f)

            val glintColor = when (frameId) {
                AvatarFrameId.GOLD_CROWN -> Color(0xFFFFF6B8)
                AvatarFrameId.ARCANE_VIOLET -> Color(0xFFEFB8FF)
                AvatarFrameId.ICE_CRYSTAL -> Color(0xFFD6FAFF)
                AvatarFrameId.NATURE_BLOSSOM -> Color(0xFFCEFFD9)
                AvatarFrameId.FLAME_DRAGON -> Color(0xFFFFCE54)
            }

            // Counter-rotating dual specular glints
            rotate(degrees = phase * 360f, pivot = Offset(cx, cy)) {
                drawArc(
                    color = glintColor.copy(alpha = 0.85f * pulse),
                    startAngle = -24f,
                    sweepAngle = 52f,
                    useCenter = false,
                    topLeft = Offset(cx - ringRadius, cy - ringRadius),
                    size = Size(ringRadius * 2f, ringRadius * 2f),
                    style = Stroke(width = strokeW * 0.6f, cap = StrokeCap.Round)
                )
            }
            if (frameId == AvatarFrameId.ARCANE_VIOLET || frameId == AvatarFrameId.ICE_CRYSTAL) {
                rotate(degrees = -phase * 360f, pivot = Offset(cx, cy)) {
                    drawArc(
                        color = Color.White.copy(alpha = 0.72f * pulse),
                        startAngle = 140f,
                        sweepAngle = 42f,
                        useCenter = false,
                        topLeft = Offset(cx - ringRadius, cy - ringRadius),
                        size = Size(ringRadius * 2f, ringRadius * 2f),
                        style = Stroke(width = strokeW * 0.45f, cap = StrokeCap.Round)
                    )
                }
            }

            // Thematic perimeter ornaments
            when (frameId) {
                AvatarFrameId.ICE_CRYSTAL -> {
                    for (i in 0 until 4) {
                        val a = (i * 90f + 45f) * PI / 180.0
                        val sx = cx + cos(a).toFloat() * ringRadius
                        val sy = cy + sin(a).toFloat() * ringRadius
                        val spike = minDim * (0.045f + 0.015f * pulse)
                        drawLine(Color.White.copy(alpha = 0.9f), Offset(sx - spike, sy), Offset(sx + spike, sy), strokeW * 0.35f, StrokeCap.Round)
                        drawLine(Color.White.copy(alpha = 0.9f), Offset(sx, sy - spike), Offset(sx, sy + spike), strokeW * 0.35f, StrokeCap.Round)
                    }
                }
                AvatarFrameId.NATURE_BLOSSOM -> {
                    for (i in 0 until 4) {
                        val a = (i * 90f + phase * 180f) * PI / 180.0
                        val lx = cx + cos(a).toFloat() * (ringRadius + strokeW * 0.25f)
                        val ly = cy + sin(a).toFloat() * (ringRadius + strokeW * 0.25f)
                        drawCircle(Color(0xFFFFF8DC).copy(alpha = 0.92f), minDim * 0.028f, Offset(lx, ly))
                    }
                }
                AvatarFrameId.ARCANE_VIOLET -> {
                    val topShard = Path().apply {
                        moveTo(cx, cy - ringRadius - minDim * 0.075f)
                        lineTo(cx + minDim * 0.04f, cy - ringRadius)
                        lineTo(cx, cy - ringRadius + minDim * 0.04f)
                        lineTo(cx - minDim * 0.04f, cy - ringRadius)
                        close()
                    }
                    drawPath(topShard, Color(0xFFE89CFF).copy(alpha = 0.95f))
                }
                else -> Unit
            }

            // Orbiting energy sparkles / rising dragon embers
            val particleCount = when (frameId) {
                AvatarFrameId.FLAME_DRAGON -> 8
                AvatarFrameId.GOLD_CROWN, AvatarFrameId.ICE_CRYSTAL -> 7
                else -> 6
            }
            for (i in 0 until particleCount) {
                val drift = (phase + i / particleCount.toFloat()) % 1f
                val ang = (phase * 360f + i * (360f / particleCount)) * PI / 180.0
                val px = cx + cos(ang).toFloat() * (ringRadius + strokeW * 0.55f)
                val py = if (frameId == AvatarFrameId.FLAME_DRAGON) {
                    cy + sin(ang).toFloat() * (ringRadius + strokeW * 0.45f) - drift * strokeW * 1.6f
                } else {
                    cy + sin(ang).toFloat() * (ringRadius + strokeW * 0.55f)
                }
                val moteAlpha = if (frameId == AvatarFrameId.FLAME_DRAGON || frameId == AvatarFrameId.ICE_CRYSTAL) {
                    (1f - drift).coerceIn(0f, 1f) * 0.94f
                } else {
                    0.78f * pulse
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
