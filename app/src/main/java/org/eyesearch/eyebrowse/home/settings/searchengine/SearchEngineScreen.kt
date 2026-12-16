/* This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/. */

package org.eyesearch.eyebrowse.home.settings.searchengine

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
import org.eyesearch.eyebrowse.core.search.SearchEngines
import org.eyesearch.eyebrowse.home.menu.AppPageChrome

/** Which engine answers your searches. Changing it here changes it for good. */
@Composable
fun SearchEngineScreen(selectedId: String, onSelect: (String) -> Unit) = AppPageChrome(
    title = "Search engine",
    body = "The one chosen answers every search you type in the address bar.",
) {
    SearchEngines.ALL.forEach { engine ->
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .selectable(selected = engine.id == selectedId) { onSelect(engine.id) }
                .padding(vertical = 4.dp),
        ) {
            RadioButton(selected = engine.id == selectedId, onClick = { onSelect(engine.id) })
            Text(
                text = engine.name,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(start = 8.dp, top = 12.dp),
            )
        }
    }
}
