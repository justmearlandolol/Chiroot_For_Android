package id.chiroot.android

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.junit.Rule
import org.junit.Test

/**
 * Instrumented smoke test (runs on a device/emulator; compiled in CI via
 * assembleDebugAndroidTest, executed manually or on a connected device).
 */
class AppLaunchInstrumentedTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun launch_showsBottomNavigation() {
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
}
