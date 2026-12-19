package org.eyesearch.eyebrowse.home.menu

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * The menu as a popup, not as a wall.
 *
 * A sheet that runs from the very top to the very bottom of the screen reads as a second screen.
 * This one hugs its rows, keeps a gap above and below, and is rounded on the right, so it looks like
 * something that opened over the page rather than something the page turned into.
 */
@Composable
fun MenuPopup(content: @Composable () -> Unit) {
    Box(
        modifier = Modifier.fillMaxHeight().padding(vertical = 28.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        Surface(
            shape = RoundedCornerShape(topEnd = 22.dp, bottomEnd = 22.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 3.dp,
            modifier = Modifier.width(300.dp),
        ) {
            content()
        }
    }
}
