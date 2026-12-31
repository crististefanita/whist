package ro.cardtable.ui.hand;

/** Positions a full hand around the card indices Android actually measures. */
public final class MeasuredHandLayout {
    private MeasuredHandLayout() { }

    public static int[] fit(int viewportPx, int cardWidthPx, int minimumAdvancePx, int[] indexWidths) {
        return fit(viewportPx, cardWidthPx, minimumAdvancePx, indexWidths, indexWidths.length);
    }

    /** Measures the fitting reference first, then extends it using the same readable gaps. */
    public static int[] fit(int viewportPx, int cardWidthPx, int minimumAdvancePx, int[] indexWidths, int referenceCount) {
        if (viewportPx < 1 || cardWidthPx < 1 || minimumAdvancePx < 1) {
            throw new IllegalArgumentException("Hand viewport, card and advance must have positive widths");
        }
        int count = indexWidths.length;
        if (referenceCount > count) throw new IllegalArgumentException("Hand reference cannot exceed the actual size");
        if (referenceCount < 2 || cardWidthPx > viewportPx || minimumAdvancePx > cardWidthPx) return new int[0];
        long requiredPx = cardWidthPx;
        for (int i = 0; i < count; i++) {
            int bandPx = indexWidths[i];
            if (bandPx < 1) throw new IllegalArgumentException("Card index must have a positive width");
            if (bandPx > cardWidthPx) return new int[0];
            if (i == referenceCount - 1 && requiredPx > viewportPx) return new int[0];
            if (i < count - 1) requiredPx += Math.max(bandPx, minimumAdvancePx);
        }

        int[] left = new int[count];
        left[0] = (int) (Math.max(0, viewportPx - requiredPx) / 2);
        for (int i = 1; i < count; i++) {
            left[i] = Math.addExact(left[i - 1], Math.max(indexWidths[i - 1], minimumAdvancePx));
        }
        return left;
    }
}
