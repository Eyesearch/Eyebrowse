package org.eyesearch.eyebrowse.profile

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.eyesearch.eyebrowse.home.menu.AppPageChrome

/** Your Indo Account, and what it does for you. */
@Composable
fun ProfileScreen(signedIn: Boolean, onSignIn: () -> Unit, onSignOut: () -> Unit) = AppPageChrome(
    title = "Profile",
    body = if (signedIn) {
        "Signed in. Your bookmarks and history can travel between your phones."
    } else {
        "Not signed in. Browsing works without an account, and always will."
    },
) {
    androidx.compose.material3.Button(
        onClick = if (signedIn) onSignOut else onSignIn,
        modifier = Modifier.padding(top = 16.dp),
    ) {
        Text(if (signedIn) "Sign out" else "Sign in with Indo Account")
    }
}
