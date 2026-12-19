package org.eyesearch.eyebrowse.home.menu.actions

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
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

/** Look for words on the page you are reading. */
@Composable
fun FindInPageActionScreen() = AppPageChrome(
    title = "Find in page",
    body = "Type a word and the page marks every place it appears.",
) {
    var word by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }

    OutlinedTextField(
        value = word,
        onValueChange = { word = it },
        singleLine = true,
        label = { Text("Word") },
        modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
    )
    Button(
        onClick = {
            note = if (BrowserCommands.find(word)) "Marked on the page." else "No page to search."
        },
        modifier = Modifier.padding(top = 12.dp),
    ) { Text("Find", color = Colours.Ink) }
    if (note.isNotBlank()) {
        Text(text = note, color = Colours.Ink, modifier = Modifier.padding(top = 8.dp))
    }
}
