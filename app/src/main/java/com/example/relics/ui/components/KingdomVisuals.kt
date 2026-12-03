package com.example.relics.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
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
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.relics.i18n.GameStrings
import com.example.relics.model.GraphicsQuality
import com.example.relics.model.NightmareScenario
import com.example.relics.model.VfxEvent
import com.example.relics.model.VfxKind
import com.example.relics.ui.theme.RoyalColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun RoyalAnimatedBackground(
    graphicsQuality: GraphicsQuality,
    modifier: Modifier = Modifier,
    reduceMotion: Boolean = false,
    content: @Composable BoxScope.() -> Unit
) {
    val drift = if (reduceMotion || graphicsQuality == GraphicsQuality.LOW) {
        0.25f
    } else {
        val transition = rememberInfiniteTransition(label = "bgStars")
        val animatedDrift by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(14000, easing = LinearEasing), RepeatMode.Restart),
            label = "drift"
        )
        animatedDrift
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        RoyalColors.NavyDeep,
                        RoyalColors.NavySurface,
                        RoyalColors.NavyDeep
                    )
                )
            )
    ) {
        if (graphicsQuality != GraphicsQuality.LOW) {
            val starCount = if (graphicsQuality == GraphicsQuality.HIGH) 30 else 14
            Canvas(modifier = Modifier.fillMaxSize()) {
                // Soft upper royal nebula glow
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(RoyalColors.Amethyst.copy(alpha = 0.14f), Color.Transparent)
                    ),
                    radius = size.width * 0.65f,
                    center = Offset(size.width * 0.5f, size.height * 0.16f)
                )
                for (i in 0 until starCount) {
                    val px = ((i * 73 % 100) / 100f) * size.width
                    val py = (((i * 41 % 100) / 100f + drift * 0.25f) % 1f) * size.height
                    val radius = (1.5f + (i % 3) * 1.1f).dp.toPx()
                    val alpha = 0.14f + 0.20f * absSin(drift * 6.28f + i)
                    drawCircle(
                        color = if (i % 4 == 0) RoyalColors.Cyan.copy(alpha = alpha) else RoyalColors.GoldBright.copy(alpha = alpha),
                        radius = radius,
                        center = Offset(px, py)
                    )
                }
            }
        }
        content()
    }
}

private fun absSin(radians: Float): Float {
    val s = sin(radians.toDouble()).toFloat()
    return if (s < 0f) -s else s
}

@Composable
fun KingMascotBadge(
    dangerMeter: Float,
    modifier: Modifier = Modifier
) {
    val ringColor = when {
        dangerMeter >= 0.72f -> RoyalColors.Crimson
        dangerMeter >= 0.45f -> RoyalColors.Amber
        else -> RoyalColors.Gold
    }
    Box(
        modifier = modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(RoyalColors.NavyDeep)
            .border(2.dp, ringColor, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(R.drawable.img_king_royal),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
        )
    }
}

@Composable
fun NightmareDangerBanner(
    scenario: NightmareScenario,
    dangerMeter: Float,
    timeLeftSeconds: Int?,
    strings: GameStrings,
    modifier: Modifier = Modifier
) {
    val dangerColor = when {
        dangerMeter >= 0.75f -> RoyalColors.Crimson
        dangerMeter >= 0.45f -> RoyalColors.Amber
        else -> RoyalColors.Emerald
    }
    val shape = RoundedCornerShape(16.dp)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(RoyalColors.CrimsonDeep.copy(alpha = 0.55f))
            .border(1.2.dp, dangerColor.copy(alpha = 0.7f), shape)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        KingMascotBadge(dangerMeter = dangerMeter)
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = strings.nightmareTitle(scenario),
                    style = MaterialTheme.typography.labelLarge,
                    color = RoyalColors.Cream,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                if (timeLeftSeconds != null) {
                    val mins = timeLeftSeconds / 60
                    val secs = timeLeftSeconds % 60
                    Text(
                        text = "%d:%02d".format(mins, secs),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = if (timeLeftSeconds <= 20) RoyalColors.Crimson else RoyalColors.GoldBright
                    )
                }
            }
            Spacer(Modifier.height(4.dp))
            LinearProgressIndicator(
                progress = { dangerMeter.coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = dangerColor,
                trackColor = RoyalColors.NavyDeep
            )
        }
    }
}

private enum class ParticleShape {
    ORB,
    DIAMOND,
    SPLINTER,
    SPARK_RAY
}

private class ParticleSlot {
    var active: Boolean = false
    var bornAtMs: Long = 0L
    var lifeMs: Float = 520f
    var originRow: Float = 0f
    var originCol: Float = 0f
    var velXCells: Float = 0f
    var velYCells: Float = 0f
    var gravityCells: Float = 0f
    var radiusScale: Float = 0.12f
    var color: Color = Color.White
    var shape: ParticleShape = ParticleShape.ORB
}

private class RecycledParticlePool(private val capacity: Int) {
    val slots = Array(capacity) { ParticleSlot() }
    private var cursor = 0
    private val seenEventIds = HashSet<Long>(64)

    fun ingestEvents(events: List<VfxEvent>, quality: GraphicsQuality) {
        val activeBudget = when (quality) {
            GraphicsQuality.LOW -> 24
            GraphicsQuality.MEDIUM -> 56
            GraphicsQuality.HIGH -> capacity
        }
        for (ev in events) {
            if (!seenEventIds.add(ev.id)) continue
            val count = when (ev.kind) {
                VfxKind.BOMB_BLAST -> if (quality == GraphicsQuality.HIGH) 12 else 6
                VfxKind.ARCANE_CROSS, VfxKind.SEAL_SURGE -> if (quality == GraphicsQuality.HIGH) 10 else 6
                VfxKind.ICE_SHATTER, VfxKind.CRATE_BREAK -> if (quality == GraphicsQuality.LOW) 3 else 6
                VfxKind.LIGHTNING_ROW, VfxKind.LIGHTNING_COL -> if (quality == GraphicsQuality.LOW) 3 else 7
                VfxKind.FIRE_EXTINGUISH, VfxKind.PORTAL_WARP -> if (quality == GraphicsQuality.LOW) 2 else 5
                else -> if (quality == GraphicsQuality.LOW) 2 else 5
            }
            val accent = pieceAccentColor(ev.pieceType)
            for (k in 0 until count) {
                val slot = slots[cursor % activeBudget]
                cursor = (cursor + 1) % activeBudget
                val ang = ((k * (360.0 / count)) + (ev.id % 37) * 5.0) * PI / 180.0
                val speed = when (ev.kind) {
                    VfxKind.BOMB_BLAST -> 1.55f + (k % 3) * 0.45f
                    VfxKind.SEAL_SURGE, VfxKind.ARCANE_CROSS -> 1.85f + (k % 2) * 0.55f
                    VfxKind.ICE_SHATTER -> 0.95f + (k % 3) * 0.25f
                    VfxKind.CRATE_BREAK -> 0.85f + (k % 3) * 0.28f
                    VfxKind.FIRE_EXTINGUISH -> 0.75f
                    else -> 0.95f + (k % 2) * 0.35f
                }
                slot.active = true
                slot.bornAtMs = ev.createdAtMs
                slot.lifeMs = when (ev.kind) {
                    VfxKind.BOMB_BLAST, VfxKind.ARCANE_CROSS, VfxKind.SEAL_SURGE -> 650f
                    else -> 500f
                }
                slot.originRow = ev.row + 0.5f
                slot.originCol = ev.col + 0.5f
                slot.velXCells = cos(ang).toFloat() * speed
                slot.velYCells = if (ev.kind == VfxKind.FIRE_EXTINGUISH) {
                    -1.2f - (k % 3) * 0.3f
                } else {
                    sin(ang).toFloat() * speed
                }
                slot.gravityCells = when (ev.kind) {
                    VfxKind.CRATE_BREAK, VfxKind.ICE_SHATTER -> 1.6f
                    VfxKind.SHATTER -> 0.9f
                    else -> 0f
                }
                slot.radiusScale = when (ev.kind) {
                    VfxKind.BOMB_BLAST -> 0.14f
                    VfxKind.ICE_SHATTER, VfxKind.CRATE_BREAK -> 0.13f
                    else -> 0.11f
                }
                slot.shape = when (ev.kind) {
                    VfxKind.ICE_SHATTER -> ParticleShape.DIAMOND
                    VfxKind.CRATE_BREAK -> ParticleShape.SPLINTER
                    VfxKind.ARCANE_CROSS, VfxKind.SEAL_SURGE -> ParticleShape.SPARK_RAY
                    else -> ParticleShape.ORB
                }
                slot.color = when (ev.kind) {
                    VfxKind.BOMB_BLAST -> if (k % 2 == 0) RoyalColors.Amber else RoyalColors.Crimson
                    VfxKind.LIGHTNING_ROW, VfxKind.LIGHTNING_COL -> if (k % 2 == 0) RoyalColors.Cyan else Color.White
                    VfxKind.ARCANE_CROSS -> if (k % 2 == 0) Color(0xFFE7B3FF) else RoyalColors.GoldBright
                    VfxKind.SEAL_SURGE -> listOf(RoyalColors.GoldBright, RoyalColors.Cyan, RoyalColors.Amethyst, RoyalColors.Emerald)[k % 4]
                    VfxKind.ICE_SHATTER -> Color(0xFFD6FAFF)
                    VfxKind.CRATE_BREAK -> RoyalColors.GoldDark
                    VfxKind.FIRE_EXTINGUISH -> RoyalColors.Emerald
                    VfxKind.PORTAL_WARP -> RoyalColors.Amethyst
                    else -> accent
                }
            }
        }
        if (seenEventIds.size > 240) {
            val activeIds = events.map { it.id }.toSet()
            seenEventIds.retainAll(activeIds)
        }
    }
}

@Composable
fun BoardVfxOverlay(
    vfxEvents: List<VfxEvent>,
    rows: Int,
    cols: Int,
    graphicsQuality: GraphicsQuality = GraphicsQuality.HIGH,
    reduceMotion: Boolean = false,
    modifier: Modifier = Modifier
) {
    val textMeasurer = rememberTextMeasurer()
    val pool = remember { RecycledParticlePool(96) }
    var frameNowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(vfxEvents, graphicsQuality, reduceMotion) {
        if (vfxEvents.isEmpty()) return@LaunchedEffect
        if (!reduceMotion) {
            pool.ingestEvents(vfxEvents, graphicsQuality)
        }
        while (true) {
            withFrameMillis {
                frameNowMs = System.currentTimeMillis()
            }
            val latest = vfxEvents.maxOfOrNull { it.createdAtMs } ?: 0L
            if (frameNowMs - latest > 850L) break
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        if (rows <= 0 || cols <= 0) return@Canvas
        val cellW = size.width / cols
        val cellH = size.height / rows

        // 1) Draw primary shockwaves, beams & floating score popups per active VfxEvent
        vfxEvents.forEach { ev ->
            val elapsed = (frameNowMs - ev.createdAtMs).coerceAtLeast(0L)
            if (elapsed > 760L) return@forEach
            val progress = (elapsed / 760f).coerceIn(0f, 1f)
            val alpha = (1f - progress).coerceIn(0f, 1f)
            val cx = (ev.col + 0.5f) * cellW
            val cy = (ev.row + 0.5f) * cellH
            val accent = pieceAccentColor(ev.pieceType)

            when (ev.kind) {
                VfxKind.LIGHTNING_ROW -> {
                    drawLightningRowBeam(cy = cy, width = size.width, cellH = cellH, alpha = alpha, color = RoyalColors.Cyan)
                }
                VfxKind.LIGHTNING_COL -> {
                    drawLightningColBeam(cx = cx, height = size.height, cellW = cellW, alpha = alpha, color = RoyalColors.Cyan)
                }
                VfxKind.ARCANE_CROSS -> {
                    drawLightningRowBeam(cy = cy, width = size.width, cellH = cellH * 1.15f, alpha = alpha, color = Color(0xFFD17BFF))
                    drawLightningColBeam(cx = cx, height = size.height, cellW = cellW * 1.15f, alpha = alpha, color = RoyalColors.GoldBright)
                    drawCircle(
                        color = Color.White.copy(alpha = alpha * 0.72f),
                        radius = cellW * (0.35f + progress * 1.35f),
                        center = Offset(cx, cy),
                        style = Stroke(width = cellW * 0.16f * alpha)
                    )
                }
                VfxKind.BOMB_BLAST -> {
                    drawCircle(
                        color = Color.White.copy(alpha = (1f - progress * 2.2f).coerceIn(0f, 0.85f)),
                        radius = cellW * (0.4f + progress * 1.1f),
                        center = Offset(cx, cy)
                    )
                    drawCircle(
                        color = RoyalColors.Amber.copy(alpha = alpha * 0.78f),
                        radius = cellW * (0.45f + progress * 2.2f),
                        center = Offset(cx, cy),
                        style = Stroke(width = cellW * 0.24f * alpha)
                    )
                    drawCircle(
                        color = RoyalColors.Crimson.copy(alpha = alpha * 0.5f),
                        radius = cellW * (0.28f + progress * 1.5f),
                        center = Offset(cx, cy)
                    )
                }
                VfxKind.SEAL_SURGE -> {
                    val rainbowColors = listOf(RoyalColors.GoldBright, RoyalColors.Cyan, RoyalColors.Amethyst, RoyalColors.Emerald)
                    rainbowColors.forEachIndexed { idx, ringColor ->
                        drawCircle(
                            color = ringColor.copy(alpha = alpha * 0.72f),
                            radius = cellW * (0.32f + progress * (2.5f - idx * 0.35f)),
                            center = Offset(cx, cy),
                            style = Stroke(width = cellW * 0.12f * alpha)
                        )
                    }
                }
                VfxKind.ICE_SHATTER -> {
                    drawCircle(
                        color = Color(0xFFBDF7FF).copy(alpha = alpha * 0.8f),
                        radius = cellW * (0.28f + progress * 0.92f),
                        center = Offset(cx, cy),
                        style = Stroke(width = 3.dp.toPx())
                    )
                }
                VfxKind.CRATE_BREAK -> {
                    drawCircle(
                        color = RoyalColors.GoldDark.copy(alpha = alpha * 0.65f),
                        radius = cellW * (0.24f + progress * 0.82f),
                        center = Offset(cx, cy),
                        style = Stroke(width = 2.5.dp.toPx())
                    )
                }
                VfxKind.FIRE_EXTINGUISH -> {
                    drawCircle(
                        color = RoyalColors.Emerald.copy(alpha = alpha * 0.78f),
                        radius = cellW * (0.25f + progress * 0.95f),
                        center = Offset(cx, cy - progress * cellH * 0.32f),
                        style = Stroke(width = 3.dp.toPx())
                    )
                }
                VfxKind.PORTAL_WARP -> {
                    rotate(degrees = progress * 220f, pivot = Offset(cx, cy)) {
                        drawArc(
                            color = RoyalColors.Cyan.copy(alpha = alpha),
                            startAngle = 0f,
                            sweepAngle = 210f,
                            useCenter = false,
                            topLeft = Offset(cx - cellW * 0.42f, cy - cellH * 0.42f),
                            size = Size(cellW * 0.84f, cellH * 0.84f),
                            style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }
                }
                else -> {
                    drawCircle(
                        color = accent.copy(alpha = alpha * 0.48f),
                        radius = cellW * (0.22f + progress * 0.72f),
                        center = Offset(cx, cy),
                        style = Stroke(width = 2.2.dp.toPx())
                    )
                }
            }

            // Floating outlined score popup
            ev.pointsText?.takeIf { it.isNotBlank() }?.let { txt ->
                val textStyle = TextStyle(
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                val shadowMeasured = textMeasurer.measure(
                    text = txt,
                    style = textStyle.copy(color = RoyalColors.NavyDeep.copy(alpha = alpha * 0.9f))
                )
                val mainMeasured = textMeasurer.measure(
                    text = txt,
                    style = textStyle.copy(color = RoyalColors.GoldBright.copy(alpha = alpha))
                )
                val tx = (cx - mainMeasured.size.width / 2f).coerceIn(4f, (size.width - mainMeasured.size.width - 4f).coerceAtLeast(4f))
                val ty = (cy - cellH * 0.25f - progress * cellH * 0.78f).coerceAtLeast(2f)
                drawText(shadowMeasured, topLeft = Offset(tx + 1.5f, ty + 1.5f))
                drawText(mainMeasured, topLeft = Offset(tx, ty))
            }
        }

        // 2) Draw active particles from recycled pool (zero runtime allocations)
        if (!reduceMotion) {
            for (slot in pool.slots) {
                if (!slot.active) continue
                val elapsed = (frameNowMs - slot.bornAtMs).toFloat()
                if (elapsed < 0f || elapsed > slot.lifeMs) {
                    slot.active = false
                    continue
                }
                val t = (elapsed / slot.lifeMs).coerceIn(0f, 1f)
                val pAlpha = (1f - t).coerceIn(0f, 1f)
                val px = (slot.originCol + slot.velXCells * t) * cellW
                val py = (slot.originRow + slot.velYCells * t + 0.5f * slot.gravityCells * t * t) * cellH
                val rad = (cellW * slot.radiusScale * (1f - t * 0.45f)).coerceAtLeast(1.5f)

                when (slot.shape) {
                    ParticleShape.ORB -> {
                        drawCircle(
                            color = slot.color.copy(alpha = pAlpha),
                            radius = rad,
                            center = Offset(px, py)
                        )
                    }
                    ParticleShape.DIAMOND -> {
                        val p = Path().apply {
                            moveTo(px, py - rad * 1.4f)
                            lineTo(px + rad, py)
                            lineTo(px, py + rad * 1.4f)
                            lineTo(px - rad, py)
                            close()
                        }
                        drawPath(p, color = slot.color.copy(alpha = pAlpha))
                    }
                    ParticleShape.SPLINTER -> {
                        drawRect(
                            color = slot.color.copy(alpha = pAlpha),
                            topLeft = Offset(px - rad * 1.1f, py - rad * 0.5f),
                            size = Size(rad * 2.2f, rad)
                        )
                    }
                    ParticleShape.SPARK_RAY -> {
                        drawLine(
                            color = slot.color.copy(alpha = pAlpha),
                            start = Offset(px - slot.velXCells * cellW * 0.14f, py - slot.velYCells * cellH * 0.14f),
                            end = Offset(px, py),
                            strokeWidth = (rad * 0.85f).coerceAtLeast(1.5f),
                            cap = StrokeCap.Round
                        )
                    }
                }
            }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawLightningRowBeam(
    cy: Float,
    width: Float,
    cellH: Float,
    alpha: Float,
    color: Color
) {
    drawLine(
        color = color.copy(alpha = alpha * 0.58f),
        start = Offset(0f, cy),
        end = Offset(width, cy),
        strokeWidth = cellH * (0.64f * alpha + 0.12f),
        cap = StrokeCap.Round
    )
    val bolt = Path().apply {
        moveTo(0f, cy)
        val segments = 9
        for (i in 1 until segments) {
            val x = width * (i / segments.toFloat())
            val jitter = if (i % 2 == 0) -cellH * 0.18f else cellH * 0.18f
            lineTo(x, cy + jitter * alpha)
        }
        lineTo(width, cy)
    }
    drawPath(bolt, color = Color.White.copy(alpha = alpha), style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round))
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawLightningColBeam(
    cx: Float,
    height: Float,
    cellW: Float,
    alpha: Float,
    color: Color
) {
    drawLine(
        color = color.copy(alpha = alpha * 0.58f),
        start = Offset(cx, 0f),
        end = Offset(cx, height),
        strokeWidth = cellW * (0.64f * alpha + 0.12f),
        cap = StrokeCap.Round
    )
    val bolt = Path().apply {
        moveTo(cx, 0f)
        val segments = 9
        for (i in 1 until segments) {
            val y = height * (i / segments.toFloat())
            val jitter = if (i % 2 == 0) -cellW * 0.18f else cellW * 0.18f
            lineTo(cx + jitter * alpha, y)
        }
        lineTo(cx, height)
    }
    drawPath(bolt, color = Color.White.copy(alpha = alpha), style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round))
}
