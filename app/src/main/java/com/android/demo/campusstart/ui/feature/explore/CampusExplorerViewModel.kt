package com.android.demo.campusstart.ui.feature.explore

import android.location.Location
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.android.demo.campusstart.core.common.DispatcherProvider
import com.android.demo.campusstart.core.datastore.UserPreferencesManager
import com.android.demo.campusstart.data.local.entity.CampusLocationEntity
import com.android.demo.campusstart.data.local.entity.UniversityEntity
import com.android.demo.campusstart.data.repository.MultiUniversityRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CampusExplorerUiState(
    val isLoading: Boolean = true,
    val university: UniversityEntity? = null,
    val locations: List<CampusLocationEntity> = emptyList(),
    val searchQuery: String = "",
    val selectedCategory: String = "ALL",
    val isMapView: Boolean = true,
    val focusedLocation: CampusLocationEntity? = null
) {
    val filteredLocations: List<CampusLocationEntity>
        get() = locations.filter { loc ->
            val categoryMatch = when (selectedCategory) {
                "ALL" -> true
                "FAVORITES" -> loc.isFavorite
                else -> loc.category.equals(selectedCategory, ignoreCase = true)
            }
            val q = searchQuery.trim().lowercase()
            val queryMatch = q.isEmpty() ||
                loc.name.lowercase().contains(q) ||
                loc.description.lowercase().contains(q) ||
                loc.category.lowercase().contains(q) ||
                loc.buildingCode.lowercase().contains(q) ||
                loc.facilitiesCsv.lowercase().contains(q)
            categoryMatch && queryMatch
        }
}

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class CampusExplorerViewModel @Inject constructor(
    preferencesManager: UserPreferencesManager,
    private val multiUniversityRepository: MultiUniversityRepository,
    private val dispatchers: DispatcherProvider
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    private val _selectedCategory = MutableStateFlow("ALL")
    private val _isMapView = MutableStateFlow(true)
    private val _focusedLocationId = MutableStateFlow<String?>(null)

    private val activeUniId = preferencesManager.preferences
        .map { it.activeUniversityId }
        .distinctUntilChanged()

    private val universityFlow = activeUniId.flatMapLatest {
        multiUniversityRepository.observeUniversity(it)
    }
    private val locationsFlow = activeUniId.flatMapLatest {
        multiUniversityRepository.observeLocations(it)
    }

    val uiState: StateFlow<CampusExplorerUiState> = combine(
        universityFlow,
        locationsFlow,
        _searchQuery,
        _selectedCategory,
        _isMapView,
        _focusedLocationId
    ) { arr ->
        val university = arr[0] as UniversityEntity?
        @Suppress("UNCHECKED_CAST")
        val locations = arr[1] as List<CampusLocationEntity>
        val query = arr[2] as String
        val category = arr[3] as String
        val isMap = arr[4] as Boolean
        val focusedId = arr[5] as String?

        CampusExplorerUiState(
            isLoading = false,
            university = university,
            locations = locations,
            searchQuery = query,
            selectedCategory = category,
            isMapView = isMap,
            focusedLocation = locations.firstOrNull { it.locationId == focusedId }
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = CampusExplorerUiState(isLoading = true)
    )

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun onCategorySelected(category: String) {
        _selectedCategory.value = category
    }

    fun toggleViewMode(isMap: Boolean) {
        _isMapView.value = isMap
    }

    fun focusLocation(locationId: String?) {
        _focusedLocationId.value = locationId
        if (!locationId.isNullOrBlank()) {
            viewModelScope.launch(dispatchers.io) {
                multiUniversityRepository.markLocationViewed(locationId)
            }
        }
    }

    fun toggleFavorite(location: CampusLocationEntity) {
        viewModelScope.launch(dispatchers.io) {
            multiUniversityRepository.toggleLocationFavorite(location.locationId, location.isFavorite)
        }
    }

    companion object {
        fun estimateDistanceMeters(
            fromLat: Double,
            fromLng: Double,
            toLat: Double,
            toLng: Double
        ): Int {
            val out = FloatArray(1)
            Location.distanceBetween(fromLat, fromLng, toLat, toLng, out)
            return out[0].toInt()
        }

        fun formatDistance(meters: Int): String =
            if (meters < 1000) "$meters m" else String.format("%.1f km", meters / 1000.0)
    }
}
