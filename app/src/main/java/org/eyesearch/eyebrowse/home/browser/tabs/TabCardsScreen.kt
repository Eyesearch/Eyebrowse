package org.eyesearch.eyebrowse.home.browser.tabs

import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import org.eyesearch.eyebrowse.branding.Colours

/**
 * The tab switcher grid with live WebView page previews for Normal and Incognito tabs.
 */
@Composable
fun TabCardsScreen(
    normal: List<Pair<String, String>>,
    incognito: List<Pair<String, String>>,
    previews: Map<String, Bitmap> = emptyMap(),
    onSelect: (String) -> Unit,
    onClose: (String) -> Unit,
    onNewNormal: () -> Unit,
    onNewIncognito: () -> Unit,
    onDone: () -> Unit,
) {
    var query by remember { mutableStateOf("") }
    var grid by remember { mutableStateOf(true) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TextButton(onClick = onNewNormal) {
                Text("+", color = MaterialTheme.colorScheme.onBackground)
            }
            Text(
                text = "${normal.size + incognito.size} tabs",
                color = MaterialTheme.colorScheme.onBackground,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.weight(1f).padding(start = 8.dp),
            )
            TabGridSwitch(grid = grid, onToggle = { grid = it })
            TextButton(onClick = onDone) {
                Text("Done", color = MaterialTheme.colorScheme.onBackground)
            }
        }

        TabSearchBox(query = query, onQuery = { query = it })

        Group(
            title = "Normal",
            titles = normal.filter { it.second.contains(query, ignoreCase = true) },
            previews = previews,
            grid = grid,
            incognito = false,
            onSelect = onSelect,
            onClose = onClose,
        )
        Group(
            title = "Incognito",
            titles = incognito.filter { it.second.contains(query, ignoreCase = true) },
            previews = previews,
            grid = grid,
            incognito = true,
            onSelect = onSelect,
            onClose = onClose,
            onNew = onNewIncognito,
        )
    }
}

@Composable
private fun Group(
    title: String,
    titles: List<Pair<String, String>>,
    previews: Map<String, Bitmap>,
    grid: Boolean = true,
    incognito: Boolean = false,
    onSelect: (String) -> Unit,
    onClose: (String) -> Unit,
    onNew: (() -> Unit)? = null,
) {
    Text(
        text = title,
        color = MaterialTheme.colorScheme.onBackground,
        fontWeight = FontWeight.Medium,
        modifier = Modifier.padding(top = 8.dp),
    )
    if (titles.isEmpty()) {
        Text(
            text = if (onNew == null) "No tabs here." else "No incognito tabs.",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(vertical = 4.dp),
        )
    }
    LazyVerticalGrid(
        columns = GridCells.Fixed(if (grid) 2 else 1),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(max = 280.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        itemsIndexed(titles) { _, item ->
            val headerBg = if (incognito) Colours.Sky else Colours.Green
            val headerText = if (incognito) Colours.SkyInk else Colours.GreenInk
            Box(
                modifier = Modifier
                    .height(150.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .clickable { onSelect(item.first) },
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(headerBg)
                            .padding(start = 10.dp, end = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = item.second,
                            color = headerText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        TextButton(onClick = { onClose(item.first) }) {
                            Text("\u00d7", color = headerText)
                        }
                    }
                    TabThumbnail(
                        title = item.second,
                        incognito = incognito,
                        preview = previews[item.first],
                    )
                }
            }
        }
    }
    if (onNew != null) {
        TextButton(onClick = onNew, modifier = Modifier.padding(top = 4.dp)) {
            Text("New incognito tab", color = MaterialTheme.colorScheme.onBackground)
        }
    }
}
