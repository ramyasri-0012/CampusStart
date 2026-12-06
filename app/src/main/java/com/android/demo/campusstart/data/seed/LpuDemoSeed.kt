package com.android.demo.campusstart.data.seed

import com.android.demo.campusstart.data.local.CampusTask
import com.android.demo.campusstart.data.local.entity.AcademicItemEntity
import com.android.demo.campusstart.data.local.entity.AnnouncementEntity
import com.android.demo.campusstart.data.local.entity.CampusLocationEntity
import com.android.demo.campusstart.data.local.entity.DepartmentEntity
import com.android.demo.campusstart.data.local.entity.EventEntity
import com.android.demo.campusstart.data.local.entity.FaqCacheEntity
import com.android.demo.campusstart.data.local.entity.UniversityEntity

object LpuDemoSeed {
    const val ID = "demo-lpu"
    const val GENERAL_PHONE = "+911824517000"
    const val CONTACT_URL = "https://www.lpu.in/contact-us/contact-us.php"
    const val PLACEMENT_URL = "https://www.lpu.in/placements.php"
    const val TOUR_URL = "https://iviewd.com/lpu2/"
    private const val PORTAL_URL = "https://ums.lpu.in/"
    private const val LIBRARY_URL = "https://www.lpu.in/academics/libraries.php"
    private const val CAMPUS_LAT = 31.252824
    private const val CAMPUS_LNG = 75.70414
    private const val DAY_MILLIS = 86_400_000L

    fun university(now: Long) = UniversityEntity(
        universityId = ID,
        name = "Lovely Professional University",
        shortName = "LPU",
        description = "Explore an unofficial CampusStart demo for LPU's campus in Phagwara, Punjab.",
        history = "Lovely Professional University was founded by the Lovely Group and is based in Phagwara, Punjab.",
        vision = "Gain international recognition for teaching, research, entrepreneurship, and contributions to industry and society.",
        mission = "Combine rigorous study with practical learning, industry collaboration, and research that addresses real-world challenges.",
        website = "https://www.lpu.in/",
        address = "Jalandhar–Delhi G.T. Road, Phagwara, Punjab 144411",
        supportEmail = "info@lpu.co.in",
        emergencyPhone = "112",
        portalUrl = PORTAL_URL,
        centerLat = CAMPUS_LAT,
        centerLng = CAMPUS_LNG,
        brandPrimaryHex = 0xFF9A3412,
        brandSecondaryHex = 0xFFC2410C,
        isDemo = true,
        updatedAtMillis = now
    )

    fun departments() = listOf(
        DepartmentEntity(
            departmentId = "lpu-computing",
            universityId = ID,
            name = "Computer Science and Engineering",
            code = "CSE",
            description = "Explore computing and software engineering programmes on the LPU website.",
            websiteUrl = "https://www.lpu.in/schools/computer-science-engineering/"
        ),
        DepartmentEntity(
            departmentId = "lpu-management",
            universityId = ID,
            name = "Business and Management",
            code = "MGMT",
            description = "Explore business and management programmes on the LPU website.",
            websiteUrl = "https://www.lpu.in/schools/business/"
        )
    )

    fun locations() = listOf(
        CampusLocationEntity(
            locationId = "lpu-campus",
            universityId = ID,
            name = "Lovely Professional University Campus",
            category = "ADMIN",
            description = "Approximate campus pin. Use LPU's contact page for visitor directions and tour information.",
            contactPhone = GENERAL_PHONE,
            latitude = CAMPUS_LAT,
            longitude = CAMPUS_LNG
        )
    )

    fun onboardingTasks(now: Long) = listOf(
        task("Review LPU reporting instructions", "ADMISSION_PREP", "Documents",
            "Check official reporting instructions for your programme and prepare the requested documents.", now),
        task("Sign in to LPU UMS", "BEFORE_FIRST_DAY", "Portals",
            "Use the official LPU UMS link in CampusStart to check your student account.", now),
        task("Check your timetable and induction schedule", "FIRST_WEEK", "Academics",
            "Confirm your timetable in UMS and follow the university's induction notices.", now)
    )

    private fun task(title: String, phase: String, category: String, description: String, now: Long) =
        CampusTask(
            title = title,
            locationTag = "LPU campus",
            latitude = CAMPUS_LAT,
            longitude = CAMPUS_LNG,
            universityId = ID,
            phase = phase,
            category = category,
            description = description,
            updatedAtMillis = now
        )

    fun events(now: Long) = listOf(
        EventEntity(
            eventId = "lpu-demo-welcome",
            universityId = ID,
            title = "Campus orientation workshop (Sample)",
            description = "Practice bookmarking an event and setting a reminder. Check UMS for actual induction dates.",
            category = "Workshops",
            startTimeMillis = now + 2 * DAY_MILLIS,
            endTimeMillis = now + 2 * DAY_MILLIS + 3_600_000,
            venue = "LPU campus (sample venue)",
            organizer = "CampusStart Demo"
        )
    )

    fun announcements(now: Long) = listOf(
        AnnouncementEntity(
            announcementId = "lpu-demo-welcome-notice",
            universityId = ID,
            title = "Finding your academic updates (Sample)",
            body = "Check the official LPU UMS for your timetable and academic updates.",
            category = "University announcements",
            publishedBy = "CampusStart Demo",
            publishedAtMillis = now,
            isOfficial = false
        )
    )

    fun academicItems(now: Long) = listOf(
        AcademicItemEntity(
            itemId = "lpu-demo-class",
            universityId = ID,
            itemType = "CLASS",
            subjectName = "Programming fundamentals",
            title = "Programming fundamentals (Sample)",
            dayOfWeek = "Monday",
            startTime = "09:00 AM",
            endTime = "10:00 AM",
            room = "Demo classroom"
        ),
        AcademicItemEntity(
            itemId = "lpu-demo-assignment",
            universityId = ID,
            itemType = "ASSIGNMENT",
            subjectName = "Programming fundamentals",
            title = "Programming practice worksheet (Sample)",
            dueAtMillis = now + 3 * DAY_MILLIS
        ),
        AcademicItemEntity(
            itemId = "lpu-demo-exam",
            universityId = ID,
            itemType = "EXAM",
            subjectName = "Programming fundamentals",
            title = "Programming practice exam (Sample)",
            dueAtMillis = now + 7 * DAY_MILLIS
        ),
        AcademicItemEntity(
            itemId = "lpu-demo-note",
            universityId = ID,
            itemType = "NOTE",
            subjectName = "Programming fundamentals",
            title = "Preparing for class (Sample)",
            notes = "Review your notes and check UMS for course materials."
        )
    )

    fun faqs(now: Long) = listOf(
        FaqCacheEntity(
            faqId = "lpu-faq-portal",
            universityId = ID,
            category = "Portals",
            question = "How do I access LPU UMS and check my timetable?",
            answer = "Open the LPU UMS at $PORTAL_URL. LPU's LMS provides timetable, attendance, and assignment information.",
            sourceTitle = "LPU UMS / LMS",
            updatedAtMillis = now
        ),
        FaqCacheEntity(
            faqId = "lpu-faq-library",
            universityId = ID,
            category = "Library",
            question = "Where can I find LPU library resources?",
            answer = "See LPU's library page at $LIBRARY_URL for catalogues and remote access information.",
            sourceTitle = "LPU Libraries",
            updatedAtMillis = now
        ),
        FaqCacheEntity(
            faqId = "lpu-faq-support",
            universityId = ID,
            category = "Support",
            question = "How do I contact LPU admissions?",
            answer = "Email admissions@lpu.co.in or see LPU's contact page at $CONTACT_URL.",
            sourceTitle = "LPU Contact Us",
            updatedAtMillis = now
        )
    )
}
