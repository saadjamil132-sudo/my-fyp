package com.fyp.eventlens.data.remote.ai

import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query

/**
 * Google Gemini generateContent endpoint. The base URL is
 * https://generativelanguage.googleapis.com/v1beta/
 */
interface GeminiApi {
    @POST("models/gemini-1.5-flash:generateContent")
    suspend fun generateContent(
        @Query("key") apiKey: String,
        @Body request: GeminiRequest,
    ): GeminiResponse
}
