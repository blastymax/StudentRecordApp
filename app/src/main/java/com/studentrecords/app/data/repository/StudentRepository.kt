package com.studentrecords.app.data.repository

import android.net.Uri
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.storage.FirebaseStorage
import com.studentrecords.app.data.model.Student
import kotlinx.coroutines.tasks.await

class StudentRepository {

    private val auth = FirebaseFirestore.getInstance()
    private val firestore = FirebaseFirestore.getInstance()
    private val storage = FirebaseStorage.getInstance()
    private val studentsRef = firestore.collection("students")

    fun getStudentsLive(onResult: (List<Student>) -> Unit, onError: (Exception) -> Unit) =
        studentsRef
            .addSnapshotListener { snapshot, error ->
                if (error != null) { onError(error); return@addSnapshotListener }
                val list = snapshot?.toObjects(Student::class.java) ?: emptyList()
                onResult(list)
            }

    suspend fun getStudentById(id: String): Result<Student> {
        return try {
            val doc = studentsRef.document(id).get().await()
            val student = doc.toObject(Student::class.java)
            if (student != null) Result.success(student) else Result.failure(Exception("Student not found"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun addStudent(student: Student): Result<String> {
        return try {
            val uid = FirebaseAuth.getInstance().currentUser?.uid ?: ""
            val ref = studentsRef.document()
            val newStudent = student.copy(id = ref.id, createdBy = uid)
            ref.set(newStudent.toMap()).await()
            Result.success(ref.id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateStudent(student: Student): Result<Unit> {
        return try {
            val map = student.toMap().toMutableMap()
            studentsRef.document(student.id).update(map).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteStudent(id: String): Result<Unit> {
        return try {
            studentsRef.document(id).delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun uploadProfileImage(studentId: String, imageUri: Uri): Result<String> {
        return try {
            val ref = storage.reference.child("profile_images/$studentId.jpg")
            ref.putFile(imageUri).await()
            val downloadUrl = ref.downloadUrl.await().toString()
            if (studentId.isNotEmpty()) {
                studentsRef.document(studentId).update("profileImageUrl", downloadUrl).await()
            }
            Result.success(downloadUrl)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getAllStudentsOnce(): Result<List<Student>> {
        return try {
            val snapshot = studentsRef.get().await()
            val list = snapshot.toObjects(Student::class.java)
            Result.success(list)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
