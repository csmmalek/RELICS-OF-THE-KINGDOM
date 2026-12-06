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
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.relics.model.PowerUpType
import com.example.relics.ui.theme.RoyalColors

enum class RoyalButtonTone {
    GOLD,
    EMERALD,
    CRIMSON,
    CYAN,
    AMETHYST,
    NAVY
}

@DrawableRes
fun buttonToneDrawableRes(tone: RoyalButtonTone): Int = when (tone) {
    RoyalButtonTone.GOLD -> R.drawable.kit_btn_gold
    RoyalButtonTone.EMERALD -> R.drawable.kit_btn_green
    RoyalButtonTone.CRIMSON -> R.drawable.kit_btn_red
    RoyalButtonTone.CYAN -> R.drawable.kit_btn_blue
    RoyalButtonTone.AMETHYST -> R.drawable.kit_btn_purple
    RoyalButtonTone.NAVY -> R.drawable.kit_btn_blue
}

@Composable
fun RoyalButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tone: RoyalButtonTone = RoyalButtonTone.GOLD,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    @DrawableRes kitIconRes: Int? = null,
    reduceMotion: Boolean = false,
    testTag: String = "royal_button",
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.95f else 1f,
        animationSpec = spring(stiffness = 650f, dampingRatio = 0.68f),
        label = "btnScale"
    )
    val pressDrop by animateFloatAsState(
        targetValue = if (pressed && enabled) 1f else 0f,
        animationSpec = spring(stiffness = 750f),
        label = "btnDrop"
    )

    val shimmerPos: Float
    if (enabled && !reduceMotion) {
        val shimmerTrans = rememberInfiniteTransition(label = "btnShimmer")
        val anim by shimmerTrans.animateFloat(
            initialValue = -0.35f,
            targetValue = 1.45f,
            animationSpec = infiniteRepeatable(tween(2900, easing = LinearEasing), RepeatMode.Restart),
            label = "shimmerSweep"
        )
        shimmerPos = anim
    } else {
        shimmerPos = -1f
    }

    val topGlow: Color
    val midFill: Color
    val deepFill: Color
    val lipColor: Color
    val rimColor: Color
    val contentColor: Color

    when (tone) {
        RoyalButtonTone.GOLD -> {
            topGlow = Color(0xFFFFF8BD)
            midFill = Color(0xFFFFC936)
            deepFill = Color(0xFFC2720D)
            lipColor = Color(0xFF7D4508)
            rimColor = Color(0xFFFFF3A1)
            contentColor = RoyalColors.NavyDeep
        }
        RoyalButtonTone.EMERALD -> {
            topGlow = Color(0xFFBFF58A)
            midFill = Color(0xFF45C93A)
            deepFill = Color(0xFF1F8F26)
            lipColor = Color(0xFF0F5A1A)
            rimColor = Color(0xFFD7FFB0)
            contentColor = Color.White
        }
        RoyalButtonTone.CRIMSON -> {
            topGlow = Color(0xFFFFB0A8)
            midFill = Color(0xFFF03A38)
            deepFill = Color(0xFFB01414)
            lipColor = Color(0xFF5E0707)
            rimColor = Color(0xFFFFC2BA)
            contentColor = Color.White
        }
        RoyalButtonTone.CYAN -> {
            topGlow = Color(0xFF9FD4FF)
            midFill = Color(0xFF2F86F0)
            deepFill = Color(0xFF1752C0)
            lipColor = Color(0xFF0A2C78)
            rimColor = Color(0xFFBFE2FF)
            contentColor = Color.White
        }
        RoyalButtonTone.AMETHYST -> {
            topGlow = Color(0xFFF5CAFF)
            midFill = Color(0xFFB54CFF)
            deepFill = Color(0xFF4F1787)
            lipColor = Color(0xFF2F0B54)
            rimColor = Color(0xFFE7B3FF)
            contentColor = Color.White
        }
        RoyalButtonTone.NAVY -> {
            topGlow = Color(0xFF426296)
            midFill = RoyalColors.NavyElevated
            deepFill = RoyalColors.NavySurface
            lipColor = RoyalColors.NavyDeep
            rimColor = RoyalColors.Gold.copy(alpha = 0.62f)
            contentColor = RoyalColors.Cream
        }
    }

    val shape = RoundedCornerShape(20.dp)
    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                translationY = pressDrop * 2.5.dp.toPx()
            }
            .defaultMinSize(minWidth = 48.dp, minHeight = 52.dp)
            .drawBehind {
                val radius = 20.dp.toPx()
                val lipDepth = (5.dp.toPx() * (1f - pressDrop * 0.7f)).coerceAtLeast(1f)
                val bodyHeight = (size.height - lipDepth).coerceAtLeast(8f)

                if (enabled && tone != RoyalButtonTone.NAVY) {
                    // إطار خارجي داكن سميك (أسلوب أزرار Royal Match) يفصل الزر عن أي خلفية.
                    drawRoundRect(
                        color = lipColor,
                        topLeft = Offset(-1.5.dp.toPx(), -1.5.dp.toPx()),
                        size = Size(size.width + 3.dp.toPx(), size.height + 3.dp.toPx()),
                        cornerRadius = CornerRadius(radius + 1.5.dp.toPx(), radius + 1.5.dp.toPx())
                    )
                }

                // 3D Bottom Bevel Lip
                drawRoundRect(
                    color = if (enabled) lipColor else RoyalColors.NavyDeep,
                    topLeft = Offset(0f, lipDepth),
                    size = Size(size.width, bodyHeight),
                    cornerRadius = CornerRadius(radius, radius)
                )

                // Sculpted Main Body
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = if (enabled) {
                            listOf(topGlow, midFill, deepFill)
                        } else {
                            listOf(RoyalColors.NavyElevated.copy(alpha = 0.65f), RoyalColors.NavySurface.copy(alpha = 0.65f))
                        }
                    ),
                    topLeft = Offset.Zero,
                    size = Size(size.width, bodyHeight),
                    cornerRadius = CornerRadius(radius, radius)
                )

                // Specular diagonal light sheen sweep
                if (enabled && shimmerPos in -0.25f..1.35f) {
                    val bandW = size.width * 0.26f
                    val sx = shimmerPos * size.width
                    drawRoundRect(
                        brush = Brush.linearGradient(
                            colors = listOf(Color.Transparent, Color.White.copy(alpha = 0.30f), Color.Transparent),
                            start = Offset(sx - bandW, 0f),
                            end = Offset(sx + bandW, bodyHeight)
                        ),
                        topLeft = Offset.Zero,
                        size = Size(size.width, bodyHeight),
                        cornerRadius = CornerRadius(radius, radius)
                    )
                }

                // Glossy top crescent highlight
                if (enabled) {
                    drawRoundRect(
                        brush = Brush.verticalGradient(
                            listOf(Color.White.copy(alpha = 0.42f), Color.Transparent)
                        ),
                        topLeft = Offset(size.width * 0.05f, 2.dp.toPx()),
                        size = Size(size.width * 0.90f, bodyHeight * 0.38f),
                        cornerRadius = CornerRadius(radius * 0.72f, radius * 0.72f)
                    )
                }

                // Crisp metallic gold/rim border
                drawRoundRect(
                    color = if (enabled) rimColor else RoyalColors.Slate.copy(alpha = 0.32f),
                    topLeft = Offset.Zero,
                    size = Size(size.width, bodyHeight),
                    cornerRadius = CornerRadius(radius, radius),
                    style = Stroke(width = 1.7.dp.toPx())
                )
            }
            .clip(shape)
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = ripple(color = RoyalColors.Cream),
                onClick = onClick
            )
            .padding(contentPadding)
            .padding(bottom = 2.dp)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (kitIconRes != null) {
                Image(
                    painter = painterResource(kitIconRes),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .size(22.dp)
                        .alpha(if (enabled) 1f else 0.55f)
                )
                Spacer(Modifier.width(8.dp))
            } else if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (enabled) contentColor else RoyalColors.Slate,
                    modifier = Modifier.size(19.dp)
                )
                Spacer(Modifier.width(8.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    color = if (enabled) contentColor else RoyalColors.Slate,
                    shadow = if (enabled && contentColor == Color.White) {
                        androidx.compose.ui.graphics.Shadow(color = lipColor, offset = Offset(0f, 3f), blurRadius = 3f)
                    } else null
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun RoyalKitShieldBadge(
    tone: RoyalButtonTone,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(buttonToneDrawableRes(tone)),
            contentDescription = null,
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.fillMaxSize()
        )
        content()
    }
}

@Composable
fun RoyalCircleIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = RoyalColors.NavyElevated,
    iconTint: Color = RoyalColors.Gold,
    borderColor: Color = RoyalColors.Gold.copy(alpha = 0.65f),
    size: Dp = 48.dp,
    @DrawableRes kitIconRes: Int? = null,
    kitIconAlpha: Float = 1f,
    testTag: String = "royal_icon_button"
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.90f else 1f,
        animationSpec = spring(stiffness = 700f),
        label = "circleBtnScale"
    )

    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        modifier = modifier
            .size(size)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .testTag(testTag),
        shape = CircleShape,
        color = containerColor,
        border = BorderStroke(1.8.dp, borderColor),
        tonalElevation = 5.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawBehind {
                    drawCircle(
                        brush = Brush.verticalGradient(
                            listOf(Color.White.copy(alpha = 0.22f), Color.Transparent)
                        ),
                        radius = this.size.minDimension * 0.45f,
                        center = Offset(this.size.width / 2f, this.size.height * 0.34f)
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            if (kitIconRes != null) {
                Image(
                    painter = painterResource(kitIconRes),
                    contentDescription = contentDescription,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .size(size * 0.58f)
                        .alpha(kitIconAlpha)
                )
            } else {
                Icon(
                    imageVector = icon,
                    contentDescription = contentDescription,
                    tint = iconTint,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

@Composable
fun RoyalPanel(
    modifier: Modifier = Modifier,
    borderColor: Color = RoyalColors.Gold.copy(alpha = 0.68f),
    containerColor: Color = RoyalColors.NavySurface.copy(alpha = 0.96f),
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        color = containerColor,
        border = BorderStroke(2.dp, borderColor),
        tonalElevation = 8.dp
    ) {
        Column(
            modifier = Modifier
                .drawBehind {
                    drawLine(
                        brush = Brush.horizontalGradient(
                            listOf(Color.Transparent, Color.White.copy(alpha = 0.28f), Color.Transparent)
                        ),
                        start = Offset(size.width * 0.10f, 2.dp.toPx()),
                        end = Offset(size.width * 0.90f, 2.dp.toPx()),
                        strokeWidth = 2.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }
                .padding(contentPadding),
            content = content
        )
    }
}

@Composable
fun RoyalCrimsonRibbonHeader(
    title: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(50.dp)
            .drawBehind {
                val w = size.width
                val h = size.height
                val tail = w * 0.08f
                // Left/Right darker ribbon folds
                val leftFold = Path().apply {
                    moveTo(0f, h * 0.18f)
                    lineTo(tail, h * 0.18f)
                    lineTo(tail, h * 0.96f)
                    lineTo(0f, h * 0.96f)
                    lineTo(tail * 0.48f, h * 0.57f)
                    close()
                }
                drawPath(leftFold, Color(0xFF7B0C1D))
                val rightFold = Path().apply {
                    moveTo(w, h * 0.18f)
                    lineTo(w - tail, h * 0.18f)
                    lineTo(w - tail, h * 0.96f)
                    lineTo(w, h * 0.96f)
                    lineTo(w - tail * 0.48f, h * 0.57f)
                    close()
                }
                drawPath(rightFold, Color(0xFF7B0C1D))

                // Main Crimson Ribbon Plaque
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        listOf(Color(0xFFFF5C6C), Color(0xFFCC152D), Color(0xFF8B0A1B))
                    ),
                    topLeft = Offset(tail * 0.72f, 2.dp.toPx()),
                    size = Size(w - tail * 1.44f, h - 10.dp.toPx()),
                    cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx())
                )
                drawRoundRect(
                    color = RoyalColors.GoldBright,
                    topLeft = Offset(tail * 0.72f, 2.dp.toPx()),
                    size = Size(w - tail * 1.44f, h - 10.dp.toPx()),
                    cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx()),
                    style = Stroke(width = 1.8.dp.toPx())
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun RoyalShopAwningHeader(
    title: String,
    subtitle: String?,
    onClose: () -> Unit,
    closeContentDescription: String,
    closeTestTag: String
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        // Striped Red & Cream Merchant Awning (Image-1 Shop)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
                .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomStart = 10.dp, bottomEnd = 10.dp))
                .drawBehind {
                    val stripes = 9
                    val sw = size.width / stripes
                    for (i in 0 until stripes) {
                        val isRed = i % 2 == 0
                        drawRect(
                            brush = Brush.verticalGradient(
                                if (isRed) listOf(Color(0xFFFF495C), Color(0xFFB31224))
                                else listOf(Color(0xFFFFF8E8), Color(0xFFE5D2B5))
                            ),
                            topLeft = Offset(i * sw, 0f),
                            size = Size(sw + 1f, size.height)
                        )
                    }
                    // Gold lower trim
                    drawLine(
                        color = RoyalColors.GoldBright,
                        start = Offset(0f, size.height - 2.dp.toPx()),
                        end = Offset(size.width, size.height - 2.dp.toPx()),
                        strokeWidth = 3.dp.toPx()
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = RoyalColors.NavyDeep.copy(alpha = 0.90f),
                border = BorderStroke(1.6.dp, RoyalColors.GoldBright)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = RoyalColors.GoldBright,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 4.dp)
                )
            }
            IconButton(
                onClick = onClose,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .size(48.dp)
                    .testTag(closeTestTag)
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(RoyalColors.Crimson)
                        .border(1.4.dp, Color.White, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = closeContentDescription,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
        if (!subtitle.isNullOrBlank()) {
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(R.drawable.obj_hud_coin),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = RoyalColors.GoldBright
                )
            }
        }
    }
}

@Composable
fun RoyalDialogHeader(
    title: String,
    subtitle: String? = null,
    onClose: () -> Unit,
    closeContentDescription: String,
    icon: ImageVector? = null,
    @DrawableRes kitIconRes: Int? = null,
    accentColor: Color = RoyalColors.Gold,
    closeTestTag: String = "dialog_close_button"
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (kitIconRes != null || icon != null) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.verticalGradient(
                            listOf(accentColor.copy(alpha = 0.32f), accentColor.copy(alpha = 0.14f))
                        )
                    )
                    .border(1.5.dp, accentColor.copy(alpha = 0.78f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                if (kitIconRes != null) {
                    Image(
                        painter = painterResource(kitIconRes),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(28.dp)
                    )
                } else if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(21.dp)
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = RoyalColors.Cream,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = RoyalColors.CreamMuted,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        IconButton(
            onClick = onClose,
            modifier = Modifier
                .size(48.dp)
                .testTag(closeTestTag)
        ) {
            Icon(
                imageVector = Icons.Filled.Close,
                contentDescription = closeContentDescription,
                tint = RoyalColors.CreamMuted
            )
        }
    }
}

@Composable
fun StarRatingRow(
    stars: Int,
    maxStars: Int = 3,
    starSize: Dp = 20.dp,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (i in 1..maxStars) {
            val active = i <= stars
            if (active) {
                Image(
                    painter = painterResource(R.drawable.obj_hud_star),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(starSize)
                )
            } else {
                Icon(
                    imageVector = Icons.Filled.Star,
                    contentDescription = null,
                    tint = RoyalColors.NavyElevated,
                    modifier = Modifier.size(starSize)
                )
            }
        }
    }
}

@Composable
fun PowerUpSocketButton(
    powerUp: PowerUpType,
    label: String,
    count: Int,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    reduceMotion: Boolean = false
) {
    val border = when {
        selected -> RoyalColors.GoldBright
        count > 0 -> Color(0xFFE5B43B)
        else -> RoyalColors.Slate.copy(alpha = 0.35f)
    }
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = when {
            pressed && count > 0 -> 0.90f
            selected -> 1.07f
            else -> 1f
        },
        animationSpec = spring(stiffness = 620f, dampingRatio = 0.65f),
        label = "socketScale"
    )

    Column(
        modifier = modifier
            .defaultMinSize(minWidth = 58.dp, minHeight = 72.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clickable(
                enabled = count > 0,
                interactionSource = interactionSource,
                indication = ripple(bounded = false, color = RoyalColors.GoldBright),
                onClick = onClick
            )
            .testTag("powerup_socket_${powerUp.name.lowercase()}"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Image-1 Circular Sculpted Gold & Navy Booster Socket + Crimson Count Badge
        Box(
            modifier = Modifier.size(56.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            when {
                                selected -> listOf(RoyalColors.GoldBright.copy(alpha = 0.45f), Color(0xFF153A75), RoyalColors.NavyDeep)
                                count > 0 -> listOf(Color(0xFF1F4C94), Color(0xFF0C214A))
                                else -> listOf(RoyalColors.NavySurface.copy(alpha = 0.6f), RoyalColors.NavyDeep.copy(alpha = 0.7f))
                            }
                        )
                    )
                    .border(if (selected) 2.6.dp else 2.dp, border, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                PowerUpArtwork(
                    powerUp = powerUp,
                    contentDescription = label,
                    selected = selected,
                    reduceMotion = reduceMotion,
                    modifier = Modifier
                        .size(36.dp)
                        .alpha(if (count > 0) 1f else 0.42f)
                )
            }

            if (count > 0) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(21.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xFFFF5968), Color(0xFFC41023))
                            )
                        )
                        .border(1.4.dp, Color.White, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = count.toString(),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                }
            } else {
                Image(
                    painter = painterResource(R.drawable.kit_ic_lock),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(16.dp)
                )
            }
        }
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = if (count > 0) RoyalColors.Cream else RoyalColors.Slate,
            maxLines = 1,
            textAlign = TextAlign.Center,
            overflow = TextOverflow.Ellipsis
        )
    }
}
