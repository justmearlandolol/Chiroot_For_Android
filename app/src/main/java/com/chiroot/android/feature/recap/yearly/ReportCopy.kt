package com.chiroot.android.feature.recap.yearly

import com.chiroot.android.data.model.YearlyRecap
import com.chiroot.android.ui.components.NumberFormat

/**
 * Every user-visible string the nine slides print, in one place.
 *
 * Why this exists: the outro slide used to print `151 jam di Chiroot` while the evolution
 * slide printed `163 jam`, because each slide derived the number itself. Centralising the copy
 * means (a) the rendering code cannot drift between slides, and (b) `ReportCopyTest` can assert
 * the exact strings on the JVM without inflating Compose — which is what turns "the render looks
 * right" into a failing test when it is not.
 *
 * Only pure formatting lives here: no Android types, no resources, no composition.
 */
object ReportCopy {

    /** Footer label printed at the bottom of each slide, matching the reference chrome. */
    fun outroNote(recap: YearlyRecap): String {
        // "di Chiroot" means time in the app, so this must be app hours (163), not listening
        // hours (151). The evolution slide prints the same figure from the same getter.
        return "TAHUN ${recap.year} · ${NumberFormat.thousands(recap.totalAppHours)} jam di Chiroot · " +
            "${NumberFormat.thousands(recap.totalPlays)} putaran"
    }

    /** Lead paragraph under the big number on the minutes slide (listening time, not app time). */
    fun minutesLead(recap: YearlyRecap): String {
        val hours = recap.totalListeningHours
        val minutes = recap.totalListeningRemainderMinutes
        return "Setara $hours jam $minutes menit di dalam app — dari buka Chiroot sampai lagu " +
            "terakhir, digabung dari semua device yang login."
    }

    /** Busiest-day footnote on the words slide. Null when the data has no busiest day. */
    fun busiestDayNote(recap: YearlyRecap): String? {
        val day = recap.busiestDay ?: return null
        return "Hari paling ramai: ${day.dayOfWeek}, ${day.date.shortIdDate()} — " +
            "${day.listeningMinutes} menit."
    }

    /** Reconciliation footnote under the month chart. */
    fun monthsFootnote(recap: YearlyRecap): String {
        return "Total ${NumberFormat.thousands(recap.totalListeningMinutes)} menit · " +
            "${NumberFormat.thousands(recap.totalPlays)} putaran · " +
            "${recap.uniqueTrackCount} lagu berbeda."
    }

    /** Evolution footnote: top artist + the multi-device note. */
    fun evolutionNote(recap: YearlyRecap): String {
        val topArtist = recap.topArtists.firstOrNull()?.name
        val lead = if (topArtist != null) "Artis andalan: $topArtist. " else ""
        return lead + "Tiap device yang login dengan akun Google yang sama ikut menambah angka ini."
    }

    /** Hero pill: plays · tracks · artists. [tight] drops the artist count on short screens. */
    fun heroPill(recap: YearlyRecap, tight: Boolean = false): String {
        val plays = NumberFormat.thousands(recap.totalPlays)
        return if (tight) {
            "$plays putar · ${recap.uniqueTrackCount} lagu"
        } else {
            "$plays kali putar · ${recap.uniqueTrackCount} lagu · ${recap.uniqueArtistCount} artis"
        }
    }

    /** Hero subtitle: month span + minutes. */
    fun heroSubtitle(recap: YearlyRecap): String {
        return "JANUARI — DESEMBER · ${NumberFormat.thousands(recap.totalListeningMinutes)} menit didengarkan"
    }

    /** Top-song share line, or null when the share is unknown. */
    fun topShareNote(recap: YearlyRecap): String? {
        val share = NumberFormat.topShare(recap.topTrack?.shareOfListeningPercent) ?: return null
        return "TOP $share% DARI TOTAL WAKTU DENGAR KAMU"
    }
}
