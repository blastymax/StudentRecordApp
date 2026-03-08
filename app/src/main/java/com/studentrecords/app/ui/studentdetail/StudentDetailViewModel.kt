package com.studentrecords.app.ui.studentdetail

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.studentrecords.app.data.model.Student
import com.studentrecords.app.data.repository.StudentRepository
import kotlinx.coroutines.launch

class StudentDetailViewModel : ViewModel() {

    private val repository = StudentRepository()

    private val _student = MutableLiveData<Student?>()
    val student: LiveData<Student?> = _student

    private val _loading = MutableLiveData<Boolean>()
    val loading: LiveData<Boolean> = _loading

    private val _deleteResult = MutableLiveData<Boolean?>()
    val deleteResult: LiveData<Boolean?> = _deleteResult

    fun loadStudent(id: String) {
        _loading.value = true
        viewModelScope.launch {
            val result = repository.getStudentById(id)
            _loading.value = false
            result.fold(
                onSuccess = { _student.value = it },
                onFailure = { _student.value = null }
            )
        }
    }

    fun deleteStudent(id: String) {
        viewModelScope.launch {
            val result = repository.deleteStudent(id)
            _deleteResult.value = result.isSuccess
        }
    }

    fun clearDeleteResult() { _deleteResult.value = null }
}
