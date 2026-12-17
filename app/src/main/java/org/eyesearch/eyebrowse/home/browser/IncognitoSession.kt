package org.eyesearch.eyebrowse.home.browser

import android.content.Context
import android.webkit.CookieManager
import android.webkit.WebStorage
import android.webkit.WebView

/**
 * What an incognito tab leaves behind, which is nothing.
 *
 * Called when the last incognito tab closes: cookies, cache and form data go. A tab that promised
 * not to remember and then handed the next person its cookies has broken that promise.
 */
object IncognitoSession {

    fun clear(context: Context) {
        runCatching {
            CookieManager.getInstance().removeAllCookies(null)
            CookieManager.getInstance().flush()
            WebStorage.getInstance().deleteAllData()
            WebView(context).apply {
                clearCache(true)
                clearFormData()
                clearHistory()
                destroy()
            }
        }
    }
}
