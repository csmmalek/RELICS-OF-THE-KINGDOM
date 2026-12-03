package com.example.relics.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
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
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@DrawableRes
fun pieceDrawableRes(type: PieceType): Int = when (type) {
    PieceType.ROYAL_SHIELD -> R.drawable.kit_piece_sapphire_relic
    PieceType.GOLDEN_CROWN -> R.drawable.kit_piece_sun_medallion
    PieceType.BATTLE_AXE -> R.drawable.kit_piece_frost_crystal
    PieceType.MAGIC_POTION -> R.drawable.kit_piece_amethyst_relic
    PieceType.ROYAL_BANNER -> R.drawable.kit_piece_emerald_relic
    PieceType.ENERGY_FLAME -> R.drawable.kit_piece_ruby_relic
}

@DrawableRes
fun powerUpDrawableRes(powerUp: PowerUpType): Int = when (powerUp) {
    PowerUpType.ROYAL_HAMMER -> R.drawable.pu_hammer
    PowerUpType.SIEGE_BOMB -> R.drawable.kit_special_royal_bomb
    PowerUpType.LIGHTNING_SWORD -> R.drawable.kit_special_arcane_cross
    PowerUpType.KINGS_SEAL -> R.drawable.kit_special_rainbow_orb
}

fun pieceAccentColor(type: PieceType): Color = when (type) {
    PieceType.ROYAL_SHIELD -> Color(0xFF4CC9F0)
    PieceType.GOLDEN_CROWN -> Color(0xFFF6C84B)
    PieceType.BATTLE_AXE -> Color(0xFF8BE8FF)
    PieceType.MAGIC_POTION -> Color(0xFFC36DFF)
    PieceType.ROYAL_BANNER -> Color(0xFF3DDC97)
    PieceType.ENERGY_FLAME -> Color(0xFFFF4B5C)
}

@Composable
fun PieceArtwork(
    piece: BoardPiece,
    isSelected: Boolean = false,
    isHinted: Boolean = false,
    isExploding: Boolean = false,
    reduceMotion: Boolean = false,
    feverActive: Boolean = false,
    modifier: Modifier = Modifier
) {
    val needsAmbient = !reduceMotion && (isHinted || piece.special != SpecialType.NONE || feverActive)
    val pulsePhase: Float
    val rotatePhase: Float
    if (needsAmbient) {
        val t = rememberInfiniteTransition(label = "pieceAmbient")
        val p by t.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
            label = "pulse"
        )
        val r by t.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(3200, easing = LinearEasing), RepeatMode.Restart),
            label = "rot"
        )
        pulsePhase = p
        rotatePhase = r
    } else {
        pulsePhase = 0.5f
        rotatePhase = 0.15f
    }

    val targetScale = when {
        isExploding -> 1.32f
        isSelected -> 1.12f
        isHinted -> 0.94f + pulsePhase * 0.14f
        else -> 1f
    }
    val animatedScale by animateFloatAsState(
        targetValue = targetScale,
        animationSpec = if (isExploding) tween(140) else spring(stiffness = 550f, dampingRatio = 0.65f),
        label = "pieceScale"
    )
    val animatedAlpha by animateFloatAsState(
        targetValue = if (isExploding) 0.08f else 1f,
        animationSpec = tween(150),
        label = "pieceAlpha"
    )

    val accent = pieceAccentColor(piece.type)

    Box(
        modifier = modifier
            .scale(animatedScale)
            .alpha(animatedAlpha),
        contentAlignment = Alignment.Center
    ) {
        if (piece.isChest) {
            TreasureChestArt(modifier = Modifier.fillMaxSize(0.88f))
            return@Box
        }

        // 3D glossy sculpted medallion casing with subtle inner bevel & top sheen
        Canvas(modifier = Modifier.fillMaxSize(0.94f)) {
            val w = size.width
            val h = size.height
            val corner = w * 0.28f

            // Ambient glow halo when selected, hinted, special, or fever-charged
            if (isSelected || isHinted || piece.special != SpecialType.NONE || feverActive) {
                val glowColor = when {
                    isSelected -> RoyalColors.GoldBright
                    isHinted -> RoyalColors.Emerald
                    piece.special == SpecialType.KINGS_SEAL -> Color(0xFFE0A3FF)
                    piece.special == SpecialType.SIEGE_BOMB -> RoyalColors.Amber
                    piece.special == SpecialType.LIGHTNING_H || piece.special == SpecialType.LIGHTNING_V -> RoyalColors.Cyan
                    else -> accent
                }
                drawRoundRect(
                    color = glowColor.copy(alpha = 0.22f + 0.18f * pulsePhase),
                    topLeft = Offset(-w * 0.02f, -h * 0.02f),
                    size = Size(w * 1.04f, h * 1.04f),
                    cornerRadius = CornerRadius(corner * 1.15f, corner * 1.15f)
                )
            }

            // Drop shadow bevel
            drawRoundRect(
                color = Color.Black.copy(alpha = 0.45f),
                topLeft = Offset(w * 0.04f, h * 0.10f),
                size = Size(w * 0.92f, h * 0.88f),
                cornerRadius = CornerRadius(corner, corner)
            )

            // Sculpted gradient tile body
            drawRoundRect(
                brush = Brush.verticalGradient(
                    listOf(
                        accent.copy(alpha = 0.46f),
                        RoyalColors.NavyElevated.copy(alpha = 0.92f),
                        RoyalColors.NavyDeep.copy(alpha = 0.95f)
                    )
                ),
                topLeft = Offset(w * 0.04f, h * 0.04f),
                size = Size(w * 0.92f, h * 0.90f),
                cornerRadius = CornerRadius(corner, corner)
            )

            // Crisp metallic rim light
            val rimColor = when {
                isSelected -> RoyalColors.GoldBright
                isHinted -> RoyalColors.Emerald
                else -> accent.copy(alpha = 0.78f)
            }
            drawRoundRect(
                color = rimColor,
                topLeft = Offset(w * 0.04f, h * 0.04f),
                size = Size(w * 0.92f, h * 0.90f),
                cornerRadius = CornerRadius(corner, corner),
                style = Stroke(width = (w * if (isSelected || isHinted) 0.072f else 0.042f).coerceAtLeast(1.2f))
            )

            // Top glossy specular gleam
            drawRoundRect(
                brush = Brush.verticalGradient(
                    listOf(Color.White.copy(alpha = 0.36f), Color.Transparent)
                ),
                topLeft = Offset(w * 0.13f, h * 0.075f),
                size = Size(w * 0.74f, h * 0.28f),
                cornerRadius = CornerRadius(corner * 0.75f, corner * 0.75f)
            )

            // Rotating arcane ring for special pieces or explosion flash
            if (piece.special != SpecialType.NONE) {
                val ringColor = when (piece.special) {
                    SpecialType.KINGS_SEAL -> Color(0xFFFFD86B)
                    SpecialType.SIEGE_BOMB -> RoyalColors.Amber
                    SpecialType.LIGHTNING_H, SpecialType.LIGHTNING_V -> RoyalColors.Cyan
                    SpecialType.NONE -> Color.Transparent
                }
                rotate(degrees = rotatePhase * 360f, pivot = Offset(w / 2f, h / 2f)) {
                    drawArc(
                        color = ringColor.copy(alpha = 0.85f),
                        startAngle = 0f,
                        sweepAngle = 70f,
                        useCenter = false,
                        topLeft = Offset(w * 0.06f, h * 0.06f),
                        size = Size(w * 0.88f, h * 0.88f),
                        style = Stroke(width = (w * 0.055f).coerceAtLeast(1.5f), cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = Color.White.copy(alpha = 0.75f),
                        startAngle = 180f,
                        sweepAngle = 60f,
                        useCenter = false,
                        topLeft = Offset(w * 0.06f, h * 0.06f),
                        size = Size(w * 0.88f, h * 0.88f),
                        style = Stroke(width = (w * 0.055f).coerceAtLeast(1.5f), cap = StrokeCap.Round)
                    )
                }
            }

            if (isExploding) {
                drawCircle(
                    color = Color.White.copy(alpha = 0.82f),
                    radius = w * 0.44f,
                    center = Offset(w / 2f, h / 2f)
                )
            }
        }

        // Main Piece / Special Visuals
        when (piece.special) {
            SpecialType.KINGS_SEAL -> {
                Image(
                    painter = painterResource(R.drawable.kit_special_rainbow_orb),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize(0.86f)
                )
            }
            SpecialType.SIEGE_BOMB -> {
                Image(
                    painter = painterResource(pieceDrawableRes(piece.type)),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize(0.68f)
                        .alpha(0.76f)
                )
                Image(
                    painter = painterResource(R.drawable.kit_special_royal_bomb),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .fillMaxSize(0.56f)
                )
            }
            SpecialType.LIGHTNING_H, SpecialType.LIGHTNING_V -> {
                val isHoriz = piece.special == SpecialType.LIGHTNING_H
                Image(
                    painter = painterResource(pieceDrawableRes(piece.type)),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize(0.68f)
                )
                // Crisp directional electric rail so Horizontal vs Vertical line-clear is unmistakable
                Canvas(modifier = Modifier.fillMaxSize(0.92f)) {
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val beamAlpha = 0.72f + 0.28f * pulsePhase
                    if (isHoriz) {
                        drawLine(
                            color = RoyalColors.Cyan.copy(alpha = beamAlpha),
                            start = Offset(size.width * 0.05f, cy),
                            end = Offset(size.width * 0.95f, cy),
                            strokeWidth = (size.height * 0.14f).coerceAtLeast(3f),
                            cap = StrokeCap.Round
                        )
                        drawLine(
                            color = Color.White.copy(alpha = beamAlpha),
                            start = Offset(size.width * 0.1f, cy),
                            end = Offset(size.width * 0.9f, cy),
                            strokeWidth = (size.height * 0.055f).coerceAtLeast(1.4f),
                            cap = StrokeCap.Round
                        )
                    } else {
                        drawLine(
                            color = RoyalColors.Cyan.copy(alpha = beamAlpha),
                            start = Offset(cx, size.height * 0.05f),
                            end = Offset(cx, size.height * 0.95f),
                            strokeWidth = (size.width * 0.14f).coerceAtLeast(3f),
                            cap = StrokeCap.Round
                        )
                        drawLine(
                            color = Color.White.copy(alpha = beamAlpha),
                            start = Offset(cx, size.height * 0.1f),
                            end = Offset(cx, size.height * 0.9f),
                            strokeWidth = (size.width * 0.055f).coerceAtLeast(1.4f),
                            cap = StrokeCap.Round
                        )
                    }
                }
                Image(
                    painter = painterResource(R.drawable.kit_special_lightning_relic),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .fillMaxSize(0.46f)
                )
            }
            SpecialType.NONE -> {
                Image(
                    painter = painterResource(pieceDrawableRes(piece.type)),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize(0.78f)
                )
            }
        }
    }
}

@Composable
fun PortalBeaconArtwork(
    isEntry: Boolean,
    reduceMotion: Boolean = false,
    modifier: Modifier = Modifier
) {
    val rot: Float
    if (reduceMotion) {
        rot = 0f
    } else {
        val transition = rememberInfiniteTransition(label = "portalRot")
        val anim by transition.animateFloat(
            initialValue = 0f,
            targetValue = if (isEntry) 360f else -360f,
            animationSpec = infiniteRepeatable(tween(4200, easing = LinearEasing), RepeatMode.Restart),
            label = "deg"
        )
        rot = anim
    }

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            rotate(degrees = rot, pivot = center) {
                drawArc(
                    color = if (isEntry) RoyalColors.Cyan else RoyalColors.Amethyst,
                    startAngle = 0f,
                    sweepAngle = 140f,
                    useCenter = false,
                    style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                )
            }
        }
        Image(
            painter = painterResource(R.drawable.kit_piece_arcane_orb),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxSize(0.75f)
                .alpha(0.85f)
        )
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
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(RoyalColors.GoldBright.copy(alpha = 0.42f), Color.Transparent)
                ),
                radius = size.minDimension * 0.5f,
                center = center
            )
        }
        Image(
            painter = painterResource(R.drawable.kit_ic_chest),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxSize(0.92f)
        )
    }
}

@Composable
fun ObstacleOverlayArtwork(
    obstacle: ObstacleType,
    modifier: Modifier = Modifier
) {
    if (obstacle == ObstacleType.NONE) return
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            when (obstacle) {
                ObstacleType.ICE -> {
                    drawRoundRect(
                        color = RoyalColors.Cyan.copy(alpha = 0.34f),
                        cornerRadius = CornerRadius(w * 0.18f, w * 0.18f)
                    )
                    drawRoundRect(
                        color = Color(0xFFE0FAFF).copy(alpha = 0.85f),
                        cornerRadius = CornerRadius(w * 0.18f, w * 0.18f),
                        style = Stroke(width = (w * 0.068f).coerceAtLeast(1.5f))
                    )
                    drawLine(
                        color = Color.White.copy(alpha = 0.72f),
                        start = Offset(w * 0.16f, h * 0.22f),
                        end = Offset(w * 0.46f, h * 0.46f),
                        strokeWidth = (w * 0.055f).coerceAtLeast(1.2f),
                        cap = StrokeCap.Round
                    )
                }
                ObstacleType.CRATE_1, ObstacleType.CRATE_2 -> {
                    val base = if (obstacle == ObstacleType.CRATE_2) Color(0xFF7D4316) else Color(0xFFA86327)
                    drawRoundRect(
                        brush = Brush.verticalGradient(listOf(base.copy(alpha = 0.96f), Color(0xFF4F280A))),
                        topLeft = Offset(w * 0.07f, h * 0.07f),
                        size = Size(w * 0.86f, h * 0.86f),
                        cornerRadius = CornerRadius(w * 0.14f, w * 0.14f)
                    )
                    drawLine(
                        color = RoyalColors.GoldBright,
                        start = Offset(w * 0.16f, h * 0.16f),
                        end = Offset(w * 0.84f, h * 0.84f),
                        strokeWidth = (w * 0.08f).coerceAtLeast(1.8f),
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = RoyalColors.GoldBright,
                        start = Offset(w * 0.84f, h * 0.16f),
                        end = Offset(w * 0.16f, h * 0.84f),
                        strokeWidth = (w * 0.08f).coerceAtLeast(1.8f),
                        cap = StrokeCap.Round
                    )
                    if (obstacle == ObstacleType.CRATE_2) {
                        drawRoundRect(
                            color = RoyalColors.Cream,
                            topLeft = Offset(w * 0.07f, h * 0.07f),
                            size = Size(w * 0.86f, h * 0.86f),
                            cornerRadius = CornerRadius(w * 0.14f, w * 0.14f),
                            style = Stroke(width = (w * 0.08f).coerceAtLeast(1.8f))
                        )
                    }
                }
                ObstacleType.ROYAL_LOCK -> {
                    drawRoundRect(
                        color = RoyalColors.NavyDeep.copy(alpha = 0.45f),
                        cornerRadius = CornerRadius(w * 0.18f, w * 0.18f)
                    )
                    drawLine(
                        color = RoyalColors.Gold,
                        start = Offset(w * 0.12f, h * 0.12f),
                        end = Offset(w * 0.88f, h * 0.88f),
                        strokeWidth = (w * 0.075f).coerceAtLeast(1.6f)
                    )
                    drawLine(
                        color = RoyalColors.Gold,
                        start = Offset(w * 0.88f, h * 0.12f),
                        end = Offset(w * 0.12f, h * 0.88f),
                        strokeWidth = (w * 0.075f).coerceAtLeast(1.6f)
                    )
                }
                ObstacleType.STONE_BARRIER -> {
                    drawRoundRect(
                        brush = Brush.verticalGradient(listOf(Color(0xFF7D8C9D), Color(0xFF3E4A59))),
                        topLeft = Offset(w * 0.06f, h * 0.06f),
                        size = Size(w * 0.88f, h * 0.88f),
                        cornerRadius = CornerRadius(w * 0.2f, w * 0.2f)
                    )
                    drawRoundRect(
                        color = RoyalColors.NavyDeep,
                        topLeft = Offset(w * 0.14f, h * 0.14f),
                        size = Size(w * 0.72f, h * 0.72f),
                        cornerRadius = CornerRadius(w * 0.16f, w * 0.16f),
                        style = Stroke(width = (w * 0.06f).coerceAtLeast(1.4f))
                    )
                }
                ObstacleType.MAGICAL_SEAL -> {
                    drawCircle(
                        brush = Brush.radialGradient(
                            listOf(RoyalColors.Amethyst.copy(alpha = 0.85f), Color(0xFF3A1269).copy(alpha = 0.75f))
                        ),
                        radius = w * 0.42f,
                        center = Offset(w * 0.5f, h * 0.5f)
                    )
                }
                ObstacleType.FIRE_CELL -> {
                    drawCircle(
                        brush = Brush.radialGradient(
                            listOf(RoyalColors.Amber.copy(alpha = 0.78f), RoyalColors.Crimson.copy(alpha = 0.48f), Color.Transparent)
                        ),
                        radius = w * 0.46f,
                        center = Offset(w * 0.5f, h * 0.55f)
                    )
                }
                ObstacleType.WATER_CELL -> {
                    drawRoundRect(
                        color = RoyalColors.Cyan.copy(alpha = 0.42f),
                        cornerRadius = CornerRadius(w * 0.18f, w * 0.18f)
                    )
                    drawCircle(
                        color = Color(0xFF9DF2FF),
                        radius = w * 0.26f,
                        center = Offset(w * 0.5f, h * 0.52f),
                        style = Stroke(width = (w * 0.06f).coerceAtLeast(1.4f))
                    )
                }
                ObstacleType.MONSTER_BLOCKER -> {
                    drawCircle(
                        brush = Brush.radialGradient(listOf(RoyalColors.Crimson, RoyalColors.CrimsonDeep)),
                        radius = w * 0.42f,
                        center = Offset(w * 0.5f, h * 0.52f)
                    )
                    drawCircle(
                        color = RoyalColors.GoldBright,
                        radius = w * 0.42f,
                        center = Offset(w * 0.5f, h * 0.52f),
                        style = Stroke(width = (w * 0.06f).coerceAtLeast(1.5f))
                    )
                    drawCircle(color = RoyalColors.GoldBright, radius = w * 0.085f, center = Offset(w * 0.36f, h * 0.44f))
                    drawCircle(color = RoyalColors.GoldBright, radius = w * 0.085f, center = Offset(w * 0.64f, h * 0.44f))
                }
                ObstacleType.MOVING_HAZARD -> {
                    val p = Path().apply {
                        for (i in 0 until 6) {
                            val ang = (i * 60.0) * PI / 180.0
                            val r = w * 0.38f
                            val x = w * 0.5f + cos(ang).toFloat() * r
                            val y = h * 0.5f + sin(ang).toFloat() * r
                            if (i == 0) moveTo(x, y) else lineTo(x, y)
                        }
                        close()
                    }
                    drawPath(p, color = RoyalColors.EmeraldDeep.copy(alpha = 0.9f))
                    drawPath(p, color = RoyalColors.Emerald, style = Stroke(width = (w * 0.065f).coerceAtLeast(1.4f)))
                }
                ObstacleType.NONE -> Unit
            }
        }

        // Layer rich VectorDrawable overlays for key thematic obstacles
        when (obstacle) {
            ObstacleType.ICE -> {
                Image(
                    painter = painterResource(R.drawable.kit_special_frost_blast),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize(0.55f)
                        .alpha(0.58f)
                )
            }
            ObstacleType.ROYAL_LOCK -> {
                Image(
                    painter = painterResource(R.drawable.kit_ic_lock),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize(0.58f)
                )
            }
            ObstacleType.MAGICAL_SEAL -> {
                Image(
                    painter = painterResource(R.drawable.kit_piece_arcane_orb),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize(0.72f)
                )
            }
            ObstacleType.FIRE_CELL -> {
                Image(
                    painter = painterResource(R.drawable.kit_special_fire_storm),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize(0.68f)
                        .alpha(0.86f)
                )
            }
            else -> Unit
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
            .size(28.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(RoyalColors.NavyDeep.copy(alpha = 0.78f))
            .border(1.dp, RoyalColors.Gold.copy(alpha = 0.48f), RoundedCornerShape(8.dp))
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
            goal.obstacleKind == ObstacleGoalKind.ICE -> {
                Image(
                    painter = painterResource(R.drawable.kit_special_frost_blast),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
            }
            goal.obstacleKind == ObstacleGoalKind.FIRE -> {
                Image(
                    painter = painterResource(R.drawable.kit_special_fire_storm),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
            }
            goal.obstacleKind == ObstacleGoalKind.SEAL -> {
                Image(
                    painter = painterResource(R.drawable.kit_piece_arcane_orb),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
            }
            goal.obstacleKind == ObstacleGoalKind.LOCK -> {
                Image(
                    painter = painterResource(R.drawable.kit_ic_lock),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
            }
            goal.obstacleKind == ObstacleGoalKind.CRATE -> ObstacleOverlayArtwork(ObstacleType.CRATE_1)
            goal.obstacleKind == ObstacleGoalKind.STONE -> ObstacleOverlayArtwork(ObstacleType.STONE_BARRIER)
            goal.obstacleKind == ObstacleGoalKind.MONSTER -> ObstacleOverlayArtwork(ObstacleType.MONSTER_BLOCKER)
            goal.obstacleKind == ObstacleGoalKind.WATER -> ObstacleOverlayArtwork(ObstacleType.WATER_CELL)
            goal.obstacleKind == ObstacleGoalKind.SCORE -> {
                Image(
                    painter = painterResource(R.drawable.kit_ic_crown),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}
