package com.example.relics.data

import androidx.compose.runtime.Immutable
import com.example.relics.model.PackType
import com.example.relics.model.PowerUpType

@Immutable
data class PassTierSpec(
    val tier: Int,
    val freeRa: Int,
    val freePowerUp: PowerUpType?,
    val freePack: PackType?,
    val premiumRa: Int,
    val premiumRs: Int,
    val premiumPowerUp: PowerUpType,
    val premiumPack: PackType?,
    val premiumFrameId: String?
)

object RelicsPassCatalog {
    const val SEASON_01_ID = "season_01_save_the_king"
    const val TOTAL_TIERS = 50
    const val XP_PER_TIER = 1000
    const val XP_WIN = 300
    const val XP_LOSS = 100
    const val XP_QUIT = 0
    const val PREMIUM_PRICE_RS = 500

    val TIERS: List<PassTierSpec> = buildList {
        val powerUps = listOf(
            PowerUpType.ROYAL_HAMMER,
            PowerUpType.SIEGE_BOMB,
            PowerUpType.LIGHTNING_SWORD,
            PowerUpType.KINGS_SEAL
        )
        for (tier in 1..TOTAL_TIERS) {
            val pu = powerUps[(tier - 1) % powerUps.size]
            val freePack = when {
                tier % 10 == 0 -> PackType.SILVER
                tier % 5 == 0 -> PackType.BRONZE
                else -> null
            }
            val premiumPack = when {
                tier == 50 -> PackType.LEGENDS
                tier % 10 == 0 -> PackType.ROYAL
                tier % 5 == 0 -> PackType.SILVER
                tier % 2 == 0 -> PackType.BRONZE
                else -> null
            }
            val premiumFrameId = when (tier) {
                25 -> "WINGED_SAPPHIRE"
                50 -> "GOLDEN_AMETHYST"
                else -> null
            }
            add(
                PassTierSpec(
                    tier = tier,
                    freeRa = 60 + tier * 8,
                    freePowerUp = if (tier % 3 == 0) pu else null,
                    freePack = freePack,
                    premiumRa = 120 + tier * 14,
                    premiumRs = if (tier % 5 == 0) 25 else 10,
                    premiumPowerUp = pu,
                    premiumPack = premiumPack,
                    premiumFrameId = premiumFrameId
                )
            )
        }
    }

    fun currentTierForXp(passXp: Int): Int =
        (passXp.coerceAtLeast(0) / XP_PER_TIER).coerceIn(0, TOTAL_TIERS)

    fun tierProgressFraction(passXp: Int): Float {
        val safeXp = passXp.coerceAtLeast(0)
        if (safeXp >= TOTAL_TIERS * XP_PER_TIER) return 1f
        return (safeXp % XP_PER_TIER).toFloat() / XP_PER_TIER.toFloat()
    }
}
