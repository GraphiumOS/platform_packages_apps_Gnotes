/*
 * Copyright (c) 2026 Dhanush Sugganahalli <dhanush41230@gmail.com>
 * GraphiumOS Pixel-style Expressive Appearance Settings redesign.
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
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.graphium.notes.R
import com.graphium.notes.ui.theme.GraphiumIconTone

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppearanceSettingsScreen(
    navController: NavController,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val context = LocalContext.current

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
                        title = stringResource(R.string.appearance_title),
                        subtitle = stringResource(R.string.settings_appearance_subtitle),
                        onBack = { navController.popBackStack() },
                    )
                }

                item { SettingsSectionHeader("THEME & COLORS") }

                item {
                    ThemePicker(
                        currentTheme = settings.themeMode,
                        onThemeSelected = { viewModel.updateThemeMode(it) },
                    )
                }
                item {
                    SettingItem(
                        title = stringResource(R.string.dynamic_color_title),
                        subtitle = stringResource(R.string.dynamic_color_subtitle),
                        icon = Icons.Rounded.Wallpaper,
                        tone = GraphiumIconTone.PRIMARY,
                        onClick = { viewModel.updateDynamicColor(!settings.dynamicColor) },
                        trailing = {
                            SettingsSwitch(
                                isChecked = settings.dynamicColor,
                                onCheckedChange = { viewModel.updateDynamicColor(it) },
                            )
                        },
                        isFirst = false,
                        isLast = false,
                    )
                }
                item {
                    ColorSchemePicker(
                        currentColor = settings.colorScheme,
                        isDynamicColor = settings.dynamicColor,
                        onColorChange = { viewModel.updateColorScheme(it) },
                    )
                }
                item {
                    SettingItem(
                        title = stringResource(R.string.black_theme_title),
                        subtitle = if (settings.blackTheme) stringResource(R.string.black_theme_subtitle_enabled) else stringResource(R.string.black_theme_subtitle_disabled),
                        icon = Icons.Rounded.DarkMode,
                        tone = GraphiumIconTone.TERTIARY,
                        onClick = { viewModel.updateBlackTheme(!settings.blackTheme) },
                        trailing = {
                            SettingsSwitch(
                                isChecked = settings.blackTheme,
                                onCheckedChange = { viewModel.updateBlackTheme(it) },
                            )
                        },
                        isFirst = false,
                        isLast = true,
                    )
                }

                item { SettingsSectionHeader("LAUNCHER ICON") }

                item {
                    AppIconPicker(
                        currentIcon = settings.appIcon,
                        onIconChange = { selectedIcon ->
                            viewModel.setAppIcon(selectedIcon)
                            AppIconManager.setAppIcon(context, selectedIcon)
                        },
                    )
                }
            }
        }
    }
}
