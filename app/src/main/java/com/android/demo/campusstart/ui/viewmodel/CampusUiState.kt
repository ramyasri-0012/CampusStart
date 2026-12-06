package com.android.demo.campusstart.ui.viewmodel

import com.android.demo.campusstart.core.datastore.UserPreferences
import com.android.demo.campusstart.data.local.CampusTask
import com.android.demo.campusstart.data.local.StudentProfile

data class CampusUiState(
    val isLoading: Boolean = true,
    val isOnline: Boolean = true,
    val activeUniversityId: String = UserPreferences.DEFAULT_DEMO_UNIVERSITY_ID,
    val studentProfile: StudentProfile? = null,
    val tasks: List<CampusTask> = emptyList(),
    val selectedTaskForMap: CampusTask? = null
) {
    val completedCount: Int get() = tasks.count { it.isCompleted }
    val progress: Float get() = if (tasks.isEmpty()) 0f else completedCount.toFloat() / tasks.size
}

sealed interface CampusUiEvent {
    data class ShowSnackbar(val message: String) : CampusUiEvent
    data object NavigateToHome : CampusUiEvent
}
