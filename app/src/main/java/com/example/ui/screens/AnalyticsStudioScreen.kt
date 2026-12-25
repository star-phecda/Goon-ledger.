package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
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
import com.example.domain.DateUtils
import com.example.domain.DayBucket
import com.example.domain.WeekBucket
import com.example.ui.LedgerUiState
import com.example.ui.components.EditorialSectionHeader
import com.example.ui.components.ExpressiveEmptyState
import com.example.ui.components.GlassPanel
import com.example.ui.components.SurpriseWhisperBanner
import com.example.ui.theme.LocalLedgerColors
import kotlin.math.max

private enum class ChartWindow(val label: String) {
    WEEKLY("Weekly"),
    MONTHLY("Monthly"),
    TREND("14d Trend"),
}

@Composable
fun AnalyticsStudioScreen(
    state: LedgerUiState,
    onAppear: () -> Unit,
    onDismissSurprise: () -> Unit,
    onOpenCheckIn: () -> Unit,
) {
    LaunchedEffect(Unit) { onAppear() }

    var selectedWindow by remember { mutableStateOf(ChartWindow.WEEKLY) }
    var selectedBarIndex by remember { mutableIntStateOf(-1) }
    val ledgerColors = LocalLedgerColors.current

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        item {
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Column(modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth()) {
                    Text(
                        text = "STUDIO // PATTERNS",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Analytics Studio",
                        style = MaterialTheme.typography.displaySmall,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Interactive telemetry strictly derived from your local ledger.",
                        style = MaterialTheme.typography.bodyMedium,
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
                        reducedMotion = state.settings.reducedMotion,
                        onDismiss = onDismissSurprise,
                        modifier = Modifier.widthIn(max = 640.dp),
                    )
                }
            }
        }

        if (!state.stats.hasAnyData) {
            item {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    ExpressiveEmptyState(
                        title = "Charts waiting for real receipts",
                        subtitle = "Analytics Studio never displays synthetic data. Log an urge, check-in, or session to inspect trends and triggers.",
                        actionLabel = "Log First Check-In",
                        onAction = onOpenCheckIn,
                        modifier = Modifier.widthIn(max = 640.dp),
                    )
                }
            }
        } else {
            // Activity & Urges Interactive Chart Card
            item {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    GlassPanel(
                        shape = RoundedCornerShape(28.dp),
                        strong = true,
                        modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                ChartWindow.entries.forEach { window ->
                                    FilterChip(
                                        selected = selectedWindow == window,
                                        onClick = {
                                            selectedWindow = window
                                            selectedBarIndex = -1
                                        },
                                        label = { Text(window.label) },
                                        modifier = Modifier.testTag("chart_tab_${window.name.lowercase()}"),
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(14.dp))

                            when (selectedWindow) {
                                ChartWindow.WEEKLY -> {
                                    WeeklyInteractiveBarChart(
                                        buckets = state.stats.weeklyBuckets,
                                        selectedIndex = selectedBarIndex,
                                        onSelectIndex = { selectedBarIndex = it },
                                    )
                                }
                                ChartWindow.MONTHLY -> {
                                    MonthlyInteractiveBarChart(
                                        buckets = state.stats.monthlyBuckets,
                                        selectedIndex = selectedBarIndex,
                                        onSelectIndex = { selectedBarIndex = it },
                                    )
                                }
                                ChartWindow.TREND -> {
                                    TrendLineChart(
                                        buckets = state.stats.frequencyTrend14Days,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Urge Resistance Ring + Peak Hour
            item {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Column(
                        modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        EditorialSectionHeader(
                            index = "01",
                            title = "Urge Resistance",
                        )

                        Surface(
                            shape = RoundedCornerShape(24.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(1.dp, ledgerColors.inkLine),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(20.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                val rate = state.stats.resistanceRatePercent ?: 0
                                val sage = ledgerColors.sageAccent
                                val terracotta = MaterialTheme.colorScheme.primary
                                val track = MaterialTheme.colorScheme.surfaceContainerHighest

                                Box(
                                    modifier = Modifier.size(96.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Canvas(modifier = Modifier.fillMaxSize()) {
                                        val stroke = 11.dp.toPx()
                                        val inset = stroke / 2f
                                        val sz = Size(size.width - stroke, size.height - stroke)
                                        drawArc(
                                            color = if (state.stats.resistanceRatePercent == null) track else terracotta.copy(alpha = 0.35f),
                                            startAngle = -90f,
                                            sweepAngle = 360f,
                                            useCenter = false,
                                            topLeft = Offset(inset, inset),
                                            size = sz,
                                            style = Stroke(width = stroke, cap = StrokeCap.Round),
                                        )
                                        if (state.stats.resistanceRatePercent != null) {
                                            drawArc(
                                                color = sage,
                                                startAngle = -90f,
                                                sweepAngle = 360f * (rate / 100f),
                                                useCenter = false,
                                                topLeft = Offset(inset, inset),
                                                size = sz,
                                                style = Stroke(width = stroke, cap = StrokeCap.Round),
                                            )
                                        }
                                    }
                                    Text(
                                        text = state.stats.resistanceRatePercent?.let { "$it%" } ?: "—",
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }

                                Spacer(modifier = Modifier.width(18.dp))

                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = "Resisted: ${state.stats.totalResistedUrges} · Acted: ${state.stats.totalActedUrges}",
                                        style = MaterialTheme.typography.titleMedium,
                                    )
                                    Text(
                                        text = state.stats.peakHourLabel?.let { "Peak activity window: $it" }
                                            ?: "Log timed entries to detect peak hour",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Text(
                                        text = "Sessions logged: ${state.stats.totalSessionsExcludingRedirects}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Trigger Pattern Breakdown
            item {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Column(
                        modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        EditorialSectionHeader(
                            index = "02",
                            title = "Trigger Patterns",
                            subtitle = "What sets off your impulses most often",
                        )

                        if (state.stats.triggerBreakdown.isEmpty()) {
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = "No trigger tags recorded yet. Add triggers in Check-Ins or Urges to populate this breakdown.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(18.dp),
                                )
                            }
                        } else {
                            Surface(
                                shape = RoundedCornerShape(24.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                border = BorderStroke(1.dp, ledgerColors.inkLine),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(
                                    modifier = Modifier.padding(18.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    state.stats.triggerBreakdown.take(6).forEach { trigger ->
                                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                            ) {
                                                Text(trigger.name, style = MaterialTheme.typography.titleSmall)
                                                Text(
                                                    text = "${trigger.count}x (${(trigger.fraction * 100).toInt()}%)",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = MaterialTheme.colorScheme.primary,
                                                )
                                            }
                                            LinearProgressIndicator(
                                                progress = { trigger.fraction },
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(8.dp)
                                                    .clip(RoundedCornerShape(50)),
                                                color = MaterialTheme.colorScheme.secondary,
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

            // Goal Completion Summary
            if (state.stats.goalProgress.isNotEmpty()) {
                item {
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Column(
                            modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            EditorialSectionHeader(
                                index = "03",
                                title = "Goal Completion",
                            )
                            state.stats.goalProgress.forEach { goal ->
                                Surface(
                                    shape = RoundedCornerShape(20.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                                    border = BorderStroke(1.dp, ledgerColors.inkLine),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                        ) {
                                            Text(goal.goal.title, style = MaterialTheme.typography.titleMedium)
                                            Text(
                                                text = "${(goal.progressFraction * 100).toInt()}%",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = if (goal.isExceeded) MaterialTheme.colorScheme.error else ledgerColors.sageAccent,
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(6.dp))
                                        LinearProgressIndicator(
                                            progress = { goal.progressFraction },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(8.dp)
                                                .clip(RoundedCornerShape(50)),
                                            color = if (goal.isExceeded) MaterialTheme.colorScheme.error else ledgerColors.sageAccent,
                                            trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            goal.statusText,
                                            style = MaterialTheme.typography.bodySmall,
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
}

@Composable
private fun WeeklyInteractiveBarChart(
    buckets: List<DayBucket>,
    selectedIndex: Int,
    onSelectIndex: (Int) -> Unit,
) {
    val ledgerColors = LocalLedgerColors.current
    val terracotta = MaterialTheme.colorScheme.primary
    val sage = ledgerColors.sageAccent
    val gridColor = ledgerColors.inkLine
    val maxVal = max(
        1,
        buckets.maxOfOrNull { max(it.sessionCount, it.resistedUrgeCount) } ?: 1,
    )

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text("Last 7 Days · Tap a column", style = MaterialTheme.typography.titleMedium)
            Text(
                text = "Terracotta: Sessions · Sage: Resisted",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp)
                .pointerInput(buckets) {
                    detectTapGestures { tap ->
                        if (buckets.isNotEmpty()) {
                            val slotW = size.width / buckets.size.toFloat()
                            val idx = (tap.x / slotW).toInt().coerceIn(0, buckets.lastIndex)
                            onSelectIndex(if (selectedIndex == idx) -1 else idx)
                        }
                    }
                },
        ) {
            if (buckets.isEmpty()) return@Canvas
            val slotW = size.width / buckets.size.toFloat()
            val barW = (slotW * 0.24f).coerceAtLeast(8.dp.toPx())
            val chartH = size.height - 12.dp.toPx()

            // Baseline
            drawLine(
                color = gridColor,
                start = Offset(0f, chartH),
                end = Offset(size.width, chartH),
                strokeWidth = 1.dp.toPx(),
            )

            buckets.forEachIndexed { idx, bucket ->
                val centerX = slotW * idx + slotW / 2f
                val isSelected = idx == selectedIndex
                val sHeight = (bucket.sessionCount.toFloat() / maxVal.toFloat()) * (chartH - 12.dp.toPx())
                val rHeight = (bucket.resistedUrgeCount.toFloat() / maxVal.toFloat()) * (chartH - 12.dp.toPx())

                if (isSelected) {
                    drawRoundRect(
                        color = gridColor.copy(alpha = 0.22f),
                        topLeft = Offset(slotW * idx + 4.dp.toPx(), 0f),
                        size = Size(slotW - 8.dp.toPx(), chartH),
                        cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx()),
                    )
                }

                // Sessions bar
                val actualSH = max(sHeight, 4.dp.toPx())
                drawRoundRect(
                    color = if (bucket.sessionCount > 0) terracotta else terracotta.copy(alpha = 0.16f),
                    topLeft = Offset(centerX - barW - 2.dp.toPx(), chartH - actualSH),
                    size = Size(barW, actualSH),
                    cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                )

                // Resisted bar
                val actualRH = max(rHeight, 4.dp.toPx())
                drawRoundRect(
                    color = if (bucket.resistedUrgeCount > 0) sage else sage.copy(alpha = 0.16f),
                    topLeft = Offset(centerX + 2.dp.toPx(), chartH - actualRH),
                    size = Size(barW, actualRH),
                    cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                )
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
            buckets.forEachIndexed { idx, b ->
                Text(
                    text = b.shortLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (idx == selectedIndex) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        if (selectedIndex in buckets.indices) {
            val b = buckets[selectedIndex]
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = "${DateUtils.monthDayLabel(b.epochDay)}: ${b.sessionCount} session(s), ${b.resistedUrgeCount} urge(s) resisted, ${b.actedUrgeCount} acted.",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(12.dp),
                )
            }
        }
    }
}

@Composable
private fun MonthlyInteractiveBarChart(
    buckets: List<WeekBucket>,
    selectedIndex: Int,
    onSelectIndex: (Int) -> Unit,
) {
    val ledgerColors = LocalLedgerColors.current
    val terracotta = MaterialTheme.colorScheme.primary
    val sage = ledgerColors.sageAccent
    val gridColor = ledgerColors.inkLine
    val maxVal = max(1, buckets.maxOfOrNull { max(it.sessionCount, it.resistedCount) } ?: 1)

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Last 4 Weeks · Tap a week", style = MaterialTheme.typography.titleMedium)

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp)
                .pointerInput(buckets) {
                    detectTapGestures { tap ->
                        if (buckets.isNotEmpty()) {
                            val slotW = size.width / buckets.size.toFloat()
                            val idx = (tap.x / slotW).toInt().coerceIn(0, buckets.lastIndex)
                            onSelectIndex(if (selectedIndex == idx) -1 else idx)
                        }
                    }
                },
        ) {
            if (buckets.isEmpty()) return@Canvas
            val slotW = size.width / buckets.size.toFloat()
            val barW = (slotW * 0.24f).coerceAtLeast(12.dp.toPx())
            val chartH = size.height - 12.dp.toPx()

            drawLine(
                color = gridColor,
                start = Offset(0f, chartH),
                end = Offset(size.width, chartH),
                strokeWidth = 1.dp.toPx(),
            )

            buckets.forEachIndexed { idx, bucket ->
                val centerX = slotW * idx + slotW / 2f
                val sHeight = max((bucket.sessionCount.toFloat() / maxVal.toFloat()) * (chartH - 12.dp.toPx()), 4.dp.toPx())
                val rHeight = max((bucket.resistedCount.toFloat() / maxVal.toFloat()) * (chartH - 12.dp.toPx()), 4.dp.toPx())

                drawRoundRect(
                    color = if (bucket.sessionCount > 0) terracotta else terracotta.copy(alpha = 0.16f),
                    topLeft = Offset(centerX - barW - 3.dp.toPx(), chartH - sHeight),
                    size = Size(barW, sHeight),
                    cornerRadius = CornerRadius(7.dp.toPx(), 7.dp.toPx()),
                )
                drawRoundRect(
                    color = if (bucket.resistedCount > 0) sage else sage.copy(alpha = 0.16f),
                    topLeft = Offset(centerX + 3.dp.toPx(), chartH - rHeight),
                    size = Size(barW, rHeight),
                    cornerRadius = CornerRadius(7.dp.toPx(), 7.dp.toPx()),
                )
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
            buckets.forEachIndexed { idx, b ->
                Text(
                    text = b.label,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (idx == selectedIndex) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        if (selectedIndex in buckets.indices) {
            val b = buckets[selectedIndex]
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = "${b.label}: ${b.sessionCount} logged session(s) · ${b.resistedCount} of ${b.totalUrges} urges resisted.",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(12.dp),
                )
            }
        }
    }
}

@Composable
private fun TrendLineChart(buckets: List<DayBucket>) {
    val terracotta = MaterialTheme.colorScheme.primary
    val brass = MaterialTheme.colorScheme.secondary
    val gridColor = LocalLedgerColors.current.inkLine
    val maxVal = max(1, buckets.maxOfOrNull { it.sessionCount + it.actedUrgeCount } ?: 1)

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("14-Day Frequency Trend", style = MaterialTheme.typography.titleMedium)

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp),
        ) {
            if (buckets.size < 2) return@Canvas
            val chartH = size.height - 16.dp.toPx()
            val stepX = size.width / (buckets.size - 1).toFloat()

            drawLine(
                color = gridColor,
                start = Offset(0f, chartH),
                end = Offset(size.width, chartH),
                strokeWidth = 1.dp.toPx(),
            )

            val linePath = Path()
            val fillPath = Path()

            buckets.forEachIndexed { idx, bucket ->
                val x = idx * stepX
                val total = bucket.sessionCount + bucket.actedUrgeCount
                val y = chartH - ((total.toFloat() / maxVal.toFloat()) * (chartH - 18.dp.toPx()))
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

            drawPath(
                path = fillPath,
                brush = Brush.verticalGradient(
                    colors = listOf(terracotta.copy(alpha = 0.25f), Color.Transparent),
                ),
            )
            drawPath(
                path = linePath,
                color = terracotta,
                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round),
            )

            buckets.forEachIndexed { idx, bucket ->
                val x = idx * stepX
                val total = bucket.sessionCount + bucket.actedUrgeCount
                val y = chartH - ((total.toFloat() / maxVal.toFloat()) * (chartH - 18.dp.toPx()))
                drawCircle(
                    color = if (total > 0) brass else terracotta,
                    radius = if (total > 0) 4.5.dp.toPx() else 2.5.dp.toPx(),
                    center = Offset(x, y),
                )
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(buckets.firstOrNull()?.shortLabel ?: "", style = MaterialTheme.typography.labelSmall)
            Text("Today", style = MaterialTheme.typography.labelSmall)
        }
    }
}
