package org.eyesearch.eyebrowse.home.menu.settings.defaultbrowser

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.eyesearch.eyebrowse.home.menu.AppPageChrome

/**
 * Making this app the one that opens links.
 *
 * Android does not let an app set itself, so this page says what it does and opens the phone's own
 * screen, where the choice belongs to the person.
 */
@Composable
fun DefaultBrowserScreen(isDefault: Boolean, onOpenSettings: () -> Unit) = AppPageChrome(
    title = "Default browser",
    body = if (isDefault) {
        "Eyebrowse opens links on this phone. You can change that on the phone's own screen."
    } else {
        "Links open in another app today. Android asks you to choose, so this opens that screen."
    },
) {
    Button(onClick = onOpenSettings, modifier = Modifier.padding(top = 16.dp)) {
        Text("Set as default browser")
    }
}
