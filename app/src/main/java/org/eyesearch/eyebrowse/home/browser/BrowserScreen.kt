package org.eyesearch.eyebrowse.home.browser

import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.Color
import android.webkit.WebView
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import org.eyesearch.eyebrowse.branding.Colours
import org.eyesearch.eyebrowse.core.util.Constants
import org.eyesearch.eyebrowse.home.browser.addressbar.AddressBar
import org.eyesearch.eyebrowse.home.browser.addressbar.AddressBarState
import org.eyesearch.eyebrowse.home.browser.menu.BrowserCommands
import org.eyesearch.eyebrowse.home.browser.page.PageHost
import org.eyesearch.eyebrowse.home.browser.page.PageSettings
import org.eyesearch.eyebrowse.home.browser.tabs.TabCardsScreen
import org.eyesearch.eyebrowse.home.browser.tabs.TabsStrip
import org.eyesearch.eyebrowse.home.downloads.DownloadsRepository
import org.eyesearch.eyebrowse.home.menu.externals.ExternalsRepository
import org.eyesearch.eyebrowse.home.settings.core.SettingsStore

/** The whole browser: smart omnibox, loading progress, multi-tab WebView host, and navigation strip. */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun BrowserScreen(
    viewModel: BrowserViewModel,
    settings: PageSettings = PageSettings(),
    downloads: DownloadsRepository? = null,
    initialUrl: String? = null,
    onOpenMenu: () -> Unit = {},
    toolbarAtBottom: Boolean = false,
    focusBar: Boolean = false,
    onToggleBookmark: (String, String) -> Boolean = { _, _ -> false },
    isBookmarked: (String) -> Boolean = { false },
) {
    val firstUrl = initialUrl?.takeIf { it.isNotBlank() } ?: Constants.HOME
    val context = LocalContext.current
    val settingsStore = remember { SettingsStore(context) }
    val blocked = remember(settingsStore.trackingProtection) {
        if (settingsStore.trackingProtection) {
            ExternalsRepository(context).blockedHosts()
        } else {
            emptySet()
        }
    }

    val pages = remember { mutableMapOf<String, WebView>() }
    var currentId by remember { mutableStateOf(viewModel.tabIds().first()) }
    var progress by remember { mutableIntStateOf(100) }
    var canGoBack by remember { mutableStateOf(false) }
    var canGoForward by remember { mutableStateOf(false) }

    fun triggerDownload(downloadUrl: String, contentDisposition: String? = null) {
        val name = contentDisposition
            ?.substringAfter("filename=", "")
            ?.trim('"')
            .orEmpty()
            .ifBlank { downloadUrl.substringAfterLast('/').substringBefore('?').ifBlank { "download" } }
        val started = downloads?.start(downloadUrl, name) ?: false
        if (!started) {
            Toast.makeText(context, "That download could not be started", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(context, "Downloading $name", Toast.LENGTH_SHORT).show()
        }
    }

    fun newPage(url: String): WebView = WebView(context).apply {
        setBackgroundColor(Color.TRANSPARENT)
        this.settings.javaScriptEnabled = settings.javaScript
        this.settings.domStorageEnabled = settings.domStorage
        this.settings.useWideViewPort = settings.wideViewport
        this.settings.loadWithOverviewMode = true
        this.settings.setSupportZoom(true)
        this.settings.builtInZoomControls = true
        this.settings.displayZoomControls = false
        this.settings.setSupportMultipleWindows(true)
        this.settings.javaScriptCanOpenWindowsAutomatically = true
        setDownloadListener { downloadUrl, _, contentDisposition, _, _ ->
            triggerDownload(downloadUrl, contentDisposition)
        }
        loadUrl(url)
    }

    val webView = pages.getOrPut(currentId) { newPage(firstUrl) }
    var bar by remember {
        mutableStateOf(AddressBarState(text = if (firstUrl == Constants.HOME) "" else firstUrl))
    }
    var tabCount by remember { mutableIntStateOf(viewModel.tabIds().size) }
    var showCards by remember { mutableStateOf(false) }

    fun openUrlInNewTab(targetUrl: String, incognito: Boolean = false) {
        tabCount = viewModel.newTab(incognito = incognito)
        val newId = viewModel.tabIds().last()
        pages[newId] = newPage(targetUrl)
        currentId = newId
        bar = bar.copy(text = if (targetUrl == Constants.HOME) "" else targetUrl)
        canGoBack = false
        canGoForward = false
    }

    // Intercept system back button so browser navigates web history before exiting to HomeScreen
    BackHandler(enabled = showCards || canGoBack || webView.canGoBack()) {
        if (showCards) {
            showCards = false
        } else if (webView.canGoBack()) {
            webView.goBack()
            canGoBack = webView.canGoBack()
            canGoForward = webView.canGoForward()
        }
    }

    if (showCards) {
        TabCardsScreen(
            normal = viewModel.normalItems().map { it.id to it.title },
            incognito = viewModel.incognitoItems().map { it.id to it.title },
            onSelect = { id ->
                currentId = id
                val targetWeb = pages[id]
                bar = bar.copy(
                    text = targetWeb?.url.orEmpty().let {
                        if (it == "about:blank" || it == Constants.HOME) "" else it
                    },
                )
                canGoBack = targetWeb?.canGoBack() == true
                canGoForward = targetWeb?.canGoForward() == true
                showCards = false
            },
            onClose = { id ->
                pages.remove(id)?.destroy()
                tabCount = viewModel.closeTab(id)
                currentId = viewModel.tabIds().first()
                val activeWeb = pages[currentId]
                bar = bar.copy(
                    text = activeWeb?.url.orEmpty().let {
                        if (it == "about:blank" || it == Constants.HOME) "" else it
                    },
                )
                canGoBack = activeWeb?.canGoBack() == true
                canGoForward = activeWeb?.canGoForward() == true
                if (viewModel.incognitoIds().isEmpty()) IncognitoSession.clear(context)
            },
            onNewNormal = {
                openUrlInNewTab(Constants.HOME, incognito = false)
                showCards = false
            },
            onNewIncognito = {
                openUrlInNewTab(Constants.HOME, incognito = true)
                showCards = false
            },
            onDone = { showCards = false },
        )
        return
    }

    fun shareCurrentPage() {
        val url = webView.url
        if (!url.isNullOrBlank()) {
            val send = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, url)
            }
            context.startActivity(Intent.createChooser(send, "Share this page"))
        }
    }

    DisposableEffect(webView) {
        BrowserCommands.attached = true
        BrowserCommands.back = {
            if (webView.canGoBack()) {
                webView.goBack()
                canGoBack = webView.canGoBack()
                canGoForward = webView.canGoForward()
                true
            } else {
                false
            }
        }
        BrowserCommands.forward = {
            if (webView.canGoForward()) {
                webView.goForward()
                canGoBack = webView.canGoBack()
                canGoForward = webView.canGoForward()
                true
            } else {
                false
            }
        }
        BrowserCommands.refresh = {
            webView.reload()
            true
        }
        BrowserCommands.share = {
            if (webView.url.isNullOrBlank()) {
                false
            } else {
                shareCurrentPage()
                true
            }
        }
        BrowserCommands.find = { word ->
            if (word.isBlank()) {
                false
            } else {
                webView.findAllAsync(word)
                true
            }
        }
        BrowserCommands.desktopSite = { on ->
            webView.settings.useWideViewPort = on
            webView.settings.loadWithOverviewMode = on
            webView.reload()
            true
        }
        onDispose {
            BrowserCommands.attached = false
        }
    }

    val isLoading = progress in 1..99

    Column(modifier = Modifier.fillMaxSize()) {
        val go: (String) -> Unit = { input ->
            viewModel.resolve(input)?.let { resolved ->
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
            BrowserToolbar(
                bar = bar,
                onTextChange = { bar = bar.copy(text = it) },
                onGo = go,
                onOpenMenu = onOpenMenu,
                focusBar = focusBar,
                isLoading = isLoading,
                onRefresh = { webView.reload() },
                onStop = { webView.stopLoading() },
            )
            if (isLoading) {
                LinearProgressIndicator(
                    progress = { progress / 100f },
                    color = Colours.GreenInk,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth().height(2.5.dp),
                )
            }
        }

        key(currentId) {
            PageHost(
                webView = webView,
                modifier = Modifier.fillMaxWidth().weight(1f),
                onTitle = { title ->
                    viewModel.onNavigated(webView.url.orEmpty(), title)
                    canGoBack = webView.canGoBack()
                    canGoForward = webView.canGoForward()
                },
                onProgress = { pct ->
                    progress = pct
                    canGoBack = webView.canGoBack()
                    canGoForward = webView.canGoForward()
                },
                onOpenNewTab = { targetUrl ->
                    openUrlInNewTab(targetUrl)
                },
                onDownloadUrl = { targetUrl ->
                    triggerDownload(targetUrl)
                },
                blockedHosts = { blocked },
                onUrl = { url ->
                    bar = bar.copy(text = if (url == Constants.HOME || url == "about:blank") "" else url)
                    canGoBack = webView.canGoBack()
                    canGoForward = webView.canGoForward()
                },
            )
        }

        if (toolbarAtBottom) {
            if (isLoading) {
                LinearProgressIndicator(
                    progress = { progress / 100f },
                    color = Colours.GreenInk,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth().height(2.5.dp),
                )
            }
            BrowserToolbar(
                bar = bar,
                onTextChange = { bar = bar.copy(text = it) },
                onGo = go,
                onOpenMenu = onOpenMenu,
                focusBar = focusBar,
                isLoading = isLoading,
                onRefresh = { webView.reload() },
                onStop = { webView.stopLoading() },
            )
        }

        TabsStrip(
            tabCount = tabCount,
            canGoBack = canGoBack,
            canGoForward = canGoForward,
            onBack = {
                if (webView.canGoBack()) {
                    webView.goBack()
                    canGoBack = webView.canGoBack()
                    canGoForward = webView.canGoForward()
                }
            },
            onForward = {
                if (webView.canGoForward()) {
                    webView.goForward()
                    canGoBack = webView.canGoBack()
                    canGoForward = webView.canGoForward()
                }
            },
            onShare = { shareCurrentPage() },
            onNewTab = {
                openUrlInNewTab(Constants.HOME, incognito = false)
            },
            onShowTabs = { showCards = true },
            onBookmark = {
                val url = webView.url.orEmpty()
                onToggleBookmark(webView.title.orEmpty(), url)
            },
            isBookmarked = isBookmarked(webView.url.orEmpty()),
        )
    }
}

/** The smart omnibox with the menu button on its right, in one row. */
@Composable
private fun BrowserToolbar(
    bar: AddressBarState,
    onTextChange: (String) -> Unit,
    onGo: (String) -> Unit,
    onOpenMenu: () -> Unit,
    focusBar: Boolean = false,
    isLoading: Boolean = false,
    onRefresh: () -> Unit = {},
    onStop: () -> Unit = {},
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AddressBar(
            state = bar,
            onTextChange = onTextChange,
            onGo = onGo,
            focusNow = focusBar,
            isLoading = isLoading,
            onRefresh = onRefresh,
            onStop = onStop,
            modifier = Modifier.weight(1f),
        )
        IconButton(onClick = onOpenMenu) {
            Text("\u2630", color = MaterialTheme.colorScheme.onSurface)
        }
    }
}
