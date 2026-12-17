package org.eyesearch.eyebrowse.home.settings.notifications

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
import org.eyesearch.eyebrowse.branding.Colours
import org.eyesearch.eyebrowse.home.menu.AppPageChrome

/**
 * Notifications, and nothing else.
 *
 * One switch, because there is one thing to decide. Turning it on asks Android for the permission;
 * turning it off stops this app asking again.
 */
@Composable
fun NotificationsScreen(allowed: Boolean, onToggle: (Boolean) -> Unit) = AppPageChrome(
    title = "Notifications",
    body = "Alerts about blocked trackers and downloads finishing. Nothing else is ever sent.",
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = if (allowed) "Notifications are on" else "Notifications are off",
            color = Colours.Ink,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f),
        )
        Switch(checked = allowed, onCheckedChange = onToggle)
    }
}
