package org.eyesearch.eyebrowse.home.settings.permissions

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.eyesearch.eyebrowse.branding.Colours
import org.eyesearch.eyebrowse.home.menu.AppPageChrome

/**
 * What sites have been allowed to keep, and the button that takes it back.
 *
 * This browser asks for no camera, no microphone and no location, so the only thing a site can hold
 * is its cookies and its storage. Clearing them is the whole page.
 */
@Composable
fun SitePermissionsScreen(onClear: () -> Unit) = AppPageChrome(
    title = "Site permissions",
    body = "Sites may keep cookies and local storage. This browser asks for no camera, " +
        "microphone or location, so nothing else is held.",
) {
    var cleared by remember { mutableStateOf(false) }
    Button(
        onClick = {
            onClear()
            cleared = true
        },
        modifier = Modifier.padding(top = 16.dp),
    ) { Text("Clear cookies and site data", color = Colours.Ink) }
    if (cleared) {
        Text(
            text = "Cleared. Sites will ask again.",
            color = Colours.Ink,
            modifier = Modifier.padding(top = 8.dp),
        )
    }
}
