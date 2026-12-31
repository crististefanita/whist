package ro.cardtable.ui.seat;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public final class PlayerSeatMetricsTest {
    @Test public void multiLineActionExpandsItsOwnRegionAndCannotIntersectTheFrame() {
        var oneLine = PlayerSeatMetrics.arrange(43, 13, 3);
        var threeLines = PlayerSeatMetrics.arrange(43, 39, 3);

        assertEquals(oneLine.frameHeightPx(), threeLines.frameHeightPx());
        assertEquals(26, threeLines.frameTopPx() - oneLine.frameTopPx());
        assertEquals(26, threeLines.heightPx() - oneLine.heightPx());
        assertTrue(threeLines.badgeHeightPx() < threeLines.frameTopPx());
    }

    @Test public void repeatedMeasurementUsesFreshContentRatherThanThePreviousEnlargedFrame() {
        var original = new PlayerSeatMetrics.Plan(12, 15, 60, 75);
        var larger = new PlayerSeatMetrics.Plan(12, 15, 62, 77);
        for (int repeat = 0; repeat < 10; repeat++) {
            assertEquals(original, PlayerSeatMetrics.arrange(48, 12, 3));
            assertEquals(larger, PlayerSeatMetrics.arrange(49, 12, 3));
        }
    }

    @Test public void movingTheBadgeOutsideDoesNotShrinkTheReferenceFrameBeforeEnlargingIt() {
        int compact = PlayerSeatMetrics.referenceFrameHeightPx(43, 15, 20);
        int roomy = PlayerSeatMetrics.referenceFrameHeightPx(53, 17, 33);

        assertEquals(48, compact);
        assertEquals(60, PlayerSeatMetrics.arrange(compact, 12, 3).frameHeightPx());
        assertEquals(69, roomy);
        assertEquals(87, PlayerSeatMetrics.arrange(roomy, 12, 3).frameHeightPx());
        assertEquals("A larger name preserves the full body height", 80,
                PlayerSeatMetrics.referenceFrameHeightPx(80, 28, 20));
    }

    @Test public void equalizedSeatSlotsKeepFramesAlignedForDifferentMeasuredContents() {
        int reserved = PlayerSeatMetrics.arrange(59, 26, 3).heightPx();
        var shorter = PlayerSeatMetrics.arrange(48, 26, 3, reserved);
        var taller = PlayerSeatMetrics.arrange(59, 26, 3, reserved);

        assertEquals(taller, shorter);
        assertEquals(reserved, shorter.heightPx());
    }

    @Test public void invalidExtentsCannotSilentlyHideAnAction() {
        assertThrows(IllegalArgumentException.class, () -> PlayerSeatMetrics.arrange(0, 12, 3));
        assertThrows(IllegalArgumentException.class, () -> PlayerSeatMetrics.arrange(40, 0, 3));
        assertThrows(IllegalArgumentException.class, () -> PlayerSeatMetrics.arrange(40, 12, 0));
    }
}
