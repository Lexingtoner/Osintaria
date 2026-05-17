package com.osintaria.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.PersonOff
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.osintaria.ui.theme.AppTypography
import com.osintaria.ui.theme.ErrorRed
import com.osintaria.ui.theme.NeonCyan
import com.osintaria.ui.theme.OnSurface
import com.osintaria.ui.theme.OutlineVariant
import com.osintaria.ui.theme.SurfaceContainerHigh
import com.osintaria.ui.theme.SurfaceContainerHighest

data class SubjectCardData(
    val id: String,
    val name: String,
    val location: String,
    val time: String,
    val matchStatus: MatchStatus,
    val confidence: String? = null,
    val imageUrl: String? = null
)

sealed class MatchStatus {
    data object Match : MatchStatus()
    data object NoMatch : MatchStatus()
    data object Processing : MatchStatus()
}

@Composable
fun SubjectCard(
    subject: SubjectCardData,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isMatch = subject.matchStatus is MatchStatus.Match
    val isNoMatch = subject.matchStatus is MatchStatus.NoMatch
    
    val cardAlpha = when {
        isMatch -> 0.6f
        isNoMatch -> 0.4f
        else -> 0.6f
    }
    
    val borderColor = when {
        isMatch -> NeonCyan.copy(alpha = 0.1f)
        isNoMatch -> ErrorRed.copy(alpha = 0.1f)
        else -> Color.White.copy(alpha = 0.1f)
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 8.dp,
                shape = RoundedCornerShape(12.dp),
                spotColor = Color(0x80000000)
            )
            .clip(RoundedCornerShape(12.dp))
            .background(SurfaceContainerHigh.copy(alpha = cardAlpha))
            .border(
                width = 1.dp,
                color = borderColor,
                shape = RoundedCornerShape(12.dp)
            )
            .clickable(onClick = onClick)
            .padding(12.dp)
    ) {
        // Light simulation effect
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.2f),
                            Color.Transparent
                        )
                    ),
                    shape = RoundedCornerShape(12.dp)
                )
        )
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Thumbnail
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(SurfaceContainerHighest)
                    .border(
                        width = 1.dp,
                        color = Color.White.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(8.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (!subject.imageUrl.isNullOrEmpty()) {
                    AsyncImage(
                        model = subject.imageUrl,
                        contentDescription = subject.name,
                        modifier = Modifier
                            .matchParentSize()
                            .clip(RoundedCornerShape(8.dp)),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.PersonOff,
                        contentDescription = "Unknown",
                        tint = OutlineVariant.copy(alpha = 0.5f),
                        modifier = Modifier.size(32.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Details
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = subject.name,
                    style = AppTypography.headlineSmall,
                    color = if (isNoMatch) OutlineVariant else OnSurface
                )

                Row(
                    modifier = Modifier.padding(top = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.MyLocation,
                        contentDescription = "Location",
                        tint = OutlineVariant,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = subject.location,
                        style = AppTypography.labelSmall,
                        color = OutlineVariant,
                        modifier = Modifier.padding(start = 4.dp, end = 4.dp)
                    )
                    Text(
                        text = "•",
                        style = AppTypography.labelSmall,
                        color = OutlineVariant,
                        modifier = Modifier.padding(horizontal = 2.dp)
                    )
                    Text(
                        text = subject.time,
                        style = AppTypography.labelSmall,
                        color = OutlineVariant
                    )
                }

                Row(
                    modifier = Modifier.padding(top = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    when (subject.matchStatus) {
                        is MatchStatus.Match -> {
                            StatusBadge(text = "MATCH", type = BadgeType.MATCH)
                            Spacer(modifier = Modifier.width(8.dp))
                            subject.confidence?.let {
                                StatusBadge(text = it, type = BadgeType.CONFIDENCE)
                            }
                        }
                        is MatchStatus.NoMatch -> {
                            StatusBadge(text = "NO MATCH", type = BadgeType.NO_MATCH)
                        }
                        is MatchStatus.Processing -> {
                            StatusBadge(text = "PROCESSING", type = BadgeType.PROCESSING)
                        }
                    }
                }
            }

            Icon(
                imageVector = Icons.Default.ArrowForwardIos,
                contentDescription = "View details",
                tint = OutlineVariant,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}
