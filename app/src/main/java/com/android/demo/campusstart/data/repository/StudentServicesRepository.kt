package com.android.demo.campusstart.data.repository

import com.android.demo.campusstart.core.common.AppResult
import com.android.demo.campusstart.core.di.FirebaseClientProvider
import com.android.demo.campusstart.data.local.dao.MultiCampusDao
import com.android.demo.campusstart.data.local.entity.AnnouncementEntity
import com.android.demo.campusstart.data.local.entity.CampusLocationEntity
import com.android.demo.campusstart.data.local.entity.EventEntity
import com.android.demo.campusstart.data.local.entity.FaqCacheEntity
import com.android.demo.campusstart.data.seed.DemoUniversitySeed
import com.android.demo.campusstart.data.seed.LpuDemoSeed
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

data class MarketplaceListing(
    val id: String,
    val universityId: String,
    val sellerUid: String,
    val sellerAlias: String,
    val title: String,
    val description: String,
    val category: String,
    val condition: String,
    val priceDisplay: String,
    val contactNote: String,
    val status: String = "ACTIVE",
    val reportCount: Int = 0
)

data class LostFoundReport(
    val id: String,
    val universityId: String,
    val reporterUid: String,
    val reportType: String, // LOST or FOUND
    val title: String,
    val category: String,
    val locationText: String,
    val dateText: String,
    val description: String,
    val claimInstruction: String,
    val status: String = "OPEN"
)

data class CampusClub(
    val id: String,
    val universityId: String,
    val name: String,
    val category: String,
    val description: String,
    val contactEmail: String,
    val upcomingActivity: String,
    val isJoinRequested: Boolean = false
)

data class FoodOutlet(
    val id: String,
    val universityId: String,
    val name: String,
    val location: String,
    val timings: String,
    val isVegAvailable: Boolean,
    val isNonVegAvailable: Boolean,
    val sampleMenu: List<Pair<String, String>>,
    val ratingText: String
)

data class CareerItem(
    val id: String,
    val universityId: String,
    val title: String,
    val itemType: String, // INTERNSHIP, JOB, PREP_RESOURCE
    val organization: String,
    val eligibility: String,
    val deadlineText: String,
    val resourceUrl: String,
    val description: String
)

data class FeedbackEntry(
    val id: String,
    val universityId: String,
    val category: String,
    val comment: String,
    val rating: Int,
    val createdAtMillis: Long
)

@Singleton
class StudentServicesRepository @Inject constructor(
    private val firebaseProvider: FirebaseClientProvider,
    private val multiCampusDao: MultiCampusDao
) {
    private val _marketplace = MutableStateFlow(seedMarketplace())
    private val _lostFound = MutableStateFlow(seedLostFound())
    private val _clubs = MutableStateFlow(seedClubs())
    private val _foodOutlets = MutableStateFlow(seedFoodOutlets())
    private val _careers = MutableStateFlow(seedCareers())
    private val _feedback = MutableStateFlow<List<FeedbackEntry>>(emptyList())

    fun observeMarketplace(universityId: String): Flow<List<MarketplaceListing>> =
        _marketplace.map { list -> list.filter { it.universityId == universityId && it.status != "REMOVED" } }

    fun observeLostFound(universityId: String): Flow<List<LostFoundReport>> =
        _lostFound.map { list -> list.filter { it.universityId == universityId } }

    fun observeClubs(universityId: String): Flow<List<CampusClub>> =
        _clubs.map { list -> list.filter { it.universityId == universityId } }

    fun observeFoodOutlets(universityId: String): Flow<List<FoodOutlet>> =
        _foodOutlets.map { list -> list.filter { it.universityId == universityId } }

    fun observeCareers(universityId: String): Flow<List<CareerItem>> =
        _careers.map { list -> list.filter { it.universityId == universityId } }

    fun observeFeedback(universityId: String): Flow<List<FeedbackEntry>> =
        _feedback.map { list -> list.filter { it.universityId == universityId } }

    suspend fun createMarketplaceListing(
        universityId: String,
        sellerUid: String,
        sellerAlias: String,
        title: String,
        description: String,
        category: String,
        condition: String,
        priceDisplay: String,
        contactNote: String
    ): AppResult<Unit> {
        val id = UUID.randomUUID().toString()
        val item = MarketplaceListing(
            id = id,
            universityId = universityId,
            sellerUid = sellerUid,
            sellerAlias = sellerAlias,
            title = title.trim(),
            description = description.trim(),
            category = category,
            condition = condition,
            priceDisplay = priceDisplay.trim(),
            contactNote = contactNote.trim()
        )
        _marketplace.value = listOf(item) + _marketplace.value
        firebaseProvider.firestore?.collection("marketplaceListings")?.document(id)?.set(
            mapOf(
                "universityId" to universityId,
                "sellerUid" to sellerUid,
                "title" to item.title,
                "description" to item.description,
                "category" to category,
                "priceDisplay" to item.priceDisplay,
                "condition" to condition,
                "contactMethod" to item.contactNote,
                "status" to "ACTIVE",
                "createdAt" to System.currentTimeMillis()
            )
        )
        return AppResult.Success(Unit)
    }

    fun reportMarketplaceListing(listingId: String) {
        _marketplace.value = _marketplace.value.map {
            if (it.id == listingId) it.copy(reportCount = it.reportCount + 1, status = "FLAGGED") else it
        }
    }

    fun moderateMarketplaceListing(listingId: String, newStatus: String) {
        _marketplace.value = _marketplace.value.map {
            if (it.id == listingId) it.copy(status = newStatus) else it
        }
    }

    suspend fun createLostFoundReport(
        universityId: String,
        reporterUid: String,
        reportType: String,
        title: String,
        category: String,
        locationText: String,
        dateText: String,
        description: String
    ): AppResult<Unit> {
        val id = UUID.randomUUID().toString()
        val item = LostFoundReport(
            id = id,
            universityId = universityId,
            reporterUid = reporterUid,
            reportType = reportType,
            title = title.trim(),
            category = category,
            locationText = locationText.trim(),
            dateText = dateText.trim(),
            description = description.trim(),
            claimInstruction = "Verify ownership at Campus Security / Lost & Found Desk (no private PII exposed)."
        )
        _lostFound.value = listOf(item) + _lostFound.value
        firebaseProvider.firestore?.collection("lostAndFound")?.document(id)?.set(
            mapOf(
                "universityId" to universityId,
                "reporterUid" to reporterUid,
                "reportType" to reportType,
                "title" to item.title,
                "category" to category,
                "locationText" to item.locationText,
                "eventDate" to item.dateText,
                "description" to item.description,
                "status" to "OPEN",
                "createdAt" to System.currentTimeMillis()
            )
        )
        return AppResult.Success(Unit)
    }

    fun toggleLostFoundStatus(reportId: String) {
        _lostFound.value = _lostFound.value.map {
            if (it.id == reportId) {
                it.copy(status = if (it.status == "OPEN") "CLAIMED" else "OPEN")
            } else it
        }
    }

    fun requestClubMembership(clubId: String) {
        _clubs.value = _clubs.value.map {
            if (it.id == clubId) it.copy(isJoinRequested = true) else it
        }
    }

    suspend fun submitFeedback(
        universityId: String,
        uid: String,
        category: String,
        comment: String,
        rating: Int
    ): AppResult<Unit> {
        val id = UUID.randomUUID().toString()
        val entry = FeedbackEntry(
            id = id,
            universityId = universityId,
            category = category,
            comment = comment.trim(),
            rating = rating.coerceIn(1, 5),
            createdAtMillis = System.currentTimeMillis()
        )
        _feedback.value = listOf(entry) + _feedback.value
        firebaseProvider.firestore?.collection("feedback")?.document(id)?.set(
            mapOf(
                "universityId" to universityId,
                "uid" to uid,
                "category" to category,
                "comment" to entry.comment,
                "rating" to entry.rating,
                "createdAt" to entry.createdAtMillis
            )
        )
        return AppResult.Success(Unit)
    }

    // Admin Write Operations (also persisted to Firestore when authorized)
    suspend fun adminPublishAnnouncement(
        universityId: String,
        title: String,
        body: String,
        category: String,
        publishedBy: String
    ): AppResult<Unit> {
        val id = UUID.randomUUID().toString()
        val now = System.currentTimeMillis()
        val entity = AnnouncementEntity(
            announcementId = id,
            universityId = universityId,
            title = title.trim(),
            body = body.trim(),
            category = category,
            publishedBy = publishedBy,
            publishedAtMillis = now,
            isOfficial = true
        )
        multiCampusDao.upsertAnnouncements(listOf(entity))
        return try {
            firebaseProvider.firestore?.collection("announcements")?.document(id)?.set(
                mapOf(
                    "universityId" to universityId,
                    "title" to entity.title,
                    "body" to entity.body,
                    "category" to category,
                    "publishedBy" to publishedBy,
                    "publishedAt" to now,
                    "isOfficial" to true
                )
            )?.await()
            AppResult.Success(Unit)
        } catch (t: Throwable) {
            AppResult.Success(Unit) // Saved in local admin preview if offline/demo
        }
    }

    suspend fun adminCreateEvent(
        universityId: String,
        title: String,
        description: String,
        category: String,
        venue: String,
        organizer: String
    ): AppResult<Unit> {
        val id = UUID.randomUUID().toString()
        val now = System.currentTimeMillis()
        val event = EventEntity(
            eventId = id,
            universityId = universityId,
            title = title.trim(),
            description = description.trim(),
            category = category,
            startTimeMillis = now + 3 * 86_400_000L,
            endTimeMillis = now + 3 * 86_400_000L + 7_200_000L,
            venue = venue.trim(),
            organizer = organizer.trim()
        )
        multiCampusDao.upsertEvents(listOf(event))
        return AppResult.Success(Unit)
    }

    suspend fun adminAddLocation(
        universityId: String,
        name: String,
        category: String,
        description: String,
        openingHours: String,
        lat: Double,
        lng: Double
    ) {
        multiCampusDao.upsertLocations(
            listOf(
                CampusLocationEntity(
                    locationId = UUID.randomUUID().toString(),
                    universityId = universityId,
                    name = name.trim(),
                    category = category,
                    description = description.trim(),
                    openingHours = openingHours.trim(),
                    latitude = lat,
                    longitude = lng
                )
            )
        )
    }

    suspend fun adminAddFaq(
        universityId: String,
        category: String,
        question: String,
        answer: String
    ) {
        multiCampusDao.upsertFaqs(
            listOf(
                FaqCacheEntity(
                    faqId = UUID.randomUUID().toString(),
                    universityId = universityId,
                    category = category,
                    question = question.trim(),
                    answer = answer.trim(),
                    sourceTitle = "Admin Verified FAQ",
                    updatedAtMillis = System.currentTimeMillis()
                )
            )
        )
    }

    private fun seedMarketplace(): List<MarketplaceListing> = listOf(
        MarketplaceListing(
            id = "lpu-demo-market-book",
            universityId = LpuDemoSeed.ID,
            sellerUid = "lpu-demo-seller",
            sellerAlias = "Demo student",
            title = "Programming textbook (Sample)",
            description = "Example listing for a used introductory programming book.",
            category = "Books",
            condition = "Good",
            priceDisplay = "₹350 (Sample)",
            contactNote = "This is a demo listing."
        ),
        MarketplaceListing(
            id = "mkt-1",
            universityId = DemoUniversitySeed.AURORA_ID,
            sellerUid = "demo-seller-1",
            sellerAlias = "Senior CSE Student",
            title = "Data Structures & Algorithms Textbook (Good Condition)",
            description = "Clean edition with zero torn pages. Useful for Semester 2 & 3.",
            category = "Books",
            condition = "Used - Like New",
            priceDisplay = "INR 350 (Campus Exchange)",
            contactNote = "Meet at Central Library Plaza after 4 PM"
        ),
        MarketplaceListing(
            id = "mkt-2",
            universityId = DemoUniversitySeed.AURORA_ID,
            sellerUid = "demo-seller-2",
            sellerAlias = "ECE Year 3",
            title = "Scientific Calculator & Breadboard Kit",
            description = "Tested lab kit for first-year electronics lab.",
            category = "Used equipment",
            condition = "Used - Good",
            priceDisplay = "INR 500 (Campus Exchange)",
            contactNote = "Campus Student Desk pickup"
        ),
        MarketplaceListing(
            id = "mkt-3",
            universityId = DemoUniversitySeed.VERITAS_ID,
            sellerUid = "demo-seller-3",
            sellerAlias = "VGU Data Science",
            title = "Bound Python & Statistics Lecture Notes",
            description = "Compiled semester revision booklet.",
            category = "Notes",
            condition = "Clean Print",
            priceDisplay = "INR 150 (Campus Exchange)",
            contactNote = "Atrium L1 reading hall"
        )
    )

    private fun seedLostFound(): List<LostFoundReport> = listOf(
        LostFoundReport(
            id = "lpu-demo-found-notebook",
            universityId = LpuDemoSeed.ID,
            reporterUid = "lpu-demo-reporter",
            reportType = "FOUND",
            title = "Blue notebook (Sample)",
            category = "Other",
            locationText = "Campus common area (Sample)",
            dateText = "Example report",
            description = "A sample found-item report.",
            claimInstruction = "This example has no item to claim."
        ),
        LostFoundReport(
            id = "lf-1",
            universityId = DemoUniversitySeed.AURORA_ID,
            reporterUid = "demo-user-a",
            reportType = "FOUND",
            title = "Blue Stainless Steel Water Bottle",
            category = "Accessories",
            locationText = "Central Knowledge Library - 2nd Floor",
            dateText = "Today",
            description = "Deposited at the Library Security Counter.",
            claimInstruction = "Identify sticker on bottle cap at Library Desk."
        ),
        LostFoundReport(
            id = "lf-2",
            universityId = DemoUniversitySeed.AURORA_ID,
            reporterUid = "demo-user-b",
            reportType = "LOST",
            title = "Black Laptop Sleeve with Charger",
            category = "Electronics",
            locationText = "Turing CSE Block - Seminar Hall",
            dateText = "Yesterday",
            description = "Left near the front row charging sockets.",
            claimInstruction = "Contact Student Welfare / Block C Desk if found."
        ),
        LostFoundReport(
            id = "lf-3",
            universityId = DemoUniversitySeed.VERITAS_ID,
            reporterUid = "demo-user-c",
            reportType = "FOUND",
            title = "Graphing Calculator",
            category = "Stationery",
            locationText = "Ada Lovelace Computing Center",
            dateText = "Today",
            description = "Turned in at Tech Tower reception.",
            claimInstruction = "Claim at Tech Tower Reception with student ID."
        )
    )

    private fun seedClubs(): List<CampusClub> = listOf(
        CampusClub(
            id = "lpu-demo-coding-club",
            universityId = LpuDemoSeed.ID,
            name = "Coding Meetup (Sample)",
            category = "Technical",
            description = "Example student community for coding practice.",
            contactEmail = "",
            upcomingActivity = "Practice coding session (Sample)"
        ),
        CampusClub(
            id = "club-1",
            universityId = DemoUniversitySeed.AURORA_ID,
            name = "Aurora Coding & Open Source Society",
            category = "Technical",
            description = "Weekly DSA problem solving, Android/Compose jams, and open-source sprints.",
            contactEmail = "codingclub-demo@example.edu",
            upcomingActivity = "Compose UI Workshop • Friday 4:30 PM"
        ),
        CampusClub(
            id = "club-2",
            universityId = DemoUniversitySeed.AURORA_ID,
            name = "Robotics & Autonomous Systems Guild",
            category = "Technical",
            description = "Hands-on microcontrollers, drone frames, and national robotics challenges.",
            contactEmail = "robotics-demo@example.edu",
            upcomingActivity = "Line Follower Build Session • Saturday"
        ),
        CampusClub(
            id = "club-3",
            universityId = DemoUniversitySeed.AURORA_ID,
            name = "Prism Arts, Music & Theatre Collective",
            category = "Cultural",
            description = "Stage plays, acoustic nights, photography walks, and annual fest curation.",
            contactEmail = "prism-demo@example.edu",
            upcomingActivity = "Open Mic Auditions • Next Wednesday"
        ),
        CampusClub(
            id = "club-4",
            universityId = DemoUniversitySeed.VERITAS_ID,
            name = "Veritas AI & Analytics Forum",
            category = "Technical",
            description = "Paper reading circles, Kaggle jams, and cloud architecture clinics.",
            contactEmail = "aiforum-vgu-demo@example.edu",
            upcomingActivity = "ML Foundations Bootcamp"
        )
    )

    private fun seedFoodOutlets(): List<FoodOutlet> = listOf(
        FoodOutlet(
            id = "lpu-demo-food-court",
            universityId = LpuDemoSeed.ID,
            name = "Campus Food Court (Sample)",
            location = "LPU campus",
            timings = "See campus outlets for current hours",
            isVegAvailable = true,
            isNonVegAvailable = false,
            sampleMenu = listOf("Vegetable sandwich" to "₹60 (Sample)"),
            ratingText = "Sample menu"
        ),
        FoodOutlet(
            id = "food-1",
            universityId = DemoUniversitySeed.AURORA_ID,
            name = "Central Food Court (Sample)",
            location = "Student Plaza • Ground Floor",
            timings = "7:30 AM - 9:30 PM",
            isVegAvailable = true,
            isNonVegAvailable = true,
            sampleMenu = listOf(
                "Masala Dosa & Chutney (Veg)" to "Verified Sample Menu",
                "South/North Indian Thali (Veg)" to "Verified Sample Menu",
                "Grilled Chicken Wrap (Non-Veg)" to "Verified Sample Menu"
            ),
            ratingText = "4.4 (Campus Reviews)"
        ),
        FoodOutlet(
            id = "food-2",
            universityId = DemoUniversitySeed.AURORA_ID,
            name = "Green Leaf Juice & Snack Bar (Sample)",
            location = "Near Central Library",
            timings = "8:30 AM - 7:30 PM",
            isVegAvailable = true,
            isNonVegAvailable = false,
            sampleMenu = listOf(
                "Fresh Fruit Bowls (Veg)" to "Verified Sample Menu",
                "Paneer Sandwich & Filter Coffee (Veg)" to "Verified Sample Menu"
            ),
            ratingText = "4.6 (Campus Reviews)"
        ),
        FoodOutlet(
            id = "food-3",
            universityId = DemoUniversitySeed.VERITAS_ID,
            name = "Veritas Atrium Bistro (Sample)",
            location = "Central Commons Wing B",
            timings = "8:00 AM - 8:30 PM",
            isVegAvailable = true,
            isNonVegAvailable = true,
            sampleMenu = listOf(
                "Veg Millet Bowl (Veg)" to "Verified Sample Menu",
                "Cold Brew & Muffins (Veg)" to "Verified Sample Menu"
            ),
            ratingText = "4.5 (Campus Reviews)"
        )
    )

    private fun seedCareers(): List<CareerItem> = listOf(
        CareerItem(
            id = "lpu-placement-resources",
            universityId = LpuDemoSeed.ID,
            title = "LPU placement resources",
            itemType = "PREP_RESOURCE",
            organization = "LPU Division of Career Services",
            eligibility = "See LPU for programme-specific details",
            deadlineText = "",
            resourceUrl = LpuDemoSeed.PLACEMENT_URL,
            description = "View LPU's public placement information and career resources."
        ),
        CareerItem(
            id = "car-1",
            universityId = DemoUniversitySeed.AURORA_ID,
            title = "Android & Kotlin Engineering Prep Guide",
            itemType = "PREP_RESOURCE",
            organization = "Career & Placement Cell",
            eligibility = "All CSE / IT / ECE Students",
            deadlineText = "Self-Paced",
            resourceUrl = "https://developer.android.com/courses",
            description = "Curated official Android Jetpack Compose learning path for technical interviews."
        ),
        CareerItem(
            id = "car-2",
            universityId = DemoUniversitySeed.AURORA_ID,
            title = "Campus Technical Interview & Resume Clinic (Sample)",
            itemType = "INTERNSHIP",
            organization = "Placement Cell • Aurora Demo",
            eligibility = "Pre-final & Final Year Students",
            deadlineText = "Upcoming Campus Cycle",
            resourceUrl = "https://example.edu/aurora-demo/placements",
            description = "Register with the Placement Cell for verified campus internship notices and mock interviews."
        ),
        CareerItem(
            id = "car-3",
            universityId = DemoUniversitySeed.VERITAS_ID,
            title = "Data Engineering Portfolio Checklist",
            itemType = "PREP_RESOURCE",
            organization = "Veritas Career Services",
            eligibility = "All Computing Programs",
            deadlineText = "Ongoing",
            resourceUrl = "https://example.edu/veritas-demo/careers",
            description = "Official portfolio guidelines and SQL/Python interview preparation links."
        )
    )
}
