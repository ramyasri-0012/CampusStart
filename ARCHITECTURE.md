# CampusStart 2.0 — System Architecture

## 1. Architectural Goals

CampusStart 2.0 migrates the existing single-module, single-university Room prototype into a **multi-tenant, offline-first, reactive MVVM + Clean Repository** Android application built natively in Kotlin and Jetpack Compose, backed by Firebase and secure server-side Gemini AI integration.

Key architectural principles:
1. **Multi-University Isolation (`universityId`):** Every university-scoped entity, cache record, Firestore document, Storage path, and AI knowledge chunk is partitioned by `universityId`. Switching universities switches the active data stream and theme/branding seamlessly without cross-tenant leakage.
2. **Offline-First Single Source of Truth:** Room Database is the UI's primary data source for cached university metadata, campus locations, events, announcements, onboarding tasks, academic timetable/assignments, FAQs, and offline AI conversation history. Firestore acts as the synchronized cloud source of truth via WorkManager and real-time listeners where appropriate.
3. **Unidirectional Data Flow (UDF):** Screens render immutable `StateFlow<UiState>` models and emit user actions to Hilt-injected `@HiltViewModel` instances; one-off side effects (snackbars, navigation, permission prompts) flow via `Channel`/`SharedFlow`.
4. **Zero Privileged Secrets in APK:** Gemini API keys, service accounts, and admin credentials never live in the Android app. AI queries go through authenticated, App Check–protected Firebase Cloud Functions (HTTPS Callable) that perform university-isolated retrieval-augmented generation (RAG).

---

## 2. High-Level System Architecture

```mermaid
flowchart TB
    subgraph Android["Android Native App (Kotlin + Jetpack Compose + Material 3)"]
        UI["Compose UI Layer\n(Home, Explore, Events, AI Assistant, Profile, Services, Admin)"]
        Nav["Type-Safe Navigation Compose\n(Bottom Bar + Drawer + Modal Flows)"]
        VM["Hilt ViewModels\n(StateFlow / SharedFlow)"]
        Domain["Domain Use Cases & Validators\n(Onboarding, Sync, Search, RBAC Guard)"]
        Repo["Repositories\n(Offline-First Merge & Pagination)"]
        Room["Room Database\n(Multi-University Local Cache & Personal Tasks)"]
        DS["DataStore Preferences\n(Active universityId, Theme, Language, Accessibility)"]
        WM["WorkManager\n(Background Sync & Study/Event Reminders)"]
        UI --> Nav --> VM --> Domain --> Repo
        Repo --> Room
        Repo --> DS
        WM --> Repo
    end

    subgraph Firebase["Firebase Cloud Infrastructure (Multi-Tenant)"]
        Auth["Firebase Authentication\n(Custom Claims: role, universityId)"]
        AppCheck["Firebase App Check\n(Play Integrity / Debug Provider)"]
        Firestore["Cloud Firestore\n(Strict Security Rules by universityId & role)"]
        Storage["Firebase Storage\n(Campus Media, Uploads with Size/MIME Rules)"]
        FCM["Firebase Cloud Messaging\n(University Topic & User Alerts)"]
        CF["Firebase Cloud Functions (TypeScript/Node.js)\n(AI RAG Orchestrator, Rate Limiter, Admin RBAC)"]
    end

    subgraph AI["Google AI Platform"]
        Gemini["Google Gemini API\n(Server-Side Grounded Generation + Multilingual)"]
    end

    Repo <-->|"Auth Token + App Check"| Auth
    Repo <-->|"Tenant-Scoped Queries"| Firestore
    Repo <-->|"Signed/Authorized Media"| Storage
    AppCheck --> CF
    Auth --> CF
    Repo -->|"HTTPS Callable (Authenticated)"| CF
    CF -->|"Grounded Context + Prompt"| Firestore
    CF -->|"Server-Side API Key"| Gemini
    FCM -->|"Push Notifications"| Android
```

---

## 3. Package & Module Migration

### Current Package Structure (`com.android.demo.campusstart`)
```text
com.android.demo.campusstart/
├── MainActivity.kt
├── data/
│   ├── local/ (CampusDao, CampusDataBase, CampusTask, StudentProfile)
│   └── repository/ (CampusRepository)
├── navigation/ (CampusStartNavigation)
└── ui/
    ├── screens/ (Splash, Welcome, Onboarding, Home, CampusMap)
    ├── theme/ (Color, Theme, Type)
    └── viewmodel/ (CampusUiState, CampusViewModel)
```

### Target Package Structure (Phase 2+)
To preserve backward compatibility with existing tests and Android Studio setup while scaling cleanly, we retain the root package `com.android.demo.campusstart` and organize by feature and core layers:

```text
com.android.demo.campusstart/
├── CampusStartApp.kt                  # @HiltAndroidApp + WorkManager + App Check init
├── MainActivity.kt                    # @AndroidEntryPoint + edge-to-edge + dynamic theme
├── core/
│   ├── common/                        # Result wrappers, Dispatchers, DateTime, Validators
│   ├── datastore/                     # UserPreferencesManager (universityId, theme, locale, fontScale)
│   ├── di/                            # Hilt modules (Database, Firebase, Network, Coroutines)
│   ├── network/                       # ConnectivityObserver, CloudFunctionClient
│   ├── notifications/                 # CampusMessagingService (FCM) + NotificationChannels
│   └── work/                          # SyncWorker, ReminderWorker
├── data/
│   ├── local/
│   │   ├── CampusDatabase.kt          # Room v2+ with migrations & exported schemas
│   │   ├── entity/                    # All Room entities (University, Location, Event, etc.)
│   │   └── dao/                       # Domain-scoped DAOs
│   ├── remote/
│   │   ├── dto/                       # Firestore & Cloud Function DTOs
│   │   └── source/                    # Firestore & Storage remote data sources
│   ├── seed/                          # Authorized Demo University Pack (offline-first demo mode)
│   └── repository/                    # Implementations of domain repositories
├── domain/
│   ├── model/                         # Clean Kotlin domain models (UI-ready)
│   ├── repository/                    # Repository interfaces (testable with fakes)
│   └── usecase/                       # Reusable business rules (onboarding %, search, validation)
├── navigation/
│   ├── Routes.kt                      # @Serializable type-safe Navigation Compose routes
│   └── CampusStartNavGraph.kt         # Adaptive scaffold (Bottom Bar + Navigation Drawer)
└── ui/
    ├── components/                    # Reusable M3 cards, state views (Loading/Empty/Error/Offline), media players
    ├── theme/                         # Theme.kt, Color.kt, Type.kt (Light/Dark/System + accessible font scaling)
    └── feature/
        ├── splash/                    # Splash + Auth/University gate
        ├── auth/                      # Sign-in, Sign-up, Demo Mode entry, Account deletion
        ├── university/                # University selector & branding switcher
        ├── home/                      # Adaptive Smart Home Dashboard
        ├── discovery/                 # Campus intro, history, vision/mission, video & photo gallery, virtual tour
        ├── explore/                   # Google Maps SDK + List Explorer, categories, directions, favorites
        ├── onboarding/                # Admission prep, first-day/week checklists, progress sync
        ├── events/                    # Events, Announcements, Digital Notice Board, bookmarks, calendar
        ├── academics/                 # Timetable, Subjects, Assignments, Exam schedule, Notes, Reminders
        ├── ai/                        # Native Gemini AI Assistant, RAG citations, EN/TE/HI, chat history
        ├── support/                   # Helpdesk categories, Emergency SOS dialer, FAQs, Ticket tracker
        ├── services/                  # Marketplace, Lost & Found, Clubs, Food Guide, Career Hub, Feedback
        ├── profile/                   # Digital Student Pass, Saved items, Settings, Privacy, Accessibility
        └── admin/                     # Modular Role-Gated Admin Console (University/Content/Moderation)
```

---

## 4. Migration Strategy from CampusStart 1.0 → 2.0

1. **Preserve Existing Data & Flows:** Existing `StudentProfile` and `CampusTask` tables migrate via a non-destructive Room `Migration(1, 2)` that adds `universityId` (defaulting legacy local records to the Demo University ID) and new columns rather than wiping user data.
2. **Replace Manual DI with Hilt:** `CampusViewModel` currently constructs `CampusDatabase.getDatabase(application)` inside `init`. Migrating to `@HiltViewModel` with constructor-injected repository interfaces enables deterministic unit testing with fake repositories.
3. **Wire Existing Dead Code:** `CampusMapScreen` and `focusTaskOnMap` are integrated into the new **Explore** tab, refactored so location permissions are requested only when the user taps a location-dependent action.
4. **Fix Splash Race Condition:** Replace fixed `delay(1500)` checks on possibly-unloaded state with reactive `combine(authState, selectedUniversityId, onboardingState)` gating.
5. **Cloud Functions Backend Directory:** Add a sibling `firebase/` directory (`firestore.rules`, `storage.rules`, `firestore.indexes.json`, `functions/`) inside the repository root for TypeScript Cloud Functions (Node 20) — strictly avoiding Python/FastAPI per project constraints.
