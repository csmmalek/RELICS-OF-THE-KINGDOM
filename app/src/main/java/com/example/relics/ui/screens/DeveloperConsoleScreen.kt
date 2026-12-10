package com.example.relics.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Redeem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.relics.data.LevelCatalog
import com.example.relics.model.CloudUiState
import com.example.relics.model.GameLanguage
import com.example.relics.ui.components.RoyalAnimatedBackground
import com.example.relics.ui.components.CloudMediaArtwork
import com.example.relics.ui.components.RoyalCircleIconButton
import com.example.relics.ui.components.RoyalPanel
import com.example.relics.ui.theme.RoyalColors
import com.example.relics.viewmodel.GameViewModel

private data class StudioNavItem(
    val id: Int,
    val titleAr: String,
    val titleEn: String,
    val subtitleAr: String,
    val subtitleEn: String,
    val icon: ImageVector,
    val startColor: Color,
    val endColor: Color,
    val isLiveBadge: Boolean = false
)

// Frozen Royalty theme sections aligned with RelicsPassScreen
private val STUDIO_SECTIONS = listOf(
    StudioNavItem(0, "الرئيسية", "Home", "ملخص المملكة", "Overview", Icons.Filled.Dashboard, RoyalColors.NavyElevated, RoyalColors.NavyDeep),
    StudioNavItem(1, "اللاعبون والباند", "Players & Bans", "بحث • تعديل • حظر • بلاغات", "Edit • Gift • Ban • Reports", Icons.Filled.People, Color(0xFF1A438A), Color(0xFF0C214D)),
    StudioNavItem(2, "المراحل و GitHub", "Stages & GitHub", "رفع مباشر • محرر • ZIP", "Direct Push • Editor • ZIP", Icons.Filled.CloudUpload, Color(0xFF9C6615), Color(0xFF4F3108), isLiveBadge = true),
    StudioNavItem(3, "أكواد الهدايا", "Gift Codes", "إنشاء • تتبع • إلغاء", "Create • Track • Revoke", Icons.Filled.Redeem, Color(0xFF1F5EC9), Color(0xFF0E3073)),
    StudioNavItem(4, "البريد العام", "Public Mail", "إشعارات • أكواد • مكافآت", "Notices • Codes • Rewards", Icons.Filled.Email, Color(0xFF137D5B), Color(0xFF0A4331)),
    StudioNavItem(5, "الأحداث والاقتصاد", "Events & Economy", "مضاعفات • مواسم • فعاليات", "Multipliers • Events", Icons.Filled.Event, Color(0xFF0F6B94), Color(0xFF083952)),
    StudioNavItem(6, "الإحصائيات والنسخ", "Stats & Backup", "تحليلات • أمان • JSON", "Telemetry • Security • JSON", Icons.Filled.Analytics, Color(0xFF28468E), Color(0xFF11214A))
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
    val adminUsersState by vm.adminUsersState.collectAsStateWithLifecycle()
    val reports by vm.adminSupportReportsState.collectAsStateWithLifecycle()
    val remoteConfig by vm.remoteConfig.collectAsStateWithLifecycle()
    val otaState by vm.otaState.collectAsStateWithLifecycle()
    val statusBanner by vm.onlineStatusBanner.collectAsStateWithLifecycle()

    val isAr = settings.language == GameLanguage.AR
    var selectedSection by rememberSaveable { mutableIntStateOf(0) }
    val users = (adminUsersState as? CloudUiState.Success)?.data.orEmpty()
    val openReportsCount = reports.count { it.status == "OPEN" }

    RoyalAnimatedBackground(
        graphicsQuality = settings.graphicsQuality,
        reduceMotion = settings.reduceMotion
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            // Frozen Royalty Header matching RelicsPassScreen
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                RoyalCircleIconButton(
                    icon = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = strings.backButton,
                    onClick = { vm.closeDevConsole() },
                    containerColor = RoyalColors.NavyCard,
                    borderColor = RoyalColors.GoldBright.copy(alpha = 0.78f),
                    size = 44.dp,
                    testTag = "studio_back_button"
                )

                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = RoyalColors.NavyCard.copy(alpha = 0.94f),
                    border = BorderStroke(1.5.dp, RoyalColors.GoldBright.copy(alpha = 0.85f)),
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Image(
                            painter = painterResource(R.drawable.sp3d_royal_crown),
                            contentDescription = null,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = strings.devConsoleTitle,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = RoyalColors.GoldBright,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Relics of the Kingdom",
                                style = MaterialTheme.typography.labelSmall,
                                color = RoyalColors.CreamMuted,
                                maxLines = 1
                            )
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = RoyalColors.EmeraldDeep.copy(alpha = 0.92f),
                    border = BorderStroke(1.2.dp, RoyalColors.Emerald)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(RoyalColors.Emerald)
                        )
                        Text(
                            text = strings.devServerOnline,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = RoyalColors.Emerald
                        )
                    }
                }
            }

            if (!statusBanner.isNullOrBlank()) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 4.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = RoyalColors.NavyElevated.copy(alpha = 0.94f),
                    border = BorderStroke(1.dp, RoyalColors.Gold.copy(alpha = 0.72f))
                ) {
                    Text(
                        text = statusBanner.orEmpty(),
                        style = MaterialTheme.typography.labelLarge,
                        color = RoyalColors.Cream,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }

            BoxWithConstraints(modifier = Modifier.weight(1f).fillMaxWidth()) {
                val useRail = maxWidth >= 720.dp

                if (useRail) {
                    Row(modifier = Modifier.fillMaxSize()) {
                        NavigationRail(
                            containerColor = RoyalColors.NavyDeep.copy(alpha = 0.92f),
                            modifier = Modifier.fillMaxHeight().navigationBarsPadding()
                        ) {
                            STUDIO_SECTIONS.forEach { sec ->
                                val isSel = selectedSection == sec.id
                                NavigationRailItem(
                                    selected = isSel,
                                    onClick = { selectedSection = sec.id },
                                    icon = {
                                        Icon(
                                            sec.icon,
                                            contentDescription = null,
                                            tint = if (isSel) RoyalColors.GoldBright else RoyalColors.CreamMuted
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = if (isAr) sec.titleAr else sec.titleEn,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            color = if (isSel) RoyalColors.GoldBright else RoyalColors.CreamMuted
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
                                .navigationBarsPadding()
                                .verticalScroll(rememberScrollState())
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            DeveloperTabRouter(
                                selectedSection = selectedSection,
                                vm = vm,
                                isAr = isAr,
                                usersCount = users.size,
                                openReportsCount = openReportsCount,
                                globalMultiplier = remoteConfig.globalCoinMultiplier,
                                otaRevision = otaState.revision,
                                onSelectSection = { selectedSection = it }
                            )
                        }
                    }
                } else {
                    Column(modifier = Modifier.fillMaxSize()) {
                        // Scrollable top quick-nav strip so ALL 7 sections (including Events & Stats) stay 1-tap reachable
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .padding(horizontal = 14.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            STUDIO_SECTIONS.forEach { sec ->
                                val isSel = selectedSection == sec.id
                                Surface(
                                    onClick = { selectedSection = sec.id },
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (isSel) RoyalColors.GoldBright else RoyalColors.NavyCard.copy(alpha = 0.88f),
                                    border = BorderStroke(
                                        1.dp,
                                        if (isSel) RoyalColors.GoldBright else RoyalColors.Cyan.copy(alpha = 0.35f)
                                    ),
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 40.dp)
                                        .testTag("studio_chip_${sec.id}")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = sec.icon,
                                            contentDescription = null,
                                            tint = if (isSel) RoyalColors.NavyDeep else RoyalColors.GoldBright,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = if (isAr) sec.titleAr else sec.titleEn,
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = if (isSel) RoyalColors.NavyDeep else RoyalColors.Cream,
                                            maxLines = 1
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
                                .padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            DeveloperTabRouter(
                                selectedSection = selectedSection,
                                vm = vm,
                                isAr = isAr,
                                usersCount = users.size,
                                openReportsCount = openReportsCount,
                                globalMultiplier = remoteConfig.globalCoinMultiplier,
                                otaRevision = otaState.revision,
                                onSelectSection = { selectedSection = it }
                            )
                        }

                        RoyalStudioBottomCrownDock(
                            selectedSection = selectedSection,
                            isAr = isAr,
                            onSelect = { selectedSection = it }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DeveloperTabRouter(
    selectedSection: Int,
    vm: GameViewModel,
    isAr: Boolean,
    usersCount: Int,
    openReportsCount: Int,
    globalMultiplier: Int,
    otaRevision: Int,
    onSelectSection: (Int) -> Unit
) {
    val strings by vm.strings.collectAsStateWithLifecycle()

    when (selectedSection) {
        0 -> {
            RoyalPanel(
                borderColor = RoyalColors.GoldBright.copy(alpha = 0.78f),
                containerColor = RoyalColors.NavyCard
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .background(RoyalColors.NavyElevated)
                            .border(1.6.dp, RoyalColors.GoldBright, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(R.drawable.sp3d_royal_crown),
                            contentDescription = null,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.devWelcomeTitle,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = RoyalColors.GoldBright
                        )
                        Text(
                            text = strings.devWelcomeSubtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = RoyalColors.CreamMuted
                        )
                    }
                    Surface(
                        onClick = { onSelectSection(6) },
                        shape = RoundedCornerShape(12.dp),
                        color = RoyalColors.NavyDeep,
                        border = BorderStroke(1.dp, RoyalColors.Cyan.copy(alpha = 0.7f)),
                        modifier = Modifier.defaultMinSize(minHeight = 44.dp).testTag("dash_analytics")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.Analytics, contentDescription = null, tint = RoyalColors.Cyan, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(if (isAr) "التفاصيل" else "Stats", style = MaterialTheme.typography.labelSmall, color = RoyalColors.Cyan)
                        }
                    }
                }
            }

            // 4 Real Telemetry KPI Cards (100% Live Data)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                RoyalStudioKpiCard(
                    label = if (isAr) "اللاعبون" else "Players",
                    value = usersCount.toString(),
                    accent = RoyalColors.Cyan,
                    modifier = Modifier.weight(1f)
                )
                RoyalStudioKpiCard(
                    label = if (isAr) "المراحل" else "Stages",
                    value = LevelCatalog.levelCatalog.size.toString(),
                    accent = RoyalColors.GoldBright,
                    modifier = Modifier.weight(1f)
                )
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                RoyalStudioKpiCard(
                    label = if (isAr) "بلاغات مفتوحة" else "Open Reports",
                    value = openReportsCount.toString(),
                    accent = if (openReportsCount > 0) RoyalColors.Crimson else RoyalColors.Emerald,
                    modifier = Modifier.weight(1f)
                )
                RoyalStudioKpiCard(
                    label = if (isAr) "العملة / OTA" else "Mult / OTA",
                    value = "x$globalMultiplier • #$otaRevision",
                    accent = RoyalColors.Gold,
                    modifier = Modifier.weight(1f)
                )
            }

            // 6 Sculpted Frozen-Royalty Menu Cards (Sections 1..6)
            val actionCards = STUDIO_SECTIONS.drop(1)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                actionCards.chunked(2).forEach { pair ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        pair.forEach { sec ->
                            RoyalStudioDashboardTile(
                                item = sec,
                                isAr = isAr,
                                onClick = { onSelectSection(sec.id) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        1 -> StudioPlayersModerationTab(vm = vm, isAr = isAr)
        2 -> StudioStagesAndGithubTab(vm = vm, isAr = isAr)
        3 -> StudioGiftCodesTab(vm = vm, isAr = isAr)
        4 -> StudioPublicMailTab(vm = vm, isAr = isAr)
        5 -> StudioEventsAndEconomyTab(vm = vm, isAr = isAr)
        else -> StudioAnalyticsSecurityTab(vm = vm, isAr = isAr)
    }
}

@Composable
private fun RoyalStudioKpiCard(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    val mediaInstalled by com.example.relics.storage.CloudMediaPackManager.state.collectAsStateWithLifecycle()
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = if (mediaInstalled.installed) Color.Transparent else RoyalColors.NavyCard,
        border = BorderStroke(if (mediaInstalled.installed) 0.dp else 1.2.dp, accent.copy(alpha = 0.6f))
    ) {
        Box {
            if (mediaInstalled.installed) CloudMediaArtwork("ice/ice_plate_md.webp", R.drawable.ext_frame_board_gold, Modifier.fillMaxSize(), contentScale = ContentScale.FillBounds)
            Column(modifier = Modifier.padding(12.dp)) {
                Text(value, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold), color = accent, maxLines = 1)
                Text(label, style = MaterialTheme.typography.labelSmall, color = RoyalColors.CreamMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
private fun RoyalStudioDashboardTile(
    item: StudioNavItem,
    isAr: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val mediaInstalled by com.example.relics.storage.CloudMediaPackManager.state.collectAsStateWithLifecycle()
    Surface(
        onClick = onClick,
        modifier = modifier
            .defaultMinSize(minHeight = 76.dp)
            .testTag("studio_tile_${item.id}"),
        shape = RoundedCornerShape(18.dp),
        color = Color.Transparent,
        border = BorderStroke(if (mediaInstalled.installed) 0.dp else 1.4.dp, RoyalColors.GoldBright.copy(alpha = 0.68f))
    ) {
        Box(
            modifier = Modifier
                .background(Brush.horizontalGradient(listOf(RoyalColors.NavySurface, RoyalColors.NavyDeep)))
        ) {
            if (mediaInstalled.installed) {
                CloudMediaArtwork(
                    path = if (item.id == 2) "ui/btn_gold.webp" else "ice/ice_plate_wide.webp",
                    fallbackRes = R.drawable.ext_frame_board_gold,
                    contentScale = ContentScale.FillBounds,
                    modifier = Modifier.fillMaxSize()
                )
            }
            if (item.isLiveBadge) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = RoyalColors.Crimson,
                    modifier = Modifier.align(Alignment.TopEnd)
                ) {
                    Text(
                        text = if (isAr) "مباشر" else "LIVE",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(item.icon, contentDescription = null, tint = RoyalColors.GoldBright, modifier = Modifier.size(26.dp))
                Spacer(Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isAr) item.titleAr else item.titleEn,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (isAr) item.subtitleAr else item.subtitleEn,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.85f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = RoyalColors.GoldBright,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun RoyalStudioBottomCrownDock(
    selectedSection: Int,
    isAr: Boolean,
    onSelect: (Int) -> Unit
) {
    val mediaInstalled by com.example.relics.storage.CloudMediaPackManager.state.collectAsStateWithLifecycle()
    Surface(
        color = if (mediaInstalled.installed) Color.Transparent else RoyalColors.NavyDeep.copy(alpha = 0.96f),
        border = BorderStroke(if (mediaInstalled.installed) 0.dp else 1.2.dp, RoyalColors.GoldBright.copy(alpha = 0.52f)),
        shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp),
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
    ) {
        Box {
            if (mediaInstalled.installed) CloudMediaArtwork("ice/ice_banner.webp", R.drawable.home_bottom_nav_bar, Modifier.fillMaxSize(), contentScale = ContentScale.FillBounds)
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
            DockIconTab(
                label = if (isAr) "المراحل" else "Stages",
                icon = Icons.Filled.CloudUpload,
                selected = selectedSection == 2,
                onClick = { onSelect(2) },
                testTag = "studio_nav_2"
            )
            DockIconTab(
                label = if (isAr) "الأكواد" else "Codes",
                icon = Icons.Filled.Redeem,
                selected = selectedSection == 3,
                onClick = { onSelect(3) },
                testTag = "studio_nav_3"
            )

            Box(
                modifier = Modifier
                    .offset(y = (-8).dp)
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.verticalGradient(
                            if (selectedSection == 0) listOf(RoyalColors.NavyElevated, RoyalColors.NavyCard)
                            else listOf(RoyalColors.NavyCard, RoyalColors.NavyDeep)
                        )
                    )
                    .border(2.dp, RoyalColors.GoldBright, CircleShape)
                    .clickable { onSelect(0) }
                    .testTag("studio_nav_0"),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(R.drawable.sp3d_royal_crown),
                    contentDescription = if (isAr) "الرئيسية" else "Home",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(32.dp)
                )
            }

            DockIconTab(
                label = if (isAr) "البريد" else "Mail",
                icon = Icons.Filled.Email,
                selected = selectedSection == 4,
                onClick = { onSelect(4) },
                testTag = "studio_nav_4"
            )
            DockIconTab(
                label = if (isAr) "اللاعبون" else "Players",
                icon = Icons.Filled.People,
                selected = selectedSection == 1,
                onClick = { onSelect(1) },
                testTag = "studio_nav_1"
            )
            }
        }
    }
}

@Composable
private fun DockIconTab(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    Column(
        modifier = Modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 4.dp)
            .testTag(testTag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (selected) RoyalColors.GoldBright else RoyalColors.CreamMuted,
            modifier = Modifier.size(21.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium
            ),
            color = if (selected) RoyalColors.GoldBright else RoyalColors.CreamMuted,
            maxLines = 1
        )
    }
}
