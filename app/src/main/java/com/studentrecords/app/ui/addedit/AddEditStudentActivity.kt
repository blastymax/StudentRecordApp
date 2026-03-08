package com.studentrecords.app.ui.addedit

import android.net.Uri
import android.os.Bundle
import android.view.MenuItem
import android.view.View
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.studentrecords.app.R
import com.studentrecords.app.data.model.Student
import com.studentrecords.app.databinding.ActivityAddEditStudentBinding
import com.studentrecords.app.utils.isValidEmail
import com.studentrecords.app.utils.toast

class AddEditStudentActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_STUDENT_ID = "extra_student_id"
    }

    private lateinit var binding: ActivityAddEditStudentBinding
    private val viewModel: AddEditStudentViewModel by viewModels()
    private var studentId: String? = null
    private val isEditMode get() = studentId != null

    private val imagePickerLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            viewModel.profileImageUri = it
            Glide.with(this).load(it).circleCrop().into(binding.ivProfilePhoto)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddEditStudentBinding.inflate(layoutInflater)
        setContentView(binding.root)

        studentId = intent.getStringExtra(EXTRA_STUDENT_ID)
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = if (isEditMode) "Edit Student" else "Add Student"

        if (isEditMode) viewModel.loadStudent(studentId!!)

        setupClickListeners()
        observeViewModel()
    }

    private fun setupClickListeners() {
        binding.ivProfilePhoto.setOnClickListener {
            imagePickerLauncher.launch("image/*")
        }
        binding.btnChoosePhoto.setOnClickListener {
            imagePickerLauncher.launch("image/*")
        }
        binding.btnSave.setOnClickListener {
            if (validateForm()) saveStudent()
        }
    }

    private fun validateForm(): Boolean {
        var isValid = true
        if (binding.etFirstName.text.isNullOrBlank()) {
            binding.tilFirstName.error = "Required"; isValid = false
        } else binding.tilFirstName.error = null
        if (binding.etLastName.text.isNullOrBlank()) {
            binding.tilLastName.error = "Required"; isValid = false
        } else binding.tilLastName.error = null
        if (binding.etStudentId.text.isNullOrBlank()) {
            binding.tilStudentId.error = "Required"; isValid = false
        } else binding.tilStudentId.error = null
        val email = binding.etEmail.text.toString().trim()
        if (!email.isValidEmail()) {
            binding.tilEmail.error = "Valid email required"; isValid = false
        } else binding.tilEmail.error = null
        return isValid
    }

    private fun saveStudent() {
        val gpaText = binding.etGpa.text.toString()
        val yearText = binding.etYear.text.toString()

        val student = Student(
            id            = studentId ?: "",
            studentId     = binding.etStudentId.text.toString().trim(),
            firstName     = binding.etFirstName.text.toString().trim(),
            lastName      = binding.etLastName.text.toString().trim(),
            email         = binding.etEmail.text.toString().trim(),
            phone         = binding.etPhone.text.toString().trim(),
            dateOfBirth   = binding.etDob.text.toString().trim(),
            gender        = binding.spinnerGender.selectedItem.toString(),
            address       = binding.etAddress.text.toString().trim(),
            city          = binding.etCity.text.toString().trim(),
            country       = binding.etCountry.text.toString().trim(),
            course        = binding.etCourse.text.toString().trim(),
            department    = binding.etDepartment.text.toString().trim(),
            year          = yearText.toIntOrNull() ?: 1,
            semester      = binding.spinnerSemester.selectedItem.toString(),
            gpa           = gpaText.toDoubleOrNull() ?: 0.0,
            enrollmentDate = binding.etEnrollmentDate.text.toString().trim(),
            graduationDate = binding.etGraduationDate.text.toString().trim(),
            status        = binding.spinnerStatus.selectedItem.toString(),
            parentName    = binding.etParentName.text.toString().trim(),
            parentPhone   = binding.etParentPhone.text.toString().trim(),
            emergencyContact = binding.etEmergencyContact.text.toString().trim(),
            notes         = binding.etNotes.text.toString().trim()
        )
        viewModel.saveStudent(student, isEditMode)
    }

    private fun observeViewModel() {
        viewModel.loading.observe(this) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
            binding.btnSave.isEnabled = !isLoading
        }

        viewModel.student.observe(this) { s ->
            s ?: return@observe
            binding.etStudentId.setText(s.studentId)
            binding.etFirstName.setText(s.firstName)
            binding.etLastName.setText(s.lastName)
            binding.etEmail.setText(s.email)
            binding.etPhone.setText(s.phone)
            binding.etDob.setText(s.dateOfBirth)
            binding.etAddress.setText(s.address)
            binding.etCity.setText(s.city)
            binding.etCountry.setText(s.country)
            binding.etCourse.setText(s.course)
            binding.etDepartment.setText(s.department)
            binding.etYear.setText(s.year.toString())
            binding.etGpa.setText(s.gpa.toString())
            binding.etEnrollmentDate.setText(s.enrollmentDate)
            binding.etGraduationDate.setText(s.graduationDate)
            binding.etParentName.setText(s.parentName)
            binding.etParentPhone.setText(s.parentPhone)
            binding.etEmergencyContact.setText(s.emergencyContact)
            binding.etNotes.setText(s.notes)

            if (s.profileImageUrl.isNotEmpty()) {
                Glide.with(this).load(s.profileImageUrl).circleCrop().into(binding.ivProfilePhoto)
            }

            val genderOptions = resources.getStringArray(R.array.gender_options)
            val gIndex = genderOptions.indexOf(s.gender)
            if (gIndex >= 0) binding.spinnerGender.setSelection(gIndex)

            val statusOptions = resources.getStringArray(R.array.status_options)
            val sIndex = statusOptions.indexOf(s.status)
            if (sIndex >= 0) binding.spinnerStatus.setSelection(sIndex)
        }

        viewModel.saveResult.observe(this) { result ->
            result ?: return@observe
            result.fold(
                onSuccess = { toast("Student saved successfully!"); finish() },
                onFailure = { e -> toast("Error: ${e.message}") }
            )
            viewModel.clearSaveResult()
        }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> { onBackPressedDispatcher.onBackPressed(); true }
            else -> super.onOptionsItemSelected(item)
        }
    }
}
