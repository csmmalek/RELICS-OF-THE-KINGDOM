package com.example.relics.ui.dialogs

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.relics.data.AvatarCatalog
import com.example.relics.data.AvatarFrameCatalog
import com.example.relics.model.AvatarFrameId
import com.example.relics.model.GameLanguage
import com.example.relics.ui.components.AnimatedAvatarWithFrame
import com.example.relics.ui.components.AnimatedFramePreviewRing
import com.example.relics.ui.components.RoyalButton
import com.example.relics.ui.components.RoyalButtonTone
import com.example.relics.ui.components.RoyalDialogHeader
import com.example.relics.ui.components.RoyalPanel
import com.example.R
import com.example.relics.ui.screens.royalTextFieldColors
import com.example.relics.ui.theme.RoyalColors
import com.example.relics.viewmodel.GameViewModel

@Composable
fun AuthPromptDialog(vm: GameViewModel) {
    var displayName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var createMode by remember { mutableStateOf(false) }
    var showPassword by remember { mutableStateOf(false) }
    val strings by vm.strings.collectAsStateWithLifecycle()
    val isSigningIn by vm.isSigningIn.collectAsStateWithLifecycle()
    val errorMsg by vm.authErrorMessage.collectAsStateWithLifecycle()
    val infoMsg by vm.authInfoMessage.collectAsStateWithLifecycle()

    Dialog(onDismissRequest = { vm.dismissAuthPrompt() }) {
        RoyalPanel(borderColor = RoyalColors.Cyan) {
            RoyalDialogHeader(
                title = strings.accountTitle,
                onClose = { vm.dismissAuthPrompt() },
                closeContentDescription = strings.cancel,
                icon = Icons.Filled.VerifiedUser,
                accentColor = RoyalColors.Cyan,
                closeTestTag = "auth_close_button"
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = strings.accountBody,
                style = MaterialTheme.typography.bodyLarge,
                color = RoyalColors.CreamMuted
            )
            if (!errorMsg.isNullOrBlank()) {
                Spacer(Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = RoyalColors.CrimsonDeep,
                    border = BorderStroke(1.dp, RoyalColors.Crimson)
                ) {
                    Text(
                        text = errorMsg.orEmpty(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = RoyalColors.Cream,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }
            if (!infoMsg.isNullOrBlank()) {
                Spacer(Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = RoyalColors.EmeraldDeep,
                    border = BorderStroke(1.dp, RoyalColors.Emerald)
                ) {
                    Text(
                        text = infoMsg.orEmpty(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = RoyalColors.Cream,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            if (createMode) {
                OutlinedTextField(
                    value = displayName,
                    onValueChange = { displayName = it.take(40) },
                    label = { Text(strings.registrationNameLabel) },
                    singleLine = true,
                    enabled = !isSigningIn,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    colors = royalTextFieldColors(),
                    modifier = Modifier.fillMaxWidth().testTag("auth_display_name_input")
                )
                Spacer(Modifier.height(8.dp))
            }
            OutlinedTextField(
                value = email,
                onValueChange = { email = it.take(120) },
                label = { Text(strings.emailLabel) },
                singleLine = true,
                enabled = !isSigningIn,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
                colors = royalTextFieldColors(),
                modifier = Modifier.fillMaxWidth().testTag("auth_email_input")
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = password,
                onValueChange = { password = it.take(64) },
                label = { Text(strings.passwordLabel) },
                singleLine = true,
                enabled = !isSigningIn,
                visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    IconButton(onClick = { showPassword = !showPassword }) {
                        Icon(
                            imageVector = if (showPassword) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                            contentDescription = null,
                            tint = RoyalColors.Gold
                        )
                    }
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                colors = royalTextFieldColors(),
                modifier = Modifier.fillMaxWidth().testTag("auth_password_input")
            )
            Spacer(Modifier.height(12.dp))
            if (isSigningIn) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.Center
                ) {
                    CircularProgressIndicator(color = RoyalColors.Gold)
                }
            } else {
                RoyalButton(
                    text = if (createMode) strings.createAccountButton else strings.signInButton,
                    onClick = { vm.signInWithEmail(email, password, createMode, displayName) },
                    modifier = Modifier.fillMaxWidth(),
                    tone = RoyalButtonTone.GOLD,
                    icon = Icons.Filled.VerifiedUser,
                    testTag = "auth_email_submit_button"
                )
                Text(
                    text = if (createMode) strings.switchToSignIn else strings.switchToCreateAccount,
                    style = MaterialTheme.typography.labelLarge,
                    color = RoyalColors.Gold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            createMode = !createMode
                            vm.clearAuthFeedback()
                        }
                        .padding(vertical = 8.dp)
                        .testTag("auth_toggle_mode")
                )
                if (!createMode) {
                    Text(
                        text = strings.forgotPassword,
                        style = MaterialTheme.typography.labelMedium,
                        color = RoyalColors.CreamMuted,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { vm.sendPasswordReset(email) }
                            .padding(vertical = 4.dp)
                            .testTag("auth_forgot_password")
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            RoyalButton(
                text = strings.continueAsGuest,
                onClick = { vm.dismissAuthPrompt() },
                modifier = Modifier.fillMaxWidth(),
                tone = RoyalButtonTone.NAVY,
                testTag = "auth_continue_guest_button"
            )
        }
    }
}

@Composable
fun AvatarPickerDialog(vm: GameViewModel) {
    val profile by vm.profile.collectAsStateWithLifecycle()
    val settings by vm.settings.collectAsStateWithLifecycle()
    val strings by vm.strings.collectAsStateWithLifecycle()
    val isDeveloper by vm.isDeveloper.collectAsStateWithLifecycle()
    val isAr = settings.language == GameLanguage.AR

    var draftName by remember(profile.displayName) { mutableStateOf(profile.displayName) }
    var useCardUnlock by remember { mutableStateOf(false) }
    var selectedAvatarId by remember(profile.equippedAvatarId) { mutableStateOf(profile.equippedAvatarId) }
    var selectedFrameId by remember(profile.equippedFrameId) {
        mutableStateOf(AvatarFrameId.safeParse(profile.equippedFrameId))
    }

    val canEditName = !profile.nameLocked || isDeveloper || (useCardUnlock && profile.nameChangeCards > 0)
    val previewAvatar = AvatarCatalog.avatarById(selectedAvatarId)

    Dialog(onDismissRequest = { vm.closeAvatarPicker() }) {
        RoyalPanel(modifier = Modifier.imePadding()) {
            RoyalDialogHeader(
                title = strings.avatarsTitle,
                subtitle = "${strings.playerIdLabel}: ${profile.playerCode}",
                onClose = { vm.closeAvatarPicker() },
                closeContentDescription = strings.close,
                icon = Icons.Filled.Person,
                closeTestTag = "avatar_close_button"
            )
            Spacer(Modifier.height(8.dp))

            // Combined Live Identity Preview (Selected Avatar + Selected Frame)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AnimatedAvatarWithFrame(
                    avatarRes = previewAvatar.drawableRes,
                    frameId = selectedFrameId?.name,
                    size = 74.dp,
                    reduceMotion = settings.reduceMotion,
                    contentDescription = strings.avatarNames[previewAvatar.id] ?: previewAvatar.id
                )
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    OutlinedTextField(
                        value = draftName,
                        onValueChange = { if (canEditName) draftName = it.take(40) },
                        label = { Text(strings.displayNameLabel) },
                        singleLine = true,
                        enabled = canEditName,
                        modifier = Modifier.fillMaxWidth().testTag("avatar_name_input"),
                        colors = royalTextFieldColors()
                    )
                    if (profile.nameLocked && !isDeveloper) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "${strings.nameChangeCardsCountLabel(profile.nameChangeCards)} • ${strings.nameLockedHint}",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (profile.nameChangeCards > 0) RoyalColors.GoldBright else RoyalColors.Amber,
                            maxLines = 2
                        )
                        if (profile.nameChangeCards > 0 && !useCardUnlock) {
                            Spacer(Modifier.height(4.dp))
                            Surface(
                                onClick = { useCardUnlock = true },
                                shape = RoundedCornerShape(8.dp),
                                color = RoyalColors.Gold.copy(alpha = 0.22f),
                                border = BorderStroke(1.dp, RoyalColors.GoldBright),
                                modifier = Modifier.defaultMinSize(minHeight = 36.dp).testTag("avatar_unlock_rename_card")
                            ) {
                                Text(
                                    text = strings.useNameChangeCardAction,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = RoyalColors.GoldBright,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            // Horizontal Frame Selector Strip (None + All 10 frames)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    onClick = { selectedFrameId = null },
                    modifier = Modifier
                        .defaultMinSize(minWidth = 64.dp, minHeight = 48.dp)
                        .testTag("avatar_frame_none"),
                    shape = RoundedCornerShape(12.dp),
                    color = if (selectedFrameId == null) RoyalColors.NavyElevated else RoyalColors.NavyCard,
                    border = BorderStroke(
                        if (selectedFrameId == null) 2.dp else 1.dp,
                        if (selectedFrameId == null) RoyalColors.GoldBright else RoyalColors.Slate.copy(alpha = 0.4f)
                    )
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                        Text(
                            text = if (isAr) "بلا إطار" else "None",
                            style = MaterialTheme.typography.labelMedium,
                            color = RoyalColors.Cream
                        )
                    }
                }

                AvatarFrameCatalog.FRAMES.forEach { def ->
                    val owned = def.id.name in profile.unlockedFrames
                    val selected = selectedFrameId == def.id
                    Surface(
                        onClick = { if (owned) selectedFrameId = def.id },
                        enabled = owned,
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .alpha(if (owned) 1f else 0.45f)
                            .testTag("avatar_frame_pick_${def.id.name.lowercase()}"),
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) RoyalColors.NavyElevated else RoyalColors.NavyCard,
                        border = BorderStroke(
                            if (selected) 2.dp else 1.dp,
                            if (selected) RoyalColors.GoldBright else RoyalColors.Gold.copy(alpha = 0.25f)
                        )
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            AnimatedFramePreviewRing(
                                frameId = def.id,
                                size = 34.dp,
                                reduceMotion = settings.reduceMotion
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (isAr) def.titleAr else def.titleEn,
                                style = MaterialTheme.typography.labelSmall,
                                color = RoyalColors.Cream,
                                maxLines = 1
                            )
                            if (!owned) {
                                Spacer(Modifier.width(4.dp))
                                Image(
                                    painter = painterResource(R.drawable.ext_ic_lock),
                                    contentDescription = null,
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            // All 10 Standalone Square Avatars
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier.fillMaxWidth().height(235.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(AvatarCatalog.AVATARS, key = { it.id }) { av ->
                    val unlocked = AvatarCatalog.isAvatarUnlocked(av, profile)
                    val selected = av.id == selectedAvatarId
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) RoyalColors.NavyElevated else RoyalColors.NavyCard,
                        border = BorderStroke(
                            if (selected) 2.dp else 1.dp,
                            if (selected) RoyalColors.Gold else RoyalColors.Gold.copy(alpha = 0.25f)
                        ),
                        modifier = Modifier
                            .clickable(enabled = unlocked) { selectedAvatarId = av.id }
                            .alpha(if (unlocked) 1f else 0.55f)
                            .testTag("avatar_item_${av.id}")
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Image(
                                painter = painterResource(av.drawableRes),
                                contentDescription = strings.avatarNames[av.id] ?: av.id,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .border(
                                        1.5.dp,
                                        if (selected) RoyalColors.GoldBright else RoyalColors.Slate,
                                        RoundedCornerShape(12.dp)
                                    )
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = strings.avatarNames[av.id] ?: av.id,
                                style = MaterialTheme.typography.labelLarge,
                                color = RoyalColors.Cream,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (unlocked) strings.avatarUnlocked else (strings.avatarUnlockHints[av.id] ?: ""),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (unlocked) RoyalColors.Emerald else RoyalColors.Slate,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            RoyalButton(
                text = strings.saveIdentity,
                onClick = { vm.updatePlayerIdentity(draftName, selectedAvatarId, selectedFrameId) },
                enabled = draftName.trim().isNotEmpty(),
                modifier = Modifier.fillMaxWidth(),
                tone = RoyalButtonTone.GOLD,
                icon = Icons.Filled.Check,
                testTag = "avatar_save_button"
            )
        }
    }
}
