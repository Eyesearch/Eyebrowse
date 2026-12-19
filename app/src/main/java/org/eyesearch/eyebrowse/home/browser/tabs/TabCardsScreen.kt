package org.eyesearch.eyebrowse.home.browser.tabs

import android.graphics.Bitmap
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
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
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.eyesearch.eyebrowse.branding.Colours
import org.eyesearch.eyebrowse.home.browser.BrowserViewModel

/**
 * Full-screen scrollable tab switcher with Normal & Incognito groups, live search by title/URL,
 * active tab highlight, individual close (X), and Clear all actions.
 */
@Composable
fun TabCardsScreen(
    normal: List<BrowserViewModel.TabItem>,
    incognito: List<BrowserViewModel.TabItem>,
    activeTabId: String = "",
    previews: Map<String, Bitmap> = emptyMap(),
    onSelect: (String) -> Unit,
    onClose: (String) -> Unit,
    onCloseAllNormal: () -> Unit = {},
    onCloseAllIncognito: () -> Unit = {},
    onNewNormal: () -> Unit,
    onNewIncognito: () -> Unit,
    onDone: () -> Unit,
) {
    var query by remember { mutableStateOf("") }
    var grid by remember { mutableStateOf(true) }

    val trimmed = query.trim()
    val filteredNormal = remember(normal, trimmed) {
        if (trimmed.isEmpty()) normal
        else normal.filter {
            it.title.contains(trimmed, ignoreCase = true) ||
                it.url.contains(trimmed, ignoreCase = true)
        }
    }
    val filteredIncognito = remember(incognito, trimmed) {
        if (trimmed.isEmpty()) incognito
        else incognito.filter {
            it.title.contains(trimmed, ignoreCase = true) ||
                it.url.contains(trimmed, ignoreCase = true)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 12.dp, vertical = 8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TextButton(onClick = onNewNormal) {
                Text(
                    text = "+ Tab",
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Text(
                text = "${normal.size + incognito.size} tabs",
                color = MaterialTheme.colorScheme.onBackground,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.weight(1f).padding(start = 4.dp),
            )
            TabGridSwitch(grid = grid, onToggle = { grid = it })
            TextButton(onClick = onDone) {
                Text(
                    text = "Done",
                    color = MaterialTheme.colorScheme.onBackground,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }

        TabSearchBox(query = query, onQuery = { query = it })

        LazyVerticalGrid(
            columns = GridCells.Fixed(if (grid) 2 else 1),
            modifier = Modifier.fillMaxWidth().weight(1f),
            contentPadding = PaddingValues(bottom = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // Normal Tabs Group Header
            item(span = { GridItemSpan(maxLineSpan) }) {
                TabGroupHeader(
                    title = "Normal (${filteredNormal.size})",
                    onNew = onNewNormal,
                    newLabel = "+ New",
                    onClearAll = if (normal.isNotEmpty()) onCloseAllNormal else null,
                )
            }

            if (filteredNormal.isEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Text(
                        text = if (trimmed.isNotEmpty()) "No matching normal tabs." else "No normal tabs open.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                    )
                }
            } else {
                items(filteredNormal, key = { it.id }) { item ->
                    TabCardItem(
                        item = item,
                        isActive = item.id == activeTabId,
                        incognito = false,
                        preview = previews[item.id],
                        onSelect = { onSelect(item.id) },
                        onClose = { onClose(item.id) },
                    )
                }
            }

            // Incognito Tabs Group Header
            item(span = { GridItemSpan(maxLineSpan) }) {
                TabGroupHeader(
                    title = "Incognito (${filteredIncognito.size})",
                    onNew = onNewIncognito,
                    newLabel = "+ Incognito",
                    onClearAll = if (incognito.isNotEmpty()) onCloseAllIncognito else null,
                    modifier = Modifier.padding(top = 12.dp),
                )
            }

            if (filteredIncognito.isEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Text(
                        text = if (trimmed.isNotEmpty()) "No matching incognito tabs." else "No incognito tabs open.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                    )
                }
            } else {
                items(filteredIncognito, key = { it.id }) { item ->
                    TabCardItem(
                        item = item,
                        isActive = item.id == activeTabId,
                        incognito = true,
                        preview = previews[item.id],
                        onSelect = { onSelect(item.id) },
                        onClose = { onClose(item.id) },
                    )
                }
            }
        }
    }
}

@Composable
private fun TabGroupHeader(
    title: String,
    onNew: () -> Unit,
    newLabel: String,
    onClearAll: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth().padding(top = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.weight(1f),
        )
        if (onClearAll != null) {
            TextButton(onClick = onClearAll) {
                Text(
                    text = "Close all",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.error,
                )
            }
        }
        TextButton(onClick = onNew) {
            Text(
                text = newLabel,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

@Composable
private fun TabCardItem(
    item: BrowserViewModel.TabItem,
    isActive: Boolean,
    incognito: Boolean,
    preview: Bitmap?,
    onSelect: () -> Unit,
    onClose: () -> Unit,
) {
    val headerBg = if (incognito) Colours.Sky else Colours.Green
    val headerText = if (incognito) Colours.SkyInk else Colours.GreenInk
    val borderStroke = if (isActive) {
        BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
    } else {
        BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
    }

    Surface(
        shape = RoundedCornerShape(12.dp),
        border = borderStroke,
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier
            .height(160.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onSelect),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(36.dp)
                    .background(headerBg)
                    .padding(start = 10.dp, end = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = item.title,
                    color = headerText,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                IconButton(
                    onClick = onClose,
                    modifier = Modifier.size(34.dp),
                ) {
                    Text(
                        text = "\u00d7",
                        color = headerText,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
            Box(modifier = Modifier.fillMaxSize()) {
                TabThumbnail(
                    title = item.title,
                    incognito = incognito,
                    preview = preview,
                )
            }
        }
    }
}
