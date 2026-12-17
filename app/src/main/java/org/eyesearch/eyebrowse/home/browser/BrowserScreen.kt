/* This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/. */

package org.eyesearch.eyebrowse.home.browser

import android.annotation.SuppressLint
import android.webkit.WebView
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import org.eyesearch.eyebrowse.home.browser.addressbar.AddressBar
import org.eyesearch.eyebrowse.home.browser.addressbar.AddressBarState
import org.eyesearch.eyebrowse.home.browser.page.PageHost
import org.eyesearch.eyebrowse.home.browser.page.PageSettings
import org.eyesearch.eyebrowse.home.browser.tabs.TabsStrip
import org.eyesearch.eyebrowse.core.util.Constants
import org.eyesearch.eyebrowse.home.downloads.DownloadsRepository

/** The whole browser: the bar, the page, the strip. */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun BrowserScreen(
    viewModel: org.eyesearch.eyebrowse.home.browser.BrowserViewModel,
    settings: PageSettings = PageSettings(),
    downloads: DownloadsRepository? = null,
    initialUrl: String? = null,
    onOpenMenu: () -> Unit = {},
    onToggleBookmark: (String, String) -> Boolean = { _, _ -> false },
    isBookmarked: (String) -> Boolean = { false },
) {
    // A link from another app must open that page, not the home page. This is the bug that made
    // every incoming link land on the search engine.
    val firstUrl = initialUrl?.takeIf { it.isNotBlank() } ?: Constants.HOME
    val context = LocalContext.current
    val webView = remember {
        WebView(context).apply {
            // the WebView's own settings object, which shares the name with our PageSettings
            this.settings.javaScriptEnabled = settings.javaScript
            this.settings.domStorageEnabled = settings.domStorage
            this.settings.useWideViewPort = settings.wideViewport
            setDownloadListener { url, _, contentDisposition, mimeType, _ ->
                val name = contentDisposition
                    ?.substringAfter("filename=", "")
                    ?.trim('"')
                    .orEmpty()
                    .ifBlank { url.substringAfterLast('/') }
                val started = downloads?.start(url, name) ?: false
                if (!started) {
                    android.widget.Toast.makeText(
                        context,
                        "That download could not be started",
                        android.widget.Toast.LENGTH_SHORT,
                    ).show()
                }
            }
            loadUrl(firstUrl)
        }
    }
    var bar by remember { mutableStateOf(AddressBarState(text = firstUrl)) }
    var tabCount by remember { mutableStateOf(1) }

    Column(modifier = Modifier.fillMaxSize()) {
        androidx.compose.foundation.layout.Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
        ) {
            androidx.compose.material3.IconButton(onClick = onOpenMenu) {
                androidx.compose.material3.Text("\u2630")
            }
            AddressBar(
                state = bar,
                onTextChange = { bar = bar.copy(text = it) },
                onGo = { input ->
                    viewModel.resolve(input)?.let { url ->
                        webView.loadUrl(url)
                        bar = bar.copy(text = url)
                    }
                },
            )
        }
        PageHost(
            webView = webView,
            modifier = Modifier.fillMaxWidth().weight(1f),
            onTitle = { title -> viewModel.onNavigated(webView.url.orEmpty(), title) },
            onUrl = { url -> bar = bar.copy(text = url) },
        )
        TabsStrip(
            tabCount = tabCount,
            onBack = { if (webView.canGoBack()) webView.goBack() },
            onNewTab = {
                tabCount = viewModel.newTab()
                webView.loadUrl(Constants.HOME)
            },
            onShowTabs = { tabCount = viewModel.state.tabCount },
            onBookmark = {
                val url = webView.url.orEmpty()
                onToggleBookmark(webView.title.orEmpty(), url)
            },
            isBookmarked = isBookmarked(webView.url.orEmpty()),
            onCloseTab = { index ->
                val ids = viewModel.tabIds()
                ids.getOrNull(index)?.let { id ->
                    tabCount = viewModel.closeTab(id)
                    if (tabCount == 1) {
                        webView.loadUrl(Constants.HOME)
                    }
                }
            },
            titles = viewModel.tabTitles(),
        )
    }
}
