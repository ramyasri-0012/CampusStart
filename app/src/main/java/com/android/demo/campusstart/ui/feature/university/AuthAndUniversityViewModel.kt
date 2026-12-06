package com.android.demo.campusstart.ui.feature.university

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.android.demo.campusstart.core.common.AppResult
import com.android.demo.campusstart.core.common.DispatcherProvider
import com.android.demo.campusstart.core.datastore.UserPreferences
import com.android.demo.campusstart.core.datastore.UserPreferencesManager
import com.android.demo.campusstart.data.local.entity.DepartmentEntity
import com.android.demo.campusstart.data.local.entity.UniversityEntity
import com.android.demo.campusstart.data.repository.AuthRepository
import com.android.demo.campusstart.data.repository.AuthSession
import com.android.demo.campusstart.data.repository.MultiUniversityRepository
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

data class AuthUniversityUiState(
    val isLoading: Boolean = true,
    val isSubmitting: Boolean = false,
    val session: AuthSession? = null,
    val activeUniversityId: String = UserPreferences.DEFAULT_DEMO_UNIVERSITY_ID,
    val universities: List<UniversityEntity> = emptyList(),
    val activeUniversity: UniversityEntity? = null,
    val activeDepartments: List<DepartmentEntity> = emptyList(),
    val searchQuery: String = "",
    val errorMessage: String? = null
) {
    val filteredUniversities: List<UniversityEntity>
        get() = if (searchQuery.isBlank()) {
            universities
        } else {
            val q = searchQuery.trim().lowercase()
            universities.filter {
                it.name.lowercase().contains(q) ||
                    it.shortName.lowercase().contains(q) ||
                    it.address.lowercase().contains(q)
            }
        }
}

sealed interface AuthUiEvent {
    data class ShowMessage(val message: String) : AuthUiEvent
    data object Authenticated : AuthUiEvent
    data object UniversitySwitched : AuthUiEvent
    data object AccountDeleted : AuthUiEvent
}

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class AuthAndUniversityViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val multiUniversityRepository: MultiUniversityRepository,
    private val preferencesManager: UserPreferencesManager,
    private val dispatchers: DispatcherProvider
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    private val _isSubmitting = MutableStateFlow(false)
    private val _errorMessage = MutableStateFlow<String?>(null)
    private val _events = MutableSharedFlow<AuthUiEvent>()
    val events: SharedFlow<AuthUiEvent> = _events.asSharedFlow()

    private val activeUniIdFlow = preferencesManager.preferences
        .map { it.activeUniversityId }
        .distinctUntilChanged()

    private val activeUniversityFlow = activeUniIdFlow.flatMapLatest {
        multiUniversityRepository.observeUniversity(it)
    }

    private val activeDepartmentsFlow = activeUniIdFlow.flatMapLatest {
        multiUniversityRepository.observeDepartments(it)
    }

    init {
        viewModelScope.launch(dispatchers.io) {
            multiUniversityRepository.ensureDemoDataSeeded()
        }
    }

    val uiState: StateFlow<AuthUniversityUiState> = combine(
        authRepository.authSession,
        activeUniIdFlow,
        multiUniversityRepository.universities,
        activeUniversityFlow,
        activeDepartmentsFlow,
        _searchQuery,
        _isSubmitting,
        _errorMessage
    ) { values ->
        val session = values[0] as AuthSession
        val activeId = values[1] as String
        @Suppress("UNCHECKED_CAST")
        val universities = values[2] as List<UniversityEntity>
        val activeUni = values[3] as UniversityEntity?
        @Suppress("UNCHECKED_CAST")
        val departments = values[4] as List<DepartmentEntity>
        val query = values[5] as String
        val submitting = values[6] as Boolean
        val error = values[7] as String?

        AuthUniversityUiState(
            isLoading = false,
            isSubmitting = submitting,
            session = session,
            activeUniversityId = activeId,
            universities = universities,
            activeUniversity = activeUni,
            activeDepartments = departments,
            searchQuery = query,
            errorMessage = error
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = AuthUniversityUiState(isLoading = true)
    )

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun clearError() {
        _errorMessage.value = null
    }

    fun continueInDemoMode() {
        viewModelScope.launch(dispatchers.io) {
            multiUniversityRepository.ensureDemoDataSeeded()
            authRepository.enterDemoMode()
            _events.emit(AuthUiEvent.Authenticated)
        }
    }

    fun signIn(email: String, password: String) {
        if (email.isBlank() || password.length < 6) {
            _errorMessage.value = "Enter a valid email and a password of at least 6 characters."
            return
        }
        viewModelScope.launch(dispatchers.io) {
            _isSubmitting.value = true
            _errorMessage.value = null
            when (val res = authRepository.signInWithEmail(email, password)) {
                is AppResult.Success -> _events.emit(AuthUiEvent.Authenticated)
                is AppResult.Error -> _errorMessage.value = res.message
                AppResult.Loading -> Unit
            }
            _isSubmitting.value = false
        }
    }

    fun register(name: String, email: String, password: String) {
        if (name.isBlank() || email.isBlank() || password.length < 6) {
            _errorMessage.value = "Enter your name, email, and a password of at least 6 characters."
            return
        }
        val activeUni = uiState.value.activeUniversityId
        viewModelScope.launch(dispatchers.io) {
            _isSubmitting.value = true
            _errorMessage.value = null
            when (val res = authRepository.registerWithEmail(name, email, password, activeUni)) {
                is AppResult.Success -> _events.emit(AuthUiEvent.Authenticated)
                is AppResult.Error -> _errorMessage.value = res.message
                AppResult.Loading -> Unit
            }
            _isSubmitting.value = false
        }
    }

    fun sendPasswordReset(email: String) {
        if (email.isBlank()) {
            _errorMessage.value = "Enter your email address to receive a reset link."
            return
        }
        viewModelScope.launch(dispatchers.io) {
            when (val res = authRepository.sendPasswordReset(email)) {
                is AppResult.Success -> _events.emit(AuthUiEvent.ShowMessage("Password reset email sent."))
                is AppResult.Error -> _errorMessage.value = res.message
                AppResult.Loading -> Unit
            }
        }
    }

    fun selectUniversity(universityId: String) {
        viewModelScope.launch(dispatchers.io) {
            multiUniversityRepository.ensureDemoDataSeeded()
            multiUniversityRepository.switchUniversity(universityId)
            _events.emit(AuthUiEvent.UniversitySwitched)
        }
    }

    fun signOut() {
        viewModelScope.launch(dispatchers.io) {
            authRepository.signOut()
            _events.emit(AuthUiEvent.ShowMessage("Signed out"))
        }
    }

    fun deleteAccount() {
        viewModelScope.launch(dispatchers.io) {
            _isSubmitting.value = true
            when (val res = authRepository.requestAccountDeletion()) {
                is AppResult.Success -> _events.emit(AuthUiEvent.AccountDeleted)
                is AppResult.Error -> _events.emit(AuthUiEvent.ShowMessage(res.message))
                AppResult.Loading -> Unit
            }
            _isSubmitting.value = false
        }
    }
}
