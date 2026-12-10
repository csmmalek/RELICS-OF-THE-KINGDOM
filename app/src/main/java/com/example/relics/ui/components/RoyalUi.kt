package com.example.relics.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Shadow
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
import com.example.relics.storage.CloudMediaPackManager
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
    RoyalButtonTone.GOLD -> R.drawable.ext_btn_gold
    RoyalButtonTone.EMERALD -> R.drawable.ext_btn_green
    RoyalButtonTone.CRIMSON -> R.drawable.ext_btn_red
    RoyalButtonTone.CYAN -> R.drawable.ext_btn_blue
    RoyalButtonTone.AMETHYST -> R.drawable.ext_btn_grey
    RoyalButtonTone.NAVY -> R.drawable.ext_btn_grey
}

@DrawableRes
private fun circleToneDrawableRes(tone: RoyalButtonTone): Int = when (tone) {
    RoyalButtonTone.GOLD -> R.drawable.ext_btn_round_gold
    RoyalButtonTone.EMERALD -> R.drawable.ext_btn_round_green
    RoyalButtonTone.CRIMSON -> R.drawable.ext_btn_circle_crimson
    RoyalButtonTone.CYAN -> R.drawable.ext_btn_round_blue
    RoyalButtonTone.AMETHYST -> R.drawable.ext_btn_circle_purple
    RoyalButtonTone.NAVY -> R.drawable.ext_btn_circle_purple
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
        animationSpec = spring(stiffness = 650f, dampingRatio = 0.68f),
        label = "btnScale"
    )
    val pressDrop by animateFloatAsState(
        targetValue = if (pressed && enabled) 1f else 0f,
        animationSpec = spring(stiffness = 750f),
        label = "btnDrop"
    )

    val bgRes = if (enabled) buttonToneDrawableRes(tone) else R.drawable.ext_btn_grey
    val colorFilter: ColorFilter? = when {
        !enabled -> ColorFilter.tint(Color(0xFF94A0BA), BlendMode.Modulate)
        tone == RoyalButtonTone.AMETHYST -> ColorFilter.tint(Color(0xFF8C46F7), BlendMode.Modulate)
        tone == RoyalButtonTone.NAVY -> ColorFilter.tint(Color(0xFF284785), BlendMode.Modulate)
        else -> null
    }
    val colorFilter: ColorFilter? = when {
        !enabled -> ColorFilter.tint(Color(0xFF94A0BA), BlendMode.Modulate)
        tone == RoyalButtonTone.AMETHYST -> ColorFilter.tint(Color(0xFF8C46F7), BlendMode.Modulate)
        tone == RoyalButtonTone.NAVY -> ColorFilter.tint(Color(0xFF284785), BlendMode.Modulate)
        else -> null
    }
    val contentColor: Color = when {
        !enabled -> Color(0xFF2B3854)
        tone == RoyalButtonTone.GOLD -> RoyalColors.NavyDeep
        else -> Color.White
    }
    val shadowColor: Color = when (tone) {
        RoyalButtonTone.GOLD -> Color.Transparent
        RoyalButtonTone.EMERALD -> Color(0xFF0E4D1D)
        RoyalButtonTone.CRIMSON -> Color(0xFF5D0A15)
        RoyalButtonTone.CYAN -> Color(0xFF0C3468)
        RoyalButtonTone.AMETHYST -> Color(0xFF2D0B5E)
        RoyalButtonTone.NAVY -> RoyalColors.NavyDeep
    }

    val shape = RoundedCornerShape(16.dp)
    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                translationY = if (reduceMotion) 0f else pressDrop * 2.dp.toPx()
            }
            .defaultMinSize(minWidth = 48.dp, minHeight = 52.dp)
            .clip(shape)
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = ripple(color = RoyalColors.Cream),
                onClick = onClick
            )
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        val mediaPath = when (tone) {
            RoyalButtonTone.GOLD -> "ui/btn_gold.webp"
            RoyalButtonTone.EMERALD -> "ui/btn_green.webp"
            RoyalButtonTone.CRIMSON -> "ui/btn_ribbon_red.webp"
            RoyalButtonTone.CYAN, RoyalButtonTone.NAVY, RoyalButtonTone.AMETHYST -> "ice/ice_plate_md.webp"
        }
        CloudMediaArtwork(
            path = mediaPath,
            fallbackRes = bgRes,
            contentScale = ContentScale.FillBounds,
            fallbackColorFilter = colorFilter,
            modifier = Modifier.matchParentSize().alpha(if (enabled) 1f else 0.72f)
        )
        Row(
            modifier = Modifier
                .padding(contentPadding)
                .padding(bottom = 2.dp),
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
                    tint = contentColor,
                    modifier = Modifier.size(19.dp)
                )
                Spacer(Modifier.width(8.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    color = contentColor,
                    shadow = if (enabled && contentColor == Color.White) {
                        Shadow(color = shadowColor, offset = Offset(0f, 3f), blurRadius = 3f)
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
            painter = painterResource(circleToneDrawableRes(tone)),
            contentDescription = null,
            contentScale = ContentScale.Fit,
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

    val useGearBackdrop = kitIconRes == R.drawable.ext_ic_gear
    val backdropRes = when {
        useGearBackdrop -> R.drawable.ext_btn_circle_gear
        containerColor == RoyalColors.Crimson || borderColor == RoyalColors.Crimson -> R.drawable.ext_btn_circle_crimson
        else -> R.drawable.ext_btn_circle_purple
    }

    Box(
        modifier = modifier
            .size(size)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(CircleShape)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(bounded = true, color = RoyalColors.GoldBright),
                onClick = onClick
            )
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(backdropRes),
            contentDescription = if (useGearBackdrop) contentDescription else null,
            contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxSize()
        )
        if (!useGearBackdrop) {
            if (kitIconRes != null) {
                Image(
                    painter = painterResource(kitIconRes),
                    contentDescription = contentDescription,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .size(size * 0.52f)
                        .alpha(kitIconAlpha)
                )
            } else {
                Icon(
                    imageVector = icon,
                    contentDescription = contentDescription,
                    tint = Color.White,
                    modifier = Modifier.size(size * 0.48f)
                )
            }
        }
    }
}

@Composable
fun RoyalPanel(
    modifier: Modifier = Modifier,
    borderColor: Color = RoyalColors.Gold.copy(alpha = 0.72f),
    containerColor: Color = RoyalColors.NavySurface.copy(alpha = 0.96f),
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val mediaInstalled by CloudMediaPackManager.state.collectAsState()
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        color = containerColor,
        border = BorderStroke(if (mediaInstalled.installed) 0.dp else 2.2.dp, if (mediaInstalled.installed) Color.Transparent else borderColor),
        tonalElevation = 8.dp
    ) {
        Box {
            if (mediaInstalled.installed) {
                CloudMediaArtwork(
                    path = "ice/ice_frame_royal.webp",
                    fallbackRes = R.drawable.ext_frame_board_gold,
                    contentScale = ContentScale.FillBounds,
                    modifier = Modifier.fillMaxSize()
                )
            }
            Column(
                modifier = Modifier
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.White.copy(alpha = 0.04f), Color.Transparent)
                        )
                    )
                    .padding(contentPadding),
                content = content
            )
        }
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
            .height(52.dp),
        contentAlignment = Alignment.Center
    ) {
        CloudMediaArtwork(
            path = "ice/ice_banner.webp",
            fallbackRes = R.drawable.ext_btn_red,
            contentScale = ContentScale.FillBounds,
            modifier = Modifier
                .fillMaxWidth(0.90f)
                .height(46.dp)
                .border(1.8.dp, RoyalColors.GoldBright, RoundedCornerShape(12.dp))
                .clip(RoundedCornerShape(12.dp))
        )
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.ExtraBold,
                shadow = Shadow(color = RoyalColors.NavyDeep, offset = Offset(0f, 2f), blurRadius = 3f)
            ),
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 28.dp, vertical = 4.dp)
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
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .clip(RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomStart = 10.dp, bottomEnd = 10.dp)),
            contentAlignment = Alignment.Center
        ) {
            CloudMediaArtwork("ice/ice_banner.webp", R.drawable.ext_bar_purple_bot, Modifier.matchParentSize(), contentScale = ContentScale.FillBounds)
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = RoyalColors.NavyDeep.copy(alpha = 0.88f),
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
                    modifier = Modifier.size(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(R.drawable.ext_btn_circle_crimson),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize()
                    )
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = closeContentDescription,
                        tint = Color.White,
                        modifier = Modifier.size(17.dp)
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
                    painter = painterResource(R.drawable.ui_coin),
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
                modifier = Modifier.size(46.dp),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(R.drawable.ext_btn_circle_purple),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
                if (kitIconRes != null) {
                    Image(
                        painter = painterResource(kitIconRes),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(25.dp)
                    )
                } else if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(22.dp)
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
            Box(
                modifier = Modifier.size(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(R.drawable.ext_btn_circle_crimson),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
                Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = closeContentDescription,
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
            }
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
                    painter = painterResource(R.drawable.ext_ic_star),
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
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = when {
            pressed && count > 0 -> 0.90f
            selected -> 1.08f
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
        Box(
            modifier = Modifier.size(58.dp),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(R.drawable.ext_socket_purple_gold),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .size(54.dp)
                    .alpha(if (count > 0) 1f else 0.58f)
                    .then(
                        if (selected) Modifier.border(2.2.dp, RoyalColors.GoldBright, CircleShape)
                        else Modifier
                    )
            )

            PowerUpArtwork(
                powerUp = powerUp,
                contentDescription = label,
                selected = selected,
                reduceMotion = reduceMotion,
                modifier = Modifier
                    .size(34.dp)
                    .alpha(if (count > 0) 1f else 0.42f)
            )

            if (count > 0) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(22.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(R.drawable.ext_btn_circle_crimson),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize()
                    )
                    Text(
                        text = count.toString(),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                }
            } else {
                Image(
                    painter = painterResource(R.drawable.ext_btn_circle_lock),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(20.dp)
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
