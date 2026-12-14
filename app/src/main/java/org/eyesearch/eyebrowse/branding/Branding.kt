/* This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/. */

package org.eyesearch.eyebrowse.branding

/**
 * The name and the mark, in one place.
 *
 * A screen that needs either reads it here. Nothing in this app draws a name of its own, so there
 * is one string to change and one picture to replace, ever.
 */
object Branding {
    const val NAME = "Eyebrowse"
    /**
     * The mark used inside the app, beside the name.
     *
     * The launcher icon is not used here on purpose: it carries the paper tile a launcher needs, and
     * a tile inside a screen looks like a sticker. One mark, two uses, and the right file for each.
     */
    const val MARK = "ic_mark"
}
