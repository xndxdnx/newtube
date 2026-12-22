package com.newtube.ui.player.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp

@Composable
fun SeekBar(
    modifier: Modifier = Modifier,
    progress: Float,
    buffered: Float,
    interactive: Boolean = true,
    thick: Boolean,
    onSeek: (Float) -> Unit
) {
    //
    var dragging by remember { mutableStateOf(false) }
    var dragValue by remember { mutableFloatStateOf(0F) }
    var shown = if (dragging) dragValue else progress
    val accent = MaterialTheme.colorScheme.primary
    //
    val density = LocalDensity.current
    val touchHeight = 28.dp
    //
    Box(
        modifier = modifier
            .height(touchHeight)
            .then(
                if (interactive) {
                    Modifier
                        .pointerInput(Unit) {
                            detectTapGestures { offset ->
                                onSeek((offset.x / size.width).coerceIn(0f, 1f))
                            }
                        }
                        .pointerInput(Unit) {
                            detectHorizontalDragGestures(
                                onDragStart = { offset ->
                                    dragging = true
                                    dragValue = (offset.x / size.width).coerceIn(0f, 1f)
                                },
                                onDragEnd = {
                                    onSeek(dragValue)
                                    dragging = false
                                },
                                onDragCancel = {
                                    dragging = false
                                },
                                onHorizontalDrag = { change, _ ->
                                    dragValue = change.position.x.coerceIn(0f, 1f)
                                }
                            )
                        }
                    //
                } else Modifier
            )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
            ) {
                val trackHeight = (if (thick || dragging) 4.dp else 2.dp).toPx()

                val centerV = size.height / 2F

                val top = centerV - trackHeight / 2f
                drawRect(
                    color = Color.White.copy(alpha = 0.3f),
                    topLeft = Offset(0f, top),
                    size = Size(size.width, trackHeight)
                )
                drawRect(
                    color = Color.White.copy(alpha = 0.5f),
                    topLeft = Offset(0f, top),
                    size = Size(size.width * buffered.coerceIn(0f, 1f), trackHeight)
                )
                drawRect(
                    color = accent,
                    topLeft = Offset(0f, top),
                    size = Size(size.width * shown.coerceIn(0f, 1f), trackHeight)
                )
                if (dragging || thick) {
                    var radius = with(density) {
                        if (dragging) 8.dp else 6.dp
                    }
                    drawCircle(
                        color = accent,
                        radius = radius.value,
                        center = Offset(
                            x = size.width * shown.coerceIn(0f, 1f),
                            y = centerV
                        )
                    )

                }


            }
        }
    }


}