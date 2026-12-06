package com.example.relics.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.BuildConfig
import com.example.relics.model.GameLanguage
import com.example.relics.ui.components.RoyalAnimatedBackground
import com.example.relics.ui.components.RoyalButton
import com.example.relics.ui.components.RoyalButtonTone
import com.example.relics.ui.components.RoyalCircleIconButton
import com.example.relics.ui.components.RoyalPanel
import com.example.relics.ui.theme.RoyalColors
import com.example.relics.viewmodel.GameViewModel

@Composable
fun FirebaseSecuritySelfTestScreen(vm: GameViewModel) {
    BackHandler { vm.navigateToMainMenuDirect() }

    val settings by vm.settings.collectAsStateWithLifecycle()
    val strings by vm.strings.collectAsStateWithLifecycle()
    val isDeveloper by vm.isDeveloper.collectAsStateWithLifecycle()
    val report by vm.securityReportState.collectAsStateWithLifecycle()
    val isRunning by vm.isSecurityTestRunning.collectAsStateWithLifecycle()
    val isAr = settings.language == GameLanguage.AR

    if (!BuildConfig.DEBUG || !isDeveloper) {
        MainMenuScreen(vm = vm)
        return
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
                modifier = Modifier.widthIn(max = 840.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RoyalCircleIconButton(
                        icon = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = strings.backButton,
                        onClick = { vm.navigateToMainMenuDirect() },
                        testTag = "security_selftest_back_button"
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.securitySelfTestTitle,
                            style = MaterialTheme.typography.titleLarge,
                            color = RoyalColors.GoldBright
                        )
                        Text(
                            text = report?.let { "${it.environment.name} • ${it.hostLabel}" } ?: "DEBUG QA ONLY",
                            style = MaterialTheme.typography.labelMedium,
                            color = RoyalColors.Cyan
                        )
                    }
                }

                RoyalPanel(borderColor = RoyalColors.Amethyst, containerColor = RoyalColors.NavyCard) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Security, contentDescription = null, tint = RoyalColors.Amethyst, modifier = Modifier.size(26.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (isAr) "فحص قواعد Firestore وعدم السماح بالتعديل المباشر للرصيد من العميل"
                            else "Probes Firestore zero-trust rules and client-write blocks",
                            style = MaterialTheme.typography.bodyMedium,
                            color = RoyalColors.Cream
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    RoyalButton(
                        text = strings.securitySelfTestRunButton,
                        onClick = { vm.runSecuritySelfTest() },
                        enabled = !isRunning,
                        modifier = Modifier.fillMaxWidth(),
                        tone = RoyalButtonTone.GOLD,
                        icon = Icons.Filled.Shield,
                        testTag = "security_self_test_run_button"
                    )
                    if (isRunning) {
                        Spacer(Modifier.height(10.dp))
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            CircularProgressIndicator(color = RoyalColors.GoldBright, modifier = Modifier.size(22.dp))
                            Text(strings.loadingLabel, color = RoyalColors.CreamMuted)
                        }
                    }
                }

                report?.let { rep ->
                    if (rep.safetyBlocked) {
                        RoyalPanel(borderColor = RoyalColors.Crimson, containerColor = RoyalColors.CrimsonDeep.copy(alpha = 0.7f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Warning, contentDescription = null, tint = RoyalColors.GoldBright, modifier = Modifier.size(26.dp))
                                Spacer(Modifier.width(8.dp))
                                Column {
                                    Text(strings.securitySelfTestBlockedNotice, style = MaterialTheme.typography.titleSmall, color = RoyalColors.GoldBright)
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = if (isAr) rep.blockMessageAr else rep.blockMessageEn,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = RoyalColors.Cream
                                    )
                                }
                            }
                        }
                    } else {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (rep.failCount == 0) RoyalColors.EmeraldDeep else RoyalColors.CrimsonDeep,
                            border = BorderStroke(1.dp, if (rep.failCount == 0) RoyalColors.Emerald else RoyalColors.Crimson),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "PASS: ${rep.passCount} • FAIL: ${rep.failCount}",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = RoyalColors.Cream,
                                modifier = Modifier.padding(12.dp)
                            )
                        }

                        LazyColumn(
                            modifier = Modifier.fillMaxWidth().weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            contentPadding = PaddingValues(bottom = 12.dp)
                        ) {
                            items(rep.results, key = { it.id }) { check ->
                                RoyalPanel(
                                    borderColor = if (check.passed) RoyalColors.Emerald else RoyalColors.Crimson,
                                    containerColor = RoyalColors.NavyCard,
                                    contentPadding = PaddingValues(12.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = if (check.passed) Icons.Filled.CheckCircle else Icons.Filled.Error,
                                            contentDescription = null,
                                            tint = if (check.passed) RoyalColors.Emerald else RoyalColors.Crimson,
                                            modifier = Modifier.size(22.dp)
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = if (isAr) check.titleAr else check.titleEn,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = RoyalColors.Cream
                                            )
                                            Text(
                                                text = "Expected: ${check.expectedOutcome.name} • Actual: ${check.actualOutcome.name}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = RoyalColors.GoldBright
                                            )
                                            if (check.detail.isNotBlank()) {
                                                Text(
                                                    text = check.detail,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = RoyalColors.CreamMuted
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
    }
}
