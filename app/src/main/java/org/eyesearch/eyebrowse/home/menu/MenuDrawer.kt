package org.eyesearch.eyebrowse.home.menu

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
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
 *
 * Every row is black text on the app's paper. Colour is for the mark and for the one row that is
 * switched on, not for a list of page names.
 */
@Composable
fun MenuDrawer(
    onOpen: (String) -> Unit,
    privateOn: Boolean = false,
    onTogglePrivate: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    LazyColumn(modifier = modifier.fillMaxWidth()) {
        item {
            TextButton(
                onClick = { onOpen("profile") },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // the profile sits first, with a circle, so it reads as a person and not a page
                    Spacer30()
                    Text(
                        text = "Profile",
                        color = Colours.Ink,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(start = 12.dp),
                    )
                }
            }
        }

        item {
            TextButton(
                onClick = onTogglePrivate,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
            ) {
                Text(
                    text = if (privateOn) "Private mode: on" else "Private mode: off",
                    color = Colours.Ink,
                )
            }
        }

        items(PAGES) { page ->
            TextButton(
                onClick = { onOpen(page.route) },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
            ) {
                Text(text = page.title, color = Colours.Ink, modifier = Modifier.fillMaxWidth())
            }
        }
    }
}

/** The circle that stands for the account. */
@Composable
private fun Spacer30() {
    androidx.compose.foundation.layout.Box(
        modifier = Modifier
            .size(30.dp)
            .clip(CircleShape)
            .background(Colours.RustSoft),
        contentAlignment = Alignment.Center,
    ) {
        Text(text = "P", color = Colours.Paper, fontWeight = FontWeight.Bold)
    }
}

data class MenuPage(val title: String, val route: String)

val PAGES = listOf(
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
