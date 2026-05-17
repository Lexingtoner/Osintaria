package com.osintaria.ui.history

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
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
import com.osintaria.ui.components.GlassSearchBar
import com.osintaria.ui.components.MatchStatus
import com.osintaria.ui.components.SubjectCard
import com.osintaria.ui.components.SubjectCardData
import com.osintaria.ui.theme.AppTypography
import com.osintaria.ui.theme.DeepSurface
import com.osintaria.ui.theme.NeonCyan
import com.osintaria.ui.theme.OutlineVariant
import com.osintaria.ui.theme.PrimaryContainer

@Composable
fun HistoryScreen(
    viewModel: HistoryViewModel = hiltViewModel(),
    onNavigate: (String) -> Unit = {},
    onSubjectClick: (String) -> Unit = {}
) {
    val state by viewModel.state.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepSurface)
    ) {
        // Ambient background glows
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

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp)
                .padding(top = 16.dp, bottom = 100.dp)
        ) {
            Text(
                text = "KNOWLEDGE BASE",
                style = AppTypography.headlineLarge,
                color = NeonCyan
            )

            Spacer(modifier = Modifier.height(16.dp))

            GlassSearchBar(
                value = state.searchQuery,
                onValueChange = { viewModel.setSearchQuery(it) },
                placeholder = "Search Knowledge Base..."
            )

            Spacer(modifier = Modifier.height(16.dp))

            Box(modifier = Modifier.fillMaxSize().weight(1f)) {
                if (state.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center),
                        color = NeonCyan
                    )
                } else if (state.subjects.isEmpty()) {
                    Text(
                        text = if (state.searchQuery.isEmpty()) "Knowledge base is empty" else "No matches found",
                        style = AppTypography.bodyMedium,
                        color = OutlineVariant,
                        modifier = Modifier.align(Alignment.Center)
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(16.dp)
                    ) {
                        items(state.subjects) { subject ->
                            SubjectCard(
                                subject = SubjectCardData(
                                    id = subject.id.toString(),
                                    name = subject.name,
                                    location = subject.lastLocation,
                                    time = "ARCHIVED",
                                    matchStatus = MatchStatus.Match,
                                    confidence = if (subject.scanCount > 0) "CONFIRMED" else null,
                                    imageUrl = subject.thumbnailUri
                                ),
                                onClick = { onSubjectClick(subject.id.toString()) }
                            )
                        }
                    }
                }
            }
        }
    }
}
