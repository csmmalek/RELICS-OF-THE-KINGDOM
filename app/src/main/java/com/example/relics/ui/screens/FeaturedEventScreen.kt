package com.example.relics.ui.screens

import android.graphics.Color as AndroidColor
import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.relics.data.LevelCatalog
import com.example.relics.model.CloudUiState
import com.example.relics.model.EventUiHeroArtwork
import com.example.relics.model.EventUiIconPreset
import com.example.relics.model.FeaturedCampaignSpec
import com.example.relics.model.GameLanguage
import com.example.relics.model.PowerUpType
import com.example.relics.storage.rememberRemoteEventBitmap
import com.example.relics.ui.components.RoyalAnimatedBackground
import com.example.relics.ui.components.RoyalButton
import com.example.relics.ui.components.RoyalButtonTone
import com.example.relics.ui.components.RoyalCircleIconButton
import com.example.relics.ui.components.RoyalPanel
import com.example.relics.ui.theme.RoyalColors
import com.example.relics.viewmodel.GameViewModel

internal fun parseHexColorSafely(rawHex: String, fallback: Color): Color =
    runCatching { Color(AndroidColor.parseColor(rawHex)) }.getOrDefault(fallback)

@DrawableRes
internal fun eventHeroDrawableRes(preset: EventUiHeroArtwork): Int = when (preset) {
    EventUiHeroArtwork.COURTYARD -> R.drawable.img_kingdom_courtyard
    EventUiHeroArtwork.KINGDOM_MAP -> R.drawable.img_kingdom_map_bg
    EventUiHeroArtwork.ROYAL_KING -> R.drawable.img_king_royal
    EventUiHeroArtwork.EMERALD_QUEEN -> R.drawable.img_avatar_queen
    EventUiHeroArtwork.BASTION_KNIGHT -> R.drawable.img_avatar_knight
    EventUiHeroArtwork.COURT_SORCERESS -> R.drawable.img_avatar_sorceress
    EventUiHeroArtwork.DRAGON_WARDEN -> R.drawable.img_avatar_dragon
}

internal fun eventPresetIcon(preset: EventUiIconPreset): ImageVector = when (preset) {
    EventUiIconPreset.CROWN -> Icons.Filled.EmojiEvents
    EventUiIconPreset.DRAGON -> Icons.Filled.LocalFireDepartment
    EventUiIconPreset.CRYSTAL -> Icons.Filled.AutoAwesome
    EventUiIconPreset.FLAME -> Icons.Filled.LocalFireDepartment
    EventUiIconPreset.TREASURE -> Icons.Filled.Inventory2
    EventUiIconPreset.CASTLE -> Icons.Filled.AccountBalance
    EventUiIconPreset.STAR -> Icons.Filled.Star
}

@Composable
fun FeaturedEventScreen(vm: GameViewModel) {
    BackHandler { vm.navigateToMainMenuDirect() }

    val campaign by vm.featuredCampaign.collectAsStateWithLifecycle()
    val profile by vm.profile.collectAsStateWithLifecycle()
    val settings by vm.settings.collectAsStateWithLifecycle()
    val strings by vm.strings.collectAsStateWithLifecycle()
    val activeEventsState by vm.activeEventsState.collectAsStateWithLifecycle()
    val statusBanner by vm.onlineStatusBanner.collectAsStateWithLifecycle()

    val isAr = settings.language == GameLanguage.AR
    val active = campaign

    RoyalAnimatedBackground(
        graphicsQuality = settings.graphicsQuality,
        reduceMotion = settings.reduceMotion
    ) {
        if (active == null) {
            Box(
                modifier = Modifier.fillMaxSize().padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                RoyalPanel {
                    Text(strings.noEventsYet, style = MaterialTheme.typography.titleMedium, color = RoyalColors.Cream)
                    Spacer(Modifier.height(12.dp))
                    RoyalButton(
                        text = strings.backButton,
                        onClick = { vm.navigateToMainMenuDirect() },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
            return@RoyalAnimatedBackground
        }

        val accentColor = remember(active.accentColorHex) {
            parseHexColorSafely(active.accentColorHex, RoyalColors.Gold)
        }
        val secondaryColor = remember(active.secondaryColorHex) {
            parseHexColorSafely(active.secondaryColorHex, RoyalColors.Cyan)
        }
        val surfaceTint = remember(active.surfaceTintHex) {
            parseHexColorSafely(active.surfaceTintHex, RoyalColors.NavyCard)
        }
        val heroRes = eventHeroDrawableRes(active.heroArtwork)
        val badgeIcon = eventPresetIcon(active.iconPreset)

        val badgeText = if (isAr) active.badgeAr else active.badgeEn
        val titleText = if (isAr) active.titleAr else active.titleEn
        val subtitleText = if (isAr) active.subtitleAr else active.subtitleEn
        val storyText = if (isAr) active.storyAr else active.storyEn
        val scheduleText = if (isAr) active.scheduleLabelAr else active.scheduleLabelEn

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            // Top Event Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(RoyalColors.NavySurface.copy(alpha = 0.94f))
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RoyalCircleIconButton(
                    icon = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = strings.backButton,
                    onClick = { vm.navigateToMainMenuDirect() },
                    testTag = "featured_event_back_button"
                )
                Spacer(Modifier.width(10.dp))
                Icon(badgeIcon, contentDescription = null, tint = accentColor, modifier = Modifier.size(26.dp))
                Spacer(Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = titleText,
                        style = MaterialTheme.typography.titleLarge,
                        color = RoyalColors.Cream,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.labelSmall,
                        color = secondaryColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = accentColor.copy(alpha = 0.2f),
                    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.6f))
                ) {
                    Text(
                        text = "${profile.coins}",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = accentColor,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            if (!statusBanner.isNullOrBlank()) {
                Surface(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = RoyalColors.EmeraldDeep,
                    border = BorderStroke(1.dp, RoyalColors.Emerald)
                ) {
                    Text(
                        text = statusBanner.orEmpty(),
                        style = MaterialTheme.typography.labelLarge,
                        color = RoyalColors.Cream,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                BoxWithConstraints(modifier = Modifier.widthIn(max = 920.dp)) {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        // Hero Event Banner Card
                        Surface(
                            shape = RoundedCornerShape(24.dp),
                            color = surfaceTint,
                            border = BorderStroke(1.8.dp, accentColor.copy(alpha = 0.78f)),
                            tonalElevation = 8.dp
                        ) {
                            Box(modifier = Modifier.fillMaxWidth().height(216.dp)) {
                                val remoteBanner = rememberRemoteEventBitmap(active.heroImageUrl)
                                if (remoteBanner != null) {
                                    Image(
                                        bitmap = remoteBanner,
                                        contentDescription = titleText,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else {
                                    Image(
                                        painter = painterResource(heroRes),
                                        contentDescription = titleText,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.verticalGradient(
                                                colors = listOf(
                                                    surfaceTint.copy(alpha = 0.25f),
                                                    surfaceTint.copy(alpha = 0.76f),
                                                    RoyalColors.NavyDeep.copy(alpha = 0.96f)
                                                )
                                            )
                                        )
                                )
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(14.dp)
                                        .size(54.dp)
                                        .clip(CircleShape)
                                        .background(RoyalColors.NavyDeep.copy(alpha = 0.75f))
                                        .border(1.8.dp, accentColor, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(badgeIcon, contentDescription = null, tint = accentColor, modifier = Modifier.size(28.dp))
                                }

                                Column(
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .fillMaxWidth()
                                        .padding(16.dp)
                                ) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = accentColor.copy(alpha = 0.24f),
                                            border = BorderStroke(1.dp, accentColor.copy(alpha = 0.7f))
                                        ) {
                                            Text(
                                                text = badgeText,
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                color = accentColor,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                            )
                                        }
                                        if (scheduleText.isNotBlank()) {
                                            Surface(
                                                shape = RoundedCornerShape(50),
                                                color = secondaryColor.copy(alpha = 0.2f),
                                                border = BorderStroke(1.dp, secondaryColor.copy(alpha = 0.65f))
                                            ) {
                                                Text(
                                                    text = scheduleText,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = secondaryColor,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                                )
                                            }
                                        }
                                    }
                                    Spacer(Modifier.height(8.dp))
                                    Text(
                                        text = titleText,
                                        style = MaterialTheme.typography.displayLarge.copy(fontSize = 26.sp),
                                        color = RoyalColors.Cream
                                    )
                                    if (subtitleText.isNotBlank()) {
                                        Text(
                                            text = subtitleText,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = secondaryColor
                                        )
                                    }
                                }
                            }
                        }

                        if (storyText.isNotBlank()) {
                            RoyalPanel(
                                borderColor = secondaryColor.copy(alpha = 0.55f),
                                containerColor = surfaceTint.copy(alpha = 0.85f)
                            ) {
                                Text(
                                    text = storyText,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = RoyalColors.Cream
                                )
                            }
                        }

                        // Custom AI-driven Section Cards
                        if (active.cards.isNotEmpty()) {
                            active.cards.forEach { card ->
                                val cTitle = if (isAr) card.titleAr else card.titleEn
                                val cBody = if (isAr) card.bodyAr else card.bodyEn
                                val cBadge = if (isAr) card.badgeAr else card.badgeEn
                                RoyalPanel(
                                    borderColor = accentColor.copy(alpha = 0.5f),
                                    containerColor = RoyalColors.NavyCard
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = cTitle,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = accentColor,
                                            modifier = Modifier.weight(1f)
                                        )
                                        if (!cBadge.isNullOrBlank()) {
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = secondaryColor.copy(alpha = 0.2f),
                                                border = BorderStroke(1.dp, secondaryColor.copy(alpha = 0.6f))
                                            ) {
                                                Text(
                                                    text = cBadge,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = secondaryColor,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                                )
                                            }
                                        }
                                    }
                                    if (cBody.isNotBlank()) {
                                        Spacer(Modifier.height(6.dp))
                                        Text(
                                            text = cBody,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = RoyalColors.CreamMuted
                                        )
                                    }
                                }
                            }
                        }

                        // Event Reward Track
                        if (active.tiers.isNotEmpty()) {
                            RoyalPanel(borderColor = accentColor.copy(alpha = 0.72f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.CardGiftcard, contentDescription = null, tint = accentColor)
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = strings.featuredEventRewardsTrackTitle,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = accentColor
                                    )
                                }
                                Spacer(Modifier.height(10.dp))

                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    active.tiers.forEach { tier ->
                                        val claimKey = vm.campaignTierClaimKey(active.id, tier.id)
                                        val claimed = claimKey in profile.claimedEventIds
                                        val prog = vm.getCampaignTierProgress(tier)
                                        val ready = !claimed && prog >= tier.targetCount
                                        val frac = (prog.toFloat() / tier.targetCount.coerceAtLeast(1)).coerceIn(0f, 1f)
                                        val tierTitle = if (isAr) tier.titleAr else tier.titleEn
                                        val tierBadge = if (isAr) tier.highlightBadgeAr else tier.highlightBadgeEn
                                        val puName = when (PowerUpType.safeParse(tier.rewardPowerUp)) {
                                            PowerUpType.ROYAL_HAMMER -> strings.powerHammer
                                            PowerUpType.SIEGE_BOMB -> strings.powerBomb
                                            PowerUpType.LIGHTNING_SWORD -> strings.powerLightning
                                            PowerUpType.KINGS_SEAL -> strings.powerSeal
                                            null -> ""
                                        }

                                        Surface(
                                            shape = RoundedCornerShape(14.dp),
                                            color = RoyalColors.NavyCard,
                                            border = BorderStroke(
                                                1.2.dp,
                                                when {
                                                    claimed -> RoyalColors.Emerald.copy(alpha = 0.55f)
                                                    ready -> accentColor
                                                    else -> secondaryColor.copy(alpha = 0.35f)
                                                }
                                            ),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(12.dp),
                                                verticalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(
                                                        text = tierTitle,
                                                        style = MaterialTheme.typography.titleSmall,
                                                        color = RoyalColors.Cream,
                                                        modifier = Modifier.weight(1f)
                                                    )
                                                    if (!tierBadge.isNullOrBlank()) {
                                                        Surface(
                                                            shape = RoundedCornerShape(8.dp),
                                                            color = accentColor.copy(alpha = 0.22f)
                                                        ) {
                                                            Text(
                                                                text = tierBadge,
                                                                style = MaterialTheme.typography.labelSmall,
                                                                color = accentColor,
                                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                                            )
                                                        }
                                                    }
                                                }

                                                LinearProgressIndicator(
                                                    progress = { frac },
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .height(7.dp)
                                                        .clip(RoundedCornerShape(4.dp)),
                                                    color = if (ready || claimed) RoyalColors.Emerald else secondaryColor,
                                                    trackColor = RoyalColors.NavyDeep
                                                )

                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Text(
                                                            text = strings.featuredEventTierGoalLabel(prog.coerceAtMost(tier.targetCount), tier.targetCount),
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = RoyalColors.CreamMuted
                                                        )
                                                        val rewardSummary = buildString {
                                                            append("+${tier.rewardCoins} ${strings.coinsLabel}")
                                                            if (puName.isNotBlank()) {
                                                                append(" • $puName ×${tier.rewardPowerUpCount}")
                                                            }
                                                        }
                                                        Text(
                                                            text = rewardSummary,
                                                            style = MaterialTheme.typography.labelLarge,
                                                            color = accentColor
                                                        )
                                                    }

                                                    RoyalButton(
                                                        text = if (claimed) strings.claimed else strings.featuredEventClaimTierButton,
                                                        onClick = { vm.claimCampaignTier(active.id, tier) },
                                                        enabled = ready,
                                                        tone = if (ready) RoyalButtonTone.EMERALD else RoyalButtonTone.NAVY,
                                                        icon = if (claimed) Icons.Filled.CheckCircle else Icons.Filled.CardGiftcard,
                                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                                        testTag = "featured_claim_tier_${tier.id}"
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Featured Event Levels
                        if (active.featuredLevelNumbers.isNotEmpty()) {
                            RoyalPanel(borderColor = secondaryColor.copy(alpha = 0.65f)) {
                                Text(
                                    text = strings.featuredEventStagesTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = secondaryColor
                                )
                                Spacer(Modifier.height(10.dp))

                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    active.featuredLevelNumbers.forEach { lvNum ->
                                        val def = LevelCatalog.levelByNumber(lvNum)
                                        val stars = profile.levelStars[lvNum] ?: 0
                                        Surface(
                                            shape = RoundedCornerShape(14.dp),
                                            color = RoyalColors.NavyCard,
                                            border = BorderStroke(1.dp, secondaryColor.copy(alpha = 0.45f)),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(12.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = "#$lvNum • ${strings.levelName(lvNum)}",
                                                        style = MaterialTheme.typography.titleSmall,
                                                        color = RoyalColors.Cream
                                                    )
                                                    Text(
                                                        text = "${def.moves} ${strings.moves} • +${def.coinReward} ${strings.coinsLabel}" +
                                                            if (stars > 0) " • ★$stars" else "",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = RoyalColors.GoldBright
                                                    )
                                                }
                                                RoyalButton(
                                                    text = strings.featuredEventPlayStageButton,
                                                    onClick = { vm.playFeaturedCampaignLevel(lvNum) },
                                                    tone = RoyalButtonTone.GOLD,
                                                    icon = Icons.Filled.PlayArrow,
                                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                                    testTag = "featured_play_level_$lvNum"
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Active Live Missions (if synced)
                        val liveEvents = (activeEventsState as? CloudUiState.Success)?.data.orEmpty()
                        if (liveEvents.isNotEmpty()) {
                            RoyalPanel(borderColor = RoyalColors.Emerald.copy(alpha = 0.55f)) {
                                Text(
                                    text = strings.featuredEventMissionsTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = RoyalColors.Emerald
                                )
                                Spacer(Modifier.height(8.dp))
                                liveEvents.forEach { ev ->
                                    val evTitle = if (isAr) ev.titleAr else ev.titleEn
                                    val prog = vm.getEventProgress(ev)
                                    val claimed = ev.id in profile.claimedEventIds
                                    val ready = !claimed && prog >= ev.targetCount
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = RoyalColors.NavyCard,
                                        border = BorderStroke(1.dp, RoyalColors.Gold.copy(alpha = 0.35f)),
                                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(10.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(evTitle, style = MaterialTheme.typography.titleSmall, color = RoyalColors.Cream)
                                                Text(
                                                    text = "${strings.eventProgressLabel(prog, ev.targetCount)} • +${ev.rewardCoins} ${strings.coinsLabel}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = RoyalColors.GoldBright
                                                )
                                            }
                                            RoyalButton(
                                                text = if (claimed) strings.claimed else strings.claim,
                                                onClick = { vm.claimLiveEvent(ev) },
                                                enabled = ready,
                                                tone = if (ready) RoyalButtonTone.EMERALD else RoyalButtonTone.NAVY,
                                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                                testTag = "featured_live_event_${ev.id}"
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

@Composable
fun FeaturedCampaignListCard(
    campaign: FeaturedCampaignSpec,
    isAr: Boolean,
    readyRewardsCount: Int,
    onEnter: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = "featured_campaign_card_${campaign.id}"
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
    val remoteBitmap = rememberRemoteEventBitmap(campaign.heroImageUrl)
    val badgeIcon = eventPresetIcon(campaign.iconPreset)
    val badgeText = if (isAr) campaign.badgeAr else campaign.badgeEn
    val titleText = if (isAr) campaign.titleAr else campaign.titleEn
    val subtitleText = if (isAr) campaign.subtitleAr else campaign.subtitleEn
    val ctaText = if (isAr) campaign.ctaLabelAr else campaign.ctaLabelEn

    Surface(
        onClick = onEnter,
        modifier = modifier
            .fillMaxWidth()
            .testTag(testTag),
        shape = RoundedCornerShape(16.dp),
        color = surfaceTint,
        border = BorderStroke(1.5.dp, accent.copy(alpha = 0.85f)),
        tonalElevation = 4.dp
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            if (remoteBitmap != null) {
                Image(
                    bitmap = remoteBitmap,
                    contentDescription = titleText,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize(),
                    alpha = 0.30f
                )
            } else {
                Image(
                    painter = painterResource(heroRes),
                    contentDescription = titleText,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize(),
                    alpha = 0.24f
                )
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                surfaceTint.copy(alpha = 0.68f),
                                RoyalColors.NavyDeep.copy(alpha = 0.90f)
                            )
                        )
                    )
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(accent.copy(alpha = 0.22f))
                            .border(1.2.dp, accent, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(badgeIcon, contentDescription = null, tint = accent, modifier = Modifier.size(22.dp))
                    }
                    Spacer(Modifier.width(10.dp))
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
                    }
                }
                if (subtitleText.isNotBlank()) {
                    Text(
                        text = subtitleText,
                        style = MaterialTheme.typography.bodySmall,
                        color = RoyalColors.CreamMuted,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                RoyalButton(
                    text = ctaText,
                    onClick = onEnter,
                    modifier = Modifier.fillMaxWidth(),
                    tone = RoyalButtonTone.GOLD,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 7.dp),
                    testTag = "${testTag}_open"
                )
            }
        }
    }
}

