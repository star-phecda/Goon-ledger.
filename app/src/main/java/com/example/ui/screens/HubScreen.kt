package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Flare
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.AchievementCatalog
import com.example.domain.DateUtils
import com.example.domain.PersonalityEngine
import com.example.ui.LedgerUiState
import com.example.ui.components.EditorialSectionHeader
import com.example.ui.components.ExpressiveEmptyState
import com.example.ui.components.GlassPanel
import com.example.ui.theme.LocalLedgerColors
import com.example.ui.theme.ThemePreference

@Composable
fun HubScreen(
    state: LedgerUiState,
    onOpenCheckIn: () -> Unit,
    onOpenUrgeShield: () -> Unit,
    onOpenLogActivity: () -> Unit,
    onOpenLogUrge: () -> Unit,
    onRoastMe: () -> Unit,
    onToggleDiscreet: () -> Unit,
    onCycleTheme: () -> Unit,
    onNavigateToGoals: () -> Unit,
    onEasterEggTapped: () -> Unit,
) {
    val listState = rememberLazyListState()
    val parallaxOffset by remember {
        derivedStateOf {
            if (state.settings.reducedMotion) 0f
            else if (listState.firstVisibleItemIndex == 0) {
                (listState.firstVisibleItemScrollOffset * 0.28f).coerceAtMost(90f)
            } else {
                90f
            }
        }
    }

    var streakExpanded by remember { mutableStateOf(false) }
    var tapCountForEasterEgg by remember { mutableIntStateOf(0) }
    val greeting = remember(state.settings.roastIntensity, state.settings.discreetMode) {
        PersonalityEngine.greetingForHour(
            hour = DateUtils.currentHourOfDay(),
            intensity = state.settings.roastIntensity,
            discreetMode = state.settings.discreetMode,
        )
    }

    val ledgerColors = LocalLedgerColors.current

    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        // Editorial Masthead
        item {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                Column(modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable {
                                    tapCountForEasterEgg += 1
                                    if (tapCountForEasterEgg >= 5) {
                                        tapCountForEasterEgg = 0
                                        onEasterEggTapped()
                                    }
                                },
                        ) {
                            Text(
                                text = if (state.settings.discreetMode) "FL // ISSUE 01" else "GL // LEDGER",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = onToggleDiscreet,
                                modifier = Modifier.testTag("toggle_discreet_button"),
                            ) {
                                Icon(
                                    imageVector = if (state.settings.discreetMode) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                    contentDescription = if (state.settings.discreetMode) "Disable Discreet Mode" else "Enable Discreet Mode",
                                    tint = if (state.settings.discreetMode) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            IconButton(
                                onClick = onCycleTheme,
                                modifier = Modifier.testTag("cycle_theme_button"),
                            ) {
                                Icon(
                                    imageVector = if (ledgerColors.isDark) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                                    contentDescription = "Switch theme",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = if (state.settings.discreetMode) "Focus Ledger" else "Gooner Ledger",
                        style = MaterialTheme.typography.displayMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = greeting,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        // Animated Streak & Resistance Hero with Parallax Backdrop + Tap-to-Reveal History
        item {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                StreakHeroCard(
                    state = state,
                    parallaxOffset = parallaxOffset,
                    expanded = streakExpanded,
                    onToggleExpand = { streakExpanded = !streakExpanded },
                    modifier = Modifier.widthIn(max = 640.dp),
                )
            }
        }

        // Asymmetrical Companion Commentary + Roast Me
        item {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                Box(modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth()) {
                    Surface(
                        shape = RoundedCornerShape(26.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(1.dp, ledgerColors.inkLine),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp),
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = state.bannerMessage.headline,
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = state.bannerMessage.body,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "Tone: ${state.settings.roastIntensity.label}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                FilledTonalButton(
                                    onClick = onRoastMe,
                                    modifier = Modifier.testTag("roast_me_button"),
                                    shape = RoundedCornerShape(50),
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Flare,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(if (state.settings.discreetMode) "Audit Me" else "Roast Me")
                                }
                            }
                        }
                    }

                    // Overlapping Editorial Badge
                    Surface(
                        color = MaterialTheme.colorScheme.primary,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .padding(start = 18.dp)
                            .align(Alignment.TopStart),
                    ) {
                        Text(
                            text = if (state.settings.discreetMode) "SYSTEM AUDIT" else "THE LEDGER KEEPER",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        )
                    }
                }
            }
        }

        // Dual Action Dock: Daily Check-In + Urge Shield + Quick Loggers
        item {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    EditorialSectionHeader(
                        index = "01",
                        title = "Daily Ritual & Shield",
                        subtitle = if (state.stats.checkedInToday) "Checked in today · Tap anytime to add another entry" else "Tap for your interactive check-in or emergency urge shield",
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        // Primary Check-In Card
                        Surface(
                            shape = RoundedCornerShape(24.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier
                                .weight(1.15f)
                                .testTag("open_checkin_button")
                                .clip(RoundedCornerShape(24.dp))
                                .clickable(onClick = onOpenCheckIn),
                        ) {
                            Column(modifier = Modifier.padding(18.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.CheckCircle,
                                        contentDescription = "Daily Check-In",
                                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.size(26.dp),
                                    )
                                    Text(
                                        text = if (state.stats.checkedInToday) "DONE" else "OPEN",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    )
                                }
                                Spacer(modifier = Modifier.height(14.dp))
                                Text(
                                    text = "Daily Check-In",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Mood, urges & honesty",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                                )
                            }
                        }

                        // Offset Urge Shield Card
                        Surface(
                            shape = RoundedCornerShape(24.dp),
                            color = ledgerColors.sageContainer,
                            border = BorderStroke(1.dp, ledgerColors.sageAccent.copy(alpha = 0.4f)),
                            modifier = Modifier
                                .weight(1f)
                                .offset(y = 6.dp)
                                .testTag("open_urge_shield_button")
                                .clip(RoundedCornerShape(24.dp))
                                .clickable(onClick = onOpenUrgeShield),
                        ) {
                            Column(modifier = Modifier.padding(18.dp)) {
                                Icon(
                                    imageVector = Icons.Filled.Shield,
                                    contentDescription = "Urge Shield",
                                    tint = ledgerColors.sageAccent,
                                    modifier = Modifier.size(26.dp),
                                )
                                Spacer(modifier = Modifier.height(14.dp))
                                Text(
                                    text = "Urge Shield",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = ledgerColors.onSageContainer,
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Breathe & redirect",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ledgerColors.onSageContainer.copy(alpha = 0.8f),
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        OutlinedButton(
                            onClick = onOpenLogActivity,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("quick_log_activity_button"),
                            shape = RoundedCornerShape(50),
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Log Activity")
                        }
                        OutlinedButton(
                            onClick = onOpenLogUrge,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("quick_log_urge_button"),
                            shape = RoundedCornerShape(50),
                        ) {
                            Icon(Icons.Filled.Bolt, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Log Urge")
                        }
                    }
                }
            }
        }

        // Empty State or Live Snapshot Metrics & Goals
        if (!state.stats.hasAnyData) {
            item {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    ExpressiveEmptyState(
                        title = "Your ledger is freshly inked",
                        subtitle = "No fake charts, no placeholder wins. Log your first Daily Check-In, urge, or session to wake up analytics and the Ledger Keeper.",
                        actionLabel = "Start First Check-In",
                        onAction = onOpenCheckIn,
                        modifier = Modifier.widthIn(max = 640.dp),
                    )
                }
            }
        } else {
            // Key Metrics Row (Asymmetric Editorial Cards)
            item {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Column(
                        modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        EditorialSectionHeader(
                            index = "02",
                            title = "Live Ledger Pulse",
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            MetricTile(
                                label = "TRACKED DAYS",
                                value = "${state.stats.totalTrackedDays}",
                                note = "${state.stats.totalCheckIns} check-ins",
                                modifier = Modifier.weight(1f),
                            )
                            MetricTile(
                                label = "RESISTANCE",
                                value = state.stats.resistanceRatePercent?.let { "$it%" } ?: "—",
                                note = "${state.stats.totalResistedUrges} held off",
                                accentColor = ledgerColors.sageAccent,
                                modifier = Modifier.weight(1f),
                            )
                            MetricTile(
                                label = "SINCE LAST",
                                value = state.stats.daysSinceLastOccurrence?.let { "${it}d" } ?: "Clean",
                                note = "${state.stats.weekSessionCount} this wk",
                                accentColor = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }

            // Active Goal Progress
            item {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Column(
                        modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        EditorialSectionHeader(
                            index = "03",
                            title = "Active Boundaries",
                            trailing = {
                                FilledTonalButton(
                                    onClick = onNavigateToGoals,
                                    shape = RoundedCornerShape(50),
                                ) {
                                    Text("Manage")
                                }
                            },
                        )

                        if (state.stats.goalProgress.isEmpty()) {
                            Surface(
                                shape = RoundedCornerShape(22.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(22.dp))
                                    .clickable(onClick = onNavigateToGoals),
                            ) {
                                Row(
                                    modifier = Modifier.padding(18.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("No active goals yet", style = MaterialTheme.typography.titleMedium)
                                        Text(
                                            "Set a daily limit, weekly budget, or streak milestone.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    Icon(Icons.Filled.Add, contentDescription = "Add goal")
                                }
                            }
                        } else {
                            state.stats.goalProgress.take(3).forEach { item ->
                                Surface(
                                    shape = RoundedCornerShape(22.dp),
                                    color = if (item.isExceeded) MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.45f)
                                    else MaterialTheme.colorScheme.surfaceContainerLow,
                                    border = BorderStroke(1.dp, ledgerColors.inkLine),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                        ) {
                                            Text(item.goal.title, style = MaterialTheme.typography.titleMedium)
                                            Text(
                                                item.statusText,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = if (item.isExceeded) MaterialTheme.colorScheme.error else ledgerColors.sageAccent,
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(10.dp))
                                        LinearProgressIndicator(
                                            progress = { item.progressFraction },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(8.dp)
                                                .clip(RoundedCornerShape(50)),
                                            color = if (item.isExceeded) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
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

        // Achievements Showcase Strip
        item {
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Column(
                    modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    val unlockedSet = remember(state.unlockedAchievements) {
                        state.unlockedAchievements.map { it.achievementKey }.toSet()
                    }
                    EditorialSectionHeader(
                        index = "04",
                        title = "Trophy Shelf",
                        subtitle = "${unlockedSet.size} of ${AchievementCatalog.all.size} earned through real activity",
                    )

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(AchievementCatalog.all, key = { it.key }) { spec ->
                            val isEarned = spec.key in unlockedSet
                            Surface(
                                shape = RoundedCornerShape(22.dp),
                                color = if (isEarned) ledgerColors.sageContainer.copy(alpha = 0.7f)
                                else MaterialTheme.colorScheme.surfaceContainerLow,
                                border = BorderStroke(
                                    1.dp,
                                    if (isEarned) ledgerColors.sageAccent.copy(alpha = 0.5f) else ledgerColors.inkLine,
                                ),
                                modifier = Modifier.width(196.dp),
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            text = "#${spec.badgeCode}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (isEarned) ledgerColors.sageAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                        Icon(
                                            imageVector = Icons.Filled.EmojiEvents,
                                            contentDescription = if (isEarned) "Unlocked" else "Locked",
                                            tint = if (isEarned) ledgerColors.sageAccent else MaterialTheme.colorScheme.outline,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(
                                        text = if (state.settings.discreetMode) spec.discreetTitle else spec.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = if (isEarned) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = if (isEarned && !state.settings.discreetMode) spec.flavorText else spec.description,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 3,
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

@Composable
private fun StreakHeroCard(
    state: LedgerUiState,
    parallaxOffset: Float,
    expanded: Boolean,
    onToggleExpand: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val ledgerColors = LocalLedgerColors.current
    val animatedProgress by animateFloatAsState(
        targetValue = state.stats.milestoneProgressFraction,
        animationSpec = if (state.settings.reducedMotion) spring(stiffness = Spring.StiffnessHigh) else spring(stiffness = Spring.StiffnessLow),
        label = "milestone_progress",
    )
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_ledger_hero)
    } else {
        null
    }

    val arcPrimary = MaterialTheme.colorScheme.primary
    val arcTrack = MaterialTheme.colorScheme.surfaceContainerHighest

    GlassPanel(
        shape = RoundedCornerShape(30.dp),
        strong = true,
        modifier = modifier
            .fillMaxWidth()
            .testTag("streak_hero_card")
            .clickable(onClick = onToggleExpand),
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            // Subtle parallax editorial artwork backdrop
            AsyncImage(
                model = R.drawable.img_ledger_hero,
                contentDescription = "Editorial streak artwork",
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .matchParentSize()
                    .graphicsLayer {
                        translationY = -parallaxOffset * 0.45f
                        alpha = if (ledgerColors.isDark) 0.16f else 0.19f
                    },
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                ledgerColors.glassSurfaceStrong.copy(alpha = 0.92f),
                            )
                        )
                    )
            )

            Column(modifier = Modifier.padding(22.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(50),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.LocalFireDepartment,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.size(14.dp),
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "CURRENT STREAK",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "BEST ${state.stats.personalRecordDays}D",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                            contentDescription = "Tap to reveal streak details",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = "${state.stats.currentStreakDays}",
                                style = MaterialTheme.typography.displayLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (state.stats.currentStreakDays == 1) "day" else "days",
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(bottom = 8.dp),
                            )
                        }
                        Text(
                            text = "Next milestone: ${state.stats.nextMilestoneDays} days",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }

                    // Expressive Milestone Arc Ring
                    Box(
                        modifier = Modifier.size(84.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val strokeWidth = 9.dp.toPx()
                            val inset = strokeWidth / 2f
                            val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
                            drawArc(
                                color = arcTrack,
                                startAngle = 135f,
                                sweepAngle = 270f,
                                useCenter = false,
                                topLeft = Offset(inset, inset),
                                size = arcSize,
                                style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                            )
                            drawArc(
                                color = arcPrimary,
                                startAngle = 135f,
                                sweepAngle = 270f * animatedProgress,
                                useCenter = false,
                                topLeft = Offset(inset, inset),
                                size = arcSize,
                                style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                            )
                        }
                        Text(
                            text = "${(animatedProgress * 100).toInt()}%",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }

                AnimatedVisibility(visible = expanded) {
                    Column(modifier = Modifier.padding(top = 16.dp)) {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.88f),
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text(
                                    text = "MILESTONES & HISTORICAL RUNS",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                                if (state.stats.historicalStreaks.isEmpty()) {
                                    Text(
                                        text = "No completed streak runs yet. Log check-ins or activities to build your timeline.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                } else {
                                    state.stats.historicalStreaks.take(4).forEach { run ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                        ) {
                                            Text(
                                                text = if (run.isCurrent) "Active run" else DateUtils.monthDayLabel(run.startEpochDay),
                                                style = MaterialTheme.typography.bodySmall,
                                            )
                                            Text(
                                                text = "${run.lengthDays} day${if (run.lengthDays == 1) "" else "s"}",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = if (run.isCurrent) ledgerColors.sageAccent else MaterialTheme.colorScheme.onSurface,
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
}

@Composable
private fun MetricTile(
    label: String,
    value: String,
    note: String,
    modifier: Modifier = Modifier,
    accentColor: Color = MaterialTheme.colorScheme.primary,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, LocalLedgerColors.current.inkLine),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                color = accentColor,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = note,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
