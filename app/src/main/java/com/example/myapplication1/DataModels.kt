package com.example.myapplication1

import org.json.JSONObject

/**
 * Data model for authenticated user
 */
data class UserData(
    val id: String,
    val name: String,
    val email: String,
    val photoUrl: String? = null,
    val provider: String = "Email",
    val jobTitle: String = "",
    val company: String = "",
    val bio: String = "",
    val phoneNumber: String = "",
    val address: String = "",
    val cccd: String = "",
    val dob: String = "",
    val customLinks: List<String> = emptyList()
) {
    fun getAiVector(): FloatArray {
        // Fallback or derived vector based on profile info
        return floatArrayOf(0.5f, 0.5f, 0.5f, 0.5f, 0.5f)
    }

    fun toShareJson(): String {
        return JSONObject().apply {
            put("type", "APP_CONTACT")
            put("n", name)
            put("e", email)
            put("p", phoneNumber)
            put("d", dob)
            put("j", jobTitle)
            put("c", company)
            put("a", address)
        }.toString()
    }
}

/**
 * Data model for contact items in the smart directory
 */
data class SmartContactItem(
    val id: String = java.util.UUID.randomUUID().toString(),
    val name: String,
    val phone: String,
    val email: String = "",
    val jobTitle: String = "",
    val company: String = "",
    val address: String = "",
    val dob: String = "",
    val photoUrl: String? = null
)
