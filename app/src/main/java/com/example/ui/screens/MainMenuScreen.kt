package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material.icons.rounded.Whatshot
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AvatarCatalog
import com.example.data.LevelCatalog
import com.example.model.AccountStatus
import com.example.model.PieceType
import com.example.ui.GameUiState
import com.example.ui.components.BackgroundMood
import com.example.ui.components.KingMascotCanvas
import com.example.ui.components.KingMood
import com.example.ui.components.PieceArtwork
import com.example.ui.components.RoyalAnimatedBackground
import com.example.ui.components.RoyalButton
import com.example.ui.components.RoyalButtonStyle
import com.example.ui.components.RoyalCircleIconButton
import com.example.ui.components.RoyalPanel
import com.example.ui.theme.LocalRoyalColors
import com.example.ui.theme.RoyalCobalt
import com.example.ui.theme.RoyalNavy
import com.example.ui.theme.WarmIvory

@Composable
fun MainMenuScreen(
    uiState: GameUiState,
    isDeveloper: Boolean,
    onPlayMap: () -> Unit,
    onQuickPlayCurrent: () -> Unit,
    onOpenNightmareHub: () -> Unit,
    onOpenOnlineHub: () -> Unit,
    onOpenAvatarPicker: () -> Unit,
    onOpenAuthPrompt: () -> Unit,
    onOpenShop: () -> Unit,
    onOpenDaily: () -> Unit,
    onOpenQuests: () -> Unit,
    onOpenRelicHall: () -> Unit,
    onOpenSettings: () -> Unit,
    onToggleSound: () -> Unit
) {
    val strings = uiState.strings
    val colors = LocalRoyalColors.current
    val soundOn = uiState.settings.musicEnabled || uiState.settings.sfxEnabled
    val avatar = AvatarCatalog.avatarById(uiState.profile.equippedAvatarId)

    Box(modifier = Modifier.fillMaxSize()) {
        RoyalAnimatedBackground(
            mood = BackgroundMood.COURTYARD,
            graphicsQuality = uiState.settings.graphicsQuality
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 18.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatusPill(
                        icon = Icons.Rounded.Star,
                        value = "${uiState.profile.totalStars}/${LevelCatalog.levels.size * 3}",
                        tint = colors.goldBright
                    )
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = RoyalCobalt.copy(alpha = 0.92f),
                        border = BorderStroke(1.5.dp, colors.gold)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            PieceArtwork(pieceType = PieceType.GOLDEN_CROWN, modifier = Modifier.size(18.dp))
                            Text(text = uiState.profile.coins.toString(), color = WarmIvory, style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    RoyalCircleIconButton(
                        icon = if (soundOn) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff,
                        contentDescription = strings.sfxToggle,
                        onClick = onToggleSound,
                        testTag = "menu_sound_toggle"
                    )
                    RoyalCircleIconButton(
                        icon = Icons.Rounded.Settings,
                        contentDescription = strings.settings,
                        onClick = onOpenSettings,
                        testTag = "menu_settings_icon"
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            // Player Identity Strip (Avatar + Name + Guest/Google/Dev Badge)
            Surface(
                onClick = onOpenAvatarPicker,
                shape = RoundedCornerShape(18.dp),
                color = RoyalNavy.copy(alpha = 0.92f),
                border = BorderStroke(1.5.dp, colors.gold.copy(alpha = 0.8f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp)
                    .testTag("menu_identity_card")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Image(
                        painter = painterResource(id = avatar.drawableRes),
                        contentDescription = strings.avatarsTitle,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .border(2.dp, colors.goldBright, CircleShape)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = uiState.profile.displayName.ifBlank { strings.gameTitle },
                            color = WarmIvory,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        val statusBadge = when {
                            isDeveloper -> strings.devTag
                            uiState.accountStatus == AccountStatus.VIP -> strings.vipTag
                            uiState.isSignedIn -> strings.linkedGoogleBadge
                            else -> strings.guestModeBadge
                        }
                        Text(
                            text = statusBadge,
                            color = if (uiState.isSignedIn) colors.emeraldTop else colors.goldBright,
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (!uiState.isSignedIn) {
                        Surface(
                            onClick = onOpenAuthPrompt,
                            shape = RoundedCornerShape(12.dp),
                            color = colors.emeraldDark,
                            border = BorderStroke(1.dp, colors.goldBright),
                            modifier = Modifier.testTag("menu_link_google_chip")
                        ) {
                            Text(
                                text = strings.linkGoogleTitle,
                                color = WarmIvory,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }

            if (uiState.accountStatus == AccountStatus.SUSPENDED) {
                Spacer(Modifier.height(6.dp))
                BannerPill(
                    icon = Icons.Rounded.Warning,
                    text = strings.accountSuspendedNotice,
                    bgColor = colors.crimsonDark,
                    onClick = null
                )
            } else if (uiState.announcementText.isNotBlank()) {
                Spacer(Modifier.height(6.dp))
                BannerPill(
                    icon = Icons.Rounded.Campaign,
                    text = uiState.announcementText,
                    bgColor = RoyalCobalt,
                    onClick = onOpenOnlineHub
                )
            } else if (!uiState.isSignedIn) {
                Spacer(Modifier.height(6.dp))
                BannerPill(
                    icon = Icons.Rounded.Campaign,
                    text = strings.guestTrialBanner(uiState.guestMaxLevel),
                    bgColor = RoyalCobalt.copy(alpha = 0.9f),
                    onClick = onOpenAuthPrompt
                )
            }

            Spacer(Modifier.weight(0.35f))

            // King Showcase
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                PieceArtwork(pieceType = PieceType.ROYAL_SHIELD, modifier = Modifier.size(44.dp))
                KingMascotCanvas(mood = KingMood.HAPPY, modifier = Modifier.size(124.dp))
                PieceArtwork(pieceType = PieceType.MAGIC_POTION, modifier = Modifier.size(44.dp))
            }

            Spacer(Modifier.height(8.dp))

            // Title Crest
            RoyalPanel(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 460.dp)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = strings.gameTitle,
                        color = colors.goldBright,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = strings.gameSubtitle,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.titleSmall,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            // Meta Feature Strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 460.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MenuHubChip(
                    icon = Icons.Rounded.ShoppingBag,
                    label = strings.shopTitle,
                    badge = false,
                    onClick = onOpenShop,
                    modifier = Modifier.weight(1f),
                    testTag = "menu_shop_button"
                )
                MenuHubChip(
                    icon = Icons.Rounded.CardGiftcard,
                    label = strings.dailyTitle,
                    badge = uiState.isDailyRewardReady,
                    onClick = onOpenDaily,
                    modifier = Modifier.weight(1f),
                    testTag = "menu_daily_button"
                )
                MenuHubChip(
                    icon = Icons.Rounded.EmojiEvents,
                    label = strings.questsTab,
                    badge = uiState.claimableTasksCount > 0,
                    onClick = onOpenQuests,
                    modifier = Modifier.weight(1f),
                    testTag = "menu_quests_button"
                )
                MenuHubChip(
                    icon = Icons.Rounded.AutoAwesome,
                    label = strings.relicHallTitle,
                    badge = false,
                    onClick = onOpenRelicHall,
                    modifier = Modifier.weight(1f),
                    testTag = "menu_relics_button"
                )
            }

            Spacer(Modifier.weight(0.45f))

            // Primary Action Stack
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 440.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                RoyalButton(
                    text = "${strings.play} • ${strings.levelPrefix(uiState.profile.highestUnlockedLevel)}",
                    onClick = onQuickPlayCurrent,
                    style = RoyalButtonStyle.PRIMARY_EMERALD,
                    icon = Icons.Rounded.PlayArrow,
                    testTag = "menu_play_button"
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    RoyalButton(
                        text = strings.levelMapTitle,
                        onClick = onPlayMap,
                        style = RoyalButtonStyle.SECONDARY_SAPPHIRE,
                        icon = Icons.Rounded.Map,
                        modifier = Modifier.weight(1f),
                        testTag = "menu_map_button"
                    )
                    RoyalButton(
                        text = strings.nightmareModeTitle,
                        onClick = onOpenNightmareHub,
                        style = RoyalButtonStyle.CRIMSON_DESTRUCTIVE,
                        icon = Icons.Rounded.Whatshot,
                        modifier = Modifier.weight(1f),
                        testTag = "menu_nightmare_button"
                    )
                }
                RoyalButton(
                    text = strings.onlineHubTitle,
                    onClick = onOpenOnlineHub,
                    style = RoyalButtonStyle.GOLD_REWARD,
                    icon = Icons.Rounded.Public,
                    testTag = "menu_online_button"
                )
            }

            Spacer(Modifier.height(6.dp))
        }
    }
}

@Composable
private fun BannerPill(
    icon: ImageVector,
    text: String,
    bgColor: androidx.compose.ui.graphics.Color,
    onClick: (() -> Unit)?
) {
    val colors = LocalRoyalColors.current
    val mod = Modifier.fillMaxWidth().widthIn(max = 560.dp)
    if (onClick != null) {
        Surface(
            onClick = onClick,
            shape = RoundedCornerShape(12.dp),
            color = bgColor,
            border = BorderStroke(1.dp, colors.gold.copy(alpha = 0.7f)),
            modifier = mod
        ) {
            BannerPillContent(icon, text, colors.goldBright)
        }
    } else {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = bgColor,
            border = BorderStroke(1.dp, colors.gold.copy(alpha = 0.7f)),
            modifier = mod
        ) {
            BannerPillContent(icon, text, colors.goldBright)
        }
    }
}

@Composable
private fun BannerPillContent(icon: ImageVector, text: String, tint: androidx.compose.ui.graphics.Color) {
    Row(
        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(16.dp))
        Text(
            text = text,
            color = WarmIvory,
            style = MaterialTheme.typography.labelSmall,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun MenuHubChip(
    icon: ImageVector,
    label: String,
    badge: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String
) {
    val colors = LocalRoyalColors.current
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = RoyalCobalt.copy(alpha = 0.94f),
        border = BorderStroke(1.5.dp, colors.gold.copy(alpha = 0.85f)),
        shadowElevation = 6.dp,
        modifier = modifier.testTag(testTag)
    ) {
        Box(modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp)) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(icon, contentDescription = label, tint = colors.goldBright, modifier = Modifier.size(22.dp))
                Spacer(Modifier.height(3.dp))
                Text(
                    text = label,
                    color = WarmIvory,
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
            }
            if (badge) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(9.dp)
                        .clip(CircleShape)
                        .background(colors.emeraldTop)
                )
            }
        }
    }
}

@Composable
private fun StatusPill(
    icon: ImageVector,
    value: String,
    tint: androidx.compose.ui.graphics.Color
) {
    val colors = LocalRoyalColors.current
    Surface(
        shape = RoundedCornerShape(50),
        color = RoyalCobalt.copy(alpha = 0.92f),
        border = BorderStroke(1.5.dp, colors.gold)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
            Text(text = value, color = WarmIvory, style = MaterialTheme.typography.labelLarge)
        }
    }
}
