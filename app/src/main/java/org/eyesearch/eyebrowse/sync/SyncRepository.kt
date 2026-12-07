/* This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/. */

package org.eyesearch.eyebrowse.sync

/** Whether sync is on, and what it last did. One place, so screens never guess. */
class SyncRepository {

    data class Report(val uploaded: Int = 0, val downloaded: Int = 0, val stoppedBy: String? = null)

    var bookmarksEnabled: Boolean = false
    var historyEnabled: Boolean = false

    suspend fun run(): Report = Report()
}
