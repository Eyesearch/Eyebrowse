package org.eyesearch.eyebrowse.home.menu.settings.data

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.eyesearch.eyebrowse.home.menu.AppPageChrome

/** What is stored, and the button that removes it. */
@Composable
fun DataScreen(onClearHistory: () -> Unit) = AppPageChrome(
    title = "Data",
    body = "History is kept on this phone and nowhere else.",
) {
    Button(onClick = onClearHistory, modifier = Modifier.padding(top = 16.dp)) {
        Text("Clear history")
    }
}
