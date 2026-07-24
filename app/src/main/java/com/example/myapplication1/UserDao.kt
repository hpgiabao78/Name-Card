package com.example.myapplication1

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM users")
    fun getAllUsers(): Flow<List<UserEntity>>

    @Query("SELECT * FROM users WHERE isSavedByUser = 1 ORDER BY name ASC")
    fun getSavedContacts(): Flow<List<UserEntity>>

    @Query("""
        SELECT * FROM users 
        WHERE (name LIKE '%' || :query || '%' OR jobTitle LIKE '%' || :query || '%' OR location LIKE '%' || :query || '%')
        LIMIT 50
    """)
    fun searchUsers(query: String): Flow<List<UserEntity>>

    /**
     * Thuật toán gợi ý đơn giản: 
     * Tìm những người chưa lưu (isSavedByUser = 0) 
     * và khớp nghề nghiệp, địa điểm hoặc sở thích.
     */
    @Query("""
        SELECT * FROM users 
        WHERE isSavedByUser = 0 
        AND (jobTitle = :jobTitle OR location = :location OR interests LIKE '%' || :interest || '%')
        LIMIT 50
    """)
    fun getSuggestedUsers(jobTitle: String, location: String, interest: String): Flow<List<UserEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(users: List<UserEntity>)

    @Query("UPDATE users SET isSavedByUser = :isSaved WHERE id = :userId")
    suspend fun updateSaveStatus(userId: Int, isSaved: Boolean)
}
