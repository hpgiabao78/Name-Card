package com.example.myapplication1.domain.recommendation

import java.text.Normalizer
import java.util.regex.Pattern

object CategoryClassifier {

    private val categoryMap = mapOf(
        "Education" to listOf("sinh viên", "student", "giáo viên", "teacher", "giảng viên", "professor", "gia sư", "tutor", "học sinh", "giáo dục"),
        "Marketing" to listOf("marketing", "mkt", "seo", "content", "brand", "digital marketing", "truyền thông", "quảng cáo", "social media"),
        "Engineering" to listOf("kỹ sư", "engineer", "software engineer", "civil engineer", "mechanical", "electrical", "data engineer", "ai engineer", "lập trình", "developer", "it", "phát triển"),
        "Design" to listOf("designer", "thiết kế", "ux", "ui", "graphic", "họa sĩ", "artist", "creativity"),
        "Finance" to listOf("kế toán", "accountant", "finance", "tài chính", "banker", "ngân hàng", "kiểm toán", "audit"),
        "Healthcare" to listOf("bác sĩ", "doctor", "y tá", "nurse", "dược sĩ", "pharmacist", "y tế", "medical", "nha sĩ", "dentist"),
        "Business" to listOf("kinh doanh", "sales", "bán hàng", "giám đốc", "ceo", "manager", "quản lý", "khởi nghiệp", "founder")
    )

    private val diacriticsRegex = Regex("\\p{InCombiningDiacriticalMarks}+")

    fun classify(jobTitle: String): String {
        if (jobTitle.isBlank()) return "Other"
        val normalizedJob = normalize(jobTitle)
        
        for ((category, keywords) in categoryMap) {
            if (keywords.any { normalize(it).let { normalizedKeyword -> normalizedJob.contains(normalizedKeyword) } }) {
                return category
            }
        }
        
        return "Other"
    }

    private fun normalize(str: String): String {
        val temp = Normalizer.normalize(str.lowercase(), Normalizer.Form.NFD)
        return diacriticsRegex.replace(temp, "").replace('đ', 'd').replace('Đ', 'D')
    }
}
