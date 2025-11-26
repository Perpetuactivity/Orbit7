package com.perpetuactivity.orbit7.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalTime

@Entity(tableName = "user_settings")
data class UserSettings(
    @PrimaryKey val id: Int = 1,
    val wakeUpTime: LocalTime = LocalTime.of(7, 0),
    val bedTime: LocalTime = LocalTime.of(23, 0),
    val is24HourFormat: Boolean = true,
    val clockPosition: ClockPosition = ClockPosition.OVERLAY_CENTER
)