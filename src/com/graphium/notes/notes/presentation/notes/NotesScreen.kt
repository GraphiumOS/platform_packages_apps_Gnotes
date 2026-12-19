/*
 * Copyright (c) 2026 Dhanush Sugganahalli <dhanush41230@gmail.com>
 * GraphiumOS Pixel-style Expressive Material 3 UI redesign.
 * Licensed under GNU GPL v3.0.
 */

package com.graphium.notes.notes.presentation.notes

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridItemSpan
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SelectAll
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import com.graphium.notes.ui.theme.noteDisplayColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.graphium.notes.R
import com.graphium.notes.notes.domain.model.Note
import com.graphium.notes.notes.presentation.notes.components.NoteItem
import com.graphium.notes.notes.presentation.util.Screen
import com.graphium.notes.settings.domain.model.NotesLayout
import com.graphium.notes.settings.presentation.SettingsViewModel
import com.graphium.notes.ui.theme.ExpressivePageTitleStyle
import kotlinx.coroutines.launch

private enum class NotesFilter(val label: String) {
    ALL("All"),
    PINNED("Pinned"),
    REMINDERS("Reminders"),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotesScreen(
    navController: NavController,
    viewModel: NotesViewModel = hiltViewModel(),
    settingsViewModel: SettingsViewModel = hiltViewModel(),
) {
    val state = viewModel.state.value
    val context = LocalContext.current
    val isDarkList = androidx.compose.material3.MaterialTheme.colorScheme.background.luminance() < 0.5f
    // The editor opens with the color the list shows, also for a note nobody colored.
    fun openNoteRoute(note: com.graphium.notes.notes.domain.model.Note): String {
        val color = noteDisplayColor(note.color, note.id ?: 0, isDarkList).toArgb()
        return Screen.AddEditNoteScreen.route + "?noteId=${note.id}&noteColor=$color"
    }
    val settings by settingsViewModel.settings.collectAsStateWithLifecycle()
    val haptic = LocalHapticFeedback.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val notesPendingDeleteState = remember { mutableStateOf<Set<Note>?>(null) }
    var showSortSheet by remember { mutableStateOf(false) }
    var activeFilter by rememberSaveable { mutableStateOf(NotesFilter.ALL) }

    BackHandler(enabled = state.selectedNotes.isNotEmpty()) {
        viewModel.onEvent(NotesEvent.ClearSelection)
    }

    notesPendingDeleteState.value?.let { notesToDelete ->
        AlertDialog(
            onDismissRequest = { notesPendingDeleteState.value = null },
            icon = {
                Icon(
                    imageVector = Icons.Rounded.Delete,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                )
            },
            title = {
                Text(
                    text = if (notesToDelete.size == 1) stringResource(R.string.delete_note_title) else stringResource(R.string.delete_notes_title, notesToDelete.size),
                    fontWeight = FontWeight.Bold,
                )
            },
            text = {
                Text(
                    text = if (notesToDelete.size == 1) {
                        stringResource(R.string.delete_note_confirm)
                    } else {
                        stringResource(R.string.delete_notes_confirm)
                    },
                )
            },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError,
                    ),
                    onClick = {
                        notesPendingDeleteState.value = null
                        viewModel.onEvent(NotesEvent.DeleteSelectedNotes)
                        scope.launch {
                            val result = snackbarHostState.showSnackbar(
                                message = if (notesToDelete.size == 1) context.getString(R.string.note_deleted_msg) else context.getString(R.string.notes_deleted_msg, notesToDelete.size),
                                actionLabel = context.getString(R.string.undo_label),
                                duration = SnackbarDuration.Short,
                            )
                            if (result == SnackbarResult.ActionPerformed) {
                                viewModel.onEvent(NotesEvent.RestoreNote)
                            }
                        }
                    },
                ) {
                    Text(stringResource(R.string.delete))
                }
            },
            dismissButton = {
                TextButton(onClick = { notesPendingDeleteState.value = null }) {
                    Text(stringResource(R.string.cancel))
                }
            },
        )
    }

    val filteredNotes = remember(state.notes, activeFilter) {
        when (activeFilter) {
            NotesFilter.ALL -> state.notes
            NotesFilter.PINNED -> state.notes.filter { it.isPinned }
            NotesFilter.REMINDERS -> state.notes.filter { it.reminderTime != null }
        }
    }
    val pinnedNotes = remember(filteredNotes) { filteredNotes.filter { it.isPinned } }
    val otherNotes = remember(filteredNotes) { filteredNotes.filter { !it.isPinned } }
    val totalPinned = remember(state.notes) { state.notes.count { it.isPinned } }
    val totalReminders = remember(state.notes) { state.notes.count { it.reminderTime != null } }

    Scaffold(
        containerColor = Color.Transparent,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { navController.navigate(Screen.AddEditNoteScreen.route) },
                shape = RoundedCornerShape(22.dp),
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                icon = {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = stringResource(R.string.new_note_desc),
                    )
                },
                text = {
                    Text(
                        text = stringResource(R.string.new_note),
                        fontWeight = FontWeight.Bold,
                    )
                },
            )
        },
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.24f),
                            MaterialTheme.colorScheme.background,
                            MaterialTheme.colorScheme.background,
                        )
                    )
                ),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .consumeWindowInsets(paddingValues)
                    .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal)),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = paddingValues.calculateTopPadding() + 10.dp)
                        .padding(horizontal = 16.dp),
                ) {
                    AnimatedContent(
                        targetState = state.selectedNotes.isNotEmpty(),
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "HeaderModeTransition",
                    ) { isSelecting ->
                        if (isSelecting) {
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                shape = RoundedCornerShape(26.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 12.dp),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(60.dp)
                                        .padding(horizontal = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    IconButton(onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        viewModel.onEvent(NotesEvent.ClearSelection)
                                    }) {
                                        Icon(Icons.Rounded.Close, stringResource(R.string.clear_selection_desc))
                                    }
                                    Text(
                                        text = "${state.selectedNotes.size} selected",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(start = 8.dp),
                                    )
                                    IconButton(onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        viewModel.onEvent(NotesEvent.SelectAllNotes)
                                    }) {
                                        Icon(Icons.Rounded.SelectAll, stringResource(R.string.select_all_desc))
                                    }
                                    val allPinned = state.selectedNotes.all { it.isPinned }
                                    IconButton(onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        viewModel.onEvent(NotesEvent.TogglePinSelectedNotes)
                                    }) {
                                        Icon(
                                            imageVector = if (allPinned) Icons.Outlined.PushPin else Icons.Rounded.PushPin,
                                            contentDescription = stringResource(R.string.toggle_pin_desc),
                                        )
                                    }
                                    IconButton(onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        notesPendingDeleteState.value = state.selectedNotes
                                    }) {
                                        Icon(
                                            imageVector = Icons.Rounded.Delete,
                                            contentDescription = stringResource(R.string.delete_selected_desc),
                                            tint = MaterialTheme.colorScheme.error,
                                        )
                                    }
                                }
                            }
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                // Top bar: Graphium pill + circular action icons
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Surface(
                                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                        shape = RoundedCornerShape(50),
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(7.dp),
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.GraphicEq,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(18.dp),
                                            )
                                            Text(
                                                text = "Graphium",
                                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                            )
                                        }
                                    }

                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        HeaderCircleIconButton(
                                            icon = if (settings.notesLayout == NotesLayout.GRID) Icons.Rounded.ViewAgenda else Icons.Rounded.GridView,
                                            description = stringResource(R.string.notes_layout_toggle),
                                            onClick = {
                                                val newLayout = if (settings.notesLayout == NotesLayout.GRID) NotesLayout.COLUMN else NotesLayout.GRID
                                                settingsViewModel.updateNotesLayout(newLayout)
                                            },
                                        )
                                        HeaderCircleIconButton(
                                            icon = Icons.Rounded.SwapVert,
                                            description = stringResource(R.string.sort_notes_desc),
                                            onClick = { showSortSheet = true },
                                        )
                                        HeaderCircleIconButton(
                                            icon = Icons.Rounded.Settings,
                                            description = stringResource(R.string.settings_desc),
                                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                            onClick = { navController.navigate(Screen.SettingsScreen.route) },
                                        )
                                    }
                                }

                                // Expressive Page Title + live counts
                                Column(modifier = Modifier.padding(horizontal = 4.dp)) {
                                    Text(
                                        text = stringResource(R.string.app_name),
                                        style = ExpressivePageTitleStyle,
                                        color = MaterialTheme.colorScheme.onBackground,
                                    )
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = buildString {
                                            append("${state.notes.size} notes")
                                            if (totalPinned > 0) append(" • $totalPinned pinned")
                                            if (totalReminders > 0) append(" • $totalReminders reminders")
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }

                                // Docked Pill Search Bar
                                OutlinedTextField(
                                    value = state.searchQuery,
                                    onValueChange = { viewModel.onEvent(NotesEvent.SearchNote(it)) },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(28.dp),
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Rounded.Search,
                                            contentDescription = stringResource(R.string.search_notes),
                                            tint = MaterialTheme.colorScheme.primary,
                                        )
                                    },
                                    trailingIcon = {
                                        if (state.searchQuery.isNotEmpty()) {
                                            IconButton(onClick = { viewModel.onEvent(NotesEvent.SearchNote("")) }) {
                                                Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.clear_selection_desc))
                                            }
                                        }
                                    },
                                    placeholder = { Text(stringResource(R.string.search_notes)) },
                                    singleLine = true,
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                                        unfocusedBorderColor = Color.Transparent,
                                        cursorColor = MaterialTheme.colorScheme.primary,
                                    ),
                                )

                                // Pill Filter Strip (All / Pinned / Reminders)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    NotesFilter.entries.forEach { filter ->
                                        val selected = activeFilter == filter
                                        Surface(
                                            onClick = { activeFilter = filter },
                                            shape = RoundedCornerShape(50),
                                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerLow,
                                            contentColor = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            ) {
                                                if (filter == NotesFilter.PINNED) {
                                                    Icon(Icons.Rounded.PushPin, contentDescription = null, modifier = Modifier.size(15.dp))
                                                } else if (filter == NotesFilter.REMINDERS) {
                                                    Icon(Icons.Rounded.NotificationsActive, contentDescription = null, modifier = Modifier.size(15.dp))
                                                }
                                                Text(
                                                    text = filter.label,
                                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                if (filteredNotes.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 24.dp, vertical = 32.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            shape = RoundedCornerShape(28.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(28.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(20.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    modifier = Modifier.size(64.dp),
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Rounded.Description,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.size(32.dp),
                                        )
                                    }
                                }
                                Text(
                                    text = if (state.searchQuery.isNotBlank()) "No matching notes" else "Capture your thoughts",
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                )
                                Text(
                                    text = if (state.searchQuery.isNotBlank()) {
                                        "Try a different search query or filter."
                                    } else {
                                        "Create rich Markdown notes, checklists, and reminders stored privately on your device."
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                )
                                if (state.searchQuery.isBlank() && activeFilter == NotesFilter.ALL) {
                                    Button(
                                        onClick = { navController.navigate(Screen.AddEditNoteScreen.route) },
                                        shape = RoundedCornerShape(50),
                                    ) {
                                        Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(8.dp))
                                        Text(stringResource(R.string.new_note), fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                } else {
                    LazyVerticalStaggeredGrid(
                        columns = StaggeredGridCells.Fixed(if (settings.notesLayout == NotesLayout.GRID) 2 else 1),
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            end = 16.dp,
                            top = 4.dp,
                            bottom = paddingValues.calculateBottomPadding() + 92.dp,
                        ),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalItemSpacing = 10.dp,
                    ) {
                        if (pinnedNotes.isNotEmpty()) {
                            item(span = StaggeredGridItemSpan.FullLine) {
                                Text(
                                    text = stringResource(R.string.pinned_header).uppercase(),
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 0.9.sp,
                                    ),
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(bottom = 4.dp, start = 6.dp),
                                )
                            }
                            items(
                                items = pinnedNotes,
                                key = { note -> note.id ?: note.hashCode() },
                            ) { note ->
                                NoteItem(
                                    note = note,
                                    markdownEnabled = settings.markdownEnabled,
                                    isSelected = state.selectedNotes.contains(note),
                                    modifier = Modifier.fillMaxWidth(),
                                    onNoteClick = {
                                        if (state.selectedNotes.isNotEmpty()) {
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            viewModel.onEvent(NotesEvent.ToggleSelection(note))
                                        } else {
                                            navController.navigate(openNoteRoute(note))
                                        }
                                    },
                                    onLongClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        viewModel.onEvent(NotesEvent.ToggleSelection(note))
                                    },
                                )
                            }
                        }

                        if (otherNotes.isNotEmpty()) {
                            if (pinnedNotes.isNotEmpty()) {
                                item(span = StaggeredGridItemSpan.FullLine) {
                                    Text(
                                        text = stringResource(R.string.others_header).uppercase(),
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 0.9.sp,
                                        ),
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(top = 12.dp, bottom = 4.dp, start = 6.dp),
                                    )
                                }
                            }
                            items(
                                items = otherNotes,
                                key = { note -> note.id ?: note.hashCode() },
                            ) { note ->
                                NoteItem(
                                    note = note,
                                    markdownEnabled = settings.markdownEnabled,
                                    isSelected = state.selectedNotes.contains(note),
                                    modifier = Modifier.fillMaxWidth(),
                                    onNoteClick = {
                                        if (state.selectedNotes.isNotEmpty()) {
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            viewModel.onEvent(NotesEvent.ToggleSelection(note))
                                        } else {
                                            navController.navigate(openNoteRoute(note))
                                        }
                                    },
                                    onLongClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        viewModel.onEvent(NotesEvent.ToggleSelection(note))
                                    },
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showSortSheet) {
        SortBottomSheet(
            currentSortOrder = state.sortOrder,
            onSortSelected = { viewModel.onEvent(NotesEvent.SortNotes(it)) },
            onDismiss = { showSortSheet = false },
        )
    }
}

@Composable
private fun HeaderCircleIconButton(
    icon: ImageVector,
    description: String,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerHigh,
    contentColor: Color = MaterialTheme.colorScheme.onSurface,
    onClick: () -> Unit,
) {
    Surface(
        shape = CircleShape,
        color = containerColor,
        modifier = Modifier.size(40.dp),
    ) {
        IconButton(onClick = onClick) {
            Icon(
                imageVector = icon,
                contentDescription = description,
                tint = contentColor,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}
