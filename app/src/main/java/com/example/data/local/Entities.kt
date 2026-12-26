package com.example.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "activities")
data class ActivityEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestampMillis: Long,
    val category: String,
    val durationMinutes: Int,
    val trigger: String?,
    val notes: String,
    @ColumnInfo(defaultValue = "NULL") val mood: String? = null,
)

@Entity(tableName = "urges")
data class UrgeEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestampMillis: Long,
    val intensity: Int,
    val trigger: String,
    val resisted: Boolean,
    val notes: String,
    @ColumnInfo(defaultValue = "'RESISTED'") val outcome: String = if (resisted) "RESISTED" else "ACTED",
)

@Entity(tableName = "check_ins")
data class CheckInEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateEpochDay: Long,
    val timestampMillis: Long,
    val mood: String,
    val urgeIntensity: Int,
    val triggersCsv: String,
    val actedOnUrge: Boolean,
    val notes: String,
)

@Entity(tableName = "goals")
data class GoalEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val type: String,
    val targetValue: Int,
    val periodDays: Int,
    val createdAtMillis: Long,
    val isActive: Boolean = true,
    @ColumnInfo(defaultValue = "0") val baselineValue: Int = 0,
    @ColumnInfo(defaultValue = "NULL") val targetCategory: String? = null,
    @ColumnInfo(defaultValue = "'sessions'") val customUnit: String = "sessions",
)

@Entity(tableName = "achievement_unlocks")
data class AchievementUnlockEntity(
    @PrimaryKey val achievementKey: String,
    val unlockedAtMillis: Long,
    val contextNote: String,
)

@Entity(tableName = "reminder_configs")
data class ReminderConfigEntity(
    @PrimaryKey val id: Int = 1,
    val enabled: Boolean = false,
    val hour: Int = 20,
    val minute: Int = 0,
    val quietStartHour: Int = 23,
    val quietEndHour: Int = 8,
    val frequencyDays: Int = 1,
    val categoriesCsv: String = "CHECK_IN,MASCOT",
)
