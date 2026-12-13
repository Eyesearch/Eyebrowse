/* This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/. */

package org.eyesearch.eyebrowse.settings.cleardata

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.eyesearch.eyebrowse.menu.AppPageChrome

/** Clearing history, and saying plainly what it does and does not touch. */
@Composable
fun ClearDataScreen(onClearHistory: () -> Unit) = AppPageChrome(
    title = "Clear data",
    body = "History is kept on this phone. Clearing it removes every visit and nothing else: " +
        "bookmarks stay, and so does the page you are on.",
) {
    Button(onClick = onClearHistory, modifier = Modifier.padding(top = 16.dp)) {
        Text("Clear history")
    }
}
