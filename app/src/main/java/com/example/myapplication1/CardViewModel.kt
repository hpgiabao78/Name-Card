package com.example.myapplication1

import android.app.Application
import android.content.Context
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.*

class CardViewModel(application: Application) : AndroidViewModel(application) {

    private val userPrefs = application.getSharedPreferences("user_card_prefs", Context.MODE_PRIVATE)
    private val gson = Gson()

    private val _isDarkMode = MutableStateFlow(userPrefs.getBoolean("dark_mode", false))
    val isDarkMode = _isDarkMode.asStateFlow()

    private val _userState = MutableStateFlow(loadUserFromPrefs())
    val userState = _userState.asStateFlow()

    private val _savedContacts = MutableStateFlow<List<SmartContactItem>>(loadContactsFromPrefs())
    private val _jsonContacts = MutableStateFlow<List<SmartContactItem>>(emptyList())

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    private val _syncRecommendedUsers = MutableStateFlow<List<UserCard>>(emptyList())
    val syncRecommendedUsers = _syncRecommendedUsers.asStateFlow()

    val contacts = combine(_savedContacts, _jsonContacts, _searchQuery) { saved, json, query ->
        if (query.isBlank()) {
            saved.sortedBy { it.name }
        } else {
            val all = (saved + json).distinctBy { it.id }
            all.filter {
                it.name.contains(query, ignoreCase = true) ||
                it.jobTitle.contains(query, ignoreCase = true) ||
                it.company.contains(query, ignoreCase = true) ||
                it.email.contains(query, ignoreCase = true) ||
                it.phone.contains(query, ignoreCase = true)
            }.sortedBy { it.name }
        }
    }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    init {
        refreshData()
    }

    fun refreshData() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val jsonUsers = withContext(Dispatchers.IO) {
                    DataLoader.loadUsersFromJson(getApplication())
                }
                
                _jsonContacts.value = jsonUsers.map { user ->
                    SmartContactItem(
                        id = UUID.nameUUIDFromBytes("json_${user.email}_${user.name}".toByteArray()).toString(),
                        name = user.name,
                        jobTitle = user.jobTitle,
                        company = user.company,
                        email = user.email,
                        phone = user.phone,
                        address = user.location,
                        dob = user.dob
                    )
                }

                calculateRecommendations(jsonUsers, _userState.value)
                Log.d("CardViewModel", "Data refreshed. JSON: ${_jsonContacts.value.size}, Saved: ${_savedContacts.value.size}")
            } catch (e: Exception) {
                Log.e("CardViewModel", "Refresh failed", e)
            } finally {
                _isLoading.value = false
            }
        }
    }

    private suspend fun calculateRecommendations(users: List<UserCard>, profile: UserData) {
        if (users.isEmpty()) return
        withContext(Dispatchers.Default) {
            try {
                // Requirement 4: Sample current user for recommendation context
                val currentUserCard = UserCard(
                    name = profile.name.ifBlank { "Nguyễn Khánh Duy" },
                    phone = profile.phoneNumber,
                    email = profile.email.ifBlank { "duy.ai@example.com" },
                    jobTitle = profile.jobTitle,
                    company = profile.company,
                    location = profile.address,
                    tfidfVector = getVectorForJob(profile.jobTitle)
                )

                val recommendations = SmartSuggestionEngine.getTopSuggestions(currentUserCard, users)
                _syncRecommendedUsers.value = recommendations
            } catch (e: Exception) {
                Log.e("CardViewModel", "Recs failed", e)
            }
        }
    }

    private fun getVectorForJob(job: String): List<Float> {
        return when (job.lowercase().trim()) {
            "sinh viên" -> listOf(0.2f, 0.2f, 0.2f, 0.2f, 0.2f)
            "nhân viên kinh doanh", "marketing" -> listOf(1.0f, 0.0f, 0.0f, 0.0f, 0.0f)
            "kế toán" -> listOf(0.0f, 1.0f, 0.0f, 0.0f, 0.0f)
            "bác sĩ" -> listOf(0.0f, 0.0f, 1.0f, 0.0f, 0.0f)
            "kỹ sư", "lập trình viên" -> listOf(0.0f, 0.0f, 0.0f, 1.0f, 0.0f)
            "giáo viên" -> listOf(0.0f, 0.0f, 0.0f, 0.0f, 1.0f)
            else -> listOf(0.2f, 0.2f, 0.2f, 0.2f, 0.2f)
        }
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun addContact(contact: SmartContactItem) {
        viewModelScope.launch(Dispatchers.IO) {
            val newContact = if (contact.id.isBlank() || contact.id == "default") {
                contact.copy(id = UUID.randomUUID().toString())
            } else contact
            
            val updated = _savedContacts.value + newContact
            _savedContacts.value = updated
            saveContactsToPrefs(updated)
            Log.d("CardViewModel", "Contact added: ${newContact.name}")
        }
    }

    fun deleteContact(id: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val updated = _savedContacts.value.filter { it.id != id }
            _savedContacts.value = updated
            saveContactsToPrefs(updated)
            Log.d("CardViewModel", "Contact deleted: $id")
        }
    }

    fun toggleDarkMode() {
        val newVal = !_isDarkMode.value
        _isDarkMode.value = newVal
        userPrefs.edit().putBoolean("dark_mode", newVal).apply()
    }

    fun updateProfile(user: UserData) {
        _userState.value = user
        saveUserToPrefs(user)
        refreshData()
    }

    fun logout() {
        _userState.value = UserData(id = "", name = "", email = "")
        _savedContacts.value = emptyList()
        _jsonContacts.value = emptyList()
        userPrefs.edit().clear().apply()
    }

    private fun loadContactsFromPrefs(): List<SmartContactItem> {
        val json = userPrefs.getString("saved_contacts", null) ?: return emptyList()
        return try {
            val type = object : TypeToken<List<SmartContactItem>>() {}.type
            val list: List<SmartContactItem>? = gson.fromJson(json, type)
            // Sanitize data: Gson can bypass Kotlin's null safety for non-nullable fields
            list?.map { item ->
                item.copy(
                    id = (item.id ?: "").ifBlank { UUID.randomUUID().toString() }, // Handle both null and blank
                    name = item.name ?: "Người dùng ẩn danh",
                    phone = item.phone ?: "",
                    email = item.email ?: "",
                    jobTitle = item.jobTitle ?: "",
                    company = item.company ?: "",
                    address = item.address ?: ""
                )
            } ?: emptyList()
        } catch (e: Exception) {
            Log.e("CardViewModel", "Load contacts failed", e)
            emptyList()
        }
    }

    private fun saveContactsToPrefs(contacts: List<SmartContactItem>) {
        try {
            // Filter out any corrupted items before saving
            val cleanContacts = contacts.filter { it.id != null && it.name != null }
            val json = gson.toJson(cleanContacts)
            userPrefs.edit().putString("saved_contacts", json).apply()
        } catch (e: Exception) {
            Log.e("CardViewModel", "Save failed", e)
        }
    }

    private fun loadUserFromPrefs(): UserData {
        return UserData(
            id = userPrefs.getString("id", "") ?: "",
            name = userPrefs.getString("name", "") ?: "",
            email = userPrefs.getString("email", "") ?: "",
            photoUrl = userPrefs.getString("photoUrl", null),
            jobTitle = userPrefs.getString("jobTitle", "") ?: "",
            company = userPrefs.getString("company", "") ?: "",
            bio = userPrefs.getString("bio", "") ?: "",
            phoneNumber = userPrefs.getString("phoneNumber", "") ?: "",
            address = userPrefs.getString("address", "") ?: "",
            cccd = userPrefs.getString("cccd", "") ?: "",
            dob = userPrefs.getString("dob", "") ?: "",
        )
    }

    private fun saveUserToPrefs(user: UserData) {
        userPrefs.edit().apply {
            putString("id", user.id)
            putString("name", user.name)
            putString("email", user.email)
            putString("photoUrl", user.photoUrl)
            putString("jobTitle", user.jobTitle)
            putString("company", user.company)
            putString("bio", user.bio)
            putString("phoneNumber", user.phoneNumber)
            putString("address", user.address)
            putString("cccd", user.cccd)
            putString("dob", user.dob)
            apply()
        }
    }
}
