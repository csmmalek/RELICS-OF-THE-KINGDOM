package com.example.relics.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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

@Composable
fun RoyalButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tone: RoyalButtonTone = RoyalButtonTone.GOLD,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    testTag: String = "royal_button",
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.96f else 1f,
        animationSpec = spring(stiffness = 650f),
        label = "btnScale"
    )

    val gradientColors = when (tone) {
        RoyalButtonTone.GOLD -> listOf(RoyalColors.GoldBright, RoyalColors.Gold, RoyalColors.GoldDark)
        RoyalButtonTone.EMERALD -> listOf(RoyalColors.Emerald, RoyalColors.EmeraldDeep)
        RoyalButtonTone.CRIMSON -> listOf(RoyalColors.Crimson, RoyalColors.CrimsonDeep)
        RoyalButtonTone.CYAN -> listOf(RoyalColors.Cyan, RoyalColors.NavyElevated)
        RoyalButtonTone.AMETHYST -> listOf(RoyalColors.Amethyst, RoyalColors.NavyElevated)
        RoyalButtonTone.NAVY -> listOf(RoyalColors.NavyElevated, RoyalColors.NavySurface)
    }

    val contentColor = when (tone) {
        RoyalButtonTone.GOLD -> RoyalColors.NavyDeep
        else -> RoyalColors.Cream
    }

    val borderColor = when (tone) {
        RoyalButtonTone.GOLD -> RoyalColors.GoldBright
        RoyalButtonTone.NAVY -> RoyalColors.Gold.copy(alpha = 0.45f)
        else -> RoyalColors.Cream.copy(alpha = 0.25f)
    }

    val shape = RoundedCornerShape(16.dp)
    Box(
        modifier = modifier
            .scale(scale)
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .clip(shape)
            .background(
                brush = Brush.verticalGradient(
                    colors = if (enabled) gradientColors else listOf(RoyalColors.NavyElevated.copy(alpha = 0.6f), RoyalColors.NavySurface.copy(alpha = 0.6f))
                )
            )
            .border(1.5.dp, if (enabled) borderColor else RoyalColors.Slate.copy(alpha = 0.3f), shape)
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = ripple(color = RoyalColors.Cream),
                onClick = onClick
            )
            .padding(contentPadding)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (enabled) contentColor else RoyalColors.Slate,
                    modifier = Modifier.size(18.dp)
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
fun RoyalCircleIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = RoyalColors.NavyElevated,
    iconTint: Color = RoyalColors.Gold,
    borderColor: Color = RoyalColors.Gold.copy(alpha = 0.5f),
    size: Dp = 48.dp,
    testTag: String = "royal_icon_button"
) {
    Surface(
        onClick = onClick,
        modifier = modifier
            .size(size)
            .testTag(testTag),
        shape = CircleShape,
        color = containerColor,
        border = BorderStroke(1.2.dp, borderColor)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = iconTint,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Composable
fun RoyalPanel(
    modifier: Modifier = Modifier,
    borderColor: Color = RoyalColors.Gold.copy(alpha = 0.45f),
    containerColor: Color = RoyalColors.NavySurface.copy(alpha = 0.94f),
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(22.dp),
        color = containerColor,
        border = BorderStroke(1.4.dp, borderColor),
        tonalElevation = 6.dp
    ) {
        Column(
            modifier = Modifier.padding(contentPadding),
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
    accentColor: Color = RoyalColors.Gold,
    closeTestTag: String = "dialog_close_button"
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(accentColor.copy(alpha = 0.18f))
                    .border(1.dp, accentColor.copy(alpha = 0.6f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(20.dp)
                )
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
            Icon(
                imageVector = Icons.Filled.Star,
                contentDescription = null,
                tint = if (active) RoyalColors.Gold else RoyalColors.NavyElevated,
                modifier = Modifier.size(starSize)
            )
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
        count > 0 -> RoyalColors.Gold.copy(alpha = 0.55f)
        else -> RoyalColors.Slate.copy(alpha = 0.25f)
    }
    val bg = when {
        selected -> RoyalColors.Gold.copy(alpha = 0.22f)
        count > 0 -> RoyalColors.NavyElevated
        else -> RoyalColors.NavySurface.copy(alpha = 0.55f)
    }
    val shape = RoundedCornerShape(16.dp)
    Box(
        modifier = modifier
            .defaultMinSize(minWidth = 64.dp, minHeight = 64.dp)
            .clip(shape)
            .background(bg)
            .border(if (selected) 2.dp else 1.2.dp, border, shape)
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
                    modifier = Modifier.size(34.dp)
                )
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (count > 0) RoyalColors.Gold else RoyalColors.NavyDeep)
                        .border(1.dp, RoyalColors.NavyDeep, CircleShape)
                        .padding(horizontal = 5.dp, vertical = 1.dp)
                ) {
                    Text(
                        text = count.toString(),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (count > 0) RoyalColors.NavyDeep else RoyalColors.Slate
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
