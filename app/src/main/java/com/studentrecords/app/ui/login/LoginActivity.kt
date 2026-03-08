package com.studentrecords.app.ui.login

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.studentrecords.app.R
import com.studentrecords.app.databinding.ActivityLoginBinding
import com.studentrecords.app.ui.studentlist.StudentListActivity
import com.studentrecords.app.utils.PreferenceManager
import com.studentrecords.app.utils.isValidEmail
import com.studentrecords.app.utils.toast

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private val viewModel: LoginViewModel by viewModels()
    private lateinit var googleSignInClient: GoogleSignInClient
    private lateinit var prefManager: PreferenceManager

    private val googleSignInLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
        try {
            val account = task.getResult(ApiException::class.java)
            viewModel.signInWithGoogle(account)
        } catch (e: ApiException) {
            toast("Google sign-in cancelled")
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        prefManager = PreferenceManager(this)
        if (prefManager.isDarkMode()) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
        }

        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if (viewModel.isLoggedIn) {
            navigateToMain()
            return
        }

        setupGoogleSignIn()
        setupClickListeners()
        observeViewModel()
    }

    private fun setupGoogleSignIn() {
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(getString(R.string.default_web_client_id))
            .requestEmail()
            .build()
        googleSignInClient = GoogleSignIn.getClient(this, gso)
    }

    private fun setupClickListeners() {
        binding.btnLogin.setOnClickListener {
            val email    = binding.etEmail.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()
            if (!email.isValidEmail()) {
                binding.tilEmail.error = "Enter a valid email"; return@setOnClickListener
            }
            if (password.length < 6) {
                binding.tilPassword.error = "Password must be at least 6 characters"; return@setOnClickListener
            }
            binding.tilEmail.error = null
            binding.tilPassword.error = null
            viewModel.signInWithEmail(email, password)
        }

        binding.btnGoogleSignIn.setOnClickListener {
            googleSignInLauncher.launch(googleSignInClient.signInIntent)
        }

        binding.tvForgotPassword.setOnClickListener {
            val email = binding.etEmail.text.toString().trim()
            if (!email.isValidEmail()) {
                toast("Enter your email first"); return@setOnClickListener
            }
            viewModel.sendPasswordReset(email)
        }

        binding.tvRegister.setOnClickListener {
            toggleRegisterMode()
        }

        binding.btnRegister.setOnClickListener {
            val name     = binding.etName.text.toString().trim()
            val email    = binding.etEmail.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()
            if (name.isEmpty()) { toast("Enter your name"); return@setOnClickListener }
            if (!email.isValidEmail()) { binding.tilEmail.error = "Invalid email"; return@setOnClickListener }
            if (password.length < 6) { binding.tilPassword.error = "Min 6 characters"; return@setOnClickListener }
            viewModel.register(email, password, name)
        }
    }

    private var isRegisterMode = false
    private fun toggleRegisterMode() {
        isRegisterMode = !isRegisterMode
        if (isRegisterMode) {
            binding.tilName.visibility  = View.VISIBLE
            binding.btnLogin.visibility = View.GONE
            binding.btnRegister.visibility = View.VISIBLE
            binding.tvRegister.text = "Already have an account? Sign In"
        } else {
            binding.tilName.visibility  = View.GONE
            binding.btnLogin.visibility = View.VISIBLE
            binding.btnRegister.visibility = View.GONE
            binding.tvRegister.text = "Don't have an account? Register"
        }
    }

    private fun observeViewModel() {
        viewModel.loading.observe(this) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
            binding.btnLogin.isEnabled = !isLoading
            binding.btnGoogleSignIn.isEnabled = !isLoading
        }

        viewModel.loginState.observe(this) { state ->
            when (state) {
                is LoginViewModel.LoginState.Success -> navigateToMain()
                is LoginViewModel.LoginState.Error   -> toast(state.message)
                is LoginViewModel.LoginState.ResetSent -> toast("Password reset email sent!")
            }
        }
    }

    private fun navigateToMain() {
        startActivity(Intent(this, StudentListActivity::class.java))
        finish()
    }
}
