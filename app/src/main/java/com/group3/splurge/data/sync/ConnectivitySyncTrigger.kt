package com.group3.splurge.data.sync

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.util.Log
import com.group3.splurge.data.repository.AuthRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Uploads pending Room changes when Wi‑Fi/mobile data comes back (without app restart).
 */
@Singleton
class ConnectivitySyncTrigger @Inject constructor(
    @ApplicationContext private val context: Context,
    private val authRepository: AuthRepository
) {
    private var registered = false

    private val callback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) {
            Log.d(TAG, "Network available — scheduling sync")
            authRepository.syncOnAppForeground()
        }
    }

    fun register() {
        if (registered) return
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val request = NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .build()
        try {
            cm.registerNetworkCallback(request, callback)
            registered = true
        } catch (e: SecurityException) {
            Log.w(TAG, "Could not register network callback: ${e.message}")
        }
    }

    companion object {
        private const val TAG = "ConnectivitySyncTrigger"
    }
}
