package com.example.myapplication1

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlin.math.sqrt

/**
 * Requirement 1: UserCard data class matching JSON structure
 */
@Serializable
data class UserCard(
    val id: Int,
    val name: String,
    val phone: String,
    val email: String,
    val jobTitle: String,
    val company: String,
    val location: String,
    val dob: String = "",
    val isSavedByUser: Boolean = false,
    val tfidfVector: List<Float>, // GSON handles List<Float> better for JSON arrays
    val category: String = "Other" // Derived field for category-aware ranking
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
            val rawUsers: List<UserCard> = gson.fromJson(jsonString, listType) ?: emptyList()
            
            // Classify and vectorize each user upon loading
            rawUsers.map { user ->
                user.copy(
                    category = CategoryClassifier.classify(user.jobTitle),
                    tfidfVector = JobVectorizer.getVectorForJob(user.jobTitle)
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }
}

/**
 * Requirement 3: Pure Kotlin Algorithm Engine - Upgrade to TWO-TIER hybrid logic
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
     * TWO-TIER ranking: Category filter first, then similarity fallback
     */
    fun getTopSuggestions(
        currentUser: UserCard,
        allUsers: List<UserCard>,
        topK: Int = 5
    ): List<UserCard> {
        if (currentUser.tfidfVector.isEmpty()) return emptyList()

        val currentCategory = currentUser.category
        val remainingUsers = allUsers.filter { it.email != currentUser.email }

        // TIER 1: Same category, ranked by cosine similarity descending
        val sameCategoryRanked = remainingUsers
            .filter { it.category == currentCategory }
            .map { it to calculateCosineSimilarity(currentUser.tfidfVector, it.tfidfVector) }
            .sortedByDescending { it.second }
            .map { it.first }

        if (sameCategoryRanked.size >= topK) {
            return sameCategoryRanked.take(topK)
        }

        // TIER 2 (FALLBACK): Fill remaining slots from other categories, still ranked by similarity
        val alreadyPicked = sameCategoryRanked.toSet()
        val fallbackRanked = remainingUsers
            .filterNot { it in alreadyPicked }
            .map { it to calculateCosineSimilarity(currentUser.tfidfVector, it.tfidfVector) }
            .sortedByDescending { it.second }
            .map { it.first }

        return (sameCategoryRanked + fallbackRanked).take(topK)
    }
}
