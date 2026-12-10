package com.example.relics.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.FastOutSlowInEasing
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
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
    PieceType.ROYAL_SHIELD -> R.drawable.ext_piece_butterfly_blue
    PieceType.GOLDEN_CROWN -> R.drawable.ext_piece_star_gold
    PieceType.BATTLE_AXE -> R.drawable.ext_piece_crescent_cyan
    PieceType.MAGIC_POTION -> R.drawable.ext_gem_purple
    PieceType.ROYAL_BANNER -> R.drawable.ext_piece_leaf_green
    PieceType.ENERGY_FLAME -> R.drawable.ext_piece_ruby_gem
}

@DrawableRes
fun powerUpDrawableRes(powerUp: PowerUpType): Int = when (powerUp) {
    PowerUpType.ROYAL_HAMMER -> R.drawable.ext_sp_hammer
    PowerUpType.SIEGE_BOMB -> R.drawable.ext_sp_bomb
    PowerUpType.LIGHTNING_SWORD -> R.drawable.ext_sp_rocket
    PowerUpType.KINGS_SEAL -> R.drawable.ext_sp_rainbow_orb
}

fun pieceAccentColor(type: PieceType): Color = when (type) {
    PieceType.ROYAL_SHIELD -> Color(0xFF3AA6FF)
    PieceType.GOLDEN_CROWN -> Color(0xFFFFCA3A)
    PieceType.BATTLE_AXE -> Color(0xFF42E5FF)
    PieceType.MAGIC_POTION -> Color(0xFFC55CFF)
    PieceType.ROYAL_BANNER -> Color(0xFF28E080)
    PieceType.ENERGY_FLAME -> Color(0xFFFF3A4E)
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
    val idleActive = !reduceMotion
    val pulsePhase: Float
    val rotatePhase: Float
    val perTypePhase: Float
    if (idleActive) {
        val t = rememberInfiniteTransition(label = "pieceExtAnim")
        val p by t.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(920, easing = FastOutSlowInEasing), RepeatMode.Reverse),
            label = "pulse"
        )
        val r by t.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(3400, easing = LinearEasing), RepeatMode.Restart),
            label = "rot"
        )
        val typeDur = when (piece.type) {
            PieceType.ROYAL_SHIELD -> 2600
            PieceType.GOLDEN_CROWN -> 2300
            PieceType.BATTLE_AXE -> 2400
            PieceType.MAGIC_POTION -> 2100
            PieceType.ROYAL_BANNER -> 2700
            PieceType.ENERGY_FLAME -> 1950
        }
        val phaseOffset = (piece.type.ordinal * 410 + (piece.id % 5) * 180)
        val pt by t.animateFloat(
            initialValue = 0f,
            targetValue = 2f * PI.toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = typeDur, delayMillis = 0, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "perType_$phaseOffset"
        )
        pulsePhase = p
        rotatePhase = r
        perTypePhase = pt + piece.type.ordinal * 1.05f
    } else {
        pulsePhase = 0.5f
        rotatePhase = 0.15f
        perTypePhase = 0f
    }

    val targetScale = when {
        isExploding -> 1.32f
        isSelected -> 1.14f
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

    val s1 = sin(perTypePhase)
    val c1 = cos(perTypePhase)
    val rotY3d = when {
        reduceMotion -> 0f
        piece.special == SpecialType.KINGS_SEAL -> s1 * 14f
        piece.special == SpecialType.SIEGE_BOMB -> s1 * 8f
        else -> s1 * 6f
    }
    val rotX3d = if (reduceMotion) 0f else c1 * 5f
    val bobY = if (reduceMotion) 0f else when {
        piece.special != SpecialType.NONE -> s1 * 2.2f
        else -> 0f
    }

    Box(
        modifier = modifier
            .scale(animatedScale)
            .alpha(animatedAlpha),
        contentAlignment = Alignment.Center
    ) {
        if (piece.isChest) {
            TreasureChestArt(reduceMotion = reduceMotion, modifier = Modifier.fillMaxSize(0.92f))
            return@Box
        }

        if (isSelected || isHinted || piece.special != SpecialType.NONE || feverActive) {
            val ringColor = when {
                isSelected -> RoyalColors.GoldBright
                isHinted -> RoyalColors.Emerald
                piece.special == SpecialType.KINGS_SEAL -> RoyalColors.GoldBright
                piece.special == SpecialType.SIEGE_BOMB -> RoyalColors.Amber
                piece.special == SpecialType.PROPELLER -> RoyalColors.GoldBright
                piece.special == SpecialType.LIGHTNING_H || piece.special == SpecialType.LIGHTNING_V -> RoyalColors.Cyan
                else -> pieceAccentColor(piece.type).copy(alpha = 0.55f)
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            listOf(ringColor.copy(alpha = 0.30f), Color.Transparent)
                        )
                    )
                    .then(
                        if (isSelected || isHinted) {
                            Modifier.border(2.dp, ringColor, CircleShape)
                        } else {
                            Modifier
                        }
                    )
            )
        }

        val layerModifier = Modifier
            .fillMaxSize(0.92f)
            .graphicsLayer {
                cameraDistance = 12f * density
                val plain = piece.special == SpecialType.NONE
                rotationY = if (plain) 0f else rotY3d
                rotationX = if (plain) 0f else rotX3d
                translationY = if (plain) 0f else bobY * density
            }

        when (piece.special) {
            SpecialType.KINGS_SEAL -> {
                Image(
                    painter = painterResource(R.drawable.ext_sp_rainbow_orb),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = layerModifier.graphicsLayer {
                        rotationZ = 0f
                    }
                )
            }
            SpecialType.SIEGE_BOMB -> {
                Image(
                    painter = painterResource(R.drawable.ext_sp_bomb),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = layerModifier.scale(if (reduceMotion) 1f else 0.96f + 0.05f * pulsePhase)
                )
            }
            SpecialType.LIGHTNING_H, SpecialType.LIGHTNING_V -> {
                val isHoriz = piece.special == SpecialType.LIGHTNING_H
                val thrust = if (reduceMotion) 0f else s1 * 2.2f
                Image(
                    painter = painterResource(R.drawable.ext_sp_rocket),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = layerModifier.graphicsLayer {
                        rotationZ = if (isHoriz) 90f else 0f
                        if (isHoriz) translationX = thrust * density else translationY = thrust * density
                    }
                )
            }
            SpecialType.PROPELLER -> {
                Box(modifier = layerModifier, contentAlignment = Alignment.Center) {
                    // Spinning golden 4-blade rotor aura behind gem
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val cx = size.width * 0.5f
                        val cy = size.height * 0.5f
                        val bladeW = size.width * 0.22f
                        val bladeH = size.height * 0.42f
                        val spinDeg = if (reduceMotion) 18f else rotatePhase * 360f
                        rotate(degrees = spinDeg, pivot = Offset(cx, cy)) {
                            for (b in 0 until 4) {
                                rotate(degrees = b * 90f, pivot = Offset(cx, cy)) {
                                    drawOval(
                                        color = RoyalColors.GoldBright.copy(alpha = 0.92f),
                                        topLeft = Offset(cx - bladeW * 0.5f, cy - bladeH * 1.05f),
                                        size = Size(bladeW, bladeH)
                                    )
                                }
                            }
                        }
                    }
                    Image(
                        painter = painterResource(pieceDrawableRes(piece.type)),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize(0.72f)
                    )
                    Image(
                        painter = painterResource(R.drawable.ext_ic_medal),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .fillMaxSize(0.42f)
                    )
                }
            }
            SpecialType.NONE -> {
                Image(
                    painter = painterResource(pieceDrawableRes(piece.type)),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = layerModifier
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
            animationSpec = infiniteRepeatable(tween(3800, easing = LinearEasing), RepeatMode.Restart),
            label = "deg"
        )
        rot = anim
    }

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Image(
            painter = painterResource(R.drawable.ext_emblem_arcane),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxSize(0.92f)
                .alpha(0.92f)
                .graphicsLayer { rotationZ = rot }
        )
    }
}

@Composable
fun PowerUpArtwork(
    powerUp: PowerUpType,
    contentDescription: String?,
    selected: Boolean = false,
    reduceMotion: Boolean = false,
    modifier: Modifier = Modifier
) {
    val animPhase: Float
    if (reduceMotion) {
        animPhase = 0f
    } else {
        val inf = rememberInfiniteTransition(label = "puAnim_${powerUp.name}")
        val valAnim by inf.animateFloat(
            initialValue = 0f,
            targetValue = 2f * PI.toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(if (selected) 900 else 2200, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "puPhase"
        )
        animPhase = valAnim
    }

    val motionModifier = modifier.graphicsLayer {
        cameraDistance = 12f * density
        if (!reduceMotion) {
            when (powerUp) {
                PowerUpType.ROYAL_HAMMER -> {
                    rotationZ = sin(animPhase) * (if (selected) 16f else 7f)
                    rotationY = cos(animPhase) * 10f
                }
                PowerUpType.SIEGE_BOMB -> {
                    val s = 1f + sin(animPhase) * (if (selected) 0.11f else 0.05f)
                    scaleX = s
                    scaleY = s
                    rotationZ = sin(animPhase * 2f) * 5f
                }
                PowerUpType.LIGHTNING_SWORD -> {
                    translationY = sin(animPhase) * (if (selected) -3.5f else -1.8f) * density
                    rotationZ = sin(animPhase) * 6f
                }
                PowerUpType.KINGS_SEAL -> {
                    rotationZ = (animPhase / (2f * PI.toFloat())) * 360f
                }
            }
        }
    }

    Image(
        painter = painterResource(powerUpDrawableRes(powerUp)),
        contentDescription = contentDescription,
        contentScale = ContentScale.Fit,
        modifier = motionModifier
    )
}

@Composable
fun TreasureChestArt(
    reduceMotion: Boolean = false,
    modifier: Modifier = Modifier
) {
    val bob: Float
    if (reduceMotion) {
        bob = 0f
    } else {
        val inf = rememberInfiniteTransition(label = "chestBob")
        val anim by inf.animateFloat(
            initialValue = -2f,
            targetValue = 2f,
            animationSpec = infiniteRepeatable(tween(1200, easing = FastOutSlowInEasing), RepeatMode.Reverse),
            label = "y"
        )
        bob = anim
    }
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Image(
            painter = painterResource(R.drawable.ext_chest_closed),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxSize(0.95f)
                .graphicsLayer { translationY = bob * density }
        )
    }
}

@Composable
fun ObstacleOverlayArtwork(
    obstacle: ObstacleType,
    modifier: Modifier = Modifier
) {
    if (obstacle == ObstacleType.NONE) return
    val resId = when (obstacle) {
        ObstacleType.ICE -> R.drawable.ext_obs_ice
        ObstacleType.CRATE_1 -> R.drawable.ext_obs_crate1
        ObstacleType.CRATE_2 -> R.drawable.ext_obs_crate2
        ObstacleType.ROYAL_LOCK -> R.drawable.ext_obs_lock
        ObstacleType.STONE_BARRIER -> R.drawable.ext_obs_stone
        ObstacleType.MAGICAL_SEAL -> R.drawable.ext_ic_shield
        ObstacleType.FIRE_CELL -> R.drawable.ext_obs_fire
        ObstacleType.WATER_CELL -> R.drawable.ext_obs_water
        ObstacleType.MONSTER_BLOCKER -> R.drawable.ext_obs_chain
        ObstacleType.MOVING_HAZARD -> R.drawable.ext_obs_crate_tnt
        ObstacleType.NONE -> return
    }
    val fillAlpha = when (obstacle) {
        ObstacleType.ICE -> 0.80f
        ObstacleType.ROYAL_LOCK, ObstacleType.FIRE_CELL, ObstacleType.WATER_CELL -> 0.92f
        else -> 1f
    }
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Image(
            painter = painterResource(resId),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxSize(0.94f)
                .alpha(fillAlpha)
        )
    }
}

@Composable
fun GoalBadgeIcon(
    goal: LevelGoal,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(30.dp)
            .clip(RoundedCornerShape(9.dp))
            .background(
                Brush.verticalGradient(
                    listOf(RoyalColors.NavyElevated.copy(alpha = 0.92f), RoyalColors.NavyDeep.copy(alpha = 0.95f))
                )
            )
            .border(1.2.dp, RoyalColors.Gold.copy(alpha = 0.62f), RoundedCornerShape(9.dp))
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
            goal.obstacleKind == ObstacleGoalKind.CHEST -> TreasureChestArt(reduceMotion = true, modifier = Modifier.fillMaxSize())
            goal.obstacleKind == ObstacleGoalKind.ICE -> {
                Image(
                    painter = painterResource(R.drawable.ext_obs_ice),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
            }
            goal.obstacleKind == ObstacleGoalKind.FIRE -> {
                Image(
                    painter = painterResource(R.drawable.ext_obs_fire),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
            }
            goal.obstacleKind == ObstacleGoalKind.SEAL -> {
                Image(
                    painter = painterResource(R.drawable.ext_ic_shield),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
            }
            goal.obstacleKind == ObstacleGoalKind.LOCK -> {
                Image(
                    painter = painterResource(R.drawable.ext_obs_lock),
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
                    painter = painterResource(R.drawable.ext_ic_trophy),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}
