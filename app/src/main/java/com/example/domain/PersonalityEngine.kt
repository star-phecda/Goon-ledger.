package com.example.domain

import com.example.data.model.RoastIntensity
import kotlin.math.abs

enum class ReactionEvent {
    STREAK_BROKEN,
    URGE_RESISTED,
    MILESTONE_REACHED,
    INACTIVE_GAP,
    LIMIT_EXCEEDED,
    CHECK_IN_CLEAN,
    CHECK_IN_ACTED,
    OFFLINE_REDIRECT_DONE,
    GOAL_CREATED,
    EMPTY_LEDGER,
}

data class PersonalityMessage(
    val headline: String,
    val body: String,
    val badgeTag: String,
)

object PersonalityEngine {

    val offlineChallenges: List<Pair<String, String>> = listOf(
        "Cold Water Reset" to "Splash ice-cold water on your face and drink a full glass right now.",
        "20-Rep Detour" to "Drop for 20 pushups or squats. Hijack the blood flow elsewhere.",
        "Touch Grass DLC" to "Leave your phone inside and step outside for 4 minutes of real air.",
        "Kitchen Sabotage" to "Go wash three dishes or tidy one chaotic surface immediately.",
        "Text a Real Human" to "Send an actual meme or check-in text to a friend you haven't pinged.",
        "Analog Pages" to "Read 5 pages of an actual paper book or sketch something terrible.",
    )

    fun greetingForHour(hour: Int, intensity: RoastIntensity, discreetMode: Boolean): String {
        if (discreetMode) {
            return when {
                hour < 12 -> "Morning Focus Audit"
                hour < 17 -> "Afternoon Habit Review"
                else -> "Evening Protocol Check"
            }
        }
        return when (intensity) {
            RoastIntensity.GENTLE -> when {
                hour < 5 -> "Burning the midnight oil?"
                hour < 12 -> "Fresh morning, clean slate."
                hour < 17 -> "Afternoon check-in, steady pace."
                else -> "Evening wind-down. Stay grounded."
            }
            RoastIntensity.SAVAGE -> when {
                hour < 5 -> "Suspiciously late to be scrolling."
                hour < 12 -> "Morning audit. No lying to the ledger."
                hour < 17 -> "Midday accountability check."
                else -> "Danger hours approaching. Lock in."
            }
            RoastIntensity.UNHINGED -> when {
                hour < 5 -> "The 3 AM Gremlin Hour has commenced."
                hour < 12 -> "Rise and shine, Chief Executive of Impulse."
                hour < 17 -> "Afternoon tribunal is now in session."
                else -> "Nightfall: Historically when plots go sideways."
            }
        }
    }

    fun bannerCommentary(
        stats: LedgerStats,
        intensity: RoastIntensity,
        discreetMode: Boolean,
        seed: Int = 0,
    ): PersonalityMessage {
        if (!stats.hasAnyData) {
            return react(ReactionEvent.EMPTY_LEDGER, intensity, discreetMode, seed)
        }
        if (stats.goalProgress.any { it.isExceeded }) {
            return react(ReactionEvent.LIMIT_EXCEEDED, intensity, discreetMode, seed)
        }
        val inactiveDays = stats.daysSinceLastAnyLog ?: 0
        if (inactiveDays >= 3) {
            return react(ReactionEvent.INACTIVE_GAP, intensity, discreetMode, seed)
        }
        if (stats.currentStreakDays in listOf(3, 7, 14, 30, 60, 90)) {
            return react(ReactionEvent.MILESTONE_REACHED, intensity, discreetMode, seed)
        }
        return when (intensity) {
            RoastIntensity.GENTLE -> PersonalityMessage(
                headline = "${stats.currentStreakDays}-day streak active",
                body = if (stats.checkedInToday) {
                    "Today's check-in is logged. Keep protecting your focus."
                } else {
                    "Take 15 seconds for today's check-in—future you appreciates receipts."
                },
                badgeTag = "GENTLE",
            )
            RoastIntensity.SAVAGE -> PersonalityMessage(
                headline = if (stats.currentStreakDays > 0) {
                    "Day ${stats.currentStreakDays}: Still standing"
                } else {
                    "Day 0: Freshly humbled"
                },
                body = if (stats.totalResistedUrges > 0) {
                    "You've turned down ${stats.totalResistedUrges} urge${if (stats.totalResistedUrges == 1) "" else "s"} on record. Don't get cocky now."
                } else {
                    "Your ledger is open and watching. Log a real check-in or admit you're winging it."
                },
                badgeTag = "SAVAGE",
            )
            RoastIntensity.UNHINGED -> PersonalityMessage(
                headline = if (stats.currentStreakDays >= 3) {
                    "ALERT: ${stats.currentStreakDays} DAYS OF UNCHECKED DISCIPLINE"
                } else {
                    "THE LEDGER KEEPER IS TAKING NOTES"
                },
                body = "Current personal record sits at ${stats.personalRecordDays} days. Historians are sharpening their quills.",
                badgeTag = "UNHINGED",
            )
        }
    }

    fun react(
        event: ReactionEvent,
        intensity: RoastIntensity,
        discreetMode: Boolean = false,
        seed: Int = DateUtils.currentHourOfDay(),
    ): PersonalityMessage {
        if (discreetMode) {
            return when (event) {
                ReactionEvent.URGE_RESISTED -> PersonalityMessage("Impulse Redirected", "Logged a successful focus redirect.", "LOGGED")
                ReactionEvent.STREAK_BROKEN -> PersonalityMessage("Cycle Reset", "New baseline started from today.", "RESET")
                ReactionEvent.MILESTONE_REACHED -> PersonalityMessage("Milestone Logged", "Consistent adherence recorded.", "MILESTONE")
                ReactionEvent.LIMIT_EXCEEDED -> PersonalityMessage("Threshold Exceeded", "Target budget has been crossed.", "ALERT")
                ReactionEvent.EMPTY_LEDGER -> PersonalityMessage("Clean Ledger", "Log your first check-in or activity to begin.", "READY")
                else -> PersonalityMessage("Entry Saved", "Focus ledger updated locally.", "SAVED")
            }
        }

        val options: List<Pair<String, String>> = when (event) {
            ReactionEvent.STREAK_BROKEN -> when (intensity) {
                RoastIntensity.GENTLE -> listOf(
                    "Reset logged" to "A reset isn't erasure—your previous progress still happened. Dust off and start fresh.",
                    "Back to square one" to "Honesty in the ledger matters more than a pretty number. Take a breath.",
                )
                RoastIntensity.SAVAGE -> listOf(
                    "Streak departed" to "Your streak has left the building. Security footage is mysteriously unavailable.",
                    "Plot twist" to "Well, that escalated predictably. At least you actually logged it instead of ghosting the app.",
                )
                RoastIntensity.UNHINGED -> listOf(
                    "BREAKING NEWS" to "Local streak tragically vaporized. Crisis PR team has been summoned to the breakroom.",
                    "SIRENS BLARING" to "The streak monument just crumbled into artisanal dust. Rebuild immediately!",
                )
            }
            ReactionEvent.URGE_RESISTED -> when (intensity) {
                RoastIntensity.GENTLE -> listOf(
                    "Solid win" to "You paused, stayed intentional, and let the wave pass. Well handled.",
                    "Line held" to "One more rep for self-control. That was real effort.",
                )
                RoastIntensity.SAVAGE -> listOf(
                    "Character development" to "Character development detected. The plot actually thickens.",
                    "Shockingly composed" to "Look at you saying 'no' like a functioning adult. Who authorized this?",
                )
                RoastIntensity.UNHINGED -> listOf(
                    "STATUE COMMISSIONED" to "An impulse charged the gates and you calmly closed the drawbridge in its face!",
                    "LEGENDARY PARRY" to "Frame-perfect dodge! Even your dopamine receptors are confused right now.",
                )
            }
            ReactionEvent.MILESTONE_REACHED -> when (intensity) {
                RoastIntensity.GENTLE -> listOf(
                    "Milestone unlocked" to "Consistency is quietly compounding. Take a moment to appreciate the work.",
                )
                RoastIntensity.SAVAGE -> listOf(
                    "Call the historians" to "Someone call the historians. We have witnessed genuine personal growth.",
                )
                RoastIntensity.UNHINGED -> listOf(
                    "NATIONAL HOLIDAY" to "Declare a bank holiday! Sound the brass section! A milestone has fallen!",
                )
            }
            ReactionEvent.INACTIVE_GAP -> when (intensity) {
                RoastIntensity.GENTLE -> listOf(
                    "Long time no see" to "Whenever you're ready to check back in, your ledger is right here—no judgment.",
                )
                RoastIntensity.SAVAGE -> listOf(
                    "Proof of life?" to "Hello? Is this account still inhabited by a functioning human?",
                )
                RoastIntensity.UNHINGED -> listOf(
                    "MISSING PERSON REPORT" to "Three days without a pulse on the ledger. Should we send a search party or a snack?",
                )
            }
            ReactionEvent.LIMIT_EXCEEDED -> when (intensity) {
                RoastIntensity.GENTLE -> listOf(
                    "Over target" to "You passed your chosen limit. Notice what triggered it and adjust gently tomorrow.",
                )
                RoastIntensity.SAVAGE -> listOf(
                    "Budget audit" to "The budget committee has reviewed your expenditure. They have serious concerns.",
                )
                RoastIntensity.UNHINGED -> listOf(
                    "DEFICIT EMERGENCY" to "You blew straight past the guardrail, took the guardrail with you, and waved at the auditors!",
                )
            }
            ReactionEvent.CHECK_IN_CLEAN -> when (intensity) {
                RoastIntensity.GENTLE -> listOf(
                    "Check-in sealed" to "Nice honesty and steady footing today. Keep the momentum.",
                )
                RoastIntensity.SAVAGE -> listOf(
                    "Clean receipt" to "Check-in filed without incident. Suspiciously responsible behavior.",
                )
                RoastIntensity.UNHINGED -> listOf(
                    "PRISTINE AUDIT" to "Stamped in wax! Approved by the Grand Ministry of Self-Control!",
                )
            }
            ReactionEvent.CHECK_IN_ACTED -> when (intensity) {
                RoastIntensity.GENTLE -> listOf(
                    "Logged honestly" to "Tracking setbacks takes guts. Use the trigger note to spot the pattern.",
                )
                RoastIntensity.SAVAGE -> listOf(
                    "Confession filed" to "The ledger appreciates the honesty, even if your willpower clocked out early.",
                )
                RoastIntensity.UNHINGED -> listOf(
                    "COURT TRANSCRIPT RECORDED" to "Bold of you to hand the prosecutor your own timestamped receipt. Respect the candor.",
                )
            }
            ReactionEvent.OFFLINE_REDIRECT_DONE -> when (intensity) {
                RoastIntensity.GENTLE -> listOf(
                    "Great redirect" to "Stepping away into real life works wonders. Count that as a win.",
                )
                RoastIntensity.SAVAGE -> listOf(
                    "Touch Grass DLC" to "You actually stepped into the physical realm instead of folding. Impressive.",
                )
                RoastIntensity.UNHINGED -> listOf(
                    "DIMENSIONAL SHIFT" to "You escaped the glowing rectangle and conquered physical reality!",
                )
            }
            ReactionEvent.GOAL_CREATED -> when (intensity) {
                RoastIntensity.GENTLE -> listOf(
                    "Target set" to "A clear boundary makes progress measurable. You've got this.",
                )
                RoastIntensity.SAVAGE -> listOf(
                    "Contract signed" to "New goal locked in. Let's see how long before 'tomorrow' gets booked again.",
                )
                RoastIntensity.UNHINGED -> listOf(
                    "BINDING OATH" to "Etched into digital stone! The Ledger Keeper will remember this promise.",
                )
            }
            ReactionEvent.EMPTY_LEDGER -> when (intensity) {
                RoastIntensity.GENTLE -> listOf(
                    "Blank ledger" to "Start with a quick check-in or set a goal. Everything stays strictly on your device.",
                )
                RoastIntensity.SAVAGE -> listOf(
                    "Zero receipts yet" to "Suspiciously spotless ledger. Either you're a monk or you haven't logged a single thing yet.",
                )
                RoastIntensity.UNHINGED -> listOf(
                    "THE ARCHIVE AWAITS" to "Not a single ink blot on record! Give the Ledger Keeper something to work with!",
                )
            }
        }

        val choice = options[abs(seed) % options.size]
        return PersonalityMessage(
            headline = choice.first,
            body = choice.second,
            badgeTag = intensity.name,
        )
    }

    fun generateDataGroundedRoast(
        stats: LedgerStats,
        intensity: RoastIntensity,
        discreetMode: Boolean,
        seed: Int,
    ): PersonalityMessage {
        if (discreetMode) {
            return PersonalityMessage(
                headline = "Pattern Summary",
                body = if (!stats.hasAnyData) {
                    "No activity records yet. Add entries to reveal real pattern insights."
                } else {
                    "Tracked ${stats.totalTrackedDays} days · Streak: ${stats.currentStreakDays}d · Resisted: ${stats.totalResistedUrges}."
                },
                badgeTag = "AUDIT",
            )
        }

        if (!stats.hasAnyData) {
            return when (intensity) {
                RoastIntensity.GENTLE -> PersonalityMessage(
                    headline = "Nothing to roast yet",
                    body = "You haven't logged any activities, urges, or check-ins yet—so I can't invent drama out of thin air.",
                    badgeTag = "HONEST AUDIT",
                )
                RoastIntensity.SAVAGE -> PersonalityMessage(
                    headline = "Zero evidence on file",
                    body = "I'd love to roast your patterns, but you've logged literally 0 entries. Nice try dodging the audit.",
                    badgeTag = "NO RECEIPTS",
                )
                RoastIntensity.UNHINGED -> PersonalityMessage(
                    headline = "THE COURT HAS NO EXHIBITS",
                    body = "Zero check-ins, zero urges, zero activities! Are you trying to starve a comedy AI-free accountability daemon?!",
                    badgeTag = "EMPTY VAULT",
                )
            }
        }

        val candidates = mutableListOf<PersonalityMessage>()
        val topTrigger = stats.triggerBreakdown.firstOrNull()
        val peakHour = stats.peakHourLabel
        val rate = stats.resistanceRatePercent

        if (topTrigger != null) {
            val pct = (topTrigger.fraction * 100).toInt()
            candidates += when (intensity) {
                RoastIntensity.GENTLE -> PersonalityMessage(
                    headline = "Top pattern: ${topTrigger.name}",
                    body = "${topTrigger.name} shows up in $pct% of your logged triggers (${topTrigger.count}x). Planning around it will pay off fast.",
                    badgeTag = "TRIGGER INSIGHT",
                )
                RoastIntensity.SAVAGE -> PersonalityMessage(
                    headline = "${topTrigger.name} owns rent in your head",
                    body = "${topTrigger.name} accounts for $pct% of your logged triggers (${topTrigger.count} times). Maybe get a hobby that isn't '${topTrigger.name}'.",
                    badgeTag = "SAVAGE AUDIT",
                )
                RoastIntensity.UNHINGED -> PersonalityMessage(
                    headline = "PUBLIC ENEMY #1: ${topTrigger.name.uppercase()}",
                    body = "${topTrigger.count} logged appearances ($pct%)! '${topTrigger.name}' is practically on your payroll at this point!",
                    badgeTag = "UNHINGED AUDIT",
                )
            }
        }

        if (peakHour != null) {
            candidates += when (intensity) {
                RoastIntensity.GENTLE -> PersonalityMessage(
                    headline = "Watch the $peakHour window",
                    body = "Most of your logged moments cluster around $peakHour. Setting a quiet boundary before then could help.",
                    badgeTag = "CLOCK PATTERN",
                )
                RoastIntensity.SAVAGE -> PersonalityMessage(
                    headline = "Your calendar fears $peakHour",
                    body = "Statistically, $peakHour is when your willpower quietly leaves for cigarettes.",
                    badgeTag = "TIME STAMPED",
                )
                RoastIntensity.UNHINGED -> PersonalityMessage(
                    headline = "THE CURSED HOUR: $peakHour",
                    body = "Every time the clock strikes $peakHour, the Ledger Keeper braces for impact.",
                    badgeTag = "CHRONICLE",
                )
            }
        }

        if (rate != null) {
            candidates += when {
                rate >= 70 -> when (intensity) {
                    RoastIntensity.GENTLE -> PersonalityMessage(
                        headline = "$rate% urge resistance",
                        body = "You've held off $rate% of logged urges across ${stats.totalTrackedDays} tracked days. Serious consistency.",
                        badgeTag = "STRONG DEFENSE",
                    )
                    RoastIntensity.SAVAGE -> PersonalityMessage(
                        headline = "$rate% resistance? Who are you?",
                        body = "Stopping $rate% of logged urges across ${stats.totalTrackedDays} tracked days is weirdly competent. Blink twice if you've been replaced.",
                        badgeTag = "SUSPICIOUSLY GOOD",
                    )
                    RoastIntensity.UNHINGED -> PersonalityMessage(
                        headline = "$rate% RESISTANCE SHIELD OPERATIONAL",
                        body = "Across ${stats.totalTrackedDays} tracked days, impulses keep bouncing off your forcefield like moths on a floodlight!",
                        badgeTag = "FORTRESS",
                    )
                }
                else -> when (intensity) {
                    RoastIntensity.GENTLE -> PersonalityMessage(
                        headline = "$rate% resistance so far",
                        body = "You've resisted ${stats.totalResistedUrges} urges and logged ${stats.totalActedUrges} acted impulses. Every pause shifts that ratio.",
                        badgeTag = "IN PROGRESS",
                    )
                    RoastIntensity.SAVAGE -> PersonalityMessage(
                        headline = "$rate% resistance rate",
                        body = "${stats.totalResistedUrges} wins vs ${stats.totalActedUrges} folds. Your impulses have a decent win-loss record against you.",
                        badgeTag = "REALITY CHECK",
                    )
                    RoastIntensity.UNHINGED -> PersonalityMessage(
                        headline = "DEFENSE RATING: $rate%",
                        body = "${stats.totalActedUrges} breached gates vs ${stats.totalResistedUrges} heroic stands! Summon the Urge Shield immediately!",
                        badgeTag = "SIEGE REPORT",
                    )
                }
            }
        }

        candidates += when (intensity) {
            RoastIntensity.GENTLE -> PersonalityMessage(
                headline = "${stats.currentStreakDays}d streak · ${stats.personalRecordDays}d best",
                body = "You've logged across ${stats.totalTrackedDays} distinct days. Showing up to track is half the battle.",
                badgeTag = "LEDGER PULSE",
            )
            RoastIntensity.SAVAGE -> PersonalityMessage(
                headline = "Current: ${stats.currentStreakDays}d · Peak: ${stats.personalRecordDays}d",
                body = if (stats.currentStreakDays < stats.personalRecordDays) {
                    "You once reached ${stats.personalRecordDays} days, and right now you're at ${stats.currentStreakDays}. Your past self is side-eyeing you."
                } else {
                    "You're sitting at your personal best of ${stats.personalRecordDays} days. Tomorrow is getting suspiciously confident."
                },
                badgeTag = "COMPARISON",
            )
            RoastIntensity.UNHINGED -> PersonalityMessage(
                headline = "STREAK CHRONICLE: ${stats.currentStreakDays}D / BEST ${stats.personalRecordDays}D",
                body = "Across ${stats.totalTrackedDays} tracked days and ${stats.totalCheckIns} check-ins, this ledger has seen things!",
                badgeTag = "ARCHIVES",
            )
        }

        return candidates[abs(seed) % candidates.size]
    }

    fun surpriseWhisper(
        section: String,
        intensity: RoastIntensity,
        stats: LedgerStats,
        seed: Int,
    ): String? {
        val pool = when (section) {
            "analytics" -> when (intensity) {
                RoastIntensity.GENTLE -> listOf("Numbers don't judge—they just hand you a flashlight.")
                RoastIntensity.SAVAGE -> listOf("Ah yes, visiting the charts to admire your questionable Tuesday decisions.")
                RoastIntensity.UNHINGED -> listOf("BEHOLD THE SACRED GEOMETRY OF YOUR IMPULSES.")
            }
            "goals" -> when (intensity) {
                RoastIntensity.GENTLE -> listOf("Small boundaries beat grand promises every single week.")
                RoastIntensity.SAVAGE -> listOf("Tomorrow is getting suspiciously busy. You've booked it for the last seven days.")
                RoastIntensity.UNHINGED -> listOf("THE GOAL TRIBUNAL DEMANDS ACTION, NOT JUST OPTIMISTIC SLIDERS.")
            }
            "history" -> when (intensity) {
                RoastIntensity.GENTLE -> listOf("Every dot on the calendar is proof you stayed honest with yourself.")
                RoastIntensity.SAVAGE -> listOf("Welcome to the museum of timestamped receipts.")
                RoastIntensity.UNHINGED -> listOf("OPENING THE FORBIDDEN SCROLLS OF YESTERDAY...")
            }
            else -> if (stats.currentStreakDays >= 7) {
                listOf("Easter egg unlocked: The Ledger Keeper is mildly impressed (don't tell anyone).")
            } else {
                listOf("Rare note: Hydration and closing 14 browser tabs solves 40% of bad ideas.")
            }
        }
        return pool[abs(seed) % pool.size]
    }
}
