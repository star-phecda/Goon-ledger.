package com.example.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.model.UrgeOutcome
import com.example.domain.PersonalityEngine
import com.example.ui.LedgerUiState
import com.example.ui.components.AltAsymmetricShape
import com.example.ui.components.AsymmetricCardShape
import com.example.ui.components.GlassPanel
import com.example.ui.components.MascotDisplayMode
import com.example.ui.components.MascotExpression
import com.example.ui.components.ShadowCreatureMascot
import com.example.ui.theme.LocalLedgerColors
import kotlin.math.PI
import kotlin.math.sin
import kotlinx.coroutines.delay

/**
 * Dedicated full-screen Urge Shield destination.
 * Purely visual breathing & grounding (zero audio/voice).
 * Exiting early never counts as failure.
 */
@Composable
fun ShieldScreen(
    state: LedgerUiState,
    onRecordOutcome: (UrgeOutcome, String, String) -> Unit,
    onExitToHome: () -> Unit,
) {
    val colors = LocalLedgerColors.current
    val durationOptions = listOf(60, 90, 180, 300)
    var selectedDurationSec by remember { mutableIntStateOf(90) }
    var remainingSec by remember { mutableIntStateOf(90) }
    var isRunning by remember { mutableStateOf(false) }
    var challengeIdx by remember { mutableIntStateOf(0) }
    var groundingStepIdx by remember { mutableIntStateOf(0) }
    var reflection by remember { mutableStateOf("") }

    val challenge = PersonalityEngine.offlineChallenges[challengeIdx % PersonalityEngine.offlineChallenges.size]
    val groundingStep = PersonalityEngine.groundingSteps[groundingStepIdx % PersonalityEngine.groundingSteps.size]

    LaunchedEffect(isRunning, selectedDurationSec) {
        if (!isRunning) return@LaunchedEffect
        while (remainingSec > 0 && isRunning) {
            delay(1_000L)
            remainingSec -= 1
        }
        if (remainingSec == 0) isRunning = false
    }

    val breathePhase = if (state.settings.reducedMotion || !isRunning) {
        0.5f
    } else {
        val transition = rememberInfiniteTransition(label = "shield_breathe")
        val p by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 4_000, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "phase",
        )
        p
    }

    val elapsed = (selectedDurationSec - remainingSec).coerceAtLeast(0)
    val progress = elapsed.toFloat() / selectedDurationSec.coerceAtLeast(1).toFloat()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 14.dp, bottom = 114.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        item {
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Row(
                    modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            text = "SHIELD // VISUAL PAUSE",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.limeAccent,
                        )
                        Text("Urge Shield", style = MaterialTheme.typography.displaySmall)
                    }
                    if (state.settings.mascotEnabled) {
                        ShadowCreatureMascot(
                            expression = if (remainingSec == 0) MascotExpression.PROUD else MascotExpression.SECRETLY_HAPPY,
                            displayMode = MascotDisplayMode.EYES_ONLY,
                            reducedMotion = state.settings.reducedMotion,
                            modifier = Modifier.size(width = 64.dp, height = 34.dp),
                        )
                    }
                }
            }
        }

        // Main visual breathing orb (no audio/voice)
        item {
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                GlassPanel(
                    shape = RoundedCornerShape(topStart = 34.dp, topEnd = 14.dp, bottomEnd = 34.dp, bottomStart = 14.dp),
                    strong = true,
                    tintOverride = if (colors.isDark) colors.plumSurface.copy(alpha = 0.72f) else colors.limeContainer.copy(alpha = 0.48f),
                    modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            durationOptions.forEach { sec ->
                                FilterChip(
                                    selected = selectedDurationSec == sec,
                                    onClick = {
                                        selectedDurationSec = sec
                                        remainingSec = sec
                                        isRunning = false
                                    },
                                    label = { Text("${sec / 60}m${if (sec % 60 == 30) "30" else ""}") },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(22.dp))

                        Box(
                            modifier = Modifier.size(190.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val cx = size.width / 2f
                                val cy = size.height / 2f
                                val maxR = size.minDimension * 0.46f
                                val innerR = maxR * (0.58f + breathePhase * 0.24f)

                                drawCircle(
                                    brush = Brush.radialGradient(
                                        colors = listOf(
                                            colors.limeAccent.copy(alpha = 0.36f),
                                            colors.skyAccent.copy(alpha = 0.14f),
                                            Color.Transparent,
                                        ),
                                        center = Offset(cx, cy),
                                        radius = maxR * (0.85f + breathePhase * 0.18f),
                                    ),
                                    radius = maxR * (0.85f + breathePhase * 0.18f),
                                    center = Offset(cx, cy),
                                )

                                // Outer progress arc
                                drawArc(
                                    color = colors.limeAccent.copy(alpha = 0.20f),
                                    startAngle = -90f,
                                    sweepAngle = 360f,
                                    useCenter = false,
                                    style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round),
                                )
                                drawArc(
                                    color = colors.limeAccent,
                                    startAngle = -90f,
                                    sweepAngle = 360f * progress,
                                    useCenter = false,
                                    style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round),
                                )

                                // Inner pulsing core ring
                                drawCircle(
                                    color = colors.forestAccent.copy(alpha = 0.45f),
                                    radius = innerR,
                                    center = Offset(cx, cy),
                                )
                                drawCircle(
                                    color = colors.limeAccent.copy(alpha = 0.75f),
                                    radius = innerR,
                                    center = Offset(cx, cy),
                                    style = Stroke(width = 2.dp.toPx()),
                                )
                            }

                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                val mins = remainingSec / 60
                                val secs = remainingSec % 60
                                Text(
                                    text = "%d:%02d".format(mins, secs),
                                    style = MaterialTheme.typography.headlineLarge,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = when {
                                        remainingSec == 0 -> "Wave complete"
                                        !isRunning -> "Tap Start"
                                        (elapsed / 4) % 2 == 0 -> "Inhale gently"
                                        else -> "Exhale slowly"
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colors.limeAccent,
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(18.dp))
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(50)),
                            color = colors.limeAccent,
                            trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                        )

                        Spacer(modifier = Modifier.height(16.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Button(
                                onClick = { isRunning = !isRunning },
                                modifier = Modifier.weight(1.3f).testTag("shield_toggle_timer"),
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = colors.limeAccent,
                                    contentColor = Color(0xFF18171D),
                                ),
                            ) {
                                Icon(
                                    if (isRunning) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (isRunning) "Pause" else if (remainingSec == 0) "Restart" else "Start Pause")
                            }
                            OutlinedButton(
                                onClick = {
                                    isRunning = false
                                    remainingSec = selectedDurationSec
                                },
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.weight(0.7f),
                            ) {
                                Text("Reset")
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Optional visual grounding aid · Skip anytime without penalty.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
        }

        // Grounding Exercise & Distraction Prompt (asymmetric offset pairing)
        item {
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Column(
                    modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Surface(
                        shape = AsymmetricCardShape,
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(1.dp, colors.inkLine),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "GROUNDING // STEP ${groundingStepIdx + 1}/5",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.skyAccent,
                                )
                                OutlinedButton(
                                    onClick = { groundingStepIdx = (groundingStepIdx + 1) % PersonalityEngine.groundingSteps.size },
                                    shape = RoundedCornerShape(12.dp),
                                ) {
                                    Text("Next step")
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(groundingStep, style = MaterialTheme.typography.bodyLarge)
                        }
                    }

                    Surface(
                        shape = AltAsymmetricShape,
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(1.dp, colors.inkLine),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "DISTRACTION SWAP",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.amberAccent,
                                )
                                IconButton(onClick = { challengeIdx += 1 }) {
                                    Icon(Icons.Filled.Refresh, contentDescription = "Shuffle distraction")
                                }
                            }
                            Text(challenge.first, style = MaterialTheme.typography.titleLarge)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                challenge.second,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }

        // Reflection + Independent Outcome Recording
        item {
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Column(
                    modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    OutlinedTextField(
                        value = reflection,
                        onValueChange = { reflection = it },
                        label = { Text("Optional reflection") },
                        placeholder = { Text("What helped shift your focus?") },
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 3,
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Button(
                            onClick = {
                                onRecordOutcome(UrgeOutcome.RESISTED, challenge.first, reflection)
                                reflection = ""
                                remainingSec = selectedDurationSec
                                isRunning = false
                            },
                            modifier = Modifier.weight(1.2f).testTag("shield_resisted_button"),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.limeAccent,
                                contentColor = Color(0xFF18171D),
                            ),
                        ) {
                            Icon(Icons.Filled.Shield, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Resisted")
                        }
                        OutlinedButton(
                            onClick = {
                                onRecordOutcome(UrgeOutcome.PASSED, challenge.first, reflection)
                                reflection = ""
                                remainingSec = selectedDurationSec
                                isRunning = false
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(16.dp),
                        ) {
                            Text("Let it Pass")
                        }
                    }

                    OutlinedButton(
                        onClick = onExitToHome,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                    ) {
                        Text("Exit Shield (Not Logged as Failure)")
                    }
                }
            }
        }
    }
}
