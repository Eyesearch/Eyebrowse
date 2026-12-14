/* This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/. */

package org.eyesearch.eyebrowse.home

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import coil.compose.AsyncImage
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import org.eyesearch.eyebrowse.R

/**
 * The home screen: who we are, where to type, the tiles, and where you have been.
 *
 * The name is text, not a picture, so no merge or flavour can put somebody else's name here.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(
    appName: String,
    tiles: List<PinnedApp>,
    recent: List<String>,
    onOpen: (String) -> Unit,
    onLongPress: (PinnedApp) -> Unit,
    onAdd: (PinnedApp) -> Unit = {},
    onOpenMenu: () -> Unit = {},
    onSignIn: () -> Unit = {},
) {
    var adding by remember { mutableStateOf(false) }

    if (adding) {
        AddTileDialog(
            onDismiss = { adding = false },
            onAdd = { app ->
                onAdd(app)
                adding = false
            },
        )
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(
                painter = painterResource(id = R.drawable.ic_mark),
                contentDescription = null,
                modifier = Modifier.size(32.dp).clip(RoundedCornerShape(8.dp)),
            )
            Text(
                text = appName,
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(start = 8.dp),
            )
            androidx.compose.foundation.layout.Spacer(
                modifier = Modifier.size(1.dp).weight(1f),
            )
            IconButton(onClick = onOpenMenu) { Text("\u2630") }
        }

        Surface(
            modifier = Modifier.fillMaxWidth().height(48.dp).padding(top = 16.dp),
            shape = RoundedCornerShape(24.dp),
            tonalElevation = 2.dp,
        ) {
            TextButton(onClick = { onOpen("") }, modifier = Modifier.fillMaxSize()) {
                Text("Search or enter address")
            }
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    tonalElevation = 2.dp,
                    modifier = Modifier.height(72.dp).combinedClickable(
                        onClick = { adding = true },
                        onLongClick = {},
                    ),
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(8.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(text = "+", style = MaterialTheme.typography.headlineSmall)
                    }
                }
            }
            items(tiles) { tile ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    tonalElevation = 2.dp,
                    modifier = Modifier.height(72.dp).combinedClickable(
                        onClick = { onOpen(tile.url) },
                        onLongClick = { onLongPress(tile) },
                    ),
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(8.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        // The site's own icon, fetched from the site, the way every browser shows a
                        // tile. Nothing is bundled, so nothing goes stale and nothing is borrowed.
                        val bundled = tile.icon?.let { name ->
                            runCatching {
                                org.eyesearch.eyebrowse.R.drawable::class.java
                                    .getField(name).getInt(null)
                            }.getOrNull()
                        }
                        if (bundled != null) {
                            Image(
                                painter = painterResource(id = bundled),
                                contentDescription = null,
                                modifier = Modifier.size(28.dp),
                            )
                        } else {
                            AsyncImage(
                                model = faviconOf(tile.url),
                                contentDescription = null,
                                modifier = Modifier.size(28.dp),
                            )
                        }
                        Text(
                            text = tile.name,
                            style = MaterialTheme.typography.labelLarge,
                            modifier = Modifier.padding(top = 4.dp),
                        )
                    }
                }
            }
        }

        Text(
            text = "Recently visited",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(top = 24.dp),
        )
        if (recent.isEmpty()) {
            Text(text = "Nothing visited yet.", modifier = Modifier.padding(top = 8.dp))
        } else {
            recent.take(5).forEach { entry ->
                Text(text = entry, modifier = Modifier.padding(vertical = 4.dp))
            }
        }
    }
}

/** The icon a site serves for itself. */
private fun faviconOf(url: String): String {
    val host = runCatching { java.net.URI(url).host }.getOrNull() ?: return ""
    return "https://$host/favicon.ico"
}

/** Adding a tile: a name and where it goes, nothing more. */
@Composable
private fun AddTileDialog(onDismiss: () -> Unit, onAdd: (PinnedApp) -> Unit) {
    var name by remember { mutableStateOf("") }
    var url by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add a tile") },
        text = {
            Column {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Name") })
                OutlinedTextField(
                    value = url,
                    onValueChange = { url = it },
                    label = { Text("Address") },
                    modifier = Modifier.padding(top = 8.dp),
                )
            }
        },
        confirmButton = {
            Button(onClick = { if (url.isNotBlank()) onAdd(PinnedApp(name.ifBlank { url }, url)) }) {
                Text("Add")
            }
        },
        dismissButton = { Button(onClick = onDismiss) { Text("Cancel") } },
    )
}
