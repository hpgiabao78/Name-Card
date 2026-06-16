package com.example.myapplication1

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialException
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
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
import org.json.JSONObject
import java.util.UUID
import com.example.myapplication1.utils.QRCodeHelper
import com.example.myapplication1.utils.VCardHelper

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

// ==========================================
// 5. REGISTER SCREEN (TÍNH HỢP VIEWMODEL)
// ==========================================
@Composable
fun RegisterScreen(navController: androidx.navigation.NavController, cardViewModel: CardViewModel) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isError by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp).verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Đăng ký tài khoản", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(32.dp))
        
        OutlinedTextField(
            value = name, 
            onValueChange = { name = it }, 
            label = { Text("Họ và tên") }, 
            isError = isError && name.isBlank(),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(16.dp))
        
        OutlinedTextField(
            value = email, 
            onValueChange = { email = it }, 
            label = { Text("Email") }, 
            isError = isError && !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches(),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(16.dp))
        
        OutlinedTextField(
            value = password, 
            onValueChange = { password = it }, 
            label = { Text("Mật khẩu") }, 
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = {
                if (name.isBlank() || !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                    isError = true
                } else {
                    val newUser = UserData(
                        id = UUID.randomUUID().toString(),
                        name = name,
                        email = email,
                        provider = "Email"
                    )
                    cardViewModel.updateProfile(newUser)
                    navController.navigate(MainScreen.Card.route) {
                        popUpTo(MainScreen.Register.route) { inclusive = true }
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32))
        ) { Text("Đăng ký") }

        TextButton(onClick = { navController.popBackStack() }) {
            Text("Đã có tài khoản? Đăng nhập", color = Color(0xFF2E7D32))
        }
    }
}

// ==========================================
// 6. CARD SCREEN (XEM/SỬA & XUẤT THẺ CHÍNH)
// ==========================================
@Composable
fun CardScreen(cardViewModel: CardViewModel) {
    val context = LocalContext.current
    val userData by cardViewModel.userState.collectAsState()
    
    // Quản lý trạng thái Chỉnh sửa (Edit Mode)
    var isEditMode by remember { mutableStateOf(false) }
    
    // Quản lý hội thoại Xuất Thẻ (Export Dialog)
    var showExportMenu by remember { mutableStateOf(false) }
    var showQRDialog by remember { mutableStateOf(false) }

    // Địa điểm chứa dữ liệu tạm thời khi ĐANG EDIT thông tin
    var editName by remember { mutableStateOf(userData.name) }
    var editJobTitle by remember { mutableStateOf(userData.jobTitle) }
    var editCompany by remember { mutableStateOf(userData.company) }
    var editBio by remember { mutableStateOf(userData.bio) }
    var editPhone by remember { mutableStateOf(userData.phoneNumber) }
    var editEmail by remember { mutableStateOf(userData.email) }
    var editAddress by remember { mutableStateOf(userData.address) }
    var editCCCD by remember { mutableStateOf(userData.cccd) }
    var editDob by remember { mutableStateOf(userData.dob) }

    // Danh sách liên kết xã hội động (Zalo, Facebook, LinkedIn...)
    var editLinks by remember { mutableStateOf(userData.customLinks) }

    // Đồng bộ lại dữ liệu khi userData thay đổi
    LaunchedEffect(userData, isEditMode) {
        if (!isEditMode) {
            editName = userData.name
            editJobTitle = userData.jobTitle
            editCompany = userData.company
            editBio = userData.bio
            editPhone = userData.phoneNumber
            editEmail = userData.email
            editAddress = userData.address
            editCCCD = userData.cccd
            editDob = userData.dob
            editLinks = userData.customLinks
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header chào mừng
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Thông tin cá nhân,", style = MaterialTheme.typography.bodyLarge)
                    Text(userData.name, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                }
                
                // Nút Chuyển đổi giữa Xem / Sửa
                IconButton(
                    onClick = { isEditMode = !isEditMode },
                    colors = IconButtonDefaults.iconButtonColors(
                        containerColor = if (isEditMode) Color(0xFFC8E6C9) else Color(0xFFE0E0E0)
                    )
                ) {
                    Icon(
                        imageVector = if (isEditMode) Icons.Default.Close else Icons.Default.Edit,
                        contentDescription = "Chuyển độ chế độ",
                        tint = if (isEditMode) Color(0xFF2E7D32) else Color.DarkGray
                    )
                }
            }

            AnimatedContent(
                targetState = isEditMode,
                transitionSpec = {
                    fadeIn() togetherWith fadeOut()
                },
                label = "CardScreenTransition"
            ) { targetEditMode ->
                if (targetEditMode) {
                    // ----------------------------------------
                    // CHẾ ĐỘ CHỈNH SỬA DỮ LIỆU (EDIT MODE)
                    // ----------------------------------------
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Tùy chỉnh thông tin thẻ danh thiếp",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF2E7D32)
                        )

                        var nameError by remember { mutableStateOf(false) }
                        var emailError by remember { mutableStateOf(false) }

                        OutlinedTextField(
                            value = editName,
                            onValueChange = { 
                                editName = it
                                nameError = it.isBlank()
                            },
                            label = { Text("Họ và tên *") },
                            isError = nameError,
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (nameError) {
                            Text("Họ và tên không được để trống", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.labelSmall)
                        }

                        OutlinedTextField(
                            value = editJobTitle,
                            onValueChange = { editJobTitle = it },
                            label = { Text("Chức vụ / Công việc") },
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = editCompany,
                            onValueChange = { editCompany = it },
                            label = { Text("Tên Công ty") },
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = editBio,
                            onValueChange = { editBio = it },
                            label = { Text("Giới thiệu bản thân (Bio)") },
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 2
                        )

                        OutlinedTextField(
                            value = editPhone,
                            onValueChange = { editPhone = it },
                            label = { Text("Số điện thoại") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = editEmail,
                            onValueChange = { 
                                editEmail = it
                                emailError = it.isNotEmpty() && !android.util.Patterns.EMAIL_ADDRESS.matcher(it).matches()
                            },
                            label = { Text("Email liên lạc") },
                            isError = emailError,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (emailError) {
                            Text("Định dạng Email không hợp lệ", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.labelSmall)
                        }

                        OutlinedTextField(
                            value = editCCCD,
                            onValueChange = { editCCCD = it },
                            label = { Text("Số CCCD") },
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = editDob,
                            onValueChange = { editDob = it },
                            label = { Text("Ngày sinh (dd/mm/yyyy)") },
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = editAddress,
                            onValueChange = { editAddress = it },
                            label = { Text("Địa chỉ") },
                            modifier = Modifier.fillMaxWidth()
                        )

                        // --- 2.2 DYNAMIC FIELD LIST MANAGEMENT ---
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Liên kết mạng xã hội / Liên hệ thêm", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyLarge)
                            TextButton(
                                onClick = {
                                    editLinks = editLinks + CustomContactLink()
                                }
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Thêm mạng xã hội", color = Color(0xFF2E7D32))
                            }
                        }

                        if (editLinks.isEmpty()) {
                            Text("Chưa có liên kết mxh nào. Bấm nút phía trên để thêm.", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                        }

                        editLinks.forEachIndexed { index, link ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Chọn Platform Dropdown-like (Giả mạo bằng Click hiển thị đơn giản trong Compose)
                                var showMenuPlatform by remember { mutableStateOf(false) }
                                Box(modifier = Modifier.width(110.dp)) {
                                    OutlinedButton(
                                        onClick = { showMenuPlatform = true },
                                        contentPadding = PaddingValues(horizontal = 8.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(link.platform, fontSize = 12.sp, color = Color.DarkGray)
                                        Icon(Icons.Default.ArrowDropDown, contentDescription = null, modifier = Modifier.size(12.dp))
                                    }
                                    DropdownMenu(expanded = showMenuPlatform, onDismissRequest = { showMenuPlatform = false }) {
                                        listOf("Zalo", "Facebook", "LinkedIn", "Phone", "Email", "Website", "Custom").forEach { platform ->
                                            DropdownMenuItem(
                                                text = { Text(platform) },
                                                onClick = {
                                                    editLinks = editLinks.toMutableList().apply {
                                                        this[index] = link.copy(platform = platform)
                                                    }
                                                    showMenuPlatform = false
                                                }
                                            )
                                        }
                                    }
                                }

                                // Ô nhập thông tin của liên kết
                                OutlinedTextField(
                                    value = link.value,
                                    onValueChange = { newVal ->
                                        editLinks = editLinks.toMutableList().apply {
                                            this[index] = link.copy(value = newVal)
                                        }
                                    },
                                    placeholder = { Text("Link liên kết hoặc SĐT...") },
                                    modifier = Modifier.weight(1f),
                                    textStyle = LocalTextStyle.current.copy(fontSize = 13.sp)
                                )

                                // Nút Thùng Rác để Xóa liên kết động
                                IconButton(
                                    onClick = {
                                        editLinks = editLinks.toMutableList().apply {
                                            removeAt(index)
                                        }
                                    }
                                ) {
                                    Icon(Icons.Default.Delete, contentDescription = "Xóa trường", tint = Color(0xFFD32F2F))
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Nút Hành Động Kết Thúc Edit
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedButton(
                                onClick = { isEditMode = false }, // HỦY
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Hủy bỏ", color = Color.DarkGray)
                            }

                            Button(
                                onClick = {
                                    if (editName.isBlank()) {
                                        nameError = true
                                        Toast.makeText(context, "Vui lòng nhập họ tên", Toast.LENGTH_SHORT).show()
                                        return@Button
                                    }
                                    if (editEmail.isNotEmpty() && !android.util.Patterns.EMAIL_ADDRESS.matcher(editEmail).matches()) {
                                        emailError = true
                                        Toast.makeText(context, "Vui lòng nhập đúng định dạng email", Toast.LENGTH_SHORT).show()
                                        return@Button
                                    }

                                    // Thực hiện LƯU THÔNG TIN
                                    val updatedUser = userData.copy(
                                        name = editName,
                                        jobTitle = editJobTitle,
                                        company = editCompany,
                                        bio = editBio,
                                        phoneNumber = editPhone,
                                        email = editEmail,
                                        address = editAddress,
                                        cccd = editCCCD,
                                        dob = editDob,
                                        customLinks = editLinks.filter { it.value.isNotBlank() }
                                    )
                                    cardViewModel.updateProfile(updatedUser)
                                    Toast.makeText(context, "Đã lưu thông tin danh thiếp!", Toast.LENGTH_SHORT).show()
                                    isEditMode = false
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Lưu thay đổi", color = Color.White)
                            }
                        }
                    }
                } else {
                    // ----------------------------------------
                    // CHẾ ĐỘ XEM THẺ (PREVIEW/XEM CARD CHI TIẾT)
                    // ----------------------------------------
                    Column(
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        // Thẩm mỹ của Danh Danh Thiếp Đồ Họa Thông Minh TAP CARD
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(230.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF0F2630)),
                            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                        ) {
                            Box(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                                // Background trang trí
                                Box(
                                    modifier = Modifier
                                        .size(150.dp)
                                        .background(Color(0x06FFFFFF), CircleShape)
                                        .align(Alignment.BottomEnd)
                                        .offset(x = 60.dp, y = 60.dp)
                                )

                                Column(
                                    modifier = Modifier.fillMaxSize(),
                                    verticalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            "TAP CARD PRO",
                                            color = Color(0xFF81C784),
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 1.5.sp
                                        )
                                        Icon(
                                            imageVector = Icons.Default.Nfc,
                                            contentDescription = "Chíp NFC",
                                            tint = Color.White,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }

                                    Column {
                                        Text(
                                            text = userData.name.uppercase(),
                                            color = Color.White,
                                            fontSize = 20.sp,
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 0.5.sp
                                        )
                                        if (userData.jobTitle.isNotEmpty() || userData.company.isNotEmpty()) {
                                            Text(
                                                text = "${userData.jobTitle} ${if(userData.company.isNotEmpty()) "@ " + userData.company else ""}",
                                                color = Color.LightGray,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Medium,
                                                modifier = Modifier.padding(top = 2.dp)
                                            )
                                        }
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.Bottom
                                    ) {
                                        if (userData.email.isNotEmpty()) {
                                            Text(
                                                text = userData.email,
                                                color = Color.Gray,
                                                fontSize = 12.sp,
                                                fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                                            )
                                        } else {
                                            Text("danh_thiep.vcf", color = Color.DarkGray, fontSize = 11.sp)
                                        }
                                        
                                        Text(
                                            text = "SMART CARD",
                                            color = Color.White.copy(alpha = 0.3f),
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }

                        // Phần Bio thông tin tóm lược
                        if (userData.bio.isNotEmpty()) {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFFF1F5F9))
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text("Lời giới thiệu", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall, color = Color.Gray)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(userData.bio, fontSize = 14.sp, color = Color.DarkGray)
                                }
                            }
                        }

                        // Danh sách chip liên lạc của người dùng
                        Text("Thông tin liên hệ & Mạng xã hội", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                        
                        FlowLayoutWrapper {
                            // Chip SĐT
                            if (userData.phoneNumber.isNotEmpty()) {
                                ContactVerticalChip(icon = Icons.Default.Phone, label = "Điện thoại", value = userData.phoneNumber)
                            }
                            // Chip Email
                            if (userData.email.isNotEmpty()) {
                                ContactVerticalChip(icon = Icons.Default.Email, label = "Email", value = userData.email)
                            }
                            // Chip Địa chỉ
                            if (userData.address.isNotEmpty()) {
                                ContactVerticalChip(icon = Icons.Default.LocationOn, label = "Địa chỉ", value = userData.address)
                            }
                            // CCCD
                            if (userData.cccd.isNotEmpty()) {
                                ContactVerticalChip(icon = Icons.Default.Badge, label = "CCCD", value = userData.cccd)
                            }
                            
                            // Các mạng xã hội động được tải lên
                            userData.customLinks.forEach { link ->
                                val icon = when(link.platform.lowercase()) {
                                    "facebook" -> Icons.Default.Facebook
                                    "linkedin" -> Icons.Default.Link
                                    "zalo" -> Icons.Default.ChatBubble
                                    "phone" -> Icons.Default.Phone
                                    "email" -> Icons.Default.Email
                                    else -> Icons.Default.Language
                                }
                                ContactVerticalChip(icon = icon, label = link.platform, value = link.value)
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // NÚT PHƯƠNG THỨC XUẤT THẺ RA NGOÀI (VIEW & EXPORT)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Button(
                                onClick = { showExportMenu = true },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32))
                            ) {
                                Icon(Icons.Default.IosShare, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Xem & Xuất Thẻ")
                            }
                        }
                    }
                }
            }
        }
    }

    // Modal hiển thị các Option Xuất Bản (Export Options BottomSheet / Dialog)
    if (showExportMenu) {
        AlertDialog(
            onDismissRequest = { showExportMenu = false },
            title = { Text("Lựa chọn Xuất danh thiếp", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Sao chép dữ liệu, in ấn mã QR cá nhân hoặc tải file danh bạ tiêu chuẩn về điện thoại để truyền tải không chạm.")
                    
                    HorizontalDivider()
                    
                    // Option 1: Xuất file VCF
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                showExportMenu = false
                                // Triển khai helper xuất file danh bạ VCF an toàn qua FileProvider
                                VCardHelper.shareVCard(context, userData)
                            }
                            .padding(vertical = 12.dp, horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(Color(0xFFE8F5E9), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.FileDownload, contentDescription = null, tint = Color(0xFF2E7D32))
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text("Tải Danh Thiếp (File VCF)", fontWeight = FontWeight.Bold)
                            Text("Lưu trữ trực tiếp vào danh bạ danh bạ gốc", fontSize = 12.sp, color = Color.Gray)
                        }
                    }

                    // Option 2: Hiển thị QR Code
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                showExportMenu = false
                                showQRDialog = true
                            }
                            .padding(vertical = 12.dp, horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(Color(0xFFE3F2FD), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.QrCodeScanner, contentDescription = null, tint = Color(0xFF1976D2))
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text("Xem Mã QR Danh Thiếp", fontWeight = FontWeight.Bold)
                            Text("Quét mã tức thì bằng thiết bị khác", fontSize = 12.sp, color = Color.Gray)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showExportMenu = false }) { Text("Đóng", color = Color.DarkGray) }
            }
        )
    }

    // Dialog Hiển thị QR Code kèm nút download lưu gallery ảnh
    if (showQRDialog) {
        val qrContent = "https://yourcardapp.com/profile/${userData.id.ifEmpty { "guest" }}"
        val qrBitmap = remember(qrContent) {
            QRCodeHelper.generateQRCodeBitmap(qrContent, 500)
        }

        AlertDialog(
            onDismissRequest = { showQRDialog = false },
            title = { Text("Mã QR của bạn", fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth()) },
            text = {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Quét mã dưới đây để xem thông tin của bạn trên trình duyệt.", fontSize = 13.sp, color = Color.Gray)
                    
                    if (qrBitmap != null) {
                        AsyncImage(
                            model = qrBitmap,
                            contentDescription = "QR Code của bạn",
                            modifier = Modifier
                                .size(180.dp)
                                .background(Color.White, RoundedCornerShape(8.dp))
                                .padding(8.dp),
                            contentScale = ContentScale.Fit
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(180.dp)
                                .background(Color.LightGray, RoundedCornerShape(8.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("Không thể tạo QR Code", color = Color.DarkGray)
                        }
                    }

                    Text(
                        text = qrContent,
                        fontSize = 11.sp,
                        color = Color(0xFF2E7D32),
                        fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        qrBitmap?.let {
                            val saved = QRCodeHelper.saveQRCodeToGallery(context, it)
                            if (saved) {
                                Toast.makeText(context, "Đã lưu mã QR vào Thư viện thư mục ảnh!", Toast.LENGTH_SHORT).show()
                            } else {
                                Toast.makeText(context, "Không thể lưu mã QR", Toast.LENGTH_SHORT).show()
                            }
                        }
                        showQRDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32))
                ) {
                    Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Tải hình ảnh QR", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showQRDialog = false }) { Text("Đóng", color = Color.DarkGray) }
            }
        )
    }
}

// ==========================================
// 7. COMPOSABLE PHỤ TRỢ (HELPER COMPOSABLES)
// ==========================================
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
        Text(text = "Chào mừng bạn", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0C1E26))
        Text(text = "Đăng nhập để tiếp tục", fontSize = 14.sp, color = Color.Gray, modifier = Modifier.padding(top = 8.dp, bottom = 48.dp))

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
            ) { Text(text = "Đăng nhập bằng Google", color = Color.White, fontWeight = FontWeight.Bold) }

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
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3B5998))
            ) { Text(text = "Đăng nhập bằng Facebook", color = Color.White, fontWeight = FontWeight.Bold) }

            Spacer(modifier = Modifier.height(16.dp))

            TextButton(onClick = onRegisterClick) {
                Text("Chưa có tài khoản? Đăng ký ngay", color = Color(0xFF2E7D32))
            }
        }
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
                        model = qrBitmap,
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
