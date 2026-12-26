package com.example.habittracker

import android.app.Application
import com.example.habittracker.network.TokenManager

class HabitTrackerApp : Application() {
    override fun onCreate() {
        super.onCreate()
        TokenManager.init(this)
    }
}