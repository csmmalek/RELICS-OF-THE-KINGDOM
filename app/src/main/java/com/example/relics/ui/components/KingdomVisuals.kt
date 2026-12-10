package com.example.relics.ui.components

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
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.produceState
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.drawCircle
import androidx.compose.ui.platform.LocalContext
import androidx.compose.animation.Crossfade
import com.example.relics.data.CloudBackgrounds
import com.example.relics.storage.CloudMediaPackManager
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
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
    @androidx.annotation.DrawableRes sceneRes: Int? = null,
    cloudBgIndex: Int? = null,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        RoyalColors.RoyalPurple,
                        RoyalColors.RoyalPurpleDeep,
                        RoyalColors.NavyDeep
                    )
                )
            )
    ) {
        val ctx = LocalContext.current
        val mediaInstalled by CloudMediaPackManager.state.collectAsState()
        val downloadedScene by produceState<ImageBitmap?>(null, mediaInstalled.installed) {
            value = if (mediaInstalled.installed) CloudMediaPackManager.loadBitmap(ctx, "hub/bg_castle.jpg") else null
        }
        Image(
            painter = painterResource(sceneRes ?: R.drawable.bg_home),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        if (cloudBgIndex != null) {
            val ctx = LocalContext.current
            val bmp by produceState<androidx.compose.ui.graphics.ImageBitmap?>(null, cloudBgIndex) {
                value = CloudBackgrounds.load(ctx, cloudBgIndex)?.asImageBitmap()
            }
            Crossfade(targetState = bmp, animationSpec = androidx.compose.animation.core.tween(700), label = "cloudBg") { img ->
                if (img != null) {
                    Image(
                        bitmap = img,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
        if (downloadedScene != null) {
            Image(bitmap = downloadedScene!!, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
        }
        val snowTransition = rememberInfiniteTransition(label = "winterSnow")
        val snowPhase by snowTransition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(18_000, easing = LinearEasing), RepeatMode.Restart),
            label = "snowDrift"
        )
        Canvas(Modifier.fillMaxSize()) {
            val phase = if (reduceMotion) 0f else snowPhase
            for (i in 0 until 34) {
                val seed = i * 73.17f
                val y = ((i / 34f + phase * (0.42f + (i % 4) * 0.09f)) % 1f) * size.height
                val drift = sin(seed + phase * (2f * PI.toFloat())) * (size.width * 0.022f)
                val x = ((seed * 17f + drift) % size.width).coerceAtLeast(0f)
                drawCircle(Color.White.copy(alpha = if (i % 5 == 0) 0.30f else 0.15f), if (i % 5 == 0) 2.1.dp.toPx() else 1.2.dp.toPx(), Offset(x, y))
            }
        }
        if (sceneRes == null && downloadedScene == null && graphicsQuality != GraphicsQuality.LOW) {
            Image(
                painter = painterResource(R.drawable.ext_bg_royal_pattern),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .alpha(if (graphicsQuality == GraphicsQuality.HIGH) 0.55f else 0.35f)
            )
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF062344).copy(alpha = if (sceneRes != null || downloadedScene != null) 0.08f else 0.20f),
                            Color(0xFF061B38).copy(alpha = if (sceneRes != null || downloadedScene != null) 0.35f else 0.44f)
                        )
                    )
                )
        )
        content()
    }
}

@Composable
fun KingMascotBadge(
    dangerMeter: Float,
    modifier: Modifier = Modifier
) {
    val ringColor = when {
        dangerMeter >= 0.72f -> RoyalColors.Crimson
        dangerMeter >= 0.45f -> RoyalColors.Amber
        else -> RoyalColors.GoldBright
    }
    Box(
        modifier = modifier.size(48.dp),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(R.drawable.ext_socket_purple_gold),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxSize()
                .border(1.8.dp, ringColor, CircleShape)
        )
        Image(
            painter = painterResource(R.drawable.ext_char_royal_knight),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .size(34.dp)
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
            .background(RoyalColors.CrimsonDeep.copy(alpha = 0.58f))
            .border(1.4.dp, dangerColor.copy(alpha = 0.75f), shape)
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
    CRYSTAL_SHARD,
    SPLINTER,
    SPARK_RAY,
    GOLD_COIN,
    SMOKE_PUFF
}

private class ParticleSlot {
    var active: Boolean = false
    var bornAtMs: Long = 0L
    var lifeMs: Float = 560f
    var originRow: Float = 0f
    var originCol: Float = 0f
    var velXCells: Float = 0f
    var velYCells: Float = 0f
    var gravityCells: Float = 0f
    var radiusScale: Float = 0.13f
    var rotDeg: Float = 0f
    var rotSpeed: Float = 0f
    var color: Color = Color.White
    var shape: ParticleShape = ParticleShape.ORB
}

private class RecycledParticlePool(private val capacity: Int) {
    val slots = Array(capacity) { ParticleSlot() }
    private var cursor = 0
    private val seenEventIds = HashSet<Long>(80)

    fun ingestEvents(events: List<VfxEvent>, quality: GraphicsQuality) {
        val activeBudget = when (quality) {
            GraphicsQuality.LOW -> 28
            GraphicsQuality.MEDIUM -> 72
            GraphicsQuality.HIGH -> capacity
        }
        for (ev in events) {
            if (!seenEventIds.add(ev.id)) continue
            val count = when (ev.kind) {
                VfxKind.BOMB_BLAST -> if (quality == GraphicsQuality.HIGH) 14 else 7
                VfxKind.ARCANE_CROSS, VfxKind.SEAL_SURGE -> if (quality == GraphicsQuality.HIGH) 12 else 6
                VfxKind.ICE_SHATTER, VfxKind.CRATE_BREAK -> if (quality == GraphicsQuality.LOW) 4 else 8
                VfxKind.LIGHTNING_ROW, VfxKind.LIGHTNING_COL -> if (quality == GraphicsQuality.LOW) 4 else 8
                VfxKind.FIRE_EXTINGUISH, VfxKind.PORTAL_WARP -> if (quality == GraphicsQuality.LOW) 3 else 6
                else -> if (quality == GraphicsQuality.LOW) 3 else 7
            }
            val accent = pieceAccentColor(ev.pieceType)
            val isComboReward = (ev.pointsText?.contains("1") == true || ev.pointsText?.contains("2") == true || ev.pointsText?.contains("5") == true) &&
                ev.kind == VfxKind.SHATTER

            for (k in 0 until count) {
                val slot = slots[cursor % activeBudget]
                cursor = (cursor + 1) % activeBudget
                val ang = ((k * (360.0 / count)) + (ev.id % 37) * 7.0) * PI / 180.0
                val speed = when (ev.kind) {
                    VfxKind.BOMB_BLAST -> 1.75f + (k % 4) * 0.42f
                    VfxKind.SEAL_SURGE, VfxKind.ARCANE_CROSS -> 1.95f + (k % 3) * 0.48f
                    VfxKind.ICE_SHATTER -> 1.15f + (k % 3) * 0.32f
                    VfxKind.CRATE_BREAK -> 1.05f + (k % 3) * 0.34f
                    VfxKind.FIRE_EXTINGUISH -> 0.85f
                    else -> 1.10f + (k % 3) * 0.34f
                }
                slot.active = true
                slot.bornAtMs = ev.createdAtMs
                slot.lifeMs = when (ev.kind) {
                    VfxKind.BOMB_BLAST, VfxKind.ARCANE_CROSS, VfxKind.SEAL_SURGE -> 720f
                    else -> 560f
                }
                slot.originRow = ev.row + 0.5f
                slot.originCol = ev.col + 0.5f
                slot.velXCells = cos(ang).toFloat() * speed
                slot.velYCells = if (ev.kind == VfxKind.FIRE_EXTINGUISH) {
                    -1.35f - (k % 3) * 0.35f
                } else {
                    sin(ang).toFloat() * speed
                }
                slot.gravityCells = when (ev.kind) {
                    VfxKind.CRATE_BREAK, VfxKind.ICE_SHATTER -> 2.1f
                    VfxKind.SHATTER -> if (isComboReward && k % 2 == 0) 2.2f else 1.2f
                    VfxKind.BOMB_BLAST -> 0.55f
                    else -> 0.25f
                }
                slot.rotDeg = (k * 43f) % 360f
                slot.rotSpeed = if (k % 2 == 0) 280f else -240f
                slot.radiusScale = when (ev.kind) {
                    VfxKind.BOMB_BLAST -> if (k % 3 == 0) 0.22f else 0.15f
                    VfxKind.ICE_SHATTER, VfxKind.CRATE_BREAK -> 0.14f
                    else -> 0.13f
                }
                slot.shape = when (ev.kind) {
                    VfxKind.ICE_SHATTER -> ParticleShape.CRYSTAL_SHARD
                    VfxKind.CRATE_BREAK -> ParticleShape.SPLINTER
                    VfxKind.BOMB_BLAST -> if (k % 3 == 0) ParticleShape.SMOKE_PUFF else ParticleShape.SPARK_RAY
                    VfxKind.ARCANE_CROSS, VfxKind.SEAL_SURGE -> ParticleShape.SPARK_RAY
                    VfxKind.LIGHTNING_ROW, VfxKind.LIGHTNING_COL -> ParticleShape.SPARK_RAY
                    VfxKind.SHATTER -> when {
                        isComboReward && k % 3 == 0 -> ParticleShape.GOLD_COIN
                        k % 2 == 0 -> ParticleShape.CRYSTAL_SHARD
                        else -> ParticleShape.SPARK_RAY
                    }
                    else -> ParticleShape.ORB
                }
                slot.color = when (ev.kind) {
                    VfxKind.BOMB_BLAST -> when (k % 3) {
                        0 -> Color(0xFF422820)
                        1 -> Color(0xFFFFA726)
                        else -> Color(0xFFFF3D3D)
                    }
                    VfxKind.LIGHTNING_ROW, VfxKind.LIGHTNING_COL -> if (k % 2 == 0) Color(0xFF4CF4FF) else Color.White
                    VfxKind.ARCANE_CROSS -> if (k % 2 == 0) Color(0xFFE07CFF) else RoyalColors.GoldBright
                    VfxKind.SEAL_SURGE -> listOf(RoyalColors.GoldBright, RoyalColors.Cyan, Color(0xFFC94CFF), RoyalColors.Emerald)[k % 4]
                    VfxKind.ICE_SHATTER -> if (k % 2 == 0) Color(0xFFE0FAFF) else Color(0xFF39C6FF)
                    VfxKind.CRATE_BREAK -> if (k % 2 == 0) Color(0xFFD68D3E) else Color(0xFF9E6B3B)
                    VfxKind.FIRE_EXTINGUISH -> RoyalColors.Emerald
                    VfxKind.PORTAL_WARP -> Color(0xFFC84CFF)
                    VfxKind.SHATTER -> if (slot.shape == ParticleShape.GOLD_COIN) RoyalColors.GoldBright else accent
                    else -> accent
                }
            }
        }
        if (seenEventIds.size > 260) {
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
    val pool = remember { RecycledParticlePool(120) }
    var frameNowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }

    val context = LocalContext.current
    val fxSprites = remember(context) {
        val res = context.resources
        mapOf(
            "exp0" to ImageBitmap.imageResource(res, R.drawable.ext_fx_explosion_0),
            "exp1" to ImageBitmap.imageResource(res, R.drawable.ext_fx_explosion_1),
            "exp2" to ImageBitmap.imageResource(res, R.drawable.ext_fx_explosion_2),
            "flash0" to ImageBitmap.imageResource(res, R.drawable.ext_fx_flash_0),
            "flash1" to ImageBitmap.imageResource(res, R.drawable.ext_fx_flash_1),
            "flash2" to ImageBitmap.imageResource(res, R.drawable.ext_fx_flash_2),
            "ice0" to ImageBitmap.imageResource(res, R.drawable.ext_fx_ice_burst_0),
            "ice1" to ImageBitmap.imageResource(res, R.drawable.ext_fx_ice_burst_1),
            "ice2" to ImageBitmap.imageResource(res, R.drawable.ext_fx_ice_burst_2),
            "puff" to ImageBitmap.imageResource(res, R.drawable.ext_fx_puff)
        )
    }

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
            if (frameNowMs - latest > 900L) break
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        if (rows <= 0 || cols <= 0) return@Canvas
        val cellW = size.width / cols
        val cellH = size.height / rows

        fun DrawScope.drawCenteredSprite(key: String, cx: Float, cy: Float, diameter: Float, alpha: Float) {
            val bmp = fxSprites[key] ?: return
            val d = diameter.toInt().coerceAtLeast(4)
            drawImage(
                image = bmp,
                dstOffset = IntOffset((cx - d / 2f).toInt(), (cy - d / 2f).toInt()),
                dstSize = IntSize(d, d),
                alpha = alpha.coerceIn(0f, 1f)
            )
        }

        vfxEvents.forEach { ev ->
            val elapsed = (frameNowMs - ev.createdAtMs).coerceAtLeast(0L)
            if (elapsed > 800L) return@forEach
            val progress = (elapsed / 800f).coerceIn(0f, 1f)
            val alpha = (1f - progress).coerceIn(0f, 1f)
            val cx = (ev.col + 0.5f) * cellW
            val cy = (ev.row + 0.5f) * cellH
            val accent = pieceAccentColor(ev.pieceType)

            when (ev.kind) {
                VfxKind.LIGHTNING_ROW -> {
                    drawLightningRowBeam(cy = cy, width = size.width, cellH = cellH, alpha = alpha, color = Color(0xFF2CD8FF))
                    val fKey = if (progress < 0.35f) "flash0" else if (progress < 0.7f) "flash1" else "flash2"
                    drawCenteredSprite(fKey, cx, cy, cellW * (1.8f + progress * 1.1f), alpha * 0.85f)
                }
                VfxKind.LIGHTNING_COL -> {
                    drawLightningColBeam(cx = cx, height = size.height, cellW = cellW, alpha = alpha, color = Color(0xFF2CD8FF))
                    val fKey = if (progress < 0.35f) "flash0" else if (progress < 0.7f) "flash1" else "flash2"
                    drawCenteredSprite(fKey, cx, cy, cellW * (1.8f + progress * 1.1f), alpha * 0.85f)
                }
                VfxKind.ARCANE_CROSS -> {
                    drawLightningRowBeam(cy = cy, width = size.width, cellH = cellH * 1.15f, alpha = alpha, color = Color(0xFFCF5EFF))
                    drawLightningColBeam(cx = cx, height = size.height, cellW = cellW * 1.15f, alpha = alpha, color = RoyalColors.GoldBright)
                    drawPurpleVortex(cx = cx, cy = cy, maxR = cellW * 1.5f, progress = progress, alpha = alpha)
                    val fKey = if (progress < 0.35f) "flash1" else "flash2"
                    drawCenteredSprite(fKey, cx, cy, cellW * (2.1f + progress * 1.3f), alpha * 0.9f)
                }
                VfxKind.PROPELLER_FLIGHT -> {
                    val tx = ((ev.targetCol ?: ev.col) + 0.5f) * cellW
                    val ty = ((ev.targetRow ?: ev.row) + 0.5f) * cellH
                    val ft = (elapsed / 460f).coerceIn(0f, 1f)
                    val eased = ft * ft * (3f - 2f * ft)
                    val midX = (cx + tx) * 0.5f + (if (cy > ty) cellW * 1.35f else -cellW * 1.35f)
                    val midY = kotlin.math.min(cy, ty) - cellH * 1.4f
                    val inv = 1f - eased
                    val fx = inv * inv * cx + 2f * inv * eased * midX + eased * eased * tx
                    val fy = inv * inv * cy + 2f * inv * eased * midY + eased * eased * ty

                    // Sparkling trail & glowing golden 4-blade propeller rotor
                    for (trailIdx in 1..4) {
                        val tt = (eased - trailIdx * 0.08f).coerceAtLeast(0f)
                        val tinv = 1f - tt
                        val trx = tinv * tinv * cx + 2f * tinv * tt * midX + tt * tt * tx
                        val tryPos = tinv * tinv * cy + 2f * tinv * tt * midY + tt * tt * ty
                        drawCircle(
                            color = RoyalColors.GoldBright.copy(alpha = (1f - trailIdx * 0.2f) * (1f - ft * 0.5f) * 0.7f),
                            radius = (cellW * 0.20f * (1f - trailIdx * 0.16f)).coerceAtLeast(2f),
                            center = Offset(trx, tryPos)
                        )
                    }
                    val fAlpha = if (ft < 0.92f) 1f else (1f - (ft - 0.92f) / 0.08f).coerceIn(0f, 1f)
                    drawCircle(
                        brush = Brush.radialGradient(
                            listOf(RoyalColors.GoldBright.copy(alpha = fAlpha * 0.75f), Color.Transparent),
                            center = Offset(fx, fy),
                            radius = cellW * 0.78f
                        ),
                        radius = cellW * 0.78f,
                        center = Offset(fx, fy)
                    )
                    rotate(degrees = ft * 1080f, pivot = Offset(fx, fy)) {
                        for (b in 0 until 4) {
                            rotate(degrees = b * 90f, pivot = Offset(fx, fy)) {
                                drawOval(
                                    color = RoyalColors.GoldBright.copy(alpha = fAlpha),
                                    topLeft = Offset(fx - cellW * 0.12f, fy - cellH * 0.56f),
                                    size = Size(cellW * 0.24f, cellH * 0.44f)
                                )
                            }
                        }
                    }
                    drawCircle(color = RoyalColors.Cyan.copy(alpha = fAlpha), radius = cellW * 0.19f, center = Offset(fx, fy))
                    drawCircle(color = Color.White.copy(alpha = fAlpha), radius = cellW * 0.09f, center = Offset(fx, fy))
                }
                VfxKind.BOMB_BLAST -> {
                    drawFireballBlast(cx = cx, cy = cy, cellW = cellW, progress = progress, alpha = alpha)
                    val eKey = when {
                        progress < 0.30f -> "exp0"
                        progress < 0.65f -> "exp1"
                        else -> "exp2"
                    }
                    drawCenteredSprite(eKey, cx, cy, cellW * (2.6f + progress * 1.8f), alpha * 0.95f)
                }
                VfxKind.SEAL_SURGE -> {
                    drawPurpleVortex(cx = cx, cy = cy, maxR = cellW * 2.2f, progress = progress, alpha = alpha)
                    val rainbowColors = listOf(RoyalColors.GoldBright, Color(0xFF2EE8FF), Color(0xFFD55CFF), Color(0xFF39E88A))
                    rainbowColors.forEachIndexed { idx, ringColor ->
                        drawCircle(
                            color = ringColor.copy(alpha = alpha * 0.72f),
                            radius = cellW * (0.35f + progress * (2.6f - idx * 0.35f)),
                            center = Offset(cx, cy),
                            style = Stroke(width = cellW * 0.11f * alpha)
                        )
                    }
                    drawCenteredSprite(if (progress < 0.5f) "flash1" else "flash2", cx, cy, cellW * (2.5f + progress * 1.4f), alpha * 0.85f)
                }
                VfxKind.ICE_SHATTER -> {
                    drawIceCrystalBurst(cx = cx, cy = cy, cellW = cellW, progress = progress, alpha = alpha)
                    val iKey = when {
                        progress < 0.32f -> "ice0"
                        progress < 0.66f -> "ice1"
                        else -> "ice2"
                    }
                    drawCenteredSprite(iKey, cx, cy, cellW * (1.7f + progress * 0.9f), alpha * 0.92f)
                }
                VfxKind.CRATE_BREAK -> {
                    drawCircle(
                        brush = Brush.radialGradient(
                            listOf(Color.Transparent, RoyalColors.GoldBright.copy(alpha = alpha * 0.75f), Color.Transparent),
                            center = Offset(cx, cy),
                            radius = (cellW * (0.4f + progress * 1.15f)).coerceAtLeast(1f)
                        ),
                        radius = cellW * (0.4f + progress * 1.15f),
                        center = Offset(cx, cy)
                    )
                    drawCenteredSprite("puff", cx, cy, cellW * (1.45f + progress * 1.1f), alpha * 0.8f)
                    drawCircle(
                        color = Color(0xFFFFD86B).copy(alpha = alpha * 0.85f),
                        radius = cellW * (0.28f + progress * 0.95f),
                        center = Offset(cx, cy),
                        style = Stroke(width = 3.dp.toPx() * alpha)
                    )
                }
                VfxKind.FIRE_EXTINGUISH -> {
                    drawCircle(
                        color = RoyalColors.Emerald.copy(alpha = alpha * 0.82f),
                        radius = cellW * (0.25f + progress * 0.95f),
                        center = Offset(cx, cy - progress * cellH * 0.32f),
                        style = Stroke(width = 3.dp.toPx())
                    )
                }
                VfxKind.PORTAL_WARP -> {
                    drawPurpleVortex(cx = cx, cy = cy, maxR = cellW * 0.95f, progress = progress, alpha = alpha)
                }
                else -> {
                    drawStarburstFlash(cx = cx, cy = cy, maxR = cellW * (0.32f + progress * 0.85f), color = accent, alpha = alpha)
                    if (progress < 0.55f) {
                        drawCenteredSprite("flash0", cx, cy, cellW * (1.25f + progress * 0.8f), alpha * 0.52f)
                    }
                }
            }

            ev.pointsText?.takeIf { it.isNotBlank() }?.let { txt ->
                val textStyle = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
                val shadowMeasured = textMeasurer.measure(
                    text = txt,
                    style = textStyle.copy(color = RoyalColors.NavyDeep.copy(alpha = alpha * 0.92f))
                )
                val mainMeasured = textMeasurer.measure(
                    text = txt,
                    style = textStyle.copy(color = RoyalColors.GoldBright.copy(alpha = alpha))
                )
                val tx = (cx - mainMeasured.size.width / 2f).coerceIn(4f, (size.width - mainMeasured.size.width - 4f).coerceAtLeast(4f))
                val ty = (cy - cellH * 0.28f - progress * cellH * 0.84f).coerceAtLeast(2f)
                drawText(shadowMeasured, topLeft = Offset(tx + 1.5f, ty + 1.5f))
                drawText(mainMeasured, topLeft = Offset(tx, ty))
            }
        }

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
                val rad = (cellW * slot.radiusScale * (1f - t * 0.4f)).coerceAtLeast(1.6f)
                val curRot = slot.rotDeg + slot.rotSpeed * t

                when (slot.shape) {
                    ParticleShape.ORB -> {
                        drawCircle(
                            color = slot.color.copy(alpha = pAlpha),
                            radius = rad,
                            center = Offset(px, py)
                        )
                    }
                    ParticleShape.SMOKE_PUFF -> {
                        drawCircle(
                            color = slot.color.copy(alpha = pAlpha * 0.55f),
                            radius = rad * (1f + t * 0.8f),
                            center = Offset(px, py)
                        )
                    }
                    ParticleShape.CRYSTAL_SHARD -> {
                        rotate(degrees = curRot, pivot = Offset(px, py)) {
                            val p = Path().apply {
                                moveTo(px, py - rad * 1.5f)
                                lineTo(px + rad * 0.85f, py)
                                lineTo(px, py + rad * 1.5f)
                                lineTo(px - rad * 0.85f, py)
                                close()
                            }
                            drawPath(p, color = slot.color.copy(alpha = pAlpha))
                            drawPath(p, color = Color.White.copy(alpha = pAlpha * 0.7f), style = Stroke(width = 1.dp.toPx()))
                        }
                    }
                    ParticleShape.SPLINTER -> {
                        rotate(degrees = curRot, pivot = Offset(px, py)) {
                            drawRect(
                                color = slot.color.copy(alpha = pAlpha),
                                topLeft = Offset(px - rad * 1.25f, py - rad * 0.45f),
                                size = Size(rad * 2.5f, rad * 0.9f)
                            )
                        }
                    }
                    ParticleShape.SPARK_RAY -> {
                        drawLine(
                            color = slot.color.copy(alpha = pAlpha),
                            start = Offset(px - slot.velXCells * cellW * 0.16f, py - slot.velYCells * cellH * 0.16f),
                            end = Offset(px, py),
                            strokeWidth = (rad * 0.85f).coerceAtLeast(1.6f),
                            cap = StrokeCap.Round
                        )
                    }
                    ParticleShape.GOLD_COIN -> {
                        drawCircle(
                            color = RoyalColors.GoldBright.copy(alpha = pAlpha),
                            radius = rad * 1.15f,
                            center = Offset(px, py)
                        )
                        drawCircle(
                            color = Color(0xFFFFF5B8).copy(alpha = pAlpha),
                            radius = rad * 0.65f,
                            center = Offset(px, py)
                        )
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawStarburstFlash(
    cx: Float,
    cy: Float,
    maxR: Float,
    color: Color,
    alpha: Float
) {
    drawCircle(
        brush = Brush.radialGradient(
            listOf(Color.White.copy(alpha = alpha * 0.9f), color.copy(alpha = alpha * 0.55f), Color.Transparent),
            center = Offset(cx, cy),
            radius = maxR.coerceAtLeast(1f)
        ),
        radius = maxR,
        center = Offset(cx, cy)
    )
    for (i in 0 until 6) {
        val a = (i * 60f) * PI / 180.0
        val r = maxR * (if (i % 2 == 0) 0.95f else 0.65f)
        drawLine(
            color = Color(0xFFFFF6B3).copy(alpha = alpha * 0.85f),
            start = Offset(cx, cy),
            end = Offset(cx + cos(a).toFloat() * r, cy + sin(a).toFloat() * r),
            strokeWidth = 2.2.dp.toPx() * alpha,
            cap = StrokeCap.Round
        )
    }
}

private fun DrawScope.drawFireballBlast(
    cx: Float,
    cy: Float,
    cellW: Float,
    progress: Float,
    alpha: Float
) {
    drawCircle(
        brush = Brush.radialGradient(
            listOf(
                Color.White.copy(alpha = (1f - progress * 1.8f).coerceIn(0f, 0.9f)),
                Color(0xFFFFD54F).copy(alpha = alpha * 0.82f),
                Color(0xFFFF5722).copy(alpha = alpha * 0.65f),
                Color.Transparent
            ),
            center = Offset(cx, cy),
            radius = (cellW * (0.5f + progress * 2.2f)).coerceAtLeast(1f)
        ),
        radius = cellW * (0.5f + progress * 2.2f),
        center = Offset(cx, cy)
    )
    drawCircle(
        color = Color(0xFFFFC107).copy(alpha = alpha * 0.85f),
        radius = cellW * (0.45f + progress * 2.4f),
        center = Offset(cx, cy),
        style = Stroke(width = (cellW * 0.22f * alpha).coerceAtLeast(1.5f))
    )
    for (i in 0 until 5) {
        val a = (i * 72f + progress * 40f) * PI / 180.0
        val dist = cellW * (0.35f + progress * 0.95f)
        drawCircle(
            color = Color(0xFFFF4B2B).copy(alpha = alpha * 0.55f),
            radius = cellW * (0.35f + progress * 0.25f),
            center = Offset(cx + cos(a).toFloat() * dist, cy + sin(a).toFloat() * dist)
        )
    }
}

private fun DrawScope.drawPurpleVortex(
    cx: Float,
    cy: Float,
    maxR: Float,
    progress: Float,
    alpha: Float
) {
    val curR = (maxR * (0.32f + progress * 0.72f)).coerceAtLeast(2f)
    drawCircle(
        brush = Brush.radialGradient(
            listOf(Color(0xFFE78CFF).copy(alpha = alpha * 0.65f), Color(0xFF7014CC).copy(alpha = alpha * 0.45f), Color.Transparent),
            center = Offset(cx, cy),
            radius = curR
        ),
        radius = curR,
        center = Offset(cx, cy)
    )
    rotate(degrees = progress * 340f, pivot = Offset(cx, cy)) {
        for (i in 0 until 3) {
            drawArc(
                color = if (i % 2 == 0) Color(0xFFE48BFF).copy(alpha = alpha * 0.9f) else RoyalColors.GoldBright.copy(alpha = alpha * 0.85f),
                startAngle = i * 120f,
                sweepAngle = 82f,
                useCenter = false,
                topLeft = Offset(cx - curR * 0.78f, cy - curR * 0.78f),
                size = Size(curR * 1.56f, curR * 1.56f),
                style = Stroke(width = (3.5.dp.toPx() * alpha).coerceAtLeast(1.2f), cap = StrokeCap.Round)
            )
        }
    }
}

private fun DrawScope.drawIceCrystalBurst(
    cx: Float,
    cy: Float,
    cellW: Float,
    progress: Float,
    alpha: Float
) {
    drawCircle(
        brush = Brush.radialGradient(
            listOf(Color.White.copy(alpha = alpha * 0.85f), Color(0xFF42D6FF).copy(alpha = alpha * 0.5f), Color.Transparent),
            center = Offset(cx, cy),
            radius = (cellW * (0.4f + progress * 1.15f)).coerceAtLeast(1f)
        ),
        radius = cellW * (0.4f + progress * 1.15f),
        center = Offset(cx, cy)
    )
    for (i in 0 until 6) {
        val ang = (i * 60f) * PI / 180.0
        val inner = cellW * (0.15f + progress * 0.35f)
        val outer = cellW * (0.45f + progress * 0.95f)
        drawLine(
            color = Color(0xFFC4F8FF).copy(alpha = alpha * 0.95f),
            start = Offset(cx + cos(ang).toFloat() * inner, cy + sin(ang).toFloat() * inner),
            end = Offset(cx + cos(ang).toFloat() * outer, cy + sin(ang).toFloat() * outer),
            strokeWidth = (3.4.dp.toPx() * alpha).coerceAtLeast(1.2f),
            cap = StrokeCap.Round
        )
    }
    drawCircle(
        color = Color(0xFFBDF7FF).copy(alpha = alpha * 0.85f),
        radius = cellW * (0.28f + progress * 0.95f),
        center = Offset(cx, cy),
        style = Stroke(width = 2.8.dp.toPx())
    )
}

private fun DrawScope.drawLightningRowBeam(
    cy: Float,
    width: Float,
    cellH: Float,
    alpha: Float,
    color: Color
) {
    drawLine(
        color = color.copy(alpha = alpha * 0.65f),
        start = Offset(0f, cy),
        end = Offset(width, cy),
        strokeWidth = cellH * (0.68f * alpha + 0.14f),
        cap = StrokeCap.Round
    )
    val bolt = Path().apply {
        moveTo(0f, cy)
        val segments = 11
        for (i in 1 until segments) {
            val x = width * (i / segments.toFloat())
            val jitter = if (i % 2 == 0) -cellH * 0.24f else cellH * 0.24f
            lineTo(x, cy + jitter * alpha)
        }
        lineTo(width, cy)
    }
    drawPath(bolt, color = Color(0xFF9DF8FF).copy(alpha = alpha * 0.9f), style = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round))
    drawPath(bolt, color = Color.White.copy(alpha = alpha), style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round))
}

private fun DrawScope.drawLightningColBeam(
    cx: Float,
    height: Float,
    cellW: Float,
    alpha: Float,
    color: Color
) {
    drawLine(
        color = color.copy(alpha = alpha * 0.65f),
        start = Offset(cx, 0f),
        end = Offset(cx, height),
        strokeWidth = cellW * (0.68f * alpha + 0.14f),
        cap = StrokeCap.Round
    )
    val bolt = Path().apply {
        moveTo(cx, 0f)
        val segments = 11
        for (i in 1 until segments) {
            val y = height * (i / segments.toFloat())
            val jitter = if (i % 2 == 0) -cellW * 0.24f else cellW * 0.24f
            lineTo(cx + jitter * alpha, y)
        }
        lineTo(cx, height)
    }
    drawPath(bolt, color = Color(0xFF9DF8FF).copy(alpha = alpha * 0.9f), style = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round))
    drawPath(bolt, color = Color.White.copy(alpha = alpha), style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round))
}


/** خلفية اللعب: تتبدّل كل 10 مراحل بين 6 مشاهد. */
@androidx.annotation.DrawableRes
fun levelSceneRes(levelNumber: Int): Int = when (((levelNumber - 1).coerceAtLeast(0) / 10) % 6) {
    0 -> R.drawable.bg_scene_0
    1 -> R.drawable.bg_scene_1
    2 -> R.drawable.bg_scene_2
    3 -> R.drawable.bg_scene_3
    4 -> R.drawable.bg_scene_4
    else -> R.drawable.bg_scene_5
}
