package com.example.ui.screens

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Face
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.People
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.cloud.OnlineViewModel
import com.example.data.AvatarCatalog
import com.example.i18n.GameLanguage
import com.example.i18n.GameStrings
import com.example.model.AccountStatus
import com.example.model.CloudUiState
import com.example.model.EventCategory
import com.example.model.EventGoalKind
import com.example.model.LiveEvent
import com.example.model.PieceType
import com.example.model.PlayerProfile
import com.example.model.PowerUpType
import com.example.model.PublicPlayerCard
import com.example.ui.GameUiState
import com.example.ui.components.BackgroundMood
import com.example.ui.components.PieceArtwork
import com.example.ui.components.PowerUpArtwork
import com.example.ui.components.RoyalAnimatedBackground
import com.example.ui.components.RoyalButton
import com.example.ui.components.RoyalButtonStyle
import com.example.ui.components.RoyalCircleIconButton
import com.example.ui.theme.LocalRoyalColors
import com.example.ui.theme.RoyalCobalt
import com.example.ui.theme.RoyalNavy
import com.example.ui.theme.WarmIvory

@Composable
fun OnlineHubScreen(
    uiState: GameUiState,
    onlineViewModel: OnlineViewModel,
    onBack: () -> Unit,
    onOpenAvatars: () -> Unit,
    onClaimEvent: (LiveEvent) -> Unit
) {
    val strings = uiState.strings
    val colors = LocalRoyalColors.current
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }

    val config by onlineViewModel.gameConfig.collectAsStateWithLifecycle()
    val leaderboardState by onlineViewModel.leaderboard.collectAsStateWithLifecycle()
    val eventsState by onlineViewModel.activeEvents.collectAsStateWithLifecycle()
    val friendshipsState by onlineViewModel.friendships.collectAsStateWithLifecycle()
    val openClansState by onlineViewModel.openClans.collectAsStateWithLifecycle()
    val myClansState by onlineViewModel.myClans.collectAsStateWithLifecycle()
    val selectedFriendChatId by onlineViewModel.selectedFriendChatId.collectAsStateWithLifecycle()
    val selectedClanId by onlineViewModel.selectedClanId.collectAsStateWithLifecycle()
    val friendMessagesState by onlineViewModel.friendMessages.collectAsStateWithLifecycle()
    val clanMessagesState by onlineViewModel.clanMessages.collectAsStateWithLifecycle()
    val statusBanner by onlineViewModel.statusBanner.collectAsStateWithLifecycle()

    val myCard = PublicPlayerCard(
        id = onlineViewModel.currentUserId,
        userId = onlineViewModel.currentUserId,
        displayName = uiState.profile.displayName.ifBlank { strings.gameTitle },
        equippedAvatarId = uiState.profile.equippedAvatarId,
        totalStars = uiState.profile.totalStars.toLong(),
        bestScore = uiState.profile.bestTotalScore.toLong(),
        highestUnlockedLevel = uiState.profile.highestUnlockedLevel.toLong(),
        nightmaresCleared = uiState.profile.clearedNightmares.size.toLong(),
        accountStatus = uiState.accountStatus.name
    )

    val seasonTitle = if (uiState.settings.language == GameLanguage.ARABIC) {
        config.seasonTitleAr
    } else {
        config.seasonTitleEn
    }

    Box(modifier = Modifier.fillMaxSize()) {
        RoyalAnimatedBackground(
            mood = BackgroundMood.MAP,
            graphicsQuality = uiState.settings.graphicsQuality
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().widthIn(max = 620.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                RoyalCircleIconButton(
                    icon = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = strings.backButton,
                    onClick = onBack,
                    testTag = "online_back_button"
                )
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f).padding(horizontal = 8.dp)) {
                    Text(
                        text = strings.onlineHubTitle,
                        color = colors.goldBright,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (seasonTitle.isNotBlank()) {
                        Text(
                            text = seasonTitle,
                            color = WarmIvory.copy(alpha = 0.85f),
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                RoyalCircleIconButton(
                    icon = Icons.Rounded.Face,
                    contentDescription = strings.avatarsTitle,
                    onClick = onOpenAvatars,
                    testTag = "online_avatars_button"
                )
            }

            if (!statusBanner.isNullOrBlank()) {
                Spacer(Modifier.height(6.dp))
                Surface(
                    onClick = { onlineViewModel.clearStatusBanner() },
                    shape = RoundedCornerShape(12.dp),
                    color = colors.crimsonDark,
                    border = BorderStroke(1.dp, colors.gold),
                    modifier = Modifier.fillMaxWidth().widthIn(max = 620.dp)
                ) {
                    Text(
                        text = statusBanner ?: "",
                        color = WarmIvory,
                        style = MaterialTheme.typography.bodySmall,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(8.dp)
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth().widthIn(max = 620.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                HubTabPill(Icons.Rounded.EmojiEvents, strings.leaderboardTab, selectedTab == 0, { selectedTab = 0 }, Modifier.weight(1f), "tab_leaderboard")
                HubTabPill(Icons.Rounded.Groups, strings.clansTab, selectedTab == 1, { selectedTab = 1 }, Modifier.weight(1f), "tab_clans")
                HubTabPill(Icons.Rounded.People, strings.friendsTab, selectedTab == 2, { selectedTab = 2 }, Modifier.weight(1f), "tab_friends")
                HubTabPill(Icons.Rounded.AutoAwesome, strings.eventsTab, selectedTab == 3, { selectedTab = 3 }, Modifier.weight(1f), "tab_events")
            }

            Spacer(Modifier.height(10.dp))

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .widthIn(max = 620.dp)
            ) {
                Crossfade(targetState = selectedTab, label = "onlineTab") { tab ->
                    when (tab) {
                        0 -> LeaderboardTab(
                            strings = strings,
                            currentUid = onlineViewModel.currentUserId,
                            leaderboardState = leaderboardState
                        )
                        1 -> ClansHubTab(
                            strings = strings,
                            currentUid = onlineViewModel.currentUserId,
                            myCard = myCard,
                            myClansState = myClansState,
                            openClansState = openClansState,
                            selectedClanId = selectedClanId,
                            clanMessagesState = clanMessagesState,
                            onCreateClan = { name, desc, emblem ->
                                onlineViewModel.createClan(myCard, name, desc, emblem)
                            },
                            onJoinClan = { clan -> onlineViewModel.joinClan(clan, myCard) },
                            onLeaveClan = { clan -> onlineViewModel.leaveClan(clan, myCard) },
                            onSelectClanChat = onlineViewModel::selectClanChat,
                            onSendClanMessage = { clanId, members, text, onSent ->
                                onlineViewModel.sendClanMessage(clanId, myCard, members, text, onSent)
                            }
                        )
                        2 -> FriendsHubTab(
                            strings = strings,
                            currentUid = onlineViewModel.currentUserId,
                            friendshipsState = friendshipsState,
                            playersState = leaderboardState,
                            selectedChatId = selectedFriendChatId,
                            friendMessagesState = friendMessagesState,
                            onSendFriendRequest = { target -> onlineViewModel.sendFriendRequest(myCard, target) },
                            onAcceptFriend = onlineViewModel::acceptFriendRequest,
                            onRemoveFriend = onlineViewModel::removeFriendship,
                            onSelectFriendChat = onlineViewModel::selectFriendChat,
                            onSendFriendMessage = { chatId, members, text, onSent ->
                                onlineViewModel.sendFriendMessage(chatId, myCard, members, text, onSent)
                            }
                        )
                        else -> LiveEventsTab(
                            strings = strings,
                            isArabic = uiState.settings.language == GameLanguage.ARABIC,
                            profile = uiState.profile,
                            eventsState = eventsState,
                            onClaimEvent = onClaimEvent
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HubTabPill(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String
) {
    val colors = LocalRoyalColors.current
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (selected) colors.emeraldDark else RoyalCobalt.copy(alpha = 0.92f),
        border = BorderStroke(1.5.dp, if (selected) colors.goldBright else colors.gold.copy(alpha = 0.55f)),
        modifier = modifier.testTag(testTag)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp)
        ) {
            Icon(icon, contentDescription = label, tint = if (selected) colors.goldBright else WarmIvory, modifier = Modifier.size(19.dp))
            Spacer(Modifier.height(2.dp))
            Text(label, color = WarmIvory, style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun LeaderboardTab(
    strings: GameStrings,
    currentUid: String,
    leaderboardState: CloudUiState<List<PublicPlayerCard>>
) {
    val colors = LocalRoyalColors.current
    when (leaderboardState) {
        is CloudUiState.Loading -> CenteredCloudLoader(strings.loadingLabel)
        is CloudUiState.Error -> CloudErrorBanner(leaderboardState.message)
        is CloudUiState.Success -> {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 18.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                itemsIndexed(leaderboardState.data, key = { _, p -> p.userId }) { idx, player ->
                    val isMe = player.userId == currentUid
                    val avatar = AvatarCatalog.avatarById(player.equippedAvatarId)
                    val status = AccountStatus.safeParse(player.accountStatus)
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (isMe) RoyalCobalt else RoyalNavy.copy(alpha = 0.94f),
                        border = BorderStroke(
                            width = if (isMe) 2.dp else 1.2.dp,
                            color = when {
                                idx == 0 -> colors.goldBright
                                isMe -> colors.emeraldTop
                                else -> colors.gold.copy(alpha = 0.5f)
                            }
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = if (idx < 3) colors.gold else RoyalCobalt,
                                modifier = Modifier.size(32.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "#${idx + 1}",
                                        color = if (idx < 3) RoyalNavy else WarmIvory,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            Image(
                                painter = painterResource(avatar.drawableRes),
                                contentDescription = player.displayName,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.size(44.dp).clip(CircleShape).border(1.5.dp, colors.gold, CircleShape)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(
                                        text = player.displayName.ifBlank { "Hero" },
                                        color = WarmIvory,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (isMe) SmallBadge(strings.youTag, colors.emeraldDark)
                                    if (status == AccountStatus.VIP) SmallBadge(strings.vipTag, colors.goldDeep)
                                }
                                Text(
                                    text = buildString {
                                        append(strings.levelPrefix(player.highestUnlockedLevel.toInt()))
                                        if (!player.clanName.isNullOrBlank()) {
                                            append(" • ")
                                            append(player.clanName)
                                        }
                                    },
                                    color = WarmIvory.copy(alpha = 0.78f),
                                    style = MaterialTheme.typography.labelSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.Star, contentDescription = null, tint = colors.goldBright, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(3.dp))
                                    Text(player.totalStars.toString(), color = colors.goldBright, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                }
                                Text("${player.bestScore} pts", color = WarmIvory.copy(alpha = 0.75f), style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LiveEventsTab(
    strings: GameStrings,
    isArabic: Boolean,
    profile: PlayerProfile,
    eventsState: CloudUiState<List<LiveEvent>>,
    onClaimEvent: (LiveEvent) -> Unit
) {
    val colors = LocalRoyalColors.current
    when (eventsState) {
        is CloudUiState.Loading -> CenteredCloudLoader(strings.loadingLabel)
        is CloudUiState.Error -> CloudErrorBanner(eventsState.message)
        is CloudUiState.Success -> {
            if (eventsState.data.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = RoyalNavy.copy(alpha = 0.92f),
                    border = BorderStroke(1.5.dp, colors.gold.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = strings.noEventsYet,
                        color = WarmIvory,
                        style = MaterialTheme.typography.bodyLarge,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(22.dp)
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(eventsState.data, key = { it.id }) { event ->
                        val title = if (isArabic) event.titleAr.ifBlank { event.titleEn } else event.titleEn.ifBlank { event.titleAr }
                        val desc = if (isArabic) event.descriptionAr.ifBlank { event.descriptionEn } else event.descriptionEn.ifBlank { event.descriptionAr }
                        val categoryLabel = when (EventCategory.safeParse(event.category)) {
                            EventCategory.DAILY -> strings.eventDailyLabel
                            EventCategory.WEEKLY -> strings.eventWeeklyLabel
                            EventCategory.SEASONAL -> strings.eventSeasonalLabel
                        }
                        val progress = when (EventGoalKind.safeParse(event.goalKind)) {
                            EventGoalKind.WIN_LEVELS -> profile.totalLevelsWon
                            EventGoalKind.COLLECT_STARS -> profile.totalStars
                            EventGoalKind.CLEAR_NIGHTMARES -> profile.clearedNightmares.size
                            EventGoalKind.MATCH_PIECES -> profile.totalPiecesMatched
                        }
                        val target = event.targetCount.toInt().coerceAtLeast(1)
                        val claimed = event.id in profile.claimedEventIds
                        val canClaim = !claimed && progress >= target
                        val rewardPu = PowerUpType.entries.find { it.name == event.rewardPowerUp }

                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = RoyalNavy.copy(alpha = 0.95f),
                            border = BorderStroke(1.5.dp, if (canClaim) colors.emeraldTop else colors.gold.copy(alpha = 0.7f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    SmallBadge(categoryLabel, colors.sapphireDark)
                                    Text(event.scheduleLabel, color = colors.goldBright, style = MaterialTheme.typography.labelSmall)
                                }
                                Spacer(Modifier.height(6.dp))
                                Text(title, color = WarmIvory, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                if (desc.isNotBlank()) {
                                    Text(desc, color = WarmIvory.copy(alpha = 0.8f), style = MaterialTheme.typography.bodySmall)
                                }
                                Spacer(Modifier.height(8.dp))
                                LinearProgressIndicator(
                                    progress = { (progress.toFloat() / target).coerceIn(0f, 1f) },
                                    color = if (canClaim) colors.emeraldTop else colors.goldBright,
                                    trackColor = RoyalCobalt,
                                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(50))
                                )
                                Spacer(Modifier.height(4.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(strings.eventProgressLabel(progress.coerceAtMost(target), target), color = colors.goldBright, style = MaterialTheme.typography.labelMedium)
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            PieceArtwork(pieceType = PieceType.GOLDEN_CROWN, modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("+${event.rewardCoins}", color = colors.goldBright, style = MaterialTheme.typography.labelLarge)
                                        }
                                        if (rewardPu != null) {
                                            PowerUpArtwork(powerUpType = rewardPu, modifier = Modifier.size(20.dp))
                                        }
                                    }
                                }
                                Spacer(Modifier.height(10.dp))
                                RoyalButton(
                                    text = if (claimed) strings.claimed else strings.claim,
                                    onClick = { onClaimEvent(event) },
                                    style = if (canClaim) RoyalButtonStyle.PRIMARY_EMERALD else RoyalButtonStyle.SECONDARY_SAPPHIRE,
                                    enabled = canClaim,
                                    testTag = "claim_event_${event.id}"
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
private fun SmallBadge(text: String, bgColor: androidx.compose.ui.graphics.Color) {
    Surface(
        shape = RoundedCornerShape(50),
        color = bgColor,
        border = BorderStroke(1.dp, LocalRoyalColors.current.goldBright.copy(alpha = 0.7f))
    ) {
        Text(
            text = text,
            color = WarmIvory,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
        )
    }
}
