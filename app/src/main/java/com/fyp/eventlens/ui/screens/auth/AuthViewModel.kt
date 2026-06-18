package com.fyp.eventlens.ui.screens.auth

import android.content.Intent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fyp.eventlens.data.remote.auth.GoogleSignInManager
import com.fyp.eventlens.domain.model.AppResult
import com.fyp.eventlens.domain.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AuthUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val signedIn: Boolean = false,
)

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val signInManager: GoogleSignInManager,
    private val authRepository: AuthRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(AuthUiState())
    val state: StateFlow<AuthUiState> = _state.asStateFlow()

    fun signInIntent(): Intent = signInManager.signInIntent()

    fun onSignInResult(data: Intent?) {
        _state.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            try {
                val gAccount = signInManager.accountFromIntent(data)
                val account = with(signInManager) { gAccount.toUserAccount() }
                if (account.email.isBlank()) {
                    _state.update { it.copy(isLoading = false, error = "Could not read account email") }
                    return@launch
                }
                when (val result = authRepository.onSignedIn(account)) {
                    is AppResult.Success -> _state.update { it.copy(isLoading = false, signedIn = true) }
                    is AppResult.Error -> _state.update { it.copy(isLoading = false, error = result.message) }
                    AppResult.Loading -> Unit
                }
            } catch (e: Exception) {
                _state.update { it.copy(isLoading = false, error = e.message ?: "Sign-in failed") }
            }
        }
    }

    fun consumeError() = _state.update { it.copy(error = null) }
}
