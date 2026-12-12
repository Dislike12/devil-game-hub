package com.devilgamehub.data.repository

import android.content.Context
import android.util.Log
import com.devilgamehub.data.model.ChatMessage
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ChatRepository private constructor(context: Context) {

    private val DATABASE_URL = "https://devil-game-hub-default-rtdb.asia-southeast1.firebasedatabase.app"

    private val firebaseAuth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()
    private val db = FirebaseDatabase.getInstance(DATABASE_URL)
    private val scope = CoroutineScope(Dispatchers.IO)

    private val _messages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val messages: StateFlow<List<ChatMessage>> = _messages.asStateFlow()

    private var firestoreListener: ListenerRegistration? = null
    private var activeRtdbListener: ValueEventListener? = null
    var activeChatId: String? = null

    private fun getConversationId(uid1: String, uid2: String): String {
        return if (uid1 < uid2) "${uid1}_${uid2}" else "${uid2}_${uid1}"
    }

    fun startListeningToMessages(friendUid: String) {
        val current = firebaseAuth.currentUser ?: return
        val conversationId = getConversationId(current.uid, friendUid)
        activeChatId = conversationId

        Log.d("ChatRepository", "=== START LISTENING TO CHAT: $conversationId ===")

        // 1. Authoritative Firestore Snapshot Listener
        firestoreListener?.remove()
        firestoreListener = firestore.collection("conversations")
            .document(conversationId)
            .collection("messages")
            .orderBy("sentAt")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.w("ChatRepository", "Firestore messages listener error: ${error.message}")
                    return@addSnapshotListener
                }
                val list = mutableListOf<ChatMessage>()
                if (snapshot != null) {
                    for (doc in snapshot.documents) {
                        val msgId = doc.id
                        val senderUid = doc.getString("senderUid") ?: ""
                        val senderName = doc.getString("senderName") ?: "Gamer"
                        val text = doc.getString("text") ?: ""
                        val sentAt = doc.getLong("sentAt") ?: doc.getLong("timestamp") ?: System.currentTimeMillis()
                        val seen = doc.getBoolean("seen") ?: doc.getBoolean("isSeen") ?: false
                        val isDeletedForMe = doc.getBoolean("deletedFor_${current.uid}") ?: false

                        if (!isDeletedForMe) {
                            list.add(
                                ChatMessage(
                                    messageId = msgId,
                                    senderUid = senderUid,
                                    senderName = senderName,
                                    text = text,
                                    timestamp = sentAt,
                                    isSeen = seen,
                                    formattedTime = formatTimestamp(sentAt)
                                )
                            )
                        }
                    }
                }

                _messages.value = list

                // Automatically mark incoming unseen messages as seen by receiver
                if (list.any { it.senderUid != current.uid && !it.isSeen }) {
                    scope.launch {
                        markMessagesAsSeen(conversationId, current.uid)
                    }
                }
            }

        // 2. Realtime Database Fallback Listener
        val chatRef = db.getReference("chats").child(conversationId).child("messages")
        activeRtdbListener?.let { chatRef.removeEventListener(it) }

        activeRtdbListener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (_messages.value.isNotEmpty()) return // Firestore takes priority
                val list = mutableListOf<ChatMessage>()
                for (child in snapshot.children) {
                    val msgId = child.key ?: continue
                    val senderUid = child.child("senderUid").getValue(String::class.java) ?: ""
                    val senderName = child.child("senderName").getValue(String::class.java) ?: "Gamer"
                    val text = child.child("text").getValue(String::class.java) ?: ""
                    val sentAt = child.child("sentAt").getValue(Long::class.java) ?: child.child("timestamp").getValue(Long::class.java) ?: System.currentTimeMillis()
                    val seen = child.child("seen").getValue(Boolean::class.java) ?: child.child("isSeen").getValue(Boolean::class.java) ?: false
                    val isDeletedForMe = child.child("deletedFor_${current.uid}").getValue(Boolean::class.java) ?: false

                    if (!isDeletedForMe) {
                        list.add(
                            ChatMessage(
                                messageId = msgId,
                                senderUid = senderUid,
                                senderName = senderName,
                                text = text,
                                timestamp = sentAt,
                                isSeen = seen,
                                formattedTime = formatTimestamp(sentAt)
                            )
                        )
                    }
                }
                if (list.isNotEmpty()) {
                    _messages.value = list
                }
            }

            override fun onCancelled(error: DatabaseError) {
                Log.w("ChatRepository", "RTDB chat listener cancelled: ${error.message}")
            }
        }

        try {
            chatRef.addValueEventListener(activeRtdbListener!!)
        } catch (e: Exception) {
            Log.w("ChatRepository", "Could not attach RTDB listener: ${e.message}")
        }
    }

    suspend fun sendMessage(friendUid: String, text: String): Result<Unit> {
        return withContext(Dispatchers.IO) {
            try {
                val current = firebaseAuth.currentUser ?: return@withContext Result.failure(Exception("Not logged in"))
                val cleanText = text.trim()
                if (cleanText.isBlank()) return@withContext Result.failure(Exception("Message is empty"))

                val conversationId = getConversationId(current.uid, friendUid)
                val msgId = "msg_${System.currentTimeMillis()}_${(1000..9999).random()}"
                val now = System.currentTimeMillis()

                val msgMap = mapOf(
                    "messageId" to msgId,
                    "senderUid" to current.uid,
                    "receiverUid" to friendUid,
                    "senderName" to (current.displayName?.ifBlank { null } ?: "Gamer"),
                    "text" to cleanText,
                    "sentAt" to now,
                    "timestamp" to now,
                    "seen" to false,
                    "isSeen" to false,
                    "seenAt" to 0L
                )

                val conversationMap = mapOf(
                    "conversationId" to conversationId,
                    "participantUids" to listOf(current.uid, friendUid),
                    "createdAt" to now,
                    "updatedAt" to now,
                    "lastMessage" to cleanText,
                    "lastMessageAt" to now,
                    "lastMessageSenderUid" to current.uid
                )

                Log.d("ChatRepository", "Sending message to conversation '$conversationId': '$cleanText'")

                // 1. Authoritative Cloud Firestore Write FIRST
                firestore.collection("conversations")
                    .document(conversationId)
                    .set(conversationMap)
                    .await()

                firestore.collection("conversations")
                    .document(conversationId)
                    .collection("messages")
                    .document(msgId)
                    .set(msgMap)
                    .await()

                Log.d("ChatRepository", "Firestore message write SUCCESS: msgId=$msgId")

                // 2. Realtime Database Non-blocking Write
                try {
                    db.getReference("chats")
                        .child(conversationId)
                        .child("messages")
                        .child(msgId)
                        .setValue(msgMap)
                        .await()
                } catch (e: Exception) {
                    Log.w("ChatRepository", "RTDB backup write warning: ${e.message}")
                }

                Result.success(Unit)
            } catch (e: Exception) {
                Log.e("ChatRepository", "Error sending message", e)
                Result.failure(e)
            }
        }
    }

    suspend fun deleteMessagesForEveryone(friendUid: String, messageIds: Set<String>): Result<Unit> {
        return withContext(Dispatchers.IO) {
            try {
                val current = firebaseAuth.currentUser ?: return@withContext Result.failure(Exception("Not logged in"))
                val conversationId = getConversationId(current.uid, friendUid)

                for (msgId in messageIds) {
                    if (msgId.isNotBlank()) {
                        // Delete Firestore Message Document
                        try {
                            firestore.collection("conversations")
                                .document(conversationId)
                                .collection("messages")
                                .document(msgId)
                                .delete()
                                .await()
                            Log.d("ChatRepository", "Deleted Firestore msg for everyone: $msgId")
                        } catch (e: Exception) {
                            Log.w("ChatRepository", "Error deleting Firestore msg $msgId: ${e.message}")
                        }

                        // Delete RTDB Message Node
                        try {
                            db.getReference("chats")
                                .child(conversationId)
                                .child("messages")
                                .child(msgId)
                                .removeValue()
                                .await()
                            Log.d("ChatRepository", "Deleted RTDB msg for everyone: $msgId")
                        } catch (e: Exception) {
                            Log.w("ChatRepository", "Error deleting RTDB msg $msgId: ${e.message}")
                        }
                    }
                }

                _messages.value = _messages.value.filter { it.messageId !in messageIds }
                Result.success(Unit)
            } catch (e: Exception) {
                Log.e("ChatRepository", "Error deleting messages for everyone", e)
                Result.failure(e)
            }
        }
    }

    suspend fun deleteMessagesForMe(friendUid: String, messageIds: Set<String>): Result<Unit> {
        return withContext(Dispatchers.IO) {
            try {
                val current = firebaseAuth.currentUser ?: return@withContext Result.failure(Exception("Not logged in"))
                val conversationId = getConversationId(current.uid, friendUid)

                for (msgId in messageIds) {
                    if (msgId.isNotBlank()) {
                        try {
                            firestore.collection("conversations")
                                .document(conversationId)
                                .collection("messages")
                                .document(msgId)
                                .update("deletedFor_${current.uid}", true)
                                .await()
                        } catch (_: Exception) {}

                        try {
                            db.getReference("chats")
                                .child(conversationId)
                                .child("messages")
                                .child(msgId)
                                .child("deletedFor_${current.uid}")
                                .setValue(true)
                                .await()
                        } catch (_: Exception) {}
                    }
                }

                _messages.value = _messages.value.filter { it.messageId !in messageIds }
                Result.success(Unit)
            } catch (e: Exception) {
                Log.e("ChatRepository", "Error deleting messages for me", e)
                Result.failure(e)
            }
        }
    }

    private suspend fun markMessagesAsSeen(conversationId: String, currentUid: String) {
        val now = System.currentTimeMillis()

        // 1. Firestore mark as seen
        try {
            val fsDocs = firestore.collection("conversations")
                .document(conversationId)
                .collection("messages")
                .whereNotEqualTo("senderUid", currentUid)
                .get()
                .await()

            for (doc in fsDocs.documents) {
                val isSeen = doc.getBoolean("seen") ?: false
                if (!isSeen) {
                    doc.reference.update("seen", true, "isSeen", true, "seenAt", now).await()
                }
            }
        } catch (e: Exception) {
            Log.w("ChatRepository", "Firestore mark as seen error: ${e.message}")
        }

        // 2. Realtime DB mark as seen
        try {
            val snapshot = db.getReference("chats").child(conversationId).child("messages").get().await()
            val updates = mutableMapOf<String, Any?>()
            for (child in snapshot.children) {
                val senderUid = child.child("senderUid").getValue(String::class.java) ?: continue
                if (senderUid != currentUid) {
                    val msgKey = child.key ?: continue
                    updates["$msgKey/seen"] = true
                    updates["$msgKey/isSeen"] = true
                    updates["$msgKey/seenAt"] = now
                }
            }
            if (updates.isNotEmpty()) {
                db.getReference("chats").child(conversationId).child("messages").updateChildren(updates).await()
            }
        } catch (_: Exception) {}
    }

    suspend fun deleteChatMessagesOnExit(friendUid: String): Result<Unit> {
        return withContext(Dispatchers.IO) {
            try {
                val current = firebaseAuth.currentUser ?: return@withContext Result.failure(Exception("Not logged in"))
                val conversationId = getConversationId(current.uid, friendUid)

                Log.d("ChatRepository", "=== EXIT CHAT CLEANUP FOR CONVERSATION: $conversationId ===")

                // Query messages that have been SEEN by the recipient (isSeen == true)
                val currentMessages = _messages.value
                val seenMessages = currentMessages.filter { it.isSeen }

                for (msg in seenMessages) {
                    if (msg.messageId.isNotBlank()) {
                        // 1. Delete from Cloud Firestore
                        try {
                            firestore.collection("conversations")
                                .document(conversationId)
                                .collection("messages")
                                .document(msg.messageId)
                                .delete()
                                .await()
                        } catch (e: Exception) {
                            Log.w("ChatRepository", "Error deleting Firestore message ${msg.messageId}: ${e.message}")
                        }

                        // 2. Delete from Realtime Database
                        try {
                            db.getReference("chats").child(conversationId).child("messages").child(msg.messageId).removeValue().await()
                        } catch (e: Exception) {
                            Log.w("ChatRepository", "Error deleting RTDB message ${msg.messageId}: ${e.message}")
                        }
                    }
                }

                val remainingUnseen = currentMessages.filter { !it.isSeen }
                if (remainingUnseen.isEmpty()) {
                    try {
                        firestore.collection("conversations").document(conversationId).delete().await()
                        db.getReference("chats").child(conversationId).removeValue().await()
                    } catch (_: Exception) {}
                    _messages.value = emptyList()
                } else {
                    _messages.value = remainingUnseen
                }

                // Clean up listeners
                firestoreListener?.remove()
                firestoreListener = null

                activeChatId?.let { id ->
                    activeRtdbListener?.let { db.getReference("chats").child(id).child("messages").removeEventListener(it) }
                }
                activeRtdbListener = null
                activeChatId = null

                Result.success(Unit)
            } catch (e: Exception) {
                Log.e("ChatRepository", "Error deleting chat on exit", e)
                Result.failure(e)
            }
        }
    }

    private fun formatTimestamp(timestampMs: Long): String {
        return try {
            val sdf = SimpleDateFormat("h:mm a", Locale.getDefault())
            sdf.format(Date(timestampMs))
        } catch (_: Exception) {
            "Just now"
        }
    }

    companion object {
        @Volatile
        private var INSTANCE: ChatRepository? = null

        fun getInstance(context: Context): ChatRepository {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: ChatRepository(context.applicationContext).also { INSTANCE = it }
            }
        }
    }
}
