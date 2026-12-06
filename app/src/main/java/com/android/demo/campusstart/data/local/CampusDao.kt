package com.android.demo.campusstart.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface CampusDao {
    @Query("SELECT * FROM student_profile WHERE id = 1")
    fun getStudentProfile(): Flow<StudentProfile?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveStudentProfile(profile: StudentProfile)

    @Query("DELETE FROM student_profile")
    suspend fun clearStudentProfile()

    @Query("SELECT * FROM campus_tasks WHERE universityId = :universityId ORDER BY isCompleted ASC, taskId ASC")
    fun getTasksForUniversity(universityId: String): Flow<List<CampusTask>>

    @Query("SELECT * FROM campus_tasks ORDER BY isCompleted ASC, taskId ASC")
    fun getAllTasks(): Flow<List<CampusTask>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTasks(tasks: List<CampusTask>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: CampusTask)

    @Update
    suspend fun updateTask(task: CampusTask)

    @Delete
    suspend fun deleteTask(task: CampusTask)

    @Query("SELECT COUNT(*) FROM campus_tasks WHERE universityId = :universityId")
    suspend fun getTaskCountForUniversity(universityId: String): Int

    @Query("SELECT COUNT(*) FROM campus_tasks")
    suspend fun getTaskCount(): Int

    @Query("SELECT * FROM campus_tasks WHERE syncStatus != 'SYNCED'")
    suspend fun getPendingSyncTasks(): List<CampusTask>

    @Query("UPDATE campus_tasks SET syncStatus = :status WHERE taskId = :taskId")
    suspend fun updateTaskSyncStatus(taskId: Int, status: String)
}
