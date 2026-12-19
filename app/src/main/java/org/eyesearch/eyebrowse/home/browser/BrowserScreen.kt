package org.eyesearch.eyebrowse.home.browser

import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.webkit.WebView
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.eyesearch.eyebrowse.branding.Colours
import org.eyesearch.eyebrowse.core.search.SearchEngines
import org.eyesearch.eyebrowse.core.util.Constants
import org.eyesearch.eyebrowse.home.bookmarks.BookmarksRepository
import org.eyesearch.eyebrowse.home.browser.addressbar.AddressBar
import org.eyesearch.eyebrowse.home.browser.addressbar.AddressBarState
import org.eyesearch.eyebrowse.home.browser.menu.BrowserCommands
import org.eyesearch.eyebrowse.home.browser.page.PageHost
import org.eyesearch.eyebrowse.home.browser.page.PageSettings
import org.eyesearch.eyebrowse.home.browser.tabs.TabCardsScreen
import org.eyesearch.eyebrowse.home.browser.tabs.TabsStrip
import org.eyesearch.eyebrowse.home.menu.downloads.DownloadsRepository
import org.eyesearch.eyebrowse.home.menu.history.HistoryRepository
import org.eyesearch.eyebrowse.home.menu.externals.ExternalsRepository
import org.eyesearch.eyebrowse.home.settings.core.SettingsStore
import org.eyesearch.eyebrowse.home.settings.searchengine.SearchEngineStore

private const val DESKTOP_USER_AGENT =
    "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36"

private data class OmniboxSuggestion(
    val label: String,
    val subLabel: String,
    val queryOrUrl: String,
    val badge: String,
)

/** The whole browser: smart omnibox, pull-to-refresh, in-page find bar, custom error card, and navigation strip. */
@OptIn(ExperimentalMaterial3Api::class)
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun BrowserScreen(
    viewModel: BrowserViewModel,
    settings: PageSettings = PageSettings(),
    downloads: DownloadsRepository? = null,
    initialUrl: String? = null,
    initialShowCards: Boolean = false,
    onCardsShown: () -> Unit = {},
    onGoHome: () -> Unit = {},
    onOpenMenu: () -> Unit = {},
    toolbarAtBottom: Boolean = false,
    focusBar: Boolean = false,
    onToggleBookmark: (String, String) -> Boolean = { _, _ -> false },
    isBookmarked: (String) -> Boolean = { false },
) {
    val context = LocalContext.current
    val settingsStore = remember { SettingsStore(context) }
    val engineStore = remember { SearchEngineStore(context) }
    val historyRepo = remember { HistoryRepository(context) }
    val bookmarksRepo = remember { BookmarksRepository(context) }

    fun defaultNewTabUrl(): String = if (settingsStore.homepage == "engine") {
        SearchEngines.byId(engineStore.engineId).homeUrl
    } else {
        Constants.HOME
    }

    val firstUrl = initialUrl?.takeIf { it.isNotBlank() } ?: defaultNewTabUrl()
    val blocked = remember(settingsStore.trackingProtection) {
        if (settingsStore.trackingProtection) {
            ExternalsRepository(context).blockedHosts()
        } else {
            emptySet()
        }
    }

    val pages = remember { mutableMapOf<String, WebView>() }
    val tabPreviews = remember { mutableStateMapOf<String, Bitmap>() }
    val desktopModes = remember { mutableStateMapOf<String, Boolean>() }
    var currentId by remember { mutableStateOf(viewModel.currentTabId()) }
    var progress by remember { mutableIntStateOf(100) }
    var canGoBack by remember { mutableStateOf(false) }
    var canGoForward by remember { mutableStateOf(false) }
    var isEditingBar by remember { mutableStateOf(focusBar) }
    var failedUrl by remember { mutableStateOf<String?>(null) }
    var bookmarkTick by remember { mutableIntStateOf(0) }

    var showFindBar by remember { mutableStateOf(false) }
    var findQuery by remember { mutableStateOf("") }
    var findMatchIndex by remember { mutableIntStateOf(0) }
    var findMatchTotal by remember { mutableIntStateOf(0) }

    val isCurrentIncognito = remember(currentId) {
        viewModel.incognitoIds().contains(currentId)
    }

    fun applyDesktopMode(wv: WebView, enabled: Boolean) {
        wv.settings.userAgentString = if (enabled) DESKTOP_USER_AGENT else null
        wv.settings.useWideViewPort = if (enabled) true else settings.wideViewport
        wv.settings.loadWithOverviewMode = true
    }

    fun capturePreview(tabId: String, wv: WebView?) {
        val view = wv ?: return
        if (view.width <= 0 || view.height <= 0) return
        runCatching {
            val scale = 0.35f
            val bmpW = (view.width * scale).toInt().coerceAtLeast(1)
            val bmpH = (view.height * scale).toInt().coerceAtLeast(1)
            val bmp = Bitmap.createBitmap(bmpW, bmpH, Bitmap.Config.RGB_565)
            val canvas = Canvas(bmp)
            canvas.scale(scale, scale)
            view.draw(canvas)
            tabPreviews[tabId] = bmp
        }
    }

    fun triggerDownload(
        downloadUrl: String,
        contentDisposition: String? = null,
        mimeType: String? = null,
    ) {
        val name = contentDisposition
            ?.substringAfter("filename=", "")
            ?.trim('"')
            .orEmpty()
            .ifBlank { downloadUrl.substringAfterLast('/').substringBefore('?').ifBlank { "download" } }
        val started = downloads?.start(downloadUrl, name, mimeType) ?: false
        if (!started) {
            Toast.makeText(context, "That download could not be started", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(context, "Downloading $name", Toast.LENGTH_SHORT).show()
        }
    }

    fun newPage(url: String, desktop: Boolean = false): WebView = WebView(context).apply {
        setBackgroundColor(Color.TRANSPARENT)
        this.settings.javaScriptEnabled = settings.javaScript
        this.settings.domStorageEnabled = settings.domStorage
        this.settings.setSupportZoom(true)
        this.settings.builtInZoomControls = true
        this.settings.displayZoomControls = false
        this.settings.setSupportMultipleWindows(true)
        this.settings.javaScriptCanOpenWindowsAutomatically = true
        applyDesktopMode(this, desktop)
        setFindListener { activeMatchOrdinal, numberOfMatches, isDoneCounting ->
            if (isDoneCounting) {
                findMatchTotal = numberOfMatches
                findMatchIndex = if (numberOfMatches > 0) activeMatchOrdinal + 1 else 0
            }
        }
        setDownloadListener { downloadUrl, _, contentDisposition, mimeType, _ ->
            triggerDownload(downloadUrl, contentDisposition, mimeType)
        }
        loadUrl(url)
    }

    val webView = pages.getOrPut(currentId) {
        val initialTabUrl = if (pages.isEmpty()) firstUrl else defaultNewTabUrl()
        newPage(initialTabUrl, desktopModes[currentId] == true)
    }
    var bar by remember {
        mutableStateOf(AddressBarState(text = if (firstUrl == Constants.HOME) "" else firstUrl))
    }
    var tabCount by remember { mutableIntStateOf(viewModel.tabIds().size) }
    var showCards by remember { mutableStateOf(initialShowCards) }

    LaunchedEffect(initialShowCards) {
        if (initialShowCards) {
            showCards = true
            onCardsShown()
        }
    }

    fun syncBarToTab(targetId: String) {
        currentId = targetId
        viewModel.selectTab(targetId)
        failedUrl = null
        BrowserCommands.isDesktopSite = desktopModes[targetId] == true
        val targetWeb = pages.getOrPut(targetId) {
            newPage(defaultNewTabUrl(), desktopModes[targetId] == true)
        }
        bar = bar.copy(
            text = targetWeb.url.orEmpty().let {
                if (it == "about:blank" || it == Constants.HOME) "" else it
            },
        )
        canGoBack = targetWeb.canGoBack()
        canGoForward = targetWeb.canGoForward()
        bookmarkTick += 1
    }

    val suggestions = remember(bar.text, isEditingBar) {
        val query = bar.text.trim()
        if (!isEditingBar || query.isBlank()) {
            emptyList()
        } else {
            val out = mutableListOf<OmniboxSuggestion>()
            out.add(
                OmniboxSuggestion(
                    label = query,
                    subLabel = "Search the web",
                    queryOrUrl = query,
                    badge = "\uD83D\uDD0D",
                ),
            )
            bookmarksRepo.all()
                .filter {
                    it.title.contains(query, ignoreCase = true) ||
                        it.url.contains(query, ignoreCase = true)
                }
                .take(2)
                .forEach { bm ->
                    out.add(
                        OmniboxSuggestion(
                            label = bm.title.ifBlank { bm.url },
                            subLabel = bm.url,
                            queryOrUrl = bm.url,
                            badge = "\u2605",
                        ),
                    )
                }
            historyRepo.all()
                .filter { h ->
                    (h.title.contains(query, ignoreCase = true) ||
                        h.url.contains(query, ignoreCase = true)) &&
                        out.none { it.queryOrUrl == h.url }
                }
                .take(3)
                .forEach { h ->
                    out.add(
                        OmniboxSuggestion(
                            label = h.title.ifBlank { h.url },
                            subLabel = h.url,
                            queryOrUrl = h.url,
                            badge = "\u23F2",
                        ),
                    )
                }
            out.take(5)
        }
    }

    fun closeFindBar() {
        showFindBar = false
        findQuery = ""
        findMatchIndex = 0
        findMatchTotal = 0
        webView.clearMatches()
    }

    fun openUrlInNewTab(targetUrl: String, incognito: Boolean = false) {
        capturePreview(currentId, webView)
        closeFindBar()
        failedUrl = null
        tabCount = viewModel.newTab(incognito = incognito)
        val newId = viewModel.currentTabId()
        desktopModes[newId] = false
        pages[newId] = newPage(targetUrl, desktop = false)
        currentId = newId
        BrowserCommands.isDesktopSite = false
        bar = bar.copy(text = if (targetUrl == Constants.HOME) "" else targetUrl)
        canGoBack = false
        canGoForward = false
        isEditingBar = false
        bookmarkTick += 1
    }

    BackHandler(enabled = true) {
        when {
            showCards -> showCards = false
            showFindBar -> closeFindBar()
            isEditingBar -> isEditingBar = false
            webView.canGoBack() -> {
                failedUrl = null
                webView.goBack()
                canGoBack = webView.canGoBack()
                canGoForward = webView.canGoForward()
            }
            else -> onGoHome()
        }
    }

    if (showCards) {
        TabCardsScreen(
            normal = viewModel.normalItems(),
            incognito = viewModel.incognitoItems(),
            activeTabId = currentId,
            previews = tabPreviews,
            onSelect = { id ->
                syncBarToTab(id)
                showCards = false
            },
            onClose = { id ->
                pages.remove(id)?.destroy()
                tabPreviews.remove(id)
                desktopModes.remove(id)
                tabCount = viewModel.closeTab(id)
                syncBarToTab(viewModel.currentTabId())
                if (viewModel.incognitoIds().isEmpty()) IncognitoSession.clear(context)
            },
            onCloseAllNormal = {
                viewModel.normalIds().forEach { id ->
                    pages.remove(id)?.destroy()
                    tabPreviews.remove(id)
                    desktopModes.remove(id)
                }
                tabCount = viewModel.closeAllTabs(incognito = false)
                syncBarToTab(viewModel.currentTabId())
                // closing everything means leaving the browser, not landing on a fresh blank tab
                showCards = false
                onGoHome()
            },
            onCloseAllIncognito = {
                viewModel.incognitoIds().forEach { id ->
                    pages.remove(id)?.destroy()
                    tabPreviews.remove(id)
                    desktopModes.remove(id)
                }
                tabCount = viewModel.closeAllTabs(incognito = true)
                IncognitoSession.clear(context)
                syncBarToTab(viewModel.currentTabId())
            },
            onNewNormal = {
                openUrlInNewTab(defaultNewTabUrl(), incognito = false)
                showCards = false
            },
            onNewIncognito = {
                openUrlInNewTab(defaultNewTabUrl(), incognito = true)
                showCards = false
            },
            onGoHome = {
                showCards = false
                onGoHome()
            },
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

    DisposableEffect(currentId, webView) {
        BrowserCommands.attached = true
        BrowserCommands.isDesktopSite = desktopModes[currentId] == true
        BrowserCommands.back = {
            if (webView.canGoBack()) {
                failedUrl = null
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
                failedUrl = null
                webView.goForward()
                canGoBack = webView.canGoBack()
                canGoForward = webView.canGoForward()
                true
            } else {
                false
            }
        }
        BrowserCommands.refresh = {
            failedUrl = null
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
            showFindBar = true
            findQuery = word
            if (word.isNotBlank()) {
                webView.findAllAsync(word)
            }
            true
        }
        BrowserCommands.desktopSite = { on ->
            desktopModes[currentId] = on
            BrowserCommands.isDesktopSite = on
            failedUrl = null
            applyDesktopMode(webView, on)
            val currentUrl = webView.url.orEmpty()
            val normalizedUrl = if (on && currentUrl.contains("://m.")) {
                currentUrl.replaceFirst("://m.", "://www.")
            } else if (on && currentUrl.contains("://mobile.")) {
                currentUrl.replaceFirst("://mobile.", "://www.")
            } else {
                currentUrl
            }
            if (normalizedUrl.isNotBlank() && normalizedUrl != currentUrl) {
                webView.loadUrl(normalizedUrl)
            } else {
                webView.reload()
            }
            true
        }
        onDispose {
            BrowserCommands.attached = false
        }
    }

    val isLoading = progress in 1..99
    val currentBookmarked = remember(bar.text, bookmarkTick) {
        isBookmarked(webView.url.orEmpty().ifBlank { bar.text })
    }

    Column(modifier = Modifier.fillMaxSize()) {
        val go: (String) -> Unit = { input ->
            isEditingBar = false
            failedUrl = null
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
                onTextChange = {
                    isEditingBar = true
                    bar = bar.copy(text = it)
                },
                onGo = go,
                onHome = onGoHome,
                onOpenMenu = onOpenMenu,
                focusBar = focusBar,
                isLoading = isLoading,
                isIncognito = isCurrentIncognito,
                onRefresh = {
                    failedUrl = null
                    webView.reload()
                },
                onStop = { webView.stopLoading() },
            )
            if (showFindBar) {
                FindInPageBar(
                    query = findQuery,
                    matchIndex = findMatchIndex,
                    matchTotal = findMatchTotal,
                    onQueryChange = { q ->
                        findQuery = q
                        if (q.isBlank()) {
                            findMatchIndex = 0
                            findMatchTotal = 0
                            webView.clearMatches()
                        } else {
                            webView.findAllAsync(q)
                        }
                    },
                    onPrevious = { webView.findNext(false) },
                    onNext = { webView.findNext(true) },
                    onClose = { closeFindBar() },
                )
            }
            if (isLoading) {
                LinearProgressIndicator(
                    progress = { progress / 100f },
                    color = Colours.GreenInk,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth().height(2.5.dp),
                )
            }
            if (suggestions.isNotEmpty()) {
                SuggestionsDropdown(items = suggestions, onPick = go)
            }
        }

        PullToRefreshBox(
            isRefreshing = isLoading,
            onRefresh = {
                failedUrl = null
                webView.reload()
            },
            modifier = Modifier.fillMaxWidth().weight(1f),
        ) {
            key(currentId) {
                PageHost(
                    webView = webView,
                    modifier = Modifier.fillMaxSize(),
                    onTitle = { title ->
                        viewModel.selectTab(currentId)
                        viewModel.onNavigated(webView.url.orEmpty(), title)
                        canGoBack = webView.canGoBack()
                        canGoForward = webView.canGoForward()
                        bookmarkTick += 1
                    },
                    onProgress = { pct ->
                        progress = pct
                        canGoBack = webView.canGoBack()
                        canGoForward = webView.canGoForward()
                        if (pct == 100) {
                            capturePreview(currentId, webView)
                        }
                    },
                    onOpenNewTab = { targetUrl ->
                        openUrlInNewTab(targetUrl)
                    },
                    onDownloadUrl = { targetUrl ->
                        triggerDownload(targetUrl)
                    },
                    blockedHosts = { blocked },
                    onLoadFailed = { badUrl ->
                        failedUrl = badUrl
                    },
                    onUrl = { url ->
                        isEditingBar = false
                        bar = bar.copy(text = if (url == Constants.HOME || url == "about:blank") "" else url)
                        canGoBack = webView.canGoBack()
                        canGoForward = webView.canGoForward()
                        bookmarkTick += 1
                    },
                )
            }

            failedUrl?.let { badUrl ->
                PageErrorOverlay(
                    url = badUrl,
                    onRetry = {
                        failedUrl = null
                        webView.reload()
                    },
                    onGoHome = {
                        failedUrl = null
                        onGoHome()
                    },
                )
            }
        }

        if (toolbarAtBottom) {
            if (suggestions.isNotEmpty()) {
                SuggestionsDropdown(items = suggestions, onPick = go)
            }
            if (showFindBar) {
                FindInPageBar(
                    query = findQuery,
                    matchIndex = findMatchIndex,
                    matchTotal = findMatchTotal,
                    onQueryChange = { q ->
                        findQuery = q
                        if (q.isBlank()) {
                            findMatchIndex = 0
                            findMatchTotal = 0
                            webView.clearMatches()
                        } else {
                            webView.findAllAsync(q)
                        }
                    },
                    onPrevious = { webView.findNext(false) },
                    onNext = { webView.findNext(true) },
                    onClose = { closeFindBar() },
                )
            }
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
                onTextChange = {
                    isEditingBar = true
                    bar = bar.copy(text = it)
                },
                onGo = go,
                onHome = onGoHome,
                onOpenMenu = onOpenMenu,
                focusBar = focusBar,
                isLoading = isLoading,
                isIncognito = isCurrentIncognito,
                onRefresh = {
                    failedUrl = null
                    webView.reload()
                },
                onStop = { webView.stopLoading() },
            )
        }

        TabsStrip(
            tabCount = tabCount,
            canGoBack = canGoBack,
            canGoForward = canGoForward,
            onBack = {
                if (webView.canGoBack()) {
                    failedUrl = null
                    webView.goBack()
                    canGoBack = webView.canGoBack()
                    canGoForward = webView.canGoForward()
                }
            },
            onForward = {
                if (webView.canGoForward()) {
                    failedUrl = null
                    webView.goForward()
                    canGoBack = webView.canGoBack()
                    canGoForward = webView.canGoForward()
                }
            },
            onShare = { shareCurrentPage() },
            onNewTab = {
                openUrlInNewTab(defaultNewTabUrl(), incognito = isCurrentIncognito)
            },
            onShowTabs = {
                capturePreview(currentId, webView)
                showCards = true
            },
            onBookmark = {
                val url = webView.url.orEmpty()
                onToggleBookmark(webView.title.orEmpty(), url)
                bookmarkTick += 1
            },
            isBookmarked = currentBookmarked,
        )
    }
}

@Composable
private fun PageErrorOverlay(
    url: String,
    onRetry: () -> Unit,
    onGoHome: () -> Unit,
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp),
    ) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            tonalElevation = 3.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = "Page could not be reached",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = url,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "Check your internet connection or verify the web address and try again.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(top = 6.dp),
                ) {
                    Button(onClick = onRetry) {
                        Text("Try again", color = Colours.GreenInk)
                    }
                    TextButton(onClick = onGoHome) {
                        Text("Home", color = MaterialTheme.colorScheme.onSurface)
                    }
                }
            }
        }
    }
}

@Composable
private fun FindInPageBar(
    query: String,
    matchIndex: Int,
    matchTotal: Int,
    onQueryChange: (String) -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onClose: () -> Unit,
) {
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        runCatching { focus.requestFocus() }
    }

    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
                .padding(start = 14.dp, end = 4.dp),
        ) {
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                textStyle = TextStyle(
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 15.sp,
                ),
                cursorBrush = SolidColor(MaterialTheme.colorScheme.onSurface),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { onNext() }),
                decorationBox = { innerTextField ->
                    if (query.isEmpty()) {
                        Text(
                            text = "Find in page...",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 15.sp,
                        )
                    }
                    innerTextField()
                },
                modifier = Modifier
                    .weight(1f)
                    .focusRequester(focus),
            )
            if (query.isNotEmpty()) {
                Text(
                    text = "$matchIndex/$matchTotal",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 8.dp),
                )
            }
            IconButton(onClick = onPrevious, enabled = matchTotal > 0) {
                Text("\u2191", fontSize = 18.sp, color = MaterialTheme.colorScheme.onSurface)
            }
            IconButton(onClick = onNext, enabled = matchTotal > 0) {
                Text("\u2193", fontSize = 18.sp, color = MaterialTheme.colorScheme.onSurface)
            }
            IconButton(onClick = onClose) {
                Text("\u00D7", fontSize = 20.sp, color = MaterialTheme.colorScheme.onSurface)
            }
        }
    }
}

@Composable
private fun SuggestionsDropdown(
    items: List<OmniboxSuggestion>,
    onPick: (String) -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        tonalElevation = 4.dp,
        shadowElevation = 4.dp,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            items.forEachIndexed { index, item ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onPick(item.queryOrUrl) }
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                ) {
                    Text(
                        text = item.badge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(end = 10.dp),
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.label,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = item.subLabel,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                if (index < items.lastIndex) {
                    HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.surfaceVariant)
                }
            }
        }
    }
}

/** The smart omnibox with a Home button on the left and Menu button on the right, in one clean row. */
@Composable
private fun BrowserToolbar(
    bar: AddressBarState,
    onTextChange: (String) -> Unit,
    onGo: (String) -> Unit,
    onHome: () -> Unit,
    onOpenMenu: () -> Unit,
    focusBar: Boolean = false,
    isLoading: Boolean = false,
    isIncognito: Boolean = false,
    onRefresh: () -> Unit = {},
    onStop: () -> Unit = {},
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onHome) {
            Text("\u2302", fontSize = 20.sp, color = MaterialTheme.colorScheme.onSurface)
        }
        AddressBar(
            state = bar,
            onTextChange = onTextChange,
            onGo = onGo,
            focusNow = focusBar,
            isLoading = isLoading,
            isIncognito = isIncognito,
            onRefresh = onRefresh,
            onStop = onStop,
            modifier = Modifier.weight(1f),
        )
        IconButton(onClick = onOpenMenu) {
            Text("\u2630", color = MaterialTheme.colorScheme.onSurface)
        }
    }
}
