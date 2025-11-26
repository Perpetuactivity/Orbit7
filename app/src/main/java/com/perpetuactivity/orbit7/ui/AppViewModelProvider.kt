package com.perpetuactivity.orbit7.ui

import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.perpetuactivity.orbit7.Orbit7Application
import com.perpetuactivity.orbit7.ui.screens.home.HomeViewModel
import com.perpetuactivity.orbit7.ui.screens.schedule.ScheduleViewModel
import com.perpetuactivity.orbit7.ui.screens.settings.SettingsViewModel
import com.perpetuactivity.orbit7.ui.screens.addroutine.AddRoutineViewModel

object AppViewModelProvider {
    val Factory = viewModelFactory {
        initializer {
            HomeViewModel(orbit7Application().container.routineRepository)
        }
        initializer {
            SettingsViewModel(orbit7Application().container.routineRepository)
        }
        initializer {
            ScheduleViewModel(orbit7Application().container.routineRepository)
        }
        initializer {
            AddRoutineViewModel(orbit7Application().container.routineRepository)
        }
    }
}

fun CreationExtras.orbit7Application(): Orbit7Application =
    (this[AndroidViewModelFactory.APPLICATION_KEY] as Orbit7Application)
