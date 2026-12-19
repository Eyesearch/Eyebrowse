package org.eyesearch.eyebrowse.home.menu.settings.theme

import android.content.Context

/** Light, dark, or whatever the phone says. */
class ThemePreferences(context: Context) {
    private val prefs = context.getSharedPreferences("theme", Context.MODE_PRIVATE)

    var mode: String
        get() = prefs.getString("mode", "system") ?: "system"
        set(value) = prefs.edit().putString("mode", value).apply()
}
