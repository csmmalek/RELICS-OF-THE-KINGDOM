package com.example.relics.ui.dialogs

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.relics.model.AccountStatus
import com.example.relics.model.CloudUiState
import com.example.relics.model.GameConfig
import com.example.relics.model.LiveEvent
import com.example.relics.model.RemoteLevelSpec
import com.example.relics.model.RemoteLiveContentPayload
import com.example.relics.model.RemoteObstaclePreset
import com.example.relics.ui.components.RoyalButton
import com.example.relics.ui.components.RoyalButtonTone
import com.example.relics.ui.components.RoyalDialogHeader
import com.example.relics.ui.components.RoyalPanel
import com.example.relics.ui.screens.royalTextFieldColors
import com.example.relics.ui.theme.RoyalColors
import com.example.relics.viewmodel.GameViewModel

@Composable
fun DeveloperConsoleDialog(vm: GameViewModel) {
    val strings by vm.strings.collectAsStateWithLifecycle()
    val remoteConfig by vm.remoteConfig.collectAsStateWithLifecycle()
    val adminEventsState by vm.adminEventsState.collectAsStateWithLifecycle()
    val adminUsersState by vm.adminUsersState.collectAsStateWithLifecycle()
    val otaState by vm.otaState.collectAsStateWithLifecycle()
    val otaPayload by vm.otaPayload.collectAsStateWithLifecycle()
    val isDeveloper by vm.isDeveloper.collectAsStateWithLifecycle()

    if (!isDeveloper) return

    var tabIdx by rememberSaveable { mutableIntStateOf(0) }

    Dialog(onDismissRequest = { vm.closeDevConsole() }) {
        RoyalPanel(
            borderColor = RoyalColors.Amethyst,
            modifier = Modifier.imePadding()
        ) {
            RoyalDialogHeader(
                title = strings.devConsoleTitle,
                onClose = { vm.closeDevConsole() },
                closeContentDescription = strings.close,
                icon = Icons.Filled.AdminPanelSettings,
                accentColor = RoyalColors.Amethyst,
                closeTestTag = "dev_close_button"
            )
            Spacer(Modifier.height(8.dp))

            TabRow(
                selectedTabIndex = tabIdx,
                containerColor = RoyalColors.NavyCard,
                contentColor = RoyalColors.Gold
            ) {
                listOf(
                    strings.devTabConfig,
                    strings.devTabEvents,
                    strings.devTabAccounts,
                    strings.devTabGithubOta
                ).forEachIndexed { idx, title ->
                    Tab(
                        selected = tabIdx == idx,
                        onClick = { vm.playUiClick(); tabIdx = idx },
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp).testTag("dev_tab_$idx"),
                        text = {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    )
                }
            }
            Spacer(Modifier.height(10.dp))

            when (tabIdx) {
                0 -> DevConfigTab(remoteConfig = remoteConfig, strings = strings, onSave = { vm.adminSaveConfig(it) })
                1 -> DevEventsTab(
                    eventsState = adminEventsState,
                    strings = strings,
                    onSeed = { vm.adminSeedDefaultEvents() },
                    onPublish = { vm.adminUpsertEvent(it) },
                    onDelete = { vm.adminDeleteEvent(it) }
                )
                2 -> DevAccountsTab(
                    usersState = adminUsersState,
                    strings = strings,
                    onGift = { u ->
                        vm.adminUpdatePlayerAccount(u, u.coins + 500, u.highestUnlockedLevel, AccountStatus.safeParse(u.accountStatus), powerUpGift = 1)
                    },
                    onUnlock200 = { u ->
                        vm.adminUpdatePlayerAccount(u, u.coins, 200, AccountStatus.safeParse(u.accountStatus), powerUpGift = 0)
                    },
                    onToggleStatus = { u ->
                        val next = when (AccountStatus.safeParse(u.accountStatus)) {
                            AccountStatus.ACTIVE -> AccountStatus.VIP
                            AccountStatus.VIP -> AccountStatus.SUSPENDED
                            AccountStatus.SUSPENDED -> AccountStatus.ACTIVE
                        }
                        vm.adminUpdatePlayerAccount(u, u.coins, u.highestUnlockedLevel, next, powerUpGift = 0)
                    }
                )
                else -> DevGithubOtaTab(
                    currentUrl = otaState.feedUrl,
                    currentPayload = otaPayload ?: RemoteLiveContentPayload(),
                    strings = strings,
                    onSaveUrlAndSync = { url -> vm.setAndSyncOtaFeedUrl(url) },
                    onUpdatePayload = { vm.updateDraftOtaPayload(it) },
                    exportJson = { vm.exportOtaJsonString(it) },
                    onCopied = { vm.setOnlineBanner(strings.devCopiedJsonNotice) }
                )
            }
        }
    }
}

@Composable
private fun DevConfigTab(
    remoteConfig: GameConfig,
    strings: com.example.relics.i18n.GameStrings,
    onSave: (GameConfig) -> Unit
) {
    var guestMax by remember(remoteConfig) { mutableIntStateOf(remoteConfig.guestMaxLevel) }
    var coinMult by remember(remoteConfig) { mutableIntStateOf(remoteConfig.globalCoinMultiplier) }
    var annAr by remember(remoteConfig) { mutableStateOf(remoteConfig.announcementAr) }
    var annEn by remember(remoteConfig) { mutableStateOf(remoteConfig.announcementEn) }
    var seasonAr by remember(remoteConfig) { mutableStateOf(remoteConfig.seasonTitleAr) }
    var seasonEn by remember(remoteConfig) { mutableStateOf(remoteConfig.seasonTitleEn) }
    var maint by remember(remoteConfig) { mutableStateOf(remoteConfig.maintenanceMode) }

    Column(
        modifier = Modifier.fillMaxWidth().height(380.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(strings.devGuestLimitLabel(guestMax), style = MaterialTheme.typography.labelLarge, color = RoyalColors.Cream)
        Slider(
            value = guestMax.toFloat(),
            onValueChange = { guestMax = it.toInt().coerceIn(1, 200) },
            valueRange = 1f..30f,
            colors = SliderDefaults.colors(thumbColor = RoyalColors.Gold, activeTrackColor = RoyalColors.Gold)
        )
        Text(strings.devCoinMultLabel(coinMult), style = MaterialTheme.typography.labelLarge, color = RoyalColors.GoldBright)
        Slider(
            value = coinMult.toFloat(),
            onValueChange = { coinMult = it.toInt().coerceIn(1, 5) },
            valueRange = 1f..5f,
            steps = 3,
            colors = SliderDefaults.colors(thumbColor = RoyalColors.Gold, activeTrackColor = RoyalColors.Gold)
        )
        OutlinedTextField(value = annAr, onValueChange = { annAr = it }, label = { Text(strings.devAnnouncementArHint) }, modifier = Modifier.fillMaxWidth(), colors = royalTextFieldColors())
        OutlinedTextField(value = annEn, onValueChange = { annEn = it }, label = { Text(strings.devAnnouncementEnHint) }, modifier = Modifier.fillMaxWidth(), colors = royalTextFieldColors())
        OutlinedTextField(value = seasonAr, onValueChange = { seasonAr = it }, label = { Text(strings.devSeasonArHint) }, modifier = Modifier.fillMaxWidth(), colors = royalTextFieldColors())
        OutlinedTextField(value = seasonEn, onValueChange = { seasonEn = it }, label = { Text(strings.devSeasonEnHint) }, modifier = Modifier.fillMaxWidth(), colors = royalTextFieldColors())

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(strings.devMaintenanceLabel, style = MaterialTheme.typography.bodyMedium, color = RoyalColors.Cream)
            Switch(
                checked = maint,
                onCheckedChange = { maint = it },
                colors = SwitchDefaults.colors(checkedThumbColor = RoyalColors.NavyDeep, checkedTrackColor = RoyalColors.Crimson)
            )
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
                        maintenanceMode = maint
                    )
                )
            },
            modifier = Modifier.fillMaxWidth(),
            tone = RoyalButtonTone.EMERALD,
            icon = Icons.Filled.Save,
            testTag = "dev_save_config_button"
        )
    }
}

@Composable
private fun DevEventsTab(
    eventsState: CloudUiState<List<LiveEvent>>,
    strings: com.example.relics.i18n.GameStrings,
    onSeed: () -> Unit,
    onPublish: (LiveEvent) -> Unit,
    onDelete: (String) -> Unit
) {
    var titleAr by remember { mutableStateOf("") }
    var titleEn by remember { mutableStateOf("") }
    var descAr by remember { mutableStateOf("") }
    var descEn by remember { mutableStateOf("") }
    val list = (eventsState as? CloudUiState.Success)?.data.orEmpty()

    LazyColumn(
        modifier = Modifier.fillMaxWidth().height(380.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            RoyalButton(
                text = strings.devSeedEventsButton,
                onClick = onSeed,
                modifier = Modifier.fillMaxWidth(),
                tone = RoyalButtonTone.GOLD,
                testTag = "dev_seed_events_button"
            )
        }
        item {
            RoyalPanel(containerColor = RoyalColors.NavyCard, contentPadding = PaddingValues(10.dp)) {
                Text(strings.devAddEventTitle, style = MaterialTheme.typography.titleMedium, color = RoyalColors.Cyan)
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(value = titleAr, onValueChange = { titleAr = it }, label = { Text(strings.devEventTitleArHint) }, singleLine = true, modifier = Modifier.fillMaxWidth(), colors = royalTextFieldColors())
                OutlinedTextField(value = titleEn, onValueChange = { titleEn = it }, label = { Text(strings.devEventTitleEnHint) }, singleLine = true, modifier = Modifier.fillMaxWidth(), colors = royalTextFieldColors())
                OutlinedTextField(value = descAr, onValueChange = { descAr = it }, label = { Text(strings.devEventDescArHint) }, singleLine = true, modifier = Modifier.fillMaxWidth(), colors = royalTextFieldColors())
                OutlinedTextField(value = descEn, onValueChange = { descEn = it }, label = { Text(strings.devEventDescEnHint) }, singleLine = true, modifier = Modifier.fillMaxWidth(), colors = royalTextFieldColors())
                Spacer(Modifier.height(6.dp))
                RoyalButton(
                    text = strings.devPublishEventButton,
                    onClick = {
                        if (titleAr.trim().length >= 2 && titleEn.trim().length >= 2) {
                            onPublish(
                                LiveEvent(
                                    titleAr = titleAr.trim(),
                                    titleEn = titleEn.trim(),
                                    descriptionAr = descAr.trim(),
                                    descriptionEn = descEn.trim(),
                                    category = "DAILY",
                                    goalKind = "WIN_LEVELS",
                                    targetCount = 3,
                                    rewardCoins = 250,
                                    rewardPowerUp = "ROYAL_HAMMER",
                                    activeFlag = true
                                )
                            )
                            titleAr = ""; titleEn = ""; descAr = ""; descEn = ""
                        }
                    },
                    enabled = titleAr.trim().length >= 2 && titleEn.trim().length >= 2,
                    modifier = Modifier.fillMaxWidth(),
                    tone = RoyalButtonTone.EMERALD,
                    testTag = "dev_publish_event_button"
                )
            }
        }
        items(list, key = { it.id }) { ev ->
            Surface(shape = RoundedCornerShape(12.dp), color = RoyalColors.NavyCard, border = BorderStroke(1.dp, RoyalColors.Gold.copy(alpha = 0.3f))) {
                Row(modifier = Modifier.fillMaxWidth().padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(ev.titleEn, style = MaterialTheme.typography.titleMedium, color = RoyalColors.Cream)
                        Text("${ev.category} • +${ev.rewardCoins} coins", style = MaterialTheme.typography.labelSmall, color = RoyalColors.GoldBright)
                    }
                    IconButton(onClick = { onDelete(ev.id) }, modifier = Modifier.defaultMinSize(48.dp, 48.dp)) {
                        Icon(Icons.Filled.Delete, contentDescription = "Delete", tint = RoyalColors.Crimson)
                    }
                }
            }
        }
    }
}

@Composable
private fun DevAccountsTab(
    usersState: CloudUiState<List<com.example.relics.model.CloudUserProfile>>,
    strings: com.example.relics.i18n.GameStrings,
    onGift: (com.example.relics.model.CloudUserProfile) -> Unit,
    onUnlock200: (com.example.relics.model.CloudUserProfile) -> Unit,
    onToggleStatus: (com.example.relics.model.CloudUserProfile) -> Unit
) {
    val users = (usersState as? CloudUiState.Success)?.data.orEmpty()
    LazyColumn(
        modifier = Modifier.fillMaxWidth().height(380.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(users, key = { it.userId }) { u ->
            RoyalPanel(containerColor = RoyalColors.NavyCard, contentPadding = PaddingValues(10.dp)) {
                Text("${u.displayName} (${u.accountStatus})", style = MaterialTheme.typography.titleMedium, color = RoyalColors.Cream)
                Text("Lv.${u.highestUnlockedLevel} • ★ ${u.totalStars} • ${u.coins} ${strings.coinsLabel}", style = MaterialTheme.typography.labelSmall, color = RoyalColors.Gold)
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    RoyalButton(
                        text = strings.devGiftPlayerButton,
                        onClick = { onGift(u) },
                        modifier = Modifier.weight(1f),
                        tone = RoyalButtonTone.GOLD,
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
                        testTag = "dev_gift_${u.userId}"
                    )
                    RoyalButton(
                        text = strings.devUnlockMaxButton,
                        onClick = { onUnlock200(u) },
                        modifier = Modifier.weight(1f),
                        tone = RoyalButtonTone.CYAN,
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
                        testTag = "dev_unlock_${u.userId}"
                    )
                    RoyalButton(
                        text = u.accountStatus,
                        onClick = { onToggleStatus(u) },
                        tone = RoyalButtonTone.NAVY,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                        testTag = "dev_status_${u.userId}"
                    )
                }
            }
        }
    }
}

@Composable
private fun DevGithubOtaTab(
    currentUrl: String,
    currentPayload: RemoteLiveContentPayload,
    strings: com.example.relics.i18n.GameStrings,
    onSaveUrlAndSync: (String) -> Unit,
    onUpdatePayload: (RemoteLiveContentPayload) -> Unit,
    exportJson: (RemoteLiveContentPayload) -> String,
    onCopied: () -> Unit
) {
    val context = LocalContext.current
    var feedUrl by remember(currentUrl) { mutableStateOf(currentUrl) }
    var newStageNum by remember { mutableStateOf(((currentPayload.levels.maxOfOrNull { it.number } ?: 200) + 1).toString()) }
    var newStageNameEn by remember { mutableStateOf("") }
    var newStageNameAr by remember { mutableStateOf("") }

    Column(
        modifier = Modifier.fillMaxWidth().height(380.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(strings.devOtaGuideText, style = MaterialTheme.typography.bodyMedium, color = RoyalColors.CreamMuted)
        OutlinedTextField(
            value = feedUrl,
            onValueChange = { feedUrl = it },
            label = { Text(strings.devOtaUrlLabel) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            colors = royalTextFieldColors()
        )
        RoyalButton(
            text = strings.devSaveAndSyncOta,
            onClick = { onSaveUrlAndSync(feedUrl) },
            modifier = Modifier.fillMaxWidth(),
            tone = RoyalButtonTone.CYAN,
            icon = Icons.Filled.CloudSync,
            testTag = "dev_ota_sync_button"
        )

        RoyalPanel(containerColor = RoyalColors.NavyCard, contentPadding = PaddingValues(10.dp)) {
            Text(strings.devAddStageTitle, style = MaterialTheme.typography.titleMedium, color = RoyalColors.GoldBright)
            Spacer(Modifier.height(6.dp))
            OutlinedTextField(value = newStageNum, onValueChange = { newStageNum = it }, label = { Text("Level #") }, singleLine = true, modifier = Modifier.fillMaxWidth(), colors = royalTextFieldColors())
            OutlinedTextField(value = newStageNameAr, onValueChange = { newStageNameAr = it }, label = { Text("Name (AR)") }, singleLine = true, modifier = Modifier.fillMaxWidth(), colors = royalTextFieldColors())
            OutlinedTextField(value = newStageNameEn, onValueChange = { newStageNameEn = it }, label = { Text("Name (EN)") }, singleLine = true, modifier = Modifier.fillMaxWidth(), colors = royalTextFieldColors())
            Spacer(Modifier.height(6.dp))
            RoyalButton(
                text = strings.devAddStageTitle,
                onClick = {
                    val lvNum = newStageNum.toIntOrNull()?.coerceIn(1, 1000) ?: return@RoyalButton
                    val spec = RemoteLevelSpec(
                        number = lvNum,
                        chapter = if (lvNum > 200) 11 else (lvNum - 1) / 20 + 1,
                        nameAr = newStageNameAr.ifBlank { "مرحلة إضافية $lvNum" },
                        nameEn = newStageNameEn.ifBlank { "Bonus Stage $lvNum" },
                        obstaclePreset = RemoteObstaclePreset.ICE_AND_LOCKS,
                        obstacleCount = 12,
                        coinReward = 650
                    )
                    val nextPayload = currentPayload.copy(
                        contentRevision = currentPayload.contentRevision + 1,
                        levels = (currentPayload.levels.filter { it.number != lvNum } + spec).sortedBy { it.number }
                    )
                    onUpdatePayload(nextPayload)
                    newStageNum = (lvNum + 1).toString()
                    newStageNameAr = ""
                    newStageNameEn = ""
                },
                modifier = Modifier.fillMaxWidth(),
                tone = RoyalButtonTone.GOLD,
                testTag = "dev_ota_add_stage_button"
            )
        }

        RoyalButton(
            text = strings.devCopyJsonButton,
            onClick = {
                val jsonText = exportJson(currentPayload)
                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                cm.setPrimaryClip(ClipData.newPlainText("live-content.json", jsonText))
                onCopied()
            },
            modifier = Modifier.fillMaxWidth(),
            tone = RoyalButtonTone.EMERALD,
            icon = Icons.Filled.ContentCopy,
            testTag = "dev_ota_copy_json_button"
        )
    }
}
