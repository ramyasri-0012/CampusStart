# CampusStart 2.0 — Testing & Verification Plan

## 1. Testing Strategy Overview
All features must be verified across three automated tiers plus device-size and network-condition matrix testing before release. Test results are only reported as passing when actually executed after the final edit of each phase.

---

## 2. Automated Test Tiers

### 2.1 Local Unit Tests (`app/src/test/`)
Fast JVM tests using JUnit 4, `kotlinx-coroutines-test`, Turbine (Flow assertions), and fake repositories:
- **ViewModel Tests:**
  - `CampusViewModel` / `OnboardingViewModel` (validation, progress calculation, event emission)
  - `UniversitySelectionViewModel` (switching active `universityId`, tenant isolation)
  - `HomeDashboardViewModel` (loading/success/offline/error states, search filtering)
  - `ExploreViewModel` (category filtering, favorites toggle, distance calculation)
  - `EventsViewModel` & `AcademicViewModel` (bookmarking, assignment completion, reminder scheduling)
  - `AiAssistantViewModel` (language switching EN/TE/HI, offline FAQ fallback, retry/clear/feedback)
  - `SupportViewModel`, `MarketplaceViewModel`, `AdminViewModel`
- **Repository & Domain Logic Tests:**
  - Multi-university query scoping (`universityId` filter enforcement)
  - Offline-first merge & conflict resolution (`updatedAt` comparison, sync queue idempotency)
  - Input validators (email, student ID, marketplace/ticket length, URL scheme safety)
- **Room DAO & Migration Tests (`MigrationTestHelper` / Robolectric or instrumented):**
  - `Migration(1, 2)` preserving existing `StudentProfile` and `CampusTask` rows without data loss.

### 2.2 Compose UI & Instrumentation Tests (`app/src/androidTest/`)
- `ExampleInstrumentedTest.kt`: Verify target package `com.chetan.campusstart`.
- `CampusUiTest.kt` & feature UI test suites (`createAndroidComposeRule` / `createComposeRule`):
  - Welcome & Auth / Demo Mode entry flow
  - University selection & switching
  - Bottom Navigation (`Home`, `Explore`, `Events`, `AI Assistant`, `Profile`)
  - Onboarding checklist completion & adding custom task
  - Campus Explorer map/list toggle & category chips
  - AI Assistant message send, suggested prompt click, copy & feedback actions
  - Events bookmarking & filter chips
  - Profile edit & Settings (Theme switch Light/Dark/System, Language, Accessibility font scale, Account deletion confirmation dialog)

### 2.3 Integration Tests (Firebase Emulator Suite & WorkManager)
- `WorkManagerTestInitHelper` tests for `SyncWorker` and `ReminderWorker`.
- Firebase Emulator Suite tests (Auth + Firestore Security Rules unit tests in `firebase/functions/` using `@firebase/rules-unit-testing`):
  - Student cannot read/write another university's private collections.
  - Student cannot write to `announcements`, `universities`, `aiKnowledgeDocuments`, or escalate `role`.
  - `university_admin` of University A cannot edit University B.
  - `askCampusAssistant` rejects unauthenticated calls and grounds answers in `universityId`-scoped docs.

---

## 3. Device & Environment Test Matrix

| Dimension | Targets to Verify |
|---|---|
| **Screen Sizes** | Compact Phone (`411x915dp`), Small Phone (`360x640dp`), Tablet / Expanded (`840x1280dp`), Font Scale `1.0x` & `1.3x` |
| **Network Conditions** | Online, Airplane Mode (Offline), Flaky/Timeout during sync & AI chat |
| **Themes** | Light Theme, Dark Theme, System Default |
| **Permissions** | Location Granted, Location Denied (graceful fallback), Notifications Denied |

---

## 4. Verification Commands
- Unit tests: `.\gradlew.bat testDebugUnitTest`
- Debug APK build: `.\gradlew.bat assembleDebug`
- AndroidTest compilation: `.\gradlew.bat compileDebugAndroidTestKotlin`
- Connected UI tests (when emulator/device attached): `.\gradlew.bat connectedDebugAndroidTest`
- Release bundle verification: `.\gradlew.bat bundleRelease`
- Lint checks: `.\gradlew.bat lintDebug`
