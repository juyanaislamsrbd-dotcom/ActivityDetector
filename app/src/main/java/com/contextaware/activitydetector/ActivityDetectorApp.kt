package com.contextaware.activitydetector

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * Application entry point for Hilt.
 * Must be declared in AndroidManifest.xml via android:name=".ActivityDetectorApp".
 */
@HiltAndroidApp
class ActivityDetectorApp : Application()
