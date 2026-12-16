/* This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/. */

package org.eyesearch.eyebrowse.home.browser.tabs

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.TextButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/** The strip at the bottom: back, how many tabs, and a new one. */
@Composable
fun TabsStrip(
    tabCount: Int,
    onBack: () -> Unit,
    onNewTab: () -> Unit,
    onShowTabs: () -> Unit,
    titles: List<String> = emptyList(),
    onBookmark: () -> Unit = {},
    isBookmarked: Boolean = false,
    onCloseTab: (Int) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    var showing by remember { mutableStateOf(false) }

    if (showing) {
        AlertDialog(
            onDismissRequest = { showing = false },
            title = { Text("Tabs") },
            text = {
                androidx.compose.foundation.layout.Column {
                    titles.forEachIndexed { index, title ->
                        androidx.compose.foundation.layout.Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        ) {
                            Text(text = title, modifier = Modifier.weight(1f))
                            TextButton(onClick = {
                                onCloseTab(index)
                                showing = false
                            }) { Text("Close") }
                        }
                    }
                }
            },
            confirmButton = { Button(onClick = { showing = false }) { Text("Done") } },
        )
    }
    Row(modifier = modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp)) {
        Button(onClick = onBack) { Text("Back") }
        Button(onClick = onBookmark, modifier = Modifier.padding(start = 8.dp)) {
            Text(if (isBookmarked) "\u2605" else "\u2606")
        }
        Button(
            onClick = {
                onShowTabs()
                showing = true
            },
            modifier = Modifier.padding(start = 8.dp),
        ) { Text("$tabCount") }
        Button(onClick = onNewTab, modifier = Modifier.padding(start = 8.dp)) { Text("+") }
    }
}
