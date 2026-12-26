package com.example.ui

import android.content.Context
import android.content.ContextWrapper
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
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
import com.example.ui.components.RoastMeStageDialog
import com.example.ui.screens.ActivityLoggerSheet
import com.example.ui.screens.AnalyticsStudioScreen
import com.example.ui.screens.DailyCheckInSheet
import com.example.ui.screens.HubScreen
import com.example.ui.screens.LedgerHistoryScreen
import com.example.ui.screens.LedgerTab
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.ShieldScreen
import com.example.ui.screens.UrgeLoggerSheet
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

    var pendingExportPassphrase by remember { mutableStateOf<String?>(null) }
    var pendingEncryptedImportJson by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        viewModel.snackbarEvents.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json"),
    ) { uri ->
        val passphrase = pendingExportPassphrase
        pendingExportPassphrase = null
        if (uri != null) {
            scope.launch {
                val jsonResult = viewModel.exportBackupJson(passphrase)
                val ok = jsonResult.mapCatching { json ->
                    withContext(Dispatchers.IO) {
                        context.contentResolver.openOutputStream(uri)?.use { stream ->
                            stream.write(json.toByteArray(Charsets.UTF_8))
                        } ?: error("Cannot open destination")
                    }
                }.isSuccess
                val message = when {
                    !ok -> "Failed to export backup"
                    !passphrase.isNullOrBlank() -> "Encrypted backup exported"
                    else -> "Backup exported safely"
                }
                snackbarHostState.showSnackbar(message)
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
                when {
                    text == null -> snackbarHostState.showSnackbar("Could not read selected backup file")
                    viewModel.isEncryptedBackup(text) -> pendingEncryptedImportJson = text
                    else -> viewModel.importBackupJson(text)
                }
            }
        }
    }

    GoonerLedgerTheme(themePreference = state.settings.themePreference) {
        if (!state.settings.onboardingComplete && !state.isLoading) {
            OnboardingScreen(
                onComplete = viewModel::completeOnboarding,
                onSkip = viewModel::skipOnboarding,
            )
            return@GoonerLedgerTheme
        }

        if (!state.isUnlocked && !state.isLoading) {
            PinLockScreen(
                discreetMode = state.settings.discreetMode,
                hasPin = state.settings.hasPinEnabled,
                biometricEnabled = state.settings.biometricEnabled,
                errorText = state.pinError,
                onSubmitPin = viewModel::submitPinAttempt,
                onRequestBiometric = {
                    val activity = context.findFragmentActivity()
                    if (activity == null) {
                        scope.launch { snackbarHostState.showSnackbar("Biometric prompt unavailable here") }
                    } else {
                        triggerBiometricPrompt(
                            activity = activity,
                            discreetMode = state.settings.discreetMode,
                            onSuccess = viewModel::unlockWithBiometric,
                            onError = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
                        )
                    }
                },
            )
            return@GoonerLedgerTheme
        }

        val navController = rememberNavController()
        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = navBackStackEntry?.destination?.route ?: AppDestination.HOME.route

        var showCheckInSheet by remember { mutableStateOf(false) }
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
                containerColor = Color.Transparent,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                snackbarHost = {
                    SnackbarHost(
                        hostState = snackbarHostState,
                        modifier = Modifier.padding(bottom = 96.dp),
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
                        startDestination = AppDestination.HOME.route,
                        modifier = Modifier
                            .fillMaxSize()
                            .windowInsetsPadding(
                                WindowInsets.safeDrawing.only(
                                    WindowInsetsSides.Top + WindowInsetsSides.Horizontal
                                )
                            ),
                    ) {
                        composable(AppDestination.HOME.route) {
                            HubScreen(
                                state = state,
                                onOpenCheckIn = { showCheckInSheet = true },
                                onNavigateToShield = { navigateTo(AppDestination.SHIELD) },
                                onOpenLogActivity = {
                                    editingActivity = null
                                    showActivitySheet = true
                                },
                                onOpenLogUrge = {
                                    editingUrge = null
                                    showUrgeSheet = true
                                },
                                onOpenRoastMe = viewModel::openRoastMe,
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
                                onToggleDiscreet = {
                                    viewModel.setDiscreetMode(!state.settings.discreetMode)
                                },
                                onCycleTheme = {
                                    val next = when (state.settings.themePreference) {
                                        ThemePreference.DARK -> ThemePreference.LIGHT
                                        ThemePreference.LIGHT -> ThemePreference.SYSTEM
                                        ThemePreference.SYSTEM -> ThemePreference.DARK
                                    }
                                    viewModel.setThemePreference(next)
                                },
                                onEasterEggTapped = {
                                    scope.launch {
                                        snackbarHostState.showSnackbar("The shadow eyes blink twice in quiet approval.")
                                    }
                                },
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

                        composable(AppDestination.SHIELD.route) {
                            ShieldScreen(
                                state = state,
                                onRecordOutcome = { outcome, challengeTitle, reflection ->
                                    viewModel.recordShieldResult(outcome, challengeTitle, reflection)
                                },
                                onExitToHome = { navigateTo(AppDestination.HOME) },
                            )
                        }

                        composable(AppDestination.INSIGHTS.route) {
                            AnalyticsStudioScreen(
                                state = state,
                                onAppear = { viewModel.triggerSectionSurprise("analytics") },
                                onDismissSurprise = viewModel::dismissSurprise,
                                onOpenCheckIn = { showCheckInSheet = true },
                            )
                        }

                        composable(AppDestination.MORE.route) {
                            VaultScreen(
                                state = state,
                                onOpenRoastMe = viewModel::openRoastMe,
                                onNavigateToGoals = {
                                    requestedLedgerTab = LedgerTab.GOALS
                                    navigateTo(AppDestination.LEDGER)
                                },
                                onSetMascotEnabled = viewModel::setMascotEnabled,
                                onSetRoastIntensity = viewModel::setRoastIntensity,
                                onSetCommentaryFrequency = viewModel::setCommentaryFrequency,
                                onSetSurprises = viewModel::setSurprisesEnabled,
                                onSetTheme = viewModel::setThemePreference,
                                onSetReducedMotion = viewModel::setReducedMotion,
                                onSetUrgeScaleMax = viewModel::setUrgeScaleMax,
                                onUpdateReminderConfig = viewModel::updateReminderConfig,
                                onSetDiscreetMode = viewModel::setDiscreetMode,
                                onSetBiometricEnabled = viewModel::setBiometricEnabled,
                                onUpdatePin = viewModel::updatePin,
                                onLockNow = viewModel::lockNow,
                                onExportJson = { passphrase ->
                                    pendingExportPassphrase = passphrase
                                    val fileName = if (!passphrase.isNullOrBlank()) {
                                        "gooner_ledger_encrypted_backup.json"
                                    } else {
                                        "gooner_ledger_backup.json"
                                    }
                                    exportLauncher.launch(fileName)
                                },
                                onImportJson = {
                                    importLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                                },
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
                    urgeScaleMax = state.settings.urgeScaleMax,
                    onDismiss = { showCheckInSheet = false },
                    onSubmit = { mood, intensity, triggers, acted, note ->
                        viewModel.submitDailyCheckIn(mood, intensity, triggers, acted, note)
                        showCheckInSheet = false
                    },
                )
            }

            if (showActivitySheet) {
                ActivityLoggerSheet(
                    existing = editingActivity,
                    enabledCategories = state.settings.enabledCategories,
                    discreetMode = state.settings.discreetMode,
                    onDismiss = { showActivitySheet = false },
                    onSave = { id, ts, cat, dur, trig, mood, notes ->
                        viewModel.saveActivity(id, ts, cat, dur, trig, mood, notes)
                    },
                )
            }

            if (showUrgeSheet) {
                UrgeLoggerSheet(
                    existing = editingUrge,
                    urgeScaleMax = state.settings.urgeScaleMax,
                    onDismiss = { showUrgeSheet = false },
                    onSave = { id, ts, intensity, trig, outcome, notes ->
                        viewModel.saveUrge(id, ts, intensity, trig, outcome, notes)
                    },
                )
            }

            // Optional prompt to log a separate Activity when an urge outcome is ACTED (never automatic)
            state.suggestLogActivityAfterUrge?.let { urge ->
                AlertDialog(
                    onDismissRequest = viewModel::dismissSuggestActivityDialog,
                    title = { Text("Log activity separately?") },
                    text = {
                        Text(
                            "Your urge (${urge.trigger}) is saved in Urge History. Would you also like to record a separate activity entry?"
                        )
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                viewModel.dismissSuggestActivityDialog()
                                editingActivity = null
                                showActivitySheet = true
                            },
                        ) {
                            Text("Log Activity")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = viewModel::dismissSuggestActivityDialog) {
                            Text("No Thanks")
                        }
                    },
                )
            }

            if (pendingEncryptedImportJson != null) {
                var importPassphrase by remember { mutableStateOf("") }
                AlertDialog(
                    onDismissRequest = { pendingEncryptedImportJson = null },
                    title = { Text("Unlock Encrypted Backup") },
                    text = {
                        OutlinedTextField(
                            value = importPassphrase,
                            onValueChange = { importPassphrase = it },
                            label = { Text("Passphrase") },
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    },
                    confirmButton = {
                        Button(
                            enabled = importPassphrase.isNotBlank(),
                            onClick = {
                                val raw = pendingEncryptedImportJson ?: return@Button
                                pendingEncryptedImportJson = null
                                viewModel.importBackupJson(raw, importPassphrase)
                            },
                        ) {
                            Text("Restore")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { pendingEncryptedImportJson = null }) { Text("Cancel") }
                    },
                )
            }

            if (state.showRoastStage) {
                state.roastMessage?.let { roast ->
                    RoastMeStageDialog(
                        message = roast,
                        mascotEnabled = state.settings.mascotEnabled,
                        reducedMotion = state.settings.reducedMotion,
                        onAnotherRoast = viewModel::nextRoast,
                        onDismiss = viewModel::dismissRoastStage,
                    )
                }
            }

            state.activeReactionDialog?.let { reaction ->
                ReactionDialog(
                    message = reaction,
                    mascotEnabled = state.settings.mascotEnabled,
                    reducedMotion = state.settings.reducedMotion,
                    onDismiss = viewModel::dismissReactionDialog,
                )
            }

            state.newlyUnlockedBadge?.let { badge ->
                BadgeUnlockDialog(
                    badge = badge,
                    discreetMode = state.settings.discreetMode,
                    mascotEnabled = state.settings.mascotEnabled,
                    reducedMotion = state.settings.reducedMotion,
                    onDismiss = viewModel::dismissBadgeDialog,
                )
            }
        }
    }
}

private tailrec fun Context.findFragmentActivity(): FragmentActivity? = when (this) {
    is FragmentActivity -> this
    is ContextWrapper -> baseContext.findFragmentActivity()
    else -> null
}

private fun triggerBiometricPrompt(
    activity: FragmentActivity,
    discreetMode: Boolean,
    onSuccess: () -> Unit,
    onError: (String) -> Unit,
) {
    val manager = BiometricManager.from(activity)
    val allowed = BiometricManager.Authenticators.BIOMETRIC_STRONG or BiometricManager.Authenticators.BIOMETRIC_WEAK
    if (manager.canAuthenticate(allowed) != BiometricManager.BIOMETRIC_SUCCESS) {
        onError("Biometric unlock isn't set up on this device.")
        return
    }
    val executor = ContextCompat.getMainExecutor(activity)
    val prompt = BiometricPrompt(
        activity,
        executor,
        object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                onSuccess()
            }

            override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                if (errorCode != BiometricPrompt.ERROR_USER_CANCELED &&
                    errorCode != BiometricPrompt.ERROR_NEGATIVE_BUTTON
                ) {
                    onError(errString.toString())
                }
            }
        },
    )
    val info = BiometricPrompt.PromptInfo.Builder()
        .setTitle(if (discreetMode) "Unlock Focus Ledger" else "Unlock Gooner Ledger")
        .setSubtitle("Verify your identity to access local records")
        .setNegativeButtonText("Use PIN")
        .setAllowedAuthenticators(allowed)
        .build()
    prompt.authenticate(info)
}
