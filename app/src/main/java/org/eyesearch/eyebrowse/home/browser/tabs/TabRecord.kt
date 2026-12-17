package org.eyesearch.eyebrowse.home.browser.tabs

import java.util.UUID

/** One tab's data. The page itself lives in the page host, not here. */
data class TabRecord(
    val id: String = UUID.randomUUID().toString(),
    val url: String = "",
    val title: String = "",
)
