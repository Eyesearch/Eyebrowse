package org.eyesearch.eyebrowse.home.settings.tabs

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

/** Whether normal tabs come back when the app is opened again. */
@Composable
fun TabsScreen(keep: Boolean, onToggle: (Boolean) -> Unit) = AppPageChrome(
    title = "Tabs",
    body = "Incognito tabs are never kept, whatever this says.",
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = if (keep) "Tabs come back after a restart" else "Tabs close with the app",
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )
        Switch(checked = keep, onCheckedChange = onToggle)
    }
}
