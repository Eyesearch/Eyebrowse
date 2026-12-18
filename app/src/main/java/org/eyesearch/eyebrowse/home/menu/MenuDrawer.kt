package org.eyesearch.eyebrowse.home.menu

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.eyesearch.eyebrowse.branding.Colours

/**
 * The drawer: the account at the top, then one row per page.
 */
@Composable
fun MenuDrawer(
    onOpen: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(modifier = modifier.fillMaxWidth()) {
        item {
            TextButton(
                onClick = { onOpen("profile") },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ProfileCircle()
                    Text(
                        text = "Profile",
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(start = 12.dp),
                    )
                }
            }
        }

        items(PAGES) { page ->
            ListRow(label = page.title, onClick = { onOpen(page.route) })
        }
    }
}

/** The circle that stands for the account. */
@Composable
private fun ProfileCircle() {
    androidx.compose.foundation.layout.Box(
        modifier = Modifier
            .size(30.dp)
            .clip(CircleShape)
            .background(Colours.Sky),
        contentAlignment = Alignment.Center,
    ) {
        Text(text = "P", color = Colours.SkyInk, fontWeight = FontWeight.Bold)
    }
}

data class MenuPage(val title: String, val route: String)

val PAGES = listOf(
    MenuPage("Page", "browser/menu"),
    MenuPage("Favorites", "menu/favorites"),
    MenuPage("History", "menu/history"),
    MenuPage("Downloads", "menu/downloads"),
    MenuPage("Externals", "menu/externals"),
    MenuPage("Privacy", "menu/privacy"),
    MenuPage("Security", "menu/security"),
    MenuPage("Data", "menu/data"),
    MenuPage("About", "menu/about"),
    MenuPage("Contact", "menu/contact"),
    MenuPage("Legal", "menu/legal"),
    MenuPage("Settings", "settings"),
)
