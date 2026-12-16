/* This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/. */

package org.eyesearch.eyebrowse.home.settings.homepage

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.eyesearch.eyebrowse.home.menu.AppPageChrome

/** What opens when the browser starts. */
@Composable
fun HomepageScreen(selected: String, onSelect: (String) -> Unit) = AppPageChrome(
    title = "Homepage",
    body = "The page a new tab opens.",
) {
    HOMEPAGES.forEach { (id, label) ->
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .selectable(selected = selected == id) { onSelect(id) }
                .padding(vertical = 4.dp),
        ) {
            RadioButton(selected = selected == id, onClick = { onSelect(id) })
            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(start = 8.dp, top = 12.dp),
            )
        }
    }
}

/** Two honest choices: a blank start, or the search engine's page. */
val HOMEPAGES = listOf(
    "blank" to "Blank",
    "engine" to "Search engine",
)
