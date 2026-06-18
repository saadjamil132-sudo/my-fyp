package com.fyp.eventlens.data.remote.auth

import android.content.Context
import android.content.Intent
import com.fyp.eventlens.core.util.Constants
import com.fyp.eventlens.domain.model.UserAccount
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.Scope
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Wraps Google Sign-In, requesting the Gmail read-only and Calendar scopes up
 * front so the Gmail/Calendar API clients can obtain tokens without extra prompts.
 */
@Singleton
class GoogleSignInManager @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val client: GoogleSignInClient by lazy {
        val options = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestEmail()
            .requestProfile()
            .requestScopes(
                Scope(Constants.SCOPE_GMAIL_READONLY),
                Scope(Constants.SCOPE_CALENDAR),
            )
            .build()
        GoogleSignIn.getClient(context, options)
    }

    fun signInIntent(): Intent = client.signInIntent

    fun accountFromIntent(data: Intent?): GoogleSignInAccount =
        GoogleSignIn.getSignedInAccountFromIntent(data).getResult(Exception::class.java)

    suspend fun signOut() {
        client.signOut()
    }

    fun GoogleSignInAccount.toUserAccount(): UserAccount = UserAccount(
        email = email ?: "",
        displayName = displayName,
        photoUrl = photoUrl?.toString(),
        gmailConnected = true,
        calendarConnected = true,
    )
}
