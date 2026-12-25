package com.example.domain

import com.example.data.local.AchievementUnlockEntity
import com.example.data.local.ActivityEntity
import com.example.data.local.CheckInEntity
import com.example.data.local.UrgeEntity
import com.example.data.model.AchievementCatalog
import com.example.data.model.AchievementSpec

object AchievementEvaluator {
    fun findNewlyUnlocked(
        stats: LedgerStats,
        activities: List<ActivityEntity>,
        urges: List<UrgeEntity>,
        checkIns: List<CheckInEntity>,
        offlineRedirectsCount: Int,
        existingUnlocks: List<AchievementUnlockEntity>,
    ): List<Pair<AchievementSpec, String>> {
        val unlockedKeys = existingUnlocks.map { it.achievementKey }.toSet()
        val newlyEarned = mutableListOf<Pair<AchievementSpec, String>>()

        fun check(key: String, condition: Boolean, note: String) {
            if (condition && key !in unlockedKeys) {
                AchievementCatalog.all.firstOrNull { it.key == key }?.let { spec ->
                    newlyEarned += spec to note
                }
            }
        }

        check(
            "the_unbothered",
            urges.any { it.resisted },
            "First urge resisted on record",
        )
        check(
            "main_character",
            stats.personalRecordDays >= 3,
            "Reached ${stats.personalRecordDays}-day streak",
        )
        check(
            "touch_grass_dlc",
            offlineRedirectsCount > 0 || activities.any { it.category == "OFFLINE_REDIRECT" },
            "Completed an offline redirect",
        )
        check(
            "comeback_arc",
            stats.hasComebackArc,
            "Bounced back after a setback",
        )
        val noExceededGoals = stats.goalProgress.isNotEmpty() && stats.goalProgress.none { it.isExceeded }
        check(
            "suspiciously_disciplined",
            checkIns.size >= 5 && noExceededGoals,
            "${checkIns.size} check-ins with active goals respected",
        )
        check(
            "fortress_seven",
            stats.personalRecordDays >= 7,
            "Held a 7-day clean streak",
        )
        check(
            "urge_bouncer",
            urges.count { it.resisted } >= 5,
            "Resisted ${urges.count { it.resisted }} urges",
        )
        check(
            "the_historian",
            stats.totalTrackedDays >= 30,
            "Tracked across ${stats.totalTrackedDays} days",
        )

        return newlyEarned
    }
}
