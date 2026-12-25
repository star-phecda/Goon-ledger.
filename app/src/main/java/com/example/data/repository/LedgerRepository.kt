package com.example.data.repository

import com.example.data.local.AchievementUnlockEntity
import com.example.data.local.ActivityEntity
import com.example.data.local.CheckInEntity
import com.example.data.local.GoalEntity
import com.example.data.local.LedgerDao
import com.example.data.local.PreferencesManager
import com.example.data.local.UrgeEntity
import com.example.data.model.BackupAchievementDto
import com.example.data.model.BackupActivityDto
import com.example.data.model.BackupCheckInDto
import com.example.data.model.BackupGoalDto
import com.example.data.model.BackupUrgeDto
import com.example.data.model.LedgerBackupPayload
import com.example.data.model.LedgerSettings
import com.example.data.model.RoastIntensity
import com.example.ui.theme.ThemePreference
import com.squareup.moshi.Moshi
import kotlinx.coroutines.flow.Flow

class LedgerRepository(
    private val dao: LedgerDao,
    private val prefs: PreferencesManager,
) {
    private val moshi: Moshi = Moshi.Builder().build()
    private val backupAdapter = moshi.adapter(LedgerBackupPayload::class.java).indent("  ")

    val activities: Flow<List<ActivityEntity>> = dao.observeActivities()
    val urges: Flow<List<UrgeEntity>> = dao.observeUrges()
    val checkIns: Flow<List<CheckInEntity>> = dao.observeCheckIns()
    val goals: Flow<List<GoalEntity>> = dao.observeGoals()
    val achievements: Flow<List<AchievementUnlockEntity>> = dao.observeAchievements()
    val settings: Flow<LedgerSettings> = prefs.settingsFlow

    suspend fun insertActivity(entity: ActivityEntity): Long = dao.insertActivity(entity)
    suspend fun updateActivity(entity: ActivityEntity) = dao.updateActivity(entity)
    suspend fun deleteActivity(entity: ActivityEntity) = dao.deleteActivity(entity)

    suspend fun insertUrge(entity: UrgeEntity): Long = dao.insertUrge(entity)
    suspend fun updateUrge(entity: UrgeEntity) = dao.updateUrge(entity)
    suspend fun deleteUrge(entity: UrgeEntity) = dao.deleteUrge(entity)

    suspend fun insertCheckIn(entity: CheckInEntity): Long = dao.insertCheckIn(entity)
    suspend fun deleteCheckIn(entity: CheckInEntity) = dao.deleteCheckIn(entity)

    suspend fun insertGoal(entity: GoalEntity): Long = dao.insertGoal(entity)
    suspend fun updateGoal(entity: GoalEntity) = dao.updateGoal(entity)
    suspend fun deleteGoal(entity: GoalEntity) = dao.deleteGoal(entity)

    suspend fun unlockAchievement(key: String, contextNote: String) {
        dao.insertAchievement(
            AchievementUnlockEntity(
                achievementKey = key,
                unlockedAtMillis = System.currentTimeMillis(),
                contextNote = contextNote,
            )
        )
    }

    suspend fun setThemePreference(preference: ThemePreference) = prefs.setThemePreference(preference)
    suspend fun setRoastIntensity(intensity: RoastIntensity) = prefs.setRoastIntensity(intensity)
    suspend fun setSurprisesEnabled(enabled: Boolean) = prefs.setSurprisesEnabled(enabled)
    suspend fun setReducedMotion(enabled: Boolean) = prefs.setReducedMotion(enabled)
    suspend fun setDiscreetMode(enabled: Boolean) = prefs.setDiscreetMode(enabled)
    suspend fun setPin(pin: String?) = prefs.setPin(pin)
    suspend fun incrementOfflineRedirects() = prefs.incrementOfflineRedirects()
    fun verifyPin(candidate: String, storedHash: String?): Boolean = prefs.verifyPin(candidate, storedHash)

    suspend fun exportBackupJson(): String {
        val payload = LedgerBackupPayload(
            exportedAtMillis = System.currentTimeMillis(),
            activities = dao.getAllActivitiesOnce().map {
                BackupActivityDto(
                    id = it.id,
                    timestampMillis = it.timestampMillis,
                    category = it.category,
                    durationMinutes = it.durationMinutes,
                    trigger = it.trigger,
                    notes = it.notes,
                )
            },
            urges = dao.getAllUrgesOnce().map {
                BackupUrgeDto(
                    id = it.id,
                    timestampMillis = it.timestampMillis,
                    intensity = it.intensity,
                    trigger = it.trigger,
                    resisted = it.resisted,
                    notes = it.notes,
                )
            },
            checkIns = dao.getAllCheckInsOnce().map {
                BackupCheckInDto(
                    id = it.id,
                    dateEpochDay = it.dateEpochDay,
                    timestampMillis = it.timestampMillis,
                    mood = it.mood,
                    urgeIntensity = it.urgeIntensity,
                    triggersCsv = it.triggersCsv,
                    actedOnUrge = it.actedOnUrge,
                    notes = it.notes,
                )
            },
            goals = dao.getAllGoalsOnce().map {
                BackupGoalDto(
                    id = it.id,
                    title = it.title,
                    type = it.type,
                    targetValue = it.targetValue,
                    periodDays = it.periodDays,
                    createdAtMillis = it.createdAtMillis,
                    isActive = it.isActive,
                )
            },
            achievements = dao.getAllAchievementsOnce().map {
                BackupAchievementDto(
                    achievementKey = it.achievementKey,
                    unlockedAtMillis = it.unlockedAtMillis,
                    contextNote = it.contextNote,
                )
            },
        )
        return backupAdapter.toJson(payload)
    }

    suspend fun importBackupJson(json: String): Result<Int> {
        return runCatching {
            val payload = backupAdapter.fromJson(json)
                ?: error("Backup file is empty or unreadable.")
            val activities = payload.activities.map {
                ActivityEntity(
                    id = 0,
                    timestampMillis = it.timestampMillis,
                    category = it.category,
                    durationMinutes = it.durationMinutes,
                    trigger = it.trigger,
                    notes = it.notes,
                )
            }
            val urges = payload.urges.map {
                UrgeEntity(
                    id = 0,
                    timestampMillis = it.timestampMillis,
                    intensity = it.intensity,
                    trigger = it.trigger,
                    resisted = it.resisted,
                    notes = it.notes,
                )
            }
            val checkIns = payload.checkIns.map {
                CheckInEntity(
                    id = 0,
                    dateEpochDay = it.dateEpochDay,
                    timestampMillis = it.timestampMillis,
                    mood = it.mood,
                    urgeIntensity = it.urgeIntensity,
                    triggersCsv = it.triggersCsv,
                    actedOnUrge = it.actedOnUrge,
                    notes = it.notes,
                )
            }
            val goals = payload.goals.map {
                GoalEntity(
                    id = 0,
                    title = it.title,
                    type = it.type,
                    targetValue = it.targetValue,
                    periodDays = it.periodDays,
                    createdAtMillis = it.createdAtMillis,
                    isActive = it.isActive,
                )
            }
            val achievements = payload.achievements.map {
                AchievementUnlockEntity(
                    achievementKey = it.achievementKey,
                    unlockedAtMillis = it.unlockedAtMillis,
                    contextNote = it.contextNote,
                )
            }
            dao.replaceAllData(activities, urges, checkIns, goals, achievements)
            activities.size + urges.size + checkIns.size + goals.size
        }
    }

    suspend fun clearAllRecords() {
        dao.replaceAllData(emptyList(), emptyList(), emptyList(), emptyList(), emptyList())
    }
}
