package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.GraphicsQuality
import com.example.model.ObstacleGoalKind
import com.example.model.ObstacleType
import com.example.model.PieceType
import com.example.model.PowerUpType
import com.example.model.SpecialType
import com.example.ui.theme.EmeraldPlayTop
import com.example.ui.theme.GildedGold
import com.example.ui.theme.GildedGoldBright
import com.example.ui.theme.GildedGoldDeep
import com.example.ui.theme.WarmIvory

@Composable
fun PieceArtwork(
    pieceType: PieceType,
    specialType: SpecialType = SpecialType.NONE,
    isChest: Boolean = false,
    isSelected: Boolean = false,
    isHinted: Boolean = false,
    graphicsQuality: GraphicsQuality = GraphicsQuality.HIGH,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "pieceShimmer")
    val pulse by infinite.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(820, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    val drawableRes = when {
        specialType == SpecialType.KINGS_SEAL -> R.drawable.pu_seal
        else -> when (pieceType) {
            PieceType.ROYAL_SHIELD -> R.drawable.piece_shield
            PieceType.GOLDEN_CROWN -> R.drawable.piece_crown
            PieceType.BATTLE_AXE -> R.drawable.piece_axe
            PieceType.MAGIC_POTION -> R.drawable.piece_potion
            PieceType.ROYAL_BANNER -> R.drawable.piece_banner
            PieceType.ENERGY_FLAME -> R.drawable.piece_flame
        }
    }

    val scaleMod = when {
        isSelected -> 1.10f
        isHinted -> 0.96f + 0.10f * ((pulse - 0.88f) / 0.24f)
        else -> 1f
    }

    Box(
        modifier = modifier.graphicsLayer(scaleX = scaleMod, scaleY = scaleMod),
        contentAlignment = Alignment.Center
    ) {
        if (isSelected || isHinted || specialType != SpecialType.NONE) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                if (isSelected) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(GildedGoldBright.copy(alpha = 0.55f), Color.Transparent),
                            radius = w * 0.56f
                        ),
                        radius = w * 0.56f
                    )
                    drawRoundRect(
                        color = GildedGoldBright,
                        topLeft = Offset(w * 0.03f, h * 0.03f),
                        size = Size(w * 0.94f, h * 0.94f),
                        cornerRadius = CornerRadius(w * 0.20f, w * 0.20f),
                        style = Stroke(width = w * 0.06f)
                    )
                } else if (isHinted) {
                    drawRoundRect(
                        color = EmeraldPlayTop.copy(alpha = 0.85f),
                        topLeft = Offset(w * 0.04f, h * 0.04f),
                        size = Size(w * 0.92f, h * 0.92f),
                        cornerRadius = CornerRadius(w * 0.20f, w * 0.20f),
                        style = Stroke(width = w * 0.06f)
                    )
                }

                if (specialType == SpecialType.KINGS_SEAL && graphicsQuality != GraphicsQuality.LOW) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0xFFD57BFF).copy(alpha = 0.45f), Color.Transparent),
                            radius = w * 0.52f * pulse
                        ),
                        radius = w * 0.52f * pulse
                    )
                }
            }
        }

        if (isChest) {
            Canvas(modifier = Modifier.fillMaxSize().padding(3.dp)) {
                drawTreasureChest()
            }
        } else {
            Image(
                painter = painterResource(id = drawableRes),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(1.dp)
            )

            if (specialType == SpecialType.LIGHTNING_H ||
                specialType == SpecialType.LIGHTNING_V ||
                specialType == SpecialType.SIEGE_BOMB
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    when (specialType) {
                        SpecialType.LIGHTNING_H -> drawLightningOverlay(horizontal = true, pulse = pulse)
                        SpecialType.LIGHTNING_V -> drawLightningOverlay(horizontal = false, pulse = pulse)
                        SpecialType.SIEGE_BOMB -> drawBombBadgeOverlay(pulse = pulse)
                        else -> Unit
                    }
                }
            }
        }
    }
}

@Composable
fun PowerUpArtwork(
    powerUpType: PowerUpType,
    modifier: Modifier = Modifier
) {
    val res = when (powerUpType) {
        PowerUpType.ROYAL_HAMMER -> R.drawable.pu_hammer
        PowerUpType.SIEGE_BOMB -> R.drawable.pu_bomb
        PowerUpType.LIGHTNING_SWORD -> R.drawable.pu_lightning
        PowerUpType.KINGS_SEAL -> R.drawable.pu_seal
    }
    Image(
        painter = painterResource(id = res),
        contentDescription = null,
        contentScale = ContentScale.Fit,
        modifier = modifier
    )
}

@Composable
fun ObstacleOverlayArtwork(
    obstacleType: ObstacleType,
    modifier: Modifier = Modifier
) {
    if (obstacleType == ObstacleType.NONE) return
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        when (obstacleType) {
            ObstacleType.ICE -> {
                drawRoundRect(
                    brush = Brush.linearGradient(
                        listOf(Color(0x88BCEBFF), Color(0x665AC8FA), Color(0x88E5F8FF))
                    ),
                    cornerRadius = CornerRadius(w * 0.16f, h * 0.16f)
                )
                drawRoundRect(
                    color = Color(0xFFDFF7FF),
                    cornerRadius = CornerRadius(w * 0.16f, h * 0.16f),
                    style = Stroke(width = w * 0.06f)
                )
                drawLine(Color.White.copy(alpha = 0.7f), Offset(w * 0.18f, h * 0.20f), Offset(w * 0.45f, h * 0.48f), strokeWidth = w * 0.04f)
                drawLine(Color.White.copy(alpha = 0.65f), Offset(w * 0.80f, h * 0.25f), Offset(w * 0.56f, h * 0.62f), strokeWidth = w * 0.035f)
            }
            ObstacleType.CRATE_1, ObstacleType.CRATE_2 -> {
                val dark = if (obstacleType == ObstacleType.CRATE_2) Color(0xFF5D3418) else Color(0xFF834C24)
                val light = if (obstacleType == ObstacleType.CRATE_2) Color(0xFF8C532A) else Color(0xFFB5723E)
                drawRoundRect(
                    brush = Brush.verticalGradient(listOf(light, dark)),
                    topLeft = Offset(w * 0.06f, h * 0.06f),
                    size = Size(w * 0.88f, h * 0.88f),
                    cornerRadius = CornerRadius(w * 0.14f, h * 0.14f)
                )
                drawRoundRect(
                    color = if (obstacleType == ObstacleType.CRATE_2) Color(0xFFC5D0E6) else GildedGoldDeep,
                    topLeft = Offset(w * 0.06f, h * 0.06f),
                    size = Size(w * 0.88f, h * 0.88f),
                    cornerRadius = CornerRadius(w * 0.14f, h * 0.14f),
                    style = Stroke(width = w * 0.08f)
                )
                drawLine(Color(0xFF3E200C), Offset(w * 0.16f, h * 0.16f), Offset(w * 0.84f, h * 0.84f), strokeWidth = w * 0.07f, cap = StrokeCap.Round)
                drawLine(Color(0xFF3E200C), Offset(w * 0.84f, h * 0.16f), Offset(w * 0.16f, h * 0.84f), strokeWidth = w * 0.07f, cap = StrokeCap.Round)
                if (obstacleType == ObstacleType.CRATE_2) {
                    drawCircle(Color(0xFFDCE7F9), radius = w * 0.12f, center = center)
                }
            }
            ObstacleType.ROYAL_LOCK -> {
                drawLine(Color(0xFFD5DCEB), Offset(w * 0.10f, h * 0.10f), Offset(w * 0.90f, h * 0.90f), strokeWidth = w * 0.09f, cap = StrokeCap.Round)
                drawLine(Color(0xFFD5DCEB), Offset(w * 0.90f, h * 0.10f), Offset(w * 0.10f, h * 0.90f), strokeWidth = w * 0.09f, cap = StrokeCap.Round)
                drawRoundRect(
                    color = GildedGold,
                    topLeft = Offset(w * 0.34f, h * 0.42f),
                    size = Size(w * 0.32f, h * 0.28f),
                    cornerRadius = CornerRadius(w * 0.06f, h * 0.06f)
                )
                drawArc(
                    color = GildedGoldBright,
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = Offset(w * 0.39f, h * 0.26f),
                    size = Size(w * 0.22f, h * 0.24f),
                    style = Stroke(width = w * 0.055f)
                )
            }
            ObstacleType.STONE_BARRIER -> {
                val rock = Path().apply {
                    moveTo(w * 0.16f, h * 0.28f)
                    lineTo(w * 0.45f, h * 0.12f)
                    lineTo(w * 0.84f, h * 0.24f)
                    lineTo(w * 0.90f, h * 0.68f)
                    lineTo(w * 0.62f, h * 0.88f)
                    lineTo(w * 0.14f, h * 0.78f)
                    close()
                }
                drawPath(rock, Brush.verticalGradient(listOf(Color(0xFF919DB5), Color(0xFF475063))))
                drawPath(rock, Color(0xFF282E3A), style = Stroke(width = w * 0.05f))
                drawLine(Color(0xFFCFD8EA), Offset(w * 0.30f, h * 0.32f), Offset(w * 0.56f, h * 0.52f), strokeWidth = w * 0.035f)
            }
            ObstacleType.MAGICAL_SEAL -> {
                drawRoundRect(
                    color = Color(0xFF2E125E).copy(alpha = 0.88f),
                    topLeft = Offset(w * 0.08f, h * 0.08f),
                    size = Size(w * 0.84f, h * 0.84f),
                    cornerRadius = CornerRadius(w * 0.18f, h * 0.18f)
                )
                drawCircle(Color(0xFFD57BFF), radius = w * 0.30f, style = Stroke(width = w * 0.06f))
                drawCircle(GildedGoldBright, radius = w * 0.12f)
            }
            ObstacleType.MONSTER_BLOCKER -> {
                drawCircle(
                    brush = Brush.radialGradient(listOf(Color(0xFF6B152B), Color(0xFF220912))),
                    radius = w * 0.42f
                )
                drawCircle(GildedGold, radius = w * 0.42f, style = Stroke(width = w * 0.05f))
                // Glowing dragon eyes
                drawCircle(Color(0xFFFFD84D), radius = w * 0.085f, center = Offset(w * 0.36f, h * 0.44f))
                drawCircle(Color(0xFFFFD84D), radius = w * 0.085f, center = Offset(w * 0.64f, h * 0.44f))
                drawLine(Color(0xFFFF5E5B), Offset(w * 0.34f, h * 0.68f), Offset(w * 0.66f, h * 0.68f), strokeWidth = w * 0.06f, cap = StrokeCap.Round)
            }
            ObstacleType.FIRE_CELL -> {
                drawRoundRect(
                    brush = Brush.radialGradient(listOf(Color(0x44FF9800), Color(0xAAFF3D00))),
                    cornerRadius = CornerRadius(w * 0.16f, h * 0.16f)
                )
                drawRoundRect(
                    color = Color(0xFFFF9100),
                    cornerRadius = CornerRadius(w * 0.16f, h * 0.16f),
                    style = Stroke(width = w * 0.08f)
                )
            }
            ObstacleType.WATER_CELL -> {
                drawRoundRect(
                    brush = Brush.verticalGradient(listOf(Color(0x4440C4FF), Color(0x990288D1))),
                    cornerRadius = CornerRadius(w * 0.16f, h * 0.16f)
                )
                drawRoundRect(
                    color = Color(0xFF40C4FF),
                    cornerRadius = CornerRadius(w * 0.16f, h * 0.16f),
                    style = Stroke(width = w * 0.07f)
                )
            }
            ObstacleType.MOVING_HAZARD -> {
                drawRoundRect(
                    color = Color(0x8838B000),
                    cornerRadius = CornerRadius(w * 0.16f, h * 0.16f)
                )
                drawRoundRect(
                    color = Color(0xFF80ED99),
                    cornerRadius = CornerRadius(w * 0.16f, h * 0.16f),
                    style = Stroke(width = w * 0.07f)
                )
                drawCircle(Color(0xFFB5FF7D), radius = w * 0.12f, center = Offset(w * 0.80f, h * 0.20f))
            }
            ObstacleType.NONE -> Unit
        }
    }
}

@Composable
fun ObstacleGoalBadgeIcon(
    kind: ObstacleGoalKind,
    modifier: Modifier = Modifier
) {
    when (kind) {
        ObstacleGoalKind.ICE -> ObstacleOverlayArtwork(ObstacleType.ICE, modifier)
        ObstacleGoalKind.CRATE -> ObstacleOverlayArtwork(ObstacleType.CRATE_1, modifier)
        ObstacleGoalKind.LOCK -> ObstacleOverlayArtwork(ObstacleType.ROYAL_LOCK, modifier)
        ObstacleGoalKind.STONE -> ObstacleOverlayArtwork(ObstacleType.STONE_BARRIER, modifier)
        ObstacleGoalKind.SEAL -> ObstacleOverlayArtwork(ObstacleType.MAGICAL_SEAL, modifier)
        ObstacleGoalKind.MONSTER -> ObstacleOverlayArtwork(ObstacleType.MONSTER_BLOCKER, modifier)
        ObstacleGoalKind.FIRE -> ObstacleOverlayArtwork(ObstacleType.FIRE_CELL, modifier)
        ObstacleGoalKind.WATER -> ObstacleOverlayArtwork(ObstacleType.WATER_CELL, modifier)
        ObstacleGoalKind.CHEST -> Canvas(modifier = modifier) { drawTreasureChest() }
        ObstacleGoalKind.SCORE -> Image(
            painter = painterResource(id = R.drawable.piece_crown),
            contentDescription = null,
            modifier = modifier
        )
    }
}

private fun DrawScope.drawTreasureChest() {
    val w = size.width
    val h = size.height
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(Color(0xFFB96E2B), Color(0xFF6B3610))),
        topLeft = Offset(w * 0.12f, h * 0.24f),
        size = Size(w * 0.76f, h * 0.62f),
        cornerRadius = CornerRadius(w * 0.14f, h * 0.14f)
    )
    drawRoundRect(
        color = GildedGoldBright,
        topLeft = Offset(w * 0.12f, h * 0.24f),
        size = Size(w * 0.76f, h * 0.62f),
        cornerRadius = CornerRadius(w * 0.14f, h * 0.14f),
        style = Stroke(width = w * 0.07f)
    )
    drawLine(GildedGold, Offset(w * 0.12f, h * 0.48f), Offset(w * 0.88f, h * 0.48f), strokeWidth = w * 0.06f)
    drawRoundRect(
        color = GildedGoldBright,
        topLeft = Offset(w * 0.42f, h * 0.42f),
        size = Size(w * 0.16f, h * 0.18f),
        cornerRadius = CornerRadius(w * 0.04f, h * 0.04f)
    )
}

private fun DrawScope.drawLightningOverlay(horizontal: Boolean, pulse: Float) {
    val w = size.width
    val h = size.height
    val glowColor = Color(0xFF66E3FF)
    if (horizontal) {
        drawLine(glowColor.copy(alpha = 0.75f), Offset(w * 0.08f, h * 0.50f), Offset(w * 0.92f, h * 0.50f), strokeWidth = w * 0.11f * pulse, cap = StrokeCap.Round)
        drawLine(WarmIvory, Offset(w * 0.10f, h * 0.50f), Offset(w * 0.90f, h * 0.50f), strokeWidth = w * 0.045f, cap = StrokeCap.Round)
    } else {
        drawLine(glowColor.copy(alpha = 0.75f), Offset(w * 0.50f, h * 0.08f), Offset(w * 0.50f, h * 0.92f), strokeWidth = w * 0.11f * pulse, cap = StrokeCap.Round)
        drawLine(WarmIvory, Offset(w * 0.50f, h * 0.10f), Offset(w * 0.50f, h * 0.90f), strokeWidth = w * 0.045f, cap = StrokeCap.Round)
    }
}

private fun DrawScope.drawBombBadgeOverlay(pulse: Float) {
    val w = size.width
    val h = size.height
    drawCircle(
        color = Color(0xFFFF6E2E).copy(alpha = 0.65f),
        radius = w * 0.41f * pulse,
        style = Stroke(width = w * 0.055f)
    )
    drawCircle(Color(0xFF1F2638), radius = w * 0.16f, center = Offset(w * 0.78f, h * 0.22f))
    drawCircle(GildedGoldBright, radius = w * 0.07f * pulse, center = Offset(w * 0.80f, h * 0.18f))
}
