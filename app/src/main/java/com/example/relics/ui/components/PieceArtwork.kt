package com.example.relics.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.relics.model.BoardPiece
import com.example.relics.model.LevelGoal
import com.example.relics.model.ObstacleGoalKind
import com.example.relics.model.ObstacleType
import com.example.relics.model.PieceType
import com.example.relics.model.PowerUpType
import com.example.relics.model.SpecialType
import com.example.relics.ui.theme.RoyalColors

fun pieceDrawableRes(type: PieceType): Int = when (type) {
    PieceType.ROYAL_SHIELD -> R.drawable.piece_shield
    PieceType.GOLDEN_CROWN -> R.drawable.piece_crown
    PieceType.BATTLE_AXE -> R.drawable.piece_axe
    PieceType.MAGIC_POTION -> R.drawable.piece_potion
    PieceType.ROYAL_BANNER -> R.drawable.piece_banner
    PieceType.ENERGY_FLAME -> R.drawable.piece_flame
}

fun powerUpDrawableRes(powerUp: PowerUpType): Int = when (powerUp) {
    PowerUpType.ROYAL_HAMMER -> R.drawable.pu_hammer
    PowerUpType.SIEGE_BOMB -> R.drawable.pu_bomb
    PowerUpType.LIGHTNING_SWORD -> R.drawable.pu_lightning
    PowerUpType.KINGS_SEAL -> R.drawable.pu_seal
}

fun pieceAccentColor(type: PieceType): Color = when (type) {
    PieceType.ROYAL_SHIELD -> RoyalColors.Cyan
    PieceType.GOLDEN_CROWN -> RoyalColors.Gold
    PieceType.BATTLE_AXE -> RoyalColors.Slate
    PieceType.MAGIC_POTION -> RoyalColors.Amethyst
    PieceType.ROYAL_BANNER -> RoyalColors.Emerald
    PieceType.ENERGY_FLAME -> RoyalColors.Crimson
}

@Composable
fun PieceArtwork(
    piece: BoardPiece,
    isSelected: Boolean = false,
    isHinted: Boolean = false,
    isExploding: Boolean = false,
    modifier: Modifier = Modifier
) {
    val pulseTransition = rememberInfiniteTransition(label = "piecePulse")
    val hintScale by pulseTransition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.09f,
        animationSpec = infiniteRepeatable(tween(550), RepeatMode.Reverse),
        label = "hintScale"
    )
    val scale = when {
        isExploding -> 0.25f
        isSelected -> 1.12f
        isHinted -> hintScale
        else -> 1f
    }
    val alpha = if (isExploding) 0.15f else 1f

    val accent = pieceAccentColor(piece.type)

    Box(
        modifier = modifier
            .scale(scale)
            .alpha(alpha),
        contentAlignment = Alignment.Center
    ) {
        if (piece.isChest) {
            TreasureChestArt(modifier = Modifier.fillMaxSize(0.86f))
            return@Box
        }

        // 3D glossy sculpted medallion casing behind piece icon for crisp readability & depth
        Canvas(modifier = Modifier.fillMaxSize(0.92f)) {
            val w = size.width
            val h = size.height
            val corner = w * 0.28f
            // Drop shadow bevel
            drawRoundRect(
                color = Color.Black.copy(alpha = 0.42f),
                topLeft = Offset(w * 0.04f, h * 0.10f),
                size = Size(w * 0.92f, h * 0.88f),
                cornerRadius = CornerRadius(corner, corner)
            )
            // Sculpted gradient tile body
            drawRoundRect(
                brush = Brush.verticalGradient(
                    listOf(
                        accent.copy(alpha = 0.42f),
                        RoyalColors.NavyElevated.copy(alpha = 0.88f),
                        accent.copy(alpha = 0.24f)
                    )
                ),
                topLeft = Offset(w * 0.04f, h * 0.04f),
                size = Size(w * 0.92f, h * 0.90f),
                cornerRadius = CornerRadius(corner, corner)
            )
            // Rim light
            drawRoundRect(
                color = if (isSelected) RoyalColors.GoldBright else accent.copy(alpha = 0.68f),
                topLeft = Offset(w * 0.04f, h * 0.04f),
                size = Size(w * 0.92f, h * 0.90f),
                cornerRadius = CornerRadius(corner, corner),
                style = Stroke(width = (w * if (isSelected) 0.075f else 0.045f).coerceAtLeast(1.2f))
            )
            // Top glossy specular gleam
            drawRoundRect(
                brush = Brush.verticalGradient(
                    listOf(Color.White.copy(alpha = 0.34f), Color.Transparent)
                ),
                topLeft = Offset(w * 0.13f, h * 0.08f),
                size = Size(w * 0.74f, h * 0.30f),
                cornerRadius = CornerRadius(corner * 0.8f, corner * 0.8f)
            )
        }

        if (piece.special != SpecialType.NONE) {
            val auraColor = when (piece.special) {
                SpecialType.KINGS_SEAL -> RoyalColors.Amethyst
                SpecialType.SIEGE_BOMB -> RoyalColors.Amber
                SpecialType.LIGHTNING_H, SpecialType.LIGHTNING_V -> RoyalColors.Cyan
                SpecialType.NONE -> Color.Transparent
            }
            Box(
                modifier = Modifier
                    .fillMaxSize(0.95f)
                    .clip(CircleShape)
                    .background(auraColor.copy(alpha = 0.26f))
                    .border(2.dp, auraColor, CircleShape)
            )
        }

        if (piece.special == SpecialType.KINGS_SEAL) {
            Image(
                painter = painterResource(R.drawable.pu_seal),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize(0.84f)
            )
        } else {
            Image(
                painter = painterResource(pieceDrawableRes(piece.type)),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize(0.76f)
            )

            when (piece.special) {
                SpecialType.SIEGE_BOMB -> {
                    Image(
                        painter = painterResource(R.drawable.pu_bomb),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .fillMaxSize(0.46f)
                    )
                }
                SpecialType.LIGHTNING_H -> {
                    Image(
                        painter = painterResource(R.drawable.pu_lightning),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .fillMaxSize(0.54f)
                            .rotate(90f)
                    )
                }
                SpecialType.LIGHTNING_V -> {
                    Image(
                        painter = painterResource(R.drawable.pu_lightning),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .fillMaxSize(0.54f)
                    )
                }
                else -> Unit
            }
        }
    }
}

@Composable
fun PowerUpArtwork(
    powerUp: PowerUpType,
    contentDescription: String?,
    modifier: Modifier = Modifier
) {
    Image(
        painter = painterResource(powerUpDrawableRes(powerUp)),
        contentDescription = contentDescription,
        contentScale = ContentScale.Fit,
        modifier = modifier
    )
}

@Composable
fun TreasureChestArt(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        // Chest body
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(RoyalColors.GoldDark, RoyalColors.GoldDeep)),
            topLeft = Offset(w * 0.1f, h * 0.25f),
            size = Size(w * 0.8f, h * 0.65f),
            cornerRadius = CornerRadius(w * 0.14f, w * 0.14f)
        )
        // Chest lid highlight
        drawRoundRect(
            color = RoyalColors.GoldBright,
            topLeft = Offset(w * 0.08f, h * 0.2f),
            size = Size(w * 0.84f, h * 0.28f),
            cornerRadius = CornerRadius(w * 0.14f, w * 0.14f)
        )
        // Gold bands & clasp
        drawRoundRect(
            color = RoyalColors.Gold,
            topLeft = Offset(w * 0.08f, h * 0.2f),
            size = Size(w * 0.84f, h * 0.7f),
            cornerRadius = CornerRadius(w * 0.14f, w * 0.14f),
            style = Stroke(width = w * 0.08f)
        )
        drawCircle(
            color = RoyalColors.Cream,
            radius = w * 0.11f,
            center = Offset(w * 0.5f, h * 0.48f)
        )
    }
}

@Composable
fun ObstacleOverlayArtwork(
    obstacle: ObstacleType,
    modifier: Modifier = Modifier
) {
    if (obstacle == ObstacleType.NONE) return
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        when (obstacle) {
            ObstacleType.ICE -> {
                drawRoundRect(
                    color = RoyalColors.Cyan.copy(alpha = 0.38f),
                    cornerRadius = CornerRadius(w * 0.18f, w * 0.18f)
                )
                drawRoundRect(
                    color = RoyalColors.Cream.copy(alpha = 0.8f),
                    cornerRadius = CornerRadius(w * 0.18f, w * 0.18f),
                    style = Stroke(width = w * 0.07f)
                )
                drawLine(
                    color = RoyalColors.Cream.copy(alpha = 0.65f),
                    start = Offset(w * 0.18f, h * 0.22f),
                    end = Offset(w * 0.48f, h * 0.48f),
                    strokeWidth = w * 0.06f
                )
            }
            ObstacleType.CRATE_1, ObstacleType.CRATE_2 -> {
                val base = if (obstacle == ObstacleType.CRATE_2) RoyalColors.GoldDeep else RoyalColors.GoldDark
                drawRoundRect(
                    color = base,
                    topLeft = Offset(w * 0.08f, h * 0.08f),
                    size = Size(w * 0.84f, h * 0.84f),
                    cornerRadius = CornerRadius(w * 0.14f, w * 0.14f)
                )
                drawLine(
                    color = RoyalColors.GoldBright,
                    start = Offset(w * 0.16f, h * 0.16f),
                    end = Offset(w * 0.84f, h * 0.84f),
                    strokeWidth = w * 0.08f
                )
                drawLine(
                    color = RoyalColors.GoldBright,
                    start = Offset(w * 0.84f, h * 0.16f),
                    end = Offset(w * 0.16f, h * 0.84f),
                    strokeWidth = w * 0.08f
                )
                if (obstacle == ObstacleType.CRATE_2) {
                    drawRoundRect(
                        color = RoyalColors.Cream,
                        topLeft = Offset(w * 0.08f, h * 0.08f),
                        size = Size(w * 0.84f, h * 0.84f),
                        cornerRadius = CornerRadius(w * 0.14f, w * 0.14f),
                        style = Stroke(width = w * 0.08f)
                    )
                }
            }
            ObstacleType.ROYAL_LOCK -> {
                drawRoundRect(
                    color = RoyalColors.NavyOverlay.copy(alpha = 0.42f),
                    cornerRadius = CornerRadius(w * 0.18f, w * 0.18f)
                )
                drawLine(
                    color = RoyalColors.Gold,
                    start = Offset(w * 0.1f, h * 0.1f),
                    end = Offset(w * 0.9f, h * 0.9f),
                    strokeWidth = w * 0.09f
                )
                drawLine(
                    color = RoyalColors.Gold,
                    start = Offset(w * 0.9f, h * 0.1f),
                    end = Offset(w * 0.1f, h * 0.9f),
                    strokeWidth = w * 0.09f
                )
                drawCircle(
                    color = RoyalColors.GoldBright,
                    radius = w * 0.15f,
                    center = Offset(w * 0.5f, h * 0.5f)
                )
            }
            ObstacleType.STONE_BARRIER -> {
                drawRoundRect(
                    color = RoyalColors.Slate,
                    topLeft = Offset(w * 0.06f, h * 0.06f),
                    size = Size(w * 0.88f, h * 0.88f),
                    cornerRadius = CornerRadius(w * 0.2f, w * 0.2f)
                )
                drawRoundRect(
                    color = RoyalColors.NavyDeep,
                    topLeft = Offset(w * 0.14f, h * 0.14f),
                    size = Size(w * 0.72f, h * 0.72f),
                    cornerRadius = CornerRadius(w * 0.16f, w * 0.16f),
                    style = Stroke(width = w * 0.06f)
                )
            }
            ObstacleType.MAGICAL_SEAL -> {
                drawCircle(
                    color = RoyalColors.Amethyst.copy(alpha = 0.82f),
                    radius = w * 0.38f,
                    center = Offset(w * 0.5f, h * 0.5f)
                )
                drawCircle(
                    color = RoyalColors.Cream,
                    radius = w * 0.22f,
                    center = Offset(w * 0.5f, h * 0.5f),
                    style = Stroke(width = w * 0.06f)
                )
            }
            ObstacleType.FIRE_CELL -> {
                val p = Path().apply {
                    moveTo(w * 0.5f, h * 0.1f)
                    lineTo(w * 0.84f, h * 0.65f)
                    lineTo(w * 0.62f, h * 0.9f)
                    lineTo(w * 0.35f, h * 0.9f)
                    lineTo(w * 0.16f, h * 0.65f)
                    close()
                }
                drawPath(p, color = RoyalColors.Crimson.copy(alpha = 0.65f))
                drawCircle(color = RoyalColors.Amber.copy(alpha = 0.75f), radius = w * 0.18f, center = Offset(w * 0.5f, h * 0.66f))
            }
            ObstacleType.WATER_CELL -> {
                drawRoundRect(
                    color = RoyalColors.Cyan.copy(alpha = 0.42f),
                    cornerRadius = CornerRadius(w * 0.18f, w * 0.18f)
                )
                drawCircle(
                    color = RoyalColors.Cyan,
                    radius = w * 0.25f,
                    center = Offset(w * 0.5f, h * 0.52f),
                    style = Stroke(width = w * 0.06f)
                )
            }
            ObstacleType.MONSTER_BLOCKER -> {
                drawCircle(
                    color = RoyalColors.CrimsonDeep,
                    radius = w * 0.42f,
                    center = Offset(w * 0.5f, h * 0.52f)
                )
                drawCircle(
                    color = RoyalColors.Crimson,
                    radius = w * 0.42f,
                    center = Offset(w * 0.5f, h * 0.52f),
                    style = Stroke(width = w * 0.07f)
                )
                drawCircle(color = RoyalColors.GoldBright, radius = w * 0.08f, center = Offset(w * 0.36f, h * 0.44f))
                drawCircle(color = RoyalColors.GoldBright, radius = w * 0.08f, center = Offset(w * 0.64f, h * 0.44f))
            }
            ObstacleType.MOVING_HAZARD -> {
                drawCircle(
                    color = RoyalColors.EmeraldDeep.copy(alpha = 0.85f),
                    radius = w * 0.34f,
                    center = Offset(w * 0.5f, h * 0.5f)
                )
                drawCircle(
                    color = RoyalColors.Emerald,
                    radius = w * 0.34f,
                    center = Offset(w * 0.5f, h * 0.5f),
                    style = Stroke(width = w * 0.07f)
                )
            }
            ObstacleType.NONE -> Unit
        }
    }
}

@Composable
fun GoalBadgeIcon(
    goal: LevelGoal,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(26.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(RoyalColors.NavyDeep.copy(alpha = 0.7f))
            .border(1.dp, RoyalColors.Gold.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
            .padding(2.dp),
        contentAlignment = Alignment.Center
    ) {
        when {
            goal.pieceType != null -> {
                Image(
                    painter = painterResource(pieceDrawableRes(goal.pieceType)),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
            }
            goal.obstacleKind == ObstacleGoalKind.CHEST -> TreasureChestArt(modifier = Modifier.fillMaxSize())
            goal.obstacleKind == ObstacleGoalKind.ICE -> ObstacleOverlayArtwork(ObstacleType.ICE)
            goal.obstacleKind == ObstacleGoalKind.CRATE -> ObstacleOverlayArtwork(ObstacleType.CRATE_1)
            goal.obstacleKind == ObstacleGoalKind.LOCK -> ObstacleOverlayArtwork(ObstacleType.ROYAL_LOCK)
            goal.obstacleKind == ObstacleGoalKind.STONE -> ObstacleOverlayArtwork(ObstacleType.STONE_BARRIER)
            goal.obstacleKind == ObstacleGoalKind.SEAL -> ObstacleOverlayArtwork(ObstacleType.MAGICAL_SEAL)
            goal.obstacleKind == ObstacleGoalKind.MONSTER -> ObstacleOverlayArtwork(ObstacleType.MONSTER_BLOCKER)
            goal.obstacleKind == ObstacleGoalKind.FIRE -> ObstacleOverlayArtwork(ObstacleType.FIRE_CELL)
            goal.obstacleKind == ObstacleGoalKind.WATER -> ObstacleOverlayArtwork(ObstacleType.WATER_CELL)
            goal.obstacleKind == ObstacleGoalKind.SCORE -> {
                Image(
                    painter = painterResource(R.drawable.piece_crown),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}
