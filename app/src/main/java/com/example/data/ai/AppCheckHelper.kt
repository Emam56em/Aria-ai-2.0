package com.example.data.ai

import android.content.Context
import android.util.Log
import com.example.BuildConfig
import com.google.firebase.FirebaseApp
import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory
import com.google.firebase.appcheck.playintegrity.PlayIntegrityAppCheckProviderFactory

private const val TAG = "AppCheckInit"

/**
 * Installs the Android-appropriate Firebase App Check provider before Firebase AI is used.
 * Debug builds use the debug provider (register its logged token in Firebase Console).
 * Release builds use Play Integrity and require the Android app to be registered in App Check.
 */
fun configureAppCheck(context: Context): Boolean {
    return try {
        if (FirebaseApp.getApps(context).isEmpty()) {
            FirebaseApp.initializeApp(context)
        }

        val firebaseApp = FirebaseApp.getInstance()
        val appCheck = FirebaseAppCheck.getInstance(firebaseApp)
        val providerFactory = if (BuildConfig.DEBUG) {
            DebugAppCheckProviderFactory.getInstance()
        } else {
            PlayIntegrityAppCheckProviderFactory.getInstance()
        }

        appCheck.installAppCheckProviderFactory(providerFactory)
        appCheck.setTokenAutoRefreshEnabled(true)

        Log.i(
            TAG,
            if (BuildConfig.DEBUG) {
                "Firebase App Check Debug provider installed. Register the generated debug token in Firebase Console."
            } else {
                "Firebase App Check Play Integrity provider installed."
            }
        )
        true
    } catch (error: Exception) {
        // Keep the UI available; protected Firebase requests will show a clear auth/config error.
        Log.e(TAG, "Firebase App Check initialization failed.", error)
        false
    }
}
