package com.example

import com.example.data.local.ActivityEntity
import com.example.data.local.CheckInEntity
import com.example.data.local.GoalEntity
import com.example.data.local.UrgeEntity
import com.example.data.model.ActivityCategory
import com.example.data.model.GoalType
import com.example.data.model.RoastIntensity
import com.example.data.model.UrgeOutcome
import com.example.domain.AchievementEvaluator
import com.example.domain.AnalyticsEngine
import com.example.domain.DateUtils
import com.example.domain.PersonalityEngine
import com.example.notifications.ReminderScheduler
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LedgerDomainTest {

    @Test
    fun emptyLedger_reportsZeroAndHonestRoast() {
        val stats = AnalyticsEngine.compute(emptyList(), emptyList(), emptyList(), emptyList())
        assertFalse(stats.hasAnyData)
        assertEquals(0, stats.currentStreakDays)
        assertNull(stats.resistanceRatePercent)

        val roast = PersonalityEngine.generateDataGroundedRoast(
            stats = stats,
            intensity = RoastIntensity.SAVAGE,
            discreetMode = false,
            seed = 0,
        )
        assertTrue(roast.headline.contains("Zero", ignoreCase = true))
        assertEquals("NO DATA", roast.badgeTag)
    }

    @Test
    fun streakAndResistance_computedFromRealRecords() {
        val today = DateUtils.todayEpochDay()
        val fourDaysAgoMs = DateUtils.startOfDayMillis(today - 4) + 3_600_000L
        val twoDaysAgoMs = DateUtils.startOfDayMillis(today - 2) + 3_600_000L

        val activities = listOf(
            ActivityEntity(1, fourDaysAgoMs, ActivityCategory.CONTENT_SESSION.name, 20, "Boredom", ""),
        )
        val urges = listOf(
            UrgeEntity(1, twoDaysAgoMs, 7, "Stress", resisted = true, notes = "", outcome = UrgeOutcome.RESISTED.name),
            UrgeEntity(2, twoDaysAgoMs + 7_200_000L, 5, "Boredom", resisted = true, notes = "", outcome = UrgeOutcome.PASSED.name),
        )
        val checkIns = listOf(
            CheckInEntity(1, today, System.currentTimeMillis(), "FOCUSED", 3, "Boredom", false, ""),
        )
        val goals = listOf(
            GoalEntity(
                id = 1,
                title = "Weekly Reduction",
                type = GoalType.WEEKLY_LIMIT.name,
                targetValue = 3,
                periodDays = 7,
                createdAtMillis = System.currentTimeMillis(),
                isActive = true,
                baselineValue = 6,
            ),
        )

        val stats = AnalyticsEngine.compute(activities, urges, checkIns, goals, todayEpoch = today)
        assertTrue(stats.hasAnyData)
        assertEquals(4, stats.currentStreakDays)
        // Resisted & passed urges never count as activities
        assertEquals(1, stats.totalSessionsExcludingRedirects)
        assertEquals(100, stats.resistanceRatePercent)
        assertEquals("Boredom", stats.triggerBreakdown.first().name)
        assertTrue(stats.hasComebackArc)
        assertEquals(1, stats.goalProgress.size)
        assertFalse(stats.goalProgress.first().isExceeded)
        assertFalse(stats.goalProgress.first().goalType.showsAbstinenceStreak)

        val unlocked = AchievementEvaluator.findNewlyUnlocked(
            stats = stats,
            activities = activities,
            urges = urges,
            checkIns = checkIns,
            offlineRedirectsCount = 0,
            existingUnlocks = emptyList(),
        ).map { it.first.key }.toSet()

        assertTrue("the_unbothered" in unlocked)
        assertTrue("main_character" in unlocked)
        assertTrue("comeback_arc" in unlocked)
        assertFalse("urge_bouncer" in unlocked)
    }

    @Test
    fun achievementProgress_reportsPartialProgressForLockedBadges() {
        val today = DateUtils.todayEpochDay()
        val nowMs = DateUtils.startOfDayMillis(today) + 3_600_000L
        val urges = listOf(
            UrgeEntity(1, nowMs, 6, "Stress", resisted = true, notes = "", outcome = UrgeOutcome.RESISTED.name),
            UrgeEntity(2, nowMs + 60_000L, 4, "Boredom", resisted = true, notes = "", outcome = UrgeOutcome.PASSED.name),
        )
        val stats = AnalyticsEngine.compute(emptyList(), urges, emptyList(), emptyList(), todayEpoch = today)
        val bouncerProgress = AchievementEvaluator.computeCurrentProgress(
            key = "urge_bouncer",
            stats = stats,
            activities = emptyList(),
            urges = urges,
            offlineRedirectsCount = 0,
        )
        assertEquals(2, bouncerProgress)
        // No fake activities created from resisted urges
        assertEquals(0, stats.totalSessionsExcludingRedirects)
    }

    @Test
    fun quietHours_handlesOvernightAndDaytimeWindows() {
        assertTrue(ReminderScheduler.isInQuietHours(23, 23, 8))
        assertTrue(ReminderScheduler.isInQuietHours(3, 23, 8))
        assertFalse(ReminderScheduler.isInQuietHours(8, 23, 8))
        assertFalse(ReminderScheduler.isInQuietHours(15, 23, 8))

        assertTrue(ReminderScheduler.isInQuietHours(10, 9, 17))
        assertFalse(ReminderScheduler.isInQuietHours(18, 9, 17))
        assertFalse(ReminderScheduler.isInQuietHours(10, 8, 8))
    }
}
