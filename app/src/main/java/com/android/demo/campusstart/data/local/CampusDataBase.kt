package com.android.demo.campusstart.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.android.demo.campusstart.data.local.dao.MultiCampusDao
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

@Database(
    entities = [
        StudentProfile::class,
        CampusTask::class,
        UniversityEntity::class,
        DepartmentEntity::class,
        CampusLocationEntity::class,
        EventEntity::class,
        AnnouncementEntity::class,
        SavedResourceEntity::class,
        ChatMessageEntity::class,
        AcademicItemEntity::class,
        PersonalReminderEntity::class,
        SupportTicketCacheEntity::class,
        FaqCacheEntity::class,
        DownloadedMediaEntity::class
    ],
    version = 2,
    exportSchema = true
)
abstract class CampusDatabase : RoomDatabase() {
    abstract fun campusDao(): CampusDao
    abstract fun multiCampusDao(): MultiCampusDao

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE student_profile ADD COLUMN uid TEXT NOT NULL DEFAULT 'demo-user'")
                db.execSQL("ALTER TABLE student_profile ADD COLUMN universityId TEXT NOT NULL DEFAULT 'demo-aurora-tech'")
                db.execSQL("ALTER TABLE student_profile ADD COLUMN email TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE student_profile ADD COLUMN course TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE student_profile ADD COLUMN academicYear TEXT NOT NULL DEFAULT '1st Year'")
                db.execSQL("ALTER TABLE student_profile ADD COLUMN role TEXT NOT NULL DEFAULT 'student'")
                db.execSQL("ALTER TABLE student_profile ADD COLUMN photoUrl TEXT")
                db.execSQL("ALTER TABLE student_profile ADD COLUMN updatedAtMillis INTEGER NOT NULL DEFAULT 0")

                db.execSQL("ALTER TABLE campus_tasks ADD COLUMN universityId TEXT NOT NULL DEFAULT 'demo-aurora-tech'")
                db.execSQL("ALTER TABLE campus_tasks ADD COLUMN phase TEXT NOT NULL DEFAULT 'BEFORE_FIRST_DAY'")
                db.execSQL("ALTER TABLE campus_tasks ADD COLUMN category TEXT NOT NULL DEFAULT 'General'")
                db.execSQL("ALTER TABLE campus_tasks ADD COLUMN description TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE campus_tasks ADD COLUMN isCustom INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE campus_tasks ADD COLUMN dueAtMillis INTEGER")
                db.execSQL("ALTER TABLE campus_tasks ADD COLUMN remoteId TEXT")
                db.execSQL("ALTER TABLE campus_tasks ADD COLUMN syncStatus TEXT NOT NULL DEFAULT 'SYNCED'")
                db.execSQL("ALTER TABLE campus_tasks ADD COLUMN updatedAtMillis INTEGER NOT NULL DEFAULT 0")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_campus_tasks_universityId ON campus_tasks(universityId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_campus_tasks_universityId_phase ON campus_tasks(universityId, phase)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS universities (
                        universityId TEXT NOT NULL PRIMARY KEY,
                        name TEXT NOT NULL,
                        shortName TEXT NOT NULL,
                        logoUrl TEXT NOT NULL,
                        coverImageUrl TEXT NOT NULL,
                        introVideoUrl TEXT NOT NULL,
                        description TEXT NOT NULL,
                        history TEXT NOT NULL,
                        vision TEXT NOT NULL,
                        mission TEXT NOT NULL,
                        website TEXT NOT NULL,
                        address TEXT NOT NULL,
                        supportEmail TEXT NOT NULL,
                        emergencyPhone TEXT NOT NULL,
                        portalUrl TEXT NOT NULL,
                        centerLat REAL NOT NULL,
                        centerLng REAL NOT NULL,
                        brandPrimaryHex INTEGER NOT NULL,
                        brandSecondaryHex INTEGER NOT NULL,
                        isDemo INTEGER NOT NULL,
                        updatedAtMillis INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_universities_name ON universities(name)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS departments (
                        departmentId TEXT NOT NULL PRIMARY KEY,
                        universityId TEXT NOT NULL,
                        name TEXT NOT NULL,
                        code TEXT NOT NULL,
                        hodName TEXT NOT NULL,
                        buildingName TEXT NOT NULL,
                        description TEXT NOT NULL,
                        coursesCsv TEXT NOT NULL,
                        contactEmail TEXT NOT NULL,
                        websiteUrl TEXT NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_departments_universityId ON departments(universityId)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS campus_locations (
                        locationId TEXT NOT NULL PRIMARY KEY,
                        universityId TEXT NOT NULL,
                        name TEXT NOT NULL,
                        category TEXT NOT NULL,
                        description TEXT NOT NULL,
                        buildingCode TEXT NOT NULL,
                        floorInfo TEXT NOT NULL,
                        openingHours TEXT NOT NULL,
                        facilitiesCsv TEXT NOT NULL,
                        contactPhone TEXT NOT NULL,
                        imageUrlsCsv TEXT NOT NULL,
                        latitude REAL NOT NULL,
                        longitude REAL NOT NULL,
                        isFavorite INTEGER NOT NULL,
                        lastViewedAtMillis INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_campus_locations_universityId ON campus_locations(universityId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_campus_locations_universityId_category ON campus_locations(universityId, category)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS events (
                        eventId TEXT NOT NULL PRIMARY KEY,
                        universityId TEXT NOT NULL,
                        title TEXT NOT NULL,
                        description TEXT NOT NULL,
                        category TEXT NOT NULL,
                        bannerUrl TEXT NOT NULL,
                        startTimeMillis INTEGER NOT NULL,
                        endTimeMillis INTEGER NOT NULL,
                        venue TEXT NOT NULL,
                        organizer TEXT NOT NULL,
                        registrationUrl TEXT NOT NULL,
                        eligibility TEXT NOT NULL,
                        contactInfo TEXT NOT NULL,
                        isBookmarked INTEGER NOT NULL,
                        reminderScheduled INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_events_universityId ON events(universityId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_events_universityId_startTimeMillis ON events(universityId, startTimeMillis)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS announcements (
                        announcementId TEXT NOT NULL PRIMARY KEY,
                        universityId TEXT NOT NULL,
                        title TEXT NOT NULL,
                        body TEXT NOT NULL,
                        category TEXT NOT NULL,
                        departmentId TEXT NOT NULL,
                        attachmentUrl TEXT NOT NULL,
                        publishedBy TEXT NOT NULL,
                        publishedAtMillis INTEGER NOT NULL,
                        expiresAtMillis INTEGER,
                        isSaved INTEGER NOT NULL,
                        isOfficial INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_announcements_universityId ON announcements(universityId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_announcements_universityId_publishedAtMillis ON announcements(universityId, publishedAtMillis)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS saved_resources (
                        resourceId TEXT NOT NULL PRIMARY KEY,
                        universityId TEXT NOT NULL,
                        title TEXT NOT NULL,
                        resourceType TEXT NOT NULL,
                        url TEXT NOT NULL,
                        localUri TEXT NOT NULL,
                        category TEXT NOT NULL,
                        savedAtMillis INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_saved_resources_universityId ON saved_resources(universityId)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS chat_messages (
                        messageId TEXT NOT NULL PRIMARY KEY,
                        sessionId TEXT NOT NULL,
                        universityId TEXT NOT NULL,
                        sender TEXT NOT NULL,
                        content TEXT NOT NULL,
                        language TEXT NOT NULL,
                        sourcesCsv TEXT NOT NULL,
                        isVerifiedGrounded INTEGER NOT NULL,
                        feedback TEXT NOT NULL,
                        createdAtMillis INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_chat_messages_sessionId ON chat_messages(sessionId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_chat_messages_universityId ON chat_messages(universityId)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS academic_items (
                        itemId TEXT NOT NULL PRIMARY KEY,
                        universityId TEXT NOT NULL,
                        itemType TEXT NOT NULL,
                        subjectCode TEXT NOT NULL,
                        subjectName TEXT NOT NULL,
                        title TEXT NOT NULL,
                        dayOfWeek TEXT NOT NULL,
                        startTime TEXT NOT NULL,
                        endTime TEXT NOT NULL,
                        room TEXT NOT NULL,
                        dueAtMillis INTEGER,
                        isCompleted INTEGER NOT NULL,
                        notes TEXT NOT NULL,
                        resourceUrl TEXT NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_academic_items_universityId ON academic_items(universityId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_academic_items_universityId_itemType ON academic_items(universityId, itemType)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS personal_reminders (
                        reminderId TEXT NOT NULL PRIMARY KEY,
                        universityId TEXT NOT NULL,
                        targetType TEXT NOT NULL,
                        targetId TEXT NOT NULL,
                        title TEXT NOT NULL,
                        triggerAtMillis INTEGER NOT NULL,
                        workRequestId TEXT NOT NULL,
                        isEnabled INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_personal_reminders_universityId ON personal_reminders(universityId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_personal_reminders_triggerAtMillis ON personal_reminders(triggerAtMillis)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS support_tickets_cache (
                        ticketId TEXT NOT NULL PRIMARY KEY,
                        universityId TEXT NOT NULL,
                        uid TEXT NOT NULL,
                        title TEXT NOT NULL,
                        description TEXT NOT NULL,
                        category TEXT NOT NULL,
                        attachmentUrl TEXT NOT NULL,
                        status TEXT NOT NULL,
                        latestResponse TEXT NOT NULL,
                        createdAtMillis INTEGER NOT NULL,
                        updatedAtMillis INTEGER NOT NULL,
                        syncStatus TEXT NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_support_tickets_cache_universityId ON support_tickets_cache(universityId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_support_tickets_cache_uid ON support_tickets_cache(uid)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS faqs_cache (
                        faqId TEXT NOT NULL PRIMARY KEY,
                        universityId TEXT NOT NULL,
                        category TEXT NOT NULL,
                        question TEXT NOT NULL,
                        answer TEXT NOT NULL,
                        sourceTitle TEXT NOT NULL,
                        language TEXT NOT NULL,
                        updatedAtMillis INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_faqs_cache_universityId ON faqs_cache(universityId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_faqs_cache_universityId_category ON faqs_cache(universityId, category)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS downloaded_media (
                        mediaId TEXT NOT NULL PRIMARY KEY,
                        universityId TEXT NOT NULL,
                        remoteUrl TEXT NOT NULL,
                        localFilePath TEXT NOT NULL,
                        mimeType TEXT NOT NULL,
                        sizeBytes INTEGER NOT NULL,
                        downloadedAtMillis INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_downloaded_media_universityId ON downloaded_media(universityId)")
            }
        }

        @Volatile
        private var INSTANCE: CampusDatabase? = null

        fun getDatabase(context: Context): CampusDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    CampusDatabase::class.java,
                    "campus_start_db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
