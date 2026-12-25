package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.AchievementUnlockEntity
import com.example.data.local.ActivityEntity
import com.example.data.local.CheckInEntity
import com.example.data.local.GoalEntity
import com.example.data.local.UrgeEntity
import com.example.data.model.AchievementSpec
import com.example.data.model.ActivityCategory
import com.example.data.model.GoalType
import com.example.data.model.LedgerSettings
import com.example.data.model.MoodType
import com.example.data.model.RoastIntensity
import com.example.data.repository.LedgerRepository
import com.example.domain.AchievementEvaluator
import com.example.domain.AnalyticsEngine
import com.example.domain.DateUtils
import com.example.domain.LedgerStats
import com.example.domain.PersonalityEngine
import com.example.domain.PersonalityMessage
import com.example.domain.ReactionEvent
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
    val newlyUnlockedBadge: AchievementSpec? = null,
    val surpriseMessage: String? = null,
)

class LedgerViewModel(private val repository: LedgerRepository) : ViewModel() {

    private val isUnlockedState = MutableStateFlow(false)
    private val pinErrorState = MutableStateFlow<String?>(null)
    private val activeReactionState = MutableStateFlow<PersonalityMessage?>(null)
    private val newlyUnlockedBadgeState = MutableStateFlow<AchievementSpec?>(null)
    private val surpriseMessageState = MutableStateFlow<String?>(null)
    private val roastSeedState = MutableStateFlow(0)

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
        isUnlockedState,
        pinErrorState,
        activeReactionState,
        newlyUnlockedBadgeState,
    ) { settings, unlocked, pinErr, reaction, badge ->
        MetaState(settings, unlocked, pinErr, reaction, badge)
    }

    val uiState: StateFlow<LedgerUiState> = combine(
        dataFlow,
        metaFlow,
        surpriseMessageState,
        roastSeedState,
    ) { data, meta, surprise, seed ->
        val stats = AnalyticsEngine.compute(
            activities = data.activities,
            urges = data.urges,
            checkIns = data.checkIns,
            goals = data.goals,
        )
        val effectiveUnlocked = if (!meta.settings.hasPinEnabled) true else meta.unlocked
        val banner = PersonalityEngine.bannerCommentary(
            stats = stats,
            intensity = meta.settings.roastIntensity,
            discreetMode = meta.settings.discreetMode,
            seed = seed,
        )
        LedgerUiState(
            isLoading = false,
            settings = meta.settings,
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
            newlyUnlockedBadge = meta.badge,
            surpriseMessage = if (meta.settings.surprisesEnabled) surprise else null,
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
        val currentHash = uiState.value.settings.pinHash
        if (repository.verifyPin(pin, currentHash)) {
            pinErrorState.value = null
            isUnlockedState.value = true
        } else {
            pinErrorState.value = "Incorrect PIN. Try again."
        }
    }

    fun lockNow() {
        if (uiState.value.settings.hasPinEnabled) {
            isUnlockedState.value = false
        }
    }

    fun triggerRoastMe() {
        val seed = roastSeedState.value + 1
        roastSeedState.value = seed
        val state = uiState.value
        activeReactionState.value = PersonalityEngine.generateDataGroundedRoast(
            stats = state.stats,
            intensity = state.settings.roastIntensity,
            discreetMode = state.settings.discreetMode,
            seed = seed,
        )
    }

    fun triggerSectionSurprise(section: String) {
        val state = uiState.value
        if (!state.settings.surprisesEnabled) return
        val seed = roastSeedState.value + section.hashCode()
        if (seed % 3 == 0 || state.stats.hasAnyData) {
            surpriseMessageState.value = PersonalityEngine.surpriseWhisper(
                section = section,
                intensity = state.settings.roastIntensity,
                stats = state.stats,
                seed = seed,
            )
        }
    }

    fun dismissSurprise() {
        surpriseMessageState.value = null
    }

    fun dismissReactionDialog() {
        activeReactionState.value = null
    }

    fun dismissBadgeDialog() {
        newlyUnlockedBadgeState.value = null
    }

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
            if (actedOnUrge) {
                repository.insertActivity(
                    ActivityEntity(
                        timestampMillis = now,
                        category = ActivityCategory.SOLO_IMPULSE.name,
                        durationMinutes = 15,
                        trigger = triggers.firstOrNull(),
                        notes = notes.trim(),
                    )
                )
            } else if (urgeIntensity >= 4) {
                repository.insertUrge(
                    UrgeEntity(
                        timestampMillis = now,
                        intensity = urgeIntensity,
                        trigger = triggers.firstOrNull() ?: "Random Spark",
                        resisted = true,
                        notes = notes.trim(),
                    )
                )
            }
            val event = if (actedOnUrge) ReactionEvent.CHECK_IN_ACTED else ReactionEvent.CHECK_IN_CLEAN
            val settings = uiState.value.settings
            activeReactionState.value = PersonalityEngine.react(
                event = event,
                intensity = settings.roastIntensity,
                discreetMode = settings.discreetMode,
                seed = (now % 97).toInt(),
            )
            _snackbarEvents.emit("Daily check-in recorded")
        }
    }

    fun saveActivity(
        existingId: Long? = null,
        timestampMillis: Long,
        category: ActivityCategory,
        durationMinutes: Int,
        trigger: String?,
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
            )
            if (existingId != null && existingId > 0L) {
                repository.updateActivity(entity)
                _snackbarEvents.emit("Activity entry updated")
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
            _snackbarEvents.emit("Activity entry removed")
        }
    }

    fun saveUrge(
        existingId: Long? = null,
        timestampMillis: Long,
        intensity: Int,
        trigger: String,
        resisted: Boolean,
        notes: String,
    ) {
        viewModelScope.launch {
            val entity = UrgeEntity(
                id = existingId ?: 0L,
                timestampMillis = timestampMillis,
                intensity = intensity.coerceIn(1, 10),
                trigger = trigger.ifBlank { "Random Spark" },
                resisted = resisted,
                notes = notes.trim(),
            )
            if (existingId != null && existingId > 0L) {
                repository.updateUrge(entity)
                _snackbarEvents.emit("Urge record updated")
            } else {
                repository.insertUrge(entity)
                val settings = uiState.value.settings
                val event = if (resisted) ReactionEvent.URGE_RESISTED else ReactionEvent.STREAK_BROKEN
                activeReactionState.value = PersonalityEngine.react(
                    event = event,
                    intensity = settings.roastIntensity,
                    discreetMode = settings.discreetMode,
                    seed = (timestampMillis % 73).toInt(),
                )
                _snackbarEvents.emit(if (resisted) "Urge resisted and logged" else "Urge logged")
            }
        }
    }

    fun deleteUrge(entity: UrgeEntity) {
        viewModelScope.launch {
            repository.deleteUrge(entity)
            _snackbarEvents.emit("Urge record removed")
        }
    }

    fun deleteCheckIn(entity: CheckInEntity) {
        viewModelScope.launch {
            repository.deleteCheckIn(entity)
            _snackbarEvents.emit("Check-in removed")
        }
    }

    fun completeUrgeShieldRedirect(challengeTitle: String) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            repository.insertUrge(
                UrgeEntity(
                    timestampMillis = now,
                    intensity = 7,
                    trigger = "Urge Shield",
                    resisted = true,
                    notes = "Redirected with: $challengeTitle",
                )
            )
            repository.insertActivity(
                ActivityEntity(
                    timestampMillis = now,
                    category = ActivityCategory.OFFLINE_REDIRECT.name,
                    durationMinutes = 5,
                    trigger = "Urge Shield",
                    notes = challengeTitle,
                )
            )
            repository.incrementOfflineRedirects()
            val settings = uiState.value.settings
            activeReactionState.value = PersonalityEngine.react(
                event = ReactionEvent.OFFLINE_REDIRECT_DONE,
                intensity = settings.roastIntensity,
                discreetMode = settings.discreetMode,
                seed = challengeTitle.length,
            )
            _snackbarEvents.emit("Line held · Offline redirect logged")
        }
    }

    fun saveGoal(title: String, type: GoalType, targetValue: Int, periodDays: Int) {
        viewModelScope.launch {
            repository.insertGoal(
                GoalEntity(
                    title = title.trim().ifBlank { type.label },
                    type = type.name,
                    targetValue = targetValue.coerceAtLeast(1),
                    periodDays = periodDays.coerceAtLeast(1),
                    createdAtMillis = System.currentTimeMillis(),
                    isActive = true,
                )
            )
            val settings = uiState.value.settings
            activeReactionState.value = PersonalityEngine.react(
                event = ReactionEvent.GOAL_CREATED,
                intensity = settings.roastIntensity,
                discreetMode = settings.discreetMode,
            )
            _snackbarEvents.emit("Goal added")
        }
    }

    fun toggleGoalActive(goal: GoalEntity) {
        viewModelScope.launch {
            repository.updateGoal(goal.copy(isActive = !goal.isActive))
        }
    }

    fun deleteGoal(goal: GoalEntity) {
        viewModelScope.launch {
            repository.deleteGoal(goal)
            _snackbarEvents.emit("Goal deleted")
        }
    }

    fun setThemePreference(preference: ThemePreference) {
        viewModelScope.launch { repository.setThemePreference(preference) }
    }

    fun setRoastIntensity(intensity: RoastIntensity) {
        viewModelScope.launch {
            repository.setRoastIntensity(intensity)
            _snackbarEvents.emit("Companion tone set to ${intensity.label}")
        }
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

    fun updatePin(newPin: String?) {
        viewModelScope.launch {
            repository.setPin(newPin)
            if (newPin.isNullOrBlank()) {
                isUnlockedState.value = true
                _snackbarEvents.emit("PIN lock disabled")
            } else {
                isUnlockedState.value = true
                _snackbarEvents.emit("PIN lock enabled")
            }
        }
    }

    suspend fun exportBackupJson(): String = repository.exportBackupJson()

    fun importBackupJson(json: String) {
        viewModelScope.launch {
            val result = repository.importBackupJson(json)
            result.onSuccess { count ->
                _snackbarEvents.emit("Restored $count records from backup")
            }.onFailure { err ->
                _snackbarEvents.emit("Import failed: ${err.message ?: "Invalid JSON"}")
            }
        }
    }

    fun clearAllData() {
        viewModelScope.launch {
            repository.clearAllRecords()
            _snackbarEvents.emit("All local ledger records erased")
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
        val unlocked: Boolean,
        val pinError: String?,
        val reaction: PersonalityMessage?,
        val badge: AchievementSpec?,
    )
}

class LedgerViewModelFactory(private val repository: LedgerRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(LedgerViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return LedgerViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
