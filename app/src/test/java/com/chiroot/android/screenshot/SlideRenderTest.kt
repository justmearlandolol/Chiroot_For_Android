package com.chiroot.android.screenshot

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.ComposeView
import com.chiroot.android.data.model.YearlyRecap
import com.chiroot.android.feature.recap.yearly.EvolutionSlide
import com.chiroot.android.feature.recap.yearly.HeroSlide
import com.chiroot.android.feature.recap.yearly.MinutesSlide
import com.chiroot.android.feature.recap.yearly.MonthsSlide
import com.chiroot.android.feature.recap.yearly.OutroSlide
import com.chiroot.android.feature.recap.yearly.SlideAnimation
import com.chiroot.android.feature.recap.yearly.TopArtistsSlide
import com.chiroot.android.feature.recap.yearly.TopSongSlide
import com.chiroot.android.feature.recap.yearly.TopSongsSlide
import com.chiroot.android.feature.recap.yearly.WordsSlide
import com.chiroot.android.ui.theme.ChirootTheme
import org.junit.After
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowLooper
import java.io.File

/**
 * Renders the real Compose slides on the JVM so the native output can be compared against
 * `yearly-01..09.png` without an emulator.
 *
 * This deliberately avoids `ComposeTestRule`: `setContent` and `waitForIdle` wait for the
 * composition to be idle, but the slides run continuous entrance animations, so those
 * calls time out. Instead the slide is hosted in a plain [ComposeView], a few frames are
 * pumped through the main looper, and the view is drawn into a [Bitmap].
 *
 * It is a *harness*, not an assertion suite: rendering problems never fail the app build
 * (the Gradle task is separate and CI marks it `continue-on-error`).
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w360dp-h720dp-xxhdpi")
class SlideRenderTest {

    private val recap = YearlyRecap.placeholderPreview
    private val rendered = mutableListOf<String>()

    /** 360x720dp at xxhdpi = 1080x2160px, the same aspect as the reference PNGs. */
    private val widthPx = 1080
    private val heightPx = 2160

    private fun render(name: String, content: @Composable () -> Unit) {
        if (System.getProperty("chiroot.renderSlides") != "true") {
            println("HARNESS_SKIPPED reason=renderSlides flag is not set")
            return
        }
        val activity = org.robolectric.Robolectric
            .buildActivity(androidx.activity.ComponentActivity::class.java)
            .setup()
            .get()
        activity.setTheme(android.R.style.Theme_Material_NoActionBar)
        val view = ComposeView(activity).apply {
            setContent { ChirootTheme(darkTheme = true) { content() } }
        }
        activity.setContentView(view)
        view.measure(
            android.view.View.MeasureSpec.makeMeasureSpec(widthPx, android.view.View.MeasureSpec.EXACTLY),
            android.view.View.MeasureSpec.makeMeasureSpec(heightPx, android.view.View.MeasureSpec.EXACTLY)
        )
        // Pump frames so LaunchedEffect/animations advance to their settled state.
        repeat(8) {
            view.layout(0, 0, widthPx, heightPx)
            ShadowLooper.idleMainLooper()
        }
        view.layout(0, 0, widthPx, heightPx)

        val bitmap = Bitmap.createBitmap(widthPx, heightPx, Bitmap.Config.ARGB_8888)
        try {
            view.draw(Canvas(bitmap))
        } catch (t: Throwable) {
            println("HARNESS_FAILURE name=$name ${t::class.java.simpleName}: ${t.message?.take(400)}")
            throw t
        }

        val dir = File("app/build/reports/recap-slides").apply { mkdirs() }
            .takeIf { it.canWrite() }
            ?: File("build/reports/recap-slides").apply { mkdirs() }
        val out = File(dir, "$name.png")
        out.outputStream().use { stream -> bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream) }
        rendered += "${out.absolutePath} (${out.length()} bytes)"
    }

    @After
    fun report() {
        if (System.getProperty("chiroot.renderSlides") != "true") return
        val dir = File("app/build/reports/recap-slides").apply { mkdirs() }
            .takeIf { it.canWrite() }
            ?: File("build/reports/recap-slides").apply { mkdirs() }
        dir.resolve("_render-status.txt").writeText(
            buildString {
                appendLine("rendered=${rendered.size}/9")
                rendered.forEach { appendLine(it) }
            }
        )
        println("HARNESS_AFTER rendered=${rendered.size}")
        rendered.forEach { println("HARNESS_RENDERED=$it") }
    }

    private fun settled() = SlideAnimation(reduceMotion = true)

    @Test fun slide01_hero() = render("01-hero") { HeroSlide(recap, settled()) }
    @Test fun slide02_minutes() = render("02-minutes") { MinutesSlide(recap, settled()) }
    @Test fun slide03_topSongs() = render("03-top-songs") { TopSongsSlide(recap, settled()) }
    @Test fun slide04_topArtists() = render("04-top-artists") { TopArtistsSlide(recap, settled()) }
    @Test fun slide05_topSong() = render("05-top-song") { TopSongSlide(recap, settled()) }
    @Test fun slide06_words() = render("06-words") { WordsSlide(recap, settled()) }
    @Test fun slide07_evolution() = render("07-evolution") { EvolutionSlide(recap, settled()) }
    @Test fun slide08_months() = render("08-months") { MonthsSlide(recap, settled()) }
    @Test fun slide09_outro() = render("09-outro") { OutroSlide(recap, settled(), onOpenPlayer = null) }
}
