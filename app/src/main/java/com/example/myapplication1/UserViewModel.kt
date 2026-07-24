package com.example.myapplication1

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

@OptIn(FlowPreview::class)
class UserViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: UserRepository
    private val userPrefs = application.getSharedPreferences("user_card_prefs", Context.MODE_PRIVATE)
    
    private val _suggestedUsers = MutableStateFlow<List<UserEntity>>(emptyList())
    val suggestedUsers: StateFlow<List<UserEntity>> = _suggestedUsers.asStateFlow()

    private val _savedContacts = MutableStateFlow<List<UserEntity>>(emptyList())
    val savedContacts: StateFlow<List<UserEntity>> = _savedContacts.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    // Lấy thông tin người dùng hiện tại từ SharedPreferences để đồng bộ hóa gợi ý
    private val currentUser: UserEntity
        get() {
            val name = userPrefs.getString("name", "") ?: ""
            val jobTitle = userPrefs.getString("jobTitle", "") ?: ""
            val address = userPrefs.getString("address", "") ?: ""
            return UserEntity(
                id = 0,
                name = name,
                phone = userPrefs.getString("phoneNumber", "") ?: "",
                jobTitle = jobTitle,
                location = address,
                interests = listOf(jobTitle)
            )
        }

    init {
        val database = AppDatabase.getDatabase(application, viewModelScope)
        repository = UserRepository(database.userDao())

        // Theo dõi search query để cập nhật danh sách gợi ý/tìm kiếm
        viewModelScope.launch {
            _searchQuery
                .debounce(300)
                .distinctUntilChanged()
                .collectLatest { query ->
                    if (query.isBlank()) {
                        repository.getSuggestedUsers(currentUser).collectLatest {
                            _suggestedUsers.value = it
                        }
                    } else {
                        repository.searchUsers(query).collectLatest {
                            _suggestedUsers.value = it
                        }
                    }
                }
        }

        // Lấy danh sách danh bạ đã lưu (A-Z nhờ Query trong Dao)
        viewModelScope.launch {
            repository.getSavedContacts().collectLatest {
                _savedContacts.value = it
            }
        }
    }

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
    }

    fun toggleSave(user: UserEntity) {
        viewModelScope.launch {
            repository.toggleSaveUser(user.id, !user.isSavedByUser)
        }
    }
}
