package com.example.relics.ui.screens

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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.relics.data.AvatarCatalog
import com.example.relics.model.ChatMessage
import com.example.relics.model.Clan
import com.example.relics.model.CloudUiState
import com.example.relics.model.FriendshipStatus
import com.example.relics.model.GameLanguage
import com.example.relics.model.PowerUpType
import com.example.relics.ui.components.AnimatedAvatarWithFrame
import com.example.relics.ui.components.RoyalButton
import com.example.relics.ui.components.RoyalButtonTone
import com.example.relics.ui.components.RoyalDialogHeader
import com.example.relics.ui.components.RoyalPanel
import com.example.relics.ui.theme.RoyalColors
import com.example.relics.viewmodel.GameViewModel

@Composable
fun ClansTabContent(vm: GameViewModel) {
    val strings by vm.strings.collectAsStateWithLifecycle()
    val myClansState by vm.myClansState.collectAsStateWithLifecycle()
    val openClansState by vm.openClansState.collectAsStateWithLifecycle()
    val selectedClanId by vm.selectedClanId.collectAsStateWithLifecycle()
    val clanMessagesState by vm.clanMessagesState.collectAsStateWithLifecycle()
    val user by vm.currentUser.collectAsStateWithLifecycle()
    val profile by vm.profile.collectAsStateWithLifecycle()

    var clanName by remember { mutableStateOf("") }
    var clanDesc by remember { mutableStateOf("") }

    val myClans = (myClansState as? CloudUiState.Success)?.data.orEmpty()
    val openClans = (openClansState as? CloudUiState.Success)?.data.orEmpty()
    val myClanIds = myClans.map { it.id }.toSet()

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (myClans.isEmpty()) {
            item {
                RoyalPanel(containerColor = RoyalColors.NavyCard) {
                    Text(strings.createClanTitle, style = MaterialTheme.typography.titleMedium, color = RoyalColors.GoldBright)
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = clanName,
                        onValueChange = { clanName = it },
                        label = { Text(strings.clanNameHint) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("clan_name_input"),
                        colors = royalTextFieldColors()
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = clanDesc,
                        onValueChange = { clanDesc = it },
                        label = { Text(strings.clanDescHint) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("clan_desc_input"),
                        colors = royalTextFieldColors()
                    )
                    Spacer(Modifier.height(10.dp))
                    RoyalButton(
                        text = strings.createClanButton,
                        onClick = {
                            if (clanName.trim().length >= 2) {
                                vm.createClan(clanName, clanDesc, profile.equippedAvatarId)
                                clanName = ""
                                clanDesc = ""
                            }
                        },
                        enabled = clanName.trim().length >= 2,
                        modifier = Modifier.fillMaxWidth(),
                        icon = Icons.Filled.GroupAdd,
                        testTag = "create_clan_button"
                    )
                }
            }
        } else {
            item {
                Text(strings.myClanHeader, style = MaterialTheme.typography.titleMedium, color = RoyalColors.Gold)
            }
            items(myClans, key = { it.id }) { clan ->
                ClanCard(
                    clan = clan,
                    isMember = true,
                    strings = strings,
                    onJoin = {},
                    onLeave = { vm.leaveClan(clan) },
                    onOpenChat = { vm.openClanChat(clan.id) }
                )
            }
        }

        item {
            Text(strings.discoverClansHeader, style = MaterialTheme.typography.titleMedium, color = RoyalColors.Cyan)
        }
        items(openClans.filter { it.id !in myClanIds }, key = { "open_${it.id}" }) { clan ->
            ClanCard(
                clan = clan,
                isMember = false,
                strings = strings,
                onJoin = { vm.joinClan(clan) },
                onLeave = {},
                onOpenChat = {}
            )
        }
    }

    val activeClan = myClans.firstOrNull { it.id == selectedClanId }
    if (activeClan != null) {
        ChatModalDialog(
            title = activeClan.name,
            messagesState = clanMessagesState,
            myUid = user?.uid.orEmpty(),
            strings = strings,
            onDismiss = { vm.closeClanChat() },
            onSend = { msg -> vm.sendClanChatMessage(activeClan, msg) }
        )
    }
}

@Composable
private fun ClanCard(
    clan: Clan,
    isMember: Boolean,
    strings: com.example.relics.i18n.GameStrings,
    onJoin: () -> Unit,
    onLeave: () -> Unit,
    onOpenChat: () -> Unit
) {
    RoyalPanel(containerColor = RoyalColors.NavyCard, contentPadding = PaddingValues(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(
                painter = painterResource(AvatarCatalog.avatarById(clan.emblemId).drawableRes),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .border(1.5.dp, RoyalColors.Gold, CircleShape)
            )
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(clan.name, style = MaterialTheme.typography.titleMedium, color = RoyalColors.Cream)
                if (clan.description.isNotBlank()) {
                    Text(clan.description, style = MaterialTheme.typography.bodyMedium, color = RoyalColors.CreamMuted)
                }
                Text(
                    text = "${strings.membersLabel(clan.memberCount)} • ★ ${clan.totalStars}",
                    style = MaterialTheme.typography.labelSmall,
                    color = RoyalColors.Gold
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (isMember) {
                RoyalButton(
                    text = strings.openChatButton,
                    onClick = onOpenChat,
                    modifier = Modifier.weight(1f),
                    tone = RoyalButtonTone.CYAN,
                    icon = Icons.AutoMirrored.Filled.Chat,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                    testTag = "clan_chat_${clan.id}"
                )
                RoyalButton(
                    text = strings.leaveClanButton,
                    onClick = onLeave,
                    modifier = Modifier.weight(1f),
                    tone = RoyalButtonTone.CRIMSON,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                    testTag = "clan_leave_${clan.id}"
                )
            } else {
                RoyalButton(
                    text = strings.joinClanButton,
                    onClick = onJoin,
                    modifier = Modifier.fillMaxWidth(),
                    tone = RoyalButtonTone.EMERALD,
                    icon = Icons.Filled.Add,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                    testTag = "clan_join_${clan.id}"
                )
            }
        }
    }
}

@Composable
fun FriendsTabContent(vm: GameViewModel) {
    val strings by vm.strings.collectAsStateWithLifecycle()
    val settings by vm.settings.collectAsStateWithLifecycle()
    val profile by vm.profile.collectAsStateWithLifecycle()
    val friendshipsState by vm.friendshipsState.collectAsStateWithLifecycle()
    val leaderboardState by vm.leaderboardState.collectAsStateWithLifecycle()
    val selectedFriendChatId by vm.selectedFriendChatId.collectAsStateWithLifecycle()
    val friendMessagesState by vm.friendMessagesState.collectAsStateWithLifecycle()
    val user by vm.currentUser.collectAsStateWithLifecycle()

    val myUid = user?.uid.orEmpty()
    val blockedSet = profile.blockedUids.toSet()
    val friendships = (friendshipsState as? CloudUiState.Success)?.data.orEmpty()
    val allPlayers = (leaderboardState as? CloudUiState.Success)?.data.orEmpty()
    val playerByUid = remember(allPlayers) { allPlayers.associateBy { it.userId } }

    val incoming = friendships.filter {
        it.status == FriendshipStatus.PENDING.name &&
            it.recipientUid == myUid &&
            it.requesterUid !in blockedSet
    }
    val accepted = friendships.filter { f ->
        if (f.status != FriendshipStatus.ACCEPTED.name) return@filter false
        val otherUid = if (f.requesterUid == myUid) f.recipientUid else f.requesterUid
        otherUid !in blockedSet
    }
    val connectedUids = friendships.flatMap { it.memberUids }.toSet() + myUid + blockedSet
    val suggested = allPlayers.filter { it.userId !in connectedUids && it.publicVisible }.take(15)

    var activeChatFriendUid by remember { mutableStateOf<String?>(null) }
    var activeChatFriendName by remember { mutableStateOf("") }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (incoming.isNotEmpty()) {
            item {
                Text(strings.pendingRequestsHeader, style = MaterialTheme.typography.titleMedium, color = RoyalColors.Amber)
            }
            items(incoming, key = { it.id }) { req ->
                val requesterCard = playerByUid[req.requesterUid]
                RoyalPanel(containerColor = RoyalColors.NavyCard, contentPadding = PaddingValues(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AnimatedAvatarWithFrame(
                            avatarRes = AvatarCatalog.avatarById(req.requesterAvatarId).drawableRes,
                            frameId = requesterCard?.equippedFrameId,
                            size = 42.dp,
                            reduceMotion = settings.reduceMotion,
                            contentDescription = req.requesterName
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(req.requesterName, style = MaterialTheme.typography.titleMedium, color = RoyalColors.Cream, modifier = Modifier.weight(1f))
                        IconButton(
                            onClick = { vm.acceptFriendRequest(req.id) },
                            modifier = Modifier.size(48.dp).testTag("accept_friend_${req.id}")
                        ) {
                            Icon(Icons.Filled.Check, contentDescription = strings.acceptButton, tint = RoyalColors.Emerald)
                        }
                        IconButton(
                            onClick = { vm.removeFriendship(req.id) },
                            modifier = Modifier.size(48.dp).testTag("decline_friend_${req.id}")
                        ) {
                            Icon(Icons.Filled.Close, contentDescription = strings.declineButton, tint = RoyalColors.Crimson)
                        }
                    }
                }
            }
        }

        item {
            Text(strings.myFriendsHeader, style = MaterialTheme.typography.titleMedium, color = RoyalColors.Gold)
        }
        items(accepted, key = { it.id }) { f ->
            val friendUid = if (f.requesterUid == myUid) f.recipientUid else f.requesterUid
            val friendName = if (f.requesterUid == myUid) f.recipientName else f.requesterName
            val friendAvatar = if (f.requesterUid == myUid) f.recipientAvatarId else f.requesterAvatarId
            val friendCard = playerByUid[friendUid]

            Surface(
                onClick = { if (friendCard != null) vm.inspectPlayer(friendCard) },
                shape = RoundedCornerShape(16.dp),
                color = RoyalColors.NavyCard,
                border = BorderStroke(1.2.dp, RoyalColors.Gold.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AnimatedAvatarWithFrame(
                        avatarRes = AvatarCatalog.avatarById(friendAvatar).drawableRes,
                        frameId = friendCard?.equippedFrameId,
                        size = 44.dp,
                        reduceMotion = settings.reduceMotion,
                        contentDescription = friendName
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(friendName, style = MaterialTheme.typography.titleMedium, color = RoyalColors.Cream, modifier = Modifier.weight(1f))
                    RoyalButton(
                        text = strings.openChatButton,
                        onClick = {
                            activeChatFriendUid = friendUid
                            activeChatFriendName = friendName
                            vm.openFriendChat(friendUid)
                        },
                        tone = RoyalButtonTone.CYAN,
                        icon = Icons.AutoMirrored.Filled.Chat,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        testTag = "friend_chat_$friendUid"
                    )
                }
            }
        }

        item {
            Spacer(Modifier.height(4.dp))
            Text(strings.discoverPlayersHeader, style = MaterialTheme.typography.titleMedium, color = RoyalColors.Cyan)
        }
        items(suggested, key = { "sug_${it.userId}" }) { candidate ->
            Surface(
                onClick = { vm.inspectPlayer(candidate) },
                shape = RoundedCornerShape(16.dp),
                color = RoyalColors.NavyCard,
                border = BorderStroke(1.dp, RoyalColors.Cyan.copy(alpha = 0.3f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AnimatedAvatarWithFrame(
                        avatarRes = AvatarCatalog.avatarById(candidate.equippedAvatarId).drawableRes,
                        frameId = candidate.equippedFrameId,
                        size = 42.dp,
                        reduceMotion = settings.reduceMotion,
                        contentDescription = candidate.displayName
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(candidate.displayName, style = MaterialTheme.typography.titleMedium, color = RoyalColors.Cream)
                        Text("★ ${candidate.totalStars}", style = MaterialTheme.typography.labelSmall, color = RoyalColors.Gold)
                    }
                    RoyalButton(
                        text = strings.addFriendButton,
                        onClick = { vm.sendFriendRequest(candidate) },
                        tone = RoyalButtonTone.EMERALD,
                        icon = Icons.Filled.PersonAdd,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        testTag = "add_friend_${candidate.userId}"
                    )
                }
            }
        }

        if (profile.blockedUids.isNotEmpty()) {
            item {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "${strings.blockedUsersLabel} (${profile.blockedUids.size})",
                    style = MaterialTheme.typography.titleMedium,
                    color = RoyalColors.Crimson
                )
            }
            items(profile.blockedUids, key = { "blocked_$it" }) { blockedUid ->
                val blockedName = playerByUid[blockedUid]?.displayName ?: blockedUid
                RoyalPanel(containerColor = RoyalColors.NavyCard, contentPadding = PaddingValues(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Block, contentDescription = null, tint = RoyalColors.Crimson, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = blockedName,
                            style = MaterialTheme.typography.bodyMedium,
                            color = RoyalColors.CreamMuted,
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        RoyalButton(
                            text = strings.unblockUserButton,
                            onClick = { vm.unblockUser(blockedUid) },
                            tone = RoyalButtonTone.NAVY,
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            testTag = "unblock_$blockedUid"
                        )
                    }
                }
            }
        }
    }

    val chatFriendUid = activeChatFriendUid
    if (selectedFriendChatId != null && chatFriendUid != null) {
        ChatModalDialog(
            title = activeChatFriendName,
            messagesState = friendMessagesState,
            myUid = myUid,
            strings = strings,
            onDismiss = {
                activeChatFriendUid = null
                vm.closeFriendChat()
            },
            onSend = { msg -> vm.sendFriendChatMessage(chatFriendUid, msg) }
        )
    }
}

@Composable
fun LiveEventsTabContent(vm: GameViewModel) {
    val strings by vm.strings.collectAsStateWithLifecycle()
    val settings by vm.settings.collectAsStateWithLifecycle()
    val eventsState by vm.activeEventsState.collectAsStateWithLifecycle()
    val featuredCampaigns by vm.featuredCampaigns.collectAsStateWithLifecycle()
    val profile by vm.profile.collectAsStateWithLifecycle()
    val isAr = settings.language == GameLanguage.AR

    when (eventsState) {
        is CloudUiState.Loading -> if (featuredCampaigns.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = RoyalColors.Gold)
            }
            return
        }
        is CloudUiState.Error -> if (featuredCampaigns.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.Center) {
                Text("${strings.offlineNoticeHonest}\n${(eventsState as CloudUiState.Error).message}", color = RoyalColors.Amber)
            }
            return
        }
        is CloudUiState.Success -> Unit
    }

    val events = (eventsState as? CloudUiState.Success)?.data.orEmpty()
    if (events.isEmpty() && featuredCampaigns.isEmpty()) {
        Box(Modifier.fillMaxSize().padding(20.dp), contentAlignment = Alignment.Center) {
            Text(strings.noEventsYet, color = RoyalColors.CreamMuted)
        }
    } else {
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(featuredCampaigns, key = { "fc_${it.id}" }) { camp ->
                val readyTiers = camp.tiers.count { tier ->
                    val claimKey = vm.campaignTierClaimKey(camp.id, tier.id)
                    claimKey !in profile.claimedEventIds && vm.getCampaignTierProgress(tier) >= tier.targetCount
                }
                FeaturedCampaignListCard(
                    campaign = camp,
                    isAr = isAr,
                    readyRewardsCount = readyTiers,
                    onEnter = { vm.openFeaturedCampaign(camp.id) },
                    testTag = "online_events_featured_${camp.id}"
                )
            }
            items(events, key = { it.id }) { event ->
                val title = if (settings.language == GameLanguage.AR) event.titleAr else event.titleEn
                val desc = if (settings.language == GameLanguage.AR) event.descriptionAr else event.descriptionEn
                val progress = vm.getEventProgress(event)
                val claimed = event.id in profile.claimedEventIds
                val ready = !claimed && progress >= event.targetCount
                val pct = (progress.toFloat() / event.targetCount.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)

                RoyalPanel(
                    borderColor = if (ready) RoyalColors.Emerald else RoyalColors.Gold.copy(alpha = 0.45f),
                    containerColor = RoyalColors.NavyCard
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(title, style = MaterialTheme.typography.titleMedium, color = RoyalColors.Cream, modifier = Modifier.weight(1f))
                        Surface(shape = RoundedCornerShape(8.dp), color = RoyalColors.NavyElevated) {
                            Text(
                                text = event.scheduleLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = RoyalColors.Cyan,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                    if (desc.isNotBlank()) {
                        Spacer(Modifier.height(4.dp))
                        Text(desc, style = MaterialTheme.typography.bodyMedium, color = RoyalColors.CreamMuted)
                    }
                    Spacer(Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { pct },
                        modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(4.dp)),
                        color = if (ready) RoyalColors.Emerald else RoyalColors.Gold,
                        trackColor = RoyalColors.NavyDeep
                    )
                    Spacer(Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val puLabel = PowerUpType.safeParse(event.rewardPowerUp)?.let { " +1 ${it.name}" }.orEmpty()
                        Text(
                            text = "${strings.eventProgressLabel(progress, event.targetCount)} • +${event.rewardCoins} ${strings.coinsLabel}$puLabel",
                            style = MaterialTheme.typography.labelSmall,
                            color = RoyalColors.GoldBright,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        RoyalButton(
                            text = if (claimed) strings.claimed else strings.claim,
                            onClick = { vm.claimLiveEvent(event) },
                            enabled = ready,
                            tone = if (ready) RoyalButtonTone.EMERALD else RoyalButtonTone.NAVY,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            testTag = "claim_event_${event.id}"
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatModalDialog(
    title: String,
    messagesState: CloudUiState<List<ChatMessage>>,
    myUid: String,
    strings: com.example.relics.i18n.GameStrings,
    onDismiss: () -> Unit,
    onSend: (String) -> Unit
) {
    var draft by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        RoyalPanel(
            modifier = Modifier
                .fillMaxWidth()
                .height(460.dp)
                .imePadding()
        ) {
            RoyalDialogHeader(
                title = title,
                onClose = onDismiss,
                closeContentDescription = strings.close,
                closeTestTag = "chat_close_button"
            )
            Spacer(Modifier.height(8.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                when (messagesState) {
                    is CloudUiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = RoyalColors.Gold)
                    }
                    is CloudUiState.Error -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(messagesState.message, color = RoyalColors.Crimson)
                    }
                    is CloudUiState.Success -> {
                        val msgs = messagesState.data
                        if (msgs.isEmpty()) {
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Text(strings.noMessagesYet, color = RoyalColors.CreamMuted)
                            }
                        } else {
                            LazyColumn(
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(msgs, key = { it.id }) { m ->
                                    val mine = m.senderUid == myUid
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = if (mine) Arrangement.End else Arrangement.Start
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(14.dp),
                                            color = if (mine) RoyalColors.Gold.copy(alpha = 0.22f) else RoyalColors.NavyElevated,
                                            border = BorderStroke(1.dp, if (mine) RoyalColors.Gold else RoyalColors.Cyan.copy(alpha = 0.35f))
                                        ) {
                                            Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                                                Text(m.senderName, style = MaterialTheme.typography.labelSmall, color = RoyalColors.GoldBright)
                                                Text(m.text, style = MaterialTheme.typography.bodyMedium, color = RoyalColors.Cream)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    placeholder = { Text(strings.chatHint) },
                    singleLine = true,
                    modifier = Modifier.weight(1f).testTag("chat_message_input"),
                    colors = royalTextFieldColors()
                )
                IconButton(
                    onClick = {
                        if (draft.trim().isNotEmpty()) {
                            onSend(draft.trim())
                            draft = ""
                        }
                    },
                    modifier = Modifier.size(48.dp).testTag("chat_send_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = strings.sendButton, tint = RoyalColors.Gold)
                }
            }
        }
    }
}

@Composable
fun royalTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = RoyalColors.Cream,
    unfocusedTextColor = RoyalColors.Cream,
    focusedBorderColor = RoyalColors.Gold,
    unfocusedBorderColor = RoyalColors.Gold.copy(alpha = 0.45f),
    focusedLabelColor = RoyalColors.GoldBright,
    unfocusedLabelColor = RoyalColors.CreamMuted,
    cursorColor = RoyalColors.Gold
)
