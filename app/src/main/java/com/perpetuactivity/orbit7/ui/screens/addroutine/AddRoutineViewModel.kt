package com.perpetuactivity.orbit7.ui.screens.addroutine

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.perpetuactivity.orbit7.data.model.Routine
import com.perpetuactivity.orbit7.data.model.RoutineType
import com.perpetuactivity.orbit7.data.repository.RoutineRepository
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalTime

class AddRoutineViewModel(
    private val routineRepository: RoutineRepository
) : ViewModel() {

    fun getRoutine(id: Int): kotlinx.coroutines.flow.Flow<Routine> = routineRepository.getRoutine(id)

    suspend fun addRoutine(title: String, dayOfWeek: DayOfWeek, startTime: LocalTime, endTime: LocalTime, type: RoutineType) {
        routineRepository.insertRoutine(
            Routine(
                title = title,
                dayOfWeek = dayOfWeek,
                startTime = startTime,
                endTime = endTime,
                type = type
            )
        )
    }

    suspend fun updateRoutine(id: Int, title: String, dayOfWeek: DayOfWeek, startTime: LocalTime, endTime: LocalTime, type: RoutineType) {
        routineRepository.updateRoutine(
            Routine(
                id = id,
                title = title,
                dayOfWeek = dayOfWeek,
                startTime = startTime,
                endTime = endTime,
                type = type
            )
        )
    }
}
