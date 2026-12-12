package com.devilgamehub.data.repository

import android.content.Context
import android.util.Log
import com.devilgamehub.data.local.SettingsRepository
import com.devilgamehub.util.GoogleAuthManager
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthRecentLoginRequiredException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

class AuthRepository private constructor(
    private val appContext: Context,
    private val googleAuthManager: GoogleAuthManager = GoogleAuthManager.getInstance(appContext),
    private val settingsRepository: SettingsRepository = SettingsRepository.getInstance(appContext),
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) {
    private val DATABASE_URL = "https://devil-game-hub-default-rtdb.asia-southeast1.firebasedatabase.app"

    private val firebaseAuth: FirebaseAuth = FirebaseAuth.getInstance()
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
    private val db: FirebaseDatabase = FirebaseDatabase.getInstance(DATABASE_URL)

    val currentUser: FirebaseUser?
        get() = firebaseAuth.currentUser

    val isAuthenticated: Boolean
        get() = firebaseAuth.currentUser != null

    suspend fun signInWithGoogle(context: Context): Result<FirebaseUser> {
        val result = googleAuthManager.signInWithGoogle(context)
        return if (result.isSuccess) {
            val user = firebaseAuth.currentUser
            if (user != null) {
                val name = user.displayName ?: user.email?.substringBefore("@") ?: "Gamer"
                val email = user.email ?: "user@devilgamehub.com"
                withContext(ioDispatcher) {
                    settingsRepository.setLoggedInUser(name, email)
                    FriendsRepository.getInstance(appContext).syncUserToFirebase(
                        user.uid,
                        name,
                        email,
                        user.photoUrl?.toString() ?: ""
                    )
                    PresenceManager.getInstance(appContext).syncPresenceImmediately(user)
                }
                Result.success(user)
            } else {
                Result.failure(Exception("Firebase user authenticated but user details null."))
            }
        } else {
            Result.failure(result.exceptionOrNull() ?: Exception("Google Sign-In failed."))
        }
    }

    suspend fun deleteAccount(context: Context): Result<Unit> {
        return withContext(ioDispatcher) {
            try {
                val user = firebaseAuth.currentUser ?: return@withContext Result.failure(Exception("Not logged in."))
                val uid = user.uid

                Log.d("AuthRepository", "=== START PERMANENT ACCOUNT DELETION FOR UID: $uid ===")

                // 1. Fetch customUid
                var customUid = "DGH" + uid.takeLast(6).uppercase()
                try {
                    val userDoc = firestore.collection("users").document(uid).get().await()
                    if (userDoc.exists()) {
                        customUid = userDoc.getString("customUid") ?: customUid
                    }
                } catch (e: Exception) {
                    Log.w("AuthRepository", "Error fetching user doc for customUid: ${e.message}")
                }

                // 2. Delete Firestore User Documents
                try {
                    firestore.collection("users").document(uid).delete().await()
                    firestore.collection("publicProfiles").document(uid).delete().await()
                    firestore.collection("users_by_custom_uid").document(customUid).delete().await()
                } catch (e: Exception) {
                    Log.w("AuthRepository", "Error deleting Firestore user profiles: ${e.message}")
                }

                // 3. Delete Friend Requests
                try {
                    val sentReqs = firestore.collection("friendRequests").whereEqualTo("senderUid", uid).get().await()
                    for (doc in sentReqs.documents) { doc.reference.delete().await() }

                    val recReqs = firestore.collection("friendRequests").whereEqualTo("receiverUid", uid).get().await()
                    for (doc in recReqs.documents) { doc.reference.delete().await() }
                } catch (e: Exception) {
                    Log.w("AuthRepository", "Error deleting friendRequests: ${e.message}")
                }

                // 4. Delete Friendships
                try {
                    val fs1 = firestore.collection("friendships").whereEqualTo("user1Uid", uid).get().await()
                    for (doc in fs1.documents) { doc.reference.delete().await() }

                    val fs2 = firestore.collection("friendships").whereEqualTo("user2Uid", uid).get().await()
                    for (doc in fs2.documents) { doc.reference.delete().await() }
                } catch (e: Exception) {
                    Log.w("AuthRepository", "Error deleting friendships: ${e.message}")
                }

                // 5. Delete Friends Subcollections
                try {
                    val userFriends = firestore.collection("friends").document(uid).collection("user_friends").get().await()
                    for (doc in userFriends.documents) {
                        val friendUid = doc.id
                        // Remove current user from friend's list
                        firestore.collection("friends").document(friendUid).collection("user_friends").document(uid).delete().await()
                        doc.reference.delete().await()
                    }
                    firestore.collection("friends").document(uid).delete().await()
                } catch (e: Exception) {
                    Log.w("AuthRepository", "Error deleting friends subcollections: ${e.message}")
                }

                // 6. Delete Conversations & Messages
                try {
                    val convs = firestore.collection("conversations").whereArrayContains("participantUids", uid).get().await()
                    for (doc in convs.documents) {
                        val msgs = doc.reference.collection("messages").get().await()
                        for (m in msgs.documents) { m.reference.delete().await() }
                        doc.reference.delete().await()
                    }
                } catch (e: Exception) {
                    Log.w("AuthRepository", "Error deleting conversations: ${e.message}")
                }

                // 7. Delete Realtime Database records
                try {
                    db.getReference("users").child(uid).removeValue().await()
                    db.getReference("publicProfiles").child(uid).removeValue().await()
                    db.getReference("users_by_custom_uid").child(customUid).removeValue().await()
                    db.getReference("friend_requests").child(uid).removeValue().await()
                    db.getReference("friends").child(uid).removeValue().await()
                    db.getReference("status").child(uid).removeValue().await()
                } catch (e: Exception) {
                    Log.w("AuthRepository", "Error deleting Realtime DB records: ${e.message}")
                }

                // 8. Delete Firebase Auth Account (With recent login re-auth handling)
                try {
                    user.delete().await()
                } catch (e: FirebaseAuthRecentLoginRequiredException) {
                    Log.w("AuthRepository", "Re-authentication required before account deletion. Re-authenticating...")
                    val reAuthResult = googleAuthManager.signInWithGoogle(context)
                    if (reAuthResult.isSuccess) {
                        firebaseAuth.currentUser?.delete()?.await()
                    } else {
                        return@withContext Result.failure(Exception("Re-authentication failed. Please sign in again to confirm account deletion."))
                    }
                }

                // 9. Clear local session
                googleAuthManager.signOut()
                settingsRepository.logout()

                Log.d("AuthRepository", "=== PERMANENT ACCOUNT DELETION COMPLETED SUCCESSFULLY ===")
                Result.success(Unit)
            } catch (e: Exception) {
                Log.e("AuthRepository", "Error permanently deleting account", e)
                Result.failure(e)
            }
        }
    }

    suspend fun signOut() {
        withContext(ioDispatcher) {
            try {
                // 1. Explicitly set offline in Realtime DB & Firestore before signing out
                PresenceManager.getInstance(appContext).goOfflineOnLogout()
            } catch (e: Exception) {
                Log.w("AuthRepository", "Error running goOfflineOnLogout: ${e.message}")
            }

            // 2. Sign out from Google & Firebase Auth
            googleAuthManager.signOut()
            firebaseAuth.signOut()
            settingsRepository.logout()
        }
    }

    companion object {
        @Volatile
        private var INSTANCE: AuthRepository? = null

        fun getInstance(context: Context): AuthRepository {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: AuthRepository(context.applicationContext).also { INSTANCE = it }
            }
        }
    }
}
