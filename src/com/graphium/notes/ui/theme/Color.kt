/*
 * Copyright (c) 2026 Dhanush Sugganahalli <dhanush41230@gmail.com>
 * GraphiumOS refined expressive note card palette.
 * Licensed under GNU GPL v3.0.
 */

package com.graphium.notes.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb

val DefaultDark = Color(0xFF101B2D)
val DefaultLight = Color(0xFFFFFFFF)

val RedLight = Color(0xFFFECDD3)
val OrangeLight = Color(0xFFFED7AA)
val YellowLight = Color(0xFFFEF08A)
val GreenLight = Color(0xFFBBF7D0)
val TealLight = Color(0xFF99F6E4)
val BlueLight = Color(0xFFBAE6FD)
val DarkBlueLight = Color(0xFFC7D2FE)
val PurpleLight = Color(0xFFE9D5FF)
val PinkLight = Color(0xFFFBCFE8)
val BrownLight = Color(0xFFE7D3C1)
val GrayLight = Color(0xFFE2E8F0)

val RedDark = Color(0xFF4C1D24)
val OrangeDark = Color(0xFF4A2B13)
val YellowDark = Color(0xFF473E14)
val GreenDark = Color(0xFF163B27)
val TealDark = Color(0xFF113B38)
val BlueDark = Color(0xFF12334D)
val DarkBlueDark = Color(0xFF1B2B52)
val PurpleDark = Color(0xFF331F4E)
val PinkDark = Color(0xFF4A1B38)
val BrownDark = Color(0xFF3B281B)
val GrayDark = Color(0xFF1E293B)

val LightNoteColors = listOf(
    DefaultLight,
    RedLight,
    OrangeLight,
    YellowLight,
    GreenLight,
    TealLight,
    BlueLight,
    DarkBlueLight,
    PurpleLight,
    PinkLight,
    BrownLight,
    GrayLight,
)

val DarkNoteColors = listOf(
    DefaultDark,
    RedDark,
    OrangeDark,
    YellowDark,
    GreenDark,
    TealDark,
    BlueDark,
    DarkBlueDark,
    PurpleDark,
    PinkDark,
    BrownDark,
    GrayDark,
)

object NoteColorPalette {
    val Light = LightNoteColors
    val Dark = DarkNoteColors
}

/** Colors a note has when nobody chose one: the plain page (light or dark) and the widget's. */
fun isDefaultNoteColor(argb: Int): Boolean =
    argb == DefaultLight.toArgb() ||
        argb == DefaultDark.toArgb() ||
        argb == 0xFF000000.toInt() ||
        argb == 0xFFF5F5F5.toInt()

/**
 * A color of the palette for the current theme that is picked from [seed] (the note's id, or a
 * random number for a new note): the same seed always gives the same color, so a note keeps it.
 * The plain first color is left out. The palettes are pastel in light and deep in dark, so the
 * text color (white or black, by contrast) stays readable on any of them.
 */
fun autoNoteColor(seed: Int, isDark: Boolean): Color {
    val palette = if (isDark) DarkNoteColors else LightNoteColors
    val colors = palette.size - 1
    return palette[1 + Math.floorMod(seed * -1640531535, colors)]
}

/** The color to show for a note whose stored color is [argb]: a default one is replaced. */
fun noteDisplayColor(argb: Int, seed: Int, isDark: Boolean): Color =
    if (isDefaultNoteColor(argb)) autoNoteColor(seed, isDark) else Color(argb)
