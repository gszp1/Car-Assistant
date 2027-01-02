package com.github.gszp1.carassistant.music

import android.content.Context
import com.github.gszp1.carassistant.launcher.DefaultAppRole
import com.github.gszp1.carassistant.launcher.GridApp
import com.github.gszp1.carassistant.launcher.openGridApp

fun Context.openMusic(app: GridApp): Boolean =
    if (app.packageName == DefaultAppRole.MUSIC.initialApp.packageName) {
        openSpotify()
    } else {
        openGridApp(app)
    }
