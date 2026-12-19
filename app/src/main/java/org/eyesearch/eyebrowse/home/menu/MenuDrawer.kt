package org.eyesearch.eyebrowse.home.menu

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.eyesearch.eyebrowse.branding.Colours

/**
 * The drawer: the account card at the top, then one row per page.
 */
@Composable
fun MenuDrawer(
    signedIn: Boolean = false,
    onSignIn: () -> Unit = {},
    onManageAccount: () -> Unit = {},
    onOpen: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(modifier = modifier.fillMaxWidth()) {
        item {
            ProfileAccountCard(
                signedIn = signedIn,
                onOpenProfile = { onOpen("profile") },
                onSignIn = onSignIn,
                onManageAccount = onManageAccount,
            )
        }

        items(PAGES) { page ->
            ListRow(label = page.title, onClick = { onOpen(page.route) })
        }
    }
}

@Composable
private fun ProfileAccountCard(
    signedIn: Boolean,
    onOpenProfile: () -> Unit,
    onSignIn: () -> Unit,
    onManageAccount: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 12.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onOpenProfile),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                ProfileCircle()
                Column(modifier = Modifier.weight(1f).padding(start = 12.dp)) {
                    Text(
                        text = if (signedIn) "Indo Account" else "Guest Profile",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = if (signedIn) {
                            "Signed in • Sync ready"
                        } else {
                            "Sign in to sync bookmarks & history"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            if (signedIn) {
                OutlinedButton(
                    onClick = onManageAccount,
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = "Manage your Indo Account",
                        fontWeight = FontWeight.Medium,
                    )
                }
            } else {
                Button(
                    onClick = onSignIn,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Colours.Green,
                        contentColor = Colours.GreenInk,
                    ),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = "Sign in with Indo Account",
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
    }
}

/** The circle that stands for the account. */
@Composable
private fun ProfileCircle() {
    Box(
        modifier = Modifier
            .size(40.dp)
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
    MenuPage("Tabs", "tabs"),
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
