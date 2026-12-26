package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.model.ActivityCategory
import com.example.data.model.GoalType
import com.example.data.model.RoastIntensity
import com.example.ui.components.AsymmetricCardShape
import com.example.ui.components.EditorialBackdrop
import com.example.ui.components.GlassPanel
import com.example.ui.components.MascotDisplayMode
import com.example.ui.components.MascotExpression
import com.example.ui.components.ShadowCreatureMascot
import com.example.ui.theme.LocalLedgerColors
import com.example.ui.theme.ThemePreference

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnboardingScreen(
    onComplete: (
        categories: Set<ActivityCategory>,
        initialGoal: Pair<GoalType, Int>?,
        intensity: RoastIntensity,
        theme: ThemePreference,
        pin: String?,
        biometricEnabled: Boolean,
    ) -> Unit,
    onSkip: () -> Unit,
) {
    var step by remember { mutableIntStateOf(0) }
    val totalSteps = 7
    val colors = LocalLedgerColors.current

    val selectedCategories = remember {
        mutableStateListOf(
            ActivityCategory.CONTENT_SESSION,
            ActivityCategory.SOLO_IMPULSE,
            ActivityCategory.OFFLINE_REDIRECT,
        )
    }
    var addInitialGoal by remember { mutableStateOf(true) }
    var goalType by remember { mutableStateOf(GoalType.WEEKLY_LIMIT) }
    var goalTarget by remember { mutableIntStateOf(3) }
    var intensity by remember { mutableStateOf(RoastIntensity.SAVAGE) }
    var theme by remember { mutableStateOf(ThemePreference.DARK) }
    var pinInput by remember { mutableStateOf("") }
    var enableBiometric by remember { mutableStateOf(false) }

    EditorialBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(
                modifier = Modifier.widthIn(max = 560.dp).fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "STEP ${step + 1} / $totalSteps",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.amberAccent,
                )
                TextButton(
                    onClick = onSkip,
                    modifier = Modifier.testTag("onboarding_skip_button"),
                ) {
                    Text("Skip")
                }
            }

            LinearProgressIndicator(
                progress = { (step + 1).toFloat() / totalSteps.toFloat() },
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(50)),
                color = colors.coralAccent,
                trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
            )

            Spacer(modifier = Modifier.height(18.dp))

            AnimatedContent(
                targetState = step,
                label = "onboarding_step",
                modifier = Modifier.weight(1f).widthIn(max = 560.dp).fillMaxWidth(),
            ) { currentStep ->
                Column(
                    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    when (currentStep) {
                        0 -> {
                            ShadowCreatureMascot(
                                expression = MascotExpression.CURIOUS,
                                displayMode = MascotDisplayMode.PEEKING,
                                modifier = Modifier
                                    .size(width = 180.dp, height = 120.dp)
                                    .align(Alignment.CenterHorizontally),
                            )
                            Text(
                                text = "Gooner Ledger",
                                style = MaterialTheme.typography.displayMedium,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            Text(
                                text = "A little chaos. A little discipline.",
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.coralAccent,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            GlassPanel(shape = AsymmetricCardShape, modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = "“Well, well. A new journal. I live behind the panels, keep track of the patterns, and occasionally judge your Tuesday decisions. No name required.”",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(20.dp),
                                )
                            }
                        }
                        1 -> {
                            Text("Built strictly for you", style = MaterialTheme.typography.displaySmall)
                            Text(
                                "Understand impulses, track real progress, and build discipline without clinical boredom or cloud snooping.",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            listOf(
                                "100% On-Device" to "Stored in Room & DataStore. Zero accounts, zero ads, zero external servers.",
                                "Zero Audio or Voice" to "Silent shadow companion communicating strictly through animation and sharp text.",
                                "Real Data Only" to "Starting empty—no fabricated streaks, fake charts, or unearned badges.",
                            ).forEach { (title, body) ->
                                Surface(
                                    shape = RoundedCornerShape(20.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                                    border = BorderStroke(1.dp, colors.inkLine),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Text(title, style = MaterialTheme.typography.titleMedium, color = colors.limeAccent)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(body, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                        2 -> {
                            Text("Pick habit categories", style = MaterialTheme.typography.displaySmall)
                            Text(
                                "Choose which categories show up first in your quick logger. You can adjust them anytime.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                ActivityCategory.entries.forEach { cat ->
                                    val selected = cat in selectedCategories
                                    FilterChip(
                                        selected = selected,
                                        onClick = {
                                            if (selected && selectedCategories.size > 1) selectedCategories.remove(cat)
                                            else if (!selected) selectedCategories.add(cat)
                                        },
                                        label = { Text(cat.label) },
                                    )
                                }
                            }
                        }
                        3 -> {
                            Text("Set an optional first goal", style = MaterialTheme.typography.displaySmall)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text("Start with a boundary", style = MaterialTheme.typography.titleMedium)
                                Switch(checked = addInitialGoal, onCheckedChange = { addInitialGoal = it })
                            }
                            if (addInitialGoal) {
                                GoalType.entries.forEach { type ->
                                    val selected = goalType == type
                                    Surface(
                                        shape = RoundedCornerShape(18.dp),
                                        color = if (selected) colors.coralContainer else MaterialTheme.colorScheme.surfaceContainerLow,
                                        border = BorderStroke(1.dp, if (selected) colors.coralAccent else colors.inkLine),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(18.dp))
                                            .clickable {
                                                goalType = type
                                                goalTarget = when (type) {
                                                    GoalType.ABSTINENCE_STREAK -> 7
                                                    GoalType.DAILY_LIMIT -> 1
                                                    GoalType.WEEKLY_LIMIT -> 3
                                                    GoalType.CUSTOM_TARGET -> 5
                                                }
                                            },
                                    ) {
                                        Column(modifier = Modifier.padding(14.dp)) {
                                            Text(type.label, style = MaterialTheme.typography.titleMedium)
                                            Text(type.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text("Target: $goalTarget", style = MaterialTheme.typography.titleMedium)
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedButton(onClick = { if (goalTarget > 1) goalTarget -= 1 }) { Text("-") }
                                        OutlinedButton(onClick = { goalTarget += 1 }) { Text("+") }
                                    }
                                }
                            }
                        }
                        4 -> {
                            Text("Choose humour mode", style = MaterialTheme.typography.displaySmall)
                            ShadowCreatureMascot(
                                expression = when (intensity) {
                                    RoastIntensity.GENTLE -> MascotExpression.SECRETLY_HAPPY
                                    RoastIntensity.SAVAGE -> MascotExpression.SMUG
                                    RoastIntensity.UNHINGED -> MascotExpression.DELIGHTED
                                },
                                displayMode = MascotDisplayMode.FULL,
                                modifier = Modifier.size(width = 140.dp, height = 114.dp).align(Alignment.CenterHorizontally),
                            )
                            RoastIntensity.entries.forEach { tier ->
                                val selected = intensity == tier
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = if (selected) colors.lavenderContainer else MaterialTheme.colorScheme.surfaceContainerLow,
                                    border = BorderStroke(1.dp, if (selected) colors.lavenderAccent else colors.inkLine),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(18.dp))
                                        .clickable { intensity = tier },
                                ) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Text(tier.label, style = MaterialTheme.typography.titleMedium)
                                        Text(tier.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                        5 -> {
                            Text("Pick your surface", style = MaterialTheme.typography.displaySmall)
                            listOf(
                                ThemePreference.DARK to ("Ink Charcoal Dark" to "Primary expressive dark studio"),
                                ThemePreference.LIGHT to ("Warm Cream Light" to "Tactile editorial paper theme"),
                                ThemePreference.SYSTEM to ("Follow System" to "Adapts to your Android theme"),
                            ).forEach { (pref, info) ->
                                val selected = theme == pref
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = if (selected) colors.skyContainer else MaterialTheme.colorScheme.surfaceContainerLow,
                                    border = BorderStroke(1.dp, if (selected) colors.skyAccent else colors.inkLine),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(18.dp))
                                        .clickable { theme = pref },
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Text(info.first, style = MaterialTheme.typography.titleMedium)
                                        Text(info.second, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                        6 -> {
                            Text("Privacy & App Lock", style = MaterialTheme.typography.displaySmall)
                            Text(
                                "Optional on-device lock. Leave blank to open instantly.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            OutlinedTextField(
                                value = pinInput,
                                onValueChange = { if (it.length <= 4 && it.all { ch -> ch.isDigit() }) pinInput = it },
                                label = { Text("Optional 4-digit PIN") },
                                singleLine = true,
                                visualTransformation = PasswordVisualTransformation(),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                            )
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier.padding(16.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Biometric Unlock", style = MaterialTheme.typography.titleMedium)
                                        Text("Use fingerprint/face prompt when available", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Switch(checked = enableBiometric, onCheckedChange = { enableBiometric = it })
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            Row(
                modifier = Modifier.widthIn(max = 560.dp).fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (step > 0) {
                    OutlinedButton(
                        onClick = { step -= 1 },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(16.dp),
                    ) {
                        Text("Back")
                    }
                }
                Button(
                    onClick = {
                        if (step < totalSteps - 1) {
                            step += 1
                        } else {
                            onComplete(
                                selectedCategories.toSet(),
                                if (addInitialGoal) goalType to goalTarget else null,
                                intensity,
                                theme,
                                pinInput.takeIf { it.length == 4 },
                                enableBiometric,
                            )
                        }
                    },
                    modifier = Modifier.weight(1.4f).testTag("onboarding_next_button"),
                    shape = RoundedCornerShape(16.dp),
                ) {
                    Text(if (step < totalSteps - 1) "Continue" else "Enter Ledger")
                }
            }
        }
    }
}
