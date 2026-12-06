package com.android.demo.campusstart.ui.feature.services

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.android.demo.campusstart.core.common.AppResult
import com.android.demo.campusstart.core.common.DispatcherProvider
import com.android.demo.campusstart.core.datastore.UserPreferences
import com.android.demo.campusstart.core.datastore.UserPreferencesManager
import com.android.demo.campusstart.core.network.ConnectivityObserver
import com.android.demo.campusstart.data.local.entity.FaqCacheEntity
import com.android.demo.campusstart.data.local.entity.SupportTicketCacheEntity
import com.android.demo.campusstart.data.local.entity.UniversityEntity
import com.android.demo.campusstart.data.repository.AuthRepository
import com.android.demo.campusstart.data.repository.AuthSession
import com.android.demo.campusstart.data.repository.CampusClub
import com.android.demo.campusstart.data.repository.CareerItem
import com.android.demo.campusstart.data.repository.FeedbackEntry
import com.android.demo.campusstart.data.repository.FoodOutlet
import com.android.demo.campusstart.data.repository.LostFoundReport
import com.android.demo.campusstart.data.repository.MarketplaceListing
import com.android.demo.campusstart.data.repository.MultiUniversityRepository
import com.android.demo.campusstart.data.repository.StudentServicesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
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

data class StudentServicesUiState(
    val isLoading: Boolean = true,
    val isOnline: Boolean = true,
    val university: UniversityEntity? = null,
    val session: AuthSession? = null,
    val faqs: List<FaqCacheEntity> = emptyList(),
    val tickets: List<SupportTicketCacheEntity> = emptyList(),
    val marketplace: List<MarketplaceListing> = emptyList(),
    val lostFound: List<LostFoundReport> = emptyList(),
    val clubs: List<CampusClub> = emptyList(),
    val foodOutlets: List<FoodOutlet> = emptyList(),
    val careers: List<CareerItem> = emptyList(),
    val feedbackList: List<FeedbackEntry> = emptyList()
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class StudentServicesViewModel @Inject constructor(
    preferencesManager: UserPreferencesManager,
    private val multiUniversityRepository: MultiUniversityRepository,
    private val servicesRepository: StudentServicesRepository,
    private val authRepository: AuthRepository,
    connectivityObserver: ConnectivityObserver,
    private val dispatchers: DispatcherProvider
) : ViewModel() {

    private val _toastMessage = MutableSharedFlow<String>()
    val toastMessage: SharedFlow<String> = _toastMessage.asSharedFlow()

    private val activeUniId = preferencesManager.preferences
        .map { it.activeUniversityId }
        .distinctUntilChanged()

    private val uniFlow = activeUniId.flatMapLatest { multiUniversityRepository.observeUniversity(it) }
    private val faqsFlow = activeUniId.flatMapLatest { multiUniversityRepository.observeFaqs(it) }
    private val ticketsFlow = activeUniId.flatMapLatest { multiUniversityRepository.observeSupportTickets(it) }
    private val marketFlow = activeUniId.flatMapLatest { servicesRepository.observeMarketplace(it) }
    private val lfFlow = activeUniId.flatMapLatest { servicesRepository.observeLostFound(it) }
    private val clubsFlow = activeUniId.flatMapLatest { servicesRepository.observeClubs(it) }
    private val foodFlow = activeUniId.flatMapLatest { servicesRepository.observeFoodOutlets(it) }
    private val careerFlow = activeUniId.flatMapLatest { servicesRepository.observeCareers(it) }
    private val feedbackFlow = activeUniId.flatMapLatest { servicesRepository.observeFeedback(it) }

    val uiState: StateFlow<StudentServicesUiState> = combine(
        connectivityObserver.isOnline,
        uniFlow,
        authRepository.authSession,
        faqsFlow,
        ticketsFlow,
        marketFlow,
        lfFlow,
        clubsFlow,
        foodFlow,
        careerFlow,
        feedbackFlow
    ) { arr ->
        val isOnline = arr[0] as Boolean
        val uni = arr[1] as UniversityEntity?
        val session = arr[2] as AuthSession
        @Suppress("UNCHECKED_CAST")
        val faqs = arr[3] as List<FaqCacheEntity>
        @Suppress("UNCHECKED_CAST")
        val tickets = arr[4] as List<SupportTicketCacheEntity>
        @Suppress("UNCHECKED_CAST")
        val market = arr[5] as List<MarketplaceListing>
        @Suppress("UNCHECKED_CAST")
        val lf = arr[6] as List<LostFoundReport>
        @Suppress("UNCHECKED_CAST")
        val clubs = arr[7] as List<CampusClub>
        @Suppress("UNCHECKED_CAST")
        val food = arr[8] as List<FoodOutlet>
        @Suppress("UNCHECKED_CAST")
        val careers = arr[9] as List<CareerItem>
        @Suppress("UNCHECKED_CAST")
        val feedback = arr[10] as List<FeedbackEntry>

        StudentServicesUiState(
            isLoading = false,
            isOnline = isOnline,
            university = uni,
            session = session,
            faqs = faqs,
            tickets = tickets,
            marketplace = market,
            lostFound = lf,
            clubs = clubs,
            foodOutlets = food,
            careers = careers,
            feedbackList = feedback
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = StudentServicesUiState(isLoading = true)
    )

    fun submitSupportTicket(title: String, description: String, category: String) {
        if (title.isBlank() || description.isBlank()) {
            viewModelScope.launch { _toastMessage.emit("Please fill in ticket title and description.") }
            return
        }
        val state = uiState.value
        val uniId = state.university?.universityId ?: UserPreferences.DEFAULT_DEMO_UNIVERSITY_ID
        val uid = state.session?.uid ?: "demo-user"

        viewModelScope.launch(dispatchers.io) {
            when (val res = multiUniversityRepository.submitSupportTicket(
                universityId = uniId,
                uid = uid,
                title = title,
                description = description,
                category = category,
                isOnline = state.isOnline
            )) {
                is AppResult.Success -> _toastMessage.emit("Ticket saved (${res.data.status})")
                is AppResult.Error -> _toastMessage.emit(res.message)
                AppResult.Loading -> Unit
            }
        }
    }

    fun submitFeedback(category: String, comment: String, rating: Int) {
        if (comment.isBlank()) {
            viewModelScope.launch { _toastMessage.emit("Please enter feedback details.") }
            return
        }
        val state = uiState.value
        val uniId = state.university?.universityId ?: UserPreferences.DEFAULT_DEMO_UNIVERSITY_ID
        val uid = state.session?.uid ?: "demo-user"
        viewModelScope.launch(dispatchers.io) {
            servicesRepository.submitFeedback(uniId, uid, category, comment, rating)
            _toastMessage.emit("Feedback recorded")
        }
    }

    fun createMarketplaceListing(
        title: String,
        description: String,
        category: String,
        condition: String,
        priceDisplay: String,
        contactNote: String
    ) {
        if (title.isBlank() || priceDisplay.isBlank()) return
        val state = uiState.value
        val uniId = state.university?.universityId ?: UserPreferences.DEFAULT_DEMO_UNIVERSITY_ID
        val uid = state.session?.uid ?: "demo-user"
        val alias = state.session?.displayName ?: "Student"
        viewModelScope.launch(dispatchers.io) {
            servicesRepository.createMarketplaceListing(
                universityId = uniId,
                sellerUid = uid,
                sellerAlias = alias,
                title = title,
                description = description,
                category = category,
                condition = condition,
                priceDisplay = priceDisplay,
                contactNote = contactNote.ifBlank { "Meet at Campus Student Desk" }
            )
            _toastMessage.emit("Listing posted")
        }
    }

    fun reportMarketplaceListing(listingId: String) {
        servicesRepository.reportMarketplaceListing(listingId)
        viewModelScope.launch { _toastMessage.emit("Listing flagged for moderator review") }
    }

    fun moderateListing(listingId: String, status: String) {
        servicesRepository.moderateMarketplaceListing(listingId, status)
        viewModelScope.launch { _toastMessage.emit("Listing status updated to $status") }
    }

    fun createLostFoundReport(
        reportType: String,
        title: String,
        category: String,
        locationText: String,
        dateText: String,
        description: String
    ) {
        if (title.isBlank() || locationText.isBlank()) return
        val state = uiState.value
        val uniId = state.university?.universityId ?: UserPreferences.DEFAULT_DEMO_UNIVERSITY_ID
        val uid = state.session?.uid ?: "demo-user"
        viewModelScope.launch(dispatchers.io) {
            servicesRepository.createLostFoundReport(
                universityId = uniId,
                reporterUid = uid,
                reportType = reportType,
                title = title,
                category = category,
                locationText = locationText,
                dateText = dateText.ifBlank { "Today" },
                description = description
            )
            _toastMessage.emit("Report submitted")
        }
    }

    fun toggleLostFoundStatus(reportId: String) {
        servicesRepository.toggleLostFoundStatus(reportId)
    }

    fun requestClubJoin(clubId: String) {
        servicesRepository.requestClubMembership(clubId)
        viewModelScope.launch { _toastMessage.emit("Club membership request recorded") }
    }

    fun publishOfficialAnnouncement(title: String, body: String, category: String) {
        if (title.isBlank() || body.isBlank()) return
        val state = uiState.value
        val uniId = state.university?.universityId ?: UserPreferences.DEFAULT_DEMO_UNIVERSITY_ID
        val author = state.session?.displayName ?: "University Admin"
        viewModelScope.launch(dispatchers.io) {
            servicesRepository.adminPublishAnnouncement(uniId, title, body, category, author)
            _toastMessage.emit("Announcement published")
        }
    }

    fun createOfficialEvent(title: String, description: String, category: String, venue: String, organizer: String) {
        if (title.isBlank() || venue.isBlank()) return
        val uniId = uiState.value.university?.universityId ?: UserPreferences.DEFAULT_DEMO_UNIVERSITY_ID
        viewModelScope.launch(dispatchers.io) {
            servicesRepository.adminCreateEvent(uniId, title, description, category, venue, organizer)
            _toastMessage.emit("Event created")
        }
    }

    fun addOfficialLocation(name: String, category: String, description: String, hours: String, lat: Double, lng: Double) {
        if (name.isBlank()) return
        val uniId = uiState.value.university?.universityId ?: UserPreferences.DEFAULT_DEMO_UNIVERSITY_ID
        viewModelScope.launch(dispatchers.io) {
            servicesRepository.adminAddLocation(uniId, name, category, description, hours, lat, lng)
            _toastMessage.emit("Campus location added")
        }
    }

    fun addVerifiedFaq(category: String, question: String, answer: String) {
        if (question.isBlank() || answer.isBlank()) return
        val uniId = uiState.value.university?.universityId ?: UserPreferences.DEFAULT_DEMO_UNIVERSITY_ID
        viewModelScope.launch(dispatchers.io) {
            servicesRepository.adminAddFaq(uniId, category, question, answer)
            _toastMessage.emit("FAQ added to university cache")
        }
    }

    fun updateUniversityProfile(description: String, supportEmail: String, emergencyPhone: String) {
        val uniId = uiState.value.university?.universityId ?: UserPreferences.DEFAULT_DEMO_UNIVERSITY_ID
        viewModelScope.launch(dispatchers.io) {
            multiUniversityRepository.adminUpdateUniversityProfile(uniId, description, supportEmail, emergencyPhone)
            _toastMessage.emit("University profile updated")
        }
    }

    fun updateSupportTicket(ticket: SupportTicketCacheEntity, status: String, response: String) {
        viewModelScope.launch(dispatchers.io) {
            multiUniversityRepository.adminUpdateSupportTicket(ticket, status, response)
            _toastMessage.emit("Ticket updated to $status")
        }
    }
}
