package com.fyp.eventlens.core.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast

/** Opens a meeting link in the appropriate app/browser, failing gracefully. */
fun Context.openLink(url: String?) {
    if (url.isNullOrBlank()) return
    try {
        val normalized = if (url.startsWith("http")) url else "https://$url"
        startActivity(
            Intent(Intent.ACTION_VIEW, Uri.parse(normalized))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    } catch (e: ActivityNotFoundException) {
        Toast.makeText(this, "No app found to open this link", Toast.LENGTH_SHORT).show()
    }
}
