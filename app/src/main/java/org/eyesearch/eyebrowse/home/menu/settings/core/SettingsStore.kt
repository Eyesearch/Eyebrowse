package org.eyesearch.eyebrowse.home.menu.settings.core

import android.content.Context

/**
 * The switches that change what the browser does, in one place.
 *
 * One store, so a screen cannot invent a preference of its own and drift from the rest.
 */
class SettingsStore(context: Context) {

    private val prefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE)

    /** Refuse the hosts named by the lists downloaded in Externals. */
    var trackingProtection: Boolean
        get() = prefs.getBoolean("tracking", true)
        set(value) = prefs.edit().putBoolean("tracking", value).apply()

    /** Ask every site for its HTTPS version first. */
    var httpsOnly: Boolean
        get() = prefs.getBoolean("https_only", true)
        set(value) = prefs.edit().putBoolean("https_only", value).apply()

    /** Larger text in the app's own buttons and menus. */
    var bigText: Boolean
        get() = prefs.getBoolean("big_text", false)
        set(value) = prefs.edit().putBoolean("big_text", value).apply()

    /** Keep normal tabs on the phone so they come back after a restart. */
    var keepTabs: Boolean
        get() = prefs.getBoolean("keep_tabs", true)
        set(value) = prefs.edit().putBoolean("keep_tabs", value).apply()

    /** Throw history away when the app closes. */
    var deleteOnQuit: Boolean
        get() = prefs.getBoolean("delete_on_quit", false)
        set(value) = prefs.edit().putBoolean("delete_on_quit", value).apply()

    /** What a new tab opens ("blank" or "engine"). */
    var homepage: String
        get() = prefs.getString("homepage", "blank") ?: "blank"
        set(value) = prefs.edit().putString("homepage", value).apply()
}
