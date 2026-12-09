package com.example.relics.ui.screens

import com.example.relics.ui.components.powerUpReward
import com.example.relics.ui.components.coinReward
import com.example.relics.ui.components.RewardChips
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.relics.data.AvatarCatalog
import com.example.relics.model.ChallengeMode
import com.example.relics.model.ChatMessage
import com.example.relics.model.Clan
import com.example.relics.model.CloudUiState
import com.example.relics.model.FriendshipStatus
import com.example.relics.model.GameLanguage
import com.example.relics.model.PowerUpType
import com.example.relics.model.PublicPlayerCard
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
    val settings by vm.settings.collectAsStateWithLifecycle()
    val myClansState by vm.myClansState.collectAsStateWithLifecycle()
    val openClansState by vm.openClansState.collectAsStateWithLifecycle()
    val selectedClanId by vm.selectedClanId.collectAsStateWithLifecycle()
    val clanMessagesState by vm.clanMessagesState.collectAsStateWithLifecycle()
    val clanMembersMap by vm.clanMembersMap.collectAsStateWithLifecycle()
    val user by vm.currentUser.collectAsStateWithLifecycle()
    val profile by vm.profile.collectAsStateWithLifecycle()
    val isAr = settings.language == GameLanguage.AR

    var clanName by remember { mutableStateOf("") }
    var clanDesc by remember { mutableStateOf("") }
    var clanSearchQuery by remember { mutableStateOf("") }
    var expandedRosterClanId by remember { mutableStateOf<String?>(null) }

    val myClans = (myClansState as? CloudUiState.Success)?.data.orEmpty()
    val openClans = (openClansState as? CloudUiState.Success)?.data.orEmpty()
    val myClanIds = myClans.map { it.id }.toSet()
    val myUid = user?.uid.orEmpty()

    val q = clanSearchQuery.trim()
    val filteredOpenClans = remember(openClans, myClanIds, q) {
        openClans.filter { clan ->
            clan.id !in myClanIds && (q.isEmpty() ||
                clan.name.contains(q, ignoreCase = true) ||
                clan.description.contains(q, ignoreCase = true))
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (myClansState is CloudUiState.Error) {
            item {
                RoyalPanel(borderColor = RoyalColors.Crimson, containerColor = RoyalColors.NavyCard, contentPadding = PaddingValues(12.dp)) {
                    Text((myClansState as CloudUiState.Error).message, color = RoyalColors.Crimson)
                }
            }
        }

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
                val isExpanded = expandedRosterClanId == clan.id
                ClanCard(
                    clan = clan,
                    isMember = true,
                    isAr = isAr,
                    myUid = myUid,
                    reduceMotion = settings.reduceMotion,
                    rosterExpanded = isExpanded,
                    members = clanMembersMap[clan.id],
                    strings = strings,
                    onJoin = {},
                    onLeave = { vm.leaveClan(clan) },
                    onOpenChat = { vm.openClanChat(clan.id) },
                    onToggleRoster = {
                        if (isExpanded) {
                            expandedRosterClanId = null
                        } else {
                            expandedRosterClanId = clan.id
                            vm.loadClanMembers(clan)
                        }
                    },
                    onAddFriend = { member -> vm.sendFriendRequest(member) },
                    onChallengeCoop = { member ->
                        vm.createFriendChallenge(
                            opponent = member,
                            levelNumber = profile.highestUnlockedLevel.coerceAtLeast(1),
                            mode = ChallengeMode.COOP_ASSIST
                        )
                    }
                )
            }
        }

        item {
            Spacer(Modifier.height(4.dp))
            Text(strings.discoverClansHeader, style = MaterialTheme.typography.titleMedium, color = RoyalColors.Cyan)
            Spacer(Modifier.height(6.dp))
            OutlinedTextField(
                value = clanSearchQuery,
                onValueChange = { clanSearchQuery = it },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = RoyalColors.GoldBright) },
                placeholder = { Text(strings.clanSearchHint) },
                singleLine = true,
                colors = royalTextFieldColors(),
                modifier = Modifier.fillMaxWidth().testTag("clan_search_input")
            )
        }

        when (openClansState) {
            is CloudUiState.Loading -> item {
                Box(Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = RoyalColors.Gold)
                }
            }
            is CloudUiState.Error -> item {
                Text((openClansState as CloudUiState.Error).message, color = RoyalColors.Crimson)
            }
            is CloudUiState.Success -> {
                if (filteredOpenClans.isEmpty()) {
                    item {
                        RoyalPanel(containerColor = RoyalColors.NavyCard, contentPadding = PaddingValues(14.dp)) {
                            Text(
                                text = if (q.isNotEmpty()) {
                                    if (isAr) "لا توجد تحالفات مطابقة للبحث." else "No alliances match your search."
                                } else {
                                    if (isAr) "لا توجد تحالفات مفتوحة أخرى حالياً — أنشئ تحالفاً جديداً أعلاه!" else "No other open alliances right now — found one above!"
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = RoyalColors.CreamMuted
                            )
                        }
                    }
                } else {
                    items(filteredOpenClans, key = { "open_${it.id}" }) { clan ->
                        val isExpanded = expandedRosterClanId == clan.id
                        ClanCard(
                            clan = clan,
                            isMember = false,
                            isAr = isAr,
                            myUid = myUid,
                            reduceMotion = settings.reduceMotion,
                            rosterExpanded = isExpanded,
                            members = clanMembersMap[clan.id],
                            strings = strings,
                            onJoin = { vm.joinClan(clan) },
                            onLeave = {},
                            onOpenChat = {},
                            onToggleRoster = {
                                if (isExpanded) {
                                    expandedRosterClanId = null
                                } else {
                                    expandedRosterClanId = clan.id
                                    vm.loadClanMembers(clan)
                                }
                            },
                            onAddFriend = { member -> vm.sendFriendRequest(member) },
                            onChallengeCoop = { member ->
                                vm.createFriendChallenge(
                                    opponent = member,
                                    levelNumber = profile.highestUnlockedLevel.coerceAtLeast(1),
                                    mode = ChallengeMode.COOP_ASSIST
                                )
                            }
                        )
                    }
                }
            }
        }
    }

    val activeClan = myClans.firstOrNull { it.id == selectedClanId }
    if (activeClan != null) {
        ChatModalDialog(
            title = activeClan.name,
            messagesState = clanMessagesState,
            myUid = myUid,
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
    isAr: Boolean,
    myUid: String,
    reduceMotion: Boolean,
    rosterExpanded: Boolean,
    members: List<PublicPlayerCard>?,
    strings: com.example.relics.i18n.GameStrings,
    onJoin: () -> Unit,
    onLeave: () -> Unit,
    onOpenChat: () -> Unit,
    onToggleRoster: () -> Unit,
    onAddFriend: (PublicPlayerCard) -> Unit,
    onChallengeCoop: (PublicPlayerCard) -> Unit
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
            IconButton(
                onClick = onToggleRoster,
                modifier = Modifier.size(48.dp).testTag("clan_roster_toggle_${clan.id}")
            ) {
                Icon(
                    imageVector = if (rosterExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = strings.clanMembersTitle,
                    tint = RoyalColors.Cyan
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

        if (rosterExpanded) {
            Spacer(Modifier.height(10.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(RoyalColors.NavyDeep.copy(alpha = 0.72f))
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Groups, contentDescription = null, tint = RoyalColors.GoldBright, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(strings.clanMembersTitle, style = MaterialTheme.typography.titleSmall, color = RoyalColors.GoldBright)
                }
                if (members == null) {
                    CircularProgressIndicator(color = RoyalColors.Gold, modifier = Modifier.size(22.dp))
                } else if (members.isEmpty()) {
                    Text(
                        text = if (isAr) "لا يوجد أعضاء ظاهرون." else "No visible members.",
                        style = MaterialTheme.typography.bodySmall,
                        color = RoyalColors.CreamMuted
                    )
                } else {
                    members.forEach { member ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AnimatedAvatarWithFrame(
                                avatarRes = AvatarCatalog.avatarById(member.equippedAvatarId).drawableRes,
                                frameId = member.equippedFrameId,
                                size = 34.dp,
                                reduceMotion = reduceMotion,
                                contentDescription = member.displayName
                            )
                            Spacer(Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(member.displayName, style = MaterialTheme.typography.labelLarge, color = RoyalColors.Cream, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(
                                    text = "ID: ${member.playerCode} • ★${member.totalStars}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = RoyalColors.Cyan
                                )
                            }
                            if (member.userId != myUid) {
                                IconButton(
                                    onClick = { onAddFriend(member) },
                                    modifier = Modifier.size(48.dp).testTag("clan_member_add_${member.userId}")
                                ) {
                                    Icon(Icons.Filled.PersonAdd, contentDescription = strings.addFriendButton, tint = RoyalColors.Emerald)
                                }
                                IconButton(
                                    onClick = { onChallengeCoop(member) },
                                    modifier = Modifier.size(48.dp).testTag("clan_member_challenge_${member.userId}")
                                ) {
                                    Icon(Icons.Filled.SportsEsports, contentDescription = strings.challengeInviteButton, tint = RoyalColors.GoldBright)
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
fun FriendsTabContent(vm: GameViewModel) {
    val strings by vm.strings.collectAsStateWithLifecycle()
    val settings by vm.settings.collectAsStateWithLifecycle()
    val profile by vm.profile.collectAsStateWithLifecycle()
    val friendshipsState by vm.friendshipsState.collectAsStateWithLifecycle()
    val leaderboardState by vm.leaderboardState.collectAsStateWithLifecycle()
    val selectedFriendChatId by vm.selectedFriendChatId.collectAsStateWithLifecycle()
    val friendMessagesState by vm.friendMessagesState.collectAsStateWithLifecycle()
    val searchedPlayer by vm.searchedPlayerResult.collectAsStateWithLifecycle()
    val searchedNotFound by vm.searchedPlayerNotFound.collectAsStateWithLifecycle()
    val isSearching by vm.isSearchingPlayer.collectAsStateWithLifecycle()
    val friendChallenges by vm.friendChallengesState.collectAsStateWithLifecycle()
    val user by vm.currentUser.collectAsStateWithLifecycle()
    val isAr = settings.language == GameLanguage.AR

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

    var searchCodeInput by remember { mutableStateOf("") }
    var selectedChallengeMode by remember { mutableStateOf(ChallengeMode.COOP_ASSIST) }
    var challengeLevelInput by remember(profile.highestUnlockedLevel) {
        mutableStateOf(profile.highestUnlockedLevel.coerceAtLeast(1).toString())
    }
    var activeChatFriendUid by remember { mutableStateOf<String?>(null) }
    var activeChatFriendName by remember { mutableStateOf("") }

    val selectedLevelNum = (challengeLevelInput.toIntOrNull() ?: profile.highestUnlockedLevel).coerceIn(1, 200)

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // 7-Digit Player ID Search Card
        item {
            RoyalPanel(borderColor = RoyalColors.Gold.copy(alpha = 0.6f), containerColor = RoyalColors.NavyCard) {
                Text(strings.searchBySevenDigitIdHint, style = MaterialTheme.typography.titleMedium, color = RoyalColors.GoldBright)
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = searchCodeInput,
                        onValueChange = { raw ->
                            searchCodeInput = raw.filter(Char::isDigit).take(7)
                        },
                        placeholder = { Text("1234567") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = royalTextFieldColors(),
                        modifier = Modifier.weight(1f).testTag("friend_search_id_input")
                    )
                    RoyalButton(
                        text = strings.searchPlayerButton,
                        onClick = { vm.searchPlayerBySevenDigitCode(searchCodeInput) },
                        enabled = searchCodeInput.length == 7 && !isSearching,
                        tone = RoyalButtonTone.GOLD,
                        icon = Icons.Filled.Search,
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                        testTag = "friend_search_id_button"
                    )
                }

                if (isSearching) {
                    Spacer(Modifier.height(8.dp))
                    CircularProgressIndicator(color = RoyalColors.Gold, modifier = Modifier.size(24.dp))
                } else if (searchedNotFound) {
                    Spacer(Modifier.height(8.dp))
                    Text(strings.playerNotFoundNotice, style = MaterialTheme.typography.bodySmall, color = RoyalColors.Amber)
                }

                searchedPlayer?.let { found ->
                    Spacer(Modifier.height(10.dp))
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = RoyalColors.NavyDeep,
                        border = BorderStroke(1.2.dp, RoyalColors.Emerald)
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                AnimatedAvatarWithFrame(
                                    avatarRes = AvatarCatalog.avatarById(found.equippedAvatarId).drawableRes,
                                    frameId = found.equippedFrameId,
                                    size = 42.dp,
                                    reduceMotion = settings.reduceMotion,
                                    contentDescription = found.displayName
                                )
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(found.displayName, style = MaterialTheme.typography.titleSmall, color = RoyalColors.Cream)
                                    Text("ID: ${found.playerCode} • ★ ${found.totalStars}", style = MaterialTheme.typography.labelSmall, color = RoyalColors.Cyan)
                                }
                            }
                            if (found.userId != myUid) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    RoyalButton(
                                        text = strings.addFriendButton,
                                        onClick = { vm.sendFriendRequest(found) },
                                        modifier = Modifier.weight(1f),
                                        tone = RoyalButtonTone.EMERALD,
                                        icon = Icons.Filled.PersonAdd,
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                                        testTag = "searched_add_friend_button"
                                    )
                                    RoyalButton(
                                        text = strings.challengeInviteButton,
                                        onClick = { vm.createFriendChallenge(found, selectedLevelNum, selectedChallengeMode) },
                                        modifier = Modifier.weight(1f),
                                        tone = RoyalButtonTone.AMETHYST,
                                        icon = Icons.Filled.SportsEsports,
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                                        testTag = "searched_challenge_button"
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Challenge & Co-op Level Assist Setup & Active List
        item {
            RoyalPanel(borderColor = RoyalColors.Amethyst.copy(alpha = 0.7f), containerColor = RoyalColors.NavyCard) {
                Text(strings.friendChallengesTitle, style = MaterialTheme.typography.titleMedium, color = RoyalColors.GoldBright)
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilterChip(
                        selected = selectedChallengeMode == ChallengeMode.COOP_ASSIST,
                        onClick = { selectedChallengeMode = ChallengeMode.COOP_ASSIST },
                        label = { Text(strings.challengeCoopLabel) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = RoyalColors.Emerald,
                            selectedLabelColor = RoyalColors.NavyDeep,
                            containerColor = RoyalColors.NavyDeep,
                            labelColor = RoyalColors.Cream
                        )
                    )
                    FilterChip(
                        selected = selectedChallengeMode == ChallengeMode.DUEL,
                        onClick = { selectedChallengeMode = ChallengeMode.DUEL },
                        label = { Text(strings.challengeDuelLabel) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = RoyalColors.Gold,
                            selectedLabelColor = RoyalColors.NavyDeep,
                            containerColor = RoyalColors.NavyDeep,
                            labelColor = RoyalColors.Cream
                        )
                    )
                }
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(
                    value = challengeLevelInput,
                    onValueChange = { challengeLevelInput = it.filter(Char::isDigit).take(3) },
                    label = { Text(if (isAr) "رقم المرحلة للتحدي أو المساعدة" else "Target Level #") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = royalTextFieldColors(),
                    modifier = Modifier.fillMaxWidth().testTag("challenge_level_input")
                )
            }
        }

        if (friendChallenges.isNotEmpty()) {
            items(friendChallenges, key = { "chal_${it.id}" }) { chal ->
                val modeEnum = ChallengeMode.safeParse(chal.mode)
                val modeLabel = if (modeEnum == ChallengeMode.COOP_ASSIST) strings.challengeCoopLabel else strings.challengeDuelLabel
                RoyalPanel(borderColor = RoyalColors.Gold.copy(alpha = 0.55f), containerColor = RoyalColors.NavyCard, contentPadding = PaddingValues(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${chal.creatorName} ⚔ ${chal.opponentName} • ${strings.levelPrefix(chal.levelNumber)}",
                                style = MaterialTheme.typography.titleSmall,
                                color = RoyalColors.Cream
                            )
                            Text(
                                text = "$modeLabel • ${chal.status}",
                                style = MaterialTheme.typography.labelSmall,
                                color = RoyalColors.Cyan
                            )
                            Text(
                                text = "${chal.creatorScore} (★${chal.creatorStars}) vs ${chal.opponentScore} (★${chal.opponentStars})",
                                style = MaterialTheme.typography.labelSmall,
                                color = RoyalColors.GoldBright
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        RoyalButton(
                            text = strings.challengePlayButton,
                            onClick = { vm.launchFriendChallenge(chal) },
                            modifier = Modifier.weight(1f),
                            tone = RoyalButtonTone.EMERALD,
                            icon = Icons.Filled.PlayArrow,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                            testTag = "play_challenge_${chal.id}"
                        )
                        if (chal.status == "PENDING") {
                            RoyalButton(
                                text = strings.declineButton,
                                onClick = { vm.declineFriendChallenge(chal) },
                                modifier = Modifier.weight(0.75f),
                                tone = RoyalButtonTone.CRIMSON,
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                                testTag = "decline_challenge_${chal.id}"
                            )
                        }
                    }
                }
            }
        }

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
            val friendCard = playerByUid[friendUid] ?: PublicPlayerCard(
                userId = friendUid,
                displayName = friendName,
                equippedAvatarId = friendAvatar
            )

            Surface(
                onClick = { if (playerByUid[friendUid] != null) vm.inspectPlayer(friendCard) },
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
                        frameId = friendCard.equippedFrameId,
                        size = 44.dp,
                        reduceMotion = settings.reduceMotion,
                        contentDescription = friendName
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(friendName, style = MaterialTheme.typography.titleMedium, color = RoyalColors.Cream, modifier = Modifier.weight(1f))
                    IconButton(
                        onClick = { vm.createFriendChallenge(friendCard, selectedLevelNum, selectedChallengeMode) },
                        modifier = Modifier.size(48.dp).testTag("friend_challenge_$friendUid")
                    ) {
                        Icon(Icons.Filled.SportsEsports, contentDescription = strings.challengeInviteButton, tint = RoyalColors.GoldBright)
                    }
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
                        Text("ID: ${candidate.playerCode} • ★ ${candidate.totalStars}", style = MaterialTheme.typography.labelSmall, color = RoyalColors.Gold)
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
                        Row(
                            modifier = Modifier.weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = strings.eventProgressLabel(progress, event.targetCount),
                                style = MaterialTheme.typography.labelSmall,
                                color = RoyalColors.GoldBright,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            RewardChips(
                                items = buildList {
                                    add(coinReward(event.rewardCoins))
                                    PowerUpType.safeParse(event.rewardPowerUp)?.let { pu -> add(powerUpReward(pu, 1)) }
                                },
                                iconSize = 20.dp
                            )
                        }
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
