package com.example.myapplication1

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import com.facebook.CallbackManager
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

// ==========================================
// 8. LOGIN LOGIC (HOÀN THÀNH - SỬA LỖI EMAIL)
// ==========================================
@Composable
fun LoginScreen(
    activity: ComponentActivity,
    callbackManager: CallbackManager,
    onLoginSuccess: (UserData) -> Unit,
    onRegisterClick: () -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val credentialManager = CredentialManager.create(context)
    var isLoading by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Chào mừng bạn",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF0C1E26)
        )
        Text(
            text = "Đăng nhập để tiếp tục",
            fontSize = 14.sp,
            color = Color.Gray,
            modifier = Modifier.padding(top = 8.dp, bottom = 48.dp)
        )

        if (isLoading) {
            CircularProgressIndicator(color = Color(0xFF2E7D32))
        } else {
            Button(
                onClick = {
                    isLoading = true
                    performGoogleLogin(context, credentialManager, coroutineScope) { user ->
                        isLoading = false
                        onLoginSuccess(user)
                    }
                },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDF4B38))
            ) {
                Text(
                    text = "Đăng nhập bằng Google",
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    isLoading = true
                    performFacebookLogin(activity, callbackManager) { user ->
                        isLoading = false
                        onLoginSuccess(user)
                    }
                },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3B5998))
            ) {
                Text(
                    text = "Đăng nhập bằng Facebook",
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            TextButton(onClick = onRegisterClick) {
                Text("Chưa có tài khoản? Đăng ký ngay", color = Color(0xFF2E7D32))
            }
        }
    }
}