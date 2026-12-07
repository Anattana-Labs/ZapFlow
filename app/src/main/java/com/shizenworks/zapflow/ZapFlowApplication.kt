package com.shizenworks.zapflow

import android.app.Application
import com.shizenworks.zapflow.di.AppContainer

class ZapFlowApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
