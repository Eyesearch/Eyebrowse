package org.eyesearch.eyebrowse.home.browser

import android.content.Context

/**
 * Private mode: nothing kept.
 *
 * One flag, read by the places that would otherwise keep something, so there is a single answer to
 * "am I private right now" instead of each screen guessing.
 */
class PrivateModeStore(private val context: Context) {

    private val prefs = context.getSharedPreferences("private", Context.MODE_PRIVATE)

    var enabled: Boolean
        get() = prefs.getBoolean("enabled", false)
        set(value) {
            prefs.edit().putBoolean("enabled", value).apply()
            if (!value) {
                clearWhatTheSessionLeft()
            }
        }

    /**
     * Turning private mode off throws away what it collected.
     *
     * Private browsing that keeps cookies and the cache is private in name only, and the next person
     * to open the app inherits the pages somebody else read.
     */
    private fun clearWhatTheSessionLeft() {
        runCatching {
            android.webkit.CookieManager.getInstance().removeAllCookies(null)
            android.webkit.CookieManager.getInstance().flush()
            android.webkit.WebStorage.getInstance().deleteAllData()
            android.webkit.WebView(context).apply {
                clearCache(true)
                clearFormData()
                clearHistory()
                destroy()
            }
        }
    }
}
