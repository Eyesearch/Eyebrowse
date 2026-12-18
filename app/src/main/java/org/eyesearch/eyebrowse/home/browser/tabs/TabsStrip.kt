package org.eyesearch.eyebrowse.home.browser.tabs

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * The bottom browser navigation bar with Back, Forward, Share, Tab Counter badge, and New Tab.
 */
@Composable
fun TabsStrip(
    tabCount: Int,
    canGoBack: Boolean = false,
    canGoForward: Boolean = false,
    onBack: () -> Unit,
    onForward: () -> Unit = {},
    onShare: () -> Unit = {},
    onNewTab: () -> Unit,
    onShowTabs: () -> Unit,
    onBookmark: () -> Unit = {},
    isBookmarked: Boolean = false,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        modifier = modifier.fillMaxWidth(),
    ) {
        HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.surfaceVariant)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceEvenly,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .padding(horizontal = 8.dp),
        ) {
            IconButton(
                onClick = onBack,
                enabled = canGoBack,
                modifier = Modifier.alpha(if (canGoBack) 1f else 0.35f),
            ) {
                Text(
                    text = "\u2190",
                    fontSize = 20.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }

            IconButton(
                onClick = onForward,
                enabled = canGoForward,
                modifier = Modifier.alpha(if (canGoForward) 1f else 0.35f),
            ) {
                Text(
                    text = "\u2192",
                    fontSize = 20.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }

            IconButton(onClick = onBookmark) {
                Text(
                    text = if (isBookmarked) "\u2605" else "\u2606",
                    fontSize = 20.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }

            IconButton(onClick = onShare) {
                Text(
                    text = "\u2197",
                    fontSize = 19.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(26.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .border(
                        width = 1.75.dp,
                        color = MaterialTheme.colorScheme.onSurface,
                        shape = RoundedCornerShape(6.dp),
                    )
                    .clickable(onClick = onShowTabs),
            ) {
                Text(
                    text = if (tabCount > 99) "99+" else "$tabCount",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }

            IconButton(onClick = onNewTab) {
                Text(
                    text = "+",
                    fontSize = 22.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }
    }
}
