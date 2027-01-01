package ro.cardtable.ui.table;

import java.util.ArrayList;
import java.util.List;
import org.junit.Test;
import ro.cardtable.ui.seat.PlayerSeatMetrics;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

public final class TableGeometryTest {
    private record Center(int width, int height) { }
    private record Board(int width, List<Center> centers) { }
    private record FourSeatBand(int tableWidthDp, int centerWidthDp, int centerHeightDp) { }

    @Test public void sixSeatsUseTheAvailableArcBesideAWideBiddingGrid() {
        int height = 1160;
        int gap = 22;
        var plan = TableGeometry.arrange(971, height, 6, 281, 196, 720, 408, gap);
        var leftShoulder = plan.seats().get(2);
        var north = plan.seats().get(3);

        assertTrue("The outer seat descends along the arc", leftShoulder.top() - north.top() >= height * 0.13);
        assertEquals("The outer seat keeps the requested gap above the bids",
                gap, plan.center().top() - leftShoulder.bottom());
    }

    @Test public void bidZoneUsesTheLowerPartOfTheAvailableSafeBand() {
        // Measured dimensions of the nine-choice bid area, including its confirmation target.
        var bands = List.of(new FourSeatBand(280, 260, 148), new FourSeatBand(320, 260, 148),
                new FourSeatBand(353, 260, 148), new FourSeatBand(560, 156, 198));
        int gap = 3;
        int seatHeight = 62;
        for (var band : bands) {
            int width = band.tableWidthDp();
            int seatWidth = TableSizing.seatWidthDp(width, false);
            int minimum = TableGeometry.minimumHeight(4, seatHeight, band.centerHeightDp(), gap);
            for (int extra : new int[]{0, 40, 120}) {
                var plan = TableGeometry.arrange(width, minimum + extra, 4, seatWidth, seatHeight,
                        band.centerWidthDp(), band.centerHeightDp(), gap, false,
                        TableGeometry.CenterAlignment.TOWARD_HUMAN);
                int humanGap = plan.seats().get(0).top() - plan.center().bottom();
                int upperGap = plan.seats().stream().skip(1)
                        .filter(seat -> seat.bottom() <= plan.center().top())
                        .mapToInt(seat -> plan.center().top() - seat.bottom())
                        .min().orElseThrow();
                String viewport = "At table width " + width + " dp with " + extra + " dp spare";

                assertTrue(viewport + ": the bid band is closer to the human seat (" + humanGap
                        + " dp below, " + upperGap + " dp above)", humanGap < upperGap);
                assertTrue(viewport + ": the bid band stays clear of every seat",
                        plan.seats().stream().noneMatch(plan.center()::overlaps));
            }
        }
    }

    @Test public void pixelRoundingKeepsTheFourSeatOpponentArcClearOfThePlayingBand() {
        // Constrained playing bands at the same five logical table widths as Display.
        var bands = List.of(new FourSeatBand(280, 98, 144), new FourSeatBand(313, 111, 144),
                new FourSeatBand(353, 129, 144), new FourSeatBand(560, 308, 144),
                new FourSeatBand(760, 320, 144));
        for (var band : bands) {
            int seatWidth = TableSizing.seatWidthDp(band.tableWidthDp(), false);
            for (float density : new float[]{1, 1.5f, 2, 2.25f, 2.75f, 3.5f}) {
                int height = Math.round(400 * density);
                var plan = TableGeometry.arrange(Math.round(band.tableWidthDp() * density), height, 4,
                        Math.round(seatWidth * density), Math.round(70 * density),
                        Math.round(band.centerWidthDp() * density), Math.round(band.centerHeightDp() * density),
                        Math.round(8 * density));
                var left = plan.seats().get(1);
                var right = plan.seats().get(3);
                String viewport = "At table width " + band.tableWidthDp() + " dp and density " + density;

                assertTrue(viewport + ": the left seat stays above the playing band",
                        left.bottom() <= plan.center().top());
                assertTrue(viewport + ": the right seat stays above the playing band",
                        right.bottom() <= plan.center().top());
                assertEquals(viewport + ": both side seats align", left.top(), right.top());
                assertEquals(viewport + ": the human seat stays at the bottom",
                        height, plan.seats().get(0).bottom());
            }
        }
    }

    @Test public void undersizedRegionsFailInsteadOfInventingAValidLayout() {
        assertThrows("Insufficient board height", IllegalArgumentException.class,
                () -> TableGeometry.arrange(353, 100, 4, 102, 70, 260, 148, 8));
        assertThrows("Insufficient width for the seat regions", IllegalArgumentException.class,
                () -> TableGeometry.arrange(200, 400, 4, 102, 70, 160, 148, 8));
        assertThrows("Unsupported seat count", IllegalArgumentException.class,
                () -> TableGeometry.arrange(353, 400, 7, 102, 70, 160, 148, 8));
    }

    @Test public void measuredTableRegionsFitWithoutCoveringOneAnother() {
        int layouts = 0;
        for (Board board : measuredBoards()) {
            for (Center center : board.centers()) {
                for (int players = 3; players <= 6; players++) {
                    for (int gap : new int[]{1, 8}) {
                        for (int seatHeight : new int[]{62, 82, 110}) {
                            int minimum = TableGeometry.minimumHeight(players, seatHeight, center.height(), gap);
                            for (int spare : new int[]{0, 80, 240}) {
                                assertLayout(board.width(), minimum + spare, players, gap, seatHeight, center);
                                layouts++;
                            }
                        }
                    }
                }
            }
        }
        assertEquals("Every measured board, center and seat combination", 2376, layouts);
    }

    @Test public void tallerFramesAndLowerCompositionKeepEveryRegionInsideTheBoard() {
        int checks = 0;
        int layouts = 0;
        int gap = 8;
        for (int width : new int[]{280, 313, 353, 560, 760}) {
            int seatWidth = TableSizing.seatWidthDp(width, false);
            for (int players = 3; players <= 6; players++) {
                var trick = PlayedCardMetrics.forTable(players, width);
                for (int naturalHeight : new int[]{48, 62, 82, 110, 156}) {
                    var seat = PlayerSeatMetrics.arrange(naturalHeight, 12, 3);
                    String frame = "At width " + width + ", players=" + players + ", naturalHeight=" + naturalHeight;
                    assertEquals(frame + ": frame height keeps the 25 percent reserve",
                            (int) Math.ceil(naturalHeight * 1.25), seat.frameHeightPx());
                    checks++;

                    int minimum = TableGeometry.minimumHeight(players, seat.heightPx(), trick.centerHeightDp(), gap);
                    for (int extra : new int[]{0, 80, 240}) {
                        int height = minimum + extra;
                        var plan = TableGeometry.arrangeDisplay(width, height, players, seatWidth, seat.heightPx(),
                                trick.safeCenterWidthDp(), trick.centerHeightDp(), gap, true,
                                TableGeometry.CenterAlignment.BALANCED);
                        int inset = Math.min(Math.round(height * 0.05f), extra);
                        checks += assertDisplayContainment(plan, height, inset, frame + ", extra=" + extra);
                        layouts++;
                    }
                }
            }
        }
        assertEquals("Every original display layout", 300, layouts);
        assertEquals("The independently enumerated containment population is complete", 6250, checks);
    }

    private static int assertDisplayContainment(TableGeometry.Plan plan, int height, int inset, String context) {
        assertTrue(context + ": the top inset covers the required reserve", TableSizing.topInsetPx(height) >= inset);
        assertEquals(context + ": the human frame ends above the hand region", height, plan.seats().getFirst().bottom());

        int checks = 2;
        var regions = new ArrayList<>(plan.seats());
        regions.add(plan.center());
        for (int first = 0; first < regions.size(); first++) {
            var region = regions.get(first);
            assertTrue(context + ": region " + first + " stays inside the board",
                    region.top() >= inset && region.bottom() <= height);
            checks++;
            for (int second = first + 1; second < regions.size(); second++) {
                assertFalse(context + ": regions " + first + " and " + second + " overlap",
                        region.overlaps(regions.get(second)));
                checks++;
            }
        }
        return checks;
    }

    private static List<Board> measuredBoards() {
        // Distinct center dimensions produced by the Display bidding profiles.
        var shortCenter = new Center(132, 98);
        var standardCenter = new Center(156, 98);
        var denseCenter = new Center(208, 98);
        var wideTwoRows = new Center(312, 148);
        var wideThreeRows = new Center(312, 198);
        var narrow = List.of(shortCenter, standardCenter, denseCenter, new Center(260, 98),
                new Center(260, 148), new Center(260, 198), new Center(260, 248));
        var compact = List.of(shortCenter, standardCenter, denseCenter, new Center(260, 98),
                new Center(260, 148), wideTwoRows, wideThreeRows);
        var wide = List.of(shortCenter, standardCenter, new Center(156, 148), new Center(156, 198),
                wideTwoRows, wideThreeRows);
        return List.of(new Board(280, narrow), new Board(313, compact), new Board(353, compact),
                new Board(560, wide), new Board(760, wide));
    }

    private static void assertLayout(int width, int height, int players, int gap, int seatHeight, Center center) {
        int seatWidth = TableSizing.seatWidthDp(width, gap == 1);
        var plan = TableGeometry.arrange(width, height, players, seatWidth, seatHeight,
                center.width(), center.height(), gap);
        String context = "In " + width + " × " + height + ", players=" + players
                + ", gap=" + gap + ", seatHeight=" + seatHeight + ", center=" + center;
        var regions = new ArrayList<>(plan.seats());
        regions.add(plan.center());
        for (int first = 0; first < regions.size(); first++) {
            var region = regions.get(first);
            assertTrue(context + ": region " + first + " starts inside the viewport",
                    region.left() >= 0 && region.top() >= 0);
            assertTrue(context + ": region " + first + " ends inside the viewport",
                    region.right() <= width && region.bottom() <= height);
            for (int second = first + 1; second < regions.size(); second++) {
                assertFalse(context + ": regions " + first + " and " + second + " overlap",
                        region.overlaps(regions.get(second)));
            }
        }
        var human = plan.seats().get(0);
        assertEquals(context + ": the human seat is horizontally centered", width / 2.0,
                (human.left() + human.right()) / 2.0, .5);
        assertEquals(context + ": the human seat is anchored at the bottom", height, human.bottom());
    }
}
