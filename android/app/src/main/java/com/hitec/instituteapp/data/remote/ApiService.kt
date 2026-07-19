package com.hitec.instituteapp.data.remote

import com.hitec.instituteapp.data.model.*
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @GET("announcements")
    suspend fun getAnnouncements(@Header("Authorization") token: String): Response<List<Announcement>>

    @POST("announcements")
    suspend fun postAnnouncement(
        @Header("Authorization") token: String,
        @Body request: NewAnnouncementRequest
    ): Response<Announcement>

    @GET("timetable/class/{classId}")
    suspend fun getTimetable(
        @Header("Authorization") token: String,
        @Path("classId") classId: Int
    ): Response<List<TimetableEntry>>

    @GET("attendance/student/{studentId}")
    suspend fun getAttendance(
        @Header("Authorization") token: String,
        @Path("studentId") studentId: Int
    ): Response<List<AttendanceRecord>>
}
