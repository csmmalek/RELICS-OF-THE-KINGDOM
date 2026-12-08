package com.example.relics.ui.screens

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
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.CollectionsBookmark
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Redeem
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.WorkspacePremium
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
import androidx.compose.ui.geometry.Offset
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
import com.example.relics.data.AvatarCatalog
import com.example.relics.data.AvatarFrameCatalog
import com.example.relics.data.MetaCatalog
import com.example.relics.data.MetaProgression
import com.example.relics.data.RelicsAlbumCatalog
import com.example.relics.data.RelicsPassCatalog
import com.example.relics.model.CloudUiState
import com.example.relics.model.FeaturedCampaignSpec
import com.example.relics.model.GameLanguage
import com.example.relics.model.OtaSyncPhase
import androidx.annotation.DrawableRes
import com.example.relics.storage.rememberRemoteEventBitmap
import com.example.relics.ui.components.AnimatedAvatarWithFrame
import com.example.relics.ui.components.RoyalAnimatedBackground
import com.example.relics.ui.components.RoyalButton
import com.example.relics.ui.components.RoyalButtonTone
import com.example.relics.ui.components.RoyalCircleIconButton
import com.example.relics.ui.components.RoyalKitShieldBadge
import com.example.relics.ui.components.RoyalPanel
import com.example.relics.ui.theme.RoyalColors
import com.example.relics.viewmodel.GameViewModel
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun MainMenuScreen(vm: GameViewModel) {
    val profile by vm.profile.collectAsStateWithLifecycle()
    val settings by vm.settings.collectAsStateWithLifecycle()
    val strings by vm.strings.collectAsStateWithLifecycle()
    val user by vm.currentUser.collectAsStateWithLifecycle()
    val isDeveloper by vm.isDeveloper.collectAsStateWithLifecycle()
    val effectiveConfig by vm.effectiveConfig.collectAsStateWithLifecycle()
    val otaState by vm.otaState.collectAsStateWithLifecycle()
    val activeEventsState by vm.activeEventsState.collectAsStateWithLifecycle()
    val featuredCampaigns by vm.featuredCampaigns.collectAsStateWithLifecycle()
    val featuredCampaign by vm.featuredCampaign.collectAsStateWithLifecycle()
    val unreadMailCount by vm.unreadPublicMailCount.collectAsStateWithLifecycle()

    val isAr = settings.language == GameLanguage.AR
    val isMuted = !settings.musicEnabled && !settings.sfxEnabled
    val dailyReady = MetaProgression.isDailyRewardReady(profile, MetaProgression.getCurrentEpochDay())
    val claimableQuestsCount = MetaCatalog.QUEST_CATALOG.count { MetaProgression.isQuestClaimable(profile, it) } +
        MetaCatalog.ACHIEVEMENT_CATALOG.count { MetaProgression.isAchievementClaimable(profile, it) }
    val claimableMilestonesCount = MetaProgression.countClaimableMilestones(profile)
    val liveEventsCount = (activeEventsState as? CloudUiState.Success)?.data?.size ?: 0
    val totalEventsBadgeCount = featuredCampaigns.size + liveEventsCount
    val avatar = remember(profile.equippedAvatarId) { AvatarCatalog.avatarById(profile.equippedAvatarId) }
    val xpInfo = remember(profile) { AvatarFrameCatalog.computeXpProgress(profile) }
    val seasonTitle = if (isAr) effectiveConfig.seasonTitleAr else effectiveConfig.seasonTitleEn
    val announcement = if (isAr) effectiveConfig.announcementAr else effectiveConfig.announcementEn

    RoyalAnimatedBackground(
        graphicsQuality = settings.graphicsQuality,
        reduceMotion = settings.reduceMotion,
        sceneRes = com.example.R.drawable.bg_home,
        cloudBgIndex = 1
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            BoxWithConstraints(modifier = Modifier.widthIn(max = 980.dp)) {
                val isWide = maxWidth >= 720.dp

                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    // Clean Uncluttered Top Bar: Currencies + Studio/Sound/Settings
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            StatBadgeChip(
                                icon = Icons.Filled.MonetizationOn,
                                value = "${profile.effectiveRa} RA",
                                tint = RoyalColors.Gold,
                                kitIconRes = R.drawable.ui_coin
                            )
                            StatBadgeChip(
                                icon = Icons.Filled.AutoAwesome,
                                value = "${profile.rsBalance} RS",
                                tint = RoyalColors.Amethyst,
                                kitIconRes = R.drawable.ext_ic_rs
                            )
                            StatBadgeChip(
                                icon = Icons.Filled.Star,
                                value = profile.totalStars.toString(),
                                tint = RoyalColors.GoldBright,
                                kitIconRes = R.drawable.ext_ic_star
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (isDeveloper) {
                                RoyalCircleIconButton(
                                    icon = Icons.Filled.AdminPanelSettings,
                                    contentDescription = strings.devConsoleButton,
                                    onClick = { vm.navigateToDevConsole() },
                                    iconTint = RoyalColors.Amethyst,
                                    borderColor = RoyalColors.Amethyst.copy(alpha = 0.65f),
                                    testTag = "menu_dev_console_button"
                                )
                            }
                            RoyalCircleIconButton(
                                icon = if (isMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = strings.musicToggle,
                                onClick = { vm.toggleQuickMute() },
                                iconTint = if (isMuted) RoyalColors.Crimson else RoyalColors.Cyan,
                                borderColor = if (isMuted) RoyalColors.Crimson else RoyalColors.GoldBright,
                                containerColor = if (isMuted) RoyalColors.Crimson else RoyalColors.NavyElevated,
                                kitIconRes = if (isMuted) R.drawable.ext_ic_audio_off else R.drawable.ext_ic_audio_on,
                                kitIconAlpha = if (isMuted) 0.85f else 1f,
                                testTag = "menu_mute_button"
                            )
                            RoyalCircleIconButton(
                                icon = Icons.Filled.Settings,
                                contentDescription = strings.settings,
                                onClick = { vm.openSettings() },
                                kitIconRes = R.drawable.ext_ic_gear,
                                testTag = "menu_settings_button"
                            )
                        }
                    }

                    // Profile Identity Pill (opens full PlayerProfileScreen)
                    Surface(
                        onClick = { vm.navigateToPlayerProfile() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("menu_identity_card"),
                        shape = RoundedCornerShape(18.dp),
                        color = RoyalColors.NavyCard,
                        border = BorderStroke(1.3.dp, RoyalColors.Gold.copy(alpha = 0.55f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AnimatedAvatarWithFrame(
                                avatarRes = avatar.drawableRes,
                                frameId = profile.equippedFrameId,
                                size = 56.dp,
                                reduceMotion = settings.reduceMotion,
                                contentDescription = strings.playerProfileTitle
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = profile.displayName.ifBlank { user?.displayName ?: "Hero" },
                                        style = MaterialTheme.typography.titleMedium,
                                        color = RoyalColors.Cream,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = RoyalColors.Gold.copy(alpha = 0.22f)
                                    ) {
                                        Text(
                                            text = "Lv.${xpInfo.level}",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                            color = RoyalColors.GoldBright,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                Spacer(Modifier.height(4.dp))
                                LinearProgressIndicator(
                                    progress = { xpInfo.progressFraction },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(4.dp)),
                                    color = RoyalColors.Cyan,
                                    trackColor = RoyalColors.NavyDeep
                                )
                                Spacer(Modifier.height(4.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = if (user != null) Icons.Filled.VerifiedUser else Icons.Filled.Cloud,
                                        contentDescription = null,
                                        tint = if (user != null) RoyalColors.Emerald else RoyalColors.Amber,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Spacer(Modifier.width(5.dp))
                                    Text(
                                        text = if (user != null) {
                                            "${strings.signedInBadge} • ${if (isAr) xpInfo.titleAr else xpInfo.titleEn}"
                                        } else {
                                            strings.guestTrialBanner(effectiveConfig.guestMaxLevel)
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (user != null) RoyalColors.Emerald else RoyalColors.Amber,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            if (user == null) {
                                Spacer(Modifier.width(8.dp))
                                Surface(
                                    onClick = { vm.openAuthPrompt() },
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 48.dp)
                                        .testTag("menu_link_google_chip"),
                                    shape = RoundedCornerShape(12.dp),
                                    color = RoyalColors.Gold
                                ) {
                                    Box(
                                        modifier = Modifier.padding(horizontal = 12.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = strings.signInButton,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = RoyalColors.NavyDeep
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Announcement / Maintenance Alert
                    if (effectiveConfig.maintenanceMode || announcement.isNotBlank()) {
                        RoyalPanel(
                            borderColor = if (effectiveConfig.maintenanceMode) RoyalColors.Crimson else RoyalColors.Cyan.copy(alpha = 0.6f),
                            containerColor = if (effectiveConfig.maintenanceMode) RoyalColors.CrimsonDeep.copy(alpha = 0.6f) else RoyalColors.NavyElevated.copy(alpha = 0.8f),
                            contentPadding = PaddingValues(12.dp)
                        ) {
                            Text(
                                text = if (effectiveConfig.maintenanceMode) {
                                    "${strings.devMaintenanceLabel}: $announcement"
                                } else announcement,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                color = RoyalColors.Cream
                            )
                        }
                    }

                    featuredCampaign?.let { campaign ->
                        val unclaimedTiers = campaign.tiers.count { tier ->
                            val claimKey = vm.campaignTierClaimKey(campaign.id, tier.id)
                            claimKey !in profile.claimedEventIds && vm.getCampaignTierProgress(tier) >= tier.targetCount
                        }
                        FeaturedCampaignEntryBanner(
                            campaign = campaign,
                            isAr = isAr,
                            readyRewardsCount = unclaimedTiers,
                            onEnter = { vm.navigateToFeaturedEvent() }
                        )
                    }

                    // Responsive Body: Side-by-Side on Wide Tablets, Vertical on Phones
                    if (isWide) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(
                                modifier = Modifier.weight(1.1f),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                RoyalCourtyardHeroCard(
                                    gameTitle = strings.gameTitle,
                                    gameSubtitle = strings.gameSubtitle,
                                    seasonTitle = seasonTitle,
                                    levelBadge = strings.levelPrefix(profile.highestUnlockedLevel),
                                    reduceMotion = settings.reduceMotion
                                )
                                PrimaryPlayAndRealmButtons(
                                    highestLevel = profile.highestUnlockedLevel,
                                    isAr = isAr,
                                    reduceMotion = settings.reduceMotion,
                                    stringsPlay = strings.play,
                                    stringsMap = if (isAr) "خريطة المملكة" else "Kingdom Map",
                                    stringsNightmare = strings.nightmareModeTitle,
                                    stringsOnline = strings.onlineHubTitle,
                                    onPlayCurrent = { vm.startLevel(profile.highestUnlockedLevel) },
                                    onOpenMap = { vm.navigateToLevelMap() },
                                    onNightmare = { vm.navigateToNightmareHub() },
                                    onOnline = { vm.navigateToOnlineHub() }
                                )
                            }

                            Column(
                                modifier = Modifier.weight(0.9f),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                MetaEventsAndVaultStrip(
                                    liveEventsTitle = strings.liveEventsButton,
                                    liveEventsBadge = if (otaState.phase == OtaSyncPhase.SYNCING) "..." else "$totalEventsBadgeCount",
                                    milestoneTitle = strings.milestoneVaultTitle,
                                    milestoneBadge = if (claimableMilestonesCount > 0) "$claimableMilestonesCount!" else "${profile.claimedMilestoneLevels.size}/${MetaCatalog.milestoneRewards.size}",
                                    hasClaimableMilestones = claimableMilestonesCount > 0,
                                    onOpenLiveEvents = { vm.openLiveEvents() },
                                    onOpenMilestones = { vm.openMilestoneVault() }
                                )
                                SeasonalPassAndAlbumStrip(
                                    passTitle = strings.relicsPassTitle,
                                    passBadge = "${RelicsPassCatalog.currentTierForXp(profile.passXp)}/${RelicsPassCatalog.TOTAL_TIERS}",
                                    albumTitle = strings.relicsAlbumTitle,
                                    albumBadge = "${RelicsAlbumCatalog.CARDS.count { (profile.albumCardCounts[it.cardId] ?: 0) > 0 }}/${RelicsAlbumCatalog.CARDS.size}",
                                    onOpenPass = { vm.navigateToRelicsPass() },
                                    onOpenAlbum = { vm.navigateToRelicsAlbum() }
                                )
                                MetaHubFourTilesGrid(
                                    shopTitle = strings.shopTitle,
                                    dailyTitle = strings.dailyTitle,
                                    questsTitle = strings.questsTab,
                                    relicHallTitle = strings.relicHallTitle,
                                    dailyReady = dailyReady,
                                    claimableQuestsCount = claimableQuestsCount,
                                    equippedRelicsCount = profile.equippedRelicIds.size,
                                    onShop = { vm.openShop() },
                                    onDaily = { vm.openDaily() },
                                    onQuests = { vm.openQuests() },
                                    onRelicHall = { vm.openRelicHall() }
                                )
                                CommunityAndSupportStrip(
                                    mailboxTitle = strings.mailboxButton,
                                    unreadMailCount = unreadMailCount,
                                    redeemTitle = strings.redeemCodeTitle,
                                    supportTitle = strings.supportReportButton,
                                    onMailbox = { vm.openMailbox() },
                                    onRedeemCode = { vm.openRedeemCodeDialog() },
                                    onSupportReport = { vm.openSupportReportDialog() }
                                )
                            }
                        }
                    } else {
                        RoyalCourtyardHeroCard(
                            gameTitle = strings.gameTitle,
                            gameSubtitle = strings.gameSubtitle,
                            seasonTitle = seasonTitle,
                            levelBadge = strings.levelPrefix(profile.highestUnlockedLevel),
                            reduceMotion = settings.reduceMotion
                        )
                        PrimaryPlayAndRealmButtons(
                            highestLevel = profile.highestUnlockedLevel,
                            isAr = isAr,
                            reduceMotion = settings.reduceMotion,
                            stringsPlay = strings.play,
                            stringsMap = if (isAr) "خريطة المملكة" else "Kingdom Map",
                            stringsNightmare = strings.nightmareModeTitle,
                            stringsOnline = strings.onlineHubTitle,
                            onPlayCurrent = { vm.startLevel(profile.highestUnlockedLevel) },
                            onOpenMap = { vm.navigateToLevelMap() },
                            onNightmare = { vm.navigateToNightmareHub() },
                            onOnline = { vm.navigateToOnlineHub() }
                        )
                        MetaEventsAndVaultStrip(
                            liveEventsTitle = strings.liveEventsButton,
                            liveEventsBadge = if (otaState.phase == OtaSyncPhase.SYNCING) "..." else "$totalEventsBadgeCount",
                            milestoneTitle = strings.milestoneVaultTitle,
                            milestoneBadge = if (claimableMilestonesCount > 0) "$claimableMilestonesCount!" else "${profile.claimedMilestoneLevels.size}/${MetaCatalog.milestoneRewards.size}",
                            hasClaimableMilestones = claimableMilestonesCount > 0,
                            onOpenLiveEvents = { vm.openLiveEvents() },
                            onOpenMilestones = { vm.openMilestoneVault() }
                        )
                        SeasonalPassAndAlbumStrip(
                            passTitle = strings.relicsPassTitle,
                            passBadge = "${RelicsPassCatalog.currentTierForXp(profile.passXp)}/${RelicsPassCatalog.TOTAL_TIERS}",
                            albumTitle = strings.relicsAlbumTitle,
                            albumBadge = "${RelicsAlbumCatalog.CARDS.count { (profile.albumCardCounts[it.cardId] ?: 0) > 0 }}/${RelicsAlbumCatalog.CARDS.size}",
                            onOpenPass = { vm.navigateToRelicsPass() },
                            onOpenAlbum = { vm.navigateToRelicsAlbum() }
                        )
                        MetaHubFourTilesGrid(
                            shopTitle = strings.shopTitle,
                            dailyTitle = strings.dailyTitle,
                            questsTitle = strings.questsTab,
                            relicHallTitle = strings.relicHallTitle,
                            dailyReady = dailyReady,
                            claimableQuestsCount = claimableQuestsCount,
                            equippedRelicsCount = profile.equippedRelicIds.size,
                            onShop = { vm.openShop() },
                            onDaily = { vm.openDaily() },
                            onQuests = { vm.openQuests() },
                            onRelicHall = { vm.openRelicHall() }
                        )
                        CommunityAndSupportStrip(
                            mailboxTitle = strings.mailboxButton,
                            unreadMailCount = unreadMailCount,
                            redeemTitle = strings.redeemCodeTitle,
                            supportTitle = strings.supportReportButton,
                            onMailbox = { vm.openMailbox() },
                            onRedeemCode = { vm.openRedeemCodeDialog() },
                            onSupportReport = { vm.openSupportReportDialog() }
                        )
                    }
                }
            }
        }
        HomeBottomNav(
            isAr = isAr,
            questsBadge = claimableQuestsCount,
            achievementsBadge = claimableMilestonesCount,
            onQuests = { vm.openQuests() },
            onCards = { vm.navigateToRelicsAlbum() },
            onAchievements = { vm.openMilestoneVault() },
            onShop = { vm.openShop() },
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

@Composable
private fun HomeBottomNav(
    isAr: Boolean,
    questsBadge: Int,
    achievementsBadge: Int,
    onQuests: () -> Unit,
    onCards: () -> Unit,
    onAchievements: () -> Unit,
    onShop: () -> Unit,
    modifier: Modifier = Modifier
) {
    data class Tab(val label: String, val iconRes: Int, val badge: Int, val tag: String, val selected: Boolean, val onClick: () -> Unit)
    val tabs = listOf(
        Tab(if (isAr) "الرئيسية" else "Home", R.drawable.ui_ic_home, 0, "nav_home", true) {},
        Tab(if (isAr) "المهام" else "Quests", R.drawable.ui_ic_list, questsBadge, "nav_quests", false, onQuests),
        Tab(if (isAr) "البطاقات" else "Cards", R.drawable.ext_card_back, 0, "nav_cards", false, onCards),
        Tab(if (isAr) "الإنجازات" else "Trophies", R.drawable.ui_ic_trophy, achievementsBadge, "nav_achievements", false, onAchievements),
        Tab(if (isAr) "المتجر" else "Shop", R.drawable.ui_ic_cart, 0, "nav_shop", false, onShop)
    )
    Row(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 8.dp, vertical = 6.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(Brush.verticalGradient(listOf(Color(0xFF3B1A7A), Color(0xFF1F0E4A))))
            .border(2.dp, RoyalColors.Gold.copy(alpha = 0.85f), RoundedCornerShape(22.dp))
            .padding(horizontal = 4.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        tabs.forEach { t ->
            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.TopCenter) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (t.selected) RoyalColors.Gold.copy(alpha = 0.22f) else Color.Transparent)
                        .clickable(enabled = !t.selected, onClick = t.onClick)
                        .defaultMinSize(minHeight = 52.dp)
                        .padding(vertical = 4.dp)
                        .testTag(t.tag),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Image(
                        painter = painterResource(t.iconRes),
                        contentDescription = t.label,
                        modifier = Modifier.size(if (t.selected) 34.dp else 30.dp)
                    )
                    Text(
                        text = t.label,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = if (t.selected) RoyalColors.GoldBright else RoyalColors.Cream,
                        maxLines = 1
                    )
                }
                if (t.badge > 0) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(end = 6.dp)
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(RoyalColors.Crimson),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (t.badge > 9) "9+" else "${t.badge}",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.ExtraBold),
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RoyalCourtyardHeroCard(
    gameTitle: String,
    gameSubtitle: String,
    seasonTitle: String,
    levelBadge: String,
    reduceMotion: Boolean
) {
    val driftPhase: Float
    if (reduceMotion) {
        driftPhase = 0.3f
    } else {
        val transition = rememberInfiniteTransition(label = "courtyard_drift")
        val anim by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(9000, easing = LinearEasing), RepeatMode.Restart),
            label = "sparkleDrift"
        )
        driftPhase = anim
    }

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = RoyalColors.RoyalPurpleDeep,
        border = BorderStroke(2.2.dp, RoyalColors.GoldBright.copy(alpha = 0.85f)),
        tonalElevation = 8.dp
    ) {
        Box(modifier = Modifier.fillMaxWidth().height(202.dp)) {
            Image(
                painter = painterResource(R.drawable.ext_bg_royal_hall),
                contentDescription = gameTitle,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            // Drifting CC0 cloud accents in upper courtyard arch
            Image(
                painter = painterResource(R.drawable.ext_bg_cloud_1),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = (12f + driftPhase * 34f).dp, top = 12.dp)
                    .size(width = 76.dp, height = 42.dp)
            )
            Image(
                painter = painterResource(R.drawable.ext_bg_cloud_1),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(end = (10f + driftPhase * 24f).dp, top = 22.dp)
                    .size(width = 58.dp, height = 32.dp)
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                RoyalColors.RoyalPurpleDeep.copy(alpha = 0.08f),
                                RoyalColors.RoyalPurpleDeep.copy(alpha = 0.56f),
                                RoyalColors.NavyDeep.copy(alpha = 0.94f)
                            )
                        )
                    )
            )

            // Sculpted Royal Knight Crest Medallion (external CC0 socket + CC-BY portrait)
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(12.dp)
                    .size(76.dp),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(R.drawable.ext_socket_purple_gold),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
                Image(
                    painter = painterResource(R.drawable.ext_char_royal_knight),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .align(Alignment.BottomStart)
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = RoyalColors.RoyalPurple.copy(alpha = 0.90f),
                    border = BorderStroke(1.4.dp, RoyalColors.GoldBright)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(R.drawable.ext_ic_medal),
                            contentDescription = null,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = seasonTitle,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = RoyalColors.GoldBright,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = gameTitle,
                    style = MaterialTheme.typography.displayLarge.copy(fontSize = 27.sp),
                    color = RoyalColors.Cream
                )
                Text(
                    text = "$gameSubtitle • $levelBadge",
                    style = MaterialTheme.typography.bodyMedium,
                    color = RoyalColors.GoldBright
                )
            }
        }
    }
}

@Composable
private fun PrimaryPlayAndRealmButtons(
    highestLevel: Int,
    isAr: Boolean,
    reduceMotion: Boolean,
    stringsPlay: String,
    stringsMap: String,
    stringsNightmare: String,
    stringsOnline: String,
    onPlayCurrent: () -> Unit,
    onOpenMap: () -> Unit,
    onNightmare: () -> Unit,
    onOnline: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        RoyalButton(
            text = if (isAr) "$stringsPlay • م.$highestLevel" else "$stringsPlay • Lv.$highestLevel",
            onClick = onPlayCurrent,
            modifier = Modifier.weight(1.38f),
            tone = RoyalButtonTone.EMERALD,
            kitIconRes = R.drawable.ext_ic_star,
            reduceMotion = reduceMotion,
            testTag = "menu_play_button"
        )
        RoyalButton(
            text = stringsMap,
            onClick = onOpenMap,
            modifier = Modifier.weight(1f),
            tone = RoyalButtonTone.GOLD,
            kitIconRes = R.drawable.ext_ic_home,
            reduceMotion = reduceMotion,
            testTag = "menu_map_button"
        )
    }
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        RoyalButton(
            text = stringsNightmare,
            onClick = onNightmare,
            modifier = Modifier.weight(1f),
            tone = RoyalButtonTone.CRIMSON,
            kitIconRes = R.drawable.ext_ic_sword,
            reduceMotion = reduceMotion,
            testTag = "menu_nightmare_button"
        )
        RoyalButton(
            text = stringsOnline,
            onClick = onOnline,
            modifier = Modifier.weight(1f),
            tone = RoyalButtonTone.CYAN,
            kitIconRes = R.drawable.ext_ic_trophy,
            reduceMotion = reduceMotion,
            testTag = "menu_online_button"
        )
    }
}

@Composable
private fun MetaEventsAndVaultStrip(
    liveEventsTitle: String,
    liveEventsBadge: String,
    milestoneTitle: String,
    milestoneBadge: String,
    hasClaimableMilestones: Boolean,
    onOpenLiveEvents: () -> Unit,
    onOpenMilestones: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        MetaQuickTile(
            title = liveEventsTitle,
            badge = liveEventsBadge,
            icon = Icons.Filled.Explore,
            kitIconRes = R.drawable.ext_emblem_arcane,
            accent = RoyalColors.Cyan,
            onClick = onOpenLiveEvents,
            modifier = Modifier.weight(1f),
            testTag = "menu_live_events_button"
        )
        MetaQuickTile(
            title = milestoneTitle,
            badge = milestoneBadge,
            icon = Icons.Filled.Inventory2,
            kitIconRes = R.drawable.ext_chest_closed,
            accent = if (hasClaimableMilestones) RoyalColors.Emerald else RoyalColors.Gold,
            onClick = onOpenMilestones,
            modifier = Modifier.weight(1f),
            testTag = "menu_milestones_button"
        )
    }
}

@Composable
private fun SeasonalPassAndAlbumStrip(
    passTitle: String,
    passBadge: String,
    albumTitle: String,
    albumBadge: String,
    onOpenPass: () -> Unit,
    onOpenAlbum: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        MetaQuickTile(
            title = passTitle,
            badge = passBadge,
            icon = Icons.Filled.WorkspacePremium,
            kitIconRes = R.drawable.ext_ic_medal,
            accent = RoyalColors.Amethyst,
            onClick = onOpenPass,
            modifier = Modifier.weight(1f),
            testTag = "menu_relics_pass_button"
        )
        MetaQuickTile(
            title = albumTitle,
            badge = albumBadge,
            icon = Icons.Filled.CollectionsBookmark,
            kitIconRes = R.drawable.ext_card_back,
            accent = RoyalColors.GoldBright,
            onClick = onOpenAlbum,
            modifier = Modifier.weight(1f),
            testTag = "menu_relics_album_button"
        )
    }
}

@Composable
private fun MetaHubFourTilesGrid(
    shopTitle: String,
    dailyTitle: String,
    questsTitle: String,
    relicHallTitle: String,
    dailyReady: Boolean,
    claimableQuestsCount: Int,
    equippedRelicsCount: Int,
    onShop: () -> Unit,
    onDaily: () -> Unit,
    onQuests: () -> Unit,
    onRelicHall: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        MetaHubSmallButton(
            title = shopTitle,
            icon = Icons.Filled.Storefront,
            kitIconRes = R.drawable.ext_ic_shop,
            tone = RoyalButtonTone.GOLD,
            accent = RoyalColors.Gold,
            badgeText = null,
            onClick = onShop,
            modifier = Modifier.weight(1f),
            testTag = "menu_shop_button"
        )
        MetaHubSmallButton(
            title = dailyTitle,
            icon = Icons.Filled.CardGiftcard,
            kitIconRes = R.drawable.ext_chest_opened,
            tone = RoyalButtonTone.EMERALD,
            accent = RoyalColors.Emerald,
            badgeText = if (dailyReady) "!" else null,
            onClick = onDaily,
            modifier = Modifier.weight(1f),
            testTag = "menu_daily_button"
        )
        MetaHubSmallButton(
            title = questsTitle,
            icon = Icons.Filled.EmojiEvents,
            kitIconRes = R.drawable.ext_ic_trophy,
            tone = RoyalButtonTone.CYAN,
            accent = RoyalColors.Cyan,
            badgeText = if (claimableQuestsCount > 0) "$claimableQuestsCount" else null,
            onClick = onQuests,
            modifier = Modifier.weight(1f),
            testTag = "menu_quests_button"
        )
        MetaHubSmallButton(
            title = relicHallTitle,
            icon = Icons.Filled.AccountBalance,
            kitIconRes = R.drawable.ext_ic_shield,
            tone = RoyalButtonTone.AMETHYST,
            accent = RoyalColors.Amethyst,
            badgeText = "$equippedRelicsCount/2",
            onClick = onRelicHall,
            modifier = Modifier.weight(1f),
            testTag = "menu_relic_hall_button"
        )
    }
}

@Composable
private fun CommunityAndSupportStrip(
    mailboxTitle: String,
    unreadMailCount: Int,
    redeemTitle: String,
    supportTitle: String,
    onMailbox: () -> Unit,
    onRedeemCode: () -> Unit,
    onSupportReport: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        MetaHubSmallButton(
            title = mailboxTitle,
            icon = Icons.Filled.Email,
            kitIconRes = R.drawable.ext_emblem_arcane,
            tone = RoyalButtonTone.GOLD,
            accent = RoyalColors.GoldBright,
            badgeText = if (unreadMailCount > 0) "$unreadMailCount" else null,
            onClick = onMailbox,
            modifier = Modifier.weight(1f),
            testTag = "menu_mailbox_button"
        )
        MetaHubSmallButton(
            title = redeemTitle,
            icon = Icons.Filled.Redeem,
            kitIconRes = R.drawable.ext_ic_rarity_emerald,
            tone = RoyalButtonTone.AMETHYST,
            accent = RoyalColors.Amethyst,
            badgeText = null,
            onClick = onRedeemCode,
            modifier = Modifier.weight(1f),
            testTag = "menu_redeem_code_button"
        )
        MetaHubSmallButton(
            title = supportTitle,
            icon = Icons.Filled.SupportAgent,
            kitIconRes = R.drawable.ext_ic_heart,
            tone = RoyalButtonTone.CRIMSON,
            accent = RoyalColors.Crimson,
            badgeText = null,
            onClick = onSupportReport,
            modifier = Modifier.weight(1f),
            testTag = "menu_support_report_button"
        )
    }
}

@Composable
private fun StatBadgeChip(
    icon: ImageVector,
    value: String,
    tint: Color,
    @DrawableRes kitIconRes: Int? = null
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = RoyalColors.NavyCard,
        border = BorderStroke(1.dp, tint.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (kitIconRes != null) {
                Image(
                    painter = painterResource(kitIconRes),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(19.dp)
                )
            } else {
                Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
            }
            Spacer(Modifier.width(6.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                color = RoyalColors.Cream
            )
        }
    }
}

@Composable
private fun MetaQuickTile(
    title: String,
    badge: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    @DrawableRes kitIconRes: Int? = null,
    testTag: String
) {
    Surface(
        onClick = onClick,
        modifier = modifier
            .defaultMinSize(minHeight = 56.dp)
            .testTag(testTag),
        shape = RoundedCornerShape(16.dp),
        color = RoyalColors.NavyCard,
        border = BorderStroke(1.2.dp, accent.copy(alpha = 0.45f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (kitIconRes != null) {
                Image(
                    painter = painterResource(kitIconRes),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(24.dp)
                )
            } else {
                Icon(imageVector = icon, contentDescription = null, tint = accent, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.width(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = RoyalColors.Cream,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(accent.copy(alpha = 0.22f))
                    .padding(horizontal = 7.dp, vertical = 2.dp)
            ) {
                Text(
                    text = badge,
                    style = MaterialTheme.typography.labelSmall,
                    color = accent
                )
            }
        }
    }
}

@Composable
private fun MetaHubSmallButton(
    title: String,
    icon: ImageVector,
    tone: RoyalButtonTone,
    accent: Color,
    badgeText: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    @DrawableRes kitIconRes: Int? = null,
    testTag: String
) {
    Surface(
        onClick = onClick,
        modifier = modifier
            .defaultMinSize(minHeight = 82.dp)
            .testTag(testTag),
        shape = RoundedCornerShape(16.dp),
        color = RoyalColors.NavyCard,
        border = BorderStroke(1.2.dp, accent.copy(alpha = 0.48f))
    ) {
        Box(modifier = Modifier.padding(8.dp)) {
            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                RoyalKitShieldBadge(
                    tone = tone,
                    modifier = Modifier.size(width = 40.dp, height = 35.dp)
                ) {
                    if (kitIconRes != null) {
                        Image(
                            painter = painterResource(kitIconRes),
                            contentDescription = null,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(22.dp)
                        )
                    } else {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = if (tone == RoyalButtonTone.GOLD) RoyalColors.NavyDeep else RoyalColors.Cream,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelSmall,
                    color = RoyalColors.Cream,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (badgeText != null) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .clip(CircleShape)
                        .background(accent)
                        .padding(horizontal = 5.dp, vertical = 1.dp)
                ) {
                    Text(
                        text = badgeText,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = RoyalColors.NavyDeep
                    )
                }
            }
        }
    }
}

@Composable
private fun FeaturedCampaignEntryBanner(
    campaign: FeaturedCampaignSpec,
    isAr: Boolean,
    readyRewardsCount: Int,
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
        onClick = onEnter,
        modifier = Modifier
            .fillMaxWidth()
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
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(accent.copy(alpha = 0.2f))
                        .border(1.4.dp, accent, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(badgeIcon, contentDescription = null, tint = accent, modifier = Modifier.size(24.dp))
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
                            Surface(
                                shape = CircleShape,
                                color = RoyalColors.Emerald
                            ) {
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
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = accent
                ) {
                    Text(
                        text = ctaText,
                        style = MaterialTheme.typography.labelLarge,
                        color = RoyalColors.NavyDeep,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }
        }
    }
}

