package com.example.ui.components

import android.os.Build
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.domain.DateUtils
import com.example.domain.DayBucket
import com.example.ui.theme.InkCharcoal
import com.example.ui.theme.LocalLedgerColors
import com.example.ui.theme.WarmCream
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

val HeroSlabShape = RoundedCornerShape(
    topStart = 38.dp,
    topEnd = 12.dp,
    bottomEnd = 36.dp,
    bottomStart = 14.dp,
)

val CheckInCutShape = RoundedCornerShape(
    topStart = 30.dp,
    topEnd = 10.dp,
    bottomEnd = 28.dp,
    bottomStart = 28.dp,
)

val ShieldCutShape = RoundedCornerShape(
    topStart = 12.dp,
    topEnd = 32.dp,
    bottomEnd = 12.dp,
    bottomStart = 30.dp,
)

val TicketShape = RoundedCornerShape(
    topStart = 18.dp,
    topEnd = 6.dp,
    bottomEnd = 18.dp,
    bottomStart = 6.dp,
)

/**
 * Optical color-pool layer rendered strictly behind Home's glass surfaces.
 * Uses native RenderEffect blur on Android 12+ (API 31+) with soft radial gradient fallback.
 */
@Composable
fun HomeAtmosphereLayer(
    scrollParallaxY: Float,
    reducedMotion: Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = LocalLedgerColors.current
    val drift = if (reducedMotion) {
        0f
    } else {
        val transition = rememberInfiniteTransition(label = "home_orb_drift")
        val v by transition.animateFloat(
            initialValue = 0f,
            targetValue = (2f * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 12_000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "drift",
        )
        v
    }

    val orbModifier = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        modifier.fillMaxSize().blur(48.dp)
    } else {
        modifier.fillMaxSize()
    }

    Canvas(modifier = orbModifier) {
        val w = size.width
        val h = size.height
        val alphaBoost = if (colors.isDark) 0.24f else 0.18f
        val dX = sin(drift) * w * 0.04f
        val dY = cos(drift) * h * 0.025f

        // Coral upper-right glow
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(colors.coralAccent.copy(alpha = alphaBoost), Color.Transparent),
                center = Offset(w * 0.88f - dX, h * 0.11f - scrollParallaxY * 0.4f),
                radius = w * 0.56f,
            ),
            radius = w * 0.56f,
            center = Offset(w * 0.88f - dX, h * 0.11f - scrollParallaxY * 0.4f),
        )
        // Lavender left mid glow
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(colors.lavenderAccent.copy(alpha = alphaBoost * 0.95f), Color.Transparent),
                center = Offset(w * 0.10f + dX, h * 0.28f + dY - scrollParallaxY * 0.25f),
                radius = w * 0.52f,
            ),
            radius = w * 0.52f,
            center = Offset(w * 0.10f + dX, h * 0.28f + dY - scrollParallaxY * 0.25f),
        )
        // Electric Lime energy pool
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(colors.limeAccent.copy(alpha = if (colors.isDark) 0.15f else 0.14f), Color.Transparent),
                center = Offset(w * 0.82f + dX * 0.6f, h * 0.52f - dY),
                radius = w * 0.48f,
            ),
            radius = w * 0.48f,
            center = Offset(w * 0.82f + dX * 0.6f, h * 0.52f - dY),
        )
        // Warm Amber lower anchor
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(colors.amberAccent.copy(alpha = if (colors.isDark) 0.14f else 0.16f), Color.Transparent),
                center = Offset(w * 0.24f - dX * 0.5f, h * 0.78f + dY * 0.5f),
                radius = w * 0.46f,
            ),
            radius = w * 0.46f,
            center = Offset(w * 0.24f - dX * 0.5f, h * 0.78f + dY * 0.5f),
        )
    }
}

/**
 * Multi-layer frosted glass container with ambient shadow, specular diagonal sheen,
 * and crisp inner highlight border.
 */
@Composable
fun FrostedGlassSurface(
    modifier: Modifier = Modifier,
    shape: Shape = AsymmetricCardShape,
    tintColor: Color? = null,
    rimAccent: Color? = null,
    elevation: Dp = 14.dp,
    strong: Boolean = false,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = LocalLedgerColors.current
    val baseFill = tintColor ?: if (strong) {
        if (colors.isDark) Color(0xCC242130) else Color(0xDDFBF6ED)
    } else {
        if (colors.isDark) Color(0x9E211F2B) else Color(0xC2FAF4E8)
    }

    val topSheen = if (colors.isDark) Color.White.copy(alpha = if (strong) 0.14f else 0.10f)
    else Color.White.copy(alpha = if (strong) 0.68f else 0.52f)

    val borderStart = (rimAccent ?: Color.White).copy(alpha = if (colors.isDark) 0.36f else 0.72f)
    val borderEnd = colors.glassBorder

    Column(
        modifier = modifier
            .shadow(
                elevation = elevation,
                shape = shape,
                ambientColor = (rimAccent ?: if (colors.isDark) Color.Black else InkCharcoal).copy(alpha = if (colors.isDark) 0.45f else 0.18f),
                spotColor = (rimAccent ?: if (colors.isDark) Color.Black else InkCharcoal).copy(alpha = if (colors.isDark) 0.50f else 0.22f),
            )
            .clip(shape)
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(topSheen, baseFill, baseFill.copy(alpha = (baseFill.alpha + 0.08f).coerceAtMost(0.96f))),
                    start = Offset.Zero,
                    end = Offset(420f, 680f),
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(borderStart, borderEnd, borderStart.copy(alpha = 0.16f)),
                    start = Offset.Zero,
                    end = Offset(500f, 500f),
                ),
                shape = shape,
            ),
        content = content,
    )
}

/**
 * Reusable spring-scaled press feedback modifier paired with ripple clicks.
 */
@Composable
fun rememberTactileInteraction(): Pair<MutableInteractionSource, Float> {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.965f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "tactile_scale",
    )
    return interactionSource to scale
}

/**
 * Expressive animated orbital progress gauge for the Home Hero Streak centerpiece.
 * Renders milestone ticks, a layered glowing arc, and a bright leading orbital bead.
 */
@Composable
fun OrbitalStreakGauge(
    fraction: Float,
    accentColor: Color,
    secondaryColor: Color,
    trackColor: Color,
    labelColor: Color,
    subLabel: String,
    reducedMotion: Boolean,
    modifier: Modifier = Modifier,
) {
    val animatedFraction by animateFloatAsState(
        targetValue = fraction.coerceIn(0f, 1f),
        animationSpec = if (reducedMotion) tween(1) else spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessLow),
        label = "orbital_arc",
    )
    val pulse = if (reducedMotion) {
        1f
    } else {
        val transition = rememberInfiniteTransition(label = "orb_pulse")
        val p by transition.animateFloat(
            initialValue = 0.85f,
            targetValue = 1.18f,
            animationSpec = infiniteRepeatable(
                animation = tween(1900, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "pulse_val",
        )
        p
    }

    Box(
        modifier = modifier.semantics {
            contentDescription = "${(animatedFraction * 100).toInt()} percent toward $subLabel"
        },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokePx = 11.dp.toPx()
            val inset = strokePx * 0.95f
            val arcSize = Size(size.width - inset * 2f, size.height - inset * 2f)
            val center = Offset(size.width / 2f, size.height / 2f)
            val radius = arcSize.width / 2f

            // Subtle outer milestone tick marks
            val startDeg = 135f
            val sweepTotal = 270f
            for (i in 0..8) {
                val deg = startDeg + (sweepTotal / 8f) * i
                val rad = Math.toRadians(deg.toDouble())
                val tickInner = radius + strokePx * 0.62f
                val tickOuter = radius + strokePx * (if (i % 4 == 0) 0.95f else 0.78f)
                drawLine(
                    color = trackColor.copy(alpha = if (i % 4 == 0) 0.75f else 0.40f),
                    start = Offset(center.x + (cos(rad) * tickInner).toFloat(), center.y + (sin(rad) * tickInner).toFloat()),
                    end = Offset(center.x + (cos(rad) * tickOuter).toFloat(), center.y + (sin(rad) * tickOuter).toFloat()),
                    strokeWidth = if (i % 4 == 0) 2.2.dp.toPx() else 1.2.dp.toPx(),
                    cap = StrokeCap.Round,
                )
            }

            // Track
            drawArc(
                color = trackColor,
                startAngle = startDeg,
                sweepAngle = sweepTotal,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(strokePx, cap = StrokeCap.Round),
            )

            // Sweep gradient progress arc
            val sweep = sweepTotal * animatedFraction
            if (sweep > 0.5f) {
                drawArc(
                    brush = Brush.sweepGradient(
                        colors = listOf(secondaryColor, accentColor, accentColor, secondaryColor),
                        center = center,
                    ),
                    startAngle = startDeg,
                    sweepAngle = sweep,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = Stroke(strokePx, cap = StrokeCap.Round),
                )

                // Leading luminous bead
                val endRad = Math.toRadians((startDeg + sweep).toDouble())
                val beadCenter = Offset(
                    center.x + (cos(endRad) * radius).toFloat(),
                    center.y + (sin(endRad) * radius).toFloat(),
                )
                drawCircle(
                    color = accentColor.copy(alpha = 0.35f),
                    radius = strokePx * 0.92f * pulse,
                    center = beadCenter,
                )
                drawCircle(
                    color = Color.White,
                    radius = strokePx * 0.34f,
                    center = beadCenter,
                )
            }
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "${(animatedFraction * 100).toInt()}%",
                style = MaterialTheme.typography.titleLarge,
                color = labelColor,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = subLabel,
                style = MaterialTheme.typography.labelSmall,
                color = labelColor.copy(alpha = 0.68f),
            )
        }
    }
}

/**
 * Subtle animated breathing rings rendered inside the Urge Shield button.
 */
@Composable
fun ShieldPulseRing(
    ringColor: Color,
    reducedMotion: Boolean,
    modifier: Modifier = Modifier,
) {
    val phase = if (reducedMotion) {
        0.5f
    } else {
        val transition = rememberInfiniteTransition(label = "shield_ring")
        val p by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(2600, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "ring_p",
        )
        p
    }

    Canvas(modifier = modifier) {
        val c = Offset(size.width * 0.85f, size.height * 0.25f)
        val r1 = size.minDimension * (0.28f + phase * 0.55f)
        val r2 = size.minDimension * (0.20f + ((phase + 0.5f) % 1f) * 0.55f)
        drawCircle(
            color = ringColor.copy(alpha = (1f - phase) * 0.28f),
            radius = r1,
            center = c,
            style = Stroke(width = 1.6.dp.toPx()),
        )
        drawCircle(
            color = ringColor.copy(alpha = (1f - ((phase + 0.5f) % 1f)) * 0.22f),
            radius = r2,
            center = c,
            style = Stroke(width = 1.4.dp.toPx()),
        )
    }
}

/**
 * Interactive 7-day stacked bar & indicator dot waveform with an expandable Day Inspector.
 * Strictly renders actual recorded counts—never fabricates data.
 */
@Composable
fun WeeklyActivityWaveform(
    buckets: List<DayBucket>,
    selectedDayIdx: Int,
    onSelectDay: (Int) -> Unit,
    reducedMotion: Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = LocalLedgerColors.current
    val maxEvents = remember(buckets) {
        buckets.maxOfOrNull { it.sessionCount + it.resistedUrgeCount + it.actedUrgeCount + it.checkInCount }
            ?.coerceAtLeast(1) ?: 1
    }

    FrostedGlassSurface(
        shape = AsymmetricCardShape,
        strong = false,
        rimAccent = colors.amberAccent,
        elevation = 10.dp,
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = "01 // THIS WEEK",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.amberAccent,
                    )
                    Text(
                        text = "Seven-Day Rhythm",
                        style = MaterialTheme.typography.titleLarge,
                    )
                }
                // Compact color key
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    TinyKeyDot(colors.coralAccent, "Act")
                    TinyKeyDot(colors.limeAccent, "Held")
                    TinyKeyDot(colors.lavenderAccent, "Log")
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.Bottom,
            ) {
                buckets.forEachIndexed { idx, bucket ->
                    val isToday = idx == buckets.lastIndex
                    val isSelected = selectedDayIdx == idx
                    val total = bucket.sessionCount + bucket.resistedUrgeCount + bucket.actedUrgeCount + bucket.checkInCount
                    val targetBarH = if (total == 0) 6.dp else (14 + (total.toFloat() / maxEvents) * 44).dp
                    val animBarH by animateDpAsState(
                        targetValue = targetBarH,
                        animationSpec = if (reducedMotion) tween(1) else spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow),
                        label = "bar_h_$idx",
                    )

                    val colBg = when {
                        isSelected -> if (colors.isDark) Color.White.copy(alpha = 0.14f) else InkCharcoal.copy(alpha = 0.10f)
                        isToday -> colors.amberAccent.copy(alpha = if (colors.isDark) 0.10f else 0.16f)
                        else -> Color.Transparent
                    }
                    val colBorder = when {
                        isSelected -> colors.amberAccent
                        isToday -> colors.amberAccent.copy(alpha = 0.45f)
                        else -> Color.Transparent
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .testTag("week_day_bar_$idx")
                            .clip(RoundedCornerShape(14.dp))
                            .background(colBg)
                            .border(1.dp, colBorder, RoundedCornerShape(14.dp))
                            .clickable { onSelectDay(if (isSelected) -1 else idx) }
                            .padding(vertical = 8.dp, horizontal = 2.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box(
                            modifier = Modifier.height(62.dp),
                            contentAlignment = Alignment.BottomCenter,
                        ) {
                            if (total == 0) {
                                Box(
                                    modifier = Modifier
                                        .width(12.dp)
                                        .height(animBarH)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                                )
                            } else {
                                // Stacked proportional segments distinguishing record types
                                Column(
                                    modifier = Modifier
                                        .width(18.dp)
                                        .height(animBarH)
                                        .clip(RoundedCornerShape(9.dp)),
                                    verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.Bottom),
                                ) {
                                    if (bucket.checkInCount > 0) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .weight(bucket.checkInCount.toFloat())
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(colors.lavenderAccent)
                                        )
                                    }
                                    if (bucket.resistedUrgeCount > 0) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .weight(bucket.resistedUrgeCount.toFloat())
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(colors.limeAccent)
                                        )
                                    }
                                    if (bucket.actedUrgeCount > 0) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .weight(bucket.actedUrgeCount.toFloat())
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(colors.amberAccent)
                                        )
                                    }
                                    if (bucket.sessionCount > 0) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .weight(bucket.sessionCount.toFloat())
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(colors.coralAccent)
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = bucket.shortLabel.take(2),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (isToday || isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isToday || isSelected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        if (isToday) {
                            Spacer(modifier = Modifier.height(2.dp))
                            Box(
                                modifier = Modifier
                                    .size(4.dp)
                                    .clip(CircleShape)
                                    .background(colors.amberAccent)
                            )
                        } else {
                            Spacer(modifier = Modifier.height(6.dp))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            AnimatedContent(
                targetState = selectedDayIdx,
                transitionSpec = {
                    (fadeIn(tween(180)) + slideInVertically { it / 4 }) togetherWith
                        (fadeOut(tween(120)) + slideOutVertically { -it / 4 })
                },
                label = "day_inspector",
            ) { idx ->
                val bucket = buckets.getOrNull(idx)
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (colors.isDark) InkCharcoal.copy(alpha = 0.62f) else WarmCream.copy(alpha = 0.85f),
                    border = BorderStroke(1.dp, colors.inkLine),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    if (bucket == null) {
                        Text(
                            text = "Tap any day bar above to inspect real recorded entries.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        )
                    } else {
                        val total = bucket.sessionCount + bucket.resistedUrgeCount + bucket.actedUrgeCount + bucket.checkInCount
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = DateUtils.fullDateLabel(bucket.epochDay),
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.amberAccent,
                            )
                            if (total == 0) {
                                Text(
                                    text = "No entries logged on this day.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            } else {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text("${bucket.sessionCount} activity", style = MaterialTheme.typography.bodySmall, color = colors.coralAccent)
                                    Text("${bucket.resistedUrgeCount} held", style = MaterialTheme.typography.bodySmall, color = colors.limeAccent)
                                    Text("${bucket.actedUrgeCount} acted", style = MaterialTheme.typography.bodySmall, color = colors.amberAccent)
                                    Text("${bucket.checkInCount} check-in", style = MaterialTheme.typography.bodySmall, color = colors.lavenderAccent)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TinyKeyDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
        Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(color))
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
