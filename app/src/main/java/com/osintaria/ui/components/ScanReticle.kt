package com.osintaria.ui.components

import androidx.compose.animation.core.EaseInOutSine
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.osintaria.ui.theme.NeonCyan

@Composable
fun ScanReticle(
    modifier: Modifier = Modifier,
    size: Int = 120
) {
    val infiniteTransition = rememberInfiniteTransition(label = "reticle_anim")

    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = EaseInOutSine),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation"
    )

    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    Box(
        modifier = modifier
            .size((size.toFloat() * pulseScale).dp)
            .graphicsLayer { rotationZ = rotation }
            .drawBehind {
                val drawSize = this.size
                val radius = drawSize.width / 2
                // Outer ring
                drawCircle(
                    color = NeonCyan.copy(alpha = 0.5f),
                    radius = radius,
                    style = Stroke(width = 2.dp.toPx())
                )
                
                // Inner crosshairs
                val crosshairLength = radius * 0.3f
                val strokeWidthPx = 2.dp.toPx()
                
                drawLine(
                    color = NeonCyan.copy(alpha = 0.5f),
                    start = Offset(radius, 0f),
                    end = Offset(radius, crosshairLength),
                    strokeWidth = strokeWidthPx
                )
                drawLine(
                    color = NeonCyan.copy(alpha = 0.5f),
                    start = Offset(radius, drawSize.height - crosshairLength),
                    end = Offset(radius, drawSize.height),
                    strokeWidth = strokeWidthPx
                )
                drawLine(
                    color = NeonCyan.copy(alpha = 0.5f),
                    start = Offset(0f, radius),
                    end = Offset(crosshairLength, radius),
                    strokeWidth = strokeWidthPx
                )
                drawLine(
                    color = NeonCyan.copy(alpha = 0.5f),
                    start = Offset(drawSize.width - crosshairLength, radius),
                    end = Offset(drawSize.width, radius),
                    strokeWidth = strokeWidthPx
                )
            },
        contentAlignment = Alignment.Center
    ) {
        // Center dot
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(NeonCyan)
        )
    }
}
