package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import com.example.model.GraphicsQuality
import com.example.model.PieceType
import com.example.model.PowerUpType
import com.example.model.SpecialType
import com.example.ui.theme.GildedGold
import com.example.ui.theme.GildedGoldBright
import com.example.ui.theme.GildedGoldDeep
import com.example.ui.theme.PieceAxeDark
import com.example.ui.theme.PieceAxeLight
import com.example.ui.theme.PieceBannerDark
import com.example.ui.theme.PieceBannerLight
import com.example.ui.theme.PieceCrownDark
import com.example.ui.theme.PieceCrownLight
import com.example.ui.theme.PieceFlameDark
import com.example.ui.theme.PieceFlameLight
import com.example.ui.theme.PiecePotionDark
import com.example.ui.theme.PiecePotionLight
import com.example.ui.theme.PieceShieldDark
import com.example.ui.theme.PieceShieldLight
import com.example.ui.theme.RoyalMidnight
import com.example.ui.theme.WarmIvory

@Composable
fun PieceArtwork(
    pieceType: PieceType,
    specialType: SpecialType = SpecialType.NONE,
    isSelected: Boolean = false,
    graphicsQuality: GraphicsQuality = GraphicsQuality.HIGH,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "pieceShimmer")
    val pulse by infinite.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val pad = w * 0.08f

        if (isSelected) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(GildedGoldBright.copy(alpha = 0.45f), Color.Transparent),
                    center = center,
                    radius = w * 0.56f
                ),
                radius = w * 0.56f
            )
            drawRoundRect(
                color = GildedGoldBright,
                topLeft = Offset(pad * 0.4f, pad * 0.4f),
                size = Size(w - pad * 0.8f, h - pad * 0.8f),
                cornerRadius = CornerRadius(w * 0.22f, w * 0.22f),
                style = Stroke(width = w * 0.055f)
            )
        }

        // Soft drop shadow beneath every glossy piece
        drawOval(
            color = RoyalMidnight.copy(alpha = 0.42f),
            topLeft = Offset(w * 0.16f, h * 0.78f),
            size = Size(w * 0.68f, h * 0.16f)
        )

        if (specialType == SpecialType.KINGS_SEAL) {
            drawKingsSealOrb(pulse, graphicsQuality)
        } else {
            when (pieceType) {
                PieceType.ROYAL_SHIELD -> drawRoyalShield()
                PieceType.GOLDEN_CROWN -> drawGoldenCrown()
                PieceType.BATTLE_AXE -> drawBattleAxe()
                PieceType.MAGIC_POTION -> drawMagicPotion()
                PieceType.ROYAL_BANNER -> drawRoyalBanner()
                PieceType.ENERGY_FLAME -> drawEnergyFlame()
            }
            when (specialType) {
                SpecialType.LIGHTNING_H -> drawLightningOverlay(horizontal = true, pulse = pulse)
                SpecialType.LIGHTNING_V -> drawLightningOverlay(horizontal = false, pulse = pulse)
                SpecialType.SIEGE_BOMB -> drawBombBadgeOverlay(pulse = pulse)
                else -> Unit
            }
        }
    }
}

private fun DrawScope.drawRoyalShield() {
    val w = size.width
    val h = size.height
    val path = Path().apply {
        moveTo(w * 0.20f, h * 0.18f)
        quadraticTo(w * 0.50f, h * 0.11f, w * 0.80f, h * 0.18f)
        lineTo(w * 0.78f, h * 0.54f)
        quadraticTo(w * 0.72f, h * 0.76f, w * 0.50f, h * 0.88f)
        quadraticTo(w * 0.28f, h * 0.76f, w * 0.22f, h * 0.54f)
        close()
    }
    drawPath(
        path = path,
        brush = Brush.linearGradient(
            colors = listOf(PieceShieldLight, PieceShieldDark),
            start = Offset(w * 0.2f, h * 0.15f),
            end = Offset(w * 0.8f, h * 0.88f)
        )
    )
    drawPath(
        path = path,
        brush = Brush.linearGradient(
            colors = listOf(GildedGoldBright, GildedGoldDeep),
            start = Offset(0f, 0f),
            end = Offset(w, h)
        ),
        style = Stroke(width = w * 0.065f, join = StrokeJoin.Round)
    )
    // Specular highlight
    drawOval(
        color = Color.White.copy(alpha = 0.28f),
        topLeft = Offset(w * 0.28f, h * 0.22f),
        size = Size(w * 0.26f, h * 0.14f)
    )
    // Central golden crest diamond
    val crest = Path().apply {
        moveTo(w * 0.50f, h * 0.32f)
        lineTo(w * 0.62f, h * 0.50f)
        lineTo(w * 0.50f, h * 0.68f)
        lineTo(w * 0.38f, h * 0.50f)
        close()
    }
    drawPath(crest, color = GildedGoldBright)
}

private fun DrawScope.drawGoldenCrown() {
    val w = size.width
    val h = size.height
    val crown = Path().apply {
        moveTo(w * 0.16f, h * 0.74f)
        lineTo(w * 0.14f, h * 0.34f)
        lineTo(w * 0.34f, h * 0.52f)
        lineTo(w * 0.50f, h * 0.22f)
        lineTo(w * 0.66f, h * 0.52f)
        lineTo(w * 0.86f, h * 0.34f)
        lineTo(w * 0.84f, h * 0.74f)
        close()
    }
    drawPath(
        path = crown,
        brush = Brush.verticalGradient(
            colors = listOf(PieceCrownLight, GildedGold, PieceCrownDark),
            startY = h * 0.20f,
            endY = h * 0.78f
        )
    )
    drawPath(
        path = crown,
        color = Color(0xFF7D4B00),
        style = Stroke(width = w * 0.035f, join = StrokeJoin.Round)
    )
    // Crown base band
    drawRoundRect(
        brush = Brush.horizontalGradient(listOf(GildedGoldDeep, GildedGoldBright, GildedGoldDeep)),
        topLeft = Offset(w * 0.16f, h * 0.68f),
        size = Size(w * 0.68f, h * 0.13f),
        cornerRadius = CornerRadius(w * 0.06f, w * 0.06f)
    )
    // Gems
    drawCircle(color = Color(0xFF2ECC71), radius = w * 0.06f, center = Offset(w * 0.50f, h * 0.54f))
    drawCircle(color = Color(0xFFE5484D), radius = w * 0.045f, center = Offset(w * 0.31f, h * 0.60f))
    drawCircle(color = Color(0xFFE5484D), radius = w * 0.045f, center = Offset(w * 0.69f, h * 0.60f))
    drawCircle(color = GildedGoldBright, radius = w * 0.045f, center = Offset(w * 0.50f, h * 0.21f))
}

private fun DrawScope.drawBattleAxe() {
    val w = size.width
    val h = size.height
    rotate(degrees = -28f, pivot = center) {
        // Wooden & gold shaft
        drawRoundRect(
            brush = Brush.horizontalGradient(listOf(Color(0xFF6B3E1D), Color(0xFFA46634), Color(0xFF542F13))),
            topLeft = Offset(w * 0.45f, h * 0.14f),
            size = Size(w * 0.10f, h * 0.74f),
            cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
        )
        // Double-sided steel blade
        val blade = Path().apply {
            moveTo(w * 0.45f, h * 0.24f)
            quadraticTo(w * 0.16f, h * 0.16f, w * 0.18f, h * 0.46f)
            quadraticTo(w * 0.30f, h * 0.42f, w * 0.45f, h * 0.40f)
            lineTo(w * 0.55f, h * 0.40f)
            quadraticTo(w * 0.70f, h * 0.42f, w * 0.82f, h * 0.46f)
            quadraticTo(w * 0.84f, h * 0.16f, w * 0.55f, h * 0.24f)
            close()
        }
        drawPath(
            path = blade,
            brush = Brush.linearGradient(
                colors = listOf(PieceAxeLight, Color(0xFF9FB2CE), PieceAxeDark),
                start = Offset(w * 0.2f, h * 0.2f),
                end = Offset(w * 0.8f, h * 0.5f)
            )
        )
        drawPath(
            path = blade,
            color = WarmIvory.copy(alpha = 0.75f),
            style = Stroke(width = w * 0.03f, join = StrokeJoin.Round)
        )
        // Gold collar & pommel
        drawRoundRect(
            color = GildedGold,
            topLeft = Offset(w * 0.42f, h * 0.24f),
            size = Size(w * 0.16f, h * 0.14f),
            cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
        )
        drawCircle(color = GildedGold, radius = w * 0.065f, center = Offset(w * 0.50f, h * 0.87f))
    }
}

private fun DrawScope.drawMagicPotion() {
    val w = size.width
    val h = size.height
    // Cork
    drawRoundRect(
        color = Color(0xFFC88A4B),
        topLeft = Offset(w * 0.42f, h * 0.14f),
        size = Size(w * 0.16f, h * 0.12f),
        cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
    )
    // Neck collar
    drawRoundRect(
        color = GildedGold,
        topLeft = Offset(w * 0.37f, h * 0.24f),
        size = Size(w * 0.26f, h * 0.09f),
        cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
    )
    // Flask body
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(PiecePotionLight, PiecePotionDark, Color(0xFF3E0E69)),
            center = Offset(w * 0.43f, h * 0.54f),
            radius = w * 0.34f
        ),
        radius = w * 0.29f,
        center = Offset(w * 0.50f, h * 0.60f)
    )
    // Rim highlight
    drawCircle(
        color = Color.White.copy(alpha = 0.45f),
        radius = w * 0.29f,
        center = Offset(w * 0.50f, h * 0.60f),
        style = Stroke(width = w * 0.035f)
    )
    // Glossy reflection arc & arcane bubbles
    drawOval(
        color = Color.White.copy(alpha = 0.55f),
        topLeft = Offset(w * 0.31f, h * 0.44f),
        size = Size(w * 0.13f, h * 0.20f)
    )
    drawCircle(color = GildedGoldBright.copy(alpha = 0.85f), radius = w * 0.04f, center = Offset(w * 0.56f, h * 0.62f))
    drawCircle(color = Color.White.copy(alpha = 0.7f), radius = w * 0.025f, center = Offset(w * 0.51f, h * 0.50f))
}

private fun DrawScope.drawRoyalBanner() {
    val w = size.width
    val h = size.height
    // Banner fabric
    val cloth = Path().apply {
        moveTo(w * 0.24f, h * 0.24f)
        lineTo(w * 0.76f, h * 0.24f)
        lineTo(w * 0.76f, h * 0.84f)
        lineTo(w * 0.50f, h * 0.71f)
        lineTo(w * 0.24f, h * 0.84f)
        close()
    }
    drawPath(
        path = cloth,
        brush = Brush.verticalGradient(
            colors = listOf(PieceBannerLight, PieceBannerDark),
            startY = h * 0.24f,
            endY = h * 0.84f
        )
    )
    drawPath(
        path = cloth,
        color = GildedGold,
        style = Stroke(width = w * 0.045f, join = StrokeJoin.Round)
    )
    // Crossbar
    drawRoundRect(
        brush = Brush.horizontalGradient(listOf(GildedGoldDeep, GildedGoldBright, GildedGoldDeep)),
        topLeft = Offset(w * 0.16f, h * 0.18f),
        size = Size(w * 0.68f, h * 0.09f),
        cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
    )
    // Golden royal emblem in center
    val emblem = Path().apply {
        moveTo(w * 0.50f, h * 0.34f)
        lineTo(w * 0.58f, h * 0.48f)
        lineTo(w * 0.50f, h * 0.60f)
        lineTo(w * 0.42f, h * 0.48f)
        close()
    }
    drawPath(emblem, color = GildedGoldBright)
}

private fun DrawScope.drawEnergyFlame() {
    val w = size.width
    val h = size.height
    // Outer flame silhouette
    val outer = Path().apply {
        moveTo(w * 0.50f, h * 0.12f)
        cubicTo(w * 0.76f, h * 0.34f, w * 0.84f, h * 0.64f, w * 0.52f, h * 0.86f)
        cubicTo(w * 0.18f, h * 0.74f, w * 0.20f, h * 0.42f, w * 0.38f, h * 0.34f)
        cubicTo(w * 0.36f, h * 0.46f, w * 0.44f, h * 0.44f, w * 0.50f, h * 0.12f)
        close()
    }
    drawPath(
        path = outer,
        brush = Brush.verticalGradient(
            colors = listOf(PieceFlameLight, Color(0xFFFF7A1A), PieceFlameDark),
            startY = h * 0.12f,
            endY = h * 0.86f
        )
    )
    // Inner white-gold core
    val inner = Path().apply {
        moveTo(w * 0.51f, h * 0.40f)
        cubicTo(w * 0.66f, h * 0.54f, w * 0.66f, h * 0.75f, w * 0.51f, h * 0.81f)
        cubicTo(w * 0.35f, h * 0.75f, w * 0.36f, h * 0.54f, w * 0.51f, h * 0.40f)
        close()
    }
    drawPath(
        path = inner,
        brush = Brush.verticalGradient(listOf(WarmIvory, GildedGoldBright))
    )
}

private fun DrawScope.drawLightningOverlay(horizontal: Boolean, pulse: Float) {
    val w = size.width
    val h = size.height
    val glowColor = Color(0xFF66E3FF)
    if (horizontal) {
        drawLine(
            color = glowColor.copy(alpha = 0.7f),
            start = Offset(w * 0.08f, h * 0.50f),
            end = Offset(w * 0.92f, h * 0.50f),
            strokeWidth = w * 0.11f * pulse,
            cap = StrokeCap.Round
        )
        drawLine(
            color = WarmIvory,
            start = Offset(w * 0.10f, h * 0.50f),
            end = Offset(w * 0.90f, h * 0.50f),
            strokeWidth = w * 0.045f,
            cap = StrokeCap.Round
        )
    } else {
        drawLine(
            color = glowColor.copy(alpha = 0.7f),
            start = Offset(w * 0.50f, h * 0.08f),
            end = Offset(w * 0.50f, h * 0.92f),
            strokeWidth = w * 0.11f * pulse,
            cap = StrokeCap.Round
        )
        drawLine(
            color = WarmIvory,
            start = Offset(w * 0.50f, h * 0.10f),
            end = Offset(w * 0.50f, h * 0.90f),
            strokeWidth = w * 0.045f,
            cap = StrokeCap.Round
        )
    }
}

private fun DrawScope.drawBombBadgeOverlay(pulse: Float) {
    val w = size.width
    val h = size.height
    drawCircle(
        color = Color(0xFFFF6E2E).copy(alpha = 0.55f),
        radius = w * 0.40f * pulse,
        style = Stroke(width = w * 0.055f)
    )
    drawCircle(
        color = Color(0xFF1F2638),
        radius = w * 0.17f,
        center = Offset(w * 0.76f, h * 0.24f)
    )
    drawCircle(
        color = GildedGoldBright,
        radius = w * 0.07f * pulse,
        center = Offset(w * 0.80f, h * 0.18f)
    )
}

private fun DrawScope.drawKingsSealOrb(pulse: Float, quality: GraphicsQuality) {
    val w = size.width
    val h = size.height
    if (quality != GraphicsQuality.LOW) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFD57BFF).copy(alpha = 0.55f), Color.Transparent),
                radius = w * 0.50f * pulse
            ),
            radius = w * 0.50f * pulse
        )
    }
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(GildedGoldBright, Color(0xFFB14EFF), Color(0xFF281259)),
            center = Offset(w * 0.44f, h * 0.42f),
            radius = w * 0.36f
        ),
        radius = w * 0.33f
    )
    drawCircle(
        color = GildedGoldBright,
        radius = w * 0.33f,
        style = Stroke(width = w * 0.06f)
    )
    // Star cross inside orb
    drawLine(
        color = WarmIvory,
        start = Offset(w * 0.50f, h * 0.26f),
        end = Offset(w * 0.50f, h * 0.74f),
        strokeWidth = w * 0.05f,
        cap = StrokeCap.Round
    )
    drawLine(
        color = WarmIvory,
        start = Offset(w * 0.26f, h * 0.50f),
        end = Offset(w * 0.74f, h * 0.50f),
        strokeWidth = w * 0.05f,
        cap = StrokeCap.Round
    )
}

@Composable
fun PowerUpArtwork(
    powerUpType: PowerUpType,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        when (powerUpType) {
            PowerUpType.ROYAL_HAMMER -> {
                rotate(degrees = -35f, pivot = center) {
                    drawRoundRect(
                        color = Color(0xFFA06332),
                        topLeft = Offset(w * 0.45f, h * 0.34f),
                        size = Size(w * 0.11f, h * 0.52f),
                        cornerRadius = CornerRadius(w * 0.05f, w * 0.05f)
                    )
                    drawRoundRect(
                        brush = Brush.verticalGradient(listOf(GildedGoldBright, GildedGoldDeep)),
                        topLeft = Offset(w * 0.24f, h * 0.18f),
                        size = Size(w * 0.52f, h * 0.24f),
                        cornerRadius = CornerRadius(w * 0.08f, w * 0.08f)
                    )
                }
            }
            PowerUpType.SIEGE_BOMB -> {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFF4B5675), Color(0xFF151B2C)),
                        center = Offset(w * 0.42f, h * 0.48f),
                        radius = w * 0.34f
                    ),
                    radius = w * 0.28f,
                    center = Offset(w * 0.48f, h * 0.58f)
                )
                drawRoundRect(
                    color = GildedGold,
                    topLeft = Offset(w * 0.42f, h * 0.26f),
                    size = Size(w * 0.14f, h * 0.09f),
                    cornerRadius = CornerRadius(w * 0.03f, w * 0.03f)
                )
                drawCircle(
                    color = Color(0xFFFF8C2E),
                    radius = w * 0.09f,
                    center = Offset(w * 0.64f, h * 0.20f)
                )
                drawCircle(
                    color = GildedGoldBright,
                    radius = w * 0.045f,
                    center = Offset(w * 0.64f, h * 0.20f)
                )
            }
            PowerUpType.LIGHTNING_SWORD -> {
                rotate(degrees = 32f, pivot = center) {
                    val sword = Path().apply {
                        moveTo(w * 0.50f, h * 0.12f)
                        lineTo(w * 0.58f, h * 0.56f)
                        lineTo(w * 0.42f, h * 0.56f)
                        close()
                    }
                    drawPath(
                        sword,
                        brush = Brush.verticalGradient(listOf(Color(0xFFA6F2FF), Color(0xFF2D9CFF)))
                    )
                    drawRoundRect(
                        color = GildedGoldBright,
                        topLeft = Offset(w * 0.32f, h * 0.55f),
                        size = Size(w * 0.36f, h * 0.08f),
                        cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
                    )
                    drawRoundRect(
                        color = GildedGoldDeep,
                        topLeft = Offset(w * 0.45f, h * 0.62f),
                        size = Size(w * 0.10f, h * 0.20f),
                        cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
                    )
                }
            }
            PowerUpType.KINGS_SEAL -> {
                drawKingsSealOrb(pulse = 1.0f, quality = GraphicsQuality.HIGH)
            }
        }
    }
}
