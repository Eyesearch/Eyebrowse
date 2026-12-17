package org.eyesearch.eyebrowse.home

/** One tile on the home screen: a name, where it goes, and an icon if we ship one. */
data class PinnedApp(
    val name: String,
    val url: String,
    val icon: String? = null,
)
