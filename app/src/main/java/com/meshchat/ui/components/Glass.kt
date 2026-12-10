package com.meshchat.ui.components

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.glass.GlassStyle
import dev.chrisbanes.haze.glass.hazeGlass

/** Height the floating nav bar takes at the bottom; top-level lists pad their end by this. */
val LocalNavClearance = compositionLocalOf { 0.dp }

/**
 * Liquid glass for the floating nav bar only, via Haze Glass: the rim refracts the
 * content scrolling underneath, the centre stays flat, with frost, tint and a specular
 * edge. Devices without RenderEffect support get the opaque fallback colour.
 */
fun Modifier.liquidGlass(state: HazeState, shape: RoundedCornerShape, base: Color): Modifier = hazeGlass(
    input = HazeInput.Sources(state),
    style = GlassStyle.regular.then {
        shape(shape)
        tint(base.copy(alpha = 0.34f))
        fallbackColor(base.copy(alpha = 0.95f))
    },
)
