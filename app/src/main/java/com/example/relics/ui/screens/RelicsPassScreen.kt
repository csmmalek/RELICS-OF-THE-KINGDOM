package com.example.relics.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.annotation.DrawableRes
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.sp
import com.example.relics.ui.components.powerUpDrawableRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import com.example.R
import com.example.relics.data.PassTierSpec
import com.example.relics.data.RelicsPassCatalog
import com.example.relics.model.GameLanguage
import com.example.relics.model.PackType
import com.example.relics.model.PowerUpType
import com.example.relics.ui.components.RoyalAnimatedBackground
import com.example.relics.ui.components.RoyalButton
import com.example.relics.ui.components.RoyalButtonTone
import com.example.relics.ui.components.RoyalCircleIconButton
import com.example.relics.ui.components.RoyalPanel
import com.example.relics.ui.theme.RoyalColors
import com.example.relics.viewmodel.GameViewModel

@Composable
fun RelicsPassScreen(vm: GameViewModel) {
    BackHandler { vm.navigateToMainMenuDirect() }

    val profile by vm.profile.collectAsStateWithLifecycle()
    val settings by vm.settings.collectAsStateWithLifecycle()
    val strings by vm.strings.collectAsStateWithLifecycle()
    val isPending by vm.isEconomyActionPending.collectAsStateWithLifecycle()
    val onlineBanner by vm.onlineStatusBanner.collectAsStateWithLifecycle()
    val isAr = settings.language == GameLanguage.AR

    val currentTier = RelicsPassCatalog.currentTierForXp(profile.passXp)
    val fraction = RelicsPassCatalog.tierProgressFraction(profile.passXp)
    val xpInTier = if (currentTier >= RelicsPassCatalog.TOTAL_TIERS) {
        RelicsPassCatalog.XP_PER_TIER
    } else {
        profile.passXp.coerceAtLeast(0) % RelicsPassCatalog.XP_PER_TIER
    }
    val listState = rememberLazyListState()
    LaunchedEffect(Unit) {
        listState.scrollToItem((currentTier - 1).coerceIn(0, RelicsPassCatalog.TOTAL_TIERS - 1))
    }
    var showGift by remember { mutableStateOf(false) }

    RoyalAnimatedBackground(
        graphicsQuality = settings.graphicsQuality,
        reduceMotion = settings.reduceMotion,
        sceneRes = R.drawable.bg_scene_1
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier.widthIn(max = 640.dp).fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // ── Header ──
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Image(
                        painter = painterResource(R.drawable.ui_ic_left),
                        contentDescription = strings.backButton,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .clickable { vm.navigateToMainMenuDirect() }
                            .testTag("pass_back_button")
                    )
                    Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = if (isAr) "الممر الملكي" else "Royal Pass",
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = RoyalColors.GoldBright,
                            maxLines = 1
                        )
                        Text(
                            text = if (isAr) "✦ مغامرات أسطورية ✦" else "✦ Legendary Adventures ✦",
                            style = MaterialTheme.typography.labelMedium,
                            color = RoyalColors.Cream,
                            maxLines = 1
                        )
                    }
                    Image(
                        painter = painterResource(R.drawable.ui_ic_info),
                        contentDescription = null,
                        modifier = Modifier.size(44.dp).clip(CircleShape)
                    )
                }

                // ── Season row + balances ──
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Image(
                        painter = painterResource(R.drawable.obj_crown_gold),
                        contentDescription = null,
                        modifier = Modifier.size(46.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isAr) "الموسم 1" else "Season 1",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = RoyalColors.Cream
                        )
                        Text(
                            text = if (isAr) "إنقاذ الملك" else "Save the King",
                            style = MaterialTheme.typography.labelMedium,
                            color = RoyalColors.Cyan
                        )
                    }
                    PassCurrencyPill(text = "${profile.effectiveRa}", iconRes = R.drawable.ui_coin, accent = RoyalColors.GoldBright)
                    PassCurrencyPill(text = "${profile.rsBalance}", iconRes = R.drawable.ext_ic_rs, accent = RoyalColors.Amethyst)
                }

                if (!onlineBanner.isNullOrBlank()) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = RoyalColors.NavyElevated.copy(alpha = 0.95f),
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

                // ── Progress ──
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isAr) "تقدّم الموسم — المستوى $currentTier / ${RelicsPassCatalog.TOTAL_TIERS}"
                            else "Season progress — Tier $currentTier / ${RelicsPassCatalog.TOTAL_TIERS}",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = RoyalColors.Cream
                        )
                        Text(
                            text = "$xpInTier / ${RelicsPassCatalog.XP_PER_TIER} XP",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                            color = RoyalColors.GoldBright
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    PassProgressBar(fraction = fraction)
                }

                // ── Track ──
                Surface(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    shape = RoundedCornerShape(18.dp),
                    color = Color(0xCC140A33),
                    border = BorderStroke(1.2.dp, RoyalColors.Amethyst.copy(alpha = 0.55f))
                ) {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        contentPadding = PaddingValues(8.dp)
                    ) {
                        items(RelicsPassCatalog.TIERS, key = { it.tier }) { spec ->
                            PassTierRow(
                                spec = spec,
                                unlocked = currentTier >= spec.tier,
                                isCurrent = currentTier == spec.tier,
                                premiumOwned = profile.passPremiumOwned,
                                freeClaimed = spec.tier in profile.passClaimedFreeTiers,
                                premiumClaimed = spec.tier in profile.passClaimedPremiumTiers,
                                isPending = isPending,
                                isAr = isAr,
                                strings = strings,
                                reduceMotion = settings.reduceMotion,
                                onClaimFree = { vm.claimPassTier(spec.tier, premium = false) },
                                onClaimPremium = { vm.claimPassTier(spec.tier, premium = true) }
                            )
                        }
                    }
                }

                // ── Upgrade + gift ──
                if (profile.passPremiumOwned) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(RoyalColors.Emerald.copy(alpha = 0.22f))
                            .border(1.dp, RoyalColors.Emerald, RoundedCornerShape(16.dp))
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(painter = painterResource(R.drawable.ui_ic_check), contentDescription = null, modifier = Modifier.size(24.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = strings.relicsPassPremiumActive,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = RoyalColors.Emerald
                        )
                    }
                } else {
                    RoyalButton(
                        text = strings.relicsPassUnlockPremium(RelicsPassCatalog.PREMIUM_PRICE_RS),
                        onClick = { vm.unlockPremiumPass() },
                        enabled = profile.rsBalance >= RelicsPassCatalog.PREMIUM_PRICE_RS && !isPending,
                        modifier = Modifier.fillMaxWidth(),
                        tone = RoyalButtonTone.GOLD,
                        kitIconRes = R.drawable.ext_ic_rs,
                        testTag = "pass_unlock_premium_button"
                    )
                }
                RoyalButton(
                    text = strings.relicsPassGiftTitle,
                    onClick = { showGift = true },
                    modifier = Modifier.fillMaxWidth(),
                    tone = RoyalButtonTone.AMETHYST,
                    icon = Icons.Filled.AutoAwesome,
                    testTag = "pass_gift_open_button"
                )
            }
        }
    }

    if (showGift) {
        PassGiftDialog(
            strings = strings,
            isAr = isAr,
            rsBalance = profile.rsBalance,
            isPending = isPending,
            onDismiss = { showGift = false },
            onConfirm = { code, done -> vm.giftPassPremium(code) { ok, msg -> done(ok, msg) } }
        )
    }
}

@Composable
private fun PassGiftDialog(
    strings: com.example.relics.i18n.GameStrings,
    isAr: Boolean,
    rsBalance: Int,
    isPending: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (String, (Boolean, String) -> Unit) -> Unit
) {
    var code by remember { mutableStateOf("") }
    var confirming by remember { mutableStateOf(false) }
    var result by remember { mutableStateOf<String?>(null) }
    var success by remember { mutableStateOf(false) }
    val price = RelicsPassCatalog.PREMIUM_PRICE_RS
    val valid = code.length == 7
    val enough = rsBalance >= price

    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = RoyalColors.NavyCard,
        title = {
            Text(strings.relicsPassGiftTitle, color = RoyalColors.GoldBright, fontWeight = FontWeight.ExtraBold)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (result != null) {
                    Text(
                        text = result.orEmpty(),
                        color = if (success) RoyalColors.Emerald else RoyalColors.Cream,
                        style = MaterialTheme.typography.bodyMedium
                    )
                } else if (confirming) {
                    Text(
                        text = if (isAr) "سيتم خصم $price RS وإهداء التذكرة الملكية للاعب رقم $code. هذه العملية لا يمكن التراجع عنها."
                        else "$price RS will be spent to gift the Royal Pass to player #$code. This cannot be undone.",
                        color = RoyalColors.Cream,
                        style = MaterialTheme.typography.bodyMedium
                    )
                } else {
                    androidx.compose.material3.OutlinedTextField(
                        value = code,
                        onValueChange = { code = it.filter(Char::isDigit).take(7) },
                        label = { Text(strings.relicsPassGiftHint) },
                        singleLine = true,
                        isError = code.isNotEmpty() && !valid,
                        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                            keyboardType = androidx.compose.ui.text.input.KeyboardType.Number
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("pass_gift_code_input")
                    )
                    if (!enough) {
                        Text(strings.relicsPassGiftNotEnoughRs, color = RoyalColors.Crimson, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        },
        confirmButton = {
            if (result == null) {
                androidx.compose.material3.TextButton(
                    enabled = valid && enough && !isPending,
                    onClick = {
                        if (!confirming) confirming = true else {
                            onConfirm(code) { ok, msg -> success = ok; result = msg }
                        }
                    },
                    modifier = Modifier.testTag("pass_gift_button")
                ) {
                    Text(
                        if (confirming) (if (isAr) "تأكيد الإهداء" else "Confirm gift") else strings.relicsPassGiftAction(price),
                        color = RoyalColors.GoldBright, fontWeight = FontWeight.Bold
                    )
                }
            }
        },
        dismissButton = {
            androidx.compose.material3.TextButton(onClick = {
                if (confirming && result == null) confirming = false else onDismiss()
            }) {
                Text(if (result != null) (if (isAr) "إغلاق" else "Close") else (if (isAr) "رجوع" else "Back"), color = RoyalColors.CreamMuted)
            }
        }
    )
}

@Composable
private fun PassProgressBar(fraction: Float) {
    val f = fraction.coerceIn(0f, 1f)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(18.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFF1B0F40))
            .border(1.2.dp, RoyalColors.Gold.copy(alpha = 0.8f), RoundedCornerShape(10.dp))
            .padding(2.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(f)
                .fillMaxHeight()
                .clip(RoundedCornerShape(8.dp))
                .background(Brush.horizontalGradient(listOf(Color(0xFF7A2CFF), Color(0xFFC25BFF), Color(0xFFFFD45A))))
        )
    }
}

@Composable
private fun PassCurrencyPill(text: String, @DrawableRes iconRes: Int, accent: Color) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xCC140A33))
            .border(1.dp, accent.copy(alpha = 0.7f), RoundedCornerShape(14.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Image(painter = painterResource(iconRes), contentDescription = null, modifier = Modifier.size(20.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
            color = accent,
            maxLines = 1
        )
    }
}

private fun powerUpName(pu: PowerUpType, strings: com.example.relics.i18n.GameStrings): String = when (pu) {
    PowerUpType.ROYAL_HAMMER -> strings.powerHammer
    PowerUpType.SIEGE_BOMB -> strings.powerBomb
    PowerUpType.LIGHTNING_SWORD -> strings.powerLightning
    PowerUpType.KINGS_SEAL -> strings.powerSeal
}

private fun packName(pack: PackType, isAr: Boolean): String = when (pack) {
    PackType.BRONZE -> if (isAr) "حزمة برونزية" else "Bronze Pack"
    PackType.SILVER -> if (isAr) "حزمة فضية" else "Silver Pack"
    PackType.ROYAL -> if (isAr) "حزمة ملكية" else "Royal Pack"
    PackType.LEGENDS -> if (isAr) "حزمة الأساطير" else "Legends Pack"
}

@DrawableRes
private fun packArt(pack: PackType): Int = when (pack) {
    PackType.BRONZE -> R.drawable.obj_chest_wood
    PackType.SILVER -> R.drawable.obj_chest_blue
    PackType.ROYAL -> R.drawable.obj_chest_purple
    PackType.LEGENDS -> R.drawable.obj_chest_gold
}

private data class PassReward(@DrawableRes val art: Int, val label: String)

private enum class CellState { LOCKED_TIER, LOCKED_PREMIUM, CLAIMABLE, CLAIMED }

@Composable
private fun PassTierRow(
    spec: PassTierSpec,
    unlocked: Boolean,
    isCurrent: Boolean,
    premiumOwned: Boolean,
    freeClaimed: Boolean,
    premiumClaimed: Boolean,
    isPending: Boolean,
    isAr: Boolean,
    strings: com.example.relics.i18n.GameStrings,
    reduceMotion: Boolean,
    onClaimFree: () -> Unit,
    onClaimPremium: () -> Unit
) {
    val freeRewards = buildList {
        add(PassReward(R.drawable.ui_coin, "x${spec.freeRa}"))
        spec.freePowerUp?.let { add(PassReward(powerUpDrawableRes(it), powerUpName(it, strings))) }
        spec.freePack?.let { add(PassReward(packArt(it), packName(it, isAr))) }
    }
    val premiumRewards = buildList {
        add(PassReward(R.drawable.ui_coin, "x${spec.premiumRa}"))
        add(PassReward(R.drawable.ext_ic_rs, "x${spec.premiumRs}"))
        add(PassReward(powerUpDrawableRes(spec.premiumPowerUp), powerUpName(spec.premiumPowerUp, strings)))
        spec.premiumPack?.let { add(PassReward(packArt(it), packName(it, isAr))) }
        spec.premiumFrameId?.let { add(PassReward(R.drawable.obj_crown_royal, if (isAr) "إطار ملكي" else "Royal Frame")) }
    }
    val freeState = when {
        freeClaimed -> CellState.CLAIMED
        unlocked -> CellState.CLAIMABLE
        else -> CellState.LOCKED_TIER
    }
    val premState = when {
        premiumClaimed -> CellState.CLAIMED
        !premiumOwned -> CellState.LOCKED_PREMIUM
        unlocked -> CellState.CLAIMABLE
        else -> CellState.LOCKED_TIER
    }

    Row(
        modifier = Modifier.fillMaxWidth().height(86.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        // Tier badge
        Box(
            modifier = Modifier
                .width(46.dp)
                .fillMaxHeight()
                .clip(RoundedCornerShape(14.dp))
                .background(
                    if (unlocked) Brush.verticalGradient(listOf(Color(0xFFFFD45A), Color(0xFFD08A10)))
                    else Brush.verticalGradient(listOf(Color(0xFF2A1A5E), Color(0xFF170C3A)))
                )
                .border(
                    if (isCurrent) 2.5.dp else 1.4.dp,
                    if (isCurrent) Color.White else RoyalColors.Gold.copy(alpha = 0.75f),
                    RoundedCornerShape(14.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Image(painter = painterResource(R.drawable.obj_crown_gold), contentDescription = null, modifier = Modifier.size(18.dp))
                Text(
                    text = "${spec.tier}",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = if (unlocked) RoyalColors.NavyDeep else RoyalColors.Cream
                )
            }
        }
        PassRewardCell(
            title = strings.relicsPassFreeTrack,
            rewards = freeRewards,
            state = freeState,
            premium = false,
            enabled = !isPending,
            isAr = isAr,
            strings = strings,
            reduceMotion = reduceMotion,
            onClick = onClaimFree,
            testTag = "pass_claim_free_${spec.tier}",
            modifier = Modifier.weight(1f)
        )
        PassRewardCell(
            title = strings.relicsPassPremiumTrack,
            rewards = premiumRewards,
            state = premState,
            premium = true,
            enabled = !isPending,
            isAr = isAr,
            strings = strings,
            reduceMotion = reduceMotion,
            onClick = onClaimPremium,
            testTag = "pass_claim_prem_${spec.tier}",
            modifier = Modifier.weight(1.35f)
        )
    }
}

@Composable
private fun PassRewardCell(
    title: String,
    rewards: List<PassReward>,
    state: CellState,
    premium: Boolean,
    enabled: Boolean,
    isAr: Boolean,
    strings: com.example.relics.i18n.GameStrings,
    reduceMotion: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val claimable = state == CellState.CLAIMABLE
    val pulse = if (claimable && !reduceMotion) {
        val t = rememberInfiniteTransition(label = "claimPulse")
        val v by t.animateFloat(0.45f, 1f, infiniteRepeatable(tween(800), RepeatMode.Reverse), label = "a")
        v
    } else 1f
    val borderColor = when {
        claimable -> RoyalColors.GoldBright.copy(alpha = pulse)
        premium -> RoyalColors.Gold.copy(alpha = 0.55f)
        else -> RoyalColors.Amethyst.copy(alpha = 0.5f)
    }
    val shape = RoundedCornerShape(14.dp)
    Box(
        modifier = modifier
            .fillMaxHeight()
            .clip(shape)
            .background(
                if (premium) Brush.verticalGradient(listOf(Color(0xFF3A2410), Color(0xFF241408)))
                else Brush.verticalGradient(listOf(Color(0xFF2B1A66), Color(0xFF1A0F40)))
            )
            .border(if (claimable) 2.dp else 1.2.dp, borderColor, shape)
            .clickable(enabled = claimable && enabled, onClick = onClick)
            .testTag(testTag)
            .padding(horizontal = 6.dp, vertical = 5.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = if (premium) RoyalColors.GoldBright else RoyalColors.Cyan,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Row(
                modifier = Modifier.fillMaxWidth().alpha(if (state == CellState.CLAIMED) 0.45f else 1f),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                rewards.forEach { r ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                        Image(painter = painterResource(r.art), contentDescription = r.label, modifier = Modifier.size(28.dp))
                        Text(
                            text = r.label,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
                            color = RoyalColors.Cream,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
            Text(
                text = when (state) {
                    CellState.CLAIMED -> strings.claimed
                    CellState.CLAIMABLE -> strings.claim
                    CellState.LOCKED_PREMIUM -> if (isAr) "ملكي 🔒" else "Premium 🔒"
                    CellState.LOCKED_TIER -> strings.locked
                },
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                color = when (state) {
                    CellState.CLAIMABLE -> RoyalColors.GoldBright
                    CellState.CLAIMED -> RoyalColors.Emerald
                    else -> RoyalColors.CreamMuted
                },
                maxLines = 1
            )
        }
        if (state == CellState.CLAIMED) {
            Image(
                painter = painterResource(R.drawable.ui_ic_check),
                contentDescription = null,
                modifier = Modifier.align(Alignment.TopEnd).size(22.dp)
            )
        }
    }
}
