/* This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/. */

package org.eyesearch.eyebrowse.settings.language

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.eyesearch.eyebrowse.menu.AppPageChrome
import java.util.Locale

/**
 * The language of the interface.
 *
 * Every language the phone itself knows, not a shortlist of ours: the list comes from Android, so it
 * grows when the phone gains languages and it never silently leaves somebody out.
 */
@Composable
fun LanguageScreen(tag: String, onSelect: (String) -> Unit) = AppPageChrome(
    title = "Language",
    body = "The language of the buttons and menus. Pages keep their own language.",
) {
    LazyColumn {
        items(allLanguages()) { (id, label) ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .selectable(selected = tag == id) { onSelect(id) }
                    .padding(vertical = 4.dp),
            ) {
                RadioButton(selected = tag == id, onClick = { onSelect(id) })
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(start = 8.dp, top = 12.dp),
                )
            }
        }
    }
}

/** Every language the device offers, each named in itself, alphabetical. */
fun allLanguages(): List<Pair<String, String>> =
    Locale.getAvailableLocales()
        .mapNotNull { locale ->
            val tag = locale.toLanguageTag()
            val name = locale.getDisplayName(locale)
            if (tag.isBlank() || tag == "und" || name.isBlank()) null else tag to name.replaceFirstChar { it.uppercase() }
        }
        .distinctBy { it.first }
        .sortedBy { it.second }
