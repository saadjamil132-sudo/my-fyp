package com.fyp.eventlens.ui.screens.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fyp.eventlens.domain.model.ReminderOffset
import com.fyp.eventlens.domain.repository.ThemeMode

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onOpenProfile: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()

    Scaffold(topBar = { TopAppBar(title = { Text("Settings") }) }) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxWidth().padding(padding),
            contentPadding = PaddingValues(vertical = 8.dp),
        ) {
            item {
                NavRow(title = "Profile & Account", subtitle = "Google account, connected services") {
                    onOpenProfile()
                }
                HorizontalDivider()
            }

            item { GroupTitle("Appearance") }
            item {
                Column(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                    Text("Theme", style = MaterialTheme.typography.titleSmall)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ThemeMode.entries.forEach { mode ->
                            FilterChip(
                                selected = settings.themeMode == mode,
                                onClick = { viewModel.setThemeMode(mode) },
                                label = { Text(mode.name.lowercase().replaceFirstChar { it.uppercase() }) },
                            )
                        }
                    }
                }
            }
            item {
                SwitchRow("Dynamic color", "Use wallpaper-based colors (Android 12+)", settings.dynamicColor) {
                    viewModel.setDynamicColor(it)
                }
                HorizontalDivider()
            }

            item { GroupTitle("Reminders") }
            item {
                Column(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                    Text("Default reminder time", style = MaterialTheme.typography.titleSmall)
                    LazyRowChips(
                        options = ReminderOffset.entries,
                        selected = settings.defaultReminderOffset,
                        label = { it.label },
                        onSelect = viewModel::setReminderOffset,
                    )
                }
            }
            item {
                SwitchRow("Notifications", "Allow reminder notifications & alarms", settings.notificationsEnabled) {
                    viewModel.setNotifications(it)
                }
                HorizontalDivider()
            }

            item { GroupTitle("Calendar sync") }
            item {
                SwitchRow("Auto-sync to Google Calendar", "Push approved events automatically", settings.autoSyncToGoogleCalendar) {
                    viewModel.setAutoSyncGoogle(it)
                }
            }
            item {
                SwitchRow("Auto-sync to device calendar", "Also write to the on-device calendar", settings.autoSyncToDeviceCalendar) {
                    viewModel.setAutoSyncDevice(it)
                }
                HorizontalDivider()
            }

            item { GroupTitle("AI & scanning") }
            item {
                SwitchRow("AI summaries", "Generate concise event summaries", settings.aiSummariesEnabled) {
                    viewModel.setAiSummaries(it)
                }
            }
            item {
                SwitchRow("Auto-approve high-confidence", "Skip review when the AI is very confident", settings.autoApproveHighConfidence) {
                    viewModel.setAutoApprove(it)
                }
            }
            item {
                SwitchRow("Background inbox scan", "Periodically scan for new events", settings.backgroundScanEnabled) {
                    viewModel.setBackgroundScan(it)
                }
                HorizontalDivider()
            }

            item { GroupTitle("Privacy") }
            item {
                Text(
                    "EventLens stores events on your device in an encrypted database. OAuth tokens are kept in the Android Keystore and are never uploaded. Email content is sent to the configured AI provider only for event extraction.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(16.dp),
                )
            }
        }
    }
}

@Composable
private fun GroupTitle(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 16.dp, top = 16.dp, bottom = 4.dp),
    )
}

@Composable
private fun SwitchRow(title: String, subtitle: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun NavRow(title: String, subtitle: String, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
    }
}

@Composable
private fun <T> LazyRowChips(
    options: List<T>,
    selected: T,
    label: (T) -> String,
    onSelect: (T) -> Unit,
) {
    androidx.compose.foundation.lazy.LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(count = options.size) { index ->
            val option = options[index]
            FilterChip(
                selected = option == selected,
                onClick = { onSelect(option) },
                label = { Text(label(option)) },
            )
        }
    }
}
