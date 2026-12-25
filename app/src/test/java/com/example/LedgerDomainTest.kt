package com.example

import com.example.data.local.ActivityEntity
import com.example.data.local.CheckInEntity
import com.example.data.local.GoalEntity
import com.example.data.local.UrgeEntity
import com.example.data.model.ActivityCategory
import com.example.data.model.GoalType
import com.example.data.model.RoastIntensity
import com.example.domain.AchievementEvaluator
import com.example.domain.AnalyticsEngine
import com.example.domain.DateUtils
import com.example.domain.PersonalityEngine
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
        assertTrue(roast.body.contains("0"))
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
            UrgeEntity(1, twoDaysAgoMs, 7, "Stress", resisted = true, notes = ""),
            UrgeEntity(2, twoDaysAgoMs + 7_200_000L, 5, "Boredom", resisted = true, notes = ""),
        )
        val checkIns = listOf(
            CheckInEntity(1, today, System.currentTimeMillis(), "FOCUSED", 3, "Boredom", false, ""),
        )
        val goals = listOf(
            GoalEntity(1, "Weekly Cap", GoalType.WEEKLY_LIMIT.name, 3, 7, System.currentTimeMillis(), true),
        )

        val stats = AnalyticsEngine.compute(activities, urges, checkIns, goals, todayEpoch = today)
        assertTrue(stats.hasAnyData)
        assertEquals(4, stats.currentStreakDays)
        assertEquals(100, stats.resistanceRatePercent)
        assertEquals("Boredom", stats.triggerBreakdown.first().name)
        assertTrue(stats.hasComebackArc)
        assertEquals(1, stats.goalProgress.size)
        assertFalse(stats.goalProgress.first().isExceeded)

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
    }
}
