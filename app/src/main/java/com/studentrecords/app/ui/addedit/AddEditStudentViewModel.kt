package com.studentrecords.app.ui.addedit

import android.net.Uri
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.studentrecords.app.data.model.Student
import com.studentrecords.app.data.repository.StudentRepository
import kotlinx.coroutines.launch

class AddEditStudentViewModel : ViewModel() {

    private val repository = StudentRepository()

    private val _student = MutableLiveData<Student?>()
    val student: LiveData<Student?> = _student

    private val _saveResult = MutableLiveData<Result<String>?>()
    val saveResult: LiveData<Result<String>?> = _saveResult

    private val _loading = MutableLiveData<Boolean>()
    val loading: LiveData<Boolean> = _loading

    var profileImageUri: Uri? = null
    var existingImageUrl: String = ""

    fun loadStudent(id: String) {
        _loading.value = true
        viewModelScope.launch {
            val result = repository.getStudentById(id)
            _loading.value = false
            result.fold(
                onSuccess = { s -> _student.value = s; existingImageUrl = s.profileImageUrl },
                onFailure = { _student.value = null }
            )
        }
    }

    fun saveStudent(student: Student, isEdit: Boolean) {
        _loading.value = true
        viewModelScope.launch {
            var imageUrl = existingImageUrl

            profileImageUri?.let { uri ->
                val imgId = if (isEdit) student.id else "temp_${System.currentTimeMillis()}"
                val imgResult = repository.uploadProfileImage(imgId, uri)
                imgResult.onSuccess { imageUrl = it }
            }

            val finalStudent = student.copy(profileImageUrl = imageUrl)

            val result = if (isEdit) {
                repository.updateStudent(finalStudent).map { finalStudent.id }
            } else {
                repository.addStudent(finalStudent)
            }

            _loading.value = false
            _saveResult.value = result
        }
    }

    fun clearSaveResult() { _saveResult.value = null }
}
