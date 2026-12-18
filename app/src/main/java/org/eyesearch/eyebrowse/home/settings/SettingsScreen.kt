package org.eyesearch.eyebrowse.home.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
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
            TextButton(
                onClick = { onOpen(route) },
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
            ) {
                Text(
                    text = label,
                    color = org.eyesearch.eyebrowse.branding.Colours.Ink,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

/** The pages inside settings, in the order a person looks for them. */
val SETTINGS = listOf(
    "Default browser" to "settings/default-browser",
    "Toolbar" to "settings/toolbar",
    "Notifications" to "settings/notifications",
    "Sync" to "settings/sync",
    "Tabs" to "settings/tabs",
    "Language" to "settings/language",
    "Accessibility" to "settings/accessibility",
    "HTTPS only" to "settings/https-only",
    "Site permissions" to "settings/permissions",
    "Delete on quit" to "settings/delete-on-quit",
    "Tracking protection" to "settings/tracking",
    "Search engine" to "settings/search-engine",
    "Theme" to "settings/theme",
    "Homepage" to "settings/homepage",
)
