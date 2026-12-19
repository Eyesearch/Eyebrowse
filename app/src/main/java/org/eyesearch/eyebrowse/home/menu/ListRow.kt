package org.eyesearch.eyebrowse.home.menu

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import org.eyesearch.eyebrowse.branding.Colours

/**
 * One row of a list, the same height and the same rhythm everywhere.
 *
 * Uses MaterialTheme colorScheme so light and dark modes both stay legible.
 */
@Composable
fun ListRow(
    label: String,
    onClick: (() -> Unit)? = null,
    detail: String? = null,
    showDivider: Boolean = true,
    icon: ImageVector? = null,
) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Colours.Ink,
                    modifier = Modifier.padding(end = 16.dp),
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(text = label, color = MaterialTheme.colorScheme.onSurface)
                if (detail != null) {
                    Text(text = detail, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            if (onClick != null) {
                Text(text = "\u203a", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        if (showDivider) {
            HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
        }
    }
}
