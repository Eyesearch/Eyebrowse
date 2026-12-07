/* This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/. */

package org.eyesearch.eyebrowse.profile.auth

import android.content.Context

/**
 * The Indo Account token, in the app's own storage.
 *
 * The token is never logged and never written anywhere else. A 401 means the session is over, and
 * the screen goes back to "sign in", not to an error the person has to interpret.
 */
class AuthSessionStore(context: Context) {
    private val prefs = context.getSharedPreferences("auth", Context.MODE_PRIVATE)

    var token: String?
        get() = prefs.getString("token", null)
        set(value) {
            if (value == null) {
                prefs.edit().remove("token").apply()
            } else {
                prefs.edit().putString("token", value).apply()
            }
        }

    fun isSignedIn(): Boolean = !token.isNullOrBlank()

    fun signOut() {
        prefs.edit().clear().apply()
    }
}
