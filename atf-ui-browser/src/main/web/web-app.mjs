/** Delivery-only adaptation: the native loopback host and JVM server keep their own lifecycle. */
export async function registerOfflineApp({moduleUrl = import.meta.url, pageUrl = globalThis.location?.href,
  navigator = globalThis.navigator, channel = () => new MessageChannel(), timeoutMs = 30000} = {}) {
  const scope = new URL('./', moduleUrl), page = new URL(pageUrl ?? moduleUrl);
  if (scope.protocol !== 'https:' || page.origin !== scope.origin || !page.pathname.startsWith(scope.pathname))
    return {status: 'not-applicable'};
  if (!navigator?.serviceWorker) return {status: 'unsupported'};
  const registration = await navigator.serviceWorker.register(new URL('service-worker.js', scope),
    {scope: scope.href, updateViaCache: 'none'});
  if (registration.scope !== scope.href) throw new Error('Unexpected offline application scope');
  const active = await activated(registration, timeoutMs);
  const ports = channel();
  const observation = await new Promise((resolve, reject) => {
    const timer = setTimeout(() => finish(new Error('Offline readiness timed out')), timeoutMs);
    const finish = (error, value) => {
      clearTimeout(timer); ports.port1.close(); ports.port2.close();
      if (error) reject(error); else resolve(value);
    };
    ports.port1.onmessage = event => finish(null, event.data);
    ports.port1.onmessageerror = () => finish(new Error('Invalid offline readiness response'));
    try { active.postMessage({type: 'CARD_TABLE_OFFLINE_PREPARE'}, [ports.port2]); }
    catch (error) { finish(error); }
  });
  if (observation?.scope !== scope.href || typeof observation.ready !== 'boolean')
    throw new Error('Invalid offline application identity');
  return {status: observation.ready ? 'ready' : 'not-ready', buildId: observation.buildId,
    pendingUpdate: !!registration.waiting};
}

function activated(registration, timeoutMs) {
  if (registration.active) return Promise.resolve(registration.active);
  const worker = registration.installing ?? registration.waiting;
  if (!worker) return Promise.reject(new Error('No offline application worker'));
  return new Promise((resolve, reject) => {
    const timer = setTimeout(() => finish(new Error('Offline installation timed out')), timeoutMs);
    const changed = () => {
      if (worker.state === 'activated') finish(null, worker);
      else if (worker.state === 'redundant') finish(new Error('Offline installation failed'));
    };
    const finish = (error, value) => {
      clearTimeout(timer); worker.removeEventListener('statechange', changed);
      if (error) reject(error); else resolve(value);
    };
    worker.addEventListener('statechange', changed); changed();
  });
}

if (typeof document !== 'undefined' && document.documentElement.dataset.offlineApp === 'enabled') {
  const root = document.documentElement;
  root.dataset.offlineState = 'preparing';
  registerOfflineApp().then(result => { root.dataset.offlineState = result.status; },
    () => { root.dataset.offlineState = 'failed'; });
}
