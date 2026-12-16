/* This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/. */

package org.eyesearch.eyebrowse

import android.os.Bundle
import android.widget.ScrollView
import android.widget.TextView
import androidx.activity.ComponentActivity

/**
 * Shows why the app stopped, on the phone, so the reason is not lost.
 *
 * A crash that only writes a file in private storage is a crash nobody can read. This puts the
 * first lines of the reason on the screen where a screenshot can carry it.
 */
class ErrorActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val text = intent.getStringExtra(EXTRA_TEXT).orEmpty()
        val view = TextView(this).apply {
            this.text = text
            textSize = 11f
            setPadding(32, 64, 32, 32)
        }
        setContentView(ScrollView(this).apply { addView(view) })
    }

    companion object {
        const val EXTRA_TEXT = "text"
    }
}
