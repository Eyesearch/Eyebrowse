package org.eyesearch.eyebrowse.core.address

import android.net.Uri

/**
 * Typed text in, an address out. A real URL stays as it is, something with a dot and no spaces
 * becomes https, and anything else becomes a search. A browser that answers "not a valid address"
 * is a browser nobody keeps.
 */
object AddressParser {

    fun toUrl(input: String, searchTemplate: String): String? {
        val text = input.trim()
        if (text.isEmpty()) {
            return null
        }
        return when {
            text.startsWith("http://") || text.startsWith("https://") -> text
            text.contains('.') && !text.contains(' ') -> "https://$text"
            // one word with no dot is a site more often than a search: youtube means youtube.com
            !text.contains(' ') -> "https://${text.lowercase()}.com"
            else -> searchTemplate.replace("%s", Uri.encode(text))
        }
    }
}
