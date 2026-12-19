/*
 * Copyright (c) 2026 Dhanush Sugganahalli <dhanush41230@gmail.com>
 * GraphiumOS Pixel-style Expressive Behavior Settings redesign.
 * Licensed under GNU GPL v3.0.
 */

package com.graphium.notes.settings.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.graphium.notes.R
import com.graphium.notes.ui.theme.GraphiumIconTone

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BehaviorSettingsScreen(
    navController: NavController,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()

    Scaffold(containerColor = Color.Transparent) { paddingValues ->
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
                        title = stringResource(R.string.behavior_title),
                        subtitle = stringResource(R.string.settings_behavior_subtitle),
                        onBack = { navController.popBackStack() },
                    )
                }

                item { SettingsSectionHeader("EDITOR & MARKDOWN") }

                item {
                    SettingItem(
                        title = stringResource(R.string.open_in_reading_mode_title),
                        subtitle = stringResource(R.string.open_in_reading_mode_subtitle),
                        icon = Icons.Rounded.Edit,
                        tone = GraphiumIconTone.PRIMARY,
                        onClick = { viewModel.updateOpenInReadingMode(!settings.openInReadingMode) },
                        trailing = {
                            SettingsSwitch(
                                isChecked = settings.openInReadingMode,
                                onCheckedChange = { viewModel.updateOpenInReadingMode(it) },
                            )
                        },
                        isFirst = true,
                        isLast = false,
                    )
                }
                item {
                    SettingItem(
                        title = stringResource(R.string.markdown_enabled_title),
                        subtitle = stringResource(R.string.markdown_enabled_subtitle),
                        icon = Icons.Rounded.TextFields,
                        tone = GraphiumIconTone.SECONDARY,
                        onClick = { viewModel.updateMarkdownEnabled(!settings.markdownEnabled) },
                        trailing = {
                            SettingsSwitch(
                                isChecked = settings.markdownEnabled,
                                onCheckedChange = { viewModel.updateMarkdownEnabled(it) },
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
