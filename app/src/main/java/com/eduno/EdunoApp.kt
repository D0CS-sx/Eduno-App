package com.eduno

import android.app.Application
import com.eduno.BuildConfig // Import the generated BuildConfig
import com.jakewharton.timber.Timber // Import the Timber class

/**
 * Custom Application class for the Eduno app.
 * This class is the entry point of the application and is used for
 * initializing global components and libraries.
 */
class EdunoApp : Application() {

    override fun onCreate() {
        super.onCreate()

        // Initialize Timber for logging. In a debug build, this will plant a
        // debug tree that logs to Logcat. For release builds, you might
        // want to plant a different tree that logs to a crash reporting service.
        if (BuildConfig.DEBUG) {
            Timber.plant(Timber.DebugTree())
        }

        // You can add other global initializations here
        // For example, setting up Dependency Injection, Firebase, etc.
        Timber.i("EdunoApp has been initialized.")
    }
}
