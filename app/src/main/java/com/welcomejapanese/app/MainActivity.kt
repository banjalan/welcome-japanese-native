package com.welcomejapanese.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

enum class AppStage { SPLASH, LOADING, LOGIN, MAIN }
enum class MainTab(val label: String, val icon: String) {
    HOME("Beranda", "🏠"),
    KOTOBA("Kotoba", "📚"),
    RANK("Peringkat", "🏆"),
    PROFILE("Profil", "👤")
}
enum class SubScreen { NONE, TRACE, STORY, RENSHU }

class MainActivity : ComponentActivity() {
    private lateinit var tts: TtsManager
    private lateinit var store: SessionStore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tts = TtsManager(this)
        store = SessionStore(this)
        ApiClient.baseUrl = store.apiBaseUrl
        window.statusBarColor = 0xFF060D1C.toInt()
        window.navigationBarColor = 0xFF060D1C.toInt()

        setContent {
            MaterialTheme(colorScheme = darkColorScheme(background = Color(0xFF060D1C))) {
                WelcomeJapaneseApp(tts = tts, store = store)
            }
        }
    }

    override fun onDestroy() {
        tts.shutdown()
        super.onDestroy()
    }
}

@Composable
fun WelcomeJapaneseApp(tts: TtsManager, store: SessionStore) {
    val scope = rememberCoroutineScope()
    var stage by remember { mutableStateOf(AppStage.SPLASH) }
    var progress by remember { mutableStateOf(0f) }
    var activeTab by remember { mutableStateOf(MainTab.HOME) }
    var subScreen by remember { mutableStateOf(SubScreen.NONE) }

    var userName by remember { mutableStateOf(store.userName) }
    var targetJlpt by remember { mutableStateOf(store.targetJlpt) }
    var xp by remember { mutableStateOf(store.xp) }
    var streak by remember { mutableStateOf(store.streak) }
    var masteredKotoba by remember { mutableStateOf(store.masteredKotoba) }
    var doneStories by remember { mutableStateOf(store.doneStories) }
    var doneRenshu by remember { mutableStateOf(store.doneRenshu) }
    var syncStatus by remember { mutableStateOf(if (store.token.isNotBlank()) "Cloud Tersinkron" else "Siap sambung API") }

    val rustStatus = remember { runCatching { RustCore.engineStatus() }.getOrDefault("Rust Core Ready") }

    fun pushProgress(addXp: Int = 0) {
        if (addXp > 0) xp += addXp
        store.xp = xp
        store.streak = streak
        store.targetJlpt = targetJlpt
        store.masteredKotoba = masteredKotoba
        store.doneStories = doneStories
        store.doneRenshu = doneRenshu
        if (store.token.isNotBlank()) {
            scope.launch {
                val ok = ApiClient.syncProgress(
                    store.token, xp, streak, targetJlpt, masteredKotoba, doneStories, doneRenshu, store.bestCbt
                )
                syncStatus = if (ok) "✓ Tersinkron ke akun" else "Antre lokal (offline)"
            }
        }
    }

    LaunchedEffect(stage) {
        if (stage == AppStage.SPLASH) {
            delay(1700)
            stage = AppStage.LOADING
        } else if (stage == AppStage.LOADING) {
            for (i in 0..35) { progress = i / 35f; delay(35) }
            delay(110)
            stage = if (store.isLoggedIn) AppStage.MAIN else AppStage.LOGIN
        }
    }

    when (stage) {
        AppStage.SPLASH -> SplashScreen()
        AppStage.LOADING -> LoadingScreen(progress)
        AppStage.LOGIN -> LoginScreen(
            onAuthDone = { name, nick, token, serverXp, serverStreak, serverTarget ->
                userName = name
                store.userName = name
                store.nickname = nick
                store.token = token
                store.isLoggedIn = true
                if (serverXp > xp) { xp = serverXp; store.xp = xp }
                if (serverStreak > streak) { streak = serverStreak; store.streak = streak }
                if (serverTarget.isNotBlank()) { targetJlpt = serverTarget; store.targetJlpt = targetJlpt }
                syncStatus = if (token.isNotBlank()) "✓ Login API aktif" else "Menunggu endpoint API"
                stage = AppStage.MAIN
                tts.speak("ようこそ！一緒に頑張りましょう！", 0.9f)
            }
        )
        AppStage.MAIN -> {
            when (subScreen) {
                SubScreen.TRACE -> TraceKanaScreen(tts, onBack = { subScreen = SubScreen.NONE }, onXp = { pushProgress(it) })
                SubScreen.STORY -> StoryScreen(
                    tts = tts,
                    doneStories = doneStories,
                    onCompleteStory = { sid ->
                        if (sid !in doneStories) {
                            doneStories = doneStories + sid
                            pushProgress(15)
                        }
                    },
                    onBack = { subScreen = SubScreen.NONE }
                )
                SubScreen.RENSHU -> RenshuScreen(
                    doneRenshu = doneRenshu,
                    onCorrect = { rid ->
                        if (rid !in doneRenshu) {
                            doneRenshu = doneRenshu + rid
                            pushProgress(10)
                        }
                    },
                    onBack = { subScreen = SubScreen.NONE }
                )
                SubScreen.NONE -> Scaffold(
                    containerColor = Color(0xFF060D1C),
                    bottomBar = {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp)
                                .clip(RoundedCornerShape(24.dp))
                                .background(Color(0xE00E182E))
                                .border(1.dp, Color(0x33FFFFFF), RoundedCornerShape(24.dp))
                                .padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            MainTab.entries.forEach { tab ->
                                val sel = activeTab == tab
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable { activeTab = tab }
                                        .padding(horizontal = 12.dp, vertical = 4.dp)
                                ) {
                                    Text(tab.icon, fontSize = 18.sp)
                                    Text(
                                        tab.label,
                                        fontSize = 10.sp,
                                        fontWeight = if (sel) FontWeight.ExtraBold else FontWeight.Normal,
                                        color = if (sel) Color(0xFFF9A8D4) else Color(0xFFCBD5E1)
                                    )
                                }
                            }
                        }
                    }
                ) { pad ->
                    Box(Modifier.fillMaxSize().padding(pad)) {
                        when (activeTab) {
                            MainTab.HOME -> HomeTab(
                                userName, targetJlpt, xp, streak, rustStatus, syncStatus,
                                kotobaDone = masteredKotoba.size,
                                storyDone = doneStories.size,
                                renshuDone = doneRenshu.size,
                                onOpenTrace = { subScreen = SubScreen.TRACE },
                                onOpenStory = { subScreen = SubScreen.STORY },
                                onOpenRenshu = { subScreen = SubScreen.RENSHU }
                            )
                            MainTab.KOTOBA -> KotobaTab(
                                tts = tts,
                                mastered = masteredKotoba,
                                onToggleMastered = { id ->
                                    if (id in masteredKotoba) masteredKotoba = masteredKotoba - id
                                    else { masteredKotoba = masteredKotoba + id; pushProgress(5) }
                                }
                            )
                            MainTab.RANK -> RankTab(userName, targetJlpt, xp, streak, store.token)
                            MainTab.PROFILE -> ProfileTab(
                                userName = userName,
                                nickname = store.nickname,
                                targetJlpt = targetJlpt,
                                rustStatus = rustStatus,
                                syncStatus = syncStatus,
                                apiBase = store.apiBaseUrl,
                                onSaveApiBase = { url -> store.apiBaseUrl = url; ApiClient.baseUrl = url },
                                onTargetChange = { targetJlpt = it; pushProgress(0) },
                                onLogout = {
                                    store.logout()
                                    stage = AppStage.LOGIN
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SplashScreen() {
    Box(
        modifier = Modifier.fillMaxSize()
            .background(Brush.linearGradient(listOf(Color.White, Color(0xFFF8FAFC), Color(0xFFFFF1F2))))
    ) {
        Canvas(modifier = Modifier.fillMaxHeight().width(114.dp).align(Alignment.CenterStart)) {
            val path = Path().apply {
                moveTo(0f, 0f); lineTo(size.width, 0f)
                lineTo(size.width * 0.72f, size.height); lineTo(0f, size.height); close()
            }
            drawPath(path, Brush.verticalGradient(listOf(Color(0xFF0B1224), Color(0xFF172038), Color(0xFFBE123C))))
        }
        Image(
            painter = painterResource(id = R.drawable.mascot_welcome),
            contentDescription = "Welcome Japanese Mascot",
            contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxHeight(0.75f).align(Alignment.Center).padding(start = 52.dp)
        )
        Text(
            "＝ WELCOME JAPANESE ＝",
            color = Color(0xFF0F172A), fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.5.sp,
            modifier = Modifier.align(Alignment.BottomCenter).padding(start = 48.dp, bottom = 32.dp)
        )
    }
}

@Composable
fun LoadingScreen(progress: Float) {
    Box(
        modifier = Modifier.fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF1E1B4B), Color(0xFF0B1224), Color(0xFF060D1C)))),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(horizontal = 36.dp)) {
            Text("🌸", fontSize = 46.sp)
            Spacer(Modifier.height(14.dp))
            Text("Welcome Japanese", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
            Text("日本語を一緒に学ぼう", fontSize = 13.sp, color = Color(0xFFFBCFE8))
            Spacer(Modifier.height(22.dp))
            LinearProgressIndicator(
                progress = { progress },
                color = Color(0xFFF472B6), trackColor = Color(0xFF1E293B),
                modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(99.dp))
            )
            Spacer(Modifier.height(8.dp))
            Text("${(progress * 100).toInt()}%", color = Color(0xFFFBCFE8), fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun LoginScreen(onAuthDone: (String, String, String, Int, Int, String) -> Unit) {
    val scope = rememberCoroutineScope()
    var regName by remember { mutableStateOf("") }
    var ident by remember { mutableStateOf("") }
    var pass by remember { mutableStateOf("") }
    var isReg by remember { mutableStateOf(false) }
    var showPass by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(false) }
    var err by remember { mutableStateOf("") }

    Box(modifier = Modifier.fillMaxSize().background(Color(0xFF060D1C))) {
        Image(
            painter = painterResource(id = R.drawable.hero_oc_banner),
            contentDescription = null, contentScale = ContentScale.Crop, alpha = 0.65f, modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier.fillMaxSize()
                .background(Brush.verticalGradient(listOf(Color(0xCC060D1C), Color(0xB3060D1C), Color(0xF2060D1C))))
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth().widthIn(max = 360.dp)
            ) {
                Text("ようこそ！", fontSize = 36.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                Text("一緒に日本語を学びましょう", fontSize = 13.sp, color = Color(0xFFFCE7F3))

                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(26.dp))
                        .background(Color(0xCC0F172A)).border(1.dp, Color(0x40FFFFFF), RoundedCornerShape(26.dp)).padding(20.dp)
                ) {
                    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(Color(0x88060D1C)).padding(4.dp)) {
                        listOf(false to "Masuk", true to "Daftar").forEach { (r, l) ->
                            val act = isReg == r
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.weight(1f).clip(RoundedCornerShape(10.dp))
                                    .background(if (act) Brush.horizontalGradient(listOf(Color(0xFF38BDF8), Color(0xFFF472B6))) else SolidColor(Color.Transparent))
                                    .clickable { isReg = r; err = "" }.padding(vertical = 8.dp)
                            ) { Text(l, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (act) Color(0xFF060D1C) else Color.White) }
                        }
                    }

                    if (isReg) {
                        OutlinedTextField(value = regName, onValueChange = { regName = it }, label = { Text("Nama Tampilan", fontSize = 11.sp) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    }
                    OutlinedTextField(value = ident, onValueChange = { ident = it }, label = { Text("Email / No. HP / Nickname", fontSize = 11.sp) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(
                        value = pass, onValueChange = { pass = it }, label = { Text("Password", fontSize = 11.sp) }, singleLine = true,
                        visualTransformation = if (showPass) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = { Text(if (showPass) "🙈" else "👁️", modifier = Modifier.clickable { showPass = !showPass }.padding(8.dp)) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (err.isNotEmpty()) Text(err, color = Color(0xFFFDA4AF), fontSize = 11.sp, fontWeight = FontWeight.Bold)

                    Button(
                        enabled = !loading,
                        onClick = {
                            if (ident.isBlank()) { err = "Isi email, nomor HP, atau nickname."; return@Button }
                            if (pass.length < 4) { err = "Password minimal 4 karakter."; return@Button }
                            loading = true; err = ""
                            scope.launch {
                                val res = if (isReg) ApiClient.register(regName.ifBlank { ident.substringBefore("@") }, ident, pass)
                                          else ApiClient.login(ident, pass)
                                loading = false
                                if (res.ok) {
                                    onAuthDone(res.name, res.nickname, res.token, res.xp, res.streak, res.targetJlpt)
                                } else {
                                    // Smooth dev preview fallback until real API URL is deployed
                                    val fallbackName = if (isReg && regName.isNotBlank()) regName else ident.substringBefore("@").removePrefix("@")
                                    onAuthDone(fallbackName, fallbackName.lowercase(), "", 0, 1, "JLPT N4")
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(46.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF38BDF8), contentColor = Color(0xFF060D1C))
                    ) { Text(if (loading) "Menghubungkan..." else if (isReg) "Daftar & Sinkron Akun" else "Masuk ke Akun", fontWeight = FontWeight.ExtraBold) }
                }
                Text("Progres & peringkat tersimpan di akun cloud (tanpa ekspor JSON).", fontSize = 10.sp, color = Color(0xFFCBD5E1), textAlign = TextAlign.Center)
            }
        }
    }
}

@Composable
fun HomeTab(
    userName: String, target: String, xp: Int, streak: Int, rustStatus: String, syncStatus: String,
    kotobaDone: Int, storyDone: Int, renshuDone: Int,
    onOpenTrace: () -> Unit, onOpenStory: () -> Unit, onOpenRenshu: () -> Unit
) {
    val level = remember(xp) { runCatching { RustCore.calcLevel(xp) }.getOrDefault(1) }
    val tier = remember(xp) { runCatching { RustCore.rankTier(xp) }.getOrDefault("RANK D") }
    LazyColumn(contentPadding = PaddingValues(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Box(Modifier.fillMaxWidth().height(172.dp).clip(RoundedCornerShape(24.dp)).border(1.dp, Color(0x33FFFFFF), RoundedCornerShape(24.dp))) {
                Image(painterResource(R.drawable.hero_oc_banner), null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                Box(Modifier.fillMaxSize().background(Brush.horizontalGradient(listOf(Color(0xEB060D1C), Color(0x33060D1C)))).padding(18.dp)) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("🌸 WELCOME JAPANESE • $tier", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFFFBCFE8))
                        Text("Halo, $userName!", fontSize = 21.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                        Text("$target • Lv.$level • $xp XP • 🔥 $streak hari", fontSize = 12.sp, color = Color(0xFFBAE6FD))
                        Spacer(Modifier.height(8.dp))
                        Text("$rustStatus • $syncStatus", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF5EEAD4))
                    }
                }
            }
        }
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatChip("Kotoba", "$kotobaDone/${DataBank.KOTOBA_LIST.size}", Modifier.weight(1f))
                StatChip("Story", "$storyDone/${DataBank.STORIES.size}", Modifier.weight(1f))
                StatChip("Renshu", "$renshuDone/${DataBank.RENSHU_BANK.size}", Modifier.weight(1f))
            }
        }
        item { MenuCard("✍️", "Buku Tulis Kana (Rust Snap)", "Hiragana 10 bab urut • koreksi goresan ala Duolingo", onOpenTrace) }
        item { MenuCard("📖", "Story Mode (${DataBank.STORIES.size} Episode)", "Irodori & JLPT N5–N1 Lengkap + Audio TTS", onOpenStory) }
        item { MenuCard("⚡", "Renshu & CBT (${DataBank.RENSHU_BANK.size} Soal)", "Kana, Partikel, Kotoba, SSW, JLPT N5–N1", onOpenRenshu) }
    }
}

@Composable
fun StatChip(label: String, valTxt: String, mod: Modifier) {
    Column(mod.clip(RoundedCornerShape(16.dp)).background(Color(0xFF101C36)).padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(valTxt, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFFBAE6FD))
        Text(label, fontSize = 10.sp, color = Color(0xFFCBD5E1))
    }
}

@Composable
fun MenuCard(icon: String, title: String, desc: String, onClick: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(Color(0xFF101C36))
            .border(1.dp, Color(0x22FFFFFF), RoundedCornerShape(20.dp)).clickable { onClick() }.padding(16.dp)
    ) {
        Text(icon, fontSize = 26.sp)
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.ExtraBold, color = Color.White, fontSize = 14.sp)
            Text(desc, color = Color(0xFFCBD5E1), fontSize = 11.sp)
        }
        Text("→", color = Color(0xFF38BDF8), fontSize = 18.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun KotobaTab(tts: TtsManager, mastered: Set<String>, onToggleMastered: (String) -> Unit) {
    var filterLv by remember { mutableStateOf("Semua") }
    var query by remember { mutableStateOf("") }
    val filtered = remember(filterLv, query) {
        DataBank.KOTOBA_LIST.filter {
            (filterLv == "Semua" || it.level == filterLv) &&
            (query.isBlank() || it.jp.contains(query) || it.reading.contains(query, true) || it.meaning.contains(query, true))
        }
    }
    Column(Modifier.fillMaxSize().padding(horizontal = 18.dp, vertical = 14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("📚 Kotoba (${DataBank.KOTOBA_LIST.size} Kata)", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
        OutlinedTextField(value = query, onValueChange = { query = it }, label = { Text("Cari kanji, bacaan, atau arti...", fontSize = 11.sp) }, singleLine = true, modifier = Modifier.fillMaxWidth())
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("Semua","N5","N4","N3","N2","N1").forEach { lv ->
                val act = filterLv == lv
                Box(Modifier.clip(RoundedCornerShape(10.dp)).background(if (act) Color(0xFFF472B6) else Color(0xFF101C36)).clickable { filterLv = lv }.padding(horizontal = 10.dp, vertical = 6.dp)) {
                    Text(lv, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (act) Color(0xFF060D1C) else Color.White)
                }
            }
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(filtered, key = { it.id }) { item ->
                val done = item.id in mastered
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
                        .background(if (done) Color(0xFF0E2925) else Color(0xFF101C36))
                        .border(1.dp, if (done) Color(0xFF2DD4BF) else Color(0x22FFFFFF), RoundedCornerShape(16.dp))
                        .clickable { onToggleMastered(item.id) }.padding(12.dp)
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("${item.jp}  (${item.reading})", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        Text("${item.meaning} • ${item.level} • ${item.category}", fontSize = 11.sp, color = Color(0xFFBAE6FD))
                    }
                    Button(onClick = { tts.speak(item.jp, 0.88f) }, contentPadding = PaddingValues(8.dp), shape = RoundedCornerShape(10.dp)) {
                        Text("🔊", fontSize = 14.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun RankTab(userName: String, target: String, xp: Int, streak: Int, token: String) {
    val scope = rememberCoroutineScope()
    var periodIdx by remember { mutableStateOf(0) } // 0=weekly, 1=monthly, 2=season
    val periodKey = listOf("weekly", "monthly", "season")[periodIdx]
    val periodLabel = listOf("Mingguan", "Bulanan", "Musim")[periodIdx]
    var entries by remember { mutableStateOf(DataBank.SAMPLE_LEADERBOARD) }
    var liveLabel by remember { mutableStateOf("Data Preview • Hubungkan API untuk real-time") }
    var resetSec by remember { mutableStateOf(0L) }

    LaunchedEffect(periodIdx) {
        val live = ApiClient.fetchLeaderboard(periodKey, token.ifBlank { null })
        if (live != null) {
            entries = live
            liveLabel = "● LIVE Real-Time dari Server"
        } else {
            entries = (DataBank.SAMPLE_LEADERBOARD + LeaderboardEntry(0, "$userName (Anda)", target, xp, streak, true))
                .sortedByDescending { it.xp }
                .mapIndexed { i, e -> e.copy(rank = i + 1) }
            liveLabel = "○ Preview Lokal (API belum aktif)"
        }
    }

    LaunchedEffect(periodIdx) {
        while (true) {
            val nowSec = System.currentTimeMillis() / 1000L
            resetSec = runCatching { RustCore.secondsUntilReset(nowSec, periodIdx) }.getOrDefault(86400L)
            delay(1000)
        }
    }

    val d = resetSec / 86400; val h = (resetSec % 86400) / 3600; val m = (resetSec % 3600) / 60; val s = resetSec % 60
    Column(Modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("🏆 Peringkat Real-Time", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
        Text(liveLabel, fontSize = 11.sp, color = Color(0xFF5EEAD4))
        Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(Color(0xFF1E1B4B)).padding(12.dp)) {
            Text("Reset $periodLabel dalam: ${d}h ${h}j ${m}m ${s}d (Otomatis Rust)", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFFFCD34D))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Mingguan", "Bulanan", "Musim").forEachIndexed { idx, lbl ->
                val act = idx == periodIdx
                Box(Modifier.weight(1f).clip(RoundedCornerShape(12.dp)).background(if (act) Color(0xFFFCD34D) else Color(0xFF101C36)).clickable { periodIdx = idx }.padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
                    Text(lbl, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (act) Color(0xFF060D1C) else Color.White)
                }
            }
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(entries) { e ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
                        .background(if (e.isMe) Color(0xFF2B1835) else Color(0xFF101C36))
                        .border(1.dp, if (e.isMe) Color(0xFFF472B6) else Color(0x18FFFFFF), RoundedCornerShape(16.dp)).padding(12.dp)
                ) {
                    Text("#${e.rank}", fontWeight = FontWeight.ExtraBold, color = if (e.rank <= 3) Color(0xFFFCD34D) else Color(0xFF94A3B8), modifier = Modifier.width(34.dp))
                    Column(Modifier.weight(1f)) {
                        Text(e.name, fontWeight = FontWeight.Bold, color = Color.White, fontSize = 13.sp)
                        Text("${e.targetJlpt} • 🔥 ${e.streak}h", color = Color(0xFFCBD5E1), fontSize = 11.sp)
                    }
                    Text("${e.xp} XP", fontWeight = FontWeight.ExtraBold, color = Color(0xFFFDE68A), fontSize = 13.sp)
                }
            }
        }
    }
}

@Composable
fun StoryScreen(tts: TtsManager, doneStories: Set<String>, onCompleteStory: (String) -> Unit, onBack: () -> Unit) {
    var selected by remember { mutableStateOf<StoryEp?>(null) }
    var showFuri by remember { mutableStateOf(true) }
    Column(Modifier.fillMaxSize().background(Color(0xFF060D1C)).padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Button(onClick = { if (selected != null) selected = null else onBack() }) { Text("← Kembali", fontSize = 12.sp) }
            if (selected != null) Button(onClick = { showFuri = !showFuri }) { Text(if (showFuri) "Furigana ON" else "OFF", fontSize = 11.sp) }
        }
        val ep = selected
        if (ep == null) {
            Text("📖 Story Mode (${DataBank.STORIES.size} Bab)", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(DataBank.STORIES) { s ->
                    val done = s.id in doneStories
                    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Color(0xFF101C36)).clickable { selected = s }.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("${s.vol} • ${s.level}", fontSize = 10.sp, color = Color(0xFFFBCFE8), fontWeight = FontWeight.Bold)
                            Text(s.title, fontSize = 14.sp, color = Color.White, fontWeight = FontWeight.Bold)
                        }
                        Text(if (done) "✅" else "→", color = Color(0xFF5EEAD4))
                    }
                }
            }
        } else {
            Text(ep.title, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
            LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(ep.lines) { l ->
                    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Color(0xFF101C36)).padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(l.speaker, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFFF9A8D4))
                            Button(onClick = { tts.speak(l.jp, 0.88f) }, contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)) { Text("🔊", fontSize = 12.sp) }
                        }
                        Text(if (showFuri) l.furi else l.jp, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        Text(l.meaning, fontSize = 12.sp, color = Color(0xFFCBD5E1))
                    }
                }
            }
            Button(onClick = { onCompleteStory(ep.id); selected = null }, modifier = Modifier.fillMaxWidth()) { Text("Selesai Membaca (+15 XP)") }
        }
    }
}

@Composable
fun RenshuScreen(doneRenshu: Set<String>, onCorrect: (String) -> Unit, onBack: () -> Unit) {
    var catFilter by remember { mutableStateOf("Semua") }
    var idx by remember { mutableStateOf(0) }
    var picked by remember { mutableStateOf(-1) }
    val cats = listOf("Semua", "Hiragana", "Katakana", "Partikel", "Kotoba", "Tata Bahasa", "Kanji", "Bisnis", "SSW", "JLPT N2", "JLPT N1")
    val pool = remember(catFilter) {
        if (catFilter == "Semua") DataBank.RENSHU_BANK else DataBank.RENSHU_BANK.filter { it.cat == catFilter }
    }
    val safeIdx = if (pool.isEmpty()) 0 else idx % pool.size
    val q = pool.getOrNull(safeIdx) ?: DataBank.RENSHU_BANK.first()
    Column(Modifier.fillMaxSize().background(Color(0xFF060D1C)).padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Button(onClick = onBack) { Text("← Kembali", fontSize = 12.sp) }
            Text("${safeIdx + 1}/${pool.size} • ${q.cat}", fontSize = 12.sp, color = Color(0xFFBAE6FD), fontWeight = FontWeight.Bold)
        }
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            cats.forEach { c ->
                val act = catFilter == c
                Box(Modifier.clip(RoundedCornerShape(10.dp)).background(if (act) Color(0xFFF472B6) else Color(0xFF101C36))
                    .clickable { catFilter = c; idx = 0; picked = -1 }.padding(horizontal = 10.dp, vertical = 6.dp)) {
                    Text(c, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (act) Color(0xFF060D1C) else Color.White)
                }
            }
        }
        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(Color(0xFF101C36)).padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(q.question, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
            q.options.forEachIndexed { oIdx, opt ->
                val bg = when {
                    picked == -1 -> Color(0xFF1B2B4B)
                    oIdx == q.answerIdx -> Color(0xFF0F766E)
                    oIdx == picked -> Color(0xFF9F1239)
                    else -> Color(0xFF13203A)
                }
                Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(bg).clickable(enabled = picked == -1) {
                    picked = oIdx
                    if (oIdx == q.answerIdx) onCorrect(q.id)
                }.padding(14.dp)) {
                    Text(opt, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }
            if (picked != -1) {
                Text(q.explain, fontSize = 12.sp, color = Color(0xFFFDE68A))
                Button(onClick = { idx = (safeIdx + 1) % pool.size; picked = -1 }, modifier = Modifier.fillMaxWidth()) { Text("Soal Berikutnya →") }
            }
        }
    }
}

@Composable
fun ProfileTab(
    userName: String, nickname: String, targetJlpt: String, rustStatus: String, syncStatus: String, apiBase: String,
    onSaveApiBase: (String) -> Unit, onTargetChange: (String) -> Unit, onLogout: () -> Unit
) {
    var apiInput by remember { mutableStateOf(apiBase) }
    Column(Modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("👤 Profil Akun Cloud", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
        Text("$userName (@$nickname)", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFFFBCFE8))
        Text("Engine: Full Native Kotlin + $rustStatus", fontSize = 11.sp, color = Color(0xFF5EEAD4))
        Text("Status Sinkron: $syncStatus", fontSize = 11.sp, color = Color(0xFFBAE6FD))
        Text("Target JLPT (N5–N1):", fontSize = 12.sp, color = Color(0xFFCBD5E1))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("JLPT N5","JLPT N4","JLPT N3","JLPT N2","JLPT N1").forEach { lvl ->
                val act = targetJlpt == lvl
                Box(Modifier.clip(RoundedCornerShape(10.dp)).background(if (act) Color(0xFFF472B6) else Color(0xFF101C36)).clickable { onTargetChange(lvl) }.padding(horizontal = 10.dp, vertical = 6.dp)) {
                    Text(lvl.replace("JLPT ",""), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (act) Color(0xFF060D1C) else Color.White)
                }
            }
        }
        Spacer(Modifier.height(4.dp))
        OutlinedTextField(value = apiInput, onValueChange = { apiInput = it }, label = { Text("Endpoint API Backend (REST)", fontSize = 11.sp) }, singleLine = true, modifier = Modifier.fillMaxWidth())
        Button(onClick = { onSaveApiBase(apiInput.trim()) }, modifier = Modifier.fillMaxWidth()) { Text("Simpan Endpoint API") }
        OutlinedButton(onClick = onLogout, modifier = Modifier.fillMaxWidth()) { Text("Keluar Akun", color = Color(0xFFFDA4AF)) }
    }
}

@Composable
fun TraceKanaScreen(tts: TtsManager, onBack: () -> Unit, onXp: (Int) -> Unit) {
    var babIdx by remember { mutableStateOf(0) }
    var chIdx by remember { mutableStateOf(0) }
    var strokeStep by remember { mutableStateOf(0) }
    var status by remember { mutableStateOf("Ikuti titik ① dengan jarimu") }
    var userStroke by remember { mutableStateOf<List<Offset>>(emptyList()) }

    val bab = DataBank.HIRAGANA_BABS[babIdx]
    val item = bab.items[chIdx]
    val total = item.strokes.size

    Column(
        modifier = Modifier.fillMaxSize().background(Color(0xFF060D1C)).padding(18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Button(onClick = onBack) { Text("← Kembali", fontSize = 12.sp) }
            Text("${item.ch} (${item.romaji})", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
            Button(onClick = { tts.speak(item.ch, 0.85f) }) { Text("🔊") }
        }
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            DataBank.HIRAGANA_BABS.forEachIndexed { idx, b ->
                val act = idx == babIdx
                Box(Modifier.clip(RoundedCornerShape(10.dp)).background(if (act) Color(0xFF38BDF8) else Color(0xFF101C36))
                    .clickable { babIdx = idx; chIdx = 0; strokeStep = 0; userStroke = emptyList(); status = "Ikuti titik ①" }
                    .padding(horizontal = 10.dp, vertical = 6.dp)) {
                    Text(b.title.substringAfter("• "), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (act) Color(0xFF060D1C) else Color.White)
                }
            }
        }
        Text(status, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF5EEAD4), textAlign = TextAlign.Center)
        Box(
            Modifier.size(280.dp).clip(RoundedCornerShape(22.dp)).background(Color(0xFF091225)).border(2.dp, Color(0x33FFFFFF), RoundedCornerShape(22.dp)),
            contentAlignment = Alignment.Center
        ) {
            Canvas(
                modifier = Modifier.fillMaxSize().pointerInput(babIdx, chIdx, strokeStep) {
                    detectDragGestures(
                        onDragStart = { p -> userStroke = listOf(p) },
                        onDrag = { ch, _ -> ch.consume(); userStroke = userStroke + ch.position },
                        onDragEnd = {
                            if (total > 0 && strokeStep < total) {
                                val sc = 260f / size.width
                                val uFlat = FloatArray(userStroke.size * 2)
                                userStroke.forEachIndexed { i, o -> uFlat[i * 2] = o.x * sc; uFlat[i * 2 + 1] = o.y * sc }
                                val score = runCatching { RustCore.checkStroke(uFlat, item.strokes[strokeStep]) }.getOrDefault(0)
                                if (score >= 45) {
                                    strokeStep += 1
                                    if (strokeStep >= total) {
                                        status = "✨ Sempurna! 「${item.ch}」 selesai (Skor $score)"
                                        tts.speak(item.ch, 0.85f)
                                        onXp(10)
                                    } else status = "✓ Pas ($score%)! Disesuaikan → goresan ${strokeStep + 1}"
                                } else status = "Belum pas — mulai dari titik ${strokeStep + 1}"
                            }
                            userStroke = emptyList()
                        }
                    )
                }
            ) {
                val sc = size.width / 260f
                val gc = Color(0x22FFFFFF)
                drawLine(gc, Offset(size.width / 2f, 0f), Offset(size.width / 2f, size.height), 1.5f)
                drawLine(gc, Offset(0f, size.height / 2f), Offset(size.width, size.height / 2f), 1.5f)
                // Draw exact 1:1 vector ghost character so background ALWAYS matches guide strokes!
                if (item.strokes.isNotEmpty()) {
                    item.strokes.forEach { flat ->
                        val gp = Path().apply {
                            moveTo(flat[0] * sc, flat[1] * sc)
                            var i = 2
                            while (i + 1 < flat.size) { lineTo(flat[i] * sc, flat[i + 1] * sc); i += 2 }
                        }
                        drawPath(
                            gp,
                            color = Color(0x24FFFFFF),
                            style = Stroke(24f * sc, cap = StrokeCap.Round, join = StrokeJoin.Round)
                        )
                    }
                } else {
                    // Mathematically centered nativeCanvas fallback for freehand characters
                    drawIntoCanvas { canvas ->
                        val paint = android.graphics.Paint().apply {
                            color = android.graphics.Color.argb(46, 255, 255, 255)
                            textSize = size.width * 0.68f
                            textAlign = android.graphics.Paint.Align.CENTER
                            isAntiAlias = true
                            typeface = android.graphics.Typeface.DEFAULT_BOLD
                        }
                        val fm = paint.fontMetrics
                        val baseY = (size.height / 2f) - ((fm.ascent + fm.descent) / 2f)
                        canvas.nativeCanvas.drawText(item.ch, size.width / 2f, baseY, paint)
                    }
                }
                item.strokes.forEachIndexed { idx, flat ->
                    val path = Path().apply {
                        moveTo(flat[0] * sc, flat[1] * sc)
                        var i = 2
                        while (i + 1 < flat.size) { lineTo(flat[i] * sc, flat[i + 1] * sc); i += 2 }
                    }
                    when {
                        idx < strokeStep -> drawPath(path, if (strokeStep >= total) Color(0xFFFCD34D) else Color(0xFF2DD4BF), style = Stroke(11f * sc, cap = StrokeCap.Round, join = StrokeJoin.Round))
                        idx == strokeStep -> {
                            drawPath(path, Color(0xAA38BDF8), style = Stroke(6f * sc, cap = StrokeCap.Round, pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f))))
                            drawCircle(Color(0xFF0EA5E9), radius = 12f * sc, center = Offset(flat[0] * sc, flat[1] * sc))
                        }
                    }
                }
                if (userStroke.size > 1) {
                    val p = Path().apply { moveTo(userStroke.first().x, userStroke.first().y); userStroke.drop(1).forEach { lineTo(it.x, it.y) } }
                    drawPath(p, Color(0xFFF472B6), style = Stroke(10f * sc, cap = StrokeCap.Round, join = StrokeJoin.Round))
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(onClick = { strokeStep = 0; userStroke = emptyList(); status = "Ikuti titik ①" }) { Text("Ulangi", color = Color.White) }
            Button(onClick = { chIdx = (chIdx + 1) % bab.items.size; strokeStep = 0; userStroke = emptyList(); status = "Ikuti titik ①" }) { Text("Berikutnya →") }
        }
    }
}
