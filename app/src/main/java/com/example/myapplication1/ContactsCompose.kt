package com.example.myapplication1

import android.content.Intent
import java.util.UUID
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Message
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.core.net.toUri

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactsScreen(viewModel: CardViewModel) {
    val contacts by viewModel.contacts.collectAsState()
    val recommendations by viewModel.syncRecommendedUsers.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()

    var selectedContact by remember { mutableStateOf<SmartContactItem?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Danh bạ", fontWeight = FontWeight.Bold) },
                actions = {
                    val isDark by viewModel.isDarkMode.collectAsState()
                    IconButton(onClick = { viewModel.toggleDarkMode() }) {
                        Icon(if (isDark) Icons.Default.LightMode else Icons.Default.DarkMode, contentDescription = "Giao diện")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(Icons.Default.Add, contentDescription = "Thêm liên hệ")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Search Bar
            SearchBar(
                query = searchQuery,
                onQueryChange = { viewModel.setSearchQuery(it) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 80.dp)
            ) {
                // Recommendations Section
                if (recommendations.isNotEmpty()) {
                    item {
                        Text(
                            "Recommended For You",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                        )
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.padding(vertical = 8.dp)
                        ) {
                            items(recommendations, key = { "rec_${it.email}_${it.name}_${it.phone}" }) { user ->
                                SuggestionCard(user) {
                                    selectedContact = SmartContactItem(
                                        id = "rec_${user.email}",
                                        name = user.name,
                                        phone = user.phone,
                                        email = user.email,
                                        jobTitle = user.jobTitle,
                                        company = user.company,
                                        address = user.location,
                                        dob = user.dob
                                    )
                                }
                            }
                        }
                    }
                }

                // Header for Contacts
                item {
                    val title = if (searchQuery.isBlank()) "Danh bạ của tôi" else "Kết quả tìm kiếm"
                    Text(
                        "$title (${contacts.size})",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp)
                    )
                }

                if (isLoading && contacts.isEmpty()) {
                    item {
                        Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                    }
                } else if (contacts.isEmpty()) {
                    item {
                        Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                            Text("Không tìm thấy liên hệ nào", color = Color.Gray)
                        }
                    }
                }

                itemsIndexed(contacts, key = { index, item -> item.id.ifBlank { "no_id_$index" } }) { _, contact ->
                    ContactItem(contact) { selectedContact = contact }
                }
            }
        }
    }

    if (showAddDialog) {
        AddContactDialog(
            onDismiss = { showAddDialog = false },
            onConfirm = { contact ->
                viewModel.addContact(contact)
                showAddDialog = false
            }
        )
    }

    selectedContact?.let { contact ->
        ContactDetailDialog(
            contact = contact,
            onDismiss = { selectedContact = null },
            onDelete = {
                viewModel.deleteContact(contact.id)
                selectedContact = null
            }
        )
    }
}

@Composable
fun SearchBar(query: String, onQueryChange: (String) -> Unit, modifier: Modifier = Modifier) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier,
        placeholder = { Text("Tìm theo tên, công ty, email...") },
        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(Icons.Default.Close, contentDescription = "Xóa")
                }
            }
        },
        shape = RoundedCornerShape(28.dp),
        singleLine = true,
        colors = TextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
            focusedIndicatorColor = MaterialTheme.colorScheme.primary,
            unfocusedIndicatorColor = MaterialTheme.colorScheme.outlineVariant
        )
    )
}

@Composable
fun SuggestionCard(user: UserCard, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .width(200.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    user.name.take(1).uppercase(), 
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            Spacer(Modifier.height(12.dp))
            Text(user.name, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium, maxLines = 1)
            Text(
                user.jobTitle, 
                fontSize = 13.sp, 
                color = MaterialTheme.colorScheme.primary, 
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
            Text(user.company, fontSize = 12.sp, color = Color.Gray, maxLines = 1)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.LocationOn, null, modifier = Modifier.size(12.dp), tint = Color.Gray)
                Spacer(Modifier.width(4.dp))
                Text(user.location, fontSize = 12.sp, color = Color.Gray, maxLines = 1)
            }
        }
    }
}

@Composable
fun ContactItem(contact: SmartContactItem, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(50.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.secondaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Text(
                contact.name.take(1).ifBlank { "?" }.uppercase(),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
        }
        Spacer(Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(contact.name, fontWeight = FontWeight.Bold)
            if (contact.jobTitle.isNotEmpty()) {
                Text(contact.jobTitle, fontSize = 14.sp, color = Color.Gray)
            }
            if (contact.company.isNotEmpty()) {
                Text(contact.company, fontSize = 14.sp, color = Color.Gray)
            }
        }
        val context = LocalContext.current
        IconButton(onClick = {
            try {
                val dialUri = if (contact.phone.startsWith("tel:")) contact.phone.toUri() else "tel:${contact.phone}".toUri()
                context.startActivity(Intent(Intent.ACTION_DIAL).apply { data = dialUri })
            } catch (_: Exception) {}
        }) {
            Icon(Icons.Default.Phone, contentDescription = "Gọi", tint = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
fun AddContactDialog(onDismiss: () -> Unit, onConfirm: (SmartContactItem) -> Unit) {
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var jobTitle by remember { mutableStateOf("") }
    var company by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var dob by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Thêm liên hệ mới") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Họ tên *") }, singleLine = true)
                OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Số điện thoại") }, singleLine = true)
                OutlinedTextField(value = jobTitle, onValueChange = { jobTitle = it }, label = { Text("Nghề nghiệp") }, singleLine = true)
                OutlinedTextField(value = company, onValueChange = { company = it }, label = { Text("Công ty") }, singleLine = true)
                OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") }, singleLine = true)
                OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Địa chỉ") }, singleLine = true)
                OutlinedTextField(value = dob, onValueChange = { dob = it }, label = { Text("Ngày sinh (DD/MM/YYYY)") }, singleLine = true)
            }
        },
        confirmButton = {
            Button(onClick = { 
                if (name.isNotBlank()) {
                    onConfirm(SmartContactItem(
                        name = name,
                        phone = phone,
                        jobTitle = jobTitle,
                        company = company,
                        email = email,
                        address = address,
                        dob = dob
                    ))
                }
            }) {
                Text("Lưu")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Hủy") }
        }
    )
}

@Composable
fun ContactDetailDialog(contact: SmartContactItem, onDismiss: () -> Unit, onDelete: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier.size(80.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        contact.name.take(1).ifBlank { "?" }.uppercase(),
                        style = MaterialTheme.typography.displaySmall
                    )
                }
                Spacer(Modifier.height(16.dp))
                Text(contact.name, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                
                Spacer(Modifier.height(24.dp))

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    DetailInfoRow(Icons.Default.Phone, "Điện thoại", contact.phone)
                    DetailInfoRow(Icons.Default.Email, "Email", contact.email)
                    DetailInfoRow(Icons.Default.Work, "Nghề nghiệp", contact.jobTitle)
                    DetailInfoRow(Icons.Default.Business, "Công ty", contact.company)
                    DetailInfoRow(Icons.Default.LocationOn, "Địa chỉ", contact.address)
                    DetailInfoRow(Icons.Default.Cake, "Ngày sinh", contact.dob)
                }

                Spacer(Modifier.height(24.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    val context = LocalContext.current
                    DetailActionItem(Icons.Default.Phone, "Gọi") {
                        try {
                            val dialUri = if (contact.phone.startsWith("tel:")) contact.phone.toUri() else "tel:${contact.phone}".toUri()
                            context.startActivity(Intent(Intent.ACTION_DIAL).apply { data = dialUri })
                        } catch (_: Exception) {}
                    }
                    DetailActionItem(Icons.Default.Sms, "Tin nhắn") {
                        if (contact.phone.isNotBlank()) {
                            val intent = Intent(Intent.ACTION_SENDTO).apply { data = "smsto:${contact.phone}".toUri() }
                            try { context.startActivity(intent) } catch (_: Exception) {}
                        }
                    }
                }

                Spacer(Modifier.height(24.dp))

                if (!contact.id.startsWith("rec_") && !contact.id.contains("json")) {
                     TextButton(onClick = onDelete, colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)) {
                         Icon(Icons.Default.Delete, contentDescription = null)
                         Spacer(Modifier.width(8.dp))
                         Text("Xóa liên hệ")
                     }
                }

                Button(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) {
                    Text("Đóng")
                }
            }
        }
    }
}

@Composable
fun DetailInfoRow(icon: ImageVector, label: String, value: String) {
    if (value.isNotBlank()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                icon, 
                contentDescription = null, 
                modifier = Modifier.size(20.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.width(12.dp))
            Column {
                Text(label, style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                Text(value, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
fun DetailActionItem(icon: ImageVector, label: String, onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable(onClick = onClick)) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Text(label, fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
    }
}
