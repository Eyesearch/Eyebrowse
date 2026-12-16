/* This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/. */

package org.eyesearch.eyebrowse.home.menu.externals

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.eyesearch.eyebrowse.home.menu.AppPageChrome

/**
 * Externals: lists written by other people that this browser can obey.
 *
 * Each one says who makes it and what it does. A list is off until a person turns it on, and the
 * app never pretends it wrote one itself.
 */
@Composable
fun ExternalsScreen(
    items: List<ExternalRecord>,
    enabled: Set<String>,
    onToggle: (ExternalRecord) -> Unit,
) = AppPageChrome(
    title = "Externals",
    body = "Lists made by others that this browser can follow. Each one stays off until you turn it on.",
) {
    Column {
        items.forEach { item ->
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = item.name, style = MaterialTheme.typography.titleSmall)
                    Text(text = "${item.kind} · ${item.home}", style = MaterialTheme.typography.bodySmall)
                    Text(text = item.description, style = MaterialTheme.typography.bodySmall)
                }
                Switch(checked = item.id in enabled, onCheckedChange = { onToggle(item) })
            }
        }
    }
}

/** One external list, as it is written in the app's own index file. */
data class ExternalRecord(
    val id: String,
    val name: String,
    val kind: String,
    val url: String,
    val home: String,
    val description: String,
)
