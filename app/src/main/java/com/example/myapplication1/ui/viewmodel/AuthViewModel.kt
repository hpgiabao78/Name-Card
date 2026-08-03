package com.example.myapplication1.ui.viewmodel

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication1.data.repository.AuthRepository
import com.example.myapplication1.data.repository.AuthRepositoryImpl
import com.example.myapplication1.data.repository.AuthResult
import io.github.jan.supabase.auth.status.SessionStatus
import io.github.jan.supabase.auth.user.UserInfo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val isLoggedIn: Boolean = false,
    val user: UserInfo? = null
)

class AuthViewModel(
    private val repository: AuthRepository = AuthRepositoryImpl()
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    init {
        observeSessionStatus()
    }

    private fun observeSessionStatus() {
        viewModelScope.launch {
            repository.sessionStatus.collect { status ->
                when (status) {
                    is SessionStatus.Authenticated -> {
                        _uiState.update { it.copy(isLoggedIn = true, user = repository.getCurrentUser(), isLoading = false, errorMessage = null) }
                    }
                    is SessionStatus.NotAuthenticated -> {
                        _uiState.update { it.copy(isLoggedIn = false, user = null, isLoading = false) }
                    }
                    else -> Unit
                }
            }
        }
    }

    fun login(email: String, pass: String) {
        if (!validateInput(email, pass)) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, successMessage = null) }
            val result = repository.signIn(email, pass)
            handleResult(result, isLogin = true)
        }
    }

    fun register(email: String, pass: String, confirmPass: String, name: String) {
        if (name.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Vui lòng nhập họ tên") }
            return
        }
        if (!validateInput(email, pass)) return
        if (pass != confirmPass) {
            _uiState.update { it.copy(errorMessage = "Mật khẩu xác nhận không khớp") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, successMessage = null) }
            val result = repository.signUp(email, pass, name)
            handleResult(result, isLogin = false)
        }
    }

    fun logout() {
        viewModelScope.launch {
            repository.signOut()
        }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    fun clearSuccess() {
        _uiState.update { it.copy(successMessage = null) }
    }

    private fun validateInput(email: String, pass: String): Boolean {
        return when {
            email.isBlank() || pass.isBlank() -> {
                _uiState.update { it.copy(errorMessage = "Vui lòng điền đầy đủ thông tin") }
                false
            }
            !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> {
                _uiState.update { it.copy(errorMessage = "Định dạng email không hợp lệ") }
                false
            }
            pass.length < 6 -> {
                _uiState.update { it.copy(errorMessage = "Mật khẩu phải có ít nhất 6 ký tự") }
                false
            }
            else -> true
        }
    }

    private fun handleResult(result: AuthResult, isLogin: Boolean) {
        _uiState.update { state ->
            when (result) {
                is AuthResult.Success -> {
                    val msg = if (isLogin) null else "Đăng ký thành công! Vui lòng kiểm tra email để xác nhận."
                    state.copy(isLoading = false, errorMessage = null, successMessage = msg)
                }
                is AuthResult.Error -> state.copy(isLoading = false, errorMessage = result.message, successMessage = null)
            }
        }
    }
}
