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

    @Test public void fourPlayersFormAStableCrossAroundTheHumanBottomSeat() {
        for (int width : new int[]{240, 280, 313, 353, 560}) {
            var layout = PlayedCardMetrics.forTable(4, width);
            var human = layout.slotForSeat(0);
            var left = layout.slotForSeat(1);
            var north = layout.slotForSeat(2);
            var right = layout.slotForSeat(3);
            String viewport = "At table width " + width + " dp";
            int center = (width - layout.cardWidthDp()) / 2;

            assertEquals(viewport, 2, human.row());
            assertEquals(viewport, 1, left.row());
            assertEquals(viewport, 0, north.row());
            assertEquals(viewport, 1, right.row());
            assertTrue(viewport, left.leftDp() < right.leftDp());
            assertEquals(viewport, center, human.leftDp(), 1d);
            assertEquals(viewport, center, north.leftDp(), 1d);
        }
    }

    @Test public void outerSeatsRemainMappedToTheirSideOfTheTrickForThreeFiveAndSixPlayers() {
        var three = PlayedCardMetrics.forTable(3, 353);
        assertTrue(three.slotForSeat(1).leftDp() < three.slotForSeat(2).leftDp());
        assertEquals(0, three.slotForSeat(1).row());
        assertEquals(0, three.slotForSeat(2).row());

        var five = PlayedCardMetrics.forTable(5, 353);
        assertTrue(five.slotForSeat(2).leftDp() < five.slotForSeat(3).leftDp());
        assertTrue(five.slotForSeat(1).leftDp() < five.slotForSeat(0).leftDp());
        assertTrue(five.slotForSeat(0).leftDp() < five.slotForSeat(4).leftDp());
        assertEquals(1, five.slotForSeat(0).row());

        var six = PlayedCardMetrics.forTable(6, 353);
        assertTrue(six.slotForSeat(2).leftDp() < six.slotForSeat(3).leftDp());
        assertTrue(six.slotForSeat(3).leftDp() < six.slotForSeat(4).leftDp());
        assertTrue(six.slotForSeat(1).leftDp() < six.slotForSeat(0).leftDp());
        assertTrue(six.slotForSeat(0).leftDp() < six.slotForSeat(5).leftDp());
    }
}
