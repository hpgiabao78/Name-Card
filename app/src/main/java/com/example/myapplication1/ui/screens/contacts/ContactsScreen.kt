package com.example.myapplication1.ui.screens.contacts

import android.content.Intent
import android.widget.Toast
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.core.net.toUri
import com.example.myapplication1.data.model.UserCard
import com.example.myapplication1.domain.recommendation.CategoryClassifier
import com.example.myapplication1.domain.recommendation.JobVectorizer
import com.example.myapplication1.ui.viewmodel.CardViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactsScreen(viewModel: CardViewModel) {
    val contacts by viewModel.contacts.collectAsState()
    val recommendations by viewModel.syncRecommendedUsers.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    var selectedContact by remember { mutableStateOf<UserCard?>(null) }
    var isSuggestionSelected by remember { mutableStateOf(false) }
    var showAddDialog by remember { mutableStateOf(false) }

    // Optimization: Grouping is now remembered to avoid recomputation
    val groupedContacts = remember(contacts) {
        contacts.groupBy { it.name.take(1).uppercase() }.toSortedMap()
    }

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
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "DIRECTORY", 
                        fontSize = 10.sp, 
                        fontWeight = FontWeight.Bold, 
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                    Text(
                        "Contacts", 
                        fontSize = 24.sp, 
                        fontWeight = FontWeight.ExtraBold, 
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Surface(
                    onClick = { showAddDialog = true },
                    modifier = Modifier.size(36.dp), 
                    shape = CircleShape, 
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
                ) {
                    Icon(
                        Icons.Default.Add, 
                        null, 
                        modifier = Modifier.padding(8.dp), 
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                Spacer(Modifier.width(12.dp))
                Surface(
                    modifier = Modifier.size(40.dp), 
                    shape = CircleShape, 
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f)
                ) { }
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(bottom = 80.dp)
        ) {
            // Search Bar
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { viewModel.setSearchQuery(it) },
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 16.dp),
                    placeholder = { 
                        Text(
                            "Tìm theo tên, chức danh hoặc công ty", 
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                        ) 
                    },
                    leadingIcon = { 
                        Icon(
                            Icons.Default.Search, 
                            null, 
                            tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                        ) 
                    },
                    shape = MaterialTheme.shapes.extraLarge,
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        focusedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                        unfocusedBorderColor = Color.Transparent
                    )
                )
            }

            // Suggested for you (Horizontal LazyRow)
            if (recommendations.isNotEmpty() && searchQuery.isBlank()) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp), 
                        horizontalArrangement = Arrangement.SpaceBetween, 
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Gợi ý cho bạn", 
                            fontWeight = FontWeight.Bold, 
                            fontSize = 16.sp, 
                            color = MaterialTheme.colorScheme.primary
                        )
                        if (recommendations.isNotEmpty()) {
                             Text(
                                "Mục: ${recommendations.first().category}",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.7f),
                                modifier = Modifier.padding(start = 8.dp)
                            )
                        }
                        Spacer(Modifier.weight(1f))
                        Text(
                            "TẤT CẢ", 
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f), 
                            fontSize = 10.sp, 
                            fontWeight = FontWeight.Bold
                        )
                    }
                    LazyRow(
                        modifier = Modifier.padding(vertical = 12.dp),
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        items(recommendations) { user ->
                            SuggestedMiniItem(user) {
                                selectedContact = user
                                isSuggestionSelected = true
                            }
                        }
                    }
                }
            }

            // All Contacts Header
            item {
                Text(
                    if (searchQuery.isBlank()) "Tất cả liên hệ" else "Kết quả tìm kiếm",
                    fontWeight = FontWeight.Bold, 
                    fontSize = 18.sp, 
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)
                )
            }

            if (isLoading && contacts.isEmpty()) {
                item {
                    Box(Modifier.fillMaxWidth().padding(40.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    }
                }
            }

            // Grouped Contacts A-Z
            groupedContacts.forEach { (letter, list) ->
                item(key = "header_$letter", contentType = "HEADER") {
                    Text(
                        letter, 
                        fontSize = 11.sp, 
                        fontWeight = FontWeight.Bold, 
                        color = MaterialTheme.colorScheme.secondary, 
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                    )
                }
                items(
                    items = list, 
                    key = { "${it.id}_${it.email}" }, 
                    contentType = { "CONTACT" }
                ) { contact ->
                    ContactRow(contact) { 
                        selectedContact = contact 
                        isSuggestionSelected = false
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddContactDialog(
            onDismiss = { showAddDialog = false },
            onConfirm = { user ->
                viewModel.addContact(user)
                showAddDialog = false
            }
        )
    }

    if (selectedContact != null) {
        val context = LocalContext.current
        ContactDetailDialog(
            contact = selectedContact!!, 
            isFromSuggestion = isSuggestionSelected,
            onDismiss = { selectedContact = null }, 
            onDelete = { 
                viewModel.deleteContact(selectedContact!!.id)
                selectedContact = null 
            },
            onAddToContacts = { contact ->
                viewModel.addContact(contact)
                Toast.makeText(context, "Đã thêm vào danh bạ", Toast.LENGTH_SHORT).show()
                selectedContact = null
            }
        )
    }
}

@Composable
private fun SuggestedMiniItem(user: UserCard, onClick: () -> Unit) {
    Card(
        modifier = Modifier.width(170.dp).clickable(onClick = onClick),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Surface(
                modifier = Modifier.size(52.dp), 
                shape = CircleShape, 
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        user.name.take(1).uppercase(), 
                        fontWeight = FontWeight.Bold, 
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            Text(
                user.name, 
                fontWeight = FontWeight.Bold, 
                fontSize = 14.sp, 
                maxLines = 1,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                "${user.jobTitle} • ${user.company}", 
                fontSize = 11.sp, 
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f), 
                maxLines = 1
            )
            Spacer(Modifier.height(4.dp))
            Surface(
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                shape = RoundedCornerShape(4.dp)
            ) {
                Text(
                    user.category,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(Modifier.height(8.dp))
            Button(
                onClick = onClick,
                modifier = Modifier.fillMaxWidth().height(36.dp),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Text(
                    "Kết nối", 
                    fontSize = 12.sp, 
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            }
        }
    }
}

@Composable
private fun ContactRow(contact: UserCard, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            modifier = Modifier.size(48.dp), 
            shape = CircleShape, 
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    contact.name.take(1).uppercase(), 
                    fontWeight = FontWeight.Bold, 
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
        Spacer(Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                contact.name, 
                fontWeight = FontWeight.Bold, 
                fontSize = 15.sp, 
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                "${contact.jobTitle} @ ${contact.company}", 
                fontSize = 12.sp, 
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
            )
        }
        Icon(
            Icons.Default.ChevronRight, 
            null, 
            tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f), 
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
private fun ContactDetailDialog(
    contact: UserCard, 
    isFromSuggestion: Boolean = false,
    onDismiss: () -> Unit, 
    onDelete: () -> Unit,
    onAddToContacts: (UserCard) -> Unit = {}
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            shape = MaterialTheme.shapes.extraLarge,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier.padding(24.dp).verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    modifier = Modifier.size(80.dp), 
                    shape = CircleShape, 
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.05f)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            contact.name.take(1).uppercase(), 
                            style = MaterialTheme.typography.displaySmall, 
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                Spacer(Modifier.height(16.dp))
                Text(
                    contact.name, 
                    style = MaterialTheme.typography.headlineSmall, 
                    fontWeight = FontWeight.Bold, 
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    contact.jobTitle, 
                    color = MaterialTheme.colorScheme.secondary, 
                    fontWeight = FontWeight.Medium
                )
                
                Spacer(Modifier.height(24.dp))
                DetailItem(Icons.Default.Phone, "Call", contact.phone)
                DetailItem(Icons.Default.Email, "Email", contact.email)
                DetailItem(Icons.Default.Business, "Company", contact.company)
                DetailItem(Icons.Default.LocationOn, "Address", contact.location)

                Spacer(Modifier.height(32.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    val context = LocalContext.current
                    // CALL BUTTON
                    Button(
                        onClick = { 
                            val intent = Intent(Intent.ACTION_DIAL).apply { data = "tel:${contact.phone}".toUri() }
                            context.startActivity(intent)
                        }, 
                        modifier = Modifier.weight(1f), 
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Icon(Icons.Default.Phone, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Call")
                    }
                    // MESSAGE BUTTON
                    Button(
                        onClick = { 
                            val intent = Intent(Intent.ACTION_SENDTO).apply { data = "smsto:${contact.phone}".toUri() }
                            context.startActivity(intent)
                        }, 
                        modifier = Modifier.weight(1f), 
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                    ) {
                        Icon(Icons.Default.Sms, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("SMS")
                    }
                }

                if (isFromSuggestion) {
                    Spacer(Modifier.height(16.dp))
                    // ADD TO CONTACTS BUTTON (Suggestion Mode)
                    OutlinedButton(
                        onClick = { onAddToContacts(contact) },
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = CircleShape,
                        border = BorderStroke(1.5.dp, Color(0xFF10B981)), // EmeraldSecondary
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = Color.White,
                            contentColor = Color(0xFF10B981)
                        )
                    ) {
                        Icon(Icons.Default.Add, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Thêm vào danh bạ", fontWeight = FontWeight.Bold)
                    }
                } else {
                    TextButton(onClick = onDelete, modifier = Modifier.padding(top = 16.dp)) {
                        Text("Delete Contact", color = MaterialTheme.colorScheme.error.copy(alpha = 0.8f))
                    }
                }

                Spacer(Modifier.height(16.dp))
                Button(
                    onClick = onDismiss, 
                    modifier = Modifier.fillMaxWidth(), 
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f), 
                        contentColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                ) {
                    Text("Close")
                }
            }
        }
    }
}

@Composable
private fun DetailItem(icon: ImageVector, label: String, text: String) {
    if (text.isBlank()) return
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        Surface(
            modifier = Modifier.size(36.dp), 
            shape = RoundedCornerShape(10.dp), 
            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.05f)
        ) {
            Icon(icon, null, modifier = Modifier.padding(8.dp), tint = MaterialTheme.colorScheme.primary)
        }
        Spacer(Modifier.width(16.dp))
        Column {
            Text(label, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
            Text(
                text, 
                fontSize = 14.sp, 
                color = MaterialTheme.colorScheme.onSurface, 
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun AddContactDialog(onDismiss: () -> Unit, onConfirm: (UserCard) -> Unit) {
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var jobTitle by remember { mutableStateOf("") }
    var company by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add New Contact", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Name") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = jobTitle, onValueChange = { jobTitle = it }, label = { Text("Job Title") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = company, onValueChange = { company = it }, label = { Text("Company") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = location, onValueChange = { location = it }, label = { Text("Location") }, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(
                onClick = { 
                    if (name.isNotBlank()) {
                        onConfirm(UserCard(
                            id = (System.currentTimeMillis() % Int.MAX_VALUE).toInt(),
                            name = name, 
                            phone = phone, 
                            jobTitle = jobTitle, 
                            company = company, 
                            email = email,
                            location = location,
                            category = CategoryClassifier.classify(jobTitle),
                            tfidfVector = JobVectorizer.getVectorForJob(jobTitle)
                        )) 
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
