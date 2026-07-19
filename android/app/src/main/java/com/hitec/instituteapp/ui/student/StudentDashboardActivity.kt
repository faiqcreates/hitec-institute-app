package com.hitec.instituteapp.ui.student

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.hitec.instituteapp.databinding.ActivityStudentDashboardBinding
import com.hitec.instituteapp.ui.login.LoginActivity
import com.hitec.instituteapp.utils.SessionManager

class StudentDashboardActivity : AppCompatActivity() {

    private lateinit var binding: ActivityStudentDashboardBinding
    private lateinit var viewModel: StudentDashboardViewModel
    private lateinit var session: SessionManager
    private val adapter = AnnouncementAdapter()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityStudentDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        session = SessionManager(this)
        viewModel = ViewModelProvider(this)[StudentDashboardViewModel::class.java]

        setSupportActionBar(binding.toolbar)
        binding.toolbar.title = "Welcome, ${session.getUserName() ?: "Student"}"

        binding.rvAnnouncements.layoutManager = LinearLayoutManager(this)
        binding.rvAnnouncements.adapter = adapter

        binding.swipeRefresh.setOnRefreshListener { loadData() }

        viewModel.announcements.observe(this) { list ->
            adapter.submitList(list)
            binding.swipeRefresh.isRefreshing = false
        }
        viewModel.error.observe(this) { message ->
            if (message != null) {
                Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
                binding.swipeRefresh.isRefreshing = false
            }
        }

        loadData()

        // TODO: Add Timetable and Attendance tabs/fragments here next —
        // reuse ApiClient.api.getTimetable() / getAttendance() the same way as above.
    }

    private fun loadData() {
        val token = session.getToken() ?: return logout()
        viewModel.loadAnnouncements(token)
    }

    private fun logout() {
        session.clearSession()
        startActivity(Intent(this, LoginActivity::class.java))
        finish()
    }
}
