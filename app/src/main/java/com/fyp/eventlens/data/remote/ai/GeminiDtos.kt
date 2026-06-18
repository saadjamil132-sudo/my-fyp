package com.fyp.eventlens.data.remote.ai

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// --- Request ---------------------------------------------------------------

@Serializable
data class GeminiRequest(
    val contents: List<GeminiContent>,
    @SerialName("generationConfig") val generationConfig: GenerationConfig = GenerationConfig(),
)

@Serializable
data class GeminiContent(
    val parts: List<GeminiPart>,
    val role: String = "user",
)

@Serializable
data class GeminiPart(val text: String)

@Serializable
data class GenerationConfig(
    val temperature: Double = 0.1,
    @SerialName("topP") val topP: Double = 0.8,
    @SerialName("maxOutputTokens") val maxOutputTokens: Int = 2048,
    @SerialName("responseMimeType") val responseMimeType: String = "application/json",
)

// --- Response --------------------------------------------------------------

@Serializable
data class GeminiResponse(
    val candidates: List<GeminiCandidate> = emptyList(),
)

@Serializable
data class GeminiCandidate(
    val content: GeminiContent? = null,
)

// --- Structured payload we ask the model to return -------------------------

@Serializable
data class DetectedEventsPayload(
    val events: List<DetectedEventDto> = emptyList(),
)

@Serializable
data class DetectedEventDto(
    val title: String,
    @SerialName("start_iso") val startIso: String? = null,
    @SerialName("end_iso") val endIso: String? = null,
    @SerialName("all_day") val allDay: Boolean = false,
    val location: String? = null,
    @SerialName("meeting_link") val meetingLink: String? = null,
    val organizer: String? = null,
    val category: String? = null,
    val priority: String? = null,
    val summary: String? = null,
    val notes: String? = null,
    val confidence: Float = 0.5f,
)
