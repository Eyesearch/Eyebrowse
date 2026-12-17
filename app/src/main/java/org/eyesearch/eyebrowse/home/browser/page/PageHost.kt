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
    blockedHosts: () -> Set<String> = { emptySet() },
    onLoadFailed: (String) -> Unit = {},
) {
    AndroidView(
        factory = {
            // the client is set once, when the view is made. Setting it on every redraw threw away
            // a load that was already in progress.
            webView.webViewClient = object : WebViewClient() {
                override fun shouldInterceptRequest(
                    view: WebView?,
                    request: android.webkit.WebResourceRequest?,
                ): android.webkit.WebResourceResponse? {
                    val host = request?.url?.host ?: return null
                    val blocked = blockedHosts()
                    if (blocked.isNotEmpty() && blocked.any { host == it || host.endsWith(".$it") }) {
                        return android.webkit.WebResourceResponse(
                            "text/plain",
                            "utf-8",
                            java.io.ByteArrayInputStream(ByteArray(0)),
                        )
                    }
                    return null
                }

                override fun onReceivedError(
                    view: WebView?,
                    request: android.webkit.WebResourceRequest?,
                    error: android.webkit.WebResourceError?,
                ) {
                    // only the page itself, not its pictures
                    if (request?.isForMainFrame == true) {
                        onLoadFailed(request.url.toString())
                    }
                }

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
