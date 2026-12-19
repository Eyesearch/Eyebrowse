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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.eyesearch.eyebrowse.branding.Colours
import org.eyesearch.eyebrowse.home.browser.BrowserViewModel
import java.net.URI

/**
 * Full-screen scrollable tab switcher with icon mode tabs (Normal, Incognito, Groups),
 * live search by title/URL, active tab highlight, individual close (X), Close all, and
 * a large context-aware (+) button at the bottom.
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
    val initialMode = remember(activeTabId, incognito) {
        if (incognito.any { it.id == activeTabId }) 1 else 0
    }
    var selectedMode by remember { mutableIntStateOf(initialMode) } // 0 = Normal, 1 = Incognito, 2 = Groups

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

    val groupedByHost = remember(filteredNormal, filteredIncognito) {
        val allFiltered = filteredNormal.map { it to false } + filteredIncognito.map { it to true }
        allFiltered.groupBy { (item, _) ->
            runCatching { URI(item.url).host?.removePrefix("www.") }.getOrNull()
                ?.takeIf { it.isNotBlank() }
                ?: "Other tabs"
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 8.dp),
        ) {
            // Top bar: icon-based mode selector (Normal / Incognito / Groups), Grid switch, Done
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                ModeTabChip(
                    icon = Icons.Outlined.Public,
                    contentDescription = "Normal tabs",
                    count = normal.size,
                    selected = selectedMode == 0,
                    onClick = { selectedMode = 0 },
                )
                ModeTabChip(
                    icon = Icons.Outlined.VisibilityOff,
                    contentDescription = "Incognito tabs",
                    count = incognito.size,
                    selected = selectedMode == 1,
                    onClick = { selectedMode = 1 },
                )
                ModeTabChip(
                    icon = Icons.Outlined.Folder,
                    contentDescription = "Tab groups",
                    count = groupedByHost.size,
                    selected = selectedMode == 2,
                    onClick = { selectedMode = 2 },
                )
                Spacer(modifier = Modifier.weight(1f))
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
                contentPadding = PaddingValues(bottom = 92.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                when (selectedMode) {
                    0 -> {
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            TabGroupHeader(
                                title = "Normal (${filteredNormal.size})",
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
                    }

                    1 -> {
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            TabGroupHeader(
                                title = "Incognito (${filteredIncognito.size})",
                                onClearAll = if (incognito.isNotEmpty()) onCloseAllIncognito else null,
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

                    else -> {
                        if (groupedByHost.isEmpty()) {
                            item(span = { GridItemSpan(maxLineSpan) }) {
                                Text(
                                    text = "No tab groups available.",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.padding(vertical = 12.dp, horizontal = 4.dp),
                                )
                            }
                        } else {
                            groupedByHost.forEach { (groupName, entries) ->
                                item(span = { GridItemSpan(maxLineSpan) }) {
                                    TabGroupHeader(
                                        title = "$groupName (${entries.size})",
                                        onClearAll = null,
                                    )
                                }
                                items(entries, key = { it.first.id }) { (item, isIncog) ->
                                    TabCardItem(
                                        item = item,
                                        isActive = item.id == activeTabId,
                                        incognito = isIncog,
                                        preview = previews[item.id],
                                        onSelect = { onSelect(item.id) },
                                        onClose = { onClose(item.id) },
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Large context-aware (+) button: opens Incognito tab in Incognito mode, Normal tab otherwise
        FloatingActionButton(
            onClick = {
                if (selectedMode == 1) onNewIncognito() else onNewNormal()
            },
            shape = CircleShape,
            containerColor = if (selectedMode == 1) Colours.Sky else Colours.Green,
            contentColor = if (selectedMode == 1) Colours.SkyInk else Colours.GreenInk,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp)
                .size(62.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = if (selectedMode == 1) "New incognito tab" else "New tab",
                modifier = Modifier.size(32.dp),
            )
        }
    }
}

@Composable
private fun ModeTabChip(
    icon: ImageVector,
    contentDescription: String,
    count: Int,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
        border = if (selected) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null,
        modifier = Modifier
            .height(38.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 10.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = "$count",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun TabGroupHeader(
    title: String,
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
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close tab",
                        tint = headerText,
                        modifier = Modifier.size(16.dp),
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
