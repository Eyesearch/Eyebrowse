/* This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/. */

package org.eyesearch.eyebrowse

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.remember
import org.eyesearch.eyebrowse.browser.BrowserScreen
import org.eyesearch.eyebrowse.browser.BrowserViewModel
import org.eyesearch.eyebrowse.browser.tabs.TabsRepository
import org.eyesearch.eyebrowse.downloads.DownloadsRepository
import org.eyesearch.eyebrowse.onboarding.OnboardingScreen
import org.eyesearch.eyebrowse.onboarding.OnboardingStore
import org.eyesearch.eyebrowse.core.search.SearchEngines
import org.eyesearch.eyebrowse.settings.searchengine.SearchEngineStore
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import org.eyesearch.eyebrowse.history.HistoryRepository

/** One activity, one screen, one browser. */
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        // the splash is the system's own, so it cannot be cut or drawn wrong by us
        installSplashScreen()
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                val onboarding = remember { OnboardingStore(applicationContext) }
                val engineStore = remember { SearchEngineStore(applicationContext) }
                var onboarded by remember { mutableStateOf(onboarding.done) }
                var engineId by remember { mutableStateOf(engineStore.engineId) }

                Surface {
                    val model = remember {
                        BrowserViewModel(
                            tabs = TabsRepository(),
                            history = HistoryRepository(applicationContext),
                        )
                    }
                    if (!onboarded) {
                        OnboardingScreen(
                            title = getString(R.string.onboarding_search_title),
                            body = getString(R.string.onboarding_search_body),
                            selectedId = engineId,
                            onSelect = { id ->
                                engineId = id
                                engineStore.engineId = id
                            },
                            onContinue = {
                                onboarding.done = true
                                onboarded = true
                            },
                            onSkip = {
                                engineStore.engineId = SearchEngines.DEFAULT.id
                                onboarding.done = true
                                onboarded = true
                            },
                        )
                    } else {
                        BrowserScreen(
                            viewModel = model,
                            downloads = remember { DownloadsRepository(applicationContext) },
                        )
                    }
                }
            }
        }
    }
}
