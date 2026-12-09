package com.example.relics.ui.components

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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.relics.i18n.GameStrings
import com.example.relics.model.NightmareScenario
import com.example.relics.ui.theme.RoyalColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun RescueArenaCanvas(
    scenario: NightmareScenario,
    dangerMeter: Float,
    rescueProgressFraction: Float,
    timeLeftSeconds: Int?,
    reduceMotion: Boolean,
    strings: GameStrings,
    modifier: Modifier = Modifier
) {
    val phase: Float
    if (reduceMotion) {
        phase = 0.25f
    } else {
        val transition = rememberInfiniteTransition(label = "rescue_arena")
        val anim by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(2600, easing = LinearEasing), RepeatMode.Restart),
            label = "arenaPhase"
        )
        phase = anim
    }

    val safeDanger = dangerMeter.coerceIn(0f, 1f)
    val safeProgress = rescueProgressFraction.coerceIn(0f, 1f)
    val dangerColor = when {
        safeDanger >= 0.75f -> RoyalColors.Crimson
        safeDanger >= 0.45f -> RoyalColors.Amber
        else -> RoyalColors.Emerald
    }
    val kingTrembleX = if (!reduceMotion && safeDanger > 0.55f) {
        (sin(phase * 12f * PI).toFloat() * 2.5f * safeDanger).roundToInt()
    } else 0

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(126.dp)
            .testTag("rescue_arena_${scenario.name.lowercase()}"),
        shape = RoundedCornerShape(18.dp),
        color = RoyalColors.NavyDeep,
        border = BorderStroke(2.dp, dangerColor.copy(alpha = 0.85f)),
        tonalElevation = 6.dp
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Animated Royal-Match Split Chamber Scene
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val chuteW = w * 0.16f
                val chamberW = w - chuteW

                // Chamber backdrop per rescue scenario
                val (bgTop, bgBottom, stoneTrim) = when (scenario) {
                    NightmareScenario.RISING_WATER -> Triple(Color(0xFF0A3949), Color(0xFF0D6C78), Color(0xFF285866))
                    NightmareScenario.BURNING_CASTLE,
                    NightmareScenario.LAVA_ESCAPE -> Triple(Color(0xFF330C12), Color(0xFF7A1D12), Color(0xFF542828))
                    NightmareScenario.DRAGON_ATTACK -> Triple(Color(0xFF1E1336), Color(0xFF421C4D), Color(0xFF3B2C59))
                    NightmareScenario.POISONOUS_TRAP -> Triple(Color(0xFF152E1E), Color(0xFF2A5E2A), Color(0xFF304B36))
                    NightmareScenario.FROZEN_PRISON -> Triple(Color(0xFF0F2B4D), Color(0xFF1F5D8C), Color(0xFF3E6F94))
                    NightmareScenario.FALLING_STONES,
                    NightmareScenario.COLLAPSING_TOWER -> Triple(Color(0xFF23293A), Color(0xFF3A4154), Color(0xFF565E73))
                }

                drawRect(
                    brush = Brush.verticalGradient(listOf(bgTop, bgBottom)),
                    size = Size(chamberW, h)
                )

                // Brick wall background lines
                val rowH = h / 4f
                for (r in 0..3) {
                    val y = r * rowH
                    drawLine(
                        color = stoneTrim.copy(alpha = 0.28f),
                        start = Offset(0f, y),
                        end = Offset(chamberW, y),
                        strokeWidth = 2f
                    )
                }

                // Right-side Drainage / Relief Chute synced with rescueProgressFraction
                drawRect(
                    color = Color(0xFF111827),
                    topLeft = Offset(chamberW, 0f),
                    size = Size(chuteW, h)
                )
                val remainingSealHeight = h * (1f - safeProgress)
                if (remainingSealHeight > 4f) {
                    val pebbleTop = h - remainingSealHeight
                    drawRect(
                        brush = Brush.verticalGradient(listOf(Color(0xFFD5DCE3), Color(0xFF94A3B8))),
                        topLeft = Offset(chamberW + 4f, pebbleTop),
                        size = Size(chuteW - 8f, remainingSealHeight)
                    )
                    // Individual stone pebbles inside chute
                    val rows = (remainingSealHeight / 14f).toInt().coerceAtLeast(1)
                    for (pr in 0 until rows) {
                        for (pc in 0..2) {
                            val px = chamberW + 10f + pc * ((chuteW - 20f) / 2.2f)
                            val py = pebbleTop + 8f + pr * 14f
                            if (py < h - 4f) {
                                drawCircle(
                                    color = if ((pr + pc) % 2 == 0) Color(0xFFE2E8F0) else Color(0xFF64748B),
                                    radius = 5.5f,
                                    center = Offset(px, py)
                                )
                            }
                        }
                    }
                }
                // Stone separator arch between chamber & chute
                drawRect(
                    color = Color(0xFF264D59),
                    topLeft = Offset(chamberW - 6f, 0f),
                    size = Size(10f, h)
                )
                drawLine(
                    color = RoyalColors.Gold.copy(alpha = 0.6f),
                    start = Offset(chamberW - 6f, 0f),
                    end = Offset(chamberW - 6f, h),
                    strokeWidth = 2.5f
                )

                // Scenario-specific interactive hazard animation
                when (scenario) {
                    NightmareScenario.RISING_WATER -> drawSharkAndWaterHazard(
                        chamberW = chamberW,
                        h = h,
                        phase = phase,
                        danger = safeDanger
                    )
                    NightmareScenario.BURNING_CASTLE,
                    NightmareScenario.LAVA_ESCAPE -> drawFireAndLavaHazard(
                        chamberW = chamberW,
                        h = h,
                        phase = phase,
                        danger = safeDanger,
                        progress = safeProgress
                    )
                    NightmareScenario.DRAGON_ATTACK -> drawDragonFlameHazard(
                        chamberW = chamberW,
                        h = h,
                        phase = phase,
                        danger = safeDanger,
                        progress = safeProgress
                    )
                    NightmareScenario.FALLING_STONES,
                    NightmareScenario.COLLAPSING_TOWER -> drawCrusherSpikeHazard(
                        chamberW = chamberW,
                        h = h,
                        phase = phase,
                        danger = safeDanger,
                        progress = safeProgress
                    )
                    NightmareScenario.POISONOUS_TRAP -> drawPoisonMistHazard(
                        chamberW = chamberW,
                        h = h,
                        phase = phase,
                        danger = safeDanger
                    )
                    NightmareScenario.FROZEN_PRISON -> drawIcePrisonHazard(
                        chamberW = chamberW,
                        h = h,
                        phase = phase,
                        danger = safeDanger,
                        progress = safeProgress
                    )
                }

                // Exit rescue gate on right side of chamber
                val gateOpenH = h * (0.18f + safeProgress * 0.45f)
                drawRoundRect(
                    color = Color(0xFF334155),
                    topLeft = Offset(chamberW - 22f, h - gateOpenH),
                    size = Size(16f, gateOpenH),
                    cornerRadius = CornerRadius(6f, 6f)
                )
                if (safeProgress > 0.15f) {
                    drawRoundRect(
                        color = RoyalColors.Emerald.copy(alpha = 0.45f + safeProgress * 0.45f),
                        topLeft = Offset(chamberW - 19f, h - gateOpenH + 4f),
                        size = Size(10f, (gateOpenH - 8f).coerceAtLeast(4f)),
                        cornerRadius = CornerRadius(4f, 4f)
                    )
                }
            }

            // King bracing the escape gate inside the chamber
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 68.dp, bottom = 8.dp)
                    .offset { IntOffset(kingTrembleX, 0) }
                    .size(54.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                        .background(RoyalColors.NavyDeep.copy(alpha = 0.7f))
                        .border(2.2.dp, RoyalColors.GoldBright, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(R.drawable.ext_char_royal_knight),
                        contentDescription = strings.nightmareModeTitle,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                    )
                }
            }

            // Top-Left Scenario Badge + Rescue Progress + Timer
            Column(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(horizontal = 10.dp, vertical = 7.dp)
                    .fillMaxWidth(0.76f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = RoyalColors.NavyDeep.copy(alpha = 0.85f),
                        border = BorderStroke(1.dp, dangerColor)
                    ) {
                        Text(
                            text = strings.nightmareTitle(scenario),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = RoyalColors.Cream,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    if (timeLeftSeconds != null) {
                        val mins = timeLeftSeconds / 60
                        val secs = timeLeftSeconds % 60
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (timeLeftSeconds <= 20) RoyalColors.Crimson else RoyalColors.NavyDeep.copy(alpha = 0.85f),
                            border = BorderStroke(1.dp, RoyalColors.GoldBright.copy(alpha = 0.75f))
                        ) {
                            Text(
                                text = "%d:%02d".format(mins, secs),
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                            )
                        }
                    }
                }

                // Dual thin progress meters: Danger vs Rescue %
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "${(safeProgress * 100).toInt()}%",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = RoyalColors.Emerald
                    )
                    LinearProgressIndicator(
                        progress = { safeProgress },
                        modifier = Modifier
                            .weight(1f)
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = RoyalColors.Emerald,
                        trackColor = RoyalColors.NavyDeep.copy(alpha = 0.85f)
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "${(safeDanger * 100).toInt()}%",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = dangerColor
                    )
                    LinearProgressIndicator(
                        progress = { safeDanger },
                        modifier = Modifier
                            .weight(1f)
                            .height(5.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = dangerColor,
                        trackColor = RoyalColors.NavyDeep.copy(alpha = 0.85f)
                    )
                }
            }
        }
    }
}

private fun DrawScope.drawSharkAndWaterHazard(
    chamberW: Float,
    h: Float,
    phase: Float,
    danger: Float
) {
    val waterTop = h * (0.72f - danger * 0.56f)

    // طبقة الخلفية: تدرج بحري عميق + أشعة ضوء غاطسة (Caustics) متحركة ببطء للأعلى.
    drawRect(
        brush = Brush.verticalGradient(listOf(Color(0xFF0D4F6B), Color(0xFF062C3E))),
        topLeft = Offset(0f, waterTop),
        size = Size(chamberW, h - waterTop)
    )
    val causticRows = 5
    for (row in 0 until causticRows) {
        val rowH = (h - waterTop) / causticRows
        val cy = waterTop + row * rowH + ((phase * 40f + row * 11f) % rowH)
        val sway = sin(phase * 2.0 * PI + row * 1.3).toFloat() * 10f
        drawLine(
            color = Color(0x33BEEFFF),
            start = Offset(sway, cy),
            end = Offset(chamberW * 0.5f + sway, cy + rowH * 0.6f),
            strokeWidth = 5f
        )
        drawLine(
            color = Color(0x22BEEFFF),
            start = Offset(chamberW * 0.45f - sway, cy + rowH * 0.3f),
            end = Offset(chamberW - sway, cy + rowH),
            strokeWidth = 4f
        )
    }

    // الطبقة الخلفية من الأمواج: أزرق مائي شفاف يتحرك يميناً ببطء.
    val backWave = Path().apply {
        moveTo(0f, h)
        lineTo(0f, waterTop)
        val steps = 10
        for (i in 0..steps) {
            val x = chamberW * (i.toFloat() / steps)
            val y = waterTop + sin(phase * 2.0 * PI * 0.4 + i * 0.8 + 10f).toFloat() * 6f
            lineTo(x, y)
        }
        lineTo(chamberW, h)
        close()
    }
    drawPath(path = backWave, color = Color(0x9926D0CE))

    // الطبقة الأمامية: فيروزي ساطع برغوة بيضاء، تتحرك يساراً بسرعة أعلى وتموج متداخل.
    val frontWave = Path().apply {
        moveTo(0f, h)
        lineTo(0f, waterTop + 4f)
        val steps = 10
        for (i in 0..steps) {
            val x = chamberW * (i.toFloat() / steps)
            val y = waterTop + 4f + sin(phase * 2.0 * PI * 0.7 - i * 1.1).toFloat() * 4.5f
            lineTo(x, y)
        }
        lineTo(chamberW, h)
        close()
    }
    drawPath(
        path = frontWave,
        brush = Brush.verticalGradient(listOf(Color(0xE62BE2D6), Color(0xCC0D4F6B)))
    )
    // رغوة بيضاء على قمة الموجة الأمامية.
    val foamSteps = 14
    for (i in 0 until foamSteps) {
        val x = chamberW * (i.toFloat() / foamSteps)
        val y = waterTop + 4f + sin(phase * 2.0 * PI * 0.7 - i * 1.1).toFloat() * 4.5f
        drawCircle(color = Color(0xCCFFFFFF), radius = 2.2f, center = Offset(x, y - 1f))
    }

    // أسماك زخرفية تسبح في الطبقة الوسطى (سلوك سلمي هادئ، لا تتفاعل مع الخطر).
    val fishDepth1 = waterTop + (h - waterTop) * 0.4f
    val fishDepth2 = waterTop + (h - waterTop) * 0.68f
    drawFish(
        cx = chamberW * (0.5f + 0.5f * sin(phase * 2.0 * PI * 0.5).toFloat()),
        cy = fishDepth1 + sin(phase * 2.0 * PI * 1.3).toFloat() * 4f,
        facingRight = cos(phase * 2.0 * PI * 0.5).toFloat() >= 0f,
        bodyColor = Color(0xFFFFA64D),
        scale = 0.85f
    )
    drawFish(
        cx = chamberW * (0.5f - 0.42f * sin(phase * 2.0 * PI * 0.33 + 2f).toFloat()),
        cy = fishDepth2 + sin(phase * 2.0 * PI * 0.9 + 1f).toFloat() * 3f,
        facingRight = cos(phase * 2.0 * PI * 0.33 + 2f).toFloat() < 0f,
        bodyColor = Color(0xFF5ED1E8),
        scale = 0.65f
    )

    // Animated swimming shark approaching from left
    val sx = chamberW * (0.18f + danger * 0.30f) + sin(phase * 2.0 * PI).toFloat() * 10f
    val sy = (waterTop + h * 0.22f).coerceIn(h * 0.38f, h * 0.82f)
    val sharkBody = Path().apply {
        moveTo(sx - 38f, sy - 10f)
        lineTo(sx - 20f, sy)
        lineTo(sx - 38f, sy + 12f)
        lineTo(sx - 18f, sy + 7f)
        cubicTo(sx, sy + 20f, sx + 34f, sy + 16f, sx + 48f, sy + 2f)
        cubicTo(sx + 34f, sy - 16f, sx + 4f, sy - 18f, sx - 18f, sy - 6f)
        close()
    }
    drawPath(sharkBody, color = Color(0xFF7B9EB2))
    // Dorsal fin
    val fin = Path().apply {
        moveTo(sx - 2f, sy - 13f)
        lineTo(sx + 8f, sy - 30f)
        lineTo(sx + 16f, sy - 11f)
        close()
    }
    drawPath(fin, color = Color(0xFF5D7F94))
    // Open jaw + teeth
    drawArc(
        color = Color(0xFF8B1D2C),
        startAngle = -20f,
        sweepAngle = 70f,
        useCenter = true,
        topLeft = Offset(sx + 26f, sy - 6f),
        size = Size(20f, 16f)
    )
    drawCircle(color = Color.White, radius = 3.2f, center = Offset(sx + 30f, sy - 7f))
    drawCircle(color = Color.Black, radius = 1.6f, center = Offset(sx + 31f, sy - 7f))

    // فقاعات صاعدة عشوائياً من القاع، تتلاشى عند اقترابها من السطح.
    for (b in 0..7) {
        val bt = (phase * 0.8f + b * 0.137f) % 1f
        val bx = chamberW * (0.08f + (b * 0.123f) % 0.86f) + sin(phase * 2.0 * PI + b).toFloat() * 4f
        val by = h - bt * (h - waterTop + 16f)
        if (by > waterTop) {
            val fadeNearSurface = ((by - waterTop) / 24f).coerceIn(0f, 1f)
            drawCircle(
                color = Color(0x99BAEFFC).copy(alpha = 0.6f * fadeNearSurface),
                radius = 2.5f + (b % 3) * 1.4f,
                center = Offset(bx, by),
                style = Stroke(width = 1.3f)
            )
        }
    }
}

/** سمكة صغيرة مرسومة إجرائياً: جسم بيضوي + زعنفة ذيل + عين، تتجه يميناً أو يساراً. */
private fun DrawScope.drawFish(cx: Float, cy: Float, facingRight: Boolean, bodyColor: Color, scale: Float) {
    val dir = if (facingRight) 1f else -1f
    val bodyW = 22f * scale
    val bodyH = 11f * scale
    val tail = Path().apply {
        moveTo(cx - dir * bodyW * 0.85f, cy)
        lineTo(cx - dir * bodyW * 1.5f, cy - bodyH * 0.8f)
        lineTo(cx - dir * bodyW * 1.5f, cy + bodyH * 0.8f)
        close()
    }
    drawPath(tail, color = bodyColor.copy(alpha = 0.9f))
    drawOval(
        color = bodyColor,
        topLeft = Offset(cx - bodyW / 2f, cy - bodyH / 2f),
        size = Size(bodyW, bodyH)
    )
    drawCircle(color = Color.White, radius = bodyH * 0.18f, center = Offset(cx + dir * bodyW * 0.28f, cy - bodyH * 0.1f))
    drawCircle(color = Color.Black, radius = bodyH * 0.09f, center = Offset(cx + dir * bodyW * 0.3f, cy - bodyH * 0.1f))
}

private fun DrawScope.drawFireAndLavaHazard(
    chamberW: Float,
    h: Float,
    phase: Float,
    danger: Float,
    progress: Float
) {
    val lavaTop = h * (0.86f - danger * 0.45f * (1f - progress * 0.3f))
    drawRect(
        brush = Brush.verticalGradient(listOf(Color(0xFFFF7B24), Color(0xFFB91C1C))),
        topLeft = Offset(0f, lavaTop),
        size = Size(chamberW, h - lavaTop)
    )
    val flames = 7
    for (i in 0 until flames) {
        val fx = chamberW * (0.06f + i * 0.12f)
        val flicker = sin(phase * 4.0 * PI + i * 1.3).toFloat() * 10f
        val flameH = 26f + danger * 34f + flicker
        val path = Path().apply {
            moveTo(fx - 14f, lavaTop + 4f)
            quadraticTo(fx - 6f, lavaTop - flameH * 0.6f, fx + flicker * 0.2f, lavaTop - flameH)
            quadraticTo(fx + 10f, lavaTop - flameH * 0.5f, fx + 14f, lavaTop + 4f)
            close()
        }
        drawPath(
            path,
            brush = Brush.verticalGradient(listOf(Color(0xFFFFF066), Color(0xFFFF5E1A)))
        )
    }
}

private fun DrawScope.drawDragonFlameHazard(
    chamberW: Float,
    h: Float,
    phase: Float,
    danger: Float,
    progress: Float
) {
    // Dragon silhouette on left breathing fire beam
    val dx = chamberW * 0.14f
    val dy = h * 0.44f + sin(phase * 2.0 * PI).toFloat() * 4f
    val head = Path().apply {
        moveTo(dx - 26f, dy + 16f)
        lineTo(dx - 20f, dy - 18f)
        lineTo(dx + 16f, dy - 22f)
        lineTo(dx + 32f, dy - 4f)
        lineTo(dx + 12f, dy + 14f)
        close()
    }
    drawPath(head, color = Color(0xFF10B981))
    // Glowing amber dragon eye
    drawCircle(color = Color(0xFFFACC15), radius = 4f, center = Offset(dx + 6f, dy - 8f))

    // Fire stream reaching toward chamber center
    val reach = chamberW * (0.34f + danger * 0.42f * (1f - progress * 0.4f))
    val breathPath = Path().apply {
        moveTo(dx + 28f, dy)
        lineTo(reach, dy - 16f - sin(phase * 6.0 * PI).toFloat() * 5f)
        lineTo(reach, dy + 22f + cos(phase * 6.0 * PI).toFloat() * 5f)
        close()
    }
    drawPath(
        breathPath,
        brush = Brush.horizontalGradient(listOf(Color(0xFFFFF066), Color(0xFFFF6B1A), Color(0x33FF1F3D)))
    )
}

private fun DrawScope.drawCrusherSpikeHazard(
    chamberW: Float,
    h: Float,
    phase: Float,
    danger: Float,
    progress: Float
) {
    val dropY = h * (0.18f + danger * 0.48f * (1f - progress * 0.35f)) + sin(phase * 3.0 * PI).toFloat() * 3f
    drawRect(
        brush = Brush.verticalGradient(listOf(Color(0xFF334155), Color(0xFF64748B))),
        topLeft = Offset(12f, 0f),
        size = Size(chamberW - 110f, dropY)
    )
    // Iron spikes along underside of crushing ceiling
    val spikeCount = 6
    val usableW = (chamberW - 118f).coerceAtLeast(40f)
    val sw = usableW / spikeCount
    for (i in 0 until spikeCount) {
        val sx = 14f + i * sw
        val spike = Path().apply {
            moveTo(sx + 2f, dropY)
            lineTo(sx + sw / 2f, dropY + 18f)
            lineTo(sx + sw - 2f, dropY)
            close()
        }
        drawPath(spike, color = Color(0xFFCBD5E1))
    }
}

private fun DrawScope.drawPoisonMistHazard(
    chamberW: Float,
    h: Float,
    phase: Float,
    danger: Float
) {
    val mistHeight = h * (0.28f + danger * 0.5f)
    for (i in 0..5) {
        val rx = chamberW * (0.10f + i * 0.14f) + sin(phase * 2.0 * PI + i).toFloat() * 8f
        val ry = h - mistHeight * (0.4f + (i % 3) * 0.25f)
        drawCircle(
            brush = Brush.radialGradient(listOf(Color(0xAA4ADE80), Color(0x00A855F7))),
            radius = 36f + danger * 18f,
            center = Offset(rx, ry)
        )
    }
}

private fun DrawScope.drawIcePrisonHazard(
    chamberW: Float,
    h: Float,
    phase: Float,
    danger: Float,
    progress: Float
) {
    val wallW = chamberW * (0.16f + danger * 0.40f * (1f - progress * 0.4f))
    drawRect(
        brush = Brush.horizontalGradient(listOf(Color(0xCC7DD3FC), Color(0x4438BDF8))),
        topLeft = Offset(0f, 0f),
        size = Size(wallW, h)
    )
    for (i in 0..4) {
        val iy = h * (0.12f + i * 0.2f)
        val shardLen = 18f + (i % 2) * 10f + sin(phase * 2.0 * PI + i).toFloat() * 3f
        drawLine(
            color = Color(0xFFE0F2FE),
            start = Offset(wallW, iy),
            end = Offset(wallW + shardLen, iy + 6f),
            strokeWidth = 5f,
            cap = StrokeCap.Round
        )
    }
}
