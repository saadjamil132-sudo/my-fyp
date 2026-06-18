package com.fyp.eventlens.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.fyp.eventlens.domain.model.EventCategory
import com.fyp.eventlens.domain.model.EventPriority
import com.fyp.eventlens.ui.theme.accentAppointment
import com.fyp.eventlens.ui.theme.accentDeadline
import com.fyp.eventlens.ui.theme.accentInterview
import com.fyp.eventlens.ui.theme.accentMeeting
import com.fyp.eventlens.ui.theme.accentTravel
import com.fyp.eventlens.ui.theme.accentWebinar

@Composable
fun CategoryChip(
    category: EventCategory,
    priority: EventPriority = EventPriority.NORMAL,
    modifier: Modifier = Modifier,
) {
    val color = category.color()
    Text(
        text = if (priority == EventPriority.URGENT || priority == EventPriority.HIGH) {
            "${category.label} · ${priority.label}"
        } else category.label,
        style = MaterialTheme.typography.labelSmall,
        color = color,
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(color.copy(alpha = 0.12f))
            .padding(horizontal = 8.dp, vertical = 4.dp),
    )
}

fun EventCategory.color(): Color = when (this) {
    EventCategory.MEETING -> accentMeeting
    EventCategory.INTERVIEW -> accentInterview
    EventCategory.TRAVEL -> accentTravel
    EventCategory.WEBINAR -> accentWebinar
    EventCategory.DEADLINE -> accentDeadline
    EventCategory.APPOINTMENT -> accentAppointment
    EventCategory.SOCIAL -> accentMeeting
    EventCategory.OTHER -> accentMeeting
}
