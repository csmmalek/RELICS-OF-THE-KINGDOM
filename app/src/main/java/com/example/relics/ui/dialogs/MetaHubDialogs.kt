package com.example.relics.ui.dialogs

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.CollectionsBookmark
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.BuildConfig
import com.example.relics.data.MetaCatalog
import com.example.relics.data.MetaProgression
import com.example.relics.data.RelicsAlbumCatalog
import com.example.relics.model.CloudUiState
import com.example.relics.model.CurrencyType
import com.example.relics.model.GameLanguage
import com.example.relics.model.OtaSourceLabel
import com.example.relics.model.OtaSyncPhase
import com.example.relics.model.PowerUpType
import com.example.relics.ui.components.PowerUpArtwork
import com.example.relics.ui.components.RoyalButton
import com.example.relics.ui.components.RoyalButtonTone
import com.example.relics.ui.components.RoyalDialogHeader
import com.example.relics.ui.components.RoyalPanel
import com.example.relics.ui.screens.FeaturedCampaignListCard
import androidx.compose.foundation.Image
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.R
import com.example.relics.ui.theme.RoyalColors
import com.example.relics.viewmodel.GameViewModel

@Composable
fun ShopDialog(vm: GameViewModel) {
    val profile by vm.profile.collectAsStateWithLifecycle()
    val strings by vm.strings.collectAsStateWithLifecycle()
    val settings by vm.settings.collectAsStateWithLifecycle()
    val isPending by vm.isEconomyActionPending.collectAsStateWithLifecycle()
    val isAr = settings.language == GameLanguage.AR

    Dialog(onDismissRequest = { vm.closeShop() }) {
        RoyalPanel(borderColor = RoyalColors.GoldBright) {
            com.example.relics.ui.components.RoyalShopAwningHeader(
                title = strings.shopTitle,
                subtitle = "${strings.raCurrencyLabel}: ${profile.effectiveRa} • ${strings.rsCurrencyLabel}: ${profile.rsBalance}",
                onClose = { vm.closeShop() },
                closeContentDescription = strings.close,
                closeTestTag = "shop_close_button"
            )
            Spacer(Modifier.height(10.dp))

            LazyColumn(
                modifier = Modifier.fillMaxWidth().height(400.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(MetaCatalog.SHOP_OFFERS, key = { it.id }) { offer ->
                    val packSpec = offer.packType?.let { pt ->
                        RelicsAlbumCatalog.PACKS.firstOrNull { it.packType == pt }
                    }
                    val title = when {
                        offer.grantsPassPremium -> strings.relicsPassTitle
                        packSpec != null -> if (isAr) packSpec.titleAr else packSpec.titleEn
                        offer.grantsRa > 0 -> "+${offer.grantsRa} ${strings.raCurrencyLabel}"
                        offer.isBundle && offer.quantity >= 3 -> strings.megaBundleName
                        offer.isBundle -> strings.bundleName
                        offer.powerUp == PowerUpType.ROYAL_HAMMER -> strings.powerHammer
                        offer.powerUp == PowerUpType.SIEGE_BOMB -> strings.powerBomb
                        offer.powerUp == PowerUpType.LIGHTNING_SWORD -> strings.powerLightning
                        offer.powerUp == PowerUpType.KINGS_SEAL -> strings.powerSeal
                        else -> offer.id
                    }
                    val desc = when {
                        offer.grantsPassPremium -> if (profile.passPremiumOwned) strings.relicsPassPremiumActive else strings.relicsPassSubtitle
                        packSpec != null -> if (isAr) "${packSpec.cardCount} بطاقات • ندرة مضمونة: ${packSpec.guaranteedMinRarity.name}" else "${packSpec.cardCount} Cards • ${packSpec.guaranteedMinRarity.name}+"
                        offer.grantsRa > 0 -> strings.rsCurrencyLabel
                        offer.isBundle && offer.quantity >= 3 -> strings.megaBundleDesc
                        offer.isBundle -> strings.bundleDesc
                        offer.powerUp != null -> strings.ownedLabel(profile.powerUps[offer.powerUp] ?: 0)
                        else -> ""
                    }
                    val balance = if (offer.currency == CurrencyType.RS) profile.rsBalance else profile.effectiveRa
                    val alreadyOwned = offer.grantsPassPremium && profile.passPremiumOwned
                    val canAfford = balance >= offer.coinCost && !alreadyOwned && !isPending

                    RoyalPanel(
                        borderColor = when {
                            offer.currency == CurrencyType.RS -> RoyalColors.Amethyst
                            offer.isBundle -> RoyalColors.GoldBright
                            else -> RoyalColors.Gold.copy(alpha = 0.45f)
                        },
                        containerColor = RoyalColors.NavyCard,
                        contentPadding = PaddingValues(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            when {
                                offer.grantsPassPremium -> Icon(
                                    imageVector = Icons.Filled.WorkspacePremium,
                                    contentDescription = title,
                                    tint = RoyalColors.GoldBright,
                                    modifier = Modifier.size(40.dp)
                                )
                                packSpec != null -> Icon(
                                    imageVector = Icons.Filled.CollectionsBookmark,
                                    contentDescription = title,
                                    tint = RoyalColors.Amethyst,
                                    modifier = Modifier.size(40.dp)
                                )
                                offer.grantsRa > 0 -> Icon(
                                    imageVector = Icons.Filled.MonetizationOn,
                                    contentDescription = title,
                                    tint = RoyalColors.GoldBright,
                                    modifier = Modifier.size(40.dp)
                                )
                                offer.isBundle -> Image(
                                    painter = painterResource(
                                        if (offer.quantity >= 3) R.drawable.ext_chest_opened else R.drawable.ext_chest_closed
                                    ),
                                    contentDescription = title,
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.size(44.dp)
                                )
                                else -> PowerUpArtwork(
                                    powerUp = offer.powerUp ?: PowerUpType.KINGS_SEAL,
                                    contentDescription = title,
                                    modifier = Modifier.size(42.dp)
                                )
                            }
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(title, style = MaterialTheme.typography.titleMedium, color = RoyalColors.Cream)
                                Text(desc, style = MaterialTheme.typography.bodySmall, color = RoyalColors.CreamMuted)
                            }
                            RoyalButton(
                                text = if (alreadyOwned) strings.claimed else "${offer.coinCost} ${offer.currency.name}",
                                onClick = { vm.buyShopOffer(offer) },
                                enabled = canAfford,
                                tone = when {
                                    !canAfford -> RoyalButtonTone.NAVY
                                    offer.currency == CurrencyType.RS -> RoyalButtonTone.AMETHYST
                                    else -> RoyalButtonTone.EMERALD
                                },
                                kitIconRes = if (alreadyOwned) null else if (offer.currency == CurrencyType.RA) R.drawable.ext_ic_coin else R.drawable.ext_ic_rs,
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                testTag = "shop_buy_${offer.id}"
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DailyRewardsDialog(vm: GameViewModel) {
    val profile by vm.profile.collectAsStateWithLifecycle()
    val strings by vm.strings.collectAsStateWithLifecycle()
    val today = MetaProgression.getCurrentEpochDay()
    val ready = MetaProgression.isDailyRewardReady(profile, today)

    Dialog(onDismissRequest = { vm.closeDaily() }) {
        RoyalPanel {
            RoyalDialogHeader(
                title = strings.dailyTitle,
                subtitle = if (ready) strings.dailyReadyBadge else strings.dailyAlreadyClaimed,
                onClose = { vm.closeDaily() },
                closeContentDescription = strings.close,
                icon = Icons.Filled.CardGiftcard,
                kitIconRes = R.drawable.ext_chest_opened,
                accentColor = RoyalColors.Emerald,
                closeTestTag = "daily_close_button"
            )
            Spacer(Modifier.height(10.dp))

            LazyColumn(
                modifier = Modifier.fillMaxWidth().height(320.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(MetaCatalog.DAILY_REWARD_CATALOG, key = { it.day }) { tier ->
                    val isCurrent = tier.day == profile.dailyStreakDay
                    val isPast = tier.day < profile.dailyStreakDay
                    RoyalPanel(
                        borderColor = if (isCurrent) RoyalColors.Emerald else RoyalColors.Gold.copy(alpha = 0.35f),
                        containerColor = if (isCurrent) RoyalColors.NavyElevated else RoyalColors.NavyCard,
                        contentPadding = PaddingValues(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(strings.dayPrefix(tier.day), style = MaterialTheme.typography.titleMedium, color = RoyalColors.Cream)
                                Text("+${tier.coins} ${strings.coinsLabel}", style = MaterialTheme.typography.bodyMedium, color = RoyalColors.GoldBright)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                tier.powerUp?.let { pu ->
                                    PowerUpArtwork(pu, pu.name, modifier = Modifier.size(30.dp))
                                }
                                if (isPast) {
                                    Text(strings.claimed, style = MaterialTheme.typography.labelLarge, color = RoyalColors.Emerald)
                                }
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            RoyalButton(
                text = if (ready) strings.claim else strings.claimed,
                onClick = { vm.claimDailyReward() },
                enabled = ready,
                modifier = Modifier.fillMaxWidth(),
                tone = if (ready) RoyalButtonTone.EMERALD else RoyalButtonTone.NAVY,
                testTag = "daily_claim_button"
            )
        }
    }
}

@Composable
fun QuestsAndAchievementsDialog(vm: GameViewModel) {
    val profile by vm.profile.collectAsStateWithLifecycle()
    val strings by vm.strings.collectAsStateWithLifecycle()
    var tabIdx by rememberSaveable { mutableIntStateOf(0) }

    Dialog(onDismissRequest = { vm.closeQuests() }) {
        RoyalPanel {
            RoyalDialogHeader(
                title = strings.questsTitle,
                onClose = { vm.closeQuests() },
                closeContentDescription = strings.close,
                icon = Icons.Filled.EmojiEvents,
                kitIconRes = R.drawable.ext_ic_trophy,
                accentColor = RoyalColors.Cyan,
                closeTestTag = "quests_close_button"
            )
            Spacer(Modifier.height(8.dp))
            TabRow(
                selectedTabIndex = tabIdx,
                containerColor = RoyalColors.NavyCard,
                contentColor = RoyalColors.Gold
            ) {
                Tab(
                    selected = tabIdx == 0,
                    onClick = { vm.playUiClick(); tabIdx = 0 },
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp).testTag("quests_tab"),
                    text = { Text(strings.questsTab) }
                )
                Tab(
                    selected = tabIdx == 1,
                    onClick = { vm.playUiClick(); tabIdx = 1 },
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp).testTag("achievements_tab"),
                    text = { Text(strings.achievementsTab) }
                )
            }
            Spacer(Modifier.height(10.dp))

            LazyColumn(
                modifier = Modifier.fillMaxWidth().height(340.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (tabIdx == 0) {
                    items(MetaCatalog.QUEST_CATALOG, key = { it.id }) { q ->
                        val prog = MetaProgression.getQuestProgress(profile, q)
                        val claimed = q.id in profile.claimedQuestIds
                        val ready = MetaProgression.isQuestClaimable(profile, q)
                        ProgressClaimCard(
                            title = strings.questTitles[q.id] ?: q.id,
                            progress = prog,
                            target = q.target,
                            rewardText = "+${q.coinReward} ${strings.coinsLabel}",
                            claimed = claimed,
                            ready = ready,
                            claimLabel = strings.claim,
                            claimedLabel = strings.claimed,
                            onClaim = { vm.claimQuest(q.id) },
                            testTag = "claim_quest_${q.id}"
                        )
                    }
                } else {
                    items(MetaCatalog.ACHIEVEMENT_CATALOG, key = { it.id }) { a ->
                        val prog = MetaProgression.getAchievementProgress(profile, a)
                        val claimed = a.id in profile.claimedAchievementIds
                        val ready = MetaProgression.isAchievementClaimable(profile, a)
                        ProgressClaimCard(
                            title = strings.achievementTitles[a.id] ?: a.id,
                            progress = prog,
                            target = a.target,
                            rewardText = "+${a.coinReward} ${strings.coinsLabel}",
                            claimed = claimed,
                            ready = ready,
                            claimLabel = strings.claim,
                            claimedLabel = strings.claimed,
                            onClaim = { vm.claimAchievement(a.id) },
                            testTag = "claim_ach_${a.id}"
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ProgressClaimCard(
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
    val pct = (progress.toFloat() / target.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
    RoyalPanel(containerColor = RoyalColors.NavyCard, contentPadding = PaddingValues(12.dp)) {
        Text(title, style = MaterialTheme.typography.titleMedium, color = RoyalColors.Cream)
        Spacer(Modifier.height(6.dp))
        LinearProgressIndicator(
            progress = { pct },
            modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(4.dp)),
            color = if (ready) RoyalColors.Emerald else RoyalColors.Gold,
            trackColor = RoyalColors.NavyDeep
        )
        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${progress.coerceAtMost(target)}/$target • $rewardText",
                style = MaterialTheme.typography.labelLarge,
                color = RoyalColors.GoldBright
            )
            RoyalButton(
                text = if (claimed) claimedLabel else claimLabel,
                onClick = onClaim,
                enabled = ready,
                tone = if (ready) RoyalButtonTone.EMERALD else RoyalButtonTone.NAVY,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                testTag = testTag
            )
        }
    }
}

@Composable
fun RelicHallDialog(vm: GameViewModel) {
    val profile by vm.profile.collectAsStateWithLifecycle()
    val strings by vm.strings.collectAsStateWithLifecycle()

    Dialog(onDismissRequest = { vm.closeRelicHall() }) {
        RoyalPanel {
            RoyalDialogHeader(
                title = strings.relicHallTitle,
                subtitle = strings.relicLoadoutHint,
                onClose = { vm.closeRelicHall() },
                closeContentDescription = strings.close,
                icon = Icons.Filled.AccountBalance,
                accentColor = RoyalColors.Amethyst,
                closeTestTag = "relic_hall_close_button"
            )
            Spacer(Modifier.height(10.dp))

            LazyColumn(
                modifier = Modifier.fillMaxWidth().height(380.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(MetaCatalog.RELIC_CATALOG, key = { it.id }) { relic ->
                    val unlocked = profile.highestUnlockedLevel >= relic.unlockAtLevel
                    val curLv = profile.relicLevels[relic.id] ?: 0
                    val equipped = relic.id in profile.equippedRelicIds
                    val cost = if (curLv == 0) relic.restoreCostBase else MetaCatalog.relicUpgradeCost(relic, curLv)
                    val buffVal = MetaCatalog.relicValueAtLevel(relic, curLv.coerceAtLeast(1))

                    RoyalPanel(
                        borderColor = if (equipped) RoyalColors.Amethyst else RoyalColors.Gold.copy(alpha = 0.35f),
                        containerColor = RoyalColors.NavyCard,
                        contentPadding = PaddingValues(12.dp)
                    ) {
                        Text(
                            text = "${strings.relicNames[relic.id] ?: relic.id} ${if (curLv > 0) "(Lv.$curLv/3)" else ""}",
                            style = MaterialTheme.typography.titleMedium,
                            color = if (unlocked) RoyalColors.Cream else RoyalColors.Slate
                        )
                        Text(
                            text = strings.relicBuffText(relic.buffType, buffVal),
                            style = MaterialTheme.typography.bodyMedium,
                            color = RoyalColors.Cyan
                        )
                        Spacer(Modifier.height(8.dp))
                        if (!unlocked) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Image(
                                    painter = painterResource(R.drawable.ext_ic_lock),
                                    contentDescription = null,
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(strings.lockedLevelNote(relic.unlockAtLevel), style = MaterialTheme.typography.labelSmall, color = RoyalColors.Slate)
                            }
                        } else {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (curLv < 3) {
                                    RoyalButton(
                                        text = "${strings.restore} ($cost)",
                                        onClick = { vm.restoreOrUpgradeRelic(relic.id) },
                                        enabled = profile.coins >= cost,
                                        modifier = Modifier.weight(1f),
                                        tone = RoyalButtonTone.GOLD,
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                        testTag = "upgrade_relic_${relic.id}"
                                    )
                                } else {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = RoyalColors.NavyElevated,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(
                                            text = strings.maxLevelLabel,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = RoyalColors.GoldBright,
                                            modifier = Modifier.padding(10.dp)
                                        )
                                    }
                                }
                                if (curLv > 0) {
                                    RoyalButton(
                                        text = if (equipped) strings.unequip else strings.equip,
                                        onClick = { vm.toggleEquipRelic(relic.id) },
                                        modifier = Modifier.weight(1f),
                                        tone = if (equipped) RoyalButtonTone.AMETHYST else RoyalButtonTone.CYAN,
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                        testTag = "equip_relic_${relic.id}"
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MilestoneVaultDialog(vm: GameViewModel) {
    val profile by vm.profile.collectAsStateWithLifecycle()
    val settings by vm.settings.collectAsStateWithLifecycle()
    val strings by vm.strings.collectAsStateWithLifecycle()

    Dialog(onDismissRequest = { vm.closeMilestoneVault() }) {
        RoyalPanel {
            RoyalDialogHeader(
                title = strings.milestoneVaultTitle,
                subtitle = strings.milestoneVaultSubtitle,
                onClose = { vm.closeMilestoneVault() },
                closeContentDescription = strings.close,
                icon = Icons.Filled.Inventory2,
                kitIconRes = R.drawable.ext_chest_closed,
                closeTestTag = "milestones_close_button"
            )
            Spacer(Modifier.height(10.dp))

            LazyColumn(
                modifier = Modifier.fillMaxWidth().height(380.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(MetaCatalog.milestoneRewards, key = { it.level }) { ms ->
                    val claimed = ms.level in profile.claimedMilestoneLevels
                    val ready = MetaProgression.isMilestoneClaimable(profile, ms)
                    val title = if (settings.language == GameLanguage.AR) ms.titleAr else ms.titleEn

                    RoyalPanel(
                        borderColor = if (ready) RoyalColors.Emerald else RoyalColors.Gold.copy(alpha = 0.35f),
                        containerColor = RoyalColors.NavyCard,
                        contentPadding = PaddingValues(12.dp)
                    ) {
                        Text("${strings.milestoneChestLabel(ms.level)} — $title", style = MaterialTheme.typography.titleMedium, color = RoyalColors.Cream)
                        val milestonePowerUpLabels = ms.powerUps.entries.joinToString { (pu, qty) ->
                            val label = when (pu) {
                                PowerUpType.ROYAL_HAMMER -> strings.powerHammer
                                PowerUpType.SIEGE_BOMB -> strings.powerBomb
                                PowerUpType.LIGHTNING_SWORD -> strings.powerLightning
                                PowerUpType.KINGS_SEAL -> strings.powerSeal
                            }
                            "$label ×$qty"
                        }
                        Text("+${ms.coins} ${strings.coinsLabel} • $milestonePowerUpLabels", style = MaterialTheme.typography.bodyMedium, color = RoyalColors.GoldBright)
                        Spacer(Modifier.height(8.dp))
                        RoyalButton(
                            text = when {
                                claimed -> strings.claimed
                                ready -> strings.claim
                                else -> strings.milestoneUnlockNote(ms.level)
                            },
                            onClick = { vm.claimMilestone(ms) },
                            enabled = ready,
                            modifier = Modifier.fillMaxWidth(),
                            tone = if (ready) RoyalButtonTone.EMERALD else RoyalButtonTone.NAVY,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            testTag = "claim_milestone_${ms.level}"
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun LiveEventsOtaDialog(vm: GameViewModel) {
    val otaState by vm.otaState.collectAsStateWithLifecycle()
    val eventsState by vm.activeEventsState.collectAsStateWithLifecycle()
    val featuredCampaigns by vm.featuredCampaigns.collectAsStateWithLifecycle()
    val profile by vm.profile.collectAsStateWithLifecycle()
    val settings by vm.settings.collectAsStateWithLifecycle()
    val strings by vm.strings.collectAsStateWithLifecycle()
    val uriHandler = LocalUriHandler.current
    val isAr = settings.language == GameLanguage.AR

    Dialog(onDismissRequest = { vm.closeLiveEvents() }) {
        RoyalPanel {
            RoyalDialogHeader(
                title = strings.liveEventsTitle,
                subtitle = strings.liveEventsSubtitle,
                onClose = { vm.closeLiveEvents() },
                closeContentDescription = strings.close,
                icon = Icons.Filled.Explore,
                accentColor = RoyalColors.Cyan,
                closeTestTag = "live_events_close_button"
            )
            Spacer(Modifier.height(10.dp))

            // OTA Status Strip
            val srcText = when (otaState.sourceLabel) {
                OtaSourceLabel.GITHUB -> strings.serverSourceGithub
                OtaSourceLabel.BUNDLED -> strings.serverSourceLocal
                OtaSourceLabel.CACHE -> strings.serverSourceCache
                OtaSourceLabel.LOCAL_FILE -> strings.serverSourceLocalFile
                OtaSourceLabel.NONE -> strings.serverOffline
            }
            RoyalPanel(containerColor = RoyalColors.NavyCard, contentPadding = PaddingValues(12.dp)) {
                Text(
                    text = "$srcText • Rev #${otaState.revision} • ${strings.otaStagesLoadedLabel(otaState.remoteLevelsCount)}",
                    style = MaterialTheme.typography.labelLarge,
                    color = RoyalColors.Cyan
                )
                Spacer(Modifier.height(6.dp))
                RoyalButton(
                    text = if (otaState.phase == OtaSyncPhase.SYNCING) strings.serverSyncing else strings.syncNowButton,
                    onClick = { vm.syncOtaNow(isAuto = false) },
                    enabled = otaState.phase != OtaSyncPhase.SYNCING,
                    modifier = Modifier.fillMaxWidth(),
                    tone = RoyalButtonTone.CYAN,
                    icon = Icons.Filled.CloudSync,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    testTag = "live_events_sync_button"
                )
                otaState.pendingUpdate?.let { pending ->
                    Spacer(Modifier.height(6.dp))
                    RoyalButton(
                        text = "${strings.inGameUpdateInstallButton} (Rev #${pending.diff.newRevision})",
                        onClick = {
                            vm.closeLiveEvents()
                            vm.openPendingUpdateDialog()
                        },
                        modifier = Modifier.fillMaxWidth(),
                        tone = RoyalButtonTone.EMERALD,
                        icon = Icons.Filled.CloudDownload,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        testTag = "live_events_install_delta_button"
                    )
                }
            }

            val upd = otaState.appUpdate
            if (otaState.hasNewerAppVersion && upd != null) {
                Spacer(Modifier.height(8.dp))
                RoyalPanel(borderColor = RoyalColors.Emerald, containerColor = RoyalColors.EmeraldDeep.copy(alpha = 0.55f), contentPadding = PaddingValues(12.dp)) {
                    Text(
                        text = "${strings.updateAvailableTitle}: ${BuildConfig.VERSION_NAME} → ${upd.latestVersion}",
                        style = MaterialTheme.typography.titleMedium,
                        color = RoyalColors.Cream
                    )
                    upd.downloadUrl?.let { dl ->
                        Spacer(Modifier.height(6.dp))
                        RoyalButton(
                            text = strings.downloadUpdateButton,
                            onClick = { uriHandler.openUri(dl) },
                            tone = RoyalButtonTone.EMERALD,
                            icon = Icons.Filled.CloudDownload,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            testTag = "ota_download_update_button"
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))
            val events = (eventsState as? CloudUiState.Success)?.data.orEmpty()
            LazyColumn(
                modifier = Modifier.fillMaxWidth().height(270.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(featuredCampaigns, key = { "fc_${it.id}" }) { camp ->
                    val readyTiers = camp.tiers.count { tier ->
                        val claimKey = vm.campaignTierClaimKey(camp.id, tier.id)
                        claimKey !in profile.claimedEventIds && vm.getCampaignTierProgress(tier) >= tier.targetCount
                    }
                    FeaturedCampaignListCard(
                        campaign = camp,
                        isAr = isAr,
                        readyRewardsCount = readyTiers,
                        onEnter = { vm.openFeaturedCampaign(camp.id) },
                        testTag = "live_events_featured_${camp.id}"
                    )
                }
                if (events.isEmpty() && featuredCampaigns.isEmpty()) {
                    item {
                        Text(strings.noEventsYet, style = MaterialTheme.typography.bodyMedium, color = RoyalColors.CreamMuted)
                    }
                } else {
                    items(events, key = { it.id }) { event ->
                        val title = if (settings.language == GameLanguage.AR) event.titleAr else event.titleEn
                        val prog = vm.getEventProgress(event)
                        val claimed = event.id in profile.claimedEventIds
                        val ready = !claimed && prog >= event.targetCount
                        RoyalPanel(containerColor = RoyalColors.NavyCard, contentPadding = PaddingValues(10.dp)) {
                            Text(title, style = MaterialTheme.typography.titleMedium, color = RoyalColors.Cream, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Spacer(Modifier.height(4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${strings.eventProgressLabel(prog, event.targetCount)} • +${event.rewardCoins} ${strings.coinsLabel}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = RoyalColors.GoldBright
                                )
                                RoyalButton(
                                    text = if (claimed) strings.claimed else strings.claim,
                                    onClick = { vm.claimLiveEvent(event) },
                                    enabled = ready,
                                    tone = if (ready) RoyalButtonTone.EMERALD else RoyalButtonTone.NAVY,
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                    testTag = "ota_claim_event_${event.id}"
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
fun InGameUpdateDialog(vm: GameViewModel) {
    val otaState by vm.otaState.collectAsStateWithLifecycle()
    val settings by vm.settings.collectAsStateWithLifecycle()
    val strings by vm.strings.collectAsStateWithLifecycle()
    val uriHandler = LocalUriHandler.current
    val pending = otaState.pendingUpdate ?: return
    val isAr = settings.language == GameLanguage.AR
    val diff = pending.diff
    val appUpd = pending.incomingPayload.appUpdate
    val force = appUpd?.forceUpdate == true

    val kbVal = ((diff.payloadBytes.coerceAtLeast(256L)) / 102.4).toInt() / 10.0
    val sizeText = if (kbVal >= 1024.0) {
        String.format(java.util.Locale.US, "%.1f MB", kbVal / 1024.0)
    } else {
        String.format(java.util.Locale.US, "%.1f KB", kbVal.coerceAtLeast(0.5))
    }

    Dialog(onDismissRequest = { if (!force) vm.dismissInGameUpdateDialog() }) {
        RoyalPanel(borderColor = RoyalColors.Emerald) {
            RoyalDialogHeader(
                title = strings.inGameUpdateTitle,
                subtitle = strings.inGameUpdateSubtitle,
                onClose = { if (!force) vm.dismissInGameUpdateDialog() },
                closeContentDescription = strings.inGameUpdateLaterButton,
                icon = Icons.Filled.CloudDownload,
                accentColor = RoyalColors.Emerald,
                closeTestTag = "in_game_update_close_button"
            )
            Spacer(Modifier.height(10.dp))

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = RoyalColors.NavyCard,
                border = BorderStroke(1.dp, RoyalColors.Gold.copy(alpha = 0.45f)),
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
                            text = "Rev #${diff.previousRevision} → #${diff.newRevision}",
                            style = MaterialTheme.typography.titleSmall,
                            color = RoyalColors.GoldBright
                        )
                        Text(
                            text = strings.inGameUpdateSizeLabel(sizeText),
                            style = MaterialTheme.typography.labelLarge,
                            color = RoyalColors.Cyan
                        )
                    }

                    if (diff.totalLevelChanges > 0) {
                        val previewNums = (diff.addedLevelNumbers + diff.updatedLevelNumbers)
                            .distinct().sorted().take(6).joinToString(", #", prefix = "#")
                        Text(
                            text = "• ${strings.inGameUpdateAddedLevels(diff.totalLevelChanges)} ($previewNums)",
                            style = MaterialTheme.typography.bodyMedium,
                            color = RoyalColors.Cream
                        )
                    }
                    if (diff.totalEventChanges > 0) {
                        Text(
                            text = "• ${strings.inGameUpdateAddedEvents(diff.totalEventChanges)}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = RoyalColors.Cream
                        )
                    }
                    if (diff.totalExtraChanges > 0) {
                        Text(
                            text = "• ${strings.inGameUpdateAddedExtras(diff.totalExtraChanges)}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = RoyalColors.Cream
                        )
                    }
                    if (diff.hasFeaturedCampaignChange) {
                        val fcTitles = buildList {
                            pending.incomingPayload.featuredCampaign?.let { add(it) }
                            addAll(pending.incomingPayload.featuredCampaigns)
                        }.distinctBy { it.id }.joinToString(", ") { fc ->
                            if (isAr) fc.titleAr else fc.titleEn
                        }
                        Text(
                            text = "• ${strings.inGameUpdateMajorEvent(fcTitles)}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = RoyalColors.GoldBright
                        )
                    }
                    if (diff.hasConfigChanges) {
                        Text(
                            text = "• ${strings.inGameUpdateConfigChanged}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = RoyalColors.Cream
                        )
                    }
                    val notes = if (isAr) appUpd?.notesAr else appUpd?.notesEn
                    if (!notes.isNullOrBlank()) {
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = notes,
                            style = MaterialTheme.typography.bodySmall,
                            color = RoyalColors.CreamMuted
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))
            RoyalButton(
                text = if (otaState.isApplyingUpdate) strings.inGameUpdateInstalling else strings.inGameUpdateInstallButton,
                onClick = { vm.applyPendingOtaUpdate() },
                enabled = !otaState.isApplyingUpdate,
                modifier = Modifier.fillMaxWidth(),
                tone = RoyalButtonTone.EMERALD,
                icon = Icons.Filled.CloudDownload,
                testTag = "in_game_update_install_button"
            )

            if (otaState.hasNewerAppVersion && appUpd?.downloadUrl != null) {
                Spacer(Modifier.height(8.dp))
                RoyalButton(
                    text = "${strings.downloadUpdateButton} (APK ${appUpd.latestVersion})",
                    onClick = { uriHandler.openUri(appUpd.downloadUrl) },
                    modifier = Modifier.fillMaxWidth(),
                    tone = RoyalButtonTone.CYAN,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    testTag = "in_game_update_apk_button"
                )
            }

            if (!force) {
                Spacer(Modifier.height(8.dp))
                RoyalButton(
                    text = strings.inGameUpdateLaterButton,
                    onClick = { vm.dismissInGameUpdateDialog() },
                    modifier = Modifier.fillMaxWidth(),
                    tone = RoyalButtonTone.NAVY,
                    testTag = "in_game_update_later_button"
                )
            }
        }
    }
}
