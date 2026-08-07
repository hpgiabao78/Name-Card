package com.example.myapplication1.ui.viewmodel

import android.app.Application
import android.content.Context
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication1.data.model.CardActivityStats
import com.example.myapplication1.data.model.ScanHistoryItem
import com.example.myapplication1.data.model.SocialLink
import com.example.myapplication1.data.model.UserCard
import com.example.myapplication1.data.model.UserData
import com.example.myapplication1.domain.recommendation.CategoryClassifier
import com.example.myapplication1.domain.recommendation.DataLoader
import com.example.myapplication1.domain.recommendation.JobVectorizer
import com.example.myapplication1.domain.recommendation.SmartSuggestionEngine
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
class CardViewModel(application: Application) : AndroidViewModel(application) {

    private val userPrefs = application.getSharedPreferences("user_card_prefs", Context.MODE_PRIVATE)
    private val contactPrefs = application.getSharedPreferences("saved_contacts_prefs", Context.MODE_PRIVATE)
    private val gson = Gson()

    private val _isDarkMode = MutableStateFlow(userPrefs.getBoolean("dark_mode", false))
    val isDarkMode = _isDarkMode.asStateFlow()

    private val _userState = MutableStateFlow(loadUserFromPrefs())
    val userState = _userState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    private val _requestEditMode = MutableStateFlow(false)
    val requestEditMode = _requestEditMode.asStateFlow()

    private val _syncRecommendedUsers = MutableStateFlow<List<UserCard>>(emptyList())
    val syncRecommendedUsers = _syncRecommendedUsers.asStateFlow()

    private val _scanHistory = MutableStateFlow(loadScanHistoryFromPrefs())
    val scanHistory = _scanHistory.asStateFlow()

    private val _savedContacts = MutableStateFlow(loadContactsFromPrefs())
    private val _jsonContacts = MutableStateFlow<List<UserCard>>(emptyList())
    
    val cardStats: StateFlow<CardActivityStats> = _savedContacts.map { saved ->
        CardActivityStats(contactsSaved = saved.size)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), CardActivityStats())

    // Combined stream from SharedPreferences (In-memory search)
    val contacts = combine(_savedContacts, _jsonContacts, _searchQuery.debounce(300)) { saved, json, query ->
        val combinedList = (saved + json).distinctBy { it.email }
        if (query.isBlank()) {
            combinedList.sortedBy { it.name }
        } else {
            combinedList.filter { 
                it.name.contains(query, ignoreCase = true) || 
                it.jobTitle.contains(query, ignoreCase = true) ||
                it.company.contains(query, ignoreCase = true)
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
                _jsonContacts.value = jsonUsers
                
                calculateRecommendations(jsonUsers, _userState.value)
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
                // Filter out users who are already in saved contacts
                val savedEmails = _savedContacts.value.map { it.email }.toSet()
                val availableUsers = users.filter { it.email !in savedEmails }

                val currentUserCard = UserCard(
                    id = 0, // Current user placeholder ID
                    name = profile.name.ifBlank { "User" },
                    phone = profile.phoneNumber,
                    email = profile.email,
                    jobTitle = profile.jobTitle,
                    company = profile.company,
                    location = profile.address,
                    tfidfVector = JobVectorizer.getVectorForJob(profile.jobTitle),
                    category = CategoryClassifier.classify(profile.jobTitle)
                )

                val recommendations = SmartSuggestionEngine.getTopSuggestions(currentUserCard, availableUsers)
                _syncRecommendedUsers.value = recommendations
            } catch (e: Exception) {
                Log.e("CardViewModel", "Recs failed", e)
            }
        }
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun requestEditProfile() {
        _requestEditMode.value = true
    }

    fun consumeEditModeRequest() {
        _requestEditMode.value = false
    }

    fun addContact(user: UserCard) {
        val currentList = _savedContacts.value.toMutableList()
        if (currentList.none { it.email == user.email }) {
            currentList.add(user)
            _savedContacts.value = currentList
            saveContactsToPrefs(currentList)

            // Remove from suggestions immediately for snappy UI
            _syncRecommendedUsers.update { currentRecs ->
                currentRecs.filter { it.email != user.email }
            }
        }
    }

    fun deleteContact(userId: Int) {
        val currentList = _savedContacts.value.toMutableList()
        currentList.removeAll { it.id == userId }
        _savedContacts.value = currentList
        saveContactsToPrefs(currentList)
    }

    fun addScanHistory(item: ScanHistoryItem) {
        val currentList = _scanHistory.value.toMutableList()
        currentList.add(0, item) // Thêm lên đầu
        if (currentList.size > 100) {
            currentList.removeAt(currentList.size - 1)
        }
        _scanHistory.value = currentList
        saveScanHistoryToPrefs(currentList)
    }

    fun deleteScanHistoryItem(id: String) {
        val currentList = _scanHistory.value.toMutableList()
        currentList.removeAll { it.id == id }
        _scanHistory.value = currentList
        saveScanHistoryToPrefs(currentList)
    }

    fun clearScanHistory() {
        _scanHistory.value = emptyList()
        saveScanHistoryToPrefs(emptyList())
    }

    private fun loadScanHistoryFromPrefs(): List<ScanHistoryItem> {
        val json = userPrefs.getString("scan_history", null) ?: return emptyList()
        val type = object : TypeToken<List<ScanHistoryItem>>() {}.type
        return gson.fromJson(json, type) ?: emptyList()
    }

    private fun saveScanHistoryToPrefs(list: List<ScanHistoryItem>) {
        userPrefs.edit().putString("scan_history", gson.toJson(list)).apply()
    }

    private fun loadContactsFromPrefs(): List<UserCard> {
        val json = contactPrefs.getString("contacts", null) ?: return emptyList()
        val type = object : TypeToken<List<UserCard>>() {}.type
        return gson.fromJson(json, type) ?: emptyList()
    }

    private fun saveContactsToPrefs(list: List<UserCard>) {
        val json = gson.toJson(list)
        contactPrefs.edit().putString("contacts", json).apply()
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
        userPrefs.edit().clear().apply()
    }

    private fun loadUserFromPrefs(): UserData {
        val socialLinksJson = userPrefs.getString("socialLinks", null)
        val socialLinksType = object : TypeToken<List<SocialLink>>() {}.type
        val socialLinks: List<SocialLink> = if (socialLinksJson != null) {
            gson.fromJson(socialLinksJson, socialLinksType)
        } else {
            emptyList()
        }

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
            socialLinks = socialLinks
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
            putString("socialLinks", gson.toJson(user.socialLinks))
            apply()
        }
    }
}
