package com.perpetuactivity.orbit7.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.DayOfWeek
import java.time.LocalTime

@Entity(tableName = "routines")
data class Routine(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val dayOfWeek: DayOfWeek,
    val startTime: LocalTime,
    val endTime: LocalTime,
    val type: RoutineType = RoutineType.OTHER
)

enum class RoutineType {
    HOUSEWORK, SCHOOL, WORK, OTHER
}
