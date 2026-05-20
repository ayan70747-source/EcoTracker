package com.example.ecotracker

import android.app.Application
import com.example.ecotracker.di.AppContainer
import com.example.ecotracker.work.ReminderWorker

class EcoTrackerApplication : Application() {

    /** App-wide dependency container, available to ViewModel factories. */
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        ReminderWorker.ensureChannel(this)
    }
}
