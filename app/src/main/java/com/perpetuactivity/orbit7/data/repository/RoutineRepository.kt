package com.perpetuactivity.orbit7.data.repository

import com.perpetuactivity.orbit7.data.local.RoutineDao
import com.perpetuactivity.orbit7.data.local.UserSettingsDao
import com.perpetuactivity.orbit7.data.model.Routine
import com.perpetuactivity.orbit7.data.model.UserSettings
import kotlinx.coroutines.flow.Flow
import java.time.DayOfWeek

interface RoutineRepository {
    fun getAllRoutines(): Flow<List<Routine>>
    fun getRoutinesByDay(day: DayOfWeek): Flow<List<Routine>>
    suspend fun insertRoutine(routine: Routine)
    suspend fun deleteRoutine(routine: Routine)
    
    fun getUserSettings(): Flow<UserSettings?>
    suspend fun updateUserSettings(settings: UserSettings)
}

class OfflineRoutineRepository(
    private val routineDao: RoutineDao,
    private val userSettingsDao: UserSettingsDao
) : RoutineRepository {
    override fun getAllRoutines(): Flow<List<Routine>> = routineDao.getAllRoutines()
    
    override fun getRoutinesByDay(day: DayOfWeek): Flow<List<Routine>> = routineDao.getRoutinesByDay(day)
    
    override suspend fun insertRoutine(routine: Routine) = routineDao.insertRoutine(routine)
    
    override suspend fun deleteRoutine(routine: Routine) = routineDao.deleteRoutine(routine)
    
    override fun getUserSettings(): Flow<UserSettings?> = userSettingsDao.getUserSettings()
    
    override suspend fun updateUserSettings(settings: UserSettings) = userSettingsDao.updateUserSettings(settings)
}
