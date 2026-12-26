package com.readle.app

import android.app.Application
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin
import org.koin.core.logger.Level

/**
 * Application class that initializes Koin DI.
 * Koin is also initialized in MainActivity to ensure it's available early.
 */
class ReadleApp : Application() {

    override fun onCreate() {
        super.onCreate()
        // Koin initialization is done in MainActivity
        // This is kept for consistency but startKoin is idempotent
    }
}
