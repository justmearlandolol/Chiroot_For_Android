package id.chiroot.android

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Robolectric smoke test: launches the real MainActivity, verifies the five
 * bottom-navigation destinations, and navigates to Settings / Library.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class AppLaunchTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun launch_showsHomeAndBottomNavigation() {
        composeRule.onNodeWithText("Welcome to Chiroot").assertIsDisplayed()
        composeRule.onNodeWithTag("nav_home").assertIsDisplayed()
        composeRule.onNodeWithTag("nav_discover").assertIsDisplayed()
        composeRule.onNodeWithTag("nav_search").assertIsDisplayed()
        composeRule.onNodeWithTag("nav_library").assertIsDisplayed()
        composeRule.onNodeWithTag("nav_settings").assertIsDisplayed()
    }

    @Test
    fun navigatingToSettings_showsSettingsTabs() {
        composeRule.onNodeWithTag("nav_settings").performClick()

        composeRule.onNodeWithText("Akun").assertIsDisplayed()
        composeRule.onNodeWithText("Personalization").assertIsDisplayed()
        composeRule.onNodeWithText("Data & Backup").assertIsDisplayed()
        composeRule.onNodeWithText("Tentang").assertIsDisplayed()
    }

    @Test
    fun navigatingToLibrary_showsLibrarySections() {
        composeRule.onNodeWithTag("nav_library").performClick()

        composeRule.onNodeWithText("Your playlists").assertIsDisplayed()
        // Below-fold LazyColumn items are only composed after scrolling.
        composeRule.onNodeWithText("Liked songs").performScrollTo()
        composeRule.onNodeWithText("Liked songs").assertIsDisplayed()
        composeRule.onNodeWithText("Downloads").performScrollTo()
        composeRule.onNodeWithText("Downloads").assertIsDisplayed()
    }
}
