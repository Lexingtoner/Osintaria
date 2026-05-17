package com.osintaria.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.EaseInOutSine
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.osintaria.domain.model.RecognitionResult
import com.osintaria.domain.model.Subject
import com.osintaria.ui.theme.AppTypography
import com.osintaria.ui.theme.NeonCyan
import com.osintaria.ui.theme.OnSurface
import com.osintaria.ui.theme.OnSurfaceVariant
import com.osintaria.ui.theme.Outline
import com.osintaria.ui.theme.SurfaceContainerHigh

@Composable
fun ArInfoPanel(
    subject: Subject,
    result: RecognitionResult,
    bioText: String,
    isBioStreaming: Boolean,
    onViewFull: () -> Unit,
    modifier: Modifier = Modifier
) {
    val glowAlpha by rememberInfiniteTransition(label = "glow").animateFloat(
        initialValue = 0.25f, targetValue = 0.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glowAlpha"
    )

    AnimatedVisibility(
        visible = true,
        enter = fadeIn(tween(300)) + scaleIn(initialScale = 0.92f, animationSpec = tween(300)),
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .drawBehind {
                    // Outer neon glow ring
                    drawRoundRect(
                        color = NeonCyan.copy(alpha = glowAlpha * 0.3f),
                        cornerRadius = CornerRadius(16.dp.toPx()),
                        style = Stroke(width = 8.dp.toPx())
                    )
                }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                Color(0x990A192F),  // 60% deep navy
                                Color(0x80121414)   // 50% surface
                            ),
                            start = Offset(0f, 0f),
                            end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
                        )
                    )
                    .border(
                        width = 1.dp,
                        brush = Brush.linearGradient(
                            colors = listOf(Color(0x1AFFFFFF), Color(0x05FFFFFF))
                        ),
                        shape = RoundedCornerShape(16.dp)
                    )
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // ── Header Row ──
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusPill(label = "TARGET ACQUIRED", isActive = true)
                    ConfidenceBadge(confidence = result.confidence)
                }

                // ── Profile Row ──
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(SurfaceContainerHigh)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = subject.name.uppercase(),
                            style = AppTypography.headlineMedium,
                            color = OnSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = subject.role.uppercase(),
                            style = AppTypography.labelMedium,
                            color = Outline
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = subject.lastLocation.uppercase(),
                            style = AppTypography.labelSmall,
                            color = OnSurfaceVariant
                        )
                    }
                }

                HorizontalDivider(color = Color(0x1AFFFFFF), thickness = 1.dp)

                // ── AI Synopsis (streaming) ──
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "AI SYNOPSIS",
                        style = AppTypography.labelSmall,
                        color = Outline
                    )
                    Text(
                        text = bioText + if (isBioStreaming) "█" else "",  // blinking cursor
                        style = AppTypography.bodyMedium,
                        color = OnSurfaceVariant
                    )
                }

                // ── Action Button ──
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(40.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0x1400E5FF))
                        .border(1.dp, NeonCyan.copy(alpha = 0.3f), RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "VIEW FULL INTEL",
                        style = AppTypography.labelMedium,
                        color = NeonCyan
                    )
                }
            }
        }
    }
}

@Composable
private fun StatusPill(label: String, isActive: Boolean) {
    val breathAlpha by rememberInfiniteTransition(label = "breath").animateFloat(
        initialValue = 1f, targetValue = 0.4f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "breathAlpha"
    )
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(Color(0x1400E5FF))
            .border(1.dp, NeonCyan.copy(alpha = 0.3f), RoundedCornerShape(999.dp))
            .padding(horizontal = 8.dp, vertical = 3.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(NeonCyan.copy(alpha = if (isActive) breathAlpha else 0.3f))
        )
        Text(label, style = AppTypography.labelSmall, color = NeonCyan)
    }
}

@Composable
private fun ConfidenceBadge(confidence: Float) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(4.dp))
            .background(SurfaceContainerHigh)
            .border(1.dp, Color(0x0DFFFFFF), RoundedCornerShape(4.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            text = "${(confidence * 100).toInt()}% MATCH",
            style = AppTypography.labelMedium,
            color = NeonCyan
        )
    }
}
