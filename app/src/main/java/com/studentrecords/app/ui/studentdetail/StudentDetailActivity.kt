package com.studentrecords.app.ui.studentdetail

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.studentrecords.app.R
import com.studentrecords.app.databinding.ActivityStudentDetailBinding
import com.studentrecords.app.ui.addedit.AddEditStudentActivity
import com.studentrecords.app.utils.toast

class StudentDetailActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_STUDENT_ID = "extra_student_id"
    }

    private lateinit var binding: ActivityStudentDetailBinding
    private val viewModel: StudentDetailViewModel by viewModels()
    private var studentId: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityStudentDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        studentId = intent.getStringExtra(EXTRA_STUDENT_ID) ?: ""
        viewModel.loadStudent(studentId)
        observeViewModel()

        binding.fabEdit.setOnClickListener {
            Intent(this, AddEditStudentActivity::class.java).also {
                it.putExtra(AddEditStudentActivity.EXTRA_STUDENT_ID, studentId)
                startActivity(it)
            }
        }
    }

    private fun observeViewModel() {
        viewModel.loading.observe(this) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        }

        viewModel.student.observe(this) { student ->
            student ?: return@observe
            supportActionBar?.title = student.getFullName()

            Glide.with(this)
                .load(student.profileImageUrl.takeIf { it.isNotEmpty() })
                .placeholder(R.drawable.ic_student_placeholder)
                .circleCrop()
                .into(binding.ivProfile)

            binding.collapsingToolbar.title = student.getFullName()
            binding.tvFullName.text   = student.getFullName()
            binding.tvStudentId.text  = "ID: ${student.studentId}"
            binding.tvEmail.text      = student.email
            binding.tvPhone.text      = student.phone
            binding.tvDob.text        = "DOB: ${student.dateOfBirth}"
            binding.tvGender.text     = "Gender: ${student.gender}"
            binding.tvAddress.text    = "${student.address}, ${student.city}, ${student.country}"
            binding.tvCourse.text     = student.course
            binding.tvDepartment.text = student.department
            binding.tvYear.text       = "Year ${student.year} – ${student.semester} Semester"
            binding.tvGpa.text        = "GPA: ${String.format("%.2f", student.gpa)}"
            binding.tvStatus.text     = student.status
            binding.tvEnrollDate.text = "Enrolled: ${student.enrollmentDate}"
            binding.tvParentName.text  = "Parent: ${student.parentName}"
            binding.tvParentPhone.text = "Parent Phone: ${student.parentPhone}"
            binding.tvEmergency.text   = "Emergency: ${student.emergencyContact}"
            binding.tvNotes.text       = student.notes.ifEmpty { "No notes" }
        }

        viewModel.deleteResult.observe(this) { success ->
            success?.let {
                if (it) { toast("Student deleted"); finish() }
                else    { toast("Delete failed") }
                viewModel.clearDeleteResult()
            }
        }
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_student_detail, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> { onBackPressedDispatcher.onBackPressed(); true }
            R.id.action_delete -> {
                AlertDialog.Builder(this)
                    .setTitle("Delete Student")
                    .setMessage("Are you sure you want to delete this student?")
                    .setPositiveButton("Delete") { _, _ -> viewModel.deleteStudent(studentId) }
                    .setNegativeButton("Cancel", null)
                    .show()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}
