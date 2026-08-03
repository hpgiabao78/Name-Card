package com.example.myapplication1.data

import com.example.myapplication1.UserCard
import com.example.myapplication1.utils.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class RemoteRepository {

    private val client = SupabaseClient.client

    /**
     * Lấy danh sách liên hệ từ bảng 'user_cards' trên Supabase
     */
    suspend fun getRemoteContacts(): List<UserCard> = withContext(Dispatchers.IO) {
        try {
            client.postgrest.from("user_cards").select().decodeList<UserCard>()
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    /**
     * Lưu một liên hệ mới lên Supabase
     */
    suspend fun saveRemoteContact(contact: UserCard) = withContext(Dispatchers.IO) {
        try {
            client.postgrest.from("user_cards").insert(contact)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
