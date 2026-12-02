package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.GroupAdd
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AvatarCatalog
import com.example.i18n.GameStrings
import com.example.model.ChatMessage
import com.example.model.Clan
import com.example.model.CloudUiState
import com.example.model.Friendship
import com.example.model.FriendshipStatus
import com.example.model.PublicPlayerCard
import com.example.ui.components.RoyalButton
import com.example.ui.components.RoyalButtonStyle
import com.example.ui.components.RoyalPanel
import com.example.ui.theme.LocalRoyalColors
import com.example.ui.theme.RoyalCobalt
import com.example.ui.theme.RoyalMidnight
import com.example.ui.theme.RoyalNavy
import com.example.ui.theme.WarmIvory

@Composable
fun ClansHubTab(
    strings: GameStrings,
    currentUid: String,
    myCard: PublicPlayerCard,
    myClansState: CloudUiState<List<Clan>>,
    openClansState: CloudUiState<List<Clan>>,
    selectedClanId: String?,
    clanMessagesState: CloudUiState<List<ChatMessage>>,
    onCreateClan: (name: String, desc: String, emblemId: String) -> Unit,
    onJoinClan: (Clan) -> Unit,
    onLeaveClan: (Clan) -> Unit,
    onSelectClanChat: (String?) -> Unit,
    onSendClanMessage: (clanId: String, memberUids: List<String>, text: String, onSent: () -> Unit) -> Unit
) {
    val colors = LocalRoyalColors.current
    var clanNameInput by remember { mutableStateOf("") }
    var clanDescInput by remember { mutableStateOf("") }
    var chatDraft by remember { mutableStateOf("") }

    val myClans = (myClansState as? CloudUiState.Success)?.data.orEmpty()
    val activeClan = myClans.find { it.id == selectedClanId } ?: myClans.firstOrNull()

    if (selectedClanId != null && activeClan != null) {
        ChatConversationPane(
            strings = strings,
            title = activeClan.name,
            subtitle = strings.membersLabel(activeClan.memberCount.toInt()),
            currentUid = currentUid,
            messagesState = clanMessagesState,
            draft = chatDraft,
            onDraftChange = { chatDraft = it },
            onSend = {
                if (chatDraft.isNotBlank()) {
                    onSendClanMessage(activeClan.id, activeClan.memberUids, chatDraft) {
                        chatDraft = ""
                    }
                }
            },
            onCloseChat = { onSelectClanChat(null) }
        )
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 18.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (myClans.isNotEmpty()) {
            item {
                Text(strings.myClanHeader, color = colors.goldBright, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            items(myClans, key = { it.id }) { clan ->
                ClanSummaryCard(
                    strings = strings,
                    clan = clan,
                    isMember = true,
                    onJoin = {},
                    onLeave = { onLeaveClan(clan) },
                    onOpenChat = { onSelectClanChat(clan.id) }
                )
            }
        } else {
            item {
                RoyalPanel(contentPadding = PaddingValues(14.dp)) {
                    Text(strings.createClanTitle, color = colors.goldBright, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = clanNameInput,
                        onValueChange = { if (it.length <= 32) clanNameInput = it },
                        label = { Text(strings.clanNameHint) },
                        singleLine = true,
                        colors = royalTextFieldColors(),
                        modifier = Modifier.fillMaxWidth().testTag("clan_name_input")
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = clanDescInput,
                        onValueChange = { if (it.length <= 160) clanDescInput = it },
                        label = { Text(strings.clanDescHint) },
                        singleLine = true,
                        colors = royalTextFieldColors(),
                        modifier = Modifier.fillMaxWidth().testTag("clan_desc_input")
                    )
                    Spacer(Modifier.height(10.dp))
                    RoyalButton(
                        text = strings.createClanButton,
                        onClick = {
                            if (clanNameInput.trim().length >= 2) {
                                onCreateClan(clanNameInput, clanDescInput, myCard.equippedAvatarId)
                                clanNameInput = ""
                                clanDescInput = ""
                            }
                        },
                        style = RoyalButtonStyle.PRIMARY_EMERALD,
                        icon = Icons.Rounded.Add,
                        enabled = clanNameInput.trim().length >= 2,
                        testTag = "create_clan_button"
                    )
                }
            }
        }

        item {
            Spacer(Modifier.height(4.dp))
            Text(strings.discoverClansHeader, color = colors.goldBright, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }

        when (openClansState) {
            is CloudUiState.Loading -> item { CenteredCloudLoader(strings.loadingLabel) }
            is CloudUiState.Error -> item { CloudErrorBanner(openClansState.message) }
            is CloudUiState.Success -> {
                val others = openClansState.data.filter { c -> myClans.none { it.id == c.id } }
                items(others, key = { it.id }) { clan ->
                    ClanSummaryCard(
                        strings = strings,
                        clan = clan,
                        isMember = currentUid in clan.memberUids,
                        onJoin = { onJoinClan(clan) },
                        onLeave = { onLeaveClan(clan) },
                        onOpenChat = { onSelectClanChat(clan.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun ClanSummaryCard(
    strings: GameStrings,
    clan: Clan,
    isMember: Boolean,
    onJoin: () -> Unit,
    onLeave: () -> Unit,
    onOpenChat: () -> Unit
) {
    val colors = LocalRoyalColors.current
    val emblem = AvatarCatalog.avatarById(clan.emblemId)

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = RoyalNavy.copy(alpha = 0.94f),
        border = BorderStroke(1.5.dp, if (isMember) colors.emeraldTop else colors.gold.copy(alpha = 0.6f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Image(
                    painter = painterResource(id = emblem.drawableRes),
                    contentDescription = clan.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(46.dp).clip(CircleShape).border(1.5.dp, colors.gold, CircleShape)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(clan.name, color = WarmIvory, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    if (clan.description.isNotBlank()) {
                        Text(clan.description, color = WarmIvory.copy(alpha = 0.78f), style = MaterialTheme.typography.bodySmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(strings.membersLabel(clan.memberCount.toInt()), color = colors.goldBright, style = MaterialTheme.typography.labelMedium)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Star, contentDescription = null, tint = colors.goldBright, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(3.dp))
                            Text(clan.totalStars.toString(), color = WarmIvory, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (isMember) {
                    RoyalButton(
                        text = strings.openChatButton,
                        onClick = onOpenChat,
                        style = RoyalButtonStyle.PRIMARY_EMERALD,
                        icon = Icons.AutoMirrored.Rounded.Chat,
                        modifier = Modifier.weight(1.2f),
                        testTag = "clan_chat_${clan.id}"
                    )
                    RoyalButton(
                        text = strings.leaveClanButton,
                        onClick = onLeave,
                        style = RoyalButtonStyle.CRIMSON_DESTRUCTIVE,
                        modifier = Modifier.weight(1f),
                        testTag = "clan_leave_${clan.id}"
                    )
                } else {
                    RoyalButton(
                        text = strings.joinClanButton,
                        onClick = onJoin,
                        style = RoyalButtonStyle.SECONDARY_SAPPHIRE,
                        icon = Icons.Rounded.GroupAdd,
                        testTag = "clan_join_${clan.id}"
                    )
                }
            }
        }
    }
}

@Composable
fun FriendsHubTab(
    strings: GameStrings,
    currentUid: String,
    friendshipsState: CloudUiState<List<Friendship>>,
    playersState: CloudUiState<List<PublicPlayerCard>>,
    selectedChatId: String?,
    friendMessagesState: CloudUiState<List<ChatMessage>>,
    onSendFriendRequest: (PublicPlayerCard) -> Unit,
    onAcceptFriend: (String) -> Unit,
    onRemoveFriend: (String) -> Unit,
    onSelectFriendChat: (String?) -> Unit,
    onSendFriendMessage: (chatId: String, memberUids: List<String>, text: String, onSent: () -> Unit) -> Unit
) {
    val colors = LocalRoyalColors.current
    var chatDraft by remember { mutableStateOf("") }

    val friendships = (friendshipsState as? CloudUiState.Success)?.data.orEmpty()
    val activeFriendship = friendships.find { it.id == selectedChatId && it.status == FriendshipStatus.ACCEPTED.name }

    if (selectedChatId != null && activeFriendship != null) {
        val peerName = if (activeFriendship.requesterUid == currentUid) activeFriendship.recipientName else activeFriendship.requesterName
        ChatConversationPane(
            strings = strings,
            title = peerName,
            subtitle = strings.friendsTab,
            currentUid = currentUid,
            messagesState = friendMessagesState,
            draft = chatDraft,
            onDraftChange = { chatDraft = it },
            onSend = {
                if (chatDraft.isNotBlank()) {
                    onSendFriendMessage(activeFriendship.id, activeFriendship.memberUids, chatDraft) {
                        chatDraft = ""
                    }
                }
            },
            onCloseChat = { onSelectFriendChat(null) }
        )
        return
    }

    val incomingPending = friendships.filter { it.status == FriendshipStatus.PENDING.name && it.recipientUid == currentUid }
    val acceptedFriends = friendships.filter { it.status == FriendshipStatus.ACCEPTED.name }
    val relatedUids = friendships.flatMap { it.memberUids }.toSet() + currentUid

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 18.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (incomingPending.isNotEmpty()) {
            item { Text(strings.pendingRequestsHeader, color = colors.goldBright, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }
            items(incomingPending, key = { it.id }) { req ->
                val avatar = AvatarCatalog.avatarById(req.requesterAvatarId)
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = RoyalCobalt,
                    border = BorderStroke(1.5.dp, colors.goldBright)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Image(painter = painterResource(avatar.drawableRes), contentDescription = req.requesterName, contentScale = ContentScale.Crop, modifier = Modifier.size(42.dp).clip(CircleShape))
                        Text(req.requesterName, color = WarmIvory, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                        IconButton(onClick = { onAcceptFriend(req.id) }, modifier = Modifier.testTag("accept_friend_${req.id}")) {
                            Icon(Icons.Rounded.Check, contentDescription = strings.acceptButton, tint = colors.emeraldTop)
                        }
                        IconButton(onClick = { onRemoveFriend(req.id) }, modifier = Modifier.testTag("decline_friend_${req.id}")) {
                            Icon(Icons.Rounded.Close, contentDescription = strings.declineButton, tint = colors.crimsonTop)
                        }
                    }
                }
            }
        }

        item { Text(strings.myFriendsHeader, color = colors.goldBright, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }

        when (friendshipsState) {
            is CloudUiState.Loading -> item { CenteredCloudLoader(strings.loadingLabel) }
            is CloudUiState.Error -> item { CloudErrorBanner(friendshipsState.message) }
            is CloudUiState.Success -> {
                items(acceptedFriends, key = { it.id }) { fr ->
                    val isRequester = fr.requesterUid == currentUid
                    val peerName = if (isRequester) fr.recipientName else fr.requesterName
                    val peerAvatar = AvatarCatalog.avatarById(if (isRequester) fr.recipientAvatarId else fr.requesterAvatarId)
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = RoyalNavy,
                        border = BorderStroke(1.2.dp, colors.emeraldTop.copy(alpha = 0.7f))
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Image(painter = painterResource(peerAvatar.drawableRes), contentDescription = peerName, contentScale = ContentScale.Crop, modifier = Modifier.size(42.dp).clip(CircleShape))
                            Text(peerName, color = WarmIvory, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                            RoyalButton(
                                text = strings.openChatButton,
                                onClick = { onSelectFriendChat(fr.id) },
                                style = RoyalButtonStyle.PRIMARY_EMERALD,
                                icon = Icons.AutoMirrored.Rounded.Chat,
                                modifier = Modifier.width(126.dp),
                                testTag = "friend_chat_${fr.id}"
                            )
                            IconButton(onClick = { onRemoveFriend(fr.id) }) {
                                Icon(Icons.Rounded.Delete, contentDescription = strings.declineButton, tint = colors.crimsonTop)
                            }
                        }
                    }
                }
            }
        }

        item {
            Spacer(Modifier.height(4.dp))
            Text(strings.discoverPlayersHeader, color = colors.goldBright, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }

        if (playersState is CloudUiState.Success) {
            val candidates = playersState.data.filter { it.userId !in relatedUids }
            items(candidates, key = { it.userId }) { player ->
                val avatar = AvatarCatalog.avatarById(player.equippedAvatarId)
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = RoyalNavy.copy(alpha = 0.9f),
                    border = BorderStroke(1.dp, colors.gold.copy(alpha = 0.45f))
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Image(painter = painterResource(avatar.drawableRes), contentDescription = player.displayName, contentScale = ContentScale.Crop, modifier = Modifier.size(40.dp).clip(CircleShape))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(player.displayName, color = WarmIvory, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("${strings.levelPrefix(player.highestUnlockedLevel.toInt())} • ★${player.totalStars}", color = colors.goldBright, style = MaterialTheme.typography.labelSmall)
                        }
                        RoyalButton(
                            text = strings.addFriendButton,
                            onClick = { onSendFriendRequest(player) },
                            style = RoyalButtonStyle.SECONDARY_SAPPHIRE,
                            icon = Icons.Rounded.PersonAdd,
                            modifier = Modifier.width(136.dp),
                            testTag = "add_friend_${player.userId}"
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatConversationPane(
    strings: GameStrings,
    title: String,
    subtitle: String,
    currentUid: String,
    messagesState: CloudUiState<List<ChatMessage>>,
    draft: String,
    onDraftChange: (String) -> Unit,
    onSend: () -> Unit,
    onCloseChat: () -> Unit
) {
    val colors = LocalRoyalColors.current
    Column(modifier = Modifier.fillMaxSize()) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = RoyalCobalt,
            border = BorderStroke(1.5.dp, colors.gold),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.Groups, contentDescription = null, tint = colors.goldBright)
                Spacer(Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(title, color = WarmIvory, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(subtitle, color = colors.goldBright, style = MaterialTheme.typography.labelSmall)
                }
                RoyalButton(
                    text = strings.backButton,
                    onClick = onCloseChat,
                    style = RoyalButtonStyle.CRIMSON_DESTRUCTIVE,
                    modifier = Modifier.width(96.dp),
                    testTag = "chat_back_button"
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        Surface(
            shape = RoundedCornerShape(16.dp),
            color = RoyalMidnight.copy(alpha = 0.85f),
            border = BorderStroke(1.dp, colors.gold.copy(alpha = 0.4f)),
            modifier = Modifier.weight(1f).fillMaxWidth()
        ) {
            when (messagesState) {
                is CloudUiState.Loading -> CenteredCloudLoader(strings.loadingLabel)
                is CloudUiState.Error -> CloudErrorBanner(messagesState.message)
                is CloudUiState.Success -> {
                    if (messagesState.data.isEmpty()) {
                        Column(
                            modifier = Modifier.fillMaxSize().padding(20.dp),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(strings.noMessagesYet, color = WarmIvory.copy(alpha = 0.7f), style = MaterialTheme.typography.bodyMedium)
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize().padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(messagesState.data, key = { it.id }) { msg ->
                                val isMine = msg.senderUid == currentUid
                                val avatar = AvatarCatalog.avatarById(msg.senderAvatarId)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = if (isMine) colors.emeraldDark else RoyalCobalt,
                                        border = BorderStroke(1.dp, if (isMine) colors.emeraldTop else colors.gold.copy(alpha = 0.45f)),
                                        modifier = Modifier.heightIn(min = 42.dp).fillMaxWidth(0.82f)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(8.dp),
                                            verticalAlignment = Alignment.Top,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Image(
                                                painter = painterResource(avatar.drawableRes),
                                                contentDescription = msg.senderName,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.size(28.dp).clip(CircleShape)
                                            )
                                            Column {
                                                Text(msg.senderName, color = colors.goldBright, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                                Text(msg.text, color = WarmIvory, style = MaterialTheme.typography.bodyMedium)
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

        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = draft,
                onValueChange = { if (it.length <= 400) onDraftChange(it) },
                placeholder = { Text(strings.chatHint, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                singleLine = true,
                colors = royalTextFieldColors(),
                modifier = Modifier.weight(1f).testTag("chat_message_input")
            )
            RoyalButton(
                text = strings.sendButton,
                onClick = onSend,
                style = RoyalButtonStyle.GOLD_REWARD,
                icon = Icons.AutoMirrored.Rounded.Send,
                enabled = draft.isNotBlank(),
                modifier = Modifier.width(114.dp),
                testTag = "chat_send_button"
            )
        }
    }
}

@Composable
fun royalTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = LocalRoyalColors.current.goldBright,
    unfocusedBorderColor = LocalRoyalColors.current.gold.copy(alpha = 0.55f),
    focusedTextColor = WarmIvory,
    unfocusedTextColor = WarmIvory,
    focusedLabelColor = LocalRoyalColors.current.goldBright,
    unfocusedLabelColor = WarmIvory.copy(alpha = 0.72f),
    focusedPlaceholderColor = WarmIvory.copy(alpha = 0.55f),
    unfocusedPlaceholderColor = WarmIvory.copy(alpha = 0.55f),
    cursorColor = LocalRoyalColors.current.goldBright
)

@Composable
fun CenteredCloudLoader(label: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(24.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        CircularProgressIndicator(color = LocalRoyalColors.current.goldBright, modifier = Modifier.size(24.dp), strokeWidth = 2.5.dp)
        Spacer(Modifier.width(10.dp))
        Text(label, color = WarmIvory, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
fun CloudErrorBanner(message: String) {
    val colors = LocalRoyalColors.current
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = colors.crimsonDark.copy(alpha = 0.85f),
        border = BorderStroke(1.dp, colors.crimsonTop),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(message, color = WarmIvory, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(10.dp))
    }
}
