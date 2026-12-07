package com.example.relics.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Weekend
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.foundation.Image
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.relics.data.AvatarCatalog
import com.example.relics.model.AccountStatus
import com.example.relics.model.CloudUiState
import com.example.relics.model.GameLanguage
import com.example.relics.model.LeaderboardSeasonInfo
import com.example.relics.model.PublicPlayerCard
import com.example.relics.ui.components.AnimatedAvatarWithFrame
import com.example.relics.ui.components.RoyalAnimatedBackground
import com.example.relics.ui.components.RoyalButton
import com.example.relics.ui.components.RoyalButtonTone
import com.example.relics.ui.components.RoyalCircleIconButton
import com.example.relics.ui.components.RoyalDialogHeader
import com.example.relics.ui.components.RoyalPanel
import com.example.relics.ui.theme.RoyalColors
import com.example.relics.viewmodel.GameViewModel

@Composable
fun OnlineHubScreen(vm: GameViewModel) {
    BackHandler { vm.navigateToMainMenuDirect() }

    val context = LocalContext.current
    val profile by vm.profile.collectAsStateWithLifecycle()
    val settings by vm.settings.collectAsStateWithLifecycle()
    val strings by vm.strings.collectAsStateWithLifecycle()
    val user by vm.currentUser.collectAsStateWithLifecycle()
    val accountStatus by vm.accountStatus.collectAsStateWithLifecycle()
    val leaderboardState by vm.leaderboardState.collectAsStateWithLifecycle()
    val statusBanner by vm.onlineStatusBanner.collectAsStateWithLifecycle()
    val seasonInfo by vm.leaderboardSeasonInfo.collectAsStateWithLifecycle()
    val inspectedPlayer by vm.inspectedPlayerCard.collectAsStateWithLifecycle()

    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    val avatar = remember(profile.equippedAvatarId) { AvatarCatalog.avatarById(profile.equippedAvatarId) }
    val isAr = settings.language == GameLanguage.AR

    RoyalAnimatedBackground(
        graphicsQuality = settings.graphicsQuality,
        reduceMotion = settings.reduceMotion
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(modifier = Modifier.widthIn(max = 720.dp)) {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RoyalCircleIconButton(
                        icon = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = strings.backButton,
                        onClick = { vm.navigateToMainMenuDirect() },
                        iconTint = RoyalColors.Cyan,
                        borderColor = RoyalColors.Cyan.copy(alpha = 0.5f),
                        testTag = "online_back_button"
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = strings.onlineHubTitle,
                        style = MaterialTheme.typography.headlineMedium,
                        color = RoyalColors.Cream,
                        modifier = Modifier.weight(1f)
                    )
                    RoyalCircleIconButton(
                        icon = Icons.Filled.Edit,
                        contentDescription = strings.avatarsTitle,
                        onClick = { vm.openAvatarPicker() },
                        testTag = "online_edit_avatar_button"
                    )
                    Spacer(Modifier.width(6.dp))
                    RoyalCircleIconButton(
                        icon = Icons.AutoMirrored.Filled.Logout,
                        contentDescription = strings.signOut,
                        onClick = { vm.signOut(context) },
                        iconTint = RoyalColors.Crimson,
                        borderColor = RoyalColors.Crimson.copy(alpha = 0.5f),
                        testTag = "online_signout_button"
                    )
                }

                // My Identity Card (with Animated Frame)
                RoyalPanel(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    containerColor = RoyalColors.NavyCard,
                    contentPadding = PaddingValues(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AnimatedAvatarWithFrame(
                            avatarRes = avatar.drawableRes,
                            frameId = profile.equippedFrameId,
                            size = 50.dp,
                            reduceMotion = settings.reduceMotion,
                            contentDescription = strings.avatarsTitle
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = profile.displayName.ifBlank { user?.displayName ?: "Hero" },
                                style = MaterialTheme.typography.titleMedium,
                                color = RoyalColors.Cream
                            )
                            Text(
                                text = "★ ${profile.totalStars} • ${strings.levelPrefix(profile.highestUnlockedLevel)} • ${user?.email.orEmpty()}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = RoyalColors.Gold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (accountStatus == AccountStatus.VIP) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = RoyalColors.Gold
                            ) {
                                Text(
                                    text = strings.vipTag,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = RoyalColors.NavyDeep,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }
                    if (accountStatus == AccountStatus.SUSPENDED) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = strings.accountSuspendedNotice,
                            style = MaterialTheme.typography.labelLarge,
                            color = RoyalColors.Crimson
                        )
                    }
                }

                if (!statusBanner.isNullOrBlank()) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp),
                        shape = RoundedCornerShape(12.dp),
                        color = RoyalColors.EmeraldDeep,
                        border = BorderStroke(1.dp, RoyalColors.Emerald)
                    ) {
                        Text(
                            text = statusBanner.orEmpty(),
                            style = MaterialTheme.typography.labelLarge,
                            color = RoyalColors.Cream,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }

                Spacer(Modifier.height(6.dp))

                // 4 Main Online Hub Tabs
                val tabs = listOf(
                    strings.leaderboardTab to Icons.Filled.EmojiEvents,
                    strings.clansTab to Icons.Filled.Groups,
                    strings.friendsTab to Icons.Filled.People,
                    strings.eventsTab to Icons.Filled.Weekend
                )
                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = RoyalColors.NavySurface,
                    contentColor = RoyalColors.Gold,
                    indicator = { positions ->
                        TabRowDefaults.SecondaryIndicator(
                            modifier = Modifier.tabIndicatorOffset(positions[selectedTab]),
                            color = RoyalColors.Gold
                        )
                    }
                ) {
                    tabs.forEachIndexed { idx, (label, icon) ->
                        Tab(
                            selected = selectedTab == idx,
                            onClick = {
                                vm.playUiClick()
                                selectedTab = idx
                            },
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("online_tab_$idx"),
                            text = {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            icon = {
                                Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
                            }
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    when (selectedTab) {
                        0 -> LeaderboardTabContent(
                            state = leaderboardState,
                            myUid = user?.uid.orEmpty(),
                            blockedUids = profile.blockedUids.toSet(),
                            seasonInfo = seasonInfo,
                            reduceMotion = settings.reduceMotion,
                            isAr = isAr,
                            strings = strings,
                            onInspectPlayer = { card -> vm.inspectPlayer(card) }
                        )
                        1 -> ClansTabContent(vm = vm)
                        2 -> FriendsTabContent(vm = vm)
                        else -> LiveEventsTabContent(vm = vm)
                    }
                }
            }
        }
    }

    inspectedPlayer?.let { target ->
        InspectPlayerDialog(
            player = target,
            isMe = target.userId == user?.uid,
            reduceMotion = settings.reduceMotion,
            strings = strings,
            onDismiss = { vm.inspectPlayer(null) },
            onAddFriend = { vm.sendFriendRequest(target) },
            onBlock = { vm.blockUser(target.userId) }
        )
    }
}

@Composable
private fun LeaderboardTabContent(
    state: CloudUiState<List<PublicPlayerCard>>,
    myUid: String,
    blockedUids: Set<String>,
    seasonInfo: LeaderboardSeasonInfo,
    reduceMotion: Boolean,
    isAr: Boolean,
    strings: com.example.relics.i18n.GameStrings,
    onInspectPlayer: (PublicPlayerCard) -> Unit
) {
    var subTab by rememberSaveable { mutableIntStateOf(0) }
    val subTabs = listOf(
        strings.leaderboardGlobalTab,
        strings.leaderboardWeeklyTab,
        strings.leaderboardMonthlyTab,
        strings.leaderboardSeasonalTab
    )

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            subTabs.forEachIndexed { idx, label ->
                val active = subTab == idx
                Surface(
                    onClick = { subTab = idx },
                    modifier = Modifier
                        .defaultMinSize(minHeight = 42.dp)
                        .testTag("leaderboard_subtab_$idx"),
                    shape = RoundedCornerShape(12.dp),
                    color = if (active) RoyalColors.Cyan else RoyalColors.NavyCard,
                    border = BorderStroke(1.dp, if (active) RoyalColors.Cyan else RoyalColors.Gold.copy(alpha = 0.3f))
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (active) RoyalColors.NavyDeep else RoyalColors.Cream
                        )
                    }
                }
            }
        }

        if (subTab == 3) {
            // Honest Season Rules & Shard Eligibility View
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    RoyalPanel(borderColor = RoyalColors.Cyan.copy(alpha = 0.6f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Timer, contentDescription = null, tint = RoyalColors.Cyan)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "${strings.leaderboardWeeklyTab} • ${seasonInfo.weekKey}",
                                style = MaterialTheme.typography.titleMedium,
                                color = RoyalColors.Cyan
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = if (isAr) seasonInfo.weeklyRuleAr else seasonInfo.weeklyRuleEn,
                            style = MaterialTheme.typography.bodyMedium,
                            color = RoyalColors.Cream
                        )
                    }
                }
                item {
                    RoyalPanel(borderColor = RoyalColors.Crimson.copy(alpha = 0.6f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = RoyalColors.GoldBright)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "${strings.leaderboardMonthlyTab} • ${seasonInfo.monthKey}",
                                style = MaterialTheme.typography.titleMedium,
                                color = RoyalColors.GoldBright
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = if (isAr) seasonInfo.monthlyRuleAr else seasonInfo.monthlyRuleEn,
                            style = MaterialTheme.typography.bodyMedium,
                            color = RoyalColors.Cream
                        )
                    }
                }
            }
            return
        }

        when (state) {
            is CloudUiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = RoyalColors.Gold)
            }
            is CloudUiState.Error -> Box(Modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.Center) {
                Text("${strings.offlineNoticeHonest}\n${state.message}", color = RoyalColors.Amber)
            }
            is CloudUiState.Success -> {
                val visiblePlayers = state.data
                    .filter { it.userId !in blockedUids && (it.publicVisible || it.userId == myUid) }
                val sortedPlayers = when (subTab) {
                    1 -> visiblePlayers.sortedByDescending { it.xp + it.totalStars * 15 }
                    2 -> visiblePlayers.sortedByDescending { it.bestScore + it.nightmaresCleared * 500 }
                    else -> visiblePlayers.sortedByDescending { it.totalStars }
                }

                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (subTab == 1 || subTab == 2) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = RoyalColors.NavyElevated.copy(alpha = 0.85f),
                                border = BorderStroke(1.dp, RoyalColors.Gold.copy(alpha = 0.45f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = if (subTab == 1) {
                                        if (isAr) seasonInfo.weeklyRuleAr else seasonInfo.weeklyRuleEn
                                    } else {
                                        if (isAr) seasonInfo.monthlyRuleAr else seasonInfo.monthlyRuleEn
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = RoyalColors.GoldBright,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }
                    }

                    itemsIndexed(sortedPlayers, key = { _, p -> p.userId }) { idx, player ->
                        val isMe = player.userId == myUid
                        val avatar = AvatarCatalog.avatarById(player.equippedAvatarId)
                        Surface(
                            onClick = { onInspectPlayer(player) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("leaderboard_row_${player.userId}"),
                            shape = RoundedCornerShape(16.dp),
                            color = if (isMe) RoyalColors.NavyElevated else RoyalColors.NavyCard,
                            border = BorderStroke(
                                1.2.dp,
                                if (isMe) RoyalColors.Gold else RoyalColors.Gold.copy(alpha = 0.25f)
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (idx == 0) {
                                    Image(
                                        painter = painterResource(R.drawable.ext_ic_trophy),
                                        contentDescription = "#1",
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier.size(28.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                } else {
                                    Text(
                                        text = "#${idx + 1}",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                        color = when (idx) {
                                            1 -> RoyalColors.Cream
                                            2 -> RoyalColors.Amber
                                            else -> RoyalColors.Slate
                                        },
                                        modifier = Modifier.width(34.dp)
                                    )
                                }
                                AnimatedAvatarWithFrame(
                                    avatarRes = avatar.drawableRes,
                                    frameId = player.equippedFrameId,
                                    size = 46.dp,
                                    reduceMotion = reduceMotion,
                                    contentDescription = player.displayName
                                )
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text(
                                            text = player.displayName,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = RoyalColors.Cream,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (isMe) {
                                            Text(
                                                text = strings.youTag,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = RoyalColors.Emerald
                                            )
                                        }
                                        if (player.accountStatus == AccountStatus.VIP.name) {
                                            Text(
                                                text = strings.vipTag,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = RoyalColors.GoldBright
                                            )
                                        }
                                    }
                                    Text(
                                        text = "${strings.levelPrefix(player.highestUnlockedLevel)} • ${player.clanName ?: "-"}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = RoyalColors.CreamMuted,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Image(
                                            painter = painterResource(R.drawable.ext_ic_star),
                                            contentDescription = null,
                                            contentScale = ContentScale.Fit,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(Modifier.width(4.dp))
                                        Text(
                                            text = player.totalStars.toString(),
                                            style = MaterialTheme.typography.titleMedium,
                                            color = RoyalColors.GoldBright
                                        )
                                    }
                                    if (subTab == 2 && player.bestScore > 0) {
                                        Text(
                                            text = "${player.bestScore}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = RoyalColors.Cyan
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

@Composable
private fun InspectPlayerDialog(
    player: PublicPlayerCard,
    isMe: Boolean,
    reduceMotion: Boolean,
    strings: com.example.relics.i18n.GameStrings,
    onDismiss: () -> Unit,
    onAddFriend: () -> Unit,
    onBlock: () -> Unit
) {
    val avatar = AvatarCatalog.avatarById(player.equippedAvatarId)
    Dialog(onDismissRequest = onDismiss) {
        RoyalPanel(borderColor = RoyalColors.Cyan) {
            RoyalDialogHeader(
                title = strings.inspectProfileTitle,
                subtitle = player.clanName ?: "-",
                onClose = onDismiss,
                closeContentDescription = strings.close,
                icon = Icons.Filled.Shield,
                accentColor = RoyalColors.Cyan,
                closeTestTag = "inspect_close_button"
            )
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AnimatedAvatarWithFrame(
                    avatarRes = avatar.drawableRes,
                    frameId = player.equippedFrameId,
                    size = 76.dp,
                    reduceMotion = reduceMotion,
                    contentDescription = player.displayName
                )
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = player.displayName,
                        style = MaterialTheme.typography.titleLarge,
                        color = RoyalColors.Cream
                    )
                    Text(
                        text = "★ ${player.totalStars} • ${strings.levelPrefix(player.highestUnlockedLevel)}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = RoyalColors.GoldBright
                    )
                    Text(
                        text = "${strings.bestScoreLabel}: ${player.bestScore}",
                        style = MaterialTheme.typography.labelSmall,
                        color = RoyalColors.Cyan
                    )
                }
            }

            if (!isMe) {
                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    RoyalButton(
                        text = strings.addFriendButton,
                        onClick = onAddFriend,
                        modifier = Modifier.weight(1f),
                        tone = RoyalButtonTone.EMERALD,
                        icon = Icons.Filled.PersonAdd,
                        testTag = "inspect_add_friend_button"
                    )
                    RoyalButton(
                        text = strings.blockUserButton,
                        onClick = onBlock,
                        modifier = Modifier.weight(1f),
                        tone = RoyalButtonTone.CRIMSON,
                        icon = Icons.Filled.Block,
                        testTag = "inspect_block_button"
                    )
                }
            }
        }
    }
}
