package org.eyesearch.eyebrowse.home.browser

import android.content.Context

/**
 * Private mode: nothing kept.
 *
 * One flag, read by the places that would otherwise keep something, so there is a single answer to
 * "am I private right now" instead of each screen guessing.
 */
class PrivateModeStore(context: Context) {

    private val prefs = context.getSharedPreferences("private", Context.MODE_PRIVATE)

    var enabled: Boolean
        get() = prefs.getBoolean("enabled", false)
        set(value) = prefs.edit().putBoolean("enabled", value).apply()
}
