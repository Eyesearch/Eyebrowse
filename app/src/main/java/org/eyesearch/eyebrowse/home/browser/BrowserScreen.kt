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
    toolbarAtBottom: Boolean = false,
    focusBar: Boolean = false,
    onToggleBookmark: (String, String) -> Boolean = { _, _ -> false },
    isBookmarked: (String) -> Boolean = { false },
) {
    // A link from another app must open that page, not the home page. This is the bug that made
    // every incoming link land on the search engine.
    val firstUrl = initialUrl?.takeIf { it.isNotBlank() } ?: Constants.HOME
    val context = LocalContext.current
    // read once per screen: the lists change rarely and a file read per request would be waste
    val settingsStore = remember {
        org.eyesearch.eyebrowse.home.settings.core.SettingsStore(context)
    }
    val blocked = remember(settingsStore.trackingProtection) {
        if (settingsStore.trackingProtection) {
            org.eyesearch.eyebrowse.home.menu.externals.ExternalsRepository(context).blockedHosts()
        } else {
            emptySet()
        }
    }
    // one page per tab: a tab that cannot keep its page is not a tab
    val pages = remember { mutableMapOf<String, WebView>() }
    var currentId by remember { mutableStateOf(viewModel.tabIds().first()) }

    fun newPage(url: String): WebView = WebView(context).apply {
        this.settings.javaScriptEnabled = settings.javaScript
        this.settings.domStorageEnabled = settings.domStorage
        this.settings.useWideViewPort = settings.wideViewport
        setDownloadListener { downloadUrl, _, contentDisposition, _, _ ->
            val name = contentDisposition
                ?.substringAfter("filename=", "")
                ?.trim('"')
                .orEmpty()
                .ifBlank { downloadUrl.substringAfterLast('/') }
            val started = downloads?.start(downloadUrl, name) ?: false
            if (!started) {
                android.widget.Toast.makeText(
                    context,
                    "That download could not be started",
                    android.widget.Toast.LENGTH_SHORT,
                ).show()
            }
        }
        loadUrl(url)
    }

    val webView = pages.getOrPut(currentId) { newPage(firstUrl) }
    var bar by remember {
        mutableStateOf(AddressBarState(text = if (firstUrl == Constants.HOME) "" else firstUrl))
    }
    var tabCount by remember { mutableStateOf(1) }
    var showCards by remember { mutableStateOf(false) }

    if (showCards) {
        org.eyesearch.eyebrowse.home.browser.tabs.TabCardsScreen(
            normal = viewModel.normalItems().map { it.id to it.title },
            incognito = viewModel.incognitoItems().map { it.id to it.title },
            onSelect = { id ->
                currentId = id
                bar = bar.copy(
                    text = pages[id]?.url.orEmpty().let { if (it == "about:blank") "" else it },
                )
                showCards = false
            },
            onClose = { id ->
                pages.remove(id)?.destroy()
                tabCount = viewModel.closeTab(id)
                currentId = viewModel.tabIds().first()
                if (viewModel.incognitoIds().isEmpty()) IncognitoSession.clear(context)
            },
            onNewNormal = {
                tabCount = viewModel.newTab()
                currentId = viewModel.tabIds().last()
                showCards = false
            },
            onNewIncognito = {
                tabCount = viewModel.newTab(incognito = true)
                currentId = viewModel.tabIds().last()
                showCards = false
            },
            onDone = { showCards = false },
        )
        return
    }

    // the menu is a separate screen, so the page tells it what it can do while it is on screen
    androidx.compose.runtime.DisposableEffect(webView) {
        org.eyesearch.eyebrowse.home.browser.menu.BrowserCommands.attached = true
        org.eyesearch.eyebrowse.home.browser.menu.BrowserCommands.back = {
            if (webView.canGoBack()) { webView.goBack(); true } else false
        }
        org.eyesearch.eyebrowse.home.browser.menu.BrowserCommands.forward = {
            if (webView.canGoForward()) { webView.goForward(); true } else false
        }
        org.eyesearch.eyebrowse.home.browser.menu.BrowserCommands.refresh = {
            webView.reload(); true
        }
        org.eyesearch.eyebrowse.home.browser.menu.BrowserCommands.share = {
            val url = webView.url
            if (url.isNullOrBlank()) {
                false
            } else {
                val send = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(android.content.Intent.EXTRA_TEXT, url)
                }
                context.startActivity(
                    android.content.Intent.createChooser(send, "Share this page"),
                )
                true
            }
        }
        org.eyesearch.eyebrowse.home.browser.menu.BrowserCommands.find = { word ->
            if (word.isBlank()) {
                false
            } else {
                webView.findAllAsync(word)
                true
            }
        }
        org.eyesearch.eyebrowse.home.browser.menu.BrowserCommands.desktopSite = { on ->
            webView.settings.useWideViewPort = on
            webView.settings.loadWithOverviewMode = on
            webView.reload()
            true
        }
        onDispose {
            org.eyesearch.eyebrowse.home.browser.menu.BrowserCommands.attached = false
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        val go: (String) -> Unit = { input ->
            viewModel.resolve(input)?.let { resolved ->
                // HTTPS only: an http address is asked for over https instead
                val url = if (settingsStore.httpsOnly && resolved.startsWith("http://")) {
                    resolved.replaceFirst("http://", "https://")
                } else {
                    resolved
                }
                webView.loadUrl(url)
                bar = bar.copy(text = url)
            }
        }
        if (!toolbarAtBottom) {
            BrowserToolbar(bar, { bar = bar.copy(text = it) }, go, onOpenMenu, focusBar)
        }
        PageHost(
            webView = webView,
            modifier = Modifier.fillMaxWidth().weight(1f),
            onTitle = { title -> viewModel.onNavigated(webView.url.orEmpty(), title) },
            blockedHosts = { blocked },
            onUrl = { url ->
                bar = bar.copy(text = if (url == Constants.HOME || url == "about:blank") "" else url)
            },
        )
        if (toolbarAtBottom) {
            BrowserToolbar(bar, { bar = bar.copy(text = it) }, go, onOpenMenu, focusBar)
        }
        TabsStrip(
            tabCount = tabCount,
            onBack = { if (webView.canGoBack()) webView.goBack() },
            onNewTab = {
                tabCount = viewModel.newTab()
                currentId = viewModel.tabIds().last()
                bar = bar.copy(text = "")
            },
            onShowTabs = { showCards = true },
            normalTitles = viewModel.normalTitles(),
            incognitoTitles = viewModel.incognitoTitles(),
            onSelectNormal = { index ->
                viewModel.normalIds().getOrNull(index)?.let { id ->
                    currentId = id
                    bar = bar.copy(text = pages[id]?.url.orEmpty().let {
                        if (it == "about:blank") "" else it
                    })
                }
            },
            onCloseNormal = { index ->
                viewModel.normalIds().getOrNull(index)?.let { id ->
                    pages.remove(id)?.destroy()
                    tabCount = viewModel.closeTab(id)
                    currentId = viewModel.tabIds().first()
                }
            },
            onCloseIncognito = { index ->
                viewModel.incognitoIds().getOrNull(index)?.let { id ->
                    pages.remove(id)?.destroy()
                    tabCount = viewModel.closeTab(id)
                    currentId = viewModel.tabIds().first()
                    // the last incognito tab takes its cookies and cache with it
                    if (viewModel.incognitoIds().isEmpty()) {
                        IncognitoSession.clear(context)
                    }
                }
            },
            onNewIncognito = {
                tabCount = viewModel.newTab(incognito = true)
                currentId = viewModel.tabIds().last()
                bar = bar.copy(text = "")
            },
            onBookmark = {
                val url = webView.url.orEmpty()
                onToggleBookmark(webView.title.orEmpty(), url)
            },
            isBookmarked = isBookmarked(webView.url.orEmpty()),
        )
    }
}

/** The address bar with the menu button on its right, in one row. */
@androidx.compose.runtime.Composable
private fun BrowserToolbar(
    bar: AddressBarState,
    onTextChange: (String) -> Unit,
    onGo: (String) -> Unit,
    onOpenMenu: () -> Unit,
    focusBar: Boolean = false,
) {
    androidx.compose.foundation.layout.Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
    ) {
        AddressBar(
            state = bar,
            onTextChange = onTextChange,
            onGo = onGo,
            focusNow = focusBar,
            modifier = Modifier.weight(1f),
        )
        androidx.compose.material3.IconButton(onClick = onOpenMenu) {
            androidx.compose.material3.Text("\u2630")
        }
    }
}
