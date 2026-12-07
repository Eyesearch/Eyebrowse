/* This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/. */

package org.eyesearch.eyebrowse.downloads

import android.content.Context
import androidx.lifecycle.ViewModel

/** The list of what was downloaded. */
class DownloadsViewModel(private val repository: DownloadsRepository) : ViewModel() {

    constructor(context: Context) : this(DownloadsRepository(context))

    var items: List<String> = repository.all().map { "${it.name}\n${it.url}" }
        private set

    fun reload() {
        items = repository.all().map { "${it.name}\n${it.url}" }
    }

    fun start(url: String, name: String): Boolean {
        val started = repository.start(url, name)
        reload()
        return started
    }
}
