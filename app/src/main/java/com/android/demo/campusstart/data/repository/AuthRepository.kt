package com.android.demo.campusstart.data.repository

import com.android.demo.campusstart.core.common.AppResult
import com.android.demo.campusstart.core.datastore.UserPreferences
import com.android.demo.campusstart.core.datastore.UserPreferencesManager
import com.android.demo.campusstart.core.di.FirebaseClientProvider
import com.android.demo.campusstart.data.local.CampusDao
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.UserProfileChangeRequest
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

enum class UserRole(val wireValue: String, val displayName: String) {
    STUDENT("student", "Student"),
    FACULTY("faculty", "Faculty"),
    UNIVERSITY_ADMIN("university_admin", "University Admin"),
    SUPER_ADMIN("super_admin", "Super Admin");

    companion object {
        fun fromWire(value: String?): UserRole =
            entries.firstOrNull { it.wireValue.equals(value, ignoreCase = true) } ?: STUDENT
    }
}

data class AuthSession(
    val uid: String,
    val email: String,
    val displayName: String,
    val role: UserRole,
    val claimedUniversityId: String?,
    val isDemoMode: Boolean,
    val isFirebaseConfigured: Boolean
) {
    val isAuthenticated: Boolean
        get() = isDemoMode || uid.isNotBlank()
}

@Singleton
class AuthRepository @Inject constructor(
    private val firebaseProvider: FirebaseClientProvider,
    private val preferencesManager: UserPreferencesManager,
    private val campusDao: CampusDao
) {
    val isFirebaseConfigured: Boolean
        get() = firebaseProvider.isConfigured

    private val firebaseUserFlow: Flow<FirebaseUser?> = callbackFlow {
        val auth = firebaseProvider.auth
        if (auth == null) {
            trySend(null)
            close()
            return@callbackFlow
        }
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            trySend(firebaseAuth.currentUser)
        }
        auth.addAuthStateListener(listener)
        trySend(auth.currentUser)
        awaitClose { auth.removeAuthStateListener(listener) }
    }

    val authSession: Flow<AuthSession> = combine(
        firebaseUserFlow,
        preferencesManager.preferences,
        campusDao.getStudentProfile()
    ) { user, prefs, localProfile ->
        if (user != null) {
            val tokenResult = runCatching { user.getIdToken(false).await() }.getOrNull()
            val roleClaim = tokenResult?.claims?.get("role") as? String
            val uniClaim = tokenResult?.claims?.get("universityId") as? String
            AuthSession(
                uid = user.uid,
                email = user.email.orEmpty(),
                displayName = user.displayName ?: localProfile?.name ?: "Student",
                role = UserRole.fromWire(roleClaim ?: localProfile?.role),
                claimedUniversityId = uniClaim,
                isDemoMode = false,
                isFirebaseConfigured = true
            )
        } else {
            AuthSession(
                uid = if (prefs.isDemoMode) "demo-user" else "",
                email = localProfile?.email.orEmpty(),
                displayName = localProfile?.name ?: "Demo Student",
                role = UserRole.fromWire(localProfile?.role),
                claimedUniversityId = null,
                isDemoMode = prefs.isDemoMode,
                isFirebaseConfigured = firebaseProvider.isConfigured
            )
        }
    }

    suspend fun enterDemoMode(role: UserRole = UserRole.STUDENT): AppResult<Unit> {
        preferencesManager.setDemoMode(true)
        return AppResult.Success(Unit)
    }

    suspend fun signInWithEmail(email: String, password: String): AppResult<AuthSession> {
        val auth = firebaseProvider.auth
            ?: return AppResult.Error(
                "Firebase is not configured in this build. Use Demo Mode or add app/google-services.json."
            )
        return try {
            val result = auth.signInWithEmailAndPassword(email.trim(), password).await()
            val user = result.user ?: return AppResult.Error("Sign-in succeeded but user was null.")
            val token = user.getIdToken(true).await()
            val role = UserRole.fromWire(token.claims["role"] as? String)
            val claimedUni = token.claims["universityId"] as? String
            if (!claimedUni.isNullOrBlank()) {
                preferencesManager.setActiveUniversityId(claimedUni)
            }
            preferencesManager.setDemoMode(false)
            AppResult.Success(
                AuthSession(
                    uid = user.uid,
                    email = user.email.orEmpty(),
                    displayName = user.displayName ?: "Student",
                    role = role,
                    claimedUniversityId = claimedUni,
                    isDemoMode = false,
                    isFirebaseConfigured = true
                )
            )
        } catch (t: Throwable) {
            AppResult.Error(t.localizedMessage ?: "Authentication failed.", t)
        }
    }

    suspend fun registerWithEmail(
        name: String,
        email: String,
        password: String,
        universityId: String
    ): AppResult<AuthSession> {
        val auth = firebaseProvider.auth
            ?: return AppResult.Error(
                "Firebase is not configured in this build. Use Demo Mode or add app/google-services.json."
            )
        return try {
            val result = auth.createUserWithEmailAndPassword(email.trim(), password).await()
            val user = result.user ?: return AppResult.Error("Account creation failed.")
            user.updateProfile(
                UserProfileChangeRequest.Builder().setDisplayName(name.trim()).build()
            ).await()
            preferencesManager.setActiveUniversityId(universityId)
            preferencesManager.setDemoMode(false)
            runCatching {
                firebaseProvider.firestore?.collection("students")?.document(user.uid)?.set(
                    mapOf(
                        "uid" to user.uid,
                        "name" to name.trim(),
                        "email" to email.trim(),
                        "universityId" to universityId,
                        "role" to UserRole.STUDENT.wireValue,
                        "updatedAt" to System.currentTimeMillis()
                    )
                )?.await()
            }
            AppResult.Success(
                AuthSession(
                    uid = user.uid,
                    email = email.trim(),
                    displayName = name.trim(),
                    role = UserRole.STUDENT,
                    claimedUniversityId = null,
                    isDemoMode = false,
                    isFirebaseConfigured = true
                )
            )
        } catch (t: Throwable) {
            AppResult.Error(t.localizedMessage ?: "Registration failed.", t)
        }
    }

    suspend fun sendPasswordReset(email: String): AppResult<Unit> {
        val auth = firebaseProvider.auth
            ?: return AppResult.Error("Firebase is not configured in this build.")
        return try {
            auth.sendPasswordResetEmail(email.trim()).await()
            AppResult.Success(Unit)
        } catch (t: Throwable) {
            AppResult.Error(t.localizedMessage ?: "Failed to send password reset email.", t)
        }
    }

    suspend fun signOut() {
        firebaseProvider.auth?.signOut()
        preferencesManager.setDemoMode(false)
    }

    suspend fun requestAccountDeletion(): AppResult<Unit> {
        val functions = firebaseProvider.functions
        val user = firebaseProvider.auth?.currentUser
        return try {
            if (user != null && functions != null) {
                functions.getHttpsCallable("requestAccountDeletion").call().await()
                firebaseProvider.auth?.signOut()
            }
            campusDao.clearStudentProfile()
            preferencesManager.setDemoMode(false)
            preferencesManager.setActiveUniversityId(UserPreferences.DEFAULT_DEMO_UNIVERSITY_ID)
            AppResult.Success(Unit)
        } catch (t: Throwable) {
            AppResult.Error(t.localizedMessage ?: "Account deletion failed. Re-authentication may be required.", t)
        }
    }
}
