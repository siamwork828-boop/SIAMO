package com.siam.siamo

import android.app.Application
import com.siam.siamo.core.di.AppContainer

class SiamoApplication : Application() {
    lateinit var appContainer: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        appContainer = AppContainer(this)
    }
}
