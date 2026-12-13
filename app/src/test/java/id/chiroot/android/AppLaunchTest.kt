package id.chiroot.android

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import id.chiroot.android.core.designsystem.ChirootTheme
import id.chiroot.android.core.model.ThemeMode
import id.chiroot.android.di.AppGraph
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Robolectric smoke test: launches the full app shell, verifies the five
 * bottom-navigation destinations, and navigates to Settings.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class AppLaunchTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun launchApp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val graph = AppGraph(context)
        composeRule.setContent {
            ChirootTheme(themeMode = ThemeMode.Dark) {
                ChirootApp(graph = graph)
            }
        }
    }

    @Test
    fun launch_showsHomeAndBottomNavigation() {
        launchApp()

        composeRule.onNodeWithText("Welcome to Chiroot").assertIsDisplayed()
        composeRule.onNodeWithTag("nav_home").assertIsDisplayed()
        composeRule.onNodeWithTag("nav_discover").assertIsDisplayed()
        composeRule.onNodeWithTag("nav_search").assertIsDisplayed()
        composeRule.onNodeWithTag("nav_library").assertIsDisplayed()
        composeRule.onNodeWithTag("nav_settings").assertIsDisplayed()
    }

    @Test
    fun navigatingToSettings_showsSettingsTabs() {
        launchApp()

        composeRule.onNodeWithTag("nav_settings").performClick()

        composeRule.onNodeWithText("Akun").assertIsDisplayed()
        composeRule.onNodeWithText("Personalization").assertIsDisplayed()
        composeRule.onNodeWithText("Data & Backup").assertIsDisplayed()
        composeRule.onNodeWithText("Tentang").assertIsDisplayed()
    }

    @Test
    fun navigatingToLibrary_showsLibrarySections() {
        launchApp()

        composeRule.onNodeWithTag("nav_library").performClick()

        composeRule.onNodeWithText("Your playlists").assertIsDisplayed()
        composeRule.onNodeWithText("Liked songs").assertIsDisplayed()
        composeRule.onNodeWithText("Downloads").assertIsDisplayed()
    }
}
