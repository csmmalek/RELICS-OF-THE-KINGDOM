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
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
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
        targetValue = if (pressed && enabled) 0.96f else 1f,
        animationSpec = spring(stiffness = 650f, dampingRatio = 0.7f),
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
            topGlow = Color(0xFFFFF6B8)
            midFill = Color(0xFFF6C84B)
            deepFill = Color(0xFFBD7415)
            lipColor = Color(0xFF7D4508)
            rimColor = Color(0xFFFFF4A8)
            contentColor = RoyalColors.NavyDeep
        }
        RoyalButtonTone.EMERALD -> {
            topGlow = Color(0xFF9EFFCC)
            midFill = Color(0xFF28D17C)
            deepFill = Color(0xFF0A6B47)
            lipColor = Color(0xFF05422B)
            rimColor = Color(0xFF9DF7C9)
            contentColor = RoyalColors.Cream
        }
        RoyalButtonTone.CRIMSON -> {
            topGlow = Color(0xFFFFB8BF)
            midFill = Color(0xFFEF374B)
            deepFill = Color(0xFF830D24)
            lipColor = Color(0xFF4F0615)
            rimColor = Color(0xFFFF98A6)
            contentColor = RoyalColors.Cream
        }
        RoyalButtonTone.CYAN -> {
            topGlow = Color(0xFFADEFFF)
            midFill = Color(0xFF22AEEB)
            deepFill = Color(0xFF0D4D8C)
            lipColor = Color(0xFF082E58)
            rimColor = Color(0xFF99E8FF)
            contentColor = RoyalColors.Cream
        }
        RoyalButtonTone.AMETHYST -> {
            topGlow = Color(0xFFF5CAFF)
            midFill = Color(0xFFB54CFF)
            deepFill = Color(0xFF4F1787)
            lipColor = Color(0xFF2F0B54)
            rimColor = Color(0xFFE7B3FF)
            contentColor = RoyalColors.Cream
        }
        RoyalButtonTone.NAVY -> {
            topGlow = Color(0xFF3E5B88)
            midFill = RoyalColors.NavyElevated
            deepFill = RoyalColors.NavySurface
            lipColor = RoyalColors.NavyDeep
            rimColor = RoyalColors.Gold.copy(alpha = 0.52f)
            contentColor = RoyalColors.Cream
        }
    }

    val shape = RoundedCornerShape(17.dp)
    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                translationY = pressDrop * 2.5.dp.toPx()
            }
            .defaultMinSize(minWidth = 48.dp, minHeight = 50.dp)
            .drawBehind {
                val radius = 17.dp.toPx()
                val lipDepth = (3.5.dp.toPx() * (1f - pressDrop * 0.7f)).coerceAtLeast(1f)
                val bodyHeight = (size.height - lipDepth).coerceAtLeast(8f)

                // Ambient glow behind primary buttons
                if (enabled && tone != RoyalButtonTone.NAVY) {
                    drawRoundRect(
                        color = midFill.copy(alpha = 0.22f),
                        topLeft = Offset(-2.dp.toPx(), -1.dp.toPx()),
                        size = Size(size.width + 4.dp.toPx(), size.height + 4.dp.toPx()),
                        cornerRadius = CornerRadius(radius + 2.dp.toPx(), radius + 2.dp.toPx())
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
                            colors = listOf(Color.Transparent, Color.White.copy(alpha = 0.28f), Color.Transparent),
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
                            listOf(Color.White.copy(alpha = 0.38f), Color.Transparent)
                        ),
                        topLeft = Offset(size.width * 0.06f, 2.dp.toPx()),
                        size = Size(size.width * 0.88f, bodyHeight * 0.36f),
                        cornerRadius = CornerRadius(radius * 0.7f, radius * 0.7f)
                    )
                }

                // Crisp metallic border
                drawRoundRect(
                    color = if (enabled) rimColor else RoyalColors.Slate.copy(alpha = 0.32f),
                    topLeft = Offset.Zero,
                    size = Size(size.width, bodyHeight),
                    cornerRadius = CornerRadius(radius, radius),
                    style = Stroke(width = 1.6.dp.toPx())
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
                    color = if (enabled) contentColor else RoyalColors.Slate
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
    borderColor: Color = RoyalColors.Gold.copy(alpha = 0.58f),
    size: Dp = 48.dp,
    @DrawableRes kitIconRes: Int? = null,
    kitIconAlpha: Float = 1f,
    testTag: String = "royal_icon_button"
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.92f else 1f,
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
        border = BorderStroke(1.5.dp, borderColor),
        tonalElevation = 4.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawBehind {
                    drawCircle(
                        brush = Brush.verticalGradient(
                            listOf(Color.White.copy(alpha = 0.16f), Color.Transparent)
                        ),
                        radius = this.size.minDimension * 0.45f,
                        center = Offset(this.size.width / 2f, this.size.height * 0.35f)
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
                        .size(size * 0.56f)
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
    borderColor: Color = RoyalColors.Gold.copy(alpha = 0.52f),
    containerColor: Color = RoyalColors.NavySurface.copy(alpha = 0.95f),
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(22.dp),
        color = containerColor,
        border = BorderStroke(1.5.dp, borderColor),
        tonalElevation = 6.dp
    ) {
        Column(
            modifier = Modifier
                .drawBehind {
                    // Subtle top royal rim sheen
                    drawLine(
                        brush = Brush.horizontalGradient(
                            listOf(Color.Transparent, Color.White.copy(alpha = 0.22f), Color.Transparent)
                        ),
                        start = Offset(size.width * 0.12f, 2.dp.toPx()),
                        end = Offset(size.width * 0.88f, 2.dp.toPx()),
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
                            listOf(accentColor.copy(alpha = 0.28f), accentColor.copy(alpha = 0.12f))
                        )
                    )
                    .border(1.4.dp, accentColor.copy(alpha = 0.7f), CircleShape),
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
                    painter = painterResource(R.drawable.kit_ic_star),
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
    modifier: Modifier = Modifier
) {
    val border = when {
        selected -> RoyalColors.GoldBright
        count > 0 -> RoyalColors.Gold.copy(alpha = 0.65f)
        else -> RoyalColors.Slate.copy(alpha = 0.28f)
    }
    val shape = RoundedCornerShape(16.dp)
    Box(
        modifier = modifier
            .defaultMinSize(minWidth = 64.dp, minHeight = 66.dp)
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    when {
                        selected -> listOf(RoyalColors.Gold.copy(alpha = 0.34f), RoyalColors.NavyElevated)
                        count > 0 -> listOf(RoyalColors.NavyElevated, RoyalColors.NavyDeep)
                        else -> listOf(RoyalColors.NavySurface.copy(alpha = 0.55f), RoyalColors.NavyDeep.copy(alpha = 0.6f))
                    }
                )
            )
            .border(if (selected) 2.2.dp else 1.2.dp, border, shape)
            .clickable(
                enabled = count > 0,
                onClick = onClick
            )
            .padding(horizontal = 6.dp, vertical = 6.dp)
            .testTag("powerup_socket_${powerUp.name.lowercase()}"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(contentAlignment = Alignment.TopEnd) {
                PowerUpArtwork(
                    powerUp = powerUp,
                    contentDescription = label,
                    modifier = Modifier
                        .size(36.dp)
                        .alpha(if (count > 0) 1f else 0.42f)
                )
                if (count > 0) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(RoyalColors.GoldBright)
                            .border(1.dp, RoyalColors.NavyDeep, CircleShape)
                            .padding(horizontal = 5.dp, vertical = 1.dp)
                    ) {
                        Text(
                            text = count.toString(),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = RoyalColors.NavyDeep
                        )
                    }
                } else {
                    Image(
                        painter = painterResource(R.drawable.kit_ic_lock),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
            Spacer(Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = if (count > 0) RoyalColors.Cream else RoyalColors.Slate,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
