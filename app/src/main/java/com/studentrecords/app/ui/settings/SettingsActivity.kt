package com.studentrecords.app.ui.settings

import android.content.Intent
import android.os.Bundle
import android.view.MenuItem
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import com.studentrecords.app.databinding.ActivitySettingsBinding
import com.studentrecords.app.ui.login.LoginActivity
import com.studentrecords.app.utils.PreferenceManager
import com.studentrecords.app.utils.toast

class SettingsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySettingsBinding
    private val viewModel: SettingsViewModel by viewModels()
    private lateinit var prefManager: PreferenceManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Settings"

        prefManager = PreferenceManager(this)
        setupUi()
    }

    private fun setupUi() {
        val user = viewModel.currentUser
        binding.tvAccountEmail.text = user?.email ?: "Not signed in"
        binding.tvAccountName.text  = user?.displayName ?: "Unknown User"

        binding.switchDarkMode.isChecked = prefManager.isDarkMode()
        binding.switchDarkMode.setOnCheckedChangeListener { _, checked ->
            prefManager.setDarkMode(checked)
            val mode = if (checked) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO
            AppCompatDelegate.setDefaultNightMode(mode)
        }

        binding.switchNotifications.isChecked = prefManager.isNotificationsEnabled()
        binding.switchNotifications.setOnCheckedChangeListener { _, checked ->
            prefManager.setNotificationsEnabled(checked)
            toast(if (checked) "Notifications enabled" else "Notifications disabled")
        }

        binding.btnLogout.setOnClickListener {
            viewModel.signOut()
            prefManager.clear()
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
        }

        binding.tvAppVersion.text = "Version 1.0.0"
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> { onBackPressedDispatcher.onBackPressed(); true }
            else -> super.onOptionsItemSelected(item)
        }
    }
}
