package com.android.demo.campusstart.ui.feature.ai

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.android.demo.campusstart.core.common.DispatcherProvider
import com.android.demo.campusstart.core.datastore.UserPreferences
import com.android.demo.campusstart.core.datastore.UserPreferencesManager
import com.android.demo.campusstart.core.network.ConnectivityObserver
import com.android.demo.campusstart.data.local.entity.ChatMessageEntity
import com.android.demo.campusstart.data.local.entity.UniversityEntity
import com.android.demo.campusstart.data.repository.AiAssistantRepository
import com.android.demo.campusstart.data.repository.MultiUniversityRepository
import dagger.hilt.android.lifecycle.HiltViewModel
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

data class AiAssistantUiState(
    val isLoading: Boolean = true,
    val isGenerating: Boolean = false,
    val isOnline: Boolean = true,
    val activeUniversity: UniversityEntity? = null,
    val languageCode: String = "en",
    val sessionId: String = DEFAULT_SESSION_ID,
    val messages: List<ChatMessageEntity> = emptyList(),
    val allUniversityHistory: List<ChatMessageEntity> = emptyList(),
    val lastQuestion: String = "",
    val errorMessage: String? = null
) {
    companion object {
        const val DEFAULT_SESSION_ID = "default_session"
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class AiAssistantViewModel @Inject constructor(
    private val aiRepository: AiAssistantRepository,
    private val multiUniversityRepository: MultiUniversityRepository,
    private val preferencesManager: UserPreferencesManager,
    connectivityObserver: ConnectivityObserver,
    private val dispatchers: DispatcherProvider
) : ViewModel() {

    private val _sessionId = MutableStateFlow(AiAssistantUiState.DEFAULT_SESSION_ID)
    private val _isGenerating = MutableStateFlow(false)
    private val _lastQuestion = MutableStateFlow("")
    private val _errorMessage = MutableStateFlow<String?>(null)

    private val prefsFlow = preferencesManager.preferences.distinctUntilChanged()

    private val activeUniFlow = prefsFlow.flatMapLatest { prefs ->
        multiUniversityRepository.observeUniversity(prefs.activeUniversityId)
    }

    private val messagesFlow = combine(prefsFlow, _sessionId) { prefs, sessionId ->
        prefs.activeUniversityId to sessionId
    }.flatMapLatest { (uniId, sessionId) ->
        aiRepository.observeMessages(uniId, sessionId)
    }

    private val historyFlow = prefsFlow.flatMapLatest { prefs ->
        aiRepository.observeAllUniversityChats(prefs.activeUniversityId)
    }

    val uiState: StateFlow<AiAssistantUiState> = combine(
        prefsFlow,
        connectivityObserver.isOnline,
        activeUniFlow,
        _sessionId,
        messagesFlow,
        historyFlow,
        _isGenerating,
        _lastQuestion,
        _errorMessage
    ) { arr ->
        val prefs = arr[0] as UserPreferences
        val isOnline = arr[1] as Boolean
        val uni = arr[2] as UniversityEntity?
        val sessionId = arr[3] as String
        @Suppress("UNCHECKED_CAST")
        val messages = arr[4] as List<ChatMessageEntity>
        @Suppress("UNCHECKED_CAST")
        val history = arr[5] as List<ChatMessageEntity>
        val generating = arr[6] as Boolean
        val lastQ = arr[7] as String
        val err = arr[8] as String?

        AiAssistantUiState(
            isLoading = false,
            isGenerating = generating,
            isOnline = isOnline,
            activeUniversity = uni,
            languageCode = prefs.languageCode,
            sessionId = sessionId,
            messages = messages,
            allUniversityHistory = history,
            lastQuestion = lastQ,
            errorMessage = err
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = AiAssistantUiState(isLoading = true)
    )

    fun setLanguage(code: String) {
        viewModelScope.launch(dispatchers.io) {
            preferencesManager.setLanguageCode(code)
        }
    }

    fun sendQuestion(question: String) {
        val trimmed = question.trim()
        if (trimmed.isEmpty() || _isGenerating.value) return
        val current = uiState.value
        val uniId = current.activeUniversity?.universityId ?: UserPreferences.DEFAULT_DEMO_UNIVERSITY_ID

        _lastQuestion.value = trimmed
        _errorMessage.value = null
        _isGenerating.value = true

        viewModelScope.launch(dispatchers.io) {
            val result = aiRepository.sendQuestion(
                universityId = uniId,
                sessionId = current.sessionId,
                question = trimmed,
                languageCode = current.languageCode,
                isOnline = current.isOnline
            )
            result.onFailure {
                _errorMessage.value = it.localizedMessage ?: "Unable to answer right now."
            }
            _isGenerating.value = false
        }
    }

    fun retryLastQuestion() {
        val q = _lastQuestion.value
        if (q.isNotBlank()) sendQuestion(q)
    }

    fun clearConversation() {
        val current = uiState.value
        val uniId = current.activeUniversity?.universityId ?: return
        viewModelScope.launch(dispatchers.io) {
            aiRepository.clearSession(uniId, current.sessionId)
        }
    }

    fun submitFeedback(messageId: String, feedback: String) {
        viewModelScope.launch(dispatchers.io) {
            aiRepository.submitFeedback(messageId, feedback)
        }
    }
}
