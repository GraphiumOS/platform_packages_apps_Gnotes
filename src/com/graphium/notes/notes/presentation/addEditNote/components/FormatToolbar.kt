/*
 * Copyright (c) 2026 Dhanush Sugganahalli <dhanush41230@gmail.com>
 * GraphiumOS Floating Pill Format Toolbar redesign.
 * Licensed under GNU GPL v3.0.
 */

package com.graphium.notes.notes.presentation.addEditNote.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.FormatListBulleted
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.graphium.notes.notes.presentation.addEditNote.components.markdown.MarkdownFormat

private data class ToolbarItem(
    val icon: ImageVector,
    val contentDescription: String,
    val format: MarkdownFormat,
)

private val toolbarItems = listOf(
    ToolbarItem(Icons.Rounded.FormatBold, "Bold", MarkdownFormat.BOLD),
    ToolbarItem(Icons.Rounded.FormatItalic, "Italic", MarkdownFormat.ITALIC),
    ToolbarItem(Icons.Rounded.StrikethroughS, "Strikethrough", MarkdownFormat.STRIKETHROUGH),
    ToolbarItem(Icons.Rounded.HMobiledata, "Heading 1", MarkdownFormat.H1),
    ToolbarItem(Icons.AutoMirrored.Rounded.FormatListBulleted, "Bullet List", MarkdownFormat.BULLET_LIST),
    ToolbarItem(Icons.Rounded.FormatListNumbered, "Numbered List", MarkdownFormat.NUMBERED_LIST),
    ToolbarItem(Icons.Rounded.CheckBox, "Checklist", MarkdownFormat.CHECKLIST),
    ToolbarItem(Icons.Rounded.FormatQuote, "Quote", MarkdownFormat.QUOTE),
    ToolbarItem(Icons.Rounded.Code, "Code Block", MarkdownFormat.CODE_BLOCK),
)

@Composable
fun FormatToolbar(
    contentColor: Color,
    onFormatClick: (MarkdownFormat) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = contentColor.copy(alpha = 0.12f),
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 8.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            toolbarItems.forEach { item ->
                IconButton(onClick = { onFormatClick(item.format) }) {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.contentDescription,
                        modifier = Modifier.size(21.dp),
                        tint = contentColor,
                    )
                }
            }
        }
    }
}
