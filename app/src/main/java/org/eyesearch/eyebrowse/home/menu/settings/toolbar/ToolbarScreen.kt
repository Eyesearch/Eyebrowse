package org.eyesearch.eyebrowse.home.menu.settings.toolbar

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

/** Top or bottom for the search bar and the menu button. */
@Composable
fun ToolbarScreen(atBottom: Boolean, onSelect: (Boolean) -> Unit) = AppPageChrome(
    title = "Toolbar",
    body = "The search bar and the menu button move together, so the choice is one.",
) {
    listOf(false to "At the top", true to "At the bottom").forEach { (bottom, label) ->
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .selectable(selected = atBottom == bottom) { onSelect(bottom) }
                .padding(vertical = 4.dp),
        ) {
            RadioButton(selected = atBottom == bottom, onClick = { onSelect(bottom) })
            Text(
                text = label,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(start = 8.dp, top = 12.dp),
            )
        }
    }
}
