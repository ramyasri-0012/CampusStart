# CampusStart 2.0 — Database Schema (Room & Cloud Firestore)

## 1. Multi-Tenant Isolation Rule
Every university-owned record in both Room and Cloud Firestore carries `universityId: String`.  
User-generated personal records (profile, personal tasks, saved items, AI chat history) also carry `universityId` (and `uid` in Firestore) so switching universities or signing in on a new device isolates data cleanly.

---

## 2. Room Database Schema (Local Offline-First Cache)

Database class: `CampusDatabase` (`campus_start_db`, migrating `version = 1` → `version = 2+`, `exportSchema = true`).

### 2.1 Existing Entities (Preserved & Migrated)

1. **`student_profile`** (`StudentProfileEntity`)
   - `id: Int` (PK, default `1` for active local session)
   - `uid: String` (Firebase UID or `"demo-user"`)
   - `universityId: String` *(added in v2)*
   - `name: String`
   - `studentId: String`
   - `email: String` *(added in v2)*
   - `department: String`
   - `course: String` *(added in v2)*
   - `academicYear: String` *(added in v2)*
   - `role: String` (`"student"`, `"faculty"`, `"university_admin"`, `"super_admin"`)
   - `photoUrl: String?`
   - `isOnboarded: Boolean`
   - `updatedAt: Long`

2. **`campus_tasks`** (`CampusTaskEntity` / `OnboardingTaskEntity`)
   - `taskId: Int` (PK, autoGenerate)
   - `remoteId: String?` *(added in v2 for Firestore sync)*
   - `universityId: String` *(added in v2, indexed)*
   - `phase: String` (`"ADMISSION_PREP"`, `"BEFORE_FIRST_DAY"`, `"FIRST_WEEK"`, `"PERSONAL"`)
   - `category: String` (`"Documents"`, `"Portals"`, `"Academics"`, `"Campus"`)
   - `title: String`
   - `description: String`
   - `locationTag: String`
   - `latitude: Double`
   - `longitude: Double`
   - `isCompleted: Boolean`
   - `isCustom: Boolean`
   - `dueAt: Long?`
   - `syncStatus: String` (`"SYNCED"`, `"PENDING_UPLOAD"`, `"PENDING_DELETE"`)
   - `updatedAt: Long`

### 2.2 New Room Entities (CampusStart 2.0)

| Table Name | Primary Key | Key Columns & Foreign/Logical Keys | Indexes |
|---|---|---|---|
| `universities` | `universityId: String` | `name`, `shortName`, `logoUrl`, `coverImageUrl`, `introVideoUrl`, `description`, `history`, `vision`, `mission`, `website`, `address`, `supportEmail`, `emergencyPhone`, `centerLat`, `centerLng`, `isDemo`, `updatedAt` | `name` |
| `departments` | `departmentId: String` | `universityId`, `name`, `code`, `hodName`, `buildingName`, `description`, `coursesJson`, `contactEmail`, `websiteUrl` | `universityId` |
| `campus_locations` | `locationId: String` | `universityId`, `name`, `category` (`DEPARTMENT`, `LAB`, `LIBRARY`, `HOSTEL`, `CANTEEN`, `MEDICAL`, `SPORTS`, `PARKING`, `BUS_STOP`, `ADMIN`, `ATM`, `EMERGENCY`), `description`, `buildingCode`, `floorInfo`, `openingHours`, `facilitiesCsv`, `contactPhone`, `imageUrlsCsv`, `latitude`, `longitude`, `isFavorite`, `lastViewedAt` | `universityId`, `category` |
| `events` | `eventId: String` | `universityId`, `title`, `description`, `category`, `bannerUrl`, `startTimeMillis`, `endTimeMillis`, `venue`, `organizer`, `registrationUrl`, `eligibility`, `contactInfo`, `isBookmarked`, `reminderScheduled` | `universityId`, `startTimeMillis` |
| `announcements` | `announcementId: String` | `universityId`, `title`, `body`, `category` (`OFFICIAL`, `DEPARTMENT`, `EXAM`, `HOLIDAY`, `PLACEMENT`), `departmentId`, `attachmentUrl`, `publishedBy`, `publishedAt`, `expiresAt`, `isSaved`, `isOfficial` | `universityId`, `publishedAt` |
| `saved_resources` | `resourceId: String` | `universityId`, `title`, `resourceType`, `url`, `localUri`, `category`, `savedAt` | `universityId` |
| `chat_messages` | `messageId: String` | `sessionId`, `universityId`, `sender` (`USER`, `ASSISTANT`), `content`, `language` (`en`, `te`, `hi`), `sourcesJson`, `isVerifiedGrounded`, `feedback` (`NONE`, `UP`, `DOWN`), `createdAt` | `sessionId`, `universityId` |
| `academic_items` | `itemId: String` | `universityId`, `itemType` (`CLASS`, `ASSIGNMENT`, `EXAM`, `NOTE`), `subjectCode`, `subjectName`, `title`, `dayOfWeek`, `startTime`, `endTime`, `room`, `dueAt`, `isCompleted`, `notes`, `resourceUrl` | `universityId`, `itemType` |
| `personal_reminders` | `reminderId: String` | `universityId`, `targetType`, `targetId`, `title`, `triggerAtMillis`, `workRequestId`, `isEnabled` | `universityId`, `triggerAtMillis` |
| `support_tickets_cache` | `ticketId: String` | `universityId`, `uid`, `title`, `description`, `category`, `attachmentUrl`, `status` (`SUBMITTED`, `IN_REVIEW`, `RESOLVED`, `CLOSED`), `latestResponse`, `createdAt`, `updatedAt`, `syncStatus` | `universityId`, `uid` |
| `faqs_cache` | `faqId: String` | `universityId`, `category`, `question`, `answer`, `sourceTitle`, `language`, `updatedAt` | `universityId`, `category` |
| `downloaded_media` | `mediaId: String` | `universityId`, `remoteUrl`, `localFilePath`, `mimeType`, `sizeBytes`, `downloadedAt` | `universityId` |

### 2.3 Migration Strategy
- `Migration(1, 2)`:
  - Alter `student_profile` adding `uid`, `universityId` (default `'demo-uni-1'`), `email`, `course`, `academicYear`, `role` (default `'student'`), `photoUrl`, `updatedAt`.
  - Alter `campus_tasks` adding `remoteId`, `universityId` (default `'demo-uni-1'`), `phase`, `category`, `description`, `isCustom`, `dueAt`, `syncStatus`, `updatedAt`.
  - Create all new Phase 2+ tables with indexes.
- Never use `fallbackToDestructiveMigration()` in production builds.

---

## 3. Cloud Firestore Schema

### 3.1 Top-Level Collections & Subcollections

1. **`universities/{universityId}`**
   - Public readable metadata (`name`, `shortName`, `logoUrl`, `coverImageUrl`, `introVideoUrl`, `description`, `history`, `vision`, `mission`, `website`, `address`, `contacts`, `centerLat`, `centerLng`, `isActive`, `isDemo`, `updatedAt`).
   - Subcollections or tenant-keyed collections:
     - `universities/{universityId}/media/{mediaId}` (authorized gallery & virtual tour stops)
     - `universities/{universityId}/foodOutlets/{outletId}` (menus, timings, veg/non-veg tags)

2. **`departments/{departmentId}`** (`universityId`, `name`, `code`, `hodName`, `buildingLocationId`, `courses[]`, `contactEmail`)
3. **`campusLocations/{locationId}`** (`universityId`, `name`, `category`, `description`, `latitude`, `longitude`, `openingHours`, `facilities[]`, `imageUrls[]`, `contactPhone`)
4. **`students/{uid}`** (`uid`, `universityId`, `name`, `email`, `studentId`, `department`, `course`, `academicYear`, `role`, `photoUrl`, `preferences`, `deletionRequestedAt`, `updatedAt`)
   - Subcollection: `students/{uid}/onboardingProgress/{taskId}`
   - Subcollection: `students/{uid}/academicTasks/{itemId}`
5. **`events/{eventId}`** (`universityId`, `title`, `description`, `category`, `bannerUrl`, `startTime`, `endTime`, `venue`, `organizer`, `registrationUrl`, `eligibility`, `contactInfo`, `createdBy`, `updatedAt`)
6. **`announcements/{announcementId}`** (`universityId`, `title`, `body`, `category`, `departmentId`, `attachmentUrl`, `isOfficial`, `publishedBy`, `publishedAt`, `expiresAt`)
7. **`faqs/{faqId}`** (`universityId`, `category`, `question`, `answer`, `language`, `sourceRef`, `updatedAt`)
8. **`clubs/{clubId}`** (`universityId`, `name`, `category`, `description`, `logoUrl`, `contactEmail`, `leadName`)
   - Subcollection: `clubs/{clubId}/membershipRequests/{uid}`
9. **`marketplaceListings/{listingId}`** (`universityId`, `sellerUid`, `title`, `description`, `category`, `priceDisplay`, `condition`, `imageUrls[]`, `contactMethod`, `status` (`ACTIVE`, `FLAGGED`, `REMOVED`, `SOLD`), `reportCount`, `createdAt`)
10. **`lostAndFound/{reportId}`** (`universityId`, `reporterUid`, `reportType` (`LOST`, `FOUND`), `title`, `category`, `locationText`, `eventDate`, `description`, `imageUrl`, `status` (`OPEN`, `CLAIMED`, `CLOSED`), `createdAt`)
11. **`supportTickets/{ticketId}`** (`universityId`, `studentUid`, `title`, `description`, `category`, `attachmentUrl`, `status`, `responses[]`, `createdAt`, `updatedAt`)
12. **`feedback/{feedbackId}`** (`universityId`, `uid`, `category`, `targetId`, `rating`, `comment`, `status`, `createdAt`)
13. **`aiConversations/{uid}/sessions/{sessionId}`** (`universityId`, `title`, `language`, `updatedAt`)
    - Subcollection: `.../messages/{messageId}` (`sender`, `content`, `sources[]`, `verified`, `feedback`, `createdAt`)
14. **`aiKnowledgeDocuments/{docId}`** (`universityId`, `title`, `category`, `sourceUrl`, `content`, `keywords[]`, `isVerifiedOfficial`, `updatedAt`) — *read-restricted to server/Cloud Functions & admins; students access via grounded AI endpoint.*
15. **`appConfigurations/{universityId}`** (`universityId`, `featureFlags`, `enabledModules[]`, `emergencyContacts[]`, `minSupportedAppVersion`, `updatedAt`)

### 3.2 Composite Indexes (`firestore.indexes.json`)
- `events`: `(universityId ASC, startTime ASC)` and `(universityId ASC, category ASC, startTime ASC)`
- `announcements`: `(universityId ASC, publishedAt DESC)`
- `campusLocations`: `(universityId ASC, category ASC, name ASC)`
- `marketplaceListings`: `(universityId ASC, status ASC, createdAt DESC)`
- `lostAndFound`: `(universityId ASC, reportType ASC, status ASC, createdAt DESC)`
- `supportTickets`: `(universityId ASC, studentUid ASC, updatedAt DESC)` and `(universityId ASC, status ASC, updatedAt DESC)`
- `aiKnowledgeDocuments`: `(universityId ASC, category ASC)`
