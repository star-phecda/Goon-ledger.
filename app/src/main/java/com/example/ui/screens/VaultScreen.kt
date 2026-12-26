package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Flare
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material3.AlertDialog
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
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.local.ReminderConfigEntity
import com.example.data.model.AchievementCatalog
import com.example.data.model.CommentaryFrequency
import com.example.data.model.RoastIntensity
import com.example.domain.AchievementEvaluator
import com.example.domain.DateUtils
import com.example.ui.LedgerUiState
import com.example.ui.components.AltAsymmetricShape
import com.example.ui.components.AsymmetricCardShape
import com.example.ui.components.EditorialSectionHeader
import com.example.ui.components.GlassPanel
import com.example.ui.components.MascotDisplayMode
import com.example.ui.components.MascotExpression
import com.example.ui.components.ShadowCreatureMascot
import com.example.ui.theme.LocalLedgerColors
import com.example.ui.theme.ThemePreference
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VaultScreen(
    state: LedgerUiState,
    onOpenRoastMe: () -> Unit,
    onNavigateToGoals: () -> Unit,
    onSetMascotEnabled: (Boolean) -> Unit,
    onSetRoastIntensity: (RoastIntensity) -> Unit,
    onSetCommentaryFrequency: (CommentaryFrequency) -> Unit,
    onSetSurprises: (Boolean) -> Unit,
    onSetTheme: (ThemePreference) -> Unit,
    onSetReducedMotion: (Boolean) -> Unit,
    onSetUrgeScaleMax: (Int) -> Unit,
    onUpdateReminderConfig: (ReminderConfigEntity) -> Unit,
    onSetDiscreetMode: (Boolean) -> Unit,
    onSetBiometricEnabled: (Boolean) -> Unit,
    onUpdatePin: (String?) -> Unit,
    onLockNow: () -> Unit,
    onExportJson: (passphrase: String?) -> Unit,
    onImportJson: () -> Unit,
    onClearAllData: () -> Unit,
) {
    val context = LocalContext.current
    val colors = LocalLedgerColors.current
    var showPinDialog by remember { mutableStateOf(false) }
    var showEraseDialog by remember { mutableStateOf(false) }
    var showExportDialog by remember { mutableStateOf(false) }
    var notificationPermissionDenied by remember { mutableStateOf(false) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            notificationPermissionDenied = false
            onUpdateReminderConfig(state.reminderConfig.copy(enabled = true))
        } else {
            notificationPermissionDenied = true
            onUpdateReminderConfig(state.reminderConfig.copy(enabled = false))
        }
    }

    val unlockedMap = remember(state.unlockedAchievements) {
        state.unlockedAchievements.associateBy { it.achievementKey }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 114.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        // Header + Quick shortcuts
        item {
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Column(modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth()) {
                    Text(
                        text = "MORE // CONTROLS & ARCHIVE",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.skyAccent,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Preferences & Vault",
                        style = MaterialTheme.typography.displaySmall,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "A little chaos. A little discipline. Everything stays on this device.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        Surface(
                            shape = AsymmetricCardShape,
                            color = colors.plumSurface,
                            border = BorderStroke(1.dp, colors.lavenderAccent.copy(alpha = 0.55f)),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("more_roast_me_button")
                                .clip(AsymmetricCardShape)
                                .clickable(onClick = onOpenRoastMe),
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(Icons.Filled.Flare, contentDescription = null, tint = colors.amberAccent, modifier = Modifier.size(20.dp))
                                Column {
                                    Text("Roast Me", style = MaterialTheme.typography.titleMedium)
                                    Text("Full stage", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                        Surface(
                            shape = AltAsymmetricShape,
                            color = colors.limeContainer.copy(alpha = 0.6f),
                            border = BorderStroke(1.dp, colors.limeAccent.copy(alpha = 0.55f)),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("more_goals_button")
                                .clip(AltAsymmetricShape)
                                .clickable(onClick = onNavigateToGoals),
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(Icons.Filled.Flag, contentDescription = null, tint = colors.limeAccent, modifier = Modifier.size(20.dp))
                                Column {
                                    Text("Goals", style = MaterialTheme.typography.titleMedium)
                                    Text("${state.goals.count { it.isActive }} active", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }
        }

        // 01 // Mascot & Humour
        item {
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Column(
                    modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    EditorialSectionHeader(
                        index = "01",
                        title = "Companion & Humour",
                        accentColor = colors.amberAccent,
                        subtitle = "Tune appearances and commentary separately",
                    )

                    GlassPanel(shape = AsymmetricCardShape, modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                if (state.settings.mascotEnabled) {
                                    ShadowCreatureMascot(
                                        expression = MascotExpression.SMUG,
                                        displayMode = MascotDisplayMode.PEEKING,
                                        reducedMotion = state.settings.reducedMotion,
                                        modifier = Modifier.size(width = 64.dp, height = 46.dp),
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                }
                                Column {
                                    Text("Companion Appearances", style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        "Show the silent shadow creature across screens",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                            Switch(
                                checked = state.settings.mascotEnabled,
                                onCheckedChange = onSetMascotEnabled,
                                modifier = Modifier.testTag("toggle_mascot_enabled"),
                            )
                        }
                    }

                    RoastIntensity.entries.forEach { tier ->
                        val selected = state.settings.roastIntensity == tier
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = if (selected) colors.coralContainer else MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(1.dp, if (selected) colors.coralAccent else colors.inkLine),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("roast_tier_${tier.name.lowercase()}")
                                .clip(RoundedCornerShape(18.dp))
                                .clickable { onSetRoastIntensity(tier) },
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(tier.label, style = MaterialTheme.typography.titleMedium)
                                    Text(tier.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                if (selected) {
                                    Text("ACTIVE", style = MaterialTheme.typography.labelSmall, color = colors.coralAccent)
                                }
                            }
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Commentary frequency", style = MaterialTheme.typography.labelLarge)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            CommentaryFrequency.entries.forEach { freq ->
                                FilterChip(
                                    selected = state.settings.commentaryFrequency == freq,
                                    onClick = { onSetCommentaryFrequency(freq) },
                                    label = { Text(freq.label) },
                                )
                            }
                        }
                    }

                    SettingSwitchRow(
                        title = "Occasional Surprise Messages",
                        subtitle = "Quiet ambient remarks when browsing sections",
                        checked = state.settings.surprisesEnabled,
                        onCheckedChange = onSetSurprises,
                    )
                }
            }
        }

        // 02 // Appearance & Scale
        item {
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Column(
                    modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    EditorialSectionHeader(
                        index = "02",
                        title = "Appearance & Scale",
                        accentColor = colors.lavenderAccent,
                    )

                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(
                            ThemePreference.DARK to "Ink Dark",
                            ThemePreference.LIGHT to "Warm Cream",
                            ThemePreference.SYSTEM to "System",
                        ).forEach { (pref, label) ->
                            FilterChip(
                                selected = state.settings.themePreference == pref,
                                onClick = { onSetTheme(pref) },
                                label = { Text(label) },
                            )
                        }
                    }

                    SettingSwitchRow(
                        title = "Reduced Motion",
                        subtitle = "Softens mascot idling and screen animations",
                        checked = state.settings.reducedMotion,
                        onCheckedChange = onSetReducedMotion,
                    )

                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(1.dp, colors.inkLine),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Urge Intensity Scale", style = MaterialTheme.typography.titleMedium)
                                Text("Choose 1–5 or 1–10 sliders", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(5, 10).forEach { max ->
                                    FilterChip(
                                        selected = state.settings.urgeScaleMax == max,
                                        onClick = { onSetUrgeScaleMax(max) },
                                        label = { Text("1–$max") },
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 03 // Local Reminders
        item {
            val reminder = state.reminderConfig
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Column(
                    modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    EditorialSectionHeader(
                        index = "03",
                        title = "Local Reminders",
                        accentColor = colors.limeAccent,
                        subtitle = "Scheduled privately via WorkManager with quiet hours",
                    )

                    GlassPanel(shape = AltAsymmetricShape, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    Icon(Icons.Filled.Notifications, contentDescription = null, tint = colors.limeAccent, modifier = Modifier.size(20.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text("Gentle Check-In Nudges", style = MaterialTheme.typography.titleMedium)
                                        Text(
                                            if (reminder.enabled) "Every ${reminder.frequencyDays} day(s) at ${formatTime(reminder.hour, reminder.minute)}" else "Off",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                                Switch(
                                    checked = reminder.enabled,
                                    onCheckedChange = { enable ->
                                        if (enable && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                            val granted = ContextCompat.checkSelfPermission(
                                                context,
                                                Manifest.permission.POST_NOTIFICATIONS,
                                            ) == PackageManager.PERMISSION_GRANTED
                                            if (granted) {
                                                notificationPermissionDenied = false
                                                onUpdateReminderConfig(reminder.copy(enabled = true))
                                            } else {
                                                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                            }
                                        } else {
                                            onUpdateReminderConfig(reminder.copy(enabled = enable))
                                        }
                                    },
                                    modifier = Modifier.testTag("toggle_reminders"),
                                )
                            }

                            if (notificationPermissionDenied) {
                                Text(
                                    text = "Notification permission was denied. Enable it in system settings if you want reminders.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.coralAccent,
                                )
                            }

                            if (reminder.enabled) {
                                StepperControlRow(
                                    label = "Reminder Time",
                                    valueText = formatTime(reminder.hour, reminder.minute),
                                    onMinus = {
                                        val nextHour = (reminder.hour + 23) % 24
                                        onUpdateReminderConfig(reminder.copy(hour = nextHour))
                                    },
                                    onPlus = {
                                        val nextHour = (reminder.hour + 1) % 24
                                        onUpdateReminderConfig(reminder.copy(hour = nextHour))
                                    },
                                )
                                StepperControlRow(
                                    label = "Frequency",
                                    valueText = "Every ${reminder.frequencyDays}d",
                                    onMinus = {
                                        if (reminder.frequencyDays > 1) {
                                            onUpdateReminderConfig(reminder.copy(frequencyDays = reminder.frequencyDays - 1))
                                        }
                                    },
                                    onPlus = {
                                        if (reminder.frequencyDays < 7) {
                                            onUpdateReminderConfig(reminder.copy(frequencyDays = reminder.frequencyDays + 1))
                                        }
                                    },
                                )
                                StepperControlRow(
                                    label = "Quiet Hours",
                                    valueText = "${formatHour(reminder.quietStartHour)}–${formatHour(reminder.quietEndHour)}",
                                    onMinus = {
                                        onUpdateReminderConfig(reminder.copy(quietStartHour = (reminder.quietStartHour + 23) % 24))
                                    },
                                    onPlus = {
                                        onUpdateReminderConfig(reminder.copy(quietStartHour = (reminder.quietStartHour + 1) % 24))
                                    },
                                )
                            }
                        }
                    }
                }
            }
        }

        // 04 // Privacy & App Lock
        item {
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Column(
                    modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    EditorialSectionHeader(
                        index = "04",
                        title = "Privacy & App Lock",
                        accentColor = colors.coralAccent,
                    )

                    SettingSwitchRow(
                        title = "Discreet Mode",
                        subtitle = "Masks explicit titles & hides private notes until tapped",
                        checked = state.settings.discreetMode,
                        onCheckedChange = onSetDiscreetMode,
                    )

                    GlassPanel(shape = AsymmetricCardShape, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    Icon(Icons.Filled.Fingerprint, contentDescription = null, modifier = Modifier.size(20.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text("Biometric Unlock", style = MaterialTheme.typography.titleMedium)
                                        Text("Use device fingerprint or face unlock", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                                Switch(
                                    checked = state.settings.biometricEnabled,
                                    onCheckedChange = onSetBiometricEnabled,
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    Icon(Icons.Filled.Lock, contentDescription = null, modifier = Modifier.size(20.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text("4-Digit PIN Lock", style = MaterialTheme.typography.titleMedium)
                                        Text(
                                            if (state.settings.hasPinEnabled) "Salted PBKDF2-SHA256 hash stored locally" else "Disabled",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                                OutlinedButton(
                                    onClick = { showPinDialog = true },
                                    modifier = Modifier.testTag("configure_pin_button"),
                                    shape = RoundedCornerShape(14.dp),
                                ) {
                                    Text(if (state.settings.hasPinEnabled) "Change" else "Set PIN")
                                }
                            }

                            if (state.settings.hasPinEnabled || state.settings.biometricEnabled) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(
                                        onClick = onLockNow,
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(14.dp),
                                    ) {
                                        Text("Lock Now")
                                    }
                                    if (state.settings.hasPinEnabled) {
                                        TextButton(
                                            onClick = { onUpdatePin(null) },
                                            modifier = Modifier.weight(1f),
                                        ) {
                                            Text("Remove PIN", color = colors.coralAccent)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 05 // Local Backup & Erase
        item {
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Column(
                    modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    EditorialSectionHeader(
                        index = "05",
                        title = "Backup & Reset",
                        accentColor = colors.skyAccent,
                        subtitle = "Optional AES-256-GCM passphrase encryption via SAF",
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = { showExportDialog = true },
                            modifier = Modifier.weight(1f).testTag("export_json_button"),
                            shape = RoundedCornerShape(14.dp),
                        ) {
                            Icon(Icons.Filled.Upload, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Export")
                        }
                        OutlinedButton(
                            onClick = onImportJson,
                            modifier = Modifier.weight(1f).testTag("import_json_button"),
                            shape = RoundedCornerShape(14.dp),
                        ) {
                            Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Import")
                        }
                    }

                    TextButton(
                        onClick = { showEraseDialog = true },
                        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                    ) {
                        Icon(Icons.Filled.DeleteForever, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Erase All Local Records")
                    }
                }
            }
        }

        // 06 // Achievements with live progress bars for locked badges
        item {
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                EditorialSectionHeader(
                    index = "06",
                    title = "Achievements Archive",
                    accentColor = colors.amberAccent,
                    subtitle = "${unlockedMap.size} / ${AchievementCatalog.all.size} unlocked",
                    modifier = Modifier.widthIn(max = 640.dp),
                )
            }
        }

        items(AchievementCatalog.all, key = { it.key }) { spec ->
            val unlock = unlockedMap[spec.key]
            val earned = unlock != null
            val currentProgress = AchievementEvaluator.computeCurrentProgress(
                key = spec.key,
                stats = state.stats,
                activities = state.activities,
                urges = state.urges,
                offlineRedirectsCount = state.settings.offlineRedirectsCount,
            )
            val fraction = (currentProgress.toFloat() / spec.targetProgress.coerceAtLeast(1)).coerceIn(0f, 1f)

            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = if (earned) colors.amberContainer.copy(alpha = 0.55f) else MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, if (earned) colors.amberAccent.copy(alpha = 0.6f) else colors.inkLine),
                    modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.EmojiEvents,
                            contentDescription = null,
                            tint = if (earned) colors.amberAccent else MaterialTheme.colorScheme.outline,
                            modifier = Modifier.size(26.dp),
                        )
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = if (state.settings.discreetMode) spec.discreetTitle else spec.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Text(
                                    text = if (earned) "#${spec.badgeCode}" else "$currentProgress/${spec.targetProgress}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (earned) colors.amberAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Text(
                                text = if (earned && !state.settings.discreetMode) spec.flavorText else spec.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            if (earned && unlock != null) {
                                Text(
                                    text = "Earned ${DateUtils.dateTimeLabel(unlock.unlockedAtMillis)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.amberAccent,
                                )
                            } else {
                                LinearProgressIndicator(
                                    progress = { fraction },
                                    modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(4.dp)),
                                    color = colors.lavenderAccent,
                                    trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                                )
                            }
                        }
                    }
                }
            }
        }

        // 07 // Privacy & About
        item {
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                GlassPanel(
                    shape = AsymmetricCardShape,
                    modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Filled.Security, contentDescription = null, tint = colors.limeAccent, modifier = Modifier.size(20.dp))
                            Text("Privacy & About", style = MaterialTheme.typography.titleMedium)
                        }
                        Text(
                            text = "Gooner Ledger stores everything exclusively inside local device storage with system cloud backups disabled. No accounts, no servers, no ads, no analytics SDKs, and zero voice/audio collection.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = "Gooner Ledger · A little chaos. A little discipline.",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.amberAccent,
                        )
                    }
                }
            }
        }
    }

    if (showExportDialog) {
        var useEncryption by remember { mutableStateOf(true) }
        var passphrase by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showExportDialog = false },
            title = { Text("Export Local Backup") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = useEncryption,
                            onClick = { useEncryption = true },
                            label = { Text("Encrypted (AES-256)") },
                        )
                        FilterChip(
                            selected = !useEncryption,
                            onClick = { useEncryption = false },
                            label = { Text("Plain JSON") },
                        )
                    }
                    if (useEncryption) {
                        OutlinedTextField(
                            value = passphrase,
                            onValueChange = { passphrase = it },
                            label = { Text("Backup passphrase (min 6 chars)") },
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Text(
                            text = "Keep this passphrase safe—it cannot be recovered if lost.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    } else {
                        Text(
                            text = "Exports readable JSON without encryption. Store it securely.",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.coralAccent,
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    enabled = !useEncryption || passphrase.length >= 6,
                    onClick = {
                        val chosen = if (useEncryption) passphrase else null
                        showExportDialog = false
                        onExportJson(chosen)
                    },
                ) {
                    Text("Choose File")
                }
            },
            dismissButton = {
                TextButton(onClick = { showExportDialog = false }) { Text("Cancel") }
            },
        )
    }

    if (showPinDialog) {
        var pinInput by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showPinDialog = false },
            title = { Text("Set 4-Digit PIN") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Protects your local ledger whenever the app opens.")
                    OutlinedTextField(
                        value = pinInput,
                        onValueChange = { if (it.length <= 4 && it.all { ch -> ch.isDigit() }) pinInput = it },
                        label = { Text("4 digits") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    )
                }
            },
            confirmButton = {
                Button(
                    enabled = pinInput.length == 4,
                    onClick = {
                        onUpdatePin(pinInput)
                        showPinDialog = false
                    },
                ) {
                    Text("Save PIN")
                }
            },
            dismissButton = {
                TextButton(onClick = { showPinDialog = false }) { Text("Cancel") }
            },
        )
    }

    if (showEraseDialog) {
        AlertDialog(
            onDismissRequest = { showEraseDialog = false },
            title = { Text("Erase all records?") },
            text = { Text("This permanently deletes all local activities, urges, check-ins, goals, and achievements unless you exported a backup.") },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    onClick = {
                        onClearAllData()
                        showEraseDialog = false
                    },
                ) {
                    Text("Erase Everything")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEraseDialog = false }) { Text("Cancel") }
            },
        )
    }
}

@Composable
private fun StepperControlRow(
    label: String,
    valueText: String,
    onMinus: () -> Unit,
    onPlus: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onMinus) {
                Icon(Icons.Filled.Remove, contentDescription = "Decrease $label")
            }
            Text(valueText, style = MaterialTheme.typography.labelLarge)
            IconButton(onClick = onPlus) {
                Icon(Icons.Filled.Add, contentDescription = "Increase $label")
            }
        }
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, LocalLedgerColors.current.inkLine),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Switch(checked = checked, onCheckedChange = onCheckedChange)
        }
    }
}

private fun formatTime(hour: Int, minute: Int): String =
    String.format(Locale.US, "%02d:%02d", hour.coerceIn(0, 23), minute.coerceIn(0, 59))

private fun formatHour(hour: Int): String =
    String.format(Locale.US, "%02d:00", hour.coerceIn(0, 23))
