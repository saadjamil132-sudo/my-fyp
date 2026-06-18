package com.fyp.eventlens.ui.screens.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fyp.eventlens.data.remote.auth.GoogleSignInManager
import com.fyp.eventlens.domain.model.UserAccount
import com.fyp.eventlens.domain.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProfileUiState(
    val accounts: List<UserAccount> = emptyList(),
    val activeEmail: String? = null,
)

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val signInManager: GoogleSignInManager,
) : ViewModel() {

    val uiState: StateFlow<ProfileUiState> = combine(
        authRepository.observeAccounts(),
        authRepository.observeActiveAccount(),
    ) { accounts, active ->
        ProfileUiState(accounts = accounts, activeEmail = active?.email)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ProfileUiState())

    fun setActive(email: String) = viewModelScope.launch { authRepository.setActiveAccount(email) }

    fun signOut(email: String) = viewModelScope.launch {
        authRepository.signOut(email)
    }

    fun signOutAll() = viewModelScope.launch {
        signInManager.signOut()
        authRepository.signOutAll()
    }
}
