package com.studentrecords.app.ui.studentlist

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.core.view.GravityCompat
import com.google.android.material.navigation.NavigationView
import com.studentrecords.app.R
import com.studentrecords.app.data.repository.AuthRepository
import com.studentrecords.app.databinding.ActivityStudentListBinding
import com.studentrecords.app.ui.addedit.AddEditStudentActivity
import com.studentrecords.app.ui.reports.ReportsActivity
import com.studentrecords.app.ui.settings.SettingsActivity
import com.studentrecords.app.ui.studentdetail.StudentDetailActivity
import com.studentrecords.app.utils.PreferenceManager
import com.studentrecords.app.utils.gone
import com.studentrecords.app.utils.toast
import com.studentrecords.app.utils.visible

class StudentListActivity : AppCompatActivity(), NavigationView.OnNavigationItemSelectedListener {

    private lateinit var binding: ActivityStudentListBinding
    private val viewModel: StudentListViewModel by viewModels()
    private lateinit var adapter: StudentAdapter
    private lateinit var prefManager: PreferenceManager
    private val authRepository = AuthRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityStudentListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        prefManager = PreferenceManager(this)
        setSupportActionBar(binding.toolbar)
        setupDrawer()
        setupRecyclerView()
        setupFab()
        observeViewModel()
    }

    private fun setupDrawer() {
        val toggle = ActionBarDrawerToggle(
            this, binding.drawerLayout, binding.toolbar,
            R.string.nav_open, R.string.nav_close
        )
        binding.drawerLayout.addDrawerListener(toggle)
        toggle.syncState()
        binding.navigationView.setNavigationItemSelectedListener(this)
    }

    private fun setupRecyclerView() {
        adapter = StudentAdapter(
            onItemClick = { student ->
                Intent(this, StudentDetailActivity::class.java).also {
                    it.putExtra(StudentDetailActivity.EXTRA_STUDENT_ID, student.id)
                    startActivity(it)
                }
            },
            onDeleteClick = { student ->
                AlertDialog.Builder(this)
                    .setTitle("Delete Student")
                    .setMessage("Delete ${student.getFullName()}?")
                    .setPositiveButton("Delete") { _, _ -> viewModel.deleteStudent(student.id) }
                    .setNegativeButton("Cancel", null)
                    .show()
            }
        )
        binding.recyclerView.layoutManager = androidx.recyclerview.widget.LinearLayoutManager(this)
        binding.recyclerView.adapter = adapter
    }

    private fun setupFab() {
        binding.fabAddStudent.setOnClickListener {
            startActivity(Intent(this, AddEditStudentActivity::class.java))
        }
    }

    private fun observeViewModel() {
        viewModel.students.observe(this) { list ->
            adapter.submitList(list)
            if (list.isEmpty()) {
                binding.tvEmpty.visible()
                binding.recyclerView.gone()
            } else {
                binding.tvEmpty.gone()
                binding.recyclerView.visible()
            }
        }

        viewModel.loading.observe(this) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        }

        viewModel.error.observe(this) { error ->
            error?.let { toast(it); viewModel.clearError() }
        }

        viewModel.deleteResult.observe(this) { success ->
            success?.let {
                toast(if (it) "Student deleted" else "Delete failed")
                viewModel.clearDeleteResult()
            }
        }
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_student_list, menu)
        val searchItem = menu.findItem(R.id.action_search)
        val searchView = searchItem.actionView as SearchView
        searchView.queryHint = "Search students..."
        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(q: String?) = false
            override fun onQueryTextChange(q: String?): Boolean {
                viewModel.searchStudents(q ?: "")
                return true
            }
        })
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_sort -> { showSortDialog(); true }
            R.id.action_filter -> { showFilterDialog(); true }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun showSortDialog() {
        val options = arrayOf("Name A–Z", "Name Z–A", "GPA High–Low", "Newest First")
        val keys    = arrayOf(
            PreferenceManager.SORT_NAME_ASC, PreferenceManager.SORT_NAME_DESC,
            PreferenceManager.SORT_GPA_DESC, PreferenceManager.SORT_DATE_DESC
        )
        AlertDialog.Builder(this)
            .setTitle("Sort By")
            .setItems(options) { _, i -> viewModel.setSortOrder(keys[i]) }
            .show()
    }

    private fun showFilterDialog() {
        val options = arrayOf("All", "Active", "Inactive", "Graduated")
        AlertDialog.Builder(this)
            .setTitle("Filter By Status")
            .setItems(options) { _, i -> viewModel.setFilterStatus(options[i]) }
            .show()
    }

    override fun onNavigationItemSelected(item: MenuItem): Boolean {
        binding.drawerLayout.closeDrawer(GravityCompat.START)
        return when (item.itemId) {
            R.id.nav_students -> true
            R.id.nav_reports  -> { startActivity(Intent(this, ReportsActivity::class.java)); true }
            R.id.nav_settings -> { startActivity(Intent(this, SettingsActivity::class.java)); true }
            R.id.nav_logout   -> {
                authRepository.signOut()
                val intent = Intent(this, com.studentrecords.app.ui.login.LoginActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                true
            }
            else -> false
        }
    }

    override fun onBackPressed() {
        if (binding.drawerLayout.isDrawerOpen(GravityCompat.START)) {
            binding.drawerLayout.closeDrawer(GravityCompat.START)
        } else {
            super.onBackPressed()
        }
    }
}
