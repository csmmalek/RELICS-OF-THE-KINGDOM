package com.example.relics.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.relics.model.PowerUpType
import com.example.relics.ui.theme.RoyalColors

/** مكافأة تُعرض كأيقونة + "×عدد" بدل اسم نصي. */
data class RewardIcon(@DrawableRes val res: Int, val amount: Int)

fun coinReward(amount: Int) = RewardIcon(R.drawable.ui_coin, amount)
fun cashReward(amount: Int) = RewardIcon(R.drawable.ui_cash, amount)
fun nameCardReward(amount: Int) = RewardIcon(R.drawable.ext_card_back, amount)
fun powerUpReward(powerUp: PowerUpType, amount: Int) = RewardIcon(powerUpDrawableRes(powerUp), amount)

/** صف أيقونات مكافآت: الصورة ثم ×العدد، بلا أسماء إنجليزية أو أسماء enum. */
@Composable
fun RewardChips(
    items: List<RewardIcon>,
    modifier: Modifier = Modifier,
    iconSize: Dp = 24.dp,
    color: Color = RoyalColors.GoldBright
) {
    val shown = items.filter { it.amount > 0 }
    if (shown.isEmpty()) return
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        shown.forEach { item ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(item.res),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(iconSize)
                )
                Text(
                    text = "×${item.amount}",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = color
                )
            }
        }
    }
}
