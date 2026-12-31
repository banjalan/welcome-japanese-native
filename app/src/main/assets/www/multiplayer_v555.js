/* === Welcome Japanese v5.58: Duel 1v1 & Kelas Kuis (Wayground-style Live Quiz + QR) === */
(function () {
  const WJ_JOIN_BASE_URL = 'https://banjalan.github.io/welcome-japanese-native/';
  const WJ_QR_API_BASE = 'https://api.qrserver.com/v1/create-qr-code/';

  let _timer = null;
  let _activeRoom = '';
  let _roomCb = null;

  // Inject compact Wayground-inspired styling once so index.html stays clean
  function ensureStyles() {
    if (document.getElementById('wj-v557-wayground-css')) return;
    const st = document.createElement('style');
    st.id = 'wj-v557-wayground-css';
    st.textContent = `
      .wg-card{background:rgba(15,23,42,.88);border:1px solid rgba(255,255,255,.11);border-radius:22px;padding:15px}
      .wg-opt{border:none;border-radius:16px;padding:13px 12px;color:#fff;font-weight:800;font-size:12.5px;text-align:left;display:flex;align-items:center;gap:10px;cursor:pointer;transition:transform .12s ease,opacity .12s ease,filter .12s ease;box-shadow:0 4px 0 rgba(0,0,0,.28)}
      .wg-opt:active{transform:translateY(2px)}
      .wg-opt-0{background:linear-gradient(135deg,#0284c7,#0369a1)}
      .wg-opt-1{background:linear-gradient(135deg,#0d9488,#0f766e)}
      .wg-opt-2{background:linear-gradient(135deg,#d97706,#b45309)}
      .wg-opt-3{background:linear-gradient(135deg,#e11d48,#be123c)}
      .wg-opt.is-dim{opacity:.38;filter:grayscale(.45)}
      .wg-opt.is-good{background:linear-gradient(135deg,#10b981,#059669)!important;box-shadow:0 0 0 2px #6ee7b7,0 4px 16px rgba(16,185,129,.45)!important;opacity:1!important;filter:none!important}
      .wg-opt.is-bad{background:linear-gradient(135deg,#f43f5e,#9f1239)!important;box-shadow:0 0 0 2px #fda4af!important;opacity:1!important;filter:none!important}
      .wg-let{width:24px;height:24px;border-radius:8px;background:rgba(255,255,255,.22);display:inline-flex;align-items:center;justify-content:center;font-size:11px;font-weight:900;flex-shrink:0}
      .wg-prog-track{height:6px;border-radius:999px;background:rgba(255,255,255,.12);overflow:hidden}
      .wg-prog-fill{height:100%;border-radius:999px;transition:width .35s linear}
      .wg-qdot{width:14px;height:14px;border-radius:4px;background:rgba(255,255,255,.1);display:inline-block}
      .wg-qdot.ok{background:#10b981}
      .wg-qdot.bad{background:#f43f5e}
      .wg-podium{display:grid;grid-template-columns:1fr 1.12fr 1fr;gap:8px;align-items:end;padding-top:10px}
      .wg-pod-col{border-radius:16px 16px 10px 10px;padding:10px 6px;text-align:center;border:1px solid rgba(255,255,255,.14)}
      .wg-pod-1{background:linear-gradient(180deg,rgba(251,191,36,.32),rgba(180,83,9,.22));min-height:112px}
      .wg-pod-2{background:linear-gradient(180deg,rgba(203,213,225,.24),rgba(71,85,105,.22));min-height:90px}
      .wg-pod-3{background:linear-gradient(180deg,rgba(251,146,60,.26),rgba(154,52,18,.22));min-height:76px}
      .wg-tab{flex:1;padding:8px 10px;border-radius:11px;font-size:11.5px;font-weight:800;border:none;cursor:pointer;background:transparent;color:#94a3b8}
      .wg-tab.active{background:rgba(56,189,248,.22);color:#e0f2fe}
      .wg-av{width:30px;height:30px;border-radius:999px;display:inline-flex;align-items:center;justify-content:center;font-size:11px;font-weight:900;color:#020617;flex-shrink:0}
      .wg-spin{width:40px;height:40px;border:4px solid rgba(56,189,248,.2);border-top-color:#2dd4bf;border-radius:50%;animation:wgSpin .9s linear infinite}
      @keyframes wgSpin{to{transform:rotate(360deg)}}
    `;
    document.head.appendChild(st);
  }

  function clearT() { if (_timer) { clearInterval(_timer); _timer = null; } }
  function stopRoom() {
    clearT();
    _roomCb = null;
    _activeRoom = '';
    try { if (window.AndroidBridge && window.AndroidBridge.fbStopRoom) window.AndroidBridge.fbStopRoom(); } catch (_) {}
  }
  function hasBridge() {
    return !!(window.AndroidBridge && typeof window.AndroidBridge.fbListenRoom === 'function' && typeof window.AndroidBridge.fbSendRoomSignal === 'function');
  }
  function sendSig(roomId, obj) {
    try {
      if (hasBridge()) {
        window.AndroidBridge.fbSendRoomSignal(roomId, JSON.stringify(obj));
        return true;
      }
    } catch (_) {}
    return false;
  }
  function listenRoom(roomId, cb) {
    stopRoom();
    _activeRoom = String(roomId || '').toUpperCase();
    _roomCb = cb;
    try {
      if (hasBridge()) {
        window.AndroidBridge.fbListenRoom(_activeRoom);
        return true;
      }
    } catch (_) {}
    return false;
  }

  window.__onFirebaseRoomUpdate = function (roomId, rawArr) {
    if (!_roomCb || String(roomId || '').toUpperCase() !== _activeRoom) return;
    try {
      const list = JSON.parse(rawArr || '[]');
      const events = [];
      for (const item of list) {
        try {
          const data = JSON.parse(item.text || '{}');
          if (data && typeof data === 'object') {
            events.push({ fromId: item.fromId, ts: item.ts || 0, data });
          }
        } catch (_) {}
      }
      _roomCb(events);
    } catch (_) {}
  };

  function esc(s) {
    return String(s || '').replace(/[&<>"']/g, (c) => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));
  }
  function initials(name) {
    const parts = String(name || 'WJ').trim().split(/\s+/).filter(Boolean);
    if (!parts.length) return 'WJ';
    return (parts[0][0] + (parts[1] ? parts[1][0] : (parts[0][1] || ''))).toUpperCase();
  }
  const AV_COLORS = ['#38bdf8', '#2dd4bf', '#f472b6', '#fcd34d', '#a78bfa', '#fb923c', '#4ade80'];
  function avColor(name) {
    let h = 0;
    const s = String(name || '');
    for (let i = 0; i < s.length; i++) h = (h * 31 + s.charCodeAt(i)) | 0;
    return AV_COLORS[Math.abs(h) % AV_COLORS.length];
  }
  function myId() {
    try { return (typeof state === 'object' && state && (state.uid || state.wjId)) ? String(state.uid || state.wjId) : 'WJ-000000'; } catch (_) { return 'WJ-000000'; }
  }
  function myName() {
    try { return (typeof state === 'object' && state && state.name) ? String(state.name) : 'Pemain'; } catch (_) { return 'Pemain'; }
  }
  function getWins() {
    try { return (typeof state === 'object' && state) ? Number(state.gmPvpWins || 0) : 0; } catch (_) { return 0; }
  }
  function addWin() {
    try {
      if (typeof state === 'object' && state) {
        state.gmPvpWins = Number(state.gmPvpWins || 0) + 1;
        if (typeof saveState === 'function') saveState();
      }
    } catch (_) {}
  }
  function rewardXP(n, msg) {
    try { if (typeof addXP === 'function') addXP(n, msg); } catch (_) {}
  }
  function toastMsg(m) {
    try { if (typeof toast === 'function') toast(m); } catch (_) {}
  }
  function copyText(txt, msg) {
    try {
      if (navigator.clipboard && navigator.clipboard.writeText) {
        navigator.clipboard.writeText(txt).catch(() => {});
      }
    } catch (_) {}
    toastMsg(msg);
  }
  function buildJoinUrl(code) {
    return `${WJ_JOIN_BASE_URL}?join=${encodeURIComponent(String(code || '').trim())}`;
  }
  function buildOnlineQrUrl(code) {
    const data = buildJoinUrl(code);
    return `${WJ_QR_API_BASE}?size=240x240&margin=10&format=png&data=${encodeURIComponent(data)}`;
  }
  function parseJoinCode(raw) {
    const s = String(raw || '').trim();
    const urlMatch = s.match(/[?&]join=([A-Za-z0-9]+)/i);
    if (urlMatch) return urlMatch[1].toUpperCase();
    const upper = s.toUpperCase();
    if (upper.startsWith('WJ-QUIZ:')) return upper.slice(8).replace(/[^A-Z0-9]/g, '');
    return upper.replace(/[^A-Z0-9]/g, '');
  }
  function calcPoints(ok, leftSec, totalSec, streak) {
    if (!ok) return 0;
    const ratio = totalSec > 0 ? Math.max(0, Math.min(1, leftSec / totalSec)) : 0.5;
    const speedBonus = Math.round(300 * ratio);
    const streakBonus = Math.min(200, Math.max(0, streak - 1) * 50);
    return 600 + speedBonus + streakBonus;
  }

  function seededShuffle(arr, seedStr) {
    let h = 2166136261;
    const s = String(seedStr || 'WJ');
    for (let i = 0; i < s.length; i++) { h ^= s.charCodeAt(i); h = Math.imul(h, 16777619); }
    const a = [...arr];
    for (let i = a.length - 1; i > 0; i--) {
      h = Math.imul(h ^ (h >>> 15), 2246822507);
      const j = Math.abs(h) % (i + 1);
      [a[i], a[j]] = [a[j], a[i]];
    }
    return a;
  }
  function getVocabByLevel(lv) {
    let base = [];
    try { if (typeof VOCAB_50 !== 'undefined' && Array.isArray(VOCAB_50)) base = VOCAB_50; } catch (_) {}
    if (!base.length) {
      base = [
        { id: 'v1', jp: '朝', rd: 'あさ', mean: 'Pagi', cat: 'N5' },
        { id: 'v2', jp: '水', rd: 'みず', mean: 'Air', cat: 'N5' },
        { id: 'v3', jp: '先生', rd: 'せんせい', mean: 'Guru', cat: 'N5' },
        { id: 'v4', jp: '友達', rd: 'ともだち', mean: 'Teman', cat: 'N5' },
        { id: 'v5', jp: '学校', rd: 'がっこう', mean: 'Sekolah', cat: 'N5' },
        { id: 'v6', jp: '仕事', rd: 'しごと', mean: 'Pekerjaan', cat: 'N5' },
        { id: 'v7', jp: '時間', rd: 'じかん', mean: 'Waktu', cat: 'N5' },
        { id: 'v8', jp: '電話', rd: 'でんわ', mean: 'Telepon', cat: 'N5' }
      ];
    }
    if (!lv || lv === 'ALL') return base;
    const filt = base.filter((v) => {
      const c = String(v.cat || v.level || '');
      if (lv === 'Dasar') return !/N[1-5]/.test(c);
      return c.includes(lv);
    });
    return filt.length >= 6 ? filt : base;
  }
  function buildQuestions(lv, count, seed) {
    const pool = getVocabByLevel(lv);
    const chosen = seededShuffle(pool, seed).slice(0, Math.min(count, pool.length));
    return chosen.map((q, idx) => {
      const dist = seededShuffle(pool.filter((x) => x.id !== q.id), seed + '_d' + idx).slice(0, 3);
      const opts = seededShuffle([q, ...dist], seed + '_o' + idx);
      return {
        prompt: `${q.jp}${q.rd && q.rd !== q.jp ? ` (${q.rd})` : ''}`,
        options: opts.map((o) => String(o.mean || '')),
        answer: opts.findIndex((o) => o.id === q.id)
      };
    });
  }

  // ==================== SHARED UI HELPERS ====================
  function head(badge, backId, backLabel, tone) {
    const cls = tone === 'teal'
      ? 'bg-teal-400/15 border-teal-300/30 text-teal-200'
      : tone === 'amber'
        ? 'bg-amber-400/15 border-amber-300/30 text-amber-200'
        : tone === 'sky'
          ? 'bg-sky-400/15 border-sky-300/30 text-sky-200'
          : 'bg-pink-400/15 border-pink-300/30 text-pink-200';
    return `<div class="flex items-center justify-between gap-2">
      <button type="button" id="${backId}" class="px-3 py-1.5 rounded-xl glass-tile text-xs font-bold text-white">${esc(backLabel || '← Kembali')}</button>
      <span class="px-2.5 py-1 rounded-full border text-[10.5px] font-extrabold ${cls}">${esc(badge)}</span>
    </div>`;
  }
  function avatar(name) {
    return `<span class="wg-av" style="background:${avColor(name)}">${esc(initials(name))}</span>`;
  }
  function renderPodium(list) {
    const first = list[0] || { name: '—', score: 0, acc: 0 };
    const second = list[1] || { name: '—', score: 0, acc: 0 };
    const third = list[2] || { name: '—', score: 0, acc: 0 };
    return `<div class="wg-podium">
      <div class="wg-pod-col wg-pod-2">
        <div class="text-[11px] font-extrabold text-slate-200 mb-1">#2</div>
        <div class="flex justify-center mb-1">${avatar(second.name)}</div>
        <div class="text-[11px] font-extrabold text-white truncate">${esc(second.name)}</div>
        <div class="text-xs font-extrabold text-sky-200 tabular-nums">${second.score || 0}</div>
      </div>
      <div class="wg-pod-col wg-pod-1">
        <div class="text-xs font-extrabold text-amber-200 mb-1">Juara 1</div>
        <div class="flex justify-center mb-1">${avatar(first.name)}</div>
        <div class="text-xs font-extrabold text-white truncate">${esc(first.name)}</div>
        <div class="text-sm font-extrabold text-amber-200 tabular-nums">${first.score || 0}</div>
      </div>
      <div class="wg-pod-col wg-pod-3">
        <div class="text-[11px] font-extrabold text-orange-200 mb-1">#3</div>
        <div class="flex justify-center mb-1">${avatar(third.name)}</div>
        <div class="text-[11px] font-extrabold text-white truncate">${esc(third.name)}</div>
        <div class="text-xs font-extrabold text-orange-200 tabular-nums">${third.score || 0}</div>
      </div>
    </div>`;
  }

  // ==================== DUEL 1v1 ====================
  function openPvpLobby(stage) {
    ensureStyles();
    stopRoom();
    let friends = [];
    try { if (typeof state === 'object' && Array.isArray(state.friends)) friends = state.friends; } catch (_) {}
    const wins = getWins();
    const newCode = String(Math.floor(1000 + Math.random() * 9000));

    stage.innerHTML = head(`${wins} Kemenangan`, 'pvp-exit-hub', '← Pilih Game', 'pink') + `
      <div class="wg-card space-y-3.5">
        <div class="space-y-1">
          <div class="inline-flex items-center gap-1.5 text-[10.5px] font-bold text-teal-300">
            <span class="w-2 h-2 rounded-full bg-teal-400"></span> Online Real-Time
          </div>
          <h3 class="text-lg font-extrabold text-white">Duel 1v1</h3>
          <p class="text-[11.5px] text-slate-300 leading-relaxed">Adu cepat kosakata 5 ronde melawan pemain lain lewat pencarian global atau kode ruang.</p>
        </div>

        <button type="button" id="pvp-auto-btn" class="w-full py-3.5 rounded-2xl bg-gradient-to-r from-pink-400 to-sky-400 text-slate-950 font-extrabold text-sm shadow-lg">
          Cari Lawan
        </button>

        <div class="rounded-2xl bg-slate-950/60 border border-white/10 p-3.5 space-y-2.5">
          <div class="text-[11px] font-extrabold text-sky-200 uppercase tracking-wide">Gabung Kode</div>
          <div class="flex gap-2">
            <input id="pvp-room-in" type="text" inputmode="numeric" maxlength="6" placeholder="Kode 4 digit" class="flex-1 min-w-0 px-3 py-2.5 rounded-xl bg-slate-900 border border-white/15 text-xs text-white font-bold tracking-widest uppercase">
            <button type="button" id="pvp-join-btn" class="px-4 py-2.5 rounded-xl bg-sky-400 text-slate-950 font-extrabold text-xs shrink-0">Gabung</button>
          </div>
          <div class="flex items-center justify-between text-[11px] text-slate-300 pt-1 border-t border-white/5">
            <span>Kode baru: <b class="text-white tracking-widest">${newCode}</b></span>
            <button type="button" id="pvp-host-btn" class="text-teal-300 font-extrabold">Buat Ruang</button>
          </div>
        </div>

        ${friends.length ? `
        <div class="rounded-2xl bg-slate-950/60 border border-white/10 p-3.5 space-y-2">
          <div class="text-[11px] font-extrabold text-slate-200 uppercase tracking-wide">Undang Teman</div>
          <div class="space-y-1.5">
            ${friends.slice(0, 5).map((f) => `
              <div class="flex items-center justify-between gap-2 px-2.5 py-2 rounded-xl bg-white/5">
                <div class="flex items-center gap-2.5 min-w-0">
                  ${avatar(f.name)}
                  <div class="min-w-0">
                    <div class="text-xs font-extrabold text-white truncate">${esc(f.name)}</div>
                    <div class="text-[10px] text-slate-400 truncate">${esc(f.id || 'Teman')}</div>
                  </div>
                </div>
                <button type="button" data-pvp-f="${esc(f.id || '')}" data-pvp-fn="${esc(f.name)}" class="px-3 py-1.5 rounded-lg bg-pink-400/20 border border-pink-300/30 text-[10.5px] font-extrabold text-pink-200 shrink-0">Undang</button>
              </div>`).join('')}
          </div>
        </div>` : `
        <div class="rounded-2xl bg-slate-950/40 border border-white/5 p-3 text-center text-[11px] text-slate-400">
          Belum ada teman. Bagikan kode <b>${newCode}</b> atau pilih <b>Cari Lawan</b>.
        </div>`}
      </div>`;

    stage.querySelector('#pvp-exit-hub').onclick = () => {
      stopRoom();
      if (typeof window.__wjBackToGameHub === 'function') window.__wjBackToGameHub();
    };
    stage.querySelector('#pvp-auto-btn').onclick = () => startGlobalQueue(stage);
    stage.querySelector('#pvp-host-btn').onclick = () => enterPvpRoom(stage, newCode);
    stage.querySelector('#pvp-join-btn').onclick = () => {
      const code = parseJoinCode(stage.querySelector('#pvp-room-in').value);
      if (code.length < 4) { toastMsg('Masukkan minimal 4 karakter kode.'); return; }
      enterPvpRoom(stage, code);
    };
    stage.querySelectorAll('[data-pvp-f]').forEach((btn) => {
      btn.onclick = () => {
        const fid = btn.getAttribute('data-pvp-f');
        const fname = btn.getAttribute('data-pvp-fn');
        if (fid && window.AndroidBridge && typeof window.AndroidBridge.fbSendChat === 'function') {
          window.AndroidBridge.fbSendChat(fid, `[Duel 1v1] Yuk tanding kosakata di Welcome Japanese. Kode ruang: ${newCode}`, myName());
          toastMsg(`Undangan terkirim ke ${fname}.`);
        } else {
          copyText(newCode, `Kode ${newCode} disalin.`);
        }
        enterPvpRoom(stage, newCode);
      };
    });
  }

  function startGlobalQueue(stage) {
    const LOBBY = 'PVP_LOBBY__GLOBAL';
    const my = myId();
    const nm = myName();
    let waited = 0;
    let matched = false;

    stage.innerHTML = head('Mencari Lawan', 'pvp-q-cancel', '← Duel 1v1', 'sky') + `
      <div class="wg-card p-6 text-center space-y-4">
        <div class="wg-spin mx-auto"></div>
        <div class="space-y-1">
          <div class="text-base font-extrabold text-white">Mencari Lawan Online</div>
          <div class="text-xs text-slate-300" id="pvp-q-stat">0 pemain di antrean • 0 dtk</div>
        </div>
        <p class="text-[11px] text-slate-400 leading-relaxed max-w-xs mx-auto">Duel otomatis dimulai begitu pemain lain ikut mencari lawan.</p>
        <button type="button" id="pvp-q-btn" class="px-6 py-2.5 rounded-xl glass-tile text-xs font-bold text-white">Batal</button>
      </div>`;

    const cancel = () => openPvpLobby(stage);
    stage.querySelector('#pvp-q-cancel').onclick = cancel;
    stage.querySelector('#pvp-q-btn').onclick = cancel;

    const queue = {};
    listenRoom(LOBBY, (events) => {
      if (matched) return;
      const now = Date.now();
      events.forEach((ev) => {
        const d = ev.data;
        if (!d) return;
        if (d.type === 'PAIR' && (d.a === my || d.b === my) && d.roomCode) {
          matched = true;
          clearT();
          enterPvpRoom(stage, d.roomCode);
          return;
        }
        if (d.type === 'JOIN' && d.id && (now - (d.ts || ev.ts || now)) < 60000) {
          queue[d.id] = { id: d.id, name: d.name || 'Pemain', ts: d.ts || ev.ts || now };
        }
      });
      if (matched) return;
      const peers = Object.values(queue).filter((p) => p.id !== my).sort((a, b) => a.ts - b.ts);
      const st = stage.querySelector('#pvp-q-stat');
      if (st) st.textContent = `${peers.length} pemain di antrean • ${waited} dtk`;
      if (peers.length > 0 && my < peers[0].id) {
        const opp = peers[0];
        const roomCode = 'G' + String(Math.abs((my + opp.id).split('').reduce((h, c) => (h * 31 + c.charCodeAt(0)) | 0, 7)) % 9000 + 1000);
        matched = true;
        sendSig(LOBBY, { type: 'PAIR', a: my, b: opp.id, roomCode, ts: Date.now() });
        setTimeout(() => enterPvpRoom(stage, roomCode), 350);
      }
    });

    sendSig(LOBBY, { type: 'JOIN', id: my, name: nm, ts: Date.now() });
    _timer = setInterval(() => {
      waited++;
      const st = stage.querySelector('#pvp-q-stat');
      if (st) st.textContent = `${Object.values(queue).filter((p) => p.id !== my).length} pemain di antrean • ${waited} dtk`;
      if (waited % 5 === 0) sendSig(LOBBY, { type: 'JOIN', id: my, name: nm, ts: Date.now() });
    }, 1000);
  }

  function enterPvpRoom(stage, roomCode) {
    const ROOM = `PVP_ROOM__${roomCode}`;
    const my = myId();
    const nm = myName();
    let players = { [my]: { id: my, name: nm, score: 0, done: false } };
    let started = false;
    let qs = [];
    let round = 0;
    let myScore = 0;
    let streak = 0;

    function renderWait() {
      const list = Object.values(players);
      const others = list.filter((p) => p.id !== my);
      stage.innerHTML = head(`Ruang ${roomCode}`, 'pvp-rm-exit', '← Duel 1v1', 'sky') + `
        <div class="wg-card p-5 text-center space-y-4">
          <div class="space-y-1">
            <div class="text-[10.5px] font-bold uppercase tracking-wider text-slate-400">Kode Ruang</div>
            <div class="text-3xl font-extrabold tracking-[0.22em] text-white">${esc(roomCode)}</div>
            <div class="inline-flex items-center gap-1.5 text-[11px] font-bold ${others.length ? 'text-teal-300' : 'text-amber-200'}">
              <span class="w-2 h-2 rounded-full ${others.length ? 'bg-teal-400' : 'bg-amber-300'}"></span>
              ${others.length ? 'Siap dimulai' : 'Menunggu lawan'}
            </div>
          </div>

          <div class="grid grid-cols-2 gap-2.5">
            ${list.slice(0, 2).map((p) => `
              <div class="rounded-2xl bg-slate-950/65 border border-white/10 p-3 flex flex-col items-center gap-1.5">
                ${avatar(p.name)}
                <div class="text-xs font-extrabold text-white truncate max-w-full">${esc(p.name)}</div>
                <div class="text-[10px] text-teal-300 font-bold">Siap</div>
              </div>`).join('')}
            ${list.length < 2 ? `
              <div class="rounded-2xl bg-slate-950/40 border border-dashed border-white/15 p-3 flex flex-col items-center justify-center gap-1.5 text-slate-400">
                <span class="w-8 h-8 rounded-full border border-dashed border-white/25 flex items-center justify-center text-xs">?</span>
                <div class="text-[11px] font-bold">Menunggu</div>
              </div>` : ''}
          </div>

          <div class="flex gap-2">
            <button type="button" id="pvp-cp" class="flex-1 py-2.5 rounded-xl glass-tile text-xs font-bold text-white">Salin Kode</button>
            ${others.length ? `<button type="button" id="pvp-go" class="flex-1 py-2.5 rounded-xl bg-teal-400 text-slate-950 text-xs font-extrabold">Mulai Duel</button>` : ''}
          </div>
        </div>`;

      stage.querySelector('#pvp-rm-exit').onclick = () => openPvpLobby(stage);
      stage.querySelector('#pvp-cp').onclick = () => copyText(roomCode, `Kode ${roomCode} disalin.`);
      const goBtn = stage.querySelector('#pvp-go');
      if (goBtn) goBtn.onclick = () => {
        const seed = `${roomCode}_${Date.now()}`;
        sendSig(ROOM, { type: 'START', seed, ts: Date.now() });
        startLiveMatch(seed);
      };
    }

    listenRoom(ROOM, (events) => {
      events.forEach((ev) => {
        const d = ev.data;
        if (!d) return;
        if (d.type === 'JOIN' && d.id) {
          players[d.id] = players[d.id] || { id: d.id, name: d.name || 'Pemain', score: 0, done: false };
          if (!started) renderWait();
        } else if (d.type === 'START' && d.seed && !started) {
          startLiveMatch(d.seed);
        } else if (d.type === 'SCORE' && d.id) {
          players[d.id] = { id: d.id, name: d.name || 'Pemain', score: Number(d.score || 0), done: !!d.done };
          const opp = Object.values(players).find((p) => p.id !== my);
          const os = stage.querySelector('#pvpl-os');
          const ob = stage.querySelector('#pvpl-ob');
          if (opp && os) os.textContent = String(opp.score || 0);
          if (opp && ob) ob.style.width = `${Math.min(100, Math.round((opp.score || 0) / 45))}%`;
        }
      });
    });

    sendSig(ROOM, { type: 'JOIN', id: my, name: nm, ts: Date.now() });
    renderWait();

    function startLiveMatch(seed) {
      started = true;
      round = 0;
      myScore = 0;
      streak = 0;
      qs = buildQuestions('ALL', 5, seed);
      let left = 10;
      let locked = false;

      function getOpp() {
        return Object.values(players).find((p) => p.id !== my) || { name: 'Lawan', score: 0, done: false };
      }

      function renderRound() {
        clearT();
        if (round >= qs.length) {
          sendSig(ROOM, { type: 'SCORE', id: my, name: nm, score: myScore, done: true, ts: Date.now() });
          renderFinal();
          return;
        }
        locked = false;
        left = 10;
        const cur = qs[round];
        const opp = getOpp();
        const letters = ['A', 'B', 'C', 'D'];
        stage.innerHTML = head(`Soal ${round + 1}/${qs.length}`, 'pvp-m-exit', '← Keluar', 'pink') + `
          <div class="wg-card space-y-3">
            <div class="grid grid-cols-2 gap-3">
              <div class="space-y-1">
                <div class="flex justify-between text-[11px] font-extrabold text-sky-200"><span class="truncate">${esc(nm)}</span><span id="pvpl-ms" class="tabular-nums">${myScore}</span></div>
                <div class="wg-prog-track"><div class="wg-prog-fill bg-sky-400" style="width:${Math.min(100, Math.round(myScore / 45))}%"></div></div>
              </div>
              <div class="space-y-1">
                <div class="flex justify-between text-[11px] font-extrabold text-pink-200"><span class="truncate">${esc(opp.name)}</span><span id="pvpl-os" class="tabular-nums">${opp.score || 0}</span></div>
                <div class="wg-prog-track"><div id="pvpl-ob" class="wg-prog-fill bg-pink-400" style="width:${Math.min(100, Math.round((opp.score || 0) / 45))}%"></div></div>
              </div>
            </div>

            <div class="wg-prog-track"><div id="pvpl-tbar" class="wg-prog-fill bg-amber-300" style="width:100%"></div></div>
            <div class="flex items-center justify-between text-[11px] font-extrabold">
              <span class="text-teal-300">${streak > 1 ? `Streak ×${streak}` : 'Duel Langsung'}</span>
              <span class="text-amber-200 tabular-nums"><span id="pvpl-tm">${left}</span> dtk</span>
            </div>

            <div class="rounded-2xl bg-slate-950/80 border border-white/10 py-6 px-3 text-center jp-text text-2xl font-extrabold text-white">${esc(cur.prompt)}</div>
            <div id="pvpl-opts" class="grid grid-cols-1 gap-2"></div>
            <div id="pvpl-fb" class="hidden rounded-xl p-2.5 text-center text-xs font-extrabold"></div>
          </div>`;

        stage.querySelector('#pvp-m-exit').onclick = () => openPvpLobby(stage);
        const box = stage.querySelector('#pvpl-opts');
        cur.options.forEach((opt, i) => {
          const b = document.createElement('button');
          b.type = 'button';
          b.className = `wg-opt wg-opt-${i % 4}`;
          b.innerHTML = `<span class="wg-let">${letters[i]}</span><span>${esc(opt)}</span>`;
          b.onclick = () => answer(i === cur.answer, b, i);
          box.appendChild(b);
        });
        _timer = setInterval(() => {
          left--;
          const tEl = stage.querySelector('#pvpl-tm');
          const tb = stage.querySelector('#pvpl-tbar');
          if (tEl) tEl.textContent = String(Math.max(0, left));
          if (tb) tb.style.width = `${Math.max(0, left * 10)}%`;
          if (left <= 0 && !locked) answer(false, null, -1);
        }, 1000);
      }

      function answer(ok, btn, pickedIdx) {
        if (locked) return;
        locked = true;
        clearT();
        const cur = qs[round];
        const buttons = [...stage.querySelectorAll('#pvpl-opts .wg-opt')];
        buttons.forEach((el, idx) => {
          el.disabled = true;
          if (idx === cur.answer) el.classList.add('is-good');
          else if (idx === pickedIdx) el.classList.add('is-bad');
          else el.classList.add('is-dim');
        });
        let gain = 0;
        if (ok) {
          streak++;
          gain = calcPoints(true, left, 10, streak);
          myScore += gain;
        } else {
          streak = 0;
        }
        const fb = stage.querySelector('#pvpl-fb');
        if (fb) {
          fb.className = `rounded-xl p-2.5 text-center text-xs font-extrabold ${ok ? 'bg-emerald-500/20 text-emerald-200 border border-emerald-400/30' : 'bg-rose-500/20 text-rose-200 border border-rose-400/30'}`;
          fb.textContent = ok ? `Benar • +${gain} poin${streak > 1 ? ` (Streak ×${streak})` : ''}` : `Kurang tepat • Jawaban: ${cur.options[cur.answer]}`;
        }
        sendSig(ROOM, { type: 'SCORE', id: my, name: nm, score: myScore, done: false, ts: Date.now() });
        setTimeout(() => { round++; renderRound(); }, 850);
      }

      function renderFinal() {
        const opp = getOpp();
        const win = myScore > (opp.score || 0);
        const draw = myScore === (opp.score || 0);
        if (win) { addWin(); rewardXP(30, 'Menang Duel 1v1'); }
        else if (draw) { rewardXP(15, 'Seri Duel 1v1'); }
        else { rewardXP(10, 'Selesai Duel 1v1'); }

        const ranked = [
          { name: nm, score: myScore },
          { name: opp.name, score: opp.score || 0 }
        ].sort((a, b) => b.score - a.score);

        stage.innerHTML = head('Hasil Duel', 'pvp-f-exit', '← Duel 1v1', win ? 'teal' : draw ? 'amber' : 'pink') + `
          <div class="wg-card p-5 text-center space-y-4">
            <div class="space-y-1">
              <div class="text-xs font-extrabold uppercase tracking-wider ${win ? 'text-teal-300' : draw ? 'text-amber-200' : 'text-pink-300'}">${win ? 'Kamu Menang' : draw ? 'Skor Seri' : 'Duel Selesai'}</div>
              <div class="text-xl font-extrabold text-white">${ranked[0].name} di Posisi #1</div>
            </div>
            <div class="grid grid-cols-2 gap-3">
              <div class="rounded-2xl bg-sky-400/12 border border-sky-300/25 p-3.5 space-y-1">
                <div class="text-[11px] font-bold text-sky-200 truncate">${esc(nm)}</div>
                <div class="text-2xl font-extrabold text-white tabular-nums">${myScore}</div>
              </div>
              <div class="rounded-2xl bg-pink-400/12 border border-pink-300/25 p-3.5 space-y-1">
                <div class="text-[11px] font-bold text-pink-200 truncate">${esc(opp.name)}</div>
                <div class="text-2xl font-extrabold text-white tabular-nums">${opp.score || 0}</div>
              </div>
            </div>
            <div class="text-[11px] text-slate-300">${opp.done ? 'Semua peserta sudah selesai.' : 'Menunggu lawan menyelesaikan soal.'}</div>
            <button type="button" id="pvp-back-lobby" class="w-full py-3 rounded-2xl bg-sky-400 text-slate-950 font-extrabold text-xs">Main Lagi</button>
          </div>`;
        stage.querySelector('#pvp-f-exit').onclick = () => openPvpLobby(stage);
        stage.querySelector('#pvp-back-lobby').onclick = () => openPvpLobby(stage);
      }

      renderRound();
    }
  }

  // ==================== KELAS KUIS (WAYGROUND-STYLE) ====================
  function openQuizRoomHome(stage) {
    ensureStyles();
    stopRoom();
    stage.innerHTML = head('Kelas Kuis', 'qr-exit-hub', '← Pilih Game', 'teal') + `
      <div class="wg-card space-y-3.5">
        <div class="space-y-1">
          <div class="inline-flex items-center gap-1.5 text-[10.5px] font-bold text-teal-300">
            <span class="w-2 h-2 rounded-full bg-teal-400"></span> Kuis Langsung
          </div>
          <h3 class="text-lg font-extrabold text-white">Kelas Kuis</h3>
          <p class="text-[11.5px] text-slate-300 leading-relaxed">Buat sesi kuis kelas dengan papan peringkat langsung, akurasi peserta, bonus streak, dan tautan QR.</p>
        </div>

        <button type="button" id="qr-btn-host" class="w-full py-3.5 rounded-2xl bg-gradient-to-r from-teal-400 to-sky-400 text-slate-950 font-extrabold text-sm shadow-lg">
          Buat Sesi Baru
        </button>

        <div class="rounded-2xl bg-slate-950/60 border border-white/10 p-3.5 space-y-2.5">
          <div class="text-xs font-extrabold text-white">Gabung Sesi</div>
          <div class="flex gap-2">
            <input id="qr-join-in" type="text" placeholder="Kode sesi atau tautan QR" class="flex-1 min-w-0 px-3 py-2.5 rounded-xl bg-slate-900 border border-white/15 text-xs text-white font-bold uppercase tracking-wider">
            <button type="button" id="qr-btn-join" class="px-4 py-2.5 rounded-xl bg-teal-400 text-slate-950 font-extrabold text-xs shrink-0">Gabung</button>
          </div>
          <p class="text-[10.5px] text-slate-400 leading-relaxed">Masukkan 6 digit kode dari layar host atau tempel tautan hasil pindai QR.</p>
        </div>
      </div>`;

    stage.querySelector('#qr-exit-hub').onclick = () => {
      stopRoom();
      if (typeof window.__wjBackToGameHub === 'function') window.__wjBackToGameHub();
    };
    stage.querySelector('#qr-btn-host').onclick = () => openHostSetup(stage);
    stage.querySelector('#qr-btn-join').onclick = () => {
      const code = parseJoinCode(stage.querySelector('#qr-join-in').value);
      if (code.length < 4) { toastMsg('Kode sesi tidak valid.'); return; }
      openStudentRoom(stage, code);
    };
  }

  function openHostSetup(stage) {
    let lv = 'N5', count = 10, secPerQ = 15, pace = 'MANDIRI';
    function render() {
      stage.innerHTML = head('Atur Sesi', 'qr-hs-back', '← Kelas Kuis', 'sky') + `
        <div class="wg-card space-y-4">
          <div>
            <div class="text-base font-extrabold text-white">Pengaturan Sesi</div>
            <div class="text-[11px] text-slate-400 mt-0.5">Soal dipilih acak sesuai level dan masih bisa kamu ubah sebelum dimulai.</div>
          </div>

          <div class="space-y-2">
            <div class="text-[11px] font-extrabold text-slate-200 uppercase tracking-wide">Mode Tempo</div>
            <div class="grid grid-cols-2 gap-2">
              <button type="button" data-qrpace="MANDIRI" class="p-2.5 rounded-xl text-left border ${pace === 'MANDIRI' ? 'bg-teal-400/20 border-teal-300/50 text-white' : 'glass-tile text-slate-300'}">
                <div class="text-xs font-extrabold">Mandiri</div>
                <div class="text-[10px] opacity-80">Tempo tiap peserta</div>
              </button>
              <button type="button" data-qrpace="HOST" class="p-2.5 rounded-xl text-left border ${pace === 'HOST' ? 'bg-sky-400/20 border-sky-300/50 text-white' : 'glass-tile text-slate-300'}">
                <div class="text-xs font-extrabold">Dipimpin Host</div>
                <div class="text-[10px] opacity-80">Serentak bersama</div>
              </button>
            </div>
          </div>

          <div class="space-y-2">
            <div class="text-[11px] font-extrabold text-slate-200 uppercase tracking-wide">Level</div>
            <div class="flex flex-wrap gap-1.5">
              ${['ALL', 'Dasar', 'N5', 'N4', 'N3', 'N2', 'N1'].map((x) => `<button type="button" data-qrlv="${x}" class="px-3 py-1.5 rounded-xl text-[11px] font-extrabold ${lv === x ? 'bg-teal-400 text-slate-950' : 'glass-tile text-slate-200'}">${x === 'ALL' ? 'Semua' : x}</button>`).join('')}
            </div>
          </div>

          <div class="space-y-2">
            <div class="text-[11px] font-extrabold text-slate-200 uppercase tracking-wide">Jumlah Soal</div>
            <div class="grid grid-cols-4 gap-1.5">
              ${[5, 10, 15, 20].map((n) => `<button type="button" data-qrcnt="${n}" class="py-2 rounded-xl text-[11px] font-extrabold ${count === n ? 'bg-sky-400 text-slate-950' : 'glass-tile text-slate-200'}">${n}</button>`).join('')}
            </div>
          </div>

          <div class="space-y-2">
            <div class="text-[11px] font-extrabold text-slate-200 uppercase tracking-wide">Waktu / Soal</div>
            <div class="grid grid-cols-4 gap-1.5">
              ${[10, 15, 20, 30].map((t) => `<button type="button" data-qrtm="${t}" class="py-2 rounded-xl text-[11px] font-extrabold ${secPerQ === t ? 'bg-amber-400 text-slate-950' : 'glass-tile text-slate-200'}">${t} dtk</button>`).join('')}
            </div>
          </div>

          <button type="button" id="qr-create-now" class="w-full py-3.5 rounded-2xl bg-gradient-to-r from-teal-400 to-sky-400 text-slate-950 font-extrabold text-sm shadow-lg">Buka Lobi Sesi</button>
        </div>`;

      stage.querySelector('#qr-hs-back').onclick = () => openQuizRoomHome(stage);
      stage.querySelectorAll('[data-qrpace]').forEach((b) => b.onclick = () => { pace = b.getAttribute('data-qrpace'); render(); });
      stage.querySelectorAll('[data-qrlv]').forEach((b) => b.onclick = () => { lv = b.getAttribute('data-qrlv'); render(); });
      stage.querySelectorAll('[data-qrcnt]').forEach((b) => b.onclick = () => { count = Number(b.getAttribute('data-qrcnt')); render(); });
      stage.querySelectorAll('[data-qrtm]').forEach((b) => b.onclick = () => { secPerQ = Number(b.getAttribute('data-qrtm')); render(); });
      stage.querySelector('#qr-create-now').onclick = () => {
        const code = String(Math.floor(100000 + Math.random() * 900000));
        const qs = buildQuestions(lv, count, `${code}_${Date.now()}`);
        openHostLobby(stage, code, lv, secPerQ, pace, qs);
      };
    }
    render();
  }

  function openHostLobby(stage, code, lv, secPerQ, pace, qs) {
    const ROOM = `QUIZ_ROOM__${code}`;
    const joinUrl = buildJoinUrl(code);
    const qrImgUrl = buildOnlineQrUrl(code);
    let status = 'LOBBY';
    let hostTab = 'RANK';
    const players = {};
    let editingIdx = -1;

    listenRoom(ROOM, (events) => {
      events.forEach((ev) => {
        const d = ev.data;
        if (!d) return;
        if (d.type === 'JOIN' && d.id) {
          players[d.id] = players[d.id] || { id: d.id, name: d.name || 'Peserta', score: 0, correct: 0, answered: 0, streak: 0, hist: [], done: false };
        } else if (d.type === 'SCORE' && d.id) {
          players[d.id] = {
            id: d.id,
            name: d.name || 'Peserta',
            score: Number(d.score || 0),
            correct: Number(d.correct || 0),
            answered: Number(d.answered || 0),
            streak: Number(d.streak || 0),
            hist: Array.isArray(d.hist) ? d.hist : [],
            done: !!d.done
          };
        }
      });
      if (editingIdx < 0) render();
    });

    function render() {
      const list = Object.values(players).sort((a, b) => b.score - a.score);
      const totalAns = list.reduce((s, p) => s + (p.answered || 0), 0);
      const totalOk = list.reduce((s, p) => s + (p.correct || 0), 0);
      const classAcc = totalAns > 0 ? Math.round((totalOk / totalAns) * 100) : 0;

      if (editingIdx >= 0 && qs[editingIdx]) {
        const q = qs[editingIdx];
        const letters = ['A', 'B', 'C', 'D'];
        stage.innerHTML = head(`Edit Soal ${editingIdx + 1}/${qs.length}`, 'qr-ed-cancel', '← Lobi', 'amber') + `
          <div class="wg-card space-y-3">
            <div class="space-y-1">
              <label class="text-[11px] font-extrabold text-slate-200 uppercase tracking-wide block">Pertanyaan</label>
              <input id="qre-prompt" type="text" value="${esc(q.prompt)}" class="w-full px-3 py-2.5 rounded-xl bg-slate-900 border border-white/15 text-xs text-white font-bold">
            </div>
            <div class="space-y-2">
              <div class="text-[11px] font-extrabold text-slate-200 uppercase tracking-wide">Pilihan Jawaban</div>
              ${q.options.map((op, i) => `
                <div class="flex items-center gap-2">
                  <input type="radio" name="qre-ans" value="${i}" ${i === q.answer ? 'checked' : ''} class="accent-teal-400">
                  <span class="text-[11px] font-extrabold text-slate-400 w-4">${letters[i]}.</span>
                  <input data-qre-opt="${i}" type="text" value="${esc(op)}" class="flex-1 min-w-0 px-3 py-2 rounded-xl bg-slate-900 border border-white/15 text-xs text-white">
                </div>`).join('')}
            </div>
            <div class="flex gap-2 pt-1">
              <button type="button" id="qre-save" class="flex-1 py-2.5 rounded-xl bg-teal-400 text-slate-950 font-extrabold text-xs">Simpan</button>
              <button type="button" id="qre-back" class="flex-1 py-2.5 rounded-xl glass-tile text-white font-bold text-xs">Batal</button>
            </div>
          </div>`;
        stage.querySelector('#qr-ed-cancel').onclick = () => { editingIdx = -1; render(); };
        stage.querySelector('#qre-back').onclick = () => { editingIdx = -1; render(); };
        stage.querySelector('#qre-save').onclick = () => {
          const np = stage.querySelector('#qre-prompt').value.trim();
          const opts = [...stage.querySelectorAll('[data-qre-opt]')].map((el) => el.value.trim());
          const ansEl = stage.querySelector('input[name="qre-ans"]:checked');
          if (np && opts.every(Boolean)) {
            qs[editingIdx] = { prompt: np, options: opts, answer: ansEl ? Number(ansEl.value) : 0 };
            toastMsg('Soal diperbarui.');
          }
          editingIdx = -1;
          render();
        };
        return;
      }

      if (status === 'STOPPED') {
        stage.innerHTML = head('Hasil Kelas', 'qr-h-exit', '← Kelas Kuis', 'teal') + `
          <div class="wg-card space-y-4">
            <div class="text-center space-y-1">
              <div class="text-xs font-extrabold uppercase tracking-wider text-teal-300">Sesi Selesai</div>
              <div class="text-lg font-extrabold text-white">Podium &amp; Rekap Nilai</div>
              <div class="text-[11px] text-slate-300">${list.length} peserta • Akurasi kelas <b>${classAcc}%</b></div>
            </div>
            ${list.length ? renderPodium(list) : '<div class="text-center text-xs text-slate-400 py-4">Belum ada skor tercatat.</div>'}
            ${list.length ? `
            <div class="rounded-2xl bg-slate-950/60 border border-white/10 p-3 space-y-1.5">
              ${list.map((p, i) => {
                const acc = p.answered ? Math.round((p.correct / p.answered) * 100) : 0;
                return `<div class="flex items-center justify-between text-xs py-1 border-b border-white/5 last:border-0">
                  <div class="flex items-center gap-2 min-w-0">
                    <span class="text-[11px] font-extrabold text-slate-400 w-5">#${i + 1}</span>
                    ${avatar(p.name)}
                    <span class="font-bold text-white truncate">${esc(p.name)}</span>
                  </div>
                  <div class="text-right shrink-0">
                    <div class="text-amber-300 font-extrabold tabular-nums">${p.score}</div>
                    <div class="text-[9.5px] text-teal-300 font-bold">${acc}% benar</div>
                  </div>
                </div>`;
              }).join('')}
            </div>` : ''}
            <button type="button" id="qr-new" class="w-full py-3 rounded-2xl bg-sky-400 text-slate-950 font-extrabold text-xs">Buat Sesi Baru</button>
          </div>`;
        stage.querySelector('#qr-h-exit').onclick = () => openQuizRoomHome(stage);
        stage.querySelector('#qr-new').onclick = () => openHostSetup(stage);
        return;
      }

      if (status === 'LIVE') {
        stage.innerHTML = head('Live Dashboard', 'qr-h-exit', '← Keluar', 'teal') + `
          <div class="wg-card space-y-3.5">
            <div class="flex items-center justify-between gap-2">
              <div>
                <div class="text-[10.5px] text-slate-400 font-bold">Kode Sesi</div>
                <div class="text-xl font-extrabold tracking-widest text-white tabular-nums">${esc(code)}</div>
              </div>
              <button type="button" id="qr-stop" class="px-3.5 py-2 rounded-xl bg-rose-500 text-white text-xs font-extrabold">Akhiri Sesi</button>
            </div>

            <div class="grid grid-cols-2 gap-2">
              <div class="rounded-xl bg-slate-950/60 border border-white/10 p-2.5">
                <div class="text-[10px] text-slate-400 font-bold">Akurasi Kelas</div>
                <div class="text-lg font-extrabold text-teal-300 tabular-nums">${classAcc}%</div>
                <div class="wg-prog-track mt-1"><div class="wg-prog-fill bg-emerald-400" style="width:${classAcc}%"></div></div>
              </div>
              <div class="rounded-xl bg-slate-950/60 border border-white/10 p-2.5">
                <div class="text-[10px] text-slate-400 font-bold">Peserta Aktif</div>
                <div class="text-lg font-extrabold text-sky-300 tabular-nums">${list.length}</div>
                <div class="text-[10px] text-slate-400 mt-0.5">${pace === 'HOST' ? 'Dipimpin Host' : 'Mandiri'} • ${qs.length} soal</div>
              </div>
            </div>

            <div class="flex p-1 rounded-xl bg-slate-950/70 border border-white/10">
              <button type="button" id="qr-tab-rank" class="wg-tab ${hostTab === 'RANK' ? 'active' : ''}">Peringkat</button>
              <button type="button" id="qr-tab-prog" class="wg-tab ${hostTab === 'PROG' ? 'active' : ''}">Progres Soal</button>
            </div>

            <div class="rounded-2xl bg-slate-950/60 border border-white/10 p-3 space-y-2">
              ${!list.length ? `<div class="text-xs text-slate-400 text-center py-3">Belum ada peserta masuk.</div>` : hostTab === 'RANK' ? list.map((p, i) => {
                const acc = p.answered ? Math.round((p.correct / p.answered) * 100) : 0;
                return `<div class="flex items-center justify-between gap-2 py-1.5 border-b border-white/5 last:border-0">
                  <div class="flex items-center gap-2 min-w-0">
                    <span class="text-xs font-extrabold ${i === 0 ? 'text-amber-300' : 'text-slate-400'} w-5">#${i + 1}</span>
                    ${avatar(p.name)}
                    <div class="min-w-0">
                      <div class="text-xs font-extrabold text-white truncate">${esc(p.name)} ${p.done ? '<span class="text-[9.5px] text-teal-300">• Selesai</span>' : ''}</div>
                      <div class="text-[10px] text-slate-400">Akurasi ${acc}%${p.streak > 1 ? ` • Streak ×${p.streak}` : ''}</div>
                    </div>
                  </div>
                  <div class="text-sm font-extrabold text-amber-300 tabular-nums">${p.score}</div>
                </div>`;
              }).join('') : list.map((p) => `
                <div class="py-1.5 border-b border-white/5 last:border-0 space-y-1">
                  <div class="flex justify-between text-[11px] font-bold">
                    <span class="text-white truncate">${esc(p.name)}</span>
                    <span class="text-slate-400">${p.answered || 0}/${qs.length}</span>
                  </div>
                  <div class="flex flex-wrap gap-1">
                    ${Array.from({ length: qs.length }, (_, qi) => {
                      const st = p.hist && p.hist[qi];
                      return `<span class="wg-qdot ${st === 1 ? 'ok' : st === 0 ? 'bad' : ''}"></span>`;
                    }).join('')}
                  </div>
                </div>`).join('')}
            </div>
          </div>`;
        stage.querySelector('#qr-h-exit').onclick = () => openQuizRoomHome(stage);
        stage.querySelector('#qr-tab-rank').onclick = () => { hostTab = 'RANK'; render(); };
        stage.querySelector('#qr-tab-prog').onclick = () => { hostTab = 'PROG'; render(); };
        stage.querySelector('#qr-stop').onclick = () => {
          status = 'STOPPED';
          sendSig(ROOM, { type: 'STOP', ts: Date.now() });
          toastMsg('Sesi diakhiri.');
          render();
        };
        return;
      }

      // LOBBY
      stage.innerHTML = head('Lobi Sesi', 'qr-h-exit', '← Kelas Kuis', 'amber') + `
        <div class="wg-card space-y-3.5">
          <div class="text-center space-y-2">
            <img src="${qrImgUrl}" alt="QR Kode Sesi ${esc(code)}" width="152" height="152" style="background:#fff;border-radius:16px;padding:4px;margin:0 auto;display:block;box-shadow:0 8px 24px rgba(0,0,0,.35)">
            <div class="text-[11px] font-bold text-slate-300">Pindai QR atau buka tautan dengan kode:</div>
            <div class="text-3xl font-extrabold tracking-[0.2em] text-white tabular-nums">${esc(code)}</div>
            <div class="flex justify-center flex-wrap gap-1.5 text-[10.5px]">
              <button type="button" id="qr-cp-id" class="px-3 py-1 rounded-full bg-sky-400/20 border border-sky-300/30 text-sky-200 font-bold">Salin Kode</button>
              <button type="button" id="qr-cp-url" class="px-3 py-1 rounded-full bg-teal-400/20 border border-teal-300/30 text-teal-200 font-bold">Salin Tautan</button>
            </div>
            <div class="text-[10px] text-slate-400">${esc(lv === 'ALL' ? 'Semua Level' : `Level ${lv}`)} • ${qs.length} soal • ${secPerQ} dtk • ${pace === 'HOST' ? 'Dipimpin Host' : 'Mandiri'}</div>
          </div>

          <button type="button" id="qr-start" class="w-full py-3 rounded-2xl bg-teal-400 text-slate-950 font-extrabold text-sm">Mulai (${list.length} Peserta)</button>

          <div class="rounded-2xl bg-slate-950/60 border border-white/10 p-3 space-y-2">
            <div class="text-[11px] font-extrabold text-sky-200 uppercase tracking-wide">Peserta (${list.length})</div>
            ${list.length ? `<div class="flex flex-wrap gap-2">${list.map((p) => `<div class="inline-flex items-center gap-1.5 px-2.5 py-1.5 rounded-xl bg-white/5 text-xs font-bold text-white">${avatar(p.name)}<span>${esc(p.name)}</span></div>`).join('')}</div>` : `<div class="text-[11px] text-slate-400">Menunggu peserta bergabung.</div>`}
          </div>

          <div class="rounded-2xl bg-slate-950/60 border border-white/10 p-3 space-y-2">
            <div class="flex items-center justify-between">
              <span class="text-[11px] font-extrabold text-white uppercase tracking-wide">Bank Soal (${qs.length})</span>
              <button type="button" id="qr-reshuf" class="text-[10.5px] font-bold text-amber-300">Acak Ulang</button>
            </div>
            <div class="space-y-1.5 max-h-44 overflow-y-auto">
              ${qs.map((q, i) => `
                <div class="flex items-center justify-between gap-2 text-[11px] bg-white/5 rounded-xl px-2.5 py-2">
                  <span class="truncate text-slate-200"><b class="text-slate-400 mr-1">${i + 1}.</b>${esc(q.prompt)}</span>
                  <button type="button" data-qredit="${i}" class="shrink-0 text-sky-300 font-bold">Edit</button>
                </div>`).join('')}
            </div>
          </div>
        </div>`;

      stage.querySelector('#qr-h-exit').onclick = () => openQuizRoomHome(stage);
      stage.querySelector('#qr-cp-id').onclick = () => copyText(code, `Kode ${code} disalin.`);
      stage.querySelector('#qr-cp-url').onclick = () => copyText(joinUrl, 'Tautan sesi disalin.');
      stage.querySelector('#qr-start').onclick = () => {
        status = 'LIVE';
        sendSig(ROOM, { type: 'START', timer: secPerQ, pace, questions: qs, ts: Date.now() });
        toastMsg('Sesi dimulai.');
        render();
      };
      stage.querySelector('#qr-reshuf').onclick = () => {
        const fresh = buildQuestions(lv, qs.length, `${code}_${Date.now()}`);
        qs.splice(0, qs.length, ...fresh);
        toastMsg('Soal diacak ulang.');
        render();
      };
      stage.querySelectorAll('[data-qredit]').forEach((b) => {
        b.onclick = () => { editingIdx = Number(b.getAttribute('data-qredit')); render(); };
      });
    }
    render();
  }

  function openStudentRoom(stage, code) {
    ensureStyles();
    const ROOM = `QUIZ_ROOM__${code}`;
    const my = myId();
    const nm = myName();
    let qs = [];
    let secPerQ = 15;
    let idx = 0;
    let score = 0;
    let correct = 0;
    let streak = 0;
    let maxStreak = 0;
    let hist = [];
    let active = false;
    let locked = false;

    listenRoom(ROOM, (events) => {
      events.forEach((ev) => {
        const d = ev.data;
        if (!d) return;
        if (d.type === 'START' && Array.isArray(d.questions) && !active) {
          qs = d.questions;
          secPerQ = Number(d.timer || 15);
          idx = 0; score = 0; correct = 0; streak = 0; maxStreak = 0; hist = [];
          active = true;
          renderPlay();
        } else if (d.type === 'STOP' && active) {
          active = false;
          clearT();
          renderStopped('Sesi diakhiri oleh host.');
        }
      });
    });

    sendSig(ROOM, { type: 'JOIN', id: my, name: nm, ts: Date.now() });
    stage.innerHTML = head(`Ruang ${code}`, 'qr-s-exit', '← Kelas Kuis', 'amber') + `
      <div class="wg-card p-6 text-center space-y-4">
        <div class="wg-spin mx-auto"></div>
        <div class="flex justify-center">${avatar(nm)}</div>
        <div class="space-y-1">
          <div class="text-base font-extrabold text-white">Kamu Sudah Masuk!</div>
          <div class="text-xs text-slate-300">Menunggu host memulai sesi <b>${esc(code)}</b>.</div>
        </div>
      </div>`;
    stage.querySelector('#qr-s-exit').onclick = () => openQuizRoomHome(stage);

    function renderPlay() {
      clearT();
      if (idx >= qs.length) {
        active = false;
        sendSig(ROOM, { type: 'SCORE', id: my, name: nm, score, correct, answered: qs.length, streak, hist, done: true, ts: Date.now() });
        rewardXP(Math.max(10, Math.round(score / 80)), 'Selesai Kelas Kuis');
        renderStopped('Semua soal selesai dikerjakan.');
        return;
      }
      locked = false;
      let left = secPerQ;
      const cur = qs[idx];
      const letters = ['A', 'B', 'C', 'D'];
      stage.innerHTML = head(`${idx + 1} / ${qs.length}`, 'qr-sp-exit', '← Keluar', 'teal') + `
        <div class="wg-card space-y-3">
          <div class="wg-prog-track"><div id="qrs-tbar" class="wg-prog-fill bg-amber-300" style="width:100%"></div></div>
          <div class="flex justify-between items-center text-[11.5px] font-extrabold">
            <span class="text-amber-300 tabular-nums">${score} poin</span>
            <span class="text-teal-300">${streak > 1 ? `Streak ×${streak}` : ''}</span>
            <span class="text-slate-200 tabular-nums"><span id="qrs-tm">${left}</span> dtk</span>
          </div>
          <div class="rounded-2xl bg-slate-950/80 border border-white/10 py-6 px-3 text-center jp-text text-2xl font-extrabold text-white">${esc(cur.prompt)}</div>
          <div id="qrs-opts" class="grid grid-cols-1 gap-2"></div>
          <div id="qrs-fb" class="hidden rounded-xl p-2.5 text-center text-xs font-extrabold"></div>
        </div>`;
      stage.querySelector('#qr-sp-exit').onclick = () => openQuizRoomHome(stage);
      const box = stage.querySelector('#qrs-opts');
      cur.options.forEach((op, i) => {
        const b = document.createElement('button');
        b.type = 'button';
        b.className = `wg-opt wg-opt-${i % 4}`;
        b.innerHTML = `<span class="wg-let">${letters[i]}</span><span>${esc(op)}</span>`;
        b.onclick = () => ans(i === cur.answer, i);
        box.appendChild(b);
      });
      _timer = setInterval(() => {
        left--;
        const t = stage.querySelector('#qrs-tm');
        const tb = stage.querySelector('#qrs-tbar');
        if (t) t.textContent = String(Math.max(0, left));
        if (tb) tb.style.width = `${Math.max(0, (left / secPerQ) * 100)}%`;
        if (left <= 0 && !locked) ans(false, -1);
      }, 1000);
    }

    function ans(ok, pickedIdx) {
      if (locked) return;
      locked = true;
      clearT();
      const cur = qs[idx];
      const buttons = [...stage.querySelectorAll('#qrs-opts .wg-opt')];
      buttons.forEach((el, i) => {
        el.disabled = true;
        if (i === cur.answer) el.classList.add('is-good');
        else if (i === pickedIdx) el.classList.add('is-bad');
        else el.classList.add('is-dim');
      });
      let gain = 0;
      if (ok) {
        correct++;
        streak++;
        if (streak > maxStreak) maxStreak = streak;
        gain = calcPoints(true, secPerQ * 0.7, secPerQ, streak);
        score += gain;
        hist.push(1);
      } else {
        streak = 0;
        hist.push(0);
      }
      const fb = stage.querySelector('#qrs-fb');
      if (fb) {
        fb.className = `rounded-xl p-2.5 text-center text-xs font-extrabold ${ok ? 'bg-emerald-500/20 text-emerald-200 border border-emerald-400/30' : 'bg-rose-500/20 text-rose-200 border border-rose-400/30'}`;
        fb.textContent = ok ? `Benar • +${gain} poin${streak > 1 ? ` (Streak ×${streak})` : ''}` : `Belum tepat • Jawaban: ${cur.options[cur.answer]}`;
      }
      sendSig(ROOM, { type: 'SCORE', id: my, name: nm, score, correct, answered: idx + 1, streak, hist, done: false, ts: Date.now() });
      setTimeout(() => { idx++; renderPlay(); }, 850);
    }

    function renderStopped(msg) {
      const acc = qs.length ? Math.round((correct / qs.length) * 100) : 0;
      stage.innerHTML = head('Hasil Kamu', 'qr-st-exit', '← Kelas Kuis', 'teal') + `
        <div class="wg-card p-5 text-center space-y-4">
          <div class="space-y-1">
            <div class="text-xs font-extrabold uppercase tracking-wider text-teal-300">Selesai</div>
            <div class="text-sm text-slate-300">${esc(msg)}</div>
          </div>
          <div class="rounded-2xl bg-slate-950/65 border border-white/10 p-4">
            <div class="text-[10.5px] font-bold text-slate-400 uppercase tracking-wide">Skor Total</div>
            <div class="text-4xl font-extrabold text-amber-300 tabular-nums mt-1">${score}</div>
          </div>
          <div class="grid grid-cols-3 gap-2 text-center">
            <div class="rounded-xl bg-white/5 p-2.5"><div class="text-[10px] text-slate-400">Akurasi</div><div class="text-sm font-extrabold text-teal-300">${acc}%</div></div>
            <div class="rounded-xl bg-white/5 p-2.5"><div class="text-[10px] text-slate-400">Benar</div><div class="text-sm font-extrabold text-white">${correct}/${qs.length}</div></div>
            <div class="rounded-xl bg-white/5 p-2.5"><div class="text-[10px] text-slate-400">Streak</div><div class="text-sm font-extrabold text-amber-200">×${maxStreak}</div></div>
          </div>
          <button type="button" id="qr-home-btn" class="w-full py-3 rounded-2xl bg-teal-400 text-slate-950 font-extrabold text-xs">Selesai</button>
        </div>`;
      stage.querySelector('#qr-st-exit').onclick = () => openQuizRoomHome(stage);
      stage.querySelector('#qr-home-btn').onclick = () => openQuizRoomHome(stage);
    }
  }

  // Auto-open join code when launched via GitHub Pages QR link (?join=XXXXXX)
  try {
    const qJoin = new URLSearchParams(window.location.search).get('join');
    if (qJoin) {
      window.__wjPendingJoinCode = String(qJoin).toUpperCase().replace(/[^A-Z0-9]/g, '');
    }
  } catch (_) {}

  window.openWjPvp = openPvpLobby;
  window.openWjQuizRoom = openQuizRoomHome;
  window.WJ_JOIN_BASE_URL = WJ_JOIN_BASE_URL;
})();
