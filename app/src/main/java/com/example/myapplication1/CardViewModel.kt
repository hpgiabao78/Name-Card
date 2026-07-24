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

    // Requirement: Always combine saved and JSON contacts
    val contacts = combine(_savedContacts, _jsonContacts, _searchQuery) { saved, json, query ->
        val all = (saved + json).distinctBy { "${it.name}_${it.phone}_${it.email}" }
        if (query.isBlank()) {
            all.sortedBy { it.name }
        } else {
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
                val currentUserCard = UserCard(
                    id = 0, // Current user placeholder ID
                    name = profile.name.ifBlank { "User" },
                    phone = profile.phoneNumber,
                    email = profile.email,
                    jobTitle = profile.jobTitle,
                    company = profile.company,
                    location = profile.address,
                    tfidfVector = getVectorForJob(profile.jobTitle),
                    category = CategoryClassifier.classify(profile.jobTitle)
                )

                val recommendations = SmartSuggestionEngine.getTopSuggestions(currentUserCard, users)
                _syncRecommendedUsers.value = recommendations
            } catch (e: Exception) {
                Log.e("CardViewModel", "Recs failed", e)
            }
        }
    }

    /**
     * Enhanced Vector Logic: Multi-industry support
     */
    private fun getVectorForJob(job: String): List<Float> {
        val normalized = job.lowercase().trim()
        val vector = MutableList(7) { 0f } // 7-dimension professional space

        when {
            // Dimension 0: Tech / Engineering
            normalized.containsAny(listOf("kỹ sư", "engineer", "lập trình", "developer", "tech", "it")) -> vector[0] = 1.0f
            // Dimension 1: Creative / Design
            normalized.containsAny(listOf("thiết kế", "designer", "creative", "artist", "art", "uị/ux")) -> vector[1] = 1.0f
            // Dimension 2: Healthcare / Medical
            normalized.containsAny(listOf("bác sĩ", "doctor", "y tá", "nurse", "medical", "dược", "health")) -> vector[2] = 1.0f
            // Dimension 3: Business / Sales / Marketing
            normalized.containsAny(listOf("marketing", "kinh doanh", "sales", "giám đốc", "ceo", "manager", "quản lý")) -> vector[3] = 1.0f
            // Dimension 4: Finance / Accounting
            normalized.containsAny(listOf("kế toán", "tài chính", "finance", "accounting", "bank", "ngân hàng")) -> vector[4] = 1.0f
            // Dimension 5: Education
            normalized.containsAny(listOf("giáo viên", "giảng viên", "teacher", "professor", "education", "sinh viên", "student", "học sinh")) -> vector[5] = 1.0f
            // Dimension 6: Others / Services
            else -> vector[6] = 1.0f
        }
        
        // Relationship boost: Sinh viên <-> Giáo viên
        if (normalized.containsAny(listOf("sinh viên", "student"))) {
            vector[5] = 1.0f // Matches Education
        }

        return vector
    }

    private fun String.containsAny(keywords: List<String>): Boolean {
        return keywords.any { this.contains(it, ignoreCase = true) }
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun addContact(contact: SmartContactItem) {
        viewModelScope.launch(Dispatchers.IO) {
            val newContact = if (contact.id.isBlank() || contact.id == "default") {
                contact.copy(id = UUID.randomUUID().toString())
            } else contact
            
            val currentList = _savedContacts.value.toMutableList()
            currentList.add(newContact)
            _savedContacts.value = currentList
            saveContactsToPrefs(currentList)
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
            list ?: emptyList()
        } catch (e: Exception) {
            Log.e("CardViewModel", "Load contacts failed", e)
            emptyList()
        }
    }

    private fun saveContactsToPrefs(contacts: List<SmartContactItem>) {
        try {
            val json = gson.toJson(contacts)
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
