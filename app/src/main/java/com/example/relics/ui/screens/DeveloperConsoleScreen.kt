package com.example.relics.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.provider.OpenableColumns
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.FileOpen
import androidx.compose.material.icons.filled.FolderZip
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RestorePage
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SystemUpdateAlt
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.relics.data.LevelCatalog
import com.example.relics.firebase.AuthHelper
import com.example.relics.firebase.KingdomRepository
import com.example.relics.model.AccountStatus
import com.example.relics.model.CloudUiState
import com.example.relics.model.GameConfig
import com.example.relics.model.GameLanguage
import com.example.relics.model.LiveEvent
import com.example.relics.model.RemoteLevelSpec
import com.example.relics.model.RemoteLiveContentPayload
import com.example.relics.model.RemoteObstaclePreset
import com.example.relics.model.StagedInternalUpdate
import com.example.relics.storage.LevelValidator
import com.example.relics.ui.components.LevelEditorView
import com.example.relics.ui.components.LevelPackImporterView
import com.example.relics.ui.components.RoyalAnimatedBackground
import com.example.relics.ui.components.RoyalButton
import com.example.relics.ui.components.RoyalButtonTone
import com.example.relics.ui.components.RoyalCircleIconButton
import com.example.relics.ui.components.RoyalPanel
import com.example.relics.ui.theme.RoyalColors
import com.example.relics.viewmodel.GameViewModel

private data class StudioNavItem(
    val id: Int,
    val titleAr: String,
    val titleEn: String,
    val icon: ImageVector,
    val isCloudAdmin: Boolean
)

private val STUDIO_SECTIONS = listOf(
    StudioNavItem(0, "الرئيسية", "Dashboard", Icons.Filled.Dashboard, false),
    StudioNavItem(1, "اللاعبون", "Players", Icons.Filled.People, true),
    StudioNavItem(2, "البيانات", "Database", Icons.Filled.Backup, false),
    StudioNavItem(3, "المراحل", "Levels", Icons.Filled.GridOn, false),
    StudioNavItem(4, "محرر المراحل", "Editor", Icons.Filled.Edit, false),
    StudioNavItem(5, "استيراد ZIP", "Import ZIP", Icons.Filled.FolderZip, false),
    StudioNavItem(6, "الاقتصاد", "Economy", Icons.Filled.MonetizationOn, false),
    StudioNavItem(7, "الأحداث وOTA", "Events", Icons.Filled.Event, false),
    StudioNavItem(8, "التحليلات والأمان", "Analytics", Icons.Filled.Analytics, false)
)

@Composable
fun DeveloperConsoleScreen(vm: GameViewModel) {
    val isDeveloper by vm.isDeveloper.collectAsStateWithLifecycle()
    if (!isDeveloper) {
        LaunchedEffect(Unit) { vm.closeDevConsole() }
        return
    }

    BackHandler { vm.closeDevConsole() }

    val settings by vm.settings.collectAsStateWithLifecycle()
    val strings by vm.strings.collectAsStateWithLifecycle()
    val profile by vm.profile.collectAsStateWithLifecycle()
    val user by vm.currentUser.collectAsStateWithLifecycle()
    val overlaySnapshot by vm.levelOverlaySnapshot.collectAsStateWithLifecycle()
    val devAuditLog by vm.devAuditLog.collectAsStateWithLifecycle()
    val remoteConfig by vm.remoteConfig.collectAsStateWithLifecycle()
    val adminEventsState by vm.adminEventsState.collectAsStateWithLifecycle()
    val adminUsersState by vm.adminUsersState.collectAsStateWithLifecycle()
    val otaState by vm.otaState.collectAsStateWithLifecycle()
    val otaPayload by vm.otaPayload.collectAsStateWithLifecycle()
    val statusBanner by vm.onlineStatusBanner.collectAsStateWithLifecycle()

    val isAr = settings.language == GameLanguage.AR
    var selectedSection by rememberSaveable { mutableIntStateOf(0) }

    RoyalAnimatedBackground(
        graphicsQuality = settings.graphicsQuality,
        reduceMotion = settings.reduceMotion
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            // Top Studio Header Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(RoyalColors.NavySurface.copy(alpha = 0.94f))
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RoyalCircleIconButton(
                    icon = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = strings.backButton,
                    onClick = { vm.closeDevConsole() },
                    testTag = "studio_back_button"
                )
                Spacer(Modifier.width(10.dp))
                Icon(Icons.Filled.AdminPanelSettings, contentDescription = null, tint = RoyalColors.Amethyst, modifier = Modifier.size(26.dp))
                Spacer(Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.devConsoleTitle,
                        style = MaterialTheme.typography.titleLarge,
                        color = RoyalColors.Cream,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    val curItem = STUDIO_SECTIONS[selectedSection]
                    Text(
                        text = if (curItem.isCloudAdmin) strings.cloudScopeBadge else strings.localScopeBadge,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (curItem.isCloudAdmin) RoyalColors.Cyan else RoyalColors.Emerald
                    )
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (isDeveloper) RoyalColors.Amethyst.copy(alpha = 0.25f) else RoyalColors.NavyCard,
                    border = BorderStroke(1.dp, if (isDeveloper) RoyalColors.Amethyst else RoyalColors.Gold.copy(alpha = 0.4f))
                ) {
                    Text(
                        text = if (isDeveloper) "Admin" else (if (isAr) "ستوديو محلي" else "Local Studio"),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (isDeveloper) RoyalColors.Amethyst else RoyalColors.Gold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            if (!statusBanner.isNullOrBlank()) {
                Surface(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = RoyalColors.EmeraldDeep,
                    border = BorderStroke(1.dp, RoyalColors.Emerald)
                ) {
                    Text(
                        text = statusBanner.orEmpty(),
                        style = MaterialTheme.typography.labelLarge,
                        color = RoyalColors.Cream,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }

            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useRail = maxWidth >= 720.dp

                if (useRail) {
                    Row(modifier = Modifier.fillMaxSize()) {
                        NavigationRail(
                            containerColor = RoyalColors.NavySurface.copy(alpha = 0.92f),
                            modifier = Modifier.fillMaxHeight()
                        ) {
                            STUDIO_SECTIONS.forEach { sec ->
                                NavigationRailItem(
                                    selected = selectedSection == sec.id,
                                    onClick = { selectedSection = sec.id },
                                    icon = { Icon(sec.icon, contentDescription = null) },
                                    label = {
                                        Text(
                                            text = if (isAr) sec.titleAr else sec.titleEn,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    modifier = Modifier.testTag("studio_nav_${sec.id}")
                                )
                            }
                        }

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .verticalScroll(rememberScrollState())
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            StudioSectionContent(
                                selectedSection = selectedSection,
                                vm = vm,
                                isAr = isAr,
                                isDeveloper = isDeveloper,
                                userEmail = user?.email,
                                onSwitchSection = { selectedSection = it }
                            )
                        }
                    }
                } else {
                    Column(modifier = Modifier.fillMaxSize()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(RoyalColors.NavyElevated.copy(alpha = 0.7f))
                                .horizontalScroll(rememberScrollState())
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            STUDIO_SECTIONS.forEach { sec ->
                                val active = selectedSection == sec.id
                                Surface(
                                    onClick = { selectedSection = sec.id },
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 44.dp)
                                        .testTag("studio_nav_${sec.id}"),
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (active) RoyalColors.Gold else RoyalColors.NavyCard,
                                    border = BorderStroke(1.dp, if (active) RoyalColors.GoldBright else RoyalColors.Gold.copy(alpha = 0.25f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = sec.icon,
                                            contentDescription = null,
                                            tint = if (active) RoyalColors.NavyDeep else RoyalColors.Cream,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = if (isAr) sec.titleAr else sec.titleEn,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (active) RoyalColors.NavyDeep else RoyalColors.Cream
                                        )
                                    }
                                }
                            }
                        }

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .verticalScroll(rememberScrollState())
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            StudioSectionContent(
                                selectedSection = selectedSection,
                                vm = vm,
                                isAr = isAr,
                                isDeveloper = isDeveloper,
                                userEmail = user?.email,
                                onSwitchSection = { selectedSection = it }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StudioSectionContent(
    selectedSection: Int,
    vm: GameViewModel,
    isAr: Boolean,
    isDeveloper: Boolean,
    userEmail: String?,
    onSwitchSection: (Int) -> Unit
) {
    val profile by vm.profile.collectAsStateWithLifecycle()
    val strings by vm.strings.collectAsStateWithLifecycle()
    val overlaySnapshot by vm.levelOverlaySnapshot.collectAsStateWithLifecycle()
    val devAuditLog by vm.devAuditLog.collectAsStateWithLifecycle()
    val remoteConfig by vm.remoteConfig.collectAsStateWithLifecycle()
    val adminEventsState by vm.adminEventsState.collectAsStateWithLifecycle()
    val adminUsersState by vm.adminUsersState.collectAsStateWithLifecycle()
    val otaState by vm.otaState.collectAsStateWithLifecycle()
    val otaPayload by vm.otaPayload.collectAsStateWithLifecycle()
    val stagedInternalUpdate by vm.stagedInternalUpdate.collectAsStateWithLifecycle()
    val internalUpdateMessage by vm.internalUpdateMessage.collectAsStateWithLifecycle()
    val stagedLevelPack by vm.stagedLevelPack.collectAsStateWithLifecycle()
    val isDeveloperEmail by vm.isDeveloperEmail.collectAsStateWithLifecycle()
    val isSigningIn by vm.isSigningIn.collectAsStateWithLifecycle()

    when (selectedSection) {
        0 -> {
            // Dashboard (Strictly REAL local & cloud state, ZERO fake K/M metrics)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StudioKpiTile(
                    label = if (isAr) "إجمالي المراحل" else "Total Stages",
                    value = LevelCatalog.levelCatalog.size.toString(),
                    accent = RoyalColors.GoldBright,
                    modifier = Modifier.weight(1f)
                )
                StudioKpiTile(
                    label = if (isAr) "مراحل مخصصة" else "Custom Stages",
                    value = overlaySnapshot.customLevels.size.toString(),
                    accent = RoyalColors.Cyan,
                    modifier = Modifier.weight(1f)
                )
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StudioKpiTile(
                    label = if (isAr) "المحاولات / الفوز" else "Attempts / Wins",
                    value = "${profile.levelAttempts} / ${profile.levelWins}",
                    accent = RoyalColors.Emerald,
                    modifier = Modifier.weight(1f)
                )
                StudioKpiTile(
                    label = if (isAr) "الحزم المنشورة" else "Published Packs",
                    value = overlaySnapshot.packHistory.size.toString(),
                    accent = RoyalColors.Amethyst,
                    modifier = Modifier.weight(1f)
                )
            }

            RoyalPanel(borderColor = RoyalColors.Gold.copy(alpha = 0.55f)) {
                Text(
                    text = if (isAr) "إجراءات سريعة" else "Quick Studio Actions",
                    style = MaterialTheme.typography.titleMedium,
                    color = RoyalColors.GoldBright
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    RoyalButton(
                        text = if (isAr) "مرحلة جديدة" else "New Level",
                        onClick = { vm.openLevelInEditor(null); onSwitchSection(4) },
                        modifier = Modifier.weight(1f),
                        tone = RoyalButtonTone.GOLD,
                        icon = Icons.Filled.Add,
                        testTag = "dash_new_level"
                    )
                    RoyalButton(
                        text = if (isAr) "استيراد ZIP" else "Import ZIP",
                        onClick = { onSwitchSection(5) },
                        modifier = Modifier.weight(1f),
                        tone = RoyalButtonTone.CYAN,
                        icon = Icons.Filled.FolderZip,
                        testTag = "dash_import_zip"
                    )
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    RoyalButton(
                        text = if (isAr) "نسخ احتياطي" else "Backup JSON",
                        onClick = { onSwitchSection(2) },
                        modifier = Modifier.weight(1f),
                        tone = RoyalButtonTone.EMERALD,
                        icon = Icons.Filled.Backup,
                        testTag = "dash_backup"
                    )
                    RoyalButton(
                        text = if (isAr) "التحليلات" else "Analytics",
                        onClick = { onSwitchSection(8) },
                        modifier = Modifier.weight(1f),
                        tone = RoyalButtonTone.NAVY,
                        icon = Icons.Filled.Analytics,
                        testTag = "dash_analytics"
                    )
                }
                Spacer(Modifier.height(8.dp))
                RoyalButton(
                    text = strings.internalUpdateTitle,
                    onClick = { onSwitchSection(7) },
                    modifier = Modifier.fillMaxWidth(),
                    tone = RoyalButtonTone.AMETHYST,
                    icon = Icons.Filled.SystemUpdateAlt,
                    testTag = "dash_internal_update"
                )
            }

            RoyalPanel(borderColor = RoyalColors.Cyan.copy(alpha = 0.45f)) {
                Text(
                    text = if (isAr) "آخر سجلات النشاط الحقيقية" else "Recent Real Audit Log",
                    style = MaterialTheme.typography.titleMedium,
                    color = RoyalColors.Cyan
                )
                Spacer(Modifier.height(6.dp))
                if (devAuditLog.isEmpty()) {
                    Text(
                        text = if (isAr) "لا توجد عمليات مسجلة بعد." else "No audit entries recorded yet.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = RoyalColors.CreamMuted
                    )
                } else {
                    devAuditLog.take(8).forEach { entry ->
                        Text(
                            text = "[${entry.scope}] ${entry.action} — ${entry.detail}",
                            style = MaterialTheme.typography.bodySmall,
                            color = RoyalColors.CreamMuted,
                            modifier = Modifier.padding(vertical = 2.dp)
                        )
                    }
                }
            }
        }

        1 -> {
            // Players (Cloud Admin Locked unless isDeveloper)
            if (!isDeveloper) {
                AdminLockedNotice(
                    isAr = isAr,
                    userEmail = userEmail,
                    isDeveloperEmail = isDeveloperEmail,
                    strings = strings,
                    isBusy = isSigningIn,
                    onResendVerification = { vm.resendEmailVerification() },
                    onRefreshVerification = { vm.refreshUserVerification(silent = false) },
                    onOpenAuth = { vm.openAuthPrompt() }
                )
            } else {
                val users = (adminUsersState as? CloudUiState.Success)?.data.orEmpty()
                RoyalPanel(borderColor = RoyalColors.Cyan) {
                    Text(
                        text = "${if (isAr) "حسابات السحابة" else "Cloud Accounts"} (${users.size})",
                        style = MaterialTheme.typography.titleMedium,
                        color = RoyalColors.Cyan
                    )
                    Spacer(Modifier.height(8.dp))
                    users.forEach { u ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = RoyalColors.NavyCard,
                            border = BorderStroke(1.dp, RoyalColors.Gold.copy(alpha = 0.3f)),
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                        ) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("${u.displayName} (${u.accountStatus})", style = MaterialTheme.typography.titleSmall, color = RoyalColors.Cream)
                                Text("Lv.${u.highestUnlockedLevel} • ★ ${u.totalStars} • ${u.coins} ${strings.coinsLabel}", style = MaterialTheme.typography.labelSmall, color = RoyalColors.Gold)
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    RoyalButton(
                                        text = strings.devGiftPlayerButton,
                                        onClick = { vm.adminUpdatePlayerAccount(u, u.coins + 500, u.highestUnlockedLevel, AccountStatus.safeParse(u.accountStatus), powerUpGift = 1) },
                                        modifier = Modifier.weight(1f),
                                        tone = RoyalButtonTone.GOLD,
                                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
                                        testTag = "studio_gift_${u.userId}"
                                    )
                                    RoyalButton(
                                        text = strings.devUnlockMaxButton,
                                        onClick = { vm.adminUpdatePlayerAccount(u, u.coins, 200, AccountStatus.safeParse(u.accountStatus), powerUpGift = 0) },
                                        modifier = Modifier.weight(1f),
                                        tone = RoyalButtonTone.CYAN,
                                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
                                        testTag = "studio_unlock_${u.userId}"
                                    )
                                    RoyalButton(
                                        text = u.accountStatus,
                                        onClick = {
                                            val next = when (AccountStatus.safeParse(u.accountStatus)) {
                                                AccountStatus.ACTIVE -> AccountStatus.VIP
                                                AccountStatus.VIP -> AccountStatus.SUSPENDED
                                                AccountStatus.SUSPENDED -> AccountStatus.ACTIVE
                                            }
                                            vm.adminUpdatePlayerAccount(u, u.coins, u.highestUnlockedLevel, next, powerUpGift = 0)
                                        },
                                        tone = RoyalButtonTone.NAVY,
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                                        testTag = "studio_status_${u.userId}"
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        2 -> {
            // Database & Backup (Local SAF JSON Export/Restore)
            val context = LocalContext.current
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

            RoyalPanel(borderColor = RoyalColors.Emerald.copy(alpha = 0.6f)) {
                Text(
                    text = if (isAr) "النسخ الاحتياطي والاستعادة (JSON عبر SAF)" else "Local Backup & Restore (SAF JSON)",
                    style = MaterialTheme.typography.titleMedium,
                    color = RoyalColors.Emerald
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = if (isAr) "صدّر ملف JSON لبيانات التقدم والمظهر والإعدادات أو استعده بدون أي أذونات تخزين." else "Export or restore full profile, stars, frames, and settings as JSON via zero-permission SAF.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = RoyalColors.CreamMuted
                )
                Spacer(Modifier.height(10.dp))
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
        }

        3 -> {
            // Levels Browser
            var searchQuery by remember { mutableStateOf("") }
            val customNums = overlaySnapshot.customLevels.map { it.number }.toSet()
            val filtered = remember(searchQuery, overlaySnapshot.customLevels) {
                LevelCatalog.levelCatalog.filter { lvl ->
                    val q = searchQuery.trim()
                    q.isEmpty() || lvl.number.toString().contains(q) || strings.levelName(lvl.number).contains(q, ignoreCase = true)
                }.take(60)
            }

            RoyalPanel(borderColor = RoyalColors.Gold.copy(alpha = 0.55f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${if (isAr) "متصفح المراحل" else "Levels Browser"} (${LevelCatalog.levelCatalog.size})",
                        style = MaterialTheme.typography.titleMedium,
                        color = RoyalColors.GoldBright
                    )
                    RoyalButton(
                        text = if (isAr) "مرحلة جديدة" else "Create New",
                        onClick = { vm.openLevelInEditor(null); onSwitchSection(4) },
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
                        color = RoyalColors.NavyCard,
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
                                    onSwitchSection(4)
                                },
                                modifier = Modifier.size(44.dp).testTag("levels_edit_${lvl.number}")
                            ) {
                                Icon(Icons.Filled.Edit, contentDescription = "Edit", tint = RoyalColors.Gold)
                            }
                            IconButton(
                                onClick = {
                                    val spec = LevelValidator.fromLevelDefinition(lvl)
                                    vm.playtestEditorLevel(spec)
                                },
                                modifier = Modifier.size(44.dp).testTag("levels_playtest_${lvl.number}")
                            ) {
                                Icon(Icons.Filled.PlayArrow, contentDescription = "Test", tint = RoyalColors.Emerald)
                            }
                            if (isCustom) {
                                IconButton(
                                    onClick = { vm.deleteCustomLevel(lvl.number) },
                                    modifier = Modifier.size(44.dp).testTag("levels_delete_${lvl.number}")
                                ) {
                                    Icon(Icons.Filled.Delete, contentDescription = "Delete", tint = RoyalColors.Crimson)
                                }
                            }
                        }
                    }
                }
            }
        }

        4 -> LevelEditorView(vm = vm)

        5 -> LevelPackImporterView(vm = vm, onNavigateToEditor = { onSwitchSection(4) })

        6 -> {
            // Economy & Cloud Config
            RoyalPanel(borderColor = RoyalColors.Gold.copy(alpha = 0.6f)) {
                Text(
                    text = if (isAr) "اقتصاد الحساب المحلي (المصدر الحقيقي)" else "Local Economy Breakdown",
                    style = MaterialTheme.typography.titleMedium,
                    color = RoyalColors.GoldBright
                )
                Spacer(Modifier.height(6.dp))
                Text("${if (isAr) "الرصيد الحالي" else "Current Balance"}: ${profile.coins}", style = MaterialTheme.typography.bodyMedium, color = RoyalColors.Cream)
                Text("${if (isAr) "عملات مكتسبة من اللعب" else "Earned Gameplay Coins"}: ${profile.earnedCoins}", style = MaterialTheme.typography.bodyMedium, color = RoyalColors.Emerald)
                Text("${if (isAr) "عملات مشتراة/إدارية" else "Purchased/Admin Coins"}: ${profile.purchasedCoins}", style = MaterialTheme.typography.bodyMedium, color = RoyalColors.Cyan)
            }

            if (!isDeveloper) {
                AdminLockedNotice(
                    isAr = isAr,
                    userEmail = userEmail,
                    isDeveloperEmail = isDeveloperEmail,
                    strings = strings,
                    isBusy = isSigningIn,
                    onResendVerification = { vm.resendEmailVerification() },
                    onRefreshVerification = { vm.refreshUserVerification(silent = false) },
                    onOpenAuth = { vm.openAuthPrompt() }
                )
            } else {
                StudioCloudConfigPanel(remoteConfig = remoteConfig, strings = strings, onSave = { vm.adminSaveConfig(it) })
            }
        }

        7 -> {
            // Internal Update File + GitHub OTA + Cloud Events
            StudioInternalUpdatePanel(
                isAr = isAr,
                strings = strings,
                stagedUpdate = stagedInternalUpdate,
                statusMessage = internalUpdateMessage,
                hasStagedZipPack = stagedLevelPack != null,
                onStageFile = { stream, name, size -> vm.stageInternalUpdateFile(stream, name, size) },
                onApplyStaged = { merge -> vm.applyStagedInternalUpdate(merge) },
                onClearStaged = { vm.clearStagedInternalUpdate() },
                onOpenZipTab = { onSwitchSection(5) },
                exportMergedJson = { vm.exportMergedOtaJsonString() },
                buildAiPrompt = { vm.getAiUpdatePromptTemplate() },
                onExportResult = { msg -> vm.setOnlineBanner(msg) }
            )

            StudioGithubOtaPanel(
                currentUrl = otaState.feedUrl,
                currentPayload = otaPayload ?: RemoteLiveContentPayload(),
                strings = strings,
                onSaveUrlAndSync = { vm.setAndSyncOtaFeedUrl(it) },
                onUpdatePayload = { vm.updateDraftOtaPayload(it) },
                exportJson = { vm.exportOtaJsonString(it) },
                onCopied = { vm.setOnlineBanner(strings.devCopiedJsonNotice) }
            )

            if (isDeveloper) {
                StudioCloudEventsPanel(
                    eventsState = adminEventsState,
                    strings = strings,
                    onSeed = { vm.adminSeedDefaultEvents() },
                    onPublish = { vm.adminUpsertEvent(it) },
                    onDelete = { vm.adminDeleteEvent(it) }
                )
            } else {
                AdminLockedNotice(
                    isAr = isAr,
                    userEmail = userEmail,
                    isDeveloperEmail = isDeveloperEmail,
                    strings = strings,
                    isBusy = isSigningIn,
                    onResendVerification = { vm.resendEmailVerification() },
                    onRefreshVerification = { vm.refreshUserVerification(silent = false) },
                    onOpenAuth = { vm.openAuthPrompt() }
                )
            }
        }

        else -> {
            // Analytics & Security (Real Telemetry Canvas Chart + Allowlist + Full Audit Log)
            val totalOutcomes = (profile.levelWins + profile.levelFails).coerceAtLeast(1)
            val winRatePct = (profile.levelWins * 100f / totalOutcomes).toInt()
            val chartBars = remember(profile) {
                listOf(
                    (if (isAr) "فوز" else "Wins") to profile.levelWins.toFloat(),
                    (if (isAr) "خسارة" else "Fails") to profile.levelFails.toFloat(),
                    (if (isAr) "نجوم" else "Stars") to profile.totalStars.toFloat(),
                    (if (isAr) "كوابيس" else "Nightmares") to profile.clearedNightmares.size.toFloat(),
                    (if (isAr) "جلسات" else "Sessions") to profile.sessionsPlayed.toFloat()
                )
            }

            RoyalPanel(borderColor = RoyalColors.Cyan.copy(alpha = 0.65f)) {
                Text(
                    text = if (isAr) "التحليلات الحقيقية (بدون بيانات وهمية)" else "Real Telemetry Analytics (Zero Mock Data)",
                    style = MaterialTheme.typography.titleMedium,
                    color = RoyalColors.Cyan
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "${if (isAr) "نسبة الفوز الفعلية" else "Actual Win Rate"}: $winRatePct% (${profile.levelWins}/${profile.levelAttempts})",
                    style = MaterialTheme.typography.labelLarge,
                    color = RoyalColors.GoldBright
                )
                Spacer(Modifier.height(10.dp))
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                        .background(RoyalColors.NavyDeep.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                        .padding(12.dp)
                ) {
                    val maxVal = chartBars.maxOf { it.second }.coerceAtLeast(1f)
                    val slotW = size.width / chartBars.size
                    val barW = slotW * 0.56f
                    val colors = listOf(RoyalColors.Emerald, RoyalColors.Crimson, RoyalColors.GoldBright, RoyalColors.Amethyst, RoyalColors.Cyan)
                    chartBars.forEachIndexed { idx, (_, value) ->
                        val ratio = (value / maxVal).coerceIn(0.05f, 1f)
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

            RoyalPanel(borderColor = RoyalColors.Emerald.copy(alpha = 0.5f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Security, contentDescription = null, tint = RoyalColors.Emerald)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (isAr) "الأمان وقائمة المشرفين" else "Security & Admin Allowlist",
                        style = MaterialTheme.typography.titleMedium,
                        color = RoyalColors.Emerald
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "${if (isAr) "بريد المشرف المصرح به" else "Authorized Admin Allowlist"}: ${AuthHelper.DEVELOPER_ADMIN_EMAILS.joinToString(", ")}",
                    style = MaterialTheme.typography.bodySmall,
                    color = RoyalColors.Cream
                )
                Text(
                    text = "${if (isAr) "الحساب الحالي" else "Current Session"}: ${userEmail ?: (if (isAr) "ضيف محلي" else "Guest")}",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (isDeveloper) RoyalColors.Emerald else RoyalColors.Amber
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "${if (isAr) "سجل العمليات الكامل" else "Audit Log Entries"} (${devAuditLog.size})",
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
            }
        }
    }
}

@Composable
private fun AdminLockedNotice(
    isAr: Boolean,
    userEmail: String?,
    isDeveloperEmail: Boolean,
    strings: com.example.relics.i18n.GameStrings,
    isBusy: Boolean,
    onResendVerification: () -> Unit,
    onRefreshVerification: () -> Unit,
    onOpenAuth: () -> Unit
) {
    val awaitingVerification = !userEmail.isNullOrBlank() && isDeveloperEmail
    val accentColor = if (awaitingVerification) RoyalColors.Amber else RoyalColors.Crimson

    RoyalPanel(borderColor = accentColor.copy(alpha = 0.72f)) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (awaitingVerification) Icons.Filled.Security else Icons.Filled.Lock,
                    contentDescription = null,
                    tint = accentColor
                )
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (awaitingVerification) {
                            strings.devUnverifiedTitle
                        } else if (isAr) {
                            "قسم خادم السحابة محجوب (للمطور المصرح فقط)"
                        } else {
                            "Cloud Server Tab Locked (Authorized Admin Only)"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        color = accentColor
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = if (awaitingVerification) {
                            strings.devUnverifiedBody(userEmail.orEmpty())
                        } else if (isAr) {
                            "الحساب الحالي (${userEmail ?: "ضيف"}) لا يملك صلاحية التعديل السحابي. يمكنك استخدام الأدوات المحلية كاملة بدون قيود."
                        } else {
                            "Signed account (${userEmail ?: "Guest"}) is not in the Firestore admin allowlist. All local Studio & ZIP tools remain fully available."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = RoyalColors.CreamMuted
                    )
                }
            }

            if (awaitingVerification) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    RoyalButton(
                        text = strings.resendVerificationButton,
                        onClick = onResendVerification,
                        enabled = !isBusy,
                        modifier = Modifier.weight(1f),
                        tone = RoyalButtonTone.GOLD,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                        testTag = "dev_resend_verification_button"
                    )
                    RoyalButton(
                        text = strings.refreshVerificationButton,
                        onClick = onRefreshVerification,
                        enabled = !isBusy,
                        modifier = Modifier.weight(1f),
                        tone = RoyalButtonTone.EMERALD,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                        testTag = "dev_refresh_verification_button"
                    )
                }
            } else {
                RoyalButton(
                    text = strings.signInButton,
                    onClick = onOpenAuth,
                    modifier = Modifier.fillMaxWidth(),
                    tone = RoyalButtonTone.CYAN,
                    testTag = "dev_locked_signin_button"
                )
            }
        }
    }
}

@Composable
private fun StudioKpiTile(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = RoyalColors.NavyCard,
        border = BorderStroke(1.2.dp, accent.copy(alpha = 0.5f))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(value, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold), color = accent)
            Text(label, style = MaterialTheme.typography.labelSmall, color = RoyalColors.CreamMuted)
        }
    }
}

@Composable
private fun StudioCloudConfigPanel(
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

    RoyalPanel(borderColor = RoyalColors.Cyan.copy(alpha = 0.6f)) {
        Text(strings.devTabConfig, style = MaterialTheme.typography.titleMedium, color = RoyalColors.Cyan)
        Spacer(Modifier.height(8.dp))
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

    RoyalPanel(borderColor = RoyalColors.Gold.copy(alpha = 0.55f)) {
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
                color = RoyalColors.NavyCard,
                border = BorderStroke(1.dp, RoyalColors.Gold.copy(alpha = 0.3f)),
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

    RoyalPanel(borderColor = RoyalColors.Amethyst.copy(alpha = 0.55f)) {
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
    strings: com.example.relics.i18n.GameStrings,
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
                        if (nameIdx >= 0) {
                            displayName = cursor.getString(nameIdx) ?: displayName
                        }
                        if (sizeIdx >= 0 && !cursor.isNull(sizeIdx)) {
                            fileSize = cursor.getLong(sizeIdx)
                        }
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

    RoyalPanel(borderColor = RoyalColors.Emerald.copy(alpha = 0.72f)) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.SystemUpdateAlt,
                    contentDescription = null,
                    tint = RoyalColors.Emerald
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = strings.internalUpdateTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = RoyalColors.Emerald
                )
            }
            Text(
                text = strings.internalUpdateDesc,
                style = MaterialTheme.typography.bodySmall,
                color = RoyalColors.CreamMuted
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                RoyalButton(
                    text = strings.internalUpdatePickButton,
                    onClick = {
                        pickUpdateLauncher.launch(
                            arrayOf("application/json", "application/zip", "application/octet-stream", "*/*")
                        )
                    },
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
                    Text(
                        text = statusMessage,
                        style = MaterialTheme.typography.labelMedium,
                        color = RoyalColors.Cream,
                        modifier = Modifier.padding(10.dp)
                    )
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
                val kbVal = ((stagedUpdate.fileSizeBytes.coerceAtLeast(256L)) / 102.4).toInt() / 10.0
                val sizeText = if (kbVal >= 1024.0) {
                    String.format(java.util.Locale.US, "%.1f MB", kbVal / 1024.0)
                } else {
                    String.format(java.util.Locale.US, "%.1f KB", kbVal.coerceAtLeast(0.5))
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = RoyalColors.NavyCard,
                    border = BorderStroke(1.2.dp, RoyalColors.Cyan.copy(alpha = 0.65f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stagedUpdate.fileName,
                                style = MaterialTheme.typography.titleSmall,
                                color = RoyalColors.Cream,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "$sizeText • Rev #${diff.previousRevision} → #${diff.newRevision}",
                                style = MaterialTheme.typography.labelMedium,
                                color = RoyalColors.Cyan
                            )
                        }

                        if (diff.totalLevelChanges > 0) {
                            val lvSample = (diff.addedLevelNumbers + diff.updatedLevelNumbers).distinct().sorted().take(6)
                            val lvHint = if (lvSample.isNotEmpty()) " (${lvSample.joinToString(", ")})" else ""
                            Text(
                                text = strings.inGameUpdateAddedLevels(diff.totalLevelChanges) + lvHint,
                                style = MaterialTheme.typography.bodySmall,
                                color = RoyalColors.GoldBright
                            )
                        }
                        if (diff.totalEventChanges > 0) {
                            Text(
                                text = strings.inGameUpdateAddedEvents(diff.totalEventChanges),
                                style = MaterialTheme.typography.bodySmall,
                                color = RoyalColors.Emerald
                            )
                        }
                        if (diff.totalExtraChanges > 0) {
                            Text(
                                text = strings.inGameUpdateAddedExtras(diff.totalExtraChanges),
                                style = MaterialTheme.typography.bodySmall,
                                color = RoyalColors.Amethyst
                            )
                        }
                        if (diff.hasFeaturedCampaignChange) {
                            val allIncomingCampaigns = buildList {
                                stagedUpdate.incomingPayload.featuredCampaign?.let { add(it) }
                                addAll(stagedUpdate.incomingPayload.featuredCampaigns)
                            }.distinctBy { it.id }
                            val fcTitle = allIncomingCampaigns.joinToString(" • ") { fc ->
                                if (isAr) fc.titleAr else fc.titleEn
                            }
                            Text(
                                text = strings.inGameUpdateMajorEvent(fcTitle),
                                style = MaterialTheme.typography.bodySmall,
                                color = RoyalColors.GoldBright
                            )
                        }
                        if (diff.hasConfigChanges) {
                            Text(
                                text = "• ${strings.inGameUpdateConfigChanged}",
                                style = MaterialTheme.typography.bodySmall,
                                color = RoyalColors.Cyan
                            )
                        }

                        stagedUpdate.warnings.take(3).forEach { w ->
                            Text(
                                text = "• $w",
                                style = MaterialTheme.typography.labelSmall,
                                color = RoyalColors.Amber
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = strings.internalUpdateMergeTitle,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = RoyalColors.Cream
                                )
                                Text(
                                    text = strings.internalUpdateMergeHint,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = RoyalColors.CreamMuted
                                )
                            }
                            Switch(
                                checked = mergeIncremental,
                                onCheckedChange = { mergeIncremental = it },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = RoyalColors.NavyDeep,
                                    checkedTrackColor = RoyalColors.Emerald
                                )
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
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

