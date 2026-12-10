package com.example.relics.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.VerifiedUser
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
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
import com.example.relics.model.GameLanguage
import com.example.relics.model.OtaSyncPhase
import com.example.relics.ui.components.AnimatedAvatarWithFrame
import com.example.relics.ui.components.CloudMediaArtwork
import com.example.relics.ui.components.RoyalAnimatedBackground
import com.example.relics.ui.components.RoyalCircleIconButton
import com.example.relics.ui.theme.RoyalColors
import com.example.relics.viewmodel.GameViewModel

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
    val defaultAvatarId = remember { AvatarCatalog.AVATARS.firstOrNull()?.id }
    val xpInfo = remember(profile) { AvatarFrameCatalog.computeXpProgress(profile) }
    val seasonTitle = if (isAr) effectiveConfig.seasonTitleAr else effectiveConfig.seasonTitleEn
    val announcement = if (isAr) effectiveConfig.announcementAr else effectiveConfig.announcementEn
    val liveStatusBannerText = when {
        effectiveConfig.maintenanceMode -> "${strings.devMaintenanceLabel}: $announcement"
        announcement.isNotBlank() -> announcement
        otaState.phase == OtaSyncPhase.SYNCING ->
            if (isAr) "جارٍ المزامنة مع خادم GitHub المباشر..." else "Syncing with live GitHub server..."
        else ->
            if (isAr) "متصل بخادم GitHub المباشر — مراحل إضافية وأحداث متجددة جاهزة!"
            else "Connected to live GitHub server — bonus levels & fresh events ready!"
    }

    val passTier = RelicsPassCatalog.currentTierForXp(profile.passXp)
    val passTitleShort = strings.relicsPassTitle.substringBefore(" — ")
    val albumOwned = RelicsAlbumCatalog.CARDS.count { (profile.albumCardCounts[it.cardId] ?: 0) > 0 }
    val albumTitleShort = strings.relicsAlbumTitle.substringBefore(" — ")

    RoyalAnimatedBackground(
        graphicsQuality = settings.graphicsQuality,
        reduceMotion = settings.reduceMotion,
        sceneRes = R.drawable.bg_home,
        cloudBgIndex = 1
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(start = 14.dp, end = 14.dp, top = 10.dp, bottom = 92.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            BoxWithConstraints(modifier = Modifier.widthIn(max = 980.dp)) {
                val isWide = maxWidth >= 720.dp

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    // 1. Top Royal Currency Bar (RA, RS, Stars in RTL order + inline utilities on wide screens)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RoyalCurrencyBarPill(
                                barRes = R.drawable.home_bar_ra,
                                iconRes = R.drawable.home_ic_ra_coin,
                                valueText = "RA ${profile.effectiveRa}",
                                reduceMotion = settings.reduceMotion,
                                modifier = Modifier.weight(1.32f)
                            )
                            RoyalCurrencyBarPill(
                                barRes = R.drawable.home_bar_rs,
                                iconRes = R.drawable.home_ic_rs_cash,
                                valueText = "RS ${profile.rsBalance}",
                                reduceMotion = settings.reduceMotion,
                                modifier = Modifier.weight(1.08f)
                            )
                            RoyalCurrencyBarPill(
                                barRes = R.drawable.home_bar_star,
                                iconRes = R.drawable.home_ic_star_coin,
                                valueText = profile.totalStars.toString(),
                                reduceMotion = settings.reduceMotion,
                                modifier = Modifier.weight(0.72f)
                            )
                        }
                        if (isWide) {
                            HomeTopUtilityButtons(
                                isDeveloper = isDeveloper,
                                isMuted = isMuted,
                                devDesc = strings.devConsoleButton,
                                muteDesc = strings.musicToggle,
                                settingsDesc = strings.settings,
                                onDevConsole = { vm.navigateToDevConsole() },
                                onToggleMute = { vm.toggleQuickMute() },
                                onSettings = { vm.openSettings() }
                            )
                        }
                    }

                    // 2. Royal Player Card (Avatar, Name, Crowned Lv Badge, XP Bar, Status + Mute/Settings)
                    HomePlayerIdentityCard(
                        displayName = profile.displayName.ifBlank { user?.displayName ?: "Hero" },
                        level = xpInfo.level,
                        progressFraction = xpInfo.progressFraction,
                        statusText = if (user != null) {
                            "${strings.signedInBadge} • ${if (isAr) xpInfo.titleAr else xpInfo.titleEn}"
                        } else {
                            strings.guestTrialBanner(effectiveConfig.guestMaxLevel)
                        },
                        isSignedIn = user != null,
                        signInLabel = strings.signInButton,
                        avatarRes = if (profile.equippedAvatarId == defaultAvatarId) {
                            R.drawable.home_ic_king_avatar
                        } else {
                            avatar.drawableRes
                        },
                        frameId = profile.equippedFrameId,
                        avatarDesc = strings.playerProfileTitle,
                        reduceMotion = settings.reduceMotion,
                        showCompactUtilities = !isWide,
                        isDeveloper = isDeveloper,
                        isMuted = isMuted,
                        devDesc = strings.devConsoleButton,
                        muteDesc = strings.musicToggle,
                        settingsDesc = strings.settings,
                        onOpenProfile = { vm.navigateToPlayerProfile() },
                        onOpenAuth = { vm.openAuthPrompt() },
                        onDevConsole = { vm.navigateToDevConsole() },
                        onToggleMute = { vm.toggleQuickMute() },
                        onSettings = { vm.openSettings() }
                    )

                    // 3. Server Status / Announcement Scroll Ribbon
                    HomeStatusScrollBanner(
                        text = liveStatusBannerText,
                        isMaintenance = effectiveConfig.maintenanceMode,
                        reduceMotion = settings.reduceMotion
                    )

                    // Optional Featured Campaign Strip
                    featuredCampaign?.let { campaign ->
                        val unclaimedTiers = campaign.tiers.count { tier ->
                            val claimKey = vm.campaignTierClaimKey(campaign.id, tier.id)
                            claimKey !in profile.claimedEventIds && vm.getCampaignTierProgress(tier) >= tier.targetCount
                        }
                        FeaturedCampaignEntryBanner(
                            campaign = campaign,
                            isAr = isAr,
                            readyRewardsCount = unclaimedTiers,
                            reduceMotion = settings.reduceMotion,
                            onEnter = { vm.navigateToFeaturedEvent() }
                        )
                    }

                    // 4. Responsive Main Body
                    if (isWide) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(
                                modifier = Modifier.weight(1.08f),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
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
                                modifier = Modifier.weight(0.92f),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                HomeEventsAndPassStrips(
                                    liveEventsTitle = strings.liveEventsButton,
                                    liveEventsBadge = if (otaState.phase == OtaSyncPhase.SYNCING) "..." else "$totalEventsBadgeCount",
                                    milestoneTitle = strings.milestoneVaultTitle,
                                    milestoneBadge = if (claimableMilestonesCount > 0) "$claimableMilestonesCount!" else "${profile.claimedMilestoneLevels.size}/${MetaCatalog.milestoneRewards.size}",
                                    hasClaimableMilestones = claimableMilestonesCount > 0,
                                    passTitle = passTitleShort,
                                    passBadge = "$passTier/${RelicsPassCatalog.TOTAL_TIERS}",
                                    albumTitle = albumTitleShort,
                                    albumBadge = "$albumOwned/${RelicsAlbumCatalog.CARDS.size}",
                                    reduceMotion = settings.reduceMotion,
                                    onOpenLiveEvents = { vm.openLiveEvents() },
                                    onOpenMilestones = { vm.openMilestoneVault() },
                                    onOpenPass = { vm.navigateToRelicsPass() },
                                    onOpenAlbum = { vm.navigateToRelicsAlbum() }
                                )
                                HomeFeatureCardsGrid(
                                    shopTitle = strings.shopTitle,
                                    dailyTitle = strings.dailyTitle,
                                    questsTitle = strings.questsTab,
                                    relicHallTitle = strings.relicHallTitle,
                                    mailboxTitle = strings.mailboxButton,
                                    redeemTitle = strings.redeemCodeTitle,
                                    supportTitle = strings.supportReportButton,
                                    dailyReady = dailyReady,
                                    claimableQuestsCount = claimableQuestsCount,
                                    equippedRelicsCount = profile.equippedRelicIds.size,
                                    unreadMailCount = unreadMailCount,
                                    reduceMotion = settings.reduceMotion,
                                    onShop = { vm.openShop() },
                                    onDaily = { vm.openDaily() },
                                    onQuests = { vm.openQuests() },
                                    onRelicHall = { vm.openRelicHall() },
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
                        HomeEventsAndPassStrips(
                            liveEventsTitle = strings.liveEventsButton,
                            liveEventsBadge = if (otaState.phase == OtaSyncPhase.SYNCING) "..." else "$totalEventsBadgeCount",
                            milestoneTitle = strings.milestoneVaultTitle,
                            milestoneBadge = if (claimableMilestonesCount > 0) "$claimableMilestonesCount!" else "${profile.claimedMilestoneLevels.size}/${MetaCatalog.milestoneRewards.size}",
                            hasClaimableMilestones = claimableMilestonesCount > 0,
                            passTitle = passTitleShort,
                            passBadge = "$passTier/${RelicsPassCatalog.TOTAL_TIERS}",
                            albumTitle = albumTitleShort,
                            albumBadge = "$albumOwned/${RelicsAlbumCatalog.CARDS.size}",
                            reduceMotion = settings.reduceMotion,
                            onOpenLiveEvents = { vm.openLiveEvents() },
                            onOpenMilestones = { vm.openMilestoneVault() },
                            onOpenPass = { vm.navigateToRelicsPass() },
                            onOpenAlbum = { vm.navigateToRelicsAlbum() }
                        )
                        HomeFeatureCardsGrid(
                            shopTitle = strings.shopTitle,
                            dailyTitle = strings.dailyTitle,
                            questsTitle = strings.questsTab,
                            relicHallTitle = strings.relicHallTitle,
                            mailboxTitle = strings.mailboxButton,
                            redeemTitle = strings.redeemCodeTitle,
                            supportTitle = strings.supportReportButton,
                            dailyReady = dailyReady,
                            claimableQuestsCount = claimableQuestsCount,
                            equippedRelicsCount = profile.equippedRelicIds.size,
                            unreadMailCount = unreadMailCount,
                            reduceMotion = settings.reduceMotion,
                            onShop = { vm.openShop() },
                            onDaily = { vm.openDaily() },
                            onQuests = { vm.openQuests() },
                            onRelicHall = { vm.openRelicHall() },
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
            reduceMotion = settings.reduceMotion,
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
private fun HomeTopUtilityButtons(
    isDeveloper: Boolean,
    isMuted: Boolean,
    devDesc: String,
    muteDesc: String,
    settingsDesc: String,
    onDevConsole: () -> Unit,
    onToggleMute: () -> Unit,
    onSettings: () -> Unit
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (isDeveloper) {
            RoyalCircleIconButton(
                icon = Icons.Filled.AdminPanelSettings,
                contentDescription = devDesc,
                onClick = onDevConsole,
                size = 48.dp,
                iconTint = RoyalColors.Amethyst,
                borderColor = RoyalColors.Amethyst.copy(alpha = 0.65f),
                testTag = "menu_dev_console_button"
            )
        }
        RoyalCircleIconButton(
            icon = if (isMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
            contentDescription = muteDesc,
            onClick = onToggleMute,
            size = 48.dp,
            iconTint = if (isMuted) RoyalColors.Crimson else RoyalColors.Cyan,
            borderColor = if (isMuted) RoyalColors.Crimson else RoyalColors.GoldBright,
            containerColor = if (isMuted) RoyalColors.Crimson else RoyalColors.NavyElevated,
            kitIconRes = if (isMuted) R.drawable.ext_ic_audio_off else R.drawable.ext_ic_audio_on,
            kitIconAlpha = if (isMuted) 0.85f else 1f,
            testTag = "menu_mute_button"
        )
        RoyalCircleIconButton(
            icon = Icons.Filled.Settings,
            contentDescription = settingsDesc,
            onClick = onSettings,
            size = 48.dp,
            kitIconRes = R.drawable.ext_ic_gear,
            testTag = "menu_settings_button"
        )
    }
}

@Composable
private fun HomePlayerIdentityCard(
    displayName: String,
    level: Int,
    progressFraction: Float,
    statusText: String,
    isSignedIn: Boolean,
    signInLabel: String,
    avatarRes: Int,
    frameId: String?,
    avatarDesc: String,
    reduceMotion: Boolean,
    showCompactUtilities: Boolean,
    isDeveloper: Boolean,
    isMuted: Boolean,
    devDesc: String,
    muteDesc: String,
    settingsDesc: String,
    onOpenProfile: () -> Unit,
    onOpenAuth: () -> Unit,
    onDevConsole: () -> Unit,
    onToggleMute: () -> Unit,
    onSettings: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .royalPressBounce(reduceMotion = reduceMotion, onClick = onOpenProfile)
            .testTag("menu_identity_card")
    ) {
        Image(
            painter = painterResource(R.drawable.home_card_shop),
            contentDescription = null,
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.matchParentSize()
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AnimatedAvatarWithFrame(
                avatarRes = avatarRes,
                frameId = frameId,
                size = 58.dp,
                reduceMotion = reduceMotion,
                contentDescription = avatarDesc
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = displayName,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            shadow = Shadow(color = Color(0xCC060C18), offset = Offset(0f, 1.5f), blurRadius = 2f)
                        ),
                        color = RoyalColors.Cream,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Spacer(Modifier.width(8.dp))
                    // Crowned Lv Badge from sheet
                    Box(
                        modifier = Modifier
                            .size(width = 58.dp, height = 36.dp)
                            .royalShimmerSweep(
                                active = true,
                                reduceMotion = reduceMotion,
                                durationMillis = 4200,
                                tint = RoyalColors.GoldBright
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(R.drawable.home_badge_lv),
                            contentDescription = null,
                            contentScale = ContentScale.FillBounds,
                            modifier = Modifier.fillMaxSize()
                        )
                        Text(
                            text = "Lv.$level",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 11.sp
                            ),
                            color = RoyalColors.GoldBright,
                            modifier = Modifier.padding(top = 7.dp)
                        )
                    }
                }
                Spacer(Modifier.height(5.dp))
                // Sleek recessed XP bar with cyan-gold gradient fill
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color(0xFF0A1426))
                        .border(0.8.dp, RoyalColors.Gold.copy(alpha = 0.45f), RoundedCornerShape(4.dp))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(progressFraction.coerceIn(0.05f, 1f))
                            .clip(RoundedCornerShape(4.dp))
                            .background(
                                Brush.horizontalGradient(
                                    listOf(RoyalColors.Cyan, RoyalColors.GoldBright)
                                )
                            )
                    )
                }
                Spacer(Modifier.height(5.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (isSignedIn) Icons.Filled.VerifiedUser else Icons.Filled.Cloud,
                        contentDescription = null,
                        tint = if (isSignedIn) RoyalColors.Emerald else RoyalColors.Amber,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (isSignedIn) RoyalColors.Emerald else RoyalColors.Amber,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            if (showCompactUtilities || !isSignedIn) {
                Spacer(Modifier.width(6.dp))
                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (showCompactUtilities) {
                        HomeTopUtilityButtons(
                            isDeveloper = isDeveloper,
                            isMuted = isMuted,
                            devDesc = devDesc,
                            muteDesc = muteDesc,
                            settingsDesc = settingsDesc,
                            onDevConsole = onDevConsole,
                            onToggleMute = onToggleMute,
                            onSettings = onSettings
                        )
                    }
                    if (!isSignedIn) {
                        Surface(
                            onClick = onOpenAuth,
                            modifier = Modifier
                                .defaultMinSize(minHeight = 40.dp)
                                .testTag("menu_link_google_chip"),
                            shape = RoundedCornerShape(10.dp),
                            color = RoyalColors.Gold
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = signInLabel,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                    color = RoyalColors.NavyDeep
                                )
                            }
                        }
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
    val shortSeasonBadge = remember(seasonTitle) {
        seasonTitle.substringAfter(":").trim().ifBlank { seasonTitle }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(216.dp)
    ) {
        // Courtyard background cropped inside the ornate royal arch bounds
        CloudMediaArtwork(
            path = "hub/bg_castle.jpg",
            fallbackRes = R.drawable.hero_royal_courtyard,
            contentDescription = gameTitle,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp, vertical = 10.dp).clip(RoundedCornerShape(16.dp))
        )
        // Bottom gradient scrim for crisp title contrast
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp, vertical = 10.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            RoyalColors.NavyDeep.copy(alpha = 0.25f),
                            RoyalColors.NavyDeep.copy(alpha = 0.88f)
                        )
                    )
                )
        )
        // Transparent-arch cutout gold & purple frame overlay
        CloudMediaArtwork(
            path = "ice/ice_frame_royal.webp",
            fallbackRes = R.drawable.home_frame_hero_courtyard,
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.fillMaxSize()
        )

        // Hanging Purple Season Crest Ribbon (Top-Left in RTL = Alignment.TopEnd)
        Surface(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 18.dp, end = 22.dp)
                .royalShimmerSweep(active = true, reduceMotion = reduceMotion, durationMillis = 3600),
            shape = RoundedCornerShape(bottomStart = 16.dp, bottomEnd = 16.dp, topStart = 8.dp, topEnd = 8.dp),
            color = RoyalColors.RoyalPurple.copy(alpha = 0.94f),
            border = BorderStroke(1.5.dp, RoyalColors.GoldBright)
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    painter = painterResource(R.drawable.home_ic_king_avatar),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(34.dp)
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = shortSeasonBadge,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 10.sp
                    ),
                    color = RoyalColors.GoldBright,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // Bottom Title & Season Pill (Bottom-Right in RTL = Alignment.BottomStart)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomStart)
                .padding(horizontal = 24.dp, vertical = 18.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = RoyalColors.NavyDeep.copy(alpha = 0.88f),
                border = BorderStroke(1.2.dp, RoyalColors.GoldBright)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(R.drawable.home_ic_live_compass),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = seasonTitle,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = RoyalColors.GoldBright,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = gameTitle,
                style = MaterialTheme.typography.displayLarge.copy(
                    fontSize = 27.sp,
                    shadow = Shadow(color = Color(0xEE040914), offset = Offset(0f, 3f), blurRadius = 5f)
                ),
                color = RoyalColors.GoldBright,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "$gameSubtitle • $levelBadge",
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Bold,
                    shadow = Shadow(color = Color(0xDD040914), offset = Offset(0f, 2f), blurRadius = 3f)
                ),
                color = RoyalColors.Cream,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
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
    // Row 1: Play Now (Emerald glowing, Right in RTL) + Kingdom Map (Gold castle, Left in RTL)
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        RoyalSpriteActionButton(
            text = if (isAr) "$stringsPlay • م.$highestLevel" else "$stringsPlay • Lv.$highestLevel",
            frameRes = R.drawable.home_btn_play_emerald,
            iconRes = R.drawable.home_ic_play_star,
            onClick = onPlayCurrent,
            reduceMotion = reduceMotion,
            pulse = true,
            shimmer = true,
            height = 56.dp,
            shadowColor = Color(0xFF0A471A),
            modifier = Modifier.weight(1.30f),
            testTag = "menu_play_button"
        )
        RoyalSpriteActionButton(
            text = stringsMap,
            frameRes = R.drawable.home_btn_map_gold,
            iconRes = R.drawable.home_ic_castle_map,
            onClick = onOpenMap,
            reduceMotion = reduceMotion,
            shimmer = true,
            darkText = true,
            height = 60.dp,
            topContentPadding = 12.dp,
            modifier = Modifier.weight(1f),
            testTag = "menu_map_button"
        )
    }

    // Row 2: King's Rescue (Crimson, Right in RTL) + Kingdom Online (Blue ribbon, Left in RTL)
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RoyalSpriteActionButton(
            text = stringsNightmare,
            frameRes = R.drawable.home_btn_rescue_crimson,
            iconRes = R.drawable.home_ic_rescue_sword,
            onClick = onNightmare,
            reduceMotion = reduceMotion,
            height = 52.dp,
            shadowColor = Color(0xFF560A13),
            modifier = Modifier.weight(1f),
            testTag = "menu_nightmare_button"
        )
        RoyalSpriteActionButton(
            text = stringsOnline,
            frameRes = R.drawable.home_btn_online_blue,
            iconRes = R.drawable.home_ic_online_trophy,
            onClick = onOnline,
            reduceMotion = reduceMotion,
            shimmer = true,
            height = 52.dp,
            shadowColor = Color(0xFF0C3468),
            modifier = Modifier.weight(1f),
            testTag = "menu_online_button"
        )
    }
}

@Composable
private fun HomeEventsAndPassStrips(
    liveEventsTitle: String,
    liveEventsBadge: String,
    milestoneTitle: String,
    milestoneBadge: String,
    hasClaimableMilestones: Boolean,
    passTitle: String,
    passBadge: String,
    albumTitle: String,
    albumBadge: String,
    reduceMotion: Boolean,
    onOpenLiveEvents: () -> Unit,
    onOpenMilestones: () -> Unit,
    onOpenPass: () -> Unit,
    onOpenAlbum: () -> Unit
) {
    // Strip 1: Live Events (Right in RTL) + Milestone Vaults (Left in RTL)
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        RoyalEventStripButton(
            title = liveEventsTitle,
            badge = liveEventsBadge,
            frameRes = R.drawable.home_tile_live_events,
            iconRes = R.drawable.home_ic_live_compass,
            badgeColor = RoyalColors.Cyan.copy(alpha = 0.25f),
            badgeTextColor = RoyalColors.Cyan,
            onClick = onOpenLiveEvents,
            reduceMotion = reduceMotion,
            modifier = Modifier.weight(1f),
            testTag = "menu_live_events_button"
        )
        RoyalEventStripButton(
            title = milestoneTitle,
            badge = milestoneBadge,
            frameRes = R.drawable.home_tile_vaults,
            iconRes = R.drawable.home_ic_vault_chest,
            badgeColor = if (hasClaimableMilestones) RoyalColors.Emerald else RoyalColors.Gold.copy(alpha = 0.24f),
            badgeTextColor = if (hasClaimableMilestones) RoyalColors.NavyDeep else RoyalColors.GoldBright,
            onClick = onOpenMilestones,
            reduceMotion = reduceMotion,
            pulseBadge = hasClaimableMilestones,
            modifier = Modifier.weight(1f),
            testTag = "menu_milestones_button"
        )
    }

    // Strip 2: Relics Pass (Right in RTL) + Relics Album (Left in RTL)
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        RoyalEventStripButton(
            title = passTitle,
            badge = passBadge,
            frameRes = R.drawable.home_tile_pass,
            iconRes = R.drawable.home_ic_pass_ticket,
            badgeColor = RoyalColors.Amethyst.copy(alpha = 0.30f),
            badgeTextColor = Color(0xFFE9C8FF),
            onClick = onOpenPass,
            reduceMotion = reduceMotion,
            modifier = Modifier.weight(1f),
            testTag = "menu_relics_pass_button"
        )
        RoyalEventStripButton(
            title = albumTitle,
            badge = albumBadge,
            frameRes = R.drawable.home_tile_album,
            iconRes = R.drawable.home_ic_album_book,
            badgeColor = RoyalColors.Gold.copy(alpha = 0.24f),
            badgeTextColor = RoyalColors.GoldBright,
            onClick = onOpenAlbum,
            reduceMotion = reduceMotion,
            modifier = Modifier.weight(1f),
            testTag = "menu_relics_album_button"
        )
    }
}

@Composable
private fun HomeFeatureCardsGrid(
    shopTitle: String,
    dailyTitle: String,
    questsTitle: String,
    relicHallTitle: String,
    mailboxTitle: String,
    redeemTitle: String,
    supportTitle: String,
    dailyReady: Boolean,
    claimableQuestsCount: Int,
    equippedRelicsCount: Int,
    unreadMailCount: Int,
    reduceMotion: Boolean,
    onShop: () -> Unit,
    onDaily: () -> Unit,
    onQuests: () -> Unit,
    onRelicHall: () -> Unit,
    onMailbox: () -> Unit,
    onRedeemCode: () -> Unit,
    onSupportReport: () -> Unit
) {
    // Grid Row 1 (4 cards, RTL order: Shop -> Daily -> Quests -> Relic Hall)
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        RoyalMenuGridCard(
            title = shopTitle,
            frameRes = R.drawable.home_card_shop,
            iconRes = R.drawable.home_ic_shop_cart,
            badgeText = null,
            badgeBgColor = RoyalColors.Gold,
            badgeTextColor = RoyalColors.NavyDeep,
            onClick = onShop,
            cardHeight = 104.dp,
            iconSize = 42.dp,
            topClearance = 10.dp,
            reduceMotion = reduceMotion,
            modifier = Modifier.weight(1f),
            testTag = "menu_shop_button"
        )
        RoyalMenuGridCard(
            title = dailyTitle,
            frameRes = R.drawable.home_card_daily,
            iconRes = R.drawable.home_ic_daily_chest,
            badgeText = if (dailyReady) "!" else null,
            badgeBgColor = RoyalColors.Emerald,
            badgeTextColor = RoyalColors.NavyDeep,
            onClick = onDaily,
            cardHeight = 104.dp,
            iconSize = 42.dp,
            topClearance = 13.dp,
            pulseBadge = dailyReady,
            reduceMotion = reduceMotion,
            modifier = Modifier.weight(1f),
            testTag = "menu_daily_button"
        )
        RoyalMenuGridCard(
            title = questsTitle,
            frameRes = R.drawable.home_card_quests,
            iconRes = R.drawable.home_ic_quests_scroll,
            badgeText = if (claimableQuestsCount > 0) "$claimableQuestsCount" else null,
            badgeBgColor = RoyalColors.Cyan,
            badgeTextColor = RoyalColors.NavyDeep,
            onClick = onQuests,
            cardHeight = 104.dp,
            iconSize = 40.dp,
            topClearance = 16.dp,
            pulseBadge = claimableQuestsCount > 0,
            reduceMotion = reduceMotion,
            modifier = Modifier.weight(1f),
            testTag = "menu_quests_button"
        )
        RoyalMenuGridCard(
            title = relicHallTitle,
            frameRes = R.drawable.home_card_relic_hall,
            iconRes = R.drawable.home_ic_relic_hall,
            badgeText = "$equippedRelicsCount/2",
            badgeBgColor = RoyalColors.Amethyst,
            badgeTextColor = Color.White,
            onClick = onRelicHall,
            cardHeight = 104.dp,
            iconSize = 40.dp,
            topClearance = 16.dp,
            shimmer = true,
            reduceMotion = reduceMotion,
            modifier = Modifier.weight(1f),
            testTag = "menu_relic_hall_button"
        )
    }

    // Grid Row 2 (3 cards, RTL order: Mailbox -> Redeem Code -> Support)
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        RoyalMenuGridCard(
            title = mailboxTitle,
            frameRes = R.drawable.home_card_mailbox,
            iconRes = R.drawable.home_ic_mailbox_letter,
            badgeText = if (unreadMailCount > 0) "$unreadMailCount" else null,
            badgeBgColor = RoyalColors.GoldBright,
            badgeTextColor = RoyalColors.NavyDeep,
            onClick = onMailbox,
            cardHeight = 92.dp,
            iconSize = 42.dp,
            topClearance = 10.dp,
            pulseBadge = unreadMailCount > 0,
            reduceMotion = reduceMotion,
            modifier = Modifier.weight(1f),
            testTag = "menu_mailbox_button"
        )
        RoyalMenuGridCard(
            title = redeemTitle,
            frameRes = R.drawable.home_card_redeem,
            iconRes = R.drawable.home_ic_redeem_gift,
            badgeText = null,
            badgeBgColor = RoyalColors.Amethyst,
            badgeTextColor = Color.White,
            onClick = onRedeemCode,
            cardHeight = 92.dp,
            iconSize = 42.dp,
            topClearance = 10.dp,
            reduceMotion = reduceMotion,
            modifier = Modifier.weight(1f),
            testTag = "menu_redeem_code_button"
        )
        RoyalMenuGridCard(
            title = supportTitle,
            frameRes = R.drawable.home_card_support,
            iconRes = R.drawable.home_ic_support_heart,
            badgeText = null,
            badgeBgColor = RoyalColors.Crimson,
            badgeTextColor = Color.White,
            onClick = onSupportReport,
            cardHeight = 92.dp,
            iconSize = 40.dp,
            topClearance = 10.dp,
            reduceMotion = reduceMotion,
            modifier = Modifier.weight(1f),
            testTag = "menu_support_report_button"
        )
    }
}
