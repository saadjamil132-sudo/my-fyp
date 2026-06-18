package com.fyp.eventlens.domain.repository

import com.fyp.eventlens.domain.model.AppResult
import com.fyp.eventlens.domain.model.UserAccount
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    fun observeAccounts(): Flow<List<UserAccount>>
    fun observeActiveAccount(): Flow<UserAccount?>

    val isSignedIn: Flow<Boolean>

    /** Completes sign-in given the authorization code/account from Google Sign-In. */
    suspend fun onSignedIn(account: UserAccount): AppResult<Unit>
    suspend fun setActiveAccount(email: String)
    suspend fun signOut(email: String)
    suspend fun signOutAll()
}
