/* This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/. */

package org.eyesearch.eyebrowse.sync

/** History, travelling the same way, and switchable on its own. */
class HistorySync(private val repository: SyncRepository) {
    suspend fun run(): SyncRepository.Report = repository.run()
}
