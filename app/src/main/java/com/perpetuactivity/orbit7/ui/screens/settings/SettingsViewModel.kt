package com.perpetuactivity.orbit7.ui.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.perpetuactivity.orbit7.data.model.ClockPosition
import com.perpetuactivity.orbit7.data.model.UserSettings
import com.perpetuactivity.orbit7.data.repository.RoutineRepository
import kotlinx.coroutines.launch
import java.time.LocalTime

class SettingsViewModel(
    private val routineRepository: RoutineRepository
) : ViewModel() {

    suspend fun saveUserSettings(wakeUpTime: LocalTime, bedTime: LocalTime, is24HourFormat: Boolean, clockPosition: ClockPosition) {
        routineRepository.updateUserSettings(UserSettings(wakeUpTime = wakeUpTime, bedTime = bedTime, is24HourFormat = is24HourFormat, clockPosition = clockPosition))
    }


}
