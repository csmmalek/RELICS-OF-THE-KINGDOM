package com.example.relics.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
                modifier = Modifier.widthIn(max = 860.dp),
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
                            testTag = "pass_back_button"
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.relicsPassTitle,
                                style = MaterialTheme.typography.titleLarge,
                                color = RoyalColors.GoldBright,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = strings.relicsPassSubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = RoyalColors.CreamMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        PassCurrencyPill(text = "${profile.effectiveRa} RA", accent = RoyalColors.GoldBright)
                        PassCurrencyPill(text = "${profile.rsBalance} RS", accent = RoyalColors.Amethyst)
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

                // Summary & Unlock Royal Pass Card
                RoyalPanel(
                    borderColor = if (profile.passPremiumOwned) RoyalColors.GoldBright else RoyalColors.Amethyst,
                    containerColor = RoyalColors.NavyCard
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Image(
                                painter = painterResource(R.drawable.ext_ic_medal),
                                contentDescription = null,
                                modifier = Modifier.size(30.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = if (isAr) "المستوى الحالي: $currentTier / ${RelicsPassCatalog.TOTAL_TIERS}" else "Current Tier: $currentTier / ${RelicsPassCatalog.TOTAL_TIERS}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = RoyalColors.Cream
                                )
                                Text(
                                    text = "Pass XP: $xpInTier / ${RelicsPassCatalog.XP_PER_TIER}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = RoyalColors.Cyan
                                )
                            }
                        }

                        if (profile.passPremiumOwned) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = RoyalColors.Emerald.copy(alpha = 0.22f),
                                border = BorderStroke(1.dp, RoyalColors.Emerald)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = RoyalColors.Emerald, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(5.dp))
                                    Text(
                                        text = strings.relicsPassPremiumActive,
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = RoyalColors.Emerald
                                    )
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { fraction },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(6.dp)),
                        color = RoyalColors.GoldBright,
                        trackColor = RoyalColors.NavyDeep
                    )

                    if (!profile.passPremiumOwned) {
                        Spacer(Modifier.height(10.dp))
                        RoyalButton(
                            text = strings.relicsPassUnlockPremium(RelicsPassCatalog.PREMIUM_PRICE_RS),
                            onClick = { vm.unlockPremiumPass() },
                            enabled = profile.rsBalance >= RelicsPassCatalog.PREMIUM_PRICE_RS && !isPending,
                            modifier = Modifier.fillMaxWidth(),
                            tone = RoyalButtonTone.AMETHYST,
                            icon = Icons.Filled.AutoAwesome,
                            testTag = "pass_unlock_premium_button"
                        )
                    }
                

                    Spacer(Modifier.height(10.dp))
                    var giftCode by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf("") }
                    var giftMsg by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf<String?>(null) }
                    Text(
                        text = strings.relicsPassGiftTitle,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = RoyalColors.GoldBright
                    )
                    androidx.compose.material3.OutlinedTextField(
                        value = giftCode,
                        onValueChange = { giftCode = it.filter(Char::isDigit).take(7) },
                        label = { Text(strings.relicsPassGiftHint) },
                        singleLine = true,
                        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth().testTag("pass_gift_code_input")
                    )
                    RoyalButton(
                        text = strings.relicsPassGiftAction(RelicsPassCatalog.PREMIUM_PRICE_RS),
                        onClick = { vm.giftPassPremium(giftCode) { _, msg -> giftMsg = msg } },
                        enabled = giftCode.length == 7 && profile.rsBalance >= RelicsPassCatalog.PREMIUM_PRICE_RS && !isPending,
                        modifier = Modifier.fillMaxWidth(),
                        tone = RoyalButtonTone.GOLD,
                        testTag = "pass_gift_button"
                    )
                    giftMsg?.let {
                        Text(text = it, style = MaterialTheme.typography.labelMedium, color = RoyalColors.CreamMuted)
                    }
                }

                // 50 Tiers List
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 12.dp)
                ) {
                    items(RelicsPassCatalog.TIERS, key = { it.tier }) { spec ->
                        PassTierRowCard(
                            spec = spec,
                            unlocked = currentTier >= spec.tier,
                            premiumOwned = profile.passPremiumOwned,
                            freeClaimed = spec.tier in profile.passClaimedFreeTiers,
                            premiumClaimed = spec.tier in profile.passClaimedPremiumTiers,
                            isPending = isPending,
                            isAr = isAr,
                            strings = strings,
                            onClaimFree = { vm.claimPassTier(spec.tier, premium = false) },
                            onClaimPremium = { vm.claimPassTier(spec.tier, premium = true) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PassCurrencyPill(text: String, accent: androidx.compose.ui.graphics.Color) {
    val iconRes = if (text.endsWith("RS")) R.drawable.ext_ic_rs else R.drawable.ext_ic_coin
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = RoyalColors.NavyCard,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.65f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Image(
                painter = painterResource(iconRes),
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = accent
            )
        }
    }
}

private fun formatPowerUpDisplay(pu: PowerUpType, strings: com.example.relics.i18n.GameStrings): String = when (pu) {
    PowerUpType.ROYAL_HAMMER -> strings.powerHammer
    PowerUpType.SIEGE_BOMB -> strings.powerBomb
    PowerUpType.LIGHTNING_SWORD -> strings.powerLightning
    PowerUpType.KINGS_SEAL -> strings.powerSeal
}

private fun formatPackDisplay(pack: PackType, isAr: Boolean): String = when (pack) {
    PackType.BRONZE -> if (isAr) "حزمة برونزية" else "Bronze Pack"
    PackType.SILVER -> if (isAr) "حزمة فضية" else "Silver Pack"
    PackType.ROYAL -> if (isAr) "حزمة ملكية" else "Royal Pack"
    PackType.LEGENDS -> if (isAr) "حزمة الأساطير" else "Legends Pack"
}

@Composable
private fun PassTierRowCard(
    spec: PassTierSpec,
    unlocked: Boolean,
    premiumOwned: Boolean,
    freeClaimed: Boolean,
    premiumClaimed: Boolean,
    isPending: Boolean,
    isAr: Boolean,
    strings: com.example.relics.i18n.GameStrings,
    onClaimFree: () -> Unit,
    onClaimPremium: () -> Unit
) {
    RoyalPanel(
        borderColor = if (unlocked) RoyalColors.Gold.copy(alpha = 0.7f) else RoyalColors.Slate.copy(alpha = 0.45f),
        containerColor = RoyalColors.NavyCard,
        contentPadding = PaddingValues(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Tier Badge
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (unlocked) RoyalColors.Gold else RoyalColors.NavyDeep,
                border = BorderStroke(1.2.dp, if (unlocked) RoyalColors.GoldBright else RoyalColors.CreamMuted.copy(alpha = 0.35f)),
                modifier = Modifier.size(54.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "#${spec.tier}",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = if (unlocked) RoyalColors.NavyDeep else RoyalColors.CreamMuted
                    )
                }
            }

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                // Free Track
                val freeRewardLabel = buildString {
                    append("+${spec.freeRa} RA")
                    spec.freePowerUp?.let { append(" • +1 ${formatPowerUpDisplay(it, strings)}") }
                    spec.freePack?.let { append(" • ${formatPackDisplay(it, isAr)}") }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(RoyalColors.NavyDeep.copy(alpha = 0.7f))
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(strings.relicsPassFreeTrack, style = MaterialTheme.typography.labelSmall, color = RoyalColors.Cyan)
                        Text(freeRewardLabel, style = MaterialTheme.typography.labelLarge, color = RoyalColors.Cream, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    }
                    Spacer(Modifier.width(8.dp))
                    RoyalButton(
                        text = if (freeClaimed) strings.claimed else if (unlocked) strings.claim else strings.locked,
                        onClick = onClaimFree,
                        enabled = unlocked && !freeClaimed && !isPending,
                        tone = if (unlocked && !freeClaimed) RoyalButtonTone.EMERALD else RoyalButtonTone.NAVY,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        testTag = "pass_claim_free_${spec.tier}"
                    )
                }

                // Royal Track
                val premRewardLabel = buildString {
                    append("+${spec.premiumRa} RA • +${spec.premiumRs} RS")
                    append(" • +1 ${formatPowerUpDisplay(spec.premiumPowerUp, strings)}")
                    spec.premiumPack?.let { append(" • ${formatPackDisplay(it, isAr)}") }
                    spec.premiumFrameId?.let { append(if (isAr) " • إطار مميز" else " • Royal Frame") }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(RoyalColors.Amethyst.copy(alpha = 0.16f))
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (premiumOwned) Icons.Filled.Stars else Icons.Filled.Lock,
                                contentDescription = null,
                                tint = RoyalColors.GoldBright,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(strings.relicsPassPremiumTrack, style = MaterialTheme.typography.labelSmall, color = RoyalColors.GoldBright)
                        }
                        Text(premRewardLabel, style = MaterialTheme.typography.labelLarge, color = RoyalColors.Cream, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    }
                    Spacer(Modifier.width(8.dp))
                    val canClaimPrem = premiumOwned && unlocked && !premiumClaimed && !isPending
                    RoyalButton(
                        text = when {
                            premiumClaimed -> strings.claimed
                            !premiumOwned -> "RS"
                            unlocked -> strings.claim
                            else -> strings.locked
                        },
                        onClick = onClaimPremium,
                        enabled = canClaimPrem,
                        tone = if (canClaimPrem) RoyalButtonTone.GOLD else RoyalButtonTone.NAVY,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        testTag = "pass_claim_prem_${spec.tier}"
                    )
                }
            }
        }
    }
}
