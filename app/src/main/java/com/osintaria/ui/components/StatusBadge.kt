package com.osintaria.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.osintaria.ui.theme.AppTypography
import com.osintaria.ui.theme.ErrorRed
import com.osintaria.ui.theme.NeonCyan
import com.osintaria.ui.theme.OnSurfaceVariant
import com.osintaria.ui.theme.OutlineVariant

enum class BadgeType {
    MATCH,
    NO_MATCH,
    PROCESSING,
    CONFIDENCE
}

@Composable
fun StatusBadge(
    text: String,
    type: BadgeType = BadgeType.MATCH,
    modifier: Modifier = Modifier
) {
    val (backgroundColor, borderColor, textColor) = when (type) {
        BadgeType.MATCH -> Triple(
            NeonCyan.copy(alpha = 0.1f),
            NeonCyan.copy(alpha = 0.3f),
            NeonCyan
        )
        BadgeType.NO_MATCH -> Triple(
            ErrorRed.copy(alpha = 0.1f),
            ErrorRed.copy(alpha = 0.3f),
            ErrorRed
        )
        BadgeType.PROCESSING -> Triple(
            Color.White.copy(alpha = 0.05f),
            OutlineVariant.copy(alpha = 0.3f),
            OnSurfaceVariant
        )
        BadgeType.CONFIDENCE -> Triple(
            Color.White.copy(alpha = 0.05f),
            Color.White.copy(alpha = 0.1f),
            OnSurfaceVariant
        )
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(4.dp))
            .background(backgroundColor)
            .border(
                width = 1.dp,
                color = borderColor,
                shape = RoundedCornerShape(4.dp)
            )
            .padding(horizontal = 8.dp, vertical = 2.dp)
    ) {
        Text(
            text = text,
            style = AppTypography.labelSmall,
            color = textColor
        )
    }
}
