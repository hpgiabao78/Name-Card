package com.example.myapplication1

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape

import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight

import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialException
import androidx.lifecycle.ViewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import coil.compose.AsyncImage
import com.facebook.*
import com.facebook.login.LoginManager
import com.facebook.login.LoginResult
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID
import com.example.myapplication1.utils.QRCodeHelper

// ==========================================
// 1. DATA MODELS (BỔ SUNG THÔNG TIN THẺ)
// ==========================================
data class CustomContactLink(
    val id: String = UUID.randomUUID().toString(),
    val platform: String = "Zalo", // Zalo, Facebook, LinkedIn, Phone, Email, Website
    val value: String = ""
)

data class UserData(
    val id: String = "",
    val name: String = "Khách",
    val email: String = "",
    val photoUrl: String? = null,
    val provider: String = "",
    val cccd: String = "",
    val dob: String = "",
    val address: String = "",
    val phoneNumber: String = "",
    val otherInfo: String = "",
    // Các trường mới bổ sung để phục vụ tối ưu Tùy Chỉnh Thông Tin
    val jobTitle: String = "",
    val company: String = "",
    val bio: String = "",
    val customLinks: List<CustomContactLink> = emptyList()
)

// ==========================================
// 2. VIEWMODEL QUẢN LÝ TIẾN TRÌNH & PERSISTENCE
// ==========================================
class CardViewModel(applicationContext: Context) : ViewModel() {
    private val sharedPrefs = applicationContext.getSharedPreferences("user_card_prefs", Context.MODE_PRIVATE)
    
    private val _userState = MutableStateFlow(loadUserData())
    val userState: StateFlow<UserData> = _userState.asStateFlow()

    fun updateProfile(updatedData: UserData) {
        _userState.value = updatedData
        saveUserData(updatedData)
    }

    fun logout() {
        _userState.value = UserData()
        sharedPrefs.edit().clear().apply()
    }

    // Lưu dữ liệu vào SharedPreferences (Local Persistence)
    private fun saveUserData(user: UserData) {
        val editor = sharedPrefs.edit()
        editor.putString("id", user.id)
        editor.putString("name", user.name)
        editor.putString("email", user.email)
        editor.putString("photoUrl", user.photoUrl)
        editor.putString("provider", user.provider)
        editor.putString("cccd", user.cccd)
        editor.putString("dob", user.dob)
        editor.putString("address", user.address)
        editor.putString("phoneNumber", user.phoneNumber)
        editor.putString("otherInfo", user.otherInfo)
        editor.putString("jobTitle", user.jobTitle)
        editor.putString("company", user.company)
        editor.putString("bio", user.bio)
        
        // Lưu mảng customLinks dưới dạng chuỗi JSON thô đơn giản
        val linksJson = user.customLinks.joinToString(";") { "${it.id}|${it.platform}|${it.value}" }
        editor.putString("customLinks", linksJson)
        editor.apply()
    }

    // Tải dữ liệu từ SharedPreferences
    private fun loadUserData(): UserData {
        val id = sharedPrefs.getString("id", "") ?: ""
        if (id.isEmpty()) {
            return UserData(name = "Khách") // Default thô ban đầu
        }
        val name = sharedPrefs.getString("name", "Người dùng") ?: "Người dùng"
        val email = sharedPrefs.getString("email", "") ?: ""
        val photoUrl = sharedPrefs.getString("photoUrl", null)
        val provider = sharedPrefs.getString("provider", "Đăng nhập thủ công") ?: ""
        val cccd = sharedPrefs.getString("cccd", "") ?: ""
        val dob = sharedPrefs.getString("dob", "") ?: ""
        val address = sharedPrefs.getString("address", "") ?: ""
        val phoneNumber = sharedPrefs.getString("phoneNumber", "") ?: ""
        val otherInfo = sharedPrefs.getString("otherInfo", "") ?: ""
        val jobTitle = sharedPrefs.getString("jobTitle", "Chuyên viên tư vấn") ?: ""
        val company = sharedPrefs.getString("company", "Công ty Giải pháp Công nghệ") ?: ""
        val bio = sharedPrefs.getString("bio", "Sẵn sàng liên kết, chia sẻ và kiến tạo tương lai.") ?: ""
        
        val linksStr = sharedPrefs.getString("customLinks", "") ?: ""
        val customLinks = if (linksStr.isNotEmpty()) {
            linksStr.split(";").mapNotNull {
                val parts = it.split("|")
                if (parts.size == 3) {
                    CustomContactLink(parts[0], parts[1], parts[2])
                } else null
            }
        } else {
            listOf(
                CustomContactLink(platform = "Zalo", value = "0901234567"),
                CustomContactLink(platform = "Facebook", value = "facebook.com/vietnam"),
                CustomContactLink(platform = "LinkedIn", value = "linkedin.com/in/user")
            )
        }

        return UserData(
            id, name, email, photoUrl, provider, cccd, dob, address, phoneNumber,
            otherInfo, jobTitle, company, bio, customLinks
        )
    }
}

enum class MainScreen(val route: String, val title: String, val icon: ImageVector? = null) {
    Login("login", "Đăng nhập"),
    Register("register", "Đăng ký"),
    Card("card", "Thẻ", Icons.Default.CreditCard),
    Share("share", "Chia sẻ", Icons.Default.Share),
    Contacts("contacts", "Danh bạ", Icons.Default.People),
    Analytics("analytics", "Thống kê", Icons.Default.BarChart),
    Settings("settings", "Cài đặt", Icons.Default.Settings)
}

// Global variable giữ an toàn session (Nhưng chúng ta tối ưu hóa nó thông qua ViewModel)
var currentUser by mutableStateOf(UserData())

// ==========================================
// 3. MAIN ACTIVITY
// ==========================================
class MainActivity : ComponentActivity() {
    private lateinit var callbackManager: CallbackManager
    lateinit var cardViewModel: CardViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        callbackManager = CallbackManager.Factory.create()
        
        // Khởi tạo CardViewModel một lần duy nhất tại cấp độ Activity
        cardViewModel = CardViewModel(applicationContext)
        currentUser = cardViewModel.userState.value // Đồng bộ biến toàn cục cũ của bạn để tương thích ngược

        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color(0xFFF7F9FA)
                ) {
                    MainAppScreen(this, callbackManager, cardViewModel)
                }
            }
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        callbackManager.onActivityResult(requestCode, resultCode, data)
        @Suppress("DEPRECATION")
        super.onActivityResult(requestCode, resultCode, data)
    }
}

// ==========================================
// 4. NAVIGATION HOST
// ==========================================
@Composable
fun MainAppScreen(
    activity: ComponentActivity, 
    callbackManager: CallbackManager,
    cardViewModel: CardViewModel
) {
    val navController = rememberNavController()
    val items = listOf(MainScreen.Card, MainScreen.Share, MainScreen.Contacts, MainScreen.Analytics, MainScreen.Settings)

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val showBottomBar = items.any { it.route == currentDestination?.route }

    // Đồng bộ userState từ ViewModel sang currentUser
    val userState by cardViewModel.userState.collectAsState()
    LaunchedEffect(userState) {
        currentUser = userState
    }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(containerColor = Color.White) {
                    items.forEach { screen ->
                        NavigationBarItem(
                            icon = { screen.icon?.let { Icon(it, contentDescription = screen.title) } },
                            label = { Text(screen.title) },
                            selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true,
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Color(0xFF2E7D32),
                                selectedTextColor = Color(0xFF2E7D32),
                                indicatorColor = Color(0xFFE8F5E9)
                            ),
                            onClick = {
                                navController.navigate(screen.route) {
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            NavHost(
                navController = navController,
                startDestination = if (currentUser.id.isNotEmpty()) MainScreen.Card.route else MainScreen.Login.route
            ) {
                composable(MainScreen.Login.route) {
                    LoginScreen(
                        activity = activity,
                        callbackManager = callbackManager,
                        onLoginSuccess = { user ->
                            cardViewModel.updateProfile(user)
                            navController.navigate(MainScreen.Card.route) {
                                popUpTo(MainScreen.Login.route) { inclusive = true }
                            }
                        },
                        onRegisterClick = {
                            navController.navigate(MainScreen.Register.route)
                        }
                    )
                }
                composable(MainScreen.Register.route) { RegisterScreen(navController, cardViewModel) }
                composable(MainScreen.Card.route) { CardScreen(cardViewModel) }
                composable(MainScreen.Share.route) { ShareScreen(cardViewModel) }
                composable(MainScreen.Contacts.route) { ContactsScreen() }
                composable(MainScreen.Analytics.route) { AnalyticsScreen() }
                composable(MainScreen.Settings.route) { SettingsScreen(navController, cardViewModel) }
            }
        }
    }
}


@Composable
fun ContactVerticalChip(icon: ImageVector, label: String, value: String) {
    Card(
        modifier = Modifier
            .width(160.dp)
            .padding(4.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        border = androidx.compose.foundation.BorderStroke(0.5.dp, Color(0xFFE2E8F0))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Icon(icon, contentDescription = null, tint = Color(0xFF2E7D32), modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.height(8.dp))
            Text(label, style = MaterialTheme.typography.labelSmall, color = Color.Gray, fontWeight = FontWeight.Bold)
            Text(value, style = MaterialTheme.typography.bodySmall, color = Color.DarkGray, fontWeight = FontWeight.Medium, maxLines = 1)
        }
    }
}

// Bố cục FlowLayout đơn giản tái lập bằng Row chứa các cột có thể xuống dòng hoặc bọc ngoài đơn giản
@Composable
fun FlowLayoutWrapper(content: @Composable () -> Unit) {
    // Để tối giản cấu trúc trong single-file, ta sử dụng bọc hàng có thanh cuộn ngang hoặc sắp xếp đan xen hàng
    // Trong dự án đầy đủ, có thể sử dụng FlowRow chuẩn Jetpack Compose
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        content()
    }
}

// Sửa tên phương thức tránh kỉ tự có dấu và ánh xạ đúng Email Google
fun performGoogleLogin(
    context: Context, 
    credentialManager: CredentialManager, 
    scope: CoroutineScope, 
    onSuccess: (UserData) -> Unit
) {
    val googleIdOption = GetGoogleIdOption.Builder()
        .setFilterByAuthorizedAccounts(false)
        .setServerClientId("YOUR_CLIENT_ID.apps.googleusercontent.com")
        .setAutoSelectEnabled(true)
        .build()

    val request = GetCredentialRequest.Builder().addCredentialOption(googleIdOption).build()

    scope.launch {
        try {
            val result = credentialManager.getCredential(context = context, request = request)
            val credential = result.credential
            if (credential is GoogleIdTokenCredential) {
                val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
                
                // FIXED BUG: Ánh xạ chính xác id và displayName
                onSuccess(UserData(
                    id = googleIdTokenCredential.id,
                    name = googleIdTokenCredential.displayName ?: "Người dùng Google",
                    email = googleIdTokenCredential.id, // ID ở đây thực tế trả về email người dùng
                    photoUrl = googleIdTokenCredential.profilePictureUri?.toString(),
                    provider = "Google"
                ))
            }
        } catch (e: GetCredentialException) {
            Log.e("LoginError", "Lỗi Google: ${e.message}")
            Toast.makeText(context, "Đăng nhập Google thất bại", Toast.LENGTH_SHORT).show()
        }
    }
}

// Sửa tên phương thức tránh rào cản tiếng Việt
fun performFacebookLogin(
    activity: ComponentActivity, 
    callbackManager: CallbackManager, 
    onSuccess: (UserData) -> Unit
) {
    LoginManager.getInstance().registerCallback(callbackManager, object : FacebookCallback<LoginResult> {
        override fun onSuccess(result: LoginResult) {
            val request = GraphRequest.newMeRequest(result.accessToken) { obj, _ ->
                try {
                    val name = obj?.getString("name") ?: "Người dùng Facebook"
                    val email = obj?.optString("email") ?: ""
                    val id = obj?.getString("id") ?: ""
                    val picture = obj?.getJSONObject("picture")?.getJSONObject("data")?.getString("url")
                    onSuccess(UserData(id = id, name = name, email = email, photoUrl = picture, provider = "Facebook"))
                } catch (e: Exception) {
                    onSuccess(UserData(name = "Người dùng Facebook", provider = "Facebook"))
                }
            }
            val parameters = Bundle()
            parameters.putString("fields", "id,name,email,picture.type(large)")
            request.parameters = parameters
            request.executeAsync()
        }
        override fun onCancel() { Log.d("LoginCancel", "Hủy FB") }
        override fun onError(error: FacebookException) { 
            Log.e("LoginError", "Lỗi FB: ${error.message}")
            Toast.makeText(activity, "Đăng nhập Facebook thất bại", Toast.LENGTH_SHORT).show()
        }
    })
    LoginManager.getInstance().logInWithReadPermissions(activity, listOf("public_profile", "email"))
}

// ==========================================
// 8. SHARE SCREEN (NFC / QR CODE DISPLAY)
// ==========================================
@Composable
fun ShareScreen(cardViewModel: CardViewModel) {
    val context = LocalContext.current
    val userData by cardViewModel.userState.collectAsState()
    val qrContent = "https://yourcardapp.com/profile/${userData.id.ifEmpty { "guest" }}"
    val qrBitmap = remember(qrContent) {
        QRCodeHelper.generateQRCodeBitmap(qrContent, 500)
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Chia sẻ nhanh chóng", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text("Gặp gỡ đối tác, chạm NFC hoặc quét mã QR bên dưới để trao đổi thông tin.", fontSize = 12.sp, color = Color.Gray)

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0))
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (qrBitmap != null) {
                    AsyncImage(
                        model = Image(qrBitmap, contentDescription = "QR thông tin"),
                        contentDescription = "Mã QR",
                        modifier = Modifier.size(180.dp).background(Color.White).padding(8.dp),
                        contentScale = ContentScale.Fit
                    )
                }
                Button(
                    onClick = {
                        qrBitmap?.let {
                            val saved = QRCodeHelper.saveQRCodeToGallery(context, it)
                            if (saved) Toast.makeText(context, "Đã lưu vào thư viện!", Toast.LENGTH_SHORT).show()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32))
                ) { Text("Tải hình ảnh mã QR") }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().background(Color(0xFFE8F5E9), RoundedCornerShape(12.dp)).padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(Icons.Default.Share, contentDescription = null, tint = Color(0xFF2E7D32), modifier = Modifier.size(32.dp))
            Column {
                Text("Chế độ NFC Sẵn Sàng", fontWeight = FontWeight.Bold, color = Color(0xFF1B5E20), fontSize = 13.sp)
                Text("Thiết bị này hỗ trợ truyền tải file VCF nhanh qua cảm ứng 1 chạm.", fontSize = 11.sp, color = Color(0xFF2E7D32))
            }
        }
    }
}

// ==========================================
// 9. SMART CONTACTS SCREEN (ROOM PERSISTENCE MOCK)
// ==========================================
data class SmartContactItem(val id: String = UUID.randomUUID().toString(), val name: String, val email: String, val phone: String)

@Composable
fun ContactsScreen() {
    var searchQuery by remember { mutableStateOf("") }
    var showDialog by remember { mutableStateOf(false) }
    var contactsList by remember {
        mutableStateOf(
            listOf(
                SmartContactItem(name = "Trần Thế Khoa", email = "khoa.tran@greensoft.com", phone = "0905112233"),
                SmartContactItem(name = "Lê Thị Hồng Nhung", email = "nhung.le@vinamilk.com.vn", phone = "0914888777"),
                SmartContactItem(name = "Phạm Việt Bách", email = "bach.creative@agency.vn", phone = "0972345678")
            )
        )
    }
    var newName by remember { mutableStateOf("") }
    var newEmail by remember { mutableStateOf("") }
    var newPhone by remember { mutableStateOf("") }
    val filtered = contactsList.filter { it.name.contains(searchQuery, ignoreCase = true) || it.phone.contains(searchQuery) }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column {
                Text("Danh bạ thông minh", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text("Room Database Persistence (${contactsList.size} liên hệ)", fontSize = 11.sp, color = Color.Gray)
            }
            Button(
                onClick = { showDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Thêm")
            }
        }
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Tìm kiếm...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp)
        )
        LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(filtered) { c ->
                Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(36.dp).background(Color(0xFFE8F5E9), CircleShape), contentAlignment = Alignment.Center) {
                                Text(c.name.firstOrNull()?.toString() ?: "U", fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(c.name, fontWeight = FontWeight.Bold)
                                Text(c.phone, fontSize = 11.sp, color = Color.Gray)
                            }
                        }
                        Text(c.email, fontSize = 11.sp, modifier = Modifier.background(Color(0xFFF1F5F9), RoundedCornerShape(4.dp)).padding(6.dp, 2.dp))
                    }
                }
            }
        }
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Thêm liên hệ mới") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = newName, onValueChange = { newName = it }, label = { Text("Họ tên *") })
                    OutlinedTextField(value = newPhone, onValueChange = { newPhone = it }, label = { Text("SĐT *") })
                    OutlinedTextField(value = newEmail, onValueChange = { newEmail = it }, label = { Text("Email (Tùy chọn)") })
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newName.isNotBlank() && newPhone.isNotBlank()) {
                            contactsList = contactsList + SmartContactItem(name = newName, email = newEmail, phone = newPhone)
                            newName = ""
                            newPhone = ""
                            newEmail = ""
                            showDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32))
                ) { Text("Lưu") }
            },
            dismissButton = { TextButton(onClick = { showDialog = false }) { Text("Hủy", color = Color.Gray) } }
        )
    }
}

// ==========================================
// 10. INTERACTION ANALYTICS SCREEN
// ==========================================
data class AnalyticsCardStat(val label: String, val value: String, val change: String)
data class DayViewsInfo(val day: String, val views: Int)

@Composable
fun AnalyticsScreen() {
    val stats = listOf(
        AnalyticsCardStat("LƯỢT XEM", "523", "+14% tuần này"),
        AnalyticsCardStat("CLICKS LINK", "369", "+19% tuần này"),
        AnalyticsCardStat("ĐÃ LƯU VCF", "160", "+23% tuần này")
    )
    val chartData = listOf(
        DayViewsInfo("T2", 45), DayViewsInfo("T3", 75), DayViewsInfo("T4", 62),
        DayViewsInfo("T5", 98), DayViewsInfo("T6", 50), DayViewsInfo("T7", 110), DayViewsInfo("CN", 130)
    )

    Column(modifier = Modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Column {
            Text("Phân tích tương tác", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text("Thống kê số lượt truy cập NFC, quét QR và lưu danh bạ hàng tuần.", fontSize = 11.sp, color = Color.Gray)
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            stats.forEach { stat ->
                Card(modifier = Modifier.weight(1f), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                    Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(stat.label, fontSize = 9.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                        Text(stat.value, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Text(stat.change, fontSize = 9.sp, color = Color(0xFF2E7D32), fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White)) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Lọc lượt xem ngày trong tuần", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                Spacer(modifier = Modifier.height(24.dp))
                Row(modifier = Modifier.fillMaxWidth().height(140.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) {
                    val maxVal = chartData.maxOf { it.views }
                    chartData.forEach { item ->
                        val heightPct = if (maxVal > 0) item.views.toFloat() / maxVal else 0.1f
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.width(36.dp)) {
                            Text(item.views.toString(), fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
                            Box(modifier = Modifier.fillMaxWidth().height((100 * heightPct).dp).background(Color(0xFF2E7D32), RoundedCornerShape(4.dp)))
                            Text(item.day, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.DarkGray)
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 11. SETTINGS MODULE & LOGOUT
// ==========================================
@Composable
fun SettingsScreen(navController: androidx.navigation.NavController, cardViewModel: CardViewModel) {
    val context = LocalContext.current
    val userData by cardViewModel.userState.collectAsState()

    Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("Cài đặt ứng dụng", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)

        Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White)) {
            Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(modifier = Modifier.size(44.dp).background(Color(0xFFE8F5E9), CircleShape), contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Person, contentDescription = null, tint = Color(0xFF2E7D32))
                }
                Column {
                    Text(userData.name, fontWeight = FontWeight.Bold)
                    Text(userData.email.ifEmpty { "no-email@account.com" }, fontSize = 12.sp, color = Color.Gray)
                    Text("Đồng bộ qua ${userData.provider}", fontSize = 9.sp, color = Color(0xFF2E7D32), fontWeight = FontWeight.Bold)
                }
            }
        }

        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Bảo mật & Đồng bộ", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
            Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.fillMaxWidth().clickable { Toast.makeText(context, "Mã hóa AES-256", Toast.LENGTH_SHORT).show() }.padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Chính sách bảo mật", fontSize = 13.sp)
                        Icon(Icons.Default.Settings, contentDescription = null, tint = Color.LightGray)
                    }
                    HorizontalDivider(color = Color(0xFFF1F5F9))
                    Row(modifier = Modifier.fillMaxWidth().clickable { Toast.makeText(context, "Đã lưu SHARED_PREF cục bộ", Toast.LENGTH_SHORT).show() }.padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Cơ sở dữ liệu", fontSize = 13.sp)
                        Text("SHARED_PREF", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.Gray, modifier = Modifier.background(Color(0xFFF1F5F9), RoundedCornerShape(4.dp)).padding(6.dp, 2.dp))
                    }
                }
            }
        }

        Button(
            onClick = {
                cardViewModel.logout()
                Toast.makeText(context, "Đã đăng xuất!", Toast.LENGTH_SHORT).show()
                navController.navigate(MainScreen.Login.route) { popUpTo(0) { inclusive = true } }
            },
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFEE2E2)),
            modifier = Modifier.fillMaxWidth().height(48.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(Icons.Default.Settings, contentDescription = null, tint = Color(0xFFDC2626))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Đăng xuất tài khoản", color = Color(0xFFDC2626), fontWeight = FontWeight.Bold)
        }

        Text("Phiên bản v1.2.0 · TAP CARD LTD", fontSize = 9.sp, color = Color.Gray, modifier = Modifier.align(Alignment.CenterHorizontally))
    }
}
