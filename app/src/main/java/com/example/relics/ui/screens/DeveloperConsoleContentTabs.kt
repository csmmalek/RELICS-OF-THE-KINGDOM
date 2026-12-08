package com.example.relics.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FileOpen
import androidx.compose.material.icons.filled.FolderZip
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RestorePage
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SystemUpdateAlt
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.BuildConfig
import com.example.relics.data.LevelCatalog
import com.example.relics.firebase.AuthHelper
import com.example.relics.i18n.GameStrings
import com.example.relics.model.CloudUiState
import com.example.relics.model.GameConfig
import com.example.relics.model.LiveEvent
import com.example.relics.model.RemoteLevelSpec
import com.example.relics.model.RemoteLiveContentPayload
import com.example.relics.model.RemoteObstaclePreset
import com.example.relics.model.StagedInternalUpdate
import com.example.relics.storage.LevelValidator
import com.example.relics.ui.components.LevelEditorView
import com.example.relics.ui.components.LevelPackImporterView
import com.example.relics.ui.components.RoyalButton
import com.example.relics.ui.components.RoyalButtonTone
import com.example.relics.ui.components.RoyalPanel
import com.example.relics.ui.theme.RoyalColors
import com.example.relics.viewmodel.GameViewModel

private val PurplePanelBorder = RoyalColors.Gold.copy(alpha = 0.82f)
private val PurpleCardContainer = RoyalColors.NavyCard
private val PurpleDeepCard = RoyalColors.NavyDeep

@Composable
fun StudioStagesAndGithubTab(
    vm: GameViewModel,
    isAr: Boolean
) {
    val strings by vm.strings.collectAsStateWithLifecycle()
    val overlaySnapshot by vm.levelOverlaySnapshot.collectAsStateWithLifecycle()
    val otaState by vm.otaState.collectAsStateWithLifecycle()
    val otaPayload by vm.otaPayload.collectAsStateWithLifecycle()
    val stagedInternalUpdate by vm.stagedInternalUpdate.collectAsStateWithLifecycle()
    val internalUpdateMessage by vm.internalUpdateMessage.collectAsStateWithLifecycle()
    val stagedLevelPack by vm.stagedLevelPack.collectAsStateWithLifecycle()
    val adminGithubPat by vm.adminGithubPat.collectAsStateWithLifecycle()
    val githubConfig by vm.githubPublishConfig.collectAsStateWithLifecycle()
    val isPublishingToGithub by vm.isPublishingToGithub.collectAsStateWithLifecycle()
    val githubPublishStatus by vm.githubPublishStatus.collectAsStateWithLifecycle()

    // Sub-tabs inside Stages & GitHub: 0=GitHub Direct OTA, 1=Levels Browser, 2=Level Editor, 3=ZIP Importer, 4=Internal Update
    var subMode by rememberSaveable { mutableIntStateOf(0) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        listOf(
            0 to (if (isAr) "رفع GitHub المباشر" else "GitHub Direct OTA"),
            1 to (if (isAr) "المراحل (${LevelCatalog.levelCatalog.size})" else "Stages (${LevelCatalog.levelCatalog.size})"),
            2 to (if (isAr) "محرر المراحل" else "Level Editor"),
            3 to (if (isAr) "استيراد ZIP" else "Import ZIP"),
            4 to (if (isAr) "ملف تحديث داخلي" else "Internal File")
        ).forEach { (id, label) ->
            FilterChip(
                selected = subMode == id,
                onClick = { subMode = id },
                label = { Text(label) },
                modifier = Modifier.defaultMinSize(minHeight = 46.dp).testTag("studio_stages_sub_$id"),
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = RoyalColors.Gold,
                    selectedLabelColor = RoyalColors.NavyDeep,
                    containerColor = PurpleCardContainer,
                    labelColor = RoyalColors.Cream
                )
            )
        }
    }

    when (subMode) {
        0 -> {
            // Direct GitHub Contents API Publisher (zero hardcoded tokens; PAT saved privately on device)
            var owner by remember(githubConfig) { mutableStateOf(githubConfig.owner) }
            var repo by remember(githubConfig) { mutableStateOf(githubConfig.repo) }
            var branch by remember(githubConfig) { mutableStateOf(githubConfig.branch) }
            var path by remember(githubConfig) { mutableStateOf(githubConfig.path) }
            var patDraft by remember(adminGithubPat) { mutableStateOf(adminGithubPat) }
            var commitMsg by remember { mutableStateOf("") }

            RoyalPanel(
                borderColor = RoyalColors.GoldBright,
                containerColor = PurpleCardContainer
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.CloudUpload, contentDescription = null, tint = RoyalColors.GoldBright)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = strings.devPublishGithubButton,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = RoyalColors.GoldBright
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = if (isAr) {
                        "ارفع المراحل الجديدة والمنشورة إلى GitHub مباشرة لتصل للاعبين تلقائياً دون إعادة تحميل اللعبة."
                    } else {
                        "Push edited & custom stages straight to your GitHub live-content.json so players sync automatically."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = RoyalColors.CreamMuted
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = owner,
                        onValueChange = { owner = it.trim() },
                        label = { Text("Owner") },
                        singleLine = true,
                        colors = royalTextFieldColors(),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = repo,
                        onValueChange = { repo = it.trim() },
                        label = { Text("Repository") },
                        singleLine = true,
                        colors = royalTextFieldColors(),
                        modifier = Modifier.weight(1.3f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = branch,
                        onValueChange = { branch = it.trim() },
                        label = { Text("Branch") },
                        singleLine = true,
                        colors = royalTextFieldColors(),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = path,
                        onValueChange = { path = it.trim() },
                        label = { Text("JSON Path") },
                        singleLine = true,
                        colors = royalTextFieldColors(),
                        modifier = Modifier.weight(1.6f)
                    )
                }
                OutlinedTextField(
                    value = patDraft,
                    onValueChange = { patDraft = it.trim() },
                    label = { Text(strings.devGithubPatLabel) },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    colors = royalTextFieldColors(),
                    modifier = Modifier.fillMaxWidth().testTag("studio_github_pat_input")
                )
                OutlinedTextField(
                    value = commitMsg,
                    onValueChange = { commitMsg = it },
                    label = { Text(if (isAr) "رسالة التحديث (اختياري)" else "Commit Message (Optional)") },
                    singleLine = true,
                    colors = royalTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    RoyalButton(
                        text = if (isAr) "حفظ الإعداد" else "Save Config",
                        onClick = {
                            vm.saveAdminGithubSettings(
                                pat = patDraft,
                                config = githubConfig.copy(
                                    owner = owner.ifBlank { githubConfig.owner },
                                    repo = repo.ifBlank { githubConfig.repo },
                                    branch = branch.ifBlank { githubConfig.branch },
                                    path = path.ifBlank { githubConfig.path }
                                )
                            )
                        },
                        modifier = Modifier.weight(0.9f),
                        tone = RoyalButtonTone.CYAN,
                        icon = Icons.Filled.Save,
                        testTag = "studio_github_save_cfg"
                    )
                    RoyalButton(
                        text = if (isPublishingToGithub) "..." else strings.devPublishGithubButton,
                        onClick = {
                            vm.saveAdminGithubSettings(
                                pat = patDraft,
                                config = githubConfig.copy(
                                    owner = owner.ifBlank { githubConfig.owner },
                                    repo = repo.ifBlank { githubConfig.repo },
                                    branch = branch.ifBlank { githubConfig.branch },
                                    path = path.ifBlank { githubConfig.path }
                                )
                            )
                            vm.publishCurrentOtaToGithub(patOverride = patDraft, commitMessage = commitMsg)
                        },
                        enabled = !isPublishingToGithub && patDraft.isNotBlank(),
                        modifier = Modifier.weight(1.4f),
                        tone = RoyalButtonTone.EMERALD,
                        icon = Icons.Filled.CloudUpload,
                        testTag = "studio_github_publish_btn"
                    )
                }
                if (isPublishingToGithub) {
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), color = RoyalColors.GoldBright, strokeWidth = 2.dp)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (isAr) "جاري الرفع إلى GitHub..." else "Pushing to GitHub...",
                            style = MaterialTheme.typography.labelMedium,
                            color = RoyalColors.GoldBright
                        )
                    }
                }
                if (!githubPublishStatus.isNullOrBlank()) {
                    Spacer(Modifier.height(8.dp))
                    val ok = githubPublishStatus?.contains("Published", ignoreCase = true) == true ||
                        githubPublishStatus?.contains("نجح", ignoreCase = true) == true
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (ok) RoyalColors.EmeraldDeep else RoyalColors.CrimsonDeep,
                        border = BorderStroke(1.dp, if (ok) RoyalColors.Emerald else RoyalColors.Crimson),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = githubPublishStatus.orEmpty(),
                            style = MaterialTheme.typography.labelMedium,
                            color = RoyalColors.Cream,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            }

            StudioGithubOtaPanel(
                currentUrl = otaState.feedUrl,
                currentPayload = otaPayload ?: RemoteLiveContentPayload(),
                strings = strings,
                onSaveUrlAndSync = { vm.setAndSyncOtaFeedUrl(it) },
                onUpdatePayload = { vm.updateDraftOtaPayload(it) },
                exportJson = { vm.exportOtaJsonString(it) },
                onCopied = { vm.setOnlineBanner(strings.devCopiedJsonNotice) }
            )
        }

        1 -> {
            // Levels Browser
            var searchQuery by remember { mutableStateOf("") }
            val customNums = overlaySnapshot.customLevels.map { it.number }.toSet()
            val filtered = remember(searchQuery, overlaySnapshot.customLevels) {
                LevelCatalog.levelCatalog.filter { lvl ->
                    val q = searchQuery.trim()
                    q.isEmpty() || lvl.number.toString().contains(q) || strings.levelName(lvl.number).contains(q, ignoreCase = true)
                }.take(80)
            }

            RoyalPanel(
                borderColor = RoyalColors.Gold.copy(alpha = 0.65f),
                containerColor = PurpleCardContainer
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.GridOn, contentDescription = null, tint = RoyalColors.GoldBright)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "${if (isAr) "متصفح المراحل" else "Levels Browser"} (${LevelCatalog.levelCatalog.size})",
                            style = MaterialTheme.typography.titleMedium,
                            color = RoyalColors.GoldBright
                        )
                    }
                    RoyalButton(
                        text = if (isAr) "مرحلة جديدة" else "Create New",
                        onClick = { vm.openLevelInEditor(null); subMode = 2 },
                        tone = RoyalButtonTone.GOLD,
                        icon = Icons.Filled.Add,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        testTag = "levels_create_new_button"
                    )
                }
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    label = { Text(if (isAr) "بحث برقم أو اسم المرحلة" else "Search level # or name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("levels_search_input"),
                    colors = royalTextFieldColors()
                )
                Spacer(Modifier.height(8.dp))
                filtered.forEach { lvl ->
                    val isCustom = lvl.number in customNums
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = PurpleDeepCard,
                        border = BorderStroke(1.dp, (if (isCustom) RoyalColors.Cyan else RoyalColors.Gold).copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "#${lvl.number} • ${strings.levelName(lvl.number)}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = RoyalColors.Cream
                                )
                                Text(
                                    text = "${lvl.rows}×${lvl.cols} • ${lvl.moves} moves${if (isCustom) " • Custom" else ""}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isCustom) RoyalColors.Cyan else RoyalColors.CreamMuted
                                )
                            }
                            IconButton(
                                onClick = {
                                    vm.openLevelInEditor(lvl.number)
                                    subMode = 2
                                },
                                modifier = Modifier.size(48.dp).testTag("levels_edit_${lvl.number}")
                            ) {
                                Icon(Icons.Filled.Edit, contentDescription = "Edit", tint = RoyalColors.Gold)
                            }
                            IconButton(
                                onClick = {
                                    val spec = LevelValidator.fromLevelDefinition(lvl)
                                    vm.playtestEditorLevel(spec)
                                },
                                modifier = Modifier.size(48.dp).testTag("levels_playtest_${lvl.number}")
                            ) {
                                Icon(Icons.Filled.PlayArrow, contentDescription = "Test", tint = RoyalColors.Emerald)
                            }
                            if (isCustom) {
                                IconButton(
                                    onClick = { vm.deleteCustomLevel(lvl.number) },
                                    modifier = Modifier.size(48.dp).testTag("levels_delete_${lvl.number}")
                                ) {
                                    Icon(Icons.Filled.Delete, contentDescription = "Delete", tint = RoyalColors.Crimson)
                                }
                            }
                        }
                    }
                }
            }
        }

        2 -> LevelEditorView(vm = vm)

        3 -> LevelPackImporterView(vm = vm, onNavigateToEditor = { subMode = 2 })

        else -> StudioInternalUpdatePanel(
            isAr = isAr,
            strings = strings,
            stagedUpdate = stagedInternalUpdate,
            statusMessage = internalUpdateMessage,
            hasStagedZipPack = stagedLevelPack != null,
            onStageFile = { stream, name, size -> vm.stageInternalUpdateFile(stream, name, size) },
            onApplyStaged = { merge -> vm.applyStagedInternalUpdate(merge) },
            onClearStaged = { vm.clearStagedInternalUpdate() },
            onOpenZipTab = { subMode = 3 },
            exportMergedJson = { vm.exportMergedOtaJsonString() },
            buildAiPrompt = { vm.getAiUpdatePromptTemplate() },
            onExportResult = { msg -> vm.setOnlineBanner(msg) }
        )
    }
}

@Composable
fun StudioEventsAndEconomyTab(
    vm: GameViewModel,
    isAr: Boolean
) {
    val strings by vm.strings.collectAsStateWithLifecycle()
    val profile by vm.profile.collectAsStateWithLifecycle()
    val remoteConfig by vm.remoteConfig.collectAsStateWithLifecycle()
    val adminEventsState by vm.adminEventsState.collectAsStateWithLifecycle()
    val levelBatches by vm.levelBatchesState.collectAsStateWithLifecycle()

    var batchIdInput by remember { mutableStateOf("batch_201_210") }
    var batchStartLevelInput by remember { mutableStateOf("201") }

    RoyalPanel(
        borderColor = RoyalColors.Gold.copy(alpha = 0.65f),
        containerColor = PurpleCardContainer
    ) {
        Text(
            text = if (isAr) "اقتصاد الحساب الحالي (حقيقي)" else "Active Economy Snapshot",
            style = MaterialTheme.typography.titleMedium,
            color = RoyalColors.GoldBright
        )
        Spacer(Modifier.height(6.dp))
        Text("${strings.raCurrencyLabel}: ${profile.effectiveRa}", style = MaterialTheme.typography.bodyMedium, color = RoyalColors.Cream)
        Text("${strings.rsCurrencyLabel}: ${profile.rsBalance}", style = MaterialTheme.typography.bodyMedium, color = RoyalColors.Amethyst)
        Text("${strings.relicShardsLabel}: ${profile.relicShards}", style = MaterialTheme.typography.bodyMedium, color = RoyalColors.Cyan)
        Text("${if (isAr) "عملات مكتسبة من اللعب" else "Earned Gameplay Coins"}: ${profile.earnedCoins}", style = MaterialTheme.typography.bodyMedium, color = RoyalColors.Emerald)
        Text("${if (isAr) "عملات إدارية / مشتراة" else "Admin / Purchased Coins"}: ${profile.purchasedCoins}", style = MaterialTheme.typography.bodyMedium, color = RoyalColors.Cyan)
    }

    RoyalPanel(
        borderColor = PurplePanelBorder,
        containerColor = PurpleCardContainer
    ) {
        Text(
            text = if (isAr) "تهيئة الموسم 01 ونشر دفعات المراحل (10 مراحل)" else "Season 01 Rollout & 10-Level Batches",
            style = MaterialTheme.typography.titleMedium,
            color = RoyalColors.GoldBright
        )
        Spacer(Modifier.height(8.dp))
        RoyalButton(
            text = strings.devSeedSeason01Button,
            onClick = { vm.adminSeedSeason01All() },
            modifier = Modifier.fillMaxWidth(),
            tone = RoyalButtonTone.GOLD,
            icon = Icons.Filled.CloudUpload,
            testTag = "studio_seed_season01_btn"
        )
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = batchIdInput,
                onValueChange = { batchIdInput = it.take(36) },
                label = { Text("Batch ID") },
                singleLine = true,
                colors = royalTextFieldColors(),
                modifier = Modifier.weight(1.3f).testTag("studio_batch_id_input")
            )
            OutlinedTextField(
                value = batchStartLevelInput,
                onValueChange = { batchStartLevelInput = it.filter(Char::isDigit).take(4) },
                label = { Text(if (isAr) "من مرحلة" else "Start Lv") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                colors = royalTextFieldColors(),
                modifier = Modifier.weight(0.7f).testTag("studio_batch_start_input")
            )
        }
        Spacer(Modifier.height(8.dp))
        RoyalButton(
            text = strings.devPublishBatchButton,
            onClick = {
                vm.adminPublishLevelBatch(
                    batchId = batchIdInput,
                    startLevel = batchStartLevelInput.toIntOrNull() ?: 201,
                    count = 10
                )
            },
            modifier = Modifier.fillMaxWidth(),
            tone = RoyalButtonTone.EMERALD,
            icon = Icons.Filled.Add,
            testTag = "studio_publish_batch_btn"
        )

        if (levelBatches.isNotEmpty()) {
            Spacer(Modifier.height(10.dp))
            levelBatches.take(8).forEach { batch ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(batch.batchId, style = MaterialTheme.typography.labelLarge, color = RoyalColors.Cream)
                        Text(
                            text = "${batch.status} • ${batch.levelCount} levels",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (batch.status == "ROLLED_BACK") RoyalColors.Crimson else RoyalColors.Cyan
                        )
                    }
                    RoyalButton(
                        text = strings.devRollbackBatchButton,
                        onClick = { vm.adminRollbackLevelBatch(batch.batchId) },
                        enabled = batch.status != "ROLLED_BACK",
                        tone = RoyalButtonTone.CRIMSON,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        testTag = "studio_rollback_${batch.batchId}"
                    )
                }
            }
        }
    }

    StudioCloudConfigPanel(remoteConfig = remoteConfig, strings = strings, onSave = { vm.adminSaveConfig(it) })
    StudioCloudEventsPanel(
        eventsState = adminEventsState,
        strings = strings,
        onSeed = { vm.adminSeedDefaultEvents() },
        onPublish = { vm.adminUpsertEvent(it) },
        onDelete = { vm.adminDeleteEvent(it) }
    )
}

@Composable
fun StudioAnalyticsSecurityTab(
    vm: GameViewModel,
    isAr: Boolean
) {
    val context = LocalContext.current
    val strings by vm.strings.collectAsStateWithLifecycle()
    val profile by vm.profile.collectAsStateWithLifecycle()
    val user by vm.currentUser.collectAsStateWithLifecycle()
    val adminUsersState by vm.adminUsersState.collectAsStateWithLifecycle()
    val devAuditLog by vm.devAuditLog.collectAsStateWithLifecycle()
    val cloudAuditLogs by vm.adminAuditLogsState.collectAsStateWithLifecycle()
    val users = (adminUsersState as? CloudUiState.Success)?.data.orEmpty()
    val nowMs = System.currentTimeMillis()
    val bannedCount = users.count { it.bannedUntilEpochMs > nowMs || it.accountStatus == "SUSPENDED" }
    val vipCount = users.count { it.accountStatus == "VIP" }
    val totalCloudStars = users.sumOf { it.totalStars }

    var backupFeedback by remember { mutableStateOf<String?>(null) }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            val jsonStr = vm.exportProfileBackupJson()
            runCatching {
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(jsonStr.toByteArray(Charsets.UTF_8))
                }
            }.onSuccess {
                backupFeedback = if (isAr) "تم تصدير النسخة الاحتياطية بنجاح!" else "Backup JSON exported successfully!"
            }.onFailure { err ->
                backupFeedback = err.message ?: "Export error"
            }
        }
    }

    val restoreLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            val raw = runCatching {
                context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
            }.getOrNull()
            if (raw != null) {
                vm.importProfileBackupJson(raw)
                    .onSuccess { backupFeedback = if (isAr) "تمت استعادة النسخة الاحتياطية بنجاح!" else "Backup JSON restored successfully!" }
                    .onFailure { backupFeedback = if (isAr) "ملف غير صالح: ${it.message}" else "Invalid backup JSON: ${it.message}" }
            }
        }
    }

    val chartBars = remember(users, profile) {
        listOf(
            (if (isAr) "اللاعبون" else "Users") to users.size.toFloat(),
            (if (isAr) "VIP" else "VIP") to vipCount.toFloat(),
            (if (isAr) "محظور" else "Banned") to bannedCount.toFloat(),
            (if (isAr) "نجوم السحابة" else "Cloud ★") to totalCloudStars.toFloat(),
            (if (isAr) "إنقاذ" else "Rescues") to profile.clearedNightmares.size.toFloat()
        )
    }

    RoyalPanel(
        borderColor = RoyalColors.Cyan.copy(alpha = 0.65f),
        containerColor = PurpleCardContainer
    ) {
        Text(
            text = if (isAr) "الإحصائيات الفعلية المباشرة (بدون بيانات وهمية)" else "Live Real Telemetry (Zero Mock Data)",
            style = MaterialTheme.typography.titleMedium,
            color = RoyalColors.Cyan
        )
        Spacer(Modifier.height(8.dp))
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(136.dp)
                .background(PurpleDeepCard, RoundedCornerShape(12.dp))
                .padding(12.dp)
        ) {
            val maxVal = chartBars.maxOf { it.second }.coerceAtLeast(1f)
            val slotW = size.width / chartBars.size
            val barW = slotW * 0.54f
            val colors = listOf(RoyalColors.Cyan, RoyalColors.GoldBright, RoyalColors.Crimson, RoyalColors.Emerald, PurplePanelBorder)
            chartBars.forEachIndexed { idx, (_, value) ->
                val ratio = (value / maxVal).coerceIn(0.06f, 1f)
                val bh = size.height * ratio
                val bx = idx * slotW + (slotW - barW) / 2f
                drawRoundRect(
                    color = colors[idx % colors.size],
                    topLeft = Offset(bx, size.height - bh),
                    size = Size(barW, bh),
                    cornerRadius = CornerRadius(8f, 8f)
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            chartBars.forEach { (lbl, value) ->
                Text("$lbl: ${value.toInt()}", style = MaterialTheme.typography.labelSmall, color = RoyalColors.CreamMuted)
            }
        }
    }

    RoyalPanel(
        borderColor = RoyalColors.Emerald.copy(alpha = 0.65f),
        containerColor = PurpleCardContainer
    ) {
        Text(
            text = if (isAr) "النسخ الاحتياطي والاستعادة (SAF JSON)" else "Backup & Restore (SAF JSON)",
            style = MaterialTheme.typography.titleMedium,
            color = RoyalColors.Emerald
        )
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            RoyalButton(
                text = if (isAr) "تصدير JSON" else "Export JSON",
                onClick = { exportLauncher.launch("relics_backup_${System.currentTimeMillis()}.json") },
                modifier = Modifier.weight(1f),
                tone = RoyalButtonTone.EMERALD,
                icon = Icons.Filled.Backup,
                testTag = "backup_export_button"
            )
            RoyalButton(
                text = if (isAr) "استعادة JSON" else "Restore JSON",
                onClick = { restoreLauncher.launch(arrayOf("application/json", "text/plain", "*/*")) },
                modifier = Modifier.weight(1f),
                tone = RoyalButtonTone.CYAN,
                icon = Icons.Filled.RestorePage,
                testTag = "backup_restore_button"
            )
        }
        if (backupFeedback != null) {
            Spacer(Modifier.height(8.dp))
            Text(backupFeedback.orEmpty(), style = MaterialTheme.typography.labelLarge, color = RoyalColors.GoldBright)
        }
    }

    RoyalPanel(
        borderColor = PurplePanelBorder.copy(alpha = 0.65f),
        containerColor = PurpleCardContainer
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Security, contentDescription = null, tint = RoyalColors.Emerald)
            Spacer(Modifier.width(8.dp))
            Text(
                text = if (isAr) "الأمان وقائمة المشرفين" else "Security & Verified Admin Allowlist",
                style = MaterialTheme.typography.titleMedium,
                color = RoyalColors.Emerald
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = "${if (isAr) "المشرفون المصرحون" else "Allowlist"}: ${AuthHelper.DEVELOPER_ADMIN_EMAILS.joinToString(", ")}",
            style = MaterialTheme.typography.bodySmall,
            color = RoyalColors.Cream
        )
        Text(
            text = "${if (isAr) "الجلسة الحالية" else "Current Admin"}: ${user?.email.orEmpty()}",
            style = MaterialTheme.typography.bodySmall,
            color = RoyalColors.Emerald
        )
        if (BuildConfig.DEBUG) {
            Spacer(Modifier.height(8.dp))
            RoyalButton(
                text = strings.securitySelfTestTitle,
                onClick = { vm.navigateToSecuritySelfTest() },
                modifier = Modifier.fillMaxWidth(),
                tone = RoyalButtonTone.AMETHYST,
                icon = Icons.Filled.Security,
                testTag = "studio_security_selftest_btn"
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = "${if (isAr) "سجل العمليات" else "Audit Log"} (${devAuditLog.size})",
            style = MaterialTheme.typography.labelLarge,
            color = RoyalColors.GoldBright
        )
        devAuditLog.take(15).forEach { entry ->
            Text(
                text = "[${entry.scope}] ${entry.action} — ${entry.detail} (${entry.actor})",
                style = MaterialTheme.typography.bodySmall,
                color = RoyalColors.CreamMuted,
                modifier = Modifier.padding(vertical = 2.dp)
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = "${strings.devCloudAuditTitle} (${cloudAuditLogs.size})",
            style = MaterialTheme.typography.labelLarge,
            color = RoyalColors.Cyan
        )
        cloudAuditLogs.take(20).forEach { log ->
            Text(
                text = "• ${log.subAction} | ${log.targetUid} | RA ${log.raDelta} RS ${log.rsDelta} (${log.actorEmail})",
                style = MaterialTheme.typography.bodySmall,
                color = RoyalColors.CreamMuted,
                modifier = Modifier.padding(vertical = 2.dp)
            )
        }
    }
}

@Composable
private fun StudioCloudConfigPanel(
    remoteConfig: GameConfig,
    strings: GameStrings,
    onSave: (GameConfig) -> Unit
) {
    var guestMax by remember(remoteConfig) { mutableIntStateOf(remoteConfig.guestMaxLevel) }
    var coinMult by remember(remoteConfig) { mutableIntStateOf(remoteConfig.globalCoinMultiplier) }
    var annAr by remember(remoteConfig) { mutableStateOf(remoteConfig.announcementAr) }
    var annEn by remember(remoteConfig) { mutableStateOf(remoteConfig.announcementEn) }
    var seasonAr by remember(remoteConfig) { mutableStateOf(remoteConfig.seasonTitleAr) }
    var seasonEn by remember(remoteConfig) { mutableStateOf(remoteConfig.seasonTitleEn) }
    var maint by remember(remoteConfig) { mutableStateOf(remoteConfig.maintenanceMode) }

    RoyalPanel(borderColor = RoyalColors.Cyan.copy(alpha = 0.65f), containerColor = PurpleCardContainer) {
        Text(strings.devTabConfig, style = MaterialTheme.typography.titleMedium, color = RoyalColors.Cyan)
        Spacer(Modifier.height(8.dp))
        Text(strings.devGuestLimitLabel(guestMax), style = MaterialTheme.typography.labelLarge, color = RoyalColors.Cream)
        Slider(
            value = guestMax.toFloat(),
            onValueChange = { guestMax = it.toInt().coerceIn(1, 200) },
            valueRange = 1f..200f,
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
        Spacer(Modifier.height(6.dp))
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
            testTag = "studio_save_config_button"
        )
    }
}

@Composable
private fun StudioCloudEventsPanel(
    eventsState: CloudUiState<List<LiveEvent>>,
    strings: GameStrings,
    onSeed: () -> Unit,
    onPublish: (LiveEvent) -> Unit,
    onDelete: (String) -> Unit
) {
    var titleAr by remember { mutableStateOf("") }
    var titleEn by remember { mutableStateOf("") }
    var descAr by remember { mutableStateOf("") }
    var descEn by remember { mutableStateOf("") }
    val list = (eventsState as? CloudUiState.Success)?.data.orEmpty()

    RoyalPanel(borderColor = RoyalColors.Gold.copy(alpha = 0.65f), containerColor = PurpleCardContainer) {
        RoyalButton(
            text = strings.devSeedEventsButton,
            onClick = onSeed,
            modifier = Modifier.fillMaxWidth(),
            tone = RoyalButtonTone.GOLD,
            testTag = "studio_seed_events_button"
        )
        Spacer(Modifier.height(8.dp))
        Text(strings.devAddEventTitle, style = MaterialTheme.typography.titleMedium, color = RoyalColors.Cyan)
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
            testTag = "studio_publish_event_button"
        )
        Spacer(Modifier.height(8.dp))
        list.forEach { ev ->
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = PurpleDeepCard,
                border = BorderStroke(1.dp, RoyalColors.Gold.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth().padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(ev.titleEn, style = MaterialTheme.typography.titleSmall, color = RoyalColors.Cream)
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
private fun StudioGithubOtaPanel(
    currentUrl: String,
    currentPayload: RemoteLiveContentPayload,
    strings: GameStrings,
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

    RoyalPanel(borderColor = RoyalColors.Amethyst.copy(alpha = 0.65f), containerColor = PurpleCardContainer) {
        Text(strings.devTabGithubOta, style = MaterialTheme.typography.titleMedium, color = RoyalColors.GoldBright)
        Spacer(Modifier.height(4.dp))
        Text(strings.devOtaGuideText, style = MaterialTheme.typography.bodySmall, color = RoyalColors.CreamMuted)
        Spacer(Modifier.height(6.dp))
        OutlinedTextField(
            value = feedUrl,
            onValueChange = { feedUrl = it },
            label = { Text(strings.devOtaUrlLabel) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            colors = royalTextFieldColors()
        )
        Spacer(Modifier.height(6.dp))
        RoyalButton(
            text = strings.devSaveAndSyncOta,
            onClick = { onSaveUrlAndSync(feedUrl) },
            modifier = Modifier.fillMaxWidth(),
            tone = RoyalButtonTone.CYAN,
            icon = Icons.Filled.CloudSync,
            testTag = "studio_ota_sync_button"
        )
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(value = newStageNum, onValueChange = { newStageNum = it }, label = { Text("Level #") }, singleLine = true, modifier = Modifier.fillMaxWidth(), colors = royalTextFieldColors())
        OutlinedTextField(value = newStageNameAr, onValueChange = { newStageNameAr = it }, label = { Text("Name (AR)") }, singleLine = true, modifier = Modifier.fillMaxWidth(), colors = royalTextFieldColors())
        OutlinedTextField(value = newStageNameEn, onValueChange = { newStageNameEn = it }, label = { Text("Name (EN)") }, singleLine = true, modifier = Modifier.fillMaxWidth(), colors = royalTextFieldColors())
        Spacer(Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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
                modifier = Modifier.weight(1f),
                tone = RoyalButtonTone.GOLD,
                testTag = "studio_ota_add_stage"
            )
            RoyalButton(
                text = strings.devCopyJsonButton,
                onClick = {
                    val jsonText = exportJson(currentPayload)
                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    cm.setPrimaryClip(ClipData.newPlainText("live-content.json", jsonText))
                    onCopied()
                },
                modifier = Modifier.weight(1f),
                tone = RoyalButtonTone.EMERALD,
                icon = Icons.Filled.ContentCopy,
                testTag = "studio_ota_copy_json"
            )
        }
    }
}

@Composable
private fun StudioInternalUpdatePanel(
    isAr: Boolean,
    strings: GameStrings,
    stagedUpdate: StagedInternalUpdate?,
    statusMessage: String?,
    hasStagedZipPack: Boolean,
    onStageFile: (java.io.InputStream, String, Long?) -> Unit,
    onApplyStaged: (Boolean) -> Unit,
    onClearStaged: () -> Unit,
    onOpenZipTab: () -> Unit,
    exportMergedJson: () -> String,
    buildAiPrompt: () -> String,
    onExportResult: (String) -> Unit
) {
    val context = LocalContext.current
    var mergeIncremental by rememberSaveable { mutableStateOf(true) }

    val pickUpdateLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            var displayName = "update.json"
            var fileSize: Long? = null
            runCatching {
                context.contentResolver.query(
                    uri,
                    arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE),
                    null,
                    null,
                    null
                )?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
                        if (nameIdx >= 0) displayName = cursor.getString(nameIdx) ?: displayName
                        if (sizeIdx >= 0 && !cursor.isNull(sizeIdx)) fileSize = cursor.getLong(sizeIdx)
                    }
                }
            }
            context.contentResolver.openInputStream(uri)?.use { stream ->
                onStageFile(stream, displayName, fileSize)
            }
        }
    }

    val exportMergedLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            val content = exportMergedJson()
            runCatching {
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(content.toByteArray(Charsets.UTF_8))
                }
            }.onSuccess {
                onExportResult(
                    if (isAr) "تم تصدير ملف التحديث المدمج live-content.json بنجاح!"
                    else "Exported merged live-content.json successfully!"
                )
            }.onFailure { err ->
                onExportResult(err.message ?: "Export error")
            }
        }
    }

    RoyalPanel(borderColor = RoyalColors.Emerald.copy(alpha = 0.72f), containerColor = PurpleCardContainer) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.SystemUpdateAlt, contentDescription = null, tint = RoyalColors.Emerald)
                Spacer(Modifier.width(8.dp))
                Text(strings.internalUpdateTitle, style = MaterialTheme.typography.titleMedium, color = RoyalColors.Emerald)
            }
            Text(strings.internalUpdateDesc, style = MaterialTheme.typography.bodySmall, color = RoyalColors.CreamMuted)

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                RoyalButton(
                    text = strings.internalUpdatePickButton,
                    onClick = { pickUpdateLauncher.launch(arrayOf("application/json", "application/zip", "application/octet-stream", "*/*")) },
                    modifier = Modifier.weight(1f),
                    tone = RoyalButtonTone.GOLD,
                    icon = Icons.Filled.UploadFile,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                    testTag = "studio_pick_internal_update"
                )
                RoyalButton(
                    text = strings.internalUpdateExportButton,
                    onClick = { exportMergedLauncher.launch("live-content.json") },
                    modifier = Modifier.weight(1f),
                    tone = RoyalButtonTone.NAVY,
                    icon = Icons.Filled.FileOpen,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                    testTag = "studio_export_merged_ota"
                )
            }

            RoyalButton(
                text = strings.copyAiPromptButton,
                onClick = {
                    val prompt = buildAiPrompt()
                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    cm.setPrimaryClip(ClipData.newPlainText("ai_update_template", prompt))
                    onExportResult(strings.copyAiPromptNotice)
                },
                modifier = Modifier.fillMaxWidth(),
                tone = RoyalButtonTone.CYAN,
                icon = Icons.Filled.ContentCopy,
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                testTag = "studio_copy_ai_prompt"
            )

            if (!statusMessage.isNullOrBlank()) {
                val isPositive = stagedUpdate != null || hasStagedZipPack ||
                    statusMessage.contains("بنجاح") ||
                    statusMessage.contains("Validated", ignoreCase = true) ||
                    statusMessage.contains("applied", ignoreCase = true)
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (isPositive) RoyalColors.EmeraldDeep.copy(alpha = 0.65f) else RoyalColors.CrimsonDeep.copy(alpha = 0.75f),
                    border = BorderStroke(1.dp, if (isPositive) RoyalColors.Emerald else RoyalColors.Crimson),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(statusMessage, style = MaterialTheme.typography.labelMedium, color = RoyalColors.Cream, modifier = Modifier.padding(10.dp))
                }
            }

            if (hasStagedZipPack && stagedUpdate == null) {
                RoyalButton(
                    text = if (isAr) "معاينة وتثبيت حزمة ZIP الجاهزة" else "Review & Install Staged ZIP Pack",
                    onClick = onOpenZipTab,
                    modifier = Modifier.fillMaxWidth(),
                    tone = RoyalButtonTone.CYAN,
                    icon = Icons.Filled.FolderZip,
                    testTag = "studio_open_staged_zip_button"
                )
            }

            if (stagedUpdate != null) {
                val diff = stagedUpdate.diff
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = PurpleDeepCard,
                    border = BorderStroke(1.2.dp, RoyalColors.Cyan.copy(alpha = 0.65f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "${stagedUpdate.fileName} • Rev #${diff.previousRevision} → #${diff.newRevision}",
                            style = MaterialTheme.typography.titleSmall,
                            color = RoyalColors.Cyan
                        )
                        if (diff.totalLevelChanges > 0) {
                            Text(strings.inGameUpdateAddedLevels(diff.totalLevelChanges), style = MaterialTheme.typography.bodySmall, color = RoyalColors.GoldBright)
                        }
                        if (diff.totalEventChanges > 0) {
                            Text(strings.inGameUpdateAddedEvents(diff.totalEventChanges), style = MaterialTheme.typography.bodySmall, color = RoyalColors.Emerald)
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(strings.internalUpdateMergeTitle, style = MaterialTheme.typography.labelLarge, color = RoyalColors.Cream)
                            Switch(
                                checked = mergeIncremental,
                                onCheckedChange = { mergeIncremental = it },
                                colors = SwitchDefaults.colors(checkedThumbColor = RoyalColors.NavyDeep, checkedTrackColor = RoyalColors.Emerald)
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            RoyalButton(
                                text = strings.internalUpdateApplyButton,
                                onClick = { onApplyStaged(mergeIncremental) },
                                modifier = Modifier.weight(1f),
                                tone = RoyalButtonTone.EMERALD,
                                icon = Icons.Filled.SystemUpdateAlt,
                                testTag = "studio_apply_internal_update"
                            )
                            IconButton(
                                onClick = onClearStaged,
                                modifier = Modifier.defaultMinSize(48.dp, 48.dp).testTag("studio_clear_internal_update")
                            ) {
                                Icon(Icons.Filled.Close, contentDescription = strings.cancel, tint = RoyalColors.Crimson)
                            }
                        }
                    }
                }
            }
        }
    }
}
