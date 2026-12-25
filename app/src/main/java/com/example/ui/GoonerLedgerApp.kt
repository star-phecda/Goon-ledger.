package com.example.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.local.ActivityEntity
import com.example.data.local.UrgeEntity
import com.example.ui.components.AppDestination
import com.example.ui.components.BadgeUnlockDialog
import com.example.ui.components.EditorialBackdrop
import com.example.ui.components.FloatingGlassNavBar
import com.example.ui.components.PinLockScreen
import com.example.ui.components.ReactionDialog
import com.example.ui.screens.ActivityLoggerSheet
import com.example.ui.screens.AnalyticsStudioScreen
import com.example.ui.screens.DailyCheckInSheet
import com.example.ui.screens.HubScreen
import com.example.ui.screens.LedgerHistoryScreen
import com.example.ui.screens.LedgerTab
import com.example.ui.screens.UrgeLoggerSheet
import com.example.ui.screens.UrgeShieldDialog
import com.example.ui.screens.VaultScreen
import com.example.ui.theme.GoonerLedgerTheme
import com.example.ui.theme.ThemePreference
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun GoonerLedgerApp(viewModel: LedgerViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        viewModel.snackbarEvents.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json"),
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val json = viewModel.exportBackupJson()
                val ok = withContext(Dispatchers.IO) {
                    runCatching {
                        context.contentResolver.openOutputStream(uri)?.use { stream ->
                            stream.write(json.toByteArray(Charsets.UTF_8))
                        }
                    }.isSuccess
                }
                snackbarHostState.showSnackbar(if (ok) "Backup exported safely" else "Failed to write backup")
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val text = withContext(Dispatchers.IO) {
                    runCatching {
                        context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                    }.getOrNull()
                }
                if (text != null) {
                    viewModel.importBackupJson(text)
                } else {
                    snackbarHostState.showSnackbar("Could not read selected backup file")
                }
            }
        }
    }

    GoonerLedgerTheme(themePreference = state.settings.themePreference) {
        if (!state.isUnlocked) {
            PinLockScreen(
                discreetMode = state.settings.discreetMode,
                errorText = state.pinError,
                onSubmitPin = viewModel::submitPinAttempt,
            )
            return@GoonerLedgerTheme
        }

        val navController = rememberNavController()
        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = navBackStackEntry?.destination?.route ?: AppDestination.HUB.route

        var showCheckInSheet by remember { mutableStateOf(false) }
        var showUrgeShield by remember { mutableStateOf(false) }
        var editingActivity by remember { mutableStateOf<ActivityEntity?>(null) }
        var showActivitySheet by remember { mutableStateOf(false) }
        var editingUrge by remember { mutableStateOf<UrgeEntity?>(null) }
        var showUrgeSheet by remember { mutableStateOf(false) }
        var requestedLedgerTab by remember { mutableStateOf(LedgerTab.HISTORY) }

        fun navigateTo(dest: AppDestination) {
            navController.navigate(dest.route) {
                popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }

        EditorialBackdrop {
            Scaffold(
                containerColor = androidx.compose.ui.graphics.Color.Transparent,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                snackbarHost = {
                    SnackbarHost(
                        hostState = snackbarHostState,
                        modifier = Modifier.padding(bottom = 92.dp),
                    )
                },
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                ) {
                    NavHost(
                        navController = navController,
                        startDestination = AppDestination.HUB.route,
                        modifier = Modifier
                            .fillMaxSize()
                            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)),
                    ) {
                        composable(AppDestination.HUB.route) {
                            HubScreen(
                                state = state,
                                onOpenCheckIn = { showCheckInSheet = true },
                                onOpenUrgeShield = { showUrgeShield = true },
                                onOpenLogActivity = {
                                    editingActivity = null
                                    showActivitySheet = true
                                },
                                onOpenLogUrge = {
                                    editingUrge = null
                                    showUrgeSheet = true
                                },
                                onRoastMe = viewModel::triggerRoastMe,
                                onToggleDiscreet = {
                                    viewModel.setDiscreetMode(!state.settings.discreetMode)
                                },
                                onCycleTheme = {
                                    val next = when (state.settings.themePreference) {
                                        ThemePreference.SYSTEM -> ThemePreference.DARK
                                        ThemePreference.DARK -> ThemePreference.LIGHT
                                        ThemePreference.LIGHT -> ThemePreference.SYSTEM
                                    }
                                    viewModel.setThemePreference(next)
                                },
                                onNavigateToGoals = {
                                    requestedLedgerTab = LedgerTab.GOALS
                                    navigateTo(AppDestination.LEDGER)
                                },
                                onEasterEggTapped = {
                                    scope.launch {
                                        snackbarHostState.showSnackbar("Secret stamp found: The Ledger Keeper salutes your curiosity.")
                                    }
                                },
                            )
                        }

                        composable(AppDestination.STUDIO.route) {
                            AnalyticsStudioScreen(
                                state = state,
                                onAppear = { viewModel.triggerSectionSurprise("analytics") },
                                onDismissSurprise = viewModel::dismissSurprise,
                                onOpenCheckIn = { showCheckInSheet = true },
                            )
                        }

                        composable(AppDestination.LEDGER.route) {
                            LedgerHistoryScreen(
                                state = state,
                                initialTab = requestedLedgerTab,
                                onAppearSection = { section -> viewModel.triggerSectionSurprise(section) },
                                onDismissSurprise = viewModel::dismissSurprise,
                                onEditActivity = { act ->
                                    editingActivity = act
                                    showActivitySheet = true
                                },
                                onDeleteActivity = viewModel::deleteActivity,
                                onEditUrge = { urge ->
                                    editingUrge = urge
                                    showUrgeSheet = true
                                },
                                onDeleteUrge = viewModel::deleteUrge,
                                onDeleteCheckIn = viewModel::deleteCheckIn,
                                onSaveGoal = viewModel::saveGoal,
                                onToggleGoal = viewModel::toggleGoalActive,
                                onDeleteGoal = viewModel::deleteGoal,
                                onOpenLogActivity = {
                                    editingActivity = null
                                    showActivitySheet = true
                                },
                            )
                        }

                        composable(AppDestination.VAULT.route) {
                            VaultScreen(
                                state = state,
                                onSetRoastIntensity = viewModel::setRoastIntensity,
                                onSetTheme = viewModel::setThemePreference,
                                onSetSurprises = viewModel::setSurprisesEnabled,
                                onSetReducedMotion = viewModel::setReducedMotion,
                                onSetDiscreetMode = viewModel::setDiscreetMode,
                                onUpdatePin = viewModel::updatePin,
                                onLockNow = viewModel::lockNow,
                                onExportJson = { exportLauncher.launch("gooner_ledger_backup.json") },
                                onImportJson = { importLauncher.launch(arrayOf("application/json", "text/plain", "*/*")) },
                                onClearAllData = viewModel::clearAllData,
                            )
                        }
                    }

                    FloatingGlassNavBar(
                        currentRoute = currentRoute,
                        onSelect = { dest ->
                            if (dest == AppDestination.LEDGER) {
                                requestedLedgerTab = LedgerTab.HISTORY
                            }
                            navigateTo(dest)
                        },
                        modifier = Modifier.align(Alignment.BottomCenter),
                    )
                }
            }

            if (showCheckInSheet) {
                DailyCheckInSheet(
                    discreetMode = state.settings.discreetMode,
                    onDismiss = { showCheckInSheet = false },
                    onSubmit = { mood, intensity, triggers, acted, note ->
                        viewModel.submitDailyCheckIn(mood, intensity, triggers, acted, note)
                        showCheckInSheet = false
                    },
                )
            }

            if (showUrgeShield) {
                UrgeShieldDialog(
                    reducedMotion = state.settings.reducedMotion,
                    onDismiss = { showUrgeShield = false },
                    onCompleteRedirect = viewModel::completeUrgeShieldRedirect,
                )
            }

            if (showActivitySheet) {
                ActivityLoggerSheet(
                    existing = editingActivity,
                    discreetMode = state.settings.discreetMode,
                    onDismiss = { showActivitySheet = false },
                    onSave = { id, ts, cat, dur, trig, notes ->
                        viewModel.saveActivity(id, ts, cat, dur, trig, notes)
                    },
                )
            }

            if (showUrgeSheet) {
                UrgeLoggerSheet(
                    existing = editingUrge,
                    onDismiss = { showUrgeSheet = false },
                    onSave = { id, ts, intensity, trig, resisted, notes ->
                        viewModel.saveUrge(id, ts, intensity, trig, resisted, notes)
                    },
                )
            }

            state.activeReactionDialog?.let { reaction ->
                ReactionDialog(
                    message = reaction,
                    onDismiss = viewModel::dismissReactionDialog,
                )
            }

            state.newlyUnlockedBadge?.let { badge ->
                BadgeUnlockDialog(
                    badge = badge,
                    discreetMode = state.settings.discreetMode,
                    onDismiss = viewModel::dismissBadgeDialog,
                )
            }
        }
    }
}
