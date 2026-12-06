# CampusStart Privacy Policy (Draft for Play Console Hosting)

**Effective Date:** 2026-12-01  
**Application:** CampusStart (`com.chetan.campusstart`)

## 1. Information We Collect
- **Account & Profile Data (User-Provided):** Name, student/registration ID, email address (when signing in with Firebase), selected university, department, course, and academic year.
- **User-Generated Campus Content:** Onboarding checklist progress, personal timetable/assignment notes, support tickets, feedback, marketplace listings, lost-and-found reports, and AI assistant conversation messages.
- **Optional Device Permissions:**
  - **Location (`ACCESS_FINE_LOCATION` / `ACCESS_COARSE_LOCATION`):** Requested only when you tap "Use My Location" in the Campus Explorer map. Not collected in the background.
  - **Notifications (`POST_NOTIFICATIONS`):** Requested only when you opt in to campus event or study reminders.

## 2. How We Use Information
- To personalize your university dashboard, campus map, onboarding guide, and AI assistant responses isolated to your selected university.
- To synchronize your tasks and preferences across sessions when signed in.

## 3. Data Isolation, Security & AI Processing
- Data is logically isolated per university (`universityId`) and protected by Firebase Authentication, App Check, and Cloud Firestore Security Rules.
- AI assistant queries are processed via secure Firebase Cloud Functions using university-grounded context. No privileged AI API keys are stored in the app.

## 4. Data Retention & Account Deletion
- You can clear local chat history or delete your account directly from **Profile → Settings → Request Account Deletion**, which removes your profile, personal subcollections, AI conversations, and authentication record.
