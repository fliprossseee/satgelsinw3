package com.example

import android.app.Application
import android.util.Log
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions

class SatGelsinApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        try {
            if (FirebaseApp.getApps(this).isEmpty()) {
                Log.d("SatGelsinApplication", "Initializing Firebase manually with explicit options")
                val options = FirebaseOptions.Builder()
                    .setApplicationId("1:357094419676:android:da3c24429b4b199fd65819")
                    .setApiKey("AIzaSyBoChu5fKJLWYWtKhhseSdbp6bNF0-wuKA")
                    .setProjectId("satgelsin-6fb4d")
                    .setStorageBucket("satgelsin-6fb4d.firebasestorage.app")
                    .build()
                FirebaseApp.initializeApp(this, options)
            } else {
                Log.d("SatGelsinApplication", "Firebase already initialized")
            }
        } catch (e: Exception) {
            Log.e("SatGelsinApplication", "Failed to initialize Firebase", e)
        }
    }
}
