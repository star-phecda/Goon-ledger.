package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.ActivityEntity
import com.example.data.local.UrgeEntity
import com.example.data.model.ActivityCategory
import com.example.data.model.GoalType
import com.example.data.model.MoodType
import com.example.data.model.TriggerType
import com.example.data.model.UrgeOutcome
import com.example.domain.DateUtils
import com.example.ui.theme.LocalLedgerColors
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun DailyCheckInSheet(
    discreetMode: Boolean,
    urgeScaleMax: Int,
    onDismiss: () -> Unit,
    onSubmit: (MoodType, Int, List<String>, Boolean, String) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedMood by remember { mutableStateOf(MoodType.CHILL) }
    var urgeIntensity by remember { mutableFloatStateOf((urgeScaleMax / 2f).coerceAtLeast(1f)) }
    val selectedTriggers = remember { mutableStateListOf<String>() }
    var actedOnUrge by remember { mutableStateOf(false) }
    var note by remember { mutableStateOf("") }
    val colors = LocalLedgerColors.current

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = "DAILY CHECK-IN // SEPARATE RECORD",
                style = MaterialTheme.typography.labelMedium,
                color = colors.coralAccent,
            )
            Text(
                text = "How's your headspace?",
                style = MaterialTheme.typography.headlineMedium,
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Current mood", style = MaterialTheme.typography.titleMedium)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    MoodType.entries.forEach { mood ->
                        FilterChip(
                            selected = selectedMood == mood,
                            onClick = { selectedMood = mood },
                            label = { Text(mood.label) },
                        )
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    val level = urgeIntensity.roundToInt()
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Urge intensity", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "$level / $urgeScaleMax",
                            style = MaterialTheme.typography.titleSmall,
                            color = if (level >= urgeScaleMax * 0.7f) colors.coralAccent else colors.limeAccent,
                        )
                    }
                    Slider(
                        value = urgeIntensity,
                        onValueChange = { urgeIntensity = it },
                        valueRange = 1f..urgeScaleMax.toFloat(),
                        steps = (urgeScaleMax - 2).coerceAtLeast(0),
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Optional triggers", style = MaterialTheme.typography.titleMedium)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    TriggerType.entries.forEach { trig ->
                        val active = trig.label in selectedTriggers
                        FilterChip(
                            selected = active,
                            onClick = {
                                if (active) selectedTriggers.remove(trig.label)
                                else selectedTriggers.add(trig.label)
                            },
                            label = { Text(trig.label) },
                        )
                    }
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (!actedOnUrge) colors.limeContainer else MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.5.dp, if (!actedOnUrge) colors.limeAccent else colors.inkLine),
                    modifier = Modifier.weight(1f).clip(RoundedCornerShape(16.dp)).clickable { actedOnUrge = false },
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Held the line", style = MaterialTheme.typography.labelLarge)
                    }
                }
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (actedOnUrge) colors.coralContainer else MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.5.dp, if (actedOnUrge) colors.coralAccent else colors.inkLine),
                    modifier = Modifier.weight(1f).clip(RoundedCornerShape(16.dp)).clickable { actedOnUrge = true },
                ) {
                    Box(modifier = Modifier.padding(14.dp), contentAlignment = Alignment.Center) {
                        Text(if (discreetMode) "Off-protocol" else "Acted on it", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }

            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("Optional reflection") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                maxLines = 3,
            )

            Button(
                onClick = { onSubmit(selectedMood, urgeIntensity.roundToInt(), selectedTriggers.toList(), actedOnUrge, note) },
                modifier = Modifier.fillMaxWidth().testTag("submit_checkin_button"),
                shape = RoundedCornerShape(16.dp),
            ) {
                Text("Save Check-In", modifier = Modifier.padding(vertical = 4.dp))
            }
            Spacer(modifier = Modifier.height(18.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ActivityLoggerSheet(
    existing: ActivityEntity?,
    enabledCategories: Set<ActivityCategory>,
    discreetMode: Boolean,
    onDismiss: () -> Unit,
    onSave: (Long?, Long, ActivityCategory, Int, String?, String?, String) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var category by remember(existing) {
        mutableStateOf(
            existing?.let { ent -> ActivityCategory.entries.firstOrNull { it.name == ent.category } }
                ?: enabledCategories.firstOrNull()
                ?: ActivityCategory.CONTENT_SESSION
        )
    }
    var durationMinutes by remember(existing) { mutableIntStateOf(existing?.durationMinutes ?: 15) }
    var selectedTrigger by remember(existing) { mutableStateOf(existing?.trigger) }
    var selectedMood by remember(existing) { mutableStateOf(existing?.mood) }
    var notes by remember(existing) { mutableStateOf(existing?.notes ?: "") }
    var daysAgo by remember(existing) {
        mutableIntStateOf(
            existing?.let { (DateUtils.todayEpochDay() - DateUtils.epochDayFromMillis(it.timestampMillis)).toInt().coerceIn(0, 14) } ?: 0
        )
    }
    val colors = LocalLedgerColors.current

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = if (existing == null) "ACTIVITY LOGGER" else "EDIT ACTIVITY",
                style = MaterialTheme.typography.labelMedium,
                color = colors.amberAccent,
            )
            Text(
                text = if (existing == null) "Record an entry" else "Update entry",
                style = MaterialTheme.typography.headlineMedium,
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(0 to "Today", 1 to "Yesterday", 2 to "2d ago", 3 to "3d ago").forEach { (offset, label) ->
                    FilterChip(selected = daysAgo == offset, onClick = { daysAgo = offset }, label = { Text(label) })
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Category", style = MaterialTheme.typography.titleMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    ActivityCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(if (discreetMode) cat.discreetLabel else cat.label) },
                        )
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Duration: ${durationMinutes}m", style = MaterialTheme.typography.titleMedium)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { if (durationMinutes > 5) durationMinutes -= 5 }) {
                            Icon(Icons.Filled.Remove, contentDescription = "Decrease")
                        }
                        IconButton(onClick = { durationMinutes += 5 }) {
                            Icon(Icons.Filled.Add, contentDescription = "Increase")
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Optional trigger", style = MaterialTheme.typography.titleMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    TriggerType.entries.forEach { trig ->
                        FilterChip(
                            selected = selectedTrigger == trig.label,
                            onClick = { selectedTrigger = if (selectedTrigger == trig.label) null else trig.label },
                            label = { Text(trig.label) },
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Optional mood", style = MaterialTheme.typography.titleMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    MoodType.entries.forEach { m ->
                        FilterChip(
                            selected = selectedMood == m.label,
                            onClick = { selectedMood = if (selectedMood == m.label) null else m.label },
                            label = { Text(m.label) },
                        )
                    }
                }
            }

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Personal notes (optional)") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                maxLines = 3,
            )

            Button(
                onClick = {
                    val ts = if (existing != null && daysAgo == (DateUtils.todayEpochDay() - DateUtils.epochDayFromMillis(existing.timestampMillis)).toInt()) {
                        existing.timestampMillis
                    } else {
                        System.currentTimeMillis() - daysAgo * 86_400_000L
                    }
                    onSave(existing?.id, ts, category, durationMinutes, selectedTrigger, selectedMood, notes)
                    onDismiss()
                },
                modifier = Modifier.fillMaxWidth().testTag("save_activity_button"),
                shape = RoundedCornerShape(16.dp),
            ) {
                Text(if (existing == null) "Save Activity" else "Update Activity", modifier = Modifier.padding(vertical = 4.dp))
            }
            Spacer(modifier = Modifier.height(18.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun UrgeLoggerSheet(
    existing: UrgeEntity?,
    urgeScaleMax: Int,
    onDismiss: () -> Unit,
    onSave: (Long?, Long, Int, String, UrgeOutcome, String) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var intensity by remember(existing) { mutableFloatStateOf((existing?.intensity ?: (urgeScaleMax / 2 + 1)).coerceAtMost(urgeScaleMax).toFloat()) }
    var selectedTrigger by remember(existing) { mutableStateOf(existing?.trigger ?: TriggerType.BOREDOM.label) }
    var outcome by remember(existing) {
        mutableStateOf(
            existing?.let { ent -> UrgeOutcome.entries.firstOrNull { it.name == ent.outcome } }
                ?: UrgeOutcome.RESISTED
        )
    }
    var notes by remember(existing) { mutableStateOf(existing?.notes ?: "") }
    val colors = LocalLedgerColors.current

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = "URGE TRACKER // INDEPENDENT RECORD",
                style = MaterialTheme.typography.labelMedium,
                color = colors.lavenderAccent,
            )
            Text(text = "Log an urge wave", style = MaterialTheme.typography.headlineMedium)

            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Intensity", style = MaterialTheme.typography.titleMedium)
                        Text("${intensity.roundToInt()} / $urgeScaleMax", style = MaterialTheme.typography.titleSmall)
                    }
                    Slider(
                        value = intensity,
                        onValueChange = { intensity = it },
                        valueRange = 1f..urgeScaleMax.toFloat(),
                        steps = (urgeScaleMax - 2).coerceAtLeast(0),
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Trigger", style = MaterialTheme.typography.titleMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    TriggerType.entries.forEach { trig ->
                        FilterChip(
                            selected = selectedTrigger == trig.label,
                            onClick = { selectedTrigger = trig.label },
                            label = { Text(trig.label) },
                        )
                    }
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                UrgeOutcome.entries.forEach { opt ->
                    val selected = outcome == opt
                    val accent = if (opt == UrgeOutcome.ACTED) colors.coralAccent else colors.limeAccent
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) accent.copy(alpha = 0.22f) else MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(1.5.dp, if (selected) accent else colors.inkLine),
                        modifier = Modifier.weight(1f).clip(RoundedCornerShape(14.dp)).clickable { outcome = opt },
                    ) {
                        Box(modifier = Modifier.padding(vertical = 12.dp), contentAlignment = Alignment.Center) {
                            Text(opt.label, style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Optional notes") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                maxLines = 3,
            )

            Button(
                onClick = {
                    onSave(existing?.id, existing?.timestampMillis ?: System.currentTimeMillis(), intensity.roundToInt(), selectedTrigger, outcome, notes)
                    onDismiss()
                },
                modifier = Modifier.fillMaxWidth().testTag("save_urge_button"),
                shape = RoundedCornerShape(16.dp),
            ) {
                Text(if (existing == null) "Log Urge" else "Update Urge", modifier = Modifier.padding(vertical = 4.dp))
            }
            Spacer(modifier = Modifier.height(18.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateGoalSheet(
    onDismiss: () -> Unit,
    onSave: (String, GoalType, Int, Int, Int, ActivityCategory?, String) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedType by remember { mutableStateOf(GoalType.WEEKLY_LIMIT) }
    var title by remember { mutableStateOf("") }
    var targetValue by remember { mutableIntStateOf(3) }
    var baselineValue by remember { mutableIntStateOf(7) }
    var periodDays by remember { mutableIntStateOf(7) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("NEW GOAL", style = MaterialTheme.typography.labelMedium, color = LocalLedgerColors.current.coralAccent)
            Text("Define a real boundary", style = MaterialTheme.typography.headlineMedium)

            GoalType.entries.forEach { type ->
                val selected = selectedType == type
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).clickable {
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

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Goal title (optional)") },
                placeholder = { Text(selectedType.label) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
            )

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Target: $targetValue", style = MaterialTheme.typography.titleMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { if (targetValue > 1) targetValue -= 1 }) { Text("-") }
                    OutlinedButton(onClick = { targetValue += 1 }) { Text("+") }
                }
            }

            if (selectedType == GoalType.WEEKLY_LIMIT) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Previous baseline/wk: $baselineValue", style = MaterialTheme.typography.bodyMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { if (baselineValue > 0) baselineValue -= 1 }) { Text("-") }
                        OutlinedButton(onClick = { baselineValue += 1 }) { Text("+") }
                    }
                }
            }

            Button(
                onClick = {
                    onSave(
                        title,
                        selectedType,
                        targetValue,
                        periodDays,
                        if (selectedType == GoalType.WEEKLY_LIMIT) baselineValue else 0,
                        null,
                        if (selectedType == GoalType.CUSTOM_TARGET) "urges resisted" else "sessions",
                    )
                },
                modifier = Modifier.fillMaxWidth().testTag("confirm_save_goal_button"),
                shape = RoundedCornerShape(16.dp),
            ) {
                Text("Activate Goal", modifier = Modifier.padding(vertical = 4.dp))
            }
            Spacer(modifier = Modifier.height(18.dp))
        }
    }
}
