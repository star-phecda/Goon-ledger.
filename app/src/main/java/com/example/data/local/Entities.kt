package com.example.data.local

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
)

@Entity(tableName = "urges")
data class UrgeEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestampMillis: Long,
    val intensity: Int,
    val trigger: String,
    val resisted: Boolean,
    val notes: String,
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
)

@Entity(tableName = "achievement_unlocks")
data class AchievementUnlockEntity(
    @PrimaryKey val achievementKey: String,
    val unlockedAtMillis: Long,
    val contextNote: String,
)
