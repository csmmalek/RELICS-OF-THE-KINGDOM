package com.example.ui.components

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
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.model.PowerUpType
import com.example.ui.theme.LocalRoyalColors
import com.example.ui.theme.RoyalCobalt
import com.example.ui.theme.RoyalMidnight
import com.example.ui.theme.RoyalNavy
import com.example.ui.theme.WarmIvory

enum class RoyalButtonStyle {
    PRIMARY_EMERALD,
    SECONDARY_SAPPHIRE,
    GOLD_REWARD,
    CRIMSON_DESTRUCTIVE
}

@Composable
fun RoyalButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: RoyalButtonStyle = RoyalButtonStyle.PRIMARY_EMERALD,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    testTag: String? = null
) {
    val colors = LocalRoyalColors.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.96f else 1f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 450f),
        label = "btnScale"
    )

    val (topCol, midCol, lipCol, borderCol, textCol) = when {
        !enabled -> Tuple5(
            Color(0xFF424E66),
            Color(0xFF323C50),
            Color(0xFF202736),
            Color(0xFF5A6782),
            Color(0xFF9AA7C0)
        )
        style == RoyalButtonStyle.PRIMARY_EMERALD -> Tuple5(
            colors.emeraldTop, colors.emerald, colors.emeraldDark, colors.goldBright, WarmIvory
        )
        style == RoyalButtonStyle.SECONDARY_SAPPHIRE -> Tuple5(
            colors.sapphireTop, colors.sapphire, colors.sapphireDark, colors.gold, WarmIvory
        )
        style == RoyalButtonStyle.GOLD_REWARD -> Tuple5(
            colors.goldBright, colors.gold, colors.goldDeep, WarmIvory, RoyalMidnight
        )
        else -> Tuple5(
            colors.crimsonTop, colors.crimson, colors.crimsonDark, colors.gold, WarmIvory
        )
    }

    val shape = RoundedCornerShape(16.dp)
    val baseMod = modifier
        .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
        .graphicsLayer(scaleX = scale, scaleY = scale)
        .defaultMinSize(minHeight = 52.dp)
        .shadow(elevation = if (enabled) 8.dp else 2.dp, shape = shape)
        .clip(shape)
        .background(lipCol)
        .clickable(
            enabled = enabled,
            interactionSource = interactionSource,
            indication = null,
            onClick = onClick
        )

    Box(modifier = baseMod) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = if (pressed) 2.dp else 5.dp)
                .clip(shape)
                .background(Brush.verticalGradient(listOf(topCol, midCol)))
                .border(BorderStroke(1.5.dp, borderCol.copy(alpha = 0.85f)), shape)
                .padding(horizontal = 20.dp, vertical = 12.dp),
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
                        tint = textCol,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                }
                Text(
                    text = text,
                    color = textCol,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

private data class Tuple5<A, B, C, D, E>(val a: A, val b: B, val c: C, val d: D, val e: E)

@Composable
fun RoyalCircleIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 48.dp,
    tint: Color = WarmIvory,
    containerColor: Color = RoyalCobalt,
    testTag: String? = null
) {
    val colors = LocalRoyalColors.current
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = containerColor,
        border = BorderStroke(1.5.dp, colors.gold.copy(alpha = 0.85f)),
        shadowElevation = 6.dp,
        modifier = modifier
            .size(size)
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = tint,
                modifier = Modifier.size(size * 0.52f)
            )
        }
    }
}

@Composable
fun RoyalPanel(
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(18.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = LocalRoyalColors.current
    val shape = RoundedCornerShape(24.dp)
    Surface(
        shape = shape,
        color = RoyalNavy,
        border = BorderStroke(2.dp, colors.gold),
        shadowElevation = 14.dp,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .background(Brush.verticalGradient(listOf(RoyalCobalt, RoyalNavy)))
                .padding(contentPadding),
            content = content
        )
    }
}

@Composable
fun RoyalDialogHeader(
    title: String,
    modifier: Modifier = Modifier
) {
    val colors = LocalRoyalColors.current
    val shape = RoundedCornerShape(16.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Brush.horizontalGradient(listOf(colors.crimsonDark, colors.crimson, colors.crimsonDark)))
            .border(BorderStroke(1.5.dp, colors.goldBright), shape)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = title,
            color = WarmIvory,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun PowerUpSocketButton(
    powerUpType: PowerUpType,
    count: Int,
    isActive: Boolean,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String? = null
) {
    val colors = LocalRoyalColors.current
    val borderColor = if (isActive) colors.emeraldTop else colors.gold
    val bgColor = if (isActive) colors.emeraldDark else RoyalCobalt

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .semantics { contentDescription = label }
    ) {
        Box(contentAlignment = Alignment.BottomEnd) {
            Surface(
                onClick = onClick,
                enabled = count > 0,
                shape = CircleShape,
                color = bgColor,
                border = BorderStroke(if (isActive) 3.dp else 2.dp, borderColor),
                shadowElevation = 6.dp,
                modifier = Modifier.size(58.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.padding(10.dp)
                ) {
                    PowerUpArtwork(
                        powerUpType = powerUpType,
                        modifier = Modifier.size(36.dp)
                    )
                }
            }

            Box(
                modifier = Modifier
                    .offset(x = 2.dp, y = 2.dp)
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(if (count > 0) colors.crimson else Color(0xFF47536B))
                    .border(1.5.dp, colors.goldBright, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = count.toString(),
                    color = WarmIvory,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun StarRatingRow(
    stars: Int,
    starSize: Dp = 24.dp,
    modifier: Modifier = Modifier
) {
    val colors = LocalRoyalColors.current
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (i in 1..3) {
            val filled = i <= stars
            Icon(
                imageVector = if (filled) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                contentDescription = null,
                tint = if (filled) colors.goldBright else colors.mutedText.copy(alpha = 0.55f),
                modifier = Modifier.size(starSize)
            )
        }
    }
}

@Composable
fun RoyalOverlayBackdrop(
    onDismiss: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = Modifier
            .background(RoyalMidnight.copy(alpha = 0.78f))
            .then(
                if (onDismiss != null) {
                    Modifier.clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onDismiss
                    )
                } else Modifier
            ),
        contentAlignment = Alignment.Center,
        content = content
    )
}
