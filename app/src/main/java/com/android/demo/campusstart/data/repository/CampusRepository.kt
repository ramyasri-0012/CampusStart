package com.android.demo.campusstart.data.repository

import com.android.demo.campusstart.core.datastore.UserPreferences
import com.android.demo.campusstart.data.local.CampusDao
import com.android.demo.campusstart.data.local.CampusTask
import com.android.demo.campusstart.data.local.StudentProfile
import com.android.demo.campusstart.data.seed.LpuDemoSeed
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CampusRepository @Inject constructor(
    private val dao: CampusDao
) {
    val studentProfile: Flow<StudentProfile?> = dao.getStudentProfile()
    val allTasks: Flow<List<CampusTask>> = dao.getAllTasks()

    fun tasksForUniversity(universityId: String): Flow<List<CampusTask>> =
        dao.getTasksForUniversity(universityId)

    suspend fun saveProfile(
        name: String,
        studentId: String,
        department: String,
        universityId: String = UserPreferences.DEFAULT_DEMO_UNIVERSITY_ID,
        email: String = "",
        course: String = "",
        academicYear: String = "1st Year",
        uid: String = "demo-user",
        role: String = "student"
    ) {
        dao.saveStudentProfile(
            StudentProfile(
                name = name,
                studentId = studentId,
                department = department,
                isOnboarded = true,
                uid = uid,
                universityId = universityId,
                email = email,
                course = course,
                academicYear = academicYear,
                role = role,
                updatedAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun clearProfile() {
        dao.clearStudentProfile()
    }

    suspend fun seedInitialTasksIfEmpty(universityId: String = UserPreferences.DEFAULT_DEMO_UNIVERSITY_ID) {
        if (dao.getTaskCountForUniversity(universityId) == 0) {
            val now = System.currentTimeMillis()
            if (universityId == LpuDemoSeed.ID) {
                dao.insertTasks(LpuDemoSeed.onboardingTasks(now))
                return
            }
            dao.insertTasks(
                listOf(
                    CampusTask(
                        title = "Verify Original Certificates & Marksheets",
                        locationTag = "Documents • Admin Block",
                        latitude = 16.8123,
                        longitude = 81.2634,
                        universityId = universityId,
                        phase = "ADMISSION_PREP",
                        category = "Documents",
                        description = "Bring original 10th, 12th/diploma marksheets and transfer certificate.",
                        updatedAtMillis = now
                    ),
                    CampusTask(
                        title = "Collect Physical Student ID & Smart Card",
                        locationTag = "Documents • Admin Counter 2",
                        latitude = 16.8126,
                        longitude = 81.2639,
                        universityId = universityId,
                        phase = "BEFORE_FIRST_DAY",
                        category = "Documents",
                        description = "Required for library entry, lab access, and campus gates.",
                        updatedAtMillis = now
                    ),
                    CampusTask(
                        title = "Submit Anti-Ragging Affidavit",
                        locationTag = "Documents • Student Welfare",
                        latitude = 16.8121,
                        longitude = 81.2631,
                        universityId = universityId,
                        phase = "ADMISSION_PREP",
                        category = "Documents",
                        description = "Complete the mandatory online undertaking and save the reference ID.",
                        updatedAtMillis = now
                    ),
                    CampusTask(
                        title = "Confirm Hostel / Transport Pass Allocation",
                        locationTag = "Documents • Transport & Hostel Cell",
                        latitude = 16.8130,
                        longitude = 81.2642,
                        universityId = universityId,
                        phase = "BEFORE_FIRST_DAY",
                        category = "Documents",
                        description = "Verify room allotment or bus route pass before classes begin.",
                        updatedAtMillis = now
                    ),
                    CampusTask(
                        title = "Activate Institutional Email & LMS Login",
                        locationTag = "Portals • IT Helpdesk",
                        latitude = 16.8119,
                        longitude = 81.2637,
                        universityId = universityId,
                        phase = "BEFORE_FIRST_DAY",
                        category = "Portals",
                        description = "Set up your university email, password recovery, and LMS access.",
                        updatedAtMillis = now
                    ),
                    CampusTask(
                        title = "Register Device MAC for Campus Wi-Fi",
                        locationTag = "Portals • Network Cell",
                        latitude = 16.8118,
                        longitude = 81.2638,
                        universityId = universityId,
                        phase = "FIRST_WEEK",
                        category = "Portals",
                        description = "Authorize your laptop and phone on the student wireless network.",
                        updatedAtMillis = now
                    ),
                    CampusTask(
                        title = "Complete Biometric Attendance Enrollment",
                        locationTag = "Portals • Department Block",
                        latitude = 16.8125,
                        longitude = 81.2628,
                        universityId = universityId,
                        phase = "FIRST_WEEK",
                        category = "Portals",
                        description = "Register biometrics at your department office.",
                        updatedAtMillis = now
                    ),
                    CampusTask(
                        title = "Meet Faculty Mentor & Collect Timetable",
                        locationTag = "Academics • Department Office",
                        latitude = 16.8125,
                        longitude = 81.2629,
                        universityId = universityId,
                        phase = "FIRST_WEEK",
                        category = "Academics",
                        description = "Confirm classroom blocks, lab batches, and faculty advisor hours.",
                        updatedAtMillis = now
                    ),
                    CampusTask(
                        title = "Complete Course Registration & Electives",
                        locationTag = "Academics • Exam Cell",
                        latitude = 16.8122,
                        longitude = 81.2635,
                        universityId = universityId,
                        phase = "BEFORE_FIRST_DAY",
                        category = "Academics",
                        description = "Verify enrolled subjects on the student academic portal.",
                        updatedAtMillis = now
                    ),
                    CampusTask(
                        title = "Activate Central Library Membership",
                        locationTag = "Academics • Central Library",
                        latitude = 16.8129,
                        longitude = 81.2633,
                        universityId = universityId,
                        phase = "FIRST_WEEK",
                        category = "Academics",
                        description = "Enable book borrowing and digital journal credentials.",
                        updatedAtMillis = now
                    ),
                    CampusTask(
                        title = "Attend Freshers Induction & Dean Briefing",
                        locationTag = "Campus • Main Auditorium",
                        latitude = 16.8116,
                        longitude = 81.2641,
                        universityId = universityId,
                        phase = "FIRST_WEEK",
                        category = "Campus",
                        description = "Learn campus rules, academic policies, and student support services.",
                        updatedAtMillis = now
                    ),
                    CampusTask(
                        title = "Explore Technical & Cultural Clubs",
                        locationTag = "Campus • Activity Center",
                        latitude = 16.8132,
                        longitude = 81.2627,
                        universityId = universityId,
                        phase = "FIRST_WEEK",
                        category = "Campus",
                        description = "Discover student chapters, coding clubs, sports, and arts societies.",
                        updatedAtMillis = now
                    )
                )
            )
        }
    }

    suspend fun addTask(
        title: String,
        locationTag: String,
        universityId: String = UserPreferences.DEFAULT_DEMO_UNIVERSITY_ID,
        phase: String = "FIRST_WEEK",
        category: String = "General",
        lat: Double = 16.8123,
        lng: Double = 81.2634
    ) {
        dao.insertTask(
            CampusTask(
                title = title,
                locationTag = locationTag,
                latitude = lat,
                longitude = lng,
                universityId = universityId,
                phase = phase,
                category = category,
                isCustom = true,
                syncStatus = "PENDING_UPLOAD",
                updatedAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun toggleTaskCompletion(task: CampusTask) {
        dao.updateTask(
            task.copy(
                isCompleted = !task.isCompleted,
                syncStatus = "PENDING_UPLOAD",
                updatedAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun deleteTask(task: CampusTask) {
        dao.deleteTask(task)
    }
}
