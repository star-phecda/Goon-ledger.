package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface LedgerDao {
    @Query("SELECT * FROM activities ORDER BY timestampMillis DESC")
    fun observeActivities(): Flow<List<ActivityEntity>>

    @Query("SELECT * FROM urges ORDER BY timestampMillis DESC")
    fun observeUrges(): Flow<List<UrgeEntity>>

    @Query("SELECT * FROM check_ins ORDER BY timestampMillis DESC")
    fun observeCheckIns(): Flow<List<CheckInEntity>>

    @Query("SELECT * FROM goals ORDER BY isActive DESC, createdAtMillis DESC")
    fun observeGoals(): Flow<List<GoalEntity>>

    @Query("SELECT * FROM achievement_unlocks ORDER BY unlockedAtMillis DESC")
    fun observeAchievements(): Flow<List<AchievementUnlockEntity>>

    @Query("SELECT * FROM reminder_configs WHERE id = 1")
    fun observeReminderConfig(): Flow<ReminderConfigEntity?>

    @Query("SELECT * FROM reminder_configs WHERE id = 1")
    suspend fun getReminderConfigOnce(): ReminderConfigEntity?

    @Query("SELECT * FROM activities ORDER BY timestampMillis DESC")
    suspend fun getAllActivitiesOnce(): List<ActivityEntity>

    @Query("SELECT * FROM urges ORDER BY timestampMillis DESC")
    suspend fun getAllUrgesOnce(): List<UrgeEntity>

    @Query("SELECT * FROM check_ins ORDER BY timestampMillis DESC")
    suspend fun getAllCheckInsOnce(): List<CheckInEntity>

    @Query("SELECT * FROM goals ORDER BY createdAtMillis DESC")
    suspend fun getAllGoalsOnce(): List<GoalEntity>

    @Query("SELECT * FROM achievement_unlocks ORDER BY unlockedAtMillis DESC")
    suspend fun getAllAchievementsOnce(): List<AchievementUnlockEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertActivity(entity: ActivityEntity): Long

    @Update
    suspend fun updateActivity(entity: ActivityEntity)

    @Delete
    suspend fun deleteActivity(entity: ActivityEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUrge(entity: UrgeEntity): Long

    @Update
    suspend fun updateUrge(entity: UrgeEntity)

    @Delete
    suspend fun deleteUrge(entity: UrgeEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCheckIn(entity: CheckInEntity): Long

    @Update
    suspend fun updateCheckIn(entity: CheckInEntity)

    @Delete
    suspend fun deleteCheckIn(entity: CheckInEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGoal(entity: GoalEntity): Long

    @Update
    suspend fun updateGoal(entity: GoalEntity)

    @Delete
    suspend fun deleteGoal(entity: GoalEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAchievement(entity: AchievementUnlockEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertReminderConfig(config: ReminderConfigEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertActivities(items: List<ActivityEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUrges(items: List<UrgeEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCheckIns(items: List<CheckInEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGoals(items: List<GoalEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAchievements(items: List<AchievementUnlockEntity>)

    @Query("DELETE FROM activities")
    suspend fun clearActivities()

    @Query("DELETE FROM urges")
    suspend fun clearUrges()

    @Query("DELETE FROM check_ins")
    suspend fun clearCheckIns()

    @Query("DELETE FROM goals")
    suspend fun clearGoals()

    @Query("DELETE FROM achievement_unlocks")
    suspend fun clearAchievements()

    @Transaction
    suspend fun replaceAllData(
        activities: List<ActivityEntity>,
        urges: List<UrgeEntity>,
        checkIns: List<CheckInEntity>,
        goals: List<GoalEntity>,
        achievements: List<AchievementUnlockEntity>,
    ) {
        clearActivities()
        clearUrges()
        clearCheckIns()
        clearGoals()
        clearAchievements()
        if (activities.isNotEmpty()) insertActivities(activities)
        if (urges.isNotEmpty()) insertUrges(urges)
        if (checkIns.isNotEmpty()) insertCheckIns(checkIns)
        if (goals.isNotEmpty()) insertGoals(goals)
        if (achievements.isNotEmpty()) insertAchievements(achievements)
    }
}
