package com.osintaria.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.osintaria.ui.theme.AppTypography
import com.osintaria.ui.theme.DeepSurface
import com.osintaria.ui.theme.NeonCyan

enum class NeonButtonStyle {
    PRIMARY,
    GHOST,
    SECONDARY
}

@Composable
fun NeonButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: NeonButtonStyle = NeonButtonStyle.PRIMARY,
    enabled: Boolean = true
) {
    val backgroundColor = when (style) {
        NeonButtonStyle.PRIMARY -> if (enabled) NeonCyan else NeonCyan.copy(alpha = 0.3f)
        NeonButtonStyle.GHOST -> Color.Transparent
        NeonButtonStyle.SECONDARY -> DeepSurface
    }

    val borderColor = when (style) {
        NeonButtonStyle.PRIMARY -> Color.Transparent
        NeonButtonStyle.GHOST -> if (enabled) NeonCyan else NeonCyan.copy(alpha = 0.3f)
        NeonButtonStyle.SECONDARY -> NeonCyan.copy(alpha = 0.5f)
    }

    val textColor = when (style) {
        NeonButtonStyle.PRIMARY -> if (enabled) DeepSurface else DeepSurface.copy(alpha = 0.5f)
        NeonButtonStyle.GHOST -> if (enabled) NeonCyan else NeonCyan.copy(alpha = 0.3f)
        NeonButtonStyle.SECONDARY -> if (enabled) NeonCyan else NeonCyan.copy(alpha = 0.3f)
    }

    val glowColor = when (style) {
        NeonButtonStyle.PRIMARY -> if (enabled) NeonCyan.copy(alpha = 0.4f) else Color.Transparent
        NeonButtonStyle.GHOST -> if (enabled) NeonCyan.copy(alpha = 0.2f) else Color.Transparent
        NeonButtonStyle.SECONDARY -> if (enabled) NeonCyan.copy(alpha = 0.3f) else Color.Transparent
    }

    Box(
        modifier = modifier
            .shadow(
                elevation = if (enabled && style == NeonButtonStyle.PRIMARY) 10.dp else 0.dp,
                shape = RoundedCornerShape(8.dp),
                spotColor = glowColor
            )
            .clip(RoundedCornerShape(8.dp))
            .background(backgroundColor)
            .border(
                width = 1.dp,
                color = borderColor,
                shape = RoundedCornerShape(8.dp)
            )
            .defaultMinSize(minHeight = 48.dp)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 24.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = AppTypography.labelMedium,
            color = textColor
        )
    }
}

@Composable
fun NeonGhostButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    NeonButton(
        text = label,
        onClick = onClick,
        modifier = modifier,
        style = NeonButtonStyle.GHOST,
        enabled = enabled
    )
}
