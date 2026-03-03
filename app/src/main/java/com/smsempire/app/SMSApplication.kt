package com.smsempire.app

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat

/**
 * Main Application Class
 * Initializes Hilt dependency injection
 */
class SMSApplication : Application() {
    
    override fun onCreate() {
        super.onCreate()
        // Initialize Hilt
    }
}
