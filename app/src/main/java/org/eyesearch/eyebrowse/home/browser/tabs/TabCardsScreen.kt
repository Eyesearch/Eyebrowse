package org.eyesearch.eyebrowse.home.browser.tabs

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.eyesearch.eyebrowse.branding.Colours

/**
 * The tab screen: one card per tab, the way a person expects to see their tabs.
 *
 * A list of names tells you nothing about a page. A card shows its title, closes with an X, and
 * opens with a tap. Normal and incognito sit in their own groups, because they are not the same
 * thing and mixing them is how somebody loses track of which one is private.
 */
@Composable
fun TabCardsScreen(
    normal: List<String>,
    incognito: List<String>,
    onSelectNormal: (Int) -> Unit,
    onSelectIncognito: (Int) -> Unit,
    onCloseNormal: (Int) -> Unit,
    onCloseIncognito: (Int) -> Unit,
    onNewNormal: () -> Unit,
    onNewIncognito: () -> Unit,
    onDone: () -> Unit,
) {
    var query by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf("") }
    var grid by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(true) }

    Column(modifier = Modifier.fillMaxSize().background(Colours.Paper).padding(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TextButton(onClick = onNewNormal) { Text("+", color = Colours.Ink) }
            Text(
                text = "${normal.size + incognito.size} tabs",
                color = Colours.Ink,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.weight(1f).padding(start = 8.dp),
            )
            TabGridSwitch(grid = grid, onToggle = { grid = it })
            TextButton(onClick = onDone) { Text("Done", color = Colours.Ink) }
        }

        TabSearchBox(query = query, onQuery = { query = it })

        Group(
            title = "Normal",
            titles = normal.filter { it.contains(query, ignoreCase = true) },
            grid = grid,
            onSelect = onSelectNormal,
            onClose = onCloseNormal,
        )
        Group(
            title = "Incognito",
            titles = incognito.filter { it.contains(query, ignoreCase = true) },
            grid = grid,
            onSelect = onSelectIncognito,
            onClose = onCloseIncognito,
            onNew = onNewIncognito,
        )
    }
}

@Composable
private fun Group(
    title: String,
    titles: List<String>,
    grid: Boolean = true,
    onSelect: (Int) -> Unit,
    onClose: (Int) -> Unit,
    onNew: (() -> Unit)? = null,
) {
    Text(
        text = title,
        color = Colours.Ink,
        fontWeight = FontWeight.Medium,
        modifier = Modifier.padding(top = 8.dp),
    )
    if (titles.isEmpty()) {
        Text(
            text = if (onNew == null) "No tabs here." else "No incognito tabs.",
            color = Colours.Ink,
            modifier = Modifier.padding(vertical = 4.dp),
        )
    }
    LazyVerticalGrid(
        columns = GridCells.Fixed(if (grid) 2 else 1),
        modifier = Modifier.fillMaxWidth().height(if (titles.isEmpty()) 0.dp else 140.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        itemsIndexed(titles) { index, name ->
            Box(
                modifier = Modifier
                    .height(130.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (title == "Incognito") Colours.RustSoft else Colours.PaperDim)
                    .clickable { onSelect(index) },
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    TabThumbnail(title = name, incognito = title == "Incognito")
                    Row(modifier = Modifier.fillMaxWidth().padding(8.dp)) {
                        Text(
                            text = name,
                            color = Colours.Ink,
                            modifier = Modifier.weight(1f),
                        )
                        TextButton(onClick = { onClose(index) }) { Text("x", color = Colours.Ink) }
                    }
                }
            }
        }
    }
    if (onNew != null) {
        TextButton(onClick = onNew, modifier = Modifier.padding(top = 4.dp)) {
            Text("New incognito tab", color = Colours.Ink)
        }
    }
}
