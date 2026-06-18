package com.fyp.eventlens.data.remote.gmail

import com.google.api.client.http.HttpTransport
import com.google.api.client.http.javanet.NetHttpTransport
import com.google.api.client.json.JsonFactory
import com.google.api.client.json.gson.GsonFactory
import javax.inject.Inject
import javax.inject.Singleton

/** Shared HTTP transport + JSON factory for all Google API clients. */
@Singleton
class GoogleHttpProvider @Inject constructor() {
    val transport: HttpTransport by lazy { NetHttpTransport() }
    val jsonFactory: JsonFactory by lazy { GsonFactory.getDefaultInstance() }
}
