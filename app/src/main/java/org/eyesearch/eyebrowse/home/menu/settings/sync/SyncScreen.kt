package org.eyesearch.eyebrowse.home.menu.settings.sync

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.eyesearch.eyebrowse.home.menu.AppPageChrome

/** Bookmarks between this phone and the account. */
@Composable
fun SyncScreen(signedIn: Boolean, lastResult: String, onSync: () -> Unit) = AppPageChrome(
    title = "Sync",
    body = if (signedIn) {
        "Your bookmarks go to your Indo Account and come back on your other phones."
    } else {
        "Sign in from Profile first. Nothing is sent while you are signed out."
    },
) {
    if (signedIn) {
        Button(onClick = onSync, modifier = Modifier.padding(top = 16.dp)) { Text("Sync now") }
    }
    if (lastResult.isNotBlank()) {
        Text(
            text = lastResult,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(top = 12.dp),
        )
    }
}
