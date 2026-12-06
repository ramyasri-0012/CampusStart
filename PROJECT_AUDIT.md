# CampusStart 2.0 — Project Audit

**Audit Date:** 2026-12-01  
**Project Root:** `C:\Users\cheth\Downloads\Android_Studio\CampusStart`  
**Target Transformation:** Single-university local onboarding demo (`CampusStart` 1.0) → Multi-university smart campus companion (`CampusStart 2.0`)

---

## 1. Executive Summary

The existing `CampusStart` project is a clean, compact Jetpack Compose + Room MVVM prototype focused on freshers' orientation checklists, a static campus hub (schedule & helpline dialer), and a digital student pass. It compiles and passes its local unit tests (`testDebugUnitTest`), and contains an unwired `CampusMapScreen` ready to be integrated.

To evolve into **CampusStart 2.0** without breaking existing functionality, we must address several immediate structural gaps (build configuration cleanup, `applicationId` vs test mismatch, dummy Maps API key in `AndroidManifest.xml`, splash-screen Room loading race condition, eager location permission prompt, emoji icons, and hardcoded single-campus data) and then execute a phased migration to Hilt, multi-university Room + Firestore architecture, Firebase Auth/Storage/App Check/FCM/Cloud Functions, and a grounded Gemini AI Assistant.

---

## 2. Build & Gradle Configuration Audit

| File | Current State | Findings & Issues |
|---|---|---|
| `gradle/wrapper/gradle-wrapper.properties` | Gradle `9.3.1` | Modern wrapper configured cleanly. |
| `gradle/libs.versions.toml` | AGP `9.1.1`, Kotlin `2.2.10`, KSP `2.2.10-2.0.2`, Compose BOM `2024.09.00`, Room `2.7.1`, Navigation `2.9.6`, Lifecycle `2.11.0`, Maps Compose `6.4.1`, Play Services Location `21.3.0` | Version catalog defines `room = 2.7.1` and `lifecycleRuntimeKtx = 2.11.0`, which are bypassed by hardcoded strings in `app/build.gradle.kts`. |
| `app/build.gradle.kts` | `namespace = "com.android.demo.campusstart"`, `applicationId = "com.chetan.campusstart"`, `compileSdk = 37`, `minSdk = 24`, `targetSdk = 36`, `versionCode = 1`, `versionName = "1.0"` | 1. **Catalog drift:** Hardcodes `roomVersion = "2.7.0"` and `lifecycle-*:2.8.7` instead of `libs.*` entries.<br>2. **Release config:** `isMinifyEnabled = false`, no signing/AAB/ProGuard rules for Firebase/Retrofit.<br>3. **Missing libraries:** Hilt, Firebase BOM, WorkManager, Coil, Media3, DataStore, Material Icons Extended, Coroutines Test. |
| `gradle.properties` | `org.gradle.jvmargs=-Xmx2048m`, `android.disallowKotlinSourceSets=false` | Emits experimental AGP warning (`android.disallowKotlinSourceSets=false`). |
| `local.properties` | `sdk.dir=C:\Users\cheth\AppData\Local\Android\Sdk` | Properly git-ignored local SDK configuration. |

---

## 3. Manifest, Permissions & Security Audit

File: `app/src/main/AndroidManifest.xml`

- **Declared Permissions:** `INTERNET`, `ACCESS_FINE_LOCATION`, `ACCESS_COARSE_LOCATION`.
- **Critical Finding — Hardcoded API Key Placeholder:**
  - `<meta-data android:name="com.google.android.geo.API_KEY" android:value="AIzaSyDummyKeyForTesting12345" />` is committed directly in `AndroidManifest.xml`.
  - **Action:** Replace with `${MAPS_API_KEY}` manifest placeholder backed by `local.properties` (never committed to VCS).
- **Backup Rules:** `android:allowBackup="true"` references template `backup_rules.xml` and `data_extraction_rules.xml` with commented-out rules. Must explicitly exclude sensitive local tokens/caches once Auth is added.
- **Application Class:** No custom `Application` subclass currently declared (needed for Hilt `@HiltAndroidApp`, WorkManager `Configuration.Provider`, and App Check initialization).

---

## 4. Source Code Inventory & Feature Audit

### 4.1 Data Layer (`app/src/main/java/com/android/demo/campusstart/data/`)
- `local/StudentProfile.kt`: Single-row entity (`id = 1`, `name`, `studentId`, `department`, `isOnboarded`). Lacks `universityId`, `uid`, `email`, `role`, `academicYear`, `photoUrl`.
- `local/CampusTask.kt`: Entity (`taskId`, `title`, `locationTag`, `latitude`, `longitude`, `isCompleted`). All 12 seeded items share identical coordinates (`16.8123, 81.2634`). Lacks `universityId`, `phase`/`category`, `dueDate`, `syncStatus`.
- `local/CampusDao.kt`: Reactive `Flow` queries for profile and tasks, plus insert/update/delete/count. Working cleanly.
- `local/CampusDataBase.kt` (note filename capitalization vs class `CampusDatabase`): Room `version = 1`, `exportSchema = false`, manual double-checked locking singleton. Needs schema export enabled and proper migrations for Room v2+.
- `repository/CampusRepository.kt`: Direct DAO wrapper that seeds 12 onboarding milestones (`Documents`, `Portals`, `Academics`, `Campus`). Working offline-first pattern to preserve and generalize per university.

### 4.2 ViewModel & State (`ui/viewmodel/`)
- `CampusUiState.kt`: `CampusUiState(isLoading, studentProfile, tasks, selectedTaskForMap)` with computed `completedCount` and `progress`; `CampusUiEvent` (`ShowSnackbar`, `NavigateToHome`).
- `CampusViewModel.kt`: Extends `AndroidViewModel`, directly instantiates `CampusDatabase.getDatabase(application)` inside `init`. Tight coupling prevents constructor injection of fake repositories in unit tests.

### 4.3 Navigation & UI Screens (`navigation/`, `ui/screens/`, `ui/theme/`)
- `MainActivity.kt`: Standard `ComponentActivity` setting `CampusStartTheme { CampusStartNavigation() }`.
- `navigation/CampusStartNavigation.kt`: String-based routes (`splash`, `welcome`, `onboarding`, `home`).
- `SplashScreen.kt`: Displays `"🎓"` emoji, title, subtitle, and `CircularProgressIndicator`, then navigates after `delay(1500)`.
  - **Bug/Race Condition:** Checks `uiState.studentProfile?.isOnboarded == true` without waiting for `uiState.isLoading == false`. If Room takes >1500ms or hasn't emitted when the timer ends, an already-onboarded student is sent to `welcome`.
- `WelcomeScreen.kt`: Uses `"🎓"` emoji and a single "Get Started" CTA.
- `OnboardingScreen.kt`: Collects `Full Name`, `Registration / Roll Number`, and `Department`, validates non-empty name/ID, persists to Room, and navigates to `home`. Working feature to preserve and expand with university selection + multi-step onboarding.
- `HomeScreen.kt`: 3-tab `Scaffold` (`Checklist`, `Campus Hub`, `ID Pass`):
  - **ChecklistTab (Working):** Gradient hero card with animated circular progress ring, `All`/`Pending`/`Completed` filter chips, task cards with haptic feedback, strikethrough completion, delete confirmation dialog, and `ModalBottomSheet` to add custom milestones. Uses `"👋"` emoji in greeting.
  - **CampusHubTab (Partial/Static):** Hardcoded 4-item orientation schedule (using non-functional `AssistChip(onClick = {}, ...)`) and 4 hardcoded helplines with working `Intent.ACTION_DIAL` buttons (placeholder phone numbers).
  - **ProfileTab (Partial/Demo):** "OFFICIAL FRESHERS PASS" card with a deterministic pixel-grid bitmap (`generateDeterministicQrBitmap` — visual approximation, not an ISO QR encoder) and static `AssistChip(onClick = {}, ...)`.
- `CampusMapScreen.kt`: **Implemented but Unwired.** Uses `maps-compose` and `FusedLocationProviderClient` to render task markers and user location.
  - **Issues:** Not reachable from `CampusStartNavigation` or `HomeScreen`; `LaunchedEffect(hasLocationPermission)` immediately launches the OS permission dialog on screen open without user action; uses `@SuppressLint("MissingPermission")`.
- `ui/theme/`: Indigo (`#1E3A8A`) & Teal (`#0D9488`) Material 3 palette (`dynamicColor = false`), default `Typography()`.

---

## 5. Existing Tests & Verification Status

| Test File | Type | Current Status | Notes |
|---|---|---|---|
| `app/src/test/.../ExampleUnitTest.kt` | JUnit 4 | Passes | Boilerplate `2 + 2 == 4`. |
| `app/src/test/.../CampusLogicTest.kt` | JUnit 4 | Passes | Verifies `CampusUiState.completedCount` and `progress` on sample & empty lists. |
| `app/src/androidTest/.../ExampleInstrumentedTest.kt` | AndroidJUnit4 | **Broken assertion** | Asserts `appContext.packageName == "com.android.demo.campusstart"`, whereas `applicationId` is `"com.chetan.campusstart"`. |
| `app/src/androidTest/.../CampusUiTest.kt` | Compose UI Test | Compiles | Launches `MainActivity` and checks `"CampusStart"` text is displayed. |

---

## 6. Preserved Features & Immediate Fixes Required Before Phase 2

### Features to Preserve
1. Room persistence for student profile and orientation tasks (`StudentProfile`, `CampusTask`, `CampusDao`, `CampusRepository`).
2. Onboarding flow (`WelcomeScreen` → `OnboardingScreen` → `HomeScreen`) with `SavedStateHandle` draft retention.
3. Animated circular progress ring, filterable checklist, haptic checkbox toggle, task deletion dialog, and add-milestone bottom sheet.
4. One-tap `ACTION_DIAL` campus helpline actions and Digital Student ID pass card.
5. `CampusMapScreen` Google Maps integration (to be wired into the new Explore tab and refactored for on-demand location permission).

### Immediate Bugs / Technical Debt to Fix First
1. Fix `ExampleInstrumentedTest.kt` expected package name (`com.chetan.campusstart`) or align `applicationId` intentionally.
2. Consolidate `app/build.gradle.kts` dependencies with `gradle/libs.versions.toml` so there is a single source of truth.
3. Remove the hardcoded dummy `com.google.android.geo.API_KEY` from `AndroidManifest.xml` and use a `local.properties` manifest placeholder.
4. Fix the `SplashScreen` `isLoading` race condition so navigation waits until Room finishes loading.
5. Replace emoji placeholders (`🎓`, `👋`) with Material 3 vector icons / custom vector drawables.
6. Remove no-op `onClick = {}` chips or turn them into informational badges/interactive controls.
7. Refactor `CampusMapScreen` so location permission is only requested when the user taps "My Location" / "Directions".
