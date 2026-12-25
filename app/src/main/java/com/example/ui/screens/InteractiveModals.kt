package com.example.ui.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.ActivityEntity
import com.example.data.local.UrgeEntity
import com.example.data.model.ActivityCategory
import com.example.data.model.MoodType
import com.example.data.model.TriggerType
import com.example.domain.DateUtils
import com.example.domain.PersonalityEngine
import com.example.ui.components.GlassPanel
import com.example.ui.theme.LocalLedgerColors
import kotlin.math.roundToInt
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun DailyCheckInSheet(
    discreetMode: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (MoodType, Int, List<String>, Boolean, String) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedMood by remember { mutableStateOf(MoodType.CHILL) }
    var urgeIntensity by remember { mutableFloatStateOf(4f) }
    val selectedTriggers = remember { mutableStateListOf<String>() }
    var actedOnUrge by remember { mutableStateOf(false) }
    var note by remember { mutableStateOf("") }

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
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            Text(
                text = "DAILY CHECK-IN // HONESTY AUDIT",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = "How's the head space today?",
                style = MaterialTheme.typography.headlineMedium,
            )

            // Mood chips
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

            // Urge Intensity Slider
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    val level = urgeIntensity.roundToInt()
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text("Urge intensity", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "$level / 10",
                            style = MaterialTheme.typography.titleSmall,
                            color = if (level >= 7) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                        )
                    }
                    Slider(
                        value = urgeIntensity,
                        onValueChange = { urgeIntensity = it },
                        valueRange = 1f..10f,
                        steps = 8,
                    )
                    Text(
                        text = when {
                            level <= 3 -> "Quiet waters. Smooth sailing."
                            level <= 6 -> "Static noise. Stay intentional."
                            else -> "High voltage. Guardrails up."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            // Triggers
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Any triggers showing up?", style = MaterialTheme.typography.titleMedium)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    TriggerType.entries.forEach { trigger ->
                        val active = trigger.label in selectedTriggers
                        FilterChip(
                            selected = active,
                            onClick = {
                                if (active) selectedTriggers.remove(trigger.label)
                                else selectedTriggers.add(trigger.label)
                            },
                            label = { Text(trigger.label) },
                        )
                    }
                }
            }

            // Acted vs Resisted Toggle
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = if (discreetMode) "Did you stay on protocol?" else "Did you act on an urge today?",
                    style = MaterialTheme.typography.titleMedium,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    val ledgerColors = LocalLedgerColors.current
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = if (!actedOnUrge) ledgerColors.sageContainer else MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(
                            1.5.dp,
                            if (!actedOnUrge) ledgerColors.sageAccent else MaterialTheme.colorScheme.outlineVariant,
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { actedOnUrge = false },
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                        ) {
                            Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Held the line", style = MaterialTheme.typography.labelLarge)
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = if (actedOnUrge) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(
                            1.5.dp,
                            if (actedOnUrge) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { actedOnUrge = true },
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                        ) {
                            Text(
                                text = if (discreetMode) "Off-protocol" else "Acted on it",
                                style = MaterialTheme.typography.labelLarge,
                            )
                        }
                    }
                }
            }

            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("Optional reflection note") },
                placeholder = { Text("What happened right before?") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                maxLines = 3,
            )

            Button(
                onClick = {
                    onSubmit(
                        selectedMood,
                        urgeIntensity.roundToInt(),
                        selectedTriggers.toList(),
                        actedOnUrge,
                        note,
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("submit_checkin_button"),
                shape = RoundedCornerShape(50),
            ) {
                Text("Seal Check-In", modifier = Modifier.padding(vertical = 6.dp))
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
fun UrgeShieldDialog(
    reducedMotion: Boolean,
    onDismiss: () -> Unit,
    onCompleteRedirect: (String) -> Unit,
) {
    var challengeIdx by remember { mutableIntStateOf(0) }
    var elapsedSeconds by remember { mutableIntStateOf(0) }
    val challenge = PersonalityEngine.offlineChallenges[challengeIdx % PersonalityEngine.offlineChallenges.size]
    val ledgerColors = LocalLedgerColors.current

    LaunchedEffect(Unit) {
        while (true) {
            delay(1_000L)
            elapsedSeconds += 1
        }
    }

    val breatheScale = if (reducedMotion) {
        1f
    } else {
        val transition = rememberInfiniteTransition(label = "breath")
        val anim by transition.animateFloat(
            initialValue = 0.86f,
            targetValue = 1.14f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 4_000),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "breath_scale",
        )
        anim
    }

    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_urge_shield)
    } else {
        null
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            contentAlignment = Alignment.Center,
        ) {
            GlassPanel(
                shape = RoundedCornerShape(32.dp),
                strong = true,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "URGE SHIELD // ${elapsedSeconds}S",
                            style = MaterialTheme.typography.labelMedium,
                            color = ledgerColors.sageAccent,
                        )
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Filled.Close, contentDescription = "Close Urge Shield")
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    AsyncImage(
                        model = R.drawable.img_urge_shield,
                        contentDescription = "Grounding visual",
                        placeholder = previewPainter,
                        error = previewPainter,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                            .clip(RoundedCornerShape(22.dp)),
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    // Animated Breathing Pacer
                    Box(
                        modifier = Modifier
                            .size(116.dp)
                            .scale(breatheScale)
                            .clip(CircleShape)
                            .background(ledgerColors.sageContainer),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Filled.Shield,
                                contentDescription = null,
                                tint = ledgerColors.sageAccent,
                                modifier = Modifier.size(30.dp),
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if ((elapsedSeconds / 4) % 2 == 0) "Inhale" else "Exhale",
                                style = MaterialTheme.typography.labelLarge,
                                color = ledgerColors.onSageContainer,
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Ride out the 90-second wave",
                        style = MaterialTheme.typography.headlineSmall,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Cravings spike and fade when you interrupt the autopilot loop.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    // Touch Grass DLC Challenge
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(1.dp, ledgerColors.inkLine),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "OFFLINE REDIRECT",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                                IconButton(onClick = { challengeIdx += 1 }) {
                                    Icon(
                                        Icons.Filled.Refresh,
                                        contentDescription = "New offline challenge",
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                            }
                            Text(challenge.first, style = MaterialTheme.typography.titleMedium)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                challenge.second,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Button(
                        onClick = {
                            onCompleteRedirect(challenge.first)
                            onDismiss()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("urge_shield_resist_button"),
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ledgerColors.sageAccent,
                            contentColor = MaterialTheme.colorScheme.surface,
                        ),
                    ) {
                        Text("I Held the Line · Log Win", modifier = Modifier.padding(vertical = 6.dp))
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ActivityLoggerSheet(
    existing: ActivityEntity?,
    discreetMode: Boolean,
    onDismiss: () -> Unit,
    onSave: (Long?, Long, ActivityCategory, Int, String?, String) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var category by remember(existing) {
        mutableStateOf(
            existing?.let { ent ->
                ActivityCategory.entries.firstOrNull { it.name == ent.category }
            } ?: ActivityCategory.CONTENT_SESSION
        )
    }
    var durationMinutes by remember(existing) { mutableIntStateOf(existing?.durationMinutes ?: 15) }
    var selectedTrigger by remember(existing) { mutableStateOf(existing?.trigger) }
    var notes by remember(existing) { mutableStateOf(existing?.notes ?: "") }
    var daysAgo by remember(existing) {
        mutableIntStateOf(
            existing?.let {
                (DateUtils.todayEpochDay() - DateUtils.epochDayFromMillis(it.timestampMillis)).toInt().coerceIn(0, 14)
            } ?: 0
        )
    }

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
                text = if (existing == null) "LOG ACTIVITY" else "EDIT ACTIVITY",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = if (existing == null) "Record an entry" else "Update activity record",
                style = MaterialTheme.typography.headlineMedium,
            )

            // Date selector chips (Today, Yesterday, 2d ago...)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("When", style = MaterialTheme.typography.titleMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(0 to "Today", 1 to "Yesterday", 2 to "2d ago", 3 to "3d ago").forEach { (offset, label) ->
                        FilterChip(
                            selected = daysAgo == offset,
                            onClick = { daysAgo = offset },
                            label = { Text(label) },
                        )
                    }
                }
            }

            // Category
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Category", style = MaterialTheme.typography.titleMedium)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    ActivityCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(if (discreetMode) cat.discreetLabel else cat.label) },
                        )
                    }
                }
            }

            // Duration Stepper
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text("Duration", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "$durationMinutes minutes",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { if (durationMinutes > 5) durationMinutes -= 5 }) {
                            Icon(Icons.Filled.Remove, contentDescription = "Decrease duration")
                        }
                        Text(
                            text = "${durationMinutes}m",
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(horizontal = 8.dp),
                        )
                        IconButton(onClick = { durationMinutes += 5 }) {
                            Icon(Icons.Filled.Add, contentDescription = "Increase duration")
                        }
                    }
                }
            }

            // Trigger
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Optional trigger", style = MaterialTheme.typography.titleMedium)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    TriggerType.entries.forEach { trig ->
                        FilterChip(
                            selected = selectedTrigger == trig.label,
                            onClick = {
                                selectedTrigger = if (selectedTrigger == trig.label) null else trig.label
                            },
                            label = { Text(trig.label) },
                        )
                    }
                }
            }

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Personal notes (optional)") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                maxLines = 3,
            )

            Button(
                onClick = {
                    val targetTimestamp = if (existing != null && daysAgo == (DateUtils.todayEpochDay() - DateUtils.epochDayFromMillis(existing.timestampMillis)).toInt()) {
                        existing.timestampMillis
                    } else {
                        System.currentTimeMillis() - daysAgo * 86_400_000L
                    }
                    onSave(existing?.id, targetTimestamp, category, durationMinutes, selectedTrigger, notes)
                    onDismiss()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("save_activity_button"),
                shape = RoundedCornerShape(50),
            ) {
                Text(if (existing == null) "Save Activity" else "Update Activity", modifier = Modifier.padding(vertical = 6.dp))
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun UrgeLoggerSheet(
    existing: UrgeEntity?,
    onDismiss: () -> Unit,
    onSave: (Long?, Long, Int, String, Boolean, String) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var intensity by remember(existing) { mutableFloatStateOf((existing?.intensity ?: 6).toFloat()) }
    var selectedTrigger by remember(existing) { mutableStateOf(existing?.trigger ?: TriggerType.BOREDOM.label) }
    var resisted by remember(existing) { mutableStateOf(existing?.resisted ?: true) }
    var notes by remember(existing) { mutableStateOf(existing?.notes ?: "") }
    val ledgerColors = LocalLedgerColors.current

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
                text = if (existing == null) "URGE TRACKER" else "EDIT URGE",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = "Log an urge wave",
                style = MaterialTheme.typography.headlineMedium,
            )

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text("Intensity", style = MaterialTheme.typography.titleMedium)
                        Text("${intensity.roundToInt()} / 10", style = MaterialTheme.typography.titleSmall)
                    }
                    Slider(
                        value = intensity,
                        onValueChange = { intensity = it },
                        valueRange = 1f..10f,
                        steps = 8,
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Trigger", style = MaterialTheme.typography.titleMedium)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    TriggerType.entries.forEach { trig ->
                        FilterChip(
                            selected = selectedTrigger == trig.label,
                            onClick = { selectedTrigger = trig.label },
                            label = { Text(trig.label) },
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = if (resisted) ledgerColors.sageContainer else MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.5.dp, if (resisted) ledgerColors.sageAccent else MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(18.dp))
                        .clickable { resisted = true },
                ) {
                    Box(modifier = Modifier.padding(14.dp), contentAlignment = Alignment.Center) {
                        Text("Resisted", style = MaterialTheme.typography.labelLarge)
                    }
                }
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = if (!resisted) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.5.dp, if (!resisted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(18.dp))
                        .clickable { resisted = false },
                ) {
                    Box(modifier = Modifier.padding(14.dp), contentAlignment = Alignment.Center) {
                        Text("Acted on it", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Notes (optional)") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                maxLines = 3,
            )

            Button(
                onClick = {
                    onSave(
                        existing?.id,
                        existing?.timestampMillis ?: System.currentTimeMillis(),
                        intensity.roundToInt(),
                        selectedTrigger,
                        resisted,
                        notes,
                    )
                    onDismiss()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("save_urge_button"),
                shape = RoundedCornerShape(50),
            ) {
                Text(if (existing == null) "Log Urge" else "Update Urge", modifier = Modifier.padding(vertical = 6.dp))
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}
