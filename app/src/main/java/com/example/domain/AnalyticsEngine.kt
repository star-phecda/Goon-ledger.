package com.example.domain

import com.example.data.local.ActivityEntity
import com.example.data.local.CheckInEntity
import com.example.data.local.GoalEntity
import com.example.data.local.UrgeEntity
import com.example.data.model.ActivityCategory
import com.example.data.model.GoalType
import com.example.data.model.UrgeOutcome
import kotlin.math.max

data class DayBucket(
    val epochDay: Long,
    val shortLabel: String,
    val sessionCount: Int,
    val resistedUrgeCount: Int,
    val actedUrgeCount: Int,
    val avgUrgeIntensity: Float,
    val checkInCount: Int,
)

data class WeekBucket(
    val label: String,
    val sessionCount: Int,
    val resistedCount: Int,
    val totalUrges: Int,
)

data class TriggerStat(
    val name: String,
    val count: Int,
    val fraction: Float,
)

data class StreakRun(
    val lengthDays: Int,
    val startEpochDay: Long,
    val endEpochDay: Long,
    val isCurrent: Boolean,
)

data class GoalProgressItem(
    val goal: GoalEntity,
    val goalType: GoalType,
    val currentValue: Int,
    val targetValue: Int,
    val progressFraction: Float,
    val isExceeded: Boolean,
    val isCompleted: Boolean,
    val statusText: String,
    val comparisonLabel: String,
)

data class LedgerObservation(
    val title: String,
    val observedFact: String,
    val possibleContext: String,
)

data class LedgerStats(
    val hasAnyData: Boolean,
    val currentStreakDays: Int,
    val personalRecordDays: Int,
    val daysSinceLastOccurrence: Int?,
    val totalTrackedDays: Int,
    val daysSinceLastAnyLog: Int?,
    val historicalStreaks: List<StreakRun>,
    val nextMilestoneDays: Int,
    val milestoneProgressFraction: Float,
    val weeklyBuckets: List<DayBucket>,
    val monthlyBuckets: List<WeekBucket>,
    val frequencyTrend14Days: List<DayBucket>,
    val trend30Days: List<DayBucket>,
    val triggerBreakdown: List<TriggerStat>,
    val totalActivities: Int,
    val totalSessionsExcludingRedirects: Int,
    val totalUrges: Int,
    val totalResistedUrges: Int,
    val totalActedUrges: Int,
    val resistanceRatePercent: Int?,
    val prevWeekResistanceRatePercent: Int?,
    val peakHourLabel: String?,
    val todaySessionCount: Int,
    val weekSessionCount: Int,
    val prevWeekSessionCount: Int,
    val totalCheckIns: Int,
    val checkedInToday: Boolean,
    val goalProgress: List<GoalProgressItem>,
    val primaryGoal: GoalProgressItem?,
    val hasComebackArc: Boolean,
    val observations: List<LedgerObservation>,
    val longestConsistentDays: Int,
)

object AnalyticsEngine {
    private val milestones = listOf(1, 3, 7, 14, 30, 60, 90, 180, 365)

    fun compute(
        activities: List<ActivityEntity>,
        urges: List<UrgeEntity>,
        checkIns: List<CheckInEntity>,
        goals: List<GoalEntity>,
        todayEpoch: Long = DateUtils.todayEpochDay(),
        categoryFilter: ActivityCategory? = null,
    ): LedgerStats {
        val filteredActivities = if (categoryFilter == null) {
            activities
        } else {
            activities.filter { it.category == categoryFilter.name }
        }

        val hasAnyData = activities.isNotEmpty() || urges.isNotEmpty() || checkIns.isNotEmpty()

        val trackedDaysSet = buildSet {
            activities.forEach { add(DateUtils.epochDayFromMillis(it.timestampMillis)) }
            urges.forEach { add(DateUtils.epochDayFromMillis(it.timestampMillis)) }
            checkIns.forEach { add(it.dateEpochDay) }
        }
        val totalTrackedDays = trackedDaysSet.size

        val latestAnyDay = trackedDaysSet.maxOrNull()
        val daysSinceLastAnyLog = latestAnyDay?.let { (todayEpoch - it).toInt().coerceAtLeast(0) }

        val nonRedirectActivities = filteredActivities.filter { it.category != ActivityCategory.OFFLINE_REDIRECT.name }
        val allNonRedirectActivities = activities.filter { it.category != ActivityCategory.OFFLINE_REDIRECT.name }

        // Only actual qualifying activity entries (never resisted/passed urges!) mark an occurrence
        val setbackDays = buildSet {
            allNonRedirectActivities.forEach { add(DateUtils.epochDayFromMillis(it.timestampMillis)) }
            urges.filter { it.outcome == UrgeOutcome.ACTED.name || (!it.resisted && it.outcome.isBlank()) }
                .forEach { add(DateUtils.epochDayFromMillis(it.timestampMillis)) }
            checkIns.filter { it.actedOnUrge }.forEach { add(it.dateEpochDay) }
        }.sorted()

        val lastSetbackDay = setbackDays.lastOrNull()
        val daysSinceLastOccurrence = lastSetbackDay?.let { (todayEpoch - it).toInt().coerceAtLeast(0) }

        val earliestTrackedDay = trackedDaysSet.minOrNull()
        val currentStreakDays = when {
            !hasAnyData -> 0
            lastSetbackDay != null -> (todayEpoch - lastSetbackDay).toInt().coerceAtLeast(0)
            earliestTrackedDay != null -> (todayEpoch - earliestTrackedDay + 1).toInt().coerceAtLeast(1)
            else -> 0
        }

        val runs = mutableListOf<StreakRun>()
        if (hasAnyData && earliestTrackedDay != null) {
            if (setbackDays.isEmpty()) {
                runs += StreakRun(
                    lengthDays = currentStreakDays,
                    startEpochDay = earliestTrackedDay,
                    endEpochDay = todayEpoch,
                    isCurrent = true,
                )
            } else {
                val firstSetback = setbackDays.first()
                if (firstSetback > earliestTrackedDay) {
                    val preLen = (firstSetback - earliestTrackedDay).toInt()
                    if (preLen > 0) runs += StreakRun(preLen, earliestTrackedDay, firstSetback - 1, false)
                }
                for (i in 0 until setbackDays.size - 1) {
                    val gap = (setbackDays[i + 1] - setbackDays[i] - 1).toInt()
                    if (gap > 0) runs += StreakRun(gap, setbackDays[i] + 1, setbackDays[i + 1] - 1, false)
                }
                if (currentStreakDays > 0 && lastSetbackDay != null) {
                    runs += StreakRun(currentStreakDays, lastSetbackDay + 1, todayEpoch, true)
                }
            }
        }
        val sortedRuns = runs.sortedByDescending { it.lengthDays }
        val personalRecordDays = max(currentStreakDays, sortedRuns.firstOrNull()?.lengthDays ?: 0)

        val nextMilestoneDays = milestones.firstOrNull { it > currentStreakDays } ?: ((currentStreakDays / 30 + 1) * 30)
        val prevMilestone = milestones.lastOrNull { it <= currentStreakDays } ?: 0
        val span = (nextMilestoneDays - prevMilestone).coerceAtLeast(1)
        val milestoneProgressFraction = if (!hasAnyData) 0f else ((currentStreakDays - prevMilestone).toFloat() / span.toFloat()).coerceIn(0f, 1f)

        val activityByDay = nonRedirectActivities.groupBy { DateUtils.epochDayFromMillis(it.timestampMillis) }
        val allActivityByDay = allNonRedirectActivities.groupBy { DateUtils.epochDayFromMillis(it.timestampMillis) }
        val urgesByDay = urges.groupBy { DateUtils.epochDayFromMillis(it.timestampMillis) }
        val checkInsByDay = checkIns.groupBy { it.dateEpochDay }

        fun makeDayBucket(day: Long, label: String): DayBucket {
            val dayUrges = urgesByDay[day].orEmpty()
            val avgInt = if (dayUrges.isNotEmpty()) dayUrges.map { it.intensity }.average().toFloat() else 0f
            return DayBucket(
                epochDay = day,
                shortLabel = label,
                sessionCount = activityByDay[day]?.size ?: 0,
                resistedUrgeCount = dayUrges.count { it.resisted || it.outcome != UrgeOutcome.ACTED.name },
                actedUrgeCount = dayUrges.count { it.outcome == UrgeOutcome.ACTED.name || !it.resisted },
                avgUrgeIntensity = avgInt,
                checkInCount = checkInsByDay[day]?.size ?: 0,
            )
        }

        val weeklyBuckets = (6 downTo 0).map { offset ->
            val day = todayEpoch - offset
            makeDayBucket(day, DateUtils.shortDayLabel(day))
        }

        val frequencyTrend14Days = (13 downTo 0).map { offset ->
            val day = todayEpoch - offset
            makeDayBucket(day, DateUtils.monthDayLabel(day))
        }

        val trend30Days = (29 downTo 0).map { offset ->
            val day = todayEpoch - offset
            makeDayBucket(day, DateUtils.monthDayLabel(day))
        }

        val monthlyBuckets = (3 downTo 0).map { weekBack ->
            val endDay = todayEpoch - (weekBack * 7L)
            val startDay = endDay - 6L
            var sessions = 0
            var resisted = 0
            var totalUrgesInWeek = 0
            for (d in startDay..endDay) {
                sessions += activityByDay[d]?.size ?: 0
                val u = urgesByDay[d].orEmpty()
                resisted += u.count { it.resisted || it.outcome != UrgeOutcome.ACTED.name }
                totalUrgesInWeek += u.size
            }
            val label = if (weekBack == 0) "This wk" else "${weekBack}w ago"
            WeekBucket(label, sessions, resisted, totalUrgesInWeek)
        }

        val triggerCounts = mutableMapOf<String, Int>()
        filteredActivities.forEach { act ->
            act.trigger?.takeIf { it.isNotBlank() }?.let { trig ->
                triggerCounts[trig] = (triggerCounts[trig] ?: 0) + 1
            }
        }
        urges.forEach { urge ->
            if (urge.trigger.isNotBlank() && urge.trigger != "Urge Shield") {
                triggerCounts[urge.trigger] = (triggerCounts[urge.trigger] ?: 0) + 1
            }
        }
        checkIns.forEach { ci ->
            ci.triggersCsv.split(",").map { it.trim() }.filter { it.isNotBlank() }.forEach { trig ->
                triggerCounts[trig] = (triggerCounts[trig] ?: 0) + 1
            }
        }
        val totalTriggerMentions = triggerCounts.values.sum().coerceAtLeast(1)
        val triggerBreakdown = triggerCounts.entries
            .sortedByDescending { it.value }
            .map { TriggerStat(it.key, it.value, it.value.toFloat() / totalTriggerMentions.toFloat()) }

        val resistedUrges = urges.count { it.resisted || it.outcome != UrgeOutcome.ACTED.name }
        val actedUrges = urges.count { it.outcome == UrgeOutcome.ACTED.name || !it.resisted }
        val resistanceRatePercent = if (urges.isNotEmpty()) {
            ((resistedUrges.toFloat() / urges.size.toFloat()) * 100f).toInt().coerceIn(0, 100)
        } else null

        val prevWeekUrges = urges.filter {
            val d = DateUtils.epochDayFromMillis(it.timestampMillis)
            d in (todayEpoch - 13)..(todayEpoch - 7)
        }
        val prevWeekResistanceRatePercent = if (prevWeekUrges.isNotEmpty()) {
            val r = prevWeekUrges.count { it.resisted || it.outcome != UrgeOutcome.ACTED.name }
            ((r.toFloat() / prevWeekUrges.size.toFloat()) * 100f).toInt().coerceIn(0, 100)
        } else null

        val allTimestamps = nonRedirectActivities.map { it.timestampMillis } + urges.map { it.timestampMillis }
        val peakHourLabel = if (allTimestamps.size >= 2) {
            val peakHour = allTimestamps.groupingBy { DateUtils.hourOfMillis(it) }.eachCount().maxByOrNull { it.value }?.key
            peakHour?.let { hr ->
                val next = (hr + 1) % 24
                "%02d:00–%02d:00".format(hr, next)
            }
        } else null

        val todaySessionCount = allActivityByDay[todayEpoch]?.size ?: 0
        val weekSessionCount = (0..6).sumOf { offset -> allActivityByDay[todayEpoch - offset]?.size ?: 0 }
        val prevWeekSessionCount = (7..13).sumOf { offset -> allActivityByDay[todayEpoch - offset]?.size ?: 0 }
        val checkedInToday = checkIns.any { it.dateEpochDay == todayEpoch }

        val hasComebackArc = (lastSetbackDay != null && (
            urges.any { (it.resisted || it.outcome != UrgeOutcome.ACTED.name) && DateUtils.epochDayFromMillis(it.timestampMillis) > lastSetbackDay } ||
                checkIns.any { it.dateEpochDay > lastSetbackDay }
            )) || (sortedRuns.size >= 2 && totalTrackedDays >= 2)

        val goalProgress = goals.filter { it.isActive }.map { goal ->
            val type = GoalType.entries.firstOrNull { it.name == goal.type } ?: GoalType.ABSTINENCE_STREAK
            val target = goal.targetValue.coerceAtLeast(1)
            val scopedActivities = if (goal.targetCategory != null) {
                allNonRedirectActivities.filter { it.category == goal.targetCategory }
            } else {
                allNonRedirectActivities
            }
            val scopedByDay = scopedActivities.groupBy { DateUtils.epochDayFromMillis(it.timestampMillis) }
            when (type) {
                GoalType.ABSTINENCE_STREAK -> {
                    val lastScopedDay = scopedActivities.maxOfOrNull { DateUtils.epochDayFromMillis(it.timestampMillis) }
                    val cleanDays = when {
                        lastScopedDay != null -> (todayEpoch - lastScopedDay).toInt().coerceAtLeast(0)
                        hasAnyData -> currentStreakDays
                        else -> 0
                    }
                    val frac = (cleanDays.toFloat() / target.toFloat()).coerceIn(0f, 1f)
                    GoalProgressItem(
                        goal = goal,
                        goalType = type,
                        currentValue = cleanDays,
                        targetValue = target,
                        progressFraction = frac,
                        isExceeded = false,
                        isCompleted = cleanDays >= target,
                        statusText = "$cleanDays / $target clean days",
                        comparisonLabel = "Personal best: ${max(cleanDays, personalRecordDays)}d",
                    )
                }
                GoalType.DAILY_LIMIT -> {
                    val countToday = scopedByDay[todayEpoch]?.size ?: 0
                    val exceeded = countToday > target
                    GoalProgressItem(
                        goal = goal,
                        goalType = type,
                        currentValue = countToday,
                        targetValue = target,
                        progressFraction = (countToday.toFloat() / target.toFloat()).coerceIn(0f, 1f),
                        isExceeded = exceeded,
                        isCompleted = !exceeded,
                        statusText = "$countToday / $target ${goal.customUnit} today",
                        comparisonLabel = if (exceeded) "Over daily cap" else "${(target - countToday).coerceAtLeast(0)} left today",
                    )
                }
                GoalType.WEEKLY_LIMIT -> {
                    val countWk = (0..6).sumOf { offset -> scopedByDay[todayEpoch - offset]?.size ?: 0 }
                    val exceeded = countWk > target
                    val baselineText = if (goal.baselineValue > 0) {
                        "vs ${goal.baselineValue}/wk baseline"
                    } else {
                        "Last week: $prevWeekSessionCount"
                    }
                    GoalProgressItem(
                        goal = goal,
                        goalType = type,
                        currentValue = countWk,
                        targetValue = target,
                        progressFraction = (countWk.toFloat() / target.toFloat()).coerceIn(0f, 1f),
                        isExceeded = exceeded,
                        isCompleted = !exceeded,
                        statusText = "$countWk / $target this week",
                        comparisonLabel = baselineText,
                    )
                }
                GoalType.CUSTOM_TARGET -> {
                    val windowStart = todayEpoch - (goal.periodDays.coerceAtLeast(1) - 1)
                    val resistedWindow = urges.count {
                        (it.resisted || it.outcome != UrgeOutcome.ACTED.name) &&
                            DateUtils.epochDayFromMillis(it.timestampMillis) >= windowStart
                    }
                    GoalProgressItem(
                        goal = goal,
                        goalType = type,
                        currentValue = resistedWindow,
                        targetValue = target,
                        progressFraction = (resistedWindow.toFloat() / target.toFloat()).coerceIn(0f, 1f),
                        isExceeded = false,
                        isCompleted = resistedWindow >= target,
                        statusText = "$resistedWindow / $target ${goal.customUnit}",
                        comparisonLabel = "${goal.periodDays}-day window",
                    )
                }
            }
        }

        // Longest consistent tracking run across active goals
        val sortedDays = trackedDaysSet.sorted()
        var bestConsistent = 0
        var runLen = 0
        var prevD: Long? = null
        sortedDays.forEach { d ->
            if (prevD != null && d == prevD!! + 1L) runLen += 1 else runLen = 1
            if (runLen > bestConsistent) bestConsistent = runLen
            prevD = d
        }

        // Data-grounded observations (only when real evidence exists)
        val observations = buildList {
            val recentUrges = urges.filter { DateUtils.epochDayFromMillis(it.timestampMillis) >= todayEpoch - 6 }
            if (recentUrges.size >= 2) {
                val eveningCount = recentUrges.count { DateUtils.hourOfMillis(it.timestampMillis) >= 18 || DateUtils.hourOfMillis(it.timestampMillis) < 4 }
                if (eveningCount > recentUrges.size / 2) {
                    add(
                        LedgerObservation(
                            title = "Evening surge pattern",
                            observedFact = "$eveningCount of ${recentUrges.size} urges logged this week occurred between 6 PM and 4 AM.",
                            possibleContext = "Late fatigue or unscheduled scrolling often lowers friction during evening hours.",
                        )
                    )
                }
            }
            if (resistanceRatePercent != null && prevWeekResistanceRatePercent != null && urges.size >= 3) {
                val diff = resistanceRatePercent - prevWeekResistanceRatePercent
                if (diff > 0) {
                    add(
                        LedgerObservation(
                            title = "Stronger urge defense",
                            observedFact = "Your logged urge resistance rose +$diff% compared with last week ($resistanceRatePercent% vs $prevWeekResistanceRatePercent%).",
                            possibleContext = "Consistent pausing or Urge Shield redirects may be compounding over time.",
                        )
                    )
                }
            }
            val topTrigger = triggerBreakdown.firstOrNull()
            if (topTrigger != null && topTrigger.count >= 2) {
                add(
                    LedgerObservation(
                        title = "Most frequent trigger: ${topTrigger.name}",
                        observedFact = "${topTrigger.name} appeared ${topTrigger.count} times (${(topTrigger.fraction * 100).toInt()}% of tagged records).",
                        possibleContext = "Noticing a recurring cue lets you prepare a simple offline distraction ahead of time.",
                    )
                )
            }
            if (weekSessionCount < prevWeekSessionCount && prevWeekSessionCount > 0) {
                add(
                    LedgerObservation(
                        title = "Lower weekly frequency",
                        observedFact = "Logged $weekSessionCount session(s) in the last 7 days versus $prevWeekSessionCount the week prior.",
                        possibleContext = "Even gradual reductions reflect meaningful shifts in routine.",
                    )
                )
            }
        }

        return LedgerStats(
            hasAnyData = hasAnyData,
            currentStreakDays = currentStreakDays,
            personalRecordDays = personalRecordDays,
            daysSinceLastOccurrence = daysSinceLastOccurrence,
            totalTrackedDays = totalTrackedDays,
            daysSinceLastAnyLog = daysSinceLastAnyLog,
            historicalStreaks = sortedRuns,
            nextMilestoneDays = nextMilestoneDays,
            milestoneProgressFraction = milestoneProgressFraction,
            weeklyBuckets = weeklyBuckets,
            monthlyBuckets = monthlyBuckets,
            frequencyTrend14Days = frequencyTrend14Days,
            trend30Days = trend30Days,
            triggerBreakdown = triggerBreakdown,
            totalActivities = activities.size,
            totalSessionsExcludingRedirects = allNonRedirectActivities.size,
            totalUrges = urges.size,
            totalResistedUrges = resistedUrges,
            totalActedUrges = actedUrges,
            resistanceRatePercent = resistanceRatePercent,
            prevWeekResistanceRatePercent = prevWeekResistanceRatePercent,
            peakHourLabel = peakHourLabel,
            todaySessionCount = todaySessionCount,
            weekSessionCount = weekSessionCount,
            prevWeekSessionCount = prevWeekSessionCount,
            totalCheckIns = checkIns.size,
            checkedInToday = checkedInToday,
            goalProgress = goalProgress,
            primaryGoal = goalProgress.firstOrNull(),
            hasComebackArc = hasComebackArc,
            observations = observations,
            longestConsistentDays = bestConsistent,
        )
    }
}
