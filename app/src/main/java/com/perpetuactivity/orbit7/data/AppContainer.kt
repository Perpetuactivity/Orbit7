package com.perpetuactivity.orbit7.data

import android.content.Context
import com.perpetuactivity.orbit7.data.local.AppDatabase
import com.perpetuactivity.orbit7.data.repository.OfflineRoutineRepository
import com.perpetuactivity.orbit7.data.repository.RoutineRepository

interface AppContainer {
    val routineRepository: RoutineRepository
}

class AppDataContainer(private val context: Context) : AppContainer {
    override val routineRepository: RoutineRepository by lazy {
        OfflineRoutineRepository(
            AppDatabase.getDatabase(context).routineDao(),
            AppDatabase.getDatabase(context).userSettingsDao()
        )
    }
}
