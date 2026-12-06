package com.android.demo.campusstart.ui.feature.events

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.android.demo.campusstart.core.common.DispatcherProvider
import com.android.demo.campusstart.core.datastore.UserPreferencesManager
import com.android.demo.campusstart.core.work.ReminderWorker
import com.android.demo.campusstart.data.local.entity.AcademicItemEntity
import com.android.demo.campusstart.data.local.entity.AnnouncementEntity
import com.android.demo.campusstart.data.local.entity.EventEntity
import com.android.demo.campusstart.data.repository.MultiUniversityRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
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
import java.util.UUID
import javax.inject.Inject

data class EventsAndAcademicsUiState(
    val isLoading: Boolean = true,
    val activeUniversityId: String = "",
    val events: List<EventEntity> = emptyList(),
    val announcements: List<AnnouncementEntity> = emptyList(),
    val academicItems: List<AcademicItemEntity> = emptyList(),
    val eventQuery: String = "",
    val selectedEventCategory: String = "ALL",
    val selectedNoticeCategory: String = "ALL"
) {
    val filteredEvents: List<EventEntity>
        get() = events.filter { evt ->
            val catOk = when (selectedEventCategory) {
                "ALL" -> true
                "SAVED" -> evt.isBookmarked
                else -> evt.category.equals(selectedEventCategory, ignoreCase = true)
            }
            val q = eventQuery.trim().lowercase()
            val qOk = q.isEmpty() ||
                evt.title.lowercase().contains(q) ||
                evt.venue.lowercase().contains(q) ||
                evt.organizer.lowercase().contains(q)
            catOk && qOk
        }

    val filteredAnnouncements: List<AnnouncementEntity>
        get() = announcements.filter { ann ->
            when (selectedNoticeCategory) {
                "ALL" -> true
                "SAVED" -> ann.isSaved
                else -> ann.category.equals(selectedNoticeCategory, ignoreCase = true)
            }
        }
}

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class EventsAndAcademicsViewModel @Inject constructor(
    @param:ApplicationContext private val context: Context,
    preferencesManager: UserPreferencesManager,
    private val multiUniversityRepository: MultiUniversityRepository,
    private val dispatchers: DispatcherProvider
) : ViewModel() {

    private val _eventQuery = MutableStateFlow("")
    private val _eventCategory = MutableStateFlow("ALL")
    private val _noticeCategory = MutableStateFlow("ALL")

    private val activeUniId = preferencesManager.preferences
        .map { it.activeUniversityId }
        .distinctUntilChanged()

    private val eventsFlow = activeUniId.flatMapLatest { multiUniversityRepository.observeEvents(it) }
    private val noticesFlow = activeUniId.flatMapLatest { multiUniversityRepository.observeAnnouncements(it) }
    private val academicFlow = activeUniId.flatMapLatest { multiUniversityRepository.observeAcademicItems(it) }

    val uiState: StateFlow<EventsAndAcademicsUiState> = combine(
        activeUniId,
        eventsFlow,
        noticesFlow,
        academicFlow,
        _eventQuery,
        _eventCategory,
        _noticeCategory
    ) { arr ->
        val uniId = arr[0] as String
        @Suppress("UNCHECKED_CAST")
        val events = arr[1] as List<EventEntity>
        @Suppress("UNCHECKED_CAST")
        val notices = arr[2] as List<AnnouncementEntity>
        @Suppress("UNCHECKED_CAST")
        val academics = arr[3] as List<AcademicItemEntity>
        val query = arr[4] as String
        val evtCat = arr[5] as String
        val noticeCat = arr[6] as String

        EventsAndAcademicsUiState(
            isLoading = false,
            activeUniversityId = uniId,
            events = events,
            announcements = notices,
            academicItems = academics,
            eventQuery = query,
            selectedEventCategory = evtCat,
            selectedNoticeCategory = noticeCat
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = EventsAndAcademicsUiState(isLoading = true)
    )

    fun onEventQueryChange(q: String) {
        _eventQuery.value = q
    }

    fun onEventCategoryChange(cat: String) {
        _eventCategory.value = cat
    }

    fun onNoticeCategoryChange(cat: String) {
        _noticeCategory.value = cat
    }

    fun toggleEventBookmark(event: EventEntity) {
        viewModelScope.launch(dispatchers.io) {
            multiUniversityRepository.toggleEventBookmark(event.eventId, event.isBookmarked)
        }
    }

    fun scheduleEventReminder(event: EventEntity) {
        viewModelScope.launch(dispatchers.io) {
            val delay = (event.startTimeMillis - System.currentTimeMillis() - 3_600_000L)
                .coerceAtLeast(30_000L)
            ReminderWorker.schedule(
                context = context,
                title = "Event Starting Soon: ${event.title}",
                body = "${event.venue} • Organized by ${event.organizer}",
                delayMillis = delay
            )
            multiUniversityRepository.markEventReminderScheduled(event.eventId)
        }
    }

    fun toggleAnnouncementSaved(notice: AnnouncementEntity) {
        viewModelScope.launch(dispatchers.io) {
            multiUniversityRepository.toggleAnnouncementSaved(notice.announcementId, notice.isSaved)
        }
    }

    fun addPersonalAcademicItem(
        itemType: String,
        subjectName: String,
        title: String,
        dayOrTime: String,
        notes: String
    ) {
        if (title.isBlank()) return
        val uniId = uiState.value.activeUniversityId
        if (uniId.isBlank()) return
        viewModelScope.launch(dispatchers.io) {
            multiUniversityRepository.addAcademicItem(
                AcademicItemEntity(
                    itemId = UUID.randomUUID().toString(),
                    universityId = uniId,
                    itemType = itemType,
                    subjectCode = "CUSTOM",
                    subjectName = subjectName.ifBlank { "Personal Study" }.trim(),
                    title = title.trim(),
                    dayOfWeek = dayOrTime.trim(),
                    startTime = dayOrTime.trim(),
                    dueAtMillis = System.currentTimeMillis() + 86_400_000L,
                    notes = notes.trim()
                )
            )
        }
    }

    fun toggleAcademicCompleted(item: AcademicItemEntity) {
        viewModelScope.launch(dispatchers.io) {
            multiUniversityRepository.toggleAcademicItemCompleted(item.itemId, item.isCompleted)
        }
    }

    fun scheduleAcademicReminder(item: AcademicItemEntity) {
        ReminderWorker.schedule(
            context = context,
            title = "Study Reminder: ${item.subjectName}",
            body = item.title,
            delayMillis = 60_000L
        )
    }

    fun deleteAcademicItem(itemId: String) {
        viewModelScope.launch(dispatchers.io) {
            multiUniversityRepository.deleteAcademicItem(itemId)
        }
    }
}
