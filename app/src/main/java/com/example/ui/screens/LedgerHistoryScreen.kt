package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.local.ActivityEntity
import com.example.data.local.CheckInEntity
import com.example.data.local.GoalEntity
import com.example.data.local.UrgeEntity
import com.example.data.model.ActivityCategory
import com.example.data.model.GoalType
import com.example.domain.DateUtils
import com.example.ui.LedgerUiState
import com.example.ui.components.EditorialSectionHeader
import com.example.ui.components.ExpressiveEmptyState
import com.example.ui.components.GlassPanel
import com.example.ui.components.SurpriseWhisperBanner
import com.example.ui.theme.LocalLedgerColors
import java.util.Calendar

enum class LedgerTab(val label: String) {
    HISTORY("History & Calendar"),
    GOALS("Goals & Milestones"),
}

private enum class RecordFilter(val label: String) {
    ALL("All"),
    ACTIVITIES("Activities"),
    URGES("Urges"),
    CHECKINS("Check-Ins"),
}

private sealed class TimelineItem(val timestamp: Long, val key: String) {
    class Activity(val entity: ActivityEntity) : TimelineItem(entity.timestampMillis, "act_${entity.id}")
    class Urge(val entity: UrgeEntity) : TimelineItem(entity.timestampMillis, "urge_${entity.id}")
    class CheckIn(val entity: CheckInEntity) : TimelineItem(entity.timestampMillis, "ci_${entity.id}")
}

@Composable
fun LedgerHistoryScreen(
    state: LedgerUiState,
    initialTab: LedgerTab = LedgerTab.HISTORY,
    onAppearSection: (String) -> Unit,
    onDismissSurprise: () -> Unit,
    onEditActivity: (ActivityEntity) -> Unit,
    onDeleteActivity: (ActivityEntity) -> Unit,
    onEditUrge: (UrgeEntity) -> Unit,
    onDeleteUrge: (UrgeEntity) -> Unit,
    onDeleteCheckIn: (CheckInEntity) -> Unit,
    onSaveGoal: (String, GoalType, Int, Int) -> Unit,
    onToggleGoal: (GoalEntity) -> Unit,
    onDeleteGoal: (GoalEntity) -> Unit,
    onOpenLogActivity: () -> Unit,
) {
    var activeTab by remember(initialTab) { mutableStateOf(initialTab) }
    var showCreateGoalSheet by remember { mutableStateOf(false) }

    LaunchedEffect(activeTab) {
        onAppearSection(if (activeTab == LedgerTab.HISTORY) "history" else "goals")
    }

    val nowCal = remember { Calendar.getInstance() }
    var calYear by remember { mutableIntStateOf(nowCal.get(Calendar.YEAR)) }
    var calMonth by remember { mutableIntStateOf(nowCal.get(Calendar.MONTH)) }
    var selectedEpochDay by remember { mutableStateOf<Long?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf(RecordFilter.ALL) }
    val revealedNoteKeys = remember { mutableStateOf(setOf<String>()) }

    val ledgerColors = LocalLedgerColors.current

    val timelineItems = remember(state.activities, state.urges, state.checkIns, filter, selectedEpochDay, searchQuery) {
        val list = mutableListOf<TimelineItem>()
        if (filter == RecordFilter.ALL || filter == RecordFilter.ACTIVITIES) {
            state.activities.forEach { list += TimelineItem.Activity(it) }
        }
        if (filter == RecordFilter.ALL || filter == RecordFilter.URGES) {
            state.urges.forEach { list += TimelineItem.Urge(it) }
        }
        if (filter == RecordFilter.ALL || filter == RecordFilter.CHECKINS) {
            state.checkIns.forEach { list += TimelineItem.CheckIn(it) }
        }
        val query = searchQuery.trim().lowercase()
        list.filter { item ->
            val dayMatch = selectedEpochDay == null || DateUtils.epochDayFromMillis(item.timestamp) == selectedEpochDay
            val queryMatch = query.isBlank() || when (item) {
                is TimelineItem.Activity -> item.entity.category.lowercase().contains(query) ||
                    (item.entity.trigger?.lowercase()?.contains(query) == true) ||
                    item.entity.notes.lowercase().contains(query)
                is TimelineItem.Urge -> item.entity.trigger.lowercase().contains(query) ||
                    item.entity.notes.lowercase().contains(query)
                is TimelineItem.CheckIn -> item.entity.mood.lowercase().contains(query) ||
                    item.entity.triggersCsv.lowercase().contains(query) ||
                    item.entity.notes.lowercase().contains(query)
            }
            dayMatch && queryMatch
        }.sortedByDescending { it.timestamp }
    }

    val cleanDaySet = remember(state.urges, state.checkIns, state.activities) {
        buildSet {
            state.urges.filter { it.resisted }.forEach { add(DateUtils.epochDayFromMillis(it.timestampMillis)) }
            state.checkIns.filter { !it.actedOnUrge }.forEach { add(it.dateEpochDay) }
            state.activities.filter { it.category == ActivityCategory.OFFLINE_REDIRECT.name }.forEach {
                add(DateUtils.epochDayFromMillis(it.timestampMillis))
            }
        }
    }

    val setbackDaySet = remember(state.urges, state.checkIns, state.activities) {
        buildSet {
            state.activities.filter { it.category != ActivityCategory.OFFLINE_REDIRECT.name }.forEach {
                add(DateUtils.epochDayFromMillis(it.timestampMillis))
            }
            state.urges.filter { !it.resisted }.forEach { add(DateUtils.epochDayFromMillis(it.timestampMillis)) }
            state.checkIns.filter { it.actedOnUrge }.forEach { add(it.dateEpochDay) }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        item {
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Column(modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth()) {
                    Text(
                        text = "LEDGER // ARCHIVE",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (activeTab == LedgerTab.HISTORY) "History & Calendar" else "Goals & Milestones",
                        style = MaterialTheme.typography.displaySmall,
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        LedgerTab.entries.forEach { tab ->
                            FilterChip(
                                selected = activeTab == tab,
                                onClick = { activeTab = tab },
                                label = { Text(tab.label) },
                                modifier = Modifier.testTag("ledger_tab_${tab.name.lowercase()}"),
                            )
                        }
                    }
                }
            }
        }

        if (!state.surpriseMessage.isNullOrBlank()) {
            item {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    SurpriseWhisperBanner(
                        message = state.surpriseMessage,
                        reducedMotion = state.settings.reducedMotion,
                        onDismiss = onDismissSurprise,
                        modifier = Modifier.widthIn(max = 640.dp),
                    )
                }
            }
        }

        if (activeTab == LedgerTab.HISTORY) {
            // Interactive Monthly Calendar
            item {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    GlassPanel(
                        shape = RoundedCornerShape(26.dp),
                        strong = true,
                        modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                IconButton(
                                    onClick = {
                                        if (calMonth == 0) {
                                            calMonth = 11
                                            calYear -= 1
                                        } else {
                                            calMonth -= 1
                                        }
                                    },
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Previous month")
                                }
                                Text(
                                    text = DateUtils.monthYearLabel(calYear, calMonth),
                                    style = MaterialTheme.typography.titleMedium,
                                )
                                IconButton(
                                    onClick = {
                                        if (calMonth == 11) {
                                            calMonth = 0
                                            calYear += 1
                                        } else {
                                            calMonth += 1
                                        }
                                    },
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Next month")
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))
                            Row(modifier = Modifier.fillMaxWidth()) {
                                listOf("S", "M", "T", "W", "T", "F", "S").forEach { d ->
                                    Text(
                                        text = d,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))

                            val daysInMonth = DateUtils.daysInMonth(calYear, calMonth)
                            val offset = DateUtils.firstDayOfWeekOffset(calYear, calMonth)
                            val totalCells = offset + daysInMonth
                            val rows = (totalCells + 6) / 7
                            val todayEpoch = DateUtils.todayEpochDay()

                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                for (r in 0 until rows) {
                                    Row(modifier = Modifier.fillMaxWidth()) {
                                        for (c in 0 until 7) {
                                            val cellIndex = r * 7 + c
                                            val dayNum = cellIndex - offset + 1
                                            if (dayNum < 1 || dayNum > daysInMonth) {
                                                Spacer(modifier = Modifier.weight(1f).height(48.dp))
                                            } else {
                                                val epoch = DateUtils.epochDayForDate(calYear, calMonth, dayNum)
                                                val isSelected = selectedEpochDay == epoch
                                                val hasSetback = epoch in setbackDaySet
                                                val hasClean = epoch in cleanDaySet
                                                val isToday = epoch == todayEpoch

                                                Box(
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .height(48.dp)
                                                        .clip(RoundedCornerShape(14.dp))
                                                        .background(
                                                            when {
                                                                isSelected -> MaterialTheme.colorScheme.primaryContainer
                                                                isToday -> MaterialTheme.colorScheme.surfaceContainerHigh
                                                                else -> Color.Transparent
                                                            }
                                                        )
                                                        .clickable {
                                                            selectedEpochDay = if (isSelected) null else epoch
                                                        },
                                                    contentAlignment = Alignment.Center,
                                                ) {
                                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                        Text(
                                                            text = "$dayNum",
                                                            style = MaterialTheme.typography.bodySmall,
                                                            fontWeight = if (isToday || isSelected) FontWeight.Bold else FontWeight.Normal,
                                                        )
                                                        Spacer(modifier = Modifier.height(2.dp))
                                                        Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                                            if (hasClean) {
                                                                Box(
                                                                    modifier = Modifier
                                                                        .size(5.dp)
                                                                        .clip(CircleShape)
                                                                        .background(ledgerColors.sageAccent)
                                                                )
                                                            }
                                                            if (hasSetback) {
                                                                Box(
                                                                    modifier = Modifier
                                                                        .size(5.dp)
                                                                        .clip(CircleShape)
                                                                        .background(MaterialTheme.colorScheme.primary)
                                                                )
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            if (selectedEpochDay != null) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = "Filtering: ${DateUtils.fullDateLabel(selectedEpochDay!!)}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                    TextButton(onClick = { selectedEpochDay = null }) {
                                        Text("Clear")
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Search & Filter
            item {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Column(
                        modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                            placeholder = { Text("Search triggers, moods, or notes...") },
                            singleLine = true,
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.fillMaxWidth().testTag("history_search_input"),
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            RecordFilter.entries.forEach { f ->
                                FilterChip(
                                    selected = filter == f,
                                    onClick = { filter = f },
                                    label = { Text(f.label) },
                                )
                            }
                        }
                    }
                }
            }

            if (timelineItems.isEmpty()) {
                item {
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        ExpressiveEmptyState(
                            title = if (selectedEpochDay != null || searchQuery.isNotBlank()) "No matching entries" else "No historical records yet",
                            subtitle = if (selectedEpochDay != null || searchQuery.isNotBlank()) {
                                "Try clearing your date or keyword filter."
                            } else {
                                "Every logged session, urge, and daily check-in appears here for editing or review."
                            },
                            actionLabel = if (selectedEpochDay == null && searchQuery.isBlank()) "Log Activity" else null,
                            onAction = onOpenLogActivity,
                            modifier = Modifier.widthIn(max = 640.dp),
                        )
                    }
                }
            } else {
                items(timelineItems, key = { it.key }) { item ->
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        TimelineRecordCard(
                            item = item,
                            discreetMode = state.settings.discreetMode,
                            noteRevealed = item.key in revealedNoteKeys.value,
                            onToggleNoteReveal = {
                                revealedNoteKeys.value = if (item.key in revealedNoteKeys.value) {
                                    revealedNoteKeys.value - item.key
                                } else {
                                    revealedNoteKeys.value + item.key
                                }
                            },
                            onEditActivity = onEditActivity,
                            onDeleteActivity = onDeleteActivity,
                            onEditUrge = onEditUrge,
                            onDeleteUrge = onDeleteUrge,
                            onDeleteCheckIn = onDeleteCheckIn,
                            modifier = Modifier.widthIn(max = 640.dp),
                        )
                    }
                }
            }
        } else {
            // GOALS & MILESTONES TAB
            item {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Column(
                        modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        EditorialSectionHeader(
                            index = "01",
                            title = "Personal Boundaries",
                            trailing = {
                                Button(
                                    onClick = { showCreateGoalSheet = true },
                                    shape = RoundedCornerShape(50),
                                    modifier = Modifier.testTag("add_goal_button"),
                                ) {
                                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("New Goal")
                                }
                            },
                        )

                        if (state.goals.isEmpty()) {
                            ExpressiveEmptyState(
                                title = "No boundaries defined yet",
                                subtitle = "Create a daily limit, weekly budget, abstinence streak, or resistance target.",
                                actionLabel = "Create First Goal",
                                onAction = { showCreateGoalSheet = true },
                            )
                        }
                    }
                }
            }

            if (state.goals.isNotEmpty()) {
                items(state.goals, key = { it.id }) { goal ->
                    val progress = state.stats.goalProgress.firstOrNull { it.goal.id == goal.id }
                    val goalType = GoalType.entries.firstOrNull { it.name == goal.type } ?: GoalType.ABSTINENCE_STREAK

                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Surface(
                            shape = RoundedCornerShape(24.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(1.dp, ledgerColors.inkLine),
                            modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth(),
                        ) {
                            Column(modifier = Modifier.padding(18.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = goalType.label.uppercase(),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary,
                                        )
                                        Text(goal.title, style = MaterialTheme.typography.titleLarge)
                                    }
                                    Row {
                                        IconButton(onClick = { onToggleGoal(goal) }) {
                                            Icon(
                                                imageVector = if (goal.isActive) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                                contentDescription = if (goal.isActive) "Pause goal" else "Resume goal",
                                            )
                                        }
                                        IconButton(onClick = { onDeleteGoal(goal) }) {
                                            Icon(
                                                imageVector = Icons.Filled.Delete,
                                                contentDescription = "Delete goal",
                                            )
                                        }
                                    }
                                }
                                if (progress != null) {
                                    Spacer(modifier = Modifier.height(10.dp))
                                    LinearProgressIndicator(
                                        progress = { progress.progressFraction },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(9.dp)
                                            .clip(RoundedCornerShape(50)),
                                        color = if (progress.isExceeded) MaterialTheme.colorScheme.error else ledgerColors.sageAccent,
                                        trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = progress.statusText,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (progress.isExceeded) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                } else {
                                    Text(
                                        text = "Paused · Target ${goal.targetValue}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Personal Milestone Ladder
            item {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Column(
                        modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        EditorialSectionHeader(
                            index = "02",
                            title = "Milestone Ladder",
                            subtitle = "Personal record: ${state.stats.personalRecordDays} day(s)",
                        )

                        listOf(1, 3, 7, 14, 30, 60, 90, 180).forEach { days ->
                            val reached = state.stats.personalRecordDays >= days
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = if (reached) ledgerColors.sageContainer.copy(alpha = 0.65f) else MaterialTheme.colorScheme.surfaceContainerLow,
                                border = BorderStroke(1.dp, ledgerColors.inkLine),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = "$days-Day Streak",
                                        style = MaterialTheme.typography.titleMedium,
                                    )
                                    if (reached) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                Icons.Filled.CheckCircle,
                                                contentDescription = "Reached",
                                                tint = ledgerColors.sageAccent,
                                                modifier = Modifier.size(18.dp),
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Reached", style = MaterialTheme.typography.labelMedium, color = ledgerColors.sageAccent)
                                        }
                                    } else {
                                        Text(
                                            text = "${days - state.stats.currentStreakDays}d to go",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateGoalSheet) {
        CreateGoalSheet(
            onDismiss = { showCreateGoalSheet = false },
            onSave = { title, type, target, period ->
                onSaveGoal(title, type, target, period)
                showCreateGoalSheet = false
            },
        )
    }
}

@Composable
private fun TimelineRecordCard(
    item: TimelineItem,
    discreetMode: Boolean,
    noteRevealed: Boolean,
    onToggleNoteReveal: () -> Unit,
    onEditActivity: (ActivityEntity) -> Unit,
    onDeleteActivity: (ActivityEntity) -> Unit,
    onEditUrge: (UrgeEntity) -> Unit,
    onDeleteUrge: (UrgeEntity) -> Unit,
    onDeleteCheckIn: (CheckInEntity) -> Unit,
    modifier: Modifier = Modifier,
) {
    val ledgerColors = LocalLedgerColors.current
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, ledgerColors.inkLine),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                when (item) {
                    is TimelineItem.Activity -> {
                        val cat = ActivityCategory.entries.firstOrNull { it.name == item.entity.category }
                        val title = if (discreetMode) cat?.discreetLabel ?: "Session" else cat?.label ?: item.entity.category
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "ACTIVITY · ${DateUtils.dateTimeLabel(item.timestamp)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (cat == ActivityCategory.OFFLINE_REDIRECT) ledgerColors.sageAccent else MaterialTheme.colorScheme.primary,
                            )
                            Text(
                                text = "$title (${item.entity.durationMinutes}m)",
                                style = MaterialTheme.typography.titleMedium,
                            )
                            if (!item.entity.trigger.isNullOrBlank()) {
                                Text(
                                    text = "Trigger: ${item.entity.trigger}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        Row {
                            IconButton(onClick = { onEditActivity(item.entity) }) {
                                Icon(Icons.Filled.Edit, contentDescription = "Edit activity")
                            }
                            IconButton(onClick = { onDeleteActivity(item.entity) }) {
                                Icon(Icons.Filled.Delete, contentDescription = "Delete activity")
                            }
                        }
                    }
                    is TimelineItem.Urge -> {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "URGE · ${DateUtils.dateTimeLabel(item.timestamp)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (item.entity.resisted) ledgerColors.sageAccent else MaterialTheme.colorScheme.error,
                            )
                            Text(
                                text = "${if (item.entity.resisted) "Resisted" else "Acted"} · Intensity ${item.entity.intensity}/10",
                                style = MaterialTheme.typography.titleMedium,
                            )
                            Text(
                                text = "Trigger: ${item.entity.trigger}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Row {
                            IconButton(onClick = { onEditUrge(item.entity) }) {
                                Icon(Icons.Filled.Edit, contentDescription = "Edit urge")
                            }
                            IconButton(onClick = { onDeleteUrge(item.entity) }) {
                                Icon(Icons.Filled.Delete, contentDescription = "Delete urge")
                            }
                        }
                    }
                    is TimelineItem.CheckIn -> {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "CHECK-IN · ${DateUtils.dateTimeLabel(item.timestamp)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary,
                            )
                            Text(
                                text = "Mood: ${item.entity.mood.lowercase().replaceFirstChar { it.uppercase() }} · Urge ${item.entity.urgeIntensity}/10",
                                style = MaterialTheme.typography.titleMedium,
                            )
                            Text(
                                text = if (item.entity.actedOnUrge) "Acted on urge" else "Held the line",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (item.entity.actedOnUrge) MaterialTheme.colorScheme.error else ledgerColors.sageAccent,
                            )
                        }
                        IconButton(onClick = { onDeleteCheckIn(item.entity) }) {
                            Icon(Icons.Filled.Delete, contentDescription = "Delete check-in")
                        }
                    }
                }
            }

            val note = when (item) {
                is TimelineItem.Activity -> item.entity.notes
                is TimelineItem.Urge -> item.entity.notes
                is TimelineItem.CheckIn -> item.entity.notes
            }
            if (note.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { if (discreetMode) onToggleNoteReveal() },
                ) {
                    Text(
                        text = if (discreetMode && !noteRevealed) "Private note hidden (tap to reveal)" else note,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(10.dp),
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CreateGoalSheet(
    onDismiss: () -> Unit,
    onSave: (String, GoalType, Int, Int) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedType by remember { mutableStateOf(GoalType.ABSTINENCE_STREAK) }
    var title by remember { mutableStateOf("") }
    var targetValue by remember { mutableIntStateOf(7) }
    var periodDays by remember { mutableIntStateOf(7) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text("NEW BOUNDARY", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
            Text("Set a measurable goal", style = MaterialTheme.typography.headlineMedium)

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                GoalType.entries.forEach { type ->
                    val selected = selectedType == type
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable {
                                selectedType = type
                                targetValue = when (type) {
                                    GoalType.ABSTINENCE_STREAK -> 7
                                    GoalType.DAILY_LIMIT -> 1
                                    GoalType.WEEKLY_LIMIT -> 3
                                    GoalType.CUSTOM_TARGET -> 5
                                }
                            },
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(type.label, style = MaterialTheme.typography.titleMedium)
                            Text(type.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Goal title (optional)") },
                placeholder = { Text(selectedType.label) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Target value: $targetValue", style = MaterialTheme.typography.titleMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { if (targetValue > 1) targetValue -= 1 }) { Text("-") }
                    OutlinedButton(onClick = { targetValue += 1 }) { Text("+") }
                }
            }

            Button(
                onClick = { onSave(title, selectedType, targetValue, periodDays) },
                modifier = Modifier.fillMaxWidth().testTag("confirm_save_goal_button"),
                shape = RoundedCornerShape(50),
            ) {
                Text("Activate Goal", modifier = Modifier.padding(vertical = 6.dp))
            }
            Spacer(modifier = Modifier.height(18.dp))
        }
    }
}
