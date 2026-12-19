package org.eyesearch.eyebrowse.home

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import org.eyesearch.eyebrowse.R
import org.eyesearch.eyebrowse.core.storage.HistoryStore
import java.net.URI

/**
 * The home screen: who we are, where to type, the tiles, and clickable recent visits.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(
    appName: String,
    tiles: List<PinnedApp>,
    recent: List<HistoryStore.Visit>,
    tabCount: Int = 1,
    onOpen: (String) -> Unit,
    onOpenTabs: () -> Unit = {},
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
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 20.dp, bottom = 14.dp),
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_mark),
                contentDescription = null,
                modifier = Modifier.size(34.dp).clip(RoundedCornerShape(8.dp)),
            )
            Text(
                text = appName,
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(start = 10.dp),
            )
        }

        if (!toolbarAtBottom) {
            SearchRow(
                tabCount = tabCount,
                onOpen = onOpen,
                onOpenTabs = onOpenTabs,
                onOpenMenu = onOpenMenu,
            )
            Spacer(modifier = Modifier.height(6.dp))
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
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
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
                    Text(
                        text = "Nothing visited yet.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 16.dp),
                    )
                }
            } else {
                items(
                    items = recent.take(5),
                    span = { GridItemSpan(maxLineSpan) },
                ) { visit ->
                    RecentVisitCard(visit = visit, onClick = { onOpen(visit.url) })
                }
            }
        }

        if (toolbarAtBottom) {
            SearchRow(
                tabCount = tabCount,
                onOpen = onOpen,
                onOpenTabs = onOpenTabs,
                onOpenMenu = onOpenMenu,
            )
        }
    }
}

@Composable
private fun RecentVisitCard(visit: HistoryStore.Visit, onClick: () -> Unit) {
    val host = remember(visit.url) {
        runCatching { URI(visit.url).host?.removePrefix("www.") }.getOrNull().orEmpty()
    }
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
        ) {
            AsyncImage(
                model = faviconOf(visit.url),
                contentDescription = null,
                modifier = Modifier.size(22.dp).clip(CircleShape),
            )
            Column(modifier = Modifier.weight(1f).padding(start = 10.dp)) {
                Text(
                    text = visit.title.ifBlank { host.ifBlank { visit.url } },
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (host.isNotBlank()) {
                    Text(
                        text = host,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Text(
                text = "\u2197",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 8.dp),
            )
        }
    }
}

private fun bundledIcon(name: String?): Int? = when (name) {
    "ic_indo_workspace" -> R.drawable.ic_indo_workspace
    "ic_sankalp" -> R.drawable.ic_sankalp
    "ic_zoho" -> R.drawable.ic_zoho
    "ic_irctc" -> R.drawable.ic_irctc
    "ic_digilocker" -> R.drawable.ic_digilocker
    "ic_passport_seva" -> R.drawable.ic_passport_seva
    else -> null
}

private fun faviconOf(url: String): String {
    val host = runCatching { URI(url).host }.getOrNull() ?: return ""
    return "https://$host/favicon.ico"
}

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

@Composable
private fun SearchRow(
    tabCount: Int,
    onOpen: (String) -> Unit,
    onOpenTabs: () -> Unit,
    onOpenMenu: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Surface(
            modifier = Modifier.weight(1f).height(48.dp),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceVariant,
        ) {
            TextButton(onClick = { onOpen("") }, modifier = Modifier.fillMaxSize()) {
                Text(
                    text = "Search or enter address",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                )
            }
        }
        IconButton(onClick = onOpenTabs) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(26.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .border(
                        width = 1.75.dp,
                        color = MaterialTheme.colorScheme.onSurface,
                        shape = RoundedCornerShape(6.dp),
                    ),
            ) {
                Text(
                    text = if (tabCount > 99) "99+" else "$tabCount",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }
        IconButton(onClick = onOpenMenu) {
            Text("\u2630", color = MaterialTheme.colorScheme.onSurface)
        }
    }
}
