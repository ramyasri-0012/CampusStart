package com.android.demo.campusstart.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "campus_tasks",
    indices = [Index(value = ["universityId"]), Index(value = ["universityId", "phase"])]
)
data class CampusTask(
    @PrimaryKey(autoGenerate = true) val taskId: Int = 0,
    val title: String,
    val locationTag: String,
    val latitude: Double,
    val longitude: Double,
    val isCompleted: Boolean = false,
    val universityId: String = "demo-aurora-tech",
    val phase: String = "BEFORE_FIRST_DAY",
    val category: String = "General",
    val description: String = "",
    val isCustom: Boolean = false,
    val dueAtMillis: Long? = null,
    val remoteId: String? = null,
    val syncStatus: String = "SYNCED",
    val updatedAtMillis: Long = 0L
)
