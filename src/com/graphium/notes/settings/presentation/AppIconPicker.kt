/*
 * Copyright (c) 2026 Dhanush Sugganahalli <dhanush41230@gmail.com>
 * GraphiumOS Pixel-style Expressive App Icon Picker.
 * Licensed under GNU GPL v3.0.
 */

package com.graphium.notes.settings.presentation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AppShortcut
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.graphium.notes.R
import com.graphium.notes.notes.domain.model.AppIcon
import com.graphium.notes.ui.theme.GraphiumIconTone
import com.graphium.notes.util.contentColorForBackground

@Composable
fun AppIconPicker(
    currentIcon: AppIcon,
    onIconChange: (AppIcon) -> Unit,
) {
    var isExpanded by remember { mutableStateOf(false) }
    var pendingIcon by remember { mutableStateOf<AppIcon?>(null) }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        SettingItem(
            title = stringResource(R.string.app_icon_color_title),
            subtitle = currentIcon.title,
            icon = Icons.Rounded.AppShortcut,
            tone = GraphiumIconTone.PRIMARY,
            onClick = { isExpanded = !isExpanded },
            trailing = {
                Icon(
                    imageVector = if (isExpanded) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
                    contentDescription = stringResource(R.string.expand_desc),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            },
            isFirst = true,
            isLast = !isExpanded,
        )

        AnimatedVisibility(
            visible = isExpanded,
            enter = expandVertically(animationSpec = tween(260)),
            exit = shrinkVertically(animationSpec = tween(220)),
        ) {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp, bottomStart = 24.dp, bottomEnd = 24.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(AppIcon.values()) { icon ->
                        val color = Color(icon.colorHex)
                        val isSelected = currentIcon == icon
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                                .border(
                                    width = if (isSelected) 2.5.dp else 1.dp,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f),
                                    shape = CircleShape,
                                )
                                .background(color)
                                .clickable {
                                    if (currentIcon != icon) {
                                        pendingIcon = icon
                                    }
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = stringResource(R.string.selected_desc),
                                    tint = color.contentColorForBackground(),
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (pendingIcon != null) {
        AlertDialog(
            onDismissRequest = { pendingIcon = null },
            title = { Text(stringResource(R.string.app_icon_change_title)) },
            text = { Text(stringResource(R.string.app_icon_change_message)) },
            confirmButton = {
                Button(onClick = {
                    pendingIcon?.let { onIconChange(it) }
                    pendingIcon = null
                }) {
                    Text(stringResource(R.string.app_icon_restart))
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingIcon = null }) {
                    Text(stringResource(R.string.app_icon_cancel))
                }
            },
        )
    }
}
