package com.perpetuactivity.orbit7.ui.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.perpetuactivity.orbit7.data.model.Routine
import com.perpetuactivity.orbit7.data.model.RoutineType
import com.perpetuactivity.orbit7.data.model.UserSettings
import com.perpetuactivity.orbit7.data.repository.RoutineRepository
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalTime

class SettingsViewModel(
    private val routineRepository: RoutineRepository
) : ViewModel() {

    fun saveUserSettings(wakeUpTime: LocalTime, bedTime: LocalTime, is24HourFormat: Boolean) {
        viewModelScope.launch {
            routineRepository.updateUserSettings(UserSettings(wakeUpTime = wakeUpTime, bedTime = bedTime, is24HourFormat = is24HourFormat))
        }
    }

    fun addRoutine(title: String, dayOfWeek: DayOfWeek, startTime: LocalTime, endTime: LocalTime, type: RoutineType) {
        viewModelScope.launch {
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
    }
}
