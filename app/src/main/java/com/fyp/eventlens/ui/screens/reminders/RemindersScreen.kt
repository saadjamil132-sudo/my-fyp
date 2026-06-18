package com.fyp.eventlens.ui.screens.reminders

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fyp.eventlens.core.util.formatFull
import com.fyp.eventlens.domain.model.ReminderState
import com.fyp.eventlens.ui.components.EmptyState

private val tabs = listOf(ReminderState.ACTIVE, ReminderState.SNOOZED, ReminderState.COMPLETED)

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun RemindersScreen(viewModel: RemindersViewModel = hiltViewModel()) {
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val items by viewModel.items.collectAsStateWithLifecycle()

    Scaffold(topBar = { TopAppBar(title = { Text("Reminders") }) }) { padding ->
        Column(Modifier.padding(padding)) {
            TabRow(selectedTabIndex = tabs.indexOf(selectedTab)) {
                tabs.forEach { state ->
                    Tab(
                        selected = selectedTab == state,
                        onClick = { viewModel.selectTab(state) },
                        text = { Text(state.name.lowercase().replaceFirstChar { it.uppercase() }) },
                    )
                }
            }

            if (items.isEmpty()) {
                EmptyState(
                    icon = Icons.Outlined.NotificationsNone,
                    title = "No ${selectedTab.name.lowercase()} reminders",
                    subtitle = "Approve detected events to create reminders automatically.",
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(items, key = { it.reminder.id }) { item ->
                        ReminderCard(
                            title = item.event?.title ?: "Event reminder",
                            triggerLabel = item.reminder.triggerAt.formatFull(),
                            offsetLabel = item.reminder.offset.label,
                            state = selectedTab,
                            onSnooze = { viewModel.snooze(item.reminder.id, 10) },
                            onComplete = { viewModel.complete(item.reminder.id) },
                            onDelete = { viewModel.delete(item.reminder.id) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ReminderCard(
    title: String,
    triggerLabel: String,
    offsetLabel: String,
    state: ReminderState,
    onSnooze: () -> Unit,
    onComplete: () -> Unit,
    onDelete: () -> Unit,
) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(
                triggerLabel,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                offsetLabel,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.outline,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                if (state == ReminderState.ACTIVE || state == ReminderState.SNOOZED) {
                    TextButton(onSnooze) { Text("Snooze 10m") }
                    TextButton(onComplete) { Text("Done") }
                }
                TextButton(onDelete) { Text("Delete") }
            }
        }
    }
}
