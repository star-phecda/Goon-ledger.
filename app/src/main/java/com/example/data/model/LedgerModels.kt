package com.example.data.model

import com.example.ui.theme.ThemePreference
import com.squareup.moshi.JsonClass

enum class RoastIntensity(val label: String, val subtitle: String) {
    GENTLE("Gentle", "Friendly teasing & steady encouragement"),
    SAVAGE("Savage", "Sharp wit & playfully ruthless commentary"),
    UNHINGED("Unhinged", "Theatrical, dramatic & wildly exaggerated"),
}

enum class ActivityCategory(val label: String, val discreetLabel: String) {
    CONTENT_SESSION("Media Session", "Screen Session"),
    SOLO_IMPULSE("Solo Habit", "Break Block"),
    LATE_NIGHT_SPIRAL("Late-Night Scroll", "Late Screen Time"),
    OFFLINE_REDIRECT("Offline Redirect", "Deep Focus Activity"),
}

enum class TriggerType(val label: String) {
    BOREDOM("Boredom"),
    STRESS("Stress"),
    LATE_NIGHT("Late Night"),
    LONELINESS("Loneliness"),
    PROCRASTINATION("Procrastination"),
    SOCIAL_FEED("Social Feed"),
    FATIGUE("Fatigue"),
    RANDOM_SPARK("Random Spark"),
}

enum class MoodType(val label: String) {
    RESTLESS("Restless"),
    BORED("Bored"),
    STRESSED("Stressed"),
    FOCUSED("Focused"),
    WIRED("Wired"),
    CHILL("Chill"),
    OVERWHELMED("Overwhelmed"),
}

enum class GoalType(val label: String, val description: String) {
    ABSTINENCE_STREAK("Streak Target", "Consecutive days keeping the ledger clean"),
    DAILY_LIMIT("Daily Cap", "Maximum logged sessions per day"),
    WEEKLY_LIMIT("Weekly Budget", "Maximum logged sessions in 7 days"),
    CUSTOM_TARGET("Resistance Target", "Urges resisted within your target window"),
}

data class LedgerSettings(
    val themePreference: ThemePreference = ThemePreference.SYSTEM,
    val roastIntensity: RoastIntensity = RoastIntensity.SAVAGE,
    val surprisesEnabled: Boolean = true,
    val reducedMotion: Boolean = false,
    val discreetMode: Boolean = false,
    val pinHash: String? = null,
    val offlineRedirectsCount: Int = 0,
) {
    val hasPinEnabled: Boolean get() = !pinHash.isNullOrBlank()
}

data class AchievementSpec(
    val key: String,
    val title: String,
    val discreetTitle: String,
    val description: String,
    val flavorText: String,
    val badgeCode: String,
)

object AchievementCatalog {
    val all: List<AchievementSpec> = listOf(
        AchievementSpec(
            key = "the_unbothered",
            title = "The Unbothered",
            discreetTitle = "Steady Hand",
            description = "Logged and resisted at least 1 urge.",
            flavorText = "Impulse knocked. You looked through the peephole and walked away.",
            badgeCode = "01",
        ),
        AchievementSpec(
            key = "main_character",
            title = "Main Character Development",
            discreetTitle = "Plot Progression",
            description = "Reached a 3-day clean streak milestone.",
            flavorText = "Someone call the historians. We have witnessed personal growth.",
            badgeCode = "02",
        ),
        AchievementSpec(
            key = "touch_grass_dlc",
            title = "Touch Grass DLC",
            discreetTitle = "Offline Expansion",
            description = "Completed an offline redirect challenge.",
            flavorText = "Wait, oxygen outside actually exists? Stunning graphics too.",
            badgeCode = "03",
        ),
        AchievementSpec(
            key = "comeback_arc",
            title = "The Comeback Arc",
            discreetTitle = "Season Two",
            description = "Logged a clean check-in or resisted urge after a setback.",
            flavorText = "Every great franchise needs a reboot after an embarrassing sequel.",
            badgeCode = "04",
        ),
        AchievementSpec(
            key = "suspiciously_disciplined",
            title = "Suspiciously Disciplined",
            discreetTitle = "Consistent Protocol",
            description = "Completed 5 daily check-ins while staying within active limits.",
            flavorText = "Who are you and what have you done with last week's decision-making?",
            badgeCode = "05",
        ),
        AchievementSpec(
            key = "fortress_seven",
            title = "Week of Iron",
            discreetTitle = "Seven-Day Sprint",
            description = "Held a 7-day clean streak.",
            flavorText = "Seven straight days. The willpower department wants to frame your chart.",
            badgeCode = "06",
        ),
        AchievementSpec(
            key = "urge_bouncer",
            title = "Velvet Rope Bouncer",
            discreetTitle = "Filter Protocol",
            description = "Resisted 5 separate urges.",
            flavorText = "Five impulses denied at the door without even checking the guest list.",
            badgeCode = "07",
        ),
        AchievementSpec(
            key = "the_historian",
            title = "The Historian",
            discreetTitle = "Archivist",
            description = "Recorded activity or check-ins across 30 distinct calendar days.",
            flavorText = "Thirty days on record. Your biography now has verified footnotes.",
            badgeCode = "08",
        ),
    )
}

@JsonClass(generateAdapter = true)
data class BackupActivityDto(
    val id: Long,
    val timestampMillis: Long,
    val category: String,
    val durationMinutes: Int,
    val trigger: String?,
    val notes: String,
)

@JsonClass(generateAdapter = true)
data class BackupUrgeDto(
    val id: Long,
    val timestampMillis: Long,
    val intensity: Int,
    val trigger: String,
    val resisted: Boolean,
    val notes: String,
)

@JsonClass(generateAdapter = true)
data class BackupCheckInDto(
    val id: Long,
    val dateEpochDay: Long,
    val timestampMillis: Long,
    val mood: String,
    val urgeIntensity: Int,
    val triggersCsv: String,
    val actedOnUrge: Boolean,
    val notes: String,
)

@JsonClass(generateAdapter = true)
data class BackupGoalDto(
    val id: Long,
    val title: String,
    val type: String,
    val targetValue: Int,
    val periodDays: Int,
    val createdAtMillis: Long,
    val isActive: Boolean,
)

@JsonClass(generateAdapter = true)
data class BackupAchievementDto(
    val achievementKey: String,
    val unlockedAtMillis: Long,
    val contextNote: String,
)

@JsonClass(generateAdapter = true)
data class LedgerBackupPayload(
    val schemaVersion: Int = 1,
    val exportedAtMillis: Long,
    val activities: List<BackupActivityDto>,
    val urges: List<BackupUrgeDto>,
    val checkIns: List<BackupCheckInDto>,
    val goals: List<BackupGoalDto>,
    val achievements: List<BackupAchievementDto>,
)
