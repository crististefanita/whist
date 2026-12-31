package ro.cardtable.ui.hand;

import org.junit.Test;
import ro.cardtable.ui.cards.CardFaceMetrics;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

public final class HandGeometryTest {
    @Test
    public void inheritedPortraitDimensionsAndOneCardCenterStayExact() {
        assertEquals(63, CardFaceMetrics.atHeight(88).widthDp());
        assertEquals(88, HandLayoutMetrics.cardHeightDp());
        assertEquals(116, HandLayoutMetrics.reservedHandHeightDp());

        var single = HandLayoutMetrics.fan(1, 360, 1f, 1f, 18);
        assertEquals(360, single.width());
        assertEquals(148, single.first());
        assertEquals(63, single.cardWidth());
        assertEquals(148, single.left(0));
    }

    @Test
    public void thirteenAndEightCardsKeepMeasuredIndicesAndSymmetricUnusedSpace() {
        for (int count : new int[]{8, 13}) {
            for (int viewport : new int[]{280, 360, 760}) {
                for (float scale : new float[]{1f, 1.3f, 2f}) {
                    int measuredIndex = (int) Math.ceil(18 * scale);
                    var fan = HandLayoutMetrics.fan(count, viewport, 1f, scale, measuredIndex);
                    String profile = count + " cards at " + viewport + " px and text scale " + scale;
                    assertTrue("The index fits its exposed band for " + profile, fan.advance() >= measuredIndex);
                    int lastFaceRight = fan.left(count - 1) + fan.cardWidth();
                    int unused = fan.width() - lastFaceRight - fan.first();
                    assertTrue("Centering differs by at most one pixel for " + profile, unused >= 0 && unused <= 1);
                    assertTrue("The last face fits the fan for " + profile, lastFaceRight <= fan.width());
                }
            }
        }
        assertThrows(IllegalArgumentException.class, () -> HandLayoutMetrics.fan(0, 360, 1f, 1f, 18));
        assertThrows(IllegalArgumentException.class, () -> HandLayoutMetrics.fan(8, 360, Float.NaN, 1f, 18));
        assertThrows(IllegalArgumentException.class, () -> CardFaceMetrics.atHeight(0));
    }

    @Test
    public void liftUsesAndroidAccelerationAndLeavesNeighboursInFront() {
        assertEquals(0f, HandLayoutMetrics.liftProgress(0f), 0f);
        assertEquals(1f, HandLayoutMetrics.liftProgress(1f), 0f);
        assertEquals(.5f, HandLayoutMetrics.liftProgress(.5f), 0f);
        assertEquals(.0954915f, HandLayoutMetrics.liftProgress(.2f), .000001f);
        assertEquals(.9045085f, HandLayoutMetrics.liftProgress(.8f), .000001f);
        assertTrue("The selected card stays below its neighbours",
                HandLayoutMetrics.SELECTED_Z_DP < HandLayoutMetrics.NEIGHBOR_Z_DP);
    }

    @Test
    public void completeFaceAndLiftRemainInsideEachSlotAtFractionalDensities() {
        float[] densities = {1f, 1.5f, 2f, 2.25f, 2.625f, 2.75f, 3.5f};
        for (float density : densities) {
            for (int clearanceDp : new int[]{16, 28}) {
                int facePx = Math.round(HandLayoutMetrics.CARD_HEIGHT_DP * density);
                int clearancePx = Math.round(clearanceDp * density);
                int slotPx = HandLayoutMetrics.slotHeightPx(density, clearanceDp);
                assertEquals("The slot contains the separately rounded face and lift at " + density
                        + " density and " + clearanceDp + " dp clearance", facePx + clearancePx, slotPx);
            }
        }

        float scaleOverflowDp = (HandLayoutMetrics.CARD_LIFT_SCALE - 1f) * HandLayoutMetrics.CARD_HEIGHT_DP / 2f;
        int liftedTopDp = HandLayoutMetrics.LIFT_CLEARANCE_DP - HandLayoutMetrics.CARD_LIFT_DP;
        assertTrue("The lifted face remains below the top of its slot", liftedTopDp - scaleOverflowDp >= 0);
        assertTrue("The lifted face remains above the bottom of its slot",
                liftedTopDp + HandLayoutMetrics.CARD_HEIGHT_DP + scaleOverflowDp <= HandLayoutMetrics.reservedHandHeightDp());
        assertThrows(IllegalArgumentException.class, () -> HandLayoutMetrics.slotHeightPx(0f, 28));
        assertThrows(IllegalArgumentException.class, () -> HandLayoutMetrics.slotHeightPx(1f, -1));
    }
}
