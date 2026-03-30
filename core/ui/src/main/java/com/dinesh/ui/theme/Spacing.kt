package com.dinesh.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * FinTrackPro spacing scale — 4dp base grid.
 * Access via [LocalSpacing].current inside composables.
 */
@Immutable
data class Spacing(
    val xxs:    Dp =  2.dp,
    val xs:     Dp =  4.dp,
    val sm:     Dp =  8.dp,
    val md:     Dp = 12.dp,
    val base:   Dp = 16.dp,
    val lg:     Dp = 24.dp,
    val xl:     Dp = 32.dp,
    val xxl:    Dp = 48.dp,
    val xxxl:   Dp = 64.dp,
)

val LocalSpacing = staticCompositionLocalOf { Spacing() }
