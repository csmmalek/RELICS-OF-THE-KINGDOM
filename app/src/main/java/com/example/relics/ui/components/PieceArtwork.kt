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
    PieceType.ROYAL_SHIELD -> R.drawable.tile_blue
    PieceType.GOLDEN_CROWN -> R.drawable.tile_yellow
    PieceType.BATTLE_AXE -> R.drawable.piece3d_cyan_oval
    PieceType.MAGIC_POTION -> R.drawable.piece3d_amethyst_star
    PieceType.ROYAL_BANNER -> R.drawable.tile_green
    PieceType.ENERGY_FLAME -> R.drawable.tile_red
}

@DrawableRes
fun powerUpDrawableRes(powerUp: PowerUpType): Int = when (powerUp) {
    PowerUpType.ROYAL_HAMMER -> R.drawable.sp3d_sapphire_hammer
    PowerUpType.SIEGE_BOMB -> R.drawable.sp3d_crown_bomb
    PowerUpType.LIGHTNING_SWORD -> R.drawable.sp3d_rocket_v
    PowerUpType.KINGS_SEAL -> R.drawable.sp3d_rainbow_orb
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
        val t = rememberInfiniteTransition(label = "piece3dAnim")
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
        isExploding -> 1.36f
        isSelected -> 1.15f
        isHinted -> 0.94f + pulsePhase * 0.15f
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

    // Individual 3D perspective motion per piece type & special type
    val s1 = sin(perTypePhase)
    val c1 = cos(perTypePhase)
    val rotY3d = when {
        reduceMotion -> 0f
        piece.special == SpecialType.KINGS_SEAL -> s1 * 18f
        piece.special == SpecialType.SIEGE_BOMB -> s1 * 10f
        piece.type == PieceType.GOLDEN_CROWN -> s1 * 16f
        piece.type == PieceType.ROYAL_SHIELD -> s1 * 11f
        piece.type == PieceType.ROYAL_BANNER -> s1 * 12f
        else -> s1 * 8f
    }
    val rotX3d = when {
        reduceMotion -> 0f
        piece.type == PieceType.ENERGY_FLAME -> c1 * 10f
        piece.type == PieceType.BATTLE_AXE -> c1 * 9f
        else -> c1 * 6f
    }
    val rotZ3d = when {
        reduceMotion -> 0f
        piece.special == SpecialType.SIEGE_BOMB -> s1 * 6f
        piece.type == PieceType.MAGIC_POTION -> s1 * 8f
        else -> 0f
    }
    val bobY = if (reduceMotion) 0f else when {
        piece.special != SpecialType.NONE -> s1 * 2.5f
        piece.type == PieceType.ROYAL_SHIELD -> s1 * 1.6f
        piece.type == PieceType.MAGIC_POTION -> c1 * 1.8f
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

        // Ground contact shadow + luminous ambient halo
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val centerPt = Offset(w / 2f, h / 2f)
            val radius = minOf(w, h) * 0.48f

            // Subtle 3D drop-shadow beneath gem
            drawOval(
                color = Color.Black.copy(alpha = 0.42f),
                topLeft = Offset(w * 0.16f, h * 0.80f),
                size = Size(w * 0.68f, h * 0.16f)
            )

            if (isSelected || isHinted || piece.special != SpecialType.NONE || feverActive || isExploding) {
                val glowColor = when {
                    isSelected -> RoyalColors.GoldBright
                    isHinted -> RoyalColors.Emerald
                    piece.special == SpecialType.KINGS_SEAL -> Color(0xFFE0A3FF)
                    piece.special == SpecialType.SIEGE_BOMB -> RoyalColors.Amber
                    piece.special == SpecialType.PROPELLER -> RoyalColors.GoldBright
                    piece.special == SpecialType.LIGHTNING_H || piece.special == SpecialType.LIGHTNING_V -> RoyalColors.Cyan
                    else -> accent
                }
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(
                            glowColor.copy(alpha = 0.44f + 0.18f * pulsePhase),
                            glowColor.copy(alpha = 0.14f),
                            Color.Transparent
                        ),
                        center = centerPt,
                        radius = radius * 1.15f
                    ),
                    radius = radius * 1.15f,
                    center = centerPt
                )

                if (isSelected || isHinted) {
                    val ringColor = if (isSelected) RoyalColors.GoldBright else RoyalColors.Emerald
                    drawCircle(
                        color = ringColor.copy(alpha = 0.95f),
                        radius = radius * 0.95f,
                        center = centerPt,
                        style = Stroke(width = (w * 0.065f).coerceAtLeast(1.8f))
                    )
                }

                // Rotating prism/arcane arcs for special pieces
                if (piece.special != SpecialType.NONE) {
                    val ringColor = when (piece.special) {
                        SpecialType.KINGS_SEAL -> Color(0xFFFFD86B)
                        SpecialType.SIEGE_BOMB -> RoyalColors.Amber
                        SpecialType.PROPELLER -> RoyalColors.GoldBright
                        SpecialType.LIGHTNING_H, SpecialType.LIGHTNING_V -> RoyalColors.Cyan
                        SpecialType.NONE -> Color.Transparent
                    }
                    rotate(degrees = rotatePhase * 360f, pivot = centerPt) {
                        drawArc(
                            color = ringColor.copy(alpha = 0.9f),
                            startAngle = 0f,
                            sweepAngle = 78f,
                            useCenter = false,
                            topLeft = Offset(w * 0.05f, h * 0.05f),
                            size = Size(w * 0.90f, h * 0.90f),
                            style = Stroke(width = (w * 0.055f).coerceAtLeast(1.6f), cap = StrokeCap.Round)
                        )
                        drawArc(
                            color = Color.White.copy(alpha = 0.8f),
                            startAngle = 180f,
                            sweepAngle = 64f,
                            useCenter = false,
                            topLeft = Offset(w * 0.05f, h * 0.05f),
                            size = Size(w * 0.90f, h * 0.90f),
                            style = Stroke(width = (w * 0.055f).coerceAtLeast(1.6f), cap = StrokeCap.Round)
                        )
                    }
                }

                if (isExploding) {
                    drawCircle(
                        color = Color.White.copy(alpha = 0.85f),
                        radius = w * 0.45f,
                        center = centerPt
                    )
                }
            }
        }

        // Main Sculpted 3D Piece / Special with per-icon perspective transform
        val layerModifier = Modifier
            .fillMaxSize(0.92f)
            .graphicsLayer {
                cameraDistance = 12f * density
                rotationY = rotY3d
                rotationX = rotX3d
                rotationZ = rotZ3d
                translationY = bobY * density
            }

        when (piece.special) {
            SpecialType.KINGS_SEAL -> {
                Box(modifier = layerModifier, contentAlignment = Alignment.Center) {
                    Image(
                        painter = painterResource(R.drawable.sp3d_rainbow_orb),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize(0.96f)
                            .graphicsLayer {
                                rotationZ = if (reduceMotion) 0f else rotatePhase * 360f
                            }
                    )
                    // Specular sheen highlight overlay
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawCircle(
                            brush = Brush.radialGradient(
                                listOf(Color.White.copy(alpha = 0.35f * pulsePhase), Color.Transparent),
                                center = Offset(size.width * 0.34f, size.height * 0.28f),
                                radius = size.minDimension * 0.32f
                            ),
                            radius = size.minDimension * 0.32f,
                            center = Offset(size.width * 0.34f, size.height * 0.28f)
                        )
                    }
                }
            }
            SpecialType.SIEGE_BOMB -> {
                Box(modifier = layerModifier, contentAlignment = Alignment.Center) {
                    Image(
                        painter = painterResource(R.drawable.sp3d_crown_bomb),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize(0.96f)
                            .scale(if (reduceMotion) 1f else 0.98f + 0.045f * pulsePhase)
                    )
                    // Fuse Spark Pulse at top-right fuse tip
                    if (!reduceMotion) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val sx = size.width * 0.68f
                            val sy = size.height * 0.18f
                            drawCircle(
                                brush = Brush.radialGradient(
                                    listOf(Color.White, Color(0xFFFFB703), Color.Transparent),
                                    center = Offset(sx, sy),
                                    radius = size.minDimension * (0.12f + 0.08f * pulsePhase)
                                ),
                                radius = size.minDimension * (0.12f + 0.08f * pulsePhase),
                                center = Offset(sx, sy)
                            )
                        }
                    }
                }
            }
            SpecialType.LIGHTNING_H, SpecialType.LIGHTNING_V -> {
                val isHoriz = piece.special == SpecialType.LIGHTNING_H
                val thrust = if (reduceMotion) 0f else s1 * 2.5f
                Box(modifier = layerModifier, contentAlignment = Alignment.Center) {
                    // Subtle direction rail behind rocket
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val cx = size.width / 2f
                        val cy = size.height / 2f
                        val beamAlpha = 0.55f + 0.35f * pulsePhase
                        if (isHoriz) {
                            drawLine(
                                color = RoyalColors.Cyan.copy(alpha = beamAlpha),
                                start = Offset(size.width * 0.04f, cy),
                                end = Offset(size.width * 0.96f, cy),
                                strokeWidth = (size.height * 0.13f).coerceAtLeast(3f),
                                cap = StrokeCap.Round
                            )
                        } else {
                            drawLine(
                                color = RoyalColors.Cyan.copy(alpha = beamAlpha),
                                start = Offset(cx, size.height * 0.04f),
                                end = Offset(cx, size.height * 0.96f),
                                strokeWidth = (size.width * 0.13f).coerceAtLeast(3f),
                                cap = StrokeCap.Round
                            )
                        }
                    }
                    Image(
                        painter = painterResource(if (isHoriz) R.drawable.sp3d_rocket_h else R.drawable.sp3d_rocket_v),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize(0.95f)
                            .graphicsLayer {
                                if (isHoriz) translationX = thrust * density else translationY = thrust * density
                            }
                    )
                }
            }
            SpecialType.PROPELLER -> {
                // كرة ذهبية بأجنحة/شفرات تدور: تطير إلى الهدف عند التفعيل.
                val bladeColor = pieceAccentColor(piece.type)
                Box(modifier = layerModifier, contentAlignment = Alignment.Center) {
                    Image(
                        painter = painterResource(pieceDrawableRes(piece.type)),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize(0.62f)
                    )
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val cx = size.width / 2f
                        val cy = size.height / 2f
                        val r = size.minDimension * 0.46f
                        rotate(degrees = if (reduceMotion) 0f else rotatePhase * 720f, pivot = Offset(cx, cy)) {
                            for (i in 0 until 2) {
                                rotate(degrees = i * 180f, pivot = Offset(cx, cy)) {
                                    val blade = Path().apply {
                                        moveTo(cx, cy)
                                        quadraticBezierTo(cx + r * 0.55f, cy - r * 0.42f, cx + r, cy - r * 0.05f)
                                        quadraticBezierTo(cx + r * 0.55f, cy + r * 0.12f, cx, cy)
                                        close()
                                    }
                                    drawPath(blade, Color(0xFFFFE08A).copy(alpha = 0.92f))
                                    drawPath(blade, bladeColor.copy(alpha = 0.85f), style = Stroke(width = size.minDimension * 0.03f))
                                }
                            }
                        }
                        drawCircle(Color(0xFFFFD86B), radius = size.minDimension * 0.07f, center = Offset(cx, cy))
                    }
                }
            }
            SpecialType.NONE -> {
                // حركة خاصة بكل قطعة: الدرع يتمايل ويلمع، التاج يقفز ويتلألأ، الورقة الخضراء تهتز كالهلام، الحمراء تنبض كالقلب.
                val m = if (reduceMotion) 0f else 1f
                val sway = when (piece.type) {
                    PieceType.ROYAL_SHIELD -> s1 * 5f
                    PieceType.ROYAL_BANNER -> c1 * 3f
                    PieceType.GOLDEN_CROWN -> s1 * 2f
                    else -> 0f
                } * m
                val sx = when (piece.type) {
                    PieceType.ROYAL_BANNER -> 1f + 0.055f * s1 * m
                    PieceType.ENERGY_FLAME -> 1f + 0.05f * maxOf(0f, sin(perTypePhase * 2f)) * m
                    PieceType.GOLDEN_CROWN -> 1f - 0.02f * c1 * m
                    else -> 1f
                }
                val sy = when (piece.type) {
                    PieceType.ROYAL_BANNER -> 1f - 0.055f * s1 * m
                    PieceType.ENERGY_FLAME -> 1f + 0.05f * maxOf(0f, sin(perTypePhase * 2f)) * m
                    PieceType.GOLDEN_CROWN -> 1f + 0.03f * c1 * m
                    else -> 1f
                }
                val hop = if (piece.type == PieceType.GOLDEN_CROWN) -kotlin.math.abs(s1) * 3f * m else 0f
                Box(modifier = layerModifier, contentAlignment = Alignment.Center) {
                    Image(
                        painter = painterResource(pieceDrawableRes(piece.type)),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                rotationZ = sway
                                scaleX = sx
                                scaleY = sy
                                translationY = hop * density
                            }
                    )
                    if (!reduceMotion) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val w = size.width
                            val h = size.height
                            when (piece.type) {
                                PieceType.ROYAL_SHIELD -> {
                                    // شعاع لمعان يعبر الدرع قطرياً
                                    val x = w * (-0.2f + 1.4f * ((perTypePhase / (2f * PI.toFloat())) % 1f))
                                    drawLine(
                                        brush = Brush.linearGradient(
                                            listOf(Color.Transparent, Color.White.copy(alpha = 0.55f), Color.Transparent),
                                            start = Offset(x - w * 0.12f, h * 0.2f),
                                            end = Offset(x + w * 0.12f, h * 0.5f)
                                        ),
                                        start = Offset(x, h * 0.18f),
                                        end = Offset(x - w * 0.18f, h * 0.78f),
                                        strokeWidth = w * 0.10f
                                    )
                                }
                                PieceType.GOLDEN_CROWN -> {
                                    // نجمة تلألؤ تومض على حافة التاج
                                    val a = maxOf(0f, sin(perTypePhase * 3f))
                                    val c = Offset(w * 0.74f, h * 0.22f)
                                    val r = w * (0.04f + 0.07f * a)
                                    drawLine(Color.White.copy(alpha = a), Offset(c.x - r, c.y), Offset(c.x + r, c.y), strokeWidth = w * 0.02f)
                                    drawLine(Color.White.copy(alpha = a), Offset(c.x, c.y - r), Offset(c.x, c.y + r), strokeWidth = w * 0.02f)
                                }
                                PieceType.ENERGY_FLAME -> {
                                    val a = 0.10f + 0.16f * maxOf(0f, sin(perTypePhase * 2f))
                                    drawCircle(
                                        brush = Brush.radialGradient(
                                            listOf(Color(0xFFFF6A5A).copy(alpha = a), Color.Transparent),
                                            center = Offset(w / 2f, h / 2f),
                                            radius = w * 0.55f
                                        ),
                                        radius = w * 0.55f,
                                        center = Offset(w / 2f, h / 2f)
                                    )
                                }
                                else -> Unit
                            }
                        }
                    }
                }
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
    val pulse: Float
    if (reduceMotion) {
        rot = 0f
        pulse = 0.5f
    } else {
        val transition = rememberInfiniteTransition(label = "portalRot")
        val anim by transition.animateFloat(
            initialValue = 0f,
            targetValue = if (isEntry) 360f else -360f,
            animationSpec = infiniteRepeatable(tween(3800, easing = LinearEasing), RepeatMode.Restart),
            label = "deg"
        )
        val p by transition.animateFloat(
            initialValue = 0.4f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(1100, easing = FastOutSlowInEasing), RepeatMode.Reverse),
            label = "portalPulse"
        )
        rot = anim
        pulse = p
    }

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(
                        (if (isEntry) RoyalColors.Cyan else RoyalColors.Amethyst).copy(alpha = 0.45f * pulse),
                        Color.Transparent
                    )
                ),
                radius = size.minDimension * 0.48f,
                center = center
            )
            rotate(degrees = rot, pivot = center) {
                drawArc(
                    color = if (isEntry) RoyalColors.Cyan else RoyalColors.Amethyst,
                    startAngle = 0f,
                    sweepAngle = 150f,
                    useCenter = false,
                    style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round)
                )
            }
        }
        Image(
            painter = painterResource(R.drawable.obj_portal_arch),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxSize(0.92f)
                .alpha(0.92f)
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
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(RoyalColors.GoldBright.copy(alpha = 0.52f), Color.Transparent)
                ),
                radius = size.minDimension * 0.52f,
                center = center
            )
        }
        Image(
            painter = painterResource(R.drawable.obj_chest_gold),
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
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        when (obstacle) {
            ObstacleType.ICE -> {
                Image(
                    painter = painterResource(R.drawable.obj_obs_ice_cube),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize(0.96f)
                        .alpha(0.76f)
                )
            }
            ObstacleType.CRATE_1 -> {
                Image(
                    painter = painterResource(R.drawable.obj_obs_crate_wood),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize(0.95f)
                )
            }
            ObstacleType.CRATE_2 -> {
                Image(
                    painter = painterResource(R.drawable.obj_obs_crate_steel),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize(0.95f)
                )
            }
            ObstacleType.ROYAL_LOCK -> {
                Image(
                    painter = painterResource(R.drawable.obj_obs_lock_chain),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize(0.92f)
                        .alpha(0.90f)
                )
            }
            ObstacleType.STONE_BARRIER -> {
                Image(
                    painter = painterResource(R.drawable.obj_obs_stone_block),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize(0.96f)
                )
            }
            ObstacleType.MAGICAL_SEAL -> {
                Image(
                    painter = painterResource(R.drawable.obj_sp_magic_wand),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize(0.84f)
                )
            }
            ObstacleType.FIRE_CELL -> {
                Image(
                    painter = painterResource(R.drawable.obj_obs_tnt_barrel),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize(0.88f)
                        .alpha(0.92f)
                )
            }
            ObstacleType.WATER_CELL -> {
                Image(
                    painter = painterResource(R.drawable.obj_potion_blue),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize(0.82f)
                        .alpha(0.88f)
                )
            }
            ObstacleType.MONSTER_BLOCKER -> {
                Image(
                    painter = painterResource(R.drawable.obj_obs_spike_iron),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize(0.95f)
                )
            }
            ObstacleType.MOVING_HAZARD -> {
                Image(
                    painter = painterResource(R.drawable.obj_obs_moss_stone),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize(0.94f)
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
                    painter = painterResource(R.drawable.obj_obs_ice_cube),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
            }
            goal.obstacleKind == ObstacleGoalKind.FIRE -> {
                Image(
                    painter = painterResource(R.drawable.obj_obs_tnt_barrel),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
            }
            goal.obstacleKind == ObstacleGoalKind.SEAL -> {
                Image(
                    painter = painterResource(R.drawable.obj_sp_magic_wand),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
            }
            goal.obstacleKind == ObstacleGoalKind.LOCK -> {
                Image(
                    painter = painterResource(R.drawable.obj_obs_lock_chain),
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
                    painter = painterResource(R.drawable.sp3d_royal_crown),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}
