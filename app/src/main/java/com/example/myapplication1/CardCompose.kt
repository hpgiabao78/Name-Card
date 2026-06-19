package com.example.myapplication1

import android.graphics.Paint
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.HorizontalDivider
import coil.compose.AsyncImage
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.myapplication1.utils.QRCodeHelper
import com.example.myapplication1.utils.VCardHelper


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
                    Text(
                        userData.name,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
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
                            Text(
                                "Họ và tên không được để trống",
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.labelSmall
                            )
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
                                emailError =
                                    it.isNotEmpty() && !android.util.Patterns.EMAIL_ADDRESS.matcher(
                                        it
                                    ).matches()
                            },
                            label = { Text("Email liên lạc") },
                            isError = emailError,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (emailError) {
                            Text(
                                "Định dạng Email không hợp lệ",
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.labelSmall
                            )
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
                            Text(
                                "Liên kết mạng xã hội / Liên hệ thêm",
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.bodyLarge
                            )
                            TextButton(
                                onClick = {
                                    editLinks = editLinks + CustomContactLink()
                                }
                            ) {
                                Icon(
                                    Icons.Default.Add,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Thêm mạng xã hội", color = Color(0xFF2E7D32))
                            }
                        }

                        if (editLinks.isEmpty()) {
                            Text(
                                "Chưa có liên kết mxh nào. Bấm nút phía trên để thêm.",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.Gray
                            )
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
                                        Text(
                                            link.platform,
                                            fontSize = 12.sp,
                                            color = Color.DarkGray
                                        )
                                        Icon(
                                            Icons.Default.ArrowDropDown,
                                            contentDescription = null,
                                            modifier = Modifier.size(12.dp)
                                        )
                                    }
                                    DropdownMenu(
                                        expanded = showMenuPlatform,
                                        onDismissRequest = { showMenuPlatform = false }) {
                                        listOf(
                                            "Zalo",
                                            "Facebook",
                                            "LinkedIn",
                                            "Phone",
                                            "Email",
                                            "Website",
                                            "Custom"
                                        ).forEach { platform ->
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
                                    Icon(
                                        Icons.Default.Delete,
                                        contentDescription = "Xóa trường",
                                        tint = Color(0xFFD32F2F)
                                    )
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
                                        Toast.makeText(
                                            context,
                                            "Vui lòng nhập họ tên",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                        return@Button
                                    }
                                    if (editEmail.isNotEmpty() && !android.util.Patterns.EMAIL_ADDRESS.matcher(
                                            editEmail
                                        ).matches()
                                    ) {
                                        emailError = true
                                        Toast.makeText(
                                            context,
                                            "Vui lòng nhập đúng định dạng email",
                                            Toast.LENGTH_SHORT
                                        ).show()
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
                                    Toast.makeText(
                                        context,
                                        "Đã lưu thông tin danh thiếp!",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                    isEditMode = false
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(
                                        0xFF2E7D32
                                    )
                                ),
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
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(16.dp)
                            ) {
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
                                                text = "${userData.jobTitle} ${if (userData.company.isNotEmpty()) "@ " + userData.company else ""}",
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
                                            Text(
                                                "danh_thiep.vcf",
                                                color = Color.DarkGray,
                                                fontSize = 11.sp
                                            )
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
                                    Text(
                                        "Lời giới thiệu",
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = Color.Gray
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(userData.bio, fontSize = 14.sp, color = Color.DarkGray)
                                }
                            }
                        }

                        // Danh sách chip liên lạc của người dùng
                        Text(
                            "Thông tin liên hệ & Mạng xã hội",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleMedium
                        )

                        FlowLayoutWrapper {
                            // Chip SĐT
                            if (userData.phoneNumber.isNotEmpty()) {
                                ContactVerticalChip(
                                    icon = Icons.Default.Phone,
                                    label = "Điện thoại",
                                    value = userData.phoneNumber
                                )
                            }
                            // Chip Email
                            if (userData.email.isNotEmpty()) {
                                ContactVerticalChip(
                                    icon = Icons.Default.Email,
                                    label = "Email",
                                    value = userData.email
                                )
                            }
                            // Chip Địa chỉ
                            if (userData.address.isNotEmpty()) {
                                ContactVerticalChip(
                                    icon = Icons.Default.LocationOn,
                                    label = "Địa chỉ",
                                    value = userData.address
                                )
                            }
                            // CCCD
                            if (userData.cccd.isNotEmpty()) {
                                ContactVerticalChip(
                                    icon = Icons.Default.Badge,
                                    label = "CCCD",
                                    value = userData.cccd
                                )
                            }

                            // Các mạng xã hội động được tải lên
                            userData.customLinks.forEach { link ->
                                val icon = when (link.platform.lowercase()) {
                                    "facebook" -> Icons.Default.Facebook
                                    "linkedin" -> Icons.Default.Link
                                    "zalo" -> Icons.Default.ChatBubble
                                    "phone" -> Icons.Default.Phone
                                    "email" -> Icons.Default.Email
                                    else -> Icons.Default.Language
                                }
                                ContactVerticalChip(
                                    icon = icon,
                                    label = link.platform,
                                    value = link.value
                                )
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
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(
                                        0xFF2E7D32
                                    )
                                )

                            ) {
                                Icon(
                                    Icons.Default.IosShare,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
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
        Dialog(
            onDismissRequest = { showExportMenu = false })
        {
            Card(
                modifier = Modifier
                    .fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        "Sao chép dữ liệu, in ấn mã QR cá nhân hoặc tải file danh bạ tiêu chuẩn về điện thoại để truyền tải không chạm.",
                        modifier = Modifier.wrapContentSize(),
                        textAlign = TextAlign.Center
                    )

                    HorizontalDivider()

//                     Option 1: Xuất file VCF
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(
                                indication = LocalIndication.current,
                                interactionSource = MutableInteractionSource()
                            ) {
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
                            Icon(
                                Icons.Default.FileDownload,
                                contentDescription = null,
                                tint = Color(0xFF2E7D32)
                            )
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text("Tải Danh Thiếp (File VCF)", fontWeight = FontWeight.Bold)
                            Text(
                                "Lưu trữ trực tiếp vào danh bạ danh bạ gốc",
                                fontSize = 12.sp,
                                color = Color.Gray
                            )
                        }
                    }

                    //Option 2: Hiển thị QR Code
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(
                                indication = LocalIndication.current,
                                interactionSource = MutableInteractionSource()
                            ) {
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
                            Icon(
                                Icons.Default.QrCodeScanner,
                                contentDescription = null,
                                tint = Color(0xFF1976D2)
                            )
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text("Xem Mã QR Danh Thiếp", fontWeight = FontWeight.Bold)
                            Text(
                                "Quét mã tức thì bằng thiết bị khác",
                                fontSize = 12.sp,
                                color = Color.Gray
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Button(
                            onClick = {
                                showExportMenu = false; showQRDialog = false
                            },
                            Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(Color(0xFF2E7D32))
                        ) { Text("Đóng") }
                    }
                }
            }


        }
    }

    // Dialog Hiển thị QR Code kèm nút download lưu gallery ảnh
    if (showQRDialog) {
        val qrContent = VCardHelper.generateVCardString(userData)
        val qrBitmap = remember(qrContent) {
            QRCodeHelper.generateQRCodeBitmap(qrContent, 500)
        }

        AlertDialog(
            onDismissRequest = { showQRDialog = false },
            title = {
                Text(
                    "Mã QR của bạn",
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            text = {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        "Quét mã dưới đây để chia sẻ thông tin của bạn.",
                        fontSize = 13.sp,
                        color = Color.Gray
                    )

                    if (qrBitmap != null) {
                        Image(
                            qrBitmap,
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

//                    Text(
//                        text = qrContent,
//                        fontSize = 11.sp,
//                        color = Color(0xFF2E7D32),
//                        fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
//                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        qrBitmap?.let {
                            val saved = QRCodeHelper.saveQRCodeToGallery(context, it)
                            if (saved) {
                                Toast.makeText(
                                    context,
                                    "Đã lưu mã QR vào Thư viện thư mục ảnh!",
                                    Toast.LENGTH_SHORT
                                ).show()
                            } else {
                                Toast.makeText(context, "Không thể lưu mã QR", Toast.LENGTH_SHORT)
                                    .show()
                            }
                        }
                        showQRDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32))
                ) {
                    Icon(
                        Icons.Default.Save,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Tải hình ảnh QR", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showQRDialog = false }) {
                    Text(
                        "Đóng",
                        color = Color.DarkGray
                    )
                }
            }
        )
    }
}