package com.example.data.prefs

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.map

private val Context.qadrDataStore by preferencesDataStore(name = "qadr_local_prefs")

class LocalPreferencesStore(private val context: Context) {
    private val keyLanguage = stringPreferencesKey("language")
    private val keyOnboardingDone = booleanPreferencesKey("onboarding_done")
    private val keyThemeMode = stringPreferencesKey("theme_mode")

    val languageFlow: Flow<String> = context.qadrDataStore.data.map { prefs ->
        prefs[keyLanguage] ?: "ar"
    }

    val onboardingDoneFlow: Flow<Boolean> = context.qadrDataStore.data.map { prefs ->
        prefs[keyOnboardingDone] ?: false
    }

    val themeModeFlow: Flow<String> = context.qadrDataStore.data.map { prefs ->
        prefs[keyThemeMode] ?: "LIGHT"
    }

    suspend fun setLanguage(lang: String) {
        context.qadrDataStore.edit { it[keyLanguage] = lang }
    }

    suspend fun setOnboardingDone(done: Boolean) {
        context.qadrDataStore.edit { it[keyOnboardingDone] = done }
    }

    suspend fun setThemeMode(mode: String) {
        context.qadrDataStore.edit { it[keyThemeMode] = mode }
    }

    fun observeOnlineStatus(): Flow<Boolean> = callbackFlow {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        fun checkNow(): Boolean {
            val net = cm.activeNetwork ?: return false
            val caps = cm.getNetworkCapabilities(net) ?: return false
            return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        }
        trySend(checkNow())

        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                trySend(true)
            }
            override fun onLost(network: Network) {
                trySend(checkNow())
            }
        }
        val req = NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .build()
        cm.registerNetworkCallback(req, callback)
        awaitClose { cm.unregisterNetworkCallback(callback) }
    }
}
