package com.example.myapplication1

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.sqrt

/**
 * Requirement 1: UserCard data class matching JSON structure
 */
data class UserCard(
    val name: String,
    val phone: String,
    val email: String,
    val jobTitle: String,
    val company: String,
    val location: String,
    val dob: String = "",
    val isSavedByUser: Boolean = false,
    val tfidfVector: List<Float> // GSON handles List<Float> better for JSON arrays
)

/**
 * Requirement 2: Assets Data Loader using GSON
 */
object DataLoader {
    private val gson = Gson()

    suspend fun loadUsersFromJson(context: Context): List<UserCard> = withContext(Dispatchers.IO) {
        try {
            val jsonString = context.assets.open("users_data.json").bufferedReader().use { it.readText() }
            val listType = object : TypeToken<List<UserCard>>() {}.type
            gson.fromJson<List<UserCard>>(jsonString, listType) ?: emptyList()
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }
}

/**
 * Requirement 3: Pure Kotlin Algorithm Engine
 */
object SmartSuggestionEngine {

    /**
     * Compute Cosine Similarity: Dot_Product(A, B) / (Magnitude(A) * Magnitude(B))
     */
    private fun calculateCosineSimilarity(vecA: List<Float>, vecB: List<Float>): Float {
        if (vecA.size != vecB.size || vecA.isEmpty()) return 0f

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

    /**
     * Iterates through all users, computes similarity, and returns top K
     */
    fun getTopSuggestions(
        currentUser: UserCard,
        allUsers: List<UserCard>,
        topK: Int = 5
    ): List<UserCard> {
        if (currentUser.tfidfVector.isEmpty()) return emptyList()

        return allUsers
            .filter { it.email != currentUser.email } // Exclude current user by email
            .map { user -> user to calculateCosineSimilarity(currentUser.tfidfVector, user.tfidfVector) }
            .sortedByDescending { it.second }
            .take(topK)
            .map { it.first }
    }
}
