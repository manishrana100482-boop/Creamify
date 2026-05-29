package com.example

import android.app.Application
import com.google.firebase.FirebaseApp

class LoyaltyApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        try {
            // Check if Firebase is already initialized, otherwise initialize it.
            if (FirebaseApp.getApps(this).isEmpty()) {
                FirebaseApp.initializeApp(this)
            }
        } catch (t: Throwable) {
            t.printStackTrace()
        }
    }
}
