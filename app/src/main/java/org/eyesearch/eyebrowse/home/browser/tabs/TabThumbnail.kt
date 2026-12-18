package org.eyesearch.eyebrowse.home.browser.tabs

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.eyesearch.eyebrowse.branding.Colours

/**
 * The picture on a tab card.
 *
 * A real screenshot of every tab costs memory on a phone with many tabs, so this shows the page's
 * own colour and its name. Honest about what it is: a card, not a photograph.
 */
@Composable
fun TabThumbnail(title: String, incognito: Boolean) {
    Box(
        modifier = Modifier.fillMaxSize().background(
            if (incognito) Colours.RustSoft else Colours.PaperDim,
        ),
        contentAlignment = Alignment.Center,
    ) {
        Text(text = title, color = Colours.Ink, modifier = Modifier.padding(6.dp))
    }
}
