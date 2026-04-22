package com.jellywave

import android.app.Application
import android.util.Log
import dagger.hilt.android.HiltAndroidApp
import timber.log.Timber

@HiltAndroidApp
class JellyWaveApp : Application() {

    override fun onCreate() {
        super.onCreate()

        // Initialize Timber logging
        // Always use DebugTree for now (BuildConfig not available during compilation)
        Timber.plant(Timber.DebugTree())

        Timber.d("JellyWave app initialized")
    }

    /**
     * Custom tree for crash reporting in production.
     */
    private inner class CrashReportingTree : Timber.Tree() {
        override fun log(priority: Int, tag: String?, message: String, t: Throwable?) {
            if (priority == Log.ERROR || priority == Log.WARN) {
                // TODO: Send to crash reporting service
                // FirebaseCrashlytics.getInstance().recordException(t)
            }
        }
    }
}
