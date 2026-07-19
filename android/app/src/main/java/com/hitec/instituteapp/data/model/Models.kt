package com.hitec.instituteapp.data.model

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
    val postedByName: String,
    val createdAt: String
)

data class NewAnnouncementRequest(
    val title: String,
    val body: String,
    val targetRole: String? = null
)

data class TimetableEntry(
    val id: Int,
    val classId: Int,
    val subject: String,
    val dayOfWeek: String,
    val startTime: String,
    val endTime: String,
    val room: String?
)

data class AttendanceRecord(
    val id: Int,
    val studentId: Int,
    val className: String,
    val date: String,
    val status: String // present | absent | leave
)
