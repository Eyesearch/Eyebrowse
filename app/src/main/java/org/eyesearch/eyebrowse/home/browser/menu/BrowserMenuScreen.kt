package org.eyesearch.eyebrowse.home.browser.menu

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.eyesearch.eyebrowse.branding.Colours
import org.eyesearch.eyebrowse.home.menu.AppPageChrome

/**
 * What you can do to the page in front of you.
 *
 * One row per action, black on paper, and each action lives in its own file so a change to one
 * cannot disturb another.
 */
@Composable
fun BrowserMenuScreen(onOpen: (String) -> Unit) = AppPageChrome(
    title = "Page",
    body = "Things you can do to the page you are reading.",
) {
    Column {
        ACTIONS.forEach { (label, route) ->
            TextButton(
                onClick = { onOpen(route) },
                modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
            ) {
                Text(text = label, color = Colours.Ink, modifier = Modifier.fillMaxWidth())
            }
        }
    }
}

/** The actions, in the order main lists them. */
val ACTIONS = listOf(
    "Back" to "browser/menu/back",
    "Forward" to "browser/menu/forward",
    "Refresh" to "browser/menu/refresh",
    "Share" to "browser/menu/share",
    "Find in page" to "browser/menu/find",
    "Desktop site" to "browser/menu/desktop",
)
