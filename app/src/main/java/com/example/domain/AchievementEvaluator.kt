package com.example.domain

import com.example.data.local.AchievementUnlockEntity
import com.example.data.local.ActivityEntity
import com.example.data.local.CheckInEntity
import com.example.data.local.UrgeEntity
import com.example.data.model.AchievementCatalog
import com.example.data.model.AchievementSpec
import com.example.data.model.ActivityCategory
import com.example.data.model.UrgeOutcome

object AchievementEvaluator {

    fun computeCurrentProgress(
        key: String,
        stats: LedgerStats,
        activities: List<ActivityEntity>,
        urges: List<UrgeEntity>,
        offlineRedirectsCount: Int,
    ): Int {
        val resistedOrPassed = urges.count { it.resisted || it.outcome != UrgeOutcome.ACTED.name }
        val offlineCount = maxOf(
            offlineRedirectsCount,
            activities.count { it.category == ActivityCategory.OFFLINE_REDIRECT.name },
        )
        return when (key) {
            "first_entry" -> activities.size.coerceAtMost(1)
            "the_observer" -> urges.size.coerceAtMost(1)
            "the_unbothered" -> resistedOrPassed.coerceAtMost(1)
            "touch_grass_dlc" -> offlineCount.coerceAtMost(1)
            "comeback_arc" -> if (stats.hasComebackArc) 1 else 0
            "main_character" -> maxOf(stats.personalRecordDays, resistedOrPassed).coerceAtMost(3)
            "suspiciously_disciplined" -> if (stats.goalProgress.isNotEmpty() && stats.goalProgress.none { it.isExceeded }) {
                stats.longestConsistentDays.coerceAtMost(7)
            } else 0
            "urge_bouncer" -> resistedOrPassed.coerceAtMost(5)
            "the_historian" -> stats.totalTrackedDays.coerceAtMost(30)
            else -> 0
        }
    }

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

        AchievementCatalog.all.forEach { spec ->
            if (spec.key !in unlockedKeys) {
                val progress = computeCurrentProgress(
                    key = spec.key,
                    stats = stats,
                    activities = activities,
                    urges = urges,
                    offlineRedirectsCount = offlineRedirectsCount,
                )
                if (progress >= spec.targetProgress) {
                    newlyEarned += spec to "Reached $progress / ${spec.targetProgress}"
                }
            }
        }
        return newlyEarned
    }
}
