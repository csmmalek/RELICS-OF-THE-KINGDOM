package com.example.relics.ui.dialogs

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Redeem
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.relics.model.GameLanguage
import com.example.relics.ui.components.RoyalButton
import com.example.relics.ui.components.RoyalButtonTone
import com.example.relics.ui.components.RoyalDialogHeader
import com.example.relics.ui.components.RoyalPanel
import com.example.relics.ui.screens.royalTextFieldColors
import com.example.relics.ui.theme.RoyalColors
import com.example.relics.viewmodel.GameViewModel
import java.text.DateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.delay

@Composable
fun PublicMailboxDialog(vm: GameViewModel) {
    val context = LocalContext.current
    val mails by vm.publicMailState.collectAsStateWithLifecycle()
    val profile by vm.profile.collectAsStateWithLifecycle()
    val settings by vm.settings.collectAsStateWithLifecycle()
    val strings by vm.strings.collectAsStateWithLifecycle()
    val isAr = settings.language == GameLanguage.AR
    var copiedBanner by remember { mutableStateOf<String?>(null) }

    Dialog(onDismissRequest = { vm.closeMailbox() }) {
        RoyalPanel(borderColor = RoyalColors.GoldBright) {
            RoyalDialogHeader(
                title = strings.mailboxTitle,
                onClose = { vm.closeMailbox() },
                closeContentDescription = strings.close,
                icon = Icons.Filled.Email,
                accentColor = RoyalColors.GoldBright,
                closeTestTag = "mailbox_close_button"
            )
            if (copiedBanner != null) {
                Spacer(Modifier.height(6.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = RoyalColors.EmeraldDeep,
                    border = BorderStroke(1.dp, RoyalColors.Emerald),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = copiedBanner.orEmpty(),
                        style = MaterialTheme.typography.labelMedium,
                        color = RoyalColors.Cream,
                        modifier = Modifier.padding(8.dp)
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            if (mails.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = strings.mailboxEmpty,
                        style = MaterialTheme.typography.bodyLarge,
                        color = RoyalColors.CreamMuted,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(380.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(mails, key = { it.id }) { mail ->
                        val claimed = mail.id in profile.claimedPublicMailIds
                        val title = if (isAr) mail.titleAr.ifBlank { mail.titleEn } else mail.titleEn.ifBlank { mail.titleAr }
                        val body = if (isAr) mail.bodyAr.ifBlank { mail.bodyEn } else mail.bodyEn.ifBlank { mail.bodyAr }

                        RoyalPanel(
                            borderColor = if (mail.hasAttachableGift && !claimed) RoyalColors.Emerald else RoyalColors.Gold.copy(alpha = 0.45f),
                            containerColor = RoyalColors.NavyCard,
                            contentPadding = PaddingValues(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = RoyalColors.Amethyst.copy(alpha = 0.28f),
                                    border = BorderStroke(1.dp, RoyalColors.Amethyst.copy(alpha = 0.7f))
                                ) {
                                    Text(
                                        text = mail.category,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = RoyalColors.Cream,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                                if (mail.createdAtMs > 0L) {
                                    Text(
                                        text = DateFormat.getDateInstance(DateFormat.SHORT).format(Date(mail.createdAtMs)),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = RoyalColors.CreamMuted
                                    )
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = title,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = RoyalColors.GoldBright
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = body,
                                style = MaterialTheme.typography.bodyMedium,
                                color = RoyalColors.Cream
                            )

                            mail.promoCode?.let { promo ->
                                Spacer(Modifier.height(8.dp))
                                Surface(
                                    onClick = {
                                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                        cm?.setPrimaryClip(ClipData.newPlainText("promo", promo))
                                        copiedBanner = "${strings.mailboxCopyCode}: $promo"
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    color = RoyalColors.NavyElevated,
                                    border = BorderStroke(1.dp, RoyalColors.Cyan.copy(alpha = 0.7f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = promo,
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                            color = RoyalColors.Cyan
                                        )
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Filled.ContentCopy, contentDescription = strings.mailboxCopyCode, tint = RoyalColors.GoldBright, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text(strings.mailboxCopyCode, style = MaterialTheme.typography.labelSmall, color = RoyalColors.GoldBright)
                                        }
                                    }
                                }
                            }

                            if (mail.hasAttachableGift) {
                                Spacer(Modifier.height(8.dp))
                                val rewardSummary = buildString {
                                    if (mail.rewardCoins > 0) append("+${mail.rewardCoins} ${strings.coinsLabel} ")
                                    if (mail.rewardNameChangeCards > 0) append("+${mail.rewardNameChangeCards} ${strings.nameChangeCardLabel} ")
                                    if (mail.rewardPowerUp != "NONE" && mail.rewardPowerUpCount > 0) {
                                        append("+${mail.rewardPowerUpCount} ${mail.rewardPowerUp}")
                                    }
                                }.trim()
                                Text(
                                    text = rewardSummary,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = RoyalColors.GoldBright
                                )
                                Spacer(Modifier.height(6.dp))
                                RoyalButton(
                                    text = if (claimed) strings.mailboxClaimed else strings.mailboxClaimReward,
                                    onClick = { vm.claimPublicMailGift(mail) },
                                    enabled = !claimed,
                                    modifier = Modifier.fillMaxWidth(),
                                    tone = if (claimed) RoyalButtonTone.NAVY else RoyalButtonTone.EMERALD,
                                    icon = if (claimed) Icons.Filled.CheckCircle else Icons.Filled.CardGiftcard,
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                    testTag = "mail_claim_${mail.id}"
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
fun RedeemGiftCodeDialog(vm: GameViewModel) {
    val strings by vm.strings.collectAsStateWithLifecycle()
    var codeInput by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var statusSuccess by remember { mutableStateOf<Boolean?>(null) }
    var statusMessage by remember { mutableStateOf<String?>(null) }

    Dialog(onDismissRequest = { vm.closeRedeemCodeDialog() }) {
        RoyalPanel(
            borderColor = RoyalColors.Amethyst,
            modifier = Modifier.imePadding()
        ) {
            RoyalDialogHeader(
                title = strings.redeemCodeTitle,
                onClose = { vm.closeRedeemCodeDialog() },
                closeContentDescription = strings.close,
                icon = Icons.Filled.Redeem,
                accentColor = RoyalColors.Amethyst,
                closeTestTag = "redeem_close_button"
            )
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = codeInput,
                onValueChange = { codeInput = it.uppercase().take(32) },
                label = { Text(strings.redeemCodeHint) },
                singleLine = true,
                enabled = !busy,
                colors = royalTextFieldColors(),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("redeem_code_input")
            )
            if (statusMessage != null) {
                Spacer(Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (statusSuccess == true) RoyalColors.EmeraldDeep else RoyalColors.CrimsonDeep,
                    border = BorderStroke(1.dp, if (statusSuccess == true) RoyalColors.Emerald else RoyalColors.Crimson),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = statusMessage.orEmpty(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = RoyalColors.Cream,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }
            Spacer(Modifier.height(14.dp))
            RoyalButton(
                text = strings.redeemCodeButton,
                onClick = {
                    busy = true
                    vm.redeemGiftCode(codeInput) { ok, msg ->
                        busy = false
                        statusSuccess = ok
                        statusMessage = msg
                        if (ok) codeInput = ""
                    }
                },
                enabled = !busy && codeInput.trim().length >= 3,
                modifier = Modifier.fillMaxWidth(),
                tone = RoyalButtonTone.GOLD,
                icon = Icons.Filled.CardGiftcard,
                testTag = "redeem_code_submit_button"
            )
        }
    }
}

@Composable
fun SupportReportDialog(vm: GameViewModel) {
    val strings by vm.strings.collectAsStateWithLifecycle()
    val profile by vm.profile.collectAsStateWithLifecycle()
    val reports by vm.mySupportReportsState.collectAsStateWithLifecycle()

    var category by remember { mutableStateOf("SUPPORT") }
    var targetCode by remember { mutableStateOf("") }
    var subject by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var feedbackOk by remember { mutableStateOf<Boolean?>(null) }
    var feedbackText by remember { mutableStateOf<String?>(null) }

    Dialog(onDismissRequest = { vm.closeSupportReportDialog() }) {
        RoyalPanel(
            borderColor = RoyalColors.Cyan,
            modifier = Modifier.imePadding()
        ) {
            RoyalDialogHeader(
                title = strings.supportReportTitle,
                subtitle = "${strings.playerIdLabel}: ${profile.playerCode}",
                onClose = { vm.closeSupportReportDialog() },
                closeContentDescription = strings.close,
                icon = Icons.Filled.SupportAgent,
                accentColor = RoyalColors.Cyan,
                closeTestTag = "support_close_button"
            )
            Spacer(Modifier.height(8.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(410.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(strings.reportCategoryLabel, style = MaterialTheme.typography.labelLarge, color = RoyalColors.Cream)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(
                        "SUPPORT" to strings.reportCatSupport,
                        "HACKER" to strings.reportCatHacker,
                        "BUG" to strings.reportCatBug
                    ).forEach { (cat, label) ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = {
                                Text(
                                    text = label,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    fontSize = 11.sp
                                )
                            },
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("support_cat_${cat.lowercase()}"),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = if (cat == "HACKER") RoyalColors.Crimson else RoyalColors.Gold,
                                selectedLabelColor = if (cat == "HACKER") Color.White else RoyalColors.NavyDeep,
                                containerColor = RoyalColors.NavyCard,
                                labelColor = RoyalColors.CreamMuted
                            )
                        )
                    }
                }

                if (category == "HACKER") {
                    OutlinedTextField(
                        value = targetCode,
                        onValueChange = { targetCode = it.uppercase().take(24) },
                        label = { Text(strings.reportTargetIdHint) },
                        singleLine = true,
                        colors = royalTextFieldColors(),
                        modifier = Modifier.fillMaxWidth().testTag("support_target_id_input")
                    )
                }

                OutlinedTextField(
                    value = subject,
                    onValueChange = { subject = it.take(80) },
                    label = { Text(strings.reportSubjectHint) },
                    singleLine = true,
                    colors = royalTextFieldColors(),
                    modifier = Modifier.fillMaxWidth().testTag("support_subject_input")
                )

                OutlinedTextField(
                    value = message,
                    onValueChange = { message = it.take(500) },
                    label = { Text(strings.reportMessageHint) },
                    minLines = 2,
                    maxLines = 4,
                    colors = royalTextFieldColors(),
                    modifier = Modifier.fillMaxWidth().testTag("support_message_input")
                )

                if (feedbackText != null) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (feedbackOk == true) RoyalColors.EmeraldDeep else RoyalColors.CrimsonDeep,
                        border = BorderStroke(1.dp, if (feedbackOk == true) RoyalColors.Emerald else RoyalColors.Crimson),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = feedbackText.orEmpty(),
                            style = MaterialTheme.typography.labelMedium,
                            color = RoyalColors.Cream,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }

                RoyalButton(
                    text = strings.submitReportButton,
                    onClick = {
                        busy = true
                        vm.submitSupportReport(
                            category = category,
                            targetPlayerCode = targetCode,
                            subject = subject,
                            message = message
                        ) { ok, msg ->
                            busy = false
                            feedbackOk = ok
                            feedbackText = msg
                            if (ok) {
                                subject = ""
                                message = ""
                                targetCode = ""
                            }
                        }
                    },
                    enabled = !busy && message.trim().length >= 4,
                    modifier = Modifier.fillMaxWidth(),
                    tone = if (category == "HACKER") RoyalButtonTone.CRIMSON else RoyalButtonTone.EMERALD,
                    icon = if (category == "HACKER") Icons.Filled.Flag else Icons.AutoMirrored.Filled.Send,
                    testTag = "support_submit_button"
                )

                if (reports.isNotEmpty()) {
                    Spacer(Modifier.height(6.dp))
                    Text(strings.myReportsTitle, style = MaterialTheme.typography.titleMedium, color = RoyalColors.GoldBright)
                    reports.forEach { rep ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = RoyalColors.NavyCard,
                            border = BorderStroke(1.dp, RoyalColors.Gold.copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "${rep.category} • ${rep.subject.ifBlank { "#" + rep.id.take(6) }}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = RoyalColors.Cream,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = rep.status,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = if (rep.status == "RESOLVED") RoyalColors.Emerald else RoyalColors.Amber
                                    )
                                }
                                Text(rep.message, style = MaterialTheme.typography.bodySmall, color = RoyalColors.CreamMuted)
                                if (rep.adminReply.isNotBlank()) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = RoyalColors.EmeraldDeep.copy(alpha = 0.55f),
                                        border = BorderStroke(1.dp, RoyalColors.Emerald.copy(alpha = 0.5f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = rep.adminReply,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = RoyalColors.Cream,
                                            modifier = Modifier.padding(8.dp)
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
}

@Composable
fun BannedLockoutGate(vm: GameViewModel) {
    val context = LocalContext.current
    val strings by vm.strings.collectAsStateWithLifecycle()
    val banUntilMs by vm.activeBanUntilMs.collectAsStateWithLifecycle()
    val banReason by vm.activeBanReason.collectAsStateWithLifecycle()
    val profile by vm.profile.collectAsStateWithLifecycle()
    val settings by vm.settings.collectAsStateWithLifecycle()
    val isAr = settings.language == GameLanguage.AR

    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(banUntilMs, profile.bannedUntilEpochMs) {
        while (true) {
            nowMs = System.currentTimeMillis()
            delay(1000L)
        }
    }

    val effectiveUntil = maxOf(banUntilMs, profile.bannedUntilEpochMs)
    val effectiveReason = banReason.ifBlank { profile.banReason }
    val remainingMs = (effectiveUntil - nowMs).coerceAtLeast(0L)

    val countdownText = if (effectiveUntil > nowMs) {
        val totalSec = remainingMs / 1000L
        val days = totalSec / 86400L
        val hours = (totalSec % 86400L) / 3600L
        val mins = (totalSec % 3600L) / 60L
        val secs = totalSec % 60L
        if (days > 0) {
            String.format(Locale.US, "%dd %02d:%02d:%02d", days, hours, mins, secs)
        } else {
            String.format(Locale.US, "%02d:%02d:%02d", hours, mins, secs)
        }
    } else {
        if (isAr) "معلّق من الإدارة" else "Suspended by Administration"
    }

    BackHandler(enabled = true) {}

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF28050D), Color(0xFF14030A), RoyalColors.NavyDeep)
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(20.dp)
            .testTag("banned_lockout_gate"),
        contentAlignment = Alignment.Center
    ) {
        RoyalPanel(
            borderColor = RoyalColors.Crimson,
            containerColor = RoyalColors.NavySurface,
            modifier = Modifier.widthIn(max = 500.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Block,
                    contentDescription = strings.bannedTitle,
                    tint = RoyalColors.Crimson,
                    modifier = Modifier.size(56.dp)
                )
                Text(
                    text = strings.bannedTitle,
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = RoyalColors.Crimson,
                    textAlign = TextAlign.Center
                )
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = RoyalColors.CrimsonDeep.copy(alpha = 0.7f),
                    border = BorderStroke(1.2.dp, RoyalColors.Crimson.copy(alpha = 0.8f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = strings.banRemainingLabel,
                            style = MaterialTheme.typography.labelLarge,
                            color = RoyalColors.CreamMuted
                        )
                        Text(
                            text = countdownText,
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = RoyalColors.GoldBright
                        )
                        if (effectiveUntil > 0L) {
                            Text(
                                text = "${strings.bannedUntilLabel}: ${DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(effectiveUntil))}",
                                style = MaterialTheme.typography.labelSmall,
                                color = RoyalColors.CreamMuted,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
                if (effectiveReason.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = RoyalColors.NavyCard,
                        border = BorderStroke(1.dp, RoyalColors.Gold.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(strings.banReasonLabel, style = MaterialTheme.typography.labelLarge, color = RoyalColors.GoldBright)
                            Spacer(Modifier.height(4.dp))
                            Text(effectiveReason, style = MaterialTheme.typography.bodyMedium, color = RoyalColors.Cream)
                        }
                    }
                }
                RoyalButton(
                    text = strings.banSignOutButton,
                    onClick = { vm.signOut(context) },
                    modifier = Modifier.fillMaxWidth(),
                    tone = RoyalButtonTone.CRIMSON,
                    icon = Icons.AutoMirrored.Filled.Logout,
                    testTag = "banned_signout_button"
                )
            }
        }
    }
}
