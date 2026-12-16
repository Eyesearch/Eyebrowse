/* This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/. */

package org.eyesearch.eyebrowse.home.browser.page

import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView

/**
 * The one place a page is drawn.
 *
 * Compose cannot host a WebView itself, so this is the bridge. Everything about a page goes
 * through here, which is why there is exactly one of these in the app.
 */
@Composable
fun PageHost(
    webView: WebView,
    modifier: Modifier = Modifier,
    onTitle: (String) -> Unit = {},
    onUrl: (String) -> Unit = {},
) {
    AndroidView(
        factory = {
            // the client is set once, when the view is made. Setting it on every redraw threw away
            // a load that was already in progress.
            webView.webViewClient = object : WebViewClient() {
                override fun onPageFinished(wv: WebView?, url: String?) {
                    super.onPageFinished(wv, url)
                    onUrl(url.orEmpty())
                    onTitle(wv?.title.orEmpty())
                }
            }
            webView
        },
        modifier = modifier,
    )
}
