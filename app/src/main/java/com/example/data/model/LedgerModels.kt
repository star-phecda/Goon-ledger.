package com.example.data.model

import com.example.ui.theme.ThemePreference
import com.squareup.moshi.JsonClass

enum class RoastIntensity(val label: String, val subtitle: String) {
    GENTLE("Gentle", "Friendly teasing, light sarcasm & encouragement"),
    SAVAGE("Savage", "Dry humour, pointed roasts & dramatic observations"),
    UNHINGED("Unhinged", "Exaggerated theatrical chaos & unexpected jokes"),
}

enum class CommentaryFrequency(val label: String, val chancePercent: Int) {
    QUIET("Quiet", 25),
    BALANCED("Balanced", 60),
    CHATTY("Chatty", 100),
}

enum class UrgeOutcome(val label: String) {
    RESISTED("Resisted"),
    PASSED("Passed"),
    ACTED("Acted"),
}

enum class ActivityCategory(val label: String, val discreetLabel: String) {
    CONTENT_SESSION("Media Session", "Screen Session"),
    SOLO_IMPULSE("Solo Habit", "Break Block"),
    LATE_NIGHT_SPIRAL("Late-Night Scroll", "Late Screen Time"),
    OFFLINE_REDIRECT("Offline Redirect", "Offline Focus"),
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

enum class GoalType(val label: String, val description: String, val showsAbstinenceStreak: Boolean) {
    ABSTINENCE_STREAK("Abstinence", "Avoid a chosen activity for consecutive days", true),
    DAILY_LIMIT("Daily Limit", "Stay at or below a daily session cap", false),
    WEEKLY_LIMIT("Weekly Reduction", "Keep weekly sessions below your target/baseline", false),
    CUSTOM_TARGET("Custom Target", "Hit your own resistance or redirect count", false),
}

data class LedgerSettings(
    val themePreference: ThemePreference = ThemePreference.DARK,
    val roastIntensity: RoastIntensity = RoastIntensity.SAVAGE,
    val commentaryFrequency: CommentaryFrequency = CommentaryFrequency.BALANCED,
    val mascotEnabled: Boolean = true,
    val surprisesEnabled: Boolean = true,
    val reducedMotion: Boolean = false,
    val discreetMode: Boolean = false,
    val biometricEnabled: Boolean = false,
    val pinHash: String? = null,
    val pinSalt: String? = null,
    val onboardingComplete: Boolean = false,
    val urgeScaleMax: Int = 10,
    val selectedCategoriesCsv: String = ActivityCategory.entries.joinToString(",") { it.name },
    val offlineRedirectsCount: Int = 0,
) {
    val hasPinEnabled: Boolean get() = !pinHash.isNullOrBlank()
    val enabledCategories: Set<ActivityCategory>
        get() = selectedCategoriesCsv.split(",")
            .mapNotNull { name -> ActivityCategory.entries.firstOrNull { it.name == name.trim() } }
            .ifEmpty { ActivityCategory.entries }
            .toSet()
}

data class AchievementSpec(
    val key: String,
    val title: String,
    val discreetTitle: String,
    val description: String,
    val flavorText: String,
    val badgeCode: String,
    val targetProgress: Int,
)

object AchievementCatalog {
    val all: List<AchievementSpec> = listOf(
        AchievementSpec(
            key = "first_entry",
            title = "First Entry",
            discreetTitle = "First Record",
            description = "Record your first activity entry.",
            flavorText = "History begins with a single mildly awkward timestamp.",
            badgeCode = "01",
            targetProgress = 1,
        ),
        AchievementSpec(
            key = "the_observer",
            title = "The Observer",
            discreetTitle = "Pattern Spotter",
            description = "Record your first urge independently.",
            flavorText = "You noticed the wave before it noticed you. Cute.",
            badgeCode = "02",
            targetProgress = 1,
        ),
        AchievementSpec(
            key = "the_unbothered",
            title = "The Pause Button",
            discreetTitle = "Impulse Paused",
            description = "Resist or let pass at least 1 urge.",
            flavorText = "Don't look at me. I'm not proud of you. ...Fine. A little.",
            badgeCode = "03",
            targetProgress = 1,
        ),
        AchievementSpec(
            key = "touch_grass_dlc",
            title = "Touch Grass DLC",
            discreetTitle = "Offline Expansion",
            description = "Record an offline redirect activity.",
            flavorText = "Turns out the outside world renders at surprisingly high resolution.",
            badgeCode = "04",
            targetProgress = 1,
        ),
        AchievementSpec(
            key = "comeback_arc",
            title = "The Comeback Arc",
            discreetTitle = "Season Two",
            description = "Return to tracking after a setback or gap.",
            flavorText = "An unfortunate chapter. Not the end of the book, though.",
            badgeCode = "05",
            targetProgress = 1,
        ),
        AchievementSpec(
            key = "main_character",
            title = "Main Character Development",
            discreetTitle = "Personal Milestone",
            description = "Reach a 3-day milestone or 3 resisted urges.",
            flavorText = "I've decided you're not entirely hopeless.",
            badgeCode = "06",
            targetProgress = 3,
        ),
        AchievementSpec(
            key = "suspiciously_disciplined",
            title = "Suspiciously Disciplined",
            discreetTitle = "Consistent Protocol",
            description = "Maintain an active goal without exceeding it for 7 tracked days.",
            flavorText = "Your past self is squinting very suspiciously at this chart.",
            badgeCode = "07",
            targetProgress = 7,
        ),
        AchievementSpec(
            key = "urge_bouncer",
            title = "Velvet Rope Bouncer",
            discreetTitle = "Filter Protocol",
            description = "Resist or pass 5 separate urges.",
            flavorText = "Five impulses denied entry without even checking the list.",
            badgeCode = "08",
            targetProgress = 5,
        ),
        AchievementSpec(
            key = "the_historian",
            title = "The Historian",
            discreetTitle = "Archivist",
            description = "Track records across 30 distinct calendar days.",
            flavorText = "Thirty days on file. You've built actual receipts instead of excuses.",
            badgeCode = "09",
            targetProgress = 30,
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
    val mood: String? = null,
    val notes: String,
)

@JsonClass(generateAdapter = true)
data class BackupUrgeDto(
    val id: Long,
    val timestampMillis: Long,
    val intensity: Int,
    val trigger: String,
    val resisted: Boolean,
    val outcome: String? = null,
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
    val baselineValue: Int = 0,
    val targetCategory: String? = null,
    val customUnit: String = "sessions",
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
    val schemaVersion: Int = 2,
    val exportedAtMillis: Long,
    val activities: List<BackupActivityDto>,
    val urges: List<BackupUrgeDto>,
    val checkIns: List<BackupCheckInDto>,
    val goals: List<BackupGoalDto>,
    val achievements: List<BackupAchievementDto>,
)

@JsonClass(generateAdapter = true)
data class EncryptedBackupEnvelope(
    val format: String = "gooner_ledger_encrypted_v1",
    val iterations: Int,
    val saltBase64: String,
    val ivBase64: String,
    val cipherTextBase64: String,
)
