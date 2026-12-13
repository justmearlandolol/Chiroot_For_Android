package com.chiroot.android.data.model

/**
 * Immutable snapshot of the yearly recap payload consumed by the native slides.
 *
 * Field names are 1:1 with `docs/YEARLY_REPORT_DATA_CONTRACT.md` so the same
 * payload can later power the website without a translation layer.
 *
 * Values are *never* fabricated: [YearlyRecap.placeholderPreview] exists only for
 * design previews/tests and every slide renders the designed empty state when
 * [YearlyRecap.hasEnoughData] is false.
 */
data class YearlyRecap(
    val accountId: String,
    val year: Int,
    val isCompleteYear: Boolean,
    val totalListeningMinutes: Int,
    val totalPlays: Int,
    val totalLoops: Int,
    val loopSharePercent: Double?,
    val uniqueTrackCount: Int,
    val uniqueArtistCount: Int,
    val totalAppMinutes: Int,
    val topTracks: List<YearlyTrack>,
    val topArtists: List<YearlyArtist>,
    val busiestDay: BusiestDay?,
    val personaLabels: List<PersonaLabel>,
    val monthlyMinutes: List<MonthBucket>,
    val previousYear: YearlyTotals?,
    val hasEnoughData: Boolean,
    val generatedAt: String
) {
    val totalListeningHours: Int get() = totalListeningMinutes / 60
    val totalListeningRemainderMinutes: Int get() = totalListeningMinutes % 60
    val totalAppHours: Int get() = totalAppMinutes / 60
    val topTrack: YearlyTrack? get() = topTracks.firstOrNull()

    /** Total of the 12 monthly buckets; used to verify Slide 8 reconciliation. */
    val monthlySum: Int get() = monthlyMinutes.sumOf { it.listeningMinutes }

    companion object {
        /** Month labels used by the slides; declared before preview data references it. */
        val MONTH_LABELS: List<String> = listOf(
            "JAN", "FEB", "MAR", "APR", "MEI", "JUN",
            "JUL", "AGU", "SEP", "OKT", "NOV", "DES"
        )

        val EMPTY = YearlyRecap(
            accountId = "",
            year = 0,
            isCompleteYear = false,
            totalListeningMinutes = 0,
            totalPlays = 0,
            totalLoops = 0,
            loopSharePercent = null,
            uniqueTrackCount = 0,
            uniqueArtistCount = 0,
            totalAppMinutes = 0,
            topTracks = emptyList(),
            topArtists = emptyList(),
            busiestDay = null,
            personaLabels = emptyList(),
            monthlyMinutes = emptyList(),
            previousYear = null,
            hasEnoughData = false,
            generatedAt = ""
        )

        /**
         * Preview-only data mirroring `yearly.html`.
         *
         * Only reachable through explicit preview surfaces (Settings → "Pratinjau desain
         * Yearly Recap") and unit tests; it is never wired to a production data path.
         */
        val placeholderPreview: YearlyRecap = YearlyRecap(
            accountId = "preview",
            year = 2025,
            isCompleteYear = true,
            totalListeningMinutes = 9063,
            totalPlays = 3021,
            totalLoops = 477,
            loopSharePercent = 16.0,
            uniqueTrackCount = 5,
            uniqueArtistCount = 5,
            totalAppMinutes = 9780,   // 163 jam, matching the published reference
            topTracks = listOf(
                YearlyTrack(1, "t1", "Day 1", "HONNE", null, 876, 2628, 141, 29.0),
                YearlyTrack(2, "t2", "Harvey", "Her's", null, 737, 2211, 0, 24.0),
                YearlyTrack(3, "t3", "Smile", "Lily Allen", null, 599, 1797, 0, 20.0),
                YearlyTrack(4, "t4", "Sweet Boy", "Malcolm Todd", null, 461, 1383, 0, 15.0),
                YearlyTrack(5, "t5", "Hymn for the Weekend", "Coldplay", null, 348, 1044, 0, 12.0)
            ),
            topArtists = listOf(
                YearlyArtist(1, "a1", "HONNE", null, 876, 2628),
                YearlyArtist(2, "a2", "Her's", null, 737, 2211),
                YearlyArtist(3, "a3", "Lily Allen", null, 599, 1797),
                YearlyArtist(4, "a4", "Malcolm Todd", null, 461, 1383),
                YearlyArtist(5, "a5", "Coldplay", null, 348, 1044)
            ),
            busiestDay = BusiestDay("2025-11-12", "Rabu", 62),
            personaLabels = listOf(
                PersonaLabel("NIGHT OWL", "piringan hitam paling sering berputar lewat tengah malam"),
                PersonaLabel("MARATHONER", "ada satu hari yang kamu dengar lebih dari satu jam non-stop"),
                PersonaLabel("RESIDENT", "Chiroot jadi bagian rutinitas harian kamu")
            ),
            monthlyMinutes = listOf(
                660, 639, 621, 675, 729, 705, 762, 825, 798, 855, 906, 888
            ).mapIndexed { i, m -> MonthBucket(i + 1, MONTH_LABELS[i], m) },
            previousYear = YearlyTotals(2024, 5460, 1820, 6152, 300),
            hasEnoughData = true,
            generatedAt = "2026-01-01T00:00:00Z"
        )

    }
}

data class YearlyTrack(
    val rank: Int,
    val trackId: String,
    val title: String,
    val artistName: String,
    val coverUrl: String?,
    val plays: Int,
    val listeningMinutes: Int,
    val loops: Int,
    val shareOfListeningPercent: Double?
)

data class YearlyArtist(
    val rank: Int,
    val artistId: String,
    val name: String,
    val coverUrl: String?,
    val plays: Int,
    val listeningMinutes: Int
)

data class BusiestDay(
    val date: String,
    val dayOfWeek: String,
    val listeningMinutes: Int
)

data class PersonaLabel(
    val code: String,
    val description: String
)

data class MonthBucket(
    val month: Int,
    val label: String,
    val listeningMinutes: Int
)

data class YearlyTotals(
    val year: Int,
    val totalListeningMinutes: Int,
    val totalPlays: Int,
    val totalAppMinutes: Int,
    val totalLoops: Int
)
