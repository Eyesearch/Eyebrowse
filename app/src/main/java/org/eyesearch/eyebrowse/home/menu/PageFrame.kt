package org.eyesearch.eyebrowse.home.menu

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

/**
 * The two buttons every page needs: back, and the menu.
 *
 * Before this a page had no visible way out. The back key worked and nothing on the screen said so,
 * which is the kind of thing a person reads as a broken app.
 */
@Composable
fun PageFrame(
    showBar: Boolean,
    onBack: () -> Unit,
    onMenu: () -> Unit,
    content: @Composable () -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        if (showBar) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onBack) { Text("\u2190") }
                // the menu stays on the right, where it is on home and in the browser
                androidx.compose.foundation.layout.Spacer(
                    modifier = Modifier.weight(1f),
                )
                IconButton(onClick = onMenu) { Text("\u2630") }
            }
        }
        content()
    }
}
