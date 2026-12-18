package org.eyesearch.eyebrowse.home.settings.accessibility

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.eyesearch.eyebrowse.branding.Colours
import org.eyesearch.eyebrowse.home.menu.AppPageChrome

/** Larger text in the app's own buttons and menus. Pages are not affected. */
@Composable
fun AccessibilityScreen(bigText: Boolean, onToggle: (Boolean) -> Unit) = AppPageChrome(
    title = "Accessibility",
    body = "Text in this app's buttons and menus. Pages keep their own size.",
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = if (bigText) "Larger text is on" else "Larger text is off",
            color = Colours.Ink,
            modifier = Modifier.weight(1f),
        )
        Switch(checked = bigText, onCheckedChange = onToggle)
    }
}
