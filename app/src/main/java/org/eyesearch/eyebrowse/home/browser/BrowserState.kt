package org.eyesearch.eyebrowse.home.browser

/** Everything the browser screen needs to draw itself. */
data class BrowserState(
    val address: String = "",
    val title: String = "",
    val canGoBack: Boolean = false,
    val tabCount: Int = 1,
    val isBookmarked: Boolean = false,
)
