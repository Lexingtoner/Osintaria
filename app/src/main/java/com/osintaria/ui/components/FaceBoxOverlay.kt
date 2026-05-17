package com.osintaria.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.osintaria.ar.TrackedFace
import com.osintaria.ui.theme.NeonCyan

@Composable
fun FaceBoxOverlay(
    trackedFaces: List<TrackedFace>,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val width = size.width
        val height = size.height

        trackedFaces.forEach { face ->
            val box = face.boundingBox
            
            // Convert normalized coordinates to pixel coordinates
            val left = box.left * width
            val top = box.top * height
            val right = box.right * width
            val bottom = box.bottom * height
            
            val rectWidth = right - left
            val rectHeight = bottom - top

            // Tactical corner brackets
            val cornerLength = 20.dp.toPx()
            val strokeWidth = 2.dp.toPx()
            val color = if (face.isLocked) NeonCyan else Color.White.copy(alpha = 0.5f)

            // Top-left
            drawLine(color, Offset(left, top), Offset(left + cornerLength, top), strokeWidth)
            drawLine(color, Offset(left, top), Offset(left, top + cornerLength), strokeWidth)

            // Top-right
            drawLine(color, Offset(right, top), Offset(right - cornerLength, top), strokeWidth)
            drawLine(color, Offset(right, top), Offset(right, top + cornerLength), strokeWidth)

            // Bottom-left
            drawLine(color, Offset(left, bottom), Offset(left + cornerLength, bottom), strokeWidth)
            drawLine(color, Offset(left, bottom), Offset(left, bottom - cornerLength), strokeWidth)

            // Bottom-right
            drawLine(color, Offset(right, bottom), Offset(right - cornerLength, bottom), strokeWidth)
            drawLine(color, Offset(right, bottom), Offset(right, bottom - cornerLength), strokeWidth)
            
            // Scanning scanline effect inside the box if locked
            if (face.isLocked) {
                drawRect(
                    color = NeonCyan.copy(alpha = 0.1f),
                    topLeft = Offset(left, top),
                    size = Size(rectWidth, rectHeight)
                )
            }
        }
    }
}
