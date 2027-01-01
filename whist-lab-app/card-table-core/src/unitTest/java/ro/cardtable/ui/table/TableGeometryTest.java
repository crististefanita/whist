package ro.cardtable.ui.table;

import java.util.ArrayList;
import java.util.List;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

public final class TableGeometryTest {
    private record Center(int width, int height) { }
    private record Board(int width, List<Center> centers) { }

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
