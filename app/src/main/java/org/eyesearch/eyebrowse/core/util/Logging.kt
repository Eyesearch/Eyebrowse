/* This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/. */

package org.eyesearch.eyebrowse.core.util

import android.util.Log

/** One place for log tags, so a log line can be found again a week later. */
object Logging {
    fun i(tag: String, message: String) = Log.i("Eyebrowse:$tag", message)
    fun w(tag: String, message: String) = Log.w("Eyebrowse:$tag", message)
}
