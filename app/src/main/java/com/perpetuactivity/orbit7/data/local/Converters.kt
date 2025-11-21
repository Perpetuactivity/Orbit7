package com.perpetuactivity.orbit7.data.local

import androidx.room.TypeConverter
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
}
