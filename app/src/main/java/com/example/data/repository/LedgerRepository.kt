package com.example.data.repository

import com.example.data.local.AchievementUnlockEntity
import com.example.data.local.ActivityEntity
import com.example.data.local.CheckInEntity
import com.example.data.local.CryptoSecurityManager
import com.example.data.local.GoalEntity
import com.example.data.local.LedgerDao
import com.example.data.local.PreferencesManager
import com.example.data.local.ReminderConfigEntity
import com.example.data.local.UrgeEntity
import com.example.data.model.ActivityCategory
import com.example.data.model.BackupAchievementDto
import com.example.data.model.BackupActivityDto
import com.example.data.model.BackupCheckInDto
import com.example.data.model.BackupGoalDto
import com.example.data.model.BackupUrgeDto
import com.example.data.model.CommentaryFrequency
import com.example.data.model.EncryptedBackupEnvelope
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
    private val encryptedAdapter = moshi.adapter(EncryptedBackupEnvelope::class.java).indent("  ")

    val activities: Flow<List<ActivityEntity>> = dao.observeActivities()
    val urges: Flow<List<UrgeEntity>> = dao.observeUrges()
    val checkIns: Flow<List<CheckInEntity>> = dao.observeCheckIns()
    val goals: Flow<List<GoalEntity>> = dao.observeGoals()
    val achievements: Flow<List<AchievementUnlockEntity>> = dao.observeAchievements()
    val reminderConfig: Flow<ReminderConfigEntity?> = dao.observeReminderConfig()
    val settings: Flow<LedgerSettings> = prefs.settingsFlow

    suspend fun insertActivity(entity: ActivityEntity): Long = dao.insertActivity(entity)
    suspend fun updateActivity(entity: ActivityEntity) = dao.updateActivity(entity)
    suspend fun deleteActivity(entity: ActivityEntity) = dao.deleteActivity(entity)

    suspend fun insertUrge(entity: UrgeEntity): Long = dao.insertUrge(entity)
    suspend fun updateUrge(entity: UrgeEntity) = dao.updateUrge(entity)
    suspend fun deleteUrge(entity: UrgeEntity) = dao.deleteUrge(entity)

    suspend fun insertCheckIn(entity: CheckInEntity): Long = dao.insertCheckIn(entity)
    suspend fun updateCheckIn(entity: CheckInEntity) = dao.updateCheckIn(entity)
    suspend fun deleteCheckIn(entity: CheckInEntity) = dao.deleteCheckIn(entity)

    suspend fun insertGoal(entity: GoalEntity): Long = dao.insertGoal(entity)
    suspend fun updateGoal(entity: GoalEntity) = dao.updateGoal(entity)
    suspend fun deleteGoal(entity: GoalEntity) = dao.deleteGoal(entity)

    suspend fun saveReminderConfig(config: ReminderConfigEntity) = dao.upsertReminderConfig(config)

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
    suspend fun setCommentaryFrequency(frequency: CommentaryFrequency) = prefs.setCommentaryFrequency(frequency)
    suspend fun setMascotEnabled(enabled: Boolean) = prefs.setMascotEnabled(enabled)
    suspend fun setSurprisesEnabled(enabled: Boolean) = prefs.setSurprisesEnabled(enabled)
    suspend fun setReducedMotion(enabled: Boolean) = prefs.setReducedMotion(enabled)
    suspend fun setDiscreetMode(enabled: Boolean) = prefs.setDiscreetMode(enabled)
    suspend fun setBiometricEnabled(enabled: Boolean) = prefs.setBiometricEnabled(enabled)
    suspend fun setOnboardingComplete(done: Boolean) = prefs.setOnboardingComplete(done)
    suspend fun setSelectedCategories(categories: Set<ActivityCategory>) = prefs.setSelectedCategories(categories)
    suspend fun setUrgeScaleMax(max: Int) = prefs.setUrgeScaleMax(max)
    suspend fun setPin(pin: String?) = prefs.setPin(pin)
    suspend fun incrementOfflineRedirects() = prefs.incrementOfflineRedirects()
    fun verifyPin(candidate: String, storedHash: String?, storedSalt: String?): Boolean =
        prefs.verifyPin(candidate, storedHash, storedSalt)

    suspend fun exportBackupJson(passphrase: String? = null): String {
        val payload = LedgerBackupPayload(
            schemaVersion = 2,
            exportedAtMillis = System.currentTimeMillis(),
            activities = dao.getAllActivitiesOnce().map {
                BackupActivityDto(
                    id = it.id,
                    timestampMillis = it.timestampMillis,
                    category = it.category,
                    durationMinutes = it.durationMinutes,
                    trigger = it.trigger,
                    mood = it.mood,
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
                    outcome = it.outcome,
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
                    baselineValue = it.baselineValue,
                    targetCategory = it.targetCategory,
                    customUnit = it.customUnit,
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
        val plain = backupAdapter.toJson(payload)
        return if (!passphrase.isNullOrBlank()) {
            val env = CryptoSecurityManager.encryptWithPassphrase(plain, passphrase)
            encryptedAdapter.toJson(env)
        } else {
            plain
        }
    }

    fun isEncryptedBackup(rawJson: String): Boolean {
        return rawJson.contains("\"gooner_ledger_encrypted_v1\"")
    }

    suspend fun importBackupJson(rawJson: String, passphrase: String? = null): Result<Int> {
        return runCatching {
            val plainJson = if (isEncryptedBackup(rawJson)) {
                require(!passphrase.isNullOrBlank()) { "Passphrase required to unlock encrypted backup." }
                val envelope = encryptedAdapter.fromJson(rawJson)
                    ?: error("Encrypted backup envelope is invalid.")
                CryptoSecurityManager.decryptWithPassphrase(envelope, passphrase)
            } else {
                rawJson
            }

            val payload = backupAdapter.fromJson(plainJson)
                ?: error("Backup file is empty or unreadable.")

            val activities = payload.activities.map {
                ActivityEntity(
                    id = 0,
                    timestampMillis = it.timestampMillis,
                    category = it.category,
                    durationMinutes = it.durationMinutes,
                    trigger = it.trigger,
                    notes = it.notes,
                    mood = it.mood,
                )
            }
            val urges = payload.urges.map {
                val resolvedOutcome = it.outcome ?: if (it.resisted) "RESISTED" else "ACTED"
                UrgeEntity(
                    id = 0,
                    timestampMillis = it.timestampMillis,
                    intensity = it.intensity,
                    trigger = it.trigger,
                    resisted = resolvedOutcome != "ACTED",
                    notes = it.notes,
                    outcome = resolvedOutcome,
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
                    baselineValue = it.baselineValue,
                    targetCategory = it.targetCategory,
                    customUnit = it.customUnit,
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
