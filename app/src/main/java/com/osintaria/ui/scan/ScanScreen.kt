package com.osintaria.ui.scan

import android.Manifest
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.osintaria.ui.components.ArInfoPanel
import com.osintaria.ui.components.CameraPreview
import com.osintaria.ui.components.FaceBoxOverlay
import com.osintaria.ui.components.ScanReticle
import com.osintaria.ui.theme.AppTypography
import com.osintaria.ui.theme.DeepSurface
import com.osintaria.ui.theme.NeonCyan
import com.osintaria.ui.theme.OutlineVariant

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun ScanScreen(
    viewModel: ScanViewModel = hiltViewModel(),
    onNavigate: (String) -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    val trackedFaces by viewModel.trackedFaces.collectAsState()
    
    val cameraPermissionState = rememberPermissionState(Manifest.permission.CAMERA)

    LaunchedEffect(Unit) {
        cameraPermissionState.launchPermissionRequest()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepSurface)
    ) {
        if (cameraPermissionState.status.isGranted) {
            // Camera Layer
            CameraPreview(
                onFrame = { viewModel.onCameraFrame(it) }
            )
            
            // AR Tactical Overlay Layer
            FaceBoxOverlay(
                trackedFaces = trackedFaces
            )
        } else {
            // Permission not granted state
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "CAMERA PERMISSION REQUIRED",
                    style = AppTypography.labelMedium,
                    color = OutlineVariant
                )
            }
        }

        // Dark gradient overlay for HUD readability
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.4f),
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.6f)
                        )
                    )
                )
        )

        // HUD UI Layer
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp)
        ) {
            // Top status bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "SCAN MODE",
                        style = AppTypography.labelMedium,
                        color = OutlineVariant
                    )
                    Text(
                        text = uiState.systemStatus.name,
                        style = AppTypography.labelSmall,
                        color = if (uiState.systemStatus == SystemStatus.OFFLINE) Color.Red else NeonCyan
                    )
                }

                if (uiState.isAnalyzing) {
                    Text(
                        text = "LATENCY: ${uiState.latencyMs}ms",
                        style = AppTypography.labelSmall,
                        color = OutlineVariant
                    )
                }
            }

            // Center area
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                // Tactical reticle
                ScanReticle(size = 150)

                // Face count pill
                if (trackedFaces.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 32.dp)
                            .border(
                                width = 1.dp,
                                color = NeonCyan.copy(alpha = 0.3f),
                                shape = RoundedCornerShape(8.dp)
                            )
                            .background(Color(0x1400E5FF))
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = "${trackedFaces.size} TARGET${if (trackedFaces.size > 1) "S" else ""} DETECTED",
                            style = AppTypography.labelMedium,
                            color = NeonCyan
                        )
                    }
                }
            }

            // Bottom Intelligence Panel
            uiState.currentResult?.let { (result, subject) ->
                val trackedFace = trackedFaces.find { it.subject?.id == subject.id }
                
                ArInfoPanel(
                    subject = subject,
                    result = result,
                    bioText = trackedFace?.bioText ?: "Retrieving intelligence...",
                    isBioStreaming = trackedFace?.isStreaming ?: false,
                    onViewFull = { onNavigate("subject/${subject.id}") },
                    modifier = Modifier.padding(bottom = 100.dp)
                )
            }
        }

        // Global scanning line effect
        if (uiState.isAnalyzing) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .drawBehind {
                        val scanY = (size.height * 0.5f)
                        drawLine(
                            color = NeonCyan.copy(alpha = 0.3f),
                            start = Offset(0f, scanY),
                            end = Offset(size.width, scanY),
                            strokeWidth = 2.dp.toPx()
                        )
                    }
            )
        }
    }
}
