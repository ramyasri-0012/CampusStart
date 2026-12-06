package com.android.demo.campusstart.ui.feature.profile

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.android.demo.campusstart.core.common.AppResult
import com.android.demo.campusstart.core.common.DispatcherProvider
import com.android.demo.campusstart.core.datastore.ThemeMode
import com.android.demo.campusstart.core.datastore.UserPreferences
import com.android.demo.campusstart.core.datastore.UserPreferencesManager
import com.android.demo.campusstart.core.network.ConnectivityObserver
import com.android.demo.campusstart.core.notifications.CampusMessagingService
import com.android.demo.campusstart.core.work.SyncWorker
import com.android.demo.campusstart.data.local.CampusTask
import com.android.demo.campusstart.data.local.StudentProfile
import com.android.demo.campusstart.data.local.entity.CampusLocationEntity
import com.android.demo.campusstart.data.local.entity.EventEntity
import com.android.demo.campusstart.data.local.entity.SavedResourceEntity
import com.android.demo.campusstart.data.local.entity.UniversityEntity
import com.android.demo.campusstart.data.repository.AuthRepository
import com.android.demo.campusstart.data.repository.AuthSession
import com.android.demo.campusstart.data.repository.CampusRepository
import com.android.demo.campusstart.data.repository.MultiUniversityRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProfileSettingsUiState(
    val isLoading: Boolean = true,
    val isOnline: Boolean = true,
    val preferences: UserPreferences = UserPreferences(),
    val session: AuthSession? = null,
    val university: UniversityEntity? = null,
    val studentProfile: StudentProfile? = null,
    val tasks: List<CampusTask> = emptyList(),
    val savedEvents: List<EventEntity> = emptyList(),
    val favoriteLocations: List<CampusLocationEntity> = emptyList(),
    val savedResources: List<SavedResourceEntity> = emptyList()
) {
    val completedTasks: Int get() = tasks.count { it.isCompleted }
}

sealed interface ProfileUiEvent {
    data class Message(val text: String) : ProfileUiEvent
    data object SignedOut : ProfileUiEvent
}

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class ProfileViewModel @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val preferencesManager: UserPreferencesManager,
    private val campusRepository: CampusRepository,
    private val multiUniversityRepository: MultiUniversityRepository,
    private val authRepository: AuthRepository,
    connectivityObserver: ConnectivityObserver,
    private val dispatchers: DispatcherProvider
) : ViewModel() {

    private val _events = MutableSharedFlow<ProfileUiEvent>()
    val events: SharedFlow<ProfileUiEvent> = _events.asSharedFlow()

    private val prefsFlow = preferencesManager.preferences.distinctUntilChanged()

    private val uniFlow = prefsFlow.flatMapLatest { multiUniversityRepository.observeUniversity(it.activeUniversityId) }
    private val tasksFlow = prefsFlow.flatMapLatest { campusRepository.tasksForUniversity(it.activeUniversityId) }
    private val savedEventsFlow = prefsFlow.flatMapLatest { multiUniversityRepository.observeBookmarkedEvents(it.activeUniversityId) }
    private val favLocationsFlow = prefsFlow.flatMapLatest { multiUniversityRepository.observeFavoriteLocations(it.activeUniversityId) }
    private val savedResourcesFlow = prefsFlow.flatMapLatest { multiUniversityRepository.observeSavedResources(it.activeUniversityId) }

    val uiState: StateFlow<ProfileSettingsUiState> = combine(
        connectivityObserver.isOnline,
        prefsFlow,
        authRepository.authSession,
        uniFlow,
        campusRepository.studentProfile,
        tasksFlow,
        savedEventsFlow,
        favLocationsFlow,
        savedResourcesFlow
    ) { arr ->
        val isOnline = arr[0] as Boolean
        val prefs = arr[1] as UserPreferences
        val session = arr[2] as AuthSession
        val uni = arr[3] as UniversityEntity?
        val profile = arr[4] as StudentProfile?
        @Suppress("UNCHECKED_CAST")
        val tasks = arr[5] as List<CampusTask>
        @Suppress("UNCHECKED_CAST")
        val savedEvents = arr[6] as List<EventEntity>
        @Suppress("UNCHECKED_CAST")
        val favLocs = arr[7] as List<CampusLocationEntity>
        @Suppress("UNCHECKED_CAST")
        val resources = arr[8] as List<SavedResourceEntity>

        ProfileSettingsUiState(
            isLoading = false,
            isOnline = isOnline,
            preferences = prefs,
            session = session,
            university = uni,
            studentProfile = profile,
            tasks = tasks,
            savedEvents = savedEvents,
            favoriteLocations = favLocs,
            savedResources = resources
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ProfileSettingsUiState(isLoading = true)
    )

    fun updateProfile(name: String, studentId: String, department: String, course: String, academicYear: String) {
        if (name.isBlank() || studentId.isBlank()) {
            viewModelScope.launch { _events.emit(ProfileUiEvent.Message("Name and Student ID cannot be empty.")) }
            return
        }
        val state = uiState.value
        viewModelScope.launch(dispatchers.io) {
            campusRepository.saveProfile(
                name = name.trim(),
                studentId = studentId.trim(),
                department = department.trim().ifEmpty { "General" },
                universityId = state.preferences.activeUniversityId,
                email = state.session?.email.orEmpty(),
                course = course.trim(),
                academicYear = academicYear.trim().ifEmpty { "1st Year" },
                uid = state.session?.uid ?: "demo-user",
                role = state.session?.role?.wireValue ?: "student"
            )
            _events.emit(ProfileUiEvent.Message("Profile updated"))
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch(dispatchers.io) {
            preferencesManager.setThemeMode(mode)
        }
    }

    fun setLanguage(code: String) {
        viewModelScope.launch(dispatchers.io) {
            preferencesManager.setLanguageCode(code)
        }
    }

    fun setHighContrast(enabled: Boolean) {
        viewModelScope.launch(dispatchers.io) {
            preferencesManager.setHighContrast(enabled)
        }
    }

    fun setFontScale(scale: Float) {
        viewModelScope.launch(dispatchers.io) {
            preferencesManager.setFontScale(scale)
        }
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        val uniId = uiState.value.preferences.activeUniversityId
        viewModelScope.launch(dispatchers.io) {
            preferencesManager.setNotificationsEnabled(enabled)
            CampusMessagingService.updateUniversitySubscriptions(
                context = context,
                previousUniversityId = null,
                newUniversityId = uniId,
                enabled = enabled
            )
        }
    }

    fun syncOfflineData() {
        SyncWorker.enqueueImmediateSync(context)
        viewModelScope.launch { _events.emit(ProfileUiEvent.Message("Background sync scheduled")) }
    }

    fun signOut() {
        viewModelScope.launch(dispatchers.io) {
            authRepository.signOut()
            _events.emit(ProfileUiEvent.SignedOut)
        }
    }

    fun deleteAccount() {
        viewModelScope.launch(dispatchers.io) {
            when (val res = authRepository.requestAccountDeletion()) {
                is AppResult.Success -> _events.emit(ProfileUiEvent.SignedOut)
                is AppResult.Error -> _events.emit(ProfileUiEvent.Message(res.message))
                AppResult.Loading -> Unit
            }
        }
    }
}
