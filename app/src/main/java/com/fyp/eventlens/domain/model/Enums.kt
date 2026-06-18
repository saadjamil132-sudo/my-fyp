package com.fyp.eventlens.domain.model

/** High-level classification of a detected event. */
enum class EventCategory(val label: String) {
    MEETING("Meeting"),
    APPOINTMENT("Appointment"),
    WEBINAR("Webinar"),
    TRAVEL("Travel"),
    INTERVIEW("Interview"),
    DEADLINE("Deadline"),
    SOCIAL("Social"),
    OTHER("Other");

    companion object {
        fun fromString(value: String?): EventCategory =
            entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: OTHER
    }
}

enum class EventPriority(val label: String) {
    LOW("Low"),
    NORMAL("Normal"),
    HIGH("High"),
    URGENT("Urgent");

    companion object {
        fun fromString(value: String?): EventPriority =
            entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: NORMAL
    }
}

/** Lifecycle of an event as it moves from detection to the user's calendar. */
enum class EventStatus {
    /** Found by the AI scan, awaiting the user's review. */
    DETECTED,

    /** User approved it; eligible for calendar + reminder sync. */
    APPROVED,

    /** User dismissed it — kept so we don't re-suggest the same email. */
    DISMISSED,

    /** Successfully written to at least one calendar. */
    SYNCED
}

/** Recognised meeting providers, used to render the right "Join" affordance. */
enum class MeetingPlatform(val label: String) {
    GOOGLE_MEET("Google Meet"),
    ZOOM("Zoom"),
    MICROSOFT_TEAMS("Microsoft Teams"),
    WEBEX("Webex"),
    OTHER("Online"),
    NONE("");

    companion object {
        fun fromLink(link: String?): MeetingPlatform {
            if (link.isNullOrBlank()) return NONE
            val l = link.lowercase()
            return when {
                "meet.google.com" in l -> GOOGLE_MEET
                "zoom.us" in l || "zoom.com" in l -> ZOOM
                "teams.microsoft" in l || "teams.live" in l -> MICROSOFT_TEAMS
                "webex.com" in l -> WEBEX
                else -> OTHER
            }
        }
    }
}
