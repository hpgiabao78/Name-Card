package com.example.myapplication1.ui.screens.card

import android.Manifest
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.core.content.ContextCompat
import com.example.myapplication1.data.model.UserCard
import com.example.myapplication1.domain.recommendation.CategoryClassifier
import com.example.myapplication1.domain.recommendation.JobVectorizer
import com.example.myapplication1.ui.components.AnimatedCounterText
import com.example.myapplication1.ui.components.LiveDot
import com.example.myapplication1.ui.screens.scanner.ScannerMode
import com.example.myapplication1.ui.screens.scanner.SmartScannerView
import com.example.myapplication1.ui.theme.EmeraldPrimary
import com.example.myapplication1.ui.theme.EmeraldSecondary
import com.example.myapplication1.ui.viewmodel.CardViewModel
import com.example.myapplication1.utils.QRCodeHelper
import com.example.myapplication1.utils.VCardHelper
import kotlinx.coroutines.delay
import org.json.JSONObject

@Composable
fun CardScreen(cardViewModel: CardViewModel) {
    val context = LocalContext.current
    val userData by cardViewModel.userState.collectAsState()
    val isDark by cardViewModel.isDarkMode.collectAsState()
    val stats by cardViewModel.cardStats.collectAsState()

    var isEditMode by remember { mutableStateOf(false) }
    val requestEdit by cardViewModel.requestEditMode.collectAsState()

    LaunchedEffect(requestEdit) {
        if (requestEdit) {
            isEditMode = true
            cardViewModel.consumeEditModeRequest()
        }
    }

    var showScanner by remember { mutableStateOf(false) }
    var scannerMode by remember { mutableStateOf(ScannerMode.QR) }
    var showQRDialog by remember { mutableStateOf(false) }

    var editName by remember { mutableStateOf(userData.name) }
    var editJobTitle by remember { mutableStateOf(userData.jobTitle) }
    var editCompany by remember { mutableStateOf(userData.company) }
    var editBio by remember { mutableStateOf(userData.bio) }
    var editPhone by remember { mutableStateOf(userData.phoneNumber) }
    var editEmail by remember { mutableStateOf(userData.email) }
    var editAddress by remember { mutableStateOf(userData.address) }

    var hasCameraPermission by remember {
        mutableStateOf(ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED)
    }

    var storagePermissionGranted by remember {
        mutableStateOf(
            android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.WRITE_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED
        )
    }

    val storageLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { granted -> storagePermissionGranted = granted }
    )

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { granted ->
            hasCameraPermission = granted
            if (granted) showScanner = true else Toast.makeText(context, "Cần quyền Camera để quét", Toast.LENGTH_SHORT).show()
        }
    )

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(modifier = Modifier.size(40.dp), shape = CircleShape, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f)) { }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("XIN CHÀO,", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                    Text(userData.name, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
                }
                IconButton(onClick = { isEditMode = !isEditMode }) {
                    Icon(if (isEditMode) Icons.Default.Close else Icons.Default.Edit, null, tint = MaterialTheme.colorScheme.primary)
                }
                IconButton(onClick = { cardViewModel.toggleDarkMode() }) {
                    Icon(if (isDark) Icons.Default.LightMode else Icons.Default.DarkMode, null, tint = MaterialTheme.colorScheme.primary)
                }
                Surface(modifier = Modifier.size(40.dp), shape = CircleShape, color = MaterialTheme.colorScheme.surface, shadowElevation = 1.dp) {
                    Icon(Icons.Default.Notifications, null, modifier = Modifier.padding(10.dp), tint = MaterialTheme.colorScheme.primary)
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            AnimatedContent(targetState = isEditMode, label = "EditTransition") { targetEditMode ->
                if (targetEditMode) {
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Text("Cập nhật hồ sơ", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = MaterialTheme.colorScheme.primary)
                        OutlinedTextField(value = editName, onValueChange = { editName = it }, label = { Text("Họ tên") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = editJobTitle, onValueChange = { editJobTitle = it }, label = { Text("Công việc") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = editCompany, onValueChange = { editCompany = it }, label = { Text("Công ty") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = editBio, onValueChange = { editBio = it }, label = { Text("Giới thiệu") }, modifier = Modifier.fillMaxWidth(), minLines = 2)
                        OutlinedTextField(value = editPhone, onValueChange = { editPhone = it }, label = { Text("SĐT") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = editEmail, onValueChange = { editEmail = it }, label = { Text("Email") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = editAddress, onValueChange = { editAddress = it }, label = { Text("Địa chỉ") }, modifier = Modifier.fillMaxWidth())
                        Button(
                            onClick = {
                                cardViewModel.updateProfile(userData.copy(name = editName, jobTitle = editJobTitle, company = editCompany, bio = editBio, phoneNumber = editPhone, email = editEmail, address = editAddress))
                                isEditMode = false
                            },
                            modifier = Modifier.fillMaxWidth().height(56.dp),
                            shape = MaterialTheme.shapes.medium,
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldSecondary)
                        ) { Text("Lưu thay đổi", fontWeight = FontWeight.Bold) }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
                        // MAIN BUSINESS CARD
                        Card(
                            modifier = Modifier.fillMaxWidth().height(240.dp),
                            shape = MaterialTheme.shapes.extraLarge,
                            colors = CardDefaults.cardColors(containerColor = Color.Transparent)
                        ) {
                            Box(modifier = Modifier.fillMaxSize().background(Brush.linearGradient(listOf(EmeraldPrimary, Color(0xFF0C3D46)))).padding(24.dp)) {
                                Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("TAP CARD", color = Color.Gray, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                        Surface(modifier = Modifier.size(36.dp), shape = RoundedCornerShape(8.dp), color = Color.White.copy(alpha = 0.1f)) {
                                            Icon(Icons.Default.QrCode, null, modifier = Modifier.padding(8.dp), tint = Color.White)
                                        }
                                    }
                                    Column {
                                        Text(userData.name, color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)
                                        Text("${userData.jobTitle} • ${userData.company}", color = EmeraldSecondary, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                                    }
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        CardInfoRow(Icons.Default.MailOutline, userData.email)
                                        CardInfoRow(Icons.Default.LocalPhone, userData.phoneNumber)
                                        CardInfoRow(Icons.Default.LocationOn, userData.address)
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            Icons.Default.Share, 
                                            null, 
                                            tint = Color.White.copy(alpha = 0.3f), 
                                            modifier = Modifier
                                                .size(24.dp)
                                                .padding(4.dp)
                                                .clickable { VCardHelper.shareVCard(context, userData) }
                                        )
                                        Spacer(Modifier.weight(1f))
                                        Surface(shape = CircleShape, color = EmeraldSecondary.copy(alpha = 0.2f), modifier = Modifier.clickable { }) {
                                            Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                                                LiveDot()
                                                Spacer(Modifier.width(6.dp))
                                                Text("NFC - Tap to share", color = EmeraldSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // ACTION BUTTONS
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            ActionMiniCard(Icons.Default.QrCodeScanner, "Quét QR", "Quét mã đối tác nhanh", Modifier.weight(1f)) {
                                if (hasCameraPermission) {
                                    scannerMode = ScannerMode.QR
                                    showScanner = true
                                } else {
                                    launcher.launch(Manifest.permission.CAMERA)
                                }
                            }
                            ActionMiniCard(Icons.Default.QrCode, "Mã QR của tôi", "Hiển thị để chia sẻ", Modifier.weight(1f)) { 
                                showQRDialog = true 
                            }
                        }

                        // AI BANNER
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = MaterialTheme.shapes.large,
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF06332D))
                        ) {
                            Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                Surface(modifier = Modifier.size(40.dp), shape = CircleShape, color = EmeraldSecondary.copy(alpha = 0.2f)) {
                                    Icon(Icons.Default.AutoAwesome, null, modifier = Modifier.padding(10.dp), tint = EmeraldSecondary)
                                }
                                Spacer(Modifier.width(16.dp))
                                Column {
                                    Text("AI Follow-up sẵn sàng", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Text("3 email cá nhân hóa đang chờ bạn...", color = Color.White.copy(alpha = 0.6f), fontSize = 11.sp)
                                }
                            }
                        }

                        // ACTIVITY
                        var isActivityVisible by remember { mutableStateOf(false) }
                        LaunchedEffect(Unit) {
                            delay(150)
                            isActivityVisible = true
                        }

                        AnimatedVisibility(
                            visible = isActivityVisible,
                            enter = fadeIn(tween(500)) + slideInVertically(tween(500)) { it / 4 }
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            "Hoạt động thẻ",
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 18.sp,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        LiveDot()
                                    }
                                    Text("CHI TIẾT", color = EmeraldSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(
                                            width = 1.dp,
                                            brush = Brush.linearGradient(
                                                listOf(EmeraldSecondary.copy(alpha = 0.4f), Color.Transparent)
                                            ),
                                            shape = MaterialTheme.shapes.large
                                        ),
                                    shape = MaterialTheme.shapes.large,
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(20.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        StatItem("Lượt xem", stats.cardViews, modifier = Modifier.weight(1f))
                                        VerticalDivider(
                                            modifier = Modifier.height(32.dp),
                                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                        )
                                        StatItem("Lưu liên hệ", stats.contactsSaved, modifier = Modifier.weight(1f))
                                        VerticalDivider(
                                            modifier = Modifier.height(32.dp),
                                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                        )
                                        StatItem("Tương tác", stats.engagementPercent, suffix = "%", modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(40.dp))
        }
    }

    if (showScanner && hasCameraPermission) {
        Dialog(onDismissRequest = { showScanner = false }, properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)) {
            Surface(modifier = Modifier.fillMaxSize(), color = Color.Black) {
                Box(modifier = Modifier.fillMaxSize()) {
                    SmartScannerView(
                        mode = scannerMode,
                        onCodeScanned = { result ->
                            showScanner = false
                            try {
                                val json = org.json.JSONObject(result)
                                if (json.optString("type") == "APP_CONTACT") {
                                    val contact = UserCard(
                                        id = (System.currentTimeMillis() % Int.MAX_VALUE).toInt(),
                                        name = json.optString("n").uppercase(), 
                                        email = json.optString("e"), 
                                        phone = json.optString("p"), 
                                        dob = json.optString("d"), 
                                        jobTitle = json.optString("j"), 
                                        company = json.optString("c"), 
                                        location = json.optString("a"),
                                        category = CategoryClassifier.classify(json.optString("j")),
                                        tfidfVector = JobVectorizer.getVectorForJob(json.optString("j"))
                                    )
                                    cardViewModel.addContact(contact)
                                    Toast.makeText(context, "Đã lưu ${contact.name}!", Toast.LENGTH_LONG).show()
                                }
                            } catch (e: Exception) { }
                        },
                        onTextScanned = { contact: UserCard -> cardViewModel.addContact(contact); showScanner = false; Toast.makeText(context, "Đã lưu từ thẻ!", Toast.LENGTH_SHORT).show() }
                    )
                    IconButton(onClick = { showScanner = false }, modifier = Modifier.statusBarsPadding().padding(16.dp).align(Alignment.TopEnd)) {
                        Icon(Icons.Default.Close, null, tint = Color.White)
                    }
                }
            }
        }
    }

    if (showQRDialog) {
        val shareData = userData.toShareJson()
        val qrBitmap = remember(shareData) { QRCodeHelper.generateQRCodeBitmap(shareData, 500) }
        AlertDialog(
            onDismissRequest = { showQRDialog = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text("Mã QR của tôi", fontWeight = FontWeight.Bold) },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    if (qrBitmap != null) Image(bitmap = qrBitmap, null, modifier = Modifier.size(220.dp).padding(8.dp))
                    Spacer(Modifier.height(16.dp))
                    Text("Đưa mã này cho đối tác để họ quét nhanh.", fontSize = 12.sp, textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                }
            },
            confirmButton = { 
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(
                        onClick = {
                            if (android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.Q && !storagePermissionGranted) {
                                storageLauncher.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
                            } else if (qrBitmap != null) {
                                val success = QRCodeHelper.saveQRCodeToGallery(context, qrBitmap)
                                Toast.makeText(context, if (success) "Đã lưu vào thư viện" else "Lỗi khi lưu ảnh", Toast.LENGTH_SHORT).show()
                            }
                        },
                        enabled = qrBitmap != null
                    ) {
                        Text("Lưu vào máy")
                    }
                    Button(onClick = { showQRDialog = false }, colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)) { 
                        Text("Đóng") 
                    }
                }
            }
        )
    }
}

@Composable
private fun CardInfoRow(icon: ImageVector, text: String) {
    if (text.isBlank()) return
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = EmeraldSecondary, modifier = Modifier.size(14.dp))
        Spacer(Modifier.width(8.dp))
        Text(text, color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp)
    }
}

@Composable
private fun ActionMiniCard(icon: ImageVector, title: String, sub: String, modifier: Modifier, onClick: () -> Unit) {
    Card(
        modifier = modifier.height(130.dp).clickable(onClick = onClick),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.SpaceBetween) {
            Surface(modifier = Modifier.size(36.dp), shape = CircleShape, color = EmeraldSecondary.copy(alpha = 0.1f)) {
                Icon(icon, null, modifier = Modifier.padding(8.dp), tint = EmeraldSecondary)
            }
            Column {
                Text(title, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.primary)
                Text(sub, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f), lineHeight = 14.sp)
            }
        }
    }
}

@Composable
private fun StatItem(label: String, targetValue: Int, suffix: String = "", modifier: Modifier = Modifier) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = modifier) {
        AnimatedCounterText(
            targetValue = targetValue,
            suffix = suffix,
            style = MaterialTheme.typography.titleLarge.copy(
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.primary
            )
        )
        Text(
            text = label,
            fontSize = 10.sp,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
            fontWeight = FontWeight.Bold
        )
    }
}
