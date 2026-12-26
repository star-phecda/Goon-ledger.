package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        ActivityEntity::class,
        UrgeEntity::class,
        CheckInEntity::class,
        GoalEntity::class,
        AchievementUnlockEntity::class,
        ReminderConfigEntity::class,
    ],
    version = 2,
    exportSchema = false,
)
abstract class LedgerDatabase : RoomDatabase() {
    abstract fun ledgerDao(): LedgerDao

    companion object {
        @Volatile
        private var instance: LedgerDatabase? = null

        val MIGRATION_1_2: Migration = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE activities ADD COLUMN mood TEXT DEFAULT NULL")
                db.execSQL("ALTER TABLE urges ADD COLUMN outcome TEXT NOT NULL DEFAULT 'RESISTED'")
                db.execSQL("UPDATE urges SET outcome = CASE WHEN resisted = 1 THEN 'RESISTED' ELSE 'ACTED' END")
                db.execSQL("ALTER TABLE goals ADD COLUMN baselineValue INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE goals ADD COLUMN targetCategory TEXT DEFAULT NULL")
                db.execSQL("ALTER TABLE goals ADD COLUMN customUnit TEXT NOT NULL DEFAULT 'sessions'")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS reminder_configs (
                        id INTEGER NOT NULL PRIMARY KEY,
                        enabled INTEGER NOT NULL,
                        hour INTEGER NOT NULL,
                        minute INTEGER NOT NULL,
                        quietStartHour INTEGER NOT NULL,
                        quietEndHour INTEGER NOT NULL,
                        frequencyDays INTEGER NOT NULL,
                        categoriesCsv TEXT NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        fun getInstance(context: Context): LedgerDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    LedgerDatabase::class.java,
                    "gooner_ledger.db",
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { instance = it }
            }
        }
    }
}
