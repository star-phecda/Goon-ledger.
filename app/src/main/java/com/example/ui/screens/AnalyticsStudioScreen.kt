package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.ActivityCategory
import com.example.domain.AnalyticsEngine
import com.example.domain.DateUtils
import com.example.domain.DayBucket
import com.example.domain.WeekBucket
import com.example.ui.LedgerUiState
import com.example.ui.components.AsymmetricCardShape
import com.example.ui.components.EditorialSectionHeader
import com.example.ui.components.ExpressiveEmptyState
import com.example.ui.components.GlassPanel
import com.example.ui.components.SurpriseWhisperBanner
import com.example.ui.theme.LocalLedgerColors
import kotlin.math.max

private enum class InsightsWindow(val label: String) {
    WEEK("7 Days"),
    MONTH("4 Weeks"),
    INTENSITY("Urge Intensity"),
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AnalyticsStudioScreen(
    state: LedgerUiState,
    onAppear: () -> Unit,
    onDismissSurprise: () -> Unit,
    onOpenCheckIn: () -> Unit,
) {
    LaunchedEffect(Unit) { onAppear() }

    var selectedWindow by remember { mutableStateOf(InsightsWindow.WEEK) }
    var categoryFilter by remember { mutableStateOf<ActivityCategory?>(null) }
    var selectedBarIndex by remember { mutableIntStateOf(-1) }
    val colors = LocalLedgerColors.current

    val scopedStats = remember(state.activities, state.urges, state.checkIns, state.goals, categoryFilter) {
        AnalyticsEngine.compute(
            activities = state.activities,
            urges = state.urges,
            checkIns = state.checkIns,
            goals = state.goals,
            categoryFilter = categoryFilter,
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 14.dp, bottom = 116.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        item {
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Column(modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth()) {
                    Text(
                        text = "INSIGHTS // STUDIO",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.lavenderAccent,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Insights Studio", style = MaterialTheme.typography.displaySmall)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Observed patterns from stored records only. Not medical or diagnostic advice.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        if (!state.surpriseMessage.isNullOrBlank()) {
            item {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    SurpriseWhisperBanner(
                        message = state.surpriseMessage,
                        expression = state.surpriseExpression,
                        mascotEnabled = state.settings.mascotEnabled,
                        reducedMotion = state.settings.reducedMotion,
                        onDismiss = onDismissSurprise,
                        modifier = Modifier.widthIn(max = 640.dp),
                    )
                }
            }
        }

        if (!scopedStats.hasAnyData) {
            item {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    ExpressiveEmptyState(
                        title = "Insufficient data for charts",
                        subtitle = "Insights Studio never invents trends. Log real activities, urges, or check-ins to unlock interactive analytics.",
                        mascotEnabled = state.settings.mascotEnabled,
                        reducedMotion = state.settings.reducedMotion,
                        actionLabel = "Log First Check-In",
                        onAction = onOpenCheckIn,
                        modifier = Modifier.widthIn(max = 640.dp),
                    )
                }
            }
        } else {
            // Category filter strip
            item {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    FlowRow(
                        modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        FilterChip(
                            selected = categoryFilter == null,
                            onClick = { categoryFilter = null; selectedBarIndex = -1 },
                            label = { Text("All Categories") },
                        )
                        ActivityCategory.entries.filter { it != ActivityCategory.OFFLINE_REDIRECT }.forEach { cat ->
                            FilterChip(
                                selected = categoryFilter == cat,
                                onClick = { categoryFilter = if (categoryFilter == cat) null else cat; selectedBarIndex = -1 },
                                label = { Text(if (state.settings.discreetMode) cat.discreetLabel else cat.label) },
                            )
                        }
                    }
                }
            }

            // Main Interactive Chart Panel
            item {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    GlassPanel(
                        shape = AsymmetricCardShape,
                        strong = true,
                        modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                InsightsWindow.entries.forEach { w ->
                                    FilterChip(
                                        selected = selectedWindow == w,
                                        onClick = { selectedWindow = w; selectedBarIndex = -1 },
                                        label = { Text(w.label) },
                                        modifier = Modifier.testTag("chart_tab_${w.name.lowercase()}"),
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(14.dp))

                            when (selectedWindow) {
                                InsightsWindow.WEEK -> WeeklyBarsChart(
                                    buckets = scopedStats.weeklyBuckets,
                                    selectedIndex = selectedBarIndex,
                                    onSelect = { selectedBarIndex = it },
                                )
                                InsightsWindow.MONTH -> MonthlyBarsChart(
                                    buckets = scopedStats.monthlyBuckets,
                                    selectedIndex = selectedBarIndex,
                                    onSelect = { selectedBarIndex = it },
                                )
                                InsightsWindow.INTENSITY -> UrgeIntensityLineChart(
                                    buckets = scopedStats.frequencyTrend14Days,
                                    maxScale = state.settings.urgeScaleMax,
                                )
                            }
                        }
                    }
                }
            }

            // Period Comparison & Resistance Ring
            item {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Column(
                        modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        EditorialSectionHeader(
                            index = "01",
                            title = "Resistance & Comparison",
                            accentColor = colors.limeAccent,
                        )
                        Surface(
                            shape = RoundedCornerShape(24.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(1.dp, colors.inkLine),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(modifier = Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                                val rate = scopedStats.resistanceRatePercent ?: 0
                                val track = MaterialTheme.colorScheme.surfaceContainerHighest
                                Box(modifier = Modifier.size(92.dp), contentAlignment = Alignment.Center) {
                                    Canvas(modifier = Modifier.fillMaxSize()) {
                                        val stroke = 11.dp.toPx()
                                        val inset = stroke / 2f
                                        val sz = Size(size.width - stroke, size.height - stroke)
                                        drawArc(track, -90f, 360f, false, Offset(inset, inset), sz, style = Stroke(stroke, cap = StrokeCap.Round))
                                        if (scopedStats.resistanceRatePercent != null) {
                                            drawArc(colors.limeAccent, -90f, 360f * (rate / 100f), false, Offset(inset, inset), sz, style = Stroke(stroke, cap = StrokeCap.Round))
                                        }
                                    }
                                    Text(
                                        text = scopedStats.resistanceRatePercent?.let { "$it%" } ?: "—",
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                                Spacer(modifier = Modifier.width(18.dp))
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text("Resisted: ${scopedStats.totalResistedUrges} / ${scopedStats.totalUrges}", style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        "7d sessions: ${scopedStats.weekSessionCount} vs prior 7d: ${scopedStats.prevWeekSessionCount}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.skyAccent,
                                    )
                                    Text(
                                        scopedStats.peakHourLabel?.let { "Peak logged window: $it" } ?: "Need 2+ timed logs for peak hour",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Text(
                                        "Personal best streak: ${scopedStats.personalRecordDays}d",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = colors.amberAccent,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Trigger Breakdown
            item {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Column(
                        modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        EditorialSectionHeader(
                            index = "02",
                            title = "Trigger Breakdown",
                            accentColor = colors.amberAccent,
                        )
                        if (scopedStats.triggerBreakdown.isEmpty()) {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    "No trigger tags logged yet.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(16.dp),
                                )
                            }
                        } else {
                            Surface(
                                shape = RoundedCornerShape(22.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                border = BorderStroke(1.dp, colors.inkLine),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    scopedStats.triggerBreakdown.take(6).forEach { trig ->
                                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                                Text(trig.name, style = MaterialTheme.typography.titleSmall)
                                                Text("${trig.count}x · ${(trig.fraction * 100).toInt()}%", style = MaterialTheme.typography.labelMedium, color = colors.amberAccent)
                                            }
                                            LinearProgressIndicator(
                                                progress = { trig.fraction },
                                                modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(50)),
                                                color = colors.coralAccent,
                                                trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Observed Patterns vs Possible Context
            if (scopedStats.observations.isNotEmpty()) {
                item {
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Column(
                            modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            EditorialSectionHeader(
                                index = "03",
                                title = "Observed Patterns",
                                accentColor = colors.skyAccent,
                                subtitle = "Fact separated from possible explanation",
                            )
                            scopedStats.observations.forEach { obs ->
                                Surface(
                                    shape = RoundedCornerShape(20.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                                    border = BorderStroke(1.dp, colors.inkLine),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(obs.title, style = MaterialTheme.typography.titleMedium, color = colors.skyAccent)
                                        Text("Observed: ${obs.observedFact}", style = MaterialTheme.typography.bodyMedium)
                                        Text("Possible context: ${obs.possibleContext}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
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
private fun WeeklyBarsChart(
    buckets: List<DayBucket>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
) {
    val colors = LocalLedgerColors.current
    val maxVal = max(1, buckets.maxOfOrNull { max(it.sessionCount, it.resistedUrgeCount) } ?: 1)

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Coral: Sessions · Lime: Urges held", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(164.dp)
                .pointerInput(buckets) {
                    detectTapGestures { tap ->
                        if (buckets.isNotEmpty()) {
                            val idx = (tap.x / (size.width / buckets.size.toFloat())).toInt().coerceIn(0, buckets.lastIndex)
                            onSelect(if (selectedIndex == idx) -1 else idx)
                        }
                    }
                },
        ) {
            if (buckets.isEmpty()) return@Canvas
            val slotW = size.width / buckets.size.toFloat()
            val barW = (slotW * 0.25f).coerceAtLeast(8.dp.toPx())
            val chartH = size.height - 10.dp.toPx()

            drawLine(colors.inkLine, Offset(0f, chartH), Offset(size.width, chartH), strokeWidth = 1.dp.toPx())
            buckets.forEachIndexed { idx, b ->
                val cx = slotW * idx + slotW / 2f
                val sH = max((b.sessionCount.toFloat() / maxVal) * (chartH - 12.dp.toPx()), 4.dp.toPx())
                val rH = max((b.resistedUrgeCount.toFloat() / maxVal) * (chartH - 12.dp.toPx()), 4.dp.toPx())
                if (idx == selectedIndex) {
                    drawRoundRect(colors.lavenderAccent.copy(alpha = 0.14f), Offset(slotW * idx + 4.dp.toPx(), 0f), Size(slotW - 8.dp.toPx(), chartH), CornerRadius(12.dp.toPx()))
                }
                drawRoundRect(if (b.sessionCount > 0) colors.coralAccent else colors.coralAccent.copy(alpha = 0.18f), Offset(cx - barW - 2.dp.toPx(), chartH - sH), Size(barW, sH), CornerRadius(6.dp.toPx()))
                drawRoundRect(if (b.resistedUrgeCount > 0) colors.limeAccent else colors.limeAccent.copy(alpha = 0.18f), Offset(cx + 2.dp.toPx(), chartH - rH), Size(barW, rH), CornerRadius(6.dp.toPx()))
            }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
            buckets.forEachIndexed { idx, b ->
                Text(b.shortLabel, style = MaterialTheme.typography.labelSmall, color = if (idx == selectedIndex) colors.coralAccent else MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        if (selectedIndex in buckets.indices) {
            val b = buckets[selectedIndex]
            Surface(shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.surfaceContainerHigh, modifier = Modifier.fillMaxWidth()) {
                Text("${DateUtils.monthDayLabel(b.epochDay)}: ${b.sessionCount} session(s) · ${b.resistedUrgeCount} resisted · ${b.checkInCount} check-in(s)", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(12.dp))
            }
        }
    }
}

@Composable
private fun MonthlyBarsChart(
    buckets: List<WeekBucket>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
) {
    val colors = LocalLedgerColors.current
    val maxVal = max(1, buckets.maxOfOrNull { max(it.sessionCount, it.resistedCount) } ?: 1)

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(164.dp)
                .pointerInput(buckets) {
                    detectTapGestures { tap ->
                        if (buckets.isNotEmpty()) {
                            val idx = (tap.x / (size.width / buckets.size.toFloat())).toInt().coerceIn(0, buckets.lastIndex)
                            onSelect(if (selectedIndex == idx) -1 else idx)
                        }
                    }
                },
        ) {
            if (buckets.isEmpty()) return@Canvas
            val slotW = size.width / buckets.size.toFloat()
            val barW = (slotW * 0.25f).coerceAtLeast(12.dp.toPx())
            val chartH = size.height - 10.dp.toPx()
            drawLine(colors.inkLine, Offset(0f, chartH), Offset(size.width, chartH), strokeWidth = 1.dp.toPx())
            buckets.forEachIndexed { idx, b ->
                val cx = slotW * idx + slotW / 2f
                val sH = max((b.sessionCount.toFloat() / maxVal) * (chartH - 12.dp.toPx()), 4.dp.toPx())
                val rH = max((b.resistedCount.toFloat() / maxVal) * (chartH - 12.dp.toPx()), 4.dp.toPx())
                drawRoundRect(if (b.sessionCount > 0) colors.coralAccent else colors.coralAccent.copy(alpha = 0.18f), Offset(cx - barW - 3.dp.toPx(), chartH - sH), Size(barW, sH), CornerRadius(7.dp.toPx()))
                drawRoundRect(if (b.resistedCount > 0) colors.limeAccent else colors.limeAccent.copy(alpha = 0.18f), Offset(cx + 3.dp.toPx(), chartH - rH), Size(barW, rH), CornerRadius(7.dp.toPx()))
            }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
            buckets.forEachIndexed { idx, b ->
                Text(b.label, style = MaterialTheme.typography.labelSmall, color = if (idx == selectedIndex) colors.coralAccent else MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        if (selectedIndex in buckets.indices) {
            val b = buckets[selectedIndex]
            Surface(shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.surfaceContainerHigh, modifier = Modifier.fillMaxWidth()) {
                Text("${b.label}: ${b.sessionCount} session(s) · ${b.resistedCount} of ${b.totalUrges} urges resisted", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(12.dp))
            }
        }
    }
}

@Composable
private fun UrgeIntensityLineChart(
    buckets: List<DayBucket>,
    maxScale: Int,
) {
    val colors = LocalLedgerColors.current
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("14-Day Average Urge Intensity (0–$maxScale)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Canvas(modifier = Modifier.fillMaxWidth().height(164.dp)) {
            if (buckets.size < 2) return@Canvas
            val chartH = size.height - 14.dp.toPx()
            val stepX = size.width / (buckets.size - 1).toFloat()
            drawLine(colors.inkLine, Offset(0f, chartH), Offset(size.width, chartH), strokeWidth = 1.dp.toPx())

            val linePath = Path()
            val fillPath = Path()
            buckets.forEachIndexed { idx, b ->
                val x = idx * stepX
                val y = chartH - ((b.avgUrgeIntensity / maxScale.toFloat()).coerceIn(0f, 1f) * (chartH - 16.dp.toPx()))
                if (idx == 0) {
                    linePath.moveTo(x, y)
                    fillPath.moveTo(x, chartH)
                    fillPath.lineTo(x, y)
                } else {
                    linePath.lineTo(x, y)
                    fillPath.lineTo(x, y)
                }
                if (idx == buckets.lastIndex) {
                    fillPath.lineTo(x, chartH)
                    fillPath.close()
                }
            }
            drawPath(fillPath, Brush.verticalGradient(listOf(colors.lavenderAccent.copy(alpha = 0.28f), Color.Transparent)))
            drawPath(linePath, colors.lavenderAccent, style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round))
            buckets.forEachIndexed { idx, b ->
                if (b.avgUrgeIntensity > 0f) {
                    val x = idx * stepX
                    val y = chartH - ((b.avgUrgeIntensity / maxScale.toFloat()).coerceIn(0f, 1f) * (chartH - 16.dp.toPx()))
                    drawCircle(colors.amberAccent, radius = 4.5.dp.toPx(), center = Offset(x, y))
                }
            }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(buckets.firstOrNull()?.shortLabel ?: "", style = MaterialTheme.typography.labelSmall)
            Text("Today", style = MaterialTheme.typography.labelSmall)
        }
    }
}
