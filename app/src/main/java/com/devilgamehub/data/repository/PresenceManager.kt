package com.devilgamehub.data.repository

import android.content.Context
import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ServerValue
import com.google.firebase.database.ValueEventListener
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

class PresenceManager private constructor(context: Context) {

    private val ASIA_DATABASE_URL = "https://devil-game-hub-default-rtdb.asia-southeast1.firebasedatabase.app"

    private val firebaseAuth = FirebaseAuth.getInstance()
    private val defaultDb = FirebaseDatabase.getInstance()
    private val asiaDb = try { FirebaseDatabase.getInstance(ASIA_DATABASE_URL) } catch (_: Exception) { defaultDb }
    private val firestore = FirebaseFirestore.getInstance()
    private val scope = CoroutineScope(Dispatchers.IO)

    private var connectedListenerDefault: ValueEventListener? = null
    private var connectedListenerAsia: ValueEventListener? = null
    private var currentGameTitle: String? = null

    init {
        Log.d("PresenceManager", "PresenceManager initialized with Default DB & Asia DB instances.")
        firebaseAuth.addAuthStateListener { auth ->
            val user = auth.currentUser
            if (user != null) {
                Log.d("PresenceManager", "AuthStateListener fired: Authenticated UID = '${user.uid}', Email = '${user.email}'")
                setupNativePresence(user.uid)
            } else {
                Log.d("PresenceManager", "AuthStateListener fired: No authenticated user. Removing presence.")
                removeNativePresence()
            }
        }
    }

    fun syncPresenceImmediately(user: FirebaseUser) {
        Log.d("PresenceManager", "=== SYNC PRESENCE IMMEDIATELY FOR UID: ${user.uid} ===")
        setupNativePresence(user.uid)
    }

    fun setupNativePresence(uid: String) {
        val databases = listOf(defaultDb, asiaDb).distinct()

        for (db in databases) {
            val userStatusRef = db.getReference("status").child(uid)
            val connectedRef = db.getReference(".info/connected")

            Log.d("PresenceManager", "=== EXECUTING PRESENCE SETUP FOR PATH: 'status/$uid' on DB instance: ${db.reference} ===")

            // Force immediate status write to status/$uid on this database instance
            val initialMap = mapOf(
                "isOnline" to true,
                "currentGameTitle" to currentGameTitle,
                "lastSeen" to ServerValue.TIMESTAMP
            )

            userStatusRef.setValue(initialMap)
                .addOnSuccessListener {
                    Log.d("PresenceManager", "SUCCESS! Node 'status/$uid' created successfully at ${db.reference}!")
                }
                .addOnFailureListener { exception ->
                    Log.e("PresenceManager", "FAILURE! Could not write to 'status/$uid' at ${db.reference}: ${exception.message}", exception)
                }

            val connectedListener = object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val connected = snapshot.getValue(Boolean::class.java) ?: false
                    Log.d("PresenceManager", "RTDB .info/connected callback for ${db.reference}: connected=$connected for UID=$uid")
                    if (connected) {
                        val offlineMap = mapOf(
                            "isOnline" to false,
                            "lastSeen" to ServerValue.TIMESTAMP,
                            "currentGameTitle" to null
                        )

                        // 1. MUST register onDisconnect FIRST on server
                        userStatusRef.onDisconnect().setValue(offlineMap)
                            .addOnSuccessListener {
                                Log.d("PresenceManager", "onDisconnect handler ARMED SUCCESS on server at ${db.reference} for path 'status/$uid'")

                                // 2. Set user Online AFTER onDisconnect is armed on server
                                val onlineMap = mapOf(
                                    "isOnline" to true,
                                    "lastSeen" to ServerValue.TIMESTAMP,
                                    "currentGameTitle" to currentGameTitle
                                )

                                userStatusRef.setValue(onlineMap)
                                    .addOnSuccessListener {
                                        Log.d("PresenceManager", "RTDB status successfully updated to ONLINE at ${db.reference} for path 'status/$uid'")
                                    }
                                    .addOnFailureListener { err ->
                                        Log.e("PresenceManager", "RTDB status ONLINE update FAILED at ${db.reference} for path 'status/$uid': ${err.message}", err)
                                    }
                            }
                            .addOnFailureListener { err ->
                                Log.e("PresenceManager", "onDisconnect arming FAILED at ${db.reference} for path 'status/$uid': ${err.message}", err)
                            }
                    }
                }

                override fun onCancelled(error: DatabaseError) {
                    Log.w("PresenceManager", "Presence listener cancelled: ${error.message}")
                }
            }

            connectedRef.addValueEventListener(connectedListener)
            if (db == defaultDb) connectedListenerDefault = connectedListener else connectedListenerAsia = connectedListener
        }

        // Sync to Cloud Firestore
        scope.launch {
            try {
                firestore.collection("users").document(uid).update(
                    "isOnline", true,
                    "lastSeen", System.currentTimeMillis(),
                    "currentGameTitle", currentGameTitle
                )
                firestore.collection("publicProfiles").document(uid).update(
                    "isOnline", true,
                    "lastSeen", System.currentTimeMillis()
                )
                Log.d("PresenceManager", "Firestore status successfully updated to ONLINE for UID: $uid")
            } catch (e: Exception) {
                Log.w("PresenceManager", "Error updating Firestore online status: ${e.message}")
            }
        }
    }

    suspend fun goOfflineOnLogout(): Result<Unit> {
        return withContext(Dispatchers.IO) {
            try {
                val user = firebaseAuth.currentUser ?: return@withContext Result.success(Unit)
                val uid = user.uid

                Log.d("PresenceManager", "=== EXPLICIT LOGOUT PRESENCE CLEANUP FOR UID: $uid ===")

                removeNativePresence()

                val offlineMap = mapOf(
                    "isOnline" to false,
                    "lastSeen" to ServerValue.TIMESTAMP,
                    "currentGameTitle" to null
                )

                // 1. Cancel onDisconnect and write offline state to RTDB on both instances
                val databases = listOf(defaultDb, asiaDb).distinct()
                for (db in databases) {
                    try {
                        val userStatusRef = db.getReference("status").child(uid)
                        userStatusRef.onDisconnect().cancel().await()
                        userStatusRef.setValue(offlineMap).await()
                        Log.d("PresenceManager", "RTDB path 'status/$uid' successfully set to OFFLINE on logout at ${db.reference}")
                    } catch (e: Exception) {
                        Log.w("PresenceManager", "Error writing RTDB offline on logout at ${db.reference}: ${e.message}")
                    }
                }

                // 2. Write offline state to Firestore
                val now = System.currentTimeMillis()
                try {
                    firestore.collection("users").document(uid).update(
                        "isOnline", false,
                        "lastSeen", now,
                        "currentGameTitle", null
                    ).await()

                    firestore.collection("publicProfiles").document(uid).update(
                        "isOnline", false,
                        "lastSeen", now
                    ).await()
                } catch (_: Exception) {}

                Log.d("PresenceManager", "=== EXPLICIT LOGOUT PRESENCE CLEANUP SUCCESS FOR UID: $uid ===")
                Result.success(Unit)
            } catch (e: Exception) {
                Log.e("PresenceManager", "Error setting offline status on logout", e)
                Result.failure(e)
            }
        }
    }

    fun setPlayingGame(gameTitle: String) {
        val user = firebaseAuth.currentUser ?: return
        currentGameTitle = gameTitle

        Log.d("PresenceManager", "Setting user status to Playing Game: '$gameTitle' for UID: ${user.uid}")

        val updates = mapOf<String, Any?>(
            "isOnline" to true,
            "currentGameTitle" to gameTitle,
            "lastSeen" to ServerValue.TIMESTAMP
        )

        listOf(defaultDb, asiaDb).distinct().forEach { db ->
            db.getReference("status").child(user.uid).updateChildren(updates)
        }

        scope.launch {
            try {
                firestore.collection("users").document(user.uid).update(
                    "isOnline", true,
                    "currentGameTitle", gameTitle,
                    "lastSeen", System.currentTimeMillis()
                )
            } catch (e: Exception) {
                Log.w("PresenceManager", "Error updating Firestore in-game status: ${e.message}")
            }
        }
    }

    fun exitGame() {
        val user = firebaseAuth.currentUser ?: return
        currentGameTitle = null

        Log.d("PresenceManager", "User exited game. Resetting status to Online for UID: ${user.uid}")

        val updates = mapOf<String, Any?>(
            "isOnline" to true,
            "currentGameTitle" to null,
            "lastSeen" to ServerValue.TIMESTAMP
        )

        listOf(defaultDb, asiaDb).distinct().forEach { db ->
            db.getReference("status").child(user.uid).updateChildren(updates)
        }

        scope.launch {
            try {
                firestore.collection("users").document(user.uid).update(
                    "isOnline", true,
                    "currentGameTitle", null,
                    "lastSeen", System.currentTimeMillis()
                )
            } catch (e: Exception) {
                Log.w("PresenceManager", "Error clearing Firestore in-game status: ${e.message}")
            }
        }
    }

    fun setAppForeground() {
        val user = firebaseAuth.currentUser ?: return
        Log.d("PresenceManager", "App foregrounded for UID '${user.uid}'. Re-arming onDisconnect & restoring Online status.")

        val offlineMap = mapOf(
            "isOnline" to false,
            "lastSeen" to ServerValue.TIMESTAMP,
            "currentGameTitle" to null
        )

        val onlineMap = mapOf(
            "isOnline" to true,
            "lastSeen" to ServerValue.TIMESTAMP,
            "currentGameTitle" to currentGameTitle
        )

        listOf(defaultDb, asiaDb).distinct().forEach { db ->
            val userStatusRef = db.getReference("status").child(user.uid)
            userStatusRef.onDisconnect().setValue(offlineMap).addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    Log.d("PresenceManager", "onDisconnect ARMED SUCCESS on foreground transition at ${db.reference} for UID: ${user.uid}")
                }

                userStatusRef.setValue(onlineMap).addOnCompleteListener { onlineTask ->
                    if (onlineTask.isSuccessful) {
                        Log.d("PresenceManager", "RTDB status successfully restored to ONLINE on foreground at ${db.reference} for UID: ${user.uid}")
                    }
                }
            }
        }

        scope.launch {
            try {
                firestore.collection("users").document(user.uid).update(
                    "isOnline", true,
                    "lastSeen", System.currentTimeMillis(),
                    "currentGameTitle", currentGameTitle
                )
                firestore.collection("publicProfiles").document(user.uid).update(
                    "isOnline", true,
                    "lastSeen", System.currentTimeMillis()
                )
                Log.d("PresenceManager", "Firestore status successfully restored to ONLINE on foreground for UID: ${user.uid}")
            } catch (e: Exception) {
                Log.w("PresenceManager", "Error updating Firestore foreground status: ${e.message}")
            }
        }
    }

    fun setAppBackground() {
        val user = firebaseAuth.currentUser ?: return
        Log.d("PresenceManager", "App backgrounded. Marking user Offline for UID: ${user.uid}")

        val updates = mapOf<String, Any?>(
            "isOnline" to false,
            "currentGameTitle" to null,
            "lastSeen" to ServerValue.TIMESTAMP
        )

        listOf(defaultDb, asiaDb).distinct().forEach { db ->
            db.getReference("status").child(user.uid).updateChildren(updates)
        }

        scope.launch {
            try {
                firestore.collection("users").document(user.uid).update(
                    "isOnline", false,
                    "lastSeen", System.currentTimeMillis(),
                    "currentGameTitle", null
                )
            } catch (_: Exception) {}
        }
    }

    private fun removeNativePresence() {
        connectedListenerDefault?.let {
            defaultDb.getReference(".info/connected").removeEventListener(it)
        }
        connectedListenerAsia?.let {
            asiaDb.getReference(".info/connected").removeEventListener(it)
        }
        connectedListenerDefault = null
        connectedListenerAsia = null
        currentGameTitle = null
    }

    companion object {
        @Volatile
        private var INSTANCE: PresenceManager? = null

        fun getInstance(context: Context): PresenceManager {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: PresenceManager(context.applicationContext).also { INSTANCE = it }
            }
        }
    }
}
