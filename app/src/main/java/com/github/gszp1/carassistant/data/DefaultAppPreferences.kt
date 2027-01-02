package com.github.gszp1.carassistant.data

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import com.github.gszp1.carassistant.launcher.DefaultAppRole
import com.github.gszp1.carassistant.launcher.DefaultAppStore
import com.github.gszp1.carassistant.launcher.GridApp

private const val PREFERENCES_NAME = "car-assistant-default-apps"

class DefaultAppPreferences(private val preferences: SharedPreferences) : DefaultAppStore {

    override fun readApp(role: DefaultAppRole): GridApp? {
        val packageName = preferences.getString(role.packageKey, null) ?: return null
        return GridApp(
            packageName = packageName,
            label = preferences.getString(role.labelKey, null) ?: packageName,
        )
    }

    override fun writeApp(role: DefaultAppRole, app: GridApp) = preferences.edit {
        putString(role.packageKey, app.packageName)
        putString(role.labelKey, app.label)
    }

    private val DefaultAppRole.packageKey: String get() = "${name}_package"

    private val DefaultAppRole.labelKey: String get() = "${name}_label"

    companion object {
        fun create(context: Context): DefaultAppPreferences =
            DefaultAppPreferences(context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE))
    }
}
