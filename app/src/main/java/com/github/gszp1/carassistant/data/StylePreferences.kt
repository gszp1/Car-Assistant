package com.github.gszp1.carassistant.data

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import com.github.gszp1.carassistant.ui.theme.DriveMode
import com.github.gszp1.carassistant.ui.theme.StyleStore
import com.github.gszp1.carassistant.ui.theme.Styles

private const val PREFERENCES_NAME = "car-assistant-settings"
private const val STYLE_KEY = "style"
private const val MODE_KEY = "drive_mode"
private const val AUTOMATIC_MODE_KEY = "automatic_mode"

class StylePreferences(private val preferences: SharedPreferences) : StyleStore {

    override fun readStyle(): Styles? = read(STYLE_KEY, Styles.entries)

    override fun writeStyle(style: Styles) = write(STYLE_KEY, style.name)

    override fun readMode(): DriveMode? = read(MODE_KEY, DriveMode.entries)

    override fun writeMode(mode: DriveMode) = write(MODE_KEY, mode.name)

    override fun clearMode() = preferences.edit { remove(MODE_KEY) }

    override fun readAutomaticModeEnabled(): Boolean? =
        if (preferences.contains(AUTOMATIC_MODE_KEY)) {
            preferences.getBoolean(AUTOMATIC_MODE_KEY, false)
        } else {
            null
        }

    override fun writeAutomaticModeEnabled(enabled: Boolean) =
        preferences.edit { putBoolean(AUTOMATIC_MODE_KEY, enabled) }

    private fun <T : Enum<T>> read(key: String, entries: List<T>): T? =
        preferences.getString(key, null)?.let { stored -> entries.firstOrNull { it.name == stored } }

    private fun write(key: String, value: String) = preferences.edit { putString(key, value) }

    companion object {
        fun create(context: Context): StylePreferences =
            StylePreferences(context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE))
    }
}
