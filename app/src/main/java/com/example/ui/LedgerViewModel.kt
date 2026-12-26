package com.example.ui

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.AchievementUnlockEntity
import com.example.data.local.ActivityEntity
import com.example.data.local.CheckInEntity
import com.example.data.local.GoalEntity
import com.example.data.local.ReminderConfigEntity
import com.example.data.local.UrgeEntity
import com.example.data.model.AchievementSpec
import com.example.data.model.ActivityCategory
import com.example.data.model.CommentaryFrequency
import com.example.data.model.GoalType
import com.example.data.model.LedgerSettings
import com.example.data.model.MoodType
import com.example.data.model.RoastIntensity
import com.example.data.model.UrgeOutcome
import com.example.data.repository.LedgerRepository
import com.example.domain.AchievementEvaluator
import com.example.domain.AnalyticsEngine
import com.example.domain.DateUtils
import com.example.domain.LedgerStats
import com.example.domain.PersonalityEngine
import com.example.domain.PersonalityMessage
import com.example.domain.ReactionEvent
import com.example.notifications.ReminderScheduler
import com.example.ui.components.MascotExpression
import com.example.ui.theme.ThemePreference
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class LedgerUiState(
    val isLoading: Boolean = true,
    val settings: LedgerSettings = LedgerSettings(),
    val reminderConfig: ReminderConfigEntity = ReminderConfigEntity(),
    val isUnlocked: Boolean = false,
    val pinError: String? = null,
    val activities: List<ActivityEntity> = emptyList(),
    val urges: List<UrgeEntity> = emptyList(),
    val checkIns: List<CheckInEntity> = emptyList(),
    val goals: List<GoalEntity> = emptyList(),
    val unlockedAchievements: List<AchievementUnlockEntity> = emptyList(),
    val stats: LedgerStats = AnalyticsEngine.compute(emptyList(), emptyList(), emptyList(), emptyList()),
    val bannerMessage: PersonalityMessage = PersonalityEngine.react(ReactionEvent.EMPTY_LEDGER, RoastIntensity.SAVAGE),
    val activeReactionDialog: PersonalityMessage? = null,
    val showRoastStage: Boolean = false,
    val roastMessage: PersonalityMessage? = null,
    val newlyUnlockedBadge: AchievementSpec? = null,
    val surpriseMessage: String? = null,
    val surpriseExpression: MascotExpression = MascotExpression.CURIOUS,
    val suggestLogActivityAfterUrge: UrgeEntity? = null,
)

class LedgerViewModel(
    private val appContext: Application,
    private val repository: LedgerRepository,
) : ViewModel() {

    private val isUnlockedState = MutableStateFlow(false)
    private val pinErrorState = MutableStateFlow<String?>(null)
    private val activeReactionState = MutableStateFlow<PersonalityMessage?>(null)
    private val showRoastStageState = MutableStateFlow(false)
    private val roastMessageState = MutableStateFlow<PersonalityMessage?>(null)
    private val newlyUnlockedBadgeState = MutableStateFlow<AchievementSpec?>(null)
    private val surpriseState = MutableStateFlow<Pair<String, MascotExpression>?>(null)
    private val roastSeedState = MutableStateFlow(0)
    private val suggestActivityUrgeState = MutableStateFlow<UrgeEntity?>(null)
    private val lastAmbientTimestamp = MutableStateFlow(0L)

    private val _snackbarEvents = MutableSharedFlow<String>()
    val snackbarEvents: SharedFlow<String> = _snackbarEvents.asSharedFlow()

    private val dataFlow = combine(
        repository.activities,
        repository.urges,
        repository.checkIns,
        repository.goals,
        repository.achievements,
    ) { activities, urges, checkIns, goals, achievements ->
        Quint(activities, urges, checkIns, goals, achievements)
    }

    private val metaFlow = combine(
        repository.settings,
        repository.reminderConfig,
        isUnlockedState,
        pinErrorState,
        activeReactionState,
    ) { settings, reminder, unlocked, pinErr, reaction ->
        MetaState(settings, reminder ?: ReminderConfigEntity(), unlocked, pinErr, reaction)
    }

    private val overlayFlow = combine(
        newlyUnlockedBadgeState,
        surpriseState,
        showRoastStageState,
        roastMessageState,
        suggestActivityUrgeState,
    ) { badge, surprise, showRoast, roastMsg, urgeSuggest ->
        OverlayState(badge, surprise, showRoast, roastMsg, urgeSuggest)
    }

    val uiState: StateFlow<LedgerUiState> = combine(
        dataFlow,
        metaFlow,
        overlayFlow,
        roastSeedState,
    ) { data, meta, overlay, seed ->
        val stats = AnalyticsEngine.compute(
            activities = data.activities,
            urges = data.urges,
            checkIns = data.checkIns,
            goals = data.goals,
        )
        val effectiveUnlocked = if (!meta.settings.hasPinEnabled && !meta.settings.biometricEnabled) true else meta.unlocked
        val banner = PersonalityEngine.bannerCommentary(
            stats = stats,
            intensity = meta.settings.roastIntensity,
            discreetMode = meta.settings.discreetMode,
            seed = seed,
        )
        LedgerUiState(
            isLoading = false,
            settings = meta.settings,
            reminderConfig = meta.reminderConfig,
            isUnlocked = effectiveUnlocked,
            pinError = meta.pinError,
            activities = data.activities,
            urges = data.urges,
            checkIns = data.checkIns,
            goals = data.goals,
            unlockedAchievements = data.achievements,
            stats = stats,
            bannerMessage = banner,
            activeReactionDialog = meta.reaction,
            showRoastStage = overlay.showRoastStage,
            roastMessage = overlay.roastMessage,
            newlyUnlockedBadge = overlay.badge,
            surpriseMessage = if (meta.settings.surprisesEnabled) overlay.surprise?.first else null,
            surpriseExpression = overlay.surprise?.second ?: MascotExpression.CURIOUS,
            suggestLogActivityAfterUrge = overlay.suggestUrge,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = LedgerUiState(),
    )

    init {
        viewModelScope.launch {
            combine(
                repository.activities,
                repository.urges,
                repository.checkIns,
                repository.goals,
                repository.achievements,
                repository.settings,
            ) { values ->
                @Suppress("UNCHECKED_CAST")
                val activities = values[0] as List<ActivityEntity>
                @Suppress("UNCHECKED_CAST")
                val urges = values[1] as List<UrgeEntity>
                @Suppress("UNCHECKED_CAST")
                val checkIns = values[2] as List<CheckInEntity>
                @Suppress("UNCHECKED_CAST")
                val goals = values[3] as List<GoalEntity>
                @Suppress("UNCHECKED_CAST")
                val unlocks = values[4] as List<AchievementUnlockEntity>
                val settings = values[5] as LedgerSettings
                val stats = AnalyticsEngine.compute(activities, urges, checkIns, goals)
                AchievementEvaluator.findNewlyUnlocked(
                    stats = stats,
                    activities = activities,
                    urges = urges,
                    checkIns = checkIns,
                    offlineRedirectsCount = settings.offlineRedirectsCount,
                    existingUnlocks = unlocks,
                )
            }.collect { newlyEarned ->
                if (newlyEarned.isNotEmpty()) {
                    newlyEarned.forEach { (spec, note) ->
                        repository.unlockAchievement(spec.key, note)
                    }
                    newlyUnlockedBadgeState.value = newlyEarned.first().first
                }
            }
        }
    }

    fun submitPinAttempt(pin: String) {
        val s = uiState.value.settings
        if (repository.verifyPin(pin, s.pinHash, s.pinSalt)) {
            pinErrorState.value = null
            isUnlockedState.value = true
        } else {
            pinErrorState.value = "Incorrect PIN. Try again."
        }
    }

    fun unlockWithBiometric() {
        pinErrorState.value = null
        isUnlockedState.value = true
    }

    fun lockNow() {
        if (uiState.value.settings.hasPinEnabled || uiState.value.settings.biometricEnabled) {
            isUnlockedState.value = false
        }
    }

    fun openRoastMe() {
        val seed = roastSeedState.value + 1
        roastSeedState.value = seed
        val state = uiState.value
        roastMessageState.value = PersonalityEngine.generateDataGroundedRoast(
            stats = state.stats,
            intensity = state.settings.roastIntensity,
            discreetMode = state.settings.discreetMode,
            seed = seed,
        )
        showRoastStageState.value = true
    }

    fun nextRoast() {
        openRoastMe()
    }

    fun dismissRoastStage() {
        showRoastStageState.value = false
    }

    fun triggerSectionSurprise(section: String) {
        val state = uiState.value
        if (!state.settings.surprisesEnabled || !state.settings.mascotEnabled) return
        val now = System.currentTimeMillis()
        // Cooldown prevents repetitive ambient commentary
        if (now - lastAmbientTimestamp.value < 25_000L && state.settings.commentaryFrequency != CommentaryFrequency.CHATTY) {
            return
        }
        val seed = roastSeedState.value + section.hashCode() + (now % 100).toInt()
        if ((seed % 100) < state.settings.commentaryFrequency.chancePercent) {
            lastAmbientTimestamp.value = now
            surpriseState.value = PersonalityEngine.ambientWhisper(section, state.settings.roastIntensity, seed)
        }
    }

    fun dismissSurprise() {
        surpriseState.value = null
    }

    fun dismissReactionDialog() {
        activeReactionState.value = null
    }

    fun dismissBadgeDialog() {
        newlyUnlockedBadgeState.value = null
    }

    fun dismissSuggestActivityDialog() {
        suggestActivityUrgeState.value = null
    }

    fun completeOnboarding(
        categories: Set<ActivityCategory>,
        initialGoal: Pair<GoalType, Int>?,
        intensity: RoastIntensity,
        theme: ThemePreference,
        pin: String?,
        biometricEnabled: Boolean,
    ) {
        viewModelScope.launch {
            repository.setSelectedCategories(categories)
            repository.setRoastIntensity(intensity)
            repository.setThemePreference(theme)
            if (!pin.isNullOrBlank()) repository.setPin(pin)
            repository.setBiometricEnabled(biometricEnabled)
            if (initialGoal != null) {
                repository.insertGoal(
                    GoalEntity(
                        title = initialGoal.first.label,
                        type = initialGoal.first.name,
                        targetValue = initialGoal.second.coerceAtLeast(1),
                        periodDays = if (initialGoal.first == GoalType.WEEKLY_LIMIT) 7 else 1,
                        createdAtMillis = System.currentTimeMillis(),
                        isActive = true,
                    )
                )
            }
            repository.setOnboardingComplete(true)
            isUnlockedState.value = true
        }
    }

    fun skipOnboarding() {
        viewModelScope.launch {
            repository.setOnboardingComplete(true)
            isUnlockedState.value = true
        }
    }

    /**
     * Keeps DailyCheckIn strictly separate from ActivityEntity and UrgeEntity.
     */
    fun submitDailyCheckIn(
        mood: MoodType,
        urgeIntensity: Int,
        triggers: List<String>,
        actedOnUrge: Boolean,
        notes: String,
    ) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val today = DateUtils.todayEpochDay()
            repository.insertCheckIn(
                CheckInEntity(
                    dateEpochDay = today,
                    timestampMillis = now,
                    mood = mood.name,
                    urgeIntensity = urgeIntensity,
                    triggersCsv = triggers.joinToString(", "),
                    actedOnUrge = actedOnUrge,
                    notes = notes.trim(),
                )
            )
            val event = if (actedOnUrge) ReactionEvent.CHECK_IN_ACTED else ReactionEvent.CHECK_IN_CLEAN
            val settings = uiState.value.settings
            activeReactionState.value = PersonalityEngine.react(
                event = event,
                intensity = settings.roastIntensity,
                discreetMode = settings.discreetMode,
                seed = (now % 97).toInt(),
            )
            _snackbarEvents.emit("Daily check-in saved")
        }
    }

    fun saveActivity(
        existingId: Long? = null,
        timestampMillis: Long,
        category: ActivityCategory,
        durationMinutes: Int,
        trigger: String?,
        mood: String?,
        notes: String,
    ) {
        viewModelScope.launch {
            val hadStreak = uiState.value.stats.currentStreakDays > 0
            val entity = ActivityEntity(
                id = existingId ?: 0L,
                timestampMillis = timestampMillis,
                category = category.name,
                durationMinutes = durationMinutes.coerceAtLeast(1),
                trigger = trigger?.takeIf { it.isNotBlank() },
                notes = notes.trim(),
                mood = mood?.takeIf { it.isNotBlank() },
            )
            if (existingId != null && existingId > 0L) {
                repository.updateActivity(entity)
                _snackbarEvents.emit("Activity updated")
            } else {
                repository.insertActivity(entity)
                if (category == ActivityCategory.OFFLINE_REDIRECT) {
                    repository.incrementOfflineRedirects()
                }
                val settings = uiState.value.settings
                val event = when {
                    category == ActivityCategory.OFFLINE_REDIRECT -> ReactionEvent.OFFLINE_REDIRECT_DONE
                    hadStreak -> ReactionEvent.STREAK_BROKEN
                    else -> ReactionEvent.CHECK_IN_ACTED
                }
                activeReactionState.value = PersonalityEngine.react(
                    event = event,
                    intensity = settings.roastIntensity,
                    discreetMode = settings.discreetMode,
                    seed = (timestampMillis % 89).toInt(),
                )
                _snackbarEvents.emit("Activity logged")
            }
        }
    }

    fun deleteActivity(entity: ActivityEntity) {
        viewModelScope.launch {
            repository.deleteActivity(entity)
            _snackbarEvents.emit("Activity deleted")
        }
    }

    /**
     * Tracks urges independently from activities.
     * Resisted/passed urges NEVER insert an ActivityEntity.
     * If outcome == ACTED, optionally offers a prompt to log the activity separately.
     */
    fun saveUrge(
        existingId: Long? = null,
        timestampMillis: Long,
        intensity: Int,
        trigger: String,
        outcome: UrgeOutcome,
        notes: String,
    ) {
        viewModelScope.launch {
            val isResisted = outcome != UrgeOutcome.ACTED
            val entity = UrgeEntity(
                id = existingId ?: 0L,
                timestampMillis = timestampMillis,
                intensity = intensity.coerceIn(1, uiState.value.settings.urgeScaleMax),
                trigger = trigger.ifBlank { "Random Spark" },
                resisted = isResisted,
                notes = notes.trim(),
                outcome = outcome.name,
            )
            if (existingId != null && existingId > 0L) {
                repository.updateUrge(entity)
                _snackbarEvents.emit("Urge updated")
            } else {
                val id = repository.insertUrge(entity)
                val settings = uiState.value.settings
                if (isResisted) {
                    activeReactionState.value = PersonalityEngine.react(
                        event = ReactionEvent.URGE_RESISTED,
                        intensity = settings.roastIntensity,
                        discreetMode = settings.discreetMode,
                        seed = (timestampMillis % 73).toInt(),
                    )
                    _snackbarEvents.emit("Urge ${outcome.label.lowercase()} and logged")
                } else {
                    suggestActivityUrgeState.value = entity.copy(id = id)
                    _snackbarEvents.emit("Urge logged")
                }
            }
        }
    }

    fun deleteUrge(entity: UrgeEntity) {
        viewModelScope.launch {
            repository.deleteUrge(entity)
            _snackbarEvents.emit("Urge deleted")
        }
    }

    fun deleteCheckIn(entity: CheckInEntity) {
        viewModelScope.launch {
            repository.deleteCheckIn(entity)
            _snackbarEvents.emit("Check-in deleted")
        }
    }

    /**
     * Urge Shield completion logs an independent resisted UrgeEntity — never a fake activity!
     */
    fun recordShieldResult(outcome: UrgeOutcome, challengeTitle: String, reflection: String) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val noteText = buildString {
                if (challengeTitle.isNotBlank()) append("Redirect: $challengeTitle")
                if (reflection.isNotBlank()) {
                    if (isNotEmpty()) append(" · ")
                    append(reflection.trim())
                }
            }
            repository.insertUrge(
                UrgeEntity(
                    timestampMillis = now,
                    intensity = 7.coerceAtMost(uiState.value.settings.urgeScaleMax),
                    trigger = "Urge Shield",
                    resisted = outcome != UrgeOutcome.ACTED,
                    notes = noteText,
                    outcome = outcome.name,
                )
            )
            if (outcome != UrgeOutcome.ACTED) {
                repository.incrementOfflineRedirects()
                activeReactionState.value = PersonalityEngine.react(
                    event = ReactionEvent.OFFLINE_REDIRECT_DONE,
                    intensity = uiState.value.settings.roastIntensity,
                    discreetMode = uiState.value.settings.discreetMode,
                    seed = challengeTitle.length,
                )
                _snackbarEvents.emit("Wave passed · Recorded as ${outcome.label.lowercase()}")
            } else {
                _snackbarEvents.emit("Recorded honestly in Urge history")
            }
        }
    }

    fun saveGoal(
        title: String,
        type: GoalType,
        targetValue: Int,
        periodDays: Int,
        baselineValue: Int = 0,
        targetCategory: ActivityCategory? = null,
        customUnit: String = "sessions",
    ) {
        viewModelScope.launch {
            repository.insertGoal(
                GoalEntity(
                    title = title.trim().ifBlank { type.label },
                    type = type.name,
                    targetValue = targetValue.coerceAtLeast(1),
                    periodDays = periodDays.coerceAtLeast(1),
                    createdAtMillis = System.currentTimeMillis(),
                    isActive = true,
                    baselineValue = baselineValue.coerceAtLeast(0),
                    targetCategory = targetCategory?.name,
                    customUnit = customUnit.ifBlank { "sessions" },
                )
            )
            activeReactionState.value = PersonalityEngine.react(
                event = ReactionEvent.GOAL_CREATED,
                intensity = uiState.value.settings.roastIntensity,
                discreetMode = uiState.value.settings.discreetMode,
            )
            _snackbarEvents.emit("Goal activated")
        }
    }

    fun toggleGoalActive(goal: GoalEntity) {
        viewModelScope.launch { repository.updateGoal(goal.copy(isActive = !goal.isActive)) }
    }

    fun deleteGoal(goal: GoalEntity) {
        viewModelScope.launch {
            repository.deleteGoal(goal)
            _snackbarEvents.emit("Goal deleted")
        }
    }

    fun updateReminderConfig(config: ReminderConfigEntity) {
        viewModelScope.launch {
            repository.saveReminderConfig(config)
            ReminderScheduler.syncSchedule(appContext, config)
            _snackbarEvents.emit(if (config.enabled) "Local reminders updated" else "Reminders disabled")
        }
    }

    fun setThemePreference(preference: ThemePreference) {
        viewModelScope.launch { repository.setThemePreference(preference) }
    }

    fun setRoastIntensity(intensity: RoastIntensity) {
        viewModelScope.launch {
            repository.setRoastIntensity(intensity)
            _snackbarEvents.emit("Humour mode: ${intensity.label}")
        }
    }

    fun setCommentaryFrequency(frequency: CommentaryFrequency) {
        viewModelScope.launch { repository.setCommentaryFrequency(frequency) }
    }

    fun setMascotEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.setMascotEnabled(enabled) }
    }

    fun setSurprisesEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.setSurprisesEnabled(enabled) }
    }

    fun setReducedMotion(enabled: Boolean) {
        viewModelScope.launch { repository.setReducedMotion(enabled) }
    }

    fun setDiscreetMode(enabled: Boolean) {
        viewModelScope.launch { repository.setDiscreetMode(enabled) }
    }

    fun setBiometricEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.setBiometricEnabled(enabled) }
    }

    fun setUrgeScaleMax(max: Int) {
        viewModelScope.launch { repository.setUrgeScaleMax(max) }
    }

    fun updatePin(newPin: String?) {
        viewModelScope.launch {
            repository.setPin(newPin)
            isUnlockedState.value = true
            _snackbarEvents.emit(if (newPin.isNullOrBlank()) "PIN lock disabled" else "PIN lock saved")
        }
    }

    suspend fun exportBackupJson(passphrase: String? = null): Result<String> {
        return runCatching { repository.exportBackupJson(passphrase) }
    }

    fun isEncryptedBackup(rawJson: String): Boolean = repository.isEncryptedBackup(rawJson)

    fun importBackupJson(rawJson: String, passphrase: String? = null) {
        viewModelScope.launch {
            val result = repository.importBackupJson(rawJson, passphrase)
            result.onSuccess { count ->
                _snackbarEvents.emit("Restored $count records safely")
            }.onFailure { err ->
                _snackbarEvents.emit("Restore failed: ${err.message ?: "Invalid file or passphrase"}")
            }
        }
    }

    fun clearAllData() {
        viewModelScope.launch {
            repository.clearAllRecords()
            _snackbarEvents.emit("All local records erased")
        }
    }

    private data class Quint(
        val activities: List<ActivityEntity>,
        val urges: List<UrgeEntity>,
        val checkIns: List<CheckInEntity>,
        val goals: List<GoalEntity>,
        val achievements: List<AchievementUnlockEntity>,
    )

    private data class MetaState(
        val settings: LedgerSettings,
        val reminderConfig: ReminderConfigEntity,
        val unlocked: Boolean,
        val pinError: String?,
        val reaction: PersonalityMessage?,
    )

    private data class OverlayState(
        val badge: AchievementSpec?,
        val surprise: Pair<String, MascotExpression>?,
        val showRoastStage: Boolean,
        val roastMessage: PersonalityMessage?,
        val suggestUrge: UrgeEntity?,
    )
}

class LedgerViewModelFactory(
    private val appContext: Application,
    private val repository: LedgerRepository,
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(LedgerViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return LedgerViewModel(appContext, repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
