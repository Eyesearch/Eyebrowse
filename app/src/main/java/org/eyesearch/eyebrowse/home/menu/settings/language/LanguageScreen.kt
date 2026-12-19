package org.eyesearch.eyebrowse.home.menu.settings.language

import androidx.compose.runtime.Composable
import org.eyesearch.eyebrowse.home.menu.AppPageChrome

/**
 * English only, by decision.
 *
 * There is no picker here on purpose: a picker that changes nothing is worse than a sentence that
 * tells the truth. Pages themselves keep whatever language they are written in.
 */
@Composable
fun LanguageScreen() = AppPageChrome(
    title = "Language",
    body = "The buttons and menus are in English. Pages keep their own language, and nothing " +
        "here changes what a site shows you.",
)
