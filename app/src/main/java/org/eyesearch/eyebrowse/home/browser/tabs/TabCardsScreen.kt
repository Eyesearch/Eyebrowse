package org.eyesearch.eyebrowse.home.browser.tabs

import android.graphics.Bitmap
import androidx.annotation.DrawableRes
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Home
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import org.eyesearch.eyebrowse.R
import org.eyesearch.eyebrowse.branding.Colours
import org.eyesearch.eyebrowse.home.browser.BrowserViewModel
import java.net.URI

/**
 * Full-screen scrollable tab switcher with centered top header ("Tabs" + "+"),
 * centered 50%-width Google vector SVG icon-only mode switcher (Normal, Incognito, Groups)
 * with 25% margins on left and right, live search by title/URL, active tab highlight,
 * and individual close (X).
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
    onGoHome: () -> Unit = {},
    onCloseAllIncognito: () -> Unit = {},
    onNewNormal: () -> Unit,
    onNewIncognito: () -> Unit,
) {
    var query by remember { mutableStateOf("") }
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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 12.dp, vertical = 8.dp),
    ) {
        // Row 1: Top header with centered "Tabs" title and "+" icon button on the right
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.align(Alignment.CenterStart),
            ) {
                IconButton(onClick = onGoHome) {
                    Icon(
                        imageVector = Icons.Rounded.Home,
                        contentDescription = "Home",
                        tint = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.size(24.dp),
                    )
                }
            }

            Text(
                text = "Tabs",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.align(Alignment.Center),
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.align(Alignment.CenterEnd),
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = androidx.compose.foundation.BorderStroke(
                        1.5.dp,
                        MaterialTheme.colorScheme.onBackground,
                    ),
                    modifier = Modifier.padding(end = 8.dp),
                ) {
                    IconButton(
                        onClick = {
                            if (selectedMode == 1) onNewIncognito() else onNewNormal()
                        },
                        modifier = Modifier.size(40.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = if (selectedMode == 1) {
                                "New incognito tab"
                            } else {
                                "New tab"
                            },
                            tint = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
            }
        }

        // Row 2: 25% left space, 50% centered Google vector SVG icon-only switcher, 25% right space
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Spacer(modifier = Modifier.weight(0.25f))
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier
                    .weight(0.50f)
                    .height(42.dp),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    SvgModeIconButton(
                        iconRes = R.drawable.ic_tab_normal,
                        contentDescription = "Normal tabs",
                        selected = selectedMode == 0,
                        onClick = { selectedMode = 0 },
                        modifier = Modifier.weight(1f),
                    )
                    SvgModeIconButton(
                        iconRes = R.drawable.ic_tab_incognito,
                        contentDescription = "Incognito tabs",
                        selected = selectedMode == 1,
                        onClick = { selectedMode = 1 },
                        modifier = Modifier.weight(1f),
                    )
                    SvgModeIconButton(
                        iconRes = R.drawable.ic_tab_groups,
                        contentDescription = "Tab groups",
                        selected = selectedMode == 2,
                        onClick = { selectedMode = 2 },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
            Spacer(modifier = Modifier.weight(0.25f))
        }

        TabSearchBox(query = query, onQuery = { query = it })

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.fillMaxWidth().weight(1f),
            contentPadding = PaddingValues(bottom = 16.dp),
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
}

@Composable
private fun SvgModeIconButton(
    @DrawableRes iconRes: Int,
    contentDescription: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val contentTint = if (selected) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }
    Surface(
        shape = RoundedCornerShape(11.dp),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
        border = if (selected) BorderStroke(1.dp, MaterialTheme.colorScheme.primary) else null,
        modifier = modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(11.dp))
            .clickable(onClick = onClick),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.fillMaxSize(),
        ) {
            Icon(
                painter = painterResource(id = iconRes),
                contentDescription = contentDescription,
                tint = contentTint,
                modifier = Modifier.size(20.dp),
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
