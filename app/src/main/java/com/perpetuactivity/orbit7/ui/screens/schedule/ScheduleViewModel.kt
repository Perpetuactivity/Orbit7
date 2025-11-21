package com.perpetuactivity.orbit7.ui.screens.schedule

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.perpetuactivity.orbit7.data.model.Routine
import com.perpetuactivity.orbit7.data.repository.RoutineRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class ScheduleViewModel(
    private val routineRepository: RoutineRepository
) : ViewModel() {

    val allRoutines: StateFlow<List<Routine>> = routineRepository.getAllRoutines()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
}
