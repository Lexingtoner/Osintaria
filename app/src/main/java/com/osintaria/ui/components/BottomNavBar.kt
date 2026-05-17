package com.osintaria.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.osintaria.ui.theme.AppTypography
import com.osintaria.ui.theme.DeepSurface
import com.osintaria.ui.theme.NeonCyan
import com.osintaria.ui.theme.OnSurfaceVariant
import com.osintaria.ui.theme.OutlineVariant

enum class NavItem(val label: String, val route: String) {
    SCAN("SCAN", "scan"),
    HISTORY("HISTORY", "history"),
    TRAIN("TRAIN", "train"),
    SYSTEM("SYSTEM", "system")
}

@OptIn(ExperimentalStdlibApi::class)
@Composable
fun BottomNavBar(
    active: NavItem = NavItem.SCAN,
    onNavigate: (String) -> Unit = {}
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(80.dp)
            .background(DeepSurface.copy(alpha = 0.6f))
            .drawBehind {
                // Top border glow
                drawRoundRect(
                    color = NeonCyan.copy(alpha = 0.15f),
                    cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx()),
                    size = androidx.compose.ui.geometry.Size(size.width, 2.dp.toPx())
                )
            }
            .padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        NavItem.values().forEach { item ->
            val isActive = active == item
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clickable { onNavigate(item.route) }
                    .padding(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                val iconTint = if (isActive) NeonCyan else OutlineVariant
                val iconFill = if (isActive) 1f else 0f

                Icon(
                    imageVector = when (item) {
                        NavItem.SCAN -> Icons.Default.ViewInAr
                        NavItem.HISTORY -> Icons.Default.History
                        NavItem.TRAIN -> Icons.Default.Psychology
                        NavItem.SYSTEM -> Icons.Default.Settings
                    },
                    contentDescription = item.label,
                    tint = iconTint,
                    modifier = Modifier.size(24.dp)
                )

                Text(
                    text = item.label,
                    style = AppTypography.labelSmall,
                    color = iconTint,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }
    }
}

