/*
 * Copyright (c) 2026 Dhanush Sugganahalli <dhanush41230@gmail.com>
 * GraphiumOS Pixel-style Expressive Privacy Settings redesign.
 * Licensed under GNU GPL v3.0.
 */

package com.graphium.notes.settings.presentation

import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.graphium.notes.R
import com.graphium.notes.ui.theme.GraphiumIconTone
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrivacySettingsScreen(
    navController: NavController,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val context = LocalContext.current
    val activity = context as? FragmentActivity
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val settings by viewModel.settings.collectAsStateWithLifecycle()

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
                    top = paddingValues.calculateTopPadding() + 8.dp,
                    bottom = paddingValues.calculateBottomPadding() + 28.dp,
                    // The sides keep clear of a display cutout and of a navigation bar at the side.
                    start = 16.dp + paddingValues.calculateStartPadding(LocalLayoutDirection.current),
                    end = 16.dp + paddingValues.calculateEndPadding(LocalLayoutDirection.current),
                ),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                item {
                    GraphiumSettingsHeader(
                        title = stringResource(R.string.privacy_title),
                        subtitle = stringResource(R.string.settings_privacy_subtitle),
                        onBack = { navController.popBackStack() },
                    )
                }

                item { SettingsSectionHeader("APP SECURITY") }

                item {
                    SettingItem(
                        title = stringResource(R.string.biometric_lock_title),
                        subtitle = if (settings.biometricLock) {
                            stringResource(R.string.biometric_lock_subtitle_enabled)
                        } else {
                            stringResource(R.string.biometric_lock_subtitle_disabled)
                        },
                        icon = Icons.Rounded.Fingerprint,
                        tone = GraphiumIconTone.PRIMARY,
                        onClick = { viewModel.onBiometricLockToggleRequest(!settings.biometricLock) },
                        trailing = {
                            SettingsSwitch(
                                isChecked = settings.biometricLock,
                                onCheckedChange = { enabled -> viewModel.onBiometricLockToggleRequest(enabled) },
                            )
                        },
                        isFirst = true,
                        isLast = false,
                    )
                }
                item {
                    SettingItem(
                        title = stringResource(R.string.secure_screen_title),
                        subtitle = stringResource(R.string.secure_screen_subtitle),
                        icon = Icons.Rounded.Security,
                        tone = GraphiumIconTone.TERTIARY,
                        onClick = { viewModel.onSecureScreenToggleRequest(!settings.secureScreen) },
                        trailing = {
                            SettingsSwitch(
                                isChecked = settings.secureScreen,
                                onCheckedChange = { enabled -> viewModel.onSecureScreenToggleRequest(enabled) },
                            )
                        },
                        isFirst = false,
                        isLast = true,
                    )
                }
            }
        }
    }
}
