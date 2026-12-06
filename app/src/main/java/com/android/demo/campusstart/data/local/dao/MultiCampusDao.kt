package com.android.demo.campusstart.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.android.demo.campusstart.data.local.entity.AcademicItemEntity
import com.android.demo.campusstart.data.local.entity.AnnouncementEntity
import com.android.demo.campusstart.data.local.entity.CampusLocationEntity
import com.android.demo.campusstart.data.local.entity.ChatMessageEntity
import com.android.demo.campusstart.data.local.entity.DepartmentEntity
import com.android.demo.campusstart.data.local.entity.DownloadedMediaEntity
import com.android.demo.campusstart.data.local.entity.EventEntity
import com.android.demo.campusstart.data.local.entity.FaqCacheEntity
import com.android.demo.campusstart.data.local.entity.PersonalReminderEntity
import com.android.demo.campusstart.data.local.entity.SavedResourceEntity
import com.android.demo.campusstart.data.local.entity.SupportTicketCacheEntity
import com.android.demo.campusstart.data.local.entity.UniversityEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MultiCampusDao {

    // Universities
    @Query("SELECT * FROM universities ORDER BY isDemo DESC, name ASC")
    fun observeUniversities(): Flow<List<UniversityEntity>>

    @Query("SELECT * FROM universities WHERE universityId = :universityId LIMIT 1")
    fun observeUniversity(universityId: String): Flow<UniversityEntity?>

    @Query("SELECT COUNT(*) FROM universities")
    suspend fun getUniversityCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertUniversities(items: List<UniversityEntity>)

    // Departments
    @Query("SELECT * FROM departments WHERE universityId = :universityId ORDER BY name ASC")
    fun observeDepartments(universityId: String): Flow<List<DepartmentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDepartments(items: List<DepartmentEntity>)

    // Campus Locations
    @Query("SELECT * FROM campus_locations WHERE universityId = :universityId ORDER BY name ASC")
    fun observeLocations(universityId: String): Flow<List<CampusLocationEntity>>

    @Query("SELECT * FROM campus_locations WHERE universityId = :universityId AND isFavorite = 1 ORDER BY name ASC")
    fun observeFavoriteLocations(universityId: String): Flow<List<CampusLocationEntity>>

    @Query("SELECT * FROM campus_locations WHERE universityId = :universityId AND lastViewedAtMillis > 0 ORDER BY lastViewedAtMillis DESC LIMIT 6")
    fun observeRecentLocations(universityId: String): Flow<List<CampusLocationEntity>>

    @Query("UPDATE campus_locations SET isFavorite = :isFavorite WHERE locationId = :locationId")
    suspend fun setLocationFavorite(locationId: String, isFavorite: Boolean)

    @Query("UPDATE campus_locations SET lastViewedAtMillis = :timestamp WHERE locationId = :locationId")
    suspend fun markLocationViewed(locationId: String, timestamp: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLocations(items: List<CampusLocationEntity>)

    // Events
    @Query("SELECT * FROM events WHERE universityId = :universityId ORDER BY startTimeMillis ASC")
    fun observeEvents(universityId: String): Flow<List<EventEntity>>

    @Query("SELECT * FROM events WHERE universityId = :universityId AND isBookmarked = 1 ORDER BY startTimeMillis ASC")
    fun observeBookmarkedEvents(universityId: String): Flow<List<EventEntity>>

    @Query("UPDATE events SET isBookmarked = :bookmarked WHERE eventId = :eventId")
    suspend fun setEventBookmarked(eventId: String, bookmarked: Boolean)

    @Query("UPDATE events SET reminderScheduled = :scheduled WHERE eventId = :eventId")
    suspend fun setEventReminderScheduled(eventId: String, scheduled: Boolean)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertEvents(items: List<EventEntity>)

    // Announcements
    @Query("SELECT * FROM announcements WHERE universityId = :universityId ORDER BY publishedAtMillis DESC")
    fun observeAnnouncements(universityId: String): Flow<List<AnnouncementEntity>>

    @Query("UPDATE announcements SET isSaved = :saved WHERE announcementId = :announcementId")
    suspend fun setAnnouncementSaved(announcementId: String, saved: Boolean)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAnnouncements(items: List<AnnouncementEntity>)

    // Saved Resources
    @Query("SELECT * FROM saved_resources WHERE universityId = :universityId ORDER BY savedAtMillis DESC")
    fun observeSavedResources(universityId: String): Flow<List<SavedResourceEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSavedResource(item: SavedResourceEntity)

    @Query("DELETE FROM saved_resources WHERE resourceId = :resourceId")
    suspend fun deleteSavedResource(resourceId: String)

    // AI Chat Messages
    @Query("SELECT * FROM chat_messages WHERE universityId = :universityId AND sessionId = :sessionId ORDER BY createdAtMillis ASC")
    fun observeChatMessages(universityId: String, sessionId: String): Flow<List<ChatMessageEntity>>

    @Query("SELECT * FROM chat_messages WHERE universityId = :universityId ORDER BY createdAtMillis DESC")
    fun observeAllUniversityChats(universityId: String): Flow<List<ChatMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChatMessage(message: ChatMessageEntity)

    @Query("UPDATE chat_messages SET feedback = :feedback WHERE messageId = :messageId")
    suspend fun updateChatFeedback(messageId: String, feedback: String)

    @Query("DELETE FROM chat_messages WHERE universityId = :universityId AND sessionId = :sessionId")
    suspend fun clearChatSession(universityId: String, sessionId: String)

    // Academic Items
    @Query("SELECT * FROM academic_items WHERE universityId = :universityId ORDER BY itemType ASC, dueAtMillis ASC")
    fun observeAcademicItems(universityId: String): Flow<List<AcademicItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAcademicItem(item: AcademicItemEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAcademicItems(items: List<AcademicItemEntity>)

    @Query("UPDATE academic_items SET isCompleted = :completed WHERE itemId = :itemId")
    suspend fun setAcademicItemCompleted(itemId: String, completed: Boolean)

    @Query("DELETE FROM academic_items WHERE itemId = :itemId")
    suspend fun deleteAcademicItem(itemId: String)

    // Personal Reminders
    @Query("SELECT * FROM personal_reminders WHERE universityId = :universityId ORDER BY triggerAtMillis ASC")
    fun observeReminders(universityId: String): Flow<List<PersonalReminderEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertReminder(reminder: PersonalReminderEntity)

    @Query("DELETE FROM personal_reminders WHERE reminderId = :reminderId")
    suspend fun deleteReminder(reminderId: String)

    // Support Tickets Cache
    @Query("SELECT * FROM support_tickets_cache WHERE universityId = :universityId ORDER BY updatedAtMillis DESC")
    fun observeSupportTickets(universityId: String): Flow<List<SupportTicketCacheEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSupportTickets(items: List<SupportTicketCacheEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSupportTicket(item: SupportTicketCacheEntity)

    // FAQs Cache
    @Query("SELECT * FROM faqs_cache WHERE universityId = :universityId ORDER BY category ASC")
    fun observeFaqs(universityId: String): Flow<List<FaqCacheEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFaqs(items: List<FaqCacheEntity>)

    // Downloaded Media
    @Query("SELECT * FROM downloaded_media WHERE universityId = :universityId ORDER BY downloadedAtMillis DESC")
    fun observeDownloadedMedia(universityId: String): Flow<List<DownloadedMediaEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDownloadedMedia(item: DownloadedMediaEntity)
}
