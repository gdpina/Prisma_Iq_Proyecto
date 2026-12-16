const CACHE_NAME = 'prismaiq-pwa-v12';

const STATIC_ASSETS = [
  '/',
  '/index.html',
  '/manifest.json',
  '/css/styles.css',
  '/js/db-offline.js',
  '/js/sync-manager.js',
  '/js/app.js',
  '/icons/icon-192.png',
  '/icons/icon-512.png'
];

// 1. Instalación: guarda el App Shell y los íconos en caché
self.addEventListener('install', (event) => {
  event.waitUntil(
    caches.open(CACHE_NAME).then((cache) => cache.addAll(STATIC_ASSETS))
  );
  self.skipWaiting();
});

// 2. Activación: limpia versiones anteriores de caché
self.addEventListener('activate', (event) => {
  event.waitUntil(
    caches.keys().then((keys) =>
      Promise.all(keys.filter((k) => k !== CACHE_NAME).map((k) => caches.delete(k)))
    )
  );
  self.clients.claim();
});

// 3. Interceptación de red segura (solo HTTP/HTTPS y GET estáticos)
self.addEventListener('fetch', (event) => {
  const reqUrl = new URL(event.request.url);

  // Ignorar extensiones (chrome-extension://), peticiones no-GET y llamadas a la API
  if (
    (reqUrl.protocol !== 'http:' && reqUrl.protocol !== 'https:') ||
    event.request.method !== 'GET' ||
    reqUrl.pathname.startsWith('/api/')
  ) {
    return;
  }

  event.respondWith(
    fetch(event.request)
      .then((networkResponse) => {
        if (networkResponse && networkResponse.status === 200 && networkResponse.type === 'basic') {
          const copy = networkResponse.clone();
          caches.open(CACHE_NAME).then((cache) => cache.put(event.request, copy));
        }
        return networkResponse;
      })
      .catch(async () => {
        // ignoreSearch: true permite coincidir /js/app.js?v=5 con /js/app.js en caché
        const cached = await caches.match(event.request, { ignoreSearch: true });
        if (cached) {
          return cached;
        }
        return new Response('Recurso no disponible sin conexión', {
          status: 503,
          statusText: 'Offline',
          headers: { 'Content-Type': 'text/plain; charset=utf-8' }
        });
      })
  );
});