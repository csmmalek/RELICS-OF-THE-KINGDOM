package com.example.relics.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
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
import com.example.relics.ui.components.RoyalCircleIconButton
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

// Pruned 6 focused management sections + Home Dashboard (Image-2 Theme)
private val STUDIO_SECTIONS = listOf(
    StudioNavItem(0, "الرئيسية", "Home", "ملخص المملكه", "Overview", Icons.Filled.Dashboard, Color(0xFF4A198D), Color(0xFF280D58)),
    StudioNavItem(1, "اللاعبون والباند", "Players & Bans", "بحث • تعديل • حظر • بلاغات", "Edit • Gift • Ban • Reports", Icons.Filled.People, Color(0xFF6B28C9), Color(0xFF39127A)),
    StudioNavItem(2, "المراحل و GitHub", "Stages & GitHub", "رفع مباشر • محرر • ZIP", "Direct Push • Editor • ZIP", Icons.Filled.CloudUpload, Color(0xFFD68910), Color(0xFF7D4808), isLiveBadge = true),
    StudioNavItem(3, "أكواد الهدايا", "Gift Codes", "إنشاء • تتبع • إلغاء", "Create • Track • Revoke", Icons.Filled.Redeem, Color(0xFF1F5EC9), Color(0xFF0E3073)),
    StudioNavItem(4, "البريد العام", "Public Mail", "إشعارات • أكواد • مكافآت", "Notices • Codes • Rewards", Icons.Filled.Email, Color(0xFF138D52), Color(0xFF0A4F2C)),
    StudioNavItem(5, "الأحداث والاقتصاد", "Events & Economy", "مضاعفات • مواسم • فعاليات", "Multipliers • Events", Icons.Filled.Event, Color(0xFF0F7C9E), Color(0xFF073E59)),
    StudioNavItem(6, "الإحصائيات والنسخ", "Stats & Backup", "تحليلات • أمان • JSON", "Telemetry • Security • JSON", Icons.Filled.Analytics, Color(0xFF6629B3), Color(0xFF1B574A))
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

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF1F0A3F), Color(0xFF13062A), Color(0xFF0D0420))
                )
            )
    ) {
        // Image-2 Subtle Painted Purple Castle Silhouette Skyline
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp)
                .align(Alignment.TopCenter)
        ) {
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(Color(0xFF7B2FFF).copy(alpha = 0.28f), Color.Transparent)
                ),
                radius = size.width * 0.52f,
                center = Offset(size.width * 0.72f, size.height * 0.45f)
            )
            val skyline = Path().apply {
                moveTo(0f, size.height)
                lineTo(0f, size.height * 0.76f)
                lineTo(size.width * 0.08f, size.height * 0.60f)
                lineTo(size.width * 0.14f, size.height * 0.72f)
                lineTo(size.width * 0.62f, size.height * 0.72f)
                lineTo(size.width * 0.68f, size.height * 0.34f)
                lineTo(size.width * 0.73f, size.height * 0.14f)
                lineTo(size.width * 0.78f, size.height * 0.36f)
                lineTo(size.width * 0.85f, size.height * 0.24f)
                lineTo(size.width * 0.91f, size.height * 0.44f)
                lineTo(size.width, size.height * 0.62f)
                lineTo(size.width, size.height)
                close()
            }
            drawPath(
                path = skyline,
                color = Color(0xFF3E1978).copy(alpha = 0.34f)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            // Image-2 Royal Purple Crown Header + "Server Online" Green Pill
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                RoyalCircleIconButton(
                    icon = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = strings.backButton,
                    onClick = { vm.closeDevConsole() },
                    containerColor = Color(0xFF281054),
                    borderColor = RoyalColors.GoldBright.copy(alpha = 0.75f),
                    size = 44.dp,
                    testTag = "studio_back_button"
                )

                // Arched Purple-Gold Crown Plaque
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Color(0xFF2A0F5C),
                    border = BorderStroke(1.6.dp, RoyalColors.GoldBright),
                    modifier = Modifier.weight(1f).padding(horizontal = 8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Image(
                            painter = painterResource(R.drawable.sp3d_royal_crown),
                            contentDescription = null,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(Modifier.width(6.dp))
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

                // Glowing Green "Server Online" Pill
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(0xFF103F2A),
                    border = BorderStroke(1.2.dp, RoyalColors.Emerald)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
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
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 4.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = RoyalColors.EmeraldDeep,
                    border = BorderStroke(1.dp, RoyalColors.Emerald)
                ) {
                    Text(
                        text = statusBanner.orEmpty(),
                        style = MaterialTheme.typography.labelMedium,
                        color = RoyalColors.Cream,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }

            BoxWithConstraints(modifier = Modifier.weight(1f).fillMaxWidth()) {
                val useRail = maxWidth >= 720.dp

                if (useRail) {
                    Row(modifier = Modifier.fillMaxSize()) {
                        NavigationRail(
                            containerColor = Color(0xFF170733),
                            modifier = Modifier.fillMaxHeight().navigationBarsPadding()
                        ) {
                            STUDIO_SECTIONS.forEach { sec ->
                                NavigationRailItem(
                                    selected = selectedSection == sec.id,
                                    onClick = { selectedSection = sec.id },
                                    icon = { Icon(sec.icon, contentDescription = null, tint = if (selectedSection == sec.id) RoyalColors.GoldBright else RoyalColors.CreamMuted) },
                                    label = {
                                        Text(
                                            text = if (isAr) sec.titleAr else sec.titleEn,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            color = if (selectedSection == sec.id) RoyalColors.GoldBright else RoyalColors.CreamMuted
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

                        // Image-2 Bottom Floating Dark-Purple Crown Dock
                        Image2BottomCrownDock(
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
            // Image-2 Welcome Banner
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Color(0xFF2B1059).copy(alpha = 0.92f),
                border = BorderStroke(1.5.dp, RoyalColors.GoldBright.copy(alpha = 0.72f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF42188A))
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
                            color = RoyalColors.Cream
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
                        color = Color(0xFF190838),
                        border = BorderStroke(1.dp, RoyalColors.Gold.copy(alpha = 0.65f)),
                        modifier = Modifier.defaultMinSize(minHeight = 44.dp).testTag("dash_analytics")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.Analytics, contentDescription = null, tint = RoyalColors.GoldBright, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(if (isAr) "التفاصيل" else "Stats", style = MaterialTheme.typography.labelSmall, color = RoyalColors.GoldBright)
                        }
                    }
                }
            }

            // 4 Real Telemetry KPI Cards (100% Live Data - Zero Mock Data)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Image2KpiCard(
                    label = if (isAr) "اللاعبون" else "Players",
                    value = usersCount.toString(),
                    accent = RoyalColors.Amethyst,
                    modifier = Modifier.weight(1f)
                )
                Image2KpiCard(
                    label = if (isAr) "المراحل" else "Stages",
                    value = LevelCatalog.levelCatalog.size.toString(),
                    accent = RoyalColors.GoldBright,
                    modifier = Modifier.weight(1f)
                )
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Image2KpiCard(
                    label = if (isAr) "بلاغات مفتوحة" else "Open Reports",
                    value = openReportsCount.toString(),
                    accent = if (openReportsCount > 0) RoyalColors.Crimson else RoyalColors.Emerald,
                    modifier = Modifier.weight(1f)
                )
                Image2KpiCard(
                    label = if (isAr) "العملة / OTA" else "Mult / OTA",
                    value = "x$globalMultiplier • #$otaRevision",
                    accent = RoyalColors.Cyan,
                    modifier = Modifier.weight(1f)
                )
            }

            // 6 Sculpted Gradient Menu Cards (Sections 1..6)
            val actionCards = STUDIO_SECTIONS.drop(1)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                actionCards.chunked(2).forEach { pair ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        pair.forEach { sec ->
                            Image2DashboardTile(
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
private fun Image2KpiCard(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFF210B47),
        border = BorderStroke(1.2.dp, accent.copy(alpha = 0.55f))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                color = accent,
                maxLines = 1
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = RoyalColors.CreamMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun Image2DashboardTile(
    item: StudioNavItem,
    isAr: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier
            .defaultMinSize(minHeight = 76.dp)
            .testTag("studio_tile_${item.id}"),
        shape = RoundedCornerShape(18.dp),
        color = Color.Transparent,
        border = BorderStroke(1.4.dp, RoyalColors.GoldBright.copy(alpha = 0.62f))
    ) {
        Box(
            modifier = Modifier
                .background(Brush.horizontalGradient(listOf(item.startColor, item.endColor)))
                .padding(horizontal = 12.dp, vertical = 12.dp)
        ) {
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
            Row(verticalAlignment = Alignment.CenterVertically) {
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
private fun Image2BottomCrownDock(
    selectedSection: Int,
    isAr: Boolean,
    onSelect: (Int) -> Unit
) {
    Surface(
        color = Color(0xFF1A083A),
        border = BorderStroke(1.2.dp, RoyalColors.GoldBright.copy(alpha = 0.45f)),
        shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp),
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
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

            // Raised Central Crown Home Button
            Box(
                modifier = Modifier
                    .offset(y = (-8).dp)
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.verticalGradient(
                            if (selectedSection == 0) listOf(Color(0xFF7B2FFF), Color(0xFF3A1078))
                            else listOf(Color(0xFF471B8C), Color(0xFF230A4D))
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
