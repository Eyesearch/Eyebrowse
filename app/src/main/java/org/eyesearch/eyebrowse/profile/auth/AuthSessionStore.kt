/* This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/. */

package org.eyesearch.eyebrowse.profile.auth

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

/**
 * The Indo Account token, encrypted at rest by the phone's own key.
 *
 * The token is never logged, never put in a URL and never written anywhere else. If the encrypted
 * store cannot be opened, we fall back to "not signed in" rather than writing the token in the clear.
 */
class AuthSessionStore(context: Context) {

    private val prefs = runCatching {
        val key = MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()
        EncryptedSharedPreferences.create(
            context,
            "auth_encrypted",
            key,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM,
        )
    }.getOrNull()

    var token: String?
        get() = prefs?.getString("token", null)
        set(value) {
            if (value == null) {
                prefs?.edit()?.remove("token")?.apply()
            } else {
                prefs?.edit()?.putString("token", value)?.apply()
            }
        }

    fun isSignedIn(): Boolean = !token.isNullOrBlank()

    fun signOut() {
        prefs?.edit()?.clear()?.apply()
    }
}
