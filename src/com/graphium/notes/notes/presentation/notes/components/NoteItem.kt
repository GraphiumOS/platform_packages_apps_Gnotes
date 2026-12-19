/*
 * Copyright (c) 2026 Dhanush Sugganahalli <dhanush41230@gmail.com>
 * GraphiumOS Expressive Material 3 Note Card redesign.
 * Licensed under GNU GPL v3.0.
 */

package com.graphium.notes.notes.presentation.notes.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.graphium.notes.ui.theme.noteDisplayColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.graphium.notes.R
import com.graphium.notes.notes.domain.model.Note
import com.graphium.notes.notes.presentation.addEditNote.components.markdown.MarkdownText
import com.graphium.notes.util.contentColorForBackground
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun NoteItem(
    note: Note,
    markdownEnabled: Boolean = true,
    modifier: Modifier = Modifier,
    isSelected: Boolean = false,
    cornerRadius: Dp = 22.dp,
    onNoteClick: () -> Unit = {},
    onLongClick: () -> Unit = {},
) {
    // A note nobody colored gets one color of the palette, by its id, in the app's theme.
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val backgroundColor = remember(note.color, note.id, isDark) {
        noteDisplayColor(note.color, note.id ?: 0, isDark)
    }
    val textColor = remember(backgroundColor) { backgroundColor.contentColorForBackground() }
    val primaryAccent = MaterialTheme.colorScheme.primary

    val borderColor = remember(backgroundColor, isSelected, primaryAccent) {
        if (isSelected) {
            primaryAccent
        } else if (textColor == Color.White) {
            Color.White.copy(alpha = 0.14f)
        } else {
            Color.Black.copy(alpha = 0.10f)
        }
    }

    val borderWidth = if (isSelected) 2.5.dp else 1.dp
    val dateLabel = remember(note.updatedAt) {
        SimpleDateFormat("MMM d", Locale.getDefault()).format(Date(note.updatedAt))
    }

    Card(
        modifier = modifier
            .border(
                width = borderWidth,
                color = borderColor,
                shape = RoundedCornerShape(cornerRadius),
            )
            .clip(RoundedCornerShape(cornerRadius))
            .combinedClickable(
                onClick = onNoteClick,
                onLongClick = onLongClick,
            ),
        shape = RoundedCornerShape(cornerRadius),
        colors = CardDefaults.cardColors(containerColor = backgroundColor),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (isSelected) 4.dp else 1.dp,
            hoveredElevation = 4.dp,
        ),
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
            ) {
                if (note.title.isNotBlank()) {
                    MarkdownText(
                        radius = cornerRadius.value.toInt(),
                        markdown = note.title,
                        isPreview = true,
                        isEnabled = markdownEnabled,
                        isReadOnly = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(end = if (note.isPinned) 22.dp else 0.dp),
                        fontSize = 17.sp,
                        spacing = 1.dp,
                        textColor = textColor,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                }
                if (note.content.isNotBlank()) {
                    MarkdownText(
                        radius = cornerRadius.value.toInt(),
                        markdown = note.content,
                        isPreview = true,
                        isEnabled = markdownEnabled,
                        isReadOnly = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 170.dp),
                        fontSize = 14.sp,
                        spacing = 1.dp,
                        textColor = textColor.copy(alpha = 0.86f),
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Subtle expressive metadata footer (Reminder pill + Date)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (note.reminderTime != null) {
                        val remLabel = remember(note.reminderTime) {
                            SimpleDateFormat("MMM d, HH:mm", Locale.getDefault()).format(Date(note.reminderTime))
                        }
                        Surface(
                            color = textColor.copy(alpha = 0.12f),
                            shape = RoundedCornerShape(50),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.NotificationsActive,
                                    contentDescription = null,
                                    tint = textColor.copy(alpha = 0.85f),
                                    modifier = Modifier.size(12.dp),
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = remLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = textColor.copy(alpha = 0.85f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    } else {
                        Spacer(Modifier.width(1.dp))
                    }

                    Text(
                        text = dateLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = textColor.copy(alpha = 0.55f),
                    )
                }
            }

            if (note.isPinned && !isSelected) {
                Icon(
                    imageVector = Icons.Rounded.PushPin,
                    contentDescription = null,
                    tint = textColor.copy(alpha = 0.65f),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                        .size(16.dp),
                )
            }

            if (isSelected) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = stringResource(R.string.selected_desc),
                    tint = primaryAccent,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp)
                        .size(24.dp)
                        .background(backgroundColor, CircleShape),
                )
            }
        }
    }
}
