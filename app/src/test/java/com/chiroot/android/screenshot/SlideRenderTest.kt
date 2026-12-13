package com.chiroot.android.screenshot

import android.graphics.Bitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import com.chiroot.android.data.model.YearlyRecap
import com.chiroot.android.feature.recap.yearly.HeroSlide
import com.chiroot.android.feature.recap.yearly.MinutesSlide
import com.chiroot.android.feature.recap.yearly.MonthsSlide
import com.chiroot.android.feature.recap.yearly.OutroSlide
import com.chiroot.android.feature.recap.yearly.SlideAnimation
import com.chiroot.android.feature.recap.yearly.TopArtistsSlide
import com.chiroot.android.feature.recap.yearly.TopSongSlide
import com.chiroot.android.feature.recap.yearly.TopSongsSlide
import com.chiroot.android.feature.recap.yearly.WordsSlide
import com.chiroot.android.feature.recap.yearly.EvolutionSlide
import com.chiroot.android.ui.theme.ChirootTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * Renders the real Compose slides on the JVM and writes PNGs so the native output can be
 * compared against `yearly-01..09.png` without an emulator.
 *
 * This is a *harness*, not a screenshot diff: it exercises the production composables
 * (same code the APK ships) under Robolectric NATIVE graphics. Output lands in
 * `app/build/reports/recap-slides/` and is uploaded by CI as `recap-slide-renders`.
 *
 * Screenshot rendering is opt-in via `-Dchiroot.renderSlides=true` so the normal unit-test
 * run stays fast and does not require native graphics libraries.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w360dp-h720dp-xxhdpi")
class SlideRenderTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val recap = YearlyRecap.placeholderPreview

    private fun capture(name: String, content: @androidx.compose.runtime.Composable () -> Unit) {
        if (System.getProperty("chiroot.renderSlides") != "true") {
            println("HARNESS_SKIPPED reason=chiroot.renderSlides is not true")
            return
        }
        composeRule.setContent { ChirootTheme(darkTheme = true) { content() } }
        // Advance far enough for the entrance choreography to land on its final frame.
        composeRule.mainClock.advanceTimeBy(3_000)
        val bitmap: Bitmap = try {
            composeRule.onRoot().captureToImage().asAndroidBitmap()
        } catch (t: Throwable) {
            println("HARNESS_FAILURE name=$name error=${t::class.java.simpleName}: ${t.message?.take(300)}")
            throw t
        }
        // Robolectric's working directory is the module dir (app/), but be explicit so the
        // CI artifact glob always matches even if that changes.
        val dir = File("app/build/reports/recap-slides").apply { mkdirs() }.takeIf { it.canWrite() }
            ?: File("build/reports/recap-slides").apply { mkdirs() }
        val out = File(dir, "$name.png")
        out.outputStream().use { stream ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
        }
        renderedFiles.add("${out.absolutePath} (${out.length()} bytes)")
    }

    private fun settled() = SlideAnimation(reduceMotion = true)

    @org.junit.After
    fun reportRenders() {
        println("HARNESS_AFTER ${javaClass.simpleName} rendered=${renderedFiles.size}")
        renderedFiles.forEach { println("HARNESS_RENDERED=$it") }
        if (System.getProperty("chiroot.renderSlides") != "true") return
        val report = File("app/build/reports/recap-slides").apply { mkdirs() }
            .resolve("_render-status.txt")
        report.writeText(
            buildString {
                appendLine("rendered=${renderedFiles.size}/9")
                appendLine("graphicsMode=${System.getProperty("robolectric.graphicsMode")}")
                renderedFiles.forEach { appendLine(it) }
            }
        )
    }

    private val renderedFiles = mutableListOf<String>()

    // Compose's clock is driven manually: the slides contain real animations, so the
    // default "wait until idle" would never settle in a JVM test.
    @get:org.junit.Before
    fun pauseComposeClock() {
        composeRule.mainClock.autoAdvance = false
    }

    @Test
    fun slide01_hero() {
        capture("01-hero") { HeroSlide(recap, settled()) }
    }

    @Test
    fun slide02_minutes() {
        capture("02-minutes") { MinutesSlide(recap, settled()) }
    }

    @Test
    fun slide03_topSongs() {
        capture("03-top-songs") { TopSongsSlide(recap, settled()) }
    }

    @Test
    fun slide04_topArtists() {
        capture("04-top-artists") { TopArtistsSlide(recap, settled()) }
    }

    @Test
    fun slide05_topSong() {
        capture("05-top-song") { TopSongSlide(recap, settled()) }
    }

    @Test
    fun slide06_words() {
        capture("06-words") { WordsSlide(recap, settled()) }
    }

    @Test
    fun slide07_evolution() {
        capture("07-evolution") { EvolutionSlide(recap, settled()) }
    }

    @Test
    fun slide08_months() {
        capture("08-months") { MonthsSlide(recap, settled()) }
    }

    @Test
    fun slide09_outro() {
        capture("09-outro") { OutroSlide(recap, settled(), onOpenPlayer = null) }
    }
}
