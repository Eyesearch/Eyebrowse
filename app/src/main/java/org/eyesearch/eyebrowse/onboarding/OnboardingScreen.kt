/* This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/. */

package org.eyesearch.eyebrowse.onboarding

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.eyesearch.eyebrowse.core.search.SearchEngines

/**
 * Page one of four, first launch only: which engine answers your searches.
 *
 * The choice is written the moment it is made, so closing the app on this page does not lose it.
 */
@Composable
fun OnboardingScreen(
    title: String,
    body: String,
    selectedId: String,
    onSelect: (String) -> Unit,
    onContinue: () -> Unit,
    onSkip: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp).verticalScroll(rememberScrollState()),
    ) {
        Text(text = title, style = MaterialTheme.typography.headlineMedium)
        Text(text = body, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(top = 12.dp))

        SearchEngines.ALL.forEach { engine ->
            androidx.compose.foundation.layout.Row(
                modifier = Modifier
                    .fillMaxSize()
                    .selectable(selected = engine.id == selectedId) { onSelect(engine.id) }
                    .padding(vertical = 8.dp),
            ) {
                RadioButton(selected = engine.id == selectedId, onClick = { onSelect(engine.id) })
                Text(text = engine.name, modifier = Modifier.padding(start = 8.dp, top = 12.dp))
            }
        }

        Button(onClick = onContinue, modifier = Modifier.padding(top = 24.dp)) {
            Text("Get started")
        }
        TextButton(onClick = onSkip, modifier = Modifier.padding(top = 8.dp)) {
            Text("Skip")
        }
    }
}
