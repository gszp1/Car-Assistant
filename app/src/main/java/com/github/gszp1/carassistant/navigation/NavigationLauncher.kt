package com.github.gszp1.carassistant.navigation

import android.content.Context
import com.github.gszp1.carassistant.launcher.DefaultAppRole
import com.github.gszp1.carassistant.launcher.GridApp
import com.github.gszp1.carassistant.launcher.openGridApp
import com.github.gszp1.carassistant.statistics.UsageCounter
import com.github.gszp1.carassistant.statistics.UsageEventType

fun Context.openNavigation(app: GridApp): Boolean {
    val opened = if (app.packageName == DefaultAppRole.NAVIGATION.initialApp.packageName) {
        openGoogleMaps()
    } else {
        openGridApp(app)
    }
    if (opened) UsageCounter.record(this, UsageEventType.NAVIGATION)
    return opened
}
