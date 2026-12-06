package com.example.relics.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.annotation.DrawableRes
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.relics.data.AvatarCatalog
import com.example.relics.data.AvatarFrameCatalog
import com.example.relics.data.MetaCatalog
import com.example.relics.data.MetaProgression
import com.example.relics.model.AvatarFrameId
import com.example.relics.model.CloudUiState
import com.example.relics.model.FrameUnlockStatus
import com.example.relics.model.FriendshipStatus
import com.example.relics.model.GameLanguage
import com.example.relics.ui.components.AnimatedAvatarWithFrame
import com.example.relics.ui.components.AnimatedFramePreviewRing
import com.example.relics.ui.components.RoyalAnimatedBackground
import com.example.relics.ui.components.RoyalButton
import com.example.relics.ui.components.RoyalButtonTone
import com.example.relics.ui.components.RoyalCircleIconButton
import com.example.relics.ui.components.RoyalPanel
import com.example.relics.ui.theme.RoyalColors
import com.example.relics.viewmodel.GameViewModel
import kotlinx.coroutines.delay

@Composable
fun PlayerProfileScreen(vm: GameViewModel) {
    BackHandler { vm.navigateToMainMenuDirect() }

    val context = LocalContext.current
    val profile by vm.profile.collectAsStateWithLifecycle()
    val settings by vm.settings.collectAsStateWithLifecycle()
    val strings by vm.strings.collectAsStateWithLifecycle()
    val user by vm.currentUser.collectAsStateWithLifecycle()
    val friendshipsState by vm.friendshipsState.collectAsStateWithLifecycle()
    val seasonInfo by vm.leaderboardSeasonInfo.collectAsStateWithLifecycle()
    val transactions by vm.transactionsState.collectAsStateWithLifecycle()

    val isAr = settings.language == GameLanguage.AR
    val xpInfo = remember(profile) { AvatarFrameCatalog.computeXpProgress(profile) }
    val avatar = remember(profile.equippedAvatarId) { AvatarCatalog.avatarById(profile.equippedAvatarId) }
    val equippedFrame = remember(profile.equippedFrameId) { AvatarFrameCatalog.frameById(profile.equippedFrameId) }
    val shardSources = remember(seasonInfo) { AvatarFrameCatalog.getShardSources(seasonInfo) }

    var selectedTab by remember { mutableIntStateOf(0) }
    var previewFrameId by remember(profile.equippedFrameId) {
        mutableStateOf(AvatarFrameId.safeParse(profile.equippedFrameId))
    }
    var toastMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(toastMessage) {
        if (toastMessage != null) {
            delay(2600L)
            toastMessage = null
        }
    }

    val copyShareSummary = {
        val summary = if (isAr) {
            "بطل الآثار: ${profile.displayName} | المستوى ${xpInfo.level} (${xpInfo.titleAr}) | النجوم: ${profile.totalStars} | أعلى مرحلة: ${profile.highestUnlockedLevel} | المعارك المنتصرة: ${profile.totalLevelsWon}"
        } else {
            "Relics Hero: ${profile.displayName} | Lv.${xpInfo.level} (${xpInfo.titleEn}) | Stars: ${profile.totalStars} | Highest Level: ${profile.highestUnlockedLevel} | Wins: ${profile.totalLevelsWon}"
        }
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        cm?.setPrimaryClip(ClipData.newPlainText("Relics Profile", summary))
        toastMessage = if (isAr) "تم نسخ ملخص الملف الشخصي للمشاركة" else "Profile summary copied to clipboard"
    }

    RoyalAnimatedBackground(
        graphicsQuality = settings.graphicsQuality,
        reduceMotion = settings.reduceMotion
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier.widthIn(max = 840.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header Navigation Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RoyalCircleIconButton(
                            icon = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = strings.backButton,
                            onClick = { vm.navigateToMainMenuDirect() },
                            testTag = "profile_back_button"
                        )
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                text = strings.playerProfileTitle,
                                style = MaterialTheme.typography.titleLarge,
                                color = RoyalColors.Cream
                            )
                            Text(
                                text = if (user != null) strings.signedInBadge else strings.guestTrialBanner(15),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (user != null) RoyalColors.Emerald else RoyalColors.Amber
                            )
                        }
                    }

                    RoyalCircleIconButton(
                        icon = Icons.Filled.Share,
                        contentDescription = strings.shareProfileSummaryButton,
                        onClick = copyShareSummary,
                        iconTint = RoyalColors.Cyan,
                        borderColor = RoyalColors.Cyan.copy(alpha = 0.6f),
                        testTag = "profile_share_icon_button"
                    )
                }

                AnimatedVisibility(visible = toastMessage != null) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = RoyalColors.EmeraldDeep.copy(alpha = 0.9f),
                        border = BorderStroke(1.dp, RoyalColors.Emerald),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = toastMessage.orEmpty(),
                            style = MaterialTheme.typography.bodyMedium,
                            color = RoyalColors.Cream,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                        )
                    }
                }

                // Hero Profile Banner Card
                RoyalPanel(
                    borderColor = RoyalColors.Gold.copy(alpha = 0.65f),
                    containerColor = RoyalColors.NavySurface.copy(alpha = 0.95f)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(contentAlignment = Alignment.BottomCenter) {
                            AnimatedAvatarWithFrame(
                                avatarRes = avatar.drawableRes,
                                frameId = profile.equippedFrameId,
                                size = 92.dp,
                                reduceMotion = settings.reduceMotion,
                                contentDescription = strings.avatarNames[avatar.id] ?: avatar.id
                            )
                            Surface(
                                shape = CircleShape,
                                color = RoyalColors.GoldBright,
                                border = BorderStroke(1.5.dp, RoyalColors.NavyDeep)
                            ) {
                                Text(
                                    text = "Lv.${xpInfo.level}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                    color = RoyalColors.NavyDeep,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }

                        Spacer(Modifier.width(14.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = profile.displayName.ifBlank { user?.displayName ?: "Hero" },
                                    style = MaterialTheme.typography.titleLarge,
                                    color = RoyalColors.Cream,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                Surface(
                                    onClick = { vm.openAvatarPicker() },
                                    modifier = Modifier
                                        .defaultMinSize(minWidth = 48.dp, minHeight = 36.dp)
                                        .testTag("profile_edit_name_button"),
                                    shape = RoundedCornerShape(10.dp),
                                    color = RoyalColors.NavyElevated,
                                    border = BorderStroke(1.dp, RoyalColors.Gold.copy(alpha = 0.5f))
                                ) {
                                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp)) {
                                        Icon(
                                            imageVector = Icons.Filled.Edit,
                                            contentDescription = strings.changeAvatarButton,
                                            tint = RoyalColors.Gold,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }

                            Text(
                                text = if (isAr) xpInfo.titleAr else xpInfo.titleEn,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                color = RoyalColors.GoldBright
                            )

                            if (equippedFrame != null) {
                                Text(
                                    text = if (isAr) equippedFrame.titleAr else equippedFrame.titleEn,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = RoyalColors.Cyan
                                )
                            }

                            Spacer(Modifier.height(6.dp))
                            Surface(
                                onClick = {
                                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                    cm?.setPrimaryClip(ClipData.newPlainText("Player ID", profile.playerCode))
                                    toastMessage = strings.copiedPlayerIdNotice
                                },
                                shape = RoundedCornerShape(10.dp),
                                color = RoyalColors.NavyElevated,
                                border = BorderStroke(1.dp, RoyalColors.Cyan.copy(alpha = 0.55f)),
                                modifier = Modifier.defaultMinSize(minHeight = 36.dp).testTag("profile_copy_id_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "${strings.playerIdLabel}: ${profile.playerCode}",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                        color = RoyalColors.Cyan
                                    )
                                    Icon(
                                        imageVector = Icons.Filled.ContentCopy,
                                        contentDescription = strings.copyPlayerIdButton,
                                        tint = RoyalColors.GoldBright,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                            if (profile.legacyPlayerCode.isNotBlank()) {
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = "(Legacy: ${profile.legacyPlayerCode})",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = RoyalColors.CreamMuted
                                )
                            }

                            Spacer(Modifier.height(8.dp))
                            LinearProgressIndicator(
                                progress = { xpInfo.progressFraction },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(9.dp)
                                    .clip(RoundedCornerShape(6.dp)),
                                color = RoyalColors.Cyan,
                                trackColor = RoyalColors.NavyDeep
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = strings.xpProgressLabel(xpInfo.level, xpInfo.currentXpInLevel, xpInfo.xpRequiredForNext),
                                style = MaterialTheme.typography.labelSmall,
                                color = RoyalColors.CreamMuted
                            )
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                    // Name Lock & Level-10 Name Change Card Control
                    val isDev by vm.isDeveloper.collectAsStateWithLifecycle()
                    var showCardRename by remember { mutableStateOf(false) }
                    var cardDraftName by remember(profile.displayName) { mutableStateOf(profile.displayName) }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = RoyalColors.NavyCard,
                        border = BorderStroke(1.dp, RoyalColors.Gold.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = strings.nameChangeCardsCountLabel(profile.nameChangeCards),
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = if (profile.nameChangeCards > 0) RoyalColors.GoldBright else RoyalColors.CreamMuted
                                )
                                if (!profile.nameLocked || isDev || profile.nameChangeCards > 0 || profile.raBalance >= vm.nameChangeCostRa) {
                                    RoyalButton(
                                        text = if (profile.nameLocked && !isDev) strings.useNameChangeCardAction else (if (isAr) "تعديل الاسم" else "Edit Name"),
                                        onClick = { showCardRename = !showCardRename },
                                        tone = RoyalButtonTone.GOLD,
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                        testTag = "profile_toggle_rename_card"
                                    )
                                }
                            }
                            if (profile.nameLocked && !isDev) {
                                Text(
                                    text = strings.nameLockedHint,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = RoyalColors.Amber
                                )
                            }
                            AnimatedVisibility(visible = showCardRename) {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    OutlinedTextField(
                                        value = cardDraftName,
                                        onValueChange = { cardDraftName = it.take(40) },
                                        label = { Text(strings.displayNameLabel) },
                                        singleLine = true,
                                        colors = royalTextFieldColors(),
                                        modifier = Modifier.fillMaxWidth().testTag("profile_rename_input")
                                    )
                                    RoyalButton(
                                        text = strings.saveIdentity,
                                        onClick = {
                                            vm.renameWithNameChangeCard(cardDraftName) { ok ->
                                                if (ok) {
                                                    showCardRename = false
                                                    toastMessage = strings.renameSuccessNotice
                                                }
                                            }
                                        },
                                        enabled = cardDraftName.trim().length >= 2 && cardDraftName.trim() != profile.displayName &&
                                            (!profile.nameLocked || isDev || profile.nameChangeCards > 0),
                                        modifier = Modifier.fillMaxWidth(),
                                        tone = RoyalButtonTone.EMERALD,
                                        testTag = "profile_use_name_card_button"
                                    )
                                    if (profile.nameLocked && !isDev) {
                                        RoyalButton(
                                            text = strings.renameWithRaAction(vm.nameChangeCostRa),
                                            onClick = {
                                                vm.renameWithNameChangeCard(cardDraftName, payWithRa = true) { ok ->
                                                    if (ok) {
                                                        showCardRename = false
                                                        toastMessage = strings.renameSuccessNotice
                                                    }
                                                }
                                            },
                                            enabled = cardDraftName.trim().length >= 2 && cardDraftName.trim() != profile.displayName &&
                                                profile.raBalance >= vm.nameChangeCostRa,
                                            modifier = Modifier.fillMaxWidth(),
                                            tone = RoyalButtonTone.GOLD,
                                            testTag = "profile_use_name_ra_button"
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    // Action Buttons Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        RoyalButton(
                            text = strings.changeAvatarButton,
                            onClick = { selectedTab = 1 },
                            modifier = Modifier.weight(1f),
                            tone = RoyalButtonTone.NAVY,
                            icon = Icons.Filled.Person,
                            testTag = "profile_btn_avatars",
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp)
                        )
                        RoyalButton(
                            text = strings.changeFrameButton,
                            onClick = { selectedTab = 2 },
                            modifier = Modifier.weight(1f),
                            tone = RoyalButtonTone.AMETHYST,
                            icon = Icons.Filled.AutoAwesome,
                            testTag = "profile_btn_frames",
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp)
                        )
                        RoyalButton(
                            text = strings.shareProfileSummaryButton,
                            onClick = copyShareSummary,
                            modifier = Modifier.weight(1f),
                            tone = RoyalButtonTone.GOLD,
                            icon = Icons.Filled.Share,
                            testTag = "profile_btn_share",
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp)
                        )
                    }
                }

                // 4 Summary Stat Cards
                BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                    val isWide = maxWidth >= 600.dp
                    val stats = listOf(
                        ProfileStatItem(
                            label = if (isAr) "النجوم" else "Stars",
                            value = profile.totalStars.toString(),
                            icon = Icons.Filled.Star,
                            tint = RoyalColors.GoldBright,
                            kitIconRes = R.drawable.kit_ic_star
                        ),
                        ProfileStatItem(
                            label = if (isAr) "أعلى مرحلة" else "Max Stage",
                            value = "#${profile.highestUnlockedLevel}",
                            icon = Icons.Filled.EmojiEvents,
                            tint = RoyalColors.Emerald,
                            kitIconRes = R.drawable.kit_ic_crown
                        ),
                        ProfileStatItem(
                            label = if (isAr) "المعارك" else "Wins",
                            value = profile.totalLevelsWon.toString(),
                            icon = Icons.Filled.MilitaryTech,
                            tint = RoyalColors.Cyan,
                            kitIconRes = R.drawable.kit_ic_trophy
                        ),
                        ProfileStatItem(
                            label = strings.nightmareModeTitle,
                            value = profile.clearedNightmares.size.toString(),
                            icon = Icons.Filled.LocalFireDepartment,
                            tint = RoyalColors.Crimson
                        )
                    )
                    if (isWide) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            stats.forEach { item ->
                                ProfileStatCard(
                                    label = item.label,
                                    value = item.value,
                                    icon = item.icon,
                                    tint = item.tint,
                                    kitIconRes = item.kitIconRes,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                ProfileStatCard(stats[0].label, stats[0].value, stats[0].icon, stats[0].tint, stats[0].kitIconRes, Modifier.weight(1f))
                                ProfileStatCard(stats[1].label, stats[1].value, stats[1].icon, stats[1].tint, stats[1].kitIconRes, Modifier.weight(1f))
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                ProfileStatCard(stats[2].label, stats[2].value, stats[2].icon, stats[2].tint, stats[2].kitIconRes, Modifier.weight(1f))
                                ProfileStatCard(stats[3].label, stats[3].value, stats[3].icon, stats[3].tint, stats[3].kitIconRes, Modifier.weight(1f))
                            }
                        }
                    }
                }

                // 5-Tab Bar
                val tabs = listOf(
                    strings.profileOverviewTab,
                    strings.profileAvatarsTab,
                    strings.profileFramesTab,
                    strings.profileAchievementsTab,
                    strings.profileFriendsTab
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    tabs.forEachIndexed { idx, title ->
                        val active = selectedTab == idx
                        Surface(
                            onClick = { selectedTab = idx },
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("profile_tab_$idx"),
                            shape = RoundedCornerShape(14.dp),
                            color = if (active) RoyalColors.Gold else RoyalColors.NavyCard,
                            border = BorderStroke(1.2.dp, if (active) RoyalColors.GoldBright else RoyalColors.Gold.copy(alpha = 0.35f))
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                            ) {
                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = if (active) FontWeight.ExtraBold else FontWeight.SemiBold
                                    ),
                                    color = if (active) RoyalColors.NavyDeep else RoyalColors.Cream
                                )
                            }
                        }
                    }
                }

                // Tab Content
                when (selectedTab) {
                    0 -> {
                        // Stats Overview & Privacy Controls
                        RoyalPanel(borderColor = RoyalColors.Cyan.copy(alpha = 0.5f)) {
                            Text(
                                text = strings.profileOverviewTab,
                                style = MaterialTheme.typography.titleMedium,
                                color = RoyalColors.GoldBright
                            )
                            Spacer(Modifier.height(10.dp))
                            val rows = listOf(
                                strings.raCurrencyLabel to "${profile.effectiveRa}",
                                strings.rsCurrencyLabel to "${profile.rsBalance}",
                                strings.relicShardsLabel to "${profile.relicShards}",
                                (if (isAr) "إجمالي المحاولات / الانتصارات" else "Attempts / Wins") to "${profile.levelAttempts} / ${profile.levelWins}",
                                (if (isAr) "القطع المطابقة" else "Pieces Matched") to profile.totalPiecesMatched.toString(),
                                (if (isAr) "القطع الخاصة المصنوعة" else "Specials Forged") to profile.totalSpecialsForged.toString(),
                                (if (isAr) "العقبات المحطمة" else "Obstacles Broken") to profile.totalObstaclesBroken.toString(),
                                (if (isAr) "العملات المكتسبة باللعب" else "Earned Gameplay Coins") to "${profile.earnedCoins}",
                                (if (isAr) "العملات المشتراة/المهداة" else "Purchased/Admin Coins") to "${profile.purchasedCoins}",
                                (if (isAr) "أعلى مجموع نقاط" else "Best Total Score") to "${profile.bestTotalScore}",
                                (if (isAr) "عدد الجلسات" else "Sessions Played") to "${profile.sessionsPlayed}"
                            )
                            rows.forEach { (k, v) ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 5.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(text = k, style = MaterialTheme.typography.bodyMedium, color = RoyalColors.CreamMuted)
                                    Text(text = v, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold), color = RoyalColors.Cream)
                                }
                            }
                        }

                        RoyalPanel(borderColor = RoyalColors.Amethyst.copy(alpha = 0.65f)) {
                            Text(
                                text = strings.transactionLedgerTitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = RoyalColors.GoldBright
                            )
                            Spacer(Modifier.height(8.dp))
                            if (transactions.isEmpty()) {
                                Text(
                                    text = strings.transactionLedgerEmpty,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = RoyalColors.CreamMuted
                                )
                            } else {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    transactions.take(30).forEach { tx ->
                                        val isPositive = tx.amount >= 0
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(RoyalColors.NavyDeep.copy(alpha = 0.65f))
                                                .padding(horizontal = 10.dp, vertical = 8.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = tx.type.ifBlank { tx.reason },
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = RoyalColors.Cream,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                if (tx.reason.isNotBlank() && tx.reason != tx.type) {
                                                    Text(
                                                        text = tx.reason,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = RoyalColors.CreamMuted,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                            }
                                            Column(horizontalAlignment = Alignment.End) {
                                                val sign = if (isPositive) "+" else ""
                                                Text(
                                                    text = "$sign${tx.amount} ${tx.currency}",
                                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                                    color = if (isPositive) RoyalColors.Emerald else RoyalColors.Crimson
                                                )
                                                Text(
                                                    text = "RA ${tx.balanceAfterRa} • RS ${tx.balanceAfterRs}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = RoyalColors.GoldBright
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        RoyalPanel(borderColor = RoyalColors.Emerald.copy(alpha = 0.5f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Visibility,
                                    contentDescription = null,
                                    tint = RoyalColors.Emerald,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = strings.profilePublicPrivacyLabel,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = RoyalColors.Cream
                                    )
                                    Text(
                                        text = strings.profilePublicPrivacyHint,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = RoyalColors.CreamMuted
                                    )
                                }
                                Switch(
                                    checked = profile.profilePublicVisible,
                                    onCheckedChange = { vm.updateProfilePrivacy(it) },
                                    modifier = Modifier.testTag("profile_privacy_switch"),
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = RoyalColors.NavyDeep,
                                        checkedTrackColor = RoyalColors.Emerald
                                    )
                                )
                            }
                        }
                    }

                    1 -> {
                        // Avatars Gallery (All 10 standalone square portraits)
                        RoyalPanel(borderColor = RoyalColors.Gold.copy(alpha = 0.55f)) {
                            Text(
                                text = "${strings.profileAvatarsTab} (${AvatarCatalog.AVATARS.size})",
                                style = MaterialTheme.typography.titleMedium,
                                color = RoyalColors.GoldBright
                            )
                            Spacer(Modifier.height(10.dp))

                            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                                val cols = if (maxWidth >= 600.dp) 3 else 2
                                val rows = AvatarCatalog.AVATARS.chunked(cols)
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    rows.forEach { rowItems ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            rowItems.forEach { av ->
                                                val unlocked = AvatarCatalog.isAvatarUnlocked(av, profile)
                                                val equipped = profile.equippedAvatarId == av.id
                                                Surface(
                                                    onClick = {
                                                        if (unlocked) {
                                                            vm.updatePlayerIdentity(
                                                                profile.displayName.ifBlank { user?.displayName ?: "Hero" },
                                                                av.id
                                                            )
                                                        }
                                                    },
                                                    enabled = unlocked,
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .alpha(if (unlocked) 1f else 0.6f)
                                                        .testTag("profile_avatar_card_${av.id}"),
                                                    shape = RoundedCornerShape(16.dp),
                                                    color = if (equipped) RoyalColors.NavyElevated else RoyalColors.NavyCard,
                                                    border = BorderStroke(
                                                        if (equipped) 2.dp else 1.dp,
                                                        if (equipped) RoyalColors.GoldBright else RoyalColors.Gold.copy(alpha = 0.3f)
                                                    )
                                                ) {
                                                    Column(
                                                        modifier = Modifier.padding(10.dp),
                                                        horizontalAlignment = Alignment.CenterHorizontally
                                                    ) {
                                                        Box(contentAlignment = Alignment.TopEnd) {
                                                            Image(
                                                                painter = painterResource(av.drawableRes),
                                                                contentDescription = strings.avatarNames[av.id] ?: av.id,
                                                                contentScale = ContentScale.Crop,
                                                                modifier = Modifier
                                                                    .size(76.dp)
                                                                    .clip(RoundedCornerShape(14.dp))
                                                                    .border(
                                                                        1.5.dp,
                                                                        if (equipped) RoyalColors.GoldBright else RoyalColors.Slate,
                                                                        RoundedCornerShape(14.dp)
                                                                    )
                                                            )
                                                            if (!unlocked) {
                                                                Box(
                                                                    modifier = Modifier
                                                                        .padding(4.dp)
                                                                        .clip(CircleShape)
                                                                        .background(RoyalColors.NavyDeep.copy(alpha = 0.85f))
                                                                        .padding(4.dp)
                                                                ) {
                                                                    Image(
                                                                        painter = painterResource(R.drawable.kit_ic_lock),
                                                                        contentDescription = strings.locked,
                                                                        contentScale = ContentScale.Fit,
                                                                        modifier = Modifier.size(16.dp)
                                                                    )
                                                                }
                                                            } else if (equipped) {
                                                                Box(
                                                                    modifier = Modifier
                                                                        .padding(4.dp)
                                                                        .clip(CircleShape)
                                                                        .background(RoyalColors.Emerald)
                                                                        .padding(3.dp)
                                                                ) {
                                                                    Icon(
                                                                        imageVector = Icons.Filled.CheckCircle,
                                                                        contentDescription = strings.equipped,
                                                                        tint = RoyalColors.NavyDeep,
                                                                        modifier = Modifier.size(14.dp)
                                                                    )
                                                                }
                                                            }
                                                        }
                                                        Spacer(Modifier.height(8.dp))
                                                        Text(
                                                            text = strings.avatarNames[av.id] ?: av.id,
                                                            style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.sp),
                                                            color = RoyalColors.Cream,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                        Text(
                                                            text = if (equipped) {
                                                                strings.equipped
                                                            } else if (unlocked) {
                                                                strings.avatarUnlocked
                                                            } else {
                                                                strings.avatarUnlockHints[av.id].orEmpty()
                                                            },
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = when {
                                                                equipped -> RoyalColors.GoldBright
                                                                unlocked -> RoyalColors.Emerald
                                                                else -> RoyalColors.Amber
                                                            },
                                                            maxLines = 2,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                    }
                                                }
                                            }
                                            repeat(cols - rowItems.size) {
                                                Spacer(Modifier.weight(1f))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    2 -> {
                        // Frames Gallery + Live Preview + Non-Buyable Badges + Shard Sources
                        val previewDef = AvatarFrameCatalog.FRAMES.firstOrNull { it.id == previewFrameId }
                        val previewOwned = previewFrameId?.let { it.name in profile.unlockedFrames } == true
                        RoyalPanel(borderColor = RoyalColors.Amethyst.copy(alpha = 0.7f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AnimatedAvatarWithFrame(
                                    avatarRes = avatar.drawableRes,
                                    frameId = previewFrameId?.name,
                                    size = 86.dp,
                                    reduceMotion = settings.reduceMotion,
                                    contentDescription = previewDef?.let { if (isAr) it.titleAr else it.titleEn }
                                )
                                Spacer(Modifier.width(14.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = previewDef?.let { if (isAr) it.titleAr else it.titleEn }
                                            ?: if (isAr) "بدون إطار" else "No Frame",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = RoyalColors.Cream
                                    )
                                    Text(
                                        text = previewDef?.let { if (isAr) it.unlockRuleAr else it.unlockRuleEn }
                                            ?: if (isAr) "اختر إطاراً لمعاينته على صورتك مباشرة." else "Tap any frame below to preview it live.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = RoyalColors.CreamMuted
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = RoyalColors.CrimsonDeep.copy(alpha = 0.65f),
                                        border = BorderStroke(1.dp, RoyalColors.Amber.copy(alpha = 0.6f))
                                    ) {
                                        Text(
                                            text = strings.nonBuyableFrameBadge,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = RoyalColors.GoldBright,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                RoyalButton(
                                    text = strings.clearFrameButton,
                                    onClick = {
                                        previewFrameId = null
                                        vm.equipFrame(null)
                                    },
                                    modifier = Modifier.weight(1f),
                                    tone = RoyalButtonTone.NAVY,
                                    testTag = "profile_clear_frame_button"
                                )
                                RoyalButton(
                                    text = if (previewOwned) strings.equip else strings.unlockFrameButton,
                                    onClick = {
                                        val target = previewFrameId
                                        if (target != null) {
                                            if (previewOwned) {
                                                vm.equipFrame(target)
                                            } else {
                                                vm.unlockReadyFrame(target)
                                            }
                                        }
                                    },
                                    enabled = previewFrameId != null && (
                                        previewOwned || (previewDef != null && (profile.frameShards[previewDef.id.name] ?: 0) >= previewDef.requiredShards)
                                        ),
                                    modifier = Modifier.weight(1f),
                                    tone = RoyalButtonTone.GOLD,
                                    testTag = "profile_apply_preview_frame_button"
                                )
                            }
                        }

                        // All 10 Animated Frame Cards
                        AvatarFrameCatalog.FRAMES.forEach { def ->
                            val status = AvatarFrameCatalog.frameStatus(def, profile)
                            val shards = profile.frameShards[def.id.name] ?: 0
                            val isEquipped = profile.equippedFrameId == def.id.name
                            val statusText = when (status) {
                                FrameUnlockStatus.OWNED -> if (isEquipped) strings.equipped else strings.frameStatusOwned
                                FrameUnlockStatus.READY_TO_UNLOCK -> strings.frameStatusReady
                                FrameUnlockStatus.COLLECTING -> strings.frameStatusCollecting
                                FrameUnlockStatus.LOCKED -> strings.frameStatusLocked
                            }
                            val statusColor = when (status) {
                                FrameUnlockStatus.OWNED -> RoyalColors.Emerald
                                FrameUnlockStatus.READY_TO_UNLOCK -> RoyalColors.GoldBright
                                FrameUnlockStatus.COLLECTING -> RoyalColors.Cyan
                                FrameUnlockStatus.LOCKED -> RoyalColors.Slate
                            }
                            RoyalPanel(
                                borderColor = if (previewFrameId == def.id) RoyalColors.GoldBright else statusColor.copy(alpha = 0.55f)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    AnimatedFramePreviewRing(
                                        frameId = def.id,
                                        size = 66.dp,
                                        reduceMotion = settings.reduceMotion
                                    )
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                text = if (isAr) def.titleAr else def.titleEn,
                                                style = MaterialTheme.typography.titleMedium,
                                                color = RoyalColors.Cream
                                            )
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = statusColor.copy(alpha = 0.2f),
                                                border = BorderStroke(1.dp, statusColor.copy(alpha = 0.6f))
                                            ) {
                                                Text(
                                                    text = statusText,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = statusColor,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                        Text(
                                            text = if (isAr) def.unlockRuleAr else def.unlockRuleEn,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = RoyalColors.CreamMuted
                                        )
                                        Spacer(Modifier.height(6.dp))
                                        LinearProgressIndicator(
                                            progress = { (shards.toFloat() / def.requiredShards.coerceAtLeast(1)).coerceIn(0f, 1f) },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(7.dp)
                                                .clip(RoundedCornerShape(4.dp)),
                                            color = statusColor,
                                            trackColor = RoyalColors.NavyDeep
                                        )
                                        Spacer(Modifier.height(3.dp))
                                        Text(
                                            text = strings.shardsProgressLabel(shards, def.requiredShards),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = statusColor
                                        )
                                    }
                                }
                                Spacer(Modifier.height(10.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    RoyalButton(
                                        text = strings.previewFrameButton,
                                        onClick = { previewFrameId = def.id },
                                        modifier = Modifier.weight(1f),
                                        tone = RoyalButtonTone.NAVY,
                                        testTag = "frame_preview_${def.id.name.lowercase()}"
                                    )
                                    when (status) {
                                        FrameUnlockStatus.OWNED -> RoyalButton(
                                            text = if (isEquipped) strings.equipped else strings.equip,
                                            onClick = { vm.equipFrame(def.id) },
                                            enabled = !isEquipped,
                                            modifier = Modifier.weight(1f),
                                            tone = RoyalButtonTone.EMERALD,
                                            testTag = "frame_equip_${def.id.name.lowercase()}"
                                        )
                                        FrameUnlockStatus.READY_TO_UNLOCK -> RoyalButton(
                                            text = strings.unlockFrameButton,
                                            onClick = {
                                                if (vm.unlockReadyFrame(def.id)) {
                                                    previewFrameId = def.id
                                                }
                                            },
                                            modifier = Modifier.weight(1f),
                                            tone = RoyalButtonTone.GOLD,
                                            testTag = "frame_unlock_${def.id.name.lowercase()}"
                                        )
                                        else -> {}
                                    }
                                }
                            }
                        }

                        // Claimable Shard Sources
                        RoyalPanel(borderColor = RoyalColors.Cyan.copy(alpha = 0.6f)) {
                            Text(
                                text = strings.shardSourcesTitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = RoyalColors.Cyan
                            )
                            Spacer(Modifier.height(8.dp))
                            val rank = vm.currentLeaderboardRank()
                            shardSources.forEach { src ->
                                val claimed = src.claimId in profile.claimedFrameRewardIds
                                val eligible = AvatarFrameCatalog.isSourceEligible(src, profile, rank, rank)
                                val progress = AvatarFrameCatalog.sourceProgressValue(src, profile, rank, rank)
                                val frameDef = AvatarFrameCatalog.frameById(src.frameId.name)
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = RoyalColors.NavyCard,
                                    border = BorderStroke(1.dp, (if (eligible) RoyalColors.GoldBright else RoyalColors.Slate).copy(alpha = 0.35f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = if (isAr) src.titleAr else src.titleEn,
                                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                                color = RoyalColors.Cream
                                            )
                                            Text(
                                                text = "+${src.shards} ${frameDef?.let { if (isAr) it.titleAr else it.titleEn }.orEmpty()} (${progress.coerceAtMost(src.targetValue)}/${src.targetValue})",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = RoyalColors.CreamMuted
                                            )
                                        }
                                        Spacer(Modifier.width(8.dp))
                                        when {
                                            claimed -> Text(
                                                text = strings.claimed,
                                                style = MaterialTheme.typography.labelLarge,
                                                color = RoyalColors.Emerald
                                            )
                                            eligible -> RoyalButton(
                                                text = strings.claim,
                                                onClick = { vm.claimFrameShard(src) },
                                                tone = RoyalButtonTone.GOLD,
                                                testTag = "claim_shard_${src.claimId}",
                                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                                            )
                                            else -> Icon(
                                                imageVector = Icons.Filled.Lock,
                                                contentDescription = strings.locked,
                                                tint = RoyalColors.Slate
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    3 -> {
                        // Achievements Tab
                        RoyalPanel(borderColor = RoyalColors.Gold.copy(alpha = 0.55f)) {
                            Text(
                                text = strings.achievementsTab,
                                style = MaterialTheme.typography.titleMedium,
                                color = RoyalColors.GoldBright
                            )
                            Spacer(Modifier.height(8.dp))
                            MetaCatalog.ACHIEVEMENT_CATALOG.forEach { ach ->
                                val progress = MetaProgression.getAchievementProgress(profile, ach)
                                val claimable = MetaProgression.isAchievementClaimable(profile, ach)
                                val claimed = ach.id in profile.claimedAchievementIds
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = RoyalColors.NavyCard,
                                    border = BorderStroke(1.dp, (if (claimable) RoyalColors.GoldBright else RoyalColors.Slate).copy(alpha = 0.35f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = strings.achievementTitles[ach.id] ?: ach.id,
                                                style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp),
                                                color = RoyalColors.Cream
                                            )
                                            Text(
                                                text = "${progress.coerceAtMost(ach.target)} / ${ach.target}  •  +${ach.coinReward} ${strings.coinsLabel}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = RoyalColors.Gold
                                            )
                                        }
                                        when {
                                            claimed -> Text(
                                                text = strings.claimed,
                                                style = MaterialTheme.typography.labelLarge,
                                                color = RoyalColors.Emerald
                                            )
                                            claimable -> RoyalButton(
                                                text = strings.claim,
                                                onClick = { vm.claimAchievement(ach.id) },
                                                tone = RoyalButtonTone.GOLD,
                                                testTag = "profile_claim_ach_${ach.id}",
                                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                                            )
                                            else -> Icon(
                                                imageVector = Icons.Filled.Lock,
                                                contentDescription = strings.locked,
                                                tint = RoyalColors.Slate
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    else -> {
                        // Friends & Blocklist Tab
                        val myUid = user?.uid.orEmpty()
                        val acceptedFriends = ((friendshipsState as? CloudUiState.Success)?.data ?: emptyList())
                            .filter { it.status == FriendshipStatus.ACCEPTED.name }

                        RoyalPanel(borderColor = RoyalColors.Cyan.copy(alpha = 0.55f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "${strings.friendsTab} (${acceptedFriends.size})",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = RoyalColors.Cyan
                                )
                                RoyalButton(
                                    text = strings.onlineHubTitle,
                                    onClick = { vm.navigateToOnlineHub() },
                                    tone = RoyalButtonTone.CYAN,
                                    icon = Icons.Filled.Public,
                                    testTag = "profile_open_online_button",
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                            if (user == null) {
                                Text(
                                    text = strings.offlineNoticeHonest,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = RoyalColors.Amber
                                )
                                Spacer(Modifier.height(8.dp))
                                RoyalButton(
                                    text = strings.signInButton,
                                    onClick = { vm.openAuthPrompt() },
                                    tone = RoyalButtonTone.GOLD,
                                    icon = Icons.Filled.VerifiedUser,
                                    testTag = "profile_signin_button"
                                )
                            } else if (acceptedFriends.isEmpty()) {
                                Text(
                                    text = if (isAr) "لا يوجد أصدقاء مضافون بعد. أضف أصدقاء من العالم المتصل!" else "No friends added yet. Add friends from the Online Hub!",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = RoyalColors.CreamMuted
                                )
                            } else {
                                acceptedFriends.forEach { fr ->
                                    val otherName = if (fr.requesterUid == myUid) fr.recipientName else fr.requesterName
                                    val otherUid = if (fr.requesterUid == myUid) fr.recipientUid else fr.requesterUid
                                    val otherAvatar = AvatarCatalog.avatarById(
                                        if (fr.requesterUid == myUid) fr.recipientAvatarId else fr.requesterAvatarId
                                    )
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Image(
                                            painter = painterResource(otherAvatar.drawableRes),
                                            contentDescription = otherName,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .size(42.dp)
                                                .clip(CircleShape)
                                                .border(1.2.dp, RoyalColors.Gold, CircleShape)
                                        )
                                        Spacer(Modifier.width(10.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(otherName, style = MaterialTheme.typography.titleMedium, color = RoyalColors.Cream)
                                            Text("@${otherUid.take(10)}", style = MaterialTheme.typography.labelSmall, color = RoyalColors.Gold)
                                        }
                                    }
                                }
                            }
                        }

                        if (profile.blockedUids.isNotEmpty()) {
                            RoyalPanel(borderColor = RoyalColors.Crimson.copy(alpha = 0.55f)) {
                                Text(
                                    text = "${strings.blockedUsersLabel} (${profile.blockedUids.size})",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = RoyalColors.Crimson
                                )
                                Spacer(Modifier.height(8.dp))
                                profile.blockedUids.forEach { blockedUid ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                            Icon(Icons.Filled.Block, contentDescription = null, tint = RoyalColors.Crimson, modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(8.dp))
                                            Text(
                                                text = blockedUid,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = RoyalColors.CreamMuted,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        RoyalButton(
                                            text = strings.unblockUserButton,
                                            onClick = { vm.unblockUser(blockedUid) },
                                            tone = RoyalButtonTone.NAVY,
                                            testTag = "profile_unblock_$blockedUid",
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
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

private data class ProfileStatItem(
    val label: String,
    val value: String,
    val icon: ImageVector,
    val tint: Color,
    @DrawableRes val kitIconRes: Int? = null
)

@Composable
private fun ProfileStatCard(
    label: String,
    value: String,
    icon: ImageVector,
    tint: Color,
    @DrawableRes kitIconRes: Int? = null,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = RoyalColors.NavyCard,
        border = BorderStroke(1.2.dp, tint.copy(alpha = 0.45f))
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (kitIconRes != null) {
                Image(
                    painter = painterResource(kitIconRes),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(26.dp)
                )
            } else {
                Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                color = RoyalColors.Cream,
                maxLines = 1
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = RoyalColors.CreamMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
