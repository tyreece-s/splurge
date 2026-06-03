package com.group3.splurge

import android.app.Application
import com.group3.splurge.data.repository.AuthRepository
import com.group3.splurge.di.ApplicationScope
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import javax.inject.Inject

// Tells Hilt the app has started and can build and manage all the objects the app needs

@HiltAndroidApp
class SplurgeApplication : Application() {

    @Inject
    lateinit var authRepository: AuthRepository

    @Inject
    @ApplicationScope
    lateinit var appScope: CoroutineScope

    override fun onCreate() {
        super.onCreate()
        appScope.launch {
            authRepository.ensureSessionRestored()
        }
    }
}