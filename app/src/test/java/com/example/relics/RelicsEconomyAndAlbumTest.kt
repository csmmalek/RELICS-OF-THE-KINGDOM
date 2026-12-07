package com.example.relics

import com.example.relics.data.MetaCatalog
import com.example.relics.data.RelicsAlbumCatalog
import com.example.relics.data.RelicsPassCatalog
import com.example.relics.model.CardRarity
import com.example.relics.model.CurrencyType
import com.example.relics.model.PackType
import com.example.relics.model.PlayerProfile
import com.example.relics.model.generateDeterministicPlayerCode
import com.example.relics.model.isSevenDigitNumericCode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RelicsEconomyAndAlbumTest {

    @Test
    fun sevenDigitPlayerCodeValidationAndDeterminism() {
        assertTrue(isSevenDigitNumericCode("1000000"))
        assertTrue(isSevenDigitNumericCode("9999999"))
        assertFalse(isSevenDigitNumericCode("0123456"))
        assertFalse(isSevenDigitNumericCode("123456"))
        assertFalse(isSevenDigitNumericCode("RK-123456"))
        assertFalse(isSevenDigitNumericCode("12345678"))

        val code1 = generateDeterministicPlayerCode("firebase_uid_alpha")
        val code2 = generateDeterministicPlayerCode("firebase_uid_alpha")
        assertEquals(code1, code2)
        assertTrue(isSevenDigitNumericCode(code1))
    }

    @Test
    fun dualCurrencyMigrationPreservesLegacyCoinsAsRa() {
        val legacy = PlayerProfile(coins = 1450, raBalance = 0, rsBalance = 20, economySchemaVersion = 1)
        assertEquals(1450, legacy.effectiveRa)

        val v2 = PlayerProfile(coins = 900, raBalance = 1200, rsBalance = 500, economySchemaVersion = 2)
        assertEquals(1200, v2.effectiveRa)
        assertTrue(MetaCatalog.SHOP_OFFERS.any { it.currency == CurrencyType.RS && it.grantsPassPremium })
    }

    @Test
    fun relicsPassHas50TiersAndValidXpScaling() {
        assertEquals(50, RelicsPassCatalog.TOTAL_TIERS)
        assertEquals(50, RelicsPassCatalog.TIERS.size)
        assertEquals(500, RelicsPassCatalog.PREMIUM_PRICE_RS)
        assertEquals(300, RelicsPassCatalog.XP_WIN)
        assertEquals(100, RelicsPassCatalog.XP_LOSS)
        assertEquals(0, RelicsPassCatalog.XP_QUIT)
        assertEquals(0, RelicsPassCatalog.currentTierForXp(0))
        assertEquals(1, RelicsPassCatalog.currentTierForXp(1000))
        assertEquals(50, RelicsPassCatalog.currentTierForXp(99999))
        assertEquals(0.5f, RelicsPassCatalog.tierProgressFraction(500), 0.001f)
        assertEquals(1f, RelicsPassCatalog.tierProgressFraction(50000), 0.001f)
    }

    @Test
    fun relicsAlbumCatalogHas12SetsAnd72UniqueCards() {
        assertEquals(12, RelicsAlbumCatalog.SETS.size)
        assertEquals(72, RelicsAlbumCatalog.CARDS.size)
        assertEquals(72, RelicsAlbumCatalog.CARDS.map { it.cardId }.distinct().size)
        assertEquals(4, RelicsAlbumCatalog.PACKS.size)
        assertTrue(RelicsAlbumCatalog.SETS.all { set -> RelicsAlbumCatalog.cardsForSet(set.setId).size == 6 })

        val legendsPack = RelicsAlbumCatalog.PACKS.first { it.packType == PackType.LEGENDS }
        assertEquals(CardRarity.LEGENDARY, legendsPack.guaranteedMinRarity)
        assertEquals(CurrencyType.RS, legendsPack.currency)

        // Crafting always costs more shards than a duplicate of the same rarity grants
        CardRarity.entries.forEach { rarity ->
            assertTrue(RelicsAlbumCatalog.craftCostShards(rarity) > RelicsAlbumCatalog.duplicateShardsGain(rarity))
        }
    }
}
