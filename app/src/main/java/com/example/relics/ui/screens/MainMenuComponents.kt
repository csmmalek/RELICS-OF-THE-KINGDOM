package com.example.relics.ui.screens

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.R
import com.example.relics.model.FeaturedCampaignSpec
import com.example.relics.storage.rememberRemoteEventBitmap
import com.example.relics.ui.components.CloudMediaArtwork
import com.example.relics.ui.theme.RoyalColors

/**
 * Interactive press bounce with soft golden sheen and spring recoil on release.
 */
internal fun Modifier.royalPressBounce(
    enabled: Boolean = true,
    reduceMotion: Boolean = false,
    pressedScale: Float = 0.955f,
    highlightAlpha: Float = 0.16f,
    onClick: () -> Unit
): Modifier = composed {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled && !reduceMotion) pressedScale else 1f,
        animationSpec = spring(stiffness = 620f, dampingRatio = 0.62f),
        label = "royalPressScale"
    )
    val glowAlpha by animateFloatAsState(
        targetValue = if (pressed && enabled) highlightAlpha else 0f,
        animationSpec = tween(durationMillis = 120),
        label = "royalPressGlow"
    )

    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .clickable(
            enabled = enabled,
            interactionSource = interactionSource,
            indication = ripple(color = RoyalColors.GoldBright),
            onClick = onClick
        )
        .drawWithContent {
            drawContent()
            if (glowAlpha > 0.005f) {
                drawRect(
                    brush = Brush.verticalGradient(
                        listOf(
                            Color.White.copy(alpha = glowAlpha),
                            RoyalColors.GoldBright.copy(alpha = glowAlpha * 0.55f)
                        )
                    )
                )
            }
        }
}

/**
 * Diagonal gloss/shimmer sweep painted cleanly in draw phase without recomposition.
 */
internal fun Modifier.royalShimmerSweep(
    active: Boolean = true,
    reduceMotion: Boolean = false,
    durationMillis: Int = 3400,
    delayOffsetFraction: Float = 0f,
    tint: Color = Color.White
): Modifier = composed {
    if (!active || reduceMotion) return@composed this
    val transition = rememberInfiniteTransition(label = "shimmerTransition")
    val phase by transition.animateFloat(
        initialValue = -0.35f,
        targetValue = 1.45f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = durationMillis, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmerPhase"
    )
    this.drawWithContent {
        drawContent()
        val shifted = ((phase + delayOffsetFraction + 0.35f) % 1.80f) - 0.35f
        if (shifted in -0.25f..1.25f) {
            val w = size.width
            val h = size.height
            val cx = w * shifted
            val band = (w * 0.24f).coerceAtLeast(36f)
            drawRect(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.Transparent,
                        tint.copy(alpha = 0.12f),
                        tint.copy(alpha = 0.30f),
                        tint.copy(alpha = 0.12f),
                        Color.Transparent
                    ),
                    start = Offset(cx - band, 0f),
                    end = Offset(cx + band * 0.4f, h)
                )
            )
        }
    }
}

@Composable
internal fun rememberPulseScale(
    active: Boolean,
    reduceMotion: Boolean,
    minScale: Float = 1f,
    maxScale: Float = 1.028f,
    durationMillis: Int = 1250
): Float {
    if (!active || reduceMotion) return 1f
    val transition = rememberInfiniteTransition(label = "pulseTransition")
    val value by transition.animateFloat(
        initialValue = minScale,
        targetValue = maxScale,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = durationMillis, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )
    return value
}

@Composable
private fun HomeCloudIcon(
    @DrawableRes res: Int,
    description: String?,
    modifier: Modifier
) {
    val path = when (res) {
        R.drawable.home_ic_ra_coin -> "hub/coin_gold.webp"
        R.drawable.home_ic_rs_cash -> "hub/cash.webp"
        R.drawable.home_ic_star_coin -> "hub/star_gold.webp"
        R.drawable.home_ic_castle_map, R.drawable.home_ic_nav_home -> "hub/castle_small.webp"
        R.drawable.home_ic_rescue_sword -> "hub/sword.webp"
        R.drawable.home_ic_online_trophy, R.drawable.home_ic_nav_trophies -> "hub/trophy_blue.webp"
        R.drawable.home_ic_live_compass -> "hub/compass.webp"
        R.drawable.home_ic_vault_chest, R.drawable.home_ic_daily_chest -> "hub/chest_gold.webp"
        R.drawable.home_ic_pass_ticket -> "hub/ticket.webp"
        R.drawable.home_ic_album_book, R.drawable.home_ic_nav_cards -> "hub/cards.webp"
        R.drawable.home_ic_shop_cart, R.drawable.home_ic_nav_shop -> "hub/cart.webp"
        R.drawable.home_ic_quests_scroll, R.drawable.home_ic_nav_quests -> "hub/scroll.webp"
        R.drawable.home_ic_relic_hall -> "hub/chest_gems.webp"
        R.drawable.home_ic_mailbox_letter -> "hub/envelope.webp"
        R.drawable.home_ic_redeem_gift -> "hub/gift.webp"
        R.drawable.home_ic_support_heart -> "hub/heart_frame.webp"
        R.drawable.home_ic_play_star -> "hub/hero_crown.webp"
        else -> null
    }
    if (path == null) {
        Image(painter = painterResource(res), contentDescription = description, contentScale = ContentScale.Fit, modifier = modifier)
    } else {
        CloudMediaArtwork(path, res, modifier, description, ContentScale.Fit)
    }
}

@Composable
internal fun RoyalCurrencyBarPill(
    @DrawableRes barRes: Int,
    @DrawableRes iconRes: Int,
    valueText: String,
    modifier: Modifier = Modifier,
    reduceMotion: Boolean = false
) {
    Box(
        modifier = modifier
            .height(40.dp)
            .clip(RoundedCornerShape(18.dp))
            .royalShimmerSweep(active = true, reduceMotion = reduceMotion, durationMillis = 4800),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(barRes),
            contentDescription = null,
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.fillMaxSize()
        )
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = 10.dp, end = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = valueText,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp,
                        shadow = Shadow(color = Color(0xCC060C18), offset = Offset(0f, 1.5f), blurRadius = 2f)
                    ),
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(4.dp))
                HomeCloudIcon(iconRes, null, Modifier.size(24.dp))
            }
        }
    }
}

@Composable
internal fun HomeStatusScrollBanner(
    text: String,
    isMaintenance: Boolean,
    reduceMotion: Boolean,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 46.dp)
            .royalShimmerSweep(
                active = !isMaintenance,
                reduceMotion = reduceMotion,
                durationMillis = 4400,
                delayOffsetFraction = 0.25f,
                tint = RoyalColors.GoldBright
            ),
        contentAlignment = Alignment.Center
    ) {
        CloudMediaArtwork(
            path = "ice/ice_banner.webp",
            fallbackRes = R.drawable.home_bar_status_scroll,
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.matchParentSize()
        )
        if (isMaintenance) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .padding(horizontal = 10.dp, vertical = 4.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(RoyalColors.CrimsonDeep.copy(alpha = 0.45f))
            )
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.Bold,
                color = if (isMaintenance) Color(0xFFFFD5D5) else RoyalColors.Cream,
                shadow = Shadow(color = Color(0xCC060C18), offset = Offset(0f, 1.5f), blurRadius = 2f)
            ),
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 28.dp, vertical = 9.dp)
        )
    }
}

@Composable
internal fun RoyalSpriteActionButton(
    text: String,
    @DrawableRes frameRes: Int,
    @DrawableRes iconRes: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    reduceMotion: Boolean = false,
    pulse: Boolean = false,
    shimmer: Boolean = false,
    darkText: Boolean = false,
    height: Dp = 56.dp,
    topContentPadding: Dp = 0.dp,
    shadowColor: Color = Color(0xCC081020),
    testTag: String
) {
    val pulseScale = rememberPulseScale(
        active = pulse,
        reduceMotion = reduceMotion,
        minScale = 1f,
        maxScale = 1.028f,
        durationMillis = 1200
    )

    Box(
        modifier = modifier
            .height(height)
            .graphicsLayer {
                scaleX = pulseScale
                scaleY = pulseScale
            }
            .clip(RoundedCornerShape(16.dp))
            .royalPressBounce(reduceMotion = reduceMotion, onClick = onClick)
            .royalShimmerSweep(
                active = shimmer,
                reduceMotion = reduceMotion,
                durationMillis = 3200,
                tint = Color.White
            )
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Image(painter = painterResource(frameRes), contentDescription = null, contentScale = ContentScale.FillBounds, modifier = Modifier.fillMaxSize())
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = topContentPadding, start = 12.dp, end = 12.dp, bottom = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
                HomeCloudIcon(iconRes, null, Modifier.size(26.dp))
            Spacer(Modifier.width(7.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.sp,
                    color = if (darkText) Color(0xFF311B00) else Color.White,
                    shadow = if (darkText) null else Shadow(
                        color = shadowColor,
                        offset = Offset(0f, 2f),
                        blurRadius = 3f
                    )
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
internal fun RoyalEventStripButton(
    title: String,
    badge: String,
    @DrawableRes frameRes: Int,
    @DrawableRes iconRes: Int,
    badgeColor: Color,
    badgeTextColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    reduceMotion: Boolean = false,
    pulseBadge: Boolean = false,
    testTag: String
) {
    val badgePulse = rememberPulseScale(
        active = pulseBadge,
        reduceMotion = reduceMotion,
        minScale = 1f,
        maxScale = 1.09f,
        durationMillis = 900
    )

    Box(
        modifier = modifier
            .height(60.dp)
            .clip(RoundedCornerShape(16.dp))
            .royalPressBounce(reduceMotion = reduceMotion, onClick = onClick)
            .royalShimmerSweep(
                active = pulseBadge,
                reduceMotion = reduceMotion,
                durationMillis = 3600,
                tint = RoyalColors.GoldBright
            )
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        CloudMediaArtwork(
            path = "ice/ice_plate_wide.webp",
            fallbackRes = frameRes,
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.fillMaxSize()
        )
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 8.dp, bottom = 5.dp, start = 11.dp, end = 11.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            HomeCloudIcon(iconRes, null, Modifier.size(30.dp))
            Spacer(Modifier.width(7.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    shadow = Shadow(color = Color(0xCC060C18), offset = Offset(0f, 1.5f), blurRadius = 2f)
                ),
                color = RoyalColors.Cream,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(5.dp))
            Box(
                modifier = Modifier
                    .graphicsLayer {
                        scaleX = badgePulse
                        scaleY = badgePulse
                    }
                    .clip(RoundedCornerShape(11.dp))
                    .background(badgeColor)
                    .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(11.dp))
                    .padding(horizontal = 7.dp, vertical = 2.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = badge,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 10.sp
                    ),
                    color = badgeTextColor,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
internal fun RoyalMenuGridCard(
    title: String,
    @DrawableRes frameRes: Int,
    @DrawableRes iconRes: Int,
    badgeText: String?,
    badgeBgColor: Color,
    badgeTextColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    cardHeight: Dp = 104.dp,
    iconSize: Dp = 42.dp,
    topClearance: Dp = 12.dp,
    shimmer: Boolean = false,
    pulseBadge: Boolean = false,
    reduceMotion: Boolean = false,
    testTag: String
) {
    val badgePulse = rememberPulseScale(
        active = pulseBadge && badgeText != null,
        reduceMotion = reduceMotion,
        minScale = 1f,
        maxScale = 1.11f,
        durationMillis = 850
    )

    Box(
        modifier = modifier
            .height(cardHeight)
            .clip(RoundedCornerShape(16.dp))
            .royalPressBounce(reduceMotion = reduceMotion, onClick = onClick)
            .royalShimmerSweep(
                active = shimmer,
                reduceMotion = reduceMotion,
                durationMillis = 3800,
                delayOffsetFraction = 0.45f,
                tint = RoyalColors.GoldBright
            )
            .testTag(testTag)
    ) {
        CloudMediaArtwork(
            path = "ice/ice_frame_royal.webp",
            fallbackRes = frameRes,
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.fillMaxSize()
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = topClearance, bottom = 7.dp, start = 6.dp, end = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            HomeCloudIcon(
                iconRes,
                title,
                Modifier.weight(1f).size(iconSize)
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.5.sp,
                    lineHeight = 12.sp,
                    shadow = Shadow(color = Color(0xDD050A14), offset = Offset(0f, 1.5f), blurRadius = 2f)
                ),
                color = RoyalColors.Cream,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (badgeText != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 8.dp, end = 7.dp)
                    .zIndex(2f)
                    .graphicsLayer {
                        scaleX = badgePulse
                        scaleY = badgePulse
                    }
                    .clip(RoundedCornerShape(50))
                    .background(badgeBgColor)
                    .border(1.2.dp, Color(0xFF0A1426), RoundedCornerShape(50))
                    .padding(horizontal = 6.dp, vertical = 1.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = badgeText,
                    fontSize = 9.5.sp,
                    lineHeight = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = badgeTextColor,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
internal fun HomeBottomNav(
    isAr: Boolean,
    reduceMotion: Boolean,
    questsBadge: Int,
    achievementsBadge: Int,
    onQuests: () -> Unit,
    onCards: () -> Unit,
    onAchievements: () -> Unit,
    onShop: () -> Unit,
    modifier: Modifier = Modifier
) {
    data class NavTab(
        val label: String,
        @DrawableRes val iconRes: Int,
        val badge: Int,
        val tag: String,
        val selected: Boolean,
        val onClick: () -> Unit
    )

    val tabs = listOf(
        NavTab(if (isAr) "المهام" else "Quests", R.drawable.home_ic_nav_quests, questsBadge, "nav_quests", false, onQuests),
        NavTab(if (isAr) "البطاقات" else "Cards", R.drawable.home_ic_nav_cards, 0, "nav_cards", false, onCards),
        NavTab(if (isAr) "الرئيسية" else "Home", R.drawable.home_ic_nav_home, 0, "nav_home", true) {},
        NavTab(if (isAr) "الإنجازات" else "Trophies", R.drawable.home_ic_nav_trophies, achievementsBadge, "nav_achievements", false, onAchievements),
        NavTab(if (isAr) "المتجر" else "Shop", R.drawable.home_ic_nav_shop, 0, "nav_shop", false, onShop)
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 8.dp, vertical = 6.dp)
            .height(74.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        CloudMediaArtwork(
            path = "ice/ice_banner.webp",
            fallbackRes = R.drawable.home_bottom_nav_bar,
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.fillMaxSize()
        )
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 11.dp, bottom = 5.dp, start = 8.dp, end = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            tabs.forEach { t ->
                val badgePulse = rememberPulseScale(
                    active = t.badge > 0,
                    reduceMotion = reduceMotion,
                    minScale = 1f,
                    maxScale = 1.12f,
                    durationMillis = 900
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .padding(horizontal = 2.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (t.selected) {
                                    Brush.verticalGradient(
                                        listOf(
                                            RoyalColors.GoldBright.copy(alpha = 0.24f),
                                            RoyalColors.Cyan.copy(alpha = 0.14f)
                                        )
                                    )
                                } else {
                                    Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent))
                                }
                            )
                            .then(
                                if (t.selected) {
                                    Modifier.border(1.2.dp, RoyalColors.GoldBright.copy(alpha = 0.65f), RoundedCornerShape(12.dp))
                                } else Modifier
                            )
                            .royalPressBounce(enabled = !t.selected, reduceMotion = reduceMotion, onClick = t.onClick)
                            .defaultMinSize(minHeight = 48.dp)
                            .padding(vertical = 3.dp)
                            .testTag(t.tag),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        if (t.selected) {
                            Box(
                                modifier = Modifier.size(48.dp).clip(CircleShape)
                                    .background(Brush.verticalGradient(listOf(RoyalColors.Cyan, RoyalColors.NavyCard)))
                                    .border(2.dp, RoyalColors.GoldBright, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                HomeCloudIcon(t.iconRes, t.label, Modifier.size(32.dp))
                            }
                        } else {
                            HomeCloudIcon(t.iconRes, t.label, Modifier.size(26.dp))
                        }
                        Text(
                            text = t.label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 10.sp
                            ),
                            color = if (t.selected) RoyalColors.GoldBright else RoyalColors.Cream,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (t.badge > 0) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(top = 1.dp, end = 6.dp)
                                .zIndex(2f)
                                .graphicsLayer {
                                    scaleX = badgePulse
                                    scaleY = badgePulse
                                }
                                .defaultMinSize(minWidth = 18.dp, minHeight = 16.dp)
                                .clip(RoundedCornerShape(50))
                                .background(RoyalColors.Crimson)
                                .border(1.dp, Color(0xFF0A1426), RoundedCornerShape(50))
                                .padding(horizontal = 4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (t.badge > 9) "9+" else "${t.badge}",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                color = Color.White,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun FeaturedCampaignEntryBanner(
    campaign: FeaturedCampaignSpec,
    isAr: Boolean,
    readyRewardsCount: Int,
    reduceMotion: Boolean = false,
    onEnter: () -> Unit
) {
    val accent = remember(campaign.accentColorHex) {
        parseHexColorSafely(campaign.accentColorHex, RoyalColors.Gold)
    }
    val secondary = remember(campaign.secondaryColorHex) {
        parseHexColorSafely(campaign.secondaryColorHex, RoyalColors.Cyan)
    }
    val surfaceTint = remember(campaign.surfaceTintHex) {
        parseHexColorSafely(campaign.surfaceTintHex, RoyalColors.NavyCard)
    }
    val heroRes = eventHeroDrawableRes(campaign.heroArtwork)
    val remoteHeroBitmap = rememberRemoteEventBitmap(campaign.heroImageUrl)
    val badgeIcon = eventPresetIcon(campaign.iconPreset)
    val badgeText = if (isAr) campaign.badgeAr else campaign.badgeEn
    val titleText = if (isAr) campaign.titleAr else campaign.titleEn
    val subtitleText = if (isAr) campaign.subtitleAr else campaign.subtitleEn
    val ctaText = if (isAr) campaign.ctaLabelAr else campaign.ctaLabelEn

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .royalPressBounce(reduceMotion = reduceMotion, onClick = onEnter)
            .royalShimmerSweep(active = readyRewardsCount > 0, reduceMotion = reduceMotion, tint = accent)
            .testTag("menu_featured_campaign_banner"),
        shape = RoundedCornerShape(20.dp),
        color = surfaceTint,
        border = BorderStroke(1.6.dp, accent.copy(alpha = 0.85f)),
        tonalElevation = 6.dp
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            if (remoteHeroBitmap != null) {
                Image(
                    bitmap = remoteHeroBitmap,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize(),
                    alpha = 0.30f
                )
            } else {
                Image(
                    painter = painterResource(heroRes),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize(),
                    alpha = 0.24f
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                surfaceTint.copy(alpha = 0.92f),
                                surfaceTint.copy(alpha = 0.72f)
                            )
                        )
                    )
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(accent.copy(alpha = 0.2f))
                        .border(1.4.dp, accent, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(badgeIcon, contentDescription = null, tint = accent, modifier = Modifier.size(22.dp))
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = badgeText,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = secondary
                        )
                        if (readyRewardsCount > 0) {
                            Spacer(Modifier.width(6.dp))
                            Surface(shape = CircleShape, color = RoyalColors.Emerald) {
                                Text(
                                    text = "$readyRewardsCount!",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = RoyalColors.NavyDeep,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                )
                            }
                        }
                    }
                    Text(
                        text = titleText,
                        style = MaterialTheme.typography.titleMedium,
                        color = RoyalColors.Cream,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (subtitleText.isNotBlank()) {
                        Text(
                            text = subtitleText,
                            style = MaterialTheme.typography.bodySmall,
                            color = RoyalColors.CreamMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Spacer(Modifier.width(8.dp))
                Surface(shape = RoundedCornerShape(12.dp), color = accent) {
                    Text(
                        text = ctaText,
                        style = MaterialTheme.typography.labelLarge,
                        color = RoyalColors.NavyDeep,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                    )
                }
            }
        }
    }
}
