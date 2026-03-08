package com.studentrecords.app.data.model

data class AppUser(
    val uid: String = "",
    val displayName: String = "",
    val email: String = "",
    val photoUrl: String = "",
    val fcmToken: String = "",
    val role: String = "admin"
)
