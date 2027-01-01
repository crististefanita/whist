package ro.cardtable.ui.hand;

import java.util.Arrays;
import org.junit.Test;
import ro.cardtable.ui.table.PlayedCardMetrics;
import ro.cardtable.ui.table.TableViewportPolicy;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

public final class HandLayoutMetricsTest {
    private static final int[] WIDTHS_DP = {240, 262, 280, 313, 353, 560, 760};
    private static final float[] DENSITIES = {1f, 1.5f, 2f, 2.25f, 2.625f, 2.75f, 3.5f};

    @Test public void longerHandsKeepTheEightCardPitchAndReachBothViewportEdges() {
        for (int widthDp : WIDTHS_DP) {
            for (float density : DENSITIES) {
                int viewport = Math.round(widthDp * density);
                int indexWidth = Math.round(17 * density);
                var reference = HandLayoutMetrics.fan(8, viewport, density, 1f, indexWidth);
                for (int count = 9; count <= 17; count++) {
                    var fan = HandLayoutMetrics.fan(count, viewport, density, 1f, indexWidth);
                    String profile = " at width " + widthDp + ", density " + density + ", cards " + count;
                    int content = reference.cardWidth() + (count - 1) * reference.advance();
                    assertEquals("Eight-card face width" + profile, reference.cardWidth(), fan.cardWidth());
                    assertEquals("Eight-card pitch" + profile, reference.advance(), fan.advance());
                    assertEquals("Full scrollable hand width" + profile, Math.max(viewport, content), fan.width());
                    int scrollRange = fan.width() - viewport;
                    int firstLeft = fan.left(0);
                    int lastLeftAtEnd = fan.left(count - 1) - scrollRange;
                    assertTrue("Complete first face after returning" + profile,
                            firstLeft >= 0 && firstLeft + fan.cardWidth() <= viewport);
                    assertTrue("Complete last face at the end" + profile,
                            lastLeftAtEnd >= 0 && lastLeftAtEnd + fan.cardWidth() <= viewport);
                    if (scrollRange > 0) {
                        assertEquals("First face starts at the scroll origin" + profile, 0, firstLeft);
                        assertEquals("Last face reaches the end of the viewport" + profile,
                                viewport, lastLeftAtEnd + fan.cardWidth());
                    }
                    for (int card = 1; card < count; card++) {
                        assertTrue("Readable index at gap " + card + profile,
                                fan.left(card) - fan.left(card - 1) >= indexWidth);
                    }
                }
            }
        }
    }

    @Test public void allHandsStayCenteredWithReadableIndicesAcrossWindowDensities() {
        for (int widthDp : WIDTHS_DP) {
            for (float density : new float[]{1f, 2f, 2.625f, 2.75f}) {
                int viewport = Math.round(widthDp * density);
                for (float textScale : new float[]{1f, 1.3f, 1.5f}) {
                    int indexWidth = Math.round(19 * textScale * density);
                    for (int count = 1; count <= 17; count++) {
                        var fan = HandLayoutMetrics.fan(count, viewport, density, textScale, indexWidth);
                        int rightInset = fan.width() - fan.left(count - 1) - fan.cardWidth();
                        String profile = " at width " + widthDp + ", density " + density
                                + ", text scale " + textScale + ", cards " + count;
                        assertTrue("Left and right insets differ by at most one pixel" + profile,
                                Math.abs(fan.first() - rightInset) <= 1);
                        assertTrue("Adjacent faces have no gap" + profile, fan.advance() <= fan.cardWidth());
                        if (count > 1) {
                            assertTrue("Every exposed index fits" + profile, fan.advance() >= indexWidth);
                        }
                        if (count <= 3) {
                            assertEquals("Short hands retain the viewport width" + profile, viewport, fan.width());
                            if (count > 1) {
                                assertTrue("Short hands overlap" + profile, fan.advance() < fan.cardWidth());
                            }
                        }
                    }
                }
            }
        }
    }

    @Test public void measuredIndicesReserveSpaceAndOnlyOverflowingHandsScroll() {
        for (int widthDp : WIDTHS_DP) {
            for (int count = 2; count <= 17; count++) {
                for (int indexWidth : new int[]{19, 25, 31}) {
                    assertTrue("Measured index at width " + widthDp + ", cards " + count,
                            HandLayoutMetrics.horizontalAdvanceDp(count, widthDp, 1f, indexWidth) >= indexWidth);
                }
            }
            assertFalse(HandLayoutMetrics.requiresHorizontalScroll(8, widthDp, 1f));
        }
        assertTrue(HandLayoutMetrics.requiresHorizontalScroll(17, 280, 1f));
        assertTrue(HandLayoutMetrics.horizontalAdvanceDp(13, 280, 1.5f, 31) >= 31);
        assertFalse(HandLayoutMetrics.requiresHorizontalScroll(16, 760, 1f));
        assertTrue(HandLayoutMetrics.requiresHorizontalScroll(17, 760, 1f));
        assertFalse(HandLayoutMetrics.requiresHorizontalScroll(17, 783, 1f));
    }

    @Test public void faceWidthStaysFixedAcrossHandSizesAndTextScales() {
        for (int widthDp : WIDTHS_DP) {
            for (float textScale : new float[]{1f, 1.3f, 1.5f, 2f}) {
                for (int count = 1; count <= 17; count++) {
                    assertEquals(63, HandLayoutMetrics.cardWidthDp(count, widthDp, textScale));
                }
            }
        }
    }

    @Test public void fitsTheTallViewportAndKeepsNarrowHandsPannable() {
        int[] bands = {54, 86, 56, 55, 86, 53, 56, 86, 55, 57, 55, 86, 54};
        int viewport = 970;
        int cardWidth = 173;
        int minimumAdvance = 50;
        int[] fitted = MeasuredHandLayout.fit(viewport, cardWidth, minimumAdvance, bands);
        assertEquals("All thirteen positions fit", bands.length, fitted.length);
        int rightInset = viewport - fitted[bands.length - 1] - cardWidth;
        assertTrue("The whole hand fits with symmetric insets", fitted[0] >= 0
                && rightInset >= fitted[0] && rightInset - fitted[0] <= 1);
        for (int i = 0; i < fitted.length - 1; i++) {
            assertEquals("Each card exposes the measured index and the minimum touch lane",
                    Math.max(minimumAdvance, bands[i]), fitted[i + 1] - fitted[i]);
        }
        assertEquals("The same bands keep horizontal panning on a narrow screen", 0,
                MeasuredHandLayout.fit(700, cardWidth, minimumAdvance, bands).length);

        int referenceCount = 8;
        int viewportWithReferenceOnly = 700;
        int[] reference = MeasuredHandLayout.fit(viewportWithReferenceOnly, cardWidth, minimumAdvance,
                Arrays.copyOf(bands, referenceCount));
        int[] extended = MeasuredHandLayout.fit(viewportWithReferenceOnly, cardWidth, minimumAdvance, bands, referenceCount);
        assertEquals("The measured reference still fits", referenceCount, reference.length);
        assertEquals("The remaining cards extend the measured eight-card reference", bands.length, extended.length);
        for (int i = 1; i < referenceCount; i++) {
            assertEquals("Panning preserves each gap of the measured reference",
                    reference[i] - reference[i - 1], extended[i] - extended[i - 1]);
        }
        assertEquals("An overflowing measured hand begins at the scroll origin", 0, extended[0]);
        assertTrue("The last face extends the private hand past the viewport",
                extended[bands.length - 1] + cardWidth > viewportWithReferenceOnly);
    }

    @Test public void cardHeightsApplyTheTenPercentReductionOnceWithOnePortraitProportion() {
        assertEquals(Math.round(98 * 0.9f), HandLayoutMetrics.cardHeightDp());
        assertEquals(Math.round(78 * 0.9f), PlayedCardMetrics.CARD_HEIGHT_DP);
        assertEquals(63, HandLayoutMetrics.cardWidthDp(1f));
        for (float scale : new float[]{1f, 1.3f, 1.5f, 2f}) {
            assertEquals("Short viewport at text scale " + scale, Math.round(71 * 0.9f),
                    new TableViewportPolicy(599, scale).playedCardFaceHeightDp());
            assertEquals("Normal viewport at text scale " + scale, Math.round(78 * 0.9f),
                    new TableViewportPolicy(600, scale).playedCardFaceHeightDp());
        }
        assertEquals(116, HandLayoutMetrics.reservedHandHeightDp());
        assertEquals(88, HandLayoutMetrics.cardHeightDp());
    }

    @Test public void fractionalDensityPreservesTheMeasuredIndexAndFullLastFace() {
        int indexWidth = HandLayoutMetrics.indexBandWidthPx(35.6f, 2);
        assertEquals(40, indexWidth);
        var fan = HandLayoutMetrics.fan(13, 630, 2.25f, 1f, indexWidth);
        assertEquals(142, fan.cardWidth());
        assertTrue(fan.advance() >= indexWidth);
        assertEquals(0, fan.first());
        assertTrue(fan.width() > 630);
        assertEquals(fan.width(), fan.left(12) + fan.cardWidth());
    }

    @Test public void singleCardHasNoNeighbourAndUnsupportedCountsAreSeparate() {
        assertEquals(HandLayoutMetrics.cardWidthDp(1, 353, 1f), HandLayoutMetrics.contentWidthDp(1, 353, 1f));
        assertFalse(HandLayoutMetrics.usesSingleRow(0));
        assertFalse(HandLayoutMetrics.usesSingleRow(18));
        assertThrows(IllegalArgumentException.class, () -> HandLayoutMetrics.horizontalAdvanceDp(13, 280, 1f, 0));
    }

    @Test public void liftedFaceFitsItsClearanceAndStaysBehindItsNeighbours() {
        int face = HandLayoutMetrics.CARD_HEIGHT_DP;
        int lift = HandLayoutMetrics.CARD_LIFT_DP;
        int clearance = HandLayoutMetrics.LIFT_CLEARANCE_DP;
        float scale = HandLayoutMetrics.CARD_LIFT_SCALE;
        assertTrue(clearance >= lift + (int) Math.ceil(face * (scale - 1) / 2));
        assertTrue(HandLayoutMetrics.SELECTED_Z_DP < HandLayoutMetrics.NEIGHBOR_Z_DP);
        for (float density : DENSITIES) {
            int facePx = Math.round(face * density);
            int liftedExtra = (int) Math.ceil(facePx * (scale - 1) / 2);
            assertTrue(Math.round(clearance * density) >= Math.round(lift * density) + liftedExtra);
        }
    }

    @Test public void invalidScalesAndGlyphWidthsAreRejected() {
        for (float invalid : new float[]{0, -1, Float.NaN, Float.POSITIVE_INFINITY}) {
            assertThrows(IllegalArgumentException.class, () -> HandLayoutMetrics.fan(13, 630, invalid, 1f, 38));
            assertThrows(IllegalArgumentException.class, () -> HandLayoutMetrics.cardWidthDp(invalid));
            assertThrows(IllegalArgumentException.class, () -> HandLayoutMetrics.minVisibleAdvanceDp(invalid));
            assertThrows(IllegalArgumentException.class, () -> HandLayoutMetrics.indexBandWidthPx(invalid, 2));
        }
        assertThrows(IllegalArgumentException.class, () -> HandLayoutMetrics.fan(13, 0, 2.25f, 1f, 38));
        assertThrows(IllegalArgumentException.class, () -> HandLayoutMetrics.fan(13, 630, 2.25f, 1f, 0));
        assertThrows(IllegalArgumentException.class, () -> HandLayoutMetrics.indexBandWidthPx(30, -1));
    }
}
