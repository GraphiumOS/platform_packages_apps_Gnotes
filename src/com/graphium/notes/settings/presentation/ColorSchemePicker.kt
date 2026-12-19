/*
 * Copyright (c) 2026 Dhanush Sugganahalli <dhanush41230@gmail.com>
 * GraphiumOS Pixel-style Expressive Color Scheme Picker.
 * Licensed under GNU GPL v3.0.
 */

package com.graphium.notes.settings.presentation

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ColorLens
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.graphium.notes.R
import com.graphium.notes.ui.theme.GraphiumIconTone
import com.graphium.notes.ui.theme.iconToneColors
import com.graphium.notes.ui.theme.segmentedGroupShape

@Composable
fun ColorSchemePicker(
    currentColor: Long,
    isDynamicColor: Boolean,
    onColorChange: (Long) -> Unit,
) {
    val colorSchemes = listOf(
        0L,
        0xff38bdf8L,
        0xff62d3ffL,
        0xff52dbc9L,
        0xff78dd77L,
        0xff9fd75cL,
        0xfffabd00L,
        0xffffb86eL,
        0xfffeb4a7L,
        0xffffb3c0L,
        0xfffcaaffL,
        0xffb9c3ffL,
    )
    val (badgeBg, badgeFg) = MaterialTheme.colorScheme.iconToneColors(GraphiumIconTone.SECONDARY)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = segmentedGroupShape(isFirst = false, isLast = false),
        color = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(shape = CircleShape, color = badgeBg, modifier = Modifier.size(44.dp)) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.ColorLens,
                            contentDescription = null,
                            tint = badgeFg,
                            modifier = Modifier.size(21.dp),
                        )
                    }
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column {
                    Text(
                        text = stringResource(R.string.color_scheme_title),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = if (isDynamicColor) stringResource(R.string.dynamic_label) else stringResource(R.string.color_label),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(colorSchemes) { colorLong ->
                    ColorPickerButton(
                        color = if (colorLong == 0L) MaterialTheme.colorScheme.primary else Color(colorLong),
                        isSelected = !isDynamicColor && colorLong == currentColor,
                        onClick = { onColorChange(colorLong) },
                    )
                }
            }
        }
    }
}

@Composable
fun ColorPickerButton(
    color: Color,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    val iconTint = if (color.luminance() > 0.5f) Color.Black else Color.White
    IconButton(
        colors = IconButtonDefaults.iconButtonColors(
            containerColor = color,
            contentColor = iconTint,
        ),
        modifier = Modifier
            .size(46.dp)
            .border(
                width = if (isSelected) 2.5.dp else 0.dp,
                color = if (isSelected) MaterialTheme.colorScheme.onSurface else Color.Transparent,
                shape = CircleShape,
            ),
        onClick = onClick,
    ) {
        if (isSelected) {
            Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = stringResource(R.string.selected_desc),
                tint = iconTint,
            )
        }
    }
}
