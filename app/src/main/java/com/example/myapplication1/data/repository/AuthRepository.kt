package com.example.myapplication1.data.repository

import android.util.Log
import com.example.myapplication1.data.remote.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.auth.status.SessionStatus
import io.github.jan.supabase.auth.user.UserInfo
import kotlinx.coroutines.flow.Flow

/**
 * Result wrapper for Auth operations
 */
sealed class AuthResult {
    object Success : AuthResult()
    data class Error(val message: String) : AuthResult()
}

interface AuthRepository {
    val sessionStatus: Flow<SessionStatus>
    suspend fun signUp(email: String, pass: String, name: String? = null): AuthResult
    suspend fun signIn(email: String, pass: String): AuthResult
    suspend fun signOut(): AuthResult
    fun getCurrentUser(): UserInfo?
}

class AuthRepositoryImpl : AuthRepository {
    private val auth = SupabaseClient.client.auth

    override val sessionStatus: Flow<SessionStatus> = auth.sessionStatus

    override suspend fun signUp(email: String, pass: String, name: String?): AuthResult {
        return try {
            val response = auth.signUpWith(Email) {
                this.email = email
                this.password = pass
                if (name != null) {
                    data = kotlinx.serialization.json.buildJsonObject {
                        put("name", kotlinx.serialization.json.JsonPrimitive(name))
                    }
                }
            }
            Log.d("AuthRepository", "Sign up success: $response")
            AuthResult.Success
        } catch (e: Exception) {
            Log.e("AuthRepository", "Sign up error", e)
            AuthResult.Error(mapErrorToVietnamese(e))
        }
    }

    override suspend fun signIn(email: String, pass: String): AuthResult {
        return try {
            auth.signInWith(Email) {
                this.email = email
                this.password = pass
            }
            AuthResult.Success
        } catch (e: Exception) {
            Log.e("AuthRepository", "Sign in error", e)
            AuthResult.Error(mapErrorToVietnamese(e))
        }
    }

    override suspend fun signOut(): AuthResult {
        return try {
            auth.signOut()
            AuthResult.Success
        } catch (e: Exception) {
            AuthResult.Error(mapErrorToVietnamese(e))
        }
    }

    override fun getCurrentUser(): UserInfo? {
        return auth.currentUserOrNull()
    }

    private fun mapErrorToVietnamese(e: Exception): String {
        val message = e.message ?: ""
        Log.e("AuthRepository", "Raw error message: $message")
        return when {
            message.contains("Invalid login credentials", true) -> "Email hoặc mật khẩu không chính xác"
            message.contains("User already registered", true) -> "Email này đã được đăng ký"
            message.contains("Password should be", true) -> "Mật khẩu không đủ độ mạnh"
            message.contains("Email not confirmed", true) -> "Vui lòng xác nhận email trước khi đăng nhập"
            message.contains("network", true) || message.contains("host", true) -> "Lỗi kết nối mạng, vui lòng kiểm tra internet"
            message.contains("database", true) -> "Lỗi cơ sở dữ liệu, vui lòng thử lại sau"
            else -> "Lỗi: ${e.localizedMessage ?: "Không xác định"}"
        }
    }
}
