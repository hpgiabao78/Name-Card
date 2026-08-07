package com.example.myapplication1.data.model

import org.json.JSONObject
import java.util.UUID
import kotlinx.serialization.Serializable

/**
 * Data model for scan history
 */
@Serializable
data class ScanHistoryItem(
    val id: String = UUID.randomUUID().toString(),
    val type: String, // "QR" or "OCR"
    val name: String,
    val rawContent: String,
    val timestamp: Long = System.currentTimeMillis()
)

/**
 * Data model for aggregated activity stats
 */
@Serializable
data class CardActivityStats(
    val cardViews: Int = 1284,
    val cardViewsTrendPercent: Int = 12,
    val linkClicks: Int = 452,
    val contactsSaved: Int = 0,
    val engagementPercent: Int = 85,
    val weeklyGrowth: List<Float> = listOf(0.4f, 0.6f, 0.3f, 0.8f, 1f, 0.5f, 0.7f)
)

/**
 * Data model for authenticated user
 */
@Serializable
data class SocialLink(
    val platform: String,
    val value: String
)

@Serializable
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
    val customLinks: List<String> = emptyList(),
    val socialLinks: List<SocialLink> = emptyList()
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
            
            // Add social links to share data
            val socialArray = org.json.JSONArray()
            socialLinks.forEach { link ->
                socialArray.put(JSONObject().apply {
                    put("pl", link.platform)
                    put("v", link.value)
                })
            }
            put("sl", socialArray)
        }.toString()
    }
}
