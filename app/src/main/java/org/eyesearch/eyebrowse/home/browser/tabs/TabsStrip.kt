package org.eyesearch.eyebrowse.home.browser.tabs

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.eyesearch.eyebrowse.branding.Colours

/**
 * The strip at the bottom of the browser.
 *
 * The count button opens the tab list, and the list keeps normal tabs and incognito tabs apart,
 * because they are not the same thing and closing one must not close the other.
 */
@Composable
fun TabsStrip(
    tabCount: Int,
    onBack: () -> Unit,
    onNewTab: () -> Unit,
    onShowTabs: () -> Unit,
    normalTitles: List<String> = emptyList(),
    incognitoTitles: List<String> = emptyList(),
    onSelectNormal: (Int) -> Unit = {},
    onCloseNormal: (Int) -> Unit = {},
    onCloseIncognito: (Int) -> Unit = {},
    onNewIncognito: () -> Unit = {},
    onBookmark: () -> Unit = {},
    isBookmarked: Boolean = false,
    modifier: Modifier = Modifier,
) {
    var showing by remember { mutableStateOf(false) }

    if (showing) {
        AlertDialog(
            onDismissRequest = { showing = false },
            title = { Text("Tabs") },
            text = {
                Column {
                    Text(text = "Normal", style = MaterialTheme.typography.titleSmall)
                    if (normalTitles.isEmpty()) {
                        Text(text = "No normal tabs.", style = MaterialTheme.typography.bodySmall)
                    }
                    normalTitles.forEachIndexed { index, title ->
                        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
                            TextButton(
                                onClick = {
                                    onSelectNormal(index)
                                    showing = false
                                },
                                modifier = Modifier.weight(1f),
                            ) { Text(title) }
                            TextButton(onClick = { onCloseNormal(index) }) { Text("Close") }
                        }
                    }

                    Text(
                        text = "Incognito",
                        style = MaterialTheme.typography.titleSmall,
                        modifier = Modifier.padding(top = 12.dp),
                    )
                    if (incognitoTitles.isEmpty()) {
                        Text(text = "No incognito tabs.", style = MaterialTheme.typography.bodySmall)
                    }
                    incognitoTitles.forEachIndexed { index, title ->
                        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
                            Text(text = title, modifier = Modifier.weight(1f))
                            TextButton(onClick = { onCloseIncognito(index) }) { Text("Close") }
                        }
                    }

                    Button(
                        onClick = {
                            onNewIncognito()
                            showing = false
                        },
                        modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                    ) { Text("New incognito tab") }
                }
            },
            confirmButton = { Button(onClick = { showing = false }) { Text("Done") } },
        )
    }

    Row(modifier = modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp)) {
        TextButton(onClick = onBack) { Text("Back", color = Colours.Ink) }
        TextButton(onClick = onBookmark) {
            Text(if (isBookmarked) "\u2605" else "\u2606", color = Colours.Ink)
        }
        TextButton(
            onClick = {
                onShowTabs()
                showing = true
            },
        ) { Text("$tabCount", color = Colours.Ink) }
        TextButton(onClick = onNewTab) { Text("+", color = Colours.Ink) }
    }
}
