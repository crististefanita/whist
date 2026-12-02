/* The build inserts a complete static inventory. Profiles and commands never enter this cache. */
const MANIFEST = @@OFFLINE_MANIFEST@@;
const SCOPE = self.registration.scope;
const PREFIX = 'card-table-web:' + new URL(SCOPE).pathname + ':';
const CACHE = PREFIX + MANIFEST.buildId;
const ASSETS = new Map(MANIFEST.files.map(file => [new URL(file.path, SCOPE).href, file]));

async function verified(response, file) {
  if (!response?.ok || response.type === 'opaque') throw new Error('Offline asset is unavailable: ' + file.path);
  const bytes = await response.clone().arrayBuffer();
  const digest = [...new Uint8Array(await crypto.subtle.digest('SHA-256', bytes))]
    .map(value => value.toString(16).padStart(2, '0')).join('');
  if (bytes.byteLength !== file.bytes || digest !== file.sha256)
    throw new Error('Offline asset identity changed: ' + file.path);
  return response;
}

async function prepare() {
  // Verify the complete download before changing any cache or activating a new interface.
  const responses = await Promise.all([...ASSETS].map(async ([url, file]) =>
    [url, await verified(await fetch(new Request(url, {cache: 'reload'})), file)]));
  const existed = await caches.has(CACHE), cache = await caches.open(CACHE);
  try { for (const [url, response] of responses) await cache.put(url, response); }
  catch (error) { if (!existed) await caches.delete(CACHE); throw error; }
}
self.addEventListener('install', event => event.waitUntil(prepare()));

self.addEventListener('activate', event => event.waitUntil((async () => {
  if (!await ready()) throw new Error('Offline installation is incomplete before activation');
  for (const name of await caches.keys())
    if (name.startsWith(PREFIX) && name !== CACHE) await caches.delete(name);
  // No skipWaiting or clients.claim: open games keep the interface they started with.
})()));

async function ready() {
  if (!await caches.has(CACHE)) return false;
  const cache = await caches.open(CACHE);
  try { for (const [url, file] of ASSETS) await verified(await cache.match(url), file); return true; }
  catch { return false; }
}

self.addEventListener('message', event => {
  if (!['CARD_TABLE_OFFLINE_STATUS','CARD_TABLE_OFFLINE_PREPARE'].includes(event.data?.type) || !event.ports?.[0]) return;
  event.waitUntil((async () => {
    let complete = await ready();
    if (!complete && event.data.type === 'CARD_TABLE_OFFLINE_PREPARE') {
      try { await prepare(); complete = await ready(); } catch { /* Online play remains available without claiming offline readiness. */ }
    }
    event.ports[0].postMessage({scope: SCOPE, buildId: MANIFEST.buildId, ready: complete});
  })());
});

self.addEventListener('fetch', event => {
  const request = event.request, url = new URL(request.url);
  if (request.method !== 'GET' || url.origin !== new URL(SCOPE).origin) return;
  const canonical = new URL(url); canonical.search = ''; canonical.hash = '';
  if (request.mode === 'navigate' && canonical.href === SCOPE)
    canonical.pathname += 'index.html';
  const file = ASSETS.get(canonical.href);
  if (!file) return;
  event.respondWith((async () => {
    // Whole-cache eviction falls back to the original online application, never a partial cache.
    if (!await caches.has(CACHE)) return fetch(request);
    const cache = await caches.open(CACHE), saved = await cache.match(canonical.href);
    try { return await verified(saved, file); }
    catch {
      try {
        const repaired = await verified(await fetch(new Request(canonical.href, {cache: 'reload'})), file);
        await cache.put(canonical.href, repaired.clone()); return repaired;
      } catch {
        return new Response('Offline resources are incomplete. Reopen the game online.',
          {status: 503, headers: {'Content-Type': 'text/plain; charset=utf-8', 'Cache-Control': 'no-store'}});
      }
    }
  })());
});
