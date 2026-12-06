package com.android.demo.campusstart.ui.feature.home

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.android.demo.campusstart.core.common.DispatcherProvider
import com.android.demo.campusstart.core.datastore.UserPreferences
import com.android.demo.campusstart.core.datastore.UserPreferencesManager
import com.android.demo.campusstart.core.network.ConnectivityObserver
import com.android.demo.campusstart.core.work.SyncWorker
import com.android.demo.campusstart.data.local.CampusTask
import com.android.demo.campusstart.data.local.StudentProfile
import com.android.demo.campusstart.data.local.entity.AcademicItemEntity
import com.android.demo.campusstart.data.local.entity.AnnouncementEntity
import com.android.demo.campusstart.data.local.entity.CampusLocationEntity
import com.android.demo.campusstart.data.local.entity.DepartmentEntity
import com.android.demo.campusstart.data.local.entity.EventEntity
import com.android.demo.campusstart.data.local.entity.FaqCacheEntity
import com.android.demo.campusstart.data.local.entity.UniversityEntity
import com.android.demo.campusstart.data.repository.AuthRepository
import com.android.demo.campusstart.data.repository.AuthSession
import com.android.demo.campusstart.data.repository.CampusRepository
import com.android.demo.campusstart.data.repository.MultiUniversityRepository
import com.android.demo.campusstart.data.repository.UserRole
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SmartSearchResult(
    val id: String,
    val title: String,
    val subtitle: String,
    val category: String,
    val targetType: SearchTargetType
)

enum class SearchTargetType {
    LOCATION,
    DEPARTMENT,
    EVENT,
    ANNOUNCEMENT,
    ACADEMIC,
    FAQ,
    SERVICE
}

data class HomeDashboardUiState(
    val isLoading: Boolean = true,
    val isOnline: Boolean = true,
    val isDemoMode: Boolean = true,
    val lastSyncMillis: Long = 0L,
    val session: AuthSession? = null,
    val university: UniversityEntity? = null,
    val studentProfile: StudentProfile? = null,
    val onboardingTasks: List<CampusTask> = emptyList(),
    val upcomingEvents: List<EventEntity> = emptyList(),
    val announcements: List<AnnouncementEntity> = emptyList(),
    val academicReminders: List<AcademicItemEntity> = emptyList(),
    val recentLocations: List<CampusLocationEntity> = emptyList(),
    val searchQuery: String = "",
    val searchResults: List<SmartSearchResult> = emptyList()
) {
    val completedOnboardingCount: Int get() = onboardingTasks.count { it.isCompleted }
    val onboardingProgress: Float
        get() = if (onboardingTasks.isEmpty()) 0f else completedOnboardingCount.toFloat() / onboardingTasks.size

    val canOpenAdmin: Boolean
        get() = session?.role in setOf(
            UserRole.FACULTY,
            UserRole.UNIVERSITY_ADMIN,
            UserRole.SUPER_ADMIN
        ) || isDemoMode
}

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class HomeDashboardViewModel @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val preferencesManager: UserPreferencesManager,
    private val multiUniversityRepository: MultiUniversityRepository,
    private val campusRepository: CampusRepository,
    private val authRepository: AuthRepository,
    connectivityObserver: ConnectivityObserver,
    private val dispatchers: DispatcherProvider
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")

    private val prefsFlow = preferencesManager.preferences.distinctUntilChanged()

    private val universityStream = prefsFlow.flatMapLatest { prefs ->
        multiUniversityRepository.observeUniversity(prefs.activeUniversityId)
    }
    private val tasksStream = prefsFlow.flatMapLatest { prefs ->
        campusRepository.tasksForUniversity(prefs.activeUniversityId)
    }
    private val eventsStream = prefsFlow.flatMapLatest { prefs ->
        multiUniversityRepository.observeEvents(prefs.activeUniversityId)
    }
    private val announcementsStream = prefsFlow.flatMapLatest { prefs ->
        multiUniversityRepository.observeAnnouncements(prefs.activeUniversityId)
    }
    private val academicStream = prefsFlow.flatMapLatest { prefs ->
        multiUniversityRepository.observeAcademicItems(prefs.activeUniversityId)
    }
    private val recentLocStream = prefsFlow.flatMapLatest { prefs ->
        multiUniversityRepository.observeRecentLocations(prefs.activeUniversityId)
    }
    private val allLocStream = prefsFlow.flatMapLatest { prefs ->
        multiUniversityRepository.observeLocations(prefs.activeUniversityId)
    }
    private val deptStream = prefsFlow.flatMapLatest { prefs ->
        multiUniversityRepository.observeDepartments(prefs.activeUniversityId)
    }
    private val faqStream = prefsFlow.flatMapLatest { prefs ->
        multiUniversityRepository.observeFaqs(prefs.activeUniversityId)
    }

    init {
        viewModelScope.launch(dispatchers.io) {
            multiUniversityRepository.ensureDemoDataSeeded()
        }
    }

    val uiState: StateFlow<HomeDashboardUiState> = combine(
        prefsFlow,
        connectivityObserver.isOnline,
        authRepository.authSession,
        universityStream,
        campusRepository.studentProfile,
        tasksStream,
        eventsStream,
        announcementsStream,
        academicStream,
        recentLocStream,
        allLocStream,
        deptStream,
        faqStream,
        _searchQuery
    ) { arr ->
        val prefs = arr[0] as UserPreferences
        val isOnline = arr[1] as Boolean
        val session = arr[2] as AuthSession
        val university = arr[3] as UniversityEntity?
        val profile = arr[4] as StudentProfile?
        @Suppress("UNCHECKED_CAST")
        val tasks = arr[5] as List<CampusTask>
        @Suppress("UNCHECKED_CAST")
        val events = arr[6] as List<EventEntity>
        @Suppress("UNCHECKED_CAST")
        val announcements = arr[7] as List<AnnouncementEntity>
        @Suppress("UNCHECKED_CAST")
        val academic = arr[8] as List<AcademicItemEntity>
        @Suppress("UNCHECKED_CAST")
        val recentLocations = arr[9] as List<CampusLocationEntity>
        @Suppress("UNCHECKED_CAST")
        val allLocations = arr[10] as List<CampusLocationEntity>
        @Suppress("UNCHECKED_CAST")
        val departments = arr[11] as List<DepartmentEntity>
        @Suppress("UNCHECKED_CAST")
        val faqs = arr[12] as List<FaqCacheEntity>
        val query = arr[13] as String

        val results = if (query.isBlank()) {
            emptyList()
        } else {
            buildSearchResults(
                query = query.trim().lowercase(),
                locations = allLocations,
                departments = departments,
                events = events,
                announcements = announcements,
                academic = academic,
                faqs = faqs
            )
        }

        HomeDashboardUiState(
            isLoading = false,
            isOnline = isOnline,
            isDemoMode = prefs.isDemoMode,
            lastSyncMillis = prefs.lastSyncMillis,
            session = session,
            university = university,
            studentProfile = profile,
            onboardingTasks = tasks,
            upcomingEvents = events.take(5),
            announcements = announcements.take(4),
            academicReminders = academic.filter { !it.isCompleted }.take(4),
            recentLocations = recentLocations,
            searchQuery = query,
            searchResults = results
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HomeDashboardUiState(isLoading = true)
    )

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun triggerSyncNow() {
        SyncWorker.enqueueImmediateSync(context)
    }

    private fun buildSearchResults(
        query: String,
        locations: List<CampusLocationEntity>,
        departments: List<DepartmentEntity>,
        events: List<EventEntity>,
        announcements: List<AnnouncementEntity>,
        academic: List<AcademicItemEntity>,
        faqs: List<FaqCacheEntity>
    ): List<SmartSearchResult> {
        val results = mutableListOf<SmartSearchResult>()

        locations.filter {
            it.name.lowercase().contains(query) ||
                it.category.lowercase().contains(query) ||
                it.description.lowercase().contains(query)
        }.take(4).forEach {
            results += SmartSearchResult(
                id = it.locationId,
                title = it.name,
                subtitle = "${it.category} • ${it.buildingCode}",
                category = "Location",
                targetType = SearchTargetType.LOCATION
            )
        }

        departments.filter {
            it.name.lowercase().contains(query) ||
                it.code.lowercase().contains(query) ||
                it.coursesCsv.lowercase().contains(query)
        }.take(3).forEach {
            results += SmartSearchResult(
                id = it.departmentId,
                title = it.name,
                subtitle = "${it.code} • ${it.buildingName}",
                category = "Department",
                targetType = SearchTargetType.DEPARTMENT
            )
        }

        events.filter {
            it.title.lowercase().contains(query) ||
                it.category.lowercase().contains(query) ||
                it.venue.lowercase().contains(query)
        }.take(3).forEach {
            results += SmartSearchResult(
                id = it.eventId,
                title = it.title,
                subtitle = "${it.category} • ${it.venue}",
                category = "Event",
                targetType = SearchTargetType.EVENT
            )
        }

        announcements.filter {
            it.title.lowercase().contains(query) || it.body.lowercase().contains(query)
        }.take(3).forEach {
            results += SmartSearchResult(
                id = it.announcementId,
                title = it.title,
                subtitle = it.publishedBy,
                category = "Notice",
                targetType = SearchTargetType.ANNOUNCEMENT
            )
        }

        academic.filter {
            it.title.lowercase().contains(query) || it.subjectName.lowercase().contains(query)
        }.take(2).forEach {
            results += SmartSearchResult(
                id = it.itemId,
                title = it.title,
                subtitle = "${it.subjectCode} • ${it.subjectName}",
                category = "Academic",
                targetType = SearchTargetType.ACADEMIC
            )
        }

        faqs.filter {
            it.question.lowercase().contains(query) || it.answer.lowercase().contains(query)
        }.take(3).forEach {
            results += SmartSearchResult(
                id = it.faqId,
                title = it.question,
                subtitle = it.category,
                category = "FAQ",
                targetType = SearchTargetType.FAQ
            )
        }

        val services = listOf(
            "support" to "Student Support & Emergency SOS",
            "marketplace" to "Campus Marketplace",
            "lost_found" to "Lost and Found",
            "clubs" to "Campus Clubs & Communities",
            "food" to "Campus Food Guide",
            "careers" to "Career & Placement Hub"
        )
        services.filter { (_, label) -> label.lowercase().contains(query) }.forEach { (id, label) ->
            results += SmartSearchResult(
                id = id,
                title = label,
                subtitle = "Student Service",
                category = "Service",
                targetType = SearchTargetType.SERVICE
            )
        }

        return results
    }
}
