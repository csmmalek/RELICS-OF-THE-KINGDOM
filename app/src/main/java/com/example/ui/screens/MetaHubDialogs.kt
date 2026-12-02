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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.MetaCatalog
import com.example.data.MetaProgression
import com.example.i18n.GameStrings
import com.example.model.PieceType
import com.example.model.PlayerProfile
import com.example.model.PowerUpType
import com.example.model.ShopOffer
import com.example.ui.components.PieceArtwork
import com.example.ui.components.PowerUpArtwork
import com.example.ui.components.RoyalButton
import com.example.ui.components.RoyalButtonStyle
import com.example.ui.components.RoyalDialogHeader
import com.example.ui.components.RoyalOverlayBackdrop
import com.example.ui.components.RoyalPanel
import com.example.ui.theme.LocalRoyalColors
import com.example.ui.theme.RoyalCobalt
import com.example.ui.theme.RoyalMidnight
import com.example.ui.theme.RoyalNavy
import com.example.ui.theme.WarmIvory

@Composable
fun ShopDialog(
    strings: GameStrings,
    profile: PlayerProfile,
    onBuyOffer: (ShopOffer) -> Unit,
    onClose: () -> Unit
) {
    val colors = LocalRoyalColors.current
    RoyalOverlayBackdrop(onDismiss = onClose) {
        RoyalPanel(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 24.dp)
                .widthIn(max = 460.dp)
        ) {
            RoyalDialogHeader(title = "${strings.shopTitle} • ${profile.coins} ${strings.coinsLabel}")
            Spacer(Modifier.height(10.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MetaCatalog.shopOffers.forEach { offer ->
                    val title = if (offer.isBundle) strings.bundleName else when (offer.powerUp) {
                        PowerUpType.ROYAL_HAMMER -> strings.powerHammer
                        PowerUpType.SIEGE_BOMB -> strings.powerBomb
                        PowerUpType.LIGHTNING_SWORD -> strings.powerLightning
                        PowerUpType.KINGS_SEAL -> strings.powerSeal
                        null -> strings.bundleName
                    }
                    val owned = offer.powerUp?.let { profile.powerUps[it] ?: 0 }
                    val canAfford = profile.coins >= offer.coinCost

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = RoyalNavy,
                        border = BorderStroke(1.dp, colors.gold.copy(alpha = 0.65f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (offer.powerUp != null) {
                                PowerUpArtwork(powerUpType = offer.powerUp, modifier = Modifier.size(40.dp))
                            } else {
                                PieceArtwork(pieceType = PieceType.GOLDEN_CROWN, modifier = Modifier.size(40.dp))
                            }
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = title, color = WarmIvory, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                val sub = if (offer.isBundle) strings.bundleDesc else "Owned: $owned"
                                Text(text = sub, color = colors.goldBright, style = MaterialTheme.typography.labelSmall)
                            }
                            RoyalButton(
                                text = "${offer.coinCost}",
                                onClick = { onBuyOffer(offer) },
                                enabled = canAfford,
                                style = RoyalButtonStyle.GOLD_REWARD,
                                modifier = Modifier.width(108.dp),
                                testTag = "shop_buy_${offer.id}"
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            RoyalButton(
                text = strings.close,
                onClick = onClose,
                style = RoyalButtonStyle.SECONDARY_SAPPHIRE,
                testTag = "shop_close_button"
            )
        }
    }
}

@Composable
fun DailyRewardsDialog(
    strings: GameStrings,
    profile: PlayerProfile,
    isReady: Boolean,
    onClaim: () -> Unit,
    onClose: () -> Unit
) {
    val colors = LocalRoyalColors.current
    RoyalOverlayBackdrop(onDismiss = onClose) {
        RoyalPanel(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 24.dp)
                .widthIn(max = 460.dp)
        ) {
            RoyalDialogHeader(title = strings.dailyTitle)
            Spacer(Modifier.height(8.dp))
            Text(
                text = if (isReady) strings.dailyReadyBadge else strings.dailyAlreadyClaimed,
                color = if (isReady) colors.emeraldTop else colors.goldBright,
                style = MaterialTheme.typography.labelLarge,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(10.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 360.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MetaCatalog.dailyRewards.forEach { tier ->
                    val isCurrent = tier.day == profile.dailyStreakDay
                    val past = tier.day < profile.dailyStreakDay
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (isCurrent) RoyalCobalt else RoyalNavy,
                        border = BorderStroke(if (isCurrent) 2.dp else 1.dp, if (isCurrent) colors.emeraldTop else colors.gold.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = strings.dayPrefix(tier.day), color = WarmIvory, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(text = "+${tier.coins} ${strings.coinsLabel}", color = colors.goldBright, style = MaterialTheme.typography.labelLarge)
                                tier.powerUp?.let { pu -> PowerUpArtwork(powerUpType = pu, modifier = Modifier.size(24.dp)) }
                                if (past) {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = colors.emeraldTop, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                RoyalButton(
                    text = strings.close,
                    onClick = onClose,
                    style = RoyalButtonStyle.SECONDARY_SAPPHIRE,
                    modifier = Modifier.weight(0.9f),
                    testTag = "daily_close_button"
                )
                RoyalButton(
                    text = if (isReady) strings.claim else strings.claimed,
                    onClick = onClaim,
                    enabled = isReady,
                    style = RoyalButtonStyle.PRIMARY_EMERALD,
                    modifier = Modifier.weight(1.1f),
                    testTag = "daily_claim_button"
                )
            }
        }
    }
}

@Composable
fun QuestsAndAchievementsDialog(
    strings: GameStrings,
    profile: PlayerProfile,
    onClaimQuest: (String) -> Unit,
    onClaimAchievement: (String) -> Unit,
    onClose: () -> Unit
) {
    val colors = LocalRoyalColors.current
    var selectedTab by remember { mutableIntStateOf(0) }

    RoyalOverlayBackdrop(onDismiss = onClose) {
        RoyalPanel(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 24.dp)
                .widthIn(max = 470.dp)
        ) {
            RoyalDialogHeader(title = strings.questsTitle)
            Spacer(Modifier.height(10.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(
                    onClick = { selectedTab = 0 },
                    shape = RoundedCornerShape(14.dp),
                    color = if (selectedTab == 0) colors.emeraldDark else RoyalNavy,
                    border = BorderStroke(1.5.dp, if (selectedTab == 0) colors.emeraldTop else colors.gold.copy(alpha = 0.5f)),
                    modifier = Modifier.weight(1f).testTag("quests_tab_button")
                ) {
                    Text(strings.questsTab, color = WarmIvory, style = MaterialTheme.typography.titleSmall, textAlign = TextAlign.Center, modifier = Modifier.padding(10.dp))
                }
                Surface(
                    onClick = { selectedTab = 1 },
                    shape = RoundedCornerShape(14.dp),
                    color = if (selectedTab == 1) colors.emeraldDark else RoyalNavy,
                    border = BorderStroke(1.5.dp, if (selectedTab == 1) colors.emeraldTop else colors.gold.copy(alpha = 0.5f)),
                    modifier = Modifier.weight(1f).testTag("achievements_tab_button")
                ) {
                    Text(strings.achievementsTab, color = WarmIvory, style = MaterialTheme.typography.titleSmall, textAlign = TextAlign.Center, modifier = Modifier.padding(10.dp))
                }
            }

            Spacer(Modifier.height(10.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 380.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (selectedTab == 0) {
                    MetaCatalog.quests.forEach { quest ->
                        val prog = MetaProgression.questProgress(profile, quest).coerceAtMost(quest.target)
                        val claimed = quest.id in profile.claimedQuestIds
                        val ready = MetaProgression.isQuestClaimable(profile, quest)

                        TaskProgressCard(
                            title = strings.questTitles[quest.id] ?: quest.id,
                            progress = prog,
                            target = quest.target,
                            rewardText = "+${quest.coinReward} ${strings.coinsLabel}",
                            claimed = claimed,
                            ready = ready,
                            claimLabel = strings.claim,
                            claimedLabel = strings.claimed,
                            onClaim = { onClaimQuest(quest.id) },
                            testTag = "claim_${quest.id}"
                        )
                    }
                } else {
                    MetaCatalog.achievements.forEach { ach ->
                        val prog = MetaProgression.achievementProgress(profile, ach).coerceAtMost(ach.target)
                        val claimed = ach.id in profile.claimedAchievementIds
                        val ready = MetaProgression.isAchievementClaimable(profile, ach)

                        TaskProgressCard(
                            title = strings.achievementTitles[ach.id] ?: ach.id,
                            progress = prog,
                            target = ach.target,
                            rewardText = "+${ach.coinReward} ${strings.coinsLabel}",
                            claimed = claimed,
                            ready = ready,
                            claimLabel = strings.claim,
                            claimedLabel = strings.claimed,
                            onClaim = { onClaimAchievement(ach.id) },
                            testTag = "claim_${ach.id}"
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            RoyalButton(text = strings.close, onClick = onClose, style = RoyalButtonStyle.SECONDARY_SAPPHIRE, testTag = "quests_close_button")
        }
    }
}

@Composable
private fun TaskProgressCard(
    title: String,
    progress: Int,
    target: Int,
    rewardText: String,
    claimed: Boolean,
    ready: Boolean,
    claimLabel: String,
    claimedLabel: String,
    onClaim: () -> Unit,
    testTag: String
) {
    val colors = LocalRoyalColors.current
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = RoyalNavy,
        border = BorderStroke(1.dp, if (ready) colors.emeraldTop else colors.gold.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, color = WarmIvory, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(text = "$progress / $target • $rewardText", color = colors.goldBright, style = MaterialTheme.typography.labelSmall)
                Spacer(Modifier.height(4.dp))
                LinearProgressIndicator(
                    progress = { (progress.toFloat() / target.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f) },
                    color = if (claimed || ready) colors.emeraldTop else colors.goldBright,
                    trackColor = RoyalMidnight,
                    modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(50))
                )
            }
            Spacer(Modifier.width(10.dp))
            RoyalButton(
                text = if (claimed) claimedLabel else claimLabel,
                onClick = onClaim,
                enabled = ready,
                style = if (claimed) RoyalButtonStyle.SECONDARY_SAPPHIRE else RoyalButtonStyle.PRIMARY_EMERALD,
                modifier = Modifier.width(108.dp),
                testTag = testTag
            )
        }
    }
}

@Composable
fun RelicHallDialog(
    strings: GameStrings,
    profile: PlayerProfile,
    onUpgradeRelic: (String) -> Unit,
    onToggleEquip: (String) -> Unit,
    onClose: () -> Unit
) {
    val colors = LocalRoyalColors.current
    RoyalOverlayBackdrop(onDismiss = onClose) {
        RoyalPanel(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 20.dp)
                .widthIn(max = 480.dp)
        ) {
            RoyalDialogHeader(title = "${strings.relicHallTitle} (${profile.equippedRelicIds.size}/2)")
            Spacer(Modifier.height(6.dp))
            Text(
                text = strings.relicLoadoutHint,
                color = colors.goldBright,
                style = MaterialTheme.typography.labelMedium,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 410.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MetaCatalog.relics.forEach { relic ->
                    val unlocked = profile.highestUnlockedLevel >= relic.unlockAtLevel
                    val curLv = profile.relicLevels[relic.id] ?: 0
                    val isEquipped = relic.id in profile.equippedRelicIds
                    val isOwned = curLv > 0

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (isEquipped) RoyalCobalt else RoyalNavy,
                        border = BorderStroke(if (isEquipped) 2.dp else 1.dp, if (isEquipped) colors.emeraldTop else colors.gold.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                PieceArtwork(pieceType = relic.iconPiece, modifier = Modifier.size(36.dp))
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${strings.relicNames[relic.id] ?: relic.id} ${if (isOwned) "Lv.$curLv" else ""}",
                                        color = WarmIvory,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    val value = relic.valueAtLevel(curLv.coerceAtLeast(1))
                                    Text(
                                        text = if (unlocked) strings.relicBuffText(relic.buffType, value) else strings.lockedLevelNote(relic.unlockAtLevel - 1),
                                        color = if (unlocked) colors.goldBright else colors.mutedText,
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                }
                                if (!unlocked) {
                                    Icon(Icons.Rounded.Lock, contentDescription = strings.locked, tint = colors.mutedText, modifier = Modifier.size(22.dp))
                                } else if (isEquipped) {
                                    Icon(Icons.Rounded.AutoAwesome, contentDescription = strings.equipped, tint = colors.emeraldTop, modifier = Modifier.size(22.dp))
                                }
                            }
                            if (unlocked) {
                                Spacer(Modifier.height(8.dp))
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    if (isOwned) {
                                        RoyalButton(
                                            text = if (isEquipped) strings.unequip else strings.equip,
                                            onClick = { onToggleEquip(relic.id) },
                                            style = if (isEquipped) RoyalButtonStyle.SECONDARY_SAPPHIRE else RoyalButtonStyle.PRIMARY_EMERALD,
                                            modifier = Modifier.weight(1f),
                                            testTag = "relic_equip_${relic.id}"
                                        )
                                    }
                                    val canUpgrade = curLv < 3
                                    val cost = if (curLv == 0) relic.restoreCostBase else relic.upgradeCost(curLv)
                                    RoyalButton(
                                        text = if (canUpgrade) "${strings.restore} ($cost)" else strings.maxLevelLabel,
                                        onClick = { onUpgradeRelic(relic.id) },
                                        enabled = canUpgrade && profile.coins >= cost,
                                        style = RoyalButtonStyle.GOLD_REWARD,
                                        modifier = Modifier.weight(1f),
                                        testTag = "relic_upgrade_${relic.id}"
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))
            RoyalButton(text = strings.close, onClick = onClose, style = RoyalButtonStyle.SECONDARY_SAPPHIRE, testTag = "relics_close_button")
        }
    }
}
