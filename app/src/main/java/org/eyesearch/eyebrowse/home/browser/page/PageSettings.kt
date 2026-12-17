package org.eyesearch.eyebrowse.home.browser.page

/** The settings a page is drawn with. One place, so every tab behaves the same. */
data class PageSettings(
    val javaScript: Boolean = true,
    val domStorage: Boolean = true,
    val wideViewport: Boolean = true,
)
