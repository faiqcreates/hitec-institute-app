package com.hitec.instituteapp.ui.login

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hitec.instituteapp.data.model.LoginRequest
import com.hitec.instituteapp.data.model.LoginResponse
import com.hitec.instituteapp.data.remote.ApiClient
import kotlinx.coroutines.launch

sealed class LoginState {
    object Idle : LoginState()
    object Loading : LoginState()
    data class Success(val response: LoginResponse) : LoginState()
    data class Error(val message: String) : LoginState()
}

class LoginViewModel : ViewModel() {

    private val _loginState = MutableLiveData<LoginState>(LoginState.Idle)
    val loginState: LiveData<LoginState> = _loginState

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _loginState.value = LoginState.Error("Email and password are required")
            return
        }

        _loginState.value = LoginState.Loading

        viewModelScope.launch {
            try {
                val response = ApiClient.api.login(LoginRequest(email, password))
                if (response.isSuccessful && response.body() != null) {
                    _loginState.value = LoginState.Success(response.body()!!)
                } else {
                    val message = when (response.code()) {
                        401 -> "Invalid email or password"
                        else -> "Login failed. Please try again."
                    }
                    _loginState.value = LoginState.Error(message)
                }
            } catch (e: Exception) {
                _loginState.value = LoginState.Error("Network error: check your connection")
            }
        }
    }
}
