package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.GraphicsQuality
import com.example.model.PieceType
import com.example.model.VfxEvent
import com.example.model.VfxKind
import com.example.ui.theme.EmeraldPlayTop
import com.example.ui.theme.GildedGold
import com.example.ui.theme.GildedGoldBright
import com.example.ui.theme.PieceBannerLight
import com.example.ui.theme.PieceCrownLight
import com.example.ui.theme.PieceFlameLight
import com.example.ui.theme.PiecePotionLight
import com.example.ui.theme.PieceShieldLight
import com.example.ui.theme.RoyalMidnight
import com.example.ui.theme.RoyalNavy
import com.example.ui.theme.WarmIvory
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

enum class BackgroundMood {
    COURTYARD,
    MAP,
    VICTORY,
    DEFEAT
}

@Composable
fun RoyalAnimatedBackground(
    mood: BackgroundMood,
    graphicsQuality: GraphicsQuality,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "bgParallax")
    val drift by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(16000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "drift"
    )
    val shimmer by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(3200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "shimmer"
    )

    val bgRes = when (mood) {
        BackgroundMood.MAP -> R.drawable.img_kingdom_map_bg
        BackgroundMood.COURTYARD, BackgroundMood.VICTORY, BackgroundMood.DEFEAT -> R.drawable.img_kingdom_courtyard
    }

    Box(modifier = modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = bgRes),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    if (graphicsQuality == GraphicsQuality.HIGH) {
                        val scale = 1.04f
                        scaleX = scale
                        scaleY = scale
                        translationX = sin(drift * 2 * PI).toFloat() * 8f
                    }
                }
        )

        // Atmospheric scrim & animated parallax particles so foreground UI stays crisp
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            val topScrim = when (mood) {
                BackgroundMood.VICTORY -> Color(0xFF0D1E4D).copy(alpha = 0.38f)
                BackgroundMood.DEFEAT -> Color(0xFF280D1B).copy(alpha = 0.56f)
                BackgroundMood.MAP -> RoyalMidnight.copy(alpha = 0.36f)
                BackgroundMood.COURTYARD -> RoyalMidnight.copy(alpha = 0.42f)
            }
            val bottomScrim = when (mood) {
                BackgroundMood.MAP -> RoyalMidnight.copy(alpha = 0.52f)
                else -> RoyalMidnight.copy(alpha = 0.64f)
            }

            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(topScrim, RoyalNavy.copy(alpha = 0.35f), bottomScrim),
                    startY = 0f,
                    endY = h
                )
            )

            if (graphicsQuality != GraphicsQuality.LOW) {
                val c1X = ((drift * 1.4f) % 1.4f - 0.2f) * w
                val c2X = (((drift + 0.55f) * 1.3f) % 1.4f - 0.2f) * w
                drawOval(
                    color = Color.White.copy(alpha = 0.06f),
                    topLeft = Offset(c1X, h * 0.08f),
                    size = Size(w * 0.44f, h * 0.055f)
                )
                drawOval(
                    color = Color.White.copy(alpha = 0.05f),
                    topLeft = Offset(c2X, h * 0.16f),
                    size = Size(w * 0.34f, h * 0.045f)
                )
            }

            val moteCount = when (graphicsQuality) {
                GraphicsQuality.LOW -> 0
                GraphicsQuality.MEDIUM -> 8
                GraphicsQuality.HIGH -> 18
            }
            for (i in 0 until moteCount) {
                val seed = (i * 0.173f) % 1f
                val x = ((seed + sin((drift * 2 * PI + i).toDouble()).toFloat() * 0.04f) * w)
                val y = (((1f - ((drift + seed) % 1f)) * 0.85f + 0.08f) * h)
                val r = 2.5f + (i % 3) * 1.6f
                drawCircle(
                    color = GildedGoldBright.copy(alpha = 0.28f + 0.32f * shimmer),
                    radius = r,
                    center = Offset(x, y)
                )
            }
        }
    }
}

enum class KingMood {
    HAPPY,
    CHEER,
    WORRIED
}

@Composable
fun KingMascotCanvas(
    mood: KingMood = KingMood.HAPPY,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "kingIdle")
    val bob by infinite.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.035f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "kingBob"
    )

    val ringColor = when (mood) {
        KingMood.CHEER -> EmeraldPlayTop
        KingMood.WORRIED -> Color(0xFFFF6A6A)
        KingMood.HAPPY -> GildedGoldBright
    }

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = bob
                scaleY = bob
            }
            .shadow(10.dp, CircleShape)
            .clip(CircleShape)
            .background(RoyalNavy)
            .border(BorderStroke(3.dp, ringColor), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_king_royal),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
fun BoardVfxOverlay(
    vfxEvents: List<VfxEvent>,
    graphicsQuality: GraphicsQuality,
    modifier: Modifier = Modifier
) {
    if (vfxEvents.isEmpty()) return

    val infinite = rememberInfiniteTransition(label = "vfxAnim")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(420, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "vfxPhase"
    )

    Canvas(modifier = modifier) {
        val cellW = size.width / 8f
        val cellH = size.height / 8f
        val sparkMult = when (graphicsQuality) {
            GraphicsQuality.LOW -> 4
            GraphicsQuality.MEDIUM -> 7
            GraphicsQuality.HIGH -> 10
        }

        vfxEvents.forEach { ev ->
            val cx = (ev.col + 0.5f) * cellW
            val cy = (ev.row + 0.5f) * cellH
            val tint = when (ev.pieceType) {
                PieceType.ROYAL_SHIELD -> PieceShieldLight
                PieceType.GOLDEN_CROWN -> PieceCrownLight
                PieceType.BATTLE_AXE -> Color(0xFFE3ECFA)
                PieceType.MAGIC_POTION -> PiecePotionLight
                PieceType.ROYAL_BANNER -> PieceBannerLight
                PieceType.ENERGY_FLAME -> PieceFlameLight
            }

            when (ev.kind) {
                VfxKind.SHATTER -> {
                    for (i in 0 until sparkMult) {
                        val angle = (2.0 * PI * i / sparkMult)
                        val dist = cellW * (0.18f + 0.45f * phase)
                        val px = cx + cos(angle).toFloat() * dist
                        val py = cy + sin(angle).toFloat() * dist
                        drawCircle(
                            color = tint.copy(alpha = 1f - phase),
                            radius = cellW * 0.11f * (1f - phase * 0.5f),
                            center = Offset(px, py)
                        )
                    }
                }
                VfxKind.BOMB_BLAST -> {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color(0xFFFFCA58).copy(alpha = 0.7f * (1f - phase)),
                                Color(0xFFFF5722).copy(alpha = 0.4f * (1f - phase)),
                                Color.Transparent
                            ),
                            center = Offset(cx, cy),
                            radius = cellW * (1.2f + 1.4f * phase)
                        ),
                        radius = cellW * (1.2f + 1.4f * phase),
                        center = Offset(cx, cy)
                    )
                    drawCircle(
                        color = GildedGoldBright.copy(alpha = 1f - phase),
                        radius = cellW * (0.8f + 1.5f * phase),
                        center = Offset(cx, cy),
                        style = Stroke(width = cellW * 0.14f)
                    )
                }
                VfxKind.LIGHTNING_ROW -> {
                    drawLine(
                        color = Color(0xFF66E3FF).copy(alpha = 0.9f),
                        start = Offset(0f, cy),
                        end = Offset(size.width, cy),
                        strokeWidth = cellH * 0.34f * (1f - phase * 0.4f),
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = WarmIvory,
                        start = Offset(0f, cy),
                        end = Offset(size.width, cy),
                        strokeWidth = cellH * 0.12f
                    )
                }
                VfxKind.LIGHTNING_COL -> {
                    drawLine(
                        color = Color(0xFF66E3FF).copy(alpha = 0.9f),
                        start = Offset(cx, 0f),
                        end = Offset(cx, size.height),
                        strokeWidth = cellW * 0.34f * (1f - phase * 0.4f),
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = WarmIvory,
                        start = Offset(cx, 0f),
                        end = Offset(cx, size.height),
                        strokeWidth = cellW * 0.12f
                    )
                }
                VfxKind.SEAL_SURGE -> {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0xFFD57BFF).copy(alpha = 0.75f * (1f - phase)), Color.Transparent),
                            center = Offset(cx, cy),
                            radius = cellW * (1.5f + 2.5f * phase)
                        ),
                        radius = cellW * (1.5f + 2.5f * phase),
                        center = Offset(cx, cy)
                    )
                }
                VfxKind.COMBO_STARS -> {
                    for (i in 0 until sparkMult) {
                        val angle = (2.0 * PI * i / sparkMult) + phase * 1.5
                        val r = size.width * 0.36f * phase
                        drawCircle(
                            color = GildedGoldBright.copy(alpha = 1f - phase * 0.7f),
                            radius = cellW * 0.16f,
                            center = Offset(
                                size.width / 2f + cos(angle).toFloat() * r,
                                size.height / 2f + sin(angle).toFloat() * r
                            )
                        )
                    }
                }
            }
        }
    }
}
