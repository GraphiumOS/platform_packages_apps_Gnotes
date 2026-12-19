/*
 * Copyright (c) 2026 Dhanush Sugganahalli <dhanush41230@gmail.com>
 * GraphiumOS Pixel-style Expressive Material 3 Editor redesign.
 * Licensed under GNU GPL v3.0.
 */

package com.graphium.notes.notes.presentation.addEditNote

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Animatable
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.LocalTextSelectionColors
import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.graphium.notes.R
import com.graphium.notes.notes.presentation.addEditNote.components.FormatToolbar
import com.graphium.notes.notes.presentation.addEditNote.components.ReminderDialog
import com.graphium.notes.notes.presentation.addEditNote.components.markdown.MarkdownField
import com.graphium.notes.notes.presentation.addEditNote.components.markdown.MarkdownFormatter
import com.graphium.notes.notes.presentation.util.formatToDateTime
import com.graphium.notes.settings.presentation.CustomColorDialog
import com.graphium.notes.ui.theme.NoteColorPalette
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddEditNoteScreen(
    navController: NavController,
    noteColor: Int?,
    isDarkTheme: Boolean,
    startInReadingMode: Boolean = false,
    markdownEnabled: Boolean = true,
    modifier: Modifier = Modifier,
    viewModel: AddEditNoteViewModel = hiltViewModel(),
) {
    val titleState = viewModel.noteTitle.value
    val contentState = viewModel.noteContent.value
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val snackbarHostState = remember { SnackbarHostState() }

    var isPreviewMode by remember { mutableStateOf(startInReadingMode) }
    var showMenu by remember { mutableStateOf(false) }
    var showInfoDialog by remember { mutableStateOf(false) }
    var showReminderDialog by remember { mutableStateOf(false) }

    var contentTextFieldValue by remember {
        mutableStateOf(
            androidx.compose.ui.text.input.TextFieldValue(text = contentState.text),
        )
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri ->
            uri?.let { viewModel.onEvent(AddEditNoteEvent.InsertImage(it.toString())) }
        },
    )

    val resolvedColorInt = remember(noteColor, viewModel.noteColor.value) {
        noteColor ?: viewModel.noteColor.value
    }

    val noteBackgroundAnimatable = remember { Animatable(Color(resolvedColorInt)) }
    val backgroundColor = noteBackgroundAnimatable.value
    val contentColor = if (backgroundColor.luminance() < 0.5f) Color.White else Color(0xFF0F172A)

    val noteColors = if (isDarkTheme) NoteColorPalette.Dark else NoteColorPalette.Light
    val contentFocusRequester = remember { FocusRequester() }
    val titleFocusRequester = remember { FocusRequester() }
    val interactionSource = remember { MutableInteractionSource() }
    val scope = rememberCoroutineScope()

    var showColorPicker by remember { mutableStateOf(false) }
    var showCustomColorDialog by remember { mutableStateOf(false) }
    var showFormatToolbar by remember { mutableStateOf(false) }
    val isEditingMode = !isPreviewMode

    val wordCount = remember(contentState.text) {
        contentState.text.split("\\s+".toRegex()).count { it.isNotBlank() }
    }

    Box(modifier = modifier) {
        LaunchedEffect(contentState.text) {
            if (contentState.text != contentTextFieldValue.text) {
                contentTextFieldValue = contentTextFieldValue.copy(text = contentState.text)
            }
        }

        LaunchedEffect(resolvedColorInt) {
            noteBackgroundAnimatable.animateTo(Color(resolvedColorInt))
        }

        LaunchedEffect(isDarkTheme) {
            viewModel.applyDefaultColor(isDarkTheme)
        }

        LaunchedEffect(key1 = true) {
            viewModel.eventFlow.collectLatest { event ->
                when (event) {
                    is AddEditNoteViewModel.UiEvent.ShowSnackbar -> {
                        val message = event.message ?: event.messageResId?.let { context.getString(it) } ?: "Unknown error"
                        snackbarHostState.showSnackbar(message = message)
                    }

                    is AddEditNoteViewModel.UiEvent.SavedNote -> {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        navController.navigateUp()
                    }
                }
            }
        }

        BackHandler {
            viewModel.onEvent(AddEditNoteEvent.SaveNote)
        }

        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            containerColor = backgroundColor,
            topBar = {
                TopAppBar(
                    title = {
                        Surface(
                            color = contentColor.copy(alpha = 0.10f),
                            shape = RoundedCornerShape(50),
                        ) {
                            Text(
                                text = if (isPreviewMode) "Reading • $wordCount w" else "Editing • $wordCount w",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = contentColor.copy(alpha = 0.85f),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                            )
                        }
                    },
                    navigationIcon = {
                        Surface(
                            shape = CircleShape,
                            color = contentColor.copy(alpha = 0.12f),
                            modifier = Modifier
                                .padding(start = 12.dp)
                                .size(42.dp),
                        ) {
                            IconButton(onClick = { viewModel.onEvent(AddEditNoteEvent.SaveNote) }) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = stringResource(R.string.go_back_desc),
                                    tint = contentColor,
                                )
                            }
                        }
                    },
                    actions = {
                        Surface(
                            shape = CircleShape,
                            color = contentColor.copy(alpha = 0.12f),
                            modifier = Modifier.size(42.dp),
                        ) {
                            IconButton(
                                onClick = {
                                    isPreviewMode = !isPreviewMode
                                    if (isPreviewMode) {
                                        showFormatToolbar = false
                                        showColorPicker = false
                                        showCustomColorDialog = false
                                    }
                                },
                            ) {
                                Icon(
                                    imageVector = if (isPreviewMode) Icons.Rounded.Visibility else Icons.Rounded.Edit,
                                    contentDescription = if (isPreviewMode) stringResource(R.string.reading_mode_desc) else stringResource(R.string.editing_mode_desc),
                                    tint = contentColor,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        val hasReminder = viewModel.noteReminderTime.value != null
                        Surface(
                            shape = CircleShape,
                            color = if (hasReminder) MaterialTheme.colorScheme.primary else contentColor.copy(alpha = 0.12f),
                            modifier = Modifier
                                .padding(end = 12.dp)
                                .size(42.dp),
                        ) {
                            IconButton(onClick = { showReminderDialog = true }) {
                                Icon(
                                    imageVector = if (hasReminder) Icons.Rounded.NotificationsActive else Icons.Rounded.Notifications,
                                    contentDescription = stringResource(R.string.set_reminder_desc),
                                    tint = if (hasReminder) MaterialTheme.colorScheme.onPrimary else contentColor,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent,
                        scrolledContainerColor = Color.Transparent,
                    ),
                )
            },
            bottomBar = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .imePadding()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    AnimatedVisibility(
                        visible = showFormatToolbar && isEditingMode && markdownEnabled,
                        enter = slideInVertically { it / 2 } + fadeIn(),
                        exit = slideOutVertically { it / 2 } + fadeOut(),
                    ) {
                        FormatToolbar(
                            contentColor = contentColor,
                            onFormatClick = { format ->
                                contentTextFieldValue = MarkdownFormatter.injectMarkdown(format, contentTextFieldValue)
                                viewModel.onEvent(AddEditNoteEvent.EnteredContent(contentTextFieldValue.text))
                            },
                        )
                    }

                    // Expressive Floating Action Toolbar Pill
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = contentColor.copy(alpha = 0.12f),
                        modifier = Modifier.wrapContentWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            if (isEditingMode) {
                                IconButton(onClick = { showColorPicker = true }) {
                                    Icon(
                                        imageVector = Icons.Rounded.Palette,
                                        contentDescription = stringResource(R.string.change_color_desc),
                                        tint = contentColor,
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        photoPickerLauncher.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                                        )
                                    },
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Image,
                                        contentDescription = stringResource(R.string.add_image_desc),
                                        tint = contentColor,
                                    )
                                }
                                if (markdownEnabled) {
                                    Surface(
                                        shape = CircleShape,
                                        color = if (showFormatToolbar) contentColor.copy(alpha = 0.22f) else Color.Transparent,
                                    ) {
                                        IconButton(onClick = { showFormatToolbar = !showFormatToolbar }) {
                                            Icon(
                                                imageVector = Icons.Rounded.TextFields,
                                                contentDescription = stringResource(R.string.format_text_desc),
                                                tint = contentColor,
                                            )
                                        }
                                    }
                                }
                            }
                            Box {
                                IconButton(onClick = { showMenu = true }) {
                                    Icon(
                                        imageVector = Icons.Rounded.MoreVert,
                                        contentDescription = stringResource(R.string.more_options_desc),
                                        tint = contentColor,
                                    )
                                }
                                DropdownMenu(
                                    expanded = showMenu,
                                    onDismissRequest = { showMenu = false },
                                ) {
                                    DropdownMenuItem(
                                        text = { Text(stringResource(R.string.note_info)) },
                                        onClick = {
                                            showMenu = false
                                            showInfoDialog = true
                                        },
                                        leadingIcon = { Icon(Icons.Rounded.Info, contentDescription = null) },
                                    )
                                    DropdownMenuItem(
                                        text = { Text(stringResource(R.string.share_note)) },
                                        onClick = {
                                            showMenu = false
                                            val sendIntent = Intent().apply {
                                                action = Intent.ACTION_SEND
                                                putExtra(Intent.EXTRA_TITLE, titleState.text)
                                                putExtra(Intent.EXTRA_TEXT, "${titleState.text}\n\n${contentState.text}")
                                                type = "text/plain"
                                            }
                                            context.startActivity(Intent.createChooser(sendIntent, "Share note via"))
                                        },
                                        leadingIcon = { Icon(Icons.Rounded.Share, contentDescription = null) },
                                    )
                                }
                            }
                        }
                    }
                }
            },
        ) { paddingValues ->
            CompositionLocalProvider(
                LocalContentColor provides contentColor,
                LocalTextSelectionColors provides TextSelectionColors(
                    handleColor = contentColor,
                    backgroundColor = contentColor.copy(alpha = 0.35f),
                ),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Transparent)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                        ) {
                            if (isEditingMode) {
                                contentFocusRequester.requestFocus()
                            }
                        }
                        .padding(paddingValues)
                        .consumeWindowInsets(paddingValues)
                        .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))
                        .padding(horizontal = 20.dp, vertical = 8.dp),
                ) {
                    MarkdownField(
                        titleText = titleState.text,
                        contentTextFieldValue = contentTextFieldValue,
                        contentColor = contentColor,
                        isPreviewMode = isPreviewMode,
                        markdownEnabled = markdownEnabled,
                        interactionSource = interactionSource,
                        contentFocusRequester = contentFocusRequester,
                        titleFocusRequester = titleFocusRequester,
                        onTitleChange = { viewModel.onEvent(AddEditNoteEvent.EnteredTitle(it)) },
                        onTitleFocusChange = { viewModel.onEvent(AddEditNoteEvent.ChangeTitleFocus(it)) },
                        onContentChange = {
                            contentTextFieldValue = it
                            viewModel.onEvent(AddEditNoteEvent.EnteredContent(it.text))
                        },
                        onContentFocusChange = {
                            viewModel.onEvent(AddEditNoteEvent.ChangeContentFocus(it))
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                    )
                }
            }
        }

        if (showColorPicker) {
            ModalBottomSheet(
                onDismissRequest = { showColorPicker = false },
                containerColor = MaterialTheme.colorScheme.surfaceContainer,
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            ) {
                Column(modifier = Modifier.padding(bottom = 32.dp)) {
                    Text(
                        text = stringResource(R.string.color_label),
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
                    )

                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        item {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(50.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer)
                                    .clickable {
                                        showColorPicker = false
                                        showCustomColorDialog = true
                                    },
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = stringResource(R.string.custom_color),
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                )
                            }
                        }

                        items(noteColors) { color ->
                            val colorInt = remember(color) { color.toArgb() }
                            val isSelected = viewModel.noteColor.value == colorInt
                            val scale by animateFloatAsState(
                                targetValue = if (isSelected) 1.15f else 1f,
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioMediumBouncy,
                                    stiffness = Spring.StiffnessMedium,
                                ),
                                label = "scale",
                            )
                            val checkTint = if (color.luminance() < 0.5f) Color.White else Color.Black
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(50.dp)
                                    .graphicsLayer {
                                        scaleX = scale
                                        scaleY = scale
                                    }
                                    .shadow(if (isSelected) 6.dp else 2.dp, CircleShape)
                                    .clip(CircleShape)
                                    .background(color)
                                    .border(
                                        width = if (isSelected) 2.5.dp else 1.dp,
                                        color = if (isSelected) MaterialTheme.colorScheme.primary else checkTint.copy(alpha = 0.2f),
                                        shape = CircleShape,
                                    )
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = ripple(bounded = true),
                                    ) {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        scope.launch {
                                            noteBackgroundAnimatable.animateTo(
                                                targetValue = Color(colorInt),
                                                animationSpec = tween(durationMillis = 400),
                                            )
                                        }
                                        viewModel.onEvent(AddEditNoteEvent.ChangeColor(colorInt))
                                    },
                            ) {
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = stringResource(R.string.selected_desc),
                                        tint = checkTint,
                                        modifier = Modifier.size(22.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        if (showInfoDialog) {
            val createdAt = viewModel.noteTimestamp.value
            val dateString = remember(createdAt) { createdAt?.formatToDateTime() ?: "Not saved yet" }
            val charCount = remember(contentState.text) { contentState.text.length }
            AlertDialog(
                onDismissRequest = { showInfoDialog = false },
                icon = { Icon(Icons.Rounded.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
                title = { Text(text = stringResource(R.string.note_info), fontWeight = FontWeight.Bold) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.weight(1f),
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text("$wordCount", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.primary)
                                    Text("Words", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.weight(1f),
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text("$charCount", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.primary)
                                    Text("Characters", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                        Text(
                            text = stringResource(R.string.created_label, dateString),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
                confirmButton = {
                    Button(onClick = { showInfoDialog = false }) {
                        Text(stringResource(R.string.ok))
                    }
                },
            )
        }

        if (showReminderDialog) {
            ReminderDialog(
                reminderTime = viewModel.noteReminderTime.value,
                repeatInterval = viewModel.noteRepeatInterval.value,
                repeatUnit = viewModel.noteRepeatUnit.value,
                onReminderSet = { time, interval, unit ->
                    viewModel.onEvent(AddEditNoteEvent.SetReminder(time, interval, unit))
                },
                onDismiss = { showReminderDialog = false },
                backgroundColor = MaterialTheme.colorScheme.surfaceContainer,
                contentColor = MaterialTheme.colorScheme.onSurface,
            )
        }

        if (showCustomColorDialog) {
            CustomColorDialog(
                initialColor = backgroundColor,
                onConfirm = { color ->
                    val colorInt = color.toArgb()
                    scope.launch {
                        noteBackgroundAnimatable.animateTo(
                            targetValue = Color(colorInt),
                            animationSpec = tween(durationMillis = 400),
                        )
                    }
                    viewModel.onEvent(AddEditNoteEvent.ChangeColor(colorInt))
                    showCustomColorDialog = false
                    showColorPicker = false
                },
                onDismiss = { showCustomColorDialog = false },
            )
        }
    }
}
