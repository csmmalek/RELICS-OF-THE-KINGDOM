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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.GraphicsQuality
import com.example.model.NightmareScenario
import com.example.model.PieceType
import com.example.model.VfxEvent
import com.example.model.VfxKind
import com.example.ui.theme.EmeraldPlayTop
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
    NIGHTMARE,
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
        else -> R.drawable.img_kingdom_courtyard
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

        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            val topScrim = when (mood) {
                BackgroundMood.VICTORY -> Color(0xFF0D1E4D).copy(alpha = 0.36f)
                BackgroundMood.DEFEAT -> Color(0xFF280D1B).copy(alpha = 0.56f)
                BackgroundMood.NIGHTMARE -> Color(0xFF3A0C16).copy(alpha = 0.56f)
                BackgroundMood.MAP -> RoyalMidnight.copy(alpha = 0.36f)
                BackgroundMood.COURTYARD -> RoyalMidnight.copy(alpha = 0.42f)
            }
            val bottomScrim = when (mood) {
                BackgroundMood.MAP -> RoyalMidnight.copy(alpha = 0.52f)
                BackgroundMood.NIGHTMARE -> Color(0xFF1F070E).copy(alpha = 0.72f)
                else -> RoyalMidnight.copy(alpha = 0.64f)
            }

            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(topScrim, RoyalNavy.copy(alpha = 0.35f), bottomScrim),
                    startY = 0f,
                    endY = h
                )
            )

            val moteCount = when (graphicsQuality) {
                GraphicsQuality.LOW -> 0
                GraphicsQuality.MEDIUM -> 8
                GraphicsQuality.HIGH -> 18
            }
            val moteColor = if (mood == BackgroundMood.NIGHTMARE) Color(0xFFFF7043) else GildedGoldBright
            for (i in 0 until moteCount) {
                val seed = (i * 0.173f) % 1f
                val x = ((seed + sin((drift * 2 * PI + i).toDouble()).toFloat() * 0.04f) * w)
                val y = (((1f - ((drift + seed) % 1f)) * 0.85f + 0.08f) * h)
                val r = 2.5f + (i % 3) * 1.6f
                drawCircle(
                    color = moteColor.copy(alpha = 0.28f + 0.32f * shimmer),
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
            animation = tween(1500, easing = FastOutSlowInEasing),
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
fun NightmareDangerBanner(
    scenario: NightmareScenario,
    scenarioTitle: String,
    dangerLabel: String,
    dangerFraction: Float,
    timeLeftSeconds: Int,
    modifier: Modifier = Modifier
) {
    val accent = when (scenario) {
        NightmareScenario.BURNING_CASTLE, NightmareScenario.LAVA_ESCAPE -> Color(0xFFFF6D00)
        NightmareScenario.RISING_WATER -> Color(0xFF29B6F6)
        NightmareScenario.FROZEN_PRISON -> Color(0xFF81D4FA)
        NightmareScenario.POISONOUS_TRAP -> Color(0xFF66BB6A)
        else -> Color(0xFFE53935)
    }
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFF2B0B14).copy(alpha = 0.94f),
        border = BorderStroke(1.5.dp, accent),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.Warning, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
                    Text(
                        text = "$dangerLabel • $scenarioTitle",
                        color = WarmIvory,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.width(8.dp))
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (timeLeftSeconds <= 20) Color(0xFFC62828) else Color(0xFF451020),
                    border = BorderStroke(1.dp, GildedGoldBright)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Rounded.Timer, contentDescription = null, tint = GildedGoldBright, modifier = Modifier.size(14.dp))
                        Text(
                            text = "${timeLeftSeconds}s",
                            color = WarmIvory,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
            Spacer(Modifier.height(4.dp))
            LinearProgressIndicator(
                progress = { dangerFraction.coerceIn(0f, 1f) },
                color = accent,
                trackColor = Color(0xFF14060A),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .clip(RoundedCornerShape(50))
            )
        }
    }
}

@Composable
fun BoardVfxOverlay(
    vfxEvents: List<VfxEvent>,
    rows: Int,
    cols: Int,
    graphicsQuality: GraphicsQuality,
    modifier: Modifier = Modifier
) {
    if (vfxEvents.isEmpty() || rows <= 0 || cols <= 0) return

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
        val cellW = size.width / cols.toFloat()
        val cellH = size.height / rows.toFloat()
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
                VfxKind.SHATTER, VfxKind.ICE_SHATTER, VfxKind.CRATE_BREAK, VfxKind.FIRE_EXTINGUISH -> {
                    val col = when (ev.kind) {
                        VfxKind.ICE_SHATTER -> Color(0xFFA0E9FF)
                        VfxKind.CRATE_BREAK -> Color(0xFFD69A56)
                        VfxKind.FIRE_EXTINGUISH -> Color(0xFF40C4FF)
                        else -> tint
                    }
                    for (i in 0 until sparkMult) {
                        val angle = (2.0 * PI * i / sparkMult)
                        val dist = cellW * (0.18f + 0.45f * phase)
                        val px = cx + cos(angle).toFloat() * dist
                        val py = cy + sin(angle).toFloat() * dist
                        drawCircle(
                            color = col.copy(alpha = 1f - phase),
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
                    drawLine(WarmIvory, Offset(0f, cy), Offset(size.width, cy), strokeWidth = cellH * 0.12f)
                }
                VfxKind.LIGHTNING_COL -> {
                    drawLine(
                        color = Color(0xFF66E3FF).copy(alpha = 0.9f),
                        start = Offset(cx, 0f),
                        end = Offset(cx, size.height),
                        strokeWidth = cellW * 0.34f * (1f - phase * 0.4f),
                        cap = StrokeCap.Round
                    )
                    drawLine(WarmIvory, Offset(cx, 0f), Offset(cx, size.height), strokeWidth = cellW * 0.12f)
                }
                VfxKind.SEAL_SURGE, VfxKind.PORTAL_WARP -> {
                    val col = if (ev.kind == VfxKind.PORTAL_WARP) Color(0xFF40E0FF) else Color(0xFFD57BFF)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(col.copy(alpha = 0.75f * (1f - phase)), Color.Transparent),
                            center = Offset(cx, cy),
                            radius = cellW * (1.2f + 2.0f * phase)
                        ),
                        radius = cellW * (1.2f + 2.0f * phase),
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
