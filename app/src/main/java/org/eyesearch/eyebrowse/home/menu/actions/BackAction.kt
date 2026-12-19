package org.eyesearch.eyebrowse.home.menu.actions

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

/** Go back one page in this tab. */
@Composable
fun BackActionScreen() = AppPageChrome(
    title = "Back",
    body = "Go back one page in this tab.",
) {
    var note by remember { mutableStateOf("") }
    Button(
        onClick = {
            note = if (BrowserCommands.back()) "Done." else "Nothing to go back to."
        },
        modifier = Modifier.padding(top = 16.dp),
    ) {
        Text("Back", color = Colours.Ink)
    }
    if (note.isNotBlank()) {
        Text(text = note, color = Colours.Ink, modifier = Modifier.padding(top = 8.dp))
    }
}
