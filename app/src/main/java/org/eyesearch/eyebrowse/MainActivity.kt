package org.eyesearch.eyebrowse

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.remember
import org.eyesearch.eyebrowse.home.browser.BrowserScreen
import org.eyesearch.eyebrowse.home.browser.BrowserViewModel
import org.eyesearch.eyebrowse.home.browser.tabs.TabsRepository
import org.eyesearch.eyebrowse.home.settings.homepage.HomepageScreen
import org.eyesearch.eyebrowse.home.downloads.DownloadsRepository
import org.eyesearch.eyebrowse.home.bookmarks.BookmarksRepository
import org.eyesearch.eyebrowse.home.history.HistoryRepository as HistoryRepo
import org.eyesearch.eyebrowse.home.menu.about.AboutScreen
import org.eyesearch.eyebrowse.home.menu.contact.ContactScreen
import org.eyesearch.eyebrowse.home.menu.data.DataScreen
import org.eyesearch.eyebrowse.home.menu.downloads.MenuDownloadsScreen
import org.eyesearch.eyebrowse.home.menu.favorites.FavoritesScreen
import org.eyesearch.eyebrowse.home.menu.history.MenuHistoryScreen
import org.eyesearch.eyebrowse.home.menu.externals.ExternalsRepository
import org.eyesearch.eyebrowse.home.menu.externals.ExternalsScreen
import org.eyesearch.eyebrowse.home.menu.legal.LegalScreen
import org.eyesearch.eyebrowse.home.menu.privacy.PrivacyScreen
import org.eyesearch.eyebrowse.home.menu.security.SecurityScreen
import org.eyesearch.eyebrowse.home.HomeScreen
import org.eyesearch.eyebrowse.home.menu.MenuDrawer
import org.eyesearch.eyebrowse.home.menu.PageFrame
import kotlinx.coroutines.launch
import org.eyesearch.eyebrowse.home.PinnedAppsRepository
import org.eyesearch.eyebrowse.home.onboarding.OnboardingFlow
import org.eyesearch.eyebrowse.home.onboarding.OnboardingStore
import org.eyesearch.eyebrowse.core.search.SearchEngines
import org.eyesearch.eyebrowse.profile.auth.AuthSessionStore
import org.eyesearch.eyebrowse.profile.ProfileScreen
import org.eyesearch.eyebrowse.profile.auth.HttpIndoAccountClient
import org.eyesearch.eyebrowse.home.settings.SettingsScreen
import org.eyesearch.eyebrowse.home.settings.defaultbrowser.DefaultBrowserScreen
import org.eyesearch.eyebrowse.home.settings.notifications.NotificationsScreen
import org.eyesearch.eyebrowse.home.settings.sync.SyncRepository
import org.eyesearch.eyebrowse.home.settings.sync.SyncScreen
import org.eyesearch.eyebrowse.home.browser.menu.BackActionScreen
import org.eyesearch.eyebrowse.home.browser.menu.BrowserMenuScreen
import org.eyesearch.eyebrowse.home.browser.menu.DesktopSiteActionScreen
import org.eyesearch.eyebrowse.home.browser.menu.FindInPageActionScreen
import org.eyesearch.eyebrowse.home.browser.menu.ForwardActionScreen
import org.eyesearch.eyebrowse.home.browser.menu.RefreshActionScreen
import org.eyesearch.eyebrowse.home.browser.menu.ShareActionScreen
import org.eyesearch.eyebrowse.home.tabs.TabsScreen
import org.eyesearch.eyebrowse.home.settings.language.LanguageScreen
import org.eyesearch.eyebrowse.home.settings.accessibility.AccessibilityScreen
import org.eyesearch.eyebrowse.home.settings.httpsonly.HttpsOnlyScreen
import org.eyesearch.eyebrowse.home.settings.permissions.SitePermissionsScreen
import org.eyesearch.eyebrowse.home.settings.deleteonquit.DeleteOnQuitScreen
import org.eyesearch.eyebrowse.home.settings.tracking.TrackingProtectionScreen
import org.eyesearch.eyebrowse.home.settings.toolbar.ToolbarPosition
import org.eyesearch.eyebrowse.home.settings.toolbar.ToolbarScreen
import org.eyesearch.eyebrowse.home.settings.searchengine.SearchEngineScreen
import org.eyesearch.eyebrowse.home.settings.theme.ThemePreferences
import org.eyesearch.eyebrowse.home.settings.theme.ThemeScreen
import org.eyesearch.eyebrowse.home.settings.searchengine.SearchEngineStore
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import org.eyesearch.eyebrowse.home.history.HistoryRepository

/** One activity, one screen, one browser. */
class MainActivity : ComponentActivity() {

    private fun consumeAuthLink(intent: android.content.Intent?): String? {
        val uri = intent?.data ?: return null
        if (uri.scheme == "http" || uri.scheme == "https") {
            intent.data = null
            return uri.toString()
        }
        if (uri.scheme != "indobrowse" || uri.host != "auth") {
            return null
        }
        val token = uri.fragment
            ?.split("&")
            ?.firstOrNull { it.startsWith("token=") }
            ?.substringAfter("token=")
        if (!token.isNullOrBlank()) {
            AuthSessionStore(applicationContext).token = token
        }
        intent.data = null
        return null
    }

    override fun onDestroy() {
        val store = org.eyesearch.eyebrowse.home.settings.core.SettingsStore(applicationContext)
        if (isFinishing && store.deleteOnQuit) {
            org.eyesearch.eyebrowse.home.history.HistoryRepository(applicationContext).clear()
            org.eyesearch.eyebrowse.home.browser.IncognitoSession.clear(applicationContext)
        }
        super.onDestroy()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        val incomingUrl = consumeAuthLink(intent)
        Startup.clear(applicationContext)
        org.eyesearch.eyebrowse.home.menu.externals.ExternalsRefreshWorker.schedule(applicationContext)
        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, error ->
            Startup.record(applicationContext, error)
            runCatching {
                startActivity(
                    android.content.Intent(applicationContext, ErrorActivity::class.java)
                        .putExtra(ErrorActivity.EXTRA_TEXT, error.stackTraceToString().take(6000))
                        .addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK),
                )
            }
            previous?.uncaughtException(thread, error)
        }

        setContent {
            val themePrefs = remember { ThemePreferences(applicationContext) }
            var mode by remember { mutableStateOf(themePrefs.mode) }
            val dark = when (mode) {
                "dark" -> true
                "light" -> false
                else -> androidx.compose.foundation.isSystemInDarkTheme()
            }
            MaterialTheme(
                colorScheme = if (dark) {
                    org.eyesearch.eyebrowse.branding.Colours.Dark
                } else {
                    org.eyesearch.eyebrowse.branding.Colours.Light
                },
            ) {
                val onboarding = remember { OnboardingStore(applicationContext) }
                val engineStore = remember { SearchEngineStore(applicationContext) }
                var onboarded by remember { mutableStateOf(onboarding.done) }
                var engineId by remember { mutableStateOf(engineStore.engineId) }
                var startUrl by remember { mutableStateOf(incomingUrl) }
                var lastBrowserUrl by remember { mutableStateOf<String?>(null) }
                var openTabSwitcherOnStart by remember { mutableStateOf(false) }
                val scope = androidx.compose.runtime.rememberCoroutineScope()
                val textStore = remember {
                    org.eyesearch.eyebrowse.home.settings.core.SettingsStore(applicationContext)
                }
                var homepageChoice by remember { mutableStateOf(textStore.homepage) }
                val toolbarPrefs = remember { ToolbarPosition(applicationContext) }
                var toolbarAtBottom by remember { mutableStateOf(toolbarPrefs.atBottom) }
                val session = remember { AuthSessionStore(applicationContext) }
                var authTick by remember { mutableIntStateOf(0) }

                Surface {
                    val model = remember {
                        BrowserViewModel(
                            tabs = TabsRepository(applicationContext),
                            history = HistoryRepository(applicationContext),
                            searchTemplate = {
                                SearchEngines.byId(engineStore.engineId).template
                            },
                        )
                    }

                    val isSignedIn = remember(startUrl, authTick) { session.isSignedIn() }

                    val isInternalPage = startUrl != null && (
                        startUrl!!.startsWith("menu/") ||
                            startUrl!!.startsWith("settings") ||
                            startUrl!!.startsWith("browser/") ||
                            startUrl!!.startsWith("tabs") ||
                            startUrl == "profile"
                        )
                    val isBrowserActive = onboarded && startUrl != null && !isInternalPage

                    if (isBrowserActive) {
                        lastBrowserUrl = startUrl
                    }

                    androidx.activity.compose.BackHandler(enabled = isInternalPage) {
                        startUrl = lastBrowserUrl
                    }

                    val pageDrawer = androidx.compose.material3.rememberDrawerState(
                        androidx.compose.material3.DrawerValue.Closed,
                    )

                    androidx.compose.material3.ModalNavigationDrawer(
                        drawerState = pageDrawer,
                        gesturesEnabled = true,
                        drawerContent = {
                            androidx.compose.material3.ModalDrawerSheet {
                                MenuDrawer(
                                    signedIn = isSignedIn,
                                    onSignIn = {
                                        startUrl = HttpIndoAccountClient.ACCOUNT_PAGE_URL
                                        scope.launch { pageDrawer.close() }
                                    },
                                    onManageAccount = {
                                        startUrl = HttpIndoAccountClient.ACCOUNT_MANAGE_URL
                                        scope.launch { pageDrawer.close() }
                                    },
                                    onOpen = { route ->
                                        startUrl = route
                                        scope.launch { pageDrawer.close() }
                                    },
                                )
                            }
                        },
                    ) {
                    // Only show PageFrame top bar on non-browser subpages so BrowserScreen never gets a duplicate header
                    PageFrame(
                        showBar = isInternalPage,
                        onBack = { startUrl = lastBrowserUrl },
                        onMenu = { scope.launch { pageDrawer.open() } },
                    ) {
                    if (!onboarded) {
                        OnboardingFlow(
                            onSetDefault = {
                                runCatching {
                                    startActivity(
                                        android.content.Intent(
                                            android.provider.Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS,
                                        ),
                                    )
                                }
                            },
                            onAddWidget = {
                                runCatching {
                                    val manager = android.appwidget.AppWidgetManager.getInstance(applicationContext)
                                    if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                                        manager.requestPinAppWidget(
                                            android.content.ComponentName(
                                                applicationContext,
                                                org.eyesearch.eyebrowse.home.SearchWidget::class.java,
                                            ),
                                            null,
                                            null,
                                        )
                                    }
                                }
                            },
                            onAllowNotifications = {
                                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
                                    requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 1)
                                }
                            },
                            onSignIn = { startUrl = HttpIndoAccountClient.ACCOUNT_PAGE_URL },
                            onFinished = {
                                if (engineId.isBlank()) {
                                    engineStore.engineId = SearchEngines.DEFAULT.id
                                }
                                onboarding.done = true
                                onboarded = true
                            },
                        )
                    } else if (startUrl == "menu/favorites") {
                        val marks = remember { BookmarksRepository(applicationContext) }
                        var marksVersion by remember { mutableStateOf(0) }
                        FavoritesScreen(
                            items = remember(startUrl, marksVersion) {
                                marks.all().map { "${it.title}\n${it.url}|${it.folder}" }
                            },
                            onAdd = { title, url, folder -> marks.toggle(title, url, folder); marksVersion += 1 },
                            folders = remember(startUrl, marksVersion) { marks.folders() },
                            onOpen = { url -> startUrl = url },
                            onRenameFolder = { old, new ->
                                marks.renameFolder(old, new)
                                marksVersion += 1
                            },
                            onDeleteFolder = { name ->
                                marks.deleteFolder(name)
                                marksVersion += 1
                            },
                            onRemove = { url -> if (marks.isBookmarked(url)) marks.toggle("", url); marksVersion += 1 },
                            onEdit = { oldUrl, title, url ->
                                if (marks.isBookmarked(oldUrl)) marks.toggle("", oldUrl)
                                marks.toggle(title, url)
                                marksVersion += 1
                            },
                        )
                    } else if (startUrl == "menu/history") {
                        MenuHistoryScreen(
                            items = remember(startUrl) {
                                HistoryRepo(applicationContext).all().map { "${it.title}\n${it.url}" }
                            },
                            onOpen = { url -> startUrl = url },
                        )
                    } else if (startUrl == "menu/downloads") {
                        val dlRepo = remember { DownloadsRepository(applicationContext) }
                        MenuDownloadsScreen(
                            items = remember(startUrl) {
                                dlRepo.all().map { "${it.name}\n${it.url}" }
                            },
                            onOpen = { url -> startUrl = url },
                            onOpenFolder = { dlRepo.openSystemDownloads() },
                        )
                    } else if (startUrl == "menu/externals") {
                        val externals = remember { ExternalsRepository(applicationContext) }
                        var refresh by remember { mutableStateOf(0) }
                        ExternalsScreen(
                            items = remember { externals.all() },
                            downloadedAt = { id -> externals.downloadedAt(id) },
                            onDownload = { item ->
                                scope.launch(kotlinx.coroutines.Dispatchers.IO) {
                                    val kept = externals.download(item)
                                    scope.launch(kotlinx.coroutines.Dispatchers.Main) {
                                        android.widget.Toast.makeText(
                                            applicationContext,
                                            if (kept > 0) "$kept hosts blocked" else "That list could not be downloaded",
                                            android.widget.Toast.LENGTH_SHORT,
                                        ).show()
                                        refresh += 1
                                    }
                                }
                            },
                            onOpenHome = { url -> startUrl = url },
                        )
                    } else if (startUrl == "menu/privacy") {
                        PrivacyScreen()
                    } else if (startUrl == "menu/security") {
                        SecurityScreen()
                    } else if (startUrl == "menu/data") {
                        DataScreen(onClearHistory = {
                            HistoryRepo(applicationContext).clear()
                            startUrl = null
                        })
                    } else if (startUrl == "menu/about") {
                        AboutScreen()
                    } else if (startUrl == "menu/contact") {
                        ContactScreen()
                    } else if (startUrl == "menu/legal") {
                        LegalScreen()
                    } else if (startUrl == "settings/homepage") {
                        HomepageScreen(
                            selected = homepageChoice,
                            onSelect = { chosen ->
                                homepageChoice = chosen
                                textStore.homepage = chosen
                            },
                        )
                    } else if (startUrl == "settings/theme") {
                        ThemeScreen(
                            mode = mode,
                            onSelect = { chosen ->
                                mode = chosen
                                themePrefs.mode = chosen
                            },
                        )
                    } else if (startUrl == "settings") {
                        SettingsScreen(onOpen = { route -> startUrl = route })
                    } else if (startUrl == "browser/menu") {
                        BrowserMenuScreen(
                            onReturnToPage = {
                                startUrl = lastBrowserUrl ?: ""
                            },
                        )
                    } else if (startUrl == "browser/menu/back") {
                        BackActionScreen()
                    } else if (startUrl == "browser/menu/forward") {
                        ForwardActionScreen()
                    } else if (startUrl == "browser/menu/refresh") {
                        RefreshActionScreen()
                    } else if (startUrl == "browser/menu/share") {
                        ShareActionScreen()
                    } else if (startUrl == "browser/menu/find") {
                        FindInPageActionScreen()
                    } else if (startUrl == "browser/menu/desktop") {
                        DesktopSiteActionScreen()
                    } else if (startUrl == "tabs" || startUrl == "settings/tabs") {
                        val tabsStore = remember {
                            org.eyesearch.eyebrowse.home.settings.core.SettingsStore(applicationContext)
                        }
                        var keepTabs by remember { mutableStateOf(tabsStore.keepTabs) }
                        TabsScreen(
                            keep = keepTabs,
                            onToggle = { value ->
                                keepTabs = value
                                tabsStore.keepTabs = value
                            },
                        )
                    } else if (startUrl == "settings/language") {
                        LanguageScreen()
                    } else if (startUrl == "settings/accessibility") {
                        AccessibilityScreen()
                    } else if (startUrl == "settings/https-only") {
                        val httpsStore = remember {
                            org.eyesearch.eyebrowse.home.settings.core.SettingsStore(applicationContext)
                        }
                        var httpsOnly by remember { mutableStateOf(httpsStore.httpsOnly) }
                        HttpsOnlyScreen(
                            on = httpsOnly,
                            onToggle = { value ->
                                httpsOnly = value
                                httpsStore.httpsOnly = value
                            },
                        )
                    } else if (startUrl == "settings/permissions") {
                        SitePermissionsScreen(
                            onClear = {
                                org.eyesearch.eyebrowse.home.browser.IncognitoSession
                                    .clear(applicationContext)
                            },
                        )
                    } else if (startUrl == "settings/delete-on-quit") {
                        val quitStore = remember {
                            org.eyesearch.eyebrowse.home.settings.core.SettingsStore(applicationContext)
                        }
                        var deleteOnQuit by remember { mutableStateOf(quitStore.deleteOnQuit) }
                        DeleteOnQuitScreen(
                            on = deleteOnQuit,
                            onToggle = { value ->
                                deleteOnQuit = value
                                quitStore.deleteOnQuit = value
                            },
                        )
                    } else if (startUrl == "settings/tracking") {
                        val settingsStore = remember { org.eyesearch.eyebrowse.home.settings.core.SettingsStore(applicationContext) }
                        var tracking by remember { mutableStateOf(settingsStore.trackingProtection) }
                        TrackingProtectionScreen(
                            on = tracking,
                            onToggle = { value ->
                                tracking = value
                                settingsStore.trackingProtection = value
                            },
                        )
                    } else if (startUrl == "settings/sync") {
                        val sync = remember { SyncRepository(applicationContext) }
                        var result by remember { mutableStateOf("") }
                        SyncScreen(
                            signedIn = isSignedIn,
                            lastResult = result,
                            onSync = {
                                scope.launch(kotlinx.coroutines.Dispatchers.IO) {
                                    val marks = sync.syncBookmarks()
                                    val visits = sync.syncHistory()
                                    scope.launch(kotlinx.coroutines.Dispatchers.Main) {
                                        result = if (marks.note.startsWith("Session") || visits.note.startsWith("Session")) {
                                            "Session ended. Sign in again from Profile."
                                        } else {
                                            "Bookmarks ${marks.sent} sent, ${marks.received} new. " +
                                                "History ${visits.sent} sent, ${visits.received} new."
                                        }
                                    }
                                }
                            },
                        )
                    } else if (startUrl == "settings/notifications") {
                        var allowed by remember(startUrl) {
                            mutableStateOf(
                                androidx.core.content.ContextCompat.checkSelfPermission(
                                    applicationContext,
                                    android.Manifest.permission.POST_NOTIFICATIONS,
                                ) == android.content.pm.PackageManager.PERMISSION_GRANTED,
                            )
                        }
                        NotificationsScreen(
                            allowed = allowed,
                            onToggle = { on ->
                                if (on && android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
                                    requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 1)
                                }
                                allowed = on
                            },
                        )
                    } else if (startUrl == "settings/toolbar") {
                        ToolbarScreen(
                            atBottom = toolbarAtBottom,
                            onSelect = { bottom ->
                                toolbarAtBottom = bottom
                                toolbarPrefs.atBottom = bottom
                            },
                        )
                    } else if (startUrl == "settings/default-browser") {
                        val current = remember(startUrl) {
                            val resolver = packageManager.resolveActivity(
                                android.content.Intent(
                                    android.content.Intent.ACTION_VIEW,
                                    android.net.Uri.parse("https://example.com"),
                                ),
                                0,
                            )
                            resolver?.activityInfo?.packageName == packageName
                        }
                        DefaultBrowserScreen(
                            isDefault = current,
                            onOpenSettings = {
                                runCatching {
                                    startActivity(
                                        android.content.Intent(
                                            android.provider.Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS,
                                        ),
                                    )
                                }
                            },
                        )
                    } else if (startUrl == "settings/search-engine") {
                        val engineStoreSettings = remember { SearchEngineStore(applicationContext) }
                        SearchEngineScreen(
                            selectedId = engineId,
                            onSelect = { id ->
                                engineId = id
                                engineStoreSettings.engineId = id
                            },
                        )
                    } else if (startUrl == "profile") {
                        ProfileScreen(
                            signedIn = isSignedIn,
                            onSignIn = { startUrl = HttpIndoAccountClient.ACCOUNT_PAGE_URL },
                            onManageAccount = { startUrl = HttpIndoAccountClient.ACCOUNT_MANAGE_URL },
                            onSignOut = {
                                session.signOut()
                                authTick += 1
                                startUrl = null
                            },
                        )
                    } else if (startUrl == null) {
                        val homeModel = remember { org.eyesearch.eyebrowse.home.HomeViewModel(applicationContext) }
                        remember(startUrl) { homeModel.reload() }
                        val drawerState = androidx.compose.material3.rememberDrawerState(
                            androidx.compose.material3.DrawerValue.Closed,
                        )

                        androidx.compose.material3.ModalNavigationDrawer(
                            drawerState = drawerState,
                            gesturesEnabled = true,
                            drawerContent = {
                                androidx.compose.material3.ModalDrawerSheet {
                                    MenuDrawer(
                                        signedIn = isSignedIn,
                                        onSignIn = {
                                            startUrl = HttpIndoAccountClient.ACCOUNT_PAGE_URL
                                            scope.launch { drawerState.close() }
                                        },
                                        onManageAccount = {
                                            startUrl = HttpIndoAccountClient.ACCOUNT_MANAGE_URL
                                            scope.launch { drawerState.close() }
                                        },
                                        onOpen = { route ->
                                            startUrl = route
                                            scope.launch { drawerState.close() }
                                        },
                                    )
                                }
                            },
                        ) {
                            HomeScreen(
                                appName = getString(R.string.app_name),
                                tiles = homeModel.tiles,
                                recent = homeModel.recent,
                                tabCount = model.tabIds().size,
                                onOpen = { url ->
                                    openTabSwitcherOnStart = false
                                    startUrl = url.ifBlank { "" }
                                },
                                onOpenTabs = {
                                    openTabSwitcherOnStart = true
                                    startUrl = lastBrowserUrl ?: ""
                                },
                                onLongPress = { tile ->
                                    homeModel.removeTile(tile.url)
                                    startUrl = null
                                },
                                onAdd = { app -> homeModel.addTile(app) },
                                onOpenMenu = { scope.launch { drawerState.open() } },
                                toolbarAtBottom = toolbarAtBottom,
                            )
                        }
                    } else {
                        val browserDrawer = androidx.compose.material3.rememberDrawerState(
                            androidx.compose.material3.DrawerValue.Closed,
                        )
                        androidx.compose.material3.ModalNavigationDrawer(
                            drawerState = browserDrawer,
                            gesturesEnabled = true,
                            drawerContent = {
                                androidx.compose.material3.ModalDrawerSheet {
                                    MenuDrawer(
                                        signedIn = isSignedIn,
                                        onSignIn = {
                                            startUrl = HttpIndoAccountClient.ACCOUNT_PAGE_URL
                                            scope.launch { browserDrawer.close() }
                                        },
                                        onManageAccount = {
                                            startUrl = HttpIndoAccountClient.ACCOUNT_MANAGE_URL
                                            scope.launch { browserDrawer.close() }
                                        },
                                        onOpen = { route ->
                                            startUrl = route
                                            scope.launch { browserDrawer.close() }
                                        },
                                    )
                                }
                            },
                        ) {
                        BrowserScreen(
                            viewModel = model,
                            downloads = remember { DownloadsRepository(applicationContext) },
                            initialUrl = startUrl,
                            initialShowCards = openTabSwitcherOnStart,
                            onCardsShown = { openTabSwitcherOnStart = false },
                            focusBar = startUrl == "" && !openTabSwitcherOnStart,
                            onGoHome = {
                                openTabSwitcherOnStart = false
                                lastBrowserUrl = null
                                startUrl = null
                            },
                            onToggleBookmark = { title, url ->
                                BookmarksRepository(applicationContext).toggle(title, url)
                            },
                            isBookmarked = { url ->
                                BookmarksRepository(applicationContext).isBookmarked(url)
                            },
                            onOpenMenu = { scope.launch { browserDrawer.open() } },
                            toolbarAtBottom = toolbarAtBottom,
                        )
                        }
                    }
                    }
                    }
                }
            }
        }
    }
}
