package com.example.myapplication1.ui.screens.card

import android.Manifest
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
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
import com.example.myapplication1.data.model.SocialLink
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
fun MainCardScreen(cardViewModel: CardViewModel) {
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
    var editSocialLinks by remember { mutableStateOf(userData.socialLinks) }
    var linkToEdit by remember { mutableStateOf<SocialLink?>(null) }
    var fieldToEdit by remember { mutableStateOf<Pair<String, String>?>(null) }

    val availablePlatforms = listOf("Facebook", "Zalo", "LinkedIn", "Instagram", "GitHub", "Twitter", "Website")
    var selectedPlatform by remember { mutableStateOf(availablePlatforms[0]) }
    var platformValue by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf(false) }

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
                        
                        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.outlineVariant)
                        
                        Text("Mạng xã hội", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MaterialTheme.colorScheme.primary)
                        
                        // Current Social Links List
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            editSocialLinks.forEach { link ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                                        .clickable { linkToEdit = link }
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        getPlatformIcon(link.platform),
                                        contentDescription = null,
                                        modifier = Modifier.size(20.dp),
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(link.platform, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                        Text(link.value, fontSize = 14.sp)
                                    }
                                    IconButton(onClick = {
                                        editSocialLinks = editSocialLinks.filter { it != link }
                                    }) {
                                        Icon(Icons.Default.Delete, null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(20.dp))
                                    }
                                }
                            }
                        }
                        
                        // Add New Social Link Section
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Thêm liên kết mới", fontSize = 12.sp, fontWeight = FontWeight.Medium)
                                
                                Box(modifier = Modifier.fillMaxWidth()) {
                                    @OptIn(ExperimentalMaterial3Api::class)
                                    ExposedDropdownMenuBox(
                                        expanded = expanded,
                                        onExpandedChange = { expanded = !expanded }
                                    ) {
                                        OutlinedTextField(
                                            value = selectedPlatform,
                                            onValueChange = {},
                                            readOnly = true,
                                            label = { Text("Nền tảng") },
                                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                                            modifier = Modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryEditable, true).fillMaxWidth(),
                                            shape = RoundedCornerShape(10.dp)
                                        )
                                        
                                        ExposedDropdownMenu(
                                            expanded = expanded,
                                            onDismissRequest = { expanded = false }
                                        ) {
                                            availablePlatforms.forEach { platform ->
                                                DropdownMenuItem(
                                                    text = { Text(platform) },
                                                    onClick = {
                                                        selectedPlatform = platform
                                                        expanded = false
                                                    }
                                                )
                                            }
                                        }
                                    }
                                }
                                
                                OutlinedTextField(
                                    value = platformValue,
                                    onValueChange = { platformValue = it },
                                    label = { Text("ID / Link / Số điện thoại") },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(10.dp),
                                    singleLine = true
                                )
                                
                                Button(
                                    onClick = {
                                        if (platformValue.isNotBlank()) {
                                            editSocialLinks = editSocialLinks + SocialLink(selectedPlatform, platformValue)
                                            platformValue = ""
                                        }
                                    },
                                    modifier = Modifier.align(Alignment.End),
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp)
                                ) {
                                    Icon(Icons.Default.Add, null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text("Thêm")
                                }
                            }
                        }

                        Spacer(Modifier.height(8.dp))

                        Button(
                            onClick = {
                                cardViewModel.updateProfile(userData.copy(
                                    name = editName, 
                                    jobTitle = editJobTitle, 
                                    company = editCompany, 
                                    bio = editBio, 
                                    phoneNumber = editPhone, 
                                    email = editEmail, 
                                    address = editAddress,
                                    socialLinks = editSocialLinks
                                ))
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
                                    Column(modifier = Modifier.clickable { isEditMode = true }) {
                                        Text(userData.name, color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)
                                        Text("${userData.jobTitle} • ${userData.company}", color = EmeraldSecondary, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                                    }
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        CardInfoRow(Icons.Default.MailOutline, userData.email) {
                                            fieldToEdit = "Email" to userData.email
                                        }
                                        CardInfoRow(Icons.Default.LocalPhone, userData.phoneNumber) {
                                            fieldToEdit = "Số điện thoại" to userData.phoneNumber
                                        }
                                        CardInfoRow(Icons.Default.LocationOn, userData.address) {
                                            fieldToEdit = "Địa chỉ" to userData.address
                                        }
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

                        // SOCIAL LINKS SECTION
                        if (userData.socialLinks.isNotEmpty()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                userData.socialLinks.forEach { link ->
                                    SocialPlatformChip(link, onClick = { linkToEdit = link })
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

    if (linkToEdit != null) {
        SocialLinkEditDialog(
            link = linkToEdit!!,
            onDismiss = { linkToEdit = null },
            onConfirm = { updatedLink ->
                if (isEditMode) {
                    editSocialLinks = editSocialLinks.map { if (it == linkToEdit) updatedLink else it }
                } else {
                    val newList = userData.socialLinks.map { if (it == linkToEdit) updatedLink else it }
                    cardViewModel.updateProfile(userData.copy(socialLinks = newList))
                }
                linkToEdit = null
            },
            onDelete = {
                if (isEditMode) {
                    editSocialLinks = editSocialLinks.filter { it != linkToEdit }
                } else {
                    val newList = userData.socialLinks.filter { it != linkToEdit }
                    cardViewModel.updateProfile(userData.copy(socialLinks = newList))
                }
                linkToEdit = null
            }
        )
    }

    if (fieldToEdit != null) {
        AlertDialog(
            onDismissRequest = { fieldToEdit = null },
            title = { Text("Chỉnh sửa ${fieldToEdit!!.first}", fontWeight = FontWeight.Bold) },
            text = {
                var localValue by remember { mutableStateOf(fieldToEdit!!.second) }
                OutlinedTextField(
                    value = localValue,
                    onValueChange = { localValue = it },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    singleLine = true
                )
                LaunchedEffect(localValue) {
                    fieldToEdit = fieldToEdit!!.first to localValue
                }
            },
            confirmButton = {
                Button(onClick = { 
                    val currentField = fieldToEdit ?: return@Button
                    when (currentField.first) {
                        "Email" -> cardViewModel.updateProfile(userData.copy(email = currentField.second))
                        "Số điện thoại" -> cardViewModel.updateProfile(userData.copy(phoneNumber = currentField.second))
                        "Địa chỉ" -> cardViewModel.updateProfile(userData.copy(address = currentField.second))
                    }
                    fieldToEdit = null 
                }) { Text("Lưu") }
            },
            dismissButton = {
                TextButton(onClick = { fieldToEdit = null }) { Text("Hủy") }
            }
        )
    }
}

@Composable
private fun SocialLinkEditDialog(
    link: SocialLink,
    onDismiss: () -> Unit,
    onConfirm: (SocialLink) -> Unit,
    onDelete: () -> Unit
) {
    var platform by remember { mutableStateOf(link.platform) }
    var value by remember { mutableStateOf(link.value) }
    var expanded by remember { mutableStateOf(false) }
    val platforms = listOf("Facebook", "Zalo", "LinkedIn", "Instagram", "GitHub", "Twitter", "Website")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Chỉnh sửa liên kết", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                @OptIn(ExperimentalMaterial3Api::class)
                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = !expanded }
                ) {
                    OutlinedTextField(
                        value = platform,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Nền tảng") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                        modifier = Modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryEditable, true).fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )
                    ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                        platforms.forEach { p ->
                            DropdownMenuItem(
                                text = { Text(p) },
                                onClick = { platform = p; expanded = false }
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = value,
                    onValueChange = { value = it },
                    label = { Text("ID / Link / SĐT") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(onClick = { onConfirm(SocialLink(platform, value)) }) { Text("Lưu") }
        },
        dismissButton = {
            TextButton(onClick = onDelete) { Text("Xóa", color = MaterialTheme.colorScheme.error) }
        }
    )
}

private fun getPlatformIcon(platform: String): ImageVector {
    return when (platform) {
        "Facebook" -> Icons.Default.Facebook
        "LinkedIn" -> Icons.Default.Business
        "Instagram" -> Icons.Default.CameraAlt
        "GitHub" -> Icons.Default.Code
        "Twitter" -> Icons.Default.Public
        "Zalo" -> Icons.AutoMirrored.Filled.Chat
        else -> Icons.Default.Language
    }
}

@Composable
private fun SocialPlatformChip(link: SocialLink, onClick: () -> Unit = {}) {
    Surface(
        modifier = Modifier.height(44.dp).clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = 0.5.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                getPlatformIcon(link.platform),
                contentDescription = link.platform,
                modifier = Modifier.size(18.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Text(
                text = link.platform,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun CardInfoRow(icon: ImageVector, text: String, onClick: () -> Unit = {}) {
    if (text.isBlank()) return
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.clickable { onClick() }
    ) {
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
private fun StatItem(label: String, targetValue: Int, modifier: Modifier = Modifier, suffix: String = "") {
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
