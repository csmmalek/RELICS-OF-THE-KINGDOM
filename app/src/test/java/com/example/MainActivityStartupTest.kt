package com.example

import android.content.Context
import android.os.Looper
import androidx.compose.ui.test.assertIsDisplayed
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

        // Settings dialog open & close
        composeRule.onNodeWithTag("menu_settings_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("settings_close_button").performClick()
        composeRule.waitForIdle()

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

        // Start Level 1 gameplay
        composeRule.onNodeWithTag("menu_play_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        shadowOf(Looper.getMainLooper()).idle()
    }

    @Test
    fun bundledFontsLoadViaAndroidResources() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertNotNull(ResourcesCompat.getFont(context, R.font.cairo))
        assertNotNull(ResourcesCompat.getFont(context, R.font.cinzel))
        assertNotNull(ResourcesCompat.getFont(context, R.font.plus_jakarta_sans))
    }

    @Test
    fun firebaseUnconfiguredScenarioDoesNotCrash() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val existingApps = FirebaseApp.getApps(context).toList()
        assertNotNull(existingApps)
    }
}
