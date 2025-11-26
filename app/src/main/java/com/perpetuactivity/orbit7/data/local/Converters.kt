package com.perpetuactivity.orbit7.data.local

import androidx.room.TypeConverter
import com.perpetuactivity.orbit7.data.model.ClockPosition
import java.time.DayOfWeek
import java.time.LocalTime

class Converters {
    @TypeConverter
    fun fromLocalTime(value: String?): LocalTime? {
        return value?.let { LocalTime.parse(it) }
    }

    @TypeConverter
    fun localTimeToString(date: LocalTime?): String? {
        return date?.toString()
    }

    @TypeConverter
    fun fromDayOfWeek(value: String?): DayOfWeek? {
        return value?.let { DayOfWeek.valueOf(it) }
    }

    @TypeConverter
    fun dayOfWeekToString(day: DayOfWeek?): String? {
        return day?.name
    }

    @TypeConverter
    fun fromClockPosition(value: String?): ClockPosition? {
        return value?.let { ClockPosition.valueOf(it) }
    }

    @TypeConverter
    fun clockPositionToString(position: ClockPosition?): String? {
        return position?.name
    }
}
