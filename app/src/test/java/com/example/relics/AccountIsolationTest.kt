package com.example.relics

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.relics.model.PlayerProfile
import com.example.relics.storage.LocalPreferencesRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [29])
class AccountIsolationTest {

    @Test
    fun eachAccountAndGuestMaintainIsolatedProgress() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = LocalPreferencesRepository(context)

        val guestProfile = LocalPreferencesRepository.defaultProfile().copy(
            highestUnlockedLevel = 4,
            coins = 450,
            raBalance = 450,
            levelStars = mapOf(1 to 3, 2 to 2, 3 to 1)
        )
        val accountAProfile = LocalPreferencesRepository.defaultProfile().copy(
            highestUnlockedLevel = 32,
            coins = 12500,
            raBalance = 12500,
            levelStars = mapOf(1 to 3, 10 to 3, 31 to 2)
        )

        prefs.saveProfileForAccount(null, guestProfile)
        prefs.saveProfileForAccount("uid_account_a", accountAProfile)

        assertTrue(prefs.hasSavedProfileForAccount(null))
        assertTrue(prefs.hasSavedProfileForAccount("uid_account_a"))
        assertFalse(prefs.hasSavedProfileForAccount("uid_account_b"))

        // Brand-new Account B starts clean and never inherits Guest or Account A progress
        val accountBInitial = prefs.loadProfileForAccount("uid_account_b")
        assertEquals(1, accountBInitial.highestUnlockedLevel)
        assertEquals(LocalPreferencesRepository.defaultProfile().coins, accountBInitial.coins)
        assertTrue(accountBInitial.levelStars.isEmpty())

        // Account A and Guest preserve their exact independent progress
        val loadedA = prefs.loadProfileForAccount("uid_account_a")
        val loadedGuest = prefs.loadProfileForAccount(null)
        assertEquals(32, loadedA.highestUnlockedLevel)
        assertEquals(12500, loadedA.coins)
        assertEquals(4, loadedGuest.highestUnlockedLevel)
        assertEquals(450, loadedGuest.coins)
    }

    @Test
    fun legacyProfileMigratesOnceWithoutLeakingToOtherAccounts() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val rawPrefs = context.getSharedPreferences("relics_kingdom_prefs_v1", Context.MODE_PRIVATE)
        val prefs = LocalPreferencesRepository(context)
        val legacyProf = PlayerProfile(highestUnlockedLevel = 18, coins = 3300)
        rawPrefs.edit()
            .clear()
            .putString("relics_kingdom_profile_v1", prefs.json.encodeToString(PlayerProfile.serializer(), legacyProf))
            .commit()

        prefs.migrateLegacyProfileIfNeeded("uid_first")

        assertTrue(prefs.hasSavedProfileForAccount("uid_first"))
        assertEquals(18, prefs.loadProfileForAccount("uid_first").highestUnlockedLevel)
        assertFalse(prefs.hasSavedProfileForAccount("uid_second"))
        assertEquals(1, prefs.loadProfileForAccount("uid_second").highestUnlockedLevel)
    }
}
