package com.studentrecords.app.ui.login

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.firebase.auth.FirebaseUser
import com.studentrecords.app.data.repository.AuthRepository
import kotlinx.coroutines.launch

class LoginViewModel : ViewModel() {

    private val repository = AuthRepository()

    private val _loginState = MutableLiveData<LoginState>()
    val loginState: LiveData<LoginState> = _loginState

    private val _loading = MutableLiveData<Boolean>()
    val loading: LiveData<Boolean> = _loading

    val isLoggedIn: Boolean get() = repository.isLoggedIn

    fun signInWithEmail(email: String, password: String) {
        _loading.value = true
        viewModelScope.launch {
            val result = repository.signInWithEmail(email, password)
            _loading.value = false
            result.fold(
                onSuccess = { user -> _loginState.value = LoginState.Success(user) },
                onFailure = { error -> _loginState.value = LoginState.Error(error.message ?: "Login failed") }
            )
        }
    }

    fun signInWithGoogle(account: GoogleSignInAccount) {
        _loading.value = true
        viewModelScope.launch {
            val result = repository.signInWithGoogle(account)
            _loading.value = false
            result.fold(
                onSuccess = { user -> _loginState.value = LoginState.Success(user) },
                onFailure = { error -> _loginState.value = LoginState.Error(error.message ?: "Google sign-in failed") }
            )
        }
    }

    fun register(email: String, password: String, name: String) {
        _loading.value = true
        viewModelScope.launch {
            val result = repository.registerWithEmail(email, password, name)
            _loading.value = false
            result.fold(
                onSuccess = { user -> _loginState.value = LoginState.Success(user) },
                onFailure = { error -> _loginState.value = LoginState.Error(error.message ?: "Registration failed") }
            )
        }
    }

    fun sendPasswordReset(email: String) {
        viewModelScope.launch {
            val result = repository.sendPasswordReset(email)
            result.fold(
                onSuccess = { _loginState.value = LoginState.ResetSent },
                onFailure = { error -> _loginState.value = LoginState.Error(error.message ?: "Reset failed") }
            )
        }
    }

    sealed class LoginState {
        data class Success(val user: FirebaseUser) : LoginState()
        data class Error(val message: String) : LoginState()
        object ResetSent : LoginState()
    }
}
