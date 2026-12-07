package com.example.relics.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.filled.ZoomOut
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.relics.data.LevelCatalog
import com.example.relics.data.MetaCatalog
import com.example.relics.model.GameLanguage
import com.example.relics.model.LevelDefinition
import com.example.relics.model.ObstacleType
import com.example.relics.ui.components.GoalBadgeIcon
import com.example.relics.ui.components.RoyalAnimatedBackground
import com.example.relics.ui.components.RoyalButton
import com.example.relics.ui.components.RoyalButtonTone
import com.example.relics.ui.components.RoyalCircleIconButton
import com.example.relics.ui.components.RoyalDialogHeader
import com.example.relics.ui.components.RoyalPanel
import com.example.relics.ui.components.StarRatingRow
import com.example.relics.ui.theme.RoyalColors
import com.example.relics.viewmodel.GameViewModel
import kotlin.math.sin

private data class BiomePalette(
    val titleAr: String,
    val titleEn: String,
    val skyTop: Color,
    val skyBottom: Color,
    val castleColor: Color,
    val riverColor: Color,
    val accentColor: Color
)

private fun biomeForChapter(chapter: Int): BiomePalette = when (((chapter - 1) % 7)) {
    0 -> BiomePalette(
        titleAr = "سهول القصر",
        titleEn = "Courtyard Plains",
        skyTop = Color(0xFF132A4A),
        skyBottom = Color(0xFF1F4E5F),
        castleColor = Color(0xFF28436A),
        riverColor = Color(0xFF28A4C9),
        accentColor = RoyalColors.GoldBright
    )
    1 -> BiomePalette(
        titleAr = "الغابات المسحورة",
        titleEn = "Enchanted Forests",
        skyTop = Color(0xFF0E2F2B),
        skyBottom = Color(0xFF1A5745),
        castleColor = Color(0xFF1E4C3E),
        riverColor = Color(0xFF3FD59B),
        accentColor = RoyalColors.Emerald
    )
    2 -> BiomePalette(
        titleAr = "مملكة الصقيع",
        titleEn = "Frost Kingdom",
        skyTop = Color(0xFF0F2547),
        skyBottom = Color(0xFF20548A),
        castleColor = Color(0xFF2C669E),
        riverColor = Color(0xFF7AE8FF),
        accentColor = RoyalColors.Cyan
    )
    3 -> BiomePalette(
        titleAr = "الصحراء البلورية",
        titleEn = "Crystal Desert",
        skyTop = Color(0xFF3E2417),
        skyBottom = Color(0xFF72441E),
        castleColor = Color(0xFF5D381B),
        riverColor = Color(0xFFF5B642),
        accentColor = RoyalColors.Amber
    )
    4 -> BiomePalette(
        titleAr = "الحمم البركانية",
        titleEn = "Volcanic Forge",
        skyTop = Color(0xFF340F17),
        skyBottom = Color(0xFF681C18),
        castleColor = Color(0xFF4B1416),
        riverColor = Color(0xFFFF682B),
        accentColor = RoyalColors.Crimson
    )
    5 -> BiomePalette(
        titleAr = "قلعة الظلال",
        titleEn = "Shadow Citadel",
        skyTop = Color(0xFF1B1136),
        skyBottom = Color(0xFF351D61),
        castleColor = Color(0xFF2A194E),
        riverColor = Color(0xFF9F6CFF),
        accentColor = RoyalColors.Amethyst
    )
    else -> BiomePalette(
        titleAr = "السماء السماوية",
        titleEn = "Celestial Secret",
        skyTop = Color(0xFF181E4C),
        skyBottom = Color(0xFF2E3B82),
        castleColor = Color(0xFF3A4896),
        riverColor = Color(0xFF8BE8FF),
        accentColor = RoyalColors.GoldBright
    )
}

@Composable
fun LevelMapScreen(vm: GameViewModel) {
    BackHandler { vm.navigateToMainMenuDirect() }

    val profile by vm.profile.collectAsStateWithLifecycle()
    val settings by vm.settings.collectAsStateWithLifecycle()
    val strings by vm.strings.collectAsStateWithLifecycle()
    val user by vm.currentUser.collectAsStateWithLifecycle()
    val effectiveConfig by vm.effectiveConfig.collectAsStateWithLifecycle()
    val previewLevel by vm.levelPreviewTarget.collectAsStateWithLifecycle()
    val overlaySnapshot by vm.levelOverlaySnapshot.collectAsStateWithLifecycle()

    val isAr = settings.language == GameLanguage.AR
    val customNumbers = remember(overlaySnapshot.customLevels) {
        overlaySnapshot.customLevels.map { it.number }.toSet()
    }
    val customLevelSpecs = remember(overlaySnapshot.customLevels) {
        overlaySnapshot.customLevels.associateBy { it.number }
    }

    val totalChapters = LevelCatalog.getTotalChaptersCount()
    val defaultChapter = LevelCatalog.dynamicChapterForLevel(profile.highestUnlockedLevel)
    var selectedChapter by rememberSaveable { mutableIntStateOf(defaultChapter.coerceIn(1, totalChapters)) }
    val chapterLevels = LevelCatalog.levelCatalog.filter { it.chapter == selectedChapter }
    val biome = remember(selectedChapter) { biomeForChapter(selectedChapter) }
    val chapterStars = chapterLevels.sumOf { profile.levelStars[it.number] ?: 0 }
    val chapterMaxStars = chapterLevels.size * 3

    var mapZoom by remember { mutableFloatStateOf(1f) }
    var panX by remember { mutableFloatStateOf(0f) }

    RoyalAnimatedBackground(
        graphicsQuality = settings.graphicsQuality,
        reduceMotion = settings.reduceMotion
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(R.drawable.ext_bg_fantasy_sky),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .alpha(0.24f)
            )

            // Procedural 2.5D Parallax Biome Backdrop
            BiomeWorldBackdropCanvas(
                biome = biome,
                reduceMotion = settings.reduceMotion,
                panX = panX,
                modifier = Modifier.fillMaxSize()
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column(modifier = Modifier.widthIn(max = 780.dp)) {
                    // Header + Zoom Controls
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RoyalCircleIconButton(
                            icon = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = strings.backButton,
                            onClick = { vm.navigateToMainMenuDirect() },
                            testTag = "map_back_button"
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${strings.levelMapTitle} • ${if (isAr) biome.titleAr else biome.titleEn}",
                                style = MaterialTheme.typography.titleLarge,
                                color = RoyalColors.Cream,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "★ ${profile.totalStars} ($chapterStars/$chapterMaxStars) • ${strings.levelPrefix(profile.highestUnlockedLevel)}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = biome.accentColor
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            RoyalCircleIconButton(
                                icon = Icons.Filled.ZoomOut,
                                contentDescription = if (isAr) "تصغير" else "Zoom Out",
                                onClick = { mapZoom = (mapZoom - 0.12f).coerceIn(0.85f, 1.35f) },
                                size = 48.dp,
                                testTag = "map_zoom_out"
                            )
                            RoyalCircleIconButton(
                                icon = Icons.Filled.CenterFocusStrong,
                                contentDescription = if (isAr) "إعادة التمركز" else "Reset View",
                                onClick = {
                                    mapZoom = 1f
                                    panX = 0f
                                    selectedChapter = LevelCatalog.dynamicChapterForLevel(profile.highestUnlockedLevel)
                                },
                                size = 48.dp,
                                testTag = "map_zoom_reset"
                            )
                            RoyalCircleIconButton(
                                icon = Icons.Filled.ZoomIn,
                                contentDescription = if (isAr) "تكبير" else "Zoom In",
                                onClick = { mapZoom = (mapZoom + 0.12f).coerceIn(0.85f, 1.35f) },
                                size = 48.dp,
                                testTag = "map_zoom_in"
                            )
                        }
                    }

                    // Biome / Chapter Jump Rail
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items((1..totalChapters).toList()) { ch ->
                            val chBiome = biomeForChapter(ch)
                            val customName = LevelCatalog.getRemoteChapterCustomName(ch, settings.language)
                            val label = customName ?: strings.chapterNames.getOrNull(ch - 1) ?: "${if (isAr) "فصل" else "Realm"} $ch"
                            val selected = ch == selectedChapter
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    vm.playUiClick()
                                    selectedChapter = ch
                                    panX = 0f
                                },
                                label = {
                                    Text(
                                        text = "$ch. $label",
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("chapter_chip_$ch"),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = chBiome.accentColor,
                                    selectedLabelColor = RoyalColors.NavyDeep,
                                    containerColor = RoyalColors.NavyCard.copy(alpha = 0.9f),
                                    labelColor = RoyalColors.CreamMuted
                                )
                            )
                        }
                    }

                    Spacer(Modifier.height(8.dp))

                    // Interactive Pan/Zoom Winding Path Container
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .pointerInput(Unit) {
                                detectTransformGestures { _, pan, zoom, _ ->
                                    mapZoom = (mapZoom * zoom).coerceIn(0.85f, 1.35f)
                                    panX = (panX + pan.x).coerceIn(-90f, 90f)
                                }
                            }
                    ) {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    scaleX = mapZoom
                                    scaleY = mapZoom
                                    translationX = panX
                                },
                            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            itemsIndexed(chapterLevels, key = { _, lvl -> lvl.number }) { index, level ->
                                val isUnlocked = level.number <= profile.highestUnlockedLevel
                                val guestLocked = user == null && level.number > effectiveConfig.guestMaxLevel
                                val stars = profile.levelStars[level.number] ?: 0
                                val isCustomOrPack = level.number in customNumbers
                                val packId = customLevelSpecs[level.number]?.sourcePackId
                                val milestone = MetaCatalog.milestoneRewards.firstOrNull { it.level == level.number }
                                val milestoneClaimed = level.number in profile.claimedMilestoneLevels

                                val anchorFraction: (Int) -> Float = { i ->
                                    when (i % 4) {
                                        0 -> 0.34f
                                        1 -> 0.50f
                                        2 -> 0.66f
                                        else -> 0.50f
                                    }
                                }
                                val curFrac = anchorFraction(index)
                                val hasNext = index < chapterLevels.lastIndex
                                val nextFrac = if (hasNext) anchorFraction(index + 1) else curFrac
                                val segmentCleared = level.number < profile.highestUnlockedLevel

                                val staggerPadding = when (index % 4) {
                                    0 -> PaddingValues(end = 44.dp)
                                    1 -> PaddingValues(start = 22.dp, end = 22.dp)
                                    2 -> PaddingValues(start = 44.dp)
                                    else -> PaddingValues(start = 22.dp, end = 22.dp)
                                }

                                Box(
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    if (hasNext) {
                                        Canvas(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(106.dp)
                                                .align(Alignment.BottomCenter)
                                        ) {
                                            val startX = size.width * curFrac
                                            val endX = size.width * nextFrac
                                            val startY = 26.dp.toPx()
                                            val endY = size.height + 14.dp.toPx()
                                            val ctrlY = (startY + endY) * 0.5f
                                            val roadPath = Path().apply {
                                                moveTo(startX, startY)
                                                cubicTo(startX, ctrlY, endX, ctrlY, endX, endY)
                                            }
                                            // Outer cobblestone earth border
                                            drawPath(
                                                path = roadPath,
                                                color = Color(0xFF473628),
                                                style = Stroke(width = 22.dp.toPx(), cap = androidx.compose.ui.graphics.StrokeCap.Round)
                                            )
                                            // Cobblestone road body (warm stone or golden lit when cleared)
                                            drawPath(
                                                path = roadPath,
                                                color = if (segmentCleared) Color(0xFFD9B675) else Color(0xFF8B847A),
                                                style = Stroke(width = 15.dp.toPx(), cap = androidx.compose.ui.graphics.StrokeCap.Round)
                                            )
                                            // Dashed stone paver center joints
                                            drawPath(
                                                path = roadPath,
                                                color = if (segmentCleared) RoyalColors.GoldBright else Color(0xFFCBC4BA),
                                                style = Stroke(
                                                    width = 4.dp.toPx(),
                                                    cap = androidx.compose.ui.graphics.StrokeCap.Round,
                                                    pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(12f, 14f), 0f)
                                                )
                                            )
                                        }
                                    }

                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(staggerPadding),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        LevelNodeCard(
                                            level = level,
                                            levelName = strings.levelName(level.number),
                                            isUnlocked = isUnlocked && !guestLocked,
                                            guestLocked = guestLocked,
                                            stars = stars,
                                            isCurrentTarget = level.number == profile.highestUnlockedLevel,
                                            isCustom = isCustomOrPack,
                                            customPackLabel = if (packId != null) {
                                                if (isAr) "حزمة مخصصة" else "Pack"
                                            } else if (isCustomOrPack) {
                                                if (isAr) "مرحلة مخصصة" else "Custom"
                                            } else null,
                                            reduceMotion = settings.reduceMotion,
                                            bossBadge = strings.bossStageBadge,
                                            treasureBadge = strings.treasureRushBadge,
                                            nightmareBadge = strings.nightmareModeTitle,
                                            lockReason = when {
                                                guestLocked -> if (isAr) "يتطلب تسجيل الدخول لفتح المراحل فوق ${effectiveConfig.guestMaxLevel}" else "Sign-in required above Lv.${effectiveConfig.guestMaxLevel}"
                                                !isUnlocked -> if (isAr) "أكمل المرحلة ${level.number - 1} أولاً" else "Clear Lv.${level.number - 1} first"
                                                else -> null
                                            },
                                            onClick = { vm.previewLevel(level) }
                                        )

                                        if (milestone != null) {
                                            Surface(
                                                onClick = { vm.openMilestoneVault() },
                                                modifier = Modifier.fillMaxWidth().testTag("map_milestone_${milestone.level}"),
                                                shape = RoundedCornerShape(12.dp),
                                                color = if (milestoneClaimed) RoyalColors.NavySurface.copy(alpha = 0.7f) else RoyalColors.Gold.copy(alpha = 0.16f),
                                                border = BorderStroke(1.dp, RoyalColors.Gold.copy(alpha = 0.55f))
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Image(
                                                        painter = painterResource(if (milestoneClaimed) R.drawable.ext_chest_opened else R.drawable.ext_chest_closed),
                                                        contentDescription = null,
                                                        contentScale = ContentScale.Fit,
                                                        modifier = Modifier.size(22.dp)
                                                    )
                                                    Spacer(Modifier.width(8.dp))
                                                    Text(
                                                        text = if (isAr) milestone.titleAr else milestone.titleEn,
                                                        style = MaterialTheme.typography.labelLarge,
                                                        color = RoyalColors.GoldBright,
                                                        modifier = Modifier.weight(1f)
                                                    )
                                                    Text(
                                                        text = if (milestoneClaimed) strings.claimed else "+${milestone.coins}",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = if (milestoneClaimed) RoyalColors.Emerald else RoyalColors.Cream
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    previewLevel?.let { level ->
        LevelPreviewDialog(
            level = level,
            bestScore = profile.levelBestScores[level.number] ?: 0,
            stars = profile.levelStars[level.number] ?: 0,
            isCustom = level.number in customNumbers,
            isAr = isAr,
            strings = strings,
            onDismiss = { vm.dismissLevelPreview() },
            onPlay = { vm.startLevel(level.number) }
        )
    }
}

@Composable
private fun BiomeWorldBackdropCanvas(
    biome: BiomePalette,
    reduceMotion: Boolean,
    panX: Float,
    modifier: Modifier = Modifier
) {
    val phase: Float
    if (reduceMotion) {
        phase = 0.25f
    } else {
        val transition = rememberInfiniteTransition(label = "map_biome")
        val anim by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(14000, easing = LinearEasing), RepeatMode.Restart),
            label = "biomePhase"
        )
        phase = anim
    }

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        drawRect(
            brush = Brush.verticalGradient(
                listOf(
                    biome.skyTop.copy(alpha = 0.85f),
                    biome.skyBottom.copy(alpha = 0.65f),
                    RoyalColors.NavyDeep.copy(alpha = 0.94f)
                )
            )
        )

        // Distant Castle & Tower Silhouettes (parallax shifted)
        val cx = w * 0.72f + panX * 0.25f
        val baseTop = h * 0.28f
        val castlePath = Path().apply {
            moveTo(cx - w * 0.22f, h)
            lineTo(cx - w * 0.22f, baseTop + 45f)
            lineTo(cx - w * 0.14f, baseTop + 45f)
            lineTo(cx - w * 0.14f, baseTop - 30f)
            lineTo(cx - w * 0.08f, baseTop - 85f)
            lineTo(cx - w * 0.02f, baseTop - 30f)
            lineTo(cx + w * 0.02f, baseTop + 20f)
            lineTo(cx + w * 0.06f, baseTop - 55f)
            lineTo(cx + w * 0.11f, baseTop - 110f)
            lineTo(cx + w * 0.16f, baseTop - 55f)
            lineTo(cx + w * 0.24f, baseTop + 35f)
            lineTo(cx + w * 0.24f, h)
            close()
        }
        drawPath(castlePath, color = biome.castleColor.copy(alpha = 0.45f))

        // Winding shimmering river & stone bridge band
        val riverPath = Path().apply {
            moveTo(0f, h * 0.52f)
            cubicTo(w * 0.35f, h * 0.44f, w * 0.65f, h * 0.64f, w, h * 0.54f)
            lineTo(w, h * 0.62f)
            cubicTo(w * 0.65f, h * 0.72f, w * 0.35f, h * 0.52f, 0f, h * 0.60f)
            close()
        }
        drawPath(riverPath, color = biome.riverColor.copy(alpha = 0.24f))

        // Drifting clouds
        for (i in 0 until 4) {
            val t = (phase + i * 0.25f) % 1f
            val cloudX = t * (w + 220f) - 110f + panX * 0.18f
            val cloudY = h * (0.14f + i * 0.07f)
            drawOval(
                color = Color.White.copy(alpha = 0.08f),
                topLeft = Offset(cloudX, cloudY),
                size = Size(135f, 34f)
            )
        }

        // Gentle bird silhouettes
        for (i in 0 until 3) {
            val bt = (phase * 1.4f + i * 0.32f) % 1f
            val bx = w * (0.15f + bt * 0.7f)
            val by = h * (0.20f + i * 0.05f) + sin(bt * 12.0).toFloat() * 8f
            drawLine(
                color = Color.White.copy(alpha = 0.24f),
                start = Offset(bx - 10f, by),
                end = Offset(bx, by + 4f),
                strokeWidth = 2f
            )
            drawLine(
                color = Color.White.copy(alpha = 0.24f),
                start = Offset(bx, by + 4f),
                end = Offset(bx + 10f, by),
                strokeWidth = 2f
            )
        }
    }
}

@Composable
private fun LevelNodeCard(
    level: LevelDefinition,
    levelName: String,
    isUnlocked: Boolean,
    guestLocked: Boolean,
    stars: Int,
    isCurrentTarget: Boolean,
    isCustom: Boolean,
    customPackLabel: String?,
    reduceMotion: Boolean,
    bossBadge: String,
    treasureBadge: String,
    nightmareBadge: String,
    lockReason: String?,
    onClick: () -> Unit
) {
    val accent = when {
        !isUnlocked -> RoyalColors.Slate
        isCustom -> RoyalColors.Cyan
        level.isBossStage -> RoyalColors.Amethyst
        level.nightmareScenario != null -> RoyalColors.Crimson
        level.isTreasureRush -> RoyalColors.GoldBright
        isCurrentTarget -> RoyalColors.Emerald
        else -> RoyalColors.Gold
    }

    val pulseScale: Float
    if (isCurrentTarget && !reduceMotion) {
        val t = rememberInfiniteTransition(label = "node_pulse_${level.number}")
        val anim by t.animateFloat(
            initialValue = 1f,
            targetValue = 1.035f,
            animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
            label = "scale"
        )
        pulseScale = anim
    } else {
        pulseScale = 1f
    }

    Surface(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 72.dp)
            .graphicsLayer {
                scaleX = pulseScale
                scaleY = pulseScale
            }
            .testTag("level_node_${level.number}"),
        shape = RoundedCornerShape(20.dp),
        color = if (isUnlocked) RoyalColors.NavyCard.copy(alpha = 0.94f) else RoyalColors.NavySurface.copy(alpha = 0.72f),
        border = BorderStroke(if (isCurrentTarget) 2.2.dp else 1.2.dp, accent.copy(alpha = if (isUnlocked) 0.85f else 0.35f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = if (isUnlocked) 0.24f else 0.1f))
                    .border(1.5.dp, accent, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                if (!isUnlocked) {
                    Image(
                        painter = painterResource(R.drawable.ext_ic_lock),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .size(24.dp)
                            .alpha(if (guestLocked) 1f else 0.72f)
                    )
                } else {
                    Text(
                        text = level.number.toString(),
                        style = MaterialTheme.typography.titleLarge,
                        color = RoyalColors.Cream
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = levelName,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (isUnlocked) RoyalColors.Cream else RoyalColors.Slate,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (lockReason != null) {
                    Text(
                        text = lockReason,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (guestLocked) RoyalColors.Amber else RoyalColors.Slate,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.height(3.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (customPackLabel != null) {
                        TagBadge(customPackLabel, RoyalColors.Cyan)
                    }
                    if (level.nightmareScenario != null) {
                        TagBadge(nightmareBadge, RoyalColors.Crimson)
                    } else if (level.isBossStage) {
                        TagBadge(bossBadge, RoyalColors.Amethyst)
                    } else if (level.isTreasureRush) {
                        TagBadge(treasureBadge, RoyalColors.Gold)
                    }
                    if (isUnlocked && stars > 0) {
                        StarRatingRow(stars = stars, starSize = 16.dp)
                    }
                }
            }
            if (isCurrentTarget) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(RoyalColors.GoldBright.copy(alpha = 0.22f))
                        .border(2.dp, RoyalColors.GoldBright, CircleShape)
                        .testTag("map_king_token"),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(R.drawable.ext_char_royal_knight),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                    )
                }
            } else if (isUnlocked) {
                Icon(
                    imageVector = Icons.Filled.PlayArrow,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(26.dp)
                )
            }
        }
    }
}

@Composable
private fun TagBadge(text: String, color: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(color.copy(alpha = 0.2f))
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = color,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun LevelPreviewDialog(
    level: LevelDefinition,
    bestScore: Int,
    stars: Int,
    isCustom: Boolean,
    isAr: Boolean,
    strings: com.example.relics.i18n.GameStrings,
    onDismiss: () -> Unit,
    onPlay: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        RoyalPanel(
            borderColor = if (level.nightmareScenario != null) RoyalColors.Crimson else RoyalColors.Gold
        ) {
            RoyalDialogHeader(
                title = "${strings.levelPrefix(level.number)} — ${strings.levelName(level.number)}",
                subtitle = "${strings.shapeName(level.shapeKind)} (${level.rows}×${level.cols}) • ${strings.gravityName(level.gravityDirection)}",
                onClose = onDismiss,
                closeContentDescription = strings.close,
                icon = if (level.nightmareScenario != null) Icons.Filled.LocalFireDepartment else if (isCustom) Icons.Filled.Extension else Icons.Filled.Shield,
                accentColor = if (level.nightmareScenario != null) RoyalColors.Crimson else RoyalColors.Gold,
                closeTestTag = "preview_close_button"
            )
            Spacer(Modifier.height(10.dp))

            // Real Dynamic Board-Shape Mini-Preview (renders real cellMask, portals, chests & obstacles)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = RoyalColors.NavyDeep.copy(alpha = 0.85f),
                    border = BorderStroke(1.2.dp, RoyalColors.Gold.copy(alpha = 0.45f)),
                    modifier = Modifier.size(116.dp)
                ) {
                    Canvas(modifier = Modifier.fillMaxSize().padding(8.dp)) {
                        val rows = level.rows.coerceAtLeast(1)
                        val cols = level.cols.coerceAtLeast(1)
                        val cellSize = minOf(size.width / cols, size.height / rows)
                        val offsetX = (size.width - cellSize * cols) / 2f
                        val offsetY = (size.height - cellSize * rows) / 2f

                        for (r in 0 until rows) {
                            for (c in 0 until cols) {
                                val active = level.cellMask.getOrNull(r)?.getOrNull(c) ?: true
                                if (!active) continue // Inactive void cut-outs stay transparent!

                                val key = com.example.relics.model.coordKey(r, c)
                                val obs = level.initialObstacles[key]
                                val hasPortal = level.portals.containsKey(key) || level.portals.values.any { it.row == r && it.col == c }
                                val hasChest = key in level.initialChestCoords
                                val isDrop = key in level.chestDropCoords

                                val cellLeft = offsetX + c * cellSize + 1.5f
                                val cellTop = offsetY + r * cellSize + 1.5f
                                val cellDim = (cellSize - 3f).coerceAtLeast(2f)

                                val cellFill = when (obs) {
                                    ObstacleType.ICE -> RoyalColors.Cyan.copy(alpha = 0.72f)
                                    ObstacleType.CRATE_1, ObstacleType.CRATE_2 -> Color(0xFFB3743C)
                                    ObstacleType.STONE_BARRIER -> Color(0xFF7D8B99)
                                    ObstacleType.ROYAL_LOCK -> RoyalColors.Gold.copy(alpha = 0.7f)
                                    ObstacleType.MAGICAL_SEAL -> RoyalColors.Amethyst
                                    ObstacleType.FIRE_CELL -> RoyalColors.Crimson
                                    ObstacleType.WATER_CELL -> Color(0xFF2884FF)
                                    ObstacleType.MONSTER_BLOCKER, ObstacleType.MOVING_HAZARD -> RoyalColors.CrimsonDeep
                                    ObstacleType.NONE, null -> RoyalColors.NavyElevated
                                }
                                drawRoundRect(
                                    color = cellFill,
                                    topLeft = Offset(cellLeft, cellTop),
                                    size = Size(cellDim, cellDim),
                                    cornerRadius = CornerRadius(3f, 3f)
                                )
                                if (hasPortal) {
                                    drawCircle(
                                        color = RoyalColors.Cyan,
                                        radius = cellDim * 0.34f,
                                        center = Offset(cellLeft + cellDim / 2f, cellTop + cellDim / 2f),
                                        style = Stroke(width = 2f)
                                    )
                                }
                                if (hasChest || isDrop) {
                                    drawCircle(
                                        color = if (hasChest) RoyalColors.GoldBright else RoyalColors.Emerald,
                                        radius = cellDim * 0.25f,
                                        center = Offset(cellLeft + cellDim / 2f, cellTop + cellDim / 2f)
                                    )
                                }
                            }
                        }
                    }
                }

                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    StarRatingRow(stars = stars, starSize = 22.dp)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.MonetizationOn, contentDescription = null, tint = RoyalColors.Gold, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "+${level.coinReward} ${strings.coinsLabel}",
                            style = MaterialTheme.typography.labelLarge,
                            color = RoyalColors.GoldBright
                        )
                    }
                    Text(
                        text = if (isAr) "الحركات: ${level.moves}" else "Moves: ${level.moves}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = RoyalColors.Cream
                    )
                    if (level.timeLimitSeconds != null) {
                        Text(
                            text = if (isAr) "الوقت: ${level.timeLimitSeconds}ث" else "Timer: ${level.timeLimitSeconds}s",
                            style = MaterialTheme.typography.bodyMedium,
                            color = RoyalColors.Crimson
                        )
                    }
                    if (bestScore > 0) {
                        Text(
                            text = "${strings.bestScoreLabel}: $bestScore",
                            style = MaterialTheme.typography.bodyMedium,
                            color = RoyalColors.Cyan
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            Text(
                text = strings.goals,
                style = MaterialTheme.typography.titleMedium,
                color = RoyalColors.Cream
            )
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                level.goals.forEach { goal ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = RoyalColors.NavyElevated,
                        border = BorderStroke(1.dp, RoyalColors.Gold.copy(alpha = 0.35f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            GoalBadgeIcon(goal = goal)
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "×${goal.targetCount}",
                                style = MaterialTheme.typography.labelLarge,
                                color = RoyalColors.Cream
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))
            RoyalButton(
                text = strings.play,
                onClick = onPlay,
                modifier = Modifier.fillMaxWidth(),
                tone = if (level.nightmareScenario != null) RoyalButtonTone.CRIMSON else RoyalButtonTone.GOLD,
                icon = Icons.Filled.PlayArrow,
                testTag = "preview_play_button"
            )
        }
    }
}
