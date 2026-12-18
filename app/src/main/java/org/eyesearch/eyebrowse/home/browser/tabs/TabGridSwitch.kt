package org.eyesearch.eyebrowse.home.browser.tabs

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable

/** Grid or list, whichever a person can read better today. */
@Composable
fun TabGridSwitch(grid: Boolean, onToggle: (Boolean) -> Unit) {
    TextButton(onClick = { onToggle(!grid) }) {
        Text(
            text = if (grid) "\u2637" else "\u25a6",
            color = MaterialTheme.colorScheme.onBackground,
        )
    }
}
