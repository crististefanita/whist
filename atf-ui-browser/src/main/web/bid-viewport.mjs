import {nextDisplayFrame} from './display-frame.mjs';

/** Initialize only a committed bid strip; later user scrolling remains its own state. */
export async function centerInitialBid(board, frame = nextDisplayFrame) {
  const strip = board?.querySelector('.bid-strip');
  if (!strip) return false;
  await frame();
  if (!board.isConnected || !strip.isConnected || !board.contains(strip)) return false;
  const selected = strip.querySelector("[aria-pressed='true']");
  if (!selected) return false;
  const viewport = strip.getBoundingClientRect(), choice = selected.getBoundingClientRect();
  if (!(viewport.width > 0) || !(strip.clientWidth > 0)) return false;
  const delta = choice.left + choice.width / 2 - viewport.left - viewport.width / 2;
  const previous = strip.scrollLeft;
  strip.scrollLeft += delta * strip.clientWidth / viewport.width;
  return strip.scrollLeft !== previous;
}
