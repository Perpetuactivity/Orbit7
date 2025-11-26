package com.perpetuactivity.orbit7.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.perpetuactivity.orbit7.data.model.Routine
import kotlinx.coroutines.flow.Flow
import java.time.DayOfWeek

@Dao
interface RoutineDao {
    @Query("SELECT * FROM routines ORDER BY startTime ASC")
    fun getAllRoutines(): Flow<List<Routine>>

    @Query("SELECT * FROM routines WHERE dayOfWeek = :day ORDER BY startTime ASC")
    fun getRoutinesByDay(day: DayOfWeek): Flow<List<Routine>>

    @Query("SELECT * FROM routines WHERE id = :id")
    fun getRoutine(id: Int): Flow<Routine>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoutine(routine: Routine)

    @androidx.room.Update
    suspend fun updateRoutine(routine: Routine)

    @Delete
    suspend fun deleteRoutine(routine: Routine)
}
