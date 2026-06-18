package com.fyp.eventlens.ui.components

import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.VideoCall
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.fyp.eventlens.domain.model.MeetingPlatform

/** "Join" affordance that adapts its label to the detected meeting platform. */
@Composable
fun MeetingJoinButton(
    platform: MeetingPlatform,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    FilledTonalButton(onClick = onClick, modifier = modifier) {
        Icon(Icons.Filled.VideoCall, contentDescription = null, modifier = Modifier.size(18.dp))
        Text(
            text = "  Join ${platform.label}".trimEnd(),
        )
    }
}
