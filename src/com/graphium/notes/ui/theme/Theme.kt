/*
 * Copyright (c) 2026 Dhanush Sugganahalli <dhanush41230@gmail.com>
 * GraphiumOS Expressive Material 3 theme redesign.
 * Licensed under GNU GPL v3.0.
 */

package com.graphium.notes.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.graphium.notes.settings.domain.model.Settings
import com.graphium.notes.settings.domain.model.ThemeMode
import com.materialkolor.dynamicColorScheme

// GraphiumOS Oceanic/Sky dark color scheme
private val GraphiumDarkColorScheme = darkColorScheme(
    primary = Color(0xFF38BDF8),
    onPrimary = Color(0xFF06263A),
    primaryContainer = Color(0xFF0C4A6E),
    onPrimaryContainer = Color(0xFFE0F2FE),
    secondary = Color(0xFF7DD3FC),
    onSecondary = Color(0xFF082F49),
    secondaryContainer = Color(0xFF153448),
    onSecondaryContainer = Color(0xFFBAE6FD),
    tertiary = Color(0xFFA7F3D0),
    onTertiary = Color(0xFF064E3B),
    tertiaryContainer = Color(0xFF14532D),
    onTertiaryContainer = Color(0xFFD1FAE5),
    background = Color(0xFF060B14),
    onBackground = Color(0xFFE6EDF3),
    surface = Color(0xFF0B1220),
    onSurface = Color(0xFFE6EDF3),
    surfaceVariant = Color(0xFF162436),
    onSurfaceVariant = Color(0xFF94A3B8),
    surfaceContainerLowest = Color(0xFF04080F),
    surfaceContainerLow = Color(0xFF0B1220),
    surfaceContainer = Color(0xFF101B2D),
    surfaceContainerHigh = Color(0xFF162438),
    surfaceContainerHighest = Color(0xFF1E3048),
    outline = Color(0xFF334155),
    outlineVariant = Color(0xFF1E2E45),
    error = Color(0xFFF87171),
    onError = Color(0xFF450A0A),
    errorContainer = Color(0xFF7F1D1D),
    onErrorContainer = Color(0xFFFEE2E2),
)

// GraphiumOS clean light color scheme
private val GraphiumLightColorScheme = lightColorScheme(
    primary = Color(0xFF006494),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFCBE6FF),
    onPrimaryContainer = Color(0xFF001E30),
    secondary = Color(0xFF0284C7),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFE0F2FE),
    onSecondaryContainer = Color(0xFF0C4A6E),
    tertiary = Color(0xFF0D9488),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFCCFBF1),
    onTertiaryContainer = Color(0xFF134E4A),
    background = Color(0xFFF3F4F8),
    onBackground = Color(0xFF0F172A),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF0F172A),
    surfaceVariant = Color(0xFFE2E8F0),
    onSurfaceVariant = Color(0xFF475569),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF8FAFC),
    surfaceContainer = Color(0xFFEEF2F7),
    surfaceContainerHigh = Color(0xFFE5ECF4),
    surfaceContainerHighest = Color(0xFFDCE5F0),
    outline = Color(0xFF94A3B8),
    outlineVariant = Color(0xFFCBD5E1),
    error = Color(0xFFDC2626),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFEE2E2),
    onErrorContainer = Color(0xFF7F1D1D),
)

private val GraphiumShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp),
)

enum class GraphiumIconTone {
    PRIMARY,
    SECONDARY,
    TERTIARY,
    ERROR,
}

fun ColorScheme.iconToneColors(tone: GraphiumIconTone): Pair<Color, Color> = when (tone) {
    GraphiumIconTone.PRIMARY -> primaryContainer to onPrimaryContainer
    GraphiumIconTone.SECONDARY -> secondaryContainer to onSecondaryContainer
    GraphiumIconTone.TERTIARY -> tertiaryContainer to onTertiaryContainer
    GraphiumIconTone.ERROR -> errorContainer to onErrorContainer
}

fun segmentedGroupShape(isFirst: Boolean, isLast: Boolean): Shape = when {
    isFirst && isLast -> RoundedCornerShape(24.dp)
    isFirst -> RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp, bottomStart = 6.dp, bottomEnd = 6.dp)
    isLast -> RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp, bottomStart = 24.dp, bottomEnd = 24.dp)
    else -> RoundedCornerShape(6.dp)
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun OpenNotesTheme(
    settings: Settings,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val systemInDarkTheme = isSystemInDarkTheme()

    val isDarkTheme = when (settings.themeMode) {
        ThemeMode.SYSTEM -> systemInDarkTheme
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val initialColorScheme = when {
        settings.dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val scheme = if (isDarkTheme) {
                dynamicDarkColorScheme(context)
            } else {
                dynamicLightColorScheme(context)
            }
            scheme.copy(
                secondaryContainer = scheme.primaryContainer,
                onSecondaryContainer = scheme.onPrimaryContainer,
            )
        }
        settings.colorScheme != 0L -> {
            val seedColor = Color(settings.colorScheme)
            dynamicColorScheme(seedColor, isDark = isDarkTheme, isAmoled = isDarkTheme && settings.blackTheme)
        }
        else -> {
            if (isDarkTheme) GraphiumDarkColorScheme else GraphiumLightColorScheme
        }
    }

    val colorScheme = if (isDarkTheme && settings.blackTheme) {
        initialColorScheme.copy(
            background = Color.Black,
            surface = Color.Black,
            surfaceVariant = Color(0xFF181818),
            surfaceContainerLowest = Color.Black,
            surfaceContainerLow = Color(0xFF080808),
            surfaceContainer = Color(0xFF111111),
            surfaceContainerHigh = Color(0xFF181818),
            surfaceContainerHighest = Color(0xFF222222),
            outlineVariant = Color(0xFF2C2C2C),
        )
    } else {
        initialColorScheme
    }

    MaterialExpressiveTheme(
        colorScheme = colorScheme,
        typography = Apptypography,
        shapes = GraphiumShapes,
        content = content,
    )
}
