package com.studentrecords.app.ui.reports

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.studentrecords.app.data.model.Student
import com.studentrecords.app.data.repository.StudentRepository
import kotlinx.coroutines.launch

class ReportsViewModel : ViewModel() {

    private val repository = StudentRepository()

    private val _students = MutableLiveData<List<Student>>(emptyList())
    val students: LiveData<List<Student>> = _students

    private val _loading = MutableLiveData<Boolean>()
    val loading: LiveData<Boolean> = _loading

    val totalCount    get() = _students.value?.size ?: 0
    val activeCount   get() = _students.value?.count { it.status == "Active" } ?: 0
    val inactiveCount get() = _students.value?.count { it.status == "Inactive" } ?: 0
    val graduatedCount get()= _students.value?.count { it.status == "Graduated" } ?: 0
    val averageGpa    get() = _students.value?.let { list ->
        if (list.isEmpty()) 0.0 else list.sumOf { it.gpa } / list.size
    } ?: 0.0

    fun loadStudents() {
        _loading.value = true
        viewModelScope.launch {
            val result = repository.getAllStudentsOnce()
            _loading.value = false
            result.onSuccess { _students.value = it }
        }
    }

    fun getStudentsByDepartment(): Map<String, Int> =
        _students.value?.groupBy { it.department.ifEmpty { "Unknown" } }
            ?.mapValues { it.value.size } ?: emptyMap()

    fun getStudentsByCourse(): Map<String, Int> =
        _students.value?.groupBy { it.course.ifEmpty { "Unknown" } }
            ?.mapValues { it.value.size } ?: emptyMap()

    fun getGpaDistribution(): Map<String, Int> {
        val dist = mutableMapOf("< 2.0" to 0, "2.0–2.9" to 0, "3.0–3.4" to 0, "3.5–4.0" to 0)
        _students.value?.forEach { s ->
            when {
                s.gpa < 2.0 -> dist["< 2.0"] = (dist["< 2.0"] ?: 0) + 1
                s.gpa < 3.0 -> dist["2.0–2.9"] = (dist["2.0–2.9"] ?: 0) + 1
                s.gpa < 3.5 -> dist["3.0–3.4"] = (dist["3.0–3.4"] ?: 0) + 1
                else        -> dist["3.5–4.0"] = (dist["3.5–4.0"] ?: 0) + 1
            }
        }
        return dist
    }
}
