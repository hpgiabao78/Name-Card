package com.example.myapplication1

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import kotlin.math.sqrt

// 1. CẤU TRÚC DỮ LIỆU
data class UserCard(
    val name: String,
    val phone: String, // Thêm trường phone để khớp JSON
    val jobTitle: String,
    val location: String,
    val email: String,
    val company: String = "",
    val dob: String = "",
    @Suppress("ArrayInDataClass")
    val tfidfVector: FloatArray,
)

// 2. BỘ TẢI DỮ LIỆU TỪ ASSETS
object DataLoader {

    suspend fun loadUsersFromJson(context: Context): List<UserCard> = withContext(Dispatchers.IO) {
        val usersList = mutableListOf<UserCard>()
        try {
            val jsonString = context.assets.open("users_data.json").bufferedReader().use { it.readText() }
            val jsonArray = JSONArray(jsonString)
            
            for (i in 0 until jsonArray.length()) {
                try {
                    val obj = jsonArray.getJSONObject(i)
                    
                    // Đọc vector an toàn
                    val vectorArray = obj.optJSONArray("tfidfVector")
                    var vector = if (vectorArray != null) {
                        FloatArray(vectorArray.length()) { j -> vectorArray.optDouble(j, 0.0).toFloat() }
                    } else {
                        floatArrayOf()
                    }
                    
                    // Nếu vector rỗng, tạo vector mặc định dựa trên jobTitle
                    if (vector.isEmpty()) {
                        val job = obj.optString("jobTitle", "").uppercase()
                        vector = when {
                            job.contains("KẾ TOÁN") || job.contains("FINANCE") -> floatArrayOf(0.0f, 0.2f, 0.1f, 0.8f, 0.0f)
                            job.contains("KỸ SƯ") || job.contains("LẬP TRÌNH") || job.contains("DEV") -> floatArrayOf(0.9f, 0.1f, 0.2f, 0.0f, 0.1f)
                            job.contains("BÁC SĨ") || job.contains("DOCTOR") -> floatArrayOf(0.3f, 0.5f, 0.1f, 0.1f, 0.0f)
                            job.contains("KINH DOANH") || job.contains("SALES") -> floatArrayOf(0.1f, 0.8f, 0.1f, 0.1f, 0.1f)
                            else -> floatArrayOf(0.2f, 0.2f, 0.2f, 0.2f, 0.2f)
                        }
                    }
                    
                    // Sử dụng optString để không bị văng nếu thiếu trường thông tin
                    usersList.add(UserCard(
                        name = obj.optString("name", "Người dùng ẩn danh"),
                        phone = obj.optString("phone", "0900000000"), // Đọc số điện thoại
                        jobTitle = obj.optString("jobTitle", "Chưa cập nhật"),
                        location = obj.optString("location", "Chưa rõ"),
                        email = obj.optString("email", ""),
                        company = obj.optString("company", ""),
                        dob = obj.optString("dob", ""),
                        tfidfVector = vector
                    ))
                } catch (innerE: Exception) {
                    innerE.printStackTrace()
                }
            }
        } catch (e: Exception) { 
            e.printStackTrace() 
        }
        usersList
    }
}

// 3. CÔNG CỤ TÍNH TOÁN GỢI Ý THÔNG MINH
object SmartSuggestionEngine {
    
    // Thuật toán tính Cosine Similarity
    private fun calculateCosineSimilarity(vecA: FloatArray, vecB: FloatArray): Float {
        if ((vecA.size != vecB.size) || vecA.isEmpty()) return 0f
        
        var dotProduct = 0f
        var normA = 0f
        var normB = 0f
        
        for (i in vecA.indices) {
            dotProduct += vecA[i] * vecB[i]
            normA += vecA[i] * vecA[i]
            normB += vecB[i] * vecB[i]
        }
        
        val denominator = sqrt(normA.toDouble()) * sqrt(normB.toDouble())
        return if (denominator != 0.0) (dotProduct / denominator).toFloat() else 0f
    }

    // Lấy Top 5 người phù hợp nhất
    fun getTopSuggestions(
        currentUserVector: FloatArray, 
        allUsers: List<UserCard>, 
        topK: Int = 5
    ): List<Pair<UserCard, Float>> {
        if (currentUserVector.isEmpty()) return emptyList()
        
        return allUsers
            .map { user -> user to calculateCosineSimilarity(currentUserVector, user.tfidfVector) }
            .sortedByDescending { it.second }
            .take(topK)
    }
}
