/* This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/. */

package org.eyesearch.eyebrowse.profile.auth

/**
 * The account service, as plain HTTP.
 *
 * Written here as an interface so the screen can be built and tested before the real client lands.
 * Nothing in this file touches a token.
 */
interface IndoAccountClient {
    suspend fun signIn(code: String): Result<String>
    suspend fun signOut(): Result<Unit>
}
