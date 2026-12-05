package com.example.relics.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.relics.data.LevelCatalog
import com.example.relics.ui.components.KingMascotBadge
import com.example.relics.ui.components.RoyalAnimatedBackground
import com.example.relics.ui.components.RoyalButton
import com.example.relics.ui.components.RoyalButtonTone
import com.example.relics.ui.components.RoyalCircleIconButton
import com.example.relics.ui.components.RoyalPanel
import com.example.relics.ui.components.StarRatingRow
import com.example.relics.ui.theme.RoyalColors
import com.example.relics.viewmodel.GameViewModel

@Composable
fun NightmareHubScreen(vm: GameViewModel) {
    BackHandler { vm.navigateToMainMenuDirect() }

    val profile by vm.profile.collectAsStateWithLifecycle()
    val settings by vm.settings.collectAsStateWithLifecycle()
    val strings by vm.strings.collectAsStateWithLifecycle()
    val nightmares = LevelCatalog.nightmareLevels

    RoyalAnimatedBackground(graphicsQuality = settings.graphicsQuality) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(modifier = Modifier.widthIn(max = 600.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RoyalCircleIconButton(
                        icon = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = strings.backButton,
                        onClick = { vm.navigateToMainMenuDirect() },
                        iconTint = RoyalColors.Crimson,
                        borderColor = RoyalColors.Crimson.copy(alpha = 0.5f),
                        testTag = "nightmare_back_button"
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.nightmareModeTitle,
                            style = MaterialTheme.typography.headlineMedium,
                            color = RoyalColors.Cream
                        )
                        Text(
                            text = strings.nightmareModeSubtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = RoyalColors.Crimson
                        )
                    }
                    KingMascotBadge(dangerMeter = 0.85f)
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(nightmares, key = { it.number }) { level ->
                        val scenario = level.nightmareScenario ?: return@items
                        val isUnlocked = level.number <= profile.highestUnlockedLevel
                        val cleared = scenario in profile.clearedNightmares
                        val stars = profile.levelStars[level.number] ?: 0

                        RoyalPanel(
                            borderColor = if (cleared) RoyalColors.Emerald.copy(alpha = 0.6f)
                            else if (isUnlocked) RoyalColors.Crimson.copy(alpha = 0.7f)
                            else RoyalColors.Slate.copy(alpha = 0.3f),
                            containerColor = RoyalColors.NavyCard
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (!isUnlocked) {
                                    Image(
                                        painter = painterResource(R.drawable.kit_ic_lock),
                                        contentDescription = null,
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier.size(28.dp)
                                    )
                                } else {
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = (if (cleared) RoyalColors.Emerald else RoyalColors.Crimson).copy(alpha = 0.22f),
                                        border = BorderStroke(1.2.dp, if (cleared) RoyalColors.Emerald else RoyalColors.GoldBright)
                                    ) {
                                        Icon(
                                            imageVector = if (cleared) Icons.Filled.CheckCircle else Icons.Filled.LocalFireDepartment,
                                            contentDescription = null,
                                            tint = if (cleared) RoyalColors.Emerald else RoyalColors.Crimson,
                                            modifier = Modifier.padding(6.dp).size(22.dp)
                                        )
                                    }
                                }
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${strings.levelPrefix(level.number)} • ${strings.nightmareTitle(scenario)}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = RoyalColors.Cream,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = strings.nightmareDesc(scenario),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = RoyalColors.CreamMuted
                                    )
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    StarRatingRow(stars = stars, starSize = 18.dp)
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = RoyalColors.NavyElevated
                                    ) {
                                        Text(
                                            text = "${level.timeLimitSeconds ?: 95}s • ${level.moves} ${strings.moves}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = RoyalColors.GoldBright,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                                if (isUnlocked) {
                                    RoyalButton(
                                        text = strings.play,
                                        onClick = { vm.startLevel(level.number) },
                                        tone = RoyalButtonTone.CRIMSON,
                                        icon = Icons.Filled.PlayArrow,
                                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                        testTag = "nightmare_play_${level.number}"
                                    )
                                } else {
                                    Text(
                                        text = strings.lockedLevelNote(level.number - 1),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = RoyalColors.Slate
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
