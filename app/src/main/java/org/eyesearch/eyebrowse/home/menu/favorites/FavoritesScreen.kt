package org.eyesearch.eyebrowse.home.menu.favorites

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.eyesearch.eyebrowse.branding.Colours

/**
 * The pages you saved, and the two things main lets you do here: add one by hand, and remove one.
 *
 * The star in the browser saves the page you are reading; this is for the page you are not.
 */
@Composable
fun FavoritesScreen(
    items: List<String>,
    onAdd: (String, String) -> Unit = { _, _ -> },
    onRemove: (String) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    var adding by remember { mutableStateOf(false) }

    if (adding) {
        AddBookmarkDialog(
            onDismiss = { adding = false },
            onAdd = { title, url ->
                onAdd(title, url)
                adding = false
            },
        )
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = "Favorites",
            style = MaterialTheme.typography.headlineSmall,
            color = Colours.Ink,
            modifier = Modifier.padding(16.dp),
        )
        Button(onClick = { adding = true }, modifier = Modifier.padding(horizontal = 16.dp)) {
            Text("Add bookmark", color = Colours.Ink)
        }
        if (items.isEmpty()) {
            Text(
                text = "Nothing saved yet. Tap the star while a page is open, or add one here.",
                color = Colours.Ink,
                modifier = Modifier.padding(16.dp),
            )
        }
        LazyColumn {
            items(items) { entry ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
                ) {
                    Text(
                        text = entry,
                        color = Colours.Ink,
                        modifier = Modifier.weight(1f),
                    )
                    TextButton(onClick = { onRemove(entry.substringAfter('\n')) }) {
                        Text("Remove", color = Colours.Ink)
                    }
                }
            }
        }
    }
}

@Composable
private fun AddBookmarkDialog(onDismiss: () -> Unit, onAdd: (String, String) -> Unit) {
    var title by remember { mutableStateOf("") }
    var url by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add bookmark") },
        text = {
            Column {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Name") },
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = url,
                    onValueChange = { url = it },
                    label = { Text("Address") },
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                )
            }
        },
        confirmButton = {
            Button(onClick = { if (url.isNotBlank()) onAdd(title, url) }) {
                Text("Save", color = Colours.Ink)
            }
        },
        dismissButton = { Button(onClick = onDismiss) { Text("Cancel", color = Colours.Ink) } },
    )
}
