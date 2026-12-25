package com.example.domain

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

object DateUtils {
    private const val DAY_MS = 86_400_000L

    fun epochDayFromMillis(millis: Long): Long {
        val cal = Calendar.getInstance().apply {
            timeInMillis = millis
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val offset = cal.get(Calendar.ZONE_OFFSET) + cal.get(Calendar.DST_OFFSET)
        return (cal.timeInMillis + offset) / DAY_MS
    }

    fun todayEpochDay(): Long = epochDayFromMillis(System.currentTimeMillis())

    fun startOfDayMillis(epochDay: Long): Long {
        val cal = Calendar.getInstance()
        val offset = cal.get(Calendar.ZONE_OFFSET) + cal.get(Calendar.DST_OFFSET)
        cal.timeInMillis = epochDay * DAY_MS - offset
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    fun shortDayLabel(epochDay: Long): String {
        val millis = startOfDayMillis(epochDay) + TimeUnit.HOURS.toMillis(12)
        return SimpleDateFormat("EEE", Locale.getDefault()).format(Date(millis))
    }

    fun monthDayLabel(epochDay: Long): String {
        val millis = startOfDayMillis(epochDay) + TimeUnit.HOURS.toMillis(12)
        return SimpleDateFormat("MMM d", Locale.getDefault()).format(Date(millis))
    }

    fun fullDateLabel(epochDay: Long): String {
        val millis = startOfDayMillis(epochDay) + TimeUnit.HOURS.toMillis(12)
        return SimpleDateFormat("EEE, MMM d, yyyy", Locale.getDefault()).format(Date(millis))
    }

    fun timeLabel(millis: Long): String {
        return SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(millis))
    }

    fun dateTimeLabel(millis: Long): String {
        return SimpleDateFormat("MMM d · h:mm a", Locale.getDefault()).format(Date(millis))
    }

    fun monthYearLabel(year: Int, monthZeroBased: Int): String {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, monthZeroBased)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        return SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(cal.time)
    }

    fun daysInMonth(year: Int, monthZeroBased: Int): Int {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, monthZeroBased)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        return cal.getActualMaximum(Calendar.DAY_OF_MONTH)
    }

    fun firstDayOfWeekOffset(year: Int, monthZeroBased: Int): Int {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, monthZeroBased)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        // Sunday = 1 -> 0, Monday = 2 -> 1, etc.
        return cal.get(Calendar.DAY_OF_WEEK) - Calendar.SUNDAY
    }

    fun epochDayForDate(year: Int, monthZeroBased: Int, dayOfMonth: Int): Long {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, monthZeroBased)
            set(Calendar.DAY_OF_MONTH, dayOfMonth)
            set(Calendar.HOUR_OF_DAY, 12)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return epochDayFromMillis(cal.timeInMillis)
    }

    fun currentHourOfDay(): Int {
        return Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    }

    fun hourOfMillis(millis: Long): Int {
        return Calendar.getInstance().apply { timeInMillis = millis }.get(Calendar.HOUR_OF_DAY)
    }
}
