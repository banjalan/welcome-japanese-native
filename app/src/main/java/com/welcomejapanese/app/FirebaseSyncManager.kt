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
    private val executor = Executors.newSingleThreadExecutor()
    @Volatile private var db: FirebaseFirestore? = null
    @Volatile private var auth: FirebaseAuth? = null
    @Volatile private var chatListener: ListenerRegistration? = null
    @Volatile private var officialListener: ListenerRegistration? = null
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
        val sorted = listOf(a.trim().uppercase(), b.trim().uppercase()).sorted()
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
                                put("xp", (doc.getLong("xp") ?: 0L).toInt())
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
                val (d, _) = ensureInstances() ?: return@execute
                d.collection("users")
                    .orderBy("xp", Query.Direction.DESCENDING)
                    .limit(20)
                    .get()
                    .addOnSuccessListener { snap ->
                        val arr = JSONArray()
                        for (doc in snap.documents) {
                            arr.put(JSONObject().apply {
                                put("id", doc.getString("wjId") ?: doc.id)
                                put("name", doc.getString("name") ?: "User")
                                put("xp", (doc.getLong("xp") ?: 0L).toInt())
                                put("streak", (doc.getLong("streak") ?: 0L).toInt())
                                put("country", doc.getString("country") ?: "ID")
                                put("online", doc.getBoolean("online") ?: false)
                            })
                        }
                        onEvent("if(window.__onFirebaseLeaderboard){window.__onFirebaseLeaderboard(${JSONObject.quote(arr.toString())});}")
                    }
            }
        }
    }

    fun release() {
        runCatching {
            chatListener?.remove()
            officialListener?.remove()
            executor.shutdownNow()
        }
    }
}
