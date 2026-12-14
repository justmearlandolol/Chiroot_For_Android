package com.chiroot.android.screenshot

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.unit.dp
import com.chiroot.android.data.model.YearlyRecap
import com.chiroot.android.feature.recap.yearly.SlideAnimation
import com.chiroot.android.feature.recap.yearly.SlideHost
import com.chiroot.android.feature.recap.yearly.YearlySlide
import com.chiroot.android.ui.theme.ChirootTheme
import org.junit.AfterClass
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
 * It is a *harness*: it produces evidence, not verdicts. The verdict lives in
 * `tools/verify_renders.py`, which fails CI when a render is missing, blank, longer the wrong
 * size, prints copy the reference does not, or uses a glyph the bundled font cannot draw.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w360dp-h720dp-xxhdpi")
class SlideRenderTest {

    private val recap = YearlyRecap.placeholderPreview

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

        // Snapshot the strings the tree actually composes. The verifier checks these against
        // the report copy, so a wrong number fails CI instead of merely looking odd.
        val texts = mutableListOf<String>()
        runCatching { collectRenderedTexts(view, texts) }
            .onFailure { println("HARNESS_TEXT_FAILURE name=$name ${it.message?.take(200)}") }
        val distinctTexts = texts.distinct()
        renderedTexts[name] = distinctTexts
        distinctTexts.forEach { println("HARNESS_TEXT=$name|$it") }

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
        rendered += name to out.length()
    }

    companion object {
        /** (file stem, byte size) for every slide that was written. */
        private val rendered = mutableListOf<Pair<String, Long>>()

        /** name -> strings observed in the composed tree, written to the JSON sidecar. */
        private val renderedTexts = mutableMapOf<String, List<String>>()

        /**
         * Writes the status files once, after all nine tests ran.
         *
         * This used to be a per-test `@After`, which meant each test overwrote the file and the
         * verifier only ever saw the last slide. `@AfterClass` on a `@JvmStatic` member of the
         * companion is what makes the whole set observable.
         */
        @AfterClass
        @JvmStatic
        fun report() {
            if (System.getProperty("chiroot.renderSlides") != "true") return
            val dir = File("app/build/reports/recap-slides").apply { mkdirs() }
                .takeIf { it.canWrite() }
                ?: File("build/reports/recap-slides").apply { mkdirs() }
            dir.resolve("_render-status.txt").writeText(
                buildString {
                    appendLine("rendered=${rendered.size}/9")
                    rendered.forEach { appendLine("${it.first}.png (${it.second} bytes)") }
                }
            )
            // Structured sidecar the Python verifier reads. Hand-rolled JSON: the test classpath
            // has no serialisation library and pulling one in for a status file is not worth it.
            dir.resolve("_render-status.json").writeText(
                buildString {
                    appendLine("{")
                    appendLine("  \"rendered\": ${rendered.size},")
                    appendLine("  \"expected\": 9,")
                    appendLine("  \"slides\": [")
                    rendered.forEachIndexed { i, entry ->
                        val comma = if (i == rendered.lastIndex) "" else ","
                        appendLine("    {\"name\": \"${entry.first}\", \"bytes\": ${entry.second}}$comma")
                    }
                    appendLine("  ],")
                    appendLine("  \"texts\": {")
                    rendered.forEachIndexed { i, entry ->
                        val texts = renderedTexts[entry.first].orEmpty()
                            .map { it.jsonEscape() }
                        val body = texts.joinToString(", ") { "\"$it\"" }
                        val comma = if (i == rendered.lastIndex) "" else ","
                        appendLine("    \"${entry.first}\": [$body]$comma")
                    }
                    appendLine("  }")
                    appendLine("}")
                }
            )
            println("HARNESS_AFTER rendered=${rendered.size}")
            rendered.forEach { println("HARNESS_RENDERED=${it.first}.png (${it.second} bytes)") }
        }

        /**
         * Minimal JSON string escaping. Slide titles legitimately contain newlines
         * ("WORDS TO DESCRIBE\nAT THAT TIME"), and an unescaped control character makes the
         * whole status file unparseable - which would read as a harness failure instead of a
         * pass. Escapes the four structural characters plus every control code.
         */
        private fun String.jsonEscape(): String = buildString {
            this@jsonEscape.forEach { ch ->
                when {
                    ch == '\\' -> append("\\\\")
                    ch == '"' -> append("\\\"")
                    ch == '\n' -> append("\\n")
                    ch == '\r' -> append("\\r")
                    ch == '\t' -> append("\\t")
                    ch.code < 0x20 -> append("\\u%04x".format(ch.code))
                    else -> append(ch)
                }
            }
        }
    }

    private fun settled() = SlideAnimation(reduceMotion = true)


    /**
     * Reads the strings Compose actually produced, via the semantics owner of the [ComposeView].
     *
     * Reflection on purpose: `findViewTreeSemanticsOwner` and `ComposeView.semanticsOwner` are
     * internal in this Compose version, so there is no supported entry point from test code.
     * The candidate names are tried in order, and a total failure is reported loudly - the
     * verifier treats "no text captured" as a build failure rather than a pass.
     */
    private fun collectRenderedTexts(view: android.view.View, out: MutableList<String>) {
        // Path 1: Compose semantics. Preferred because it yields the exact strings Compose
        // composed. AndroidComposeView owns the SemanticsOwner but exposes it only through
        // internal members, so search the view tree reflectively.
        if (runCatching { collectFromSemantics(view, out) }.isSuccess && out.isNotEmpty()) return

        // Path 2: the accessibility tree, which is a public Android API and mirrors the same
        // text for every node Compose publishes.
        out.clear()
        runCatching { collectFromAccessibility(view, out) }
            .onFailure { println("HARNESS_TEXT_ACCESSIBILITY_FAILURE ${it.message?.take(200)}") }

        if (out.isEmpty()) {
            println("HARNESS_TEXT_DEBUG views=" + viewTree(view).joinToString { it.javaClass.simpleName })
            error("could not read rendered text from ${view.javaClass.simpleName}")
        }
    }

    private fun viewTree(root: android.view.View): List<android.view.View> =
        listOf(root) + ((root as? android.view.ViewGroup)?.let { group ->
            (0 until group.childCount).flatMap { viewTree(group.getChildAt(it)) }
        } ?: emptyList())

    private fun collectFromSemantics(view: android.view.View, out: MutableList<String>) {
        val owner = viewTree(view).firstNotNullOfOrNull { candidate ->
            sequenceOf("getSemanticsOwner", "getUnmergedSemanticsOwner")
                .mapNotNull { name ->
                    runCatching { candidate.javaClass.getMethod(name).invoke(candidate) }.getOrNull()
                }
                .firstOrNull()
        } ?: error("no semantics owner")

        val root = sequenceOf("getUnmergedRootSemanticsNode", "getRootSemanticsNode")
            .mapNotNull { name ->
                runCatching { owner.javaClass.getMethod(name).invoke(owner) as? SemanticsNode }.getOrNull()
            }
            .firstOrNull() ?: error("no semantics root")
        collectTexts(root, out)
    }

    /** Walks the AccessibilityNodeInfo tree; works without touching Compose internals. */
    private fun collectFromAccessibility(view: android.view.View, out: MutableList<String>) {
        val provider = viewTree(view).firstNotNullOfOrNull { it.accessibilityNodeProvider }
            ?: error("no accessibility node provider")
        val host = android.view.accessibility.AccessibilityNodeInfo.obtain(view)
        try {
            walkAccessibility(provider, host, out, depth = 0)
        } finally {
            host.recycle()
        }
    }

    private fun walkAccessibility(
        provider: android.view.accessibility.AccessibilityNodeProvider,
        node: android.view.accessibility.AccessibilityNodeInfo,
        out: MutableList<String>,
        depth: Int
    ) {
        if (depth > 40) return
        node.text?.toString()?.takeIf { it.isNotBlank() }?.let { out += it }
        node.contentDescription?.toString()?.takeIf { it.isNotBlank() }?.let { out += it }
        // Children of a virtual tree are addressed through AccessibilityNodeInfo.getChild(),
        // which is public and resolves through the provider for us.
        for (i in 0 until node.childCount) {
            val child = node.getChild(i) ?: continue
            walkAccessibility(provider, child, out, depth + 1)
            child.recycle()
        }
    }

    /** Walks the semantics tree and keeps every distinct Text/EditableText value. */
    private fun collectTexts(node: SemanticsNode?, out: MutableList<String>) {
        if (node == null) return
        val config = node.config
        if (config.contains(androidx.compose.ui.semantics.SemanticsProperties.Text)) {
            config[androidx.compose.ui.semantics.SemanticsProperties.Text]
                .map { it.text }
                .filter { it.isNotBlank() }
                .forEach { out += it }
        }
        if (config.contains(androidx.compose.ui.semantics.SemanticsProperties.EditableText)) {
            val editable = config[androidx.compose.ui.semantics.SemanticsProperties.EditableText]
            if (editable.text.isNotBlank()) out += editable.text
        }
        node.children.forEach { collectTexts(it, out) }
    }

    /**
     * Renders through the *production* frame, so the progress rail, the footer hint and the
     * per-slide chrome ink are part of the comparison against `yearly-0N.png`. Skipping the
     * frame was why the previous renders could look right while the shipped chrome was untested.
     */
    private fun slide(index: Int) = render(YearlySlide.entries[index].fileStem) {
        val s = YearlySlide.entries[index]
        SlideHost(
            slide = s,
            recap = recap,
            animation = settled(),
            index = index,
            preview = false,
            onOpenPlayer = null,
            onSelect = {},
            // Deterministic chrome insets: Robolectric has no real window insets, and the
            // reference PNGs put the rail ~13dp and the footer ~26dp from the edges.
            chromeInsets = androidx.compose.foundation.layout.PaddingValues(
                top = 13.dp, bottom = 26.dp
            )
        )
    }

    @Test fun slide01_hero() = slide(0)
    @Test fun slide02_minutes() = slide(1)
    @Test fun slide03_topSongs() = slide(2)
    @Test fun slide04_topArtists() = slide(3)
    @Test fun slide05_topSong() = slide(4)
    @Test fun slide06_words() = slide(5)
    @Test fun slide07_evolution() = slide(6)
    @Test fun slide08_months() = slide(7)
    @Test fun slide09_outro() = slide(8)
}
