package com.hitec.instituteapp.ui.login

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.hitec.instituteapp.data.model.LoginResponse
import com.hitec.instituteapp.databinding.ActivityLoginBinding
import com.hitec.instituteapp.ui.admin.AdminDashboardActivity
import com.hitec.instituteapp.ui.student.StudentDashboardActivity
import com.hitec.instituteapp.ui.teacher.TeacherDashboardActivity
import com.hitec.instituteapp.utils.SessionManager

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var viewModel: LoginViewModel
    private lateinit var session: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        session = SessionManager(this)
        viewModel = ViewModelProvider(this)[LoginViewModel::class.java]

        // Already logged in -> skip straight to dashboard
        if (session.isLoggedIn()) {
            routeToDashboard(session.getUserRole())
            return
        }

        binding.btnLogin.setOnClickListener {
            val email = binding.etEmail.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()
            viewModel.login(email, password)
        }

        viewModel.loginState.observe(this) { state ->
            when (state) {
                is LoginState.Loading -> {
                    binding.progressBar.visibility = android.view.View.VISIBLE
                    binding.tvError.visibility = android.view.View.GONE
                    binding.btnLogin.isEnabled = false
                }
                is LoginState.Success -> {
                    binding.progressBar.visibility = android.view.View.GONE
                    onLoginSuccess(state.response)
                }
                is LoginState.Error -> {
                    binding.progressBar.visibility = android.view.View.GONE
                    binding.btnLogin.isEnabled = true
                    binding.tvError.visibility = android.view.View.VISIBLE
                    binding.tvError.text = state.message
                }
                is LoginState.Idle -> { /* no-op */ }
            }
        }
    }

    private fun onLoginSuccess(response: LoginResponse) {
        session.saveSession(
            token = response.token,
            userId = response.user.id,
            name = response.user.fullName,
            role = response.user.role
        )
        routeToDashboard(response.user.role)
    }

    private fun routeToDashboard(role: String?) {
        val intent = when (role) {
            "teacher" -> Intent(this, TeacherDashboardActivity::class.java)
            "admin" -> Intent(this, AdminDashboardActivity::class.java)
            else -> Intent(this, StudentDashboardActivity::class.java)
        }
        startActivity(intent)
        finish()
    }
}
