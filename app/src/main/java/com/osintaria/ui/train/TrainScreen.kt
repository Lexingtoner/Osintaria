package com.osintaria.ui.train

import android.Manifest
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.osintaria.ui.components.CameraPreview
import com.osintaria.ui.components.GlassCard
import com.osintaria.ui.components.NeonButton
import com.osintaria.ui.components.NeonButtonStyle
import com.osintaria.ui.theme.AppTypography
import com.osintaria.ui.theme.DeepSurface
import com.osintaria.ui.theme.NeonCyan
import com.osintaria.ui.theme.OutlineVariant
import com.osintaria.ui.theme.PrimaryContainer
import com.osintaria.ui.theme.SurfaceContainerHigh

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun TrainScreen(
    viewModel: TrainViewModel = hiltViewModel(),
    onNavigate: (String) -> Unit = {}
) {
    val state by viewModel.state.collectAsState()
    val cameraPermissionState = rememberPermissionState(Manifest.permission.CAMERA)

    LaunchedEffect(Unit) {
        cameraPermissionState.launchPermissionRequest()
    }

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
                        center = androidx.compose.ui.geometry.Offset(0f, 300f),
                        radius = 600f
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp)
                .padding(top = 16.dp, bottom = 100.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header
            Text(
                text = "SUBJECT ENROLLMENT",
                style = AppTypography.headlineLarge,
                color = NeonCyan
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Capture face from multiple angles",
                style = AppTypography.bodyMedium,
                color = OutlineVariant
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Camera Viewfinder
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(16.dp))
                        .border(
                            width = 2.dp,
                            color = if (state.faceDetected) NeonCyan else NeonCyan.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(16.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (cameraPermissionState.status.isGranted) {
                        CameraPreview(
                            onFrame = { viewModel.onCameraFrame(it) }
                        )
                        
                        if (state.isProcessing) {
                            CircularProgressIndicator(color = NeonCyan)
                        }
                    } else {
                        Text(
                            text = "CAMERA PERMISSION REQUIRED",
                            style = AppTypography.labelMedium,
                            color = OutlineVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Progress indicator
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                LinearProgressIndicator(
                    progress = { state.captureProgress },
                    modifier = Modifier.fillMaxWidth(),
                    color = NeonCyan,
                    trackColor = SurfaceContainerHigh
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Progress",
                        style = AppTypography.labelSmall,
                        color = OutlineVariant
                    )
                    Text(
                        text = "${(state.captureProgress * 100).toInt()}%",
                        style = AppTypography.labelMedium,
                        color = NeonCyan
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Angle indicators
            if (!state.enrollmentComplete) {
                val nextAngle = viewModel.getNextAngle()
                nextAngle?.let { angle ->
                    GlassCard(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "NEXT ANGLE",
                                style = AppTypography.labelSmall,
                                color = OutlineVariant
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = angle.replace("_", " "),
                                style = AppTypography.headlineMedium,
                                color = NeonCyan
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = if (state.faceDetected) "Face detected. Ready to capture." else "Position face in frame",
                                style = AppTypography.bodySmall,
                                color = if (state.faceDetected) NeonCyan else OutlineVariant
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Capture button
                NeonButton(
                    text = "CAPTURE",
                    onClick = { viewModel.captureAngle() },
                    modifier = Modifier.fillMaxWidth(),
                    style = NeonButtonStyle.PRIMARY,
                    enabled = state.faceDetected && !state.isProcessing
                )
                
                state.error?.let {
                    Text(
                        text = it,
                        color = Color.Red,
                        style = AppTypography.bodySmall,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
            } else {
                // Enrollment complete
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = "Complete",
                    tint = NeonCyan,
                    modifier = Modifier.size(64.dp)
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "ENROLLMENT COMPLETE",
                    style = AppTypography.headlineMedium,
                    color = NeonCyan
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Subject successfully added to database",
                    style = AppTypography.bodyMedium,
                    color = OutlineVariant
                )

                Spacer(modifier = Modifier.height(24.dp))

                NeonButton(
                    text = "ENROLL ANOTHER",
                    onClick = { viewModel.reset() },
                    modifier = Modifier.fillMaxWidth(),
                    style = NeonButtonStyle.GHOST
                )
            }
        }
    }
}
