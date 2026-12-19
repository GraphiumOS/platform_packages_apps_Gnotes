/*
 * Copyright (c) 2026 Dhanush Sugganahalli <dhanush41230@gmail.com>
 * GraphiumOS Pixel-style Expressive About Screen redesign.
 * Licensed under GNU GPL v3.0.
 */

package com.graphium.notes.settings.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.Support
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.graphium.notes.R
import com.graphium.notes.ui.theme.GraphiumIconTone
import com.graphium.notes.util.AppConfig

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutScreen(navController: NavController) {
    val uriHandler = LocalUriHandler.current
    val context = LocalContext.current
    val versionName = remember {
        context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: "Unknown"
    }
    var showLicenseBottomSheet by remember { mutableStateOf(false) }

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
                        title = stringResource(R.string.settings_about_title),
                        onBack = { navController.popBackStack() },
                    )
                }

                // Expressive App Hero Card
                item {
                    Spacer(Modifier.height(6.dp))
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        shape = RoundedCornerShape(28.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Surface(
                                shape = RoundedCornerShape(22.dp),
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier.size(72.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_logo_monochrome),
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.size(42.dp),
                                    )
                                }
                            }
                            Text(
                                text = stringResource(R.string.app_name),
                                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                            )
                            Surface(
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                shape = RoundedCornerShape(50),
                            ) {
                                Text(
                                    text = "v$versionName • com.graphium.notes",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp),
                                )
                            }
                        }
                    }
                }

                item { SettingsSectionHeader("COMMUNITY & SOURCE") }

                item {
                    SettingItem(
                        title = "Source Repository",
                        subtitle = "Upstream Open Notes on GitHub",
                        icon = Icons.Rounded.Code,
                        tone = GraphiumIconTone.PRIMARY,
                        onClick = { uriHandler.openUri("https://github.com/Fandroid745") },
                        trailing = {
                            Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        },
                        isFirst = true,
                        isLast = false,
                    )
                }

                if (AppConfig.showDonations) {
                    item {
                        SettingItem(
                            title = stringResource(R.string.support_github_sponsors),
                            subtitle = stringResource(R.string.support_github_description),
                            icon = Icons.Rounded.Support,
                            tone = GraphiumIconTone.TERTIARY,
                            onClick = { uriHandler.openUri("https://github.com/sponsors/Fandroid745") },
                            trailing = {
                                Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            },
                            isFirst = false,
                            isLast = false,
                        )
                    }
                }

                item {
                    SettingItem(
                        title = stringResource(R.string.help_translate),
                        subtitle = stringResource(R.string.help_translate_description),
                        icon = Icons.Rounded.Translate,
                        tone = GraphiumIconTone.SECONDARY,
                        onClick = { uriHandler.openUri("https://hosted.weblate.org/engage/open-notes/") },
                        trailing = {
                            Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        },
                        isFirst = false,
                        isLast = false,
                    )
                }

                item {
                    SettingItem(
                        title = stringResource(R.string.license_label),
                        subtitle = stringResource(R.string.license_gpl),
                        icon = Icons.Rounded.Gavel,
                        tone = GraphiumIconTone.PRIMARY,
                        onClick = { showLicenseBottomSheet = true },
                        isFirst = false,
                        isLast = true,
                    )
                }
            }
        }
    }

    if (showLicenseBottomSheet) {
        LicenseBottomSheet(onDismissRequest = { showLicenseBottomSheet = false })
    }
}
