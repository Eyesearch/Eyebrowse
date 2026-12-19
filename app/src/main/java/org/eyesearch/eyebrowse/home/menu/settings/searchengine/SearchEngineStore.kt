package org.eyesearch.eyebrowse.home.menu.settings.searchengine

import android.content.Context

/** The chosen engine, kept on the phone and remembered across restarts. */
class SearchEngineStore(context: Context) {
    private val prefs = context.getSharedPreferences("search", Context.MODE_PRIVATE)

    var engineId: String
        get() = prefs.getString("engine", DEFAULT) ?: DEFAULT
        set(value) = prefs.edit().putString("engine", value).apply()

    private companion object {
        const val DEFAULT = "ddg"
    }
}
