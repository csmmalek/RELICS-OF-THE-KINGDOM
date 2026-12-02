package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Save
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
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.cloud.OnlineViewModel
import com.example.data.LevelCatalog
import com.example.i18n.GameStrings
import com.example.model.AccountStatus
import com.example.model.CloudUiState
import com.example.model.CloudUserProfile
import com.example.model.EventCategory
import com.example.model.EventGoalKind
import com.example.model.GameConfig
import com.example.model.LiveEvent
import com.example.model.PowerUpType
import com.example.ui.components.RoyalButton
import com.example.ui.components.RoyalButtonStyle
import com.example.ui.components.RoyalDialogHeader
import com.example.ui.components.RoyalOverlayBackdrop
import com.example.ui.components.RoyalPanel
import com.example.ui.theme.LocalRoyalColors
import com.example.ui.theme.RoyalCobalt
import com.example.ui.theme.RoyalNavy
import com.example.ui.theme.WarmIvory

@Composable
fun DeveloperConsoleDialog(
    strings: GameStrings,
    onlineViewModel: OnlineViewModel,
    onClose: () -> Unit
) {
    val colors = LocalRoyalColors.current
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    val remoteConfig by onlineViewModel.gameConfig.collectAsStateWithLifecycle()
    val adminEventsState by onlineViewModel.adminEvents.collectAsStateWithLifecycle()
    val adminUsersState by onlineViewModel.adminUsers.collectAsStateWithLifecycle()
    val statusBanner by onlineViewModel.statusBanner.collectAsStateWithLifecycle()

    RoyalOverlayBackdrop(onDismiss = onClose) {
        RoyalPanel(
            modifier = Modifier
                .safeDrawingPadding()
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 18.dp)
                .widthIn(max = 540.dp)
        ) {
            RoyalDialogHeader(title = strings.devConsoleTitle)
            Spacer(Modifier.height(8.dp))

            if (!statusBanner.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = colors.emeraldDark,
                    border = BorderStroke(1.dp, colors.goldBright),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(statusBanner ?: "", color = WarmIvory, style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(8.dp))
                }
                Spacer(Modifier.height(8.dp))
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                DevTabChip(strings.devTabConfig, selectedTab == 0, { selectedTab = 0 }, Modifier.weight(1f), "dev_tab_config")
                DevTabChip(strings.devTabEvents, selectedTab == 1, { selectedTab = 1 }, Modifier.weight(1f), "dev_tab_events")
                DevTabChip(strings.devTabAccounts, selectedTab == 2, { selectedTab = 2 }, Modifier.weight(1f), "dev_tab_accounts")
            }

            Spacer(Modifier.height(10.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                when (selectedTab) {
                    0 -> DevGameConfigTab(
                        strings = strings,
                        remoteConfig = remoteConfig,
                        onSave = { cfg -> onlineViewModel.adminSaveConfig(cfg, strings.devSavedSuccess) }
                    )
                    1 -> DevEventsTab(
                        strings = strings,
                        eventsState = adminEventsState,
                        onSeedDefaults = { onlineViewModel.adminSeedEvents(strings.devSavedSuccess) },
                        onUpsertEvent = { evt -> onlineViewModel.adminUpsertEvent(evt, strings.devSavedSuccess) },
                        onDeleteEvent = { id -> onlineViewModel.adminDeleteEvent(id) }
                    )
                    else -> DevAccountsTab(
                        strings = strings,
                        usersState = adminUsersState,
                        onUpdateUser = { user, coins, level, status, gift ->
                            onlineViewModel.adminUpdatePlayer(user, coins, level, status, gift, strings.devSavedSuccess)
                        }
                    )
                }
            }

            Spacer(Modifier.height(12.dp))
            RoyalButton(
                text = strings.close,
                onClick = onClose,
                style = RoyalButtonStyle.CRIMSON_DESTRUCTIVE,
                testTag = "dev_console_close"
            )
        }
    }
}

@Composable
private fun DevGameConfigTab(
    strings: GameStrings,
    remoteConfig: GameConfig,
    onSave: (GameConfig) -> Unit
) {
    val colors = LocalRoyalColors.current
    var guestMax by remember(remoteConfig.guestMaxLevel) { mutableLongStateOf(remoteConfig.guestMaxLevel) }
    var coinMult by remember(remoteConfig.globalCoinMultiplier) { mutableLongStateOf(remoteConfig.globalCoinMultiplier) }
    var annAr by remember(remoteConfig.announcementAr) { mutableStateOf(remoteConfig.announcementAr) }
    var annEn by remember(remoteConfig.announcementEn) { mutableStateOf(remoteConfig.announcementEn) }
    var seasonAr by remember(remoteConfig.seasonTitleAr) { mutableStateOf(remoteConfig.seasonTitleAr) }
    var seasonEn by remember(remoteConfig.seasonTitleEn) { mutableStateOf(remoteConfig.seasonTitleEn) }
    var maintenance by remember(remoteConfig.maintenanceMode) { mutableStateOf(remoteConfig.maintenanceMode) }

    StepperConfigRow(
        label = strings.devGuestLimitLabel(guestMax.toInt()),
        onMinus = { if (guestMax > 1L) guestMax-- },
        onPlus = { if (guestMax < LevelCatalog.levels.size.toLong()) guestMax++ }
    )
    StepperConfigRow(
        label = strings.devCoinMultLabel(coinMult.toInt()),
        onMinus = { if (coinMult > 1L) coinMult-- },
        onPlus = { if (coinMult < 5L) coinMult++ }
    )

    OutlinedTextField(value = seasonAr, onValueChange = { if (it.length <= 80) seasonAr = it }, label = { Text(strings.devSeasonArHint) }, singleLine = true, colors = royalTextFieldColors(), modifier = Modifier.fillMaxWidth())
    OutlinedTextField(value = seasonEn, onValueChange = { if (it.length <= 80) seasonEn = it }, label = { Text(strings.devSeasonEnHint) }, singleLine = true, colors = royalTextFieldColors(), modifier = Modifier.fillMaxWidth())
    OutlinedTextField(value = annAr, onValueChange = { if (it.length <= 180) annAr = it }, label = { Text(strings.devAnnouncementArHint) }, colors = royalTextFieldColors(), modifier = Modifier.fillMaxWidth())
    OutlinedTextField(value = annEn, onValueChange = { if (it.length <= 180) annEn = it }, label = { Text(strings.devAnnouncementEnHint) }, colors = royalTextFieldColors(), modifier = Modifier.fillMaxWidth())

    Surface(shape = RoundedCornerShape(12.dp), color = RoyalNavy, border = BorderStroke(1.dp, colors.gold.copy(alpha = 0.45f))) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(strings.devMaintenanceLabel, color = WarmIvory, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
            Switch(
                checked = maintenance,
                onCheckedChange = { maintenance = it },
                colors = SwitchDefaults.colors(checkedTrackColor = colors.crimsonTop, uncheckedTrackColor = RoyalCobalt)
            )
        }
    }

    RoyalButton(
        text = strings.devSaveConfigButton,
        onClick = {
            onSave(
                remoteConfig.copy(
                    guestMaxLevel = guestMax,
                    globalCoinMultiplier = coinMult,
                    announcementAr = annAr,
                    announcementEn = annEn,
                    seasonTitleAr = seasonAr,
                    seasonTitleEn = seasonEn,
                    maintenanceMode = maintenance
                )
            )
        },
        style = RoyalButtonStyle.PRIMARY_EMERALD,
        icon = Icons.Rounded.Save,
        testTag = "dev_save_config_button"
    )
}

@Composable
private fun DevEventsTab(
    strings: GameStrings,
    eventsState: CloudUiState<List<LiveEvent>>,
    onSeedDefaults: () -> Unit,
    onUpsertEvent: (LiveEvent) -> Unit,
    onDeleteEvent: (String) -> Unit
) {
    val colors = LocalRoyalColors.current
    var category by remember { mutableStateOf(EventCategory.DAILY) }
    var goalKind by remember { mutableStateOf(EventGoalKind.WIN_LEVELS) }
    var rewardPu by remember { mutableStateOf(PowerUpType.ROYAL_HAMMER) }
    var titleAr by remember { mutableStateOf("") }
    var titleEn by remember { mutableStateOf("") }
    var descAr by remember { mutableStateOf("") }
    var descEn by remember { mutableStateOf("") }
    var targetCount by remember { mutableLongStateOf(5L) }
    var rewardCoins by remember { mutableLongStateOf(300L) }

    RoyalButton(
        text = strings.devSeedEventsButton,
        onClick = onSeedDefaults,
        style = RoyalButtonStyle.GOLD_REWARD,
        icon = Icons.Rounded.AutoAwesome,
        testTag = "dev_seed_events_button"
    )

    Surface(shape = RoundedCornerShape(14.dp), color = RoyalNavy, border = BorderStroke(1.2.dp, colors.gold.copy(alpha = 0.6f))) {
        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(strings.devAddEventTitle, color = colors.goldBright, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                EventCategory.entries.forEach { cat ->
                    val label = when (cat) {
                        EventCategory.DAILY -> strings.eventDailyLabel
                        EventCategory.WEEKLY -> strings.eventWeeklyLabel
                        EventCategory.SEASONAL -> strings.eventSeasonalLabel
                    }
                    DevTabChip(label, category == cat, { category = cat }, Modifier.weight(1f), "dev_evt_cat_${cat.name}")
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                EventGoalKind.entries.forEach { gk ->
                    val shortLabel = when (gk) {
                        EventGoalKind.WIN_LEVELS -> "Levels"
                        EventGoalKind.COLLECT_STARS -> "Stars"
                        EventGoalKind.CLEAR_NIGHTMARES -> "Nightmare"
                        EventGoalKind.MATCH_PIECES -> "Matches"
                    }
                    DevTabChip(shortLabel, goalKind == gk, { goalKind = gk }, Modifier.weight(1f), "dev_evt_goal_${gk.name}")
                }
            }
            OutlinedTextField(value = titleAr, onValueChange = { if (it.length <= 80) titleAr = it }, label = { Text(strings.devEventTitleArHint) }, singleLine = true, colors = royalTextFieldColors(), modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = titleEn, onValueChange = { if (it.length <= 80) titleEn = it }, label = { Text(strings.devEventTitleEnHint) }, singleLine = true, colors = royalTextFieldColors(), modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = descAr, onValueChange = { if (it.length <= 200) descAr = it }, label = { Text(strings.devEventDescArHint) }, singleLine = true, colors = royalTextFieldColors(), modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = descEn, onValueChange = { if (it.length <= 200) descEn = it }, label = { Text(strings.devEventDescEnHint) }, singleLine = true, colors = royalTextFieldColors(), modifier = Modifier.fillMaxWidth())
            StepperConfigRow("Target: $targetCount", { if (targetCount > 1L) targetCount-- }, { targetCount += 5L })
            StepperConfigRow("Coins: +$rewardCoins", { if (rewardCoins >= 50L) rewardCoins -= 50L }, { rewardCoins += 100L })

            RoyalButton(
                text = strings.devPublishEventButton,
                onClick = {
                    val safeAr = titleAr.trim().ifBlank { titleEn.trim() }
                    val safeEn = titleEn.trim().ifBlank { titleAr.trim() }
                    if (safeAr.length >= 2 && safeEn.length >= 2) {
                        onUpsertEvent(
                            LiveEvent(
                                titleAr = safeAr,
                                titleEn = safeEn,
                                descriptionAr = descAr.trim(),
                                descriptionEn = descEn.trim(),
                                category = category.name,
                                goalKind = goalKind.name,
                                targetCount = targetCount,
                                rewardCoins = rewardCoins,
                                rewardPowerUp = rewardPu.name,
                                activeFlag = true,
                                scheduleLabel = category.name
                            )
                        )
                        titleAr = ""; titleEn = ""; descAr = ""; descEn = ""
                    }
                },
                style = RoyalButtonStyle.PRIMARY_EMERALD,
                icon = Icons.Rounded.Add,
                enabled = titleAr.trim().length >= 2 || titleEn.trim().length >= 2,
                testTag = "dev_publish_event_button"
            )
        }
    }

    if (eventsState is CloudUiState.Success) {
        eventsState.data.forEach { evt ->
            Surface(shape = RoundedCornerShape(12.dp), color = RoyalCobalt, border = BorderStroke(1.dp, colors.gold.copy(alpha = 0.5f))) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${evt.titleAr} / ${evt.titleEn}", color = WarmIvory, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text("${evt.category} • ${evt.goalKind} (${evt.targetCount}) • +${evt.rewardCoins}", color = colors.goldBright, style = MaterialTheme.typography.labelSmall)
                    }
                    Switch(
                        checked = evt.activeFlag,
                        onCheckedChange = { active -> onUpsertEvent(evt.copy(activeFlag = active)) },
                        colors = SwitchDefaults.colors(checkedTrackColor = colors.emerald, uncheckedTrackColor = RoyalNavy)
                    )
                    IconButton(onClick = { onDeleteEvent(evt.id) }) {
                        Icon(Icons.Rounded.Delete, contentDescription = "Delete", tint = colors.crimsonTop)
                    }
                }
            }
        }
    }
}

@Composable
private fun DevAccountsTab(
    strings: GameStrings,
    usersState: CloudUiState<List<CloudUserProfile>>,
    onUpdateUser: (CloudUserProfile, Long, Long, AccountStatus, Int) -> Unit
) {
    val colors = LocalRoyalColors.current
    var search by remember { mutableStateOf("") }

    OutlinedTextField(
        value = search,
        onValueChange = { search = it },
        label = { Text("Search UID / Name") },
        singleLine = true,
        colors = royalTextFieldColors(),
        modifier = Modifier.fillMaxWidth()
    )

    when (usersState) {
        is CloudUiState.Loading -> CenteredCloudLoader(strings.loadingLabel)
        is CloudUiState.Error -> CloudErrorBanner(usersState.message)
        is CloudUiState.Success -> {
            val filtered = usersState.data.filter { u ->
                search.isBlank() ||
                    u.displayName.contains(search, ignoreCase = true) ||
                    u.userId.contains(search, ignoreCase = true)
            }
            filtered.forEach { user ->
                val curStatus = AccountStatus.safeParse(user.accountStatus)
                Surface(shape = RoundedCornerShape(14.dp), color = RoyalNavy, border = BorderStroke(1.2.dp, colors.gold.copy(alpha = 0.6f))) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(user.displayName.ifBlank { user.userId.take(10) }, color = WarmIvory, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text("Lv ${user.highestUnlockedLevel} • ★${user.totalStars} • ${user.coins}c", color = colors.goldBright, style = MaterialTheme.typography.labelMedium)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            RoyalButton(
                                text = strings.devGiftPlayerButton,
                                onClick = { onUpdateUser(user, user.coins + 500L, user.highestUnlockedLevel, curStatus, 1) },
                                style = RoyalButtonStyle.GOLD_REWARD,
                                modifier = Modifier.weight(1f),
                                testTag = "dev_gift_${user.userId}"
                            )
                            RoyalButton(
                                text = strings.devUnlockMaxButton,
                                onClick = { onUpdateUser(user, user.coins, LevelCatalog.levels.size.toLong(), curStatus, 0) },
                                style = RoyalButtonStyle.SECONDARY_SAPPHIRE,
                                modifier = Modifier.weight(1f),
                                testTag = "dev_unlock_${user.userId}"
                            )
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            AccountStatus.entries.forEach { st ->
                                DevTabChip(
                                    label = st.name,
                                    selected = curStatus == st,
                                    onClick = { onUpdateUser(user, user.coins, user.highestUnlockedLevel, st, 0) },
                                    modifier = Modifier.weight(1f),
                                    testTag = "dev_status_${user.userId}_${st.name}"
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
private fun StepperConfigRow(label: String, onMinus: () -> Unit, onPlus: () -> Unit) {
    val colors = LocalRoyalColors.current
    Surface(shape = RoundedCornerShape(12.dp), color = RoyalNavy, border = BorderStroke(1.dp, colors.gold.copy(alpha = 0.45f))) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, color = WarmIvory, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(onClick = onMinus, shape = RoundedCornerShape(10.dp), color = RoyalCobalt, modifier = Modifier.size(48.dp).testTag("stepper_minus")) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                        Text("-", color = WarmIvory, fontWeight = FontWeight.Bold)
                    }
                }
                Surface(onClick = onPlus, shape = RoundedCornerShape(10.dp), color = colors.emeraldDark, modifier = Modifier.size(48.dp).testTag("stepper_plus")) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                        Text("+", color = WarmIvory, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun DevTabChip(label: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier, testTag: String) {
    val colors = LocalRoyalColors.current
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = if (selected) colors.emeraldDark else RoyalCobalt,
        border = BorderStroke(1.2.dp, if (selected) colors.goldBright else colors.gold.copy(alpha = 0.45f)),
        modifier = modifier.testTag(testTag)
    ) {
        Text(
            text = label,
            color = WarmIvory,
            style = MaterialTheme.typography.labelSmall,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp)
        )
    }
}
