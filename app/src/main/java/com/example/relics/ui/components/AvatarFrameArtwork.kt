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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.relics.model.AvatarFrameId
import com.example.relics.ui.theme.RoyalColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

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
    val innerPadding = if (parsedFrame != null) (size * 0.13f).coerceAtLeast(4.dp) else 2.dp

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
        // Transparent cutout center so player clearly sees cutout transparency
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

    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val minDim = minOf(size.width, size.height)
        val ringRadius = minDim * 0.415f
        val strokeW = (minDim * 0.095f).coerceAtLeast(3f)

        when (frameId) {
            AvatarFrameId.GOLD_CROWN -> {
                // Soft outer royal aura
                drawCircle(
                    color = RoyalColors.GoldBright.copy(alpha = 0.16f * pulse),
                    radius = ringRadius + strokeW * 0.85f,
                    center = Offset(cx, cy),
                    style = Stroke(width = strokeW * 1.4f)
                )
                // Main sculpted gold ring
                drawCircle(
                    brush = Brush.sweepGradient(
                        listOf(
                            RoyalColors.GoldDeep,
                            RoyalColors.GoldBright,
                            RoyalColors.Gold,
                            RoyalColors.Cream,
                            RoyalColors.GoldDark,
                            RoyalColors.GoldBright,
                            RoyalColors.GoldDeep
                        ),
                        center = Offset(cx, cy)
                    ),
                    radius = ringRadius,
                    center = Offset(cx, cy),
                    style = Stroke(width = strokeW)
                )
                // Rotating specular arc glint
                rotate(degrees = phase * 360f, pivot = Offset(cx, cy)) {
                    drawArc(
                        color = Color.White.copy(alpha = 0.85f),
                        startAngle = -18f,
                        sweepAngle = 42f,
                        useCenter = false,
                        topLeft = Offset(cx - ringRadius, cy - ringRadius),
                        size = Size(ringRadius * 2f, ringRadius * 2f),
                        style = Stroke(width = strokeW * 0.42f, cap = StrokeCap.Round)
                    )
                }
                // Top crown emblem (stays outside face cutout)
                val crownY = cy - ringRadius - strokeW * 0.25f
                val crownW = minDim * 0.26f
                val crownH = minDim * 0.14f
                val crownPath = Path().apply {
                    moveTo(cx - crownW * 0.5f, crownY + crownH * 0.5f)
                    lineTo(cx - crownW * 0.56f, crownY - crownH * 0.35f)
                    lineTo(cx - crownW * 0.2f, crownY + crownH * 0.05f)
                    lineTo(cx, crownY - crownH * 0.65f)
                    lineTo(cx + crownW * 0.2f, crownY + crownH * 0.05f)
                    lineTo(cx + crownW * 0.56f, crownY - crownH * 0.35f)
                    lineTo(cx + crownW * 0.5f, crownY + crownH * 0.5f)
                    close()
                }
                drawPath(crownPath, color = RoyalColors.GoldBright)
                drawPath(crownPath, color = RoyalColors.GoldDeep, style = Stroke(width = (minDim * 0.015f).coerceAtLeast(1f)))

                // Sparkle points around ring
                for (i in 0 until 6) {
                    val ang = (phase * 360f + i * 60f) * PI / 180.0
                    val sx = cx + cos(ang).toFloat() * (ringRadius + strokeW * 0.3f)
                    val sy = cy + sin(ang).toFloat() * (ringRadius + strokeW * 0.3f)
                    drawCircle(
                        color = RoyalColors.Cream.copy(alpha = 0.65f * pulse),
                        radius = (minDim * 0.024f).coerceAtLeast(1.5f),
                        center = Offset(sx, sy)
                    )
                }
            }

            AvatarFrameId.ARCANE_VIOLET -> {
                drawCircle(
                    color = RoyalColors.Amethyst.copy(alpha = 0.22f * pulse),
                    radius = ringRadius + strokeW * 0.9f,
                    center = Offset(cx, cy),
                    style = Stroke(width = strokeW * 1.45f)
                )
                rotate(degrees = -phase * 360f, pivot = Offset(cx, cy)) {
                    drawCircle(
                        brush = Brush.sweepGradient(
                            listOf(
                                Color(0xFF4A1D78),
                                RoyalColors.Amethyst,
                                RoyalColors.Cyan,
                                Color(0xFFE0B0FF),
                                Color(0xFF4A1D78)
                            ),
                            center = Offset(cx, cy)
                        ),
                        radius = ringRadius,
                        center = Offset(cx, cy),
                        style = Stroke(width = strokeW)
                    )
                    // 4 orbiting arcane rune diamonds
                    for (i in 0 until 4) {
                        val ang = (i * 90.0) * PI / 180.0
                        val rx = cx + cos(ang).toFloat() * ringRadius
                        val ry = cy + sin(ang).toFloat() * ringRadius
                        val rSize = strokeW * 0.72f
                        val rune = Path().apply {
                            moveTo(rx, ry - rSize)
                            lineTo(rx + rSize * 0.7f, ry)
                            lineTo(rx, ry + rSize)
                            lineTo(rx - rSize * 0.7f, ry)
                            close()
                        }
                        drawPath(rune, color = Color(0xFFF0D4FF))
                    }
                }
                // Counter-rotating energy wisps
                for (i in 0 until 5) {
                    val ang = (phase * 720f + i * 72f) * PI / 180.0
                    val wx = cx + cos(ang).toFloat() * (ringRadius + strokeW * 0.62f)
                    val wy = cy + sin(ang).toFloat() * (ringRadius + strokeW * 0.62f)
                    drawCircle(
                        color = Color(0xFFD8A6FF).copy(alpha = 0.72f * pulse),
                        radius = (minDim * 0.025f).coerceAtLeast(1.8f),
                        center = Offset(wx, wy)
                    )
                }
            }

            AvatarFrameId.ICE_CRYSTAL -> {
                drawCircle(
                    color = RoyalColors.Cyan.copy(alpha = 0.2f * pulse),
                    radius = ringRadius + strokeW * 0.85f,
                    center = Offset(cx, cy),
                    style = Stroke(width = strokeW * 1.4f)
                )
                drawCircle(
                    brush = Brush.sweepGradient(
                        listOf(
                            Color(0xFF154E7A),
                            RoyalColors.Cyan,
                            Color(0xFFE6FAFF),
                            Color(0xFF42C2FF),
                            Color(0xFF154E7A)
                        ),
                        center = Offset(cx, cy)
                    ),
                    radius = ringRadius,
                    center = Offset(cx, cy),
                    style = Stroke(width = strokeW)
                )
                // Crystal facets sticking slightly outward
                for (i in 0 until 8) {
                    val ang = (i * 45.0) * PI / 180.0
                    val baseR = ringRadius + strokeW * 0.15f
                    val tipR = ringRadius + strokeW * (0.85f + 0.2f * pulse)
                    val sx = cx + cos(ang).toFloat() * baseR
                    val sy = cy + sin(ang).toFloat() * baseR
                    val tx = cx + cos(ang).toFloat() * tipR
                    val ty = cy + sin(ang).toFloat() * tipR
                    drawLine(
                        color = Color(0xFFD6F7FF).copy(alpha = 0.9f),
                        start = Offset(sx, sy),
                        end = Offset(tx, ty),
                        strokeWidth = strokeW * 0.4f,
                        cap = StrokeCap.Round
                    )
                }
                // Drifting snowflakes
                for (i in 0 until 6) {
                    val driftT = (phase + i * 0.17f) % 1f
                    val angle = (i * 60.0 + driftT * 40.0) * PI / 180.0
                    val fx = cx + cos(angle).toFloat() * (ringRadius + strokeW * 0.5f)
                    val fy = cy + sin(angle).toFloat() * (ringRadius + strokeW * 0.5f) + (driftT - 0.5f) * strokeW
                    drawCircle(
                        color = Color.White.copy(alpha = (1f - driftT) * 0.85f),
                        radius = (minDim * 0.022f).coerceAtLeast(1.4f),
                        center = Offset(fx, fy)
                    )
                }
            }

            AvatarFrameId.NATURE_BLOSSOM -> {
                // Emerald vine base ring
                drawCircle(
                    brush = Brush.sweepGradient(
                        listOf(
                            RoyalColors.EmeraldDeep,
                            RoyalColors.Emerald,
                            Color(0xFF8CFF9B),
                            Color(0xFF1E7E5A),
                            RoyalColors.EmeraldDeep
                        ),
                        center = Offset(cx, cy)
                    ),
                    radius = ringRadius,
                    center = Offset(cx, cy),
                    style = Stroke(width = strokeW)
                )
                // Swaying leaves & blossom petals on perimeter
                val sway = sin(phase * 2.0 * PI).toFloat() * 6f
                val petalAngles = listOf(-135f, -45f, 35f, 145f, 90f)
                petalAngles.forEachIndexed { idx, baseDeg ->
                    val ang = (baseDeg + sway * if (idx % 2 == 0) 1f else -1f) * PI / 180.0
                    val bx = cx + cos(ang).toFloat() * (ringRadius + strokeW * 0.15f)
                    val by = cy + sin(ang).toFloat() * (ringRadius + strokeW * 0.15f)
                    val petalColor = if (idx % 2 == 0) Color(0xFFFF88B7) else Color(0xFFFFD166)
                    drawCircle(
                        color = petalColor,
                        radius = strokeW * 0.58f,
                        center = Offset(bx, by)
                    )
                    drawCircle(
                        color = RoyalColors.Cream,
                        radius = strokeW * 0.22f,
                        center = Offset(bx, by)
                    )
                }
                // Floating golden pollen motes
                for (i in 0 until 5) {
                    val ang = (phase * 360f + i * 72f) * PI / 180.0
                    val px = cx + cos(ang).toFloat() * (ringRadius + strokeW * 0.55f)
                    val py = cy + sin(ang).toFloat() * (ringRadius + strokeW * 0.55f)
                    drawCircle(
                        color = Color(0xFFAEFF82).copy(alpha = 0.72f * pulse),
                        radius = (minDim * 0.02f).coerceAtLeast(1.4f),
                        center = Offset(px, py)
                    )
                }
            }

            AvatarFrameId.FLAME_DRAGON -> {
                drawCircle(
                    color = RoyalColors.Crimson.copy(alpha = 0.24f * pulse),
                    radius = ringRadius + strokeW * 0.95f,
                    center = Offset(cx, cy),
                    style = Stroke(width = strokeW * 1.55f)
                )
                rotate(degrees = phase * 360f, pivot = Offset(cx, cy)) {
                    drawCircle(
                        brush = Brush.sweepGradient(
                            listOf(
                                RoyalColors.CrimsonDeep,
                                RoyalColors.Crimson,
                                RoyalColors.Amber,
                                RoyalColors.GoldBright,
                                RoyalColors.Crimson,
                                RoyalColors.CrimsonDeep
                            ),
                            center = Offset(cx, cy)
                        ),
                        radius = ringRadius,
                        center = Offset(cx, cy),
                        style = Stroke(width = strokeW)
                    )
                }
                // Twin dragon wing/horn crests at upper left and upper right
                val hornOffsets = listOf(-130.0, -50.0)
                hornOffsets.forEach { deg ->
                    val ang = deg * PI / 180.0
                    val baseX = cx + cos(ang).toFloat() * ringRadius
                    val baseY = cy + sin(ang).toFloat() * ringRadius
                    val tipX = cx + cos(ang).toFloat() * (ringRadius + strokeW * 1.25f)
                    val tipY = cy + sin(ang).toFloat() * (ringRadius + strokeW * 1.25f) - strokeW * 0.2f
                    drawLine(
                        color = RoyalColors.Amber,
                        start = Offset(baseX, baseY),
                        end = Offset(tipX, tipY),
                        strokeWidth = strokeW * 0.55f,
                        cap = StrokeCap.Round
                    )
                }
                // Rising glowing embers
                for (i in 0 until 7) {
                    val riseT = (phase * 1.3f + i * 0.14f) % 1f
                    val ang = (-160.0 + i * 50.0) * PI / 180.0
                    val ex = cx + cos(ang).toFloat() * (ringRadius + strokeW * 0.45f)
                    val ey = cy + sin(ang).toFloat() * (ringRadius + strokeW * 0.45f) - riseT * strokeW * 1.6f
                    drawCircle(
                        color = if (i % 2 == 0) RoyalColors.GoldBright else RoyalColors.Amber,
                        radius = (minDim * 0.024f * (1f - riseT * 0.5f)).coerceAtLeast(1.4f),
                        center = Offset(ex, ey),
                        alpha = (1f - riseT).coerceIn(0f, 1f)
                    )
                }
            }
        }
    }
}
