package com.chiroot.android.feature.shell

/**
 * The five bottom-navigation destinations. There is deliberately NO sixth entry
 * for the recap: it is reached from Home / Library cards while its 3-day window
 * is open.
 */
enum class Destination(
    val route: String,
    val label: String,
    val spokenLabel: String
) {
    Home("home", "Home", "Beranda"),
    Discover("discover", "Discover", "Jelajahi"),
    Search("search", "Search", "Cari"),
    Library("library", "Library", "Pustaka"),
    Settings("settings", "Settings", "Pengaturan");

    companion object {
        val all: List<Destination> = entries.toList()
        fun fromRoute(route: String?): Destination =
            all.firstOrNull { it.route == route } ?: Home
    }
}

/** Deep links that are not bottom-nav destinations. */
object Routes {
    const val PLAYLIST = "playlist"
    const val YEARLY_RECAP = "yearly_recap"

    fun playlist(id: String) = "$PLAYLIST/$id"
}
