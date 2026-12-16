package com.example.relics.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.ui.graphics.Brush
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CollectionsBookmark
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.relics.data.AlbumDownloadPhase
import com.example.relics.data.RelicsAlbumCatalog
import com.example.relics.data.AlbumCardSpec
import com.example.relics.data.AlbumPackSpec
import com.example.relics.firebase.RpcPackOpenResult
import com.example.relics.model.CardRarity
import com.example.relics.model.CloudUiState
import com.example.relics.model.CurrencyType
import com.example.relics.model.FriendshipStatus
import com.example.relics.model.GameLanguage
import com.example.relics.ui.components.RoyalAnimatedBackground
import com.example.relics.ui.components.RoyalButton
import com.example.relics.ui.components.RoyalButtonTone
import com.example.relics.ui.components.RoyalCircleIconButton
import com.example.relics.ui.components.RoyalDialogHeader
import com.example.relics.ui.components.RoyalPanel
import com.example.relics.ui.theme.RoyalColors
import com.example.relics.viewmodel.GameViewModel

@Composable
fun RelicsAlbumScreen(vm: GameViewModel) {
    BackHandler { vm.navigateToMainMenuDirect() }

    LaunchedEffect(Unit) {
        vm.refreshResourceStatus()
    }

    val profile by vm.profile.collectAsStateWithLifecycle()
    val settings by vm.settings.collectAsStateWithLifecycle()
    val strings by vm.strings.collectAsStateWithLifecycle()
    val downloadState by vm.albumDownloadState.collectAsStateWithLifecycle()
    val isPending by vm.isEconomyActionPending.collectAsStateWithLifecycle()
    val onlineBanner by vm.onlineStatusBanner.collectAsStateWithLifecycle()
    val isAr = settings.language == GameLanguage.AR

    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var selectedSetId by rememberSaveable { mutableStateOf(RelicsAlbumCatalog.SETS.first().setId) }
    var inspectedCard by remember { mutableStateOf<AlbumCardSpec?>(null) }

    val collectedTotal = RelicsAlbumCatalog.CARDS.count { (profile.albumCardCounts[it.cardId] ?: 0) > 0 }

    RoyalAnimatedBackground(
        graphicsQuality = settings.graphicsQuality,
        reduceMotion = settings.reduceMotion
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier.widthIn(max = 900.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        RoyalCircleIconButton(
                            icon = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = strings.backButton,
                            onClick = { vm.navigateToMainMenuDirect() },
                            testTag = "album_back_button"
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.relicsAlbumTitle,
                                style = MaterialTheme.typography.titleLarge,
                                color = RoyalColors.GoldBright,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = strings.relicsAlbumSubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = RoyalColors.CreamMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        AlbumStatPill("$collectedTotal/72", RoyalColors.GoldBright, R.drawable.ext_card_back)
                        AlbumStatPill("${profile.relicShards}", RoyalColors.Cyan, R.drawable.ext_ic_rs)
                    }
                }

                if (!onlineBanner.isNullOrBlank()) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = RoyalColors.NavyElevated.copy(alpha = 0.92f),
                        border = BorderStroke(1.dp, RoyalColors.Gold.copy(alpha = 0.7f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = onlineBanner.orEmpty(),
                            style = MaterialTheme.typography.labelLarge,
                            color = RoyalColors.Cream,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }

                // Mandatory Download Gate: Do not allow entering Album tabs until all 115 assets are verified
                if (downloadState.phase != AlbumDownloadPhase.READY) {
                    Box(
                        modifier = Modifier.fillMaxWidth().weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        RoyalPanel(
                            borderColor = if (downloadState.phase == AlbumDownloadPhase.FAILED) RoyalColors.Crimson else RoyalColors.GoldBright,
                            containerColor = RoyalColors.NavyCard,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Download,
                                    contentDescription = strings.albumDownloadGateTitle,
                                    tint = RoyalColors.GoldBright,
                                    modifier = Modifier.size(48.dp)
                                )
                                Text(
                                    text = strings.albumDownloadGateTitle,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = RoyalColors.GoldBright
                                )
                                Text(
                                    text = strings.albumDownloadGateDesc,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = RoyalColors.CreamMuted
                                )
                                LinearProgressIndicator(
                                    progress = { downloadState.progressFraction },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(10.dp)
                                        .clip(RoundedCornerShape(6.dp)),
                                    color = RoyalColors.Emerald,
                                    trackColor = RoyalColors.NavyDeep
                                )
                                Text(
                                    text = "${downloadState.completedFiles} / ${downloadState.totalFiles} • ${downloadState.currentFile}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = RoyalColors.Cyan,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (downloadState.phase == AlbumDownloadPhase.DOWNLOADING) {
                                    CircularProgressIndicator(color = RoyalColors.GoldBright, modifier = Modifier.size(30.dp))
                                } else {
                                    if (downloadState.phase == AlbumDownloadPhase.FAILED) {
                                        Text(
                                            text = downloadState.errorMessage.orEmpty(),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = RoyalColors.Crimson
                                        )
                                    }
                                    RoyalButton(
                                        text = strings.albumDownloadRetry,
                                        onClick = { vm.openSettings() },
                                        tone = RoyalButtonTone.GOLD,
                                        icon = Icons.Filled.Settings,
                                        testTag = "album_open_settings_button"
                                    )
                                }
                            }
                        }
                    }
                    return@RoyalAnimatedBackground
                }

                // Grand Prize header (Kingdom Collection style)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(Brush.verticalGradient(listOf(Color(0xFF8A1646), Color(0xFF5A0C30))))
                        .border(
                            2.dp,
                            if (collectedTotal == 72) RoyalColors.GoldBright else RoyalColors.Gold.copy(alpha = 0.8f),
                            RoundedCornerShape(20.dp)
                        )
                        .padding(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Image(painter = painterResource(R.drawable.ui_coin), contentDescription = null, modifier = Modifier.size(34.dp))
                            Text("5000", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold), color = Color.White)
                        }
                        Image(painter = painterResource(R.drawable.obj_crown_gold), contentDescription = null, modifier = Modifier.size(52.dp))
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Image(painter = painterResource(R.drawable.ui_cash), contentDescription = null, modifier = Modifier.size(38.dp))
                            Text("250 RS", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold), color = Color.White)
                        }
                    }
                    Text(
                        text = strings.albumGrandRewardTitle,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = RoyalColors.GoldBright
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(22.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFF14204F))
                                .border(1.5.dp, RoyalColors.Gold, RoundedCornerShape(12.dp))
                                .padding(2.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth((collectedTotal / 72f).coerceIn(0.04f, 1f))
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Brush.horizontalGradient(listOf(Color(0xFF2BD66B), Color(0xFF9BEA4A))))
                            )
                            Text(
                                text = "$collectedTotal/72",
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = Color.White
                            )
                        }
                        val canClaimGrand = collectedTotal == RelicsAlbumCatalog.CARDS.size && !profile.albumGrandRewardClaimed && !isPending
                        RoyalButton(
                            text = if (profile.albumGrandRewardClaimed) strings.claimed else strings.claim,
                            onClick = { vm.claimAlbumGrandReward() },
                            enabled = canClaimGrand,
                            tone = if (canClaimGrand) RoyalButtonTone.GOLD else RoyalButtonTone.NAVY,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            testTag = "album_claim_grand_button"
                        )
                    }
                }

                // 3 Tabs
                val tabTitles = listOf(strings.albumSetsTab, strings.albumPacksTab, strings.albumTradeTab)
                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = RoyalColors.NavyCard,
                    contentColor = RoyalColors.GoldBright,
                    indicator = { tabPositions ->
                        if (selectedTab < tabPositions.size) {
                            TabRowDefaults.SecondaryIndicator(
                                modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                                color = RoyalColors.GoldBright
                            )
                        }
                    },
                    modifier = Modifier.clip(RoundedCornerShape(14.dp))
                ) {
                    tabTitles.forEachIndexed { idx, title ->
                        Tab(
                            selected = selectedTab == idx,
                            onClick = { selectedTab = idx },
                            modifier = Modifier.defaultMinSize(minHeight = 48.dp).testTag("album_tab_$idx"),
                            text = {
                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selectedTab == idx) RoyalColors.GoldBright else RoyalColors.CreamMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        )
                    }
                }

                Box(modifier = Modifier.fillMaxWidth().weight(1f)) {
                    when (selectedTab) {
                        0 -> AlbumSetsTab(
                            vm = vm,
                            selectedSetId = selectedSetId,
                            onSelectSet = { selectedSetId = it },
                            onInspectCard = { inspectedCard = it }
                        )
                        1 -> AlbumPacksTab(vm = vm)
                        else -> AlbumTradeTab(vm = vm)
                    }
                }
            }
        }
    }

    inspectedCard?.let { card ->
        val ownedCount = profile.albumCardCounts[card.cardId] ?: 0
        val craftCost = RelicsAlbumCatalog.craftCostShards(card.rarity)
        val canCraft = profile.relicShards >= craftCost && !isPending
        Dialog(onDismissRequest = { inspectedCard = null }) {
            RoyalPanel(borderColor = rarityAccentColor(card.rarity)) {
                RoyalDialogHeader(
                    title = if (isAr) card.nameAr else card.nameEn,
                    subtitle = "${card.rarity.name} • ${strings.albumDuplicatesCount(ownedCount)}",
                    onClose = { inspectedCard = null },
                    closeContentDescription = strings.close,
                    accentColor = rarityAccentColor(card.rarity),
                    closeTestTag = "album_card_detail_close"
                )
                Spacer(Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp),
                    contentAlignment = Alignment.Center
                ) {
                    val frameRes = when (card.rarity) {
                        CardRarity.COMMON -> null
                        CardRarity.RARE -> R.drawable.ui_frame_violet
                        CardRarity.EPIC -> R.drawable.ui_frame_crystal
                        else -> R.drawable.ui_frame_pink
                    }
                    if (frameRes == null) {
                        AlbumCardArtworkLayered(
                            card = card,
                            ownedCount = ownedCount,
                            getBitmap = { vm.getCachedAlbumBitmap(it) },
                            modifier = Modifier.width(160.dp).aspectRatio(768f / 1075f)
                        )
                    } else {
                        // نافذة الإطار (نسب مقاسة من الصورة): violet / crystal / pink
                        val win = when (card.rarity) {
                            CardRarity.RARE -> floatArrayOf(0.201f, 0.797f, 0.163f, 0.836f, 552f / 827f)
                            CardRarity.EPIC -> floatArrayOf(0.241f, 0.757f, 0.172f, 0.829f, 552f / 690f)
                            else -> floatArrayOf(0.279f, 0.732f, 0.203f, 0.797f, 552f / 690f)
                        }
                        BoxWithConstraints(modifier = Modifier.fillMaxHeight().aspectRatio(win[4])) {
                            AlbumCardArtworkLayered(
                                card = card,
                                ownedCount = ownedCount,
                                getBitmap = { vm.getCachedAlbumBitmap(it) },
                                modifier = Modifier
                                    .offset(x = maxWidth * win[0], y = maxHeight * win[2])
                                    .size(width = maxWidth * (win[1] - win[0]), height = maxHeight * (win[3] - win[2]))
                            )
                            Image(
                                painter = painterResource(frameRes),
                                contentDescription = null,
                                contentScale = ContentScale.FillBounds,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    text = if (isAr) card.loreAr else card.loreEn,
                    style = MaterialTheme.typography.bodyMedium,
                    color = RoyalColors.Cream
                )
                Spacer(Modifier.height(12.dp))
                RoyalButton(
                    text = strings.albumCraftButton(craftCost),
                    onClick = { vm.craftAlbumCard(card.cardId) },
                    enabled = canCraft,
                    modifier = Modifier.fillMaxWidth(),
                    tone = if (canCraft) RoyalButtonTone.EMERALD else RoyalButtonTone.NAVY,
                    icon = Icons.Filled.AutoAwesome,
                    testTag = "album_craft_card_${card.cardId}"
                )
            }
        }
    }
}

@Composable
private fun AlbumStatPill(text: String, accent: Color, iconRes: Int? = null) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = RoyalColors.NavyCard,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.65f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            if (iconRes != null) {
                Image(
                    painter = painterResource(iconRes),
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = accent
            )
        }
    }
}

@Composable
private fun AlbumSetsTab(
    vm: GameViewModel,
    selectedSetId: String,
    onSelectSet: (String) -> Unit,
    onInspectCard: (AlbumCardSpec) -> Unit
) {
    val profile by vm.profile.collectAsStateWithLifecycle()
    val settings by vm.settings.collectAsStateWithLifecycle()
    val strings by vm.strings.collectAsStateWithLifecycle()
    val isPending by vm.isEconomyActionPending.collectAsStateWithLifecycle()
    val isAr = settings.language == GameLanguage.AR

    val currentSet = RelicsAlbumCatalog.SETS.firstOrNull { it.setId == selectedSetId } ?: RelicsAlbumCatalog.SETS.first()
    val setCards = remember(currentSet.setId) { RelicsAlbumCatalog.cardsForSet(currentSet.setId) }
    val ownedInSet = setCards.count { (profile.albumCardCounts[it.cardId] ?: 0) > 0 }
    val setClaimed = currentSet.setId in profile.albumClaimedSetIds

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(bottom = 16.dp)
    ) {
        items(RelicsAlbumCatalog.SETS.chunked(3), key = { row -> "setrow_" + row.first().setId }) { rowSets ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                rowSets.forEach { set ->
                    val active = set.setId == currentSet.setId
                    val setBitmap = vm.getCachedAlbumBitmap(set.iconAssetPath)
                    val setCount = RelicsAlbumCatalog.cardsForSet(set.setId).count { (profile.albumCardCounts[it.cardId] ?: 0) > 0 }
                    val tint = SET_TILE_COLORS[(set.order - 1) % SET_TILE_COLORS.size]
                    val tileShape = androidx.compose.foundation.shape.CutCornerShape(22.dp)
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(tileShape)
                            .background(Brush.verticalGradient(listOf(tint, tint.copy(alpha = 0.55f))))
                            .border(if (active) 3.dp else 1.6.dp, if (active) Color.White else RoyalColors.Gold, tileShape)
                            .clickable { onSelectSet(set.setId) }
                            .padding(horizontal = 6.dp, vertical = 8.dp)
                            .testTag("album_set_chip_${set.setId}"),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (setBitmap != null) {
                            Image(bitmap = setBitmap, contentDescription = null, contentScale = ContentScale.Fit, modifier = Modifier.size(46.dp))
                        } else {
                            Image(painter = painterResource(R.drawable.ext_card_back), contentDescription = null, modifier = Modifier.size(46.dp))
                        }
                        Text(
                            text = if (isAr) set.titleAr else set.titleEn,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = Color.White,
                            maxLines = 2,
                            minLines = 2,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                            overflow = TextOverflow.Ellipsis
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(16.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xCC0B1437))
                                .border(1.dp, RoyalColors.Gold.copy(alpha = 0.8f), RoundedCornerShape(8.dp)),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(setCount / 6f)
                                    .fillMaxHeight()
                                    .background(Color(0xFF3DDC6B))
                            )
                            Text(
                                "$setCount/6",
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = Color.White
                            )
                        }
                    }
                }
                repeat(3 - rowSets.size) { Spacer(Modifier.weight(1f)) }
            }
        }

        item {
            RoyalPanel(
                borderColor = if (ownedInSet == 6) RoyalColors.Emerald else RoyalColors.Gold.copy(alpha = 0.55f),
                containerColor = RoyalColors.NavyCard,
                contentPadding = PaddingValues(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${currentSet.order}. ${if (isAr) currentSet.titleAr else currentSet.titleEn} ($ownedInSet/6)",
                            style = MaterialTheme.typography.titleMedium,
                            color = RoyalColors.GoldBright
                        )
                        Text(
                            text = "+${currentSet.rewardRa} RA • +${currentSet.rewardRs} RS",
                            style = MaterialTheme.typography.labelMedium,
                            color = RoyalColors.Cyan
                        )
                    }
                    val canClaimSet = ownedInSet == 6 && !setClaimed && !isPending
                    RoyalButton(
                        text = if (setClaimed) strings.claimed else strings.claim,
                        onClick = { vm.claimAlbumSetReward(currentSet.setId) },
                        enabled = canClaimSet,
                        tone = if (canClaimSet) RoyalButtonTone.EMERALD else RoyalButtonTone.NAVY,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        testTag = "album_claim_set_${currentSet.setId}"
                    )
                }
            }
        }

        val cardRows = setCards.chunked(2)
        items(cardRows, key = { row -> row.joinToString("_") { it.cardId } }) { rowCards ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                rowCards.forEach { card ->
                    val owned = profile.albumCardCounts[card.cardId] ?: 0
                    val rarityColor = rarityAccentColor(card.rarity)
                    Surface(
                        onClick = { onInspectCard(card) },
                        shape = RoundedCornerShape(16.dp),
                        color = RoyalColors.NavyCard,
                        border = BorderStroke(1.5.dp, if (owned > 0) rarityColor else RoyalColors.Slate.copy(alpha = 0.45f)),
                        modifier = Modifier.weight(1f).testTag("album_card_${card.cardId}")
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            AlbumCardArtworkLayered(
                                card = card,
                                ownedCount = owned,
                                getBitmap = { vm.getCachedAlbumBitmap(it) },
                                modifier = Modifier.fillMaxWidth().aspectRatio(768f / 1075f)
                            )
                            Text(
                                text = if (isAr) card.nameAr else card.nameEn,
                                style = MaterialTheme.typography.labelLarge,
                                color = RoyalColors.Cream,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(card.rarity.name, style = MaterialTheme.typography.labelSmall, color = rarityColor)
                                Text(
                                    text = if (owned > 0) "×$owned" else strings.locked,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (owned > 0) RoyalColors.Emerald else RoyalColors.CreamMuted
                                )
                            }
                        }
                    }
                }
                if (rowCards.size == 1) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun AlbumPacksTab(vm: GameViewModel) {
    val profile by vm.profile.collectAsStateWithLifecycle()
    val settings by vm.settings.collectAsStateWithLifecycle()
    val strings by vm.strings.collectAsStateWithLifecycle()
    val isPending by vm.isEconomyActionPending.collectAsStateWithLifecycle()
    val isAr = settings.language == GameLanguage.AR

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(bottom = 16.dp)
    ) {
        items(RelicsAlbumCatalog.PACKS, key = { it.packType.name }) { pack ->
            val assetPath = if (isPending) pack.openingAssetPath else pack.closedAssetPath
            val bmp = vm.getCachedAlbumBitmap(assetPath)
            val balance = if (pack.currency == CurrencyType.RS) profile.rsBalance else profile.effectiveRa
            val canAfford = balance >= pack.price && !isPending
            RoyalPanel(
                borderColor = if (pack.currency == CurrencyType.RS) RoyalColors.Amethyst else RoyalColors.Gold.copy(alpha = 0.7f),
                containerColor = RoyalColors.NavyCard
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (bmp != null) {
                        Image(
                            bitmap = bmp,
                            contentDescription = if (isAr) pack.titleAr else pack.titleEn,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(68.dp)
                        )
                    } else {
                        Image(
                            painter = painterResource(R.drawable.ext_pack_smooth),
                            contentDescription = if (isAr) pack.titleAr else pack.titleEn,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(62.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(if (isAr) pack.titleAr else pack.titleEn, style = MaterialTheme.typography.titleMedium, color = RoyalColors.Cream)
                        Text(
                            text = if (isAr) "${pack.cardCount} بطاقات • ندرة مضمونة: ${pack.guaranteedMinRarity.name}"
                            else "${pack.cardCount} Cards • Guaranteed ${pack.guaranteedMinRarity.name}+",
                            style = MaterialTheme.typography.bodySmall,
                            color = RoyalColors.GoldBright
                        )
                    }
                    RoyalButton(
                        text = "${pack.price} ${pack.currency.name}",
                        onClick = { vm.openAlbumPack(pack.packType) },
                        enabled = canAfford,
                        tone = if (pack.currency == CurrencyType.RS) RoyalButtonTone.AMETHYST else RoyalButtonTone.GOLD,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        testTag = "album_open_pack_${pack.packType.name.lowercase()}"
                    )
                }
            }
        }
    }
}

@Composable
private fun AlbumTradeTab(vm: GameViewModel) {
    val profile by vm.profile.collectAsStateWithLifecycle()
    val settings by vm.settings.collectAsStateWithLifecycle()
    val strings by vm.strings.collectAsStateWithLifecycle()
    val trades by vm.cardTradesState.collectAsStateWithLifecycle()
    val myClansState by vm.myClansState.collectAsStateWithLifecycle()
    val clanMembersMap by vm.clanMembersMap.collectAsStateWithLifecycle()
    val friendshipsState by vm.friendshipsState.collectAsStateWithLifecycle()
    val leaderboardState by vm.leaderboardState.collectAsStateWithLifecycle()
    val user by vm.currentUser.collectAsStateWithLifecycle()
    val isPending by vm.isEconomyActionPending.collectAsStateWithLifecycle()

    val isAr = settings.language == GameLanguage.AR
    val myUid = user?.uid.orEmpty()
    val myClans = (myClansState as? CloudUiState.Success)?.data.orEmpty()
    val activeClan = myClans.firstOrNull()

    LaunchedEffect(activeClan?.id) {
        if (activeClan != null) vm.loadClanMembers(activeClan)
    }

    val leaderboard = (leaderboardState as? CloudUiState.Success)?.data.orEmpty()
    val friendships = (friendshipsState as? CloudUiState.Success)?.data.orEmpty()
    val acceptedFriendUids = friendships
        .filter { it.status == FriendshipStatus.ACCEPTED.name }
        .map { if (it.requesterUid == myUid) it.recipientUid else it.requesterUid }
    val clanMembers = activeClan?.let { clanMembersMap[it.id].orEmpty() }.orEmpty()

    val recipientOptions = remember(clanMembers, acceptedFriendUids, leaderboard, myUid) {
        val fromClan = clanMembers.filter { it.userId != myUid }.map { it.userId to it.displayName }
        val fromFriends = acceptedFriendUids.filter { uid -> fromClan.none { it.first == uid } }.map { uid ->
            val name = leaderboard.firstOrNull { it.userId == uid }?.displayName ?: uid.take(6)
            uid to name
        }
        fromClan + fromFriends
    }

    val offerableCards = remember(profile.albumCardCounts) {
        RelicsAlbumCatalog.CARDS.filter { card ->
            card.rarity != CardRarity.ROYAL && (profile.albumCardCounts[card.cardId] ?: 0) >= 2
        }
    }
    val missingCards = remember(profile.albumCardCounts) {
        RelicsAlbumCatalog.CARDS.filter { card ->
            card.rarity != CardRarity.ROYAL && (profile.albumCardCounts[card.cardId] ?: 0) == 0
        }
    }

    var selectedRecipientUid by remember(recipientOptions) { mutableStateOf(recipientOptions.firstOrNull()?.first.orEmpty()) }
    var selectedOfferId by remember(offerableCards) { mutableStateOf(offerableCards.firstOrNull()?.cardId.orEmpty()) }
    var selectedRequestId by remember(missingCards) { mutableStateOf(missingCards.firstOrNull()?.cardId.orEmpty()) }

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(bottom = 16.dp)
    ) {
        item {
            RoyalPanel(borderColor = RoyalColors.Cyan.copy(alpha = 0.7f), containerColor = RoyalColors.NavyCard) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(strings.albumTradeTab, style = MaterialTheme.typography.titleMedium, color = RoyalColors.GoldBright)
                    Text(
                        text = strings.albumDailyTradeCap(profile.dailyTradesCount, RelicsAlbumCatalog.DAILY_TRADE_CAP),
                        style = MaterialTheme.typography.labelLarge,
                        color = RoyalColors.Cyan
                    )
                }
                Spacer(Modifier.height(8.dp))

                if (recipientOptions.isEmpty()) {
                    Text(
                        text = if (isAr) "انضم إلى تحالف أو أضف أصدقاءً لتبادل البطاقات المكررة." else "Join an alliance or add friends to trade duplicate cards.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = RoyalColors.CreamMuted
                    )
                } else {
                    Text(if (isAr) "المستلم" else "Partner", style = MaterialTheme.typography.labelSmall, color = RoyalColors.CreamMuted)
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        recipientOptions.forEach { (uid, name) ->
                            FilterChip(
                                selected = selectedRecipientUid == uid,
                                onClick = { selectedRecipientUid = uid },
                                label = { Text(name) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = RoyalColors.Cyan,
                                    selectedLabelColor = RoyalColors.NavyDeep,
                                    containerColor = RoyalColors.NavyDeep,
                                    labelColor = RoyalColors.Cream
                                )
                            )
                        }
                    }

                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = if (isAr) "البطاقة المعروضة (مكرر 2+ غير ملكية)" else "Offer Card (2+ duplicates, non-Royal)",
                        style = MaterialTheme.typography.labelSmall,
                        color = RoyalColors.CreamMuted
                    )
                    if (offerableCards.isEmpty()) {
                        Text(if (isAr) "لا تملك بطاقات مكررة كافية بعد." else "No duplicate cards available to offer.", style = MaterialTheme.typography.bodySmall, color = RoyalColors.Amber)
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            offerableCards.forEach { c ->
                                FilterChip(
                                    selected = selectedOfferId == c.cardId,
                                    onClick = { selectedOfferId = c.cardId },
                                    label = { Text(if (isAr) c.nameAr else c.nameEn) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = RoyalColors.Gold,
                                        selectedLabelColor = RoyalColors.NavyDeep,
                                        containerColor = RoyalColors.NavyDeep,
                                        labelColor = RoyalColors.Cream
                                    )
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = if (isAr) "البطاقة المطلوبة" else "Request Missing Card",
                        style = MaterialTheme.typography.labelSmall,
                        color = RoyalColors.CreamMuted
                    )
                    if (missingCards.isEmpty()) {
                        Text(if (isAr) "لديك كل البطاقات غير الملكية!" else "You already own all non-Royal cards!", style = MaterialTheme.typography.bodySmall, color = RoyalColors.Emerald)
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            missingCards.take(24).forEach { c ->
                                FilterChip(
                                    selected = selectedRequestId == c.cardId,
                                    onClick = { selectedRequestId = c.cardId },
                                    label = { Text(if (isAr) c.nameAr else c.nameEn) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = RoyalColors.Emerald,
                                        selectedLabelColor = RoyalColors.NavyDeep,
                                        containerColor = RoyalColors.NavyDeep,
                                        labelColor = RoyalColors.Cream
                                    )
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                    val canPropose = selectedRecipientUid.isNotBlank() &&
                        selectedOfferId.isNotBlank() &&
                        selectedRequestId.isNotBlank() &&
                        profile.dailyTradesCount < RelicsAlbumCatalog.DAILY_TRADE_CAP &&
                        !isPending
                    RoyalButton(
                        text = if (isAr) "إرسال عرض مقايضة" else "Propose Card Trade",
                        onClick = { vm.proposeCardTrade(selectedRecipientUid, selectedOfferId, selectedRequestId) },
                        enabled = canPropose,
                        modifier = Modifier.fillMaxWidth(),
                        tone = RoyalButtonTone.GOLD,
                        icon = Icons.Filled.SwapHoriz,
                        testTag = "album_propose_trade_button"
                    )
                }
            }
        }

        items(trades, key = { it.id }) { trade ->
            val offeredSpec = RelicsAlbumCatalog.CARDS_BY_ID[trade.offeredCardId]
            val requestedSpec = RelicsAlbumCatalog.CARDS_BY_ID[trade.requestedCardId]
            val offeredName = offeredSpec?.let { if (isAr) it.nameAr else it.nameEn } ?: trade.offeredCardId
            val requestedName = requestedSpec?.let { if (isAr) it.nameAr else it.nameEn } ?: trade.requestedCardId

            RoyalPanel(borderColor = RoyalColors.Gold.copy(alpha = 0.45f), containerColor = RoyalColors.NavyCard, contentPadding = PaddingValues(12.dp)) {
                Text("${trade.proposerName} → ${trade.recipientName} • ${trade.status}", style = MaterialTheme.typography.labelLarge, color = RoyalColors.GoldBright)
                Spacer(Modifier.height(4.dp))
                Text(
                    text = if (isAr) "يعرض: $offeredName | يطلب: $requestedName" else "Offers: $offeredName | Wants: $requestedName",
                    style = MaterialTheme.typography.bodyMedium,
                    color = RoyalColors.Cream
                )
                if (trade.recipientUid == myUid && trade.status == "PENDING") {
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        RoyalButton(
                            text = strings.acceptButton,
                            onClick = { vm.respondCardTrade(trade.id, accept = true) },
                            enabled = !isPending,
                            modifier = Modifier.weight(1f),
                            tone = RoyalButtonTone.EMERALD,
                            testTag = "trade_accept_${trade.id}"
                        )
                        RoyalButton(
                            text = strings.declineButton,
                            onClick = { vm.respondCardTrade(trade.id, accept = false) },
                            enabled = !isPending,
                            modifier = Modifier.weight(1f),
                            tone = RoyalButtonTone.CRIMSON,
                            testTag = "trade_decline_${trade.id}"
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AlbumCardArtworkLayered(
    card: AlbumCardSpec,
    ownedCount: Int,
    getBitmap: (String) -> ImageBitmap?,
    modifier: Modifier = Modifier
) {
    val cardBmp = getBitmap(card.assetPath)
    val frameBmp = getBitmap(RelicsAlbumCatalog.frameLayerPath(card.rarity))
    val rarityColor = rarityAccentColor(card.rarity)

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(RoyalColors.NavyDeep)
            .alpha(if (ownedCount > 0) 1f else 0.42f),
        contentAlignment = Alignment.Center
    ) {
        if (cardBmp != null) {
            Image(
                bitmap = cardBmp,
                contentDescription = card.nameEn,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            // Cards now include baked ornate rarity frames and star rows; add a subtle outer rim only for high rarities.
            if (ownedCount > 0 && (card.rarity == CardRarity.LEGENDARY || card.rarity == CardRarity.ROYAL || card.rarity == CardRarity.EPIC)) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .border(
                            width = if (card.rarity == CardRarity.ROYAL) 1.5.dp else 1.dp,
                            color = rarityColor.copy(alpha = if (card.rarity == CardRarity.ROYAL) 0.8f else 0.55f),
                            shape = RoundedCornerShape(12.dp)
                        )
                )
            }
        } else {
            Image(
                painter = painterResource(R.drawable.ext_card_back),
                contentDescription = card.nameEn,
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(44.dp)
            )
            if (frameBmp != null) {
                Image(
                    bitmap = frameBmp,
                    contentDescription = null,
                    contentScale = ContentScale.FillBounds,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .border(2.dp, rarityColor, RoundedCornerShape(12.dp))
                )
            }
        }

        if (ownedCount <= 0) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(RoyalColors.NavyDeep.copy(alpha = 0.8f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.Lock, contentDescription = null, tint = RoyalColors.CreamMuted, modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
fun PackOpenResultDialog(
    result: RpcPackOpenResult,
    isAr: Boolean,
    getBitmap: (String) -> ImageBitmap?,
    onDismiss: () -> Unit
) {
    val packSpec = RelicsAlbumCatalog.PACKS.firstOrNull { it.packType == result.packType }
    val openedBmp = packSpec?.let { getBitmap(it.openedAssetPath) }

    Dialog(onDismissRequest = onDismiss) {
        RoyalPanel(borderColor = RoyalColors.GoldBright) {
            RoyalDialogHeader(
                title = if (isAr) "نتائج فتح الحزمة" else "Pack Rewards",
                subtitle = packSpec?.let { if (isAr) it.titleAr else it.titleEn } ?: result.packType.name,
                onClose = onDismiss,
                closeContentDescription = if (isAr) "إغلاق" else "Close",
                accentColor = RoyalColors.GoldBright,
                closeTestTag = "pack_result_close_button"
            )
            Spacer(Modifier.height(10.dp))

            // 0 = chest shakes, 1 = burst, 2 = cards revealed one by one
            var stage by remember { mutableIntStateOf(0) }
            val shake = remember { androidx.compose.animation.core.Animatable(0f) }
            val burst = remember { androidx.compose.animation.core.Animatable(0f) }
            var revealed by remember { mutableIntStateOf(0) }
            LaunchedEffect(result) {
                stage = 0
                revealed = 0
                for (i in 0 until 6) {
                    shake.animateTo(if (i % 2 == 0) 1f else -1f, androidx.compose.animation.core.tween(70))
                }
                shake.animateTo(0f, androidx.compose.animation.core.tween(60))
                stage = 1
                burst.snapTo(0f)
                burst.animateTo(1f, androidx.compose.animation.core.tween(380))
                stage = 2
                for (i in 1..result.pulledCards.size) {
                    kotlinx.coroutines.delay(260)
                    revealed = i
                }
            }

            Box(modifier = Modifier.fillMaxWidth().height(if (stage < 2) 150.dp else 72.dp), contentAlignment = Alignment.Center) {
                if (stage < 2) {
                    val b = burst.value
                    androidx.compose.foundation.Canvas(modifier = Modifier.size(150.dp)) {
                        if (b > 0f) {
                            drawCircle(
                                brush = androidx.compose.ui.graphics.Brush.radialGradient(
                                    listOf(RoyalColors.GoldBright.copy(alpha = (1f - b) * 0.9f), Color.Transparent)
                                ),
                                radius = size.minDimension * (0.3f + 0.7f * b)
                            )
                        }
                    }
                    Image(
                        painter = androidx.compose.ui.res.painterResource(com.example.R.drawable.obj_chest_gold),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .size(110.dp)
                            .graphicsLayer {
                                rotationZ = shake.value * 8f
                                val sc = 1f + 0.25f * burst.value
                                scaleX = sc
                                scaleY = sc
                                alpha = 1f - burst.value * 0.6f
                            }
                    )
                } else if (openedBmp != null) {
                    Image(
                        bitmap = openedBmp,
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(72.dp)
                    )
                }
            }
            Spacer(Modifier.height(8.dp))

            if (stage >= 2 && result.totalShardsAwarded > 0) {
                Text(
                    text = if (isAr) "تم تحويل المكررات إلى +${result.totalShardsAwarded} شظية آثار!"
                    else "Duplicates converted to +${result.totalShardsAwarded} Relic Shards!",
                    style = MaterialTheme.typography.labelLarge,
                    color = RoyalColors.Cyan
                )
                Spacer(Modifier.height(8.dp))
            }

            LazyColumn(
                modifier = Modifier.fillMaxWidth().height(280.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                itemsIndexed(result.pulledCards, key = { i, it -> "${i}_${it.cardId}_${it.isNew}_${it.shardsAwarded}" }) { index, pulled ->
                    if (index >= revealed) return@itemsIndexed
                    val appear = remember { androidx.compose.animation.core.Animatable(0f) }
                    LaunchedEffect(Unit) {
                        appear.animateTo(1f, androidx.compose.animation.core.spring(dampingRatio = 0.55f, stiffness = 320f))
                    }
                    val spec = RelicsAlbumCatalog.CARDS_BY_ID[pulled.cardId]
                    val rarityColor = rarityAccentColor(pulled.rarity)
                    Box(
                        modifier = Modifier.graphicsLayer {
                            val v = appear.value
                            scaleX = 0.6f + 0.4f * v
                            scaleY = 0.6f + 0.4f * v
                            alpha = v.coerceIn(0f, 1f)
                            rotationY = (1f - v) * 70f
                        }
                    ) {
                    RoyalPanel(
                        borderColor = rarityColor,
                        containerColor = RoyalColors.NavyCard,
                        contentPadding = PaddingValues(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (spec != null) {
                                AlbumCardArtworkLayered(
                                    card = spec,
                                    ownedCount = 1,
                                    getBitmap = getBitmap,
                                    modifier = Modifier.width(46.dp).aspectRatio(768f / 1075f)
                                )
                                Spacer(Modifier.width(10.dp))
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = spec?.let { if (isAr) it.nameAr else it.nameEn } ?: pulled.cardId,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = RoyalColors.Cream
                                )
                                Text(
                                    text = pulled.rarity.name,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = rarityColor
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (pulled.isNew) RoyalColors.Emerald.copy(alpha = 0.25f) else RoyalColors.Cyan.copy(alpha = 0.2f)
                            ) {
                                Text(
                                    text = if (pulled.isNew) (if (isAr) "جديد!" else "NEW!") else "+${pulled.shardsAwarded} ✨",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                    color = if (pulled.isNew) RoyalColors.Emerald else RoyalColors.Cyan,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))
            RoyalButton(
                text = if (isAr) "رائع!" else "Awesome!",
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth(),
                tone = RoyalButtonTone.GOLD,
                icon = Icons.Filled.CheckCircle,
                testTag = "pack_result_ok_button"
            )
        }
    }
}

fun rarityAccentColor(rarity: CardRarity): Color = when (rarity) {
    CardRarity.COMMON -> RoyalColors.CreamMuted
    CardRarity.RARE -> RoyalColors.Cyan
    CardRarity.EPIC -> RoyalColors.Amethyst
    CardRarity.LEGENDARY -> RoyalColors.GoldBright
    CardRarity.ROYAL -> RoyalColors.Crimson
}

private val SET_TILE_COLORS = listOf(
    Color(0xFF2B6BE0), Color(0xFFC21E6B), Color(0xFF7B2CD6),
    Color(0xFFD1264B), Color(0xFF1E9A52), Color(0xFF283A8C)
)
