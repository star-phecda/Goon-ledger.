package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.model.AchievementCatalog
import com.example.data.model.RoastIntensity
import com.example.domain.DateUtils
import com.example.ui.LedgerUiState
import com.example.ui.components.EditorialSectionHeader
import com.example.ui.components.GlassPanel
import com.example.ui.theme.LocalLedgerColors
import com.example.ui.theme.ThemePreference

@Composable
fun VaultScreen(
    state: LedgerUiState,
    onSetRoastIntensity: (RoastIntensity) -> Unit,
    onSetTheme: (ThemePreference) -> Unit,
    onSetSurprises: (Boolean) -> Unit,
    onSetReducedMotion: (Boolean) -> Unit,
    onSetDiscreetMode: (Boolean) -> Unit,
    onUpdatePin: (String?) -> Unit,
    onLockNow: () -> Unit,
    onExportJson: () -> Unit,
    onImportJson: () -> Unit,
    onClearAllData: () -> Unit,
) {
    var showPinDialog by remember { mutableStateOf(false) }
    var showEraseDialog by remember { mutableStateOf(false) }
    val ledgerColors = LocalLedgerColors.current
    val unlockedMap = remember(state.unlockedAchievements) {
        state.unlockedAchievements.associateBy { it.achievementKey }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        item {
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Column(modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth()) {
                    Text(
                        text = "VAULT // PREFERENCES",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Personality & Privacy",
                        style = MaterialTheme.typography.displaySmall,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "100% local Room storage. Zero servers, zero accounts, zero telemetry.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        // Personality Intensity
        item {
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Column(
                    modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    EditorialSectionHeader(
                        index = "01",
                        title = "Roast Intensity",
                        subtitle = "Tune how the Ledger Keeper talks to you",
                    )

                    RoastIntensity.entries.forEach { tier ->
                        val selected = state.settings.roastIntensity == tier
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(
                                1.dp,
                                if (selected) MaterialTheme.colorScheme.primary else ledgerColors.inkLine,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("roast_tier_${tier.name.lowercase()}")
                                .clip(RoundedCornerShape(20.dp))
                                .clickable { onSetRoastIntensity(tier) },
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(tier.label, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        tier.subtitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                if (selected) {
                                    Text("ACTIVE", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }
                    }

                    SettingSwitchRow(
                        title = "Occasional Surprise Messages",
                        subtitle = "Playful section commentary & easter eggs",
                        checked = state.settings.surprisesEnabled,
                        onCheckedChange = onSetSurprises,
                    )
                }
            }
        }

        // Theme & Motion
        item {
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Column(
                    modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    EditorialSectionHeader(
                        index = "02",
                        title = "Theme & Motion",
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(
                            ThemePreference.SYSTEM to "System",
                            ThemePreference.LIGHT to "Paper Light",
                            ThemePreference.DARK to "Obsidian Dark",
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
                        subtitle = "Disable parallax & simplify animations",
                        checked = state.settings.reducedMotion,
                        onCheckedChange = onSetReducedMotion,
                    )
                }
            }
        }

        // Privacy, Discreet Mode & PIN
        item {
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Column(
                    modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    EditorialSectionHeader(
                        index = "03",
                        title = "Privacy Shield",
                    )

                    SettingSwitchRow(
                        title = "Discreet Mode",
                        subtitle = "Masks explicit titles & hides private notes until tapped",
                        checked = state.settings.discreetMode,
                        onCheckedChange = onSetDiscreetMode,
                    )

                    GlassPanel(shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.Lock, contentDescription = null, modifier = Modifier.size(20.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text("4-Digit PIN Lock", style = MaterialTheme.typography.titleMedium)
                                        Text(
                                            if (state.settings.hasPinEnabled) "Active on app launch" else "Disabled",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                                OutlinedButton(
                                    onClick = { showPinDialog = true },
                                    modifier = Modifier.testTag("configure_pin_button"),
                                    shape = RoundedCornerShape(50),
                                ) {
                                    Text(if (state.settings.hasPinEnabled) "Change" else "Set PIN")
                                }
                            }

                            if (state.settings.hasPinEnabled) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(
                                        onClick = onLockNow,
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(50),
                                    ) {
                                        Text("Lock Now")
                                    }
                                    TextButton(
                                        onClick = { onUpdatePin(null) },
                                        modifier = Modifier.weight(1f),
                                    ) {
                                        Text("Remove PIN", color = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // JSON Export / Import & Erase
        item {
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Column(
                    modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    EditorialSectionHeader(
                        index = "04",
                        title = "Local Backup",
                        subtitle = "Portable JSON export & restore via Android Storage Access Framework",
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = onExportJson,
                            modifier = Modifier.weight(1f).testTag("export_json_button"),
                            shape = RoundedCornerShape(50),
                        ) {
                            Icon(Icons.Filled.Upload, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Export JSON")
                        }
                        OutlinedButton(
                            onClick = onImportJson,
                            modifier = Modifier.weight(1f).testTag("import_json_button"),
                            shape = RoundedCornerShape(50),
                        ) {
                            Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Import JSON")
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

        // Full Achievements Ledger
        item {
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                EditorialSectionHeader(
                    index = "05",
                    title = "Achievements Archive",
                    subtitle = "${unlockedMap.size} / ${AchievementCatalog.all.size} unlocked",
                    modifier = Modifier.widthIn(max = 640.dp),
                )
            }
        }

        items(AchievementCatalog.all, key = { it.key }) { spec ->
            val unlock = unlockedMap[spec.key]
            val earned = unlock != null
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = if (earned) ledgerColors.sageContainer.copy(alpha = 0.6f) else MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, ledgerColors.inkLine),
                    modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.EmojiEvents,
                            contentDescription = null,
                            tint = if (earned) ledgerColors.sageAccent else MaterialTheme.colorScheme.outline,
                            modifier = Modifier.size(26.dp),
                        )
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (state.settings.discreetMode) spec.discreetTitle else spec.title,
                                style = MaterialTheme.typography.titleMedium,
                            )
                            Text(
                                text = if (earned && !state.settings.discreetMode) spec.flavorText else spec.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            if (unlock != null) {
                                Text(
                                    text = "Earned ${DateUtils.dateTimeLabel(unlock.unlockedAtMillis)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ledgerColors.sageAccent,
                                )
                            }
                        }
                    }
                }
            }
        }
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
            text = { Text("This permanently deletes all local activities, urges, check-ins, goals, and achievements unless you exported a JSON backup.") },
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
private fun SettingSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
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
