package org.eyesearch.eyebrowse.home.menu.externals

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.eyesearch.eyebrowse.branding.Colours
import org.eyesearch.eyebrowse.home.menu.AppPageChrome

/**
 * Externals: lists written by other people that this browser can obey.
 *
 * There is a Download button and not a switch, because a switch that turns on nothing is a lie. Once
 * the list is on the phone, this browser refuses the hosts it names.
 */
@Composable
fun ExternalsScreen(
    items: List<ExternalRecord>,
    downloadedAt: (String) -> Long,
    onDownload: (ExternalRecord) -> Unit,
    onOpenHome: (String) -> Unit,
) = AppPageChrome(
    title = "Externals",
    body = "Lists made by others that this browser follows once you download them.",
) {
    Column {
        items.forEach { item ->
            val at = downloadedAt(item.id)
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.name,
                        style = MaterialTheme.typography.titleSmall,
                        color = Colours.Ink,
                    )
                    Text(
                        text = "${item.kind} · ${item.home}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Colours.Ink,
                    )
                    Text(
                        text = item.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = Colours.Ink,
                    )
                    Text(
                        text = if (at == 0L) "Not downloaded" else "Downloaded",
                        style = MaterialTheme.typography.labelSmall,
                        color = Colours.Rust,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }
                Button(onClick = { onDownload(item) }) {
                    Text(if (at == 0L) "Download" else "Update")
                }
            }
        }
    }
}

/** One external list, as it is written in the app's own index file. */
data class ExternalRecord(
    val id: String,
    val name: String,
    val kind: String,
    val url: String,
    val home: String,
    val description: String,
)
