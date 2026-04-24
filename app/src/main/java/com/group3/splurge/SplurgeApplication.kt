package com.group3.splurge

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

// Tells Hilt the app has started and can build and manage all the objects the app needs

@HiltAndroidApp
class SplurgeApplication : Application()