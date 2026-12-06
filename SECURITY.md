# CampusStart 2.0 — Security & Privacy Architecture

## 1. Core Security Principles
1. **Zero Secrets in Client Code / APK:** Gemini API keys, Firebase Admin SDK service accounts, signing keystores, and admin tokens are never placed in Kotlin source, `assets/`, `res/`, or committed `AndroidManifest.xml`.
2. **Server-Enforced RBAC & Multi-Tenant Isolation:** Client-side UI hiding is strictly cosmetic. Every read/write is authorized in Cloud Firestore Security Rules, Storage Rules, and Cloud Functions using Firebase Auth custom claims (`role`, `universityId`) and ownership checks (`request.auth.uid`).
3. **Defense Against Abuse:** Firebase App Check (Play Integrity in release, Debug provider in local development) and per-user Cloud Function rate limits protect AI endpoints and user-generated content APIs.

---

## 2. Threat Matrix & Controls

| Area | Threat / Risk | Implemented Control |
|---|---|---|
| **API Keys & Credentials** | Hardcoded Gemini or Maps key extracted via APK decompilation | Gemini API key stored only in Firebase Secret Manager and called from Cloud Functions; Maps SDK key injected via `local.properties` placeholder (`${MAPS_API_KEY}`) and restricted by package name + SHA-1 in Google Cloud Console. |
| **Cross-University Data Leakage** | Student from University A queries University B's private tickets, internal notices, or AI knowledge | Every document includes `universityId`. Firestore rules verify `request.auth.token.universityId == resource.data.universityId` for private/tenant-restricted collections; Room queries always filter by `WHERE universityId = :activeUniversityId`. |
| **Privilege Escalation** | Student modifies their local/remote profile `role` to `university_admin` | Custom claims (`role`, `universityId`) are signed into the Firebase ID token via Admin SDK / Super Admin Cloud Function only. Firestore rules forbid clients from setting or escalating `role` on `students/{uid}`. |
| **AI Prompt Injection & Hallucination** | Prompt injection leaks other universities' docs or fabricates exam dates/fees | Cloud Function retrieves only `universityId`-scoped `aiKnowledgeDocuments` & `faqs`, enforces strict system instructions, distinguishes verified vs general info, cites sources, and refuses fabrication. |
| **Unauthenticated / Bot AI Abuse** | Automated scripts drain Gemini quota | `askCampusAssistant` requires valid Firebase Auth + Firebase App Check verification + per-UID sliding-window rate limit + max prompt length validation. |
| **Malicious File Uploads** | Oversized binaries or executable payloads uploaded to Storage | `storage.rules` restricts paths to `universities/{universityId}/...` or `users/{uid}/...`, enforces `request.resource.size < 5 * 1024 * 1024` (images) / `50 * 1024 * 1024` (admin video), and checks `contentType.matches('image/.*')`. |
| **PII Disclosure in Lost & Found / Marketplace** | Public exposure of phone numbers, emails, or student IDs | Lost & Found and Marketplace listings avoid exposing private student IDs or unconsented phone numbers; contact uses controlled/in-app or user-opted methods, with reporting & moderation workflows. |
| **Location & Notification Permissions** | Eager permission prompts on launch without context | Location permission is requested only when the user taps "My Location" / "Directions" on the Campus Explorer; notification permission (`POST_NOTIFICATIONS`) is requested only when enabling reminders. |
| **Account Deletion & Data Retention** | Violation of Google Play Account Deletion policy | In-app Account Deletion flow triggers a Cloud Function that purges/anonymizes `students/{uid}`, `aiConversations/{uid}`, and user uploads, and deletes the Firebase Auth account (with re-authentication). |

---

## 3. Role-Based Access Control (RBAC) Matrix

| Role | Scope | Allowed Capabilities |
|---|---|---|
| `student` | Single `universityId` | Read public/university catalog, manage own profile/onboarding/academic items/AI chats, submit support tickets, feedback, marketplace/lost-and-found posts, club join requests. |
| `faculty` | Single `universityId` | Student capabilities + publish department notices/events & academic resources (as permitted by rules). |
| `university_admin` | Single `universityId` | Manage university profile, departments, locations, media, events, official announcements, FAQs, clubs, support tickets, feedback, and moderate marketplace/lost-and-found within their `universityId`. |
| `super_admin` | Global | Onboard universities, assign `university_admin` claims, inspect global `appConfigurations`. |

---

## 4. Transport, Backup & Release Hardening
- Network communication uses HTTPS/TLS (no `usesCleartextTraffic="true"`).
- `backup_rules.xml` and `data_extraction_rules.xml` exclude sensitive local preferences/databases if required by privacy policy.
- Release builds enable R8 shrinking/obfuscation (`isMinifyEnabled = true`, `isShrinkResources = true`) and strip debug logs.
