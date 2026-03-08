package com.studentrecords.app.ui.studentlist

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.studentrecords.app.data.model.Student
import com.studentrecords.app.data.repository.StudentRepository
import com.studentrecords.app.utils.PreferenceManager
import kotlinx.coroutines.launch

class StudentListViewModel : ViewModel() {

    private val repository = StudentRepository()

    private var allStudentsList: List<Student> = emptyList()

    private val _students = MutableLiveData<List<Student>>(emptyList())
    val students: LiveData<List<Student>> = _students

    private val _loading = MutableLiveData<Boolean>()
    val loading: LiveData<Boolean> = _loading

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    private val _deleteResult = MutableLiveData<Boolean?>()
    val deleteResult: LiveData<Boolean?> = _deleteResult

    private var currentQuery = ""
    private var currentSort  = PreferenceManager.SORT_NAME_ASC
    private var currentFilter = "All"

    init {
        loadStudents()
    }

    fun loadStudents() {
        _loading.postValue(true)
        viewModelScope.launch {
            val result = repository.getAllStudentsOnce()
            _loading.postValue(false)
            result.fold(
                onSuccess = { list ->
                    allStudentsList = list
                    applyFiltersAndSort(list)
                },
                onFailure = { e ->
                    _error.postValue(e.message)
                }
            )
        }
    }

    fun searchStudents(query: String) {
        currentQuery = query
        applyFiltersAndSort(allStudentsList)
    }

    fun setSortOrder(sort: String) {
        currentSort = sort
        applyFiltersAndSort(allStudentsList)
    }

    fun setFilterStatus(status: String) {
        currentFilter = status
        applyFiltersAndSort(allStudentsList)
    }

    private fun applyFiltersAndSort(sourceList: List<Student>) {
        var list = sourceList

        if (currentFilter != "All") {
            list = list.filter { it.status == currentFilter }
        }

        if (currentQuery.isNotBlank()) {
            val q = currentQuery.lowercase()
            list = list.filter { s ->
                s.firstName.lowercase().contains(q) ||
                s.lastName.lowercase().contains(q) ||
                s.studentId.lowercase().contains(q) ||
                s.email.lowercase().contains(q) ||
                s.course.lowercase().contains(q) ||
                s.department.lowercase().contains(q)
            }
        }

        list = when (currentSort) {
            PreferenceManager.SORT_NAME_DESC -> list.sortedByDescending { it.firstName }
            PreferenceManager.SORT_GPA_DESC  -> list.sortedByDescending { it.gpa }
            PreferenceManager.SORT_DATE_DESC -> list.sortedByDescending { it.createdAt }
            else                             -> list.sortedBy { it.firstName }
        }

        _students.postValue(list)
    }

    fun deleteStudent(id: String) {
        viewModelScope.launch {
            repository.deleteStudent(id)
            loadStudents()
        }
    }

    fun clearDeleteResult() { _deleteResult.value = null }
    fun clearError()        { _error.value = null }
}
