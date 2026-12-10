package com.meshchat.ui.components

import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.hazeChild

/** Height the floating nav bar takes at the bottom; top-level lists pad their end by this. */
val LocalNavClearance = compositionLocalOf { 0.dp }

/**
 * Liquid glass for the floating nav bar only: Haze frost (real blur on Android 12+,
 * tinted scrim below), a faint diagonal sheen, and a specular rim that is brightest
 * at the top-left. MeshChat is dark-only, so the rim stays low-key.
 */
fun Modifier.liquidGlass(state: HazeState, shape: Shape, base: Color): Modifier = this
    .clip(shape)
    .hazeChild(state, shape, HazeStyle(tint = base.copy(alpha = 0.64f), blurRadius = 22.dp, noiseFactor = 0.04f))
    .drawWithContent {
        drawRect(
            Brush.linearGradient(listOf(Color.White.copy(alpha = 0.07f), Color.Transparent), Offset.Zero, Offset(size.width * 0.6f, size.height)),
        )
        drawContent()
        drawOutline(
            shape.createOutline(size, layoutDirection, this),
            Brush.linearGradient(
                listOf(Color.White.copy(alpha = 0.30f), Color.White.copy(alpha = 0.06f), Color.White.copy(alpha = 0.12f)),
                Offset.Zero, Offset(size.width, size.height),
            ),
            style = Stroke(width = 1.dp.toPx()),
        )
    }
