package com.studentrecords.app.data.model

import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.ServerTimestamp
import java.util.Date

data class Student(
    @DocumentId
    val id: String = "",
    val studentId: String = "",
    val firstName: String = "",
    val lastName: String = "",
    val email: String = "",
    val phone: String = "",
    val dateOfBirth: String = "",
    val gender: String = "",
    val address: String = "",
    val city: String = "",
    val country: String = "",
    val course: String = "",
    val department: String = "",
    val year: Int = 1,
    val semester: String = "1st",
    val gpa: Double = 0.0,
    val enrollmentDate: String = "",
    val graduationDate: String = "",
    val status: String = "Active",
    val profileImageUrl: String = "",
    val parentName: String = "",
    val parentPhone: String = "",
    val emergencyContact: String = "",
    val notes: String = "",
    val createdBy: String = "",
    @ServerTimestamp
    val createdAt: Date? = null,
    @ServerTimestamp
    val updatedAt: Date? = null
) {
    fun getFullName(): String = "$firstName $lastName"

    fun toMap(): Map<String, Any?> = mapOf(
        "studentId"        to studentId,
        "firstName"        to firstName,
        "lastName"         to lastName,
        "email"            to email,
        "phone"            to phone,
        "dateOfBirth"      to dateOfBirth,
        "gender"           to gender,
        "address"          to address,
        "city"             to city,
        "country"          to country,
        "course"           to course,
        "department"       to department,
        "year"             to year,
        "semester"         to semester,
        "gpa"              to gpa,
        "enrollmentDate"   to enrollmentDate,
        "graduationDate"   to graduationDate,
        "status"           to status,
        "profileImageUrl"  to profileImageUrl,
        "parentName"       to parentName,
        "parentPhone"      to parentPhone,
        "emergencyContact" to emergencyContact,
        "notes"            to notes,
        "createdBy"        to createdBy
    )
}
