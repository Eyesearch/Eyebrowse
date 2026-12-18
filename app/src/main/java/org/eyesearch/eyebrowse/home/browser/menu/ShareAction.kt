package org.eyesearch.eyebrowse.home.browser.menu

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

/** Send the address to another app. */
@Composable
fun ShareActionScreen() = AppPageChrome(
    title = "Share",
    body = "Send the address to another app.",
) {
    var note by remember { mutableStateOf("") }
    Button(
        onClick = {
            note = if (BrowserCommands.share()) "Done." else "No address to share."
        },
        modifier = Modifier.padding(top = 16.dp),
    ) {
        Text("Share", color = Colours.Ink)
    }
    if (note.isNotBlank()) {
        Text(text = note, color = Colours.Ink, modifier = Modifier.padding(top = 8.dp))
    }
}
