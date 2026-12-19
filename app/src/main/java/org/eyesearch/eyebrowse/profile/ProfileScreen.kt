package org.eyesearch.eyebrowse.profile

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.eyesearch.eyebrowse.home.menu.AppPageChrome

/** Your Indo Account, and what it does for you. */
@Composable
fun ProfileScreen(
    signedIn: Boolean,
    onSignIn: () -> Unit,
    onManageAccount: () -> Unit = {},
    onSignOut: () -> Unit,
) = AppPageChrome(
    title = "Profile",
    body = if (signedIn) {
        "Signed in. Your bookmarks and history can travel between your phones."
    } else {
        "Not signed in. Browsing works without an account, and always will."
    },
) {
    Column(modifier = Modifier.fillMaxWidth().padding(top = 16.dp)) {
        if (signedIn) {
            OutlinedButton(
                onClick = onManageAccount,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Manage your Indo Account")
            }
            Button(
                onClick = onSignOut,
                modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
            ) {
                Text("Sign out")
            }
        } else {
            Button(
                onClick = onSignIn,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Sign in with Indo Account")
            }
        }
    }
}
