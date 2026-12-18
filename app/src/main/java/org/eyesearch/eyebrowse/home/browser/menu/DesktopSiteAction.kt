package org.eyesearch.eyebrowse.home.browser.menu

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.eyesearch.eyebrowse.home.menu.AppPageChrome

/** Ask the site for its wide version, and go back to the narrow one. */
@Composable
fun DesktopSiteActionScreen() = AppPageChrome(
    title = "Desktop site",
    body = "Sites show their wide layout, the one a computer sees.",
) {
    var on by remember { mutableStateOf(BrowserCommands.isDesktopSite) }
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = if (on) "Desktop layout on" else "Desktop layout off",
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )
        Switch(
            checked = on,
            onCheckedChange = { value ->
                on = value
                BrowserCommands.desktopSite(value)
            },
        )
    }
}
