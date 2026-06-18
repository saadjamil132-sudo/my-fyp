package com.fyp.eventlens.data.remote.gmail

import android.content.Context
import com.fyp.eventlens.core.util.Constants
import com.google.api.client.googleapis.extensions.android.gms.auth.GoogleAccountCredential
import com.google.api.client.util.Base64
import com.google.api.services.gmail.Gmail
import com.google.api.services.gmail.model.Message
import com.google.api.services.gmail.model.MessagePart
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/** A fetched Gmail message reduced to the fields the detector needs. */
data class GmailMessage(
    val id: String,
    val threadId: String?,
    val sender: String,
    val subject: String,
    val snippet: String,
    val body: String,
    val receivedAtEpochMillis: Long,
)

/**
 * Thin wrapper around the Gmail REST API. All network work runs on [Dispatchers.IO].
 * Authentication uses [GoogleAccountCredential] seeded with the gmail.readonly scope;
 * the token lifecycle is handled by Google Play Services.
 */
@Singleton
class GmailDataSource @Inject constructor(
    @ApplicationContext private val context: Context,
    private val gmailClientFactory: GmailClientFactory,
) {
    /**
     * Lists messages received in the last [days] days, excluding [excludeIds].
     * Returns lightweight, fully-parsed [GmailMessage]s ready for AI analysis.
     */
    suspend fun fetchRecentMessages(
        accountEmail: String,
        days: Int,
        excludeIds: Set<String>,
        maxResults: Long = 50,
    ): List<GmailMessage> = withContext(Dispatchers.IO) {
        val gmail = gmailClientFactory.create(accountEmail)
        val query = "newer_than:${days}d -category:promotions -category:social"

        val listResponse = gmail.users().messages().list("me")
            .setQ(query)
            .setMaxResults(maxResults)
            .execute()

        val ids = listResponse.messages.orEmpty()
            .map { it.id }
            .filter { it !in excludeIds }

        ids.mapNotNull { id ->
            runCatching { gmail.fetchFull(id).toDomain() }.getOrNull()
        }
    }

    private fun Gmail.fetchFull(id: String): Message =
        users().messages().get("me", id).setFormat("full").execute()

    private fun Message.toDomain(): GmailMessage {
        val headers = payload?.headers.orEmpty().associate { it.name to it.value }
        return GmailMessage(
            id = id,
            threadId = threadId,
            sender = headers["From"] ?: "Unknown sender",
            subject = headers["Subject"] ?: "(no subject)",
            snippet = snippet ?: "",
            body = extractBody(payload),
            receivedAtEpochMillis = internalDate ?: System.currentTimeMillis(),
        )
    }

    /** Recursively walks the MIME tree preferring text/plain, falling back to HTML. */
    private fun extractBody(part: MessagePart?): String {
        if (part == null) return ""
        part.body?.data?.let { data ->
            val decoded = decode(data)
            if (decoded.isNotBlank()) return stripHtml(decoded)
        }
        val parts = part.parts ?: return ""
        val plain = parts.firstOrNull { it.mimeType == "text/plain" }
        val html = parts.firstOrNull { it.mimeType == "text/html" }
        (plain ?: html)?.body?.data?.let { return stripHtml(decode(it)) }
        return parts.joinToString("\n") { extractBody(it) }
    }

    private fun decode(data: String): String =
        runCatching { String(Base64.decodeBase64(data)) }.getOrDefault("")

    private fun stripHtml(text: String): String =
        text.replace(Regex("<[^>]+>"), " ").replace(Regex("\\s+"), " ").trim()
}

/** Creates an authenticated [Gmail] client bound to a specific account. */
@Singleton
class GmailClientFactory @Inject constructor(
    @ApplicationContext private val context: Context,
    private val httpTransportProvider: GoogleHttpProvider,
) {
    fun create(accountEmail: String): Gmail {
        val credential = GoogleAccountCredential
            .usingOAuth2(context, listOf(Constants.SCOPE_GMAIL_READONLY))
            .apply { selectedAccountName = accountEmail }
        return Gmail.Builder(
            httpTransportProvider.transport,
            httpTransportProvider.jsonFactory,
            credential
        ).setApplicationName("EventLens").build()
    }
}
