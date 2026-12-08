package com.example.relics.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Redeem
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.relics.data.AvatarCatalog
import com.example.relics.data.AvatarFrameCatalog
import com.example.relics.model.AccountStatus
import com.example.relics.model.CloudUiState
import com.example.relics.model.CloudUserProfile
import com.example.relics.model.GiftCodeSpec
import com.example.relics.model.PowerUpType
import com.example.relics.model.PublicMailItem
import com.example.relics.model.TimedBanPreset
import com.example.relics.ui.components.AnimatedAvatarWithFrame
import com.example.relics.ui.components.RoyalButton
import com.example.relics.ui.components.RoyalButtonTone
import com.example.relics.ui.components.RoyalPanel
import com.example.relics.ui.theme.RoyalColors
import com.example.relics.viewmodel.GameViewModel
import java.text.DateFormat
import java.util.Date

private val PurplePanelBorder = RoyalColors.Gold.copy(alpha = 0.82f)
private val PurpleCardContainer = RoyalColors.NavyCard
private val PurpleDeepCard = RoyalColors.NavyDeep

@Composable
fun StudioPlayersModerationTab(
    vm: GameViewModel,
    isAr: Boolean
) {
    val strings by vm.strings.collectAsStateWithLifecycle()
    val adminUsersState by vm.adminUsersState.collectAsStateWithLifecycle()
    val reports by vm.adminSupportReportsState.collectAsStateWithLifecycle()
    val users = (adminUsersState as? CloudUiState.Success)?.data.orEmpty()

    var searchQuery by remember { mutableStateOf("") }
    var expandedUserId by remember { mutableStateOf<String?>(null) }
    var showGiftAllCard by remember { mutableStateOf(false) }
    var reportFilter by remember { mutableStateOf("ALL") }

    // Search + Lookup card
    RoyalPanel(
        borderColor = PurplePanelBorder.copy(alpha = 0.72f),
        containerColor = PurpleCardContainer
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.People, contentDescription = null, tint = RoyalColors.GoldBright)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "${if (isAr) "إدارة حسابات اللاعبين" else "Cloud Player Moderation"} (${users.size})",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = RoyalColors.Cream
                )
            }
            RoyalButton(
                text = if (isAr) "هدية للجميع" else "Gift All",
                onClick = { showGiftAllCard = !showGiftAllCard },
                tone = RoyalButtonTone.GOLD,
                icon = Icons.Filled.CardGiftcard,
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                testTag = "dev_toggle_gift_all"
            )
        }
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = RoyalColors.GoldBright) },
            label = {
                Text(
                    if (isAr) "بحث بالـ ID (٧ أرقام) أو الاسم أو UID"
                    else "Search by 7-Digit ID, Name, or UID"
                )
            },
            singleLine = true,
            colors = royalTextFieldColors(),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("dev_player_search_input")
        )
    }

    // Broadcast Gift to All Players
    if (showGiftAllCard) {
        BroadcastGiftAllCard(vm = vm, isAr = isAr)
    }

    // Filtered Players & Full Moderation Editor
    val q = searchQuery.trim()
    val filteredUsers = remember(users, q) {
        if (q.isEmpty()) users
        else users.filter { u ->
            u.playerCode.contains(q, ignoreCase = true) ||
                u.legacyPlayerCode.contains(q, ignoreCase = true) ||
                u.displayName.contains(q, ignoreCase = true) ||
                u.userId.contains(q, ignoreCase = true)
        }
    }

    RoyalPanel(
        borderColor = RoyalColors.Cyan.copy(alpha = 0.65f),
        containerColor = PurpleCardContainer
    ) {
        if (filteredUsers.isEmpty()) {
            Text(
                text = if (isAr) "لا توجد حسابات مطابقة للبحث." else "No matching player accounts.",
                style = MaterialTheme.typography.bodyMedium,
                color = RoyalColors.CreamMuted
            )
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                filteredUsers.forEach { u ->
                    val expanded = expandedUserId == u.userId
                    PlayerModerationCard(
                        user = u,
                        expanded = expanded,
                        onToggleExpand = {
                            expandedUserId = if (expanded) null else u.userId
                        },
                        isAr = isAr,
                        vm = vm
                    )
                }
            }
        }
    }

    // Support & Hacker Reports Inbox
    RoyalPanel(
        borderColor = RoyalColors.Crimson.copy(alpha = 0.72f),
        containerColor = PurpleCardContainer
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Flag, contentDescription = null, tint = RoyalColors.Crimson)
            Spacer(Modifier.width(8.dp))
            Text(
                text = "${strings.devReportsInboxTitle} (${reports.size})",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = RoyalColors.Cream
            )
        }
        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf(
                "ALL" to (if (isAr) "الكل" else "All"),
                "OPEN" to (if (isAr) "مفتوحة" else "Open"),
                "HACKER" to (if (isAr) "بلاغات هكر" else "Hackers"),
                "RESOLVED" to (if (isAr) "تم الرد" else "Resolved")
            ).forEach { (key, label) ->
                FilterChip(
                    selected = reportFilter == key,
                    onClick = { reportFilter = key },
                    label = { Text(label) },
                    modifier = Modifier.defaultMinSize(minHeight = 44.dp),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = if (key == "HACKER") RoyalColors.Crimson else RoyalColors.Gold,
                        selectedLabelColor = if (key == "HACKER") Color.White else RoyalColors.NavyDeep,
                        containerColor = PurpleDeepCard,
                        labelColor = RoyalColors.CreamMuted
                    )
                )
            }
        }
        Spacer(Modifier.height(8.dp))

        val visibleReports = remember(reports, reportFilter) {
            when (reportFilter) {
                "OPEN" -> reports.filter { it.status == "OPEN" }
                "HACKER" -> reports.filter { it.category == "HACKER" }
                "RESOLVED" -> reports.filter { it.status == "RESOLVED" }
                else -> reports
            }
        }

        if (visibleReports.isEmpty()) {
            Text(
                text = if (isAr) "لا توجد بلاغات أو تذاكر دعم في هذا التصنيف." else "No reports in this filter.",
                style = MaterialTheme.typography.bodyMedium,
                color = RoyalColors.CreamMuted
            )
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                visibleReports.forEach { rep ->
                    var replyDraft by remember(rep.id, rep.adminReply) { mutableStateOf(rep.adminReply) }
                    val isHacker = rep.category == "HACKER"
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = PurpleDeepCard,
                        border = BorderStroke(1.2.dp, (if (isHacker) RoyalColors.Crimson else RoyalColors.Gold).copy(alpha = 0.65f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${rep.category} • ${rep.reporterName} (${rep.reporterPlayerCode})",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = if (isHacker) RoyalColors.Crimson else RoyalColors.GoldBright,
                                    modifier = Modifier.weight(1f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (rep.status == "RESOLVED") RoyalColors.EmeraldDeep else RoyalColors.CrimsonDeep
                                ) {
                                    Text(
                                        text = rep.status,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = RoyalColors.Cream,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            if (rep.targetPlayerCode.isNotBlank()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${if (isAr) "المُبلَّغ عنه" else "Suspect ID"}: ${rep.targetPlayerCode}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = RoyalColors.Amber
                                    )
                                    val suspect = users.firstOrNull { it.playerCode.equals(rep.targetPlayerCode, ignoreCase = true) }
                                    if (suspect != null) {
                                        RoyalButton(
                                            text = if (isAr) "إدارة المشتبه" else "Moderate",
                                            onClick = {
                                                searchQuery = suspect.playerCode
                                                expandedUserId = suspect.userId
                                            },
                                            tone = RoyalButtonTone.CRIMSON,
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                            testTag = "dev_jump_suspect_${rep.id}"
                                        )
                                    }
                                }
                            }
                            if (rep.subject.isNotBlank()) {
                                Text(rep.subject, style = MaterialTheme.typography.titleSmall, color = RoyalColors.Cream)
                            }
                            Text(rep.message, style = MaterialTheme.typography.bodySmall, color = RoyalColors.CreamMuted)

                            OutlinedTextField(
                                value = replyDraft,
                                onValueChange = { replyDraft = it },
                                label = { Text(strings.devReplyHint) },
                                singleLine = true,
                                colors = royalTextFieldColors(),
                                modifier = Modifier.fillMaxWidth()
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                RoyalButton(
                                    text = strings.devResolveReportButton,
                                    onClick = { vm.adminResolveSupportReport(rep.id, "RESOLVED", replyDraft) },
                                    modifier = Modifier.weight(1f),
                                    tone = RoyalButtonTone.EMERALD,
                                    icon = Icons.Filled.CheckCircle,
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                                    testTag = "dev_resolve_report_${rep.id}"
                                )
                                RoyalButton(
                                    text = if (isAr) "قيد المراجعة" else "Reviewing",
                                    onClick = { vm.adminResolveSupportReport(rep.id, "REVIEWED", replyDraft) },
                                    modifier = Modifier.weight(1f),
                                    tone = RoyalButtonTone.CYAN,
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                                    testTag = "dev_review_report_${rep.id}"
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
private fun BroadcastGiftAllCard(vm: GameViewModel, isAr: Boolean) {
    val strings by vm.strings.collectAsStateWithLifecycle()
    var coinsText by remember { mutableStateOf("500") }
    var nameCardsText by remember { mutableStateOf("0") }
    var selectedPu by remember { mutableStateOf<PowerUpType?>(PowerUpType.ROYAL_HAMMER) }
    var puQtyText by remember { mutableStateOf("1") }
    var titleAr by remember { mutableStateOf("هدية ملكية للجميع!") }
    var titleEn by remember { mutableStateOf("Royal Gift for All Players!") }
    var bodyAr by remember { mutableStateOf("تم إرسال مكافأة خاصة من مطوّر المملكة لجميع الأبطال.") }
    var bodyEn by remember { mutableStateOf("A special reward from the Kingdom Developer has arrived for everyone.") }

    RoyalPanel(
        borderColor = RoyalColors.GoldBright,
        containerColor = PurpleCardContainer
    ) {
        Text(
            text = strings.devGiftAllPlayersButton,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = RoyalColors.GoldBright
        )
        Spacer(Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = coinsText,
                onValueChange = { coinsText = it.filter(Char::isDigit).take(6) },
                label = { Text(if (isAr) "العملات" else "Coins") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                colors = royalTextFieldColors(),
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = nameCardsText,
                onValueChange = { nameCardsText = it.filter(Char::isDigit).take(2) },
                label = { Text(if (isAr) "بطاقة اسم" else "Name Cards") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                colors = royalTextFieldColors(),
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            FilterChip(
                selected = selectedPu == null,
                onClick = { selectedPu = null },
                label = { Text(if (isAr) "بدون أداة" else "No Booster") },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = RoyalColors.Gold,
                    selectedLabelColor = RoyalColors.NavyDeep,
                    containerColor = PurpleDeepCard,
                    labelColor = RoyalColors.CreamMuted
                )
            )
            PowerUpType.entries.forEach { pu ->
                FilterChip(
                    selected = selectedPu == pu,
                    onClick = { selectedPu = pu },
                    label = { Text(pu.name.replace('_', ' ')) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = RoyalColors.Cyan,
                        selectedLabelColor = RoyalColors.NavyDeep,
                        containerColor = PurpleDeepCard,
                        labelColor = RoyalColors.CreamMuted
                    )
                )
            }
        }
        if (selectedPu != null) {
            OutlinedTextField(
                value = puQtyText,
                onValueChange = { puQtyText = it.filter(Char::isDigit).take(2) },
                label = { Text(if (isAr) "عدد الأداة المساعدة" else "Booster Qty") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                colors = royalTextFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )
        }
        Spacer(Modifier.height(6.dp))
        OutlinedTextField(value = titleAr, onValueChange = { titleAr = it }, label = { Text("عنوان البريد (AR)") }, singleLine = true, colors = royalTextFieldColors(), modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = titleEn, onValueChange = { titleEn = it }, label = { Text("Mail Title (EN)") }, singleLine = true, colors = royalTextFieldColors(), modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = bodyAr, onValueChange = { bodyAr = it }, label = { Text("النص (AR)") }, colors = royalTextFieldColors(), modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = bodyEn, onValueChange = { bodyEn = it }, label = { Text("Body (EN)") }, colors = royalTextFieldColors(), modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        RoyalButton(
            text = strings.devGiftAllPlayersButton,
            onClick = {
                vm.adminBroadcastGiftToAllUsers(
                    coinsBonus = coinsText.toIntOrNull() ?: 0,
                    powerUpBonus = selectedPu,
                    powerUpQty = puQtyText.toIntOrNull() ?: 0,
                    nameCardBonus = nameCardsText.toIntOrNull() ?: 0,
                    mailTitleAr = titleAr,
                    mailTitleEn = titleEn,
                    mailBodyAr = bodyAr,
                    mailBodyEn = bodyEn
                )
            },
            modifier = Modifier.fillMaxWidth(),
            tone = RoyalButtonTone.GOLD,
            icon = Icons.Filled.CardGiftcard,
            testTag = "dev_gift_all_button"
        )
    }
}

@Composable
private fun PlayerModerationCard(
    user: CloudUserProfile,
    expanded: Boolean,
    onToggleExpand: () -> Unit,
    isAr: Boolean,
    vm: GameViewModel
) {
    val strings by vm.strings.collectAsStateWithLifecycle()
    val nowMs = System.currentTimeMillis()
    val isBanned = user.bannedUntilEpochMs > nowMs || AccountStatus.safeParse(user.accountStatus) == AccountStatus.SUSPENDED
    val avatarDef = remember(user.equippedAvatarId) { AvatarCatalog.avatarById(user.equippedAvatarId) }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = PurpleDeepCard,
        border = BorderStroke(
            width = 1.2.dp,
            color = (if (isBanned) RoyalColors.Crimson else RoyalColors.Gold).copy(alpha = 0.55f)
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AnimatedAvatarWithFrame(
                    avatarRes = avatarDef.drawableRes,
                    frameId = user.equippedFrameId,
                    size = 46.dp,
                    reduceMotion = true,
                    contentDescription = user.displayName
                )
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${user.displayName} • ${user.playerCode}",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = RoyalColors.Cream,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Lv.${user.highestUnlockedLevel} • RA ${user.raBalance} • RS ${user.rsBalance} • ✨${user.relicShards} • ★${user.totalStars} • ${user.accountStatus}",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isBanned) RoyalColors.Crimson else RoyalColors.GoldBright
                    )
                    if (user.legacyPlayerCode.isNotBlank()) {
                        Text(
                            text = "Legacy ID: ${user.legacyPlayerCode}",
                            style = MaterialTheme.typography.labelSmall,
                            color = RoyalColors.CreamMuted
                        )
                    }
                    if (user.bannedUntilEpochMs > nowMs) {
                        Text(
                            text = "${strings.bannedUntilLabel}: ${DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT).format(Date(user.bannedUntilEpochMs))}",
                            style = MaterialTheme.typography.labelSmall,
                            color = RoyalColors.Crimson
                        )
                    }
                }
                IconButton(
                    onClick = onToggleExpand,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("dev_expand_player_${user.userId}")
                ) {
                    Icon(
                        imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                        contentDescription = if (isAr) "تفاصيل اللاعب" else "Player Details",
                        tint = RoyalColors.GoldBright
                    )
                }
            }

            if (expanded) {
                var editCode by remember(user.userId, user.playerCode) { mutableStateOf(user.playerCode) }
                var editName by remember(user.userId, user.displayName) { mutableStateOf(user.displayName) }
                var editCoins by remember(user.userId, user.coins) { mutableStateOf(user.coins.toString()) }
                var editLevel by remember(user.userId, user.highestUnlockedLevel) { mutableStateOf(user.highestUnlockedLevel.toString()) }
                var editCards by remember(user.userId, user.nameChangeCards) { mutableStateOf(user.nameChangeCards.toString()) }
                var editAvatar by remember(user.userId, user.equippedAvatarId) { mutableStateOf(user.equippedAvatarId) }
                var editFrame by remember(user.userId, user.equippedFrameId) { mutableStateOf(user.equippedFrameId) }
                var editStatus by remember(user.userId, user.accountStatus) { mutableStateOf(AccountStatus.safeParse(user.accountStatus)) }
                var banReason by remember(user.userId, user.banReason) { mutableStateOf(user.banReason) }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = editCode,
                        onValueChange = { editCode = it.uppercase().take(14) },
                        label = { Text(strings.playerIdLabel) },
                        singleLine = true,
                        colors = royalTextFieldColors(),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = editName,
                        onValueChange = { editName = it.take(40) },
                        label = { Text(strings.displayNameLabel) },
                        singleLine = true,
                        colors = royalTextFieldColors(),
                        modifier = Modifier.weight(1.3f)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = editCoins,
                        onValueChange = { editCoins = it.filter(Char::isDigit).take(7) },
                        label = { Text(strings.coinsLabel) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        colors = royalTextFieldColors(),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = editLevel,
                        onValueChange = { editLevel = it.filter(Char::isDigit).take(4) },
                        label = { Text(if (isAr) "أقصى مرحلة" else "Max Lv") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        colors = royalTextFieldColors(),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = editCards,
                        onValueChange = { editCards = it.filter(Char::isDigit).take(3) },
                        label = { Text(if (isAr) "بطاقات الاسم" else "Cards") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        colors = royalTextFieldColors(),
                        modifier = Modifier.weight(1f)
                    )
                }

                Text(
                    text = if (isAr) "الصورة الشخصية" else "Avatar",
                    style = MaterialTheme.typography.labelMedium,
                    color = RoyalColors.CreamMuted
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    AvatarCatalog.AVATARS.forEach { av ->
                        val avName = strings.avatarNames[av.id] ?: av.id
                        FilterChip(
                            selected = editAvatar == av.id,
                            onClick = { editAvatar = av.id },
                            label = { Text(avName) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = RoyalColors.Gold,
                                selectedLabelColor = RoyalColors.NavyDeep,
                                containerColor = PurpleCardContainer,
                                labelColor = RoyalColors.CreamMuted
                            )
                        )
                    }
                }

                Text(
                    text = if (isAr) "الإطار الملكي" else "Avatar Frame",
                    style = MaterialTheme.typography.labelMedium,
                    color = RoyalColors.CreamMuted
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChip(
                        selected = editFrame == null,
                        onClick = { editFrame = null },
                        label = { Text(strings.clearFrameButton) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = RoyalColors.Cyan,
                            selectedLabelColor = RoyalColors.NavyDeep,
                            containerColor = PurpleCardContainer,
                            labelColor = RoyalColors.CreamMuted
                        )
                    )
                    AvatarFrameCatalog.FRAMES.forEach { fr ->
                        FilterChip(
                            selected = editFrame == fr.id.name,
                            onClick = { editFrame = fr.id.name },
                            label = { Text(if (isAr) fr.titleAr else fr.titleEn) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = RoyalColors.GoldBright,
                                selectedLabelColor = RoyalColors.NavyDeep,
                                containerColor = PurpleCardContainer,
                                labelColor = RoyalColors.CreamMuted
                            )
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    AccountStatus.entries.forEach { st ->
                        FilterChip(
                            selected = editStatus == st,
                            onClick = { editStatus = st },
                            label = { Text(st.name) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = when (st) {
                                    AccountStatus.VIP -> RoyalColors.Gold
                                    AccountStatus.SUSPENDED -> RoyalColors.Crimson
                                    AccountStatus.ACTIVE -> RoyalColors.Emerald
                                },
                                selectedLabelColor = RoyalColors.NavyDeep,
                                containerColor = PurpleCardContainer,
                                labelColor = RoyalColors.CreamMuted
                            )
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    RoyalButton(
                        text = if (isAr) "حفظ التعديلات" else "Save Profile",
                        onClick = {
                            vm.adminUpdateFullPlayerProfile(
                                target = user,
                                newPlayerCode = editCode,
                                newDisplayName = editName,
                                newAvatarId = editAvatar,
                                newFrameId = editFrame,
                                newCoins = editCoins.toIntOrNull() ?: user.coins,
                                newHighestLevel = editLevel.toIntOrNull() ?: user.highestUnlockedLevel,
                                newStatus = editStatus,
                                newNameChangeCards = editCards.toIntOrNull() ?: user.nameChangeCards,
                                powerUpGift = 0
                            )
                        },
                        modifier = Modifier.weight(1f),
                        tone = RoyalButtonTone.EMERALD,
                        icon = Icons.Filled.Save,
                        testTag = "dev_save_player_${user.userId}"
                    )
                    RoyalButton(
                        text = strings.devGiftPlayerButton,
                        onClick = {
                            vm.adminUpdateFullPlayerProfile(
                                target = user,
                                newPlayerCode = editCode,
                                newDisplayName = editName,
                                newAvatarId = editAvatar,
                                newFrameId = editFrame,
                                newCoins = (editCoins.toIntOrNull() ?: user.coins) + 500,
                                newHighestLevel = editLevel.toIntOrNull() ?: user.highestUnlockedLevel,
                                newStatus = editStatus,
                                newNameChangeCards = editCards.toIntOrNull() ?: user.nameChangeCards,
                                powerUpGift = 1
                            )
                        },
                        modifier = Modifier.weight(1f),
                        tone = RoyalButtonTone.GOLD,
                        icon = Icons.Filled.CardGiftcard,
                        testTag = "studio_gift_${user.userId}"
                    )
                }

                // Server-Validated RA / RS / Relic Shards Delta Adjustment
                var raDeltaDraft by remember(user.userId) { mutableStateOf("0") }
                var rsDeltaDraft by remember(user.userId) { mutableStateOf("0") }
                var shardsDeltaDraft by remember(user.userId) { mutableStateOf("0") }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = RoyalColors.Amethyst.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, RoyalColors.Amethyst.copy(alpha = 0.65f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(strings.devEconomyDeltaTitle, style = MaterialTheme.typography.titleSmall, color = RoyalColors.GoldBright)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedTextField(
                                value = raDeltaDraft,
                                onValueChange = { s -> raDeltaDraft = s.filter { it.isDigit() || it == '-' }.take(8) },
                                label = { Text("RA ±") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                colors = royalTextFieldColors(),
                                modifier = Modifier.weight(1f).testTag("dev_ra_delta_${user.userId}")
                            )
                            OutlinedTextField(
                                value = rsDeltaDraft,
                                onValueChange = { s -> rsDeltaDraft = s.filter { it.isDigit() || it == '-' }.take(8) },
                                label = { Text("RS ±") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                colors = royalTextFieldColors(),
                                modifier = Modifier.weight(1f).testTag("dev_rs_delta_${user.userId}")
                            )
                            OutlinedTextField(
                                value = shardsDeltaDraft,
                                onValueChange = { s -> shardsDeltaDraft = s.filter { it.isDigit() || it == '-' }.take(8) },
                                label = { Text("Shards ±") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                colors = royalTextFieldColors(),
                                modifier = Modifier.weight(1f).testTag("dev_shards_delta_${user.userId}")
                            )
                        }
                        RoyalButton(
                            text = if (isAr) "تطبيق التعديل السحابي" else "Apply Server Economy Delta",
                            onClick = {
                                vm.adminUpdatePlayerEconomy(
                                    targetUid = user.userId,
                                    raDelta = raDeltaDraft.toIntOrNull() ?: 0,
                                    rsDelta = rsDeltaDraft.toIntOrNull() ?: 0,
                                    shardsDelta = shardsDeltaDraft.toIntOrNull() ?: 0
                                )
                            },
                            modifier = Modifier.fillMaxWidth(),
                            tone = RoyalButtonTone.AMETHYST,
                            icon = Icons.Filled.Save,
                            testTag = "dev_apply_economy_${user.userId}"
                        )
                    }
                }

                // Timed Ban Suite
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = RoyalColors.CrimsonDeep.copy(alpha = 0.45f),
                    border = BorderStroke(1.dp, RoyalColors.Crimson.copy(alpha = 0.65f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Gavel, contentDescription = null, tint = RoyalColors.Crimson, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(strings.devBanPlayerTitle, style = MaterialTheme.typography.titleSmall, color = RoyalColors.Crimson)
                        }
                        OutlinedTextField(
                            value = banReason,
                            onValueChange = { banReason = it },
                            label = { Text(strings.banReasonLabel) },
                            singleLine = true,
                            colors = royalTextFieldColors(),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            TimedBanPreset.entries.forEach { preset ->
                                RoyalButton(
                                    text = if (isAr) preset.labelAr else preset.labelEn,
                                    onClick = {
                                        vm.adminApplyTimedBan(
                                            targetUid = user.userId,
                                            durationMs = preset.durationMs,
                                            reason = banReason.ifBlank {
                                                if (isAr) "مخالفة قواعد المملكة" else "Kingdom Policy Violation"
                                            }
                                        )
                                    },
                                    tone = RoyalButtonTone.CRIMSON,
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                    testTag = "dev_ban_${user.userId}_${preset.name.lowercase()}"
                                )
                            }
                        }
                        if (isBanned) {
                            RoyalButton(
                                text = strings.devUnbanPlayerButton,
                                onClick = { vm.adminApplyTimedBan(user.userId, null, "") },
                                modifier = Modifier.fillMaxWidth(),
                                tone = RoyalButtonTone.EMERALD,
                                icon = Icons.Filled.Block,
                                testTag = "dev_unban_${user.userId}"
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StudioGiftCodesTab(
    vm: GameViewModel,
    isAr: Boolean
) {
    val strings by vm.strings.collectAsStateWithLifecycle()
    val codes by vm.giftCodesAdminState.collectAsStateWithLifecycle()

    var codeStr by remember { mutableStateOf("") }
    var rewardCoins by remember { mutableStateOf("500") }
    var rewardCards by remember { mutableStateOf("0") }
    var selectedPus by remember { mutableStateOf(setOf(PowerUpType.SIEGE_BOMB)) }
    var rewardRs by remember { mutableStateOf("0") }
    var rewardShards by remember { mutableStateOf("0") }
    var rewardXp by remember { mutableStateOf("0") }
    var rewardPassXp by remember { mutableStateOf("0") }
    var selectedFrame by remember { mutableStateOf("") }
    var selectedPack by remember { mutableStateOf("") }
    var puQty by remember { mutableStateOf("1") }
    var maxUses by remember { mutableStateOf("100") }
    var validDays by remember { mutableStateOf("7") }
    var activeFlag by remember { mutableStateOf(true) }
    var noteAr by remember { mutableStateOf("هدية كود ملكي!") }
    var noteEn by remember { mutableStateOf("Royal Gift Code Reward!") }

    RoyalPanel(
        borderColor = RoyalColors.Cyan.copy(alpha = 0.72f),
        containerColor = PurpleCardContainer
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Redeem, contentDescription = null, tint = RoyalColors.GoldBright)
            Spacer(Modifier.width(8.dp))
            Text(strings.devCreateCodeButton, style = MaterialTheme.typography.titleMedium, color = RoyalColors.GoldBright)
        }
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = codeStr,
            onValueChange = { codeStr = it.uppercase().replace(" ", "").take(24) },
            label = { Text(strings.redeemCodeHint) },
            singleLine = true,
            colors = royalTextFieldColors(),
            modifier = Modifier.fillMaxWidth().testTag("dev_code_input")
        )
        Spacer(Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = rewardCoins,
                onValueChange = { rewardCoins = it.filter(Char::isDigit).take(6) },
                label = { Text(strings.coinsLabel) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                colors = royalTextFieldColors(),
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = rewardCards,
                onValueChange = { rewardCards = it.filter(Char::isDigit).take(2) },
                label = { Text(if (isAr) "بطاقات الاسم" else "Name Cards") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                colors = royalTextFieldColors(),
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = maxUses,
                onValueChange = { maxUses = it.filter(Char::isDigit).take(6) },
                label = { Text(if (isAr) "أقصى استخدام" else "Max Uses") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                colors = royalTextFieldColors(),
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = validDays,
                onValueChange = { validDays = it.filter(Char::isDigit).take(3) },
                label = { Text(if (isAr) "أيام الصلاحية (0=دائم)" else "Valid Days (0=∞)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                colors = royalTextFieldColors(),
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            FilterChip(
                selected = selectedPus.isEmpty(),
                onClick = { selectedPus = emptySet() },
                label = { Text(if (isAr) "بدون أداة" else "No Booster") },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = RoyalColors.Gold,
                    selectedLabelColor = RoyalColors.NavyDeep,
                    containerColor = PurpleDeepCard,
                    labelColor = RoyalColors.CreamMuted
                )
            )
            PowerUpType.entries.forEach { pu ->
                FilterChip(
                    selected = pu in selectedPus,
                    onClick = { selectedPus = if (pu in selectedPus) selectedPus - pu else selectedPus + pu },
                    label = { Text(pu.name.replace('_', ' ')) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = RoyalColors.Cyan,
                        selectedLabelColor = RoyalColors.NavyDeep,
                        containerColor = PurpleDeepCard,
                        labelColor = RoyalColors.CreamMuted
                    )
                )
            }
        }
        if (selectedPus.isNotEmpty()) {
            OutlinedTextField(
                value = puQty,
                onValueChange = { puQty = it.filter(Char::isDigit).take(2) },
                label = { Text(if (isAr) "كمية الأداة" else "Booster Qty") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                colors = royalTextFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )
        }
        Spacer(Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = rewardRs,
                onValueChange = { rewardRs = it.filter(Char::isDigit).take(5) },
                label = { Text("RS") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                colors = royalTextFieldColors(),
                modifier = Modifier.weight(1f).testTag("dev_code_rs")
            )
            OutlinedTextField(
                value = rewardShards,
                onValueChange = { rewardShards = it.filter(Char::isDigit).take(4) },
                label = { Text(if (isAr) "شظايا الآثار" else "Relic Shards") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                colors = royalTextFieldColors(),
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = rewardXp,
                onValueChange = { rewardXp = it.filter(Char::isDigit).take(6) },
                label = { Text("XP") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                colors = royalTextFieldColors(),
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = rewardPassXp,
                onValueChange = { rewardPassXp = it.filter(Char::isDigit).take(4) },
                label = { Text(if (isAr) "XP الباص" else "Pass XP") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                colors = royalTextFieldColors(),
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(if (isAr) "إطار (اختياري)" else "Frame (optional)", color = RoyalColors.CreamMuted, style = MaterialTheme.typography.labelMedium)
        Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            FilterChip(selected = selectedFrame.isEmpty(), onClick = { selectedFrame = "" }, label = { Text(if (isAr) "بدون" else "None") },
                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = RoyalColors.Gold, selectedLabelColor = RoyalColors.NavyDeep, containerColor = PurpleDeepCard, labelColor = RoyalColors.CreamMuted))
            com.example.relics.model.AvatarFrameId.ALL.forEach { f ->
                FilterChip(selected = selectedFrame == f.name, onClick = { selectedFrame = f.name }, label = { Text(f.name.replace('_', ' ')) },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = RoyalColors.Emerald, selectedLabelColor = RoyalColors.NavyDeep, containerColor = PurpleDeepCard, labelColor = RoyalColors.CreamMuted))
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(if (isAr) "حزمة بطاقات (اختياري)" else "Card pack (optional)", color = RoyalColors.CreamMuted, style = MaterialTheme.typography.labelMedium)
        Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("", "BRONZE", "SILVER", "ROYAL", "LEGENDS").forEach { pk ->
                FilterChip(selected = selectedPack == pk, onClick = { selectedPack = pk }, label = { Text(if (pk.isEmpty()) (if (isAr) "بدون" else "None") else pk) },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = RoyalColors.Cyan, selectedLabelColor = RoyalColors.NavyDeep, containerColor = PurpleDeepCard, labelColor = RoyalColors.CreamMuted))
            }
        }
        OutlinedTextField(value = noteAr, onValueChange = { noteAr = it }, label = { Text("ملاحظة (AR)") }, singleLine = true, colors = royalTextFieldColors(), modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = noteEn, onValueChange = { noteEn = it }, label = { Text("Note (EN)") }, singleLine = true, colors = royalTextFieldColors(), modifier = Modifier.fillMaxWidth())
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(if (isAr) "تفعيل الكود مباشرة" else "Active Immediately", color = RoyalColors.Cream)
            Switch(
                checked = activeFlag,
                onCheckedChange = { activeFlag = it },
                colors = SwitchDefaults.colors(checkedThumbColor = RoyalColors.NavyDeep, checkedTrackColor = RoyalColors.Emerald)
            )
        }
        RoyalButton(
            text = strings.devCreateCodeButton,
            onClick = {
                val cleanCode = codeStr.trim().uppercase()
                if (cleanCode.length >= 3) {
                    val days = validDays.toLongOrNull() ?: 0L
                    val expiresAt = if (days > 0L) System.currentTimeMillis() + days * 86400_000L else 0L
                    val qty = (puQty.toIntOrNull() ?: 0).coerceIn(0, 50)
                    val puMap = if (selectedPus.isNotEmpty() && qty > 0) selectedPus.associate { it.name to qty } else emptyMap()
                    vm.adminUpsertGiftCode(
                        GiftCodeSpec(
                            id = cleanCode,
                            code = cleanCode,
                            rewardCoins = rewardCoins.toIntOrNull() ?: 0,
                            rewardPowerUps = puMap,
                            rewardNameChangeCards = rewardCards.toIntOrNull() ?: 0,
                            rewardRs = rewardRs.toIntOrNull() ?: 0,
                            rewardRelicShards = rewardShards.toIntOrNull() ?: 0,
                            rewardXp = rewardXp.toIntOrNull() ?: 0,
                            rewardPassXp = rewardPassXp.toIntOrNull() ?: 0,
                            rewardFrameId = selectedFrame,
                            rewardPackType = selectedPack,
                            maxUses = (maxUses.toIntOrNull() ?: 100).coerceAtLeast(1),
                            active = activeFlag,
                            expiresAtMs = expiresAt,
                            noteAr = noteAr,
                            noteEn = noteEn
                        )
                    )
                    codeStr = ""
                }
            },
            enabled = codeStr.trim().length >= 3,
            modifier = Modifier.fillMaxWidth(),
            tone = RoyalButtonTone.GOLD,
            icon = Icons.Filled.Redeem,
            testTag = "dev_submit_gift_code"
        )
    }

    RoyalPanel(
        borderColor = PurplePanelBorder.copy(alpha = 0.65f),
        containerColor = PurpleCardContainer
    ) {
        Text(
            text = "${strings.devTabGiftCodes} (${codes.size})",
            style = MaterialTheme.typography.titleMedium,
            color = RoyalColors.Cream
        )
        Spacer(Modifier.height(6.dp))
        if (codes.isEmpty()) {
            Text(
                text = if (isAr) "لا توجد أكواد هدايا بعد." else "No gift codes published yet.",
                style = MaterialTheme.typography.bodyMedium,
                color = RoyalColors.CreamMuted
            )
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                codes.forEach { spec ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = PurpleDeepCard,
                        border = BorderStroke(1.dp, (if (spec.active) RoyalColors.Emerald else RoyalColors.Crimson).copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${spec.code} • ${spec.usedCount}/${spec.maxUses}",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                    color = RoyalColors.GoldBright
                                )
                                Text(
                                    text = "+${spec.rewardCoins} ${strings.coinsLabel} • Cards:+${spec.rewardNameChangeCards} • ${if (spec.active) "ACTIVE" else "OFF"}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = RoyalColors.CreamMuted
                                )
                            }
                            IconButton(
                                onClick = { vm.adminDeleteGiftCode(spec.id) },
                                modifier = Modifier.size(48.dp).testTag("dev_delete_code_${spec.id}")
                            ) {
                                Icon(Icons.Filled.Delete, contentDescription = "Delete", tint = RoyalColors.Crimson)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StudioPublicMailTab(
    vm: GameViewModel,
    isAr: Boolean
) {
    val strings by vm.strings.collectAsStateWithLifecycle()
    val mails by vm.publicMailState.collectAsStateWithLifecycle()
    val adminUsersState by vm.adminUsersState.collectAsStateWithLifecycle()
    val users = (adminUsersState as? CloudUiState.Success)?.data.orEmpty()

    var category by remember { mutableStateOf("NOTICE") }
    var targetUid by remember { mutableStateOf("") }
    var titleAr by remember { mutableStateOf("") }
    var titleEn by remember { mutableStateOf("") }
    var bodyAr by remember { mutableStateOf("") }
    var bodyEn by remember { mutableStateOf("") }
    var promoCode by remember { mutableStateOf("") }
    var rewardCoins by remember { mutableStateOf("0") }
    var rewardCards by remember { mutableStateOf("0") }
    var rewardPu by remember { mutableStateOf<PowerUpType?>(null) }
    var rewardPuCount by remember { mutableStateOf("1") }

    RoyalPanel(
        borderColor = RoyalColors.Emerald.copy(alpha = 0.72f),
        containerColor = PurpleCardContainer
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Email, contentDescription = null, tint = RoyalColors.Emerald)
            Spacer(Modifier.width(8.dp))
            Text(strings.devPublishMailButton, style = MaterialTheme.typography.titleMedium, color = RoyalColors.Emerald)
        }
        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf("NOTICE", "UPDATE", "CODE", "REWARD").forEach { cat ->
                FilterChip(
                    selected = category == cat,
                    onClick = { category = cat },
                    label = { Text(cat) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = RoyalColors.Gold,
                        selectedLabelColor = RoyalColors.NavyDeep,
                        containerColor = PurpleDeepCard,
                        labelColor = RoyalColors.CreamMuted
                    )
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            FilterChip(
                selected = targetUid.isBlank(),
                onClick = { targetUid = "" },
                label = { Text(if (isAr) "جميع اللاعبين" else "Broadcast All") },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = RoyalColors.Emerald,
                    selectedLabelColor = RoyalColors.NavyDeep,
                    containerColor = PurpleDeepCard,
                    labelColor = RoyalColors.CreamMuted
                )
            )
            users.take(12).forEach { u ->
                FilterChip(
                    selected = targetUid == u.userId,
                    onClick = { targetUid = u.userId },
                    label = { Text("${u.displayName} (${u.playerCode})") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = RoyalColors.Cyan,
                        selectedLabelColor = RoyalColors.NavyDeep,
                        containerColor = PurpleDeepCard,
                        labelColor = RoyalColors.CreamMuted
                    )
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        OutlinedTextField(value = titleAr, onValueChange = { titleAr = it }, label = { Text("عنوان الرسالة (AR)") }, singleLine = true, colors = royalTextFieldColors(), modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = titleEn, onValueChange = { titleEn = it }, label = { Text("Mail Title (EN)") }, singleLine = true, colors = royalTextFieldColors(), modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = bodyAr, onValueChange = { bodyAr = it }, label = { Text("محتوى الرسالة (AR)") }, colors = royalTextFieldColors(), modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = bodyEn, onValueChange = { bodyEn = it }, label = { Text("Message Body (EN)") }, colors = royalTextFieldColors(), modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = promoCode, onValueChange = { promoCode = it.uppercase().take(24) }, label = { Text(if (isAr) "كود مرفق (اختياري)" else "Promo Code (Optional)") }, singleLine = true, colors = royalTextFieldColors(), modifier = Modifier.fillMaxWidth())
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = rewardCoins,
                onValueChange = { rewardCoins = it.filter(Char::isDigit).take(6) },
                label = { Text(strings.coinsLabel) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                colors = royalTextFieldColors(),
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = rewardCards,
                onValueChange = { rewardCards = it.filter(Char::isDigit).take(2) },
                label = { Text(if (isAr) "بطاقات الاسم" else "Name Cards") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                colors = royalTextFieldColors(),
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            FilterChip(
                selected = rewardPu == null,
                onClick = { rewardPu = null },
                label = { Text(if (isAr) "بدون أداة" else "No Booster") },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = RoyalColors.Gold,
                    selectedLabelColor = RoyalColors.NavyDeep,
                    containerColor = PurpleDeepCard,
                    labelColor = RoyalColors.CreamMuted
                )
            )
            PowerUpType.entries.forEach { pu ->
                FilterChip(
                    selected = rewardPu == pu,
                    onClick = { rewardPu = pu },
                    label = { Text(pu.name.replace('_', ' ')) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = RoyalColors.Amethyst,
                        selectedLabelColor = Color.White,
                        containerColor = PurpleDeepCard,
                        labelColor = RoyalColors.CreamMuted
                    )
                )
            }
        }
        if (rewardPu != null) {
            OutlinedTextField(
                value = rewardPuCount,
                onValueChange = { rewardPuCount = it.filter(Char::isDigit).take(2) },
                label = { Text(if (isAr) "عدد الأداة" else "Booster Count") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                colors = royalTextFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )
        }
        Spacer(Modifier.height(8.dp))
        RoyalButton(
            text = strings.devPublishMailButton,
            onClick = {
                vm.adminPublishPublicMail(
                    PublicMailItem(
                        titleAr = titleAr.ifBlank { titleEn },
                        titleEn = titleEn.ifBlank { titleAr },
                        bodyAr = bodyAr.ifBlank { bodyEn },
                        bodyEn = bodyEn.ifBlank { bodyAr },
                        category = category,
                        promoCode = promoCode.trim().takeIf { it.isNotBlank() },
                        rewardCoins = rewardCoins.toIntOrNull() ?: 0,
                        rewardPowerUp = rewardPu?.name ?: "NONE",
                        rewardPowerUpCount = if (rewardPu != null) (rewardPuCount.toIntOrNull() ?: 1) else 0,
                        rewardNameChangeCards = rewardCards.toIntOrNull() ?: 0,
                        targetUid = targetUid.trim().takeIf { it.isNotBlank() }
                    )
                )
                titleAr = ""; titleEn = ""; bodyAr = ""; bodyEn = ""; promoCode = ""
            },
            enabled = (titleAr.isNotBlank() || titleEn.isNotBlank()) && (bodyAr.isNotBlank() || bodyEn.isNotBlank()),
            modifier = Modifier.fillMaxWidth(),
            tone = RoyalButtonTone.EMERALD,
            icon = Icons.Filled.Email,
            testTag = "dev_publish_mail_button"
        )
    }

    RoyalPanel(
        borderColor = PurplePanelBorder.copy(alpha = 0.65f),
        containerColor = PurpleCardContainer
    ) {
        Text(
            text = "${strings.devTabPublicMail} (${mails.size})",
            style = MaterialTheme.typography.titleMedium,
            color = RoyalColors.Cream
        )
        Spacer(Modifier.height(6.dp))
        if (mails.isEmpty()) {
            Text(strings.mailboxEmpty, style = MaterialTheme.typography.bodyMedium, color = RoyalColors.CreamMuted)
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                mails.forEach { m ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = PurpleDeepCard,
                        border = BorderStroke(1.dp, RoyalColors.Gold.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${m.category} • ${if (isAr) m.titleAr.ifBlank { m.titleEn } else m.titleEn.ifBlank { m.titleAr }}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = RoyalColors.GoldBright
                                )
                                Text(
                                    text = (if (m.targetUid.isNullOrBlank()) "ALL" else "UID:${m.targetUid.take(6)}") +
                                        (m.promoCode?.let { " • Code:$it" } ?: "") +
                                        (if (m.hasAttachableGift) " • +Gift" else ""),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = RoyalColors.CreamMuted
                                )
                            }
                            IconButton(
                                onClick = { vm.adminDeletePublicMail(m.id) },
                                modifier = Modifier.size(48.dp).testTag("dev_delete_mail_${m.id}")
                            ) {
                                Icon(Icons.Filled.Delete, contentDescription = "Delete", tint = RoyalColors.Crimson)
                            }
                        }
                    }
                }
            }
        }
    }
}
