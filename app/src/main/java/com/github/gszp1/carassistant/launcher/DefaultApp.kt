package com.github.gszp1.carassistant.launcher

enum class DefaultAppRole(val label: String, val initialApp: GridApp) {
    NAVIGATION("Navigation", GridApp("com.google.android.apps.maps", "Google Maps")),
    MUSIC("Music", GridApp("com.spotify.music", "Spotify")),
}

interface DefaultAppStore {

    fun readApp(role: DefaultAppRole): GridApp?

    fun writeApp(role: DefaultAppRole, app: GridApp)
}
