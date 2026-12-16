/* This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/. */

package org.eyesearch.eyebrowse.menu

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/** The drawer: a list of pages, each with its own folder and its own screen. */
@Composable
fun MenuDrawer(
    onOpen: (String) -> Unit,
    privateOn: Boolean = false,
    onTogglePrivate: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    LazyColumn(modifier = modifier.fillMaxWidth()) {
        item {
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                TextButton(onClick = onTogglePrivate) {
                    Text(if (privateOn) "Private mode: on" else "Private mode: off")
                }
            }
        }
        items(PAGES) { page ->
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                TextButton(onClick = { onOpen(page.route) }) { Text(page.title) }
            }
        }
    }
}

data class MenuPage(val title: String, val route: String)

val PAGES = listOf(
    MenuPage("Favorites", "menu/favorites"),
    MenuPage("History", "menu/history"),
    MenuPage("Downloads", "menu/downloads"),
    MenuPage("Privacy", "menu/privacy"),
    MenuPage("Security", "menu/security"),
    MenuPage("Data", "menu/data"),
    MenuPage("About", "menu/about"),
    MenuPage("Contact", "menu/contact"),
    MenuPage("Legal", "menu/legal"),
    MenuPage("Profile", "profile"),
    MenuPage("Search engine", "settings"),
    MenuPage("Theme", "settings/theme"),
    MenuPage("Homepage", "settings/homepage"),
    MenuPage("Clear data", "settings/clear-data"),
)
