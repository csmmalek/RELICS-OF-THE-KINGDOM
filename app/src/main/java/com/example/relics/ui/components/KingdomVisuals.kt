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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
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
            val starCount = if (graphicsQuality == GraphicsQuality.HIGH) 28 else 14
            Canvas(modifier = Modifier.fillMaxSize()) {
                for (i in 0 until starCount) {
                    val px = ((i * 73 % 100) / 100f) * size.width
                    val py = (((i * 41 % 100) / 100f + drift * 0.25f) % 1f) * size.height
                    val radius = (1.5f + (i % 3) * 1.1f).dp.toPx()
                    val alpha = 0.14f + 0.18f * absSin(drift * 6.28f + i)
                    drawCircle(
                        color = RoyalColors.GoldBright.copy(alpha = alpha),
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

@Composable
fun BoardVfxOverlay(
    vfxEvents: List<VfxEvent>,
    rows: Int,
    cols: Int,
    modifier: Modifier = Modifier
) {
    val textMeasurer = rememberTextMeasurer()
    var frameNowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(vfxEvents) {
        if (vfxEvents.isEmpty()) return@LaunchedEffect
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

        vfxEvents.forEach { ev ->
            val elapsed = (frameNowMs - ev.createdAtMs).coerceAtLeast(0L)
            if (elapsed > 720L) return@forEach
            val progress = (elapsed / 720f).coerceIn(0f, 1f)
            val alpha = (1f - progress).coerceIn(0f, 1f)
            val cx = (ev.col + 0.5f) * cellW
            val cy = (ev.row + 0.5f) * cellH
            val accent = pieceAccentColor(ev.pieceType)

            when (ev.kind) {
                VfxKind.LIGHTNING_ROW -> {
                    drawLine(
                        color = RoyalColors.Cyan.copy(alpha = alpha * 0.55f),
                        start = Offset(0f, cy),
                        end = Offset(size.width, cy),
                        strokeWidth = cellH * (0.62f * alpha + 0.12f),
                        cap = StrokeCap.Round
                    )
                    val bolt = Path().apply {
                        moveTo(0f, cy)
                        val segments = 8
                        for (i in 1 until segments) {
                            val x = size.width * (i / segments.toFloat())
                            val jitter = if (i % 2 == 0) -cellH * 0.16f else cellH * 0.16f
                            lineTo(x, cy + jitter * alpha)
                        }
                        lineTo(size.width, cy)
                    }
                    drawPath(bolt, color = Color.White.copy(alpha = alpha), style = Stroke(width = 3.dp.toPx()))
                }
                VfxKind.LIGHTNING_COL -> {
                    drawLine(
                        color = RoyalColors.Cyan.copy(alpha = alpha * 0.55f),
                        start = Offset(cx, 0f),
                        end = Offset(cx, size.height),
                        strokeWidth = cellW * (0.62f * alpha + 0.12f),
                        cap = StrokeCap.Round
                    )
                    val bolt = Path().apply {
                        moveTo(cx, 0f)
                        val segments = 8
                        for (i in 1 until segments) {
                            val y = size.height * (i / segments.toFloat())
                            val jitter = if (i % 2 == 0) -cellW * 0.16f else cellW * 0.16f
                            lineTo(cx + jitter * alpha, y)
                        }
                        lineTo(cx, size.height)
                    }
                    drawPath(bolt, color = Color.White.copy(alpha = alpha), style = Stroke(width = 3.dp.toPx()))
                }
                VfxKind.BOMB_BLAST -> {
                    drawCircle(
                        color = RoyalColors.Amber.copy(alpha = alpha * 0.72f),
                        radius = cellW * (0.45f + progress * 2.15f),
                        center = Offset(cx, cy),
                        style = Stroke(width = cellW * 0.22f * alpha)
                    )
                    drawCircle(
                        color = RoyalColors.Crimson.copy(alpha = alpha * 0.45f),
                        radius = cellW * (0.25f + progress * 1.4f),
                        center = Offset(cx, cy)
                    )
                    for (k in 0 until 8) {
                        val ang = (k * 45.0) * PI / 180.0
                        val dist = cellW * (0.3f + progress * 1.6f)
                        drawCircle(
                            color = RoyalColors.GoldBright.copy(alpha = alpha),
                            radius = (cellW * 0.11f) * alpha,
                            center = Offset(cx + cos(ang).toFloat() * dist, cy + sin(ang).toFloat() * dist)
                        )
                    }
                }
                VfxKind.SEAL_SURGE -> {
                    drawCircle(
                        color = RoyalColors.Amethyst.copy(alpha = alpha * 0.85f),
                        radius = cellW * (0.4f + progress * 2.6f),
                        center = Offset(cx, cy),
                        style = Stroke(width = cellW * 0.16f * alpha)
                    )
                    for (k in 0 until 8) {
                        val ang = (k * 45.0 + progress * 35.0) * PI / 180.0
                        val dist = cellW * (0.4f + progress * 2.2f)
                        drawLine(
                            color = Color(0xFFEBD2FF).copy(alpha = alpha),
                            start = Offset(cx, cy),
                            end = Offset(cx + cos(ang).toFloat() * dist, cy + sin(ang).toFloat() * dist),
                            strokeWidth = 2.5.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    }
                }
                VfxKind.ICE_SHATTER -> {
                    drawCircle(
                        color = RoyalColors.Cyan.copy(alpha = alpha * 0.75f),
                        radius = cellW * (0.3f + progress * 0.85f),
                        center = Offset(cx, cy),
                        style = Stroke(width = 3.dp.toPx())
                    )
                    for (k in 0 until 4) {
                        val ang = (k * 90.0 + 45.0) * PI / 180.0
                        val dist = cellW * (0.22f + progress * 0.7f)
                        drawRect(
                            color = Color(0xFFE0FAFF).copy(alpha = alpha),
                            topLeft = Offset(cx + cos(ang).toFloat() * dist - 4f, cy + sin(ang).toFloat() * dist - 4f),
                            size = androidx.compose.ui.geometry.Size(8f * alpha + 2f, 8f * alpha + 2f)
                        )
                    }
                }
                VfxKind.CRATE_BREAK -> {
                    for (k in 0 until 5) {
                        val ang = (k * 72.0 + 18.0) * PI / 180.0
                        val dist = cellW * (0.2f + progress * 0.78f)
                        drawRect(
                            color = RoyalColors.GoldDark.copy(alpha = alpha),
                            topLeft = Offset(cx + cos(ang).toFloat() * dist - 6f, cy + sin(ang).toFloat() * dist - 3f),
                            size = androidx.compose.ui.geometry.Size(12f * alpha + 3f, 6f * alpha + 2f)
                        )
                    }
                }
                VfxKind.FIRE_EXTINGUISH -> {
                    drawCircle(
                        color = RoyalColors.Emerald.copy(alpha = alpha * 0.75f),
                        radius = cellW * (0.25f + progress * 0.9f),
                        center = Offset(cx, cy - progress * cellH * 0.35f),
                        style = Stroke(width = 3.dp.toPx())
                    )
                }
                VfxKind.PORTAL_WARP -> {
                    drawCircle(
                        color = RoyalColors.Amethyst.copy(alpha = alpha),
                        radius = cellW * (0.5f * (1f - progress) + 0.2f),
                        center = Offset(cx, cy),
                        style = Stroke(width = 3.dp.toPx())
                    )
                }
                else -> {
                    drawCircle(
                        color = accent.copy(alpha = alpha * 0.36f),
                        radius = cellW * (0.22f + progress * 0.65f),
                        center = Offset(cx, cy),
                        style = Stroke(width = 2.dp.toPx())
                    )
                    for (k in 0 until 6) {
                        val angle = (k * 60.0 + progress * 25.0) * PI / 180.0
                        val dist = cellW * (0.18f + progress * 0.85f)
                        val px = cx + cos(angle).toFloat() * dist
                        val py = cy + sin(angle).toFloat() * dist
                        drawCircle(
                            color = accent.copy(alpha = alpha),
                            radius = (cellW * 0.13f) * alpha,
                            center = Offset(px, py)
                        )
                    }
                }
            }

            // Floating compact score popup for combos & clears (non-blocking)
            ev.pointsText?.takeIf { it.isNotBlank() }?.let { txt ->
                val measured = textMeasurer.measure(
                    text = txt,
                    style = TextStyle(
                        color = RoyalColors.GoldBright.copy(alpha = alpha),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                )
                val tx = (cx - measured.size.width / 2f).coerceIn(4f, size.width - measured.size.width - 4f)
                val ty = (cy - cellH * 0.25f - progress * cellH * 0.7f).coerceAtLeast(2f)
                drawText(measured, topLeft = Offset(tx, ty))
            }
        }
    }
}
