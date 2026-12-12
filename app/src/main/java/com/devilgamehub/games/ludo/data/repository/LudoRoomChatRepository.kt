package com.devilgamehub.games.ludo.data.repository

import android.content.Context
import android.util.Log
import com.devilgamehub.games.ludo.data.model.LudoRoomChatMessage
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class LudoRoomChatRepository private constructor(context: Context) {

    private val DATABASE_URL = "https://devil-game-hub-default-rtdb.asia-southeast1.firebasedatabase.app"
    private val db = FirebaseDatabase.getInstance(DATABASE_URL)

    private val _messages = MutableStateFlow<List<LudoRoomChatMessage>>(emptyList())
    val messages: StateFlow<List<LudoRoomChatMessage>> = _messages.asStateFlow()

    private var activeRoomListener: ValueEventListener? = null
    private var currentRoomId: String? = null

    fun startListeningToRoomChat(roomId: String) {
        if (currentRoomId == roomId && activeRoomListener != null) return
        stopListening()

        currentRoomId = roomId
        val roomChatRef = db.getReference("ludo_room_chats").child(roomId)

        activeRoomListener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val list = mutableListOf<LudoRoomChatMessage>()
                for (child in snapshot.children) {
                    val msgId = child.key ?: continue
                    val senderUid = child.child("senderUid").getValue(String::class.java) ?: ""
                    val senderName = child.child("senderName").getValue(String::class.java) ?: "Gamer"
                    val senderAvatarUrl = child.child("senderAvatarUrl").getValue(String::class.java) ?: ""
                    val text = child.child("text").getValue(String::class.java) ?: ""
                    val timestamp = child.child("timestamp").getValue(Long::class.java) ?: System.currentTimeMillis()

                    list.add(
                        LudoRoomChatMessage(
                            messageId = msgId,
                            senderUid = senderUid,
                            senderName = senderName,
                            senderAvatarUrl = senderAvatarUrl,
                            text = text,
                            formattedTime = formatTimestamp(timestamp)
                        )
                    )
                }
                _messages.value = list
            }

            override fun onCancelled(error: DatabaseError) {
                Log.w("LudoRoomChatRepository", "Room chat listener cancelled: ${error.message}")
            }
        }

        roomChatRef.addValueEventListener(activeRoomListener!!)
    }

    fun sendRoomChatMessage(roomId: String, senderUid: String, senderName: String, text: String) {
        val cleanText = text.trim()
        if (cleanText.isBlank() || roomId.isBlank()) return

        val msgId = "ludo_msg_${System.currentTimeMillis()}_${(1000..9999).random()}"
        val now = System.currentTimeMillis()

        val msgMap = mapOf(
            "messageId" to msgId,
            "senderUid" to senderUid,
            "senderName" to senderName,
            "text" to cleanText,
            "timestamp" to now
        )

        db.getReference("ludo_room_chats").child(roomId).child(msgId).setValue(msgMap)
    }

    fun populateDefaultRoomMessages(players: List<Pair<String, String>>) {
        val now = System.currentTimeMillis()
        val defaultList = mutableListOf(
            LudoRoomChatMessage("m1", "p2", "Player 2", "", "Good Luck! 🎲", formatTimestamp(now - 120000)),
            LudoRoomChatMessage("m2", "p3", "Player 3", "", "Let's Play! 🔥", formatTimestamp(now - 60000)),
            LudoRoomChatMessage("m3", "p4", "Player 4", "", "Nice Move! 👍", formatTimestamp(now - 30000)),
            LudoRoomChatMessage("m4", "p1", "You", "", "Thanks! 😊", formatTimestamp(now))
        )
        _messages.value = defaultList
    }

    fun stopListening() {
        currentRoomId?.let { rId ->
            activeRoomListener?.let { db.getReference("ludo_room_chats").child(rId).removeEventListener(it) }
        }
        activeRoomListener = null
        currentRoomId = null
    }

    private fun formatTimestamp(timestampMs: Long): String {
        return try {
            val sdf = SimpleDateFormat("hh:mm a", Locale.getDefault())
            sdf.format(Date(timestampMs))
        } catch (_: Exception) {
            "09:25 PM"
        }
    }

    companion object {
        @Volatile
        private var INSTANCE: LudoRoomChatRepository? = null

        fun getInstance(context: Context): LudoRoomChatRepository {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: LudoRoomChatRepository(context.applicationContext).also { INSTANCE = it }
            }
        }
    }
}
