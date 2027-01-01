package ro.cardtable.ui.table;

import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

public final class PlayedCardMetricsTest {
    @Test public void threeToSixPlayersKeepTheSamePortraitFacesIncludingTheFivePlayerRegression() {
        int testedProfiles = 0;
        for (int width : new int[]{240, 280, 313, 353, 560, 760}) {
            for (int height : new int[]{569, 600, 760, 818}) {
                for (float scale : new float[]{1f, 1.3f, 1.5f, 2f}) {
                    var viewport = new TableViewportPolicy(height, scale);
                    var reference = PlayedCardMetrics.forTable(4, width, scale, viewport);
                    for (int players = 3; players <= 6; players++) {
                        var layout = PlayedCardMetrics.forTable(players, width, scale, viewport);
                        String profile = width + "x" + height + " dp, scale " + scale + ", seats " + players;

                        assertEquals(profile, reference.cardWidthDp(), layout.cardWidthDp());
                        assertEquals(profile, reference.cardHeightDp(), layout.cardHeightDp());
                        assertTrue(profile, layout.cardWidthDp() * 4 <= layout.cardHeightDp() * 3);
                        assertEquals(profile, Math.round(layout.cardHeightDp() * 5f / 7), layout.cardWidthDp());
                        testedProfiles++;
                    }
                }
            }
        }
        assertEquals(384, testedProfiles);
        assertEquals(50, PlayedCardMetrics.forTable(5, 353).cardWidthDp());
    }

    @Test public void rejectsUnsupportedPlayerCountsInvalidFontScalesAndNarrowTables() {
        assertThrows(IllegalArgumentException.class, () -> PlayedCardMetrics.forTable(2, 353));
        assertThrows(IllegalArgumentException.class, () -> PlayedCardMetrics.forTable(7, 353));
        for (float scale : new float[]{0, Float.NaN, Float.POSITIVE_INFINITY}) {
            assertThrows(IllegalArgumentException.class, () -> PlayedCardMetrics.forTable(4, 353, scale));
        }
        assertThrows(IllegalArgumentException.class, () -> PlayedCardMetrics.forTable(4, 239));
        assertThrows(IllegalArgumentException.class, () -> PlayedCardMetrics.forTable(4, 353, 1f, 71));
        assertThrows(IllegalArgumentException.class, () -> PlayedCardMetrics.forTable(4, 353, 1f, 63));
    }

    @Test public void shortWindowsScaleBothDimensionsWithoutLosingSeatSlots() {
        for (int players = 3; players <= 6; players++) {
            var layout = PlayedCardMetrics.forTable(players, 320, 1f, 64, 2);
            var tall = PlayedCardMetrics.forTable(players, 320, 1f, 70, 2);

            assertEquals(64, layout.cardHeightDp());
            assertEquals(2, layout.itemVerticalPaddingDp());
            assertEquals(46, layout.cardWidthDp());
            assertEquals(50, tall.cardWidthDp());
            for (int seat = 0; seat < players; seat++) {
                var shortSlot = layout.slotForSeat(seat);
                var tallSlot = tall.slotForSeat(seat);
                assertEquals(tallSlot.row(), shortSlot.row());
                assertEquals(tallSlot.leftDp() + tall.cardWidthDp() / 2.0,
                        shortSlot.leftDp() + layout.cardWidthDp() / 2.0, 1.0);
            }
            assertEquals(layout.rows() * (layout.cardHeightDp() + layout.playerLabelHeightDp()
                    + layout.itemVerticalPaddingDp()), layout.centerHeightDp());
        }
    }
}
