package atf.android.e2e.gameplay.presentation;

import static atf.android.e2e.display.support.GameplayDisplay.effectiveDensityScale;
import static atf.android.e2e.display.support.GameplayGeometry.overlaps;
import static atf.android.e2e.display.support.ResponsiveGeometry.contains;
import static atf.android.e2e.display.support.ScreenGeometry.centerX;
import static atf.android.e2e.display.support.ScreenGeometry.height;
import static atf.android.e2e.display.support.ScreenGeometry.width;
import static atf.android.e2e.support.flow.UiFlowCheckpoint.checkpoint;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import atf.android.AdbClient;
import atf.android.e2e.driver.AndroidUiDriver;
import atf.android.e2e.driver.AndroidUiDriver.Bounds;
import atf.android.e2e.driver.hierarchy.HierarchyDocument;
import atf.android.e2e.support.AndroidUiFlowTrace;
import atf.reporting.contract.AtfAssertion;
import atf.reporting.contract.AtfGherkinKeyword;
import atf.reporting.contract.AtfReportStatus;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Verifies the hand, bids and table geometry before navigation. */
final class SixPlayerBiddingCheck {
    private static final String PLACE_BID = "Place bid";
    private static final int MAX_STRIP_SWIPES = 24;

    private SixPlayerBiddingCheck() {}

    private static final Pattern SIX_PLAYER_EIGHT_CARD_BID_SUMMARY =
            Pattern.compile("Bids submitted (\\d+)/6\\RBid total (-?\\d+)/8");

    record BiddingState(String initialBidSummary, Set<Integer> expectedBids) {
        BiddingState {
            expectedBids = Set.copyOf(expectedBids);
        }
    }

    static BiddingState run(AdbClient adb, AndroidUiDriver ui, AndroidUiFlowTrace trace, List<Path> evidence,
            String setup) throws Exception {
        long started = System.nanoTime();
        ui.tapTextIn(setup, "Start game");
        String bidding = ui.awaitText("Place bid", Duration.ofSeconds(15));
        String initialBidSummary =
                ui.texts(bidding).stream()
                        .filter(label -> label.startsWith("Bids submitted "))
                        .findFirst()
                        .orElseThrow(
                                () ->
                                        new IllegalStateException(
                                                "Bid summary was not visible before opening the score sheet"));
        List<AndroidUiDriver.CardLabel> handRow = ui.bottomRowCardLabels(bidding);
        List<String> handLabels =
                handRow.stream().map(AndroidUiDriver.CardLabel::text).toList();
        boolean oneRow =
                handRow.size() == 8
                        && handRow.stream()
                                        .map(AndroidUiDriver.CardLabel::top)
                                        .distinct()
                                        .count()
                                == 1;
        Matcher bidSummaryMatch = SIX_PLAYER_EIGHT_CARD_BID_SUMMARY.matcher(initialBidSummary);
        assertTrue(
                bidSummaryMatch.matches(), "Unexpected bidding summary: " + initialBidSummary);
        int submittedBids = Integer.parseInt(bidSummaryMatch.group(1));
        int currentBidTotal = Integer.parseInt(bidSummaryMatch.group(2));
        LinkedHashSet<Integer> expectedBids =
                new LinkedHashSet<>(
                        java.util.stream.IntStream.rangeClosed(0, 8).boxed().toList());
        if (submittedBids == 5) {
            int forbiddenFinalBid = 8 - currentBidTotal;
            if (forbiddenFinalBid >= 0 && forbiddenFinalBid <= 8)
                expectedBids.remove(forbiddenFinalBid);
        }
        BidAnchors anchors = bidAnchors(ui, bidding);
        Bounds submitBounds = anchors.submit();
        Bounds handBounds = anchors.hand();
        Bounds boardBounds = anchors.board();
        List<Bounds> seatBounds = anchors.seats();
        double densityScale = effectiveDensityScale(adb.run("shell", "wm", "density").output());
        List<Path> stripEvidence = new ArrayList<>();
        Optional<Bounds> strip = bidStrip(bidding, anchors);
        BidTargets targets = strip.isPresent()
                ? inspectBidStrip(adb, ui, bidding, anchors, strip.orElseThrow(), expectedBids, densityScale, stripEvidence)
                : inspectBidGrid(ui, bidding);
        evidence.addAll(stripEvidence);
        boolean allBidsReachable = targets.bids().size() == expectedBids.size()
                && new LinkedHashSet<>(targets.bids()).equals(expectedBids);
        List<Bounds> choiceBounds = targets.bounds();
        int minimumBidWidth = choiceBounds.stream().mapToInt(bounds -> width(bounds)).min().orElse(0);
        int minimumBidHeight = choiceBounds.stream().mapToInt(bounds -> height(bounds)).min().orElse(0);
        boolean touchTargetsRemain48Dp = choiceBounds.size() == expectedBids.size()
                && minimumBidWidth >= Math.round(48 * densityScale * 0.95)
                && minimumBidHeight >= Math.round(48 * densityScale * 0.95);
        AndroidUiDriver.ElementSize submitBidSize = ui.buttonSize(bidding, PLACE_BID);
        boolean submitBidIsDiscreetAndAccessible =
                Math.abs(submitBidSize.widthPixels() - Math.round(119 * densityScale)) <= 1
                        && submitBidSize.heightPixels() >= Math.round(48 * densityScale * 0.95);
        boolean actionAnchoredAboveHand = submitBounds.bottom() < handBounds.top();
        boolean turnedTrumpCardVisible = ui.turnedTrumpIdentityMatchesVisibleCard(bidding);
        boolean gameIdentityAndTrumpVisible =
                ui.hasText(bidding, "Whist · Oh Hell") && turnedTrumpCardVisible;
        List<Bounds> biddingControlBounds = new ArrayList<>(choiceBounds);
        biddingControlBounds.add(submitBounds);
        long biddingSeatOverlaps =
                biddingControlBounds.stream()
                        .flatMap(
                                control ->
                                        seatBounds.stream()
                                                .filter(seat -> overlaps(control, seat)))
                        .count();
        boolean biddingControlsAvoidSeats = biddingSeatOverlaps == 0
                && strip.filter(bounds -> seatBounds.stream().anyMatch(seat -> overlaps(bounds, seat))).isEmpty();
        List<String> seatPositions =
                seatBounds.stream()
                        .map(
                                bounds ->
                                        String.format(
                                                java.util.Locale.ROOT,
                                                "x=%.2f,y=%.2f",
                                                (centerX(bounds) - boardBounds.left())
                                                        / (double) width(boardBounds),
                                                (bounds.top() - boardBounds.top())
                                                        / (double) height(boardBounds)))
                        .toList();
        double tableCenterX = boardBounds.left() + width(boardBounds) / 2.0;
        AndroidUiDriver.Bounds humanSeat = ui.boundsForDescriptionContaining(bidding, "You. ");
        boolean humanSeatIsSouth =
                Math.abs(centerX(humanSeat) - tableCenterX) <= width(boardBounds) * 0.16
                        && (humanSeat.top() - boardBounds.top()) >= height(boardBounds) * 0.78;
        long northSeats =
                seatBounds.stream()
                        .filter(
                                bounds ->
                                        (bounds.top() - boardBounds.top())
                                                        <= height(boardBounds) * 0.12
                                                && Math.abs(centerX(bounds) - tableCenterX)
                                                        <= width(boardBounds) * 0.16)
                        .count();
        long upperFlankSeats =
                seatBounds.stream()
                        .filter(
                                bounds -> {
                                    double y =
                                            (bounds.top() - boardBounds.top())
                                                    / (double) height(boardBounds);
                                    double x =
                                            (centerX(bounds) - boardBounds.left())
                                                    / (double) width(boardBounds);
                                    return y >= 0.13 && y <= 0.40 && (x <= 0.32 || x >= 0.68);
                                })
                        .count();
        long lowerFlankSeats =
                seatBounds.stream()
                        .filter(
                                bounds -> {
                                    double y =
                                            (bounds.top() - boardBounds.top())
                                                    / (double) height(boardBounds);
                                    double x =
                                            (centerX(bounds) - boardBounds.left())
                                                    / (double) width(boardBounds);
                                    return y >= 0.55 && y <= 0.82 && (x <= 0.32 || x >= 0.68);
                                })
                        .count();
        boolean seatLayoutMatches = strip.isPresent()
                ? compactSeatRows(anchors, strip.orElseThrow(), humanSeat)
                : seatBounds.size() == 6 && humanSeatIsSouth
                        && northSeats == 1 && upperFlankSeats == 2 && lowerFlankSeats == 2;
        assertTrue(
                oneRow,
                "Expected all eight hand cards on one row; visible bottom-row cards="
                        + handLabels);
        assertTrue(
                allBidsReachable,
                "Reached choices differ from the legal bid set " + expectedBids + "; actual=" + targets.bids());
        assertTrue(
                touchTargetsRemain48Dp,
                "Bid choices fell below 48 x 48 dp touch bounds: " + choiceBounds);
        assertTrue(
                submitBidIsDiscreetAndAccessible,
                "Place bid should stay compact (119 dp wide) with a 48 dp touch height: "
                        + submitBidSize);
        assertTrue(
                actionAnchoredAboveHand,
                "Place bid should sit inside the table above the fixed hand row: submit="
                        + submitBounds
                        + "; hand="
                        + handBounds);
        assertTrue(
                gameIdentityAndTrumpVisible,
                "Variant title and the persistent trump tile must remain visible: "
                        + ui.texts(bidding)
                        + "; descriptions="
                        + ui.descriptions(bidding));
        assertTrue(seatLayoutMatches,
                "Six player seats must fit the " + (strip.isPresent() ? "compact two-row layout" : "roomy oval")
                        + ": " + seatPositions);
        assertTrue(
                biddingControlsAvoidSeats,
                "Bidding controls overlap a player seat: controls="
                        + biddingControlBounds
                        + "; seats="
                        + seatBounds);
        List<Path> biddingEvidence = new ArrayList<>(ui.capture("whist-lab-presentation-eight-card-table"));
        evidence.addAll(biddingEvidence);
        Path biddingScreenshot =
                biddingEvidence.stream()
                        .filter(path -> path.toString().endsWith(".png"))
                        .findFirst()
                        .orElseThrow();
        biddingEvidence.addAll(stripEvidence);
        String biddingDisplaySize = adb.run("shell", "wm", "size").output();
        boolean feltContinuesBelowTable =
                ui.sameBackgroundAcrossTableMargin(
                        biddingScreenshot, 0.55, 0.87, biddingDisplaySize);
        assertTrue(
                feltContinuesBelowTable,
                "The game surface changes color between the table and space below the action");
        String turnedTrumpDescription =
                ui.descriptions(bidding).stream()
                        .filter(value -> value.startsWith("Trump set by turned card: "))
                        .findFirst()
                        .orElse("<missing>");
        String visibleVariant =
                ui.texts(bidding).stream()
                        .filter(value -> value.startsWith("Whist · "))
                        .findFirst()
                        .orElse("<missing>");
        checkpoint(
                trace,
                "TEST BODY",
                AtfGherkinKeyword.THEN,
                "Render all eight cards and reach every legal bid",
                "Six-player Oh Hell bidding table",
                biddingEvidence,
                "inspect hand labels and bid controls, with horizontal gestures when the strip is present",
                "eight cards share one row; every legal bid is reachable at 48 dp; the table and Place bid remain fixed during strip gestures",
                "hand="
                        + handLabels
                        + "; expected bids="
                        + expectedBids
                        + "; actual bids="
                        + targets.bids()
                        + "; bid button bounds px="
                        + choiceBounds
                        + "; Place bid bounds px="
                        + submitBidSize
                        + "; table action bounds="
                        + submitBounds
                        + "; hand bounds="
                        + handBounds
                        + "; identity and trump visible="
                        + gameIdentityAndTrumpVisible
                        + "; continuous felt background="
                        + feltContinuesBelowTable
                        + "; visible labels="
                        + ui.texts(bidding),
                Duration.ofNanos(System.nanoTime() - started).toMillis(),
                List.of(
                        new AtfAssertion(
                                "All eight hand cards occupy one row",
                                "8 cards; 1 row",
                                handLabels.size()
                                        + " cards; rows="
                                        + handRow.stream()
                                                .map(AndroidUiDriver.CardLabel::top)
                                                .distinct()
                                                .count(),
                                oneRow),
                        new AtfAssertion(
                                "All six seats fit the table layout",
                                strip.isPresent() ? "NW/N/NE above the strip; SW/S/SE below" : "N; NW/NE; SW/SE; S",
                                seatPositions.toString(),
                                seatLayoutMatches),
                        new AtfAssertion(
                                "Bidding controls stay clear of player seats",
                                "0 intersections (1 px bounds tolerance)",
                                "intersections=" + biddingSeatOverlaps,
                                biddingControlsAvoidSeats),
                        new AtfAssertion(
                                strip.isPresent() ? "All legal bids are reachable in the strip" : "All legal bids fit the grid",
                                expectedBids.toString(),
                                targets.bids().toString(),
                                allBidsReachable),
                        new AtfAssertion(
                                "Bid hit targets remain at least 48 dp",
                                "48 dp minimum",
                                "minimum="
                                        + minimumBidWidth
                                        + "x"
                                        + minimumBidHeight
                                        + " px; density="
                                        + String.format(
                                                java.util.Locale.ROOT, "%.2f", densityScale),
                                touchTargetsRemain48Dp),
                        new AtfAssertion(
                                "Place bid is compact without shrinking its hit target",
                                "119 dp wide; >=48 dp high",
                                submitBidSize.toString() + " px at density " + densityScale,
                                submitBidIsDiscreetAndAccessible),
                        new AtfAssertion(
                                "Place bid remains inside the table above the hand",
                                "submit bottom < hand top",
                                submitBounds.bottom() + " < " + handBounds.top(),
                                actionAnchoredAboveHand),
                        new AtfAssertion(
                                "Variant identity and trump remain visible in the header",
                                "Whist · Oh Hell; turned card rank and suit",
                                visibleVariant + "; " + turnedTrumpDescription,
                                gameIdentityAndTrumpVisible),
                        new AtfAssertion(
                                "Trump header distinguishes the actual turned card",
                                "Visible rank and suit match full accessible card identity",
                                "matching face="
                                        + turnedTrumpCardVisible
                                        + "; "
                                        + turnedTrumpDescription,
                                turnedTrumpCardVisible),
                        new AtfAssertion(
                                "Felt remains continuous from the table frame to the lower viewport",
                                "same table-margin color at 55% and 87% height",
                                Boolean.toString(feltContinuesBelowTable),
                                feltContinuesBelowTable)),
                AtfReportStatus.PASS);

        return new BiddingState(initialBidSummary, expectedBids);
    }

    private record BidAnchors(Bounds board, Bounds hand, Bounds submit, List<Bounds> seats) {}

    private record BidTargets(List<Integer> bids, List<Bounds> bounds) {}

    private record StripStage(int bid, boolean forward, String capture) {}

    private static BidAnchors bidAnchors(AndroidUiDriver ui, String xml) throws Exception {
        List<Bounds> seats = new ArrayList<>();
        for (String description : ui.descriptions(xml)) {
            if (description.contains(". Bid ") && description.contains(". Score ")) {
                seats.add(ui.boundsForDescription(xml, description));
            }
        }
        return new BidAnchors(ui.boundsForDescription(xml, "Playing surface"),
                ui.boundsForDescription(xml, "Your hand, 8 cards."), ui.boundsForText(xml, PLACE_BID),
                List.copyOf(seats));
    }

    private static boolean compactSeatRows(BidAnchors anchors, Bounds strip, Bounds humanSeat) {
        List<Bounds> above = anchors.seats().stream().filter(seat -> seat.bottom() <= strip.top()).toList();
        List<Bounds> below = anchors.seats().stream().filter(seat -> seat.top() >= strip.bottom()).toList();
        Bounds board = anchors.board();
        double middle = board.left() + width(board) / 2.0;
        return anchors.seats().size() == 6 && anchors.seats().stream().allMatch(seat -> contains(board, seat))
                && threeSeatRow(above, board) && threeSeatRow(below, board)
                && below.contains(humanSeat) && Math.abs(centerX(humanSeat) - middle) <= width(board) * 0.16;
    }

    private static boolean threeSeatRow(List<Bounds> seats, Bounds board) {
        if (seats.size() != 3) return false;
        List<Double> centers = seats.stream()
                .map(seat -> (centerX(seat) - board.left()) / (double) width(board)).sorted().toList();
        return centers.getFirst() <= 0.32 && Math.abs(centers.get(1) - 0.5) <= 0.16
                && centers.getLast() >= 0.68;
    }

    private static Optional<Bounds> bidStrip(String xml, BidAnchors anchors) throws Exception {
        for (var node : HierarchyDocument.nodes(xml)) {
            if (!node.className().equals("android.widget.HorizontalScrollView") || !node.scrollable()) continue;
            Bounds bounds = HierarchyDocument.toBounds(node.bounds());
            if (contains(anchors.board(), bounds) && bounds.right() <= anchors.submit().left()
                    && bounds.top() <= anchors.submit().top() && bounds.bottom() >= anchors.submit().bottom()) {
                return Optional.of(bounds);
            }
        }
        return Optional.empty();
    }

    private static BidTargets inspectBidGrid(AndroidUiDriver ui, String xml) throws Exception {
        List<Integer> bids = ui.numericButtonValues(xml);
        List<Bounds> bounds = new ArrayList<>();
        for (int bid : bids) bounds.add(ui.buttonBounds(xml, Integer.toString(bid)));
        return new BidTargets(bids, bounds);
    }

    private static BidTargets inspectBidStrip(AdbClient adb, AndroidUiDriver ui, String xml, BidAnchors anchors,
            Bounds strip, Set<Integer> expected, double density, List<Path> evidence) throws Exception {
        int first = expected.stream().mapToInt(Integer::intValue).min().orElseThrow();
        int last = expected.stream().mapToInt(Integer::intValue).max().orElseThrow();
        // Leave the navigation probe's unconfirmed choice in view, without selecting it.
        int pending = expected.contains(3) ? 3 : 2;
        int target = (int) Math.round(48 * density);
        Map<Integer, Bounds> witnessed = new LinkedHashMap<>();
        Set<Integer> visible = new LinkedHashSet<>();
        for (var stage : List.of(new StripStage(first, false, "start"),
                new StripStage(last, true, "end"), new StripStage(pending, false, "navigation"))) {
            boolean reached = false;
            for (int swipes = 0; swipes <= MAX_STRIP_SWIPES; swipes++) {
                verifyStripAnchors(ui, xml, anchors, strip);
                var full = fullBidTargets(ui, xml, strip, target, visible);
                witnessed.putAll(full);
                if (full.containsKey(stage.bid())) {
                    reached = true;
                    break;
                }
                if (swipes < MAX_STRIP_SWIPES) xml = swipeStrip(adb, ui, strip, stage.forward());
            }
            List<Path> capture = ui.capture("whist-lab-presentation-bid-strip-" + stage.capture());
            evidence.addAll(capture);
            assertTrue(reached, "Bid " + stage.bid() + " never reached full 48 dp bounds in the strip");
            xml = Files.readString(capture.stream().filter(path -> path.toString().endsWith(".xml"))
                    .findFirst().orElseThrow());
            verifyStripAnchors(ui, xml, anchors, strip);
            var captured = fullBidTargets(ui, xml, strip, target, visible);
            assertTrue(captured.containsKey(stage.bid()), "Captured strip does not fully expose bid " + stage.bid());
            witnessed.putAll(captured);
        }
        return new BidTargets(visible.stream().sorted().toList(), List.copyOf(witnessed.values()));
    }

    private static Map<Integer, Bounds> fullBidTargets(AndroidUiDriver ui, String xml, Bounds strip,
            int minimum, Set<Integer> visible) throws Exception {
        Map<Integer, Bounds> full = new LinkedHashMap<>();
        for (int bid : ui.numericButtonValues(xml)) {
            Bounds bounds = ui.buttonBounds(xml, Integer.toString(bid));
            if (contains(strip, bounds)) {
                visible.add(bid);
                if (width(bounds) >= minimum && height(bounds) >= minimum) full.put(bid, bounds);
            }
        }
        return full;
    }

    private static void verifyStripAnchors(AndroidUiDriver ui, String xml, BidAnchors expected, Bounds strip)
            throws Exception {
        BidAnchors current = bidAnchors(ui, xml);
        assertEquals(expected, current, "Only the bid strip content may move during horizontal gestures");
        assertEquals(Optional.of(strip), bidStrip(xml, current), "The bid strip viewport must stay fixed");
    }

    private static String swipeStrip(AdbClient adb, AndroidUiDriver ui, Bounds strip, boolean forward)
            throws Exception {
        int left = strip.left() + width(strip) / 4;
        int right = strip.right() - width(strip) / 4;
        int y = strip.top() + height(strip) / 2;
        long started = System.nanoTime();
        adb.run("shell", "input", "swipe", Integer.toString(forward ? right : left), Integer.toString(y),
                Integer.toString(forward ? left : right), Integer.toString(y), "450").requireSuccess();
        ui.recordAction("Swipe", "Bid strip", forward ? "Expose higher bids" : "Expose lower bids",
                "Horizontal gesture accepted", Duration.ofNanos(System.nanoTime() - started).toMillis(),
                AtfReportStatus.PASS);
        return ui.dump();
    }
}
