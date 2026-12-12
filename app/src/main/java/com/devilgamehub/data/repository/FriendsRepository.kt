package com.devilgamehub.data.repository

import android.content.Context
import android.util.Log
import com.devilgamehub.data.model.Friend
import com.devilgamehub.data.model.FriendRequest
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout

class FriendsRepository private constructor(context: Context) {

    private val DATABASE_URL = "https://devil-game-hub-default-rtdb.asia-southeast1.firebasedatabase.app"

    private val firebaseAuth = FirebaseAuth.getInstance()
    private val db = FirebaseDatabase.getInstance(DATABASE_URL)
    private val firestore = FirebaseFirestore.getInstance()
    private val scope = CoroutineScope(Dispatchers.IO)

    private val _onlineFriends = MutableStateFlow<List<Friend>>(emptyList())
    val onlineFriends: StateFlow<List<Friend>> = _onlineFriends.asStateFlow()

    private val _offlineFriends = MutableStateFlow<List<Friend>>(emptyList())
    val offlineFriends: StateFlow<List<Friend>> = _offlineFriends.asStateFlow()

    private val _friendRequests = MutableStateFlow<List<FriendRequest>>(emptyList())
    val friendRequests: StateFlow<List<FriendRequest>> = _friendRequests.asStateFlow()

    private val _sentRequestTargetUid = MutableStateFlow<String?>(null)
    val sentRequestTargetUid: StateFlow<String?> = _sentRequestTargetUid.asStateFlow()

    private val _currentCustomUid = MutableStateFlow<String>("")
    val currentCustomUid: StateFlow<String> = _currentCustomUid.asStateFlow()

    private val activePresenceListeners = mutableMapOf<String, ValueEventListener>()
    private val activeFirestoreProfileListeners = mutableMapOf<String, ListenerRegistration>()
    private val liveFriendPresenceMap = mutableMapOf<String, Pair<Boolean, String?>>()
    private var cachedRawFriends = listOf<Friend>()

    init {
        firebaseAuth.addAuthStateListener { auth ->
            val user = auth.currentUser
            if (user != null) {
                scope.launch {
                    syncUserToFirebase(user.uid, user.displayName ?: "Gamer", user.email ?: "", user.photoUrl?.toString() ?: "")
                    attachFirebaseListeners(user.uid)
                }
            } else {
                clearAllListeners()
                _onlineFriends.value = emptyList()
                _offlineFriends.value = emptyList()
                _friendRequests.value = emptyList()
                _currentCustomUid.value = ""
            }
        }
    }

    suspend fun syncUserToFirebase(uid: String, name: String, email: String, photoUrl: String) {
        val customUid = getOrCreateSequentialCustomUid(uid)
        _currentCustomUid.value = customUid
        val now = System.currentTimeMillis()

        val userMap = mapOf(
            "uid" to uid,
            "customUid" to customUid,
            "displayName" to name,
            "email" to email,
            "photoUrl" to photoUrl,
            "isOnline" to true,
            "lastSeen" to now,
            "createdAt" to now
        )

        val publicProfileMap = mapOf(
            "uid" to uid,
            "customUid" to customUid,
            "displayName" to name,
            "photoUrl" to photoUrl,
            "isOnline" to true,
            "lastSeen" to now
        )

        val customUidMap = mapOf(
            "uid" to uid,
            "customUid" to customUid,
            "displayName" to name,
            "photoUrl" to photoUrl
        )

        // Single Authoritative Source: Cloud Firestore
        try {
            firestore.collection("users").document(uid).set(userMap).await()
            firestore.collection("publicProfiles").document(uid).set(publicProfileMap).await()
            firestore.collection("users_by_custom_uid").document(customUid).set(customUidMap).await()
            Log.d("FriendsRepository", "User profile synchronized successfully in Firestore: uid=$uid, customUid=$customUid")
        } catch (e: Exception) {
            Log.w("FriendsRepository", "Firestore user sync error: ${e.message}")
        }
    }

    private suspend fun getOrCreateSequentialCustomUid(uid: String): String {
        return try {
            val userDoc = firestore.collection("users").document(uid).get().await()
            if (userDoc.exists()) {
                val existingCustomUid = userDoc.getString("customUid")
                if (!existingCustomUid.isNullOrBlank()) {
                    return existingCustomUid
                }
            }

            "DGH" + uid.takeLast(6).uppercase()
        } catch (_: Exception) {
            "DGH" + uid.takeLast(6).uppercase()
        }
    }

    private fun attachFirebaseListeners(currentUid: String) {
        // Authoritative Real-time Listener for friendRequests collection in Cloud Firestore
        firestore.collection("friendRequests")
            .whereEqualTo("receiverUid", currentUid)
            .whereEqualTo("status", "pending")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.w("FriendsRepository", "Firestore friendRequests listener error: ${error.message}")
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val requestsList = mutableListOf<FriendRequest>()
                    for (doc in snapshot.documents) {
                        val reqId = doc.id
                        val senderUid = doc.getString("senderUid") ?: continue
                        val senderName = doc.getString("senderName") ?: "Gamer"
                        val senderAvatarUrl = doc.getString("senderAvatarUrl") ?: ""
                        val timestampLong = doc.getLong("createdAt") ?: System.currentTimeMillis()

                        requestsList.add(
                            FriendRequest(
                                requestId = reqId,
                                senderUid = senderUid,
                                senderName = senderName,
                                senderAvatarUrl = senderAvatarUrl,
                                timestamp = calculateTimeAgo(timestampLong),
                                initial = senderName.take(1).uppercase()
                            )
                        )
                    }
                    _friendRequests.value = requestsList
                }
            }

        // Authoritative Real-time Listener for accepted friends collection in Cloud Firestore
        firestore.collection("friends")
            .document(currentUid)
            .collection("user_friends")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.w("FriendsRepository", "Firestore friends listener error: ${error.message}")
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val rawList = mutableListOf<Friend>()

                    for (doc in snapshot.documents) {
                        val friendAuthUid = doc.id
                        val friendName = doc.getString("displayName") ?: doc.getString("friendName") ?: "Gamer"
                        val friendCustomUid = doc.getString("customUid") ?: doc.getString("friendCustomUid") ?: ("DGH" + friendAuthUid.takeLast(6).uppercase())
                        val friendAvatarUrl = doc.getString("photoUrl") ?: doc.getString("friendAvatarUrl") ?: ""

                        rawList.add(
                            Friend(
                                uid = friendCustomUid,
                                authUid = friendAuthUid,
                                name = friendName,
                                avatarUrl = friendAvatarUrl,
                                isOnline = false, // 100% managed by Realtime DB presence listener
                                currentActivity = "Offline",
                                initial = friendName.take(1).uppercase()
                            )
                        )
                    }

                    cachedRawFriends = rawList
                    attachIndividualPresenceListeners(rawList)
                }
            }
    }

    private fun attachIndividualPresenceListeners(friends: List<Friend>) {
        val currentAuthUids = friends.map { it.authUid }.toSet()

        // Clean up listeners for removed friends
        activePresenceListeners.keys.filter { it !in currentAuthUids }.forEach { oldUid ->
            db.getReference("status").child(oldUid).removeEventListener(activePresenceListeners[oldUid]!!)
            activePresenceListeners.remove(oldUid)
            activeFirestoreProfileListeners[oldUid]?.remove()
            activeFirestoreProfileListeners.remove(oldUid)
            liveFriendPresenceMap.remove(oldUid)
        }

        for (friend in friends) {
            val fUid = friend.authUid
            if (fUid.isBlank()) continue

            // 1. RTDB Status Listener is 100% AUTHORITATIVE for Presence
            if (!activePresenceListeners.containsKey(fUid)) {
                val listener = object : ValueEventListener {
                    override fun onDataChange(snapshot: DataSnapshot) {
                        val isOnline = snapshot.child("isOnline").getValue(Boolean::class.java) ?: false
                        val gameTitle = snapshot.child("currentGameTitle").getValue(String::class.java)
                        Log.d("FriendsRepository", "AUTHORITATIVE RTDB presence snapshot updated for friend '$fUid': isOnline=$isOnline, gameTitle=$gameTitle")
                        liveFriendPresenceMap[fUid] = Pair(isOnline, gameTitle)
                        recomputeFriendsLists()
                    }

                    override fun onCancelled(error: DatabaseError) {
                        Log.w("FriendsRepository", "RTDB presence listener cancelled for '$fUid': ${error.message}")
                    }
                }
                db.getReference("status").child(fUid).addValueEventListener(listener)
                activePresenceListeners[fUid] = listener
            }

            // 2. Firestore Profile Info Listener (displayName, avatarUrl ONLY - DOES NOT TOUCH PRESENCE)
            if (!activeFirestoreProfileListeners.containsKey(fUid)) {
                val reg = firestore.collection("users").document(fUid).addSnapshotListener { doc, err ->
                    if (err != null || doc == null || !doc.exists()) return@addSnapshotListener
                    val updatedName = doc.getString("displayName") ?: friend.name
                    val updatedAvatar = doc.getString("photoUrl") ?: friend.avatarUrl
                    cachedRawFriends = cachedRawFriends.map {
                        if (it.authUid == fUid) it.copy(name = updatedName, avatarUrl = updatedAvatar) else it
                    }
                    recomputeFriendsLists()
                }
                activeFirestoreProfileListeners[fUid] = reg
            }
        }

        recomputeFriendsLists()
    }

    private fun recomputeFriendsLists() {
        if (cachedRawFriends.isEmpty()) {
            _onlineFriends.value = emptyList()
            _offlineFriends.value = emptyList()
            return
        }

        val onlineList = mutableListOf<Friend>()
        val offlineList = mutableListOf<Friend>()

        for (friend in cachedRawFriends) {
            val presenceInfo = liveFriendPresenceMap[friend.authUid]
            val isOnline = presenceInfo?.first ?: false
            val gameTitle = presenceInfo?.second

            val activityStatus = when {
                !isOnline -> "Offline"
                !gameTitle.isNullOrBlank() -> "Online • In Game"
                else -> "Online"
            }

            val updatedFriend = friend.copy(
                isOnline = isOnline,
                currentActivity = activityStatus
            )

            if (isOnline) onlineList.add(updatedFriend) else offlineList.add(updatedFriend)
        }

        _onlineFriends.value = onlineList
        _offlineFriends.value = offlineList
        Log.d("FriendsRepository", "Recomputed Friends UI State: Online Count=${onlineList.size}, Offline Count=${offlineList.size}")
    }

    private fun clearAllListeners() {
        activePresenceListeners.forEach { (fUid, listener) ->
            db.getReference("status").child(fUid).removeEventListener(listener)
        }
        activePresenceListeners.clear()

        activeFirestoreProfileListeners.values.forEach { it.remove() }
        activeFirestoreProfileListeners.clear()

        liveFriendPresenceMap.clear()
        cachedRawFriends = emptyList()
    }

    suspend fun sendFriendRequest(targetQuery: String): Result<String> {
        return withContext(Dispatchers.IO) {
            try {
                withTimeout(10000L) {
                    val current = firebaseAuth.currentUser ?: return@withTimeout Result.failure(Exception("Not logged in. Please sign in with Google."))
                    val cleanQuery = targetQuery.trim()
                    if (cleanQuery.isBlank()) {
                        return@withTimeout Result.failure(Exception("Please enter a valid player UID or username."))
                    }

                    val currentCustomUid = _currentCustomUid.value.ifBlank { "DGH" + current.uid.takeLast(6).uppercase() }

                    syncUserToFirebase(current.uid, current.displayName ?: "Gamer", current.email ?: "", current.photoUrl?.toString() ?: "")

                    val upperQuery = cleanQuery.uppercase()
                    val normalizedCustomUid = if (upperQuery.startsWith("DGH")) upperQuery else "DGH$upperQuery"

                    var targetUid: String? = null
                    var targetCustomUid: String? = null

                    // Search by document ID in users_by_custom_uid
                    try {
                        val fsSnap = firestore.collection("users_by_custom_uid").document(normalizedCustomUid).get().await()
                        if (fsSnap.exists()) {
                            targetUid = fsSnap.getString("uid")
                            targetCustomUid = normalizedCustomUid
                        }
                    } catch (_: Exception) {}

                    // Search users collection
                    if (targetUid == null) {
                        try {
                            val fsQuerySnap = firestore.collection("users")
                                .whereEqualTo("customUid", normalizedCustomUid)
                                .get()
                                .await()
                            if (!fsQuerySnap.isEmpty) {
                                val doc = fsQuerySnap.documents.first()
                                targetUid = doc.id
                                targetCustomUid = doc.getString("customUid") ?: normalizedCustomUid
                            }
                        } catch (_: Exception) {}
                    }

                    // Direct Firebase Auth UID lookup
                    if (targetUid == null) {
                        try {
                            val directFsDoc = firestore.collection("users").document(cleanQuery).get().await()
                            if (directFsDoc.exists()) {
                                targetUid = cleanQuery
                                targetCustomUid = directFsDoc.getString("customUid") ?: ("DGH" + cleanQuery.takeLast(6).uppercase())
                            }
                        } catch (_: Exception) {}
                    }

                    if (targetUid == null) {
                        return@withTimeout Result.failure(Exception("Player '$targetQuery' not found in Devil Game Hub database."))
                    }

                    if (targetUid == current.uid) {
                        return@withTimeout Result.failure(Exception("You cannot send a friend request to yourself."))
                    }

                    var isAlreadyFriend = false
                    try {
                        val fsFriendSnap = firestore.collection("friends").document(current.uid).collection("user_friends").document(targetUid).get().await()
                        if (fsFriendSnap.exists()) isAlreadyFriend = true
                    } catch (_: Exception) {}

                    if (isAlreadyFriend) {
                        return@withTimeout Result.failure(Exception("You are already friends with this player."))
                    }

                    var isAlreadyPending = false
                    val reqDocId = "${current.uid}_${targetUid}"
                    try {
                        val fsReqSnap = firestore.collection("friendRequests").document(reqDocId).get().await()
                        if (fsReqSnap.exists() && fsReqSnap.getString("status") == "pending") {
                            isAlreadyPending = true
                        }
                    } catch (_: Exception) {}

                    if (isAlreadyPending) {
                        return@withTimeout Result.failure(Exception("Friend request already sent and pending approval."))
                    }

                    val now = System.currentTimeMillis()
                    val reqMap = mapOf(
                        "requestId" to reqDocId,
                        "senderUid" to current.uid,
                        "senderCustomUid" to currentCustomUid,
                        "senderName" to (current.displayName?.ifBlank { null } ?: "Gamer"),
                        "senderAvatarUrl" to (current.photoUrl?.toString() ?: ""),
                        "receiverUid" to targetUid,
                        "receiverCustomUid" to (targetCustomUid ?: "DGH_TARGET"),
                        "status" to "pending",
                        "createdAt" to now,
                        "updatedAt" to now,
                        "timestamp" to now
                    )

                    firestore.collection("friendRequests").document(reqDocId).set(reqMap).await()

                    try {
                        db.getReference("friend_requests").child(targetUid).child(current.uid).setValue(reqMap).await()
                    } catch (_: Exception) {}

                    val resolvedCustomUid = targetCustomUid ?: ("DGH" + targetUid.takeLast(6).uppercase())
                    _sentRequestTargetUid.value = resolvedCustomUid

                    Result.success(resolvedCustomUid)
                }
            } catch (e: TimeoutCancellationException) {
                Log.e("FriendsRepository", "Request timed out", e)
                Result.failure(Exception("Operation timed out. Please check your internet connection."))
            } catch (e: Exception) {
                Log.e("FriendsRepository", "Error sending friend request", e)
                val errorMsg = when {
                    e.message?.contains("Permission denied", ignoreCase = true) == true ->
                        "Firebase Permission Denied. Please set Firestore Rules in Firebase Console."
                    else -> e.message ?: "Failed to send friend request. Check network connection."
                }
                Result.failure(Exception(errorMsg))
            }
        }
    }

    suspend fun acceptFriendRequest(senderUid: String): Result<Unit> {
        return withContext(Dispatchers.IO) {
            try {
                withTimeout(10000L) {
                    val current = firebaseAuth.currentUser ?: return@withTimeout Result.failure(Exception("Not logged in"))
                    val currentCustomUid = _currentCustomUid.value.ifBlank { "DGH" + current.uid.takeLast(6).uppercase() }

                    var senderName = "Gamer"
                    var senderAvatarUrl = ""
                    var senderCustomUid = "DGH" + senderUid.takeLast(6).uppercase()

                    try {
                        val senderDoc = firestore.collection("users").document(senderUid).get().await()
                        if (senderDoc.exists()) {
                            senderName = senderDoc.getString("displayName") ?: "Gamer"
                            senderAvatarUrl = senderDoc.getString("photoUrl") ?: ""
                            senderCustomUid = senderDoc.getString("customUid") ?: ("DGH" + senderUid.takeLast(6).uppercase())
                        }
                    } catch (_: Exception) {}

                    val now = System.currentTimeMillis()
                    val friendshipId = if (current.uid < senderUid) "${current.uid}_${senderUid}" else "${senderUid}_${current.uid}"

                    val friendshipMap = mapOf(
                        "friendshipId" to friendshipId,
                        "user1Uid" to if (current.uid < senderUid) current.uid else senderUid,
                        "user2Uid" to if (current.uid < senderUid) senderUid else current.uid,
                        "createdAt" to now
                    )
                    firestore.collection("friendships").document(friendshipId).set(friendshipMap).await()

                    val friendDataA = mapOf(
                        "uid" to senderUid,
                        "friendUid" to senderUid,
                        "customUid" to senderCustomUid,
                        "friendCustomUid" to senderCustomUid,
                        "displayName" to senderName,
                        "friendName" to senderName,
                        "photoUrl" to senderAvatarUrl,
                        "friendAvatarUrl" to senderAvatarUrl,
                        "isOnline" to true,
                        "addedAt" to now
                    )

                    val friendDataB = mapOf(
                        "uid" to current.uid,
                        "friendUid" to current.uid,
                        "customUid" to currentCustomUid,
                        "friendCustomUid" to currentCustomUid,
                        "displayName" to (current.displayName ?: "Gamer"),
                        "friendName" to (current.displayName ?: "Gamer"),
                        "photoUrl" to (current.photoUrl?.toString() ?: ""),
                        "friendAvatarUrl" to (current.photoUrl?.toString() ?: ""),
                        "isOnline" to true,
                        "addedAt" to now
                    )

                    firestore.collection("friends").document(current.uid).collection("user_friends").document(senderUid).set(friendDataA).await()
                    firestore.collection("friends").document(senderUid).collection("user_friends").document(current.uid).set(friendDataB).await()

                    val reqId = "${senderUid}_${current.uid}"
                    firestore.collection("friendRequests").document(reqId).update("status", "accepted", "updatedAt", now).await()

                    try {
                        val updates = mutableMapOf<String, Any?>()
                        updates["friends/${current.uid}/$senderUid"] = friendDataA
                        updates["friends/$senderUid/${current.uid}"] = friendDataB
                        updates["friend_requests/${current.uid}/$senderUid"] = null
                        db.reference.updateChildren(updates).await()
                    } catch (_: Exception) {}

                    Result.success(Unit)
                }
            } catch (e: Exception) {
                Log.e("FriendsRepository", "Error accepting friend request", e)
                Result.failure(e)
            }
        }
    }

    suspend fun rejectFriendRequest(senderUid: String): Result<Unit> {
        return withContext(Dispatchers.IO) {
            try {
                withTimeout(10000L) {
                    val current = firebaseAuth.currentUser ?: return@withTimeout Result.failure(Exception("Not logged in"))
                    val reqId = "${senderUid}_${current.uid}"
                    val now = System.currentTimeMillis()

                    try {
                        firestore.collection("friendRequests").document(reqId).update("status", "rejected", "updatedAt", now).await()
                    } catch (_: Exception) {}

                    try {
                        db.getReference("friend_requests").child(current.uid).child(senderUid).removeValue().await()
                    } catch (_: Exception) {}

                    Result.success(Unit)
                }
            } catch (e: Exception) {
                Log.e("FriendsRepository", "Error rejecting friend request", e)
                Result.failure(e)
            }
        }
    }

    fun clearSentRequestTarget() {
        _sentRequestTargetUid.value = null
    }

    private fun calculateTimeAgo(timestampMs: Long): String {
        val diffSec = (System.currentTimeMillis() - timestampMs) / 1000
        return when {
            diffSec < 60 -> "Just now"
            diffSec < 3600 -> "${diffSec / 60} min ago"
            diffSec < 86400 -> "${diffSec / 3600} hour ago"
            else -> "${diffSec / 86400} day ago"
        }
    }

    companion object {
        @Volatile
        private var INSTANCE: FriendsRepository? = null

        fun getInstance(context: Context): FriendsRepository {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: FriendsRepository(context.applicationContext).also { INSTANCE = it }
            }
        }
    }
}
