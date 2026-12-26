package com.example.domain

import com.example.data.model.RoastIntensity
import com.example.ui.components.MascotExpression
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
    APP_OPEN,
    OPEN_ANALYTICS,
}

data class PersonalityMessage(
    val headline: String,
    val body: String,
    val badgeTag: String,
    val expression: MascotExpression = MascotExpression.CURIOUS,
)

/**
 * Curated local personality & mascot reaction engine.
 * The shadow creature mascot has NO name — never assign or display a mascot name.
 * Never fabricates statistics.
 */
object PersonalityEngine {

    val offlineChallenges: List<Pair<String, String>> = listOf(
        "Cold Water Reset" to "Splash cold water on your face and drink a full glass slowly.",
        "20-Rep Detour" to "Knock out 20 squats or pushups to shift your nervous system gears.",
        "Step Outside" to "Leave the phone on the desk and grab 3 minutes of actual outdoor air.",
        "Surface Reset" to "Clear one cluttered surface or wash three dishes right now.",
        "Text Someone Real" to "Send a normal message to a friend you've been meaning to catch up with.",
        "Paper & Ink" to "Read 4 pages of a physical book or doodle something terrible.",
    )

    val groundingSteps: List<String> = listOf(
        "Notice 5 things you can see around you.",
        "Touch 4 distinct textures within arm's reach.",
        "Identify 3 subtle background sounds.",
        "Notice 2 scents (or simply take 2 slow breaths).",
        "Name 1 practical thing you'll do in the next 10 minutes.",
    )

    fun greetingForHour(hour: Int, intensity: RoastIntensity, discreetMode: Boolean): String {
        if (discreetMode) {
            return when {
                hour < 12 -> "Morning focus check."
                hour < 17 -> "Afternoon review."
                else -> "Evening protocol."
            }
        }
        return when (intensity) {
            RoastIntensity.GENTLE -> when {
                hour < 5 -> "Still awake? Take it easy tonight."
                hour < 12 -> "Good morning. Clean slate."
                hour < 17 -> "Good afternoon. Steady rhythm."
                else -> "Evening wind-down. Stay grounded."
            }
            RoastIntensity.SAVAGE -> when {
                hour < 5 -> "Bold time to be awake and holding a phone."
                hour < 12 -> "Back again. I was beginning to enjoy the silence."
                hour < 17 -> "Midday audit. Try looking productive."
                else -> "Danger hours approaching. Keep the drawbridge up."
            }
            RoastIntensity.UNHINGED -> when {
                hour < 5 -> "THE 3 AM GOBLIN COURT IS NOW IN SESSION."
                hour < 12 -> "Rise and shine, Chief Negotiator of Impulse."
                hour < 17 -> "Afternoon tribunal! Hands off the questionable tabs."
                else -> "Sunset: statistically the start of plot twists."
            }
        }
    }

    fun bannerCommentary(
        stats: LedgerStats,
        intensity: RoastIntensity,
        discreetMode: Boolean,
        seed: Int = 0,
    ): PersonalityMessage {
        if (discreetMode) {
            return PersonalityMessage(
                headline = if (!stats.hasAnyData) "Ready to track" else "${stats.totalTrackedDays} tracked days",
                body = if (!stats.hasAnyData) "Log a check-in or activity to start your private ledger."
                else "${stats.totalResistedUrges} urges redirected · ${stats.totalCheckIns} check-ins on file.",
                badgeTag = "PRIVATE",
                expression = MascotExpression.CURIOUS,
            )
        }
        if (!stats.hasAnyData) return react(ReactionEvent.EMPTY_LEDGER, intensity, false, seed)
        if (stats.goalProgress.any { it.isExceeded }) return react(ReactionEvent.LIMIT_EXCEEDED, intensity, false, seed)
        if ((stats.daysSinceLastAnyLog ?: 0) >= 3) return react(ReactionEvent.INACTIVE_GAP, intensity, false, seed)
        if (stats.currentStreakDays in listOf(3, 7, 14, 30, 60, 90)) {
            return react(ReactionEvent.MILESTONE_REACHED, intensity, false, seed)
        }

        val primary = stats.primaryGoal
        if (primary != null && !primary.goalType.showsAbstinenceStreak) {
            return when (intensity) {
                RoastIntensity.GENTLE -> PersonalityMessage(
                    headline = "Goal pace: ${primary.statusText}",
                    body = primary.comparisonLabel + ". Steady tracking keeps it honest.",
                    badgeTag = "GENTLE",
                    expression = MascotExpression.SECRETLY_HAPPY,
                )
                RoastIntensity.SAVAGE -> PersonalityMessage(
                    headline = "Budget watch: ${primary.statusText}",
                    body = if (primary.isExceeded) "The spreadsheet is glaring at you." else "Within limits so far. Don't throw a parade yet.",
                    badgeTag = "SAVAGE",
                    expression = if (primary.isExceeded) MascotExpression.UNIMPRESSED else MascotExpression.SMUG,
                )
                RoastIntensity.UNHINGED -> PersonalityMessage(
                    headline = "THE NUMBERS SPEAK: ${primary.statusText.uppercase()}",
                    body = "Tracking frequency like a caffeinated actuary. Respect.",
                    badgeTag = "UNHINGED",
                    expression = MascotExpression.DELIGHTED,
                )
            }
        }

        return when (intensity) {
            RoastIntensity.GENTLE -> PersonalityMessage(
                headline = "${stats.currentStreakDays}-day streak on deck",
                body = if (stats.checkedInToday) "Today's check-in is sealed. Nice rhythm." else "A 15-second check-in keeps your story accurate.",
                badgeTag = "GENTLE",
                expression = MascotExpression.SECRETLY_HAPPY,
            )
            RoastIntensity.SAVAGE -> PersonalityMessage(
                headline = if (stats.currentStreakDays > 0) "Day ${stats.currentStreakDays}. Don't jinx it." else "Back again. Clean slate.",
                body = if (stats.totalResistedUrges > 0) "Well, well. ${stats.totalResistedUrges} urge${if (stats.totalResistedUrges == 1) "" else "s"} denied so far." else "Tomorrow is getting suspiciously busy. Maybe log today?",
                badgeTag = "SAVAGE",
                expression = if (stats.currentStreakDays >= 3) MascotExpression.PROUD else MascotExpression.CURIOUS,
            )
            RoastIntensity.UNHINGED -> PersonalityMessage(
                headline = "I'VE DECIDED YOU'RE NOT ENTIRELY HOPELESS",
                body = "${stats.personalRecordDays}d personal record on file. The shadow realm is intrigued.",
                badgeTag = "UNHINGED",
                expression = MascotExpression.DELIGHTED,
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
                ReactionEvent.URGE_RESISTED -> PersonalityMessage("Redirect logged", "Impulse paused and recorded independently.", "SAVED", MascotExpression.PROUD)
                ReactionEvent.STREAK_BROKEN -> PersonalityMessage("Entry saved", "Ledger updated with your latest record.", "UPDATED", MascotExpression.CURIOUS)
                ReactionEvent.MILESTONE_REACHED -> PersonalityMessage("Milestone reached", "Consistent tracking milestone unlocked.", "MILESTONE", MascotExpression.DELIGHTED)
                ReactionEvent.LIMIT_EXCEEDED -> PersonalityMessage("Limit crossed", "Active goal threshold exceeded.", "ALERT", MascotExpression.UNIMPRESSED)
                ReactionEvent.EMPTY_LEDGER -> PersonalityMessage("Clean slate", "Record your first entry to populate insights.", "READY", MascotExpression.CURIOUS)
                else -> PersonalityMessage("Saved locally", "Stored strictly on this device.", "LOGGED", MascotExpression.SECRETLY_HAPPY)
            }
        }

        val options: List<Triple<String, String, MascotExpression>> = when (event) {
            ReactionEvent.STREAK_BROKEN -> when (intensity) {
                RoastIntensity.GENTLE -> listOf(
                    Triple("An unfortunate chapter", "Not the end of the book, though. Honesty beats pretending.", MascotExpression.CURIOUS),
                    Triple("Reset recorded", "Your previous wins didn't evaporate. Take a breath and keep tracking.", MascotExpression.SECRETLY_HAPPY),
                )
                RoastIntensity.SAVAGE -> listOf(
                    Triple("Plot twist", "An unfortunate chapter. Not the end of the book, though.", MascotExpression.UNIMPRESSED),
                    Triple("Security footage missing", "Your streak has left the building. At least you actually logged it.", MascotExpression.DRAMATICALLY_OFFENDED),
                )
                RoastIntensity.UNHINGED -> listOf(
                    Triple("STOP THE PRESSES", "The streak monument just exploded into artisanal confetti. Rebuild at dawn!", MascotExpression.HORRIFIED),
                    Triple("DRAMATIC GASP", "I looked away for FIVE minutes! Respect the brutal honesty, though.", MascotExpression.DRAMATICALLY_OFFENDED),
                )
            }
            ReactionEvent.URGE_RESISTED -> when (intensity) {
                RoastIntensity.GENTLE -> listOf(
                    Triple("Well handled", "You noticed the wave and let it pass. Quiet strength right there.", MascotExpression.SECRETLY_HAPPY),
                )
                RoastIntensity.SAVAGE -> listOf(
                    Triple("Well, well", "Well, well. Somebody has discovered self-control.", MascotExpression.SMUG),
                    Triple("Don't look at me", "Don't look at me. I'm not proud of you. ...Fine. A little.", MascotExpression.SECRETLY_HAPPY),
                )
                RoastIntensity.UNHINGED -> listOf(
                    Triple("FRAME-PERFECT PARRY", "An impulse charged the gates and you slammed the drawbridge shut!", MascotExpression.DELIGHTED),
                )
            }
            ReactionEvent.MILESTONE_REACHED -> when (intensity) {
                RoastIntensity.GENTLE -> listOf(
                    Triple("Milestone reached", "Steady effort adds up quietly. Nice work keeping your word.", MascotExpression.PROUD),
                )
                RoastIntensity.SAVAGE -> listOf(
                    Triple("Not entirely hopeless", "I've decided you're not entirely hopeless.", MascotExpression.PROUD),
                )
                RoastIntensity.UNHINGED -> listOf(
                    Triple("SOUND THE HORNS", "Alert the historians! Alert the neighbours! Genuine consistency detected!", MascotExpression.DELIGHTED),
                )
            }
            ReactionEvent.INACTIVE_GAP -> when (intensity) {
                RoastIntensity.GENTLE -> listOf(
                    Triple("Welcome back", "No guilt here. Pick up right where you left off.", MascotExpression.CURIOUS),
                )
                RoastIntensity.SAVAGE -> listOf(
                    Triple("Oh, you live here", "Back again. I was beginning to enjoy the silence.", MascotExpression.SLEEPY),
                )
                RoastIntensity.UNHINGED -> listOf(
                    Triple("WHO DISTURBS MY NAP", "Three days of silence and suddenly you remember the ledger exists!", MascotExpression.CONFUSED),
                )
            }
            ReactionEvent.LIMIT_EXCEEDED -> when (intensity) {
                RoastIntensity.GENTLE -> listOf(
                    Triple("Over target", "You crossed your chosen limit. Notice what led up to it, then reset tomorrow.", MascotExpression.CURIOUS),
                )
                RoastIntensity.SAVAGE -> listOf(
                    Triple("Budget concerns", "Your calendar has started asking questions.", MascotExpression.UNIMPRESSED),
                )
                RoastIntensity.UNHINGED -> listOf(
                    Triple("AUDITOR ALARM", "You sprinted past the guardrail and waved cheerfully at the spreadsheet!", MascotExpression.HORRIFIED),
                )
            }
            ReactionEvent.CHECK_IN_CLEAN -> when (intensity) {
                RoastIntensity.GENTLE -> listOf(Triple("Check-in saved", "Thanks for showing up honestly today.", MascotExpression.SECRETLY_HAPPY))
                RoastIntensity.SAVAGE -> listOf(Triple("Sealed without drama", "A clean check-in. Suspiciously responsible of you.", MascotExpression.SMUG))
                RoastIntensity.UNHINGED -> listOf(Triple("WAX-SEALED PERFECTION", "Filed in the vault of remarkably decent choices!", MascotExpression.PROUD))
            }
            ReactionEvent.CHECK_IN_ACTED -> when (intensity) {
                RoastIntensity.GENTLE -> listOf(Triple("Honest check-in", "Recording the hard days makes patterns visible.", MascotExpression.CURIOUS))
                RoastIntensity.SAVAGE -> listOf(Triple("Candor noted", "At least you're not lying to your own phone. That's rare.", MascotExpression.UNIMPRESSED))
                RoastIntensity.UNHINGED -> listOf(Triple("EXHIBITS FILED", "Handing the ledger your own receipts takes real guts.", MascotExpression.DRAMATICALLY_OFFENDED))
            }
            ReactionEvent.OFFLINE_REDIRECT_DONE -> when (intensity) {
                RoastIntensity.GENTLE -> listOf(Triple("Offline win", "Stepping away into real life resets the loop.", MascotExpression.PROUD))
                RoastIntensity.SAVAGE -> listOf(Triple("Touch Grass DLC", "You actually interacted with physical reality. Impressive.", MascotExpression.DELIGHTED))
                RoastIntensity.UNHINGED -> listOf(Triple("REALITY BREACH", "Escaped the glowing rectangle and lived to tell the tale!", MascotExpression.DELIGHTED))
            }
            ReactionEvent.GOAL_CREATED -> when (intensity) {
                RoastIntensity.GENTLE -> listOf(Triple("Goal active", "Clear targets make progress easy to measure.", MascotExpression.CURIOUS))
                RoastIntensity.SAVAGE -> listOf(Triple("Negotiations begin", "Tomorrow is getting suspiciously busy.", MascotExpression.SMUG))
                RoastIntensity.UNHINGED -> listOf(Triple("CONTRACT SEALED", "Etched in obsidian! Try not to bribe the referee.", MascotExpression.PROUD))
            }
            ReactionEvent.EMPTY_LEDGER -> when (intensity) {
                RoastIntensity.GENTLE -> listOf(Triple("Fresh ink", "Zero records yet. Start with a quick check-in whenever you're ready.", MascotExpression.CURIOUS))
                RoastIntensity.SAVAGE -> listOf(Triple("Suspiciously spotless", "Not a single entry on file. Either you're a monk or stalling.", MascotExpression.SLEEPY))
                RoastIntensity.UNHINGED -> listOf(Triple("EMPTY ARCHIVE", "No data! No drama! Give me *something* to inspect!", MascotExpression.CONFUSED))
            }
            ReactionEvent.APP_OPEN -> listOf(
                Triple("Back again", "Back again. I was beginning to enjoy the silence.", MascotExpression.CURIOUS)
            )
            ReactionEvent.OPEN_ANALYTICS -> listOf(
                Triple("Investigation underway", "Conducting an investigation into your own behaviour? Fascinating.", MascotExpression.SMUG)
            )
        }

        val pick = options[abs(seed) % options.size]
        return PersonalityMessage(
            headline = pick.first,
            body = pick.second,
            badgeTag = intensity.name,
            expression = pick.third,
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
                headline = "Ledger Summary",
                body = if (!stats.hasAnyData) "No records yet. Log an entry to reveal patterns."
                else "${stats.totalTrackedDays} tracked days · ${stats.totalResistedUrges} urges resisted · ${stats.totalSessionsExcludingRedirects} logged sessions.",
                badgeTag = "SUMMARY",
                expression = MascotExpression.CURIOUS,
            )
        }

        if (!stats.hasAnyData) {
            return when (intensity) {
                RoastIntensity.GENTLE -> PersonalityMessage(
                    "Nothing to roast yet",
                    "I refuse to invent stats you haven't logged. Drop one check-in first.",
                    "HONEST AUDIT",
                    MascotExpression.CURIOUS,
                )
                RoastIntensity.SAVAGE -> PersonalityMessage(
                    "Zero receipts detected",
                    "You've spent more time opening this app than logging a single real entry.",
                    "NO DATA",
                    MascotExpression.UNIMPRESSED,
                )
                RoastIntensity.UNHINGED -> PersonalityMessage(
                    "THE COURT HAS ZERO EXHIBITS",
                    "I came prepared for a theatrical roast and you handed me an empty binder!",
                    "EMPTY BINDER",
                    MascotExpression.DRAMATICALLY_OFFENDED,
                )
            }
        }

        val pool = mutableListOf<PersonalityMessage>()
        val topTrigger = stats.triggerBreakdown.firstOrNull()
        if (topTrigger != null) {
            val pct = (topTrigger.fraction * 100).toInt()
            pool += when (intensity) {
                RoastIntensity.GENTLE -> PersonalityMessage(
                    "Top trigger: ${topTrigger.name}",
                    "${topTrigger.name} showed up in $pct% of your tagged entries (${topTrigger.count}x). Good to spot early.",
                    "PATTERN",
                    MascotExpression.CURIOUS,
                )
                RoastIntensity.SAVAGE -> PersonalityMessage(
                    "${topTrigger.name} runs your schedule",
                    "${topTrigger.name} accounts for $pct% of your triggers (${topTrigger.count} times). Maybe revoke its VIP pass.",
                    "TRIGGER ROAST",
                    MascotExpression.SMUG,
                )
                RoastIntensity.UNHINGED -> PersonalityMessage(
                    "RECURRING VILLAIN: ${topTrigger.name.uppercase()}",
                    "${topTrigger.count} sightings ($pct%)! '${topTrigger.name}' should really be paying rent here.",
                    "EXPOSED",
                    MascotExpression.HORRIFIED,
                )
            }
        }

        stats.peakHourLabel?.let { hr ->
            pool += when (intensity) {
                RoastIntensity.GENTLE -> PersonalityMessage("Watch $hr", "Most timed entries cluster around $hr.", "TIME NOTE", MascotExpression.CURIOUS)
                RoastIntensity.SAVAGE -> PersonalityMessage("Your calendar fears $hr", "Between $hr, your discipline quietly slips out the side door.", "TIME STAMPED", MascotExpression.UNIMPRESSED)
                RoastIntensity.UNHINGED -> PersonalityMessage("THE CURSED HOUR: $hr", "I literally set an alarm just to watch you negotiate with yourself at $hr.", "CHRONICLE", MascotExpression.DRAMATICALLY_OFFENDED)
            }
        }

        stats.resistanceRatePercent?.let { rate ->
            pool += when (intensity) {
                RoastIntensity.GENTLE -> PersonalityMessage("$rate% urges resisted", "${stats.totalResistedUrges} resisted out of ${stats.totalUrges} logged urges.", "RESISTANCE", MascotExpression.SECRETLY_HAPPY)
                RoastIntensity.SAVAGE -> PersonalityMessage(
                    if (rate >= 70) "$rate% resistance? Who swapped you?" else "$rate% resistance rating",
                    if (rate >= 70) "Turning down $rate% of logged urges is suspiciously functional." else "You've spent more time negotiating with your goals than following them (${stats.totalResistedUrges}/${stats.totalUrges} resisted).",
                    "SCOREBOARD",
                    if (rate >= 70) MascotExpression.PROUD else MascotExpression.SMUG,
                )
                RoastIntensity.UNHINGED -> PersonalityMessage(
                    "DEFENSE SHIELD: $rate%",
                    "${stats.totalResistedUrges} heroic parries vs ${stats.totalActedUrges} plot twists across ${stats.totalTrackedDays} tracked days!",
                    "SIEGE REPORT",
                    if (rate >= 65) MascotExpression.DELIGHTED else MascotExpression.HORRIFIED,
                )
            }
        }

        pool += PersonalityMessage(
            headline = if (intensity == RoastIntensity.UNHINGED) "TRACKED ACROSS ${stats.totalTrackedDays} DAYS" else "Your calendar has started asking questions",
            body = "${stats.totalTrackedDays} distinct days, ${stats.totalSessionsExcludingRedirects} logged session(s), and ${stats.totalCheckIns} check-in(s) on file.",
            badgeTag = intensity.name,
            expression = if (stats.currentStreakDays >= 3) MascotExpression.SECRETLY_HAPPY else MascotExpression.CONFUSED,
        )

        return pool[abs(seed) % pool.size]
    }

    fun ambientWhisper(section: String, intensity: RoastIntensity, seed: Int): Pair<String, MascotExpression> {
        val pool = when (section) {
            "insights" -> when (intensity) {
                RoastIntensity.GENTLE -> listOf("Patterns are just data giving you a gentle heads-up." to MascotExpression.CURIOUS)
                RoastIntensity.SAVAGE -> listOf("Conducting an investigation into your own behaviour? Fascinating." to MascotExpression.SMUG)
                RoastIntensity.UNHINGED -> listOf("BEHOLD! THE SACRED GEOMETRY OF QUESTIONABLE DECISIONS." to MascotExpression.DELIGHTED)
            }
            "ledger" -> when (intensity) {
                RoastIntensity.GENTLE -> listOf("Every dot on the calendar represents honest effort." to MascotExpression.SECRETLY_HAPPY)
                RoastIntensity.SAVAGE -> listOf("Ah, visiting the museum of timestamped receipts." to MascotExpression.SMUG)
                RoastIntensity.UNHINGED -> listOf("UNSEALING THE ANCIENT SCROLLS OF TUESDAY..." to MascotExpression.CURIOUS)
            }
            else -> listOf(
                "Tomorrow is getting suspiciously busy." to MascotExpression.UNIMPRESSED,
                "Secret note: I live behind the glass panels. Don't tap too hard." to MascotExpression.CURIOUS,
            )
        }
        return pool[abs(seed) % pool.size]
    }

    fun greetingVariantsForHour(
        hour: Int,
        intensity: RoastIntensity,
        discreetMode: Boolean,
    ): List<String> {
        if (discreetMode) {
            return when {
                hour < 12 -> listOf("Morning focus check.", "New day, clean slate.", "Quiet morning log.")
                hour < 17 -> listOf("Afternoon review.", "Midday status check.", "Steady pace today.")
                else -> listOf("Evening protocol.", "Day wrapping up.", "Nightly check-in ready.")
            }
        }
        return when (intensity) {
            RoastIntensity.GENTLE -> when {
                hour < 5 -> listOf("Still awake? Take it easy tonight.", "Late hours—be kind to your future self.", "Quiet night check-in.")
                hour < 12 -> listOf("Good morning. Clean slate.", "Fresh coffee, fresh choices.", "Ease into today steadily.")
                hour < 17 -> listOf("Good afternoon. Steady rhythm.", "Halfway through—how's the headspace?", "Quick pause, honest check.")
                else -> listOf("Evening wind-down. Stay grounded.", "Almost tomorrow. Protect your rest.", "Gentle check before lights out.")
            }
            RoastIntensity.SAVAGE -> when {
                hour < 5 -> listOf("Bold time to be awake and holding a phone.", "Nothing productive happens at this hour.", "Even my eyes are judging the clock.")
                hour < 12 -> listOf("Back again. I was beginning to enjoy the silence.", "Morning audit: let's see who wins today.", "Fresh day, suspiciously optimistic mood.")
                hour < 17 -> listOf("Midday audit. Try looking productive.", "Afternoon slump detected in the atmosphere.", "Checking in, or procrastinating in style?")
                else -> listOf("Danger hours approaching. Keep the drawbridge up.", "Sunset: statistically dramatic.", "Evening shift—stay sharp, chief.")
            }
            RoastIntensity.UNHINGED -> when {
                hour < 5 -> listOf("THE 3 AM GOBLIN COURT IS NOW IN SESSION.", "Sleep is free, yet here we are.", "Owl mode unlocked. Zero witnesses.")
                hour < 12 -> listOf("Rise and shine, Chief Negotiator of Impulse.", "Morning plot twist: maybe behave today?", "New dawn, same questionable inner monologue.")
                hour < 17 -> listOf("Afternoon tribunal! Hands off the questionable tabs.", "Plot twist energy is unusually high.", "Boredom just knocked. Don't open the door.")
                else -> listOf("Sunset: statistically the start of plot twists.", "Evening boss fight begins shortly.", "The curtain rises on tonight's decisions.")
            }
        }
    }

    /**
     * Generates a rich, non-repeating list of independent companion observations
     * strictly grounded in actual recorded stats. Zero invented numbers.
     */
    fun companionObservationPool(
        stats: LedgerStats,
        intensity: RoastIntensity,
        discreetMode: Boolean,
    ): List<PersonalityMessage> {
        if (discreetMode) {
            if (!stats.hasAnyData) {
                return listOf(
                    PersonalityMessage("No records yet", "Log a check-in or entry whenever ready.", "PRIVATE", MascotExpression.CURIOUS),
                    PersonalityMessage("Local storage only", "Everything stays privately on this device.", "OFFLINE", MascotExpression.SECRETLY_HAPPY),
                )
            }
            return listOf(
                PersonalityMessage(
                    "${stats.totalTrackedDays} tracked day(s)",
                    "${stats.totalCheckIns} check-in(s) · ${stats.totalResistedUrges} impulse(s) redirected.",
                    "SUMMARY",
                    MascotExpression.CURIOUS,
                ),
                PersonalityMessage(
                    if (stats.checkedInToday) "Today checked in" else "Check-in open",
                    "Week comparison: ${stats.weekSessionCount} vs ${stats.prevWeekSessionCount} last week.",
                    "PACE",
                    MascotExpression.SECRETLY_HAPPY,
                ),
            )
        }

        val list = mutableListOf<PersonalityMessage>()

        if (!stats.hasAnyData) {
            list += when (intensity) {
                RoastIntensity.GENTLE -> listOf(
                    PersonalityMessage("Quiet corner", "No entries yet. Whenever you're ready, drop a quick check-in.", "EMPTY", MascotExpression.CURIOUS),
                    PersonalityMessage("Zero guesswork", "I only comment on real records you log—never invented charts.", "HONEST", MascotExpression.SECRETLY_HAPPY),
                    PersonalityMessage("Peeking in", "Tap my eyes whenever you want a nudge or a fresh line.", "SHADOW", MascotExpression.SLEEPY),
                )
                RoastIntensity.SAVAGE -> listOf(
                    PersonalityMessage("Suspiciously blank", "Not a single receipt on file. Either you're enlightened or stalling.", "EMPTY", MascotExpression.UNIMPRESSED),
                    PersonalityMessage("Fresh ink, zero evidence", "Give me one real log and I'll stop staring dramatically at nothing.", "STALLING?", MascotExpression.SMUG),
                    PersonalityMessage("I live behind the glass", "Don't tap too hard—unless you're finally logging a check-in.", "OBSERVING", MascotExpression.CURIOUS),
                )
                RoastIntensity.UNHINGED -> listOf(
                    PersonalityMessage("THE ARCHIVE ECHOES", "Zero data! Zero drama! Feed the ledger one honest timestamp!", "VOID", MascotExpression.DRAMATICALLY_OFFENDED),
                    PersonalityMessage("TWO EYES, ZERO RECEIPTS", "I polished my glow specifically for this audit and it's empty!", "TRAGIC", MascotExpression.HORRIFIED),
                    PersonalityMessage("SUSPICIOUS SILENCE", "Even crickets are asking if you're going to press Check-In.", "ECHO", MascotExpression.CONFUSED),
                )
            }
            return list
        }

        // Streak / milestone reaction
        if (stats.currentStreakDays > 0) {
            val daysLeft = (stats.nextMilestoneDays - stats.currentStreakDays).coerceAtLeast(0)
            list += when (intensity) {
                RoastIntensity.GENTLE -> PersonalityMessage(
                    "${stats.currentStreakDays}d streak active",
                    if (daysLeft > 0) "Only $daysLeft day(s) until your ${stats.nextMilestoneDays}-day mark. Nice steadiness."
                    else "Personal best sits at ${stats.personalRecordDays} day(s).",
                    "STREAK",
                    if (stats.currentStreakDays >= 3) MascotExpression.PROUD else MascotExpression.SECRETLY_HAPPY,
                )
                RoastIntensity.SAVAGE -> PersonalityMessage(
                    if (stats.currentStreakDays >= stats.personalRecordDays && stats.currentStreakDays >= 3) "New personal record?!" else "Day ${stats.currentStreakDays}. Behaving?",
                    if (daysLeft > 0) "$daysLeft day(s) to the ${stats.nextMilestoneDays}d mark. Try not to trip over a late-night scroll."
                    else "I've decided you're not entirely hopeless. Don't make it weird.",
                    "WATCHING",
                    if (stats.currentStreakDays >= 3) MascotExpression.SMUG else MascotExpression.CURIOUS,
                )
                RoastIntensity.UNHINGED -> PersonalityMessage(
                    "${stats.currentStreakDays} DAYS OF SHEER DEFIANCE",
                    "The urges are writing strongly worded complaints. ${stats.personalRecordDays}d best on file.",
                    "CHAOS",
                    MascotExpression.DELIGHTED,
                )
            }
        }

        // Urges observation
        if (stats.totalUrges > 0) {
            val rate = stats.resistanceRatePercent ?: 0
            list += PersonalityMessage(
                headline = if (rate >= 65) "Urge bouncer energy ($rate%)" else "Urge radar: ${stats.totalUrges} logged",
                body = "${stats.totalResistedUrges} held or passed vs ${stats.totalActedUrges} acted on. Every honest tag sharpens your picture.",
                badgeTag = "URGES",
                expression = if (rate >= 65) MascotExpression.PROUD else MascotExpression.CURIOUS,
            )
        }

        // Check-in status observation
        list += if (stats.checkedInToday) {
            PersonalityMessage(
                headline = "Today's check-in is sealed",
                body = "${stats.totalCheckIns} total check-in(s) logged. Showing up beats pretending.",
                badgeTag = "CHECK-IN",
                expression = MascotExpression.SECRETLY_HAPPY,
            )
        } else {
            PersonalityMessage(
                headline = if (intensity == RoastIntensity.SAVAGE) "Ghosting today's check-in?" else "Check-in still open",
                body = "You have ${stats.totalCheckIns} check-in(s) on file—takes 15 seconds to add today's pulse.",
                badgeTag = "PENDING",
                expression = if (intensity == RoastIntensity.SAVAGE) MascotExpression.UNIMPRESSED else MascotExpression.CURIOUS,
            )
        }

        // Trigger observation
        stats.triggerBreakdown.firstOrNull()?.let { top ->
            val pct = (top.fraction * 100).toInt()
            list += PersonalityMessage(
                headline = "Recurring guest: ${top.name}",
                body = "${top.name} appeared in $pct% of tagged entries (${top.count}x). Knowledge ruins surprise attacks.",
                badgeTag = "PATTERN",
                expression = if (intensity == RoastIntensity.UNHINGED) MascotExpression.HORRIFIED else MascotExpression.SMUG,
            )
        }

        // Peak hour observation
        stats.peakHourLabel?.let { hr ->
            list += PersonalityMessage(
                headline = "Plot-twist window: $hr",
                body = "Timed entries cluster most noticeably around $hr. Good hour to park your phone across the room.",
                badgeTag = "CLOCK",
                expression = MascotExpression.CURIOUS,
            )
        }

        // Weekly delta observation
        list += PersonalityMessage(
            headline = "Week pulse: ${stats.weekSessionCount} logged",
            body = "Compared to ${stats.prevWeekSessionCount} last week across ${stats.totalTrackedDays} tracked day(s).",
            badgeTag = "DELTA",
            expression = if (stats.weekSessionCount <= stats.prevWeekSessionCount) MascotExpression.SECRETLY_HAPPY else MascotExpression.CONFUSED,
        )

        return list
    }
}
