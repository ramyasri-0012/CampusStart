package com.android.demo.campusstart.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "student_profile")
data class StudentProfile(
    @PrimaryKey val id: Int = 1,
    val name: String,
    val studentId: String,
    val department: String,
    val isOnboarded: Boolean = true,
    val uid: String = "demo-user",
    val universityId: String = "demo-aurora-tech",
    val email: String = "",
    val course: String = "",
    val academicYear: String = "1st Year",
    val role: String = "student",
    val photoUrl: String? = null,
    val updatedAtMillis: Long = 0L
)
