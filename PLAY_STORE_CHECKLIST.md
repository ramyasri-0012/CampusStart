# CampusStart 2.0 — Google Play Store Readiness Checklist

## Build & Packaging
- [x] `applicationId`: `com.chetan.campusstart`
- [x] `versionCode`: `2`, `versionName`: `2.0.0`
- [x] `minSdk = 24`, `targetSdk = 36`, `compileSdk = 37`
- [x] Release R8 shrinking (`isMinifyEnabled = true`, `isShrinkResources = true`) + ProGuard rules
- [ ] Configure release signing keystore outside VCS (`keystore.properties` / CI secrets) and generate signed `.aab` (`.\gradlew.bat bundleRelease`)

## Permissions & Play Policy Alignment
- [x] `INTERNET` & `ACCESS_NETWORK_STATE` — Firebase sync, online map tiles, Cloud Functions
- [x] `ACCESS_FINE_LOCATION` / `ACCESS_COARSE_LOCATION` — Requested contextually only when user taps "My Location" in Campus Explorer
- [x] `POST_NOTIFICATIONS` — Requested contextually on Android 13+ when enabling notifications in Settings
- [x] In-app Account Deletion (`Settings -> Request Account Deletion` + `requestAccountDeletion` Cloud Function)
- [x] Draft Privacy Policy (`PRIVACY_POLICY.md`) prepared for Play Console URL hosting
- [x] Demo Mode clearly labeled with sample university data and zero false official university affiliation

## Pre-Submission Verification
- [ ] Add production `app/google-services.json` and restricted `MAPS_API_KEY` in `local.properties`
- [ ] Deploy `firebase/firestore.rules`, `firebase/storage.rules`, `firebase/firestore.indexes.json`, and `firebase/functions/` (with `GEMINI_API_KEY` in Firebase Secret Manager)
- [ ] Run `.\gradlew.bat testDebugUnitTest lintDebug connectedDebugAndroidTest bundleRelease`
- [ ] Complete Play Console Data Safety form matching `PRIVACY_POLICY.md`
