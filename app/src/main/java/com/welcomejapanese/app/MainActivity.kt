package com.welcomejapanese.app

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.core.content.ContextCompat
import kotlinx.coroutines.delay
import kotlin.math.max
import kotlin.math.min
import kotlin.random.Random

// ==================== DESIGN SYSTEM (MATCHES CANVAS v23) ====================
private val BgDeep = Color(0xFF060D1C)
private val BgCard = Color(0xFF0E1A33)
private val BgCardDark = Color(0xFF0A1326)
private val BgNav = Color(0xF2080F21)
private val GlassBorder = Color(0x26FFFFFF)
private val AccentSky = Color(0xFF38BDF8)
private val AccentPink = Color(0xFFF472B6)
private val AccentTeal = Color(0xFF2DD4BF)
private val AccentAmber = Color(0xFFFBBF24)
private val AccentPurple = Color(0xFFA78BFA)
private val AccentRose = Color(0xFFFB7185)
private val TextMuted = Color(0xFF94A3B8)
private val TextSoft = Color(0xFFCBD5E1)

// ==================== LOCAL UI MODELS ====================
data class ChatMsg(val me: Boolean, val text: String)
data class FriendPeer(val id: String, val name: String, val flag: String = "🇮🇩", val streakDays: Int = 1, val sharedPts: Int = 0)
data class CommentReply(val author: String, val text: String)
data class PostComment(val author: String, val flag: String, val text: String, val replies: List<CommentReply> = emptyList())
data class CommunityPost(
    val id: Long,
    val uid: String,
    val author: String,
    val handle: String,
    val flag: String,
    val time: String,
    val text: String,
    val likes: Int = 0,
    val liked: Boolean = false,
    val pinned: Boolean = false,
    val comments: List<PostComment> = emptyList()
)

class MainActivity : ComponentActivity() {
    private lateinit var tts: TtsManager
    private lateinit var store: SessionStore

    private val notifPermLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* handled gracefully */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tts = TtsManager(this)
        store = SessionStore(this)
        if (Build.VERSION.SDK_INT >= 33) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED
            ) {
                notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    background = BgDeep,
                    surface = BgCard,
                    primary = AccentSky,
                    secondary = AccentPink
                )
            ) {
                WelcomeJapaneseApp(tts = tts, store = store)
            }
        }
    }

    override fun onDestroy() {
        tts.shutdown()
        super.onDestroy()
    }
}

private fun copyToClipboard(ctx: Context, text: String, label: String = "ID") {
    val cb = ctx.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    cb.setPrimaryClip(ClipData.newPlainText(label, text))
    Toast.makeText(ctx, "$label disalin: $text", Toast.LENGTH_SHORT).show()
}

private fun toast(ctx: Context, msg: String) {
    Toast.makeText(ctx, msg, Toast.LENGTH_SHORT).show()
}

// ==================== ROOT APP SHELL ====================
@Composable
fun WelcomeJapaneseApp(tts: TtsManager, store: SessionStore) {
    val ctx = LocalContext.current
    val prefs = remember { ctx.getSharedPreferences("wj_v24_ui", Context.MODE_PRIVATE) }

    // App Lifecycle
    var showSplash by remember { mutableStateOf(true) }
    var showAuth by remember { mutableStateOf(false) }
    var showOnboarding by remember { mutableStateOf(false) }

    // Core Navigation (5 docked tabs + sub-views)
    var activeTab by remember { mutableStateOf("home") }
    var subRoute by remember { mutableStateOf<String?>(null) } // "story", "renshu", "exam", "kana", "edit_profile", "settings", "achievements"
    var settingsPage by remember { mutableStateOf("main") } // "main", "account", "display", "audio", "notif", "help", "feedback", "about"

    // User & Gamification State
    var userName by remember { mutableStateOf(store.userName) }
    var userNick by remember { mutableStateOf(store.nickname) }
    var authType by remember { mutableStateOf("Guest") }
    var userUid by remember {
        mutableStateOf(
            prefs.getString("uid", null) ?: ("WJ-" + (100000 + Random.nextInt(899999))).also {
                prefs.edit().putString("uid", it).apply()
            }
        )
    }
    var flagEmoji by remember { mutableStateOf(prefs.getString("flag", "🇮🇩") ?: "🇮🇩") }
    var countryName by remember { mutableStateOf(prefs.getString("country", "Indonesia") ?: "Indonesia") }
    var ageRange by remember { mutableStateOf(prefs.getString("age", "18–24") ?: "18–24") }
    var notifTime by remember { mutableStateOf(prefs.getString("ntime", "19:00") ?: "19:00") }
    var dailyMins by remember { mutableStateOf(prefs.getInt("dmins", 30)) }
    var dailyKotoba by remember { mutableStateOf(prefs.getInt("dkot", 20)) }
    var editCount by remember { mutableStateOf(prefs.getInt("ecount", 0)) }
    var editLockedUntil by remember { mutableStateOf(prefs.getLong("elock", 0L)) }

    var xp by remember { mutableStateOf(prefs.getInt("xp", 0)) }
    var streak by remember { mutableStateOf(prefs.getInt("streak", 1)) }
    var bestCbt by remember { mutableStateOf(prefs.getInt("best_cbt", -1)) }
    var ttsRate by remember { mutableStateOf(0.9f) }
    var showFurigana by remember { mutableStateOf(true) }
    var masteredIds by remember { mutableStateOf(setOf<String>()) }
    var renshuDoneIds by remember { mutableStateOf(setOf<String>()) }
    var storyReadVols by remember { mutableStateOf(setOf<Int>()) }

    // Social State
    var friends by remember { mutableStateOf(listOf<FriendPeer>()) }
    var chats by remember { mutableStateOf(mapOf<String, List<ChatMsg>>()) }
    var following by remember { mutableStateOf(setOf<String>()) }
    var posts by remember {
        mutableStateOf(
            listOf(
                CommunityPost(
                    id = 1L,
                    uid = "WJ-WELCOME",
                    author = "Welcome Japanese",
                    handle = "@welcome_jp",
                    flag = "🌸",
                    time = "Baru saja",
                    text = "Selamat datang di Komunitas Global! ようこそ！ Bagikan progres atau kalimat bahasa Jepang favoritmu hari ini.",
                    likes = 1
                )
            )
        )
    }

    val level = remember(xp) { runCatching { RustCore.calcLevel(xp) }.getOrDefault(1 + xp / 100) }
    val rankTier = remember(xp) { runCatching { RustCore.rankTier(xp) }.getOrDefault("RANK D") }

    fun addXp(amount: Int, reason: String) {
        xp += amount
        prefs.edit().putInt("xp", xp).apply()
        toast(ctx, "+$amount XP • $reason")
    }

    // Seamless Splash -> Login transition
    LaunchedEffect(Unit) {
        delay(1250)
        showSplash = false
        showAuth = true
    }

    if (showSplash) {
        SplashScreen()
        return
    }

    if (showAuth) {
        AuthScreen(
            onLoginSuccess = { name, nick, type, isRegister ->
                userName = name
                userNick = nick
                authType = type
                store.userName = name
                store.nickname = nick
                showAuth = false
                if (isRegister) showOnboarding = true
                tts.speak("ようこそ、ウェルカムジャパニーズへ。", ttsRate)
            }
        )
        return
    }

    if (showOnboarding) {
        OnboardingModal(
            ageRange = ageRange,
            notifTime = notifTime,
            dailyMins = dailyMins,
            dailyKotoba = dailyKotoba,
            onFinish = { a, t, d, k ->
                ageRange = a; notifTime = t; dailyMins = d; dailyKotoba = k
                prefs.edit().putString("age", a).putString("ntime", t).putInt("dmins", d).putInt("dkot", k).apply()
                val parts = t.split(":")
                if (parts.size == 2) {
                    runCatching { ReminderReceiver.scheduleDaily(ctx, parts[0].toInt(), parts[1].toInt()) }
                }
                showOnboarding = false
                toast(ctx, "Jadwal aktif: $t • ${d}m • $k kata/hari")
            }
        )
        return
    }

    Box(modifier = Modifier.fillMaxSize().background(BgDeep)) {
        Column(modifier = Modifier.fillMaxSize()) {
            // PERSISTENT TOP HEADER (Matches v23 Canvas)
            TopHeaderBar(
                authType = authType,
                xp = xp,
                level = level,
                streak = streak,
                onClickBrand = { subRoute = null; activeTab = "home" },
                onClickAuth = { showAuth = true },
                onClickProfile = { subRoute = null; activeTab = "profile" }
            )

            // SCROLLABLE BODY
            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                when (subRoute) {
                    "story" -> StoryNovelScreen(
                        onBack = { subRoute = null },
                        onReadComplete = { vol ->
                            if (vol !in storyReadVols) {
                                storyReadVols = storyReadVols + vol
                                addXp(20, "Bab Story selesai!")
                            }
                        },
                        tts = tts,
                        ttsRate = ttsRate
                    )
                    "renshu" -> RenshuScreen(
                        onBack = { subRoute = null },
                        onAnswered = { id, correct ->
                            if (correct && id !in renshuDoneIds) {
                                renshuDoneIds = renshuDoneIds + id
                                addXp(10, "Renshu benar!")
                            }
                        }
                    )
                    "exam" -> ExamCbtScreen(
                        bestCbt = bestCbt,
                        onBack = { subRoute = null },
                        onFinished = { pct ->
                            if (pct > bestCbt) {
                                bestCbt = pct
                                prefs.edit().putInt("best_cbt", pct).apply()
                            }
                            addXp(30, "CBT selesai ($pct%)")
                        }
                    )
                    "kana" -> KanaTraceScreen(
                        onBack = { subRoute = null },
                        onComplete = { ch -> addXp(8, "Huruf $ch sempurna!") },
                        tts = tts,
                        ttsRate = ttsRate
                    )
                    "edit_profile" -> EditProfileScreen(
                        userName = userName,
                        userNick = userNick,
                        flagEmoji = flagEmoji,
                        countryName = countryName,
                        editCount = editCount,
                        editLockedUntil = editLockedUntil,
                        onBack = { subRoute = null },
                        onSave = { newName, newNick, newFlag, newCountry, metaChanged ->
                            val now = System.currentTimeMillis()
                            if (metaChanged && editLockedUntil > now) {
                                val days = max(1L, (editLockedUntil - now) / (1000L * 60 * 60 * 24))
                                toast(ctx, "Terkunci. Tunggu $days hari lagi.")
                            } else {
                                userName = newName; userNick = newNick
                                store.userName = newName; store.nickname = newNick
                                if (metaChanged) {
                                    flagEmoji = newFlag; countryName = newCountry
                                    editCount += 1
                                    if (editCount >= 2) {
                                        editLockedUntil = now + (7L * 24 * 60 * 60 * 1000)
                                        editCount = 0
                                    }
                                    prefs.edit().putString("flag", newFlag).putString("country", newCountry)
                                        .putInt("ecount", editCount).putLong("elock", editLockedUntil).apply()
                                }
                                toast(ctx, "Profil diperbarui!")
                                subRoute = null
                            }
                        }
                    )
                    "achievements" -> AchievementsScreen(
                        xp = xp,
                        streak = streak,
                        vocabCount = masteredIds.size,
                        renshuCount = renshuDoneIds.size,
                        storyCount = storyReadVols.size,
                        friendCount = friends.size,
                        postCount = posts.count { it.uid == userUid },
                        onBack = { subRoute = null }
                    )
                    "settings" -> SettingsScreen(
                        page = settingsPage,
                        onSetPage = { settingsPage = it },
                        onBack = {
                            if (settingsPage != "main") settingsPage = "main"
                            else subRoute = null
                        },
                        authType = authType,
                        ttsRate = ttsRate,
                        onChangeTtsRate = { ttsRate = it },
                        showFurigana = showFurigana,
                        onToggleFuri = { showFurigana = it },
                        onOpenEditProfile = { subRoute = "edit_profile" },
                        onOpenSchedule = { showOnboarding = true },
                        onOpenAuth = { showAuth = true },
                        onOpenFriends = { subRoute = null; activeTab = "friends" }
                    )
                    else -> when (activeTab) {
                        "home" -> HomeScreen(
                            xp = xp,
                            level = level,
                            streak = streak,
                            masteredCount = masteredIds.size,
                            totalVocab = DataBank.KOTOBA_LIST.size,
                            onNavigate = { route ->
                                if (route == "study") activeTab = "study"
                                else subRoute = route
                            }
                        )
                        "study" -> KotobaScreen(
                            masteredIds = masteredIds,
                            onToggleMaster = { id ->
                                if (id in masteredIds) masteredIds = masteredIds - id
                                else {
                                    masteredIds = masteredIds + id
                                    addXp(5, "1 Kotoba dikuasai!")
                                }
                            },
                            tts = tts,
                            ttsRate = ttsRate
                        )
                        "friends" -> FriendsAndCommunityScreen(
                            userUid = userUid,
                            userName = userName,
                            userNick = userNick,
                            userFlag = flagEmoji,
                            friends = friends,
                            chats = chats,
                            posts = posts,
                            following = following,
                            onAddFriend = { peer ->
                                if (friends.none { it.id == peer.id }) {
                                    friends = friends + peer
                                    toast(ctx, "Teman ditambahkan: ${peer.name}")
                                }
                            },
                            onSendChat = { fid, msg ->
                                val cur = chats[fid].orEmpty()
                                chats = chats + (fid to (cur + ChatMsg(true, msg)))
                                friends = friends.map {
                                    if (it.id == fid) it.copy(sharedPts = it.sharedPts + 5) else it
                                }
                            },
                            onCreatePost = { text ->
                                val np = CommunityPost(
                                    id = System.currentTimeMillis(),
                                    uid = userUid,
                                    author = userName,
                                    handle = "@$userNick",
                                    flag = flagEmoji,
                                    time = "Baru saja",
                                    text = text
                                )
                                posts = listOf(np) + posts
                                toast(ctx, "Diposting ke Profil & Komunitas Global!")
                            },
                            onToggleLike = { pid ->
                                posts = posts.map {
                                    if (it.id == pid) it.copy(
                                        liked = !it.liked,
                                        likes = it.likes + if (!it.liked) 1 else -1
                                    ) else it
                                }
                            },
                            onAddComment = { pid, parentIdx, text ->
                                posts = posts.map { p ->
                                    if (p.id != pid) p
                                    else if (parentIdx == null) {
                                        p.copy(comments = p.comments + PostComment(userName, flagEmoji, text))
                                    } else {
                                        p.copy(comments = p.comments.mapIndexed { ci, c ->
                                            if (ci == parentIdx) c.copy(replies = c.replies + CommentReply(userName, text))
                                            else c
                                        })
                                    }
                                }
                            },
                            onToggleFollow = { handle ->
                                following = if (handle in following) following - handle else following + handle
                            }
                        )
                        "leaderboard" -> LeaderboardScreen(userName = userName, xp = xp, rankTier = rankTier)
                        "profile" -> ProfileScreen(
                            userName = userName,
                            userNick = userNick,
                            userUid = userUid,
                            flagEmoji = flagEmoji,
                            countryName = countryName,
                            ageRange = ageRange,
                            rankTier = rankTier,
                            level = level,
                            xp = xp,
                            authType = authType,
                            masteredCount = masteredIds.size,
                            totalVocab = DataBank.KOTOBA_LIST.size,
                            renshuCount = renshuDoneIds.size,
                            totalRenshu = DataBank.RENSHU_BANK.size,
                            storyCount = storyReadVols.size,
                            totalStory = NovelDataV23.novelChapters.size,
                            bestCbt = bestCbt,
                            charisma = NovelDataV23.achievements.take(if (xp > 0) 2 else 0).sumOf { it.charisma },
                            myPosts = posts.filter { it.uid == userUid }.sortedByDescending { it.pinned },
                            onOpenSettings = { settingsPage = "main"; subRoute = "settings" },
                            onOpenEditProfile = { subRoute = "edit_profile" },
                            onOpenAchievements = { subRoute = "achievements" },
                            onCreatePost = { text ->
                                val np = CommunityPost(
                                    id = System.currentTimeMillis(),
                                    uid = userUid,
                                    author = userName,
                                    handle = "@$userNick",
                                    flag = flagEmoji,
                                    time = "Baru saja",
                                    text = text
                                )
                                posts = listOf(np) + posts
                                toast(ctx, "Diposting ke Profil & Komunitas Global!")
                            },
                            onTogglePin = { pid ->
                                posts = posts.map { if (it.id == pid) it.copy(pinned = !it.pinned) else it }
                            },
                            onDeletePost = { pid ->
                                posts = posts.filterNot { it.id == pid }
                                toast(ctx, "Postingan dihapus")
                            }
                        )
                    }
                }
            }

            // FLUSH DOCKED 5-TAB BOTTOM NAVIGATION (MATCHES v23 CANVAS)
            if (subRoute == null) {
                DockedBottomNav(
                    activeTab = activeTab,
                    onSelect = { activeTab = it }
                )
            }
        }
    }
}

// ==================== SPLASH ====================
@Composable
private fun SplashScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.linearGradient(listOf(BgDeep, Color(0xFF141834), Color(0xFF281228)))),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Image(
                painter = painterResource(id = R.drawable.mascot_welcome),
                contentDescription = "Welcome Japanese",
                modifier = Modifier.size(160.dp).clip(RoundedCornerShape(32.dp)),
                contentScale = ContentScale.Crop
            )
            Text("Welcome Japanese", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
            Text("日本語を学ぼう • Native Kotlin + Rust", fontSize = 12.sp, color = AccentPink)
            Spacer(Modifier.height(8.dp))
            LinearProgressIndicator(
                modifier = Modifier.width(180.dp).height(4.dp).clip(CircleShape),
                color = AccentSky,
                trackColor = Color(0xFF1E293B)
            )
        }
    }
}

// ==================== AUTH (LOGIN / REGISTER / GUEST / GOOGLE) ====================
@Composable
private fun AuthScreen(onLoginSuccess: (String, String, String, Boolean) -> Unit) {
    val ctx = LocalContext.current
    var isReg by remember { mutableStateOf(false) }
    var regName by remember { mutableStateOf("") }
    var ident by remember { mutableStateOf("") }
    var pass by remember { mutableStateOf("") }
    var showPass by remember { mutableStateOf(false) }
    var err by remember { mutableStateOf("") }

    Box(modifier = Modifier.fillMaxSize().background(BgDeep)) {
        Image(
            painter = painterResource(id = R.drawable.hero_oc_banner),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alpha = 0.22f,
            modifier = Modifier.fillMaxSize()
        )
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                color = Color(0xE60B1528),
                shape = RoundedCornerShape(28.dp),
                border = BorderStroke(1.dp, GlassBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                        Text("🌸", fontSize = 28.sp)
                        Text("Welcome Japanese", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                        Text("Masuk untuk sinkronisasi otomatis ke akun Google", fontSize = 11.sp, color = TextSoft, textAlign = TextAlign.Center)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(Color(0xFF060D1C)).padding(4.dp)
                    ) {
                        listOf(false to "Masuk", true to "Daftar").forEach { (mode, lbl) ->
                            val active = isReg == mode
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(
                                        if (active) Brush.horizontalGradient(listOf(AccentSky, AccentPink))
                                        else Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
                                    )
                                    .clickable { isReg = mode; err = "" }
                                    .padding(vertical = 9.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(lbl, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = if (active) BgDeep else TextSoft)
                            }
                        }
                    }
                    if (isReg) {
                        OutlinedTextField(
                            value = regName, onValueChange = { regName = it },
                            label = { Text("Nama Lengkap") }, singleLine = true,
                            modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)
                        )
                    }
                    OutlinedTextField(
                        value = ident, onValueChange = { ident = it; err = "" },
                        label = { Text("Email / No HP / Nickname") }, singleLine = true,
                        modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)
                    )
                    OutlinedTextField(
                        value = pass, onValueChange = { pass = it; err = "" },
                        label = { Text("Password (min 4 karakter)") }, singleLine = true,
                        visualTransformation = if (showPass) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            Text(if (showPass) "🙈" else "👁️", modifier = Modifier.clickable { showPass = !showPass }.padding(8.dp))
                        },
                        modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)
                    )
                    if (err.isNotEmpty()) {
                        Text(err, color = AccentRose, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = {
                            if (ident.isBlank()) { err = "Isi email, nomor HP, atau nickname terlebih dulu."; return@Button }
                            if (pass.trim().length < 4) { err = "Password minimal 4 karakter."; return@Button }
                            val finalName = if (isReg && regName.isNotBlank()) regName.trim() else ident.substringBefore("@")
                            onLoginSuccess(finalName, ident.removePrefix("@").substringBefore("@"), "Akun", isReg)
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = AccentSky, contentColor = BgDeep)
                    ) {
                        Text(if (isReg) "Daftar Sekarang" else "Masuk", fontWeight = FontWeight.ExtraBold)
                    }
                    OutlinedButton(
                        onClick = {
                            toast(ctx, "Google OAuth 2.0 siap dipasang di API_ENDPOINTS.md")
                            onLoginSuccess("Pengguna Google", "google_user", "Google", false)
                        },
                        modifier = Modifier.fillMaxWidth().height(44.dp),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, GlassBorder)
                    ) {
                        Text("Masuk dengan Google (API OAuth 2.0)", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    TextButton(
                        onClick = { onLoginSuccess("Pejuang Jepang", "guest_jp", "Guest", false) },
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    ) {
                        Text("Lanjut sebagai Guest →", color = TextSoft, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

// ==================== 3-STEP ONBOARDING (ONLY AFTER VALIDATED REGISTER) ====================
@Composable
private fun OnboardingModal(
    ageRange: String,
    notifTime: String,
    dailyMins: Int,
    dailyKotoba: Int,
    onFinish: (String, String, Int, Int) -> Unit
) {
    var step by remember { mutableStateOf(1) }
    var a by remember { mutableStateOf(ageRange) }
    var t by remember { mutableStateOf(notifTime) }
    var d by remember { mutableStateOf(dailyMins) }
    var k by remember { mutableStateOf(dailyKotoba) }

    Box(modifier = Modifier.fillMaxSize().background(BgDeep).padding(20.dp), contentAlignment = Alignment.Center) {
        Surface(
            color = BgCard,
            shape = RoundedCornerShape(26.dp),
            border = BorderStroke(1.dp, GlassBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text("Langkah $step dari 3", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = AccentPink)
                Text(
                    when (step) { 1 -> "Berapa Umurmu?"; 2 -> "Atur Jadwal Belajar"; else -> "Tentang Welcome Japanese" },
                    fontSize = 19.sp, fontWeight = FontWeight.ExtraBold, color = Color.White
                )
                LinearProgressIndicator(
                    progress = { step / 3f },
                    modifier = Modifier.fillMaxWidth().height(5.dp).clip(CircleShape),
                    color = AccentPink, trackColor = Color(0xFF1E293B)
                )
                when (step) {
                    1 -> {
                        val ages = listOf("< 18 Tahun" to "Under 18", "18–24 Tahun" to "18–24", "25–34 Tahun" to "25–34", "35+ Tahun" to "35+")
                        ages.chunked(2).forEach { row ->
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                row.forEach { (lbl, value) ->
                                    SelectChip(lbl, a == value, AccentPink, Modifier.weight(1f)) { a = value }
                                }
                            }
                        }
                    }
                    2 -> {
                        Text("Jam mulai belajar harian:", fontSize = 12.sp, color = TextSoft)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(listOf("06:00", "08:00", "16:00", "19:00", "21:00")) { tm ->
                                SelectChip(tm, t == tm, AccentSky) { t = tm }
                            }
                        }
                        Text("Durasi per hari:", fontSize = 12.sp, color = TextSoft)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(listOf(15, 30, 45, 60)) { mn ->
                                SelectChip("${mn}m", d == mn, AccentPurple) { d = mn }
                            }
                        }
                        Text("Target Kotoba per hari:", fontSize = 12.sp, color = TextSoft)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(listOf(10, 20, 30, 50)) { kt ->
                                SelectChip("$kt kata", k == kt, AccentTeal) { k = kt }
                            }
                        }
                    }
                    else -> {
                        Text(
                            "Welcome Japanese adalah platform belajar bahasa Jepang menyeluruh — dari huruf dasar, Story gaya novel, latihan Renshu, simulasi JFT/JLPT/SSW, hingga komunitas & streak teman.",
                            fontSize = 12.sp, color = TextSoft, lineHeight = 18.sp
                        )
                        InfoTile("📚 Kotoba, Story & Renshu", "Latihan terstruktur dengan suara Jepang native (TTS).")
                        InfoTile("✍️ Tulis Tangan Simetris", "Panduan vektor 1:1 dengan evaluasi goresan Rust.")
                        InfoTile("👥 Teman, Komunitas & Stempel", "Chat bareng streak, posting ke feed & kumpulkan Charisma.")
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    if (step > 1) {
                        OutlinedButton(onClick = { step -= 1 }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp)) {
                            Text("Kembali", color = Color.White)
                        }
                    }
                    Button(
                        onClick = { if (step < 3) step += 1 else onFinish(a, t, d, k) },
                        modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = AccentSky, contentColor = BgDeep)
                    ) {
                        Text(if (step < 3) "Lanjut →" else "Mulai Belajar!", fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }
    }
}

// ==================== TOP HEADER & DOCKED 5-TAB BOTTOM NAV ====================
@Composable
private fun TopHeaderBar(
    authType: String, xp: Int, level: Int, streak: Int,
    onClickBrand: () -> Unit, onClickAuth: () -> Unit, onClickProfile: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth().background(Color(0xF0080F21)).padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable { onClickBrand() }) {
                Box(
                    modifier = Modifier.size(36.dp).clip(RoundedCornerShape(11.dp))
                        .background(Brush.linearGradient(listOf(AccentPink.copy(0.35f), AccentSky.copy(0.25f))))
                        .border(1.dp, AccentPink.copy(0.4f), RoundedCornerShape(11.dp)),
                    contentAlignment = Alignment.Center
                ) { Text("🌸", fontSize = 16.sp) }
                Spacer(Modifier.width(10.dp))
                Column {
                    Text("Welcome Japanese", fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text("日本語を学ぼう", fontSize = 10.sp, color = AccentSky, fontWeight = FontWeight.SemiBold)
                        Text("•", fontSize = 10.sp, color = TextMuted)
                        Text(authType, fontSize = 10.sp, color = AccentPink, fontWeight = FontWeight.Bold, modifier = Modifier.clickable { onClickAuth() })
                    }
                }
            }
            Box(
                modifier = Modifier.size(36.dp).clip(RoundedCornerShape(11.dp)).background(Color(0x14FFFFFF))
                    .border(1.dp, GlassBorder, RoundedCornerShape(11.dp)).clickable { onClickProfile() },
                contentAlignment = Alignment.Center
            ) { Text("🎓", fontSize = 16.sp) }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                MiniStatChip("💎 $xp XP", AccentAmber)
                MiniStatChip("Lv. $level", AccentPink)
                MiniStatChip("🔥 $streak Hari", Color(0xFFFB923C))
            }
            Text("毎日一歩ずつ", fontSize = 10.sp, color = TextSoft)
        }
    }
}

@Composable
private fun DockedBottomNav(activeTab: String, onSelect: (String) -> Unit) {
    val tabs = listOf(
        "home" to "Beranda",
        "study" to "Kotoba",
        "friends" to "Teman",
        "leaderboard" to "Peringkat",
        "profile" to "Profil"
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(BgNav)
            .border(width = 1.dp, color = GlassBorder)
            .padding(horizontal = 6.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceAround
    ) {
        tabs.forEach { (key, label) ->
            val selected = activeTab == key
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (selected) Color(0x28F472B6) else Color.Transparent)
                    .clickable { onSelect(key) }
                    .padding(vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                NavIconCanvas(key, if (selected) AccentPink else TextSoft)
                Text(label, fontSize = 10.sp, fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold, color = if (selected) Color.White else TextSoft)
            }
        }
    }
}

@Composable
private fun NavIconCanvas(key: String, tint: Color) {
    Canvas(modifier = Modifier.size(20.dp)) {
        val s = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        val w = size.width; val h = size.height
        when (key) {
            "home" -> {
                val p = Path().apply { moveTo(w * .15f, h * .48f); lineTo(w * .5f, h * .14f); lineTo(w * .85f, h * .48f) }
                drawPath(p, tint, style = s)
                drawRect(tint, topLeft = Offset(w * .24f, h * .45f), size = androidx.compose.ui.geometry.Size(w * .52f, h * .4f), style = s)
            }
            "study" -> {
                drawRoundRect(tint, topLeft = Offset(w * .2f, h * .15f), size = androidx.compose.ui.geometry.Size(w * .6f, h * .7f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(6f), style = s)
                drawLine(tint, Offset(w * .34f, h * .38f), Offset(w * .66f, h * .38f), strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round)
                drawLine(tint, Offset(w * .34f, h * .56f), Offset(w * .58f, h * .56f), strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round)
            }
            "friends" -> {
                drawCircle(tint, radius = w * .15f, center = Offset(w * .38f, h * .32f), style = s)
                drawCircle(tint, radius = w * .12f, center = Offset(w * .7f, h * .36f), style = s)
                drawArc(tint, 180f, 180f, false, topLeft = Offset(w * .12f, h * .52f), size = androidx.compose.ui.geometry.Size(w * .52f, h * .5f), style = s)
            }
            "leaderboard" -> {
                drawRoundRect(tint, topLeft = Offset(w * .25f, h * .16f), size = androidx.compose.ui.geometry.Size(w * .5f, h * .45f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(8f), style = s)
                drawLine(tint, Offset(w * .5f, h * .61f), Offset(w * .5f, h * .82f), strokeWidth = 2.dp.toPx())
                drawLine(tint, Offset(w * .3f, h * .82f), Offset(w * .7f, h * .82f), strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round)
            }
            else -> {
                drawCircle(tint, radius = w * .17f, center = Offset(w * .5f, h * .33f), style = s)
                drawArc(tint, 180f, 180f, false, topLeft = Offset(w * .18f, h * .56f), size = androidx.compose.ui.geometry.Size(w * .64f, h * .48f), style = s)
            }
        }
    }
}

// ==================== HOME SCREEN (OPEN CURRICULUM — NO A1/A2/N3 LOCKS) ====================
@Composable
private fun HomeScreen(
    xp: Int, level: Int, streak: Int, masteredCount: Int, totalVocab: Int,
    onNavigate: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Hero Banner
        Box(modifier = Modifier.fillMaxWidth().height(168.dp).clip(RoundedCornerShape(24.dp)).border(1.dp, GlassBorder, RoundedCornerShape(24.dp))) {
            Image(painterResource(R.drawable.hero_oc_banner), null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
            Box(modifier = Modifier.fillMaxSize().background(Brush.horizontalGradient(listOf(Color(0xF0060D1C), Color(0x99060D1C), Color.Transparent))))
            Column(modifier = Modifier.align(Alignment.BottomStart).padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("日本語を学ぼう", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = AccentPink)
                Text("Selamat Datang,\nPejuang Jepang!", fontSize = 19.sp, fontWeight = FontWeight.ExtraBold, color = Color.White, lineHeight = 23.sp)
                Text("Progres: $masteredCount / $totalVocab Kotoba", fontSize = 11.sp, color = AccentTeal, fontWeight = FontWeight.SemiBold)
            }
        }

        // Open Curriculum Hub
        GlassCard {
            Text("Kurikulum Bahasa Jepang", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
            Text("JLPT N5–N1 • JFT-Basic • SSW • Kanji", fontSize = 11.sp, color = TextSoft)
            LinearProgressIndicator(
                progress = { (xp % 100) / 100f },
                modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape),
                color = AccentPink, trackColor = Color(0x22FFFFFF)
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                TrackTile("RESMI 4 SESI", "JFT-Basic", "Kurikulum Lengkap", AccentSky, Modifier.weight(1f)) { onNavigate("exam") }
                TrackTile("FULL LEVEL", "JLPT N5–N1", "Semua Level", AccentTeal, Modifier.weight(1f)) { onNavigate("exam") }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                TrackTile("KERJA JEPANG", "SSW / Ginou", "Tes & Keselamatan", AccentPurple, Modifier.weight(1f)) { onNavigate("exam") }
                TrackTile("N5 – N1", "Kanji & Kotoba", "Kategori Lengkap", AccentRose, Modifier.weight(1f)) { onNavigate("study") }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                QuickTile("📖", "Story", "${NovelDataV23.novelChapters.size} Vol Novel", Modifier.weight(1f)) { onNavigate("story") }
                QuickTile("🧩", "Renshu", "${DataBank.RENSHU_BANK.size} Soal", Modifier.weight(1f)) { onNavigate("renshu") }
                QuickTile("✍️", "Tulis", "Kana 1:1", Modifier.weight(1f)) { onNavigate("kana") }
            }
        }

        // Bottom 2 Polished Panels
        GlassCard {
            Text("⭐ Ujian & Latihan CBT", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = AccentAmber)
            Text("Simulasi JFT-Basic, JLPT N5–N1 & SSW", fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
            Text("Pilih jenis tes, level, jumlah soal & durasi timer sesuai targetmu.", fontSize = 11.sp, color = TextSoft)
            Button(
                onClick = { onNavigate("exam") },
                modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AccentSky, contentColor = BgDeep)
            ) { Text("Mulai Ujian →", fontWeight = FontWeight.ExtraBold) }
        }
        GlassCard {
            Text("🧩 Renshu • Latihan Tata Bahasa", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = AccentPurple)
            Text("Tata Bahasa, Partikel & Pola Kalimat N5–N1", fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
            Text("Latihan interaktif acak lengkap dengan pembahasan & contoh kalimat.", fontSize = 11.sp, color = TextSoft)
            Button(
                onClick = { onNavigate("renshu") },
                modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AccentPink, contentColor = BgDeep)
            ) { Text("Buka Renshu →", fontWeight = FontWeight.ExtraBold) }
        }
        GlassCard {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("HARIAN FIRE STREAK", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFFFB923C))
                    Text("🔥 $streak Hari", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                }
                Button(
                    onClick = { onNavigate("kana") }, shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AccentAmber, contentColor = BgDeep)
                ) { Text("Latih Kana", fontWeight = FontWeight.ExtraBold, fontSize = 12.sp) }
            }
        }
    }
}

// ==================== KOTOBA (NO BACK BUTTON! FULL N5-N1 / JFT / SSW FILTERS) ====================
@Composable
private fun KotobaScreen(masteredIds: Set<String>, onToggleMaster: (String) -> Unit, tts: TtsManager, ttsRate: Float) {
    var query by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf("Semua") }
    var flashcardMode by remember { mutableStateOf(false) }
    var fcIdx by remember { mutableStateOf(0) }
    var fcFlip by remember { mutableStateOf(false) }

    val chips = listOf("Semua", "N5", "N4", "N3", "N2", "N1", "JFT", "SSW")
    val filtered = remember(query, filter) {
        DataBank.KOTOBA_LIST.filter { item ->
            val matchFilter = when (filter) {
                "Semua" -> true
                "JFT" -> item.level.contains("JFT", true) || item.level == "A2" || item.category.contains("JFT", true)
                "SSW" -> item.category.contains("SSW", true) || item.level.contains("SSW", true)
                else -> item.level.equals(filter, true) || item.level.contains(filter, true)
            }
            val matchQ = query.isBlank() ||
                item.jp.contains(query, true) ||
                item.reading.contains(query, true) ||
                item.meaning.contains(query, true)
            matchFilter && matchQ
        }
    }

    Column(modifier = Modifier.fillMaxSize().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column {
                Text("Kamus Kotoba", fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                Text("${masteredIds.size}/${DataBank.KOTOBA_LIST.size} dikuasai • JLPT N5–N1, JFT & SSW", fontSize = 10.sp, color = TextSoft)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                SelectChip("Daftar", !flashcardMode, AccentSky) { flashcardMode = false }
                SelectChip("Kartu", flashcardMode, AccentPink) { flashcardMode = true }
            }
        }
        OutlinedTextField(
            value = query, onValueChange = { query = it; fcIdx = 0 },
            placeholder = { Text("Cari kanji, hiragana, atau arti...", fontSize = 12.sp) },
            singleLine = true, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(chips) { c -> SelectChip(c, filter == c, AccentTeal) { filter = c; fcIdx = 0; fcFlip = false } }
        }
        if (flashcardMode && filtered.isNotEmpty()) {
            val safeIdx = fcIdx % filtered.size
            val cur = filtered[safeIdx]
            Spacer(Modifier.height(12.dp))
            GlassCard(modifier = Modifier.fillMaxWidth().clickable { fcFlip = !fcFlip }) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth().padding(vertical = 28.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(cur.level, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = AccentSky)
                    Text(cur.jp, fontSize = 36.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                    if (fcFlip) {
                        Text(cur.reading, fontSize = 15.sp, color = AccentPink)
                        Text(cur.meaning, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = AccentTeal, textAlign = TextAlign.Center)
                    } else {
                        Text("Ketuk untuk melihat bacaan & arti", fontSize = 11.sp, color = TextMuted)
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(onClick = { fcIdx = if (safeIdx > 0) safeIdx - 1 else filtered.lastIndex; fcFlip = false }) { Text("←") }
                OutlinedButton(onClick = { tts.speak(cur.jp, ttsRate) }) { Text("🔊") }
                Button(onClick = { onToggleMaster(cur.id) }, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = if (cur.id in masteredIds) AccentTeal else AccentSky, contentColor = BgDeep)) {
                    Text(if (cur.id in masteredIds) "✓ Hafal" else "Tandai Hafal", fontWeight = FontWeight.Bold)
                }
                OutlinedButton(onClick = { fcIdx = (safeIdx + 1) % filtered.size; fcFlip = false }) { Text("→") }
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
                items(filtered) { item ->
                    val done = item.id in masteredIds
                    Surface(color = BgCard, shape = RoundedCornerShape(16.dp), border = BorderStroke(1.dp, if (done) AccentTeal.copy(0.5f) else GlassBorder)) {
                        Row(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(item.jp, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                                    Text(item.level, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = AccentSky)
                                }
                                Text("${item.reading} • ${item.meaning}", fontSize = 11.sp, color = TextSoft)
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text("🔊", modifier = Modifier.clickable { tts.speak(item.jp, ttsRate) }.padding(4.dp))
                                Text(if (done) "✓" else "○", fontSize = 18.sp, color = if (done) AccentTeal else TextMuted, fontWeight = FontWeight.Bold, modifier = Modifier.clickable { onToggleMaster(item.id) }.padding(4.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==================== STORY NOVEL (6 VOLUMES + COMPREHENSION QUIZ) ====================
@Composable
private fun StoryNovelScreen(onBack: () -> Unit, onReadComplete: (Int) -> Unit, tts: TtsManager, ttsRate: Float) {
    var selectedVol by remember { mutableStateOf<NovelChapter?>(null) }
    var answers by remember { mutableStateOf(mapOf<Int, Int>()) }

    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { if (selectedVol != null) { selectedVol = null; answers = emptyMap() } else onBack() }, shape = RoundedCornerShape(12.dp)) { Text("←", color = AccentSky) }
            Text(selectedVol?.volTitle ?: "Story Novel (6 Volume)", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
        }
        val ch = selectedVol
        if (ch == null) {
            NovelDataV23.novelChapters.forEach { n ->
                GlassCard(modifier = Modifier.fillMaxWidth().clickable { selectedVol = n; answers = emptyMap() }) {
                    Text(n.volTitle, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = AccentPink)
                    Text(n.chapterTitle, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                    Text("${n.quiz.size} soal pemahaman di akhir bab →", fontSize = 11.sp, color = AccentSky)
                }
            }
        } else {
            GlassCard {
                Text(ch.chapterTitle, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = AccentPink)
                Text(ch.jpBody, fontSize = 15.sp, color = Color.White, lineHeight = 26.sp)
                Button(onClick = { tts.speak(ch.jpBody, ttsRate) }, colors = ButtonDefaults.buttonColors(containerColor = AccentSky, contentColor = BgDeep), shape = RoundedCornerShape(10.dp)) {
                    Text("🔊 Dengarkan Cerita", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
                HorizontalDivider(color = GlassBorder)
                Text("Ringkasan Bahasa Indonesia:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = AccentTeal)
                Text(ch.idSummary, fontSize = 12.sp, color = TextSoft, lineHeight = 18.sp)
            }
            Text("Kuis Pemahaman", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
            ch.quiz.forEachIndexed { qi, q ->
                GlassCard {
                    Text("${qi + 1}. ${q.question}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    q.options.forEachIndexed { oi, opt ->
                        val picked = answers[qi] == oi
                        val isRight = oi == q.answerIndex
                        val bg = if (answers.containsKey(qi)) {
                            if (isRight) AccentTeal.copy(0.28f) else if (picked) AccentRose.copy(0.28f) else Color(0x0DFFFFFF)
                        } else Color(0x0DFFFFFF)
                        Box(
                            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(bg)
                                .border(1.dp, if (picked) AccentSky else GlassBorder, RoundedCornerShape(10.dp))
                                .clickable { answers = answers + (qi to oi) }.padding(10.dp)
                        ) { Text(opt, fontSize = 12.sp, color = Color.White) }
                    }
                }
            }
            Button(
                onClick = { onReadComplete(ch.vol); selectedVol = null; answers = emptyMap() },
                modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AccentTeal, contentColor = BgDeep)
            ) { Text("Selesai & Klaim XP ✓", fontWeight = FontWeight.ExtraBold) }
        }
    }
}

// ==================== RENSHU (1-QUESTION DUOLINGO CARD RANDOMIZED) ====================
@Composable
private fun RenshuScreen(onBack: () -> Unit, onAnswered: (String, Boolean) -> Unit) {
    val pool = remember { DataBank.RENSHU_BANK.shuffled() }
    var idx by remember { mutableStateOf(0) }
    var picked by remember { mutableStateOf<Int?>(null) }
    val q = pool[idx % pool.size]

    Column(modifier = Modifier.fillMaxSize().padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = onBack, shape = RoundedCornerShape(12.dp)) { Text("←", color = AccentSky) }
            Text("Renshu (${idx + 1}/${pool.size})", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
        }
        LinearProgressIndicator(progress = { (idx + 1).toFloat() / pool.size }, modifier = Modifier.fillMaxWidth().height(5.dp).clip(CircleShape), color = AccentPurple, trackColor = Color(0x22FFFFFF))
        GlassCard {
            Text(q.cat, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = AccentPink)
            Text(q.question, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, color = Color.White, lineHeight = 24.sp)
            q.options.forEachIndexed { oi, opt ->
                val isSel = picked == oi
                val isAns = oi == q.answerIdx
                val bg = if (picked != null) {
                    if (isAns) AccentTeal.copy(0.3f) else if (isSel) AccentRose.copy(0.3f) else Color(0x0DFFFFFF)
                } else Color(0x0DFFFFFF)
                Box(
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(bg)
                        .border(1.dp, if (isSel) AccentSky else GlassBorder, RoundedCornerShape(12.dp))
                        .clickable(enabled = picked == null) {
                            picked = oi
                            onAnswered(q.id, oi == q.answerIdx)
                        }.padding(14.dp)
                ) { Text(opt, fontSize = 14.sp, color = Color.White, fontWeight = FontWeight.SemiBold) }
            }
            if (picked != null) {
                Text(q.explain, fontSize = 12.sp, color = AccentTeal)
                Button(onClick = { picked = null; idx = (idx + 1) % pool.size }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), colors = ButtonDefaults.buttonColors(containerColor = AccentSky, contentColor = BgDeep)) {
                    Text("Soal Berikutnya →", fontWeight = FontWeight.ExtraBold)
                }
            }
        }
    }
}

// ==================== EXAM CBT CONFIGURATOR ====================
@Composable
private fun ExamCbtScreen(bestCbt: Int, onBack: () -> Unit, onFinished: (Int) -> Unit) {
    var track by remember { mutableStateOf("JLPT") }
    var level by remember { mutableStateOf("Semua") }
    var count by remember { mutableStateOf(15) }
    var mins by remember { mutableStateOf(15) }
    var running by remember { mutableStateOf(false) }
    var qIdx by remember { mutableStateOf(0) }
    var score by remember { mutableStateOf(0) }
    var secsLeft by remember { mutableStateOf(900) }
    val examSet = remember(track, level, count, running) { DataBank.RENSHU_BANK.shuffled().take(min(count, DataBank.RENSHU_BANK.size)) }

    LaunchedEffect(running) {
        if (running && mins > 0) {
            secsLeft = mins * 60
            while (secsLeft > 0 && running) {
                delay(1000)
                secsLeft -= 1
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { if (running) running = false else onBack() }, shape = RoundedCornerShape(12.dp)) { Text("←", color = AccentSky) }
            Text(if (running) "CBT • $track" else "Lobi Simulasi CBT", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
        }
        if (!running) {
            GlassCard {
                Text("Best CBT: ${if (bestCbt >= 0) "$bestCbt%" else "—"}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = AccentAmber)
                Text("Jenis Tes:", fontSize = 12.sp, color = TextSoft)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(listOf("JLPT", "JFT-Basic", "SSW", "Kanji", "Campuran")) { t -> SelectChip(t, track == t, AccentSky) { track = t } }
                }
                Text("Level:", fontSize = 12.sp, color = TextSoft)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(listOf("Semua", "N5", "N4", "N3", "N2", "N1")) { l -> SelectChip(l, level == l, AccentPink) { level = l } }
                }
                Text("Jumlah Soal:", fontSize = 12.sp, color = TextSoft)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(10, 15, 20, 30).forEach { c -> SelectChip("$c", count == c, AccentTeal) { count = c } }
                }
                Text("Timer:", fontSize = 12.sp, color = TextSoft)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(10 to "10m", 15 to "15m", 25 to "25m", 0 to "Santai").forEach { (v, lbl) -> SelectChip(lbl, mins == v, AccentAmber) { mins = v } }
                }
                Button(
                    onClick = { qIdx = 0; score = 0; running = true },
                    modifier = Modifier.fillMaxWidth().height(46.dp), shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AccentSky, contentColor = BgDeep)
                ) { Text("Mulai Simulasi ($track • $count Soal)", fontWeight = FontWeight.ExtraBold) }
            }
        } else {
            val q = examSet[qIdx]
            GlassCard {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Soal ${qIdx + 1}/${examSet.size}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = AccentPink)
                    Text(if (mins > 0) "${secsLeft / 60}:${(secsLeft % 60).toString().padStart(2, '0')}" else "Santai", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = AccentAmber)
                }
                Text(q.question, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                q.options.forEachIndexed { oi, opt ->
                    Box(
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Color(0x0DFFFFFF))
                            .border(1.dp, GlassBorder, RoundedCornerShape(12.dp))
                            .clickable {
                                val nextScore = score + if (oi == q.answerIdx) 1 else 0
                                if (qIdx < examSet.lastIndex) { score = nextScore; qIdx += 1 }
                                else {
                                    val pct = (nextScore * 100) / examSet.size
                                    running = false
                                    onFinished(pct)
                                }
                            }.padding(14.dp)
                    ) { Text(opt, fontSize = 14.sp, color = Color.White) }
                }
            }
        }
    }
}

// ==================== KANA TRACE (1:1 SYMMETRICAL VECTOR GHOST + RUST ENGINE) ====================
@Composable
private fun KanaTraceScreen(onBack: () -> Unit, onComplete: (String) -> Unit, tts: TtsManager, ttsRate: Float) {
    val allItems = remember { DataBank.HIRAGANA_BABS.flatMap { it.items } }
    var idx by remember { mutableStateOf(0) }
    val item = allItems[idx % allItems.size]
    var step by remember(idx) { mutableStateOf(0) }
    var livePts by remember(idx) { mutableStateOf(listOf<Offset>()) }
    var status by remember(idx) { mutableStateOf("Ikuti titik ① (${item.strokes.size} goresan)") }

    Column(modifier = Modifier.fillMaxSize().padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            OutlinedButton(onClick = onBack, shape = RoundedCornerShape(12.dp)) { Text("←", color = AccentSky) }
            Text("Tulis ${item.ch} (${item.romaji})", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
            OutlinedButton(onClick = { tts.speak(item.ch, ttsRate) }, shape = RoundedCornerShape(12.dp)) { Text("🔊") }
        }
        Text(status, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (step >= item.strokes.size) AccentAmber else AccentSky)

        Box(
            modifier = Modifier
                .size(260.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(BgCardDark)
                .border(2.dp, GlassBorder, RoundedCornerShape(22.dp))
                .pointerInput(idx, step) {
                    detectDragGestures(
                        onDragStart = { livePts = listOf(it) },
                        onDrag = { change, _ -> change.consume(); livePts = livePts + change.position },
                        onDragEnd = {
                            if (step < item.strokes.size && livePts.size >= 2) {
                                val flat = FloatArray(livePts.size * 2)
                                livePts.forEachIndexed { i, p -> flat[i * 2] = p.x * (260f / size.width); flat[i * 2 + 1] = p.y * (260f / size.height) }
                                val ok = runCatching { RustCore.checkStroke(flat, item.strokes[step]) >= 50 }.getOrDefault(true)
                                if (ok) {
                                    step += 1
                                    if (step >= item.strokes.size) { status = "✨ Sempurna! 「${item.ch}」 selesai!"; onComplete(item.ch); tts.speak(item.ch, ttsRate) }
                                    else status = "✓ Pas! Lanjut goresan ${step + 1}"
                                } else {
                                    status = "Belum pas — ikuti garis panduan"
                                }
                            }
                            livePts = emptyList()
                        }
                    )
                }
        ) {
            // 1:1 SYMMETRICAL VECTOR GHOST DRAWN FROM EXACT SAME STROKE COORDINATES!
            Canvas(modifier = Modifier.fillMaxSize()) {
                val scale = size.width / 260f
                // Grid lines (田)
                drawLine(Color(0x18FFFFFF), Offset(size.width / 2, 0f), Offset(size.width / 2, size.height), strokeWidth = 1f)
                drawLine(Color(0x18FFFFFF), Offset(0f, size.height / 2), Offset(size.width, size.height / 2), strokeWidth = 1f)

                fun buildPath(arr: FloatArray): Path {
                    val p = Path()
                    if (arr.size >= 2) p.moveTo(arr[0] * scale, arr[1] * scale)
                    var i = 2
                    while (i + 1 < arr.size) { p.lineTo(arr[i] * scale, arr[i + 1] * scale); i += 2 }
                    return p
                }
                // Layer 1: Symmetrical ghost background
                item.strokes.forEach { g ->
                    drawPath(buildPath(g), Color(0x2AFFFFFF), style = Stroke(width = 24f * scale, cap = StrokeCap.Round, join = StrokeJoin.Round))
                }
                // Layer 2: Completed & active guide strokes
                item.strokes.forEachIndexed { si, g ->
                    if (si < step) {
                        drawPath(buildPath(g), if (step >= item.strokes.size) AccentAmber else AccentTeal, style = Stroke(width = 11f * scale, cap = StrokeCap.Round, join = StrokeJoin.Round))
                    } else if (si == step) {
                        drawPath(buildPath(g), AccentSky.copy(0.8f), style = Stroke(width = 5f * scale, cap = StrokeCap.Round, join = StrokeJoin.Round))
                        if (g.size >= 2) drawCircle(AccentSky, radius = 10f * scale, center = Offset(g[0] * scale, g[1] * scale))
                    }
                }
                // Layer 3: User live ink
                if (livePts.size >= 2) {
                    val lp = Path().apply {
                        moveTo(livePts[0].x, livePts[0].y)
                        livePts.drop(1).forEach { lineTo(it.x, it.y) }
                    }
                    drawPath(lp, AccentPink, style = Stroke(width = 9f * scale, cap = StrokeCap.Round, join = StrokeJoin.Round))
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(onClick = { step = 0; status = "Diulang — ikuti titik ①" }) { Text("Ulang", color = Color.White) }
            Button(onClick = { idx = (idx + 1) % allItems.size }, colors = ButtonDefaults.buttonColors(containerColor = AccentPink, contentColor = BgDeep)) {
                Text("Huruf Berikutnya →", fontWeight = FontWeight.ExtraBold)
            }
        }
    }
}

// ==================== FRIENDS (WA STYLE) + FAB '+' + COMMUNITY (THREADS/IG) ====================
@Composable
private fun FriendsAndCommunityScreen(
    userUid: String, userName: String, userNick: String, userFlag: String,
    friends: List<FriendPeer>, chats: Map<String, List<ChatMsg>>,
    posts: List<CommunityPost>, following: Set<String>,
    onAddFriend: (FriendPeer) -> Unit,
    onSendChat: (String, String) -> Unit,
    onCreatePost: (String) -> Unit,
    onToggleLike: (Long) -> Unit,
    onAddComment: (Long, Int?, String) -> Unit,
    onToggleFollow: (String) -> Unit
) {
    val ctx = LocalContext.current
    var activePeer by remember { mutableStateOf<FriendPeer?>(null) }
    var showCommunity by remember { mutableStateOf(false) }
    var fabOpen by remember { mutableStateOf(false) }
    var showAddFriend by remember { mutableStateOf(false) }
    var search by remember { mutableStateOf("") }
    var chatDraft by remember { mutableStateOf("") }
    var commPostDraft by remember { mutableStateOf("") }
    var commentTargetId by remember { mutableStateOf<Long?>(null) }
    var previewAuthor by remember { mutableStateOf<CommunityPost?>(null) }

    Box(modifier = Modifier.fillMaxSize()) {
        when {
            activePeer != null -> {
                val p = friends.find { it.id == activePeer!!.id } ?: activePeer!!
                Column(modifier = Modifier.fillMaxSize().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(onClick = { activePeer = null }, shape = RoundedCornerShape(12.dp)) { Text("←", color = AccentSky) }
                        Column {
                            Text("${p.flag} ${p.name}", fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                            Text("Online • 🔥 ${p.streakDays} Hari • ${p.sharedPts} Poin", fontSize = 10.sp, color = AccentAmber)
                        }
                    }
                    LazyColumn(modifier = Modifier.weight(1f).fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(BgCardDark).padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(chats[p.id].orEmpty()) { m ->
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = if (m.me) Arrangement.End else Arrangement.Start) {
                                Surface(color = if (m.me) AccentPink else BgCard, shape = RoundedCornerShape(14.dp)) {
                                    Text(m.text, color = if (m.me) BgDeep else Color.White, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp))
                                }
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(value = chatDraft, onValueChange = { chatDraft = it }, placeholder = { Text("Tulis pesan...") }, singleLine = true, modifier = Modifier.weight(1f), shape = RoundedCornerShape(14.dp))
                        Button(onClick = { if (chatDraft.isNotBlank()) { onSendChat(p.id, chatDraft.trim()); chatDraft = "" } }, shape = RoundedCornerShape(14.dp), colors = ButtonDefaults.buttonColors(containerColor = AccentSky, contentColor = BgDeep)) {
                            Text("Kirim", fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            }
            showCommunity -> {
                Column(modifier = Modifier.fillMaxSize().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(onClick = { showCommunity = false }, shape = RoundedCornerShape(12.dp)) { Text("← Obrolan", color = AccentSky) }
                        Text("Komunitas Global", fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = AccentPink)
                    }
                    GlassCard {
                        OutlinedTextField(value = commPostDraft, onValueChange = { commPostDraft = it }, placeholder = { Text("Bagikan catatan belajar...", fontSize = 12.sp) }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp))
                        Button(onClick = { if (commPostDraft.isNotBlank()) { onCreatePost(commPostDraft.trim()); commPostDraft = "" } }, modifier = Modifier.align(Alignment.End), shape = RoundedCornerShape(10.dp), colors = ButtonDefaults.buttonColors(containerColor = AccentPink, contentColor = BgDeep)) {
                            Text("Posting", fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                        }
                    }
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
                        items(posts) { post ->
                            GlassCard {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable { previewAuthor = post }) {
                                    Box(modifier = Modifier.size(34.dp).clip(CircleShape).background(Color(0x33F472B6)), contentAlignment = Alignment.Center) { Text(post.flag) }
                                    Spacer(Modifier.width(8.dp))
                                    Column {
                                        Text("${post.author} ${post.handle}", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                                        Text(post.time, fontSize = 10.sp, color = TextMuted)
                                    }
                                }
                                Text(post.text, fontSize = 12.sp, color = TextSoft, lineHeight = 18.sp)
                                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                                    Text("${if (post.liked) "❤️" else "🤍"} ${post.likes}", fontSize = 12.sp, color = if (post.liked) AccentPink else TextSoft, fontWeight = FontWeight.Bold, modifier = Modifier.clickable { onToggleLike(post.id) })
                                    Text("💬 ${post.comments.size} Balas", fontSize = 12.sp, color = AccentSky, fontWeight = FontWeight.Bold, modifier = Modifier.clickable { commentTargetId = post.id })
                                }
                            }
                        }
                    }
                }
            }
            else -> {
                // WhatsApp-style Contact List (ZERO back button!)
                Column(modifier = Modifier.fillMaxSize().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column {
                            Text("Obrolan & Teman", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                            Text("Ketuk kontak untuk chat • tekan + untuk menu", fontSize = 10.sp, color = TextSoft)
                        }
                        Surface(color = AccentSky.copy(0.18f), shape = RoundedCornerShape(99.dp)) {
                            Text(userUid, fontSize = 10.sp, fontFamily = FontFamily.Monospace, color = AccentSky, modifier = Modifier.clickable { copyToClipboard(ctx, userUid) }.padding(horizontal = 10.dp, vertical = 4.dp))
                        }
                    }
                    OutlinedTextField(value = search, onValueChange = { search = it }, placeholder = { Text("Cari nama kontak...", fontSize = 12.sp) }, singleLine = true, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp))
                    val rows = friends.filter { search.isBlank() || it.name.contains(search, true) }
                    if (rows.isEmpty()) {
                        GlassCard {
                            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth().padding(vertical = 20.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("💬", fontSize = 26.sp)
                                Text("Belum ada kontak", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                Text("Tekan tombol + di kanan bawah untuk Tambah Teman atau buka Komunitas Global.", fontSize = 11.sp, color = TextSoft, textAlign = TextAlign.Center)
                            }
                        }
                    } else {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(rows) { fr ->
                                val lastMsg = chats[fr.id]?.lastOrNull()?.text ?: "Ketuk untuk mulai mengobrol..."
                                GlassCard(modifier = Modifier.clickable { activePeer = fr }) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Box(modifier = Modifier.size(42.dp).clip(CircleShape).background(Color(0x2838BDF8)), contentAlignment = Alignment.Center) { Text(fr.flag, fontSize = 18.sp) }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                                Text(fr.name, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                                                Text("🔥 ${fr.streakDays}d", fontSize = 10.sp, color = AccentAmber, fontWeight = FontWeight.Bold)
                                            }
                                            Text(lastMsg, fontSize = 11.sp, color = TextSoft, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                // FAB '+' Menu
                Column(modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp), horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (fabOpen) {
                        Button(onClick = { fabOpen = false; showCommunity = true }, colors = ButtonDefaults.buttonColors(containerColor = BgCard, contentColor = AccentPink), border = BorderStroke(1.dp, AccentPink.copy(0.5f)), shape = RoundedCornerShape(14.dp)) {
                            Text("🌐 Komunitas (Feed)", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                        Button(onClick = { fabOpen = false; showAddFriend = true }, colors = ButtonDefaults.buttonColors(containerColor = BgCard, contentColor = AccentSky), border = BorderStroke(1.dp, AccentSky.copy(0.5f)), shape = RoundedCornerShape(14.dp)) {
                            Text("👤 Tambah Teman", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                    FloatingActionButton(
                        onClick = { fabOpen = !fabOpen },
                        containerColor = AccentSky, contentColor = BgDeep, shape = RoundedCornerShape(16.dp)
                    ) { Text(if (fabOpen) "×" else "+", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold) }
                }
            }
        }
    }

    if (showAddFriend) {
        var inp by remember { mutableStateOf("") }
        Dialog(onDismissRequest = { showAddFriend = false }) {
            GlassCard {
                Text("Tambah Teman Baru", fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                Text("ID Akun Kamu: $userUid", fontSize = 11.sp, fontFamily = FontFamily.Monospace, color = AccentSky, modifier = Modifier.clickable { copyToClipboard(ctx, userUid) })
                OutlinedTextField(value = inp, onValueChange = { inp = it }, label = { Text("ID (WJ-...) atau Nama") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { showAddFriend = false }, modifier = Modifier.weight(1f)) { Text("Batal") }
                    Button(onClick = {
                        if (inp.isNotBlank()) {
                            val id = if (inp.uppercase().startsWith("WJ-")) inp.uppercase() else "WJ-" + (100000 + Random.nextInt(899999))
                            onAddFriend(FriendPeer(id, inp.trim()))
                            showAddFriend = false
                        }
                    }, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = AccentPink, contentColor = BgDeep)) {
                        Text("Tambah", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    if (commentTargetId != null) {
        val target = posts.find { it.id == commentTargetId }
        if (target != null) {
            CommentsDialog(
                post = target,
                onDismiss = { commentTargetId = null },
                onSend = { parentIdx, txt -> onAddComment(target.id, parentIdx, txt) }
            )
        }
    }

    if (previewAuthor != null) {
        val pa = previewAuthor!!
        val isF = pa.handle in following
        Dialog(onDismissRequest = { previewAuthor = null }) {
            GlassCard {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(pa.flag, fontSize = 36.sp)
                    Text(pa.author, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                    Text("${pa.handle} • ${pa.uid}", fontSize = 11.sp, color = TextSoft)
                    Button(onClick = { onToggleFollow(pa.handle) }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = if (isF) BgCardDark else AccentSky, contentColor = if (isF) AccentSky else BgDeep)) {
                        Text(if (isF) "✓ Mengikuti" else "+ Ikuti", fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }
    }
}

@Composable
private fun CommentsDialog(post: CommunityPost, onDismiss: () -> Unit, onSend: (Int?, String) -> Unit) {
    var draft by remember { mutableStateOf("") }
    var replyToIdx by remember { mutableStateOf<Int?>(null) }
    var expanded by remember { mutableStateOf(setOf<Int>()) }

    Dialog(onDismissRequest = onDismiss) {
        GlassCard {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Komentar (${post.comments.size})", fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                Text("✕", color = TextSoft, modifier = Modifier.clickable { onDismiss() }.padding(4.dp))
            }
            LazyColumn(modifier = Modifier.heightIn(max = 260.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                itemsIndexed(post.comments) { ci, c ->
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("${c.flag} ${c.author}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            Text("Balas", fontSize = 10.sp, color = AccentSky, fontWeight = FontWeight.Bold, modifier = Modifier.clickable { replyToIdx = ci })
                        }
                        Text(c.text, fontSize = 12.sp, color = TextSoft)
                        val isExp = ci in expanded
                        val shown = if (isExp) c.replies else c.replies.take(1)
                        shown.forEach { r ->
                            Text("↳ ${r.author}: ${r.text}", fontSize = 11.sp, color = AccentPink, modifier = Modifier.padding(start = 12.dp))
                        }
                        if (c.replies.size > 1) {
                            Text(if (isExp) "Sembunyikan balasan" else "Lihat ${c.replies.size - 1} balasan lainnya", fontSize = 10.sp, color = AccentSky, modifier = Modifier.padding(start = 12.dp).clickable {
                                expanded = if (isExp) expanded - ci else expanded + ci
                            })
                        }
                    }
                }
            }
            if (replyToIdx != null) {
                Text("Membalas komentar #${replyToIdx!! + 1} (ketuk untuk batal)", fontSize = 10.sp, color = AccentSky, modifier = Modifier.clickable { replyToIdx = null })
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(value = draft, onValueChange = { draft = it }, placeholder = { Text("Tulis komentar...", fontSize = 12.sp) }, singleLine = true, modifier = Modifier.weight(1f))
                Button(onClick = { if (draft.isNotBlank()) { onSend(replyToIdx, draft.trim()); draft = ""; replyToIdx = null } }, colors = ButtonDefaults.buttonColors(containerColor = AccentPink, contentColor = BgDeep)) { Text("Kirim", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
            }
        }
    }
}

// ==================== LEADERBOARD (CLEAN 0 MOCK PLAYERS) ====================
@Composable
private fun LeaderboardScreen(userName: String, xp: Int, rankTier: String) {
    var tab by remember { mutableStateOf("Mingguan") }
    Column(modifier = Modifier.fillMaxSize().padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        GlassCard {
            Text("PERINGKAT GLOBAL", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = AccentAmber)
            Text("🏆 Top Pejuang Jepang", fontSize = 19.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
            Text("Reset bersih (0 pemain lain) • Real-time & reset otomatis via backend akun Google.", fontSize = 11.sp, color = TextSoft)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("Mingguan", "Bulanan", "Semua").forEach { t -> SelectChip(t, tab == t, AccentAmber) { tab = t } }
            }
        }
        GlassCard {
            Text("Posisimu Saat Ini", fontSize = 11.sp, color = AccentSky, fontWeight = FontWeight.Bold)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text(userName, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                    Text(rankTier, fontSize = 11.sp, color = AccentPink)
                }
                Text("$xp XP", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = AccentAmber)
            }
        }
    }
}

// ==================== PROFILE (CLEAN IG-STYLE, NEUTRAL BANNER, + BUAT POST, SEPARATE ACHIEVEMENTS) ====================
@Composable
private fun ProfileScreen(
    userName: String, userNick: String, userUid: String, flagEmoji: String, countryName: String,
    ageRange: String, rankTier: String, level: Int, xp: Int, authType: String,
    masteredCount: Int, totalVocab: Int, renshuCount: Int, totalRenshu: Int,
    storyCount: Int, totalStory: Int, bestCbt: Int, charisma: Int,
    myPosts: List<CommunityPost>,
    onOpenSettings: () -> Unit, onOpenEditProfile: () -> Unit, onOpenAchievements: () -> Unit,
    onCreatePost: (String) -> Unit, onTogglePin: (Long) -> Unit, onDeletePost: (Long) -> Unit
) {
    val ctx = LocalContext.current
    var showComposer by remember { mutableStateOf(false) }
    var actionPost by remember { mutableStateOf<CommunityPost?>(null) }

    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Integrated Card with EMPTY neutral gradient banner (NO OC!) + Gear top-right + ID inside
        Surface(color = BgCard, shape = RoundedCornerShape(24.dp), border = BorderStroke(1.dp, AccentPink.copy(0.22f)), modifier = Modifier.fillMaxWidth()) {
            Column {
                Box(modifier = Modifier.fillMaxWidth().height(92.dp).background(Brush.linearGradient(listOf(Color(0xFF0E1A33), Color(0xFF17213D), Color(0xFF1E1633))))) {
                    Box(
                        modifier = Modifier.align(Alignment.TopEnd).padding(10.dp).size(36.dp).clip(RoundedCornerShape(10.dp))
                            .background(Color(0x88000000)).border(1.dp, GlassBorder, RoundedCornerShape(10.dp))
                            .clickable { onOpenSettings() },
                        contentAlignment = Alignment.Center
                    ) { Text("⚙️", fontSize = 16.sp) }
                }
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Box(modifier = Modifier.size(62.dp).clip(RoundedCornerShape(18.dp)).background(BgCardDark).border(2.dp, AccentPink, RoundedCornerShape(18.dp)), contentAlignment = Alignment.Center) {
                            Text("🎓", fontSize = 28.sp)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("$userName $flagEmoji", fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("@$userNick", fontSize = 11.sp, color = AccentPink)
                                Text("•", fontSize = 10.sp, color = TextMuted)
                                Text("ID: $userUid", fontSize = 10.sp, fontFamily = FontFamily.Monospace, color = AccentSky, modifier = Modifier.clickable { copyToClipboard(ctx, userUid) })
                            }
                            Text("$rankTier • Lv. $level • $authType", fontSize = 10.sp, color = AccentAmber, fontWeight = FontWeight.Bold)
                        }
                    }
                    Text("$flagEmoji $countryName • $ageRange Thn • $xp XP", fontSize = 11.sp, color = TextSoft)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                        StatBox("$masteredCount/$totalVocab", "Kotoba", AccentTeal, Modifier.weight(1f))
                        StatBox("$renshuCount/$totalRenshu", "Renshu", AccentPurple, Modifier.weight(1f))
                        StatBox("$storyCount/$totalStory", "Story", AccentPink, Modifier.weight(1f))
                        StatBox(if (bestCbt >= 0) "$bestCbt%" else "—", "CBT", AccentSky, Modifier.weight(1f))
                    }
                    OutlinedButton(onClick = onOpenEditProfile, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), border = BorderStroke(1.dp, GlassBorder)) {
                        Text("Edit Profil", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                    }
                }
            }
        }

        // Compact Entry Button -> Dedicated Achievements & Charisma Screen
        GlassCard(modifier = Modifier.fillMaxWidth().clickable { onOpenAchievements() }) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("🏅", fontSize = 22.sp)
                    Column {
                        Text("Pencapaian & Stempel", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                        Text("Koleksi Umum, Langka, Epik & Legenda", fontSize = 10.sp, color = TextSoft)
                    }
                }
                Text("✨ $charisma ›", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = AccentAmber)
            }
        }

        // Posts Header + '+ Buat Post' Button
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Postingan Saya (${myPosts.size})", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
            Button(onClick = { showComposer = true }, shape = RoundedCornerShape(12.dp), colors = ButtonDefaults.buttonColors(containerColor = AccentPink, contentColor = BgDeep)) {
                Text("+ Buat Post", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
            }
        }

        // 3-Column Grid (Tap for pin/delete options)
        if (myPosts.isEmpty()) {
            GlassCard {
                Text("Belum ada postingan. Tekan + Buat Post untuk berbagi ke profil & komunitas global.", fontSize = 11.sp, color = TextSoft, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp))
            }
        } else {
            myPosts.chunked(3).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                    row.forEach { p ->
                        Surface(
                            color = BgCard, shape = RoundedCornerShape(14.dp), border = BorderStroke(1.dp, if (p.pinned) AccentAmber else GlassBorder),
                            modifier = Modifier.weight(1f).aspectRatio(1f).clickable { actionPost = p }
                        ) {
                            Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.SpaceBetween) {
                                Text(if (p.pinned) "📌 ${p.text}" else p.text, fontSize = 10.sp, color = Color.White, maxLines = 4, overflow = TextOverflow.Ellipsis)
                                Text("❤️ ${p.likes}", fontSize = 9.sp, color = AccentPink, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
    }

    if (showComposer) {
        var draft by remember { mutableStateOf("") }
        val emojis = listOf("😀", "😂", "😍", "🔥", "🌸", "🇯🇵", "🇮🇩", "📚", "✍️", "✨", "💪", "🎯")
        Dialog(onDismissRequest = { showComposer = false }) {
            GlassCard {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Buat Postingan Baru", fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                    Text("✕", color = TextSoft, modifier = Modifier.clickable { showComposer = false })
                }
                OutlinedTextField(value = draft, onValueChange = { draft = it }, placeholder = { Text("Tulis catatan atau progres hari ini...") }, modifier = Modifier.fillMaxWidth().height(110.dp), shape = RoundedCornerShape(14.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(emojis) { e ->
                        Box(modifier = Modifier.size(34.dp).clip(RoundedCornerShape(8.dp)).background(Color(0x14FFFFFF)).clickable { draft += e }, contentAlignment = Alignment.Center) { Text(e) }
                    }
                }
                Button(onClick = { if (draft.isNotBlank()) { onCreatePost(draft.trim()); showComposer = false } }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = AccentSky, contentColor = BgDeep)) {
                    Text("Posting ke Komunitas Global", fontWeight = FontWeight.ExtraBold)
                }
            }
        }
    }

    if (actionPost != null) {
        val p = actionPost!!
        Dialog(onDismissRequest = { actionPost = null }) {
            GlassCard {
                Text("Opsi Postingan", fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                Button(onClick = { onTogglePin(p.id); actionPost = null }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = AccentAmber, contentColor = BgDeep)) {
                    Text(if (p.pinned) "📌 Lepas Sematan" else "📌 Sematkan di Profil", fontWeight = FontWeight.Bold)
                }
                OutlinedButton(onClick = { copyToClipboard(ctx, p.text, "Teks"); actionPost = null }, modifier = Modifier.fillMaxWidth()) { Text("📋 Salin Teks", color = AccentSky) }
                Button(onClick = { onDeletePost(p.id); actionPost = null }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = AccentRose, contentColor = BgDeep)) { Text("🗑️ Hapus Postingan", fontWeight = FontWeight.Bold) }
            }
        }
    }
}

// ==================== EDIT PROFIL (INCLUDES COUNTRY FLAG + 2-CHANGE 7-DAY COOLDOWN) ====================
@Composable
private fun EditProfileScreen(
    userName: String, userNick: String, flagEmoji: String, countryName: String,
    editCount: Int, editLockedUntil: Long,
    onBack: () -> Unit, onSave: (String, String, String, String, Boolean) -> Unit
) {
    var name by remember { mutableStateOf(userName) }
    var nick by remember { mutableStateOf(userNick) }
    var fg by remember { mutableStateOf(flagEmoji) }
    var cn by remember { mutableStateOf(countryName) }
    val flags = listOf("🇮🇩" to "Indonesia", "🇯🇵" to "Jepang", "🇲🇾" to "Malaysia", "🇸🇬" to "Singapura", "🇵🇭" to "Filipina", "🇺🇸" to "Amerika", "🇰🇷" to "Korea", "🌍" to "Global")
    val rem = max(0, 2 - editCount)

    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = onBack, shape = RoundedCornerShape(12.dp)) { Text("←", color = AccentSky) }
            Text("Edit Profil", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
        }
        GlassCard {
            OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nama Tampilan") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = nick, onValueChange = { nick = it }, label = { Text("Nickname") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            Text("Negara / Bendera: $fg $cn", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
            Text("Sisa ubah nama/bendera: $rem/2 (jeda 7 hari setelah 2× ubah)", fontSize = 10.sp, color = AccentAmber)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(flags) { (emoji, cname) -> SelectChip("$emoji $cname", fg == emoji, AccentSky) { fg = emoji; cn = cname } }
            }
            Button(
                onClick = { onSave(name.trim().ifEmpty { userName }, nick.trim().ifEmpty { userNick }, fg, cn, fg != flagEmoji || name.trim() != userName) },
                modifier = Modifier.fillMaxWidth().height(46.dp), shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AccentPink, contentColor = BgDeep)
            ) { Text("Simpan Profil", fontWeight = FontWeight.ExtraBold) }
        }
    }
}

// ==================== DEDICATED ACHIEVEMENTS / STAMPS / CHARISMA SCREEN ====================
@Composable
private fun AchievementsScreen(
    xp: Int, streak: Int, vocabCount: Int, renshuCount: Int, storyCount: Int, friendCount: Int, postCount: Int,
    onBack: () -> Unit
) {
    var gradeFilter by remember { mutableStateOf("Semua") }
    fun unlocked(id: String): Boolean = when (id) {
        "a1" -> xp >= 10; "a2" -> xp >= 20; "a3" -> vocabCount >= 25; "a4" -> postCount >= 1
        "a5" -> streak >= 7; "a6" -> vocabCount >= 100; "a7" -> friendCount >= 1; "a8" -> renshuCount >= 10
        "a9" -> streak >= 30; "a10" -> vocabCount >= 250; "a11" -> storyCount >= 6; "a12" -> postCount >= 5
        "a13" -> vocabCount >= DataBank.KOTOBA_LIST.size; "a14" -> xp >= 1000
        else -> false
    }
    val totalCharisma = NovelDataV23.achievements.sumOf { if (unlocked(it.id)) it.charisma else 0 }
    val items = NovelDataV23.achievements.filter { gradeFilter == "Semua" || it.grade == gradeFilter }

    Column(modifier = Modifier.fillMaxSize().padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onBack, shape = RoundedCornerShape(12.dp)) { Text("←", color = AccentSky) }
                Text("Pencapaian & Stempel", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
            }
            Text("✨ $totalCharisma", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = AccentAmber)
        }
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(listOf("Semua", "Legend", "Epic", "Rare", "Common")) { g -> SelectChip(g, gradeFilter == g, AccentAmber) { gradeFilter = g } }
        }
        LazyVerticalGrid(columns = GridCells.Fixed(2), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
            items(items) { a ->
                val ok = unlocked(a.id)
                val borderCol = when (a.grade) {
                    "Legend" -> AccentAmber; "Epic" -> AccentPurple; "Rare" -> AccentSky; else -> GlassBorder
                }
                Surface(color = if (ok) BgCard else BgCardDark, shape = RoundedCornerShape(16.dp), border = BorderStroke(1.dp, if (ok) borderCol else Color(0x18FFFFFF))) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(a.grade.uppercase(), fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, color = borderCol)
                        Text(a.title, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = if (ok) Color.White else TextMuted)
                        Text(a.desc, fontSize = 10.sp, color = TextSoft)
                        Text("+${a.charisma} ✨", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = AccentAmber)
                    }
                }
            }
        }
    }
}

// ==================== SETTINGS (SINGLE LEFT BACK BUTTON ALWAYS, NO MANUAL SAVE DATA!) ====================
@Composable
private fun SettingsScreen(
    page: String, onSetPage: (String) -> Unit, onBack: () -> Unit,
    authType: String, ttsRate: Float, onChangeTtsRate: (Float) -> Unit,
    showFurigana: Boolean, onToggleFuri: (Boolean) -> Unit,
    onOpenEditProfile: () -> Unit, onOpenSchedule: () -> Unit,
    onOpenAuth: () -> Unit, onOpenFriends: () -> Unit
) {
    val ctx = LocalContext.current
    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // EXACTLY ONE Back Button on the Left!
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(onClick = onBack, shape = RoundedCornerShape(12.dp)) { Text("←", color = AccentSky, fontWeight = FontWeight.Bold) }
            Text(
                when (page) {
                    "account" -> "Akun & Sinkronisasi"
                    "display" -> "Tampilan & Visual"
                    "audio" -> "Audio & Suara Jepang"
                    "notif" -> "Notifikasi & Pengingat"
                    "help" -> "Pusat Bantuan & FAQ"
                    "feedback" -> "Umpan Balik & Saran"
                    "about" -> "Tentang Aplikasi"
                    else -> "Pengaturan"
                },
                fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, color = Color.White
            )
        }
        when (page) {
            "main" -> {
                Text("AKUN & KEAMANAN", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = TextMuted)
                SettingsRow("Profil & Bendera Negara", "Nama, avatar, banner & bendera asal", onOpenEditProfile)
                SettingsRow("Akun & Sinkronisasi Google", "$authType • Auto Sync OAuth 2.0 HTTPS") { onSetPage("account") }
                SettingsRow("Jadwal & Target Harian", "Jam mulai belajar & durasi", onOpenSchedule)
                SettingsRow("Privasi & Kontak Teman", "Izin sinkron kontak & ID teman", onOpenFriends)
                Text("PREFERENSI BELAJAR", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = TextMuted)
                SettingsRow("Tampilan & Visual", "Furigana & tema midnight-sakura") { onSetPage("display") }
                SettingsRow("Audio & Suara Jepang", "Kecepatan baca TTS native") { onSetPage("audio") }
                SettingsRow("Notifikasi & Pengingat", "AlarmManager pengingat harian") { onSetPage("notif") }
                Text("BANTUAN & INFORMASI", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = TextMuted)
                SettingsRow("Pusat Bantuan & FAQ", "Panduan Google API, CBT & komunitas") { onSetPage("help") }
                SettingsRow("Umpan Balik & Saran", "Kirim masukan & rating aplikasi") { onSetPage("feedback") }
                SettingsRow("Tentang Aplikasi", "Welcome Japanese • RakitWeb Studio") { onSetPage("about") }
            }
            "account" -> GlassCard {
                Text("Status: $authType", fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                Text("Semua progres tersimpan otomatis ke Cloud Akun Google (tanpa tombol Save Data manual atau ekspor JSON). Autentikasi menggunakan Google Credential Manager API / OAuth 2.0 & JWT HTTPS.", fontSize = 12.sp, color = TextSoft, lineHeight = 18.sp)
                Button(onClick = onOpenAuth, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = AccentSky, contentColor = BgDeep)) { Text("Ganti Akun / Login Google", fontWeight = FontWeight.Bold) }
            }
            "display" -> GlassCard {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Tampilkan Furigana", fontSize = 13.sp, color = Color.White, fontWeight = FontWeight.Bold)
                    Switch(checked = showFurigana, onCheckedChange = onToggleFuri)
                }
            }
            "audio" -> GlassCard {
                Text("Kecepatan Suara TTS: ${String.format("%.1f", ttsRate)}x", fontSize = 13.sp, color = Color.White, fontWeight = FontWeight.Bold)
                Slider(value = ttsRate, onValueChange = onChangeTtsRate, valueRange = 0.6f..1.4f)
            }
            "notif" -> GlassCard {
                Text("Pengingat Harian Native Aktif", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = AccentTeal)
                Text("Notifikasi berjalan langsung melalui AlarmManager & NotificationCompat pada perangkat Android kamu.", fontSize = 12.sp, color = TextSoft)
                Button(onClick = onOpenSchedule, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = AccentPink, contentColor = BgDeep)) { Text("Ubah Jam Pengingat", fontWeight = FontWeight.Bold) }
            }
            "help" -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                InfoTile("☁️ Progres Otomatis", "Saat terhubung backend Google API, semua progres tersinkronisasi otomatis tanpa ekspor JSON.")
                InfoTile("🎯 Memilih Tes JFT / JLPT / SSW", "Masuk ke Ujian CBT lalu pilih jenis tes, level N5–N1, jumlah soal & timer.")
                InfoTile("👥 Teman & Komunitas", "Buka tab Teman lalu tekan tombol bulat + di kanan bawah untuk tambah teman atau feed komunitas.")
            }
            "feedback" -> {
                var fb by remember { mutableStateOf("") }
                GlassCard {
                    OutlinedTextField(value = fb, onValueChange = { fb = it }, placeholder = { Text("Tulis saran atau kendala...") }, modifier = Modifier.fillMaxWidth().height(110.dp))
                    Button(onClick = { if (fb.isNotBlank()) { toast(ctx, "Terima kasih atas masukanmu!"); fb = "" } }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = AccentSky, contentColor = BgDeep)) { Text("Kirim Umpan Balik", fontWeight = FontWeight.Bold) }
                }
            }
            "about" -> GlassCard {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Image(painterResource(R.drawable.ic_oc_face_logo), "Welcome Japanese Logo", contentScale = ContentScale.Crop, modifier = Modifier.size(76.dp).clip(RoundedCornerShape(20.dp)).border(1.dp, Color(0xFFF472B6).copy(alpha = 0.55f), RoundedCornerShape(20.dp)))
                    Text("Welcome Japanese", fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                    Text("v2.4.0 • Native Kotlin Compose + Rust Core", fontSize = 11.sp, color = AccentPink, fontWeight = FontWeight.Bold)
                    HorizontalDivider(color = GlassBorder)
                    Text("Pengembang: Triyanto • RakitWeb Studio", fontSize = 12.sp, color = Color.White)
                    Text("Jalur Belajar: Terpadu • JLPT N5–N1, JFT & SSW", fontSize = 11.sp, color = TextSoft)
                    Text("Email: rakitwebstudio566@gmail.com", fontSize = 11.sp, color = AccentSky)
                    Text("Web: rakitweb.my.id • IG/Threads: @rakit_web", fontSize = 11.sp, color = AccentPink)
                    Text("Telegram: @craftbytri", fontSize = 11.sp, color = AccentTeal)
                }
            }
        }
    }
}

// ==================== SMALL REUSABLE UI ATOMS ====================
@Composable
private fun GlassCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Surface(color = BgCard, shape = RoundedCornerShape(20.dp), border = BorderStroke(1.dp, GlassBorder), modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp), content = content)
    }
}

@Composable
private fun MiniStatChip(text: String, color: Color) {
    Surface(color = color.copy(0.14f), shape = RoundedCornerShape(99.dp), border = BorderStroke(1.dp, color.copy(0.3f))) {
        Text(text, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = color, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
    }
}

@Composable
private fun SelectChip(label: String, selected: Boolean, activeColor: Color, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Surface(
        color = if (selected) activeColor else Color(0x14FFFFFF),
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, if (selected) activeColor else GlassBorder),
        modifier = modifier.clickable { onClick() }
    ) {
        Text(label, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (selected) BgDeep else Color.White, textAlign = TextAlign.Center, modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp))
    }
}

@Composable
private fun TrackTile(tag: String, title: String, sub: String, color: Color, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Surface(color = color.copy(0.12f), shape = RoundedCornerShape(14.dp), border = BorderStroke(1.dp, color.copy(0.3f)), modifier = modifier.clickable { onClick() }) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(tag, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, color = color)
            Text(title, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
            Text(sub, fontSize = 10.sp, color = TextSoft)
        }
    }
}

@Composable
private fun QuickTile(icon: String, title: String, sub: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Surface(color = Color(0x0DFFFFFF), shape = RoundedCornerShape(14.dp), border = BorderStroke(1.dp, GlassBorder), modifier = modifier.clickable { onClick() }) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(10.dp)) {
            Text(icon, fontSize = 18.sp)
            Text(title, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
            Text(sub, fontSize = 9.sp, color = TextSoft)
        }
    }
}

@Composable
private fun StatBox(value: String, label: String, color: Color, modifier: Modifier = Modifier) {
    Surface(color = Color(0x0DFFFFFF), shape = RoundedCornerShape(12.dp), modifier = modifier) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(vertical = 8.dp)) {
            Text(value, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = color)
            Text(label, fontSize = 9.sp, color = TextSoft)
        }
    }
}

@Composable
private fun SettingsRow(title: String, sub: String, onClick: () -> Unit) {
    Surface(color = BgCard, shape = RoundedCornerShape(14.dp), border = BorderStroke(1.dp, GlassBorder), modifier = Modifier.fillMaxWidth().clickable { onClick() }) {
        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Text(sub, fontSize = 10.sp, color = TextSoft)
            }
            Text("›", fontSize = 18.sp, color = TextMuted)
        }
    }
}

@Composable
private fun InfoTile(title: String, desc: String) {
    GlassCard {
        Text(title, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = AccentSky)
        Text(desc, fontSize = 11.sp, color = TextSoft)
    }
}
