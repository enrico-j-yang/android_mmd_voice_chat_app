package com.mmdviewer.app

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * MMD Viewer Application class
 * Annotated with @HiltAndroidApp to enable Hilt dependency injection
 */
@HiltAndroidApp
class MmdApplication : Application() {
    
    override fun onCreate() {
        super.onCreate()
        // Application initialization
    }
}
