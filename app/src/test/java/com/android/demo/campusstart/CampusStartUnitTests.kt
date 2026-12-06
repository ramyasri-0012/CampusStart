package com.android.demo.campusstart

import com.android.demo.campusstart.data.local.CampusDao
import com.android.demo.campusstart.data.local.CampusTask
import com.android.demo.campusstart.data.local.StudentProfile
import com.android.demo.campusstart.data.local.entity.AnnouncementEntity
import com.android.demo.campusstart.data.local.entity.CampusLocationEntity
import com.android.demo.campusstart.data.local.entity.EventEntity
import com.android.demo.campusstart.data.repository.CampusRepository
import com.android.demo.campusstart.data.repository.LocalCampusKnowledgeMatcher
import com.android.demo.campusstart.data.repository.UserRole
import com.android.demo.campusstart.data.seed.DemoUniversitySeed
import com.android.demo.campusstart.data.seed.LpuDemoSeed
import com.android.demo.campusstart.ui.feature.events.EventsAndAcademicsUiState
import com.android.demo.campusstart.ui.feature.explore.CampusExplorerUiState
import com.android.demo.campusstart.ui.feature.explore.CampusExplorerViewModel
import com.android.demo.campusstart.ui.feature.home.HomeDashboardUiState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CampusStartUnitTests {

    @Test
    fun lpuOnboarding_usesItsOwnTasksAcrossEntryPoints() = runTest {
        val repo = CampusRepository(FakeCampusDao())
        repo.seedInitialTasksIfEmpty(LpuDemoSeed.ID)
        repo.seedInitialTasksIfEmpty(LpuDemoSeed.ID)

        val tasks = repo.tasksForUniversity(LpuDemoSeed.ID).first()
        val demoTasks = DemoUniversitySeed.onboardingTasks(LpuDemoSeed.ID)
        assertEquals(demoTasks.map { it.title }.toSet(), tasks.map { it.title }.toSet())
        assertEquals(3, tasks.size)
        assertEquals(setOf("ADMISSION_PREP", "BEFORE_FIRST_DAY", "FIRST_WEEK"), tasks.map { it.phase }.toSet())
        val campus = LpuDemoSeed.university(0)
        assertTrue(tasks.all { it.latitude == campus.centerLat && it.longitude == campus.centerLng })
    }

    @Test
    fun demoUniversitySeed_enforcesStrictUniversityIsolation() {
        val universities = DemoUniversitySeed.universities()
        assertTrue(universities.size >= 2)
        assertTrue(universities.all { it.isDemo })

        val auroraLocs = DemoUniversitySeed.locations().filter { it.universityId == DemoUniversitySeed.AURORA_ID }
        val veritasLocs = DemoUniversitySeed.locations().filter { it.universityId == DemoUniversitySeed.VERITAS_ID }
        assertTrue(auroraLocs.isNotEmpty())
        assertTrue(veritasLocs.isNotEmpty())
        assertTrue(auroraLocs.none { it.locationId in veritasLocs.map { v -> v.locationId } })

        val auroraEvents = DemoUniversitySeed.events().filter { it.universityId == DemoUniversitySeed.AURORA_ID }
        val veritasEvents = DemoUniversitySeed.events().filter { it.universityId == DemoUniversitySeed.VERITAS_ID }
        assertTrue(auroraEvents.isNotEmpty())
        assertTrue(veritasEvents.isNotEmpty())
        assertNotEquals(auroraEvents.first().eventId, veritasEvents.first().eventId)
    }

    @Test
    fun campusRepository_seedsPerUniversityAndTogglesCompletion() = runTest {
        val fakeDao = FakeCampusDao()
        val repo = CampusRepository(fakeDao)

        repo.seedInitialTasksIfEmpty(DemoUniversitySeed.AURORA_ID)
        repo.seedInitialTasksIfEmpty(DemoUniversitySeed.VERITAS_ID)

        val auroraTasks = repo.tasksForUniversity(DemoUniversitySeed.AURORA_ID).first()
        val veritasTasks = repo.tasksForUniversity(DemoUniversitySeed.VERITAS_ID).first()
        assertTrue(auroraTasks.isNotEmpty())
        assertTrue(veritasTasks.isNotEmpty())
        assertTrue(auroraTasks.all { it.universityId == DemoUniversitySeed.AURORA_ID })
        assertTrue(veritasTasks.all { it.universityId == DemoUniversitySeed.VERITAS_ID })

        val firstTask = auroraTasks.first()
        assertFalse(firstTask.isCompleted)
        repo.toggleTaskCompletion(firstTask)

        val updated = repo.tasksForUniversity(DemoUniversitySeed.AURORA_ID).first().first { it.taskId == firstTask.taskId }
        assertTrue(updated.isCompleted)
        assertEquals("PENDING_UPLOAD", updated.syncStatus)

        repo.addTask("Verify Lab Locker", "Labs", universityId = DemoUniversitySeed.AURORA_ID)
        val afterAdd = repo.tasksForUniversity(DemoUniversitySeed.AURORA_ID).first()
        assertEquals(auroraTasks.size + 1, afterAdd.size)
    }

    @Test
    fun campusExplorerFiltering_filtersByCategoryFavoritesAndSearch() {
        val sampleLocations = listOf(
            CampusLocationEntity(
                locationId = "1",
                universityId = DemoUniversitySeed.AURORA_ID,
                name = "Central Library",
                category = "LIBRARY",
                description = "Reading hall",
                latitude = 16.81,
                longitude = 81.26,
                isFavorite = true
            ),
            CampusLocationEntity(
                locationId = "2",
                universityId = DemoUniversitySeed.AURORA_ID,
                name = "Medical Clinic",
                category = "MEDICAL",
                description = "First aid",
                latitude = 16.81,
                longitude = 81.26,
                isFavorite = false
            )
        )

        val favState = CampusExplorerUiState(
            isLoading = false,
            locations = sampleLocations,
            selectedCategory = "FAVORITES"
        )
        assertEquals(1, favState.filteredLocations.size)
        assertEquals("Central Library", favState.filteredLocations.first().name)

        val searchState = CampusExplorerUiState(
            isLoading = false,
            locations = sampleLocations,
            searchQuery = "first aid"
        )
        assertEquals(1, searchState.filteredLocations.size)
        assertEquals("Medical Clinic", searchState.filteredLocations.first().name)
    }

    @Test
    fun distanceFormatter_formatsMetersAndKilometersCleanly() {
        assertEquals("450 m", CampusExplorerViewModel.formatDistance(450))
        assertEquals("1.5 km", CampusExplorerViewModel.formatDistance(1500))
    }

    @Test
    fun eventsAndAnnouncementsFiltering_respectsCategoryAndSavedState() {
        val state = EventsAndAcademicsUiState(
            isLoading = false,
            events = listOf(
                EventEntity("e1", "u1", "Hackathon", "Code", "Hackathons", "", 100L, 200L, "Hall", "Club", isBookmarked = true),
                EventEntity("e2", "u1", "Track Meet", "Run", "Sports", "", 100L, 200L, "Field", "Sports", isBookmarked = false)
            ),
            announcements = listOf(
                AnnouncementEntity("a1", "u1", "Exam Notice", "Body", "Academic notices", publishedBy = "Exam Cell", publishedAtMillis = 100L, isSaved = true),
                AnnouncementEntity("a2", "u1", "Holiday", "Body", "Holiday notifications", publishedBy = "Admin", publishedAtMillis = 50L, isSaved = false)
            ),
            selectedEventCategory = "SAVED",
            selectedNoticeCategory = "SAVED"
        )
        assertEquals(1, state.filteredEvents.size)
        assertEquals("e1", state.filteredEvents.first().eventId)
        assertEquals(1, state.filteredAnnouncements.size)
        assertEquals("a1", state.filteredAnnouncements.first().announcementId)
    }

    @Test
    fun userRoleFromWire_defaultsSafelyToStudentOnUnknownValue() {
        assertEquals(UserRole.UNIVERSITY_ADMIN, UserRole.fromWire("university_admin"))
        assertEquals(UserRole.FACULTY, UserRole.fromWire("faculty"))
        assertEquals(UserRole.STUDENT, UserRole.fromWire("unknown_injected_claim"))
        assertEquals(UserRole.STUDENT, UserRole.fromWire(null))
    }

    @Test
    fun homeDashboardUiState_calculatesOnboardingProgressSafely() {
        val state = HomeDashboardUiState(
            isLoading = false,
            onboardingTasks = listOf(
                CampusTask(1, "A", "Tag", 0.0, 0.0, isCompleted = true),
                CampusTask(2, "B", "Tag", 0.0, 0.0, isCompleted = false),
                CampusTask(3, "C", "Tag", 0.0, 0.0, isCompleted = true),
                CampusTask(4, "D", "Tag", 0.0, 0.0, isCompleted = false)
            )
        )
        assertEquals(2, state.completedOnboardingCount)
        assertEquals(0.5f, state.onboardingProgress, 0.001f)
    }

    @Test
    fun localKnowledgeMatcher_groundsAnswerByUniversityAndRefusesUngrounded() {
        val aurora = DemoUniversitySeed.universities().first { it.universityId == DemoUniversitySeed.AURORA_ID }
        val faqs = DemoUniversitySeed.faqs().filter { it.universityId == DemoUniversitySeed.AURORA_ID }
        val locs = DemoUniversitySeed.locations().filter { it.universityId == DemoUniversitySeed.AURORA_ID }
        val events = DemoUniversitySeed.events().filter { it.universityId == DemoUniversitySeed.AURORA_ID }

        val libraryReply = LocalCampusKnowledgeMatcher.buildGroundedResponse(
            universityId = DemoUniversitySeed.AURORA_ID,
            university = aurora,
            faqs = faqs,
            locations = locs,
            events = events,
            question = "Where is the central library?",
            languageCode = "en",
            isOffline = true,
            remoteError = null
        )
        assertTrue(libraryReply.isVerifiedGrounded)
        assertTrue(libraryReply.content.contains("Offline Fallback"))
        assertTrue(libraryReply.content.contains("Central Knowledge Library"))
        assertTrue(libraryReply.sourcesCsv.isNotBlank())

        val unknownReplyTe = LocalCampusKnowledgeMatcher.buildGroundedResponse(
            universityId = DemoUniversitySeed.AURORA_ID,
            university = aurora,
            faqs = faqs,
            locations = locs,
            events = events,
            question = "Does the university have a submarine dock in 2035?",
            languageCode = "te",
            isOffline = true,
            remoteError = null
        )
        assertFalse(unknownReplyTe.isVerifiedGrounded)
        assertTrue(unknownReplyTe.content.contains("అందుబాటులో లేదు"))
    }

    private class FakeCampusDao : CampusDao {
        private val profileFlow = MutableStateFlow<StudentProfile?>(null)
        private val tasksFlow = MutableStateFlow<List<CampusTask>>(emptyList())
        private var nextId = 1

        override fun getStudentProfile(): Flow<StudentProfile?> = profileFlow

        override suspend fun saveStudentProfile(profile: StudentProfile) {
            profileFlow.value = profile
        }

        override suspend fun clearStudentProfile() {
            profileFlow.value = null
        }

        override fun getTasksForUniversity(universityId: String): Flow<List<CampusTask>> =
            tasksFlow.map { list -> list.filter { it.universityId == universityId } }

        override fun getAllTasks(): Flow<List<CampusTask>> = tasksFlow

        override suspend fun insertTasks(tasks: List<CampusTask>) {
            val inserted = tasks.map { if (it.taskId == 0) it.copy(taskId = nextId++) else it }
            tasksFlow.value = tasksFlow.value + inserted
        }

        override suspend fun insertTask(task: CampusTask) {
            val assigned = if (task.taskId == 0) task.copy(taskId = nextId++) else task
            tasksFlow.value = tasksFlow.value + assigned
        }

        override suspend fun updateTask(task: CampusTask) {
            tasksFlow.value = tasksFlow.value.map { if (it.taskId == task.taskId) task else it }
        }

        override suspend fun deleteTask(task: CampusTask) {
            tasksFlow.value = tasksFlow.value.filterNot { it.taskId == task.taskId }
        }

        override suspend fun getTaskCountForUniversity(universityId: String): Int =
            tasksFlow.value.count { it.universityId == universityId }

        override suspend fun getTaskCount(): Int = tasksFlow.value.size

        override suspend fun getPendingSyncTasks(): List<CampusTask> =
            tasksFlow.value.filter { it.syncStatus != "SYNCED" }

        override suspend fun updateTaskSyncStatus(taskId: Int, status: String) {
            tasksFlow.value = tasksFlow.value.map {
                if (it.taskId == taskId) it.copy(syncStatus = status) else it
            }
        }
    }
}
