package org.eyesearch.eyebrowse.home.menu.settings.toolbar

import android.content.Context

/**
 * Where the search bar and its menu button sit: at the top, or at the bottom for a thumb.
 *
 * One flag, read by the screens, so the two of them can never disagree.
 */
class ToolbarPosition(context: Context) {

    private val prefs = context.getSharedPreferences("toolbar", Context.MODE_PRIVATE)

    /** True when the row belongs at the bottom of the screen. */
    var atBottom: Boolean
        get() = prefs.getBoolean("bottom", false)
        set(value) = prefs.edit().putBoolean("bottom", value).apply()
}
