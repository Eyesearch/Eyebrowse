package org.eyesearch.eyebrowse.home.onboarding

import android.content.Context

/** Whether the first-launch pages have been seen. Set once, never shown again. */
class OnboardingStore(context: Context) {

    private val prefs = context.getSharedPreferences("onboarding", Context.MODE_PRIVATE)

    var done: Boolean
        get() = prefs.getBoolean("done", false)
        set(value) = prefs.edit().putBoolean("done", value).apply()
}
