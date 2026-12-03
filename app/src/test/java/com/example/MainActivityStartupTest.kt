package com.example

import android.content.Context
import android.os.Looper
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.core.content.res.ResourcesCompat
import androidx.test.core.app.ApplicationProvider
import com.google.firebase.FirebaseApp
import org.junit.Assert.assertNotNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [29, 35], qualifiers = "w412dp-h915dp-xxhdpi")
class MainActivityStartupTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun mainActivityBootsAndRendersMainMenu() {
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("menu_play_button").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("menu_map_button").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("menu_nightmare_button").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("menu_online_button").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("menu_settings_button").assertIsDisplayed()
    }

    @Test
    fun navigatingMainMenuScreensAndDialogsDoesNotCrash() {
        composeRule.waitForIdle()

        // Verify Developer Console button is completely hidden for non-developers
        composeRule.onAllNodes(hasTestTag("menu_dev_console_button"))
            .assertCountEquals(0)

        // Settings dialog open, verify no Developer Console button for non-developers, & close
        composeRule.onNodeWithTag("menu_settings_button").performClick()
        composeRule.waitForIdle()
        composeRule.onAllNodes(hasTestTag("settings_dev_console_button"))
            .assertCountEquals(0)
        composeRule.onNodeWithTag("settings_close_button").performClick()
        composeRule.waitForIdle()

        // Direct programmatic call to navigateToDevConsole must stay blocked for non-developers
        val vm = androidx.lifecycle.ViewModelProvider(composeRule.activity)[com.example.relics.viewmodel.GameViewModel::class.java]
        composeRule.runOnUiThread {
            vm.navigateToDevConsole()
        }
        composeRule.waitForIdle()
        org.junit.Assert.assertNotEquals(
            com.example.relics.model.ScreenRoute.DEV_CONSOLE,
            vm.route.value
        )
        composeRule.onAllNodes(hasTestTag("studio_back_button"))
            .assertCountEquals(0)

        // Shop, Daily, Quests, Relic Hall, Live Events
        composeRule.onNodeWithTag("menu_shop_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("shop_close_button").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("menu_live_events_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("live_events_close_button").performClick()
        composeRule.waitForIdle()

        // Navigate to Kingdom Map and back
        composeRule.onNodeWithTag("menu_map_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("map_back_button").performClick()
        composeRule.waitForIdle()

        // Start Level 1 gameplay and verify interactive board renders cleanly
        composeRule.onNodeWithTag("menu_play_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        shadowOf(Looper.getMainLooper()).idle()
        composeRule.onNodeWithTag("gameplay_pause_button").assertIsDisplayed()
        composeRule.onNodeWithTag("board_cell_0_0").assertIsDisplayed()
        composeRule.onNodeWithTag("board_cell_0_0").performClick()
        composeRule.waitForIdle()
    }

    @Test
    fun bundledFontsLoadViaAndroidResources() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertNotNull(ResourcesCompat.getFont(context, R.font.cairo))
        assertNotNull(ResourcesCompat.getFont(context, R.font.cinzel))
        assertNotNull(ResourcesCompat.getFont(context, R.font.plus_jakarta_sans))
    }

    @Test
    fun assetKitVectorDrawablesInflateCleanly() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val kitIds = listOf(
            R.drawable.kit_piece_emerald_relic,
            R.drawable.kit_piece_ruby_relic,
            R.drawable.kit_piece_sapphire_relic,
            R.drawable.kit_piece_amethyst_relic,
            R.drawable.kit_piece_sun_medallion,
            R.drawable.kit_piece_frost_crystal,
            R.drawable.kit_piece_arcane_orb,
            R.drawable.kit_special_royal_bomb,
            R.drawable.kit_special_lightning_relic,
            R.drawable.kit_special_rainbow_orb,
            R.drawable.kit_special_frost_blast,
            R.drawable.kit_special_arcane_cross,
            R.drawable.kit_special_fire_storm,
            R.drawable.kit_btn_gold,
            R.drawable.kit_btn_green,
            R.drawable.kit_btn_blue,
            R.drawable.kit_btn_purple,
            R.drawable.kit_btn_red,
            R.drawable.kit_ic_crown,
            R.drawable.kit_ic_chest,
            R.drawable.kit_ic_gift,
            R.drawable.kit_ic_lock,
            R.drawable.kit_ic_settings,
            R.drawable.kit_ic_sound,
            R.drawable.kit_ic_star,
            R.drawable.kit_ic_trophy,
            R.drawable.kit_frame_royal_gold,
            R.drawable.kit_frame_arcane_purple,
            R.drawable.kit_frame_frozen_crystal,
            R.drawable.kit_frame_nature_blossom,
            R.drawable.kit_frame_inferno_dragon
        )
        kitIds.forEach { resId ->
            assertNotNull("Failed to inflate drawable $resId", ResourcesCompat.getDrawable(context.resources, resId, context.theme))
        }
    }

    @Test
    fun firebaseUnconfiguredScenarioDoesNotCrash() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val existingApps = FirebaseApp.getApps(context).toList()
        assertNotNull(existingApps)
    }
}
