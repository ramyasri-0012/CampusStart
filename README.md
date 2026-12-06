# CampusStart 2.0 — Multi-University Smart Campus Companion

**CampusStart** is a native Android application built with **Kotlin**, **Jetpack Compose (Material 3)**, **Room**, **Hilt**, **Google Maps SDK**, **Firebase**, and server-side **Google Gemini AI** integration.

It is designed to help newly admitted students, current students, faculty, prospective students, and visitors discover, navigate, onboard into, and interact with their university—supporting multiple universities with strict tenant data isolation and offline-first reliability.

---

## Key Capabilities (Target & Current Status)

- **Multi-University Support:** Switch between universities, each with its own branding, campus metadata, departments, facilities, events, notices, and AI knowledge base (includes clearly labeled Demo Mode universities for evaluation).
- **Home Dashboard & Smart Search:** Personalized welcome, onboarding progress ring, quick actions, upcoming events, announcements, academic reminders, emergency SOS, and cross-module search.
- **Campus Discovery & Virtual Tour:** University history, vision/mission, departments, photo gallery, native video introduction, and building details.
- **Smart Campus Explorer:** Interactive Google Maps SDK map + searchable/filterable list view with categories, distance estimation, directions, favorites, and on-demand location permissions.
- **Campus AI Assistant:** Native Compose Gemini chatbot grounded in university-specific documents via Firebase Cloud Functions, supporting English, Telugu, and Hindi, citations, chat history, feedback, and offline FAQ fallback.
- **Smart Student Onboarding:** Structured 3-stage checklists (Admission Prep, Before First Day, First-Week Guide) with local Room persistence and cloud sync.
- **Events, Notice Board & Academic Companion:** Event discovery/bookmarks/reminders, official announcements, timetable, assignment tracker, exam schedule, and WorkManager reminders.
- **Student Services:** Support Centre & ticket tracking, Campus Marketplace, Lost & Found, Clubs & Communities, Campus Food Guide, Career & Placement Hub, and Feedback.
- **Role-Based Admin Console:** Modular content management & moderation enforced by Firebase Auth custom claims and Firestore Security Rules.

---

## Documentation Index

- [PROJECT_AUDIT.md](./PROJECT_AUDIT.md) — Baseline inspection of existing CampusStart 1.0 files, working features, and defects.
- [ARCHITECTURE.md](./ARCHITECTURE.md) — Target MVVM + Clean Repository + Multi-Tenant Firebase & Room architecture.
- [IMPLEMENTATION_PLAN.md](./IMPLEMENTATION_PLAN.md) — Phased 14-stage execution roadmap.
- [FIREBASE_SETUP.md](./FIREBASE_SETUP.md) — Step-by-step setup for Firebase Auth, Firestore, Storage, App Check, FCM, Maps, and Cloud Functions.
- [DATABASE_SCHEMA.md](./DATABASE_SCHEMA.md) — Room entities/migrations and Cloud Firestore collections/indexes.
- [SECURITY.md](./SECURITY.md) — RBAC matrix, tenant isolation, secret handling, and privacy safeguards.
- [TESTING_PLAN.md](./TESTING_PLAN.md) — Unit, Compose UI, WorkManager, and Security Rules testing strategy.
- [PRIVACY_POLICY.md](./PRIVACY_POLICY.md) — Draft Privacy Policy for Google Play Console hosting.
- [PLAY_STORE_CHECKLIST.md](./PLAY_STORE_CHECKLIST.md) — Release build, permissions, and submission readiness checklist.

---

## Running the Project Locally

1. Open `C:\Users\cheth\Downloads\Android_Studio\CampusStart` in **Android Studio**.
2. Ensure Android SDK is configured in `local.properties` (`sdk.dir=...`).
3. Optional for Maps & live Firebase:
   - Add `MAPS_API_KEY=your_key` to `local.properties` (after Phase 2 placeholder wiring).
   - Add `app/google-services.json` from your Firebase project (after Phase 3 setup).
4. Run unit tests:
   ```powershell
   .\gradlew.bat testDebugUnitTest
   ```
5. Build debug APK:
   ```powershell
   .\gradlew.bat assembleDebug
   ```
