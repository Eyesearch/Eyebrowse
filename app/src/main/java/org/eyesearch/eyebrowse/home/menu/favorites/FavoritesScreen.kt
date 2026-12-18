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
    onAdd: (String, String, String) -> Unit = { _, _, _ -> },
    folders: List<String> = emptyList(),
    onRemove: (String) -> Unit = {},
    onEdit: (String, String, String) -> Unit = { _, _, _ -> },
    onOpen: (String) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    var adding by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<Pair<String, String>?>(null) }
    var query by remember { mutableStateOf("") }

    if (adding) {
        AddBookmarkDialog(
            onDismiss = { adding = false },
            folders = folders,
            onAdd = { title, url, folder ->
                onAdd(title, url, folder)
                adding = false
            },
        )
    }

    editing?.let { (title, url) ->
        AddBookmarkDialog(
            startTitle = title,
            startUrl = url,
            onDismiss = { editing = null },
            folders = folders,
            onAdd = { newTitle, newUrl, _ ->
                onEdit(url, newTitle, newUrl)
                editing = null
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
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            singleLine = true,
            placeholder = { Text("Search bookmarks", color = Colours.Ink) },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
        )
        if (items.isEmpty()) {
            Text(
                text = "Nothing saved yet. Tap the star while a page is open, or add one here.",
                color = Colours.Ink,
                modifier = Modifier.padding(16.dp),
            )
        }
        LazyColumn {
            val shown = items.filter { it.contains(query, ignoreCase = true) }
            val groups = shown.groupBy { entry ->
                entry.substringAfter('|', "Bookmarks").substringBefore('\n')
            }
            groups.forEach { (folder, entries) ->
                item {
                    Text(
                        text = folder,
                        style = MaterialTheme.typography.titleSmall,
                        color = Colours.Ink,
                        modifier = Modifier.padding(start = 16.dp, top = 12.dp),
                    )
                }
                items(entries) { entry ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
                ) {
                    // a saved page you cannot open is a note, not a bookmark
                    TextButton(
                        onClick = { onOpen(entry.substringAfter('\n').substringBefore('|')) },
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(text = entry.substringBefore('\n'), color = Colours.Ink)
                    }
                    TextButton(onClick = {
                        editing = entry.substringBefore('\n') to entry.substringAfter('\n')
                    }) { Text("Edit", color = Colours.Ink) }
                    TextButton(onClick = { onRemove(entry.substringAfter('\n').substringBefore('|')) }) {
                        Text("Remove", color = Colours.Ink)
                    }
                }
                }
            }
        }
    }
}

@Composable
private fun AddBookmarkDialog(
    startTitle: String = "",
    startUrl: String = "",
    folders: List<String> = emptyList(),
    onDismiss: () -> Unit,
    onAdd: (String, String, String) -> Unit,
) {
    var title by remember { mutableStateOf(startTitle) }
    var url by remember { mutableStateOf(startUrl) }
    var folder by remember { mutableStateOf(folders.firstOrNull() ?: "Bookmarks") }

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
                OutlinedTextField(
                    value = folder,
                    onValueChange = { folder = it },
                    label = { Text("Folder") },
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                )
            }
        },
        confirmButton = {
            Button(onClick = { if (url.isNotBlank()) onAdd(title, url, folder) }) {
                Text("Save", color = Colours.Ink)
            }
        },
        dismissButton = { Button(onClick = onDismiss) { Text("Cancel", color = Colours.Ink) } },
    )
}
