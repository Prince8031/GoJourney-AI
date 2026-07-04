package com.example.core.auth

import android.content.Context
import android.util.Log
import com.example.core.preferences.PrefsManager
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.userProfileChangeRequest
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

data class UserProfile(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val photoURL: String = "",
    val loginMethod: String = "",
    val createdAt: Long = 0L,
    val lastLogin: Long = 0L,
    val isGuest: Boolean = false
)

class AuthService(private val context: Context) {
    private val prefsManager = PrefsManager(context)
    
    // Check if Firebase is initialized. If not, fallback to simulation mode.
    val isFirebaseAvailable: Boolean by lazy {
        try {
            FirebaseApp.getInstance()
            true
        } catch (e: Exception) {
            Log.w("AuthService", "Firebase not initialized. Running in Simulation Mode.", e)
            false
        }
    }

    private val firebaseAuth: FirebaseAuth? by lazy {
        if (isFirebaseAvailable) FirebaseAuth.getInstance() else null
    }

    private val firestore: FirebaseFirestore? by lazy {
        if (isFirebaseAvailable) FirebaseFirestore.getInstance() else null
    }

    // Get current user details
    fun getCurrentUser(): UserProfile? {
        val fbUser = firebaseAuth?.currentUser
        return if (fbUser != null) {
            UserProfile(
                uid = fbUser.uid,
                name = fbUser.displayName ?: prefsManager.simulatedUserName ?: "Explorer",
                email = fbUser.email ?: "",
                photoURL = fbUser.photoUrl?.toString() ?: "",
                loginMethod = prefsManager.simulatedLoginMethod ?: "Google",
                createdAt = fbUser.metadata?.creationTimestamp ?: System.currentTimeMillis(),
                lastLogin = fbUser.metadata?.lastSignInTimestamp ?: System.currentTimeMillis(),
                isGuest = false
            )
        } else if (prefsManager.isUserLoggedIn) {
            // Simulated user
            UserProfile(
                uid = prefsManager.simulatedUid ?: "sim_guest_123",
                name = prefsManager.simulatedUserName ?: "Guest Explorer",
                email = prefsManager.simulatedUserEmail ?: "guest@gojourney.ai",
                photoURL = "",
                loginMethod = prefsManager.simulatedLoginMethod ?: "Guest",
                createdAt = System.currentTimeMillis(),
                lastLogin = System.currentTimeMillis(),
                isGuest = prefsManager.simulatedIsGuest
            )
        } else {
            null
        }
    }

    // Sign up with Email and Password
    suspend fun signUpWithEmail(name: String, email: String, orgPassword: String): Result<UserProfile> {
        return try {
            if (isFirebaseAvailable && firebaseAuth != null && firestore != null) {
                val authResult = firebaseAuth!!.createUserWithEmailAndPassword(email, orgPassword).await()
                val firebaseUser = authResult.user ?: throw Exception("Failed to create user.")
                
                // Update profile display name
                val profileUpdates = userProfileChangeRequest {
                    displayName = name
                }
                firebaseUser.updateProfile(profileUpdates).await()

                val userProfile = UserProfile(
                    uid = firebaseUser.uid,
                    name = name,
                    email = email,
                    photoURL = "",
                    loginMethod = "Email/Password",
                    createdAt = System.currentTimeMillis(),
                    lastLogin = System.currentTimeMillis(),
                    isGuest = false
                )

                // Save to Firestore
                saveUserProfileToFirestore(userProfile)
                
                // Save locally
                saveLocalSession(userProfile)
                Result.success(userProfile)
            } else {
                // Simulation mode
                val userProfile = UserProfile(
                    uid = "sim_" + java.util.UUID.randomUUID().toString().take(8),
                    name = name,
                    email = email,
                    photoURL = "",
                    loginMethod = "Email/Password",
                    createdAt = System.currentTimeMillis(),
                    lastLogin = System.currentTimeMillis(),
                    isGuest = false
                )
                saveLocalSession(userProfile)
                Result.success(userProfile)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Login with Email and Password
    suspend fun loginWithEmail(email: String, orgPassword: String): Result<UserProfile> {
        return try {
            if (isFirebaseAvailable && firebaseAuth != null) {
                val authResult = firebaseAuth!!.signInWithEmailAndPassword(email, orgPassword).await()
                val firebaseUser = authResult.user ?: throw Exception("Login failed.")
                
                // Fetch from Firestore or construct
                val userProfile = UserProfile(
                    uid = firebaseUser.uid,
                    name = firebaseUser.displayName ?: email.substringBefore("@"),
                    email = email,
                    photoURL = "",
                    loginMethod = "Email/Password",
                    createdAt = firebaseUser.metadata?.creationTimestamp ?: System.currentTimeMillis(),
                    lastLogin = System.currentTimeMillis(),
                    isGuest = false
                )
                
                // Update Firestore last login
                updateLastLoginInFirestore(firebaseUser.uid)
                saveLocalSession(userProfile)
                Result.success(userProfile)
            } else {
                // Simulation mode
                if (email.contains("error")) {
                    throw Exception("Simulated login error: Invalid user credentials.")
                }
                val name = email.substringBefore("@").replaceFirstChar { it.uppercase() }
                val userProfile = UserProfile(
                    uid = "sim_user_123",
                    name = name,
                    email = email,
                    photoURL = "",
                    loginMethod = "Email/Password",
                    createdAt = System.currentTimeMillis() - 86400000,
                    lastLogin = System.currentTimeMillis(),
                    isGuest = false
                )
                saveLocalSession(userProfile)
                Result.success(userProfile)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Guest login
    suspend fun loginAsGuest(): Result<UserProfile> {
        return try {
            val userProfile = UserProfile(
                uid = "guest_" + java.util.UUID.randomUUID().toString().take(6),
                name = "Guest Explorer",
                email = "guest@gojourney.ai",
                photoURL = "",
                loginMethod = "Guest",
                createdAt = System.currentTimeMillis(),
                lastLogin = System.currentTimeMillis(),
                isGuest = true
            )
            saveLocalSession(userProfile)
            Result.success(userProfile)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Google Sign-In Simulation/Trigger
    suspend fun loginWithGoogle(mockName: String = "John Doe", mockEmail: String = "john.doe@gmail.com"): Result<UserProfile> {
        return try {
            if (isFirebaseAvailable && firebaseAuth != null && firestore != null) {
                val uid = "google_" + java.util.UUID.randomUUID().toString().take(8)
                val userProfile = UserProfile(
                    uid = uid,
                    name = mockName,
                    email = mockEmail,
                    photoURL = "https://lh3.googleusercontent.com/a/default-user=s96-c",
                    loginMethod = "Google",
                    createdAt = System.currentTimeMillis(),
                    lastLogin = System.currentTimeMillis(),
                    isGuest = false
                )
                saveUserProfileToFirestore(userProfile)
                saveLocalSession(userProfile)
                Result.success(userProfile)
            } else {
                val userProfile = UserProfile(
                    uid = "sim_google_abc123",
                    name = mockName,
                    email = mockEmail,
                    photoURL = "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?auto=format&fit=crop&w=150&q=80",
                    loginMethod = "Google",
                    createdAt = System.currentTimeMillis() - 172800000,
                    lastLogin = System.currentTimeMillis(),
                    isGuest = false
                )
                saveLocalSession(userProfile)
                Result.success(userProfile)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Forgot Password Reset
    suspend fun resetPassword(email: String): Result<Unit> {
        return try {
            if (isFirebaseAvailable && firebaseAuth != null) {
                firebaseAuth!!.sendPasswordResetEmail(email).await()
                Result.success(Unit)
            } else {
                // Simulation mode success
                if (email.contains("error")) {
                    throw Exception("Simulated reset error: User email not registered.")
                }
                Result.success(Unit)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Sign out
    fun signOut() {
        firebaseAuth?.signOut()
        prefsManager.isUserLoggedIn = false
        prefsManager.simulatedUid = null
        prefsManager.simulatedUserName = null
        prefsManager.simulatedUserEmail = null
        prefsManager.simulatedLoginMethod = null
        prefsManager.simulatedIsGuest = false
    }

    // Helper: Save user profile to Firestore
    private suspend fun saveUserProfileToFirestore(profile: UserProfile) {
        if (firestore != null) {
            try {
                firestore!!.collection("users")
                    .document(profile.uid)
                    .set(profile)
                    .await()
            } catch (e: Exception) {
                Log.e("AuthService", "Failed to save profile to Firestore", e)
            }
        }
    }

    // Helper: Update last login timestamp in Firestore
    private suspend fun updateLastLoginInFirestore(uid: String) {
        if (firestore != null) {
            try {
                firestore!!.collection("users")
                    .document(uid)
                    .update("lastLogin", System.currentTimeMillis())
                    .await()
            } catch (e: Exception) {
                Log.e("AuthService", "Failed to update last login in Firestore", e)
            }
        }
    }

    // Helper: Save user session in shared preferences
    private fun saveLocalSession(profile: UserProfile) {
        prefsManager.isUserLoggedIn = true
        prefsManager.simulatedUid = profile.uid
        prefsManager.simulatedUserName = profile.name
        prefsManager.simulatedUserEmail = profile.email
        prefsManager.simulatedLoginMethod = profile.loginMethod
        prefsManager.simulatedIsGuest = profile.isGuest
    }
}
