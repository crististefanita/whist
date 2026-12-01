/** The native host supplies a bounded frame budget; browsers retain their normal frame clock. */
export function nextDisplayFrame(clock = globalThis) {
  const budget = clock.__whistNativeFrameBudget;
  if (budget !== undefined && (!Number.isFinite(budget) || budget < 16 || budget > 1000))
    throw new RangeError('Invalid native display-frame budget');
  return new Promise(resolve => {
    let completed = false, frame, timer;
    const finish = timestamp => {
      if (completed) return;
      completed = true;
      if (timer !== undefined) clock.clearTimeout(timer);
      if (frame !== undefined) clock.cancelAnimationFrame(frame);
      resolve(timestamp);
    };
    frame = clock.requestAnimationFrame(finish);
    if (!completed && budget !== undefined)
      timer = clock.setTimeout(() => finish(clock.performance.now()), budget);
  });
}

/** Preserve identity outside the ink node and explicitly select monochrome card glyphs. */
export function cardSuitText(symbol, role = 'face') {
  if (typeof symbol !== 'string') throw new TypeError('Expected suit text');
  if (!['face','trump'].includes(role)) throw new TypeError('Unknown suit presentation role');
  if (role === 'trump') return symbol.replace(/[\uFE0E\uFE0F]/g, '');
  return /^[♠♣♥♦][\uFE0E\uFE0F]?$/.test(symbol) ? symbol[0] + '\uFE0E' : symbol;
}
