package org.eyesearch.eyebrowse.home.addressbar

/** What the address bar shows, and whether it is being edited. */
data class AddressBarState(
    val text: String = "",
    val editing: Boolean = false,
)
