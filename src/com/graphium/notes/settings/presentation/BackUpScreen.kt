/*
 * Copyright (c) 2026 Dhanush Sugganahalli <dhanush41230@gmail.com>
 * GraphiumOS Pixel-style Expressive Backup Settings redesign.
 * Licensed under GNU GPL v3.0.
 */

package com.graphium.notes.settings.presentation

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.graphium.notes.R
import com.graphium.notes.ui.theme.GraphiumIconTone
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BackupScreen(
    navController: NavController,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val context = LocalContext.current
    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
        onResult = { uri: Uri? -> uri?.let { viewModel.onImportClick(it) } },
    )
    val exportFileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/zip"),
        onResult = { uri: Uri? -> uri?.let { viewModel.onExportUriSelected(it) } },
    )

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(key1 = true) {
        viewModel.uiEvent.collectLatest { event ->
            when (event) {
                is SettingsViewModel.UiEvent.ShowSnackbar -> {
                    val message = event.message ?: event.messageResId?.let { context.getString(it) } ?: ""
                    scope.launch { snackbarHostState.showSnackbar(message) }
                }

                is SettingsViewModel.UiEvent.OpenExportPicker ->
                    exportFileLauncher.launch(event.suggestedFileName)

                else -> Unit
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
                        title = stringResource(R.string.settings_backup_restore_title),
                        subtitle = stringResource(R.string.settings_backup_restore_subtitle),
                        onBack = { navController.popBackStack() },
                    )
                }

                item { SettingsSectionHeader("LOCAL BACKUP") }

                item {
                    SettingItem(
                        title = stringResource(R.string.export_notes_title),
                        subtitle = stringResource(R.string.export_notes_subtitle),
                        icon = Icons.Rounded.CloudUpload,
                        tone = GraphiumIconTone.TERTIARY,
                        onClick = { viewModel.onExportClick() },
                        isFirst = true,
                        isLast = false,
                    )
                }
                item {
                    SettingItem(
                        title = stringResource(R.string.import_notes_title),
                        subtitle = stringResource(R.string.import_notes_subtitle),
                        icon = Icons.Rounded.CloudDownload,
                        tone = GraphiumIconTone.PRIMARY,
                        onClick = {
                            filePickerLauncher.launch(arrayOf("application/json", "application/zip", "application/x-zip-compressed"))
                        },
                        isFirst = false,
                        isLast = true,
                    )
                }
            }
        }
    }
}
