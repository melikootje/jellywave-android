package com.jellywave.presentation.navigation

object NavRoutes {
    const val SERVER_SETUP = "server_setup"
    const val LOGIN = "login"
    const val MAIN = "main"
    const val PLAYER = "player"
    const val SETTINGS = "settings"

    // Detail routes with arguments
    const val ARTIST_DETAIL = "artist/{artistId}"
    const val ALBUM_DETAIL = "album/{albumId}"
    const val PLAYLIST_DETAIL = "playlist/{playlistId}"

    // Bottom-nav tab routes (nested inside MAIN)
    const val HOME = "home"
    const val LIBRARY = "library"
    const val SEARCH = "search"
    const val DISCOVERY = "discovery"
    const val PROFILE = "profile"

    // Args
    const val ARG_ARTIST_ID = "artistId"
    const val ARG_ALBUM_ID = "albumId"
    const val ARG_PLAYLIST_ID = "playlistId"

    fun artistDetail(artistId: String) = "artist/$artistId"
    fun albumDetail(albumId: String) = "album/$albumId"
    fun playlistDetail(playlistId: String) = "playlist/$playlistId"
}

/** Bottom nav items — order determines display order. */
enum class BottomNavItem(
    val route: String,
    val label: String
) {
    HOME(NavRoutes.HOME, "Home"),
    LIBRARY(NavRoutes.LIBRARY, "Library"),
    SEARCH(NavRoutes.SEARCH, "Search"),
    DISCOVERY(NavRoutes.DISCOVERY, "Discovery"),
    PROFILE(NavRoutes.PROFILE, "Profile")
}
