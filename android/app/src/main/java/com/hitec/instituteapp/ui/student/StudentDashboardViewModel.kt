package com.hitec.instituteapp.ui.student

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hitec.instituteapp.data.model.Announcement
import com.hitec.instituteapp.data.remote.ApiClient
import kotlinx.coroutines.launch

class StudentDashboardViewModel : ViewModel() {

    private val _announcements = MutableLiveData<List<Announcement>>()
    val announcements: LiveData<List<Announcement>> = _announcements

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    private val _loading = MutableLiveData<Boolean>()
    val loading: LiveData<Boolean> = _loading

    fun loadAnnouncements(token: String) {
        _loading.value = true
        viewModelScope.launch {
            try {
                val response = ApiClient.api.getAnnouncements(token)
                if (response.isSuccessful) {
                    _announcements.value = response.body() ?: emptyList()
                } else {
                    _error.value = "Failed to load announcements"
                }
            } catch (e: Exception) {
                _error.value = "Network error: check your connection"
            } finally {
                _loading.value = false
            }
        }
    }
}
