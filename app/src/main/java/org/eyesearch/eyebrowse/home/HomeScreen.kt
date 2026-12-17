package org.eyesearch.eyebrowse.home

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import coil.compose.AsyncImage
import org.eyesearch.eyebrowse.R

/**
 * The home screen: who we are, where to type, the tiles, and where you have been.
 *
 * Everything scrolls in one grid on purpose. A grid inside a column with no height is a crash, and
 * that is what this screen did before it was measured for the first time on a phone.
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
    toolbarAtBottom: Boolean = false,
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

    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
        ) {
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
        }

        if (!toolbarAtBottom) {
            SearchRow(onOpen = onOpen, onOpenMenu = onOpenMenu)
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            modifier = Modifier.fillMaxWidth().weight(1f, fill = false).padding(top = 12.dp),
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
                        val bundled = bundledIcon(tile.icon)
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

            item(span = { GridItemSpan(maxLineSpan) }) {
                Text(
                    text = "Recently visited",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(top = 12.dp),
                )
            }

            if (recent.isEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Text(text = "Nothing visited yet.", modifier = Modifier.padding(bottom = 16.dp))
                }
            } else {
                items(recent.take(5)) { entry ->
                    Text(
                        text = entry,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(vertical = 4.dp),
                    )
                }
            }
        }

        if (toolbarAtBottom) {
            SearchRow(onOpen = onOpen, onOpenMenu = onOpenMenu)
        }
    }
}

/**
 * The logo we ship, by name, without reflection.
 *
 * Reflection on R fields works in a debug build and can quietly fail in a release one, which would
 * leave every tile without its logo. A list of names is boring and cannot do that.
 */
private fun bundledIcon(name: String?): Int? = when (name) {
    "ic_indo_workspace" -> R.drawable.ic_indo_workspace
    "ic_sankalp" -> R.drawable.ic_sankalp
    "ic_zoho" -> R.drawable.ic_zoho
    "ic_irctc" -> R.drawable.ic_irctc
    "ic_digilocker" -> R.drawable.ic_digilocker
    "ic_passport_seva" -> R.drawable.ic_passport_seva
    else -> null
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

    )
}

/** The search bar and its menu button, in one row, in the order the person asked for. */
@Composable
private fun SearchRow(onOpen: (String) -> Unit, onOpenMenu: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            modifier = Modifier.weight(1f).height(48.dp),
            shape = RoundedCornerShape(24.dp),
            tonalElevation = 2.dp,
        ) {
            TextButton(onClick = { onOpen("") }, modifier = Modifier.fillMaxSize()) {
                Text("Search or enter address", color = org.eyesearch.eyebrowse.branding.Colours.Ink)
            }
        }
        IconButton(onClick = onOpenMenu) { Text("\u2630") }
    }
}
