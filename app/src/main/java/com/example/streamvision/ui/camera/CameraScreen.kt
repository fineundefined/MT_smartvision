package com.example.streamvision.ui.camera

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.example.streamvision.data.model.CameraUiState
import com.example.streamvision.data.model.RegionRect

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CameraScreen(
    state: CameraUiState,
    onNewFrame: (ByteArray) -> Unit,
    onRegionSelected: (RegionRect) -> Unit,
    onOpenChats: () -> Unit
) {
    var dragStart by remember { mutableStateOf<Offset?>(null) }
    var dragEnd by remember { mutableStateOf<Offset?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("StreamVision – Camera") },
                actions = {
                    TextButton(onClick = onOpenChats) {
                        Text("Chats")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {

            if (state.errorMessage != null) {
                Text(
                    text = state.errorMessage,
                    color = MaterialTheme.colorScheme.error
                )
                Spacer(Modifier.height(8.dp))
            }

            if (state.isLoading) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .background(Color.Black, RoundedCornerShape(16.dp))
            ) {

                CameraPreviewWithFrames(
                    modifier = Modifier.matchParentSize(),
                    onFrame = onNewFrame
                )


                Canvas(
                    modifier = Modifier
                        .matchParentSize()
                        .pointerInput(Unit) {
                            detectDragGestures(
                                onDragStart = { offset ->
                                    dragStart = offset
                                    dragEnd = offset
                                },
                                onDrag = { _, delta ->
                                    dragEnd = dragEnd?.plus(delta)
                                },
                                onDragEnd = {
                                    val start = dragStart
                                    val end = dragEnd
                                    if (start != null && end != null) {
                                        val width = size.width
                                        val height = size.height

                                        val x1 = (minOf(start.x, end.x) / width).coerceIn(0f, 1f)
                                        val y1 = (minOf(start.y, end.y) / height).coerceIn(0f, 1f)
                                        val x2 = (maxOf(start.x, end.x) / width).coerceIn(0f, 1f)
                                        val y2 = (maxOf(start.y, end.y) / height).coerceIn(0f, 1f)

                                        onRegionSelected(
                                            RegionRect(x1, y1, x2, y2)
                                        )
                                    }
                                    dragStart = null
                                    dragEnd = null
                                },
                                onDragCancel = {
                                    dragStart = null
                                    dragEnd = null
                                }
                            )
                        }
                ) {
                    val start = dragStart
                    val end = dragEnd
                    if (start != null && end != null) {
                        val left = minOf(start.x, end.x)
                        val top = minOf(start.y, end.y)
                        val right = maxOf(start.x, end.x)
                        val bottom = maxOf(start.y, end.y)

                        drawRect(
                            color = Color.Green,
                            topLeft = Offset(left, top),
                            size = Size(right - left, bottom - top),
                            style = Stroke(width = 4f)
                        )
                    }
                }

                if (dragStart == null && dragEnd == null) {
                    Text(
                        text = "Drag to select region",
                        color = Color.White,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            Text(
                "Draw a rectangle on the preview. A new chat will be created for the selected object.",
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}
