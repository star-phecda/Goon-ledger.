package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.AchievementSpec
import com.example.domain.PersonalityMessage
import com.example.ui.theme.LocalLedgerColors

enum class AppDestination(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
) {
    HOME("home", "Home", Icons.Filled.Home, Icons.Outlined.Home),
    LEDGER("ledger", "Ledger", Icons.Filled.Book, Icons.Outlined.Book),
    SHIELD("shield", "Shield", Icons.Filled.Shield, Icons.Outlined.Shield),
    INSIGHTS("insights", "Insights", Icons.Filled.Insights, Icons.Outlined.Insights),
    MORE("more", "More", Icons.Filled.MoreHoriz, Icons.Outlined.MoreHoriz),
}

val AsymmetricCardShape = RoundedCornerShape(
    topStart = 28.dp,
    topEnd = 10.dp,
    bottomEnd = 28.dp,
    bottomStart = 14.dp,
)

val AltAsymmetricShape = RoundedCornerShape(
    topStart = 12.dp,
    topEnd = 30.dp,
    bottomEnd = 12.dp,
    bottomStart = 30.dp,
)

@Composable
fun EditorialBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val bgColor = MaterialTheme.colorScheme.background
    val colors = LocalLedgerColors.current

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(bgColor)
            .drawBehind {
                // Multi-tone atmospheric pools so translucent glass panels genuinely catch light
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(colors.coralAccent.copy(alpha = if (colors.isDark) 0.14f else 0.10f), Color.Transparent),
                        center = Offset(size.width * 0.90f, size.height * 0.08f),
                        radius = size.width * 0.72f,
                    ),
                    radius = size.width * 0.72f,
                    center = Offset(size.width * 0.90f, size.height * 0.08f),
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(colors.lavenderAccent.copy(alpha = if (colors.isDark) 0.12f else 0.08f), Color.Transparent),
                        center = Offset(size.width * 0.08f, size.height * 0.36f),
                        radius = size.width * 0.68f,
                    ),
                    radius = size.width * 0.68f,
                    center = Offset(size.width * 0.08f, size.height * 0.36f),
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(colors.limeAccent.copy(alpha = if (colors.isDark) 0.07f else 0.06f), Color.Transparent),
                        center = Offset(size.width * 0.85f, size.height * 0.76f),
                        radius = size.width * 0.56f,
                    ),
                    radius = size.width * 0.56f,
                    center = Offset(size.width * 0.85f, size.height * 0.76f),
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(colors.skyAccent.copy(alpha = if (colors.isDark) 0.08f else 0.06f), Color.Transparent),
                        center = Offset(size.width * 0.18f, size.height * 0.92f),
                        radius = size.width * 0.52f,
                    ),
                    radius = size.width * 0.52f,
                    center = Offset(size.width * 0.18f, size.height * 0.92f),
                )
                // Editorial left registration line
                drawLine(
                    color = colors.subtleGridLine,
                    start = Offset(14.dp.toPx(), 0f),
                    end = Offset(14.dp.toPx(), size.height),
                    strokeWidth = 1.dp.toPx(),
                )
            },
    ) {
        content()
    }
}

@Composable
fun GlassPanel(
    modifier: Modifier = Modifier,
    shape: Shape = AsymmetricCardShape,
    strong: Boolean = false,
    tintOverride: Color? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val ledgerColors = LocalLedgerColors.current
    val baseFill = tintOverride ?: if (strong) ledgerColors.glassSurfaceStrong else ledgerColors.glassSurface
    val sheenBrush = Brush.verticalGradient(
        colors = listOf(
            ledgerColors.glassHighlight.copy(alpha = if (ledgerColors.isDark) 0.11f else 0.42f),
            baseFill,
        )
    )

    Column(
        modifier = modifier
            .clip(shape)
            .background(brush = sheenBrush)
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        ledgerColors.glassHighlight.copy(alpha = if (ledgerColors.isDark) 0.34f else 0.72f),
                        ledgerColors.glassBorder,
                    )
                ),
                shape = shape,
            ),
        content = content,
    )
}

@Composable
fun EditorialSectionHeader(
    index: String,
    title: String,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    subtitle: String? = null,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "$index //",
                    style = MaterialTheme.typography.labelMedium,
                    color = accentColor,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                if (!subtitle.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            if (trailing != null) {
                Spacer(modifier = Modifier.width(12.dp))
                trailing()
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        HorizontalDivider(color = LocalLedgerColors.current.inkLine, thickness = 1.dp)
    }
}

@Composable
fun FloatingGlassNavBar(
    currentRoute: String,
    onSelect: (AppDestination) -> Unit,
    modifier: Modifier = Modifier,
) {
    val ledgerColors = LocalLedgerColors.current
    Box(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        GlassPanel(
            shape = RoundedCornerShape(28.dp),
            strong = true,
            modifier = Modifier.widthIn(max = 540.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AppDestination.entries.forEach { dest ->
                    val selected = dest.route == currentRoute
                    val activeAccent = when (dest) {
                        AppDestination.HOME -> ledgerColors.coralAccent
                        AppDestination.LEDGER -> ledgerColors.amberAccent
                        AppDestination.SHIELD -> ledgerColors.limeAccent
                        AppDestination.INSIGHTS -> ledgerColors.lavenderAccent
                        AppDestination.MORE -> ledgerColors.skyAccent
                    }
                    val bgColor = if (selected) activeAccent.copy(alpha = if (ledgerColors.isDark) 0.22f else 0.26f) else Color.Transparent
                    val contentColor = if (selected) activeAccent else MaterialTheme.colorScheme.onSurfaceVariant

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .testTag("nav_${dest.route}")
                            .clip(RoundedCornerShape(20.dp))
                            .background(bgColor)
                            .clickable { onSelect(dest) }
                            .padding(vertical = 8.dp, horizontal = 2.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Icon(
                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                            contentDescription = dest.label,
                            tint = contentColor,
                            modifier = Modifier.size(22.dp),
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = dest.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = contentColor,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ReactionDialog(
    message: PersonalityMessage,
    mascotEnabled: Boolean,
    reducedMotion: Boolean,
    onDismiss: () -> Unit,
) {
    val colors = LocalLedgerColors.current
    Dialog(onDismissRequest = onDismiss) {
        GlassPanel(
            shape = AsymmetricCardShape,
            strong = true,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        color = colors.coralContainer,
                        shape = RoundedCornerShape(8.dp),
                    ) {
                        Text(
                            text = message.badgeTag,
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.coralAccent,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = "Close")
                    }
                }

                if (mascotEnabled) {
                    ShadowCreatureMascot(
                        expression = message.expression,
                        displayMode = MascotDisplayMode.PEEKING,
                        reducedMotion = reducedMotion,
                        modifier = Modifier
                            .size(width = 140.dp, height = 94.dp)
                            .padding(top = 4.dp),
                    )
                } else {
                    Spacer(modifier = Modifier.height(8.dp))
                }

                Text(
                    text = message.headline,
                    style = MaterialTheme.typography.headlineMedium,
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = message.body,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(20.dp))
                Button(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth().testTag("reaction_dialog_dismiss"),
                    shape = RoundedCornerShape(16.dp),
                ) {
                    Text("Noted", modifier = Modifier.padding(vertical = 4.dp))
                }
            }
        }
    }
}

@Composable
fun RoastMeStageDialog(
    message: PersonalityMessage,
    mascotEnabled: Boolean,
    reducedMotion: Boolean,
    onAnotherRoast: () -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = LocalLedgerColors.current
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = Modifier.fillMaxWidth().padding(20.dp),
            contentAlignment = Alignment.Center,
        ) {
            GlassPanel(
                shape = RoundedCornerShape(topStart = 36.dp, topEnd = 12.dp, bottomEnd = 36.dp, bottomStart = 12.dp),
                strong = true,
                tintOverride = if (colors.isDark) colors.plumSurface.copy(alpha = 0.92f) else colors.glassSurfaceStrong,
                modifier = Modifier.widthIn(max = 460.dp).fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            color = colors.amberContainer,
                            shape = RoundedCornerShape(6.dp),
                        ) {
                            Text(
                                text = "ROAST ME // ${message.badgeTag}",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.amberAccent,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            )
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Filled.Close, contentDescription = "Close roast")
                        }
                    }

                    if (mascotEnabled) {
                        ShadowCreatureMascot(
                            expression = message.expression,
                            displayMode = MascotDisplayMode.FULL,
                            reducedMotion = reducedMotion,
                            modifier = Modifier
                                .size(width = 180.dp, height = 152.dp)
                                .padding(vertical = 4.dp),
                        )
                    } else {
                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    Text(
                        text = message.headline,
                        style = MaterialTheme.typography.displaySmall,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = message.body,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(modifier = Modifier.height(22.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        OutlinedButton(
                            onClick = onDismiss,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(14.dp),
                        ) {
                            Text("Enough")
                        }
                        Button(
                            onClick = onAnotherRoast,
                            modifier = Modifier.weight(1.2f).testTag("roast_again_button"),
                            shape = RoundedCornerShape(14.dp),
                        ) {
                            Text("Hit Me Again")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BadgeUnlockDialog(
    badge: AchievementSpec,
    discreetMode: Boolean,
    mascotEnabled: Boolean,
    reducedMotion: Boolean,
    onDismiss: () -> Unit,
) {
    val colors = LocalLedgerColors.current
    Dialog(onDismissRequest = onDismiss) {
        GlassPanel(
            shape = AltAsymmetricShape,
            strong = true,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                if (mascotEnabled) {
                    ShadowCreatureMascot(
                        expression = MascotExpression.PROUD,
                        displayMode = MascotDisplayMode.FULL,
                        reducedMotion = reducedMotion,
                        modifier = Modifier.size(width = 136.dp, height = 112.dp),
                    )
                } else {
                    Surface(
                        shape = CircleShape,
                        color = colors.amberContainer,
                        border = BorderStroke(1.5.dp, colors.amberAccent),
                        modifier = Modifier.size(64.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.EmojiEvents,
                                contentDescription = "Achievement unlocked",
                                tint = colors.amberAccent,
                                modifier = Modifier.size(32.dp),
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "ACHIEVEMENT // #${badge.badgeCode}",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.amberAccent,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (discreetMode) badge.discreetTitle else badge.title,
                    style = MaterialTheme.typography.headlineMedium,
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = if (discreetMode) badge.description else badge.flavorText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(18.dp))
                Button(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = colors.amberAccent, contentColor = Color(0xFF18171D)),
                ) {
                    Text("Claim It")
                }
            }
        }
    }
}

@Composable
fun SurpriseWhisperBanner(
    message: String?,
    expression: MascotExpression,
    mascotEnabled: Boolean,
    reducedMotion: Boolean,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalLedgerColors.current
    AnimatedVisibility(
        visible = !message.isNullOrBlank(),
        enter = if (reducedMotion) fadeIn() else fadeIn() + scaleIn(initialScale = 0.96f),
        exit = fadeOut(),
        modifier = modifier,
    ) {
        if (!message.isNullOrBlank()) {
            GlassPanel(
                shape = RoundedCornerShape(topStart = 18.dp, topEnd = 8.dp, bottomEnd = 18.dp, bottomStart = 8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (mascotEnabled) {
                        ShadowCreatureMascot(
                            expression = expression,
                            displayMode = MascotDisplayMode.EYES_ONLY,
                            reducedMotion = reducedMotion,
                            modifier = Modifier.size(width = 48.dp, height = 28.dp),
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            tint = colors.lavenderAccent,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = message,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f),
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = "Dismiss note", modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun ExpressiveEmptyState(
    title: String,
    subtitle: String,
    mascotEnabled: Boolean = true,
    reducedMotion: Boolean = false,
    expression: MascotExpression = MascotExpression.CURIOUS,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = AsymmetricCardShape,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, LocalLedgerColors.current.inkLine),
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (mascotEnabled) {
                ShadowCreatureMascot(
                    expression = expression,
                    displayMode = MascotDisplayMode.PEEKING,
                    reducedMotion = reducedMotion,
                    modifier = Modifier.size(width = 140.dp, height = 96.dp),
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            if (actionLabel != null && onAction != null) {
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = onAction,
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Text(actionLabel)
                }
            }
        }
    }
}

@Composable
fun PinLockScreen(
    discreetMode: Boolean,
    hasPin: Boolean,
    biometricEnabled: Boolean,
    errorText: String?,
    onSubmitPin: (String) -> Unit,
    onRequestBiometric: () -> Unit,
) {
    var entered by remember { mutableStateOf("") }
    val colors = LocalLedgerColors.current

    EditorialBackdrop {
        Box(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            contentAlignment = Alignment.Center,
        ) {
            GlassPanel(
                shape = AsymmetricCardShape,
                strong = true,
                modifier = Modifier.widthIn(max = 380.dp),
            ) {
                Column(
                    modifier = Modifier.padding(26.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    ShadowCreatureMascot(
                        expression = if (!errorText.isNullOrBlank()) MascotExpression.UNIMPRESSED else MascotExpression.CURIOUS,
                        displayMode = MascotDisplayMode.EYES_ONLY,
                        modifier = Modifier.size(width = 88.dp, height = 42.dp),
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = if (discreetMode) "Focus Ledger" else "Gooner Ledger",
                        style = MaterialTheme.typography.headlineMedium,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (hasPin) "Enter your 4-digit PIN or unlock with biometrics" else "Unlock with biometrics",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(modifier = Modifier.height(20.dp))

                    if (biometricEnabled) {
                        Button(
                            onClick = onRequestBiometric,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth().testTag("biometric_unlock_button"),
                        ) {
                            Icon(Icons.Filled.Fingerprint, contentDescription = null, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Unlock with Biometrics")
                        }
                        Spacer(modifier = Modifier.height(18.dp))
                    }

                    if (hasPin) {
                        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                            repeat(4) { idx ->
                                val filled = idx < entered.length
                                Box(
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (filled) colors.coralAccent
                                            else MaterialTheme.colorScheme.surfaceContainerHighest
                                        )
                                )
                            }
                        }

                        if (!errorText.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = errorText,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error,
                            )
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        val rows = listOf(
                            listOf("1", "2", "3"),
                            listOf("4", "5", "6"),
                            listOf("7", "8", "9"),
                            listOf("CLR", "0", "DEL"),
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            rows.forEach { row ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceEvenly,
                                ) {
                                    row.forEach { key ->
                                        Surface(
                                            shape = RoundedCornerShape(20.dp),
                                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                            modifier = Modifier
                                                .size(64.dp)
                                                .clip(RoundedCornerShape(20.dp))
                                                .clickable {
                                                    when (key) {
                                                        "CLR" -> entered = ""
                                                        "DEL" -> if (entered.isNotEmpty()) entered = entered.dropLast(1)
                                                        else -> {
                                                            if (entered.length < 4) {
                                                                entered += key
                                                                if (entered.length == 4) {
                                                                    val attempt = entered
                                                                    entered = ""
                                                                    onSubmitPin(attempt)
                                                                }
                                                            }
                                                        }
                                                    }
                                                },
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                if (key == "DEL") {
                                                    Icon(
                                                        imageVector = Icons.AutoMirrored.Filled.Backspace,
                                                        contentDescription = "Backspace",
                                                        modifier = Modifier.size(20.dp),
                                                    )
                                                } else {
                                                    Text(
                                                        text = key,
                                                        style = if (key == "CLR") MaterialTheme.typography.labelMedium else MaterialTheme.typography.titleLarge,
                                                        fontWeight = FontWeight.SemiBold,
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
    }
}
