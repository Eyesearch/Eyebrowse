package org.eyesearch.eyebrowse.home.browser.menu

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.eyesearch.eyebrowse.branding.Colours
import org.eyesearch.eyebrowse.home.menu.AppPageChrome

/**
 * What you can do to the page in front of you.
 *
 * Main keeps these in the browser's own menu; so does this. Each row calls the page directly and
 * says what happened, instead of opening a page that repeats the words back.
 */
@Composable
fun BrowserMenuScreen() = AppPageChrome(
    title = "Page",
    body = if (BrowserCommands.attached) {
        "These act on the page you were reading."
    } else {
        "Open a page first; then these act on it."
    },
) {
    var note by remember { mutableStateOf("") }
    var word by remember { mutableStateOf("") }

    Column {
        Action("Back") { note = if (BrowserCommands.back()) "Went back." else "Nothing to go back to." }
        Action("Forward") {
            note = if (BrowserCommands.forward()) "Went forward." else "Nothing to go forward to."
        }
        Action("Refresh") {
            note = if (BrowserCommands.refresh()) "Loaded again." else "No page to refresh."
        }
        Action("Share") { note = if (BrowserCommands.share()) "Shared." else "No address to share." }
        Action("Desktop site") {
            note = if (BrowserCommands.desktopSite(true)) "Asked for the wide layout." else "No page."
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedTextField(
                value = word,
                onValueChange = { word = it },
                singleLine = true,
                label = { Text("Find in page") },
                modifier = Modifier.weight(1f),
            )
            Button(
                onClick = {
                    note = if (BrowserCommands.find(word)) "Marked on the page." else "No page."
                },
                modifier = Modifier.padding(start = 8.dp),
            ) { Text("Find", color = Colours.Ink) }
        }

        if (note.isNotBlank()) {
            Text(text = note, color = Colours.Ink, modifier = Modifier.padding(top = 12.dp))
        }
    }
}

@Composable
private fun Action(label: String, onClick: () -> Unit) {
    TextButton(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Text(text = label, color = Colours.Ink, modifier = Modifier.fillMaxWidth())
    }
}
