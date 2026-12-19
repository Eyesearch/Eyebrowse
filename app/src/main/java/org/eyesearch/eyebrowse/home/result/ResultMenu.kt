package org.eyesearch.eyebrowse.home.result

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import org.eyesearch.eyebrowse.branding.Colours

/**
 * The menu you get while a page is open.
 *
 * It floats, with a gap above and below, and holds only what can act on the page: five round
 * buttons for the gestures, then the rows that are places. Nothing from home appears here.
 */
@Composable
fun ResultMenu(
    canGoBack: Boolean,
    canGoForward: Boolean,
    desktopSite: Boolean,
    tabCount: Int,
    onBack: () -> Unit,
    onForward: () -> Unit,
    onRefresh: () -> Unit,
    onShare: () -> Unit,
    onFind: () -> Unit,
    onDesktopSite: (Boolean) -> Unit,
    onTabs: () -> Unit,
    onAddToHome: () -> Unit,
    onDismiss: () -> Unit,
) {
    Box(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Colours.Ink.copy(alpha = 0.28f))
                .clickable(onClick = onDismiss),
        )
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = Colours.Paper,
            shadowElevation = 12.dp,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = 12.dp, top = 56.dp)
                .width(296.dp),
        ) {
            Column(modifier = Modifier.padding(vertical = 8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Knob(Icons.Rounded.ArrowBack, "Back", canGoBack, onBack)
                    Knob(Icons.Rounded.ArrowForward, "Forward", canGoForward, onForward)
                    Knob(Icons.Rounded.Refresh, "Refresh", true, onRefresh)
                    Knob(Icons.Rounded.Share, "Share", true, onShare)
                    Knob(Icons.Rounded.Search, "Find in page", true, onFind)
                }

                Text(
                    text = "THIS PAGE",
                    color = Colours.InkSoft,
                    modifier = Modifier.padding(start = 18.dp, top = 8.dp, bottom = 4.dp),
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
                        .padding(horizontal = 18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(text = "Desktop site", color = Colours.Ink, modifier = Modifier.weight(1f))
                    Switch(checked = desktopSite, onCheckedChange = onDesktopSite)
                }
                HorizontalDivider(color = Colours.PaperDim)
                MenuRow("Tabs", "$tabCount open", onTabs)
                MenuRow("Add to home screen", null, onAddToHome)
            }
        }
    }
}

@Composable
private fun Knob(icon: ImageVector, label: String, enabled: Boolean, onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(15.dp),
        color = Colours.Paper,
        border = androidx.compose.foundation.BorderStroke(1.dp, Colours.PaperDim),
        modifier = Modifier.size(46.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clickable(enabled = enabled, onClick = onClick),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (enabled) Colours.Ink else Colours.InkSoft.copy(alpha = 0.4f),
                modifier = Modifier.size(19.dp),
            )
        }
    }
}

@Composable
private fun MenuRow(label: String, detail: String?, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(46.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text = label, color = Colours.Ink, modifier = Modifier.weight(1f))
        if (detail != null) {
            Text(text = detail, color = Colours.InkSoft)
        }
    }
}
