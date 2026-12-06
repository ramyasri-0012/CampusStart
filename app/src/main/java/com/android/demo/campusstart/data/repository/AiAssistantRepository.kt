package com.android.demo.campusstart.data.repository

import com.android.demo.campusstart.core.di.FirebaseClientProvider
import com.android.demo.campusstart.data.local.dao.MultiCampusDao
import com.android.demo.campusstart.data.local.entity.CampusLocationEntity
import com.android.demo.campusstart.data.local.entity.ChatMessageEntity
import com.android.demo.campusstart.data.local.entity.EventEntity
import com.android.demo.campusstart.data.local.entity.FaqCacheEntity
import com.android.demo.campusstart.data.local.entity.UniversityEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.tasks.await
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

data class AiSourceCitation(
    val title: String,
    val category: String,
    val verifiedOfficial: Boolean
)

object LocalCampusKnowledgeMatcher {
    private val STOP_WORDS = setOf(
        "the", "and", "for", "are", "was", "were", "what", "where", "when", "how",
        "can", "with", "this", "that", "from", "into", "about", "find", "does", "have",
        "campus", "university"
    )

    fun buildGroundedResponse(
        universityId: String,
        university: UniversityEntity?,
        faqs: List<FaqCacheEntity>,
        locations: List<CampusLocationEntity>,
        events: List<EventEntity>,
        question: String,
        languageCode: String,
        isOffline: Boolean,
        remoteError: String?
    ): ChatMessageEntity {
        val tokens = question.lowercase()
            .replace(Regex("[^a-z0-9\\s]"), " ")
            .split(Regex("\\s+"))
            .filter { it.length >= 3 && it !in STOP_WORDS }

        val bestFaq = faqs.maxByOrNull { faq ->
            val hay = "${faq.question} ${faq.answer} ${faq.category}".lowercase()
            tokens.count { hay.contains(it) }
        }?.takeIf { faq ->
            val hay = "${faq.question} ${faq.answer} ${faq.category}".lowercase()
            tokens.any { hay.contains(it) }
        }

        val matchingLocations = locations.filter { loc ->
            val hay = "${loc.name} ${loc.category} ${loc.description} ${loc.facilitiesCsv}".lowercase()
            tokens.any { hay.contains(it) }
        }.take(2)

        val matchingEvents = events.filter { evt ->
            val hay = "${evt.title} ${evt.category} ${evt.description} ${evt.venue}".lowercase()
            tokens.any { hay.contains(it) } || question.lowercase().contains("event")
        }.take(2)

        val sources = mutableListOf<String>()
        val body = buildString {
            val modeHeader = when {
                isOffline -> when (languageCode) {
                    "te" -> "[ఆఫ్‌లైన్ మోడ్ - కాష్ చేసిన క్యాంపస్ సమాచారం] లైవ్ AI కోసం ఇంటర్నెట్ అవసరం.\n\n"
                    "hi" -> "[ऑफ़लाइन मोड - कैश्ड कैंपस जानकारी] लाइव AI के लिए इंटरनेट आवश्यक है।\n\n"
                    else -> "[Offline Fallback — Cached University Knowledge] Live Gemini AI requires an internet connection.\n\n"
                }
                remoteError != null -> "[Local Grounded Fallback — Cloud AI unavailable: $remoteError]\n\n"
                else -> when (languageCode) {
                    "te" -> "[స్థానికంగా ధృవీకరించిన క్యాంపస్ సమాచారం (${university?.shortName ?: universityId})]\n\n"
                    "hi" -> "[स्थानीय सत्यापित कैंपस जानकारी (${university?.shortName ?: universityId})]\n\n"
                    else -> "[Verified Local Campus Cache — ${university?.name ?: universityId}]\n" +
                        "Sign in with Firebase Cloud Functions deployed to enable live multilingual Gemini generation.\n\n"
                }
            }
            append(modeHeader)

            if (bestFaq != null) {
                append("Verified University Info:\n${bestFaq.answer}\n")
                sources.add(bestFaq.sourceTitle.ifBlank { bestFaq.question })
            }

            if (matchingLocations.isNotEmpty()) {
                if (bestFaq != null) append("\n")
                append("Campus Facilities Found:\n")
                matchingLocations.forEach { loc ->
                    append("• ${loc.name} (${loc.buildingCode}): ${loc.description}")
                    if (loc.openingHours.isNotBlank()) append(" | Hours: ${loc.openingHours}")
                    append("\n")
                    sources.add("Campus Explorer • ${loc.name}")
                }
            }

            if (matchingEvents.isNotEmpty()) {
                append("\nUpcoming Campus Events:\n")
                matchingEvents.forEach { evt ->
                    append("• ${evt.title} at ${evt.venue} (${evt.organizer})\n")
                    sources.add("Events • ${evt.title}")
                }
            }

            if (bestFaq == null && matchingLocations.isEmpty() && matchingEvents.isEmpty()) {
                val unavailable = when (languageCode) {
                    "te" -> "ఈ ప్రశ్నకు ధృవీకరించబడిన విశ్వవిద్యాలయ సమాచారం స్థానిక కాష్‌లో అందుబాటులో లేదు. దయచేసి స్టూడెంట్ సపోర్ట్ డెస్క్‌ను సంప్రదించండి."
                    "hi" -> "इस प्रश्न के लिए सत्यापित विश्वविद्यालय जानकारी स्थानीय कैश में उपलब्ध नहीं है। कृपया छात्र सहायता केंद्र से संपर्क करें।"
                    else -> "Verified official information for this specific question is not available in the cached university knowledge base. Please check the Student Support Center or contact ${university?.supportEmail ?: "university support"}."
                }
                append(unavailable)
            }
        }

        return ChatMessageEntity(
            messageId = UUID.randomUUID().toString(),
            sessionId = "",
            universityId = universityId,
            sender = "ASSISTANT",
            content = body.trim(),
            language = languageCode,
            sourcesCsv = sources.distinct().joinToString(" | "),
            isVerifiedGrounded = sources.isNotEmpty(),
            createdAtMillis = System.currentTimeMillis()
        )
    }
}

@Singleton
class AiAssistantRepository @Inject constructor(
    private val multiCampusDao: MultiCampusDao,
    private val firebaseProvider: FirebaseClientProvider
) {
    fun observeMessages(universityId: String, sessionId: String): Flow<List<ChatMessageEntity>> =
        multiCampusDao.observeChatMessages(universityId, sessionId)

    fun observeAllUniversityChats(universityId: String): Flow<List<ChatMessageEntity>> =
        multiCampusDao.observeAllUniversityChats(universityId)

    suspend fun clearSession(universityId: String, sessionId: String) {
        multiCampusDao.clearChatSession(universityId, sessionId)
    }

    suspend fun submitFeedback(messageId: String, feedback: String) {
        multiCampusDao.updateChatFeedback(messageId, feedback)
    }

    /**
     * Sends a student query to the secure server-side Gemini Cloud Function when online and
     * Firebase-authenticated; otherwise provides retrieval-grounded local cached FAQ & campus
     * facility answers without claiming live AI generation.
     */
    suspend fun sendQuestion(
        universityId: String,
        sessionId: String,
        question: String,
        languageCode: String,
        isOnline: Boolean
    ): Result<Unit> {
        val trimmed = question.trim()
        if (trimmed.isEmpty()) return Result.failure(IllegalArgumentException("Question cannot be empty"))

        val userMsg = ChatMessageEntity(
            messageId = UUID.randomUUID().toString(),
            sessionId = sessionId,
            universityId = universityId,
            sender = "USER",
            content = trimmed,
            language = languageCode,
            createdAtMillis = System.currentTimeMillis()
        )
        multiCampusDao.insertChatMessage(userMsg)

        val functions = firebaseProvider.functions
        val authUser = firebaseProvider.auth?.currentUser

        if (isOnline && functions != null && authUser != null) {
            return try {
                val history = multiCampusDao.observeChatMessages(universityId, sessionId).first()
                    .takeLast(8)
                    .map { mapOf("sender" to it.sender, "content" to it.content) }

                val result = functions.getHttpsCallable("askCampusAssistant")
                    .call(
                        mapOf(
                            "universityId" to universityId,
                            "question" to trimmed,
                            "language" to languageCode,
                            "history" to history
                        )
                    )
                    .await()

                @Suppress("UNCHECKED_CAST")
                val data = result.getData() as? Map<String, Any?> ?: emptyMap()
                val answer = (data["answer"] as? String).orEmpty()
                val verified = data["isVerifiedGrounded"] as? Boolean ?: false

                @Suppress("UNCHECKED_CAST")
                val rawSources = data["sources"] as? List<Map<String, Any?>> ?: emptyList()
                val sourcesCsv = rawSources.mapNotNull { it["title"] as? String }.distinct().joinToString(" | ")

                multiCampusDao.insertChatMessage(
                    ChatMessageEntity(
                        messageId = UUID.randomUUID().toString(),
                        sessionId = sessionId,
                        universityId = universityId,
                        sender = "ASSISTANT",
                        content = answer.ifBlank {
                            "Official information for this question is currently unavailable."
                        },
                        language = languageCode,
                        sourcesCsv = sourcesCsv,
                        isVerifiedGrounded = verified,
                        createdAtMillis = System.currentTimeMillis()
                    )
                )
                Result.success(Unit)
            } catch (t: Throwable) {
                val fallback = buildGroundedLocalFallback(
                    universityId = universityId,
                    question = trimmed,
                    languageCode = languageCode,
                    isOffline = !isOnline,
                    remoteError = t.localizedMessage
                )
                multiCampusDao.insertChatMessage(fallback.copy(sessionId = sessionId))
                Result.success(Unit)
            }
        } else {
            val fallback = buildGroundedLocalFallback(
                universityId = universityId,
                question = trimmed,
                languageCode = languageCode,
                isOffline = !isOnline,
                remoteError = null
            )
            multiCampusDao.insertChatMessage(fallback.copy(sessionId = sessionId))
            return Result.success(Unit)
        }
    }

    private suspend fun buildGroundedLocalFallback(
        universityId: String,
        question: String,
        languageCode: String,
        isOffline: Boolean,
        remoteError: String?
    ): ChatMessageEntity {
        return LocalCampusKnowledgeMatcher.buildGroundedResponse(
            universityId = universityId,
            university = multiCampusDao.observeUniversity(universityId).first(),
            faqs = multiCampusDao.observeFaqs(universityId).first(),
            locations = multiCampusDao.observeLocations(universityId).first(),
            events = multiCampusDao.observeEvents(universityId).first(),
            question = question,
            languageCode = languageCode,
            isOffline = isOffline,
            remoteError = remoteError
        )
    }
}
