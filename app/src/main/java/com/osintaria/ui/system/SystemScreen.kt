package com.osintaria.ui.system

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.osintaria.ui.components.GlassCard
import com.osintaria.ui.theme.AppTypography
import com.osintaria.ui.theme.DeepSurface
import com.osintaria.ui.theme.NeonCyan
import com.osintaria.ui.theme.OnSurface
import com.osintaria.ui.theme.OutlineVariant
import com.osintaria.ui.theme.PrimaryContainer
import com.osintaria.ui.theme.SurfaceContainerHigh

@Composable
fun SystemScreen(
    viewModel: SystemViewModel = hiltViewModel(),
    onNavigate: (String) -> Unit = {}
) {
    val state by viewModel.state.collectAsState()
    val config = state.config

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepSurface)
    ) {
        // Ambient glow
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            PrimaryContainer.copy(alpha = 0.05f),
                            Color.Transparent
                        ),
                        center = androidx.compose.ui.geometry.Offset(0f, 200f),
                        radius = 500f
                    )
                )
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp)
                .padding(top = 16.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text(
                    text = "SYSTEM",
                    style = AppTypography.headlineLarge,
                    color = NeonCyan
                )
            }

            item {
                // Privacy Settings Section
                Text(
                    text = "PRIVACY SETTINGS",
                    style = AppTypography.labelMedium,
                    color = OutlineVariant
                )
            }

            item {
                GlassCard(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        SettingToggle(
                            label = "Anonymous Scan",
                            description = "Strip GPS metadata from scans",
                            checked = config.anonymousScan,
                            onCheckedChange = { viewModel.toggleAnonymousScan() }
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        SettingToggle(
                            label = "Incognito Mode",
                            description = "Store scans without subject linkage",
                            checked = config.incognitoMode,
                            onCheckedChange = { viewModel.toggleIncognitoMode() }
                        )
                    }
                }
            }

            item {
                // ML Settings Section
                Text(
                    text = "ML SETTINGS",
                    style = AppTypography.labelMedium,
                    color = OutlineVariant
                )
            }

            item {
                GlassCard(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        SettingToggle(
                            label = "Local LLM Processing",
                            description = "On-device AI synthesis (offline)",
                            checked = config.localLlmProcessing,
                            onCheckedChange = { viewModel.toggleLocalLlmProcessing() }
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Column {
                            Text(
                                text = "Match Threshold",
                                style = AppTypography.bodyMedium,
                                color = OnSurface
                            )
                            Text(
                                text = String.format("%.2f", config.matchThreshold),
                                style = AppTypography.headlineMedium,
                                color = NeonCyan
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Column {
                            Text(
                                text = "LLM Verbosity",
                                style = AppTypography.bodyMedium,
                                color = OnSurface
                            )
                            Text(
                                text = config.llmVerbosity.name,
                                style = AppTypography.headlineMedium,
                                color = NeonCyan
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SettingToggle(
    label: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = label,
                style = AppTypography.bodyMedium,
                color = OnSurface
            )
            Text(
                text = description,
                style = AppTypography.labelSmall,
                color = OutlineVariant,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = DeepSurface,
                checkedTrackColor = NeonCyan,
                uncheckedThumbColor = OutlineVariant,
                uncheckedTrackColor = SurfaceContainerHigh
            ),
            modifier = Modifier.padding(start = 16.dp)
        )
    }
}
