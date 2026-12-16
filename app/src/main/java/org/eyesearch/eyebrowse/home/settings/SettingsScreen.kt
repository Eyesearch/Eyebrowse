/* This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/. */

package org.eyesearch.eyebrowse.home.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.eyesearch.eyebrowse.home.menu.AppPageChrome

/**
 * Settings, as one page.
 *
 * The menu holds pages; settings is one of them, and its own pages live inside it. A menu that
 * lists every switch is a menu nobody can read.
 */
@Composable
fun SettingsScreen(onOpen: (String) -> Unit) = AppPageChrome(
    title = "Settings",
    body = "Everything the browser can be told to do differently.",
) {
    Column {
        SETTINGS.forEach { (label, route) ->
            TextButton(
                onClick = { onOpen(route) },
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
            ) {
                Text(text = label, modifier = Modifier.fillMaxWidth())
            }
        }
    }
}

/** The pages inside settings, in the order a person looks for them. */
val SETTINGS = listOf(
    "Search engine" to "settings/search-engine",
    "Theme" to "settings/theme",
    "Homepage" to "settings/homepage",
)
