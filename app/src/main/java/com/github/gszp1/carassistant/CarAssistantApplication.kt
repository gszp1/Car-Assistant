package com.github.gszp1.carassistant

import android.app.Application
import com.github.gszp1.carassistant.notifications.NotificationChannels

class CarAssistantApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        NotificationChannels.registerAll(this)
    }
}
