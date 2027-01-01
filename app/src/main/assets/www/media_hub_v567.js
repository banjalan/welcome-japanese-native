/* Welcome Japanese v5.67.0 — Pojok Hiburan (Anime • J-Drama • Komik Jepang)
 * Legal, zero-API-key AniList GraphQL catalog + embedded YouTube player
 * + built-in offline interactive 4-koma Japanese comic reader + Watchlist.
 */
(function () {
  const SAVED_KEY = 'wj_media_saved_v567';
  const ANILIST_URL = 'https://graphql.anilist.co';

  const CURATED_VIDEOS = [
    {
      id: 'cur_anim_1', type: 'ANIME', level: 'N5–N4',
      title: 'Shirokuma Cafe', titleJp: 'しろくまカフェ',
      desc: 'Anime santai percakapan sehari-hari yang jernih dan cocok untuk pemula.',
      ytId: 'S6v_bH2j4pM',
      officialUrl: 'https://www.crunchyroll.com/search?q=Polar+Bear+Cafe',
      platform: 'Crunchyroll',
      tags: ['Slice of Life', 'Pemula']
    },
    {
      id: 'cur_anim_2', type: 'ANIME', level: 'N4–N3',
      title: 'Yuru Camp', titleJp: 'ゆるキャン△',
      desc: 'Petualangan berkemah di kaki Gunung Fuji dengan kosakata alam & perjalanan.',
      ytId: '3J54tL0iT6o',
      officialUrl: 'https://www.crunchyroll.com/search?q=Laid-Back+Camp',
      platform: 'Crunchyroll',
      tags: ['Alam', 'Santai']
    },
    {
      id: 'cur_anim_3', type: 'ANIME', level: 'N3–N2',
      title: 'Sora yori mo Tooi Basho', titleJp: '宇宙よりも遠い場所',
      desc: 'Perjalanan empat sahabat ke Antarktika penuh dialog alami dan semangat.',
      ytId: '2T66oS5tJ9s',
      officialUrl: 'https://www.crunchyroll.com/search?q=A+Place+Further+Than+The+Universe',
      platform: 'Crunchyroll',
      tags: ['Drama', 'Inspiratif']
    },
    {
      id: 'cur_drama_1', type: 'DRAMA', level: 'N4–N3',
      title: 'Midnight Diner (Shinya Shokudo)', titleJp: '深夜食堂',
      desc: 'Drama kehidupan hangat di kedai makan Tokyo dengan dialog natural.',
      ytId: 'd2b6P_4P6q0',
      officialUrl: 'https://www.netflix.com/search?q=Midnight+Diner',
      platform: 'Netflix',
      tags: ['J-Drama', 'Kuliner']
    },
    {
      id: 'cur_drama_2', type: 'DRAMA', level: 'N5–N3',
      title: 'Kodoku no Gourmet', titleJp: '孤独のグルメ',
      desc: 'Belajar kosakata makanan, memesan di restoran, dan ekspresi rasa Jepang.',
      ytId: '5sK8W2n0L8A',
      officialUrl: 'https://www.youtube.com/results?search_query=孤独のグルメ+公式',
      platform: 'YouTube Resmi',
      tags: ['J-Drama', 'Kuliner']
    }
  ];

  const MINI_MANGA = [
    {
      id: 'mg_567_1',
      level: 'N5',
      title: 'Pagi di Konbini',
      titleJp: '朝のコンビニ',
      author: 'Original WJ Studio',
      panels: [
        { bg: 'linear-gradient(135deg,#1e3a5f,#0f172a)', icon: '🏪', jp: 'おはよう！おにぎりを ひとつ ください。', furi: 'おはよう！おにぎりを ひとつ ください。', id: 'Selamat pagi! Tolong satu onigiri.' },
        { bg: 'linear-gradient(135deg,#1e293b,#312e81)', icon: '🍙', jp: 'あたためますか。', furi: 'あたためますか。', id: 'Apakah mau dihangatkan?' },
        { bg: 'linear-gradient(135deg,#0f172a,#134e4a)', icon: '😅', jp: 'いいえ、そのままで 大丈夫です！', furi: 'いいえ、そのままで だいじょうぶです！', id: 'Tidak, seperti itu saja tidak apa-apa!' },
        { bg: 'linear-gradient(135deg,#134e4a,#0f172a)', icon: '✨', jp: 'ありがとう ございました！', furi: 'ありがとう ございました！', id: 'Terima kasih banyak!' }
      ],
      kotoba: [
        { jp: 'おにぎり', m: 'nasi kepal' },
        { jp: 'あたためる', m: 'menghangatkan' },
        { jp: 'そのまま', m: 'apa adanya' }
      ]
    },
    {
      id: 'mg_567_2',
      level: 'N4',
      title: 'Payung yang Tertukar',
      titleJp: 'まちがえた 傘',
      author: 'Original WJ Studio',
      panels: [
        { bg: 'linear-gradient(135deg,#1e293b,#0c4a6e)', icon: '🌧️', jp: 'あ、雨が 降って きた！', furi: 'あ、あめが ふって きた！', id: 'Wah, hujan mulai turun!' },
        { bg: 'linear-gradient(135deg,#312e81,#1e293b)', icon: '☂️', jp: 'あれ？この 青い 傘、僕のと 似て いるな。', furi: 'あれ？この あおい かさ、ぼくのと にて いるな。', id: 'Lho? Payung biru ini mirip punyaku ya.' },
        { bg: 'linear-gradient(135deg,#3f1d38,#1e293b)', icon: '😯', jp: 'すみません、それ、私の 傘です！', furi: 'すみません、それ、わたしの かさです！', id: 'Permisi, itu payung saya!' },
        { bg: 'linear-gradient(135deg,#064e3b,#0f172a)', icon: '🤝', jp: 'ごめんなさい！名前を 書きますね。', furi: 'ごめんなさい！なまえを かきますね。', id: 'Maaf ya! Nanti saya tulis nama saya.' }
      ],
      kotoba: [
        { jp: '傘（かさ）', m: 'payung' },
        { jp: '似る（にる）', m: 'mirip' },
        { jp: '名前（なまえ）', m: 'nama' }
      ]
    },
    {
      id: 'mg_567_3',
      level: 'N3',
      title: 'Rapat Pertama',
      titleJp: 'はじめての 会議',
      author: 'Original WJ Studio',
      panels: [
        { bg: 'linear-gradient(135deg,#1e293b,#334155)', icon: '💼', jp: '今日の 会議、10分 前に 集合して ください。', furi: 'きょうの かいぎ、10ぷん まえに しゅうごうして ください。', id: 'Rapat hari ini, harap kumpul 10 menit sebelumnya.' },
        { bg: 'linear-gradient(135deg,#0f172a,#1e3a8a)', icon: '📄', jp: '資料の 準備は もう 終わって います！', furi: 'しりょうの じゅんびは もう おわって います！', id: 'Persiapan materinya sudah selesai!' },
        { bg: 'linear-gradient(135deg,#1e1b4b,#312e81)', icon: '⏰', jp: '素晴らしい！その 調子で お願いします。', furi: 'すばらしい！その ちょうしで おねがいします。', id: 'Bagus sekali! Pertahankan ritme itu.' },
        { bg: 'linear-gradient(135deg,#064e3b,#0f172a)', icon: '🔥', jp: 'はい！しっかり 確認して 進めます。', furi: 'はい！しっかり かくにんして すすめます。', id: 'Baik! Akan saya konfirmasi dan jalankan dengan baik.' }
      ],
      kotoba: [
        { jp: '集合（しゅうごう）', m: 'berkumpul' },
        { jp: '資料（しりょう）', m: 'dokumen/materi' },
        { jp: '確認（かくにん）', m: 'konfirmasi' }
      ]
    },
    {
      id: 'mg_567_4',
      level: 'N4',
      title: 'Menunggu Kereta',
      titleJp: '電車を 待つ 間',
      author: 'Original WJ Studio',
      panels: [
        { bg: 'linear-gradient(135deg,#172554,#0f172a)', icon: '🚉', jp: '次の 電車は 3分後に 来ます。', furi: 'つぎの でんしゃは 3ぷんごに きます。', id: 'Kereta berikutnya datang 3 menit lagi.' },
        { bg: 'linear-gradient(135deg,#1e293b,#4c1d95)', icon: '🎧', jp: '待つ 間に 単語を 5つ 覚えよう。', furi: 'まつ あいだに たんごを 5つ おぼえよう。', id: 'Sambil menunggu, ayo hafal 5 kosakata.' },
        { bg: 'linear-gradient(135deg,#0f172a,#155e75)', icon: '🚆', jp: 'まもなく 1番線に 電車が 参ります。', furi: 'まもなく 1ばんせんに でんしゃが まいります。', id: 'Sesaat lagi kereta tiba di peron 1.' },
        { bg: 'linear-gradient(135deg,#065f46,#0f172a)', icon: '🎯', jp: 'よし、全部 覚えたぞ！', furi: 'よし、ぜんぶ おぼえたぞ！', id: 'Mantap, semuanya sudah kuhafal!' }
      ],
      kotoba: [
        { jp: '電車（でんしゃ）', m: 'kereta' },
        { jp: '間（あいだ）', m: 'selama/di sela' },
        { jp: '覚える（おぼえる）', m: 'menghafal' }
      ]
    }
  ];

  let curTab = 'watch';
  let showFuri = true;
  let showId = true;
  let liveAnime = [];
  let liveManga = [];

  function loadSaved() {
    try { return JSON.parse(localStorage.getItem(SAVED_KEY) || '[]'); }
    catch (_) { return []; }
  }
  function saveList(arr) {
    try { localStorage.setItem(SAVED_KEY, JSON.stringify(arr.slice(0, 60))); } catch (_) {}
  }
  function toggleSave(item) {
    const list = loadSaved();
    const idx = list.findIndex((x) => x.id === item.id);
    if (idx >= 0) list.splice(idx, 1);
    else list.unshift(item);
    saveList(list);
    renderMedia();
  }
  function isSaved(id) {
    return loadSaved().some((x) => x.id === id);
  }
  function esc(s) {
    return String(s || '').replace(/[&<>"']/g, (c) => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));
  }

  async function queryAniList(type, searchText) {
    const q = `
      query ($type: MediaType, $search: String) {
        Page(page: 1, perPage: 10) {
          media(type: $type, search: $search, sort: [POPULARITY_DESC], isAdult: false) {
            id
            type
            title { romaji native english }
            coverImage { medium large }
            averageScore
            episodes
            chapters
            genres
            siteUrl
            trailer { id site }
          }
        }
      }`;
    const vars = { type: type };
    if (searchText && searchText.trim()) vars.search = searchText.trim();
    const res = await fetch(ANILIST_URL, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json', 'Accept': 'application/json' },
      body: JSON.stringify({ query: q, variables: vars })
    });
    if (!res.ok) throw new Error('HTTP ' + res.status);
    const json = await res.json();
    return (json && json.data && json.data.Page && json.data.Page.media) || [];
  }

  function openPlayerModal(title, ytId, officialUrl, platform) {
    let modal = document.getElementById('wj-media-modal');
    if (!modal) {
      modal = document.createElement('div');
      modal.id = 'wj-media-modal';
      modal.style.cssText = 'position:fixed;inset:0;z-index:99990;background:rgba(2,6,23,.88);backdrop-filter:blur(10px);display:flex;align-items:center;justify-content:center;padding:16px;';
      document.body.appendChild(modal);
    }
    const safeTitle = esc(title);
    const embed = ytId
      ? `<div style="position:relative;width:100%;padding-top:56.25%;border-radius:14px;overflow:hidden;background:#000;">
           <iframe src="https://www.youtube-nocookie.com/embed/${encodeURIComponent(ytId)}?rel=0&modestbranding=1" style="position:absolute;inset:0;width:100%;height:100%;border:0;" allowfullscreen allow="autoplay; encrypted-media; picture-in-picture"></iframe>
         </div>`
      : `<div style="padding:28px 16px;text-align:center;border-radius:14px;background:rgba(15,23,42,.9);border:1px solid rgba(255,255,255,.1);color:#cbd5e1;font-size:13px;">Trailer belum tersedia untuk judul ini. Gunakan tombol platform resmi di bawah.</div>`;
    modal.innerHTML = `
      <div style="width:100%;max-width:600px;background:#0f172a;border:1px solid rgba(255,255,255,.14);border-radius:20px;padding:16px;display:flex;flex-direction:column;gap:12px;">
        <div style="display:flex;align-items:center;justify-content:space-between;gap:10px;">
          <div style="font-size:14px;font-weight:800;color:#fff;white-space:nowrap;overflow:hidden;text-overflow:ellipsis;">${safeTitle}</div>
          <button type="button" id="wj-mm-close" style="padding:6px 12px;border-radius:10px;background:rgba(255,255,255,.1);color:#fff;font-size:12px;font-weight:700;border:0;">Tutup</button>
        </div>
        ${embed}
        <div style="display:flex;gap:8px;flex-wrap:wrap;">
          ${officialUrl ? `<a href="${esc(officialUrl)}" target="_blank" rel="noopener noreferrer" style="flex:1;min-width:140px;text-align:center;padding:10px 12px;border-radius:12px;background:#2dd4bf;color:#0f172a;font-size:12px;font-weight:800;text-decoration:none;">Buka di ${esc(platform || 'Platform Resmi')}</a>` : ''}
          <a href="https://www.youtube.com/results?search_query=${encodeURIComponent(title + ' trailer official')}" target="_blank" rel="noopener noreferrer" style="flex:1;min-width:120px;text-align:center;padding:10px 12px;border-radius:12px;background:rgba(255,255,255,.08);color:#e2e8f0;font-size:12px;font-weight:700;text-decoration:none;border:1px solid rgba(255,255,255,.12);">Cari di YouTube</a>
        </div>
      </div>`;
    modal.style.display = 'flex';
    modal.querySelector('#wj-mm-close')?.addEventListener('click', () => {
      modal.innerHTML = '';
      modal.style.display = 'none';
    });
    modal.addEventListener('click', (e) => {
      if (e.target === modal) {
        modal.innerHTML = '';
        modal.style.display = 'none';
      }
    }, { once: true });
  }

  function openMangaReader(manga) {
    let modal = document.getElementById('wj-media-modal');
    if (!modal) {
      modal = document.createElement('div');
      modal.id = 'wj-media-modal';
      modal.style.cssText = 'position:fixed;inset:0;z-index:99990;background:rgba(2,6,23,.92);backdrop-filter:blur(10px);display:flex;align-items:center;justify-content:center;padding:12px;';
      document.body.appendChild(modal);
    }
    const draw = () => {
      const panelsHtml = manga.panels.map((p, idx) => `
        <div style="background:${p.bg};border:1px solid rgba(255,255,255,.14);border-radius:16px;padding:14px;display:flex;flex-direction:column;gap:8px;">
          <div style="display:flex;justify-content:space-between;align-items:center;">
            <span style="font-size:10px;font-weight:800;color:#7dd3fc;letter-spacing:.06em;">PANEL ${idx + 1}</span>
            <span style="font-size:26px;">${p.icon}</span>
          </div>
          <div style="background:rgba(255,255,255,.95);color:#0f172a;border-radius:14px;padding:11px 13px;font-size:15px;font-weight:700;line-height:1.75;" class="jp-text">
            ${esc(showFuri ? p.furi : p.jp)}
          </div>
          ${showId ? `<div style="font-size:12px;color:#e2e8f0;line-height:1.5;">${esc(p.id)}</div>` : ''}
        </div>`).join('');
      const kotobaHtml = (manga.kotoba || []).map((k) =>
        `<span style="font-size:11px;padding:4px 9px;border-radius:999px;background:rgba(45,212,191,.16);color:#99f6e4;border:1px solid rgba(45,212,191,.3);">${esc(k.jp)} — ${esc(k.m)}</span>`
      ).join('');
      modal.innerHTML = `
        <div style="width:100%;max-width:560px;max-height:90vh;overflow-y:auto;background:#0f172a;border:1px solid rgba(255,255,255,.14);border-radius:22px;padding:16px;display:flex;flex-direction:column;gap:12px;">
          <div style="display:flex;align-items:center;justify-content:space-between;gap:8px;position:sticky;top:0;background:#0f172a;padding-bottom:8px;border-bottom:1px solid rgba(255,255,255,.08);">
            <div>
              <div style="font-size:15px;font-weight:800;color:#fff;">${esc(manga.title)} <span style="font-size:11px;color:#5eead4;">${esc(manga.level)}</span></div>
              <div style="font-size:11px;color:#94a3b8;" class="jp-text">${esc(manga.titleJp)} • ${esc(manga.author)}</div>
            </div>
            <button type="button" id="wj-mr-close" style="padding:7px 12px;border-radius:10px;background:rgba(255,255,255,.1);color:#fff;font-size:12px;font-weight:700;border:0;">Tutup</button>
          </div>
          <div style="display:flex;gap:8px;">
            <button type="button" id="wj-mr-furi" style="flex:1;padding:8px;border-radius:10px;background:${showFuri ? 'rgba(56,189,248,.22)' : 'rgba(255,255,255,.06)'};border:1px solid rgba(56,189,248,.35);color:#e0f2fe;font-size:11px;font-weight:700;">Furigana: ${showFuri ? 'ON' : 'OFF'}</button>
            <button type="button" id="wj-mr-id" style="flex:1;padding:8px;border-radius:10px;background:${showId ? 'rgba(45,212,191,.22)' : 'rgba(255,255,255,.06)'};border:1px solid rgba(45,212,191,.35);color:#ccfbf1;font-size:11px;font-weight:700;">Arti ID: ${showId ? 'ON' : 'OFF'}</button>
          </div>
          <div style="display:flex;flex-direction:column;gap:10px;">${panelsHtml}</div>
          <div style="padding-top:8px;border-top:1px solid rgba(255,255,255,.08);">
            <div style="font-size:11px;font-weight:800;color:#cbd5e1;margin-bottom:6px;">Kosakata Kunci</div>
            <div style="display:flex;flex-wrap:wrap;gap:6px;">${kotobaHtml}</div>
          </div>
        </div>`;
      modal.style.display = 'flex';
      modal.querySelector('#wj-mr-close')?.addEventListener('click', () => { modal.innerHTML = ''; modal.style.display = 'none'; });
      modal.querySelector('#wj-mr-furi')?.addEventListener('click', () => { showFuri = !showFuri; draw(); });
      modal.querySelector('#wj-mr-id')?.addEventListener('click', () => { showId = !showId; draw(); });
    };
    draw();
  }

  function renderMedia() {
    const body = document.getElementById('wj-media-body');
    if (!body) return;
    document.querySelectorAll('#wj-media-tabs [data-mtab]').forEach((b) => {
      const active = b.dataset.mtab === curTab;
      b.className = active
        ? 'flex-1 py-2.5 px-2 rounded-xl text-xs font-extrabold bg-teal-400 text-slate-950 transition'
        : 'flex-1 py-2.5 px-2 rounded-xl text-xs font-bold glass-tile text-slate-200 transition';
    });

    if (curTab === 'watch') {
      const curatedHtml = CURATED_VIDEOS.map((v) => {
        const sv = isSaved(v.id);
        return `
          <div class="glass rounded-2xl p-3.5 border border-white/10 space-y-2">
            <div class="flex items-start justify-between gap-2">
              <div class="min-w-0">
                <div class="flex items-center gap-1.5 flex-wrap mb-1">
                  <span class="px-2 py-0.5 rounded-full text-[10px] font-extrabold ${v.type === 'ANIME' ? 'bg-sky-500/20 text-sky-200' : 'bg-amber-500/20 text-amber-200'}">${v.type}</span>
                  <span class="px-2 py-0.5 rounded-full text-[10px] font-bold bg-teal-500/15 text-teal-200">${esc(v.level)}</span>
                </div>
                <div class="text-sm font-extrabold text-white">${esc(v.title)}</div>
                <div class="text-[11px] text-slate-300 jp-text">${esc(v.titleJp)}</div>
              </div>
              <button type="button" data-msave="${esc(v.id)}" class="px-2.5 py-1.5 rounded-xl text-[11px] font-bold ${sv ? 'bg-rose-500/20 text-rose-200 border border-rose-400/35' : 'glass-tile text-slate-200'}">${sv ? 'Disimpan' : 'Simpan'}</button>
            </div>
            <div class="text-xs text-slate-300 leading-relaxed">${esc(v.desc)}</div>
            <div class="flex gap-2 pt-1">
              <button type="button" data-mplay="${esc(v.id)}" class="flex-1 py-2.5 rounded-xl bg-teal-400 text-slate-950 text-xs font-extrabold">Tonton Klip</button>
              <a href="${esc(v.officialUrl)}" target="_blank" rel="noopener noreferrer" class="flex-1 py-2.5 rounded-xl glass-tile text-center text-xs font-bold text-slate-100">${esc(v.platform)}</a>
            </div>
          </div>`;
      }).join('');

      const liveHtml = liveAnime.length ? liveAnime.map((m) => {
        const title = (m.title && (m.title.english || m.title.romaji || m.title.native)) || 'Anime';
        const yt = m.trailer && m.trailer.site === 'youtube' ? m.trailer.id : '';
        const sid = 'al_' + m.id;
        const sv = isSaved(sid);
        return `
          <div class="glass rounded-2xl p-3 border border-white/10 flex gap-3 items-center">
            ${m.coverImage && m.coverImage.medium ? `<img src="${esc(m.coverImage.medium)}" alt="${esc(title)}" class="w-16 h-22 rounded-xl object-cover shrink-0 bg-slate-800" loading="lazy">` : ''}
            <div class="min-w-0 flex-1 space-y-1">
              <div class="text-xs font-extrabold text-white truncate">${esc(title)}</div>
              <div class="text-[11px] text-slate-300 truncate jp-text">${esc((m.title && m.title.native) || '')}</div>
              <div class="text-[10px] text-teal-200">${m.averageScore ? `Skor ${m.averageScore}%` : 'Anime'} ${m.episodes ? `• ${m.episodes} Ep` : ''}</div>
              <div class="flex gap-1.5 pt-1">
                <button type="button" data-alplay="${m.id}" class="px-2.5 py-1.5 rounded-lg bg-teal-400 text-slate-950 text-[11px] font-extrabold">${yt ? 'Tonton Trailer' : 'Info & Link'}</button>
                <button type="button" data-alsave="${m.id}" class="px-2.5 py-1.5 rounded-lg glass-tile text-[11px] font-bold text-slate-200">${sv ? 'Disimpan' : 'Simpan'}</button>
              </div>
            </div>
          </div>`;
      }).join('') : '';

      body.innerHTML = `
        <div class="glass rounded-2xl p-3 border border-white/10 space-y-2">
          <div class="flex gap-2">
            <input id="wj-anime-q" type="text" placeholder="Cari anime via AniList API..." class="flex-1 min-w-0 px-3 py-2.5 rounded-xl bg-slate-900/70 border border-white/15 text-xs text-white placeholder-slate-400">
            <button type="button" id="wj-anime-search" class="px-3.5 py-2.5 rounded-xl bg-sky-400 text-slate-950 text-xs font-extrabold shrink-0">Cari</button>
          </div>
          <div id="wj-anime-status" class="text-[10px] text-slate-400">Katalog live AniList GraphQL (tanpa API key) + rekomendasi siap tonton.</div>
        </div>
        ${liveHtml ? `<div class="space-y-2"><div class="text-xs font-extrabold text-sky-200 px-1">Hasil Pencarian AniList</div>${liveHtml}</div>` : ''}
        <div class="space-y-2.5">
          <div class="text-xs font-extrabold text-teal-200 px-1">Rekomendasi Belajar (Anime &amp; J-Drama)</div>
          ${curatedHtml}
        </div>`;

      body.querySelector('#wj-anime-search')?.addEventListener('click', async () => {
        const qVal = (body.querySelector('#wj-anime-q')?.value || '').trim();
        const st = body.querySelector('#wj-anime-status');
        if (st) st.textContent = 'Memuat dari AniList...';
        try {
          liveAnime = await queryAniList('ANIME', qVal);
          renderMedia();
        } catch (err) {
          if (st) st.textContent = 'Offline atau koneksi diblokir. Rekomendasi bawaan tetap bisa dipakai.';
        }
      });
      body.querySelectorAll('[data-mplay]').forEach((b) => {
        b.addEventListener('click', () => {
          const v = CURATED_VIDEOS.find((x) => x.id === b.dataset.mplay);
          if (v) openPlayerModal(v.title, v.ytId, v.officialUrl, v.platform);
        });
      });
      body.querySelectorAll('[data-msave]').forEach((b) => {
        b.addEventListener('click', () => {
          const v = CURATED_VIDEOS.find((x) => x.id === b.dataset.msave);
          if (v) toggleSave({ id: v.id, kind: v.type, title: v.title, sub: v.titleJp, ytId: v.ytId, url: v.officialUrl, platform: v.platform });
        });
      });
      body.querySelectorAll('[data-alplay]').forEach((b) => {
        b.addEventListener('click', () => {
          const m = liveAnime.find((x) => String(x.id) === b.dataset.alplay);
          if (!m) return;
          const title = (m.title && (m.title.english || m.title.romaji || m.title.native)) || 'Anime';
          const yt = m.trailer && m.trailer.site === 'youtube' ? m.trailer.id : '';
          openPlayerModal(title, yt, m.siteUrl, 'AniList Resmi');
        });
      });
      body.querySelectorAll('[data-alsave]').forEach((b) => {
        b.addEventListener('click', () => {
          const m = liveAnime.find((x) => String(x.id) === b.dataset.alsave);
          if (!m) return;
          const title = (m.title && (m.title.english || m.title.romaji || m.title.native)) || 'Anime';
          const yt = m.trailer && m.trailer.site === 'youtube' ? m.trailer.id : '';
          toggleSave({ id: 'al_' + m.id, kind: 'ANIME', title, sub: (m.title && m.title.native) || '', ytId: yt, url: m.siteUrl, platform: 'AniList' });
        });
      });
      return;
    }

    if (curTab === 'manga') {
      const miniHtml = MINI_MANGA.map((mg) => {
        const sv = isSaved(mg.id);
        return `
          <div class="glass rounded-2xl p-3.5 border border-white/10 space-y-2">
            <div class="flex items-start justify-between gap-2">
              <div>
                <div class="flex items-center gap-1.5 mb-1">
                  <span class="px-2 py-0.5 rounded-full text-[10px] font-extrabold bg-pink-500/20 text-pink-200">4-KOMA</span>
                  <span class="px-2 py-0.5 rounded-full text-[10px] font-bold bg-teal-500/15 text-teal-200">${esc(mg.level)}</span>
                </div>
                <div class="text-sm font-extrabold text-white">${esc(mg.title)}</div>
                <div class="text-[11px] text-slate-300 jp-text">${esc(mg.titleJp)} • ${mg.panels.length} Panel</div>
              </div>
              <button type="button" data-mgsave="${esc(mg.id)}" class="px-2.5 py-1.5 rounded-xl text-[11px] font-bold ${sv ? 'bg-rose-500/20 text-rose-200 border border-rose-400/35' : 'glass-tile text-slate-200'}">${sv ? 'Disimpan' : 'Simpan'}</button>
            </div>
            <div class="flex gap-2 pt-1">
              <button type="button" data-mgread="${esc(mg.id)}" class="flex-1 py-2.5 rounded-xl bg-teal-400 text-slate-950 text-xs font-extrabold">Baca Komik</button>
              <a href="https://mangaplus.shueisha.co.jp/" target="_blank" rel="noopener noreferrer" class="flex-1 py-2.5 rounded-xl glass-tile text-center text-xs font-bold text-slate-100">MANGA Plus</a>
            </div>
          </div>`;
      }).join('');

      const liveHtml = liveManga.length ? liveManga.map((m) => {
        const title = (m.title && (m.title.english || m.title.romaji || m.title.native)) || 'Manga';
        const sid = 'alm_' + m.id;
        const sv = isSaved(sid);
        return `
          <div class="glass rounded-2xl p-3 border border-white/10 flex gap-3 items-center">
            ${m.coverImage && m.coverImage.medium ? `<img src="${esc(m.coverImage.medium)}" alt="${esc(title)}" class="w-16 h-22 rounded-xl object-cover shrink-0 bg-slate-800" loading="lazy">` : ''}
            <div class="min-w-0 flex-1 space-y-1">
              <div class="text-xs font-extrabold text-white truncate">${esc(title)}</div>
              <div class="text-[11px] text-slate-300 truncate jp-text">${esc((m.title && m.title.native) || '')}</div>
              <div class="text-[10px] text-pink-200">${m.averageScore ? `Skor ${m.averageScore}%` : 'Manga'} ${m.chapters ? `• ${m.chapters} Bab` : ''}</div>
              <div class="flex gap-1.5 pt-1">
                <a href="${esc(m.siteUrl || 'https://mangaplus.shueisha.co.jp/')}" target="_blank" rel="noopener noreferrer" class="px-2.5 py-1.5 rounded-lg bg-teal-400 text-slate-950 text-[11px] font-extrabold">Info Resmi</a>
                <button type="button" data-almsave="${m.id}" class="px-2.5 py-1.5 rounded-lg glass-tile text-[11px] font-bold text-slate-200">${sv ? 'Disimpan' : 'Simpan'}</button>
              </div>
            </div>
          </div>`;
      }).join('') : '';

      body.innerHTML = `
        <div class="glass rounded-2xl p-3 border border-white/10 space-y-2">
          <div class="flex gap-2">
            <input id="wj-manga-q" type="text" placeholder="Cari komik/manga via AniList API..." class="flex-1 min-w-0 px-3 py-2.5 rounded-xl bg-slate-900/70 border border-white/15 text-xs text-white placeholder-slate-400">
            <button type="button" id="wj-manga-search" class="px-3.5 py-2.5 rounded-xl bg-pink-400 text-slate-950 text-xs font-extrabold shrink-0">Cari</button>
          </div>
          <div id="wj-manga-status" class="text-[10px] text-slate-400">Baca komik 4-koma interaktif offline + cari katalog manga resmi.</div>
        </div>
        ${liveHtml ? `<div class="space-y-2"><div class="text-xs font-extrabold text-pink-200 px-1">Hasil Pencarian Manga</div>${liveHtml}</div>` : ''}
        <div class="space-y-2.5">
          <div class="text-xs font-extrabold text-teal-200 px-1">Komik Jepang Interaktif (Siap Baca Offline)</div>
          ${miniHtml}
        </div>`;

      body.querySelector('#wj-manga-search')?.addEventListener('click', async () => {
        const qVal = (body.querySelector('#wj-manga-q')?.value || '').trim();
        const st = body.querySelector('#wj-manga-status');
        if (st) st.textContent = 'Memuat katalog manga dari AniList...';
        try {
          liveManga = await queryAniList('MANGA', qVal);
          renderMedia();
        } catch (_) {
          if (st) st.textContent = 'Offline. Komik 4-koma bawaan tetap bisa dibaca langsung.';
        }
      });
      body.querySelectorAll('[data-mgread]').forEach((b) => {
        b.addEventListener('click', () => {
          const mg = MINI_MANGA.find((x) => x.id === b.dataset.mgread);
          if (mg) openMangaReader(mg);
        });
      });
      body.querySelectorAll('[data-mgsave]').forEach((b) => {
        b.addEventListener('click', () => {
          const mg = MINI_MANGA.find((x) => x.id === b.dataset.mgsave);
          if (mg) toggleSave({ id: mg.id, kind: 'MANGA', title: mg.title, sub: mg.titleJp, isMini: true });
        });
      });
      body.querySelectorAll('[data-almsave]').forEach((b) => {
        b.addEventListener('click', () => {
          const m = liveManga.find((x) => String(x.id) === b.dataset.almsave);
          if (!m) return;
          const title = (m.title && (m.title.english || m.title.romaji || m.title.native)) || 'Manga';
          toggleSave({ id: 'alm_' + m.id, kind: 'MANGA', title, sub: (m.title && m.title.native) || '', url: m.siteUrl, platform: 'AniList' });
        });
      });
      return;
    }

    // Tab: saved
    const saved = loadSaved();
    if (!saved.length) {
      body.innerHTML = `<div class="glass rounded-2xl p-6 text-center space-y-1.5 border border-white/10">
        <div class="text-sm font-extrabold text-white">Daftar Tersimpan Masih Kosong</div>
        <div class="text-xs text-slate-300">Tekan tombol Simpan pada anime, J-Drama, atau komik untuk menyimpannya di sini.</div>
      </div>`;
      return;
    }
    body.innerHTML = saved.map((s) => `
      <div class="glass rounded-2xl p-3.5 border border-white/10 flex items-center justify-between gap-3">
        <div class="min-w-0">
          <div class="text-[10px] font-extrabold text-teal-200">${esc(s.kind)}</div>
          <div class="text-sm font-extrabold text-white truncate">${esc(s.title)}</div>
          <div class="text-[11px] text-slate-300 truncate jp-text">${esc(s.sub || '')}</div>
        </div>
        <div class="flex gap-1.5 shrink-0">
          <button type="button" data-svopen="${esc(s.id)}" class="px-2.5 py-1.5 rounded-lg bg-teal-400 text-slate-950 text-[11px] font-extrabold">Buka</button>
          <button type="button" data-svdel="${esc(s.id)}" class="px-2.5 py-1.5 rounded-lg glass-tile text-[11px] font-bold text-rose-200">Hapus</button>
        </div>
      </div>`).join('');
    body.querySelectorAll('[data-svdel]').forEach((b) => {
      b.addEventListener('click', () => {
        const next = loadSaved().filter((x) => x.id !== b.dataset.svdel);
        saveList(next);
        renderMedia();
      });
    });
    body.querySelectorAll('[data-svopen]').forEach((b) => {
      b.addEventListener('click', () => {
        const s = loadSaved().find((x) => x.id === b.dataset.svopen);
        if (!s) return;
        if (s.isMini) {
          const mg = MINI_MANGA.find((x) => x.id === s.id);
          if (mg) openMangaReader(mg);
        } else if (s.kind === 'MANGA') {
          window.open(s.url || 'https://mangaplus.shueisha.co.jp/', '_blank', 'noopener,noreferrer');
        } else {
          openPlayerModal(s.title, s.ytId || '', s.url || '', s.platform || 'Platform Resmi');
        }
      });
    });
  }

  function initMediaHub() {
    document.querySelectorAll('#wj-media-tabs [data-mtab]').forEach((b) => {
      if (b.dataset.mbound) return;
      b.dataset.mbound = '1';
      b.addEventListener('click', () => { curTab = b.dataset.mtab; renderMedia(); });
    });
    document.getElementById('btn-media-back')?.addEventListener('click', () => {
      if (typeof nav === 'function') nav('home');
    });
    document.getElementById('btn-open-media-hub')?.addEventListener('click', () => {
      if (typeof nav === 'function') nav('media');
      renderMedia();
    });
    renderMedia();
  }

  window.__wjRenderMediaHub = renderMedia;
  if (document.readyState === 'loading') document.addEventListener('DOMContentLoaded', initMediaHub);
  else initMediaHub();
  setTimeout(initMediaHub, 350);
})();
