/* This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/. */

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
            else -> searchTemplate.replace("%s", Uri.encode(text))
        }
    }
}
