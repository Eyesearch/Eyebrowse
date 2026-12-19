package org.eyesearch.eyebrowse.home.menu.settings.tracking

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

/** Trackers refused, using the lists downloaded in Externals. */
@Composable
fun TrackingProtectionScreen(on: Boolean, onToggle: (Boolean) -> Unit) = AppPageChrome(
    title = "Tracking protection",
    body = "The hosts named by the lists you downloaded in Externals are refused before they load.",
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = if (on) "Protection is on" else "Protection is off",
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )
        Switch(checked = on, onCheckedChange = onToggle)
    }
}
