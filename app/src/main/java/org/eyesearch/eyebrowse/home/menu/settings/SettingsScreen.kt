package org.eyesearch.eyebrowse.home.menu.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import org.eyesearch.eyebrowse.home.menu.AppPageChrome

/**
 * Settings, as one page.
 *
 * The menu holds pages; settings is one of them, and its own pages live inside it. A menu that
 * lists every switch is a menu nobody can read.
 */
@Composable
fun SettingsScreen(onOpen: (String) -> Unit) = AppPageChrome(
    title = "Settings",
    body = "Everything the browser can be told to do differently.",
) {
    Column {
        SETTINGS.forEach { (label, route) ->
            org.eyesearch.eyebrowse.home.menu.ListRow(label = label, onClick = { onOpen(route) })
        }
    }
}

/** The pages inside settings, in the order a person looks for them. */
val SETTINGS = listOf(
    "Default browser" to "settings/default-browser",
    "Toolbar" to "settings/toolbar",
    "Notifications" to "settings/notifications",
    "Sync" to "settings/sync",
    "Language" to "settings/language",
    "Accessibility" to "settings/accessibility",
    "HTTPS only" to "settings/https-only",
    "Site permissions" to "settings/permissions",
    "Delete on quit" to "settings/delete-on-quit",
    "Tracking protection" to "settings/tracking",
    "Privacy" to "settings/privacy",
    "Security" to "settings/security",
    "Data" to "settings/data",
    "Search engine" to "settings/search-engine",
    "Theme" to "settings/theme",
    "Homepage" to "settings/homepage",
)
