package com.hitec.instituteapp.ui.teacher

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.hitec.instituteapp.databinding.ActivityTeacherDashboardBinding
import com.hitec.instituteapp.utils.SessionManager

class TeacherDashboardActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTeacherDashboardBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTeacherDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val session = SessionManager(this)
        setSupportActionBar(binding.toolbar)
        binding.toolbar.title = "Welcome, ${session.getUserName() ?: "Teacher"}"

        // TODO: Attendance marking screen (POST /api/attendance) and
        // announcement composer (POST /api/announcements) go here.
    }
}
