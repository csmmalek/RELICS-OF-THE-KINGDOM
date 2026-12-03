package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AvatarCatalog
import com.example.i18n.GameStrings
import com.example.model.PlayerProfile
import com.example.ui.components.KingMascotCanvas
import com.example.ui.components.KingMood
import com.example.ui.components.RoyalButton
import com.example.ui.components.RoyalButtonStyle
import com.example.ui.components.RoyalDialogHeader
import com.example.ui.components.RoyalOverlayBackdrop
import com.example.ui.components.RoyalPanel
import com.example.ui.theme.LocalRoyalColors
import com.example.ui.theme.RoyalCobalt
import com.example.ui.theme.RoyalNavy
import com.example.ui.theme.WarmIvory

@Composable
fun AuthPromptDialog(
    strings: GameStrings,
    guestMaxLevel: Int,
    isSigningIn: Boolean,
    errorMessage: String?,
    onSubmit: (email: String, password: String, createAccount: Boolean) -> Unit,
    onForgotPassword: (email: String) -> Unit,
    onContinueGuest: () -> Unit
) {
    val colors = LocalRoyalColors.current
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var createMode by remember { mutableStateOf(false) }
    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = colors.goldBright,
        unfocusedBorderColor = colors.gold.copy(alpha = 0.6f),
        focusedTextColor = WarmIvory,
        unfocusedTextColor = WarmIvory,
        focusedLabelColor = colors.goldBright,
        unfocusedLabelColor = WarmIvory.copy(alpha = 0.75f),
        cursorColor = colors.goldBright
    )

    RoyalOverlayBackdrop(onDismiss = if (!isSigningIn) onContinueGuest else null) {
        RoyalPanel(
            modifier = Modifier
                .safeDrawingPadding()
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .widthIn(max = 430.dp)
        ) {
            RoyalDialogHeader(title = strings.accountTitle)
            Spacer(Modifier.height(12.dp))

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                KingMascotCanvas(mood = KingMood.HAPPY, modifier = Modifier.size(92.dp))
                Spacer(Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = RoyalNavy,
                    border = BorderStroke(1.dp, colors.gold.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = strings.guestTrialBanner(guestMaxLevel),
                        color = colors.goldBright,
                        style = MaterialTheme.typography.labelLarge,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    text = strings.accountBody,
                    color = WarmIvory,
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center
                )
            }

            if (!errorMessage.isNullOrBlank()) {
                Spacer(Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = colors.crimsonDark.copy(alpha = 0.85f),
                    border = BorderStroke(1.dp, colors.crimsonTop),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = errorMessage,
                        color = WarmIvory,
                        style = MaterialTheme.typography.bodySmall,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            OutlinedTextField(
                value = email,
                onValueChange = { email = it.take(120) },
                label = { Text(strings.emailLabel) },
                singleLine = true,
                enabled = !isSigningIn,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth().testTag("auth_email_input")
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = password,
                onValueChange = { password = it.take(64) },
                label = { Text(strings.passwordLabel) },
                singleLine = true,
                enabled = !isSigningIn,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth().testTag("auth_password_input")
            )

            Spacer(Modifier.height(12.dp))

            if (isSigningIn) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressIndicator(
                        color = colors.goldBright,
                        modifier = Modifier.size(28.dp),
                        strokeWidth = 3.dp
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = strings.loadingLabel,
                        color = WarmIvory,
                        style = MaterialTheme.typography.titleSmall
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    RoyalButton(
                        text = if (createMode) strings.createAccountButton else strings.signInButton,
                        onClick = { onSubmit(email, password, createMode) },
                        style = RoyalButtonStyle.PRIMARY_EMERALD,
                        icon = Icons.Rounded.AccountCircle,
                        testTag = "auth_email_submit_button"
                    )
                    Text(
                        text = if (createMode) strings.switchToSignIn else strings.switchToCreateAccount,
                        color = colors.goldBright,
                        style = MaterialTheme.typography.labelLarge,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { createMode = !createMode }
                            .padding(vertical = 6.dp)
                            .testTag("auth_toggle_mode")
                    )
                    if (!createMode) {
                        Text(
                            text = strings.forgotPassword,
                            color = WarmIvory.copy(alpha = 0.85f),
                            style = MaterialTheme.typography.labelMedium,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onForgotPassword(email) }
                                .padding(vertical = 4.dp)
                                .testTag("auth_forgot_password")
                        )
                    }
                    RoyalButton(
                        text = strings.continueAsGuest,
                        onClick = onContinueGuest,
                        style = RoyalButtonStyle.SECONDARY_SAPPHIRE,
                        testTag = "auth_continue_guest_button"
                    )
                }
            }
        }
    }
}

@Composable
fun AvatarPickerDialog(
    strings: GameStrings,
    profile: PlayerProfile,
    onSaveIdentity: (avatarId: String, displayName: String) -> Unit,
    onClose: () -> Unit
) {
    val colors = LocalRoyalColors.current
    val unlockedSet = remember(profile) { AvatarCatalog.computeUnlockedAvatars(profile) }
    var selectedAvatar by remember(profile.equippedAvatarId) { mutableStateOf(profile.equippedAvatarId) }
    var nameInput by remember(profile.displayName) { mutableStateOf(profile.displayName) }

    RoyalOverlayBackdrop(onDismiss = onClose) {
        RoyalPanel(
            modifier = Modifier
                .safeDrawingPadding()
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 18.dp)
                .widthIn(max = 480.dp)
        ) {
            RoyalDialogHeader(title = strings.avatarsTitle)
            Spacer(Modifier.height(10.dp))

            OutlinedTextField(
                value = nameInput,
                onValueChange = { if (it.length <= 40) nameInput = it },
                label = { Text(strings.displayNameLabel) },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = colors.goldBright,
                    unfocusedBorderColor = colors.gold.copy(alpha = 0.6f),
                    focusedTextColor = WarmIvory,
                    unfocusedTextColor = WarmIvory,
                    focusedLabelColor = colors.goldBright,
                    unfocusedLabelColor = WarmIvory.copy(alpha = 0.75f),
                    cursorColor = colors.goldBright
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("avatar_display_name_input")
            )

            Spacer(Modifier.height(12.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 360.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AvatarCatalog.avatars.chunked(2).forEach { rowAvatars ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowAvatars.forEach { avatar ->
                            val isUnlocked = avatar.id in unlockedSet
                            val isSelected = avatar.id == selectedAvatar
                            val title = strings.avatarNames[avatar.id] ?: avatar.id
                            val hint = strings.avatarUnlockHints[avatar.id] ?: ""

                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = if (isSelected) RoyalCobalt else RoyalNavy,
                                border = BorderStroke(
                                    width = if (isSelected) 2.5.dp else 1.2.dp,
                                    color = when {
                                        isSelected -> colors.emeraldTop
                                        isUnlocked -> colors.gold.copy(alpha = 0.7f)
                                        else -> colors.mutedText.copy(alpha = 0.45f)
                                    }
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("avatar_card_${avatar.id}")
                                    .clickable(enabled = isUnlocked) { selectedAvatar = avatar.id }
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.padding(10.dp)
                                ) {
                                    Box(contentAlignment = Alignment.BottomEnd) {
                                        Image(
                                            painter = painterResource(id = avatar.drawableRes),
                                            contentDescription = title,
                                            contentScale = ContentScale.Crop,
                                            alpha = if (isUnlocked) 1f else 0.42f,
                                            modifier = Modifier
                                                .size(74.dp)
                                                .clip(CircleShape)
                                                .border(2.dp, if (isSelected) colors.emeraldTop else colors.gold, CircleShape)
                                        )
                                        if (isSelected) {
                                            Icon(
                                                imageVector = Icons.Rounded.CheckCircle,
                                                contentDescription = strings.equipped,
                                                tint = colors.emeraldTop,
                                                modifier = Modifier
                                                    .size(22.dp)
                                                    .clip(CircleShape)
                                                    .background(RoyalNavy)
                                            )
                                        } else if (!isUnlocked) {
                                            Icon(
                                                imageVector = Icons.Rounded.Lock,
                                                contentDescription = strings.locked,
                                                tint = colors.goldBright,
                                                modifier = Modifier
                                                    .size(22.dp)
                                                    .clip(CircleShape)
                                                    .background(RoyalNavy)
                                                    .padding(2.dp)
                                            )
                                        }
                                    }
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        text = title,
                                        color = if (isUnlocked) WarmIvory else colors.mutedText,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = if (isUnlocked) strings.avatarUnlocked else hint,
                                        color = if (isUnlocked) colors.emeraldTop else colors.gold,
                                        style = MaterialTheme.typography.labelSmall,
                                        textAlign = TextAlign.Center,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                        if (rowAvatars.size == 1) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                RoyalButton(
                    text = strings.close,
                    onClick = onClose,
                    style = RoyalButtonStyle.SECONDARY_SAPPHIRE,
                    modifier = Modifier.weight(1f),
                    testTag = "avatar_close_button"
                )
                RoyalButton(
                    text = strings.saveIdentity,
                    onClick = { onSaveIdentity(selectedAvatar, nameInput) },
                    style = RoyalButtonStyle.PRIMARY_EMERALD,
                    icon = Icons.Rounded.Save,
                    modifier = Modifier.weight(1.3f),
                    testTag = "avatar_save_button"
                )
            }
        }
    }
}
