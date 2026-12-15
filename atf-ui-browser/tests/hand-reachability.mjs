/** Evaluated inside the browser so viewport transforms and the actual hit target are used. */
export function measureHandReachability() {
  const hand = document.querySelector('.hand');
  const cards = [...hand.querySelectorAll('.fan .card')];
  const bounds = hand.getBoundingClientRect();
  const scale = bounds.width / hand.clientWidth;
  const originalScroll = hand.scrollLeft;
  const inside = card => {
    const box = card.getBoundingClientRect();
    return box.left >= bounds.left - 1 && box.right <= bounds.right + 1;
  };
  try {
    hand.scrollLeft = 0;
    const first = inside(cards[0]);
    hand.scrollLeft = hand.scrollWidth;
    const last = inside(cards.at(-1));
    const reach = cards.map(card => {
      hand.scrollLeft += (card.getBoundingClientRect().left - bounds.left - 2) / scale;
      const box = card.getBoundingClientRect();
      const next = card.nextElementSibling?.getBoundingClientRect();
      const exposed = Math.min(box.width, (next?.left ?? box.right) - box.left);
      const hit = document.elementFromPoint(box.left + exposed / 2, box.top + box.height / 2);
      return { face: card.dataset.face, visible: inside(card), hit: exposed > 0 && card.contains(hit) };
    });
    return { first, last, range: hand.scrollWidth - hand.clientWidth, cards: reach };
  } finally {
    hand.scrollLeft = originalScroll;
  }
}
