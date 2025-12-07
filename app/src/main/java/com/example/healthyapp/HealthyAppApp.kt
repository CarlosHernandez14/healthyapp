package com.example.healthyapp

import android.app.Application
import com.example.healthyapp.data.remote.api.ApiClient

class HealthyAppApp : Application() {
    override fun onCreate() {
        super.onCreate()
        // Initialize ApiClient with application context so it can attach the JWT on requests
        ApiClient.init(this)
    }
}
