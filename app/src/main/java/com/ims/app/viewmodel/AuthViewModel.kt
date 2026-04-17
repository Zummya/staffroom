package com.ims.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ims.app.IMSApplication
import com.ims.app.data.model.EmploymentStatus
import com.ims.app.data.model.UserEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AuthViewModel(application: Application) : AndroidViewModel(application) {

    private val userDao = (application as IMSApplication).database.userDao()

    private val _currentUser = MutableStateFlow<UserEntity?>(null)
    val currentUser: StateFlow<UserEntity?> = _currentUser.asStateFlow()

    private val _loginError = MutableStateFlow<String?>(null)
    val loginError: StateFlow<String?> = _loginError.asStateFlow()

    private val _isLoggedIn = MutableStateFlow(false)
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    fun login(email: String, password: String) {
        viewModelScope.launch {
            if (email.isBlank() || password.isBlank()) {
                _loginError.value = "Email and password are required"
                return@launch
            }
            val user = userDao.login(email.trim(), password.trim())
            if (user != null) {
                if (user.employmentStatus == EmploymentStatus.EXITED) {
                    _loginError.value = "Account deactivated. Contact HR."
                    return@launch
                }
                _currentUser.value = user
                _isLoggedIn.value = true
                _loginError.value = null
            } else {
                _loginError.value = "Invalid email or password"
            }
        }
    }

    fun logout() {
        _currentUser.value = null
        _isLoggedIn.value = false
        _loginError.value = null
    }

    fun clearError() {
        _loginError.value = null
    }
}
