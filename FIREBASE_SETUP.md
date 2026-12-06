# CampusStart 2.0 — Firebase & Cloud Setup Guide

> [!IMPORTANT]
> Never commit `google-services.json`, Gemini API keys, service-account JSON files, or release keystores to Git. Keep `local.properties` and Firebase config secrets local or in CI/CD secret stores.

---

## 1. Prerequisites
- Android Studio (with JDK 11+ / Android SDK 36-37)
- Node.js 20+ & `npm` (for Firebase Cloud Functions in TypeScript — **no Python backend is used**)
- Firebase CLI (`npm install -g firebase-tools`)
- A Firebase project on the **Blaze** plan if deploying Cloud Functions with outbound Gemini API calls (local Firebase Emulator Suite can be used free during development)

---

## 2. Android App Registration
1. Open the [Firebase Console](https://console.firebase.google.com/) and create/select your project (e.g., `campusstart-prod`).
2. Register an Android app with package name **`com.chetan.campusstart`** (matching `applicationId` in `app/build.gradle.kts`).
3. Add your debug and release SHA-1 / SHA-256 signing fingerprints (`./gradlew signingReport`) so Google Sign-In, Phone/Email links, and App Check work properly.
4. Download `google-services.json` and place it at:
   `app/google-services.json` (git-ignored).
5. **Demo Mode Fallback:** When `google-services.json` is absent or offline, CampusStart supports local Demo Mode backed by Room seed data so faculty can evaluate UI/UX without live cloud credentials.

---

## 3. Enabling Firebase Services

### 3.1 Firebase Authentication
- Enable **Email/Password** and **Google** sign-in providers.
- Configure custom user claims via Admin SDK / Cloud Functions:
  ```json
  {
    "role": "student | faculty | university_admin | super_admin",
    "universityId": "demo-uni-1"
  }
  ```

### 3.2 Cloud Firestore
- Create Firestore database in Production Mode.
- Deploy rules and composite indexes from the repo `firebase/` directory:
  ```bash
  firebase deploy --only firestore:rules,firestore:indexes
  ```

### 3.3 Firebase Storage
- Enable Cloud Storage and deploy `firebase/storage.rules` (enforces university path isolation, authentication, MIME types, and file size caps).

### 3.4 Firebase App Check
- Register the Android app in **App Check** using **Play Integrity** for release builds.
- For emulator / debug builds, register the debug secret token printed in Logcat by `DebugAppCheckProviderFactory` under App Check → Manage debug tokens.

### 3.5 Firebase Cloud Messaging (FCM)
- Enabled automatically with Firebase project; Android 13+ (`POST_NOTIFICATIONS`) is requested contextually when the user enables event/academic reminders.
- Topics follow university isolation: `uni_<universityId>_announcements`, `uni_<universityId>_events`.

---

## 4. Google Maps SDK Configuration
1. Enable **Maps SDK for Android** in Google Cloud Console.
2. Restrict the API key to Android app package `com.chetan.campusstart` + SHA-1 fingerprint.
3. Add the key to `local.properties` (never commit):
   ```properties
   MAPS_API_KEY=your_restricted_maps_api_key_here
   ```
4. `app/build.gradle.kts` injects `MAPS_API_KEY` into `AndroidManifest.xml` via `manifestPlaceholders`.

---

## 5. Secure Gemini AI Integration (Cloud Functions)

> [!CAUTION]
> Never embed a Gemini API key in `local.properties` for APK injection, `BuildConfig`, `strings.xml`, or `assets/`. All production Gemini calls must execute inside Firebase Cloud Functions.

1. Initialize and install dependencies in `firebase/functions/`:
   ```bash
   cd firebase/functions
   npm install
   ```
2. Store the Gemini API key using Firebase Secret Manager:
   ```bash
   firebase functions:secrets:set GEMINI_API_KEY
   ```
3. Deploy functions:
   ```bash
   firebase deploy --only functions
   ```
4. **Local Development Alternative (Zero Cloud Cost):**
   Run the Firebase Emulator Suite (`firebase emulators:start`) for Auth, Firestore, Storage, and Functions while testing locally.

---

## 6. Cost & Quota Controls
- `askCampusAssistant` Cloud Function enforces per-user rate limiting (e.g., sliding window counter in Firestore) and input length limits before calling Gemini.
- App Check rejects unverified non-app traffic.
- Firestore queries use `limit(...)` pagination and Room caching to minimize document reads.
