package com.example.domain

import com.example.data.local.ActivityEntity
import com.example.data.local.CheckInEntity
import com.example.data.local.GoalEntity
import com.example.data.local.UrgeEntity
import com.example.data.model.ActivityCategory
import com.example.data.model.GoalType
import kotlin.math.max

data class DayBucket(
    val epochDay: Long,
    val shortLabel: String,
    val sessionCount: Int,
    val resistedUrgeCount: Int,
    val actedUrgeCount: Int,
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
    val currentValue: Int,
    val targetValue: Int,
    val progressFraction: Float,
    val isExceeded: Boolean,
    val isCompleted: Boolean,
    val statusText: String,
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
    val triggerBreakdown: List<TriggerStat>,
    val totalActivities: Int,
    val totalSessionsExcludingRedirects: Int,
    val totalResistedUrges: Int,
    val totalActedUrges: Int,
    val resistanceRatePercent: Int?,
    val peakHourLabel: String?,
    val todaySessionCount: Int,
    val weekSessionCount: Int,
    val totalCheckIns: Int,
    val checkedInToday: Boolean,
    val goalProgress: List<GoalProgressItem>,
    val hasComebackArc: Boolean,
)

object AnalyticsEngine {
    private val milestones = listOf(1, 3, 7, 14, 30, 60, 90, 180, 365)

    fun compute(
        activities: List<ActivityEntity>,
        urges: List<UrgeEntity>,
        checkIns: List<CheckInEntity>,
        goals: List<GoalEntity>,
        todayEpoch: Long = DateUtils.todayEpochDay(),
    ): LedgerStats {
        val hasAnyData = activities.isNotEmpty() || urges.isNotEmpty() || checkIns.isNotEmpty()

        val trackedDaysSet = buildSet {
            activities.forEach { add(DateUtils.epochDayFromMillis(it.timestampMillis)) }
            urges.forEach { add(DateUtils.epochDayFromMillis(it.timestampMillis)) }
            checkIns.forEach { add(it.dateEpochDay) }
        }
        val totalTrackedDays = trackedDaysSet.size

        val latestAnyDay = trackedDaysSet.maxOrNull()
        val daysSinceLastAnyLog = latestAnyDay?.let { (todayEpoch - it).toInt().coerceAtLeast(0) }

        val setbackDays = buildSet {
            activities
                .filter { it.category != ActivityCategory.OFFLINE_REDIRECT.name }
                .forEach { add(DateUtils.epochDayFromMillis(it.timestampMillis)) }
            urges.filter { !it.resisted }.forEach { add(DateUtils.epochDayFromMillis(it.timestampMillis)) }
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
                    if (preLen > 0) {
                        runs += StreakRun(preLen, earliestTrackedDay, firstSetback - 1, false)
                    }
                }
                for (i in 0 until setbackDays.size - 1) {
                    val gap = (setbackDays[i + 1] - setbackDays[i] - 1).toInt()
                    if (gap > 0) {
                        runs += StreakRun(gap, setbackDays[i] + 1, setbackDays[i + 1] - 1, false)
                    }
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
        val milestoneProgressFraction = if (!hasAnyData) {
            0f
        } else {
            ((currentStreakDays - prevMilestone).toFloat() / span.toFloat()).coerceIn(0f, 1f)
        }

        val nonRedirectActivities = activities.filter { it.category != ActivityCategory.OFFLINE_REDIRECT.name }
        val activityByDay = nonRedirectActivities.groupBy { DateUtils.epochDayFromMillis(it.timestampMillis) }
        val urgesByDay = urges.groupBy { DateUtils.epochDayFromMillis(it.timestampMillis) }

        val weeklyBuckets = (6 downTo 0).map { offset ->
            val day = todayEpoch - offset
            val dayUrges = urgesByDay[day].orEmpty()
            DayBucket(
                epochDay = day,
                shortLabel = DateUtils.shortDayLabel(day),
                sessionCount = activityByDay[day]?.size ?: 0,
                resistedUrgeCount = dayUrges.count { it.resisted },
                actedUrgeCount = dayUrges.count { !it.resisted },
            )
        }

        val frequencyTrend14Days = (13 downTo 0).map { offset ->
            val day = todayEpoch - offset
            val dayUrges = urgesByDay[day].orEmpty()
            DayBucket(
                epochDay = day,
                shortLabel = DateUtils.monthDayLabel(day),
                sessionCount = activityByDay[day]?.size ?: 0,
                resistedUrgeCount = dayUrges.count { it.resisted },
                actedUrgeCount = dayUrges.count { !it.resisted },
            )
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
                resisted += u.count { it.resisted }
                totalUrgesInWeek += u.size
            }
            val label = if (weekBack == 0) "This wk" else "${weekBack}w ago"
            WeekBucket(label, sessions, resisted, totalUrgesInWeek)
        }

        val triggerCounts = mutableMapOf<String, Int>()
        activities.forEach { act ->
            val trig = act.trigger?.takeIf { it.isNotBlank() }
            if (trig != null) triggerCounts[trig] = (triggerCounts[trig] ?: 0) + 1
        }
        urges.forEach { urge ->
            if (urge.trigger.isNotBlank()) {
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

        val resistedCount = urges.count { it.resisted } + checkIns.count { !it.actedOnUrge && it.urgeIntensity >= 4 }
        val actedCount = urges.count { !it.resisted } + checkIns.count { it.actedOnUrge }
        val resistanceDenom = resistedCount + actedCount
        val resistanceRatePercent = if (resistanceDenom > 0) {
            ((resistedCount.toFloat() / resistanceDenom.toFloat()) * 100f).toInt().coerceIn(0, 100)
        } else null

        val allTimestamps = nonRedirectActivities.map { it.timestampMillis } + urges.map { it.timestampMillis }
        val peakHourLabel = if (allTimestamps.isNotEmpty()) {
            val peakHour = allTimestamps.groupingBy { DateUtils.hourOfMillis(it) }.eachCount().maxByOrNull { it.value }?.key
            peakHour?.let { hr ->
                val next = (hr + 1) % 24
                "%02d:00–%02d:00".format(hr, next)
            }
        } else null

        val todaySessionCount = activityByDay[todayEpoch]?.size ?: 0
        val weekSessionCount = (0..6).sumOf { offset -> activityByDay[todayEpoch - offset]?.size ?: 0 }
        val checkedInToday = checkIns.any { it.dateEpochDay == todayEpoch }

        val hasComebackArc = if (lastSetbackDay != null) {
            urges.any { it.resisted && DateUtils.epochDayFromMillis(it.timestampMillis) > lastSetbackDay } ||
                checkIns.any { !it.actedOnUrge && it.dateEpochDay > lastSetbackDay }
        } else false

        val goalProgress = goals.filter { it.isActive }.map { goal ->
            val type = GoalType.entries.firstOrNull { it.name == goal.type } ?: GoalType.ABSTINENCE_STREAK
            val target = goal.targetValue.coerceAtLeast(1)
            when (type) {
                GoalType.ABSTINENCE_STREAK -> {
                    val frac = (currentStreakDays.toFloat() / target.toFloat()).coerceIn(0f, 1f)
                    val done = currentStreakDays >= target
                    GoalProgressItem(
                        goal = goal,
                        currentValue = currentStreakDays,
                        targetValue = target,
                        progressFraction = frac,
                        isExceeded = false,
                        isCompleted = done,
                        statusText = "$currentStreakDays / $target clean days",
                    )
                }
                GoalType.DAILY_LIMIT -> {
                    val frac = (todaySessionCount.toFloat() / target.toFloat()).coerceIn(0f, 1f)
                    val exceeded = todaySessionCount > target
                    GoalProgressItem(
                        goal = goal,
                        currentValue = todaySessionCount,
                        targetValue = target,
                        progressFraction = frac,
                        isExceeded = exceeded,
                        isCompleted = !exceeded,
                        statusText = "$todaySessionCount / $target today",
                    )
                }
                GoalType.WEEKLY_LIMIT -> {
                    val frac = (weekSessionCount.toFloat() / target.toFloat()).coerceIn(0f, 1f)
                    val exceeded = weekSessionCount > target
                    GoalProgressItem(
                        goal = goal,
                        currentValue = weekSessionCount,
                        targetValue = target,
                        progressFraction = frac,
                        isExceeded = exceeded,
                        isCompleted = !exceeded,
                        statusText = "$weekSessionCount / $target this week",
                    )
                }
                GoalType.CUSTOM_TARGET -> {
                    val windowStart = todayEpoch - (goal.periodDays.coerceAtLeast(1) - 1)
                    val resistedWindow = urges.count {
                        it.resisted && DateUtils.epochDayFromMillis(it.timestampMillis) >= windowStart
                    }
                    val frac = (resistedWindow.toFloat() / target.toFloat()).coerceIn(0f, 1f)
                    val done = resistedWindow >= target
                    GoalProgressItem(
                        goal = goal,
                        currentValue = resistedWindow,
                        targetValue = target,
                        progressFraction = frac,
                        isExceeded = false,
                        isCompleted = done,
                        statusText = "$resistedWindow / $target resisted",
                    )
                }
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
            triggerBreakdown = triggerBreakdown,
            totalActivities = activities.size,
            totalSessionsExcludingRedirects = nonRedirectActivities.size,
            totalResistedUrges = urges.count { it.resisted },
            totalActedUrges = urges.count { !it.resisted },
            resistanceRatePercent = resistanceRatePercent,
            peakHourLabel = peakHourLabel,
            todaySessionCount = todaySessionCount,
            weekSessionCount = weekSessionCount,
            totalCheckIns = checkIns.size,
            checkedInToday = checkedInToday,
            goalProgress = goalProgress,
            hasComebackArc = hasComebackArc,
        )
    }
}
