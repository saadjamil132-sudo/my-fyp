package com.fyp.eventlens.ui.screens.emailscan

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.outlined.MarkEmailRead
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fyp.eventlens.core.util.formatDayMonth
import com.fyp.eventlens.domain.model.DetectionStatus
import com.fyp.eventlens.domain.model.ScannedEmail
import com.fyp.eventlens.ui.components.EmptyState
import com.fyp.eventlens.ui.components.EventCard

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun EmailScanScreen(
    onOpenEvent: (Long) -> Unit,
    viewModel: EmailScanViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(state.message) {
        state.message?.let {
            snackbar.showSnackbar(it)
            viewModel.consumeMessage()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Email Scan") },
                actions = {
                    IconButton(onClick = viewModel::scanNow) {
                        if (state.isScanning) CircularProgressIndicator(Modifier.padding(4.dp))
                        else Icon(Icons.Filled.Refresh, contentDescription = "Scan")
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxWidth().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (state.detectedEvents.isNotEmpty()) {
                item {
                    Text(
                        "Review detected events",
                        style = MaterialTheme.typography.titleLarge,
                    )
                }
                items(state.detectedEvents, key = { "evt_${it.id}" }) { event ->
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        EventCard(event = event, onClick = { onOpenEvent(event.id) })
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { viewModel.approve(event) },
                                modifier = Modifier.weight(1f),
                            ) { Text("Approve") }
                            OutlinedButton(
                                onClick = { viewModel.dismiss(event) },
                                modifier = Modifier.weight(1f),
                            ) { Text("Dismiss") }
                        }
                    }
                }
            }

            item {
                Text(
                    "Scanned emails",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(top = 8.dp),
                )
            }

            if (state.scannedEmails.isEmpty()) {
                item {
                    EmptyState(
                        icon = Icons.Outlined.MarkEmailRead,
                        title = "Nothing scanned yet",
                        subtitle = "Tap the refresh icon to scan the last 7 days of email.",
                    )
                }
            } else {
                items(state.scannedEmails, key = { "mail_${it.id}" }) { email ->
                    ScannedEmailRow(email)
                }
            }
        }
    }
}

@Composable
private fun ScannedEmailRow(email: ScannedEmail) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    email.sender,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                DetectionBadge(email.status, email.detectedEventCount)
            }
            Text(
                email.subject,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                "${email.snippet.take(80)}…",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                email.receivedAt.formatDayMonth(),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.outline,
            )
        }
    }
}

@Composable
private fun DetectionBadge(status: DetectionStatus, count: Int) {
    val (label, color) = when (status) {
        DetectionStatus.EVENT_FOUND -> "$count event(s)" to MaterialTheme.colorScheme.primary
        DetectionStatus.NO_EVENT -> "No event" to MaterialTheme.colorScheme.outline
        DetectionStatus.ANALYZING -> "Analyzing" to MaterialTheme.colorScheme.tertiary
        DetectionStatus.PENDING -> "Pending" to MaterialTheme.colorScheme.outline
        DetectionStatus.FAILED -> "Failed" to MaterialTheme.colorScheme.error
    }
    Text(label, style = MaterialTheme.typography.labelMedium, color = color)
}
