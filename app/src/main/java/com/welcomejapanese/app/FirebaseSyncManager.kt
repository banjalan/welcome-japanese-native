package com.welcomejapanese.app

import android.content.Context
import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.SetOptions
import com.google.firebase.messaging.FirebaseMessaging
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.Executors

class FirebaseSyncManager(
    private val context: Context,
    private val onEvent: (String) -> Unit
) {
    private var leaderboardReg: ListenerRegistration? = null
    private val executor = Executors.newSingleThreadExecutor()
    @Volatile private var db: FirebaseFirestore? = null
    @Volatile private var auth: FirebaseAuth? = null
    @Volatile private var chatListener: ListenerRegistration? = null
    private var roomListener: ListenerRegistration? = null
    @Volatile private var officialListener: ListenerRegistration? = null
    @Volatile private var communityListener: ListenerRegistration? = null
    @Volatile private var publicNotifListener: ListenerRegistration? = null
    @Volatile private var myWjId: String = ""

    private fun ensureInstances(): Pair<FirebaseFirestore, FirebaseAuth>? {
        return try {
            val d = db ?: FirebaseFirestore.getInstance().also { db = it }
            val a = auth ?: FirebaseAuth.getInstance().also { auth = it }
            Pair(d, a)
        } catch (t: Throwable) {
            Log.e("WJ-FB", "Firebase init failed", t)
            null
        }
    }

    private fun pairId(a: String, b: String): String {
        val ca = a.trim().uppercase()
        val cb = b.trim().uppercase()
        if (ca == "WJ-PUBLIC" || cb == "WJ-PUBLIC") return "PUBLIC__ROOM"
        val sorted = listOf(ca, cb).sorted()
        return "${sorted[0]}__${sorted[1]}"
    }

    fun syncUser(wjId: String, name: String, email: String, xp: Int, streak: Int, country: String) {
        if (wjId.isBlank()) return
        myWjId = wjId.trim().uppercase()
        executor.execute {
            runCatching {
                val (d, a) = ensureInstances() ?: return@execute
                if (a.currentUser == null) {
                    a.signInAnonymously().addOnCompleteListener {
                        executor.execute { writeUserDoc(d, myWjId, name, email, xp, streak, country) }
                    }
                } else {
                    writeUserDoc(d, myWjId, name, email, xp, streak, country)
                }
                runCatching {
                    FirebaseMessaging.getInstance().subscribeToTopic("wj_official_events")
                }
                listenOfficialEvents()
            }.onFailure { Log.e("WJ-FB", "syncUser error", it) }
        }
    }

    private fun writeUserDoc(
        d: FirebaseFirestore,
        wjId: String,
        name: String,
        email: String,
        xp: Int,
        streak: Int,
        country: String
    ) {
        runCatching {
            val fcmToken = context.getSharedPreferences("wj_fcm", Context.MODE_PRIVATE)
                .getString("token", "") ?: ""
            val data = hashMapOf<String, Any>(
                "wjId" to wjId,
                "name" to name.ifBlank { "Pejuang Jepang" },
                "email" to email,
                "xp" to xp,
                "streak" to streak,
                "country" to country.ifBlank { "ID" },
                "online" to true,
                "lastSeen" to FieldValue.serverTimestamp(),
                "firebaseUid" to (auth?.currentUser?.uid ?: ""),
                "updatedAt" to FieldValue.serverTimestamp(),
                "fcmToken" to fcmToken
            )
            d.collection("users").document(wjId).set(data, SetOptions.merge())
        }
    }

    fun setOnline(online: Boolean) {
        val uid = myWjId
        if (uid.isBlank()) return
        executor.execute {
            runCatching {
                val d = db ?: return@execute
                d.collection("users").document(uid).set(
                    hashMapOf<String, Any>(
                        "online" to online,
                        "lastSeen" to FieldValue.serverTimestamp()
                    ),
                    SetOptions.merge()
                )
            }
        }
    }

    fun lookupUserById(targetWjId: String) {
        val cleanId = targetWjId.trim().uppercase()
        executor.execute {
            runCatching {
                val (d, _) = ensureInstances() ?: run {
                    val obj = JSONObject().apply {
                        put("found", false)
                        put("id", cleanId)
                        put("error", "Firebase belum siap")
                    }
                    onEvent("if(window.__onFirebaseUserLookup){window.__onFirebaseUserLookup(${JSONObject.quote(obj.toString())});}")
                    return@execute
                }
                d.collection("users").document(cleanId).get()
                    .addOnSuccessListener { doc ->
                        val obj = if (doc != null && doc.exists()) {
                            JSONObject().apply {
                                put("found", true)
                                put("id", doc.getString("wjId") ?: cleanId)
                                put("name", doc.getString("name") ?: cleanId)
                                put("country", doc.getString("country") ?: "ID")
                                put("online", doc.getBoolean("online") ?: false)
                                put("bestJft", (when (val v = doc.get("bestJft")) { is Number -> v.toLong(); is String -> v.toLongOrNull() ?: 0L; else -> 0L }).toInt())
                                put("bestJlpt", (when (val v = doc.get("bestJlpt")) { is Number -> v.toLong(); is String -> v.toLongOrNull() ?: 0L; else -> 0L }).toInt())
                                put("bestSsw", (when (val v = doc.get("bestSsw")) { is Number -> v.toLong(); is String -> v.toLongOrNull() ?: 0L; else -> 0L }).toInt())
                                put("xp", (when (val v = doc.get("xp")) { is Number -> v.toLong(); is String -> v.toLongOrNull() ?: 0L; else -> 0L }).toInt())
                            }
                        } else {
                            JSONObject().apply {
                                put("found", false)
                                put("id", cleanId)
                            }
                        }
                        onEvent("if(window.__onFirebaseUserLookup){window.__onFirebaseUserLookup(${JSONObject.quote(obj.toString())});}")
                    }
                    .addOnFailureListener { err ->
                        val obj = JSONObject().apply {
                            put("found", false)
                            put("id", cleanId)
                            put("error", err.message ?: "Gagal menghubungi server")
                        }
                        onEvent("if(window.__onFirebaseUserLookup){window.__onFirebaseUserLookup(${JSONObject.quote(obj.toString())});}")
                    }
            }
        }
    }

    fun sendChat(peerWjId: String, text: String, senderName: String) {
        val uid = myWjId
        if (uid.isBlank() || peerWjId.isBlank()) return
        val pid = pairId(uid, peerWjId)
        val msg = hashMapOf<String, Any>(
            "fromId" to uid,
            "fromName" to senderName,
            "toId" to peerWjId.trim().uppercase(),
            "text" to text,
            "ts" to System.currentTimeMillis()
        )
        executor.execute {
            runCatching {
                val (d, _) = ensureInstances() ?: return@execute
                d.collection("chats").document(pid).collection("messages").add(msg)
            }
        }
    }

    fun listenChat(peerWjId: String) {
        val uid = myWjId
        if (uid.isBlank() || peerWjId.isBlank()) return
        val pid = pairId(uid, peerWjId)
        executor.execute {
            runCatching {
                chatListener?.remove()
                val (d, _) = ensureInstances() ?: return@execute
                chatListener = d.collection("chats").document(pid)
                    .collection("messages")
                    .orderBy("ts", Query.Direction.ASCENDING)
                    .limitToLast(100)
                    .addSnapshotListener { snap, _ ->
                        if (snap == null) return@addSnapshotListener
                        val arr = JSONArray()
                        for (doc in snap.documents) {
                            val fromId = doc.getString("fromId") ?: ""
                            arr.put(JSONObject().apply {
                                put("me", fromId == uid)
                                put("fromId", fromId)
                                put("fromName", doc.getString("fromName") ?: fromId)
                                put("txt", doc.getString("text") ?: "")
                                put("ts", doc.getLong("ts") ?: 0L)
                            })
                        }
                        val safePeer = JSONObject.quote(peerWjId.trim().uppercase())
                        val safeArr = JSONObject.quote(arr.toString())
                        onEvent("if(window.__onFirebaseChatUpdate){window.__onFirebaseChatUpdate($safePeer,$safeArr);}")
                    }
            }
        }
    }

    fun listenOfficialEvents() {
        executor.execute {
            runCatching {
                officialListener?.remove()
                val (d, _) = ensureInstances() ?: return@execute
                officialListener = d.collection("official_events")
                    .orderBy("ts", Query.Direction.ASCENDING)
                    .limitToLast(30)
                    .addSnapshotListener { snap, _ ->
                        if (snap == null) return@addSnapshotListener
                        val arr = JSONArray()
                        for (doc in snap.documents) {
                            arr.put(JSONObject().apply {
                                put("me", false)
                                put("fromId", "WJ-OFFICIAL")
                                put("fromName", "Welcome Japanese Official")
                                put("txt", doc.getString("text") ?: doc.getString("title") ?: "")
                                put("ts", doc.getLong("ts") ?: System.currentTimeMillis())
                            })
                        }
                        if (arr.length() > 0) {
                            val safeArr = JSONObject.quote(arr.toString())
                            onEvent("if(window.__onFirebaseOfficialEvents){window.__onFirebaseOfficialEvents($safeArr);}")
                        }
                    }
            }
        }
    }

    fun loadLeaderboard() {
        executor.execute {
            runCatching {
                val (d, a) = ensureInstances() ?: return@execute
                if (leaderboardReg != null) return@execute
                leaderboardReg = d.collection("users")
                    .orderBy("xp", Query.Direction.DESCENDING)
                    .limit(50)
                    .addSnapshotListener { snap, _ ->
                        if (snap == null) return@addSnapshotListener
                        val arr = JSONArray()
                        val seenIds = mutableSetOf<String>()
                        for (doc in snap.documents) {
                            val wjId = (doc.getString("wjId") ?: doc.id).uppercase()
                            if (!seenIds.add(wjId)) continue
                            val nm = doc.getString("name")?.trim().orEmpty()
                            val xpVal = (when (val v = doc.get("xp")) { is Number -> v.toLong(); is String -> v.toLongOrNull() ?: 0L; else -> 0L }).toInt()
                            if (nm.isEmpty() && xpVal == 0) continue
                            arr.put(JSONObject().apply {
                                put("id", wjId)
                                put("name", if (nm.isNotEmpty()) nm else "User")
                                val curEmail = a.currentUser?.email?.trim()?.lowercase() ?: ""
                                val curFbUid = a.currentUser?.uid ?: ""
                                val docEmail = doc.getString("email")?.trim()?.lowercase() ?: ""
                                val docFbUid = doc.getString("firebaseUid") ?: ""
                                val sameAcct = (curFbUid.isNotEmpty() && (docFbUid == curFbUid || doc.id == curFbUid)) ||
                                    (curEmail.isNotEmpty() && docEmail.isNotEmpty() && docEmail == curEmail)
                                put("isSameAccount", sameAcct)
                                put("xp", xpVal)
                                put("streak", (when (val v = doc.get("streak")) { is Number -> v.toLong(); is String -> v.toLongOrNull() ?: 0L; else -> 0L }).toInt())
                                put("country", doc.getString("country") ?: "ID")
                                put("online", doc.getBoolean("online") ?: false)
                                put("bestJft", (when (val v = doc.get("bestJft")) { is Number -> v.toLong(); is String -> v.toLongOrNull() ?: 0L; else -> 0L }).toInt())
                                put("bestJlpt", (when (val v = doc.get("bestJlpt")) { is Number -> v.toLong(); is String -> v.toLongOrNull() ?: 0L; else -> 0L }).toInt())
                                put("bestSsw", (when (val v = doc.get("bestSsw")) { is Number -> v.toLong(); is String -> v.toLongOrNull() ?: 0L; else -> 0L }).toInt())
                                put("updatedAt", when (val rawUpd = doc.get("updatedAt")) {
                                    is Number -> rawUpd.toLong()
                                    is com.google.firebase.Timestamp -> rawUpd.toDate().time
                                    is String -> rawUpd.toLongOrNull() ?: 0L
                                    else -> 0L
                                })
                            })
                        }
                        onEvent("if(window.__onFirebaseLeaderboard){window.__onFirebaseLeaderboard(${JSONObject.quote(arr.toString())});}")
                    }
            }
        }
    }


    // === v5.0 Real Firebase Auth (Email/Password + Gmail Verification) & Full Cloud Backup/Restore ===
    fun registerWithEmail(email: String, password: String, displayName: String) {
        executor.execute {
            runCatching {
                val (d, a) = ensureInstances() ?: run {
                    emitAuthResult(false, "register", "Firebase belum siap. Periksa koneksi internet.")
                    return@execute
                }
                val cleanEmail = email.trim().lowercase()
                if (!cleanEmail.contains("@") || !cleanEmail.contains(".")) {
                    emitAuthResult(false, "register", "Gunakan alamat email Google/Gmail yang valid.")
                    return@execute
                }
                if (password.length < 6) {
                    emitAuthResult(false, "register", "Password minimal 6 karakter.")
                    return@execute
                }
                a.createUserWithEmailAndPassword(cleanEmail, password)
                    .addOnSuccessListener { res ->
                        val u = res.user
                        if (u == null) {
                            emitAuthResult(false, "register", "Gagal membuat akun.")
                            return@addOnSuccessListener
                        }
                        u.sendEmailVerification()
                        val safeName = displayName.trim().ifEmpty { cleanEmail.substringBefore("@") }
                        val doc = hashMapOf<String, Any>(
                            "uid" to u.uid,
                            "email" to cleanEmail,
                            "name" to safeName,
                            "emailVerified" to false,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                        d.collection("users").document(u.uid).set(doc, SetOptions.merge())
                        val payload = JSONObject().apply {
                            put("ok", true)
                            put("mode", "register")
                            put("uid", u.uid)
                            put("email", cleanEmail)
                            put("name", safeName)
                            put("emailVerified", false)
                            put("message", "Akun terdaftar! Link verifikasi sudah dikirim ke Gmail kamu.")
                        }
                        onEvent("if(window.__onFirebaseAuthResult){window.__onFirebaseAuthResult(${JSONObject.quote(payload.toString())});}")
                    }
                    .addOnFailureListener { err ->
                        val msg = mapAuthError(err.message ?: "")
                        emitAuthResult(false, "register", msg)
                    }
            }.onFailure { err ->
                emitAuthResult(false, "register", err.message ?: "Gagal mendaftar.")
            }
        }
    }

    fun loginWithEmail(email: String, password: String) {
        executor.execute {
            runCatching {
                val (d, a) = ensureInstances() ?: run {
                    emitAuthResult(false, "login", "Firebase belum siap. Periksa koneksi internet.")
                    return@execute
                }
                val cleanEmail = email.trim().lowercase()
                if (!cleanEmail.contains("@") || password.isEmpty()) {
                    emitAuthResult(false, "login", "Masukkan email Gmail dan password yang valid.")
                    return@execute
                }
                a.signInWithEmailAndPassword(cleanEmail, password)
                    .addOnSuccessListener { res ->
                        val u = res.user
                        if (u == null) {
                            emitAuthResult(false, "login", "Gagal masuk ke akun.")
                            return@addOnSuccessListener
                        }
                        u.reload().addOnCompleteListener {
                            val verified = u.isEmailVerified
                            d.collection("users").document(u.uid).get()
                                .addOnSuccessListener { snap ->
                                    val savedState = snap.getString("stateJson") ?: ""
                                    val savedName = snap.getString("name") ?: cleanEmail.substringBefore("@")
                                    val payload = JSONObject().apply {
                                        put("ok", true)
                                        put("mode", "login")
                                        put("uid", u.uid)
                                        put("email", cleanEmail)
                                        put("name", savedName)
                                        put("emailVerified", verified)
                                        put("stateJson", savedState)
                                        put("message", if (verified) "Berhasil masuk! Progres dipulihkan." else "Berhasil masuk, namun email belum diverifikasi di Gmail.")
                                    }
                                    onEvent("if(window.__onFirebaseAuthResult){window.__onFirebaseAuthResult(${JSONObject.quote(payload.toString())});}")
                                }
                                .addOnFailureListener {
                                    val payload = JSONObject().apply {
                                        put("ok", true)
                                        put("mode", "login")
                                        put("uid", u.uid)
                                        put("email", cleanEmail)
                                        put("name", cleanEmail.substringBefore("@"))
                                        put("emailVerified", verified)
                                        put("stateJson", "")
                                        put("message", "Berhasil masuk!")
                                    }
                                    onEvent("if(window.__onFirebaseAuthResult){window.__onFirebaseAuthResult(${JSONObject.quote(payload.toString())});}")
                                }
                        }
                    }
                    .addOnFailureListener { err ->
                        val msg = mapAuthError(err.message ?: "")
                        emitAuthResult(false, "login", msg)
                    }
            }.onFailure { err ->
                emitAuthResult(false, "login", err.message ?: "Gagal masuk.")
            }
        }
    }

    fun resendVerificationEmail() {
        executor.execute {
            runCatching {
                val (_, a) = ensureInstances() ?: return@execute
                val u = a.currentUser
                if (u == null) {
                    emitAuthResult(false, "verify", "Tidak ada akun yang sedang login.")
                    return@execute
                }
                u.sendEmailVerification()
                    .addOnSuccessListener {
                        val payload = JSONObject().apply {
                            put("ok", true)
                            put("mode", "verify")
                            put("message", "Email verifikasi baru sudah dikirim ke ${u.email}.")
                        }
                        onEvent("if(window.__onFirebaseAuthResult){window.__onFirebaseAuthResult(${JSONObject.quote(payload.toString())});}")
                    }
                    .addOnFailureListener { err ->
                        emitAuthResult(false, "verify", err.message ?: "Gagal mengirim ulang email verifikasi.")
                    }
            }
        }
    }

    fun backupFullState(stateJson: String) {
        if (stateJson.isBlank() || stateJson.length > 450_000) return
        executor.execute {
            runCatching {
                val (d, a) = ensureInstances() ?: return@execute
                val u = a.currentUser ?: return@execute
                if (u.isAnonymous) return@execute
                val doc = hashMapOf<String, Any>(
                    "stateJson" to stateJson,
                    "emailVerified" to u.isEmailVerified,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                d.collection("users").document(u.uid).set(doc, SetOptions.merge())
            }.onFailure { Log.e("WJ-FB", "backupFullState error", it) }
        }
    }

    fun signOutAuth() {
        executor.execute {
            runCatching {
                val (_, a) = ensureInstances() ?: return@execute
                a.signOut()
            }
        }
    }

    private fun mapAuthError(raw: String): String {
        val low = raw.lowercase()
        return when {
            "no user record" in low || "user-not-found" in low -> "Akun tidak ditemukan. Silakan daftar terlebih dulu."
            "password is invalid" in low || "wrong-password" in low || "invalid_login_credentials" in low || "supplied auth credential is incorrect" in low -> "Email atau password tidak sesuai."
            "already in use" in low || "email-already-in-use" in low -> "Email ini sudah terdaftar. Silakan masuk."
            "badly formatted" in low || "invalid-email" in low -> "Format alamat email tidak valid."
            "weak password" in low -> "Password minimal 6 karakter."
            "network" in low -> "Tidak ada koneksi internet. Coba lagi."
            "too many requests" in low -> "Terlalu banyak percobaan. Tunggu sebentar lalu coba lagi."
            else -> if (raw.isNotBlank()) raw else "Autentikasi gagal. Periksa email & password."
        }
    }

    private fun emitAuthResult(ok: Boolean, mode: String, message: String) {
        val payload = JSONObject().apply {
            put("ok", ok)
            put("mode", mode)
            put("message", message)
        }
        onEvent("if(window.__onFirebaseAuthResult){window.__onFirebaseAuthResult(${JSONObject.quote(payload.toString())});}")
    }

    // === v5.41: Delete duplicate user doc from public Firestore leaderboard ===
    fun deleteUserDoc(targetWjId: String) {
        val cleanId = targetWjId.trim().uppercase()
        if (cleanId.isBlank() || cleanId == "WJ-OFFICIAL" || cleanId == "WJ-PUBLIC") return
        executor.execute {
            runCatching {
                val (d, _) = ensureInstances() ?: return@execute
                d.collection("users").document(cleanId).delete()
                    .addOnSuccessListener {
                        Log.i("WJ-FB", "Deleted duplicate user doc: $cleanId")
                    }
                    .addOnFailureListener { err ->
                        Log.e("WJ-FB", "Failed deleting $cleanId", err)
                    }
            }
        }
    }

    // === v5.41: Public real-time Community Feed (Firestore community_posts) ===
    fun listenCommunityPosts() {
        executor.execute {
            runCatching {
                val (d, a) = ensureInstances() ?: return@execute
                if (communityListener != null) return@execute
                val startListen = {
                    runCatching {
                        communityListener?.remove()
                        communityListener = d.collection("community_posts")
                            .orderBy("ts", Query.Direction.DESCENDING)
                            .limit(60)
                            .addSnapshotListener { snap, _ ->
                                if (snap == null) return@addSnapshotListener
                                val myUid = a.currentUser?.uid ?: ""
                                val arr = JSONArray()
                                for (doc in snap.documents) {
                                    @Suppress("UNCHECKED_CAST")
                                    val likedBy = (doc.get("likedBy") as? List<*>)?.mapNotNull { it?.toString() } ?: emptyList()
                                    val likesLong = when (val v = doc.get("likes")) {
                                        is Number -> v.toLong()
                                        else -> likedBy.size.toLong()
                                    }
                                    arr.put(JSONObject().apply {
                                        put("id", doc.id)
                                        put("author", doc.getString("author") ?: "Pejuang Jepang")
                                        put("handle", doc.getString("handle") ?: "@user")
                                        put("authorId", doc.getString("authorId") ?: "")
                                        put("text", doc.getString("text") ?: "")
                                        put("ts", doc.getLong("ts") ?: System.currentTimeMillis())
                                        put("likes", likesLong.toInt().coerceAtLeast(0))
                                        put("likedBy", JSONArray(likedBy))
                                        put("liked", myUid.isNotEmpty() && likedBy.contains(myUid))
                                        @Suppress("UNCHECKED_CAST")
                                        val rawReplies = doc.get("replies") as? List<Map<String, Any>> ?: emptyList()
                                        val repArr = JSONArray()
                                        for (rm in rawReplies) {
                                            repArr.put(JSONObject().apply {
                                                put("id", rm["id"]?.toString() ?: "")
                                                put("author", rm["author"]?.toString() ?: "Pejuang Jepang")
                                                put("handle", rm["handle"]?.toString() ?: "@user")
                                                put("authorId", rm["authorId"]?.toString() ?: "")
                                                put("text", rm["text"]?.toString() ?: "")
                                                put("ts", (rm["ts"] as? Number)?.toLong() ?: 0L)
                                            })
                                        }
                                        put("replies", repArr)
                                    })
                                }
                                onEvent("if(window.__onFirebaseCommunity){window.__onFirebaseCommunity(${JSONObject.quote(arr.toString())});}")
                            }
                    }.onFailure { Log.e("WJ-FB", "community listen error", it) }
                }
                if (a.currentUser == null) {
                    a.signInAnonymously().addOnCompleteListener { startListen() }
                } else {
                    startListen()
                }
            }
        }
    }

    fun addCommunityPost(postId: String, author: String, handle: String, authorId: String, text: String) {
        val cleanText = text.trim()
        if (cleanText.isBlank()) return
        val pid = postId.trim().ifBlank { "post_${System.currentTimeMillis()}_${(100..999).random()}" }
        executor.execute {
            runCatching {
                val (d, a) = ensureInstances() ?: return@execute
                val doWrite = {
                    val data = hashMapOf<String, Any>(
                        "id" to pid,
                        "author" to author.trim().ifBlank { "Pejuang Jepang" },
                        "handle" to handle.trim().ifBlank { "@user" },
                        "authorId" to authorId.trim().uppercase(),
                        "firebaseUid" to (a.currentUser?.uid ?: ""),
                        "text" to cleanText.take(2000),
                        "ts" to System.currentTimeMillis(),
                        "likes" to 0L,
                        "likedBy" to emptyList<String>()
                    )
                    d.collection("community_posts").document(pid).set(data, SetOptions.merge())
                }
                if (a.currentUser == null) {
                    a.signInAnonymously().addOnCompleteListener { doWrite() }
                } else {
                    doWrite()
                }
            }.onFailure { Log.e("WJ-FB", "addCommunityPost error", it) }
        }
    }

    fun toggleCommunityLike(postId: String, userId: String, currentlyLiked: Boolean) {
        val cleanPid = postId.trim()
        if (cleanPid.isBlank()) return
        executor.execute {
            runCatching {
                val (d, a) = ensureInstances() ?: return@execute
                val actor = userId.trim().ifBlank { a.currentUser?.uid ?: "" }
                if (actor.isBlank()) return@execute
                val ref = d.collection("community_posts").document(cleanPid)
                if (currentlyLiked) {
                    ref.update(
                        "likes", FieldValue.increment(-1L),
                        "likedBy", FieldValue.arrayRemove(actor)
                    )
                } else {
                    ref.update(
                        "likes", FieldValue.increment(1L),
                        "likedBy", FieldValue.arrayUnion(actor)
                    )
                }
            }.onFailure { Log.e("WJ-FB", "toggleCommunityLike error", it) }
        }
    }

    fun addCommunityReply(postId: String, replyId: String, author: String, handle: String, authorId: String, text: String) {
        val cleanPid = postId.trim()
        val cleanText = text.trim()
        if (cleanPid.isBlank() || cleanText.isBlank()) return
        val rid = replyId.trim().ifBlank { "rep_${System.currentTimeMillis()}_${(100..999).random()}" }
        executor.execute {
            runCatching {
                val (d, _) = ensureInstances() ?: return@execute
                val reply = hashMapOf<String, Any>(
                    "id" to rid,
                    "author" to author.trim().ifBlank { "Pejuang Jepang" },
                    "handle" to handle.trim().ifBlank { "@user" },
                    "authorId" to authorId.trim().uppercase(),
                    "text" to cleanText.take(1000),
                    "ts" to System.currentTimeMillis()
                )
                d.collection("community_posts").document(cleanPid).update("replies", FieldValue.arrayUnion(reply))
            }.onFailure { Log.e("WJ-FB", "addCommunityReply error", it) }
        }
    }

    // === v5.50: Dedicated listener for Ruang Publik Global push notifications ===
    fun listenPublicNotifications() {
        executor.execute {
            runCatching {
                val (d, a) = ensureInstances() ?: return@execute
                if (publicNotifListener != null) return@execute
                val start = {
                    runCatching {
                        var initialized = false
                        var lastTs = 0L
                        publicNotifListener = d.collection("chats").document("PUBLIC__ROOM")
                            .collection("messages")
                            .orderBy("ts", Query.Direction.DESCENDING)
                            .limit(1)
                            .addSnapshotListener { snap, _ ->
                                if (snap == null || snap.isEmpty) {
                                    initialized = true
                                    return@addSnapshotListener
                                }
                                val doc = snap.documents[0]
                                val ts = doc.getLong("ts") ?: 0L
                                val fromId = (doc.getString("fromId") ?: "").uppercase()
                                val fromName = doc.getString("fromName") ?: "Ruang Publik"
                                val txt = doc.getString("text") ?: ""
                                if (!initialized) {
                                    initialized = true
                                    lastTs = ts
                                    return@addSnapshotListener
                                }
                                if (ts > lastTs && fromId != myWjId && txt.isNotBlank()) {
                                    lastTs = ts
                                    val payload = JSONObject().apply {
                                        put("sender", "Ruang Publik • $fromName")
                                        put("body", txt.take(160))
                                        put("ts", ts)
                                    }
                                    onEvent("if(window.__onFirebasePublicNotify){window.__onFirebasePublicNotify(${JSONObject.quote(payload.toString())});}")
                                }
                            }
                    }.onFailure { Log.e("WJ-FB", "publicNotifListener error", it) }
                }
                if (a.currentUser == null) {
                    a.signInAnonymously().addOnCompleteListener { start() }
                } else {
                    start()
                }
            }
        }
    }

    fun release() {
        runCatching {
            chatListener?.remove()
            officialListener?.remove()
            communityListener?.remove()
            publicNotifListener?.remove()
            leaderboardReg?.remove()
            executor.shutdownNow()
        }
    }

    // === v5.55: Real-time Multiplayer Room (PvP 1v1 & Live Quiz Room) ===
    // Reuses chats/{roomId}/messages so existing Firestore rules work immediately.
    fun sendRoomSignal(roomId: String, payloadJson: String) {
        val uid = myWjId.ifBlank { "WJ-ANON" }
        val cleanRoom = roomId.trim().uppercase().replace(Regex("[^A-Z0-9_-]"), "")
        if (cleanRoom.isBlank()) return
        val msg = hashMapOf<String, Any>(
            "fromId" to uid,
            "fromName" to "ROOM",
            "toId" to cleanRoom,
            "text" to payloadJson,
            "ts" to System.currentTimeMillis()
        )
        executor.execute {
            runCatching {
                val (d, _) = ensureInstances() ?: return@execute
                d.collection("chats").document(cleanRoom).collection("messages").add(msg)
            }
        }
    }

    fun listenRoom(roomId: String) {
        val cleanRoom = roomId.trim().uppercase().replace(Regex("[^A-Z0-9_-]"), "")
        if (cleanRoom.isBlank()) return
        executor.execute {
            runCatching {
                roomListener?.remove()
                val (d, _) = ensureInstances() ?: return@execute
                roomListener = d.collection("chats").document(cleanRoom)
                    .collection("messages")
                    .orderBy("ts", Query.Direction.ASCENDING)
                    .limitToLast(120)
                    .addSnapshotListener { snap, _ ->
                        if (snap == null) return@addSnapshotListener
                        val arr = JSONArray()
                        for (doc in snap.documents) {
                            arr.put(JSONObject().apply {
                                put("fromId", doc.getString("fromId") ?: "")
                                put("text", doc.getString("text") ?: "")
                                put("ts", doc.getLong("ts") ?: 0L)
                            })
                        }
                        val safeRoom = JSONObject.quote(cleanRoom)
                        val safeArr = JSONObject.quote(arr.toString())
                        onEvent("if(window.__onFirebaseRoomUpdate){window.__onFirebaseRoomUpdate($safeRoom,$safeArr);}")
                    }
            }
        }
    }

    fun stopRoom() {
        executor.execute {
            runCatching {
                roomListener?.remove()
                roomListener = null
            }
        }
    }

}
