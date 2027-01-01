package com.hitec.instituteapp.data.model

import com.google.gson.annotations.SerializedName

data class LoginRequest(
    val email: String,
    val password: String
)

data class LoginResponse(
    val token: String,
    val user: User
)

data class User(
    val id: Int,
    val fullName: String,
    val email: String,
    val role: String, // "student" | "teacher" | "admin"
    val department: String?,
    val profilePhotoUrl: String?
)

data class Announcement(
    val id: Int,
    val title: String,
    val body: String,
    @SerializedName("posted_by_name") val postedByName: String,
    @SerializedName("created_at") val createdAt: String
)

data class NewAnnouncementRequest(
    val title: String,
    val body: String,
    val targetRole: String? = null
)

data class TimetableEntry(
    val id: Int,
    @SerializedName("class_id") val classId: Int,
    val subject: String,
    @SerializedName("day_of_week") val dayOfWeek: String,
    @SerializedName("start_time") val startTime: String,
    @SerializedName("end_time") val endTime: String,
    val room: String?
)

data class AttendanceRecord(
    val id: Int,
    @SerializedName("student_id") val studentId: Int,
    @SerializedName("class_name") val className: String,
    val date: String,
    val status: String // present | absent | leave
)
