package com.android.demo.campusstart.data.repository

import android.content.Context
import androidx.room.withTransaction
import com.android.demo.campusstart.core.common.AppResult
import com.android.demo.campusstart.core.datastore.UserPreferencesManager
import com.android.demo.campusstart.core.di.FirebaseClientProvider
import com.android.demo.campusstart.core.notifications.CampusMessagingService
import com.android.demo.campusstart.data.local.CampusDatabase
import com.android.demo.campusstart.data.local.CampusDao
import com.android.demo.campusstart.data.local.CampusTask
import com.android.demo.campusstart.data.local.dao.MultiCampusDao
import com.android.demo.campusstart.data.local.entity.AcademicItemEntity
import com.android.demo.campusstart.data.local.entity.AnnouncementEntity
import com.android.demo.campusstart.data.local.entity.CampusLocationEntity
import com.android.demo.campusstart.data.local.entity.ChatMessageEntity
import com.android.demo.campusstart.data.local.entity.DepartmentEntity
import com.android.demo.campusstart.data.local.entity.EventEntity
import com.android.demo.campusstart.data.local.entity.FaqCacheEntity
import com.android.demo.campusstart.data.local.entity.SavedResourceEntity
import com.android.demo.campusstart.data.local.entity.SupportTicketCacheEntity
import com.android.demo.campusstart.data.local.entity.UniversityEntity
import com.android.demo.campusstart.data.seed.DemoUniversitySeed
import com.android.demo.campusstart.data.seed.LpuDemoSeed
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.tasks.await
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MultiUniversityRepository @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val database: CampusDatabase,
    private val multiCampusDao: MultiCampusDao,
    private val campusDao: CampusDao,
    private val preferencesManager: UserPreferencesManager,
    private val firebaseProvider: FirebaseClientProvider
) {
    val universities: Flow<List<UniversityEntity>> = multiCampusDao.observeUniversities()

    fun observeUniversity(universityId: String): Flow<UniversityEntity?> =
        multiCampusDao.observeUniversity(universityId)

    fun observeDepartments(universityId: String): Flow<List<DepartmentEntity>> =
        multiCampusDao.observeDepartments(universityId)

    fun observeLocations(universityId: String): Flow<List<CampusLocationEntity>> =
        multiCampusDao.observeLocations(universityId)

    fun observeFavoriteLocations(universityId: String): Flow<List<CampusLocationEntity>> =
        multiCampusDao.observeFavoriteLocations(universityId)

    fun observeRecentLocations(universityId: String): Flow<List<CampusLocationEntity>> =
        multiCampusDao.observeRecentLocations(universityId)

    fun observeEvents(universityId: String): Flow<List<EventEntity>> =
        multiCampusDao.observeEvents(universityId)

    fun observeBookmarkedEvents(universityId: String): Flow<List<EventEntity>> =
        multiCampusDao.observeBookmarkedEvents(universityId)

    fun observeAnnouncements(universityId: String): Flow<List<AnnouncementEntity>> =
        multiCampusDao.observeAnnouncements(universityId)

    fun observeAcademicItems(universityId: String): Flow<List<AcademicItemEntity>> =
        multiCampusDao.observeAcademicItems(universityId)

    fun observeFaqs(universityId: String): Flow<List<FaqCacheEntity>> =
        multiCampusDao.observeFaqs(universityId)

    fun observeSupportTickets(universityId: String): Flow<List<SupportTicketCacheEntity>> =
        multiCampusDao.observeSupportTickets(universityId)

    fun observeSavedResources(universityId: String): Flow<List<SavedResourceEntity>> =
        multiCampusDao.observeSavedResources(universityId)

    fun observeChatMessages(universityId: String, sessionId: String): Flow<List<ChatMessageEntity>> =
        multiCampusDao.observeChatMessages(universityId, sessionId)

    fun observeAllChats(universityId: String): Flow<List<ChatMessageEntity>> =
        multiCampusDao.observeAllUniversityChats(universityId)

    suspend fun ensureDemoDataSeeded() = database.withTransaction {
        if (multiCampusDao.getUniversityCount() == 0) {
            multiCampusDao.upsertUniversities(DemoUniversitySeed.universities())
            multiCampusDao.upsertDepartments(DemoUniversitySeed.departments())
            multiCampusDao.upsertLocations(DemoUniversitySeed.locations())
            multiCampusDao.upsertEvents(DemoUniversitySeed.events())
            multiCampusDao.upsertAnnouncements(DemoUniversitySeed.announcements())
            multiCampusDao.upsertFaqs(DemoUniversitySeed.faqs())
            multiCampusDao.upsertAcademicItems(
                DemoUniversitySeed.academicItems(DemoUniversitySeed.AURORA_ID) +
                    DemoUniversitySeed.academicItems(DemoUniversitySeed.VERITAS_ID)
            )
            campusDao.insertTasks(DemoUniversitySeed.onboardingTasks(DemoUniversitySeed.AURORA_ID))
            campusDao.insertTasks(DemoUniversitySeed.onboardingTasks(DemoUniversitySeed.VERITAS_ID))
        }

        if (observeUniversity(LpuDemoSeed.ID).first() == null) {
            val now = System.currentTimeMillis()
            multiCampusDao.upsertUniversities(listOf(LpuDemoSeed.university(now)))
            multiCampusDao.upsertDepartments(LpuDemoSeed.departments())
            multiCampusDao.upsertLocations(LpuDemoSeed.locations())
            multiCampusDao.upsertEvents(LpuDemoSeed.events(now))
            multiCampusDao.upsertAnnouncements(LpuDemoSeed.announcements(now))
            multiCampusDao.upsertFaqs(LpuDemoSeed.faqs(now))
            multiCampusDao.upsertAcademicItems(LpuDemoSeed.academicItems(now))
            if (campusDao.getTaskCountForUniversity(LpuDemoSeed.ID) == 0) {
                campusDao.insertTasks(LpuDemoSeed.onboardingTasks(now))
            }
        }
    }

    suspend fun switchUniversity(newUniversityId: String) {
        val prefs = preferencesManager.preferences.first()
        val prevUniId = prefs.activeUniversityId
        preferencesManager.setActiveUniversityId(newUniversityId)

        val currentProfile = campusDao.getStudentProfile().first()
        if (currentProfile != null && currentProfile.universityId != newUniversityId) {
            campusDao.saveStudentProfile(
                currentProfile.copy(
                    universityId = newUniversityId,
                    updatedAtMillis = System.currentTimeMillis()
                )
            )
        }

        if (campusDao.getTaskCountForUniversity(newUniversityId) == 0) {
            campusDao.insertTasks(DemoUniversitySeed.onboardingTasks(newUniversityId))
        }

        CampusMessagingService.updateUniversitySubscriptions(
            context = context,
            previousUniversityId = prevUniId,
            newUniversityId = newUniversityId,
            enabled = prefs.notificationsEnabled
        )
    }

    suspend fun toggleLocationFavorite(locationId: String, currentlyFavorite: Boolean) {
        multiCampusDao.setLocationFavorite(locationId, !currentlyFavorite)
    }

    suspend fun markLocationViewed(locationId: String) {
        multiCampusDao.markLocationViewed(locationId, System.currentTimeMillis())
    }

    suspend fun toggleEventBookmark(eventId: String, currentlyBookmarked: Boolean) {
        multiCampusDao.setEventBookmarked(eventId, !currentlyBookmarked)
    }

    suspend fun markEventReminderScheduled(eventId: String) {
        multiCampusDao.setEventReminderScheduled(eventId, true)
    }

    suspend fun toggleAnnouncementSaved(announcementId: String, currentlySaved: Boolean) {
        multiCampusDao.setAnnouncementSaved(announcementId, !currentlySaved)
    }

    suspend fun addAcademicItem(item: AcademicItemEntity) {
        multiCampusDao.upsertAcademicItem(item)
    }

    suspend fun toggleAcademicItemCompleted(itemId: String, currentlyCompleted: Boolean) {
        multiCampusDao.setAcademicItemCompleted(itemId, !currentlyCompleted)
    }

    suspend fun deleteAcademicItem(itemId: String) {
        multiCampusDao.deleteAcademicItem(itemId)
    }

    suspend fun saveResource(universityId: String, title: String, category: String, url: String) {
        multiCampusDao.upsertSavedResource(
            SavedResourceEntity(
                resourceId = UUID.randomUUID().toString(),
                universityId = universityId,
                title = title,
                resourceType = "LINK",
                url = url,
                category = category,
                savedAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun deleteSavedResource(resourceId: String) {
        multiCampusDao.deleteSavedResource(resourceId)
    }

    suspend fun submitSupportTicket(
        universityId: String,
        uid: String,
        title: String,
        description: String,
        category: String,
        isOnline: Boolean
    ): AppResult<SupportTicketCacheEntity> {
        val now = System.currentTimeMillis()
        val ticketId = UUID.randomUUID().toString()
        val firestore = firebaseProvider.firestore
        val authUser = firebaseProvider.auth?.currentUser

        // Only claim remote delivery if Firestore confirms write; otherwise clearly mark local/pending
        return if (firestore != null && authUser != null && isOnline) {
            try {
                val payload = mapOf(
                    "ticketId" to ticketId,
                    "universityId" to universityId,
                    "studentUid" to authUser.uid,
                    "title" to title.trim(),
                    "description" to description.trim(),
                    "category" to category,
                    "status" to "SUBMITTED",
                    "latestResponse" to "",
                    "createdAt" to now,
                    "updatedAt" to now
                )
                firestore.collection("supportTickets").document(ticketId).set(payload).await()
                val entity = SupportTicketCacheEntity(
                    ticketId = ticketId,
                    universityId = universityId,
                    uid = authUser.uid,
                    title = title.trim(),
                    description = description.trim(),
                    category = category,
                    status = "SUBMITTED",
                    createdAtMillis = now,
                    updatedAtMillis = now,
                    syncStatus = "SYNCED"
                )
                multiCampusDao.upsertSupportTicket(entity)
                AppResult.Success(entity)
            } catch (t: Throwable) {
                AppResult.Error(t.localizedMessage ?: "Failed to deliver ticket to university helpdesk.", t)
            }
        } else {
            val entity = SupportTicketCacheEntity(
                ticketId = ticketId,
                universityId = universityId,
                uid = uid.ifBlank { "demo-user" },
                title = title.trim(),
                description = description.trim(),
                category = category,
                status = if (!isOnline) "QUEUED_OFFLINE" else "DEMO_RECORDED",
                latestResponse = if (!isOnline) {
                    "Saved offline — will not be marked delivered until synced online."
                } else {
                    "Recorded in local Demo Mode (connect Firebase to deliver to live helpdesk)."
                },
                createdAtMillis = now,
                updatedAtMillis = now,
                syncStatus = if (!isOnline) "PENDING_UPLOAD" else "DEMO_ONLY"
            )
            multiCampusDao.upsertSupportTicket(entity)
            AppResult.Success(entity)
        }
    }

    suspend fun syncUniversityCatalogFromFirestore(universityId: String): AppResult<Unit> {
        val firestore = firebaseProvider.firestore ?: return AppResult.Success(Unit)
        return try {
            val uniSnap = firestore.collection("universities").document(universityId).get().await()
            if (uniSnap.exists()) {
                val data = uniSnap.data.orEmpty()
                multiCampusDao.upsertUniversities(
                    listOf(
                        UniversityEntity(
                            universityId = universityId,
                            name = data["name"] as? String ?: universityId,
                            shortName = data["shortName"] as? String ?: universityId,
                            logoUrl = data["logoUrl"] as? String ?: "",
                            coverImageUrl = data["coverImageUrl"] as? String ?: "",
                            introVideoUrl = data["introVideoUrl"] as? String ?: "",
                            description = data["description"] as? String ?: "",
                            history = data["history"] as? String ?: "",
                            vision = data["vision"] as? String ?: "",
                            mission = data["mission"] as? String ?: "",
                            website = data["website"] as? String ?: "",
                            address = data["address"] as? String ?: "",
                            supportEmail = data["supportEmail"] as? String ?: "",
                            emergencyPhone = data["emergencyPhone"] as? String ?: "",
                            portalUrl = data["portalUrl"] as? String ?: "",
                            centerLat = (data["centerLat"] as? Number)?.toDouble() ?: 16.8123,
                            centerLng = (data["centerLng"] as? Number)?.toDouble() ?: 81.2634,
                            isDemo = data["isDemo"] as? Boolean ?: false,
                            updatedAtMillis = System.currentTimeMillis()
                        )
                    )
                )
            }

            // Pull university-scoped catalog collections into Room (preserving local favorite/bookmark flags)
            val deptSnap = firestore.collection("departments")
                .whereEqualTo("universityId", universityId).limit(50).get().await()
            if (!deptSnap.isEmpty) {
                multiCampusDao.upsertDepartments(deptSnap.documents.mapNotNull { doc ->
                    val d = doc.data ?: return@mapNotNull null
                    DepartmentEntity(
                        departmentId = doc.id,
                        universityId = universityId,
                        name = d["name"] as? String ?: return@mapNotNull null,
                        code = d["code"] as? String ?: "",
                        hodName = d["hodName"] as? String ?: "",
                        buildingName = d["buildingName"] as? String ?: "",
                        description = d["description"] as? String ?: "",
                        coursesCsv = (d["courses"] as? List<*>)?.joinToString(",") ?: (d["coursesCsv"] as? String ?: ""),
                        contactEmail = d["contactEmail"] as? String ?: "",
                        websiteUrl = d["websiteUrl"] as? String ?: ""
                    )
                })
            }

            val existingLocs = multiCampusDao.observeLocations(universityId).first().associateBy { it.locationId }
            val locSnap = firestore.collection("campusLocations")
                .whereEqualTo("universityId", universityId).limit(100).get().await()
            if (!locSnap.isEmpty) {
                multiCampusDao.upsertLocations(locSnap.documents.mapNotNull { doc ->
                    val d = doc.data ?: return@mapNotNull null
                    val prev = existingLocs[doc.id]
                    CampusLocationEntity(
                        locationId = doc.id,
                        universityId = universityId,
                        name = d["name"] as? String ?: return@mapNotNull null,
                        category = d["category"] as? String ?: "ADMIN",
                        description = d["description"] as? String ?: "",
                        buildingCode = d["buildingCode"] as? String ?: "",
                        floorInfo = d["floorInfo"] as? String ?: "",
                        openingHours = d["openingHours"] as? String ?: "",
                        facilitiesCsv = (d["facilities"] as? List<*>)?.joinToString(",") ?: "",
                        contactPhone = d["contactPhone"] as? String ?: "",
                        imageUrlsCsv = (d["imageUrls"] as? List<*>)?.joinToString(",") ?: "",
                        latitude = (d["latitude"] as? Number)?.toDouble() ?: 16.8123,
                        longitude = (d["longitude"] as? Number)?.toDouble() ?: 81.2634,
                        isFavorite = prev?.isFavorite ?: false,
                        lastViewedAtMillis = prev?.lastViewedAtMillis ?: 0L
                    )
                })
            }

            val existingEvents = multiCampusDao.observeEvents(universityId).first().associateBy { it.eventId }
            val evtSnap = firestore.collection("events")
                .whereEqualTo("universityId", universityId).limit(50).get().await()
            if (!evtSnap.isEmpty) {
                multiCampusDao.upsertEvents(evtSnap.documents.mapNotNull { doc ->
                    val d = doc.data ?: return@mapNotNull null
                    val prev = existingEvents[doc.id]
                    EventEntity(
                        eventId = doc.id,
                        universityId = universityId,
                        title = d["title"] as? String ?: return@mapNotNull null,
                        description = d["description"] as? String ?: "",
                        category = d["category"] as? String ?: "Seminars",
                        bannerUrl = d["bannerUrl"] as? String ?: "",
                        startTimeMillis = (d["startTime"] as? Number)?.toLong() ?: System.currentTimeMillis(),
                        endTimeMillis = (d["endTime"] as? Number)?.toLong() ?: System.currentTimeMillis(),
                        venue = d["venue"] as? String ?: "",
                        organizer = d["organizer"] as? String ?: "",
                        registrationUrl = d["registrationUrl"] as? String ?: "",
                        eligibility = d["eligibility"] as? String ?: "All Students",
                        contactInfo = d["contactInfo"] as? String ?: "",
                        isBookmarked = prev?.isBookmarked ?: false,
                        reminderScheduled = prev?.reminderScheduled ?: false
                    )
                })
            }

            val existingNotices = multiCampusDao.observeAnnouncements(universityId).first().associateBy { it.announcementId }
            val annSnap = firestore.collection("announcements")
                .whereEqualTo("universityId", universityId).limit(50).get().await()
            if (!annSnap.isEmpty) {
                multiCampusDao.upsertAnnouncements(annSnap.documents.mapNotNull { doc ->
                    val d = doc.data ?: return@mapNotNull null
                    val prev = existingNotices[doc.id]
                    AnnouncementEntity(
                        announcementId = doc.id,
                        universityId = universityId,
                        title = d["title"] as? String ?: return@mapNotNull null,
                        body = d["body"] as? String ?: "",
                        category = d["category"] as? String ?: "University announcements",
                        departmentId = d["departmentId"] as? String ?: "",
                        attachmentUrl = d["attachmentUrl"] as? String ?: "",
                        publishedBy = d["publishedBy"] as? String ?: "University Office",
                        publishedAtMillis = (d["publishedAt"] as? Number)?.toLong() ?: System.currentTimeMillis(),
                        isSaved = prev?.isSaved ?: false,
                        isOfficial = d["isOfficial"] as? Boolean ?: true
                    )
                })
            }

            val faqSnap = firestore.collection("faqs")
                .whereEqualTo("universityId", universityId).limit(50).get().await()
            if (!faqSnap.isEmpty) {
                multiCampusDao.upsertFaqs(faqSnap.documents.mapNotNull { doc ->
                    val d = doc.data ?: return@mapNotNull null
                    FaqCacheEntity(
                        faqId = doc.id,
                        universityId = universityId,
                        category = d["category"] as? String ?: "General",
                        question = d["question"] as? String ?: return@mapNotNull null,
                        answer = d["answer"] as? String ?: "",
                        sourceTitle = d["sourceRef"] as? String ?: "University FAQ",
                        language = d["language"] as? String ?: "en",
                        updatedAtMillis = System.currentTimeMillis()
                    )
                })
            }

            // Sync pending local tasks when signed in
            val user = firebaseProvider.auth?.currentUser
            if (user != null) {
                val pending = campusDao.getPendingSyncTasks()
                pending.forEach { task ->
                    val docId = task.remoteId ?: "task_${task.taskId}_${task.universityId}"
                    firestore.collection("students").document(user.uid)
                        .collection("onboardingProgress").document(docId)
                        .set(
                            mapOf(
                                "title" to task.title,
                                "universityId" to task.universityId,
                                "phase" to task.phase,
                                "isCompleted" to task.isCompleted,
                                "updatedAt" to task.updatedAtMillis
                            )
                        ).await()
                    campusDao.updateTaskSyncStatus(task.taskId, "SYNCED")
                }
            }

            preferencesManager.updateLastSyncMillis(System.currentTimeMillis())
            AppResult.Success(Unit)
        } catch (t: Throwable) {
            AppResult.Error(t.localizedMessage ?: "Sync failed", t)
        }
    }

    suspend fun adminUpdateUniversityProfile(
        universityId: String,
        description: String,
        supportEmail: String,
        emergencyPhone: String
    ) {
        val current = multiCampusDao.observeUniversity(universityId).first() ?: return
        val updated = current.copy(
            description = description.trim().ifBlank { current.description },
            supportEmail = supportEmail.trim().ifBlank { current.supportEmail },
            emergencyPhone = emergencyPhone.trim().ifBlank { current.emergencyPhone },
            updatedAtMillis = System.currentTimeMillis()
        )
        multiCampusDao.upsertUniversities(listOf(updated))
        firebaseProvider.firestore?.collection("universities")?.document(universityId)?.set(
            mapOf(
                "description" to updated.description,
                "supportEmail" to updated.supportEmail,
                "emergencyPhone" to updated.emergencyPhone,
                "updatedAt" to updated.updatedAtMillis
            ),
            com.google.firebase.firestore.SetOptions.merge()
        )
    }

    suspend fun adminUpdateSupportTicket(
        ticket: SupportTicketCacheEntity,
        newStatus: String,
        responseText: String
    ) {
        val updated = ticket.copy(
            status = newStatus,
            latestResponse = responseText.trim(),
            updatedAtMillis = System.currentTimeMillis()
        )
        multiCampusDao.upsertSupportTicket(updated)
        firebaseProvider.firestore?.collection("supportTickets")?.document(ticket.ticketId)?.set(
            mapOf(
                "status" to newStatus,
                "latestResponse" to updated.latestResponse,
                "updatedAt" to updated.updatedAtMillis
            ),
            com.google.firebase.firestore.SetOptions.merge()
        )
    }
}
