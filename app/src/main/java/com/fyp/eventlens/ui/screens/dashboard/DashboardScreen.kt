package com.fyp.eventlens.ui.screens.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.outlined.EventNote
import androidx.compose.material3.Badge
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fyp.eventlens.core.util.openLink
import com.fyp.eventlens.ui.components.EmptyState
import com.fyp.eventlens.ui.components.EventCard
import com.fyp.eventlens.ui.components.SectionHeader

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    onOpenEvent: (Long) -> Unit,
    onSeeAllScans: () -> Unit,
    viewModel: DashboardViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val scanState by viewModel.scanState.collectAsStateWithLifecycle()
    val snackbarHost = remember { SnackbarHostState() }
    val context = LocalContext.current

    LaunchedEffect(scanState) {
        when (val s = scanState) {
            is DashboardViewModel.ScanState.Done -> {
                snackbarHost.showSnackbar(
                    if (s.newEvents > 0) "Found ${s.newEvents} new event(s)" else "No new events found"
                )
                viewModel.consumeScanState()
            }
            is DashboardViewModel.ScanState.Failed -> {
                snackbarHost.showSnackbar(s.message)
                viewModel.consumeScanState()
            }
            else -> Unit
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(title = {
                Text("EventLens", style = MaterialTheme.typography.headlineMedium)
            })
        },
        snackbarHost = { SnackbarHost(snackbarHost) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = viewModel::scanNow,
                icon = { Icon(Icons.Filled.Refresh, contentDescription = null) },
                text = {
                    Text(
                        if (scanState is DashboardViewModel.ScanState.Scanning) "Scanning…" else "Scan inbox"
                    )
                },
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxWidth().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (state.pendingApprovals > 0) {
                item {
                    SectionHeader(
                        title = "Awaiting review",
                        action = { Badge { Text("${state.pendingApprovals}") } },
                    )
                    Text(
                        "Tap Scan results to approve detected events.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }
            }

            item { SectionHeader("Upcoming events") }
            if (state.upcoming.isEmpty()) {
                item {
                    EmptyState(
                        icon = Icons.Outlined.EventNote,
                        title = "No upcoming events",
                        subtitle = "Scan your inbox to detect meetings and events.",
                    )
                }
            } else {
                items(state.upcoming, key = { it.id }) { event ->
                    EventCard(
                        event = event,
                        onClick = { onOpenEvent(event.id) },
                        onJoin = event.meetingLink?.let { link -> { context.openLink(link) } },
                    )
                }
            }
        }
    }
}
