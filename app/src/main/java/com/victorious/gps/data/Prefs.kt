package com.victorious.gps.data

import android.content.Context
import com.victorious.gps.domain.AutoStop
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class Prefs @Inject constructor(@ApplicationContext context: Context) {
    private val sp = context.getSharedPreferences("victorgps", Context.MODE_PRIVATE)

    var disclaimerAccepted: Boolean
        get() = sp.getBoolean(KEY_DISCLAIMER, false)
        set(v) = sp.edit().putBoolean(KEY_DISCLAIMER, v).apply()

    var onboardingDone: Boolean
        get() = sp.getBoolean(KEY_ONBOARDING, false)
        set(v) = sp.edit().putBoolean(KEY_ONBOARDING, v).apply()

    /** Auto-stop timer in minutes, one of [AutoStop.OPTIONS]; 0 is off. */
    var autoStopMinutes: Int
        get() = AutoStop.sanitize(sp.getInt(KEY_AUTO_STOP, AutoStop.DEFAULT_MINUTES))
        set(v) = sp.edit().putInt(KEY_AUTO_STOP, AutoStop.sanitize(v)).apply()

    private companion object {
        const val KEY_DISCLAIMER = "disclaimer_accepted_v1"
        const val KEY_ONBOARDING = "onboarding_done_v1"
        const val KEY_AUTO_STOP = "auto_stop_minutes_v1"
    }
}
