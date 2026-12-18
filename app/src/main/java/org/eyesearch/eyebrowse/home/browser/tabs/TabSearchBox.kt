package org.eyesearch.eyebrowse.home.browser.tabs

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.eyesearch.eyebrowse.branding.Colours

/** Narrow the tab list by name, for when there are more tabs than fit on a screen. */
@Composable
fun TabSearchBox(query: String, onQuery: (String) -> Unit) {
    OutlinedTextField(
        value = query,
        onValueChange = onQuery,
        singleLine = true,
        placeholder = { Text("Search your tabs", color = Colours.Ink) },
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
    )
}
