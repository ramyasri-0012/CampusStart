package com.android.demo.campusstart.ui.feature.discovery

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.android.demo.campusstart.core.datastore.UserPreferencesManager
import com.android.demo.campusstart.data.local.entity.CampusLocationEntity
import com.android.demo.campusstart.data.local.entity.DepartmentEntity
import com.android.demo.campusstart.data.local.entity.UniversityEntity
import com.android.demo.campusstart.data.repository.MultiUniversityRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class CampusDiscoveryUiState(
    val isLoading: Boolean = true,
    val university: UniversityEntity? = null,
    val departments: List<DepartmentEntity> = emptyList(),
    val locations: List<CampusLocationEntity> = emptyList()
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class CampusDiscoveryViewModel @Inject constructor(
    preferencesManager: UserPreferencesManager,
    private val multiUniversityRepository: MultiUniversityRepository
) : ViewModel() {

    private val activeUniId = preferencesManager.preferences
        .map { it.activeUniversityId }
        .distinctUntilChanged()

    val uiState: StateFlow<CampusDiscoveryUiState> = activeUniId.flatMapLatest { uniId ->
        combine(
            multiUniversityRepository.observeUniversity(uniId),
            multiUniversityRepository.observeDepartments(uniId),
            multiUniversityRepository.observeLocations(uniId)
        ) { university, departments, locations ->
            CampusDiscoveryUiState(
                isLoading = false,
                university = university,
                departments = departments,
                locations = locations
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = CampusDiscoveryUiState(isLoading = true)
    )
}
