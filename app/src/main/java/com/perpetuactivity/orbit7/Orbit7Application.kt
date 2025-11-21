package com.perpetuactivity.orbit7

import android.app.Application
import com.perpetuactivity.orbit7.data.AppContainer
import com.perpetuactivity.orbit7.data.AppDataContainer

class Orbit7Application : Application() {
    lateinit var container: AppContainer
    override fun onCreate() {
        super.onCreate()
        container = AppDataContainer(this)
    }
}
