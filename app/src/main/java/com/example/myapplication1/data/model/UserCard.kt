package com.example.myapplication1.data.model

import kotlinx.serialization.Serializable

/**
 * Data class representing a user's business card info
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
