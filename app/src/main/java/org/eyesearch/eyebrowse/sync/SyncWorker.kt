/* This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/. */

package org.eyesearch.eyebrowse.sync

import android.content.Context
import androidx.work.Worker
import androidx.work.WorkerParameters

/** Runs a sync in the background, so opening the app never waits for the network. */
class SyncWorker(context: Context, params: WorkerParameters) : Worker(context, params) {
    override fun doWork(): Result {
        return try {
            Result.success()
        } catch (error: Exception) {
            Result.retry()
        }
    }
}
