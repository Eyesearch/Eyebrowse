/* This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/. */

package org.eyesearch.eyebrowse.home.onboarding

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import org.eyesearch.eyebrowse.R

/**
 * The four pages a person meets once, on the first launch.
 *
 * Every page asks for one thing and can be refused. The buttons do the thing they name: the default
 * browser opens the phone's own screen, the widget asks the launcher to pin it, notifications ask
 * Android, and sign in opens the account page.
 */
@Composable
fun OnboardingFlow(
    onSetDefault: () -> Unit,
    onAddWidget: () -> Unit,
    onAllowNotifications: () -> Unit,
    onSignIn: () -> Unit,
    onFinished: () -> Unit,
) {
    var page by remember { mutableStateOf(0) }

    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp, vertical = 16.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().weight(1f).verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(modifier = Modifier.height(40.dp))
            when (page) {
                0 -> Page(
                    picture = R.drawable.onboarding_ctd_default_browser,
                    title = "Make Eyebrowse your default",
                    body = "Get fast, secure, and privacy-first browsing every time you open a link.",
                )
                1 -> Page(
                    picture = R.drawable.ic_onboarding_search_widget,
                    title = "Add the Eyebrowse widget",
                    body = "Place the search widget on your home screen for instant, privacy-first " +
                        "access without opening the app.",
                )
                2 -> Page(
                    picture = R.drawable.onboarding_ctd_notification,
                    title = "Notifications keep you safe",
                    body = "Get alerts about blocked trackers and securely send tabs between your " +
                        "devices with smart notifications.",
                )
                else -> Page(
                    picture = R.drawable.onboarding_ctd_sync,
                    title = "Stay synced on all devices",
                    body = "Sign in to securely sync your bookmarks, passwords, and open tabs across " +
                        "your phone, tablet, and computer.",
                )
            }
        }

        Button(
            onClick = {
                when (page) {
                    0 -> onSetDefault()
                    1 -> onAddWidget()
                    2 -> onAllowNotifications()
                    else -> onSignIn()
                }
                page += 1
            },
            modifier = Modifier.fillMaxWidth().height(52.dp),
        ) {
            Text(
                when (page) {
                    0 -> "Set as default browser"
                    1 -> "Add Eyebrowse widget"
                    2 -> "Turn on notifications"
                    else -> "Sign in"
                },
            )
        }

        OutlinedButton(
            onClick = { page += 1 },
            modifier = Modifier.fillMaxWidth().height(52.dp).padding(top = 8.dp),
        ) {
            Text("Not now")
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
            horizontalArrangement = Arrangement.Center,
        ) {
            repeat(4) { index ->
                val on = index == page.coerceAtMost(3)
                Spacer(
                    modifier = Modifier
                        .padding(horizontal = 4.dp)
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(
                            if (on) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.surfaceVariant,
                        ),
                )
            }
        }

        // finished is a side effect, not something to do while drawing
        androidx.compose.runtime.LaunchedEffect(page) {
            if (page > 3) {
                onFinished()
            }
        }
    }
}

@Composable
private fun Page(picture: Int, title: String, body: String) {
    Image(
        painter = painterResource(id = picture),
        contentDescription = null,
        modifier = Modifier.size(220.dp),
    )
    Text(
        text = title,
        style = MaterialTheme.typography.headlineSmall,
        textAlign = TextAlign.Center,
        modifier = Modifier.padding(top = 24.dp),
    )
    Text(
        text = body,
        style = MaterialTheme.typography.bodyMedium,
        textAlign = TextAlign.Center,
        modifier = Modifier.padding(top = 12.dp),
    )
}
