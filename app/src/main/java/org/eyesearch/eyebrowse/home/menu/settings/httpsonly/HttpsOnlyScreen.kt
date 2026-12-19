package org.eyesearch.eyebrowse.home.menu.settings.httpsonly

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

/** Every address is asked for over HTTPS first. */
@Composable
fun HttpsOnlyScreen(on: Boolean, onToggle: (Boolean) -> Unit) = AppPageChrome(
    title = "HTTPS only",
    body = "An address typed as http is opened as https instead.",
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = if (on) "HTTPS only is on" else "HTTPS only is off",
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )
        Switch(checked = on, onCheckedChange = onToggle)
    }
}
