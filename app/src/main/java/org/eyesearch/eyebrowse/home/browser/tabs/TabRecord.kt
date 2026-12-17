package org.eyesearch.eyebrowse.home.browser.tabs

import java.util.UUID

/**
 * One tab's data. The page itself lives in the page host, not here.
 *
 * A tab knows whether it is incognito, because that decides whether anything about it is written
 * down. A flag on the whole app made every tab incognito at once, which is not what a person means
 * when they open one private tab beside their normal ones.
 */
data class TabRecord(
    val id: String = UUID.randomUUID().toString(),
    val url: String = "",
    val title: String = "",
    val incognito: Boolean = false,
)
