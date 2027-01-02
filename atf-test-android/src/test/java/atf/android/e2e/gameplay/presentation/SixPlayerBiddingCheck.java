package atf.android.e2e.gameplay.presentation;

import static atf.android.e2e.display.support.GameplayDisplay.effectiveDensityScale;
import static atf.android.e2e.display.support.GameplayGeometry.overlaps;
import static atf.android.e2e.display.support.ResponsiveGeometry.contains;
import static atf.android.e2e.display.support.ScreenGeometry.centerX;
import static atf.android.e2e.display.support.ScreenGeometry.height;
import static atf.android.e2e.display.support.ScreenGeometry.width;
import static atf.android.e2e.support.flow.UiFlowCheckpoint.checkpoint;
import static org.junit.jupiter.api.Assertions.assertTrue;
import atf.android.AdbClient;
import atf.android.e2e.display.support.FixedBidGridObservation;
import atf.android.e2e.driver.AndroidUiDriver;
import atf.android.e2e.driver.AndroidUiDriver.Bounds;
import atf.android.e2e.support.AndroidUiFlowTrace;
import atf.reporting.contract.AtfAssertion;
import atf.reporting.contract.AtfGherkinKeyword;
import atf.reporting.contract.AtfReportStatus;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Verifies the hand, bids and table geometry before navigation. */
final class SixPlayerBiddingCheck {
    private static final String PLACE_BID = "Place bid";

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
        var targets = FixedBidGridObservation.read(ui, bidding, boardBounds);
        boolean allBidsReachable = !targets.scrolls() && targets.bids().size() == expectedBids.size()
                && new LinkedHashSet<>(targets.bids()).equals(expectedBids);
        String selectedLast = FixedBidGridObservation.select(ui, bidding, expectedBids.getLast());
        String selectedFirst = FixedBidGridObservation.select(ui, selectedLast, expectedBids.getFirst());
        boolean gridAndConfirmationFixed = bidAnchors(ui, selectedLast).equals(anchors)
                && bidAnchors(ui, selectedFirst).equals(anchors)
                && FixedBidGridObservation.read(ui, selectedLast, boardBounds).equals(targets)
                && FixedBidGridObservation.read(ui, selectedFirst, boardBounds).equals(targets);
        List<Bounds> choiceBounds = targets.bounds();
        int minimumBidWidth = choiceBounds.stream().mapToInt(bounds -> width(bounds)).min().orElse(0);
        int minimumBidHeight = choiceBounds.stream().mapToInt(bounds -> height(bounds)).min().orElse(0);
        boolean choiceTargetsFit = targets.independentTargets(densityScale);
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
                && biddingControlBounds.stream().allMatch(control -> contains(boardBounds, control))
                && choiceBounds.stream().noneMatch(choice -> overlaps(choice, submitBounds));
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
        boolean inlineConfirmation = !choiceBounds.isEmpty()
                && choiceBounds.stream().allMatch(choice -> choice.right() <= submitBounds.left());
        boolean centeredConfirmationBelow = !choiceBounds.isEmpty()
                && choiceBounds.stream().allMatch(choice -> choice.bottom() <= submitBounds.top())
                && Math.abs(centerX(submitBounds) - tableCenterX) <= 1;
        boolean confirmationFits = actionAnchoredAboveHand && (inlineConfirmation || centeredConfirmationBelow);
        int bidTop = biddingControlBounds.stream().mapToInt(Bounds::top).min().orElseThrow();
        int bidBottom = biddingControlBounds.stream().mapToInt(Bounds::bottom).max().orElseThrow();
        boolean compactRows = compactSeatRows(anchors, bidTop, bidBottom, humanSeat);
        boolean roomyOval = seatBounds.size() == 6 && humanSeatIsSouth
                && northSeats == 1 && upperFlankSeats == 2 && lowerFlankSeats == 2;
        boolean seatLayoutMatches = compactRows || (!inlineConfirmation && roomyOval);
        assertTrue(
                oneRow,
                "Expected all eight hand cards on one row; visible bottom-row cards="
                        + handLabels);
        assertTrue(
                allBidsReachable,
                "Reached choices differ from the legal bid set " + expectedBids + "; actual=" + targets.bids());
        assertTrue(gridAndConfirmationFixed, "The first and last bids must preserve the board and confirmation bounds");
        assertTrue(
                choiceTargetsFit,
                "Bid choices overlap or fall below the compact minimum: " + choiceBounds);
        assertTrue(
                submitBidIsDiscreetAndAccessible,
                "Place bid should stay compact (119 dp wide) with a 48 dp touch height: "
                        + submitBidSize);
        assertTrue(
                confirmationFits,
                "Place bid should sit beside or centered below the grid and above the fixed hand row: submit="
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
                "Six player seats must fit the compact two-row layout or roomy oval: " + seatPositions);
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
                "Inspect the hand and every legal choice in the fixed bid grid",
                "Eight cards on one row; every legal choice immediately reachable; fixed confirmation above the hand",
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
                                inlineConfirmation ? "NW/N/NE above the bid controls; SW/S/SE below" : "N; NW/NE; SW/SE; S",
                                seatPositions.toString(),
                                seatLayoutMatches),
                        new AtfAssertion(
                                "Bidding controls stay clear of player seats",
                                "0 intersections (1 px bounds tolerance)",
                                "intersections=" + biddingSeatOverlaps,
                                biddingControlsAvoidSeats),
                        new AtfAssertion(
                                "All legal bids fit the fixed grid without scrolling",
                                expectedBids.toString(),
                                targets.bids().toString(),
                                allBidsReachable),
                        new AtfAssertion(
                                "Selecting the first and last bids preserves the grid and confirmation",
                                "fixed board, hand, confirmation and every choice",
                                "fixed=" + gridAndConfirmationFixed,
                                gridAndConfirmationFixed),
                        new AtfAssertion(
                                "The numbered choices have independent compact hit targets",
                                "17 dp minimum with no overlap",
                                "minimum="
                                        + minimumBidWidth
                                        + "x"
                                        + minimumBidHeight
                                        + " px; density="
                                        + String.format(
                                                java.util.Locale.ROOT, "%.2f", densityScale),
                                choiceTargetsFit),
                        new AtfAssertion(
                                "Place bid is compact without shrinking its hit target",
                                "119 dp wide; >=48 dp high",
                                submitBidSize.toString() + " px at density " + densityScale,
                                submitBidIsDiscreetAndAccessible),
                        new AtfAssertion(
                                "Place bid fits beside or centered below the grid and above the hand",
                                "inline or centered below, with the submit bottom above the hand",
                                "inline=" + inlineConfirmation + "; centered below=" + centeredConfirmationBelow
                                        + "; submit bottom=" + submitBounds.bottom() + "; hand top=" + handBounds.top(),
                                confirmationFits),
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

    private static boolean compactSeatRows(BidAnchors anchors, int bidTop, int bidBottom, Bounds humanSeat) {
        List<Bounds> above = anchors.seats().stream().filter(seat -> seat.bottom() <= bidTop).toList();
        List<Bounds> below = anchors.seats().stream().filter(seat -> seat.top() >= bidBottom).toList();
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

}
