package com.android.demo.campusstart

import com.android.demo.campusstart.data.local.CampusTask
import com.android.demo.campusstart.ui.viewmodel.CampusUiState
import org.junit.Assert.assertEquals
import org.junit.Test

class CampusLogicTest {

    @Test
    fun progressCalculation_returnsAccurateFraction() {
        val sampleTasks = listOf(
            CampusTask(1, "ID Card", "Admin", 16.81, 81.26, isCompleted = true),
            CampusTask(2, "Library", "Library", 16.81, 81.26, isCompleted = true),
            CampusTask(3, "Dept Check-in", "CSE", 16.81, 81.26, isCompleted = false),
            CampusTask(4, "Hostel", "Block A", 16.81, 81.26, isCompleted = false)
        )
        val state = CampusUiState(isLoading = false, tasks = sampleTasks)

        assertEquals(2, state.completedCount)
        assertEquals(0.5f, state.progress, 0.001f)
    }

    @Test
    fun emptyTasks_returnsZeroProgressWithoutCrash() {
        val state = CampusUiState(isLoading = false, tasks = emptyList())
        assertEquals(0f, state.progress, 0.001f)
    }
}