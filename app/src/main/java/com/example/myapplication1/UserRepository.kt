package com.example.myapplication1

import kotlinx.coroutines.flow.Flow

class UserRepository(private val userDao: UserDao) {

    fun getSavedContacts(): Flow<List<UserEntity>> = userDao.getSavedContacts()

    fun getSuggestedUsers(currentUser: UserEntity): Flow<List<UserEntity>> {
        // Lấy sở thích đầu tiên để làm mẫu tìm kiếm (hoặc có thể mở rộng logic)
        val primaryInterest = currentUser.interests.firstOrNull() ?: ""
        return userDao.getSuggestedUsers(
            jobTitle = currentUser.jobTitle,
            location = currentUser.location,
            interest = primaryInterest
        )
    }

    suspend fun toggleSaveUser(userId: Int, isSaved: Boolean) {
        userDao.updateSaveStatus(userId, isSaved)
    }

    fun searchUsers(query: String): Flow<List<UserEntity>> = userDao.searchUsers(query)
}
