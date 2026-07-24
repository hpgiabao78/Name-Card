package com.example.myapplication1

import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.draw.clip
import coil.compose.AsyncImage
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import android.Manifest
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import com.example.myapplication1.utils.QRCodeHelper
import com.example.myapplication1.utils.VCardHelper

@Composable
fun CardScreen(cardViewModel: CardViewModel) {
    val context = LocalContext.current
    val userData by cardViewModel.userState.collectAsState()
    val isDark by cardViewModel.isDarkMode.collectAsState()

    var isEditMode by remember { mutableStateOf(false) }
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
    var editCCCD by remember { mutableStateOf(userData.cccd) }
    var editDob by remember { mutableStateOf(userData.dob) }
    var editLinks by remember { mutableStateOf(userData.customLinks) }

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

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { granted ->
            hasCameraPermission = granted
            if (granted) {
                showScanner = true
            } else {
                Toast.makeText(context, "Cần quyền Camera để quét", Toast.LENGTH_SHORT).show()
            }
        }
    )

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.size(36.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)), contentAlignment = Alignment.Center) {
                    Text(userData.name.firstOrNull()?.toString()?.uppercase() ?: "U", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }
                Spacer(Modifier.width(12.dp))
                Text("Chào mừng,", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                Spacer(Modifier.width(4.dp))
                Text(userData.name, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.weight(1f))
                IconButton(onClick = { isEditMode = !isEditMode }) { 
                    Icon(if (isEditMode) Icons.Default.Close else Icons.Default.Edit, null, tint = MaterialTheme.colorScheme.primary) 
                }
                IconButton(onClick = { cardViewModel.toggleDarkMode() }) { 
                    Icon(if (isDark) Icons.Default.LightMode else Icons.Default.DarkMode, null, tint = MaterialTheme.colorScheme.primary) 
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(innerPadding).padding(horizontal = 16.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            AnimatedContent(
                targetState = isEditMode,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "EditModeTransition"
            ) { targetEditMode ->
                if (targetEditMode) {
                    // --- FORM CHỈNH SỬA ---
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Tùy chỉnh thông tin thẻ", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = MaterialTheme.colorScheme.primary)
                        OutlinedTextField(
                            value = editName, 
                            onValueChange = { editName = it }, 
                            label = { Text("Họ tên") }, 
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = MaterialTheme.colorScheme.primary, unfocusedBorderColor = MaterialTheme.colorScheme.outline)
                        )
                        OutlinedTextField(value = editJobTitle, onValueChange = { editJobTitle = it }, label = { Text("Công việc") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = editCompany, onValueChange = { editCompany = it }, label = { Text("Công ty") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = editBio, onValueChange = { editBio = it }, label = { Text("Giới thiệu") }, modifier = Modifier.fillMaxWidth(), minLines = 2)
                        OutlinedTextField(value = editPhone, onValueChange = { editPhone = it }, label = { Text("SĐT") }, modifier = Modifier.fillMaxWidth(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone))
                        OutlinedTextField(value = editEmail, onValueChange = { editEmail = it }, label = { Text("Email") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = editAddress, onValueChange = { editAddress = it }, label = { Text("Địa chỉ") }, modifier = Modifier.fillMaxWidth())
                        
                        Button(
                            onClick = {
                                val updatedUser = userData.copy(
                                    name = editName, jobTitle = editJobTitle, company = editCompany,
                                    bio = editBio, phoneNumber = editPhone, email = editEmail,
                                    address = editAddress, customLinks = editLinks
                                )
                                cardViewModel.updateProfile(updatedUser)
                                isEditMode = false
                                Toast.makeText(context, "Đã lưu thay đổi!", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier.fillMaxWidth().height(50.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                        ) { Text("Lưu thay đổi") }
                    }
                } else {
                    // --- GIAO DIỆN XEM THẺ ---
                    Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
                        Spacer(Modifier.height(8.dp))
                        // TAP CARD PRO CARD
                        Card(
                            modifier = Modifier.fillMaxWidth().height(220.dp),
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary),
                            elevation = CardDefaults.cardElevation(defaultElevation = 12.dp)
                        ) {
                            Box(modifier = Modifier.fillMaxSize().padding(24.dp)) {
                                Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        Text("TAP CARD PRO", color = MaterialTheme.colorScheme.secondary, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                                        Icon(Icons.Default.QrCode, null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(24.dp))
                                    }
                                    Column {
                                        Text(userData.name.uppercase(), color = MaterialTheme.colorScheme.onPrimary, fontSize = 24.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                                        Text("${userData.jobTitle} @ ${userData.company}", color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.7f), fontSize = 14.sp, fontWeight = FontWeight.Medium)
                                    }
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        Text(userData.email, color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.5f), fontSize = 11.sp, fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace)
                                        Text("SMART CARD", color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.4f), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }

                        // LỜI GIỚI THIỆU
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.ChatBubbleOutline, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("Lời giới thiệu", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurface)
                            }
                            Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), shape = RoundedCornerShape(16.dp)) {
                                Text(userData.bio.ifBlank { "Chưa có lời giới thiệu." }, modifier = Modifier.padding(16.dp), fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f), lineHeight = 20.sp)
                            }
                        }

                        // THÔNG TIN LIÊN HỆ
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("Thông tin liên hệ & Mạng xã hội", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurface)
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                ContactHorizontalChip(icon = Icons.Default.Phone, label = "Điện thoại", value = userData.phoneNumber, modifier = Modifier.weight(1f))
                                ContactHorizontalChip(icon = Icons.Default.Email, label = "Email", value = userData.email, modifier = Modifier.weight(1f))
                            }
                            Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), shape = RoundedCornerShape(16.dp)) {
                                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Surface(modifier = Modifier.size(40.dp), shape = CircleShape, color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)) {
                                        Icon(Icons.Default.LocationOn, null, modifier = Modifier.padding(10.dp), tint = MaterialTheme.colorScheme.primary)
                                    }
                                    Spacer(Modifier.width(16.dp))
                                    Column {
                                        Text("Địa chỉ", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                                        Text(userData.address.ifBlank { "Chưa cập nhật địa chỉ" }, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                    }
                                }
                            }
                        }

                        // ACTION BUTTONS
                        Button(
                            onClick = { 
                                if (hasCameraPermission) {
                                    scannerMode = ScannerMode.QR
                                    showScanner = true 
                                } else {
                                    scannerMode = ScannerMode.QR
                                    permissionLauncher.launch(Manifest.permission.CAMERA)
                                }
                            },
                            modifier = Modifier.fillMaxWidth().height(50.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f), 
                                contentColor = MaterialTheme.colorScheme.primary
                            )
                        ) {
                            Icon(Icons.Default.QrCodeScanner, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Quét QR", fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = { showQRDialog = true },
                            modifier = Modifier.fillMaxWidth().height(56.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                        ) {
                            Icon(Icons.Default.QrCode, null, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(12.dp))
                            Text("Mã QR của tôi", fontSize = 16.sp, fontWeight = FontWeight.Bold)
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
                                    val contact = SmartContactItem(
                                        name = json.optString("n").uppercase(),
                                        email = json.optString("e"),
                                        phone = json.optString("p"),
                                        dob = json.optString("d"),
                                        jobTitle = json.optString("j"),
                                        company = json.optString("c"),
                                        address = json.optString("a")
                                    )
                                    cardViewModel.addContact(contact)
                                    Toast.makeText(context, "Đã lưu ${contact.name}!", Toast.LENGTH_LONG).show()
                                }
                            } catch (e: Exception) { }
                        },
                        onTextScanned = { contact ->
                            cardViewModel.addContact(contact)
                            showScanner = false
                            Toast.makeText(context, "Đã lưu từ thẻ!", Toast.LENGTH_SHORT).show()
                        }
                    )
                    IconButton(
                        onClick = { showScanner = false }, 
                        modifier = Modifier
                            .statusBarsPadding()
                            .padding(16.dp)
                            .align(Alignment.TopEnd)
                    ) {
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
            title = { Text("Mã QR của tôi", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface) },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    if (qrBitmap != null) {
                        Image(bitmap = qrBitmap, null, modifier = Modifier.size(220.dp).background(Color.White).padding(8.dp))
                    }
                    Spacer(Modifier.height(16.dp))
                    Text("Đưa mã này cho đối tác để họ quét nhanh.", fontSize = 12.sp, textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                }
            },
            confirmButton = { Button(onClick = { showQRDialog = false }) { Text("Đóng") } }
        )
    }
}

@Composable
fun ContactHorizontalChip(icon: ImageVector, label: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier, 
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), 
        shape = RoundedCornerShape(16.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
            Column {
                Text(label, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                Text(value.ifBlank { "---" }, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1, color = MaterialTheme.colorScheme.onSurface)
            }
        }
    }
}
