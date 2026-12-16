/* This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/. */

package org.eyesearch.eyebrowse

import android.content.Context
import java.io.File

/**
 * What went wrong the last time the app was opened, if anything.
 *
 * Written to a file on the phone, never sent anywhere. A browser that closes on the splash and says
 * nothing is impossible to fix; one that keeps the reason is fixable in a minute.
 */
object Startup {

    private fun file(context: Context) = File(context.filesDir, "last-startup.txt")

    fun record(context: Context, error: Throwable) {
        runCatching {
            file(context).writeText(error.stackTraceToString().take(4000))
        }
    }

    fun clear(context: Context) {
        runCatching { file(context).delete() }
    }

    fun last(context: Context): String? =
        runCatching { file(context).takeIf { it.exists() }?.readText() }.getOrNull()
}
