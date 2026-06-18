package com.fyp.eventlens.ui.screens.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.fyp.eventlens.domain.model.UserAccount

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    onBack: () -> Unit,
    viewModel: ProfileViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Profile & Account") },
                navigationIcon = {
                    IconButton(onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") }
                },
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxWidth().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item { Text("Connected Google accounts", style = MaterialTheme.typography.titleMedium) }

            items(state.accounts, key = { it.email }) { account ->
                AccountCard(
                    account = account,
                    isActive = account.email == state.activeEmail,
                    onSetActive = { viewModel.setActive(account.email) },
                    onSignOut = { viewModel.signOut(account.email) },
                )
            }

            item {
                Text(
                    "Tip: Add another account by signing out and signing in with a different Google account. Multi-account scanning is supported.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            item {
                OutlinedButton(onClick = viewModel::signOutAll, modifier = Modifier.fillMaxWidth()) {
                    Text("Sign out of all accounts")
                }
            }
        }
    }
}

@Composable
private fun AccountCard(
    account: UserAccount,
    isActive: Boolean,
    onSetActive: () -> Unit,
    onSignOut: () -> Unit,
) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                if (account.photoUrl != null) {
                    AsyncImage(
                        model = account.photoUrl,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.size(48.dp).clip(CircleShape),
                    )
                } else {
                    Box(
                        Modifier.size(48.dp).clip(CircleShape)
                            .padding(0.dp),
                        contentAlignment = Alignment.Center,
                    ) { Text((account.displayName ?: account.email).take(1).uppercase()) }
                }
                Column(Modifier.weight(1f)) {
                    Text(account.displayName ?: account.email, style = MaterialTheme.typography.titleMedium)
                    Text(account.email, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                if (isActive) {
                    Icon(Icons.Filled.CheckCircle, contentDescription = "Active", tint = MaterialTheme.colorScheme.primary)
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Gmail ${if (account.gmailConnected) "✓" else "—"}", style = MaterialTheme.typography.labelMedium)
                Text("Calendar ${if (account.calendarConnected) "✓" else "—"}", style = MaterialTheme.typography.labelMedium)
            }

            Row {
                if (!isActive) TextButton(onSetActive) { Text("Make active") }
                TextButton(onSignOut) { Text("Sign out") }
            }
        }
    }
}
