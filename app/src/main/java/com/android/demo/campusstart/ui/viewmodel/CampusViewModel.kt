package com.android.demo.campusstart.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.android.demo.campusstart.core.common.DispatcherProvider
import com.android.demo.campusstart.core.datastore.UserPreferencesManager
import com.android.demo.campusstart.core.network.ConnectivityObserver
import com.android.demo.campusstart.data.local.CampusTask
import com.android.demo.campusstart.data.repository.CampusRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class CampusViewModel @Inject constructor(
    private val repository: CampusRepository,
    private val preferencesManager: UserPreferencesManager,
    connectivityObserver: ConnectivityObserver,
    private val dispatchers: DispatcherProvider,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    val draftName: StateFlow<String> = savedStateHandle.getStateFlow("draft_name", "")
    val draftStudentId: StateFlow<String> = savedStateHandle.getStateFlow("draft_id", "")
    val draftDepartment: StateFlow<String> = savedStateHandle.getStateFlow("draft_dept", "")

    private val _selectedTaskForMap = MutableStateFlow<CampusTask?>(null)

    private val _uiEvent = MutableSharedFlow<CampusUiEvent>()
    val uiEvent: SharedFlow<CampusUiEvent> = _uiEvent.asSharedFlow()

    private val activeUniversityIdFlow = preferencesManager.preferences
        .map { it.activeUniversityId }
        .distinctUntilChanged()

    private val tasksForActiveUniversity = activeUniversityIdFlow.flatMapLatest { uniId ->
        repository.seedInitialTasksIfEmpty(uniId)
        repository.tasksForUniversity(uniId)
    }

    val uiState: StateFlow<CampusUiState> = combine(
        repository.studentProfile,
        tasksForActiveUniversity,
        _selectedTaskForMap,
        activeUniversityIdFlow,
        connectivityObserver.isOnline
    ) { profile, tasks, selectedTask, uniId, isOnline ->
        CampusUiState(
            isLoading = false,
            isOnline = isOnline,
            activeUniversityId = uniId,
            studentProfile = profile,
            tasks = tasks,
            selectedTaskForMap = selectedTask
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = CampusUiState(isLoading = true)
    )

    fun onDraftNameChange(value: String) {
        savedStateHandle["draft_name"] = value
    }

    fun onDraftStudentIdChange(value: String) {
        savedStateHandle["draft_id"] = value
    }

    fun onDraftDepartmentChange(value: String) {
        savedStateHandle["draft_dept"] = value
    }

    fun completeOnboarding() {
        val name = draftName.value.trim()
        val id = draftStudentId.value.trim()
        val dept = draftDepartment.value.trim().ifEmpty { "Computer Science" }

        if (name.isEmpty() || id.isEmpty()) {
            viewModelScope.launch {
                _uiEvent.emit(CampusUiEvent.ShowSnackbar("Please enter both your Name and Student ID"))
            }
            return
        }

        val currentUniId = uiState.value.activeUniversityId
        viewModelScope.launch(dispatchers.io) {
            repository.saveProfile(
                name = name,
                studentId = id,
                department = dept,
                universityId = currentUniId
            )
            _uiEvent.emit(CampusUiEvent.NavigateToHome)
        }
    }

    fun addTask(title: String, locationTag: String, lat: Double = 16.8123, lng: Double = 81.2634) {
        if (title.isBlank()) return
        val currentUniId = uiState.value.activeUniversityId
        viewModelScope.launch(dispatchers.io) {
            repository.addTask(
                title = title.trim(),
                locationTag = locationTag.ifBlank { "Main Campus" },
                universityId = currentUniId,
                lat = lat,
                lng = lng
            )
            _uiEvent.emit(CampusUiEvent.ShowSnackbar("Task added to checklist"))
        }
    }

    fun toggleTask(task: CampusTask) {
        viewModelScope.launch(dispatchers.io) {
            repository.toggleTaskCompletion(task)
        }
    }

    fun deleteTask(task: CampusTask) {
        viewModelScope.launch(dispatchers.io) {
            repository.deleteTask(task)
            _uiEvent.emit(CampusUiEvent.ShowSnackbar("Task removed"))
        }
    }

    fun focusTaskOnMap(task: CampusTask?) {
        _selectedTaskForMap.value = task
    }

    fun loadFullStarterPack() {
        val currentUniId = uiState.value.activeUniversityId
        viewModelScope.launch(dispatchers.io) {
            repository.seedInitialTasksIfEmpty(currentUniId)
            _uiEvent.emit(CampusUiEvent.ShowSnackbar("Starter checklist loaded!"))
        }
    }
}
