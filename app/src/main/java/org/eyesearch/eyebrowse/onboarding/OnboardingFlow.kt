/* This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/. */

package org.eyesearch.eyebrowse.onboarding

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.ui.res.painterResource
import org.eyesearch.eyebrowse.R
import org.eyesearch.eyebrowse.core.search.SearchEngines

/**
 * The four pages a person sees once, on the first launch.
 *
 * Every page can be left. Nothing here is a gate: skipping the account, skipping a page, closing the
 * app in the middle, all end with a browser that works.
 */
@Composable
fun OnboardingFlow(
    engineId: String,
    onEngineSelected: (String) -> Unit,
    onFinished: () -> Unit,
) {
    var page by remember { mutableStateOf(0) }

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp).verticalScroll(rememberScrollState()),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.End,
        ) {
            TextButton(onClick = onFinished) { Text("Close") }
        }

        when (page) {
            0 -> EnginePage(engineId, onEngineSelected) { page = 1 }
            1 -> AccountPage { page = 2 }
            2 -> WordsPage(
                picture = R.drawable.ic_onboarding_key_features,
                title = "What this browser does not do",
                body = "No telemetry. No account needed to browse. No Mozilla calls. Your history and " +
                    "bookmarks stay on this phone until you ask them to travel.",
            ) { page = 3 }
            else -> WordsPage(
                picture = R.drawable.onboarding_ctd_default_browser,
                title = "The apps you open every day",
                body = "Your pinned apps sit on the home screen, one tap away. Long press one to change it.",
            ) { onFinished() }
        }

        Row(modifier = Modifier.fillMaxWidth().padding(top = 24.dp)) {
            Button(onClick = onFinished) { Text("Skip") }
        }
        Text(
            text = "${page + 1} of 4",
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(top = 8.dp),
        )
    }
}

@Composable
private fun EnginePage(selectedId: String, onSelect: (String) -> Unit, onContinue: () -> Unit) {
    PagePicture(R.drawable.ic_onboarding_welcome)
    Text(text = "Your search, your choice", style = MaterialTheme.typography.headlineMedium)
    Text(
        text = "DuckDuckGo is chosen for you. Change it here, and it stays changed.",
        style = MaterialTheme.typography.bodyLarge,
        modifier = Modifier.padding(top = 12.dp),
    )
    SearchEngines.ALL.forEach { engine ->
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .selectable(selected = engine.id == selectedId) { onSelect(engine.id) }
                .padding(vertical = 6.dp),
        ) {
            RadioButton(selected = engine.id == selectedId, onClick = { onSelect(engine.id) })
            Text(text = engine.name, modifier = Modifier.padding(start = 8.dp, top = 12.dp))
        }
    }
    Button(onClick = onContinue, modifier = Modifier.padding(top = 20.dp)) { Text("Get started") }
}

@Composable
private fun AccountPage(onContinue: () -> Unit) {
    PagePicture(R.drawable.ic_onboarding_sync)
    Text(text = "Your account, if you want one", style = MaterialTheme.typography.headlineMedium)
    Text(
        text = "An Indo Account carries your bookmarks and history between your phones. Browsing " +
            "works without it, and always will.",
        style = MaterialTheme.typography.bodyLarge,
        modifier = Modifier.padding(top = 12.dp),
    )
    Button(onClick = onContinue, modifier = Modifier.padding(top = 20.dp)) { Text("Sign in") }
    TextButton(onClick = onContinue, modifier = Modifier.padding(top = 8.dp)) { Text("Skip") }
}

@Composable
private fun WordsPage(picture: Int, title: String, body: String, onContinue: () -> Unit) {
    PagePicture(picture)
    Text(text = title, style = MaterialTheme.typography.headlineMedium)
    Text(text = body, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(top = 12.dp))
    Button(onClick = onContinue, modifier = Modifier.padding(top = 20.dp)) { Text("Get started") }
}

/** The picture at the top of a welcome page, sized so the words below it still fit. */
@Composable
private fun PagePicture(id: Int) {
    Image(
        painter = painterResource(id = id),
        contentDescription = null,
        modifier = Modifier.size(140.dp).padding(bottom = 12.dp),
    )
}
