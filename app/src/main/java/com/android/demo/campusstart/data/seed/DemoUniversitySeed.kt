package com.android.demo.campusstart.data.seed

import com.android.demo.campusstart.data.local.CampusTask
import com.android.demo.campusstart.data.local.entity.AcademicItemEntity
import com.android.demo.campusstart.data.local.entity.AnnouncementEntity
import com.android.demo.campusstart.data.local.entity.CampusLocationEntity
import com.android.demo.campusstart.data.local.entity.DepartmentEntity
import com.android.demo.campusstart.data.local.entity.EventEntity
import com.android.demo.campusstart.data.local.entity.FaqCacheEntity
import com.android.demo.campusstart.data.local.entity.UniversityEntity

/**
 * Provides clearly labeled sample/demo university datasets for evaluation and offline demonstration.
 * Does not claim official affiliation with any real university.
 */
object DemoUniversitySeed {

    const val AURORA_ID = "demo-aurora-tech"
    const val VERITAS_ID = "demo-veritas-univ"

    fun universities(now: Long = System.currentTimeMillis()): List<UniversityEntity> = listOf(
        UniversityEntity(
            universityId = AURORA_ID,
            name = "Aurora Institute of Technology (Demo)",
            shortName = "AIT Demo",
            logoUrl = "",
            coverImageUrl = "",
            introVideoUrl = "",
            description = "A sample engineering and applied sciences university workspace for demonstrating CampusStart 2.0 multi-campus features.",
            history = "Created as a comprehensive demonstration campus featuring engineering blocks, central research library, innovation labs, hostels, and student amenities.",
            vision = "Empower students with transparent campus navigation, guided onboarding, and accessible academic resources.",
            mission = "Connect every student from admission day through graduation with unified digital campus services.",
            website = "https://example.edu/aurora-demo",
            address = "Demo Knowledge Park, Innovation Avenue, Campus Sector 1",
            supportEmail = "support-demo@example.edu",
            emergencyPhone = "18001805522",
            portalUrl = "https://example.edu/aurora-demo/portal",
            centerLat = 16.8123,
            centerLng = 81.2634,
            brandPrimaryHex = 0xFF1E3A8A,
            brandSecondaryHex = 0xFF0D9488,
            isDemo = true,
            updatedAtMillis = now
        ),
        UniversityEntity(
            universityId = VERITAS_ID,
            name = "Veritas Global University (Demo)",
            shortName = "VGU Demo",
            logoUrl = "",
            coverImageUrl = "",
            introVideoUrl = "",
            description = "A second sample multidisciplinary university workspace demonstrating strict tenant data isolation when switching campuses.",
            history = "Designed to showcase how CampusStart adapts branding, campus map coordinates, events, notices, and AI context per university.",
            vision = "Foster collaborative discovery across sciences, arts, business, and technology.",
            mission = "Deliver seamless student onboarding, campus discovery, and support services.",
            website = "https://example.edu/veritas-demo",
            address = "Demo Heritage Campus, North Academic Boulevard",
            supportEmail = "helpdesk-vgu-demo@example.edu",
            emergencyPhone = "112",
            portalUrl = "https://example.edu/veritas-demo/portal",
            centerLat = 17.4401,
            centerLng = 78.3489,
            brandPrimaryHex = 0xFF0F766E,
            brandSecondaryHex = 0xFFD97706,
            isDemo = true,
            updatedAtMillis = now
        )
    )

    fun departments(): List<DepartmentEntity> = listOf(
        DepartmentEntity(
            departmentId = "ait-cse",
            universityId = AURORA_ID,
            name = "Computer Science & Engineering",
            code = "CSE",
            hodName = "Dr. A. Sharma (Sample)",
            buildingName = "Turing Academic Block",
            description = "Focuses on algorithms, distributed systems, AI/ML, cybersecurity, and software engineering.",
            coursesCsv = "B.Tech CSE,M.Tech AI & Data Science,B.Tech Cyber Security",
            contactEmail = "cse-demo@example.edu"
        ),
        DepartmentEntity(
            departmentId = "ait-ece",
            universityId = AURORA_ID,
            name = "Electronics & Communication",
            code = "ECE",
            hodName = "Dr. R. Nair (Sample)",
            buildingName = "Maxwell Signal Block",
            description = "Covers VLSI, embedded systems, IoT, robotics, and wireless communication labs.",
            coursesCsv = "B.Tech ECE,M.Tech VLSI Design",
            contactEmail = "ece-demo@example.edu"
        ),
        DepartmentEntity(
            departmentId = "ait-mech",
            universityId = AURORA_ID,
            name = "Mechanical & Mechatronics",
            code = "MECH",
            hodName = "Dr. K. Reddy (Sample)",
            buildingName = "Workshop & Robotics Pavilion",
            description = "CAD/CAM, thermal engineering, autonomous systems, and additive manufacturing.",
            coursesCsv = "B.Tech Mechanical,B.Tech Robotics & Automation",
            contactEmail = "mech-demo@example.edu"
        ),
        DepartmentEntity(
            departmentId = "vgu-ds",
            universityId = VERITAS_ID,
            name = "School of Data & Computing",
            code = "SDC",
            hodName = "Prof. M. Iyer (Sample)",
            buildingName = "Ada Lovelace Center",
            description = "Interdisciplinary computing, statistical modeling, and cloud engineering.",
            coursesCsv = "B.Sc Data Science,M.Sc Computational Analytics,BCA Honors",
            contactEmail = "sdc-demo@example.edu"
        ),
        DepartmentEntity(
            departmentId = "vgu-mgmt",
            universityId = VERITAS_ID,
            name = "School of Business & Management",
            code = "SBM",
            hodName = "Prof. S. Kulkarni (Sample)",
            buildingName = "Founders Management Hall",
            description = "Finance, entrepreneurship, operations, and product management.",
            coursesCsv = "BBA Honors,MBA Tech Management",
            contactEmail = "sbm-demo@example.edu"
        )
    )

    fun locations(): List<CampusLocationEntity> = listOf(
        CampusLocationEntity(
            locationId = "ait-loc-admin",
            universityId = AURORA_ID,
            name = "Central Administration & Admissions Block",
            category = "ADMIN",
            description = "Document verification counters, student smart ID issuance, registrar office, and fee desk.",
            buildingCode = "Block A",
            floorInfo = "Ground & 1st Floor",
            openingHours = "9:00 AM - 5:00 PM (Mon-Sat, Sample)",
            facilitiesCsv = "Admissions Desk,ID Card Counter,Exam Cell,Wheelchair Ramp",
            contactPhone = "+910000000101",
            latitude = 16.8123,
            longitude = 81.2634
        ),
        CampusLocationEntity(
            locationId = "ait-loc-cse",
            universityId = AURORA_ID,
            name = "Turing CSE Block & AI Labs",
            category = "DEPARTMENT",
            description = "Computer Science classrooms, GPU computing lab, seminar hall, and faculty cabins.",
            buildingCode = "Block C",
            floorInfo = "4 Floors",
            openingHours = "8:00 AM - 7:00 PM (Sample)",
            facilitiesCsv = "High-Speed Wi-Fi,Smart Classrooms,Linux Lab,AI Research Lab",
            contactPhone = "+910000000102",
            latitude = 16.8129,
            longitude = 81.2627
        ),
        CampusLocationEntity(
            locationId = "ait-loc-lib",
            universityId = AURORA_ID,
            name = "Central Knowledge Library",
            category = "LIBRARY",
            description = "Quiet reading halls, digital journal terminals, group study pods, and book lending desk.",
            buildingCode = "Block L",
            floorInfo = "3 Floors",
            openingHours = "8:00 AM - 10:00 PM (Sample)",
            facilitiesCsv = "Digital Catalog,Quiet Zone,Discussion Rooms,Printing Kiosk",
            contactPhone = "+910000000103",
            latitude = 16.8132,
            longitude = 81.2638
        ),
        CampusLocationEntity(
            locationId = "ait-loc-med",
            universityId = AURORA_ID,
            name = "Campus Medical & Wellness Center",
            category = "MEDICAL",
            description = "24/7 first-aid clinic, resident nurse, doctor consultation hours, and ambulance bay.",
            buildingCode = "Health Wing",
            floorInfo = "Ground Floor",
            openingHours = "24x7 Emergency / 9 AM - 6 PM OPD (Sample)",
            facilitiesCsv = "First Aid,Observation Beds,Ambulance Access,Counseling",
            contactPhone = "+910000000104",
            latitude = 16.8117,
            longitude = 81.2630
        ),
        CampusLocationEntity(
            locationId = "ait-loc-canteen",
            universityId = AURORA_ID,
            name = "Central Food Court & Cafeteria",
            category = "CANTEEN",
            description = "Multi-counter student dining hub with vegetarian, South/North Indian meals, and café.",
            buildingCode = "Student Plaza",
            floorInfo = "Ground Floor",
            openingHours = "7:30 AM - 9:30 PM (Sample)",
            facilitiesCsv = "Veg & Non-Veg Counters,Coffee Bar,Digital Payments,Seating 350+",
            latitude = 16.8120,
            longitude = 81.2643
        ),
        CampusLocationEntity(
            locationId = "ait-loc-hostel",
            universityId = AURORA_ID,
            name = "North Campus Student Hostels",
            category = "HOSTEL",
            description = "Furnished residence blocks with dining mess, study rooms, laundry, and warden office.",
            buildingCode = "Hostel H1-H3",
            floorInfo = "5 Floors",
            openingHours = "24x7 Resident Access (Sample)",
            facilitiesCsv = "Wi-Fi,Common Study Room,Dining Mess,24x7 Security",
            latitude = 16.8138,
            longitude = 81.2646
        ),
        CampusLocationEntity(
            locationId = "ait-loc-sports",
            universityId = AURORA_ID,
            name = "Outdoor Sports Complex & Indoor Arena",
            category = "SPORTS",
            description = "Cricket/football ground, basketball courts, badminton arena, and student gymnasium.",
            buildingCode = "Arena S1",
            floorInfo = "Ground Level",
            openingHours = "5:30 AM - 9:00 PM (Sample)",
            facilitiesCsv = "Gym,Badminton,Basketball,Running Track",
            latitude = 16.8112,
            longitude = 81.2648
        ),
        CampusLocationEntity(
            locationId = "ait-loc-bus",
            universityId = AURORA_ID,
            name = "Main Gate Bus Bay & EV Parking",
            category = "BUS_STOP",
            description = "University shuttle boarding point, route schedule board, and student two-wheeler parking.",
            buildingCode = "Gate 1",
            floorInfo = "Ground",
            openingHours = "6:30 AM - 8:30 PM (Sample)",
            facilitiesCsv = "Bus Bays,Route Info Board,EV Charging,ATM Nearby",
            latitude = 16.8114,
            longitude = 81.2623
        ),
        CampusLocationEntity(
            locationId = "ait-loc-atm",
            universityId = AURORA_ID,
            name = "Campus ATM & Banking Kiosk",
            category = "ATM",
            description = "24-hour ATM kiosk near the Main Gate Plaza.",
            buildingCode = "Gate Plaza",
            floorInfo = "Ground",
            openingHours = "24 Hours (Sample)",
            facilitiesCsv = "Cash Withdrawal,UPI Passbook Kiosk",
            latitude = 16.8116,
            longitude = 81.2626
        ),
        CampusLocationEntity(
            locationId = "ait-loc-auditorium",
            universityId = AURORA_ID,
            name = "Convocation & Main Auditorium",
            category = "ADMIN",
            description = "1,200-seat air-conditioned auditorium for induction, hackathons, and cultural fests.",
            buildingCode = "Auditorium",
            floorInfo = "Main Hall",
            openingHours = "Event Schedule (Sample)",
            facilitiesCsv = "AV Projection,Accessible Seating,Green Rooms",
            latitude = 16.8126,
            longitude = 81.2641
        ),
        // Second Demo University (Veritas) Locations
        CampusLocationEntity(
            locationId = "vgu-loc-hub",
            universityId = VERITAS_ID,
            name = "Veritas Central Commons & Welcome Center",
            category = "ADMIN",
            description = "Admissions support, student services desk, and visitor reception.",
            buildingCode = "Commons 1",
            floorInfo = "Ground Floor",
            openingHours = "9:00 AM - 5:30 PM (Sample)",
            facilitiesCsv = "Admissions,Registrar,Campus Tour Desk",
            latitude = 17.4401,
            longitude = 78.3489
        ),
        CampusLocationEntity(
            locationId = "vgu-loc-sdc",
            universityId = VERITAS_ID,
            name = "Ada Lovelace Computing Center",
            category = "LAB",
            description = "Cloud computing studio, data visualization lab, and student maker space.",
            buildingCode = "Tech Tower",
            floorInfo = "Floors 1-4",
            openingHours = "8:00 AM - 9:00 PM (Sample)",
            facilitiesCsv = "Maker Space,Cloud Lab,Seminar Suites",
            latitude = 17.4410,
            longitude = 78.3496
        ),
        CampusLocationEntity(
            locationId = "vgu-loc-lib",
            universityId = VERITAS_ID,
            name = "Veritas Digital Research Library",
            category = "LIBRARY",
            description = "24/7 reading atrium during exam weeks, media archive, and research commons.",
            buildingCode = "Atrium L1",
            floorInfo = "2 Floors",
            openingHours = "8:00 AM - 11:00 PM (Sample)",
            facilitiesCsv = "Research Pods,Digital Media,Print Center",
            latitude = 17.4394,
            longitude = 78.3481
        ),
        CampusLocationEntity(
            locationId = "vgu-loc-med",
            universityId = VERITAS_ID,
            name = "Veritas Health & Emergency Post",
            category = "EMERGENCY",
            description = "On-campus medical assistance and campus security control room.",
            buildingCode = "Care Point",
            floorInfo = "Ground",
            openingHours = "24 Hours (Sample)",
            facilitiesCsv = "First Aid,Security Dispatch,Ambulance",
            latitude = 17.4397,
            longitude = 78.3499
        )
    )

    fun onboardingTasks(universityId: String, now: Long = System.currentTimeMillis()): List<CampusTask> {
        if (universityId == LpuDemoSeed.ID) return LpuDemoSeed.onboardingTasks(now)

        val isAurora = universityId == AURORA_ID
        val baseLat = if (isAurora) 16.8123 else 17.4401
        val baseLng = if (isAurora) 81.2634 else 78.3489
        val prefix = if (isAurora) "AIT" else "VGU"

        return listOf(
            CampusTask(
                title = "[$prefix] Verify Original Certificates & Marksheets",
                locationTag = "Admission Prep • Admin Block",
                latitude = baseLat,
                longitude = baseLng,
                universityId = universityId,
                phase = "ADMISSION_PREP",
                category = "Documents",
                description = "Carry original academic transcripts, ID proof, and 4 passport photos.",
                updatedAtMillis = now
            ),
            CampusTask(
                title = "[$prefix] Submit Anti-Ragging Undertaking",
                locationTag = "Admission Prep • Student Welfare",
                latitude = baseLat + 0.0002,
                longitude = baseLng - 0.0002,
                universityId = universityId,
                phase = "ADMISSION_PREP",
                category = "Documents",
                description = "Complete the online affidavit and save the confirmation PDF.",
                updatedAtMillis = now
            ),
            CampusTask(
                title = "[$prefix] Review Fee Receipt & Scholarship Docs",
                locationTag = "Admission Prep • Accounts Desk",
                latitude = baseLat - 0.0001,
                longitude = baseLng + 0.0001,
                universityId = universityId,
                phase = "ADMISSION_PREP",
                category = "Documents",
                description = "Keep digital and printed copies of admission fee receipts ready.",
                updatedAtMillis = now
            ),
            CampusTask(
                title = "[$prefix] Collect Smart Student ID Card",
                locationTag = "Before First Day • ID Counter",
                latitude = baseLat,
                longitude = baseLng + 0.0003,
                universityId = universityId,
                phase = "BEFORE_FIRST_DAY",
                category = "Documents",
                description = "Used for library checkouts, lab access, and campus entry.",
                updatedAtMillis = now
            ),
            CampusTask(
                title = "[$prefix] Activate University Email & Portal",
                locationTag = "Before First Day • IT Helpdesk",
                latitude = baseLat + 0.0004,
                longitude = baseLng - 0.0004,
                universityId = universityId,
                phase = "BEFORE_FIRST_DAY",
                category = "Portals",
                description = "Sign in to the LMS, exam portal, and campus Wi-Fi onboarding.",
                updatedAtMillis = now
            ),
            CampusTask(
                title = "[$prefix] Confirm Hostel or Bus Route Pass",
                locationTag = "Before First Day • Transport/Hostel Cell",
                latitude = baseLat + 0.0012,
                longitude = baseLng + 0.0008,
                universityId = universityId,
                phase = "BEFORE_FIRST_DAY",
                category = "Campus",
                description = "Check assigned hostel block or morning shuttle boarding point.",
                updatedAtMillis = now
            ),
            CampusTask(
                title = "[$prefix] Locate Classrooms & Meet Faculty Mentor",
                locationTag = "First Week • Department Office",
                latitude = baseLat + 0.0006,
                longitude = baseLng - 0.0007,
                universityId = universityId,
                phase = "FIRST_WEEK",
                category = "Academics",
                description = "Confirm timetable room numbers and mentor consultation hours.",
                updatedAtMillis = now
            ),
            CampusTask(
                title = "[$prefix] Activate Central Library Membership",
                locationTag = "First Week • Central Library",
                latitude = baseLat + 0.0009,
                longitude = baseLng + 0.0004,
                universityId = universityId,
                phase = "FIRST_WEEK",
                category = "Academics",
                description = "Enable textbook borrowing and remote journal access.",
                updatedAtMillis = now
            ),
            CampusTask(
                title = "[$prefix] Attend Induction & Explore Clubs",
                locationTag = "First Week • Auditorium",
                latitude = baseLat + 0.0003,
                longitude = baseLng + 0.0007,
                universityId = universityId,
                phase = "FIRST_WEEK",
                category = "Campus",
                description = "Learn campus guidelines and meet student technical & cultural clubs.",
                updatedAtMillis = now
            )
        )
    }

    fun events(now: Long = System.currentTimeMillis()): List<EventEntity> {
        val day = 86_400_000L
        return listOf(
            EventEntity(
                eventId = "ait-evt-1",
                universityId = AURORA_ID,
                title = "Freshers Induction & Campus Orientation (Sample)",
                description = "Welcome address by academic leadership, safety briefing, and guided campus tour for new admits.",
                category = "Seminars",
                startTimeMillis = now + 2 * day,
                endTimeMillis = now + 2 * day + 10_800_000L,
                venue = "Convocation & Main Auditorium",
                organizer = "Office of Student Affairs",
                registrationUrl = "https://example.edu/aurora-demo/events/induction",
                eligibility = "All Newly Admitted Students",
                contactInfo = "studentaffairs-demo@example.edu"
            ),
            EventEntity(
                eventId = "ait-evt-2",
                universityId = AURORA_ID,
                title = "CampusHack 24-Hour Smart Campus Hackathon (Sample)",
                description = "Build innovative software or IoT solutions for campus sustainability and student productivity.",
                category = "Hackathons",
                startTimeMillis = now + 5 * day,
                endTimeMillis = now + 6 * day,
                venue = "Turing CSE Block - Innovation Hall",
                organizer = "Developer Student Chapter",
                registrationUrl = "https://example.edu/aurora-demo/events/campushack",
                eligibility = "UG & PG Students (Teams of 2-4)",
                contactInfo = "codingclub-demo@example.edu"
            ),
            EventEntity(
                eventId = "ait-evt-3",
                universityId = AURORA_ID,
                title = "Resume & Technical Interview Prep Workshop (Sample)",
                description = "Hands-on session covering DSA preparation, project portfolios, and internship readiness.",
                category = "Placement events",
                startTimeMillis = now + 8 * day,
                endTimeMillis = now + 8 * day + 7_200_000L,
                venue = "Central Library Seminar Room",
                organizer = "Career & Placement Cell",
                eligibility = "All Branches",
                contactInfo = "placements-demo@example.edu"
            ),
            EventEntity(
                eventId = "ait-evt-4",
                universityId = AURORA_ID,
                title = "Inter-Department Athletics & Basketball Meet (Sample)",
                description = "Annual freshers sports showcase and club trials across track and court events.",
                category = "Sports",
                startTimeMillis = now + 10 * day,
                endTimeMillis = now + 10 * day + 14_400_000L,
                venue = "Outdoor Sports Complex",
                organizer = "Sports Council",
                eligibility = "Open to All Students",
                contactInfo = "sports-demo@example.edu"
            ),
            EventEntity(
                eventId = "vgu-evt-1",
                universityId = VERITAS_ID,
                title = "Veritas Global Welcome & Design Thinking Jam (Sample)",
                description = "Collaborative problem-solving workshop for incoming Veritas undergraduate and graduate cohorts.",
                category = "Workshops",
                startTimeMillis = now + 3 * day,
                endTimeMillis = now + 3 * day + 10_800_000L,
                venue = "Veritas Central Commons",
                organizer = "Veritas Innovation Guild",
                eligibility = "First-Year Students",
                contactInfo = "guild-vgu-demo@example.edu"
            )
        )
    }

    fun announcements(now: Long = System.currentTimeMillis()): List<AnnouncementEntity> {
        val hour = 3_600_000L
        return listOf(
            AnnouncementEntity(
                announcementId = "ait-ann-1",
                universityId = AURORA_ID,
                title = "Sample Notice: Semester Course Registration Window",
                body = "Students should verify elective preferences with their faculty mentor before completing registration on the demo student portal.",
                category = "Academic notices",
                publishedBy = "Office of Academic Affairs (Demo)",
                publishedAtMillis = now - 4 * hour
            ),
            AnnouncementEntity(
                announcementId = "ait-ann-2",
                universityId = AURORA_ID,
                title = "Sample Notice: Central Library Extended Hours",
                body = "Central Knowledge Library reading halls will remain open until 10:00 PM Monday through Saturday with student ID access.",
                category = "University announcements",
                publishedBy = "Central Library Administration (Demo)",
                publishedAtMillis = now - 26 * hour
            ),
            AnnouncementEntity(
                announcementId = "ait-ann-3",
                universityId = AURORA_ID,
                title = "Sample Notice: CSE Lab Batch Allocation Published",
                body = "First-year CSE laboratory batch lists are posted at Turing Block notice board and the LMS portal.",
                category = "Department notices",
                departmentId = "ait-cse",
                publishedBy = "Department of CSE (Demo)",
                publishedAtMillis = now - 52 * hour
            ),
            AnnouncementEntity(
                announcementId = "vgu-ann-1",
                universityId = VERITAS_ID,
                title = "Sample Notice: Veritas Student ID & Portal Onboarding",
                body = "New students can collect smart IDs at Veritas Central Commons during weekday office hours.",
                category = "University announcements",
                publishedBy = "Veritas Registrar (Demo)",
                publishedAtMillis = now - 8 * hour
            )
        )
    }

    fun academicItems(universityId: String, now: Long = System.currentTimeMillis()): List<AcademicItemEntity> {
        val day = 86_400_000L
        val prefix = if (universityId == AURORA_ID) "CS" else "DS"
        return listOf(
            AcademicItemEntity(
                itemId = "$universityId-cls-1",
                universityId = universityId,
                itemType = "CLASS",
                subjectCode = "${prefix}101",
                subjectName = "Data Structures & Algorithms",
                title = "Lecture: Trees & Graph Traversal",
                dayOfWeek = "Monday",
                startTime = "09:00 AM",
                endTime = "10:00 AM",
                room = "Turing Hall 204"
            ),
            AcademicItemEntity(
                itemId = "$universityId-cls-2",
                universityId = universityId,
                itemType = "CLASS",
                subjectCode = "${prefix}104",
                subjectName = "Operating Systems Lab",
                title = "Practical: Process Scheduling",
                dayOfWeek = "Tuesday",
                startTime = "02:00 PM",
                endTime = "04:00 PM",
                room = "Systems Lab 2"
            ),
            AcademicItemEntity(
                itemId = "$universityId-cls-3",
                universityId = universityId,
                itemType = "CLASS",
                subjectCode = "${prefix}108",
                subjectName = "Database Management Systems",
                title = "Lecture: Normalization & Indexing",
                dayOfWeek = "Wednesday",
                startTime = "10:30 AM",
                endTime = "11:30 AM",
                room = "Room 302"
            ),
            AcademicItemEntity(
                itemId = "$universityId-asg-1",
                universityId = universityId,
                itemType = "ASSIGNMENT",
                subjectCode = "${prefix}101",
                subjectName = "Data Structures & Algorithms",
                title = "Lab Sheet 2: Balanced Search Trees (Sample Task)",
                dueAtMillis = now + 3 * day,
                isCompleted = false,
                notes = "Submit Kotlin/C++ implementation via LMS before 11:59 PM."
            ),
            AcademicItemEntity(
                itemId = "$universityId-exm-1",
                universityId = universityId,
                itemType = "EXAM",
                subjectCode = "${prefix}101",
                subjectName = "Data Structures & Algorithms",
                title = "Sample Mid-Term Practice Schedule",
                dayOfWeek = "Friday",
                startTime = "10:00 AM",
                endTime = "12:00 PM",
                room = "Exam Hall B (Demo)",
                dueAtMillis = now + 14 * day
            ),
            AcademicItemEntity(
                itemId = "$universityId-note-1",
                universityId = universityId,
                itemType = "NOTE",
                subjectCode = "${prefix}108",
                subjectName = "Database Management Systems",
                title = "Personal Study Note: ACID & B+ Trees",
                notes = "Review transaction isolation levels and composite index ordering before lab quiz."
            )
        )
    }

    fun faqs(now: Long = System.currentTimeMillis()): List<FaqCacheEntity> = listOf(
        FaqCacheEntity(
            faqId = "ait-faq-1",
            universityId = AURORA_ID,
            category = "Departments",
            question = "Where is the computer science department?",
            answer = "In the Aurora Demo Campus, the Computer Science & Engineering (CSE) department is located in Turing Academic Block (Block C), near the Central Knowledge Library.",
            sourceTitle = "Campus Explorer • Turing CSE Block",
            updatedAtMillis = now
        ),
        FaqCacheEntity(
            faqId = "ait-faq-2",
            universityId = AURORA_ID,
            category = "Portals",
            question = "How do I access the university portal?",
            answer = "Activate your institutional email at the IT Helpdesk, then sign in to your university student portal (demo link: https://example.edu/aurora-demo/portal) using your student registration number.",
            sourceTitle = "IT Onboarding Guide (Demo)",
            updatedAtMillis = now
        ),
        FaqCacheEntity(
            faqId = "ait-faq-3",
            universityId = AURORA_ID,
            category = "Admissions",
            question = "What documents are required for admission?",
            answer = "Typically you need original 10th & 12th/diploma marksheets, transfer/migration certificate, government photo ID, admission allotment letter, passport photos, and the anti-ragging affidavit. Always confirm exact checklist items with your university Admissions Office.",
            sourceTitle = "Admissions Prep Checklist (Demo)",
            updatedAtMillis = now
        ),
        FaqCacheEntity(
            faqId = "ait-faq-4",
            universityId = AURORA_ID,
            category = "Facilities",
            question = "Where is the central library?",
            answer = "Central Knowledge Library is in Block L adjacent to the Turing CSE Block. Sample hours are 8:00 AM to 10:00 PM.",
            sourceTitle = "Campus Explorer • Central Knowledge Library",
            updatedAtMillis = now
        ),
        FaqCacheEntity(
            faqId = "ait-faq-5",
            universityId = AURORA_ID,
            category = "Academics",
            question = "How do I register for a semester?",
            answer = "Meet your department faculty mentor to finalize electives, ensure fee clearance, and submit your course registration through the student academic portal within the announced window.",
            sourceTitle = "Academic Onboarding Guide (Demo)",
            updatedAtMillis = now
        ),
        FaqCacheEntity(
            faqId = "ait-faq-6",
            universityId = AURORA_ID,
            category = "Hostels",
            question = "What are the hostel facilities?",
            answer = "North Campus Hostels (H1-H3) provide furnished rooms, campus Wi-Fi, dining mess, common study rooms, laundry access, and 24x7 security.",
            sourceTitle = "Campus Explorer • North Campus Hostels",
            updatedAtMillis = now
        ),
        FaqCacheEntity(
            faqId = "ait-faq-7",
            universityId = AURORA_ID,
            category = "Academics",
            question = "Where can I find the examination timetable?",
            answer = "Official exam timetables are published by the Exam Cell on the Digital Notice Board and the university portal. Check the Academic Companion and Notices screen for verified updates.",
            sourceTitle = "Exam Cell Notice Info (Demo)",
            updatedAtMillis = now
        ),
        FaqCacheEntity(
            faqId = "ait-faq-8",
            universityId = AURORA_ID,
            category = "Medical",
            question = "Where is the medical centre?",
            answer = "The Campus Medical & Wellness Center is located in the Health Wing (Ground Floor) with 24x7 first-aid and emergency ambulance support.",
            sourceTitle = "Campus Explorer • Medical Center",
            updatedAtMillis = now
        ),
        FaqCacheEntity(
            faqId = "ait-faq-9",
            universityId = AURORA_ID,
            category = "Support",
            question = "How can I contact student support?",
            answer = "Open the Student Support Center from the Home dashboard to raise a support ticket (Academic, IT, Hostel, Transport, Library, Admin) or tap one-tap helpline dialing.",
            sourceTitle = "Student Support Directory",
            updatedAtMillis = now
        ),
        FaqCacheEntity(
            faqId = "ait-faq-10",
            universityId = AURORA_ID,
            category = "Careers",
            question = "What are the university's placement services?",
            answer = "The Career & Placement Hub lists internship notices, preparation workshops, coding practice resources, and eligibility guidelines shared by the Placement Cell.",
            sourceTitle = "Career & Placement Hub (Demo)",
            updatedAtMillis = now
        ),
        FaqCacheEntity(
            faqId = "vgu-faq-1",
            universityId = VERITAS_ID,
            category = "Departments",
            question = "Where is the computing department?",
            answer = "In Veritas Global University (Demo), the School of Data & Computing is in Ada Lovelace Computing Center (Tech Tower).",
            sourceTitle = "Veritas Campus Explorer (Demo)",
            updatedAtMillis = now
        ),
        FaqCacheEntity(
            faqId = "vgu-faq-2",
            universityId = VERITAS_ID,
            category = "Facilities",
            question = "Where is the central library and medical post?",
            answer = "Veritas Digital Research Library is in Atrium L1 (open 8:00 AM - 11:00 PM sample hours), and Veritas Health & Emergency Post is at Care Point.",
            sourceTitle = "Veritas Facilities Guide (Demo)",
            updatedAtMillis = now
        )
    )
}
