package com.group3.splurge.data.sync

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.util.Log
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NetworkMonitor @Inject constructor(
    @ApplicationContext private val context: Context
) {
    fun isOnline(): Boolean = try {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    } catch (e: SecurityException) {
        Log.w(TAG, "ACCESS_NETWORK_STATE missing — assuming online: ${e.message}")
        true
    } catch (e: Exception) {
        Log.w(TAG, "Network check failed — assuming online: ${e.message}")
        true
    }

    companion object {
        private const val TAG = "NetworkMonitor"
    }
}
