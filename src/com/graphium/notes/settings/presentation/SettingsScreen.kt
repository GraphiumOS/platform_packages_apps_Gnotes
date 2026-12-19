/*
 * Copyright (c) 2026 Dhanush Sugganahalli <dhanush41230@gmail.com>
 * GraphiumOS Pixel-style Expressive Settings Hub redesign.
 * Licensed under GNU GPL v3.0.
 */

package com.graphium.notes.settings.presentation

import androidx.appcompat.app.AppCompatDelegate
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.graphium.notes.R
import com.graphium.notes.notes.presentation.util.Screen
import com.graphium.notes.ui.theme.GraphiumIconTone
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@Composable
fun SettingsSwitch(
    isChecked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Switch(
        checked = isChecked,
        onCheckedChange = onCheckedChange,
        thumbContent = {
            Icon(
                imageVector = if (isChecked) Icons.Rounded.Check else Icons.Rounded.Close,
                contentDescription = if (isChecked) stringResource(R.string.switch_on) else stringResource(R.string.switch_off),
                modifier = Modifier.size(SwitchDefaults.IconSize),
            )
        },
    )
}

private data class SettingsHubEntry(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val tone: GraphiumIconTone,
    val keywords: String,
    val onClick: () -> Unit,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    navController: NavController,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val activity = context as? FragmentActivity
    val versionName = remember {
        context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: "Unknown"
    }
    var showLanguagePicker by remember { mutableStateOf(false) }
    var searchQuery by rememberSaveable { mutableStateOf("") }

    LaunchedEffect(key1 = true) {
        viewModel.uiEvent.collectLatest { event ->
            when (event) {
                is SettingsViewModel.UiEvent.ShowSnackbar -> {
                    val message = event.message ?: event.messageResId?.let { context.getString(it) } ?: ""
                    scope.launch { snackbarHostState.showSnackbar(message = message) }
                }

                is SettingsViewModel.UiEvent.RequestBiometricAuth -> {
                    val enable = event.enable
                    if (activity == null) {
                        viewModel.onBiometricAuthFailed()
                        return@collectLatest
                    }

                    val biometricManager = BiometricManager.from(context)
                    val canAuthenticate = biometricManager.canAuthenticate(
                        BiometricManager.Authenticators.BIOMETRIC_STRONG or
                            BiometricManager.Authenticators.BIOMETRIC_WEAK or
                            BiometricManager.Authenticators.DEVICE_CREDENTIAL,
                    )

                    if (canAuthenticate != BiometricManager.BIOMETRIC_SUCCESS) {
                        scope.launch {
                            snackbarHostState.showSnackbar(context.getString(R.string.error_biometric_unavailable))
                        }
                        viewModel.onBiometricAuthFailed()
                        return@collectLatest
                    }

                    val executor = ContextCompat.getMainExecutor(context)
                    val prompt = BiometricPrompt(
                        activity,
                        executor,
                        object : BiometricPrompt.AuthenticationCallback() {
                            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                                super.onAuthenticationSucceeded(result)
                                viewModel.onBiometricAuthSuccess(enable)
                            }

                            override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                                super.onAuthenticationError(errorCode, errString)
                                viewModel.onBiometricAuthFailed()
                            }
                        },
                    )

                    val promptInfo = BiometricPrompt.PromptInfo.Builder()
                        .setTitle(if (enable) context.getString(R.string.biometric_enable_title) else context.getString(R.string.biometric_disable_title))
                        .setSubtitle(
                            if (enable) context.getString(R.string.biometric_enable_subtitle) else context.getString(R.string.biometric_disable_subtitle),
                        )
                        .setAllowedAuthenticators(
                            BiometricManager.Authenticators.BIOMETRIC_STRONG or
                                BiometricManager.Authenticators.BIOMETRIC_WEAK or
                                BiometricManager.Authenticators.DEVICE_CREDENTIAL,
                        )
                        .build()

                    prompt.authenticate(promptInfo)
                }

                else -> {}
            }
        }
    }

    val appearanceEntry = SettingsHubEntry(
        title = stringResource(R.string.settings_appearance_title),
        subtitle = stringResource(R.string.settings_appearance_subtitle),
        icon = Icons.Rounded.Palette,
        tone = GraphiumIconTone.TERTIARY,
        keywords = "theme dark light amoled color icon dynamic appearance",
        onClick = { navController.navigate(Screen.AppearanceSettingsScreen.route) },
    )
    val behaviorEntry = SettingsHubEntry(
        title = stringResource(R.string.settings_behavior_title),
        subtitle = stringResource(R.string.settings_behavior_subtitle),
        icon = Icons.Rounded.Edit,
        tone = GraphiumIconTone.SECONDARY,
        keywords = "markdown reading mode editor behavior",
        onClick = { navController.navigate(Screen.BehaviorSettingsScreen.route) },
    )
    val privacyEntry = SettingsHubEntry(
        title = stringResource(R.string.settings_privacy_title),
        subtitle = stringResource(R.string.settings_privacy_subtitle),
        icon = Icons.Rounded.Lock,
        tone = GraphiumIconTone.PRIMARY,
        keywords = "biometric fingerprint lock secure screen privacy",
        onClick = { navController.navigate(Screen.PrivacySettingsScreen.route) },
    )
    val backupEntry = SettingsHubEntry(
        title = stringResource(R.string.settings_backup_restore_title),
        subtitle = stringResource(R.string.settings_backup_restore_subtitle),
        icon = Icons.Rounded.Cloud,
        tone = GraphiumIconTone.TERTIARY,
        keywords = "backup restore export import zip json",
        onClick = { navController.navigate(Screen.BackupScreen.route) },
    )
    val languageEntry = SettingsHubEntry(
        title = stringResource(R.string.settings_language_title),
        subtitle = stringResource(R.string.settings_language_subtitle),
        icon = Icons.Rounded.Language,
        tone = GraphiumIconTone.PRIMARY,
        keywords = "language locale translation",
        onClick = { showLanguagePicker = true },
    )
    val aboutEntry = SettingsHubEntry(
        title = stringResource(R.string.settings_about_title),
        subtitle = stringResource(R.string.settings_about_subtitle, versionName),
        icon = Icons.Rounded.Info,
        tone = GraphiumIconTone.SECONDARY,
        keywords = "about version license gpl github",
        onClick = { navController.navigate(Screen.AboutScreen.route) },
    )

    val allEntries = listOf(appearanceEntry, behaviorEntry, privacyEntry, backupEntry, languageEntry, aboutEntry)
    val trimmedQuery = searchQuery.trim()
    val filteredEntries = remember(trimmedQuery, allEntries) {
        if (trimmedQuery.isEmpty()) emptyList()
        else allEntries.filter {
            it.title.contains(trimmedQuery, ignoreCase = true) ||
                it.subtitle.contains(trimmedQuery, ignoreCase = true) ||
                it.keywords.contains(trimmedQuery, ignoreCase = true)
        }
    }

    Scaffold(
        containerColor = Color.Transparent,
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { paddingValues ->
        GraphiumSettingsBackdrop {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .consumeWindowInsets(paddingValues),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = paddingValues.calculateTopPadding() + 8.dp,
                    bottom = paddingValues.calculateBottomPadding() + 28.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                item(key = "header") {
                    GraphiumSettingsHeader(
                        title = stringResource(R.string.settings_title),
                        onBack = { navController.popBackStack() },
                    )
                    Spacer(Modifier.height(6.dp))
                }

                // Docked Pill Settings Search Bar
                item(key = "search") {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search settings...") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                            )
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Rounded.Close, contentDescription = null)
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(28.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = Color.Transparent,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 10.dp),
                    )
                }

                if (trimmedQuery.isNotEmpty()) {
                    if (filteredEntries.isEmpty()) {
                        item {
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceContainer,
                                shape = RoundedCornerShape(24.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = "No settings match \"$trimmedQuery\"",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(24.dp),
                                )
                            }
                        }
                    } else {
                        itemsIndexed(filteredEntries) { idx, entry ->
                            SettingItem(
                                title = entry.title,
                                subtitle = entry.subtitle,
                                icon = entry.icon,
                                tone = entry.tone,
                                onClick = entry.onClick,
                                isFirst = idx == 0,
                                isLast = idx == filteredEntries.lastIndex,
                            )
                        }
                    }
                } else {
                    item { SettingsSectionHeader("EXPERIENCE") }
                    item {
                        SettingItem(
                            title = appearanceEntry.title,
                            subtitle = appearanceEntry.subtitle,
                            icon = appearanceEntry.icon,
                            tone = appearanceEntry.tone,
                            onClick = appearanceEntry.onClick,
                            isFirst = true,
                            isLast = false,
                        )
                    }
                    item {
                        SettingItem(
                            title = behaviorEntry.title,
                            subtitle = behaviorEntry.subtitle,
                            icon = behaviorEntry.icon,
                            tone = behaviorEntry.tone,
                            onClick = behaviorEntry.onClick,
                            isFirst = false,
                            isLast = true,
                        )
                    }

                    item { SettingsSectionHeader("PRIVACY & DATA") }
                    item {
                        SettingItem(
                            title = privacyEntry.title,
                            subtitle = privacyEntry.subtitle,
                            icon = privacyEntry.icon,
                            tone = privacyEntry.tone,
                            onClick = privacyEntry.onClick,
                            isFirst = true,
                            isLast = false,
                        )
                    }
                    item {
                        SettingItem(
                            title = backupEntry.title,
                            subtitle = backupEntry.subtitle,
                            icon = backupEntry.icon,
                            tone = backupEntry.tone,
                            onClick = backupEntry.onClick,
                            isFirst = false,
                            isLast = true,
                        )
                    }

                    item { SettingsSectionHeader("GENERAL") }
                    item {
                        SettingItem(
                            title = languageEntry.title,
                            subtitle = languageEntry.subtitle,
                            icon = languageEntry.icon,
                            tone = languageEntry.tone,
                            onClick = languageEntry.onClick,
                            isFirst = true,
                            isLast = false,
                        )
                    }
                    item {
                        SettingItem(
                            title = aboutEntry.title,
                            subtitle = aboutEntry.subtitle,
                            icon = aboutEntry.icon,
                            tone = aboutEntry.tone,
                            onClick = aboutEntry.onClick,
                            isFirst = false,
                            isLast = true,
                        )
                    }
                }
            }
        }
    }

    if (showLanguagePicker) {
        LanguagePicker(
            currentLanguageTag = AppCompatDelegate.getApplicationLocales().toLanguageTags(),
            onLanguageSelected = { tag -> viewModel.updateLanguage(tag) },
            onDismiss = { showLanguagePicker = false },
        )
    }
}
