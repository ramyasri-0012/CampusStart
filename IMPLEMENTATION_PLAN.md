# CampusStart 2.0 — Prioritized Implementation Plan

This roadmap executes the 14 required phases sequentially. Each phase ends with a full build, test run, and verification before advancing.

---

## Phase 1: Existing Project Audit & Immediate Hygiene *(Current Phase)*
- [x] Inspect Gradle, version catalog, manifest, Room, repository, ViewModel, Compose screens, and tests.
- [x] Run baseline `testDebugUnitTest` and `compileDebugAndroidTestKotlin`.
- [x] Produce documentation suite (`PROJECT_AUDIT.md`, `ARCHITECTURE.md`, `IMPLEMENTATION_PLAN.md`, `FIREBASE_SETUP.md`, `DATABASE_SCHEMA.md`, `SECURITY.md`, `TESTING_PLAN.md`, `README.md`).
- [ ] Fix immediate baseline defects before Phase 2 feature work:
  - Align `ExampleInstrumentedTest.kt` with `applicationId = "com.chetan.campusstart"`.
  - Unify `app/build.gradle.kts` dependencies with `gradle/libs.versions.toml`.
  - Replace hardcoded dummy Maps API key in `AndroidManifest.xml` with `${MAPS_API_KEY}` placeholder.

## Phase 2: Foundation (Design System, Hilt, Navigation, Room v2, Core UI Components)
- Add Hilt, DataStore, WorkManager, Coil, Media3, Material Icons Extended, and Coroutines Test to `libs.versions.toml`.
- Create `CampusStartApp` (`@HiltAndroidApp`), Hilt DI modules, and repository interfaces.
- Upgrade Material 3 theme (`Theme.kt`, `Color.kt`, `Type.kt`) with Light/Dark/System support, accessible typography scaling, and vector icons (removing emoji placeholders).
- Implement shared UI state primitives (`LoadingSkeleton`, `EmptyStateView`, `ErrorStateView`, `OfflineBanner`).
- Set up type-safe Navigation Compose (`Routes.kt`) with 5-tab bottom navigation (`Home`, `Explore`, `Events`, `AI Assistant`, `Profile`) + drawer/secondary routes.
- Upgrade `CampusDatabase` to version 2 with `exportSchema = true` and `Migration(1, 2)`.
- Fix `SplashScreen` loading race condition and `CampusMapScreen` lazy permission handling.

## Phase 3: Firebase Integration & Cloud Functions Scaffold
- Add Firebase BOM (`firebase-auth`, `firebase-firestore`, `firebase-storage`, `firebase-messaging`, `firebase-appcheck-playintegrity`, `firebase-appcheck-debug`, `firebase-functions`) and Google Services plugin (with documented placeholder-safe setup so demo mode still builds cleanly before `google-services.json` is added).
- Implement `AuthRepository` (Email/Password, Google/Institutional sign-in hook, Guest/Demo mode, Account deletion request).
- Author `firebase/firestore.rules`, `firebase/storage.rules`, `firebase/firestore.indexes.json`, and `firebase/functions/` (TypeScript Cloud Functions scaffold).

## Phase 4: Multi-University Foundation & Demo Dataset
- Implement `University`, `Department`, `Course`, and `AppConfiguration` models, Room entities, DAOs, and Firestore sources.
- Create **Demo Mode** seed pack with multiple distinct sample universities (explicitly labeled as demo universities with no false official affiliation) so faculty/evaluators can test university switching immediately.
- Build `UniversitySelectionScreen` with search, branding preview, and university switching with strict `universityId` data isolation.

## Phase 5: Complete Home Dashboard & Smart Search
- Build adaptive `HomeScreen` dashboard:
  - Personalized welcome, student avatar, selected university branding & cover banner, intro video shortcut.
  - Global Smart Search bar across buildings, departments, events, notices, FAQs, services.
  - AI Assistant & Campus Explorer quick cards, onboarding progress ring, upcoming events, important notices, academic reminders, emergency SOS shortcut, recently viewed locations.
- Preserve existing checklist quick access and helpline dialer integration.

## Phase 6: Campus Discovery, Virtual Tour & Smart Campus Explorer
- Build `CampusDiscoveryScreen` (university history, vision & mission, departments, Media3 video player with controls, photo gallery/carousel, virtual tour stops, facility details).
- Wire and upgrade `CampusMapScreen` → `CampusExplorerScreen`:
  - Map view (Google Maps SDK) + List view toggle.
  - Category filters (Departments, Labs, Libraries, Hostels, Canteens, Medical, Sports, Parking, Bus Stops, Admin, ATMs, Emergency).
  - Search, marker info windows, location detail sheet, distance estimation, Google Maps directions intent, favorites, recently viewed, and on-demand location permission.

## Phase 7: Smart Student Onboarding
- Upgrade existing `OnboardingScreen` and checklist into a 3-stage personalized onboarding system:
  1. **Admission Preparation** (process, required documents, course/dept info, contacts).
  2. **Before First Day** (documents checklist, fees, hostel, transport, portal setup).
  3. **First-Week Guide** (classrooms, faculty, library, timetable, rules, facilities).
- Persist task completion and saved instructions in Room; sync to Firestore when online; preserve user custom milestones & WorkManager reminders.

## Phase 8: Campus News, Events & Academic Companion
- Implement `EventsScreen`, `EventDetailScreen`, `AnnouncementsScreen` (Digital Notice Board): categories, filters, search, bookmarks, external registration link handling, Android Calendar intent, WorkManager reminders, FCM topic subscription.
- Implement `AcademicCompanionScreen`: weekly/daily timetable, subjects, assignment tracker & deadlines, exam timetable, academic calendar, personal notes, resource links, WorkManager study reminders (without fabricating official attendance/grades).

## Phase 9: Secure Campus AI Assistant (Gemini + RAG)
- Implement TypeScript Cloud Function `askCampusAssistant`:
  - Verifies Firebase Auth + App Check + rate limit.
  - Retrieves university-specific `aiKnowledgeDocuments`, `faqs`, `campusLocations`, and `events` matching `universityId`.
  - Calls Google Gemini API server-side with strict grounding instructions (distinguish verified campus facts vs general guidance, cite sources, admit when unknown, never fabricate dates/fees/policies).
  - Supports English, Telugu (`te`), and Hindi (`hi`).
- Build native Compose `AiAssistantScreen` & `AiChatHistoryScreen`: suggested prompts, typing/loading indicator, copy answer, thumbs up/down feedback, clear/retry, offline cached FAQ fallback banner.

## Phase 10: Student Support & Extra Campus Features
- **Student Support Centre:** Categories (Academic, IT, Hostel, Transport, Library, Admin, Medical), SOS emergency contacts, FAQs, ticket submission with confirmed delivery status & tracking, feedback submission.
- **Campus Marketplace:** Student-to-student approved listings (books, notes, stationery, accessories), images, seller contact options, report listing, moderation rules (no unintegrated payments).
- **Lost & Found:** Lost/found reporting with category, location, date, photo, status, privacy-safe claim flow.
- **Campus Clubs & Communities:** Technical, cultural, sports clubs, events, membership requests, announcements.
- **Campus Food Guide:** Canteens/outlets, veg/non-veg filters, timings, verified menu items, ratings.
- **Career & Placement Hub:** Announcements, internships/jobs, eligibility, deadlines, prep/coding resources (no fake placements/guarantees).

## Phase 11: Student Profile, Settings & Modular Admin Console
- Complete `ProfileScreen` (editable profile, digital student pass, saved events, favorite locations, saved resources, onboarding progress).
- Complete `SettingsScreen` (language EN/TE/HI, Light/Dark/System theme, notification toggles, privacy & data controls, accessibility font scale/high contrast, offline cache management, Privacy Policy, Terms, Logout, Account Deletion workflow).
- Modular `AdminDashboardScreen` (server-enforced role check for `faculty`, `university_admin`, `super_admin`): manage university profile, departments, locations, media, events, notices, FAQs, support tickets, marketplace/lost-and-found moderation, clubs, feedback.

## Phase 12: Offline Mode & Background Synchronization
- Implement WorkManager periodic & on-demand sync (`SyncWorker`) with idempotent upsert/conflict resolution (`updatedAt` timestamps & sync queue for offline mutations like onboarding progress, personal tasks, drafts).
- Display clear `Offline` / `Last synced` / `Cached data` indicators across screens.

## Phase 13: Testing & Optimization
- Expand JUnit 4 unit tests (ViewModels with fake repos, Repositories, Room DAOs with in-memory DB, validation, onboarding %, sync conflict logic).
- Expand Compose UI tests (Auth/Demo entry, University selection, Bottom nav, Explorer, Events, AI Chat, Profile, Settings) across phone and tablet window sizes.
- Run integration tests against Firebase Emulator Suite + offline/online toggles; profile memory, recompositions, and startup time.

## Phase 14: Google Play Store Readiness
- Configure release build (`isMinifyEnabled = true`, `isShrinkResources = true`, ProGuard/R8 rules, AAB output, version management).
- Add Android 12+ SplashScreen API + adaptive icon polish.
- Finalize `PRIVACY_POLICY.md`, Data Safety declaration table, permission justifications, and Play Store release checklist.
