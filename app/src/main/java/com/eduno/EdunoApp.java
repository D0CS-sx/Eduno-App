package com.eduno;

import android.app.Application;
import com.jakewharton.timber.Timber;
import com.eduno.BuildConfig;


/**
 * Custom Application class for the Eduno app.
 * This class is the entry point of the application and is used for
 * initializing global components and libraries.
 */
public class EdunoApp extends Application {

    @java.lang.Override
    public void onCreate() {
        super.onCreate();

        // Initialize Timber for logging. In a debug build, this will plant a
        // debug tree that logs to Logcat. For release builds, you might
        // want to plant a different tree that logs to a crash reporting service.
        if (BuildConfig.DEBUG) {
            Timber.plant(new Timber.DebugTree());
        }

        // You can add other global initializations here
        Timber.i("EdunoApp has been initialized.");
    }
}
