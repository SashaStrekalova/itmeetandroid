package ru.itmoscow.itmeet

import android.content.Context
import android.util.Log
import com.google.firebase.database.ChildEventListener
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import org.json.JSONArray
import org.json.JSONObject

data class CloudUserProfile(
    val id: String = "",
    val name: String = "",
    val email: String = "",
    val roleOrCategory: String = "",
    val skills: List<String> = emptyList(),
    val bio: String = "",
    val city: String = "Москва",
    val online: Boolean = true,
    val updatedAt: Long = 0L
) {
    fun toMap(): Map<String, Any> = mapOf(
        "id" to id,
        "name" to name,
        "email" to email,
        "roleOrCategory" to roleOrCategory,
        "skills" to skills,
        "bio" to bio,
        "city" to city,
        "online" to online,
        "updatedAt" to updatedAt
    )

    fun toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("name", name)
        put("email", email)
        put("roleOrCategory", roleOrCategory)
        put("skills", JSONArray(skills))
        put("bio", bio)
        put("city", city)
        put("online", online)
        put("updatedAt", updatedAt)
    }

    companion object {
        fun fromSnapshot(snap: DataSnapshot): CloudUserProfile? {
            val map = snap.value as? Map<*, *> ?: return null
            val id = (map["id"] as? String)?.takeIf { it.isNotBlank() } ?: snap.key.orEmpty()
            if (id.isBlank()) return null
            val rawSkills = map["skills"] as? List<*>
            val skills = rawSkills?.mapNotNull { it as? String } ?: emptyList()
            return CloudUserProfile(
                id = id,
                name = map["name"] as? String ?: "Участник IT.МОСКВА",
                email = map["email"] as? String ?: "",
                roleOrCategory = map["roleOrCategory"] as? String ?: "Разработчик",
                skills = skills,
                bio = map["bio"] as? String ?: "",
                city = map["city"] as? String ?: "Москва",
                online = map["online"] as? Boolean ?: true,
                updatedAt = (map["updatedAt"] as? Number)?.toLong() ?: 0L
            )
        }

        fun fromJson(obj: JSONObject): CloudUserProfile {
            val arr = obj.optJSONArray("skills") ?: JSONArray()
            val skills = (0 until arr.length()).mapNotNull {
                arr.optString(it).trim().takeIf { s -> s.isNotEmpty() }
            }
            return CloudUserProfile(
                id = obj.optString("id"),
                name = obj.optString("name", "Участник IT.МОСКВА"),
                email = obj.optString("email"),
                roleOrCategory = obj.optString("roleOrCategory", "Разработчик"),
                skills = skills,
                bio = obj.optString("bio"),
                city = obj.optString("city", "Москва"),
                online = obj.optBoolean("online", true),
                updatedAt = obj.optLong("updatedAt", 0L)
            )
        }
    }
}

data class CloudLikeItem(
    val id: String = "",
    val fromUserId: String = "",
    val toUserId: String = "",
    val fromUserName: String = "",
    val toUserName: String = "",
    val message: String = "",
    val status: String = "sent",
    val timestamp: Long = 0L
) {
    fun toMap(): Map<String, Any> = mapOf(
        "id" to id,
        "fromUserId" to fromUserId,
        "toUserId" to toUserId,
        "fromUserName" to fromUserName,
        "toUserName" to toUserName,
        "message" to message,
        "status" to status,
        "timestamp" to timestamp
    )

    fun toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("fromUserId", fromUserId)
        put("toUserId", toUserId)
        put("fromUserName", fromUserName)
        put("toUserName", toUserName)
        put("message", message)
        put("status", status)
        put("timestamp", timestamp)
    }

    companion object {
        fun fromSnapshot(snap: DataSnapshot): CloudLikeItem? {
            val map = snap.value as? Map<*, *> ?: return null
            val id = (map["id"] as? String)?.takeIf { it.isNotBlank() } ?: snap.key.orEmpty()
            if (id.isBlank()) return null
            return CloudLikeItem(
                id = id,
                fromUserId = map["fromUserId"] as? String ?: "",
                toUserId = map["toUserId"] as? String ?: "",
                fromUserName = map["fromUserName"] as? String ?: "",
                toUserName = map["toUserName"] as? String ?: "",
                message = map["message"] as? String ?: "",
                status = map["status"] as? String ?: "sent",
                timestamp = (map["timestamp"] as? Number)?.toLong() ?: 0L
            )
        }

        fun fromJson(obj: JSONObject): CloudLikeItem = CloudLikeItem(
            id = obj.optString("id"),
            fromUserId = obj.optString("fromUserId"),
            toUserId = obj.optString("toUserId"),
            fromUserName = obj.optString("fromUserName"),
            toUserName = obj.optString("toUserName"),
            message = obj.optString("message"),
            status = obj.optString("status", "sent"),
            timestamp = obj.optLong("timestamp", 0L)
        )
    }
}

data class CloudChatMessage(
    val id: String = "",
    val chatId: String = "",
    val senderId: String = "",
    val senderName: String = "",
    val text: String = "",
    val timestamp: Long = 0L
) {
    fun toMap(): Map<String, Any> = mapOf(
        "id" to id,
        "chatId" to chatId,
        "senderId" to senderId,
        "senderName" to senderName,
        "text" to text,
        "timestamp" to timestamp
    )

    fun toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("chatId", chatId)
        put("senderId", senderId)
        put("senderName", senderName)
        put("text", text)
        put("timestamp", timestamp)
    }

    companion object {
        fun fromSnapshot(snap: DataSnapshot, fallbackChatId: String = ""): CloudChatMessage? {
            val map = snap.value as? Map<*, *> ?: return null
            val id = (map["id"] as? String)?.takeIf { it.isNotBlank() } ?: snap.key.orEmpty()
            if (id.isBlank()) return null
            return CloudChatMessage(
                id = id,
                chatId = map["chatId"] as? String ?: fallbackChatId,
                senderId = map["senderId"] as? String ?: "",
                senderName = map["senderName"] as? String ?: "",
                text = map["text"] as? String ?: "",
                timestamp = (map["timestamp"] as? Number)?.toLong() ?: 0L
            )
        }

        fun fromJson(obj: JSONObject): CloudChatMessage = CloudChatMessage(
            id = obj.optString("id"),
            chatId = obj.optString("chatId"),
            senderId = obj.optString("senderId"),
            senderName = obj.optString("senderName"),
            text = obj.optString("text"),
            timestamp = obj.optLong("timestamp", 0L)
        )
    }
}

object ItMeetCloudSync {
    private const val TAG = "ItMeetCloudSync"
    const val DB_URL = "https://it-meet-d30f0-default-rtdb.firebaseio.com"

    private const val PREFS_NAME = "itmeet_full_state_prefs_v2"
    private const val KEY_CURRENT_USER = "current_user_json"
    private const val KEY_USERS = "cached_users_json"
    private const val KEY_LIKES = "cached_likes_json"
    private const val KEY_CHAT_PREFIX = "cached_chat_"

    private val database: FirebaseDatabase by lazy {
        FirebaseDatabase.getInstance(DB_URL).apply {
            try {
                setPersistenceEnabled(true)
            } catch (_: Exception) {
            }
        }
    }

    private val usersRef get() = database.reference.child("users")
    private val likesRef get() = database.reference.child("likes")
    private fun chatMessagesRef(chatId: String) =
        database.reference.child("chats").child(sanitizeKey(chatId)).child("messages")

    fun sanitizeKey(raw: String): String =
        raw.trim().lowercase().replace(Regex("[^a-zа-яё0-9_-]"), "_")

    fun makeUserId(emailOrName: String): String {
        val cleaned = sanitizeKey(emailOrName)
        return if (cleaned.isNotBlank()) "u_$cleaned" else "u_guest"
    }

    fun buildChatId(userA: String, userB: String): String {
        val a = sanitizeKey(userA)
        val b = sanitizeKey(userB)
        return if (a <= b) "${a}__${b}" else "${b}__${a}"
    }

    fun upsertUserProfile(
        profile: CloudUserProfile,
        onResult: (Boolean, String?) -> Unit = { _, _ -> }
    ) {
        val cleanId = sanitizeKey(profile.id.ifBlank { makeUserId(profile.email.ifBlank { profile.name }) })
        if (cleanId.isBlank()) {
            onResult(false, "Пустой идентификатор аккаунта")
            return
        }
        val normalized = profile.copy(
            id = cleanId,
            updatedAt = System.currentTimeMillis()
        )
        usersRef.child(cleanId).setValue(normalized.toMap())
            .addOnSuccessListener { onResult(true, null) }
            .addOnFailureListener { e ->
                Log.e(TAG, "upsertUserProfile error", e)
                onResult(false, e.message ?: "Ошибка записи профиля в Firebase")
            }
    }

    fun observeAllUsers(
        onUsersChanged: (List<CloudUserProfile>) -> Unit,
        onError: ((String) -> Unit)? = null
    ): ValueEventListener {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val users = snapshot.children
                    .mapNotNull { CloudUserProfile.fromSnapshot(it) }
                    .sortedByDescending { it.updatedAt }
                onUsersChanged(users)
            }

            override fun onCancelled(error: DatabaseError) {
                Log.e(TAG, "observeAllUsers cancelled: ${error.message}")
                onError?.invoke(error.message)
            }
        }
        usersRef.addValueEventListener(listener)
        return listener
    }

    fun stopObservingAllUsers(listener: ValueEventListener?) {
        listener?.let { usersRef.removeEventListener(it) }
    }

    fun sendLikeWithMessage(
        fromUser: CloudUserProfile,
        toUser: CloudUserProfile,
        messageText: String,
        onResult: (Boolean, String?) -> Unit = { _, _ -> }
    ) {
        val cleanFromId = sanitizeKey(fromUser.id)
        val cleanToId = sanitizeKey(toUser.id)
        val cleanMessage = messageText.trim()
        if (cleanFromId.isBlank() || cleanToId.isBlank()) {
            onResult(false, "Не указан отправитель или получатель")
            return
        }

        val likeId = likesRef.push().key
        if (likeId == null) {
            onResult(false, "Не удалось сгенерировать ID заявки")
            return
        }

        val now = System.currentTimeMillis()
        val likeItem = CloudLikeItem(
            id = likeId,
            fromUserId = cleanFromId,
            toUserId = cleanToId,
            fromUserName = fromUser.name.ifBlank { cleanFromId },
            toUserName = toUser.name.ifBlank { cleanToId },
            message = cleanMessage.ifBlank { "Отклик на профиль в IT.МИТ" },
            status = "sent",
            timestamp = now
        )

        likesRef.child(likeId).setValue(likeItem.toMap())
            .addOnSuccessListener {
                val chatId = buildChatId(cleanFromId, cleanToId)
                val initialMsgText = if (cleanMessage.isNotBlank()) {
                    cleanMessage
                } else {
                    "Отправил отклик на встречу / коллаборацию в IT.МОСКВА"
                }
                sendChatMessage(
                    chatId = chatId,
                    senderId = cleanFromId,
                    senderName = fromUser.name.ifBlank { cleanFromId },
                    text = initialMsgText,
                    onResult = { ok, err -> onResult(ok, err) }
                )
            }
            .addOnFailureListener { e ->
                Log.e(TAG, "sendLikeWithMessage error", e)
                onResult(false, e.message ?: "Ошибка отправки заявки")
            }
    }

    fun updateLikeStatus(
        likeId: String,
        newStatus: String,
        onResult: (Boolean) -> Unit = {}
    ) {
        if (likeId.isBlank()) {
            onResult(false)
            return
        }
        likesRef.child(likeId).child("status").setValue(newStatus)
            .addOnSuccessListener { onResult(true) }
            .addOnFailureListener { e ->
                Log.e(TAG, "updateLikeStatus error", e)
                onResult(false)
            }
    }

    fun observeAllLikes(
        onLikesChanged: (List<CloudLikeItem>) -> Unit,
        onError: ((String) -> Unit)? = null
    ): ValueEventListener {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val likes = snapshot.children
                    .mapNotNull { CloudLikeItem.fromSnapshot(it) }
                    .sortedByDescending { it.timestamp }
                onLikesChanged(likes)
            }

            override fun onCancelled(error: DatabaseError) {
                Log.e(TAG, "observeAllLikes cancelled: ${error.message}")
                onError?.invoke(error.message)
            }
        }
        likesRef.addValueEventListener(listener)
        return listener
    }

    fun stopObservingAllLikes(listener: ValueEventListener?) {
        listener?.let { likesRef.removeEventListener(it) }
    }

    fun sendChatMessage(
        chatId: String,
        senderId: String,
        senderName: String,
        text: String,
        onResult: (Boolean, String?) -> Unit = { _, _ -> }
    ) {
        val cleanChatId = sanitizeKey(chatId)
        val cleanSenderId = sanitizeKey(senderId)
        val cleanText = text.trim()
        if (cleanChatId.isBlank() || cleanText.isBlank()) {
            onResult(false, "Пустое сообщение")
            return
        }

        val ref = chatMessagesRef(cleanChatId)
        val msgId = ref.push().key
        if (msgId == null) {
            onResult(false, "Не удалось создать ID сообщения")
            return
        }

        val msg = CloudChatMessage(
            id = msgId,
            chatId = cleanChatId,
            senderId = cleanSenderId,
            senderName = senderName.ifBlank { cleanSenderId },
            text = cleanText,
            timestamp = System.currentTimeMillis()
        )

        ref.child(msgId).setValue(msg.toMap())
            .addOnSuccessListener { onResult(true, null) }
            .addOnFailureListener { e ->
                Log.e(TAG, "sendChatMessage error", e)
                onResult(false, e.message ?: "Ошибка отправки сообщения")
            }
    }

    fun observeChatMessages(
        chatId: String,
        onMessagesChanged: (List<CloudChatMessage>) -> Unit,
        onError: ((String) -> Unit)? = null
    ): ValueEventListener {
        val cleanChatId = sanitizeKey(chatId)
        val ref = chatMessagesRef(cleanChatId)
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val messages = snapshot.children
                    .mapNotNull { CloudChatMessage.fromSnapshot(it, cleanChatId) }
                    .sortedBy { it.timestamp }
                onMessagesChanged(messages)
            }

            override fun onCancelled(error: DatabaseError) {
                Log.e(TAG, "observeChatMessages cancelled: ${error.message}")
                onError?.invoke(error.message)
            }
        }
        ref.addValueEventListener(listener)
        return listener
    }

    fun stopObservingChatMessages(chatId: String, listener: ValueEventListener?) {
        listener?.let { chatMessagesRef(chatId).removeEventListener(it) }
    }

    fun observeIncomingChatEvents(
        chatId: String,
        onAdded: (CloudChatMessage) -> Unit
    ): ChildEventListener {
        val cleanChatId = sanitizeKey(chatId)
        val ref = chatMessagesRef(cleanChatId)
        val listener = object : ChildEventListener {
            override fun onChildAdded(snapshot: DataSnapshot, previousChildName: String?) {
                CloudChatMessage.fromSnapshot(snapshot, cleanChatId)?.let(onAdded)
            }

            override fun onChildChanged(snapshot: DataSnapshot, previousChildName: String?) {}
            override fun onChildRemoved(snapshot: DataSnapshot) {}
            override fun onChildMoved(snapshot: DataSnapshot, previousChildName: String?) {}
            override fun onCancelled(error: DatabaseError) {
                Log.e(TAG, "observeIncomingChatEvents cancelled: ${error.message}")
            }
        }
        ref.addChildEventListener(listener)
        return listener
    }

    fun stopObservingIncomingChatEvents(chatId: String, listener: ChildEventListener?) {
        listener?.let { chatMessagesRef(chatId).removeEventListener(it) }
    }

    fun saveCurrentUser(context: Context, user: CloudUserProfile) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_CURRENT_USER, user.toJson().toString())
            .apply()
    }

    fun loadCurrentUser(context: Context): CloudUserProfile? {
        val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_CURRENT_USER, null) ?: return null
        return try {
            CloudUserProfile.fromJson(JSONObject(raw))
        } catch (e: Exception) {
            Log.e(TAG, "loadCurrentUser error", e)
            null
        }
    }

    fun saveUsersCache(context: Context, users: List<CloudUserProfile>) {
        val arr = JSONArray()
        users.forEach { arr.put(it.toJson()) }
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_USERS, arr.toString())
            .apply()
    }

    fun loadUsersCache(context: Context): List<CloudUserProfile> {
        val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_USERS, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { CloudUserProfile.fromJson(arr.getJSONObject(it)) }
        } catch (e: Exception) {
            Log.e(TAG, "loadUsersCache error", e)
            emptyList()
        }
    }

    fun saveLikesCache(context: Context, likes: List<CloudLikeItem>) {
        val arr = JSONArray()
        likes.forEach { arr.put(it.toJson()) }
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_LIKES, arr.toString())
            .apply()
    }

    fun loadLikesCache(context: Context): List<CloudLikeItem> {
        val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_LIKES, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { CloudLikeItem.fromJson(arr.getJSONObject(it)) }
        } catch (e: Exception) {
            Log.e(TAG, "loadLikesCache error", e)
            emptyList()
        }
    }

    fun saveChatCache(context: Context, chatId: String, messages: List<CloudChatMessage>) {
        val cleanChatId = sanitizeKey(chatId)
        val arr = JSONArray()
        messages.forEach { arr.put(it.toJson()) }
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString("$KEY_CHAT_PREFIX$cleanChatId", arr.toString())
            .apply()
    }

    fun loadChatCache(context: Context, chatId: String): List<CloudChatMessage> {
        val cleanChatId = sanitizeKey(chatId)
        val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString("$KEY_CHAT_PREFIX$cleanChatId", null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { CloudChatMessage.fromJson(arr.getJSONObject(it)) }
        } catch (e: Exception) {
            Log.e(TAG, "loadChatCache error", e)
            emptyList()
        }
    }
}