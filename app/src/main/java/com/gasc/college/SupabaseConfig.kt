package com.gasc.college

object SupabaseConfig {
    const val SUPABASE_URL = "https://kpnythfksxlfwsxfygyw.supabase.co"
    const val SUPABASE_ANON_KEY = "sb_publishable_TNMvHE4T5e0Dz8vHV5zanQ_sr3GQUXT"

    const val FACE_MATCH_THRESHOLD = 0.55
    const val FACE_API_JS_URL = "https://cdn.jsdelivr.net/npm/face-api.js@0.22.2/dist/face-api.min.js"
    const val FACE_MODEL_URL = "https://cdn.jsdelivr.net/npm/@vladmandic/face-api/model"

    val DEPARTMENTS = listOf(
        "B.A. Tamil",
        "B.A. English",
        "B.Sc. Computer Science",
        "B.Sc. Mathematics",
        "B.Com. Commerce"
    )
    val DEGREES = listOf("B.A.", "B.Sc.", "B.Com.")
    val GENDERS = listOf("Male", "Female", "Other")
    val SEMESTERS = listOf("1", "2", "3", "4", "5", "6")
    val YES_NO = listOf("No", "Yes")
    val LEAVE_TYPES = listOf("Medical", "Personal", "Family", "Other")
    val DAYS = listOf(
        1 to "Monday",
        2 to "Tuesday",
        3 to "Wednesday",
        4 to "Thursday",
        5 to "Friday",
        6 to "Saturday"
    )

    fun dayName(day: Int): String = DAYS.firstOrNull { it.first == day }?.second ?: "Day $day"
}
