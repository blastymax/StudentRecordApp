package com.studentrecords.app.ui.settings

import androidx.lifecycle.ViewModel
import com.studentrecords.app.data.repository.AuthRepository

class SettingsViewModel : ViewModel() {
    private val authRepository = AuthRepository()

    val currentUser get() = authRepository.currentUser

    fun signOut() = authRepository.signOut()
}
