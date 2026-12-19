package org.eyesearch.eyebrowse.home.menu.settings.deleteonquit

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.eyesearch.eyebrowse.home.menu.AppPageChrome

/** History, cookies and cache removed when the app is closed. */
@Composable
fun DeleteOnQuitScreen(on: Boolean, onToggle: (Boolean) -> Unit) = AppPageChrome(
    title = "Delete on quit",
    body = "When this is on, closing the app throws away history, cookies and cache.",
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = if (on) "Delete on quit is on" else "Delete on quit is off",
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )
        Switch(checked = on, onCheckedChange = onToggle)
    }
}
