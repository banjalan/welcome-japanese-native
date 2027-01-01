const CACHE_NAME = 'wj-ios-v5.67.0';
const ASSETS = [
  './',
  './index.html',
  './tailwind.css',
  './manifest.webmanifest',
  './apple-touch-icon.png',
  './icon-512.png',
  './extra_banks_v31.js',
  './extra_banks_v550.js',
  './extra_banks_v564.js',
  './extra_cbt_v565.js',
  './furi_dict_v46.js',
  './renshu_levels_v523.js',
  './kana_kotoba_v530.js',
  './dokkai_leveled_v532.js',
  './stories_graded_v543.js',
  './stories_extra_v565.js',
  './multiplayer_v555.js',
  './media_hub_v567.js'
];
self.addEventListener('install', (e) => {
  e.waitUntil(caches.open(CACHE_NAME).then((c) => c.addAll(ASSETS)).then(() => self.skipWaiting()));
});
self.addEventListener('activate', (e) => {
  e.waitUntil(caches.keys().then((keys) => Promise.all(keys.filter((k) => k !== CACHE_NAME).map((k) => caches.delete(k)))).then(() => self.clients.claim()));
});
self.addEventListener('fetch', (e) => {
  if (e.request.method !== 'GET') return;
  e.respondWith(
    caches.match(e.request).then((cached) => cached || fetch(e.request).then((res) => {
      const copy = res.clone();
      caches.open(CACHE_NAME).then((c) => c.put(e.request, copy)).catch(() => {});
      return res;
    }).catch(() => caches.match('./index.html')))
  );
});
