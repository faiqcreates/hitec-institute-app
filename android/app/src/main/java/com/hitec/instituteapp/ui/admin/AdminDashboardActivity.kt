package com.hitec.instituteapp.ui.admin

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.hitec.instituteapp.databinding.ActivityAdminDashboardBinding
import com.hitec.instituteapp.utils.SessionManager

class AdminDashboardActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAdminDashboardBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdminDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val session = SessionManager(this)
        setSupportActionBar(binding.toolbar)
        binding.toolbar.title = "Welcome, ${session.getUserName() ?: "Admin"}"

        // TODO: User management (create student/teacher accounts via /api/auth/register)
        // and class/timetable setup screens go here.
    }
}
