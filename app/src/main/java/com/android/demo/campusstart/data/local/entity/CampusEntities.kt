package com.android.demo.campusstart.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "universities",
    indices = [Index(value = ["name"])]
)
data class UniversityEntity(
    @PrimaryKey val universityId: String,
    val name: String,
    val shortName: String,
    val logoUrl: String = "",
    val coverImageUrl: String = "",
    val introVideoUrl: String = "",
    val description: String = "",
    val history: String = "",
    val vision: String = "",
    val mission: String = "",
    val website: String = "",
    val address: String = "",
    val supportEmail: String = "",
    val emergencyPhone: String = "",
    val portalUrl: String = "",
    val centerLat: Double = 16.8123,
    val centerLng: Double = 81.2634,
    val brandPrimaryHex: Long = 0xFF1E3A8A,
    val brandSecondaryHex: Long = 0xFF0D9488,
    val isDemo: Boolean = true,
    val updatedAtMillis: Long = 0L
)

@Entity(
    tableName = "departments",
    indices = [Index(value = ["universityId"])]
)
data class DepartmentEntity(
    @PrimaryKey val departmentId: String,
    val universityId: String,
    val name: String,
    val code: String,
    val hodName: String = "",
    val buildingName: String = "",
    val description: String = "",
    val coursesCsv: String = "",
    val contactEmail: String = "",
    val websiteUrl: String = ""
)

@Entity(
    tableName = "campus_locations",
    indices = [Index(value = ["universityId"]), Index(value = ["universityId", "category"])]
)
data class CampusLocationEntity(
    @PrimaryKey val locationId: String,
    val universityId: String,
    val name: String,
    val category: String,
    val description: String,
    val buildingCode: String = "",
    val floorInfo: String = "",
    val openingHours: String = "",
    val facilitiesCsv: String = "",
    val contactPhone: String = "",
    val imageUrlsCsv: String = "",
    val latitude: Double,
    val longitude: Double,
    val isFavorite: Boolean = false,
    val lastViewedAtMillis: Long = 0L
)

@Entity(
    tableName = "events",
    indices = [Index(value = ["universityId"]), Index(value = ["universityId", "startTimeMillis"])]
)
data class EventEntity(
    @PrimaryKey val eventId: String,
    val universityId: String,
    val title: String,
    val description: String,
    val category: String,
    val bannerUrl: String = "",
    val startTimeMillis: Long,
    val endTimeMillis: Long,
    val venue: String,
    val organizer: String,
    val registrationUrl: String = "",
    val eligibility: String = "All Students",
    val contactInfo: String = "",
    val isBookmarked: Boolean = false,
    val reminderScheduled: Boolean = false
)

@Entity(
    tableName = "announcements",
    indices = [Index(value = ["universityId"]), Index(value = ["universityId", "publishedAtMillis"])]
)
data class AnnouncementEntity(
    @PrimaryKey val announcementId: String,
    val universityId: String,
    val title: String,
    val body: String,
    val category: String,
    val departmentId: String = "",
    val attachmentUrl: String = "",
    val publishedBy: String,
    val publishedAtMillis: Long,
    val expiresAtMillis: Long? = null,
    val isSaved: Boolean = false,
    val isOfficial: Boolean = true
)

@Entity(
    tableName = "saved_resources",
    indices = [Index(value = ["universityId"])]
)
data class SavedResourceEntity(
    @PrimaryKey val resourceId: String,
    val universityId: String,
    val title: String,
    val resourceType: String,
    val url: String,
    val localUri: String = "",
    val category: String,
    val savedAtMillis: Long
)

@Entity(
    tableName = "chat_messages",
    indices = [Index(value = ["sessionId"]), Index(value = ["universityId"])]
)
data class ChatMessageEntity(
    @PrimaryKey val messageId: String,
    val sessionId: String,
    val universityId: String,
    val sender: String,
    val content: String,
    val language: String = "en",
    val sourcesCsv: String = "",
    val isVerifiedGrounded: Boolean = false,
    val feedback: String = "NONE",
    val createdAtMillis: Long
)

@Entity(
    tableName = "academic_items",
    indices = [Index(value = ["universityId"]), Index(value = ["universityId", "itemType"])]
)
data class AcademicItemEntity(
    @PrimaryKey val itemId: String,
    val universityId: String,
    val itemType: String, // CLASS, ASSIGNMENT, EXAM, NOTE
    val subjectCode: String = "",
    val subjectName: String,
    val title: String,
    val dayOfWeek: String = "",
    val startTime: String = "",
    val endTime: String = "",
    val room: String = "",
    val dueAtMillis: Long? = null,
    val isCompleted: Boolean = false,
    val notes: String = "",
    val resourceUrl: String = ""
)

@Entity(
    tableName = "personal_reminders",
    indices = [Index(value = ["universityId"]), Index(value = ["triggerAtMillis"])]
)
data class PersonalReminderEntity(
    @PrimaryKey val reminderId: String,
    val universityId: String,
    val targetType: String,
    val targetId: String,
    val title: String,
    val triggerAtMillis: Long,
    val workRequestId: String = "",
    val isEnabled: Boolean = true
)

@Entity(
    tableName = "support_tickets_cache",
    indices = [Index(value = ["universityId"]), Index(value = ["uid"])]
)
data class SupportTicketCacheEntity(
    @PrimaryKey val ticketId: String,
    val universityId: String,
    val uid: String,
    val title: String,
    val description: String,
    val category: String,
    val attachmentUrl: String = "",
    val status: String = "SUBMITTED",
    val latestResponse: String = "",
    val createdAtMillis: Long,
    val updatedAtMillis: Long,
    val syncStatus: String = "SYNCED"
)

@Entity(
    tableName = "faqs_cache",
    indices = [Index(value = ["universityId"]), Index(value = ["universityId", "category"])]
)
data class FaqCacheEntity(
    @PrimaryKey val faqId: String,
    val universityId: String,
    val category: String,
    val question: String,
    val answer: String,
    val sourceTitle: String = "",
    val language: String = "en",
    val updatedAtMillis: Long = 0L
)

@Entity(
    tableName = "downloaded_media",
    indices = [Index(value = ["universityId"])]
)
data class DownloadedMediaEntity(
    @PrimaryKey val mediaId: String,
    val universityId: String,
    val remoteUrl: String,
    val localFilePath: String,
    val mimeType: String,
    val sizeBytes: Long,
    val downloadedAtMillis: Long
)
