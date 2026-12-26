package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Flare
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.data.local.ActivityEntity
import com.example.data.local.UrgeEntity
import com.example.data.model.ActivityCategory
import com.example.data.model.GoalType
import com.example.domain.DateUtils
import com.example.domain.PersonalityEngine
import com.example.ui.LedgerUiState
import com.example.ui.components.AltAsymmetricShape
import com.example.ui.components.AsymmetricCardShape
import com.example.ui.components.CheckInCutShape
import com.example.ui.components.EditorialSectionHeader
import com.example.ui.components.ExpressiveEmptyState
import com.example.ui.components.FrostedGlassSurface
import com.example.ui.components.HeroSlabShape
import com.example.ui.components.HomeAtmosphereLayer
import com.example.ui.components.MascotDisplayMode
import com.example.ui.components.MascotExpression
import com.example.ui.components.OrbitalStreakGauge
import com.example.ui.components.ShadowCreatureMascot
import com.example.ui.components.ShieldCutShape
import com.example.ui.components.ShieldPulseRing
import com.example.ui.components.TicketShape
import com.example.ui.components.WeeklyActivityWaveform
import com.example.ui.components.rememberTactileInteraction
import com.example.ui.theme.InkCharcoal
import com.example.ui.theme.LocalLedgerColors
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.WarmCream
import kotlinx.coroutines.delay

@Composable
fun HubScreen(
    state: LedgerUiState,
    onOpenCheckIn: () -> Unit,
    onNavigateToShield: () -> Unit,
    onOpenLogActivity: () -> Unit,
    onOpenLogUrge: () -> Unit,
    onOpenRoastMe: () -> Unit,
    onEditActivity: (ActivityEntity) -> Unit,
    onDeleteActivity: (ActivityEntity) -> Unit,
    onEditUrge: (UrgeEntity) -> Unit,
    onDeleteUrge: (UrgeEntity) -> Unit,
    onToggleDiscreet: () -> Unit,
    onCycleTheme: () -> Unit,
    onEasterEggTapped: () -> Unit,
) {
    val listState = rememberLazyListState()
    val parallaxY by remember {
        derivedStateOf {
            if (state.settings.reducedMotion) 0f
            else if (listState.firstVisibleItemIndex == 0) (listState.firstVisibleItemScrollOffset * 0.24f).coerceAtMost(72f)
            else 72f
        }
    }

    var progressExpanded by remember { mutableStateOf(false) }
    var selectedDayIdx by remember { mutableIntStateOf(-1) }
    var easterEggTaps by remember { mutableIntStateOf(0) }
    var greetingIndex by remember { mutableIntStateOf(0) }
    var observationIndex by remember { mutableIntStateOf(0) }

    // Interactive mascot states (peek / hide / hop / gaze / celebrate)
    var mascotTapPulse by remember { mutableIntStateOf(0) }
    var mascotHideTarget by remember { mutableFloatStateOf(0f) }
    var mascotGazeX by remember { mutableFloatStateOf(0f) }
    var mascotCelebrate by remember { mutableStateOf(false) }
    var mascotOverrideExpr by remember { mutableStateOf<MascotExpression?>(null) }

    val colors = LocalLedgerColors.current

    val greetingPool = remember(state.settings.roastIntensity, state.settings.discreetMode) {
        PersonalityEngine.greetingVariantsForHour(
            hour = DateUtils.currentHourOfDay(),
            intensity = state.settings.roastIntensity,
            discreetMode = state.settings.discreetMode,
        )
    }
    val currentGreeting = greetingPool[greetingIndex % greetingPool.size.coerceAtLeast(1)]

    val observationPool = remember(state.stats, state.settings.roastIntensity, state.settings.discreetMode) {
        PersonalityEngine.companionObservationPool(
            stats = state.stats,
            intensity = state.settings.roastIntensity,
            discreetMode = state.settings.discreetMode,
        )
    }
    val activeObservation = observationPool[observationIndex % observationPool.size.coerceAtLeast(1)]

    // Brief hide-and-peek animation whenever the mascot is tapped
    LaunchedEffect(mascotTapPulse) {
        if (mascotTapPulse == 0 || state.settings.reducedMotion) return@LaunchedEffect
        val reactions = listOf(
            MascotExpression.DELIGHTED,
            MascotExpression.SMUG,
            MascotExpression.HORRIFIED,
            MascotExpression.SECRETLY_HAPPY,
            MascotExpression.CONFUSED,
            MascotExpression.PROUD,
        )
        mascotOverrideExpr = reactions[mascotTapPulse % reactions.size]
        mascotGazeX = if (mascotTapPulse % 2 == 0) -0.7f else 0.7f
        mascotCelebrate = mascotTapPulse % 3 == 0 || state.stats.currentStreakDays >= 3
        mascotHideTarget = 0.78f
        delay(170L)
        mascotHideTarget = 0f
        delay(1900L)
        mascotCelebrate = false
        mascotGazeX = 0f
        mascotOverrideExpr = null
    }

    val mascotHideAnim by animateFloatAsState(
        targetValue = mascotHideTarget,
        animationSpec = spring(dampingRatio = 0.62f, stiffness = Spring.StiffnessMediumLow),
        label = "mascot_hide",
    )

    val primaryGoal = state.stats.primaryGoal
    val showAbstinenceMode = primaryGoal == null || primaryGoal.goalType.showsAbstinenceStreak
    val reductionGoal = state.stats.goalProgress.firstOrNull {
        it.goalType == GoalType.WEEKLY_LIMIT || it.goalType == GoalType.DAILY_LIMIT
    }

    // Mixed Ivory ↔ Ink contrast hero palette so Home never feels flat dark or flat cream
    val heroBgColor = if (colors.isDark) WarmCream else InkCharcoal
    val heroContentColor = if (colors.isDark) InkCharcoal else WarmCream
    val heroMutedColor = if (colors.isDark) InkCharcoal.copy(alpha = 0.68f) else WarmCream.copy(alpha = 0.72f)
    val heroTrackColor = if (colors.isDark) InkCharcoal.copy(alpha = 0.14f) else WarmCream.copy(alpha = 0.16f)
    val heroAccent = when {
        primaryGoal?.isExceeded == true -> colors.coralAccent
        showAbstinenceMode -> if (colors.isDark) Color(0xFFE05248) else colors.coralAccent
        else -> if (colors.isDark) Color(0xFF4C7A0E) else colors.limeAccent
    }
    val heroSecondary = if (colors.isDark) Color(0xFF7B57CC) else colors.lavenderAccent

    val targetFraction = if (primaryGoal != null) primaryGoal.progressFraction else state.stats.milestoneProgressFraction
    val mascotHeroExpr = mascotOverrideExpr ?: when {
        state.stats.currentStreakDays >= 7 -> MascotExpression.PROUD
        state.stats.currentStreakDays >= 3 -> MascotExpression.SECRETLY_HAPPY
        primaryGoal?.isExceeded == true -> MascotExpression.DRAMATICALLY_OFFENDED
        else -> activeObservation.expression
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Optical blurred ambient color pools strictly behind Home's translucent glass
        HomeAtmosphereLayer(
            scrollParallaxY = parallaxY,
            reducedMotion = state.settings.reducedMotion,
        )

        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 10.dp, bottom = 118.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            // A. ASYMMETRIC EDITORIAL MASTHEAD
            item {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Column(modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            // Stamped editorial badge (5 taps = Easter egg preserved)
                            Surface(
                                color = colors.coralAccent,
                                shape = RoundedCornerShape(topStart = 12.dp, topEnd = 4.dp, bottomEnd = 12.dp, bottomStart = 4.dp),
                                modifier = Modifier
                                    .graphicsLayer { rotationZ = -1.5f }
                                    .clip(RoundedCornerShape(topStart = 12.dp, topEnd = 4.dp, bottomEnd = 12.dp, bottomStart = 4.dp))
                                    .clickable {
                                        easterEggTaps += 1
                                        if (easterEggTaps >= 5) {
                                            easterEggTaps = 0
                                            mascotTapPulse += 1
                                            onEasterEggTapped()
                                        }
                                    },
                            ) {
                                Text(
                                    text = if (state.settings.discreetMode) "FL // PRIVATE" else "GL // CHAOS & DISCIPLINE",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = InkCharcoal,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                )
                            }

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = if (colors.isDark) Color.White.copy(alpha = 0.08f) else InkCharcoal.copy(alpha = 0.06f),
                                    border = BorderStroke(1.dp, colors.glassBorder),
                                ) {
                                    IconButton(
                                        onClick = onToggleDiscreet,
                                        modifier = Modifier.testTag("toggle_discreet_button"),
                                    ) {
                                        Icon(
                                            imageVector = if (state.settings.discreetMode) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                            contentDescription = "Toggle discreet mode",
                                            tint = if (state.settings.discreetMode) colors.coralAccent else MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.size(20.dp),
                                        )
                                    }
                                }
                                Surface(
                                    shape = CircleShape,
                                    color = if (colors.isDark) Color.White.copy(alpha = 0.08f) else InkCharcoal.copy(alpha = 0.06f),
                                    border = BorderStroke(1.dp, colors.glassBorder),
                                ) {
                                    IconButton(
                                        onClick = onCycleTheme,
                                        modifier = Modifier.testTag("cycle_theme_button"),
                                    ) {
                                        Icon(
                                            imageVector = if (colors.isDark) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                                            contentDescription = "Switch theme",
                                            tint = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.size(20.dp),
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Split expressive masthead typography
                        Row(
                            verticalAlignment = Alignment.Bottom,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = if (state.settings.discreetMode) "Focus" else "Gooner",
                                style = MaterialTheme.typography.displayMedium.copy(fontSize = 42.sp, lineHeight = 42.sp),
                                color = MaterialTheme.colorScheme.onBackground,
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Ledger",
                                fontFamily = SpaceGroteskFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 36.sp,
                                lineHeight = 38.sp,
                                color = colors.coralAccent,
                                modifier = Modifier.padding(bottom = 2.dp),
                            )
                            Box(
                                modifier = Modifier
                                    .padding(start = 5.dp, bottom = 9.dp)
                                    .size(9.dp)
                                    .clip(CircleShape)
                                    .background(colors.amberAccent)
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        // Interactive dynamic sarcastic greeting (tap to cycle)
                        AnimatedContent(
                            targetState = currentGreeting,
                            transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(140)) },
                            label = "greeting_cycle",
                        ) { text ->
                            Text(
                                text = text,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { greetingIndex += 1 }
                                    .padding(vertical = 2.dp),
                            )
                        }
                    }
                }
            }

            // B. OVERSIZED MIXED-CONTRAST HERO STREAK SLAB + PEEKING SHADOW CREATURE
            item {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Box(
                        modifier = Modifier
                            .widthIn(max = 640.dp)
                            .fillMaxWidth()
                            .padding(top = if (state.settings.mascotEnabled) 46.dp else 10.dp),
                    ) {
                        // Offset frosted accent backing slab for real architectural depth
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .offset(x = 8.dp, y = 10.dp)
                                .graphicsLayer {
                                    translationY = parallaxY * 0.25f
                                }
                                .clip(HeroSlabShape)
                                .background(
                                    brush = Brush.linearGradient(
                                        colors = listOf(
                                            colors.lavenderAccent.copy(alpha = if (colors.isDark) 0.50f else 0.42f),
                                            colors.coralAccent.copy(alpha = if (colors.isDark) 0.46f else 0.36f),
                                        )
                                    )
                                )
                                .border(1.dp, Color.White.copy(alpha = 0.26f), HeroSlabShape)
                        )

                        // Shadow creature peeking mischievously FROM BEHIND the hero slab's top-right edge
                        if (state.settings.mascotEnabled) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(end = 18.dp)
                                    .offset(y = (-52).dp)
                                    .zIndex(0f)
                                    .testTag("hero_mascot_tap")
                                    .graphicsLayer {
                                        translationY = parallaxY * 0.35f
                                    }
                                    .clickable {
                                        mascotTapPulse += 1
                                        observationIndex += 1
                                    },
                            ) {
                                ShadowCreatureMascot(
                                    expression = mascotHeroExpr,
                                    displayMode = MascotDisplayMode.PEEKING,
                                    reducedMotion = state.settings.reducedMotion,
                                    gazeX = mascotGazeX,
                                    hideFraction = mascotHideAnim,
                                    isCelebrating = mascotCelebrate || (state.stats.currentStreakDays >= 7 && !state.settings.reducedMotion),
                                    modifier = Modifier.size(width = 112.dp, height = 78.dp),
                                )
                            }
                        }

                        // Primary Hero Slab (Warm Cream in Dark mode ↔ Deep Ink in Light mode)
                        val (heroInteraction, heroScale) = rememberTactileInteraction()
                        Surface(
                            shape = HeroSlabShape,
                            color = heroBgColor,
                            shadowElevation = 18.dp,
                            border = BorderStroke(
                                1.2.dp,
                                if (colors.isDark) Color.White.copy(alpha = 0.55f) else colors.amberAccent.copy(alpha = 0.45f),
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .zIndex(1f)
                                .graphicsLayer {
                                    scaleX = heroScale
                                    scaleY = heroScale
                                }
                                .testTag("progress_hero_card")
                                .clickable(
                                    interactionSource = heroInteraction,
                                    indication = null,
                                ) { progressExpanded = !progressExpanded },
                        ) {
                            Column(modifier = Modifier.padding(start = 22.dp, end = 18.dp, top = 26.dp, bottom = 20.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        if (showAbstinenceMode) {
                                            Row(verticalAlignment = Alignment.Bottom) {
                                                Text(
                                                    text = "${state.stats.currentStreakDays}",
                                                    fontFamily = SpaceGroteskFontFamily,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 72.sp,
                                                    lineHeight = 68.sp,
                                                    letterSpacing = (-2.5).sp,
                                                    color = heroContentColor,
                                                )
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Column(modifier = Modifier.padding(bottom = 10.dp)) {
                                                    Text(
                                                        text = if (state.stats.currentStreakDays == 1) "DAY" else "DAYS",
                                                        style = MaterialTheme.typography.labelLarge,
                                                        color = heroAccent,
                                                    )
                                                    Text(
                                                        text = "STREAK",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = heroMutedColor,
                                                    )
                                                }
                                            }
                                            Spacer(modifier = Modifier.height(8.dp))
                                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                                HeroStatBadge(
                                                    label = "BEST ${state.stats.personalRecordDays}d",
                                                    bg = heroTrackColor,
                                                    fg = heroContentColor,
                                                )
                                                HeroStatBadge(
                                                    label = "NEXT ${state.stats.nextMilestoneDays}d",
                                                    bg = heroAccent.copy(alpha = 0.16f),
                                                    fg = heroAccent,
                                                )
                                            }
                                        } else if (primaryGoal != null) {
                                            Row(verticalAlignment = Alignment.Bottom) {
                                                Text(
                                                    text = "${primaryGoal.currentValue}",
                                                    fontFamily = SpaceGroteskFontFamily,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 68.sp,
                                                    lineHeight = 66.sp,
                                                    letterSpacing = (-2.2).sp,
                                                    color = heroAccent,
                                                )
                                                Text(
                                                    text = " / ${primaryGoal.targetValue}",
                                                    style = MaterialTheme.typography.headlineLarge,
                                                    color = heroMutedColor,
                                                    modifier = Modifier.padding(bottom = 10.dp),
                                                )
                                            }
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Text(
                                                text = primaryGoal.goal.title,
                                                style = MaterialTheme.typography.titleMedium,
                                                color = heroContentColor,
                                            )
                                            Text(
                                                text = primaryGoal.comparisonLabel,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = heroMutedColor,
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.width(8.dp))

                                    OrbitalStreakGauge(
                                        fraction = targetFraction,
                                        accentColor = heroAccent,
                                        secondaryColor = heroSecondary,
                                        trackColor = heroTrackColor,
                                        labelColor = heroContentColor,
                                        subLabel = if (showAbstinenceMode) "${state.stats.nextMilestoneDays}d goal" else "pace",
                                        reducedMotion = state.settings.reducedMotion,
                                        modifier = Modifier.size(104.dp),
                                    )
                                }

                                // Inline weekly reduction progress when a reduction goal exists
                                if (reductionGoal != null && showAbstinenceMode) {
                                    Spacer(modifier = Modifier.height(14.dp))
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Text(
                                                text = reductionGoal.goal.title.uppercase(),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = heroMutedColor,
                                            )
                                            Text(
                                                text = "${reductionGoal.currentValue}/${reductionGoal.targetValue}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (reductionGoal.isExceeded) colors.coralAccent else heroAccent,
                                            )
                                        }
                                        LinearProgressIndicator(
                                            progress = { reductionGoal.progressFraction.coerceIn(0f, 1f) },
                                            modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(6.dp)),
                                            color = if (reductionGoal.isExceeded) colors.coralAccent else heroSecondary,
                                            trackColor = heroTrackColor,
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(14.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = if (progressExpanded) "Tap to collapse breakdown" else "Tap to inspect full breakdown",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = heroMutedColor,
                                    )
                                    Icon(
                                        imageVector = if (progressExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                        contentDescription = "Expand streak breakdown",
                                        tint = heroMutedColor,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }

                                AnimatedVisibility(
                                    visible = progressExpanded,
                                    enter = expandVertically(spring(stiffness = Spring.StiffnessMediumLow)) + fadeIn(),
                                    exit = shrinkVertically() + fadeOut(),
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .padding(top = 12.dp)
                                            .clip(RoundedCornerShape(16.dp))
                                            .background(heroTrackColor.copy(alpha = if (colors.isDark) 0.55f else 0.7f))
                                            .padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        HeroDetailRow("Total tracked days", "${state.stats.totalTrackedDays}", heroContentColor, heroMutedColor)
                                        HeroDetailRow(
                                            "Urge resistance rate",
                                            state.stats.resistanceRatePercent?.let { "$it%" } ?: "—",
                                            heroContentColor,
                                            heroMutedColor,
                                        )
                                        HeroDetailRow(
                                            "This week vs last week",
                                            "${state.stats.weekSessionCount} vs ${state.stats.prevWeekSessionCount}",
                                            heroContentColor,
                                            heroMutedColor,
                                        )
                                        HeroDetailRow(
                                            "Today's check-in",
                                            if (state.stats.checkedInToday) "Logged" else "Pending",
                                            heroAccent,
                                            heroMutedColor,
                                        )
                                    }
                                }
                            }
                        }

                        // Floating overlapping mode tag stamped across top-left edge
                        Surface(
                            color = heroAccent,
                            shape = RoundedCornerShape(8.dp),
                            shadowElevation = 6.dp,
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(start = 20.dp)
                                .offset(y = (-10).dp)
                                .zIndex(2f),
                        ) {
                            Text(
                                text = if (showAbstinenceMode) "STREAK MODE" else "REDUCTION PACE",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (colors.isDark) WarmCream else InkCharcoal,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                    }
                }
            }

            // C. TACTILE DUAL PRIMARY ACTIONS (Asymmetric Staggered Pair)
            item {
                val (checkInInt, checkInScale) = rememberTactileInteraction()
                val (shieldInt, shieldScale) = rememberTactileInteraction()

                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Row(
                        modifier = Modifier
                            .widthIn(max = 640.dp)
                            .fillMaxWidth()
                            .padding(bottom = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        // Daily Check-In (Coral tactile slab)
                        Surface(
                            shape = CheckInCutShape,
                            color = colors.coralAccent,
                            shadowElevation = 12.dp,
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .weight(1.12f)
                                .graphicsLayer {
                                    scaleX = checkInScale
                                    scaleY = checkInScale
                                }
                                .testTag("open_checkin_button")
                                .clickable(
                                    interactionSource = checkInInt,
                                    indication = null,
                                    onClick = onOpenCheckIn,
                                ),
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 18.dp, vertical = 18.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(CircleShape)
                                            .background(InkCharcoal.copy(alpha = 0.16f)),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.CheckCircle,
                                            contentDescription = null,
                                            tint = InkCharcoal,
                                            modifier = Modifier.size(22.dp),
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = InkCharcoal.copy(alpha = 0.18f),
                                    ) {
                                        Text(
                                            text = if (state.stats.checkedInToday) "DONE" else "15s",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = InkCharcoal,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                                        )
                                    }
                                }
                                Column {
                                    Text(
                                        text = "Daily Check-In",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = InkCharcoal,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    Text(
                                        text = if (state.stats.checkedInToday) "Pulse sealed today" else "Honest headspace log",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = InkCharcoal.copy(alpha = 0.78f),
                                    )
                                }
                            }
                        }

                        // Urge Shield (Electric Lime offset slab with pulsing breathing rings)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .offset(y = 10.dp)
                                .graphicsLayer {
                                    scaleX = shieldScale
                                    scaleY = shieldScale
                                }
                                .shadow(12.dp, ShieldCutShape, ambientColor = colors.limeAccent.copy(alpha = 0.35f))
                                .clip(ShieldCutShape)
                                .background(colors.limeAccent)
                                .border(1.dp, Color.White.copy(alpha = 0.42f), ShieldCutShape)
                                .testTag("open_shield_quick_button")
                                .clickable(
                                    interactionSource = shieldInt,
                                    indication = null,
                                    onClick = onNavigateToShield,
                                ),
                        ) {
                            ShieldPulseRing(
                                ringColor = InkCharcoal,
                                reducedMotion = state.settings.reducedMotion,
                                modifier = Modifier.matchParentSize(),
                            )
                            Column(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 18.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(InkCharcoal.copy(alpha = 0.14f)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Shield,
                                        contentDescription = null,
                                        tint = InkCharcoal,
                                        modifier = Modifier.size(21.dp),
                                    )
                                }
                                Column {
                                    Text(
                                        text = "Urge Shield",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = InkCharcoal,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    Text(
                                        text = "Breathe & pause",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = InkCharcoal.copy(alpha = 0.78f),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // D. DISTINCTIVE QUICK ACTIONS STRIP (Activity · Urge · Roast Me)
            item {
                val (actInt, actScale) = rememberTactileInteraction()
                val (urgeInt, urgeScale) = rememberTactileInteraction()
                val (roastInt, roastScale) = rememberTactileInteraction()

                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Row(
                        modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        FrostedGlassSurface(
                            shape = TicketShape,
                            tintColor = colors.amberContainer.copy(alpha = if (colors.isDark) 0.62f else 0.85f),
                            rimAccent = colors.amberAccent,
                            elevation = 8.dp,
                            modifier = Modifier
                                .weight(1f)
                                .graphicsLayer { scaleX = actScale; scaleY = actScale }
                                .testTag("quick_log_activity_button")
                                .clickable(interactionSource = actInt, indication = null, onClick = onOpenLogActivity),
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 13.dp, horizontal = 10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = null, tint = colors.amberAccent, modifier = Modifier.size(20.dp))
                                Text("Activity", style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }

                        FrostedGlassSurface(
                            shape = AltAsymmetricShape,
                            tintColor = colors.lavenderContainer.copy(alpha = if (colors.isDark) 0.62f else 0.85f),
                            rimAccent = colors.lavenderAccent,
                            elevation = 8.dp,
                            modifier = Modifier
                                .weight(1f)
                                .graphicsLayer { scaleX = urgeScale; scaleY = urgeScale }
                                .testTag("quick_log_urge_button")
                                .clickable(interactionSource = urgeInt, indication = null, onClick = onOpenLogUrge),
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 13.dp, horizontal = 10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(Icons.Filled.Bolt, contentDescription = null, tint = colors.lavenderAccent, modifier = Modifier.size(20.dp))
                                Text("Urge", style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }

                        Surface(
                            shape = TicketShape,
                            color = if (colors.isDark) Color(0xFF2D1E38) else InkCharcoal,
                            shadowElevation = 10.dp,
                            border = BorderStroke(1.2.dp, colors.amberAccent.copy(alpha = 0.72f)),
                            modifier = Modifier
                                .weight(1.12f)
                                .graphicsLayer {
                                    scaleX = roastScale
                                    scaleY = roastScale
                                    rotationZ = 1.2f
                                }
                                .testTag("roast_me_button")
                                .clickable(interactionSource = roastInt, indication = null, onClick = onOpenRoastMe),
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 13.dp, horizontal = 10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(Icons.Filled.Flare, contentDescription = null, tint = colors.amberAccent, modifier = Modifier.size(20.dp))
                                Text("Roast Me", style = MaterialTheme.typography.labelLarge, color = WarmCream, maxLines = 1)
                            }
                        }
                    }
                }
            }

            // E. INTERACTIVE WEEKLY ACTIVITY WAVEFORM
            item {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    WeeklyActivityWaveform(
                        buckets = state.stats.weeklyBuckets,
                        selectedDayIdx = selectedDayIdx,
                        onSelectDay = { idx ->
                            selectedDayIdx = idx
                            if (idx >= 0) mascotGazeX = ((idx - 3) / 3f).coerceIn(-1f, 1f)
                        },
                        reducedMotion = state.settings.reducedMotion,
                        modifier = Modifier.widthIn(max = 640.dp),
                    )
                }
            }

            // F. INDEPENDENT COMPANION COMMENTARY STRIP ("Overheard from the Shadows")
            item {
                val (obsInt, obsScale) = rememberTactileInteraction()
                val stripBg = if (colors.isDark) Color(0xE014121B) else InkCharcoal
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    FrostedGlassSurface(
                        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 10.dp, bottomEnd = 24.dp, bottomStart = 10.dp),
                        tintColor = stripBg,
                        rimAccent = colors.lavenderAccent,
                        elevation = 12.dp,
                        strong = true,
                        modifier = Modifier
                            .widthIn(max = 640.dp)
                            .fillMaxWidth()
                            .graphicsLayer {
                                scaleX = obsScale
                                scaleY = obsScale
                            }
                            .testTag("companion_commentary_card")
                            .clickable(interactionSource = obsInt, indication = null) {
                                observationIndex += 1
                                mascotTapPulse += 1
                            },
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            if (state.settings.mascotEnabled) {
                                Box(
                                    modifier = Modifier
                                        .size(width = 62.dp, height = 42.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(Color(0xFF0E0C14)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    ShadowCreatureMascot(
                                        expression = mascotOverrideExpr ?: activeObservation.expression,
                                        displayMode = MascotDisplayMode.EYES_ONLY,
                                        reducedMotion = state.settings.reducedMotion,
                                        gazeX = mascotGazeX,
                                        eyelidMaskColor = Color(0xFF0E0C14),
                                        modifier = Modifier.size(width = 52.dp, height = 30.dp),
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                            }

                            AnimatedContent(
                                targetState = activeObservation,
                                transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(140)) },
                                modifier = Modifier.weight(1f),
                                label = "companion_note",
                            ) { obs ->
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Text(
                                            text = obs.badgeTag,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colors.amberAccent,
                                        )
                                        Text(
                                            text = "· TAP TO CYCLE",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = WarmCream.copy(alpha = 0.48f),
                                        )
                                    }
                                    Text(
                                        text = obs.headline,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = WarmCream,
                                    )
                                    Text(
                                        text = obs.body,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = WarmCream.copy(alpha = 0.78f),
                                    )
                                }
                            }

                            Icon(
                                imageVector = Icons.Filled.Refresh,
                                contentDescription = "Next observation",
                                tint = colors.lavenderAccent.copy(alpha = 0.85f),
                                modifier = Modifier.padding(start = 6.dp).size(18.dp),
                            )
                        }
                    }
                }
            }

            // G. HONEST EMPTY STATE OR RECENT ENTRIES
            if (!state.stats.hasAnyData) {
                item {
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        ExpressiveEmptyState(
                            title = "Fresh ink, zero fiction",
                            subtitle = "No pre-filled charts or invented streaks. Log your first check-in, urge, or activity to bring your ledger to life.",
                            mascotEnabled = state.settings.mascotEnabled,
                            reducedMotion = state.settings.reducedMotion,
                            expression = MascotExpression.CURIOUS,
                            actionLabel = "Log First Check-In",
                            onAction = onOpenCheckIn,
                            modifier = Modifier.widthIn(max = 640.dp),
                        )
                    }
                }
            } else {
                item {
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Column(
                            modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            EditorialSectionHeader(
                                index = "02",
                                title = "Recent Entries",
                                accentColor = colors.lavenderAccent,
                                subtitle = "Latest actual logs on file",
                            )
                            val recents = (state.activities.take(3).map { Pair(it.timestampMillis, it as Any) } +
                                state.urges.take(3).map { Pair(it.timestampMillis, it as Any) })
                                .sortedByDescending { it.first }
                                .take(4)

                            recents.forEach { (_, raw) ->
                                when (raw) {
                                    is ActivityEntity -> {
                                        val cat = ActivityCategory.entries.firstOrNull { it.name == raw.category }
                                        val isRedirect = cat == ActivityCategory.OFFLINE_REDIRECT
                                        FrostedGlassSurface(
                                            shape = if (isRedirect) AltAsymmetricShape else AsymmetricCardShape,
                                            rimAccent = if (isRedirect) colors.limeAccent else colors.coralAccent,
                                            elevation = 6.dp,
                                            modifier = Modifier.fillMaxWidth(),
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(start = 16.dp, end = 6.dp, top = 10.dp, bottom = 10.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(10.dp)
                                                        .clip(CircleShape)
                                                        .background(if (isRedirect) colors.limeAccent else colors.coralAccent)
                                                )
                                                Spacer(modifier = Modifier.width(12.dp))
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = "ACTIVITY · ${DateUtils.dateTimeLabel(raw.timestampMillis)}",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = if (isRedirect) colors.limeAccent else colors.coralAccent,
                                                    )
                                                    Text(
                                                        text = "${if (state.settings.discreetMode) cat?.discreetLabel ?: "Session" else cat?.label ?: raw.category} (${raw.durationMinutes}m)",
                                                        style = MaterialTheme.typography.titleMedium,
                                                    )
                                                }
                                                IconButton(onClick = { onEditActivity(raw) }) {
                                                    Icon(Icons.Filled.Edit, contentDescription = "Edit activity", modifier = Modifier.size(20.dp))
                                                }
                                                IconButton(onClick = { onDeleteActivity(raw) }) {
                                                    Icon(Icons.Filled.Delete, contentDescription = "Delete activity", modifier = Modifier.size(20.dp))
                                                }
                                            }
                                        }
                                    }
                                    is UrgeEntity -> {
                                        FrostedGlassSurface(
                                            shape = TicketShape,
                                            rimAccent = if (raw.resisted) colors.limeAccent else colors.amberAccent,
                                            elevation = 6.dp,
                                            modifier = Modifier.fillMaxWidth(),
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(start = 16.dp, end = 6.dp, top = 10.dp, bottom = 10.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(10.dp)
                                                        .clip(CircleShape)
                                                        .background(if (raw.resisted) colors.limeAccent else colors.amberAccent)
                                                )
                                                Spacer(modifier = Modifier.width(12.dp))
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = "URGE · ${DateUtils.dateTimeLabel(raw.timestampMillis)}",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = if (raw.resisted) colors.limeAccent else colors.amberAccent,
                                                    )
                                                    Text(
                                                        text = "${raw.outcome.lowercase().replaceFirstChar { it.uppercase() }} · ${raw.trigger} (${raw.intensity}/${state.settings.urgeScaleMax})",
                                                        style = MaterialTheme.typography.titleMedium,
                                                    )
                                                }
                                                IconButton(onClick = { onEditUrge(raw) }) {
                                                    Icon(Icons.Filled.Edit, contentDescription = "Edit urge", modifier = Modifier.size(20.dp))
                                                }
                                                IconButton(onClick = { onDeleteUrge(raw) }) {
                                                    Icon(Icons.Filled.Delete, contentDescription = "Delete urge", modifier = Modifier.size(20.dp))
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
    }
}

@Composable
private fun HeroStatBadge(
    label: String,
    bg: Color,
    fg: Color,
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = bg,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
        )
    }
}

@Composable
private fun HeroDetailRow(
    label: String,
    value: String,
    valueColor: Color,
    labelColor: Color,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text = label, style = MaterialTheme.typography.bodySmall, color = labelColor)
        Text(text = value, style = MaterialTheme.typography.labelMedium, color = valueColor, fontWeight = FontWeight.Bold)
    }
}
