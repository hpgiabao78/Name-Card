package com.example.myapplication1.domain.recommendation

object JobVectorizer {
    fun getVectorForJob(job: String): List<Float> {
        val normalized = job.lowercase().trim()
        val vector = MutableList(7) { 0f } // 7-dimension professional space

        when {
            // Dimension 0: Tech / Engineering
            normalized.containsAny(listOf("kỹ sư", "engineer", "lập trình", "developer", "tech", "it")) -> vector[0] = 1.0f
            // Dimension 1: Creative / Design
            normalized.containsAny(listOf("thiết kế", "designer", "creative", "artist", "art", "uị/ux", "họa sĩ")) -> vector[1] = 1.0f
            // Dimension 2: Healthcare / Medical
            normalized.containsAny(listOf("bác sĩ", "doctor", "y tá", "nurse", "medical", "dược", "health", "y tế", "nha sĩ", "dentist")) -> vector[2] = 1.0f
            // Dimension 3: Business / Sales / Marketing
            normalized.containsAny(listOf("marketing", "kinh doanh", "sales", "giám đốc", "ceo", "manager", "quản lý", "bán hàng")) -> vector[3] = 1.0f
            // Dimension 4: Finance / Accounting
            normalized.containsAny(listOf("kế toán", "tài chính", "finance", "accounting", "bank", "ngân hàng")) -> vector[4] = 1.0f
            // Dimension 5: Education
            normalized.containsAny(listOf("giáo viên", "giảng viên", "teacher", "professor", "education", "sinh viên", "student", "học sinh", "giáo dục")) -> vector[5] = 1.0f
            // Dimension 6: Others / Services
            else -> vector[6] = 1.0f
        }
        
        // Relationship boost: Sinh viên <-> Giáo viên
        if (normalized.containsAny(listOf("sinh viên", "student"))) {
            vector[5] = 1.0f // Matches Education
        }

        return vector
    }

    private fun String.containsAny(keywords: List<String>): Boolean {
        return keywords.any { this.contains(it, ignoreCase = true) }
    }
}
