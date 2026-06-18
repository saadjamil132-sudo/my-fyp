package com.fyp.eventlens.ui.screens.eventdetail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import com.fyp.eventlens.core.util.formatFull
import com.fyp.eventlens.core.util.openLink
import com.fyp.eventlens.domain.model.EventStatus
import com.fyp.eventlens.domain.model.MeetingPlatform
import com.fyp.eventlens.ui.components.CategoryChip
import com.fyp.eventlens.ui.components.LoadingState
import com.fyp.eventlens.ui.components.MeetingJoinButton

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun EventDetailScreen(
    onBack: () -> Unit,
    viewModel: EventDetailViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val context = LocalContext.current

    LaunchedEffect(state.message) {
        state.message?.let {
            snackbar.showSnackbar(it)
            viewModel.consumeMessage()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Event") },
                navigationIcon = {
                    IconButton(onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") }
                },
                actions = {
                    IconButton(onClick = { viewModel.delete(onBack) }) {
                        Icon(Icons.Filled.Delete, "Delete")
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        when {
            state.isLoading -> LoadingState(Modifier.padding(padding))
            state.event == null -> Text(
                "Event not found",
                modifier = Modifier.padding(padding).padding(16.dp),
            )
            else -> {
                val event = state.event!!
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Text(event.title, style = MaterialTheme.typography.headlineMedium)
                    CategoryChip(category = event.category, priority = event.priority)

                    event.aiSummary?.let {
                        Card(Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(16.dp)) {
                                Text("AI summary", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                                Text(it, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 4.dp))
                            }
                        }
                    }

                    DetailRow("When", event.startTime.formatFull())
                    event.endTime?.let { DetailRow("Ends", it.formatFull()) }
                    event.location?.let { DetailRow("Where", it) }
                    event.organizer?.let { DetailRow("Organizer", it) }
                    event.notes?.let { DetailRow("Notes", it) }
                    DetailRow("Confidence", "${(event.confidence * 100).toInt()}%")
                    DetailRow(
                        "Sync status",
                        buildString {
                            append(if (event.isSyncedToGoogle) "Google ✓" else "Google —")
                            append("   ")
                            append(if (event.isSyncedToDevice) "Device ✓" else "Device —")
                        },
                    )

                    if (event.meetingPlatform != MeetingPlatform.NONE) {
                        MeetingJoinButton(
                            platform = event.meetingPlatform,
                            onClick = { context.openLink(event.meetingLink) },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }

                    if (event.status == EventStatus.DETECTED) {
                        Button(onClick = viewModel::approve, modifier = Modifier.fillMaxWidth()) {
                            Text("Approve & create reminder")
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = viewModel::syncToGoogle, modifier = Modifier.weight(1f)) {
                            Text("Sync to Google")
                        }
                        OutlinedButton(onClick = viewModel::syncToDevice, modifier = Modifier.weight(1f)) {
                            Text("Sync to device")
                        }
                    }

                    if (state.reminders.isNotEmpty()) {
                        Text("Reminders", style = MaterialTheme.typography.titleMedium)
                        state.reminders.forEach { reminder ->
                            Text(
                                "• ${reminder.offset.label} — ${reminder.triggerAt.formatFull()}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Column(Modifier.fillMaxWidth()) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
        Text(value, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(top = 2.dp))
    }
}
