package atf.android.e2e.gameplay.presentation;

import static atf.android.e2e.display.flow.responsive.ResponsiveEvidence.checkCaptureSize;
import static atf.android.e2e.display.flow.responsive.ResponsiveEvidence.publishCheckpoint;
import static atf.android.e2e.display.support.GameplayDisplay.effectiveDensityScale;
import static atf.android.e2e.display.support.GameplayDisplay.effectiveDisplaySize;
import static atf.android.e2e.display.support.GameplayDisplay.overrideDisplay;
import static atf.android.e2e.display.support.GameplayGeometry.overlaps;
import static atf.android.e2e.display.support.ResponsiveGeometry.contains;
import static atf.android.e2e.display.support.ScreenGeometry.height;
import static atf.android.e2e.display.support.ScreenGeometry.width;
import static atf.android.e2e.support.flow.UiFlowCheckpoint.checkpoint;
import static atf.android.e2e.support.flow.WhistLabScenario.PACKAGE;
import static org.junit.jupiter.api.Assertions.assertTrue;
import atf.android.AdbClient;
import atf.android.e2e.display.flow.responsive.ThirteenCardHandScroll;
import atf.android.e2e.display.profile.ResponsiveDisplayProfile;
import atf.android.e2e.display.support.GameplayDisplay.DisplayProfile;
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

/** Verifies one thirteen-card bidding configuration. */
final class ThirteenCardBiddingCheck {
    private static final String HAND = "Your hand, 13 cards.";
    private static final String SUBMIT = "Place bid";
    private static final String BOARD = "Playing surface";
    private static final String BIDDING_CAPTURE = "whist-lab-thirteen-card-bidding-";
    private static final int MAX_STRIP_SWIPES = 24;

    private ThirteenCardBiddingCheck() {}

    static void run(AdbClient adb, AndroidUiDriver ui, AndroidUiFlowTrace trace, List<Path> evidence,
            DisplayProfile profile, int index, int physicalCaptureWidth, int physicalCaptureHeight) throws Exception {
        long started = System.nanoTime();
        overrideDisplay(adb, ui, profile);
        String home =
                ui.restartToActivity(
                        PACKAGE, ".MainActivity", "--es", "debug_language", "EN");
        assertTrue(ui.hasText(home, "New game"), "Home did not open at " + profile.name());
        ui.tapText("New game");
        ui.awaitText("Players", Duration.ofSeconds(12));
        ui.selectNamedSpinnerOption("player-count", "4");
        ui.selectNamedSpinnerOption("game-type", "Descending");
        String setup = ui.awaitText("Players", Duration.ofSeconds(10));
        String selectedPlayers = ui.spinnerValue(setup, "Players");
        String selectedMode = ui.spinnerValue(setup, "Game type");
        assertTrue(
                selectedPlayers.equals("4") && selectedMode.equals("Descending"),
                "The 13-card deal requires 4 players and Descending at "
                        + profile.name()
                        + "; observed "
                        + selectedPlayers
                        + "/"
                        + selectedMode);
        ui.revealText("Start game");
        setup = ui.awaitText("Start game", Duration.ofSeconds(10));
        ui.tapText("Start game");
        ui.awaitText(SUBMIT, Duration.ofSeconds(20));
        ui.awaitDescriptionContaining(HAND, Duration.ofSeconds(10));
        String captureKey = BIDDING_CAPTURE + profile.fileKey();
        List<Path> checkpointEvidence = new ArrayList<>();
        String bidding = captureHierarchy(ui, captureKey, checkpointEvidence);

        BidAnchors anchors = anchors(ui, bidding);
        Bounds handBounds = anchors.hand();
        Bounds submitBounds = anchors.submit();
        Bounds boardBounds = anchors.board();
        List<Bounds> seats = anchors.seats();
        double densityScale = effectiveDensityScale(adb.run("shell", "wm", "density").output());
        List<Integer> expectedBids = java.util.stream.IntStream.rangeClosed(0, 13).boxed().toList();
        Optional<Bounds> strip = bidStrip(bidding, anchors);
        BidStripScan scan = strip.isPresent()
                ? inspectBidStrip(adb, ui, bidding, strip.orElseThrow(), anchors, expectedBids, densityScale,
                        captureKey, checkpointEvidence)
                : inspectBidGrid(ui, bidding);
        evidence.addAll(checkpointEvidence);
        boolean allBidsAccessible = scan.bids().size() == expectedBids.size()
                && new LinkedHashSet<>(scan.bids()).equals(new LinkedHashSet<>(expectedBids));
        List<Bounds> bidBounds = scan.bounds();
        int minimumBidWidth = bidBounds.stream().mapToInt(bid -> width(bid)).min().orElse(0);
        int minimumBidHeight = bidBounds.stream().mapToInt(bid -> height(bid)).min().orElse(0);
        boolean bidTargetsRemainAccessible = allBidsAccessible
                && minimumBidWidth >= Math.round(48 * densityScale * 0.95)
                && minimumBidHeight >= Math.round(48 * densityScale * 0.95);
        AndroidUiDriver.ElementSize submitSize = ui.buttonSize(bidding, SUBMIT);
        boolean submitRemainsCompact =
                Math.abs(submitSize.widthPixels() - Math.round(119 * densityScale)) <= 1
                        && submitSize.heightPixels() >= Math.round(48 * densityScale * 0.95);
        boolean seatsFit = seats.size() == 4 && seats.stream().allMatch(seat -> contains(boardBounds, seat));
        var controls = java.util.stream.Stream.concat(bidBounds.stream(), java.util.stream.Stream.of(submitBounds))
                .toList();
        boolean allControlsInsideTable = controls.stream().allMatch(control -> contains(boardBounds, control));
        boolean controlsAvoidSeats = controls.stream()
                .noneMatch(control -> seats.stream().anyMatch(seat -> overlaps(control, seat)))
                && strip.filter(bounds -> seats.stream().anyMatch(seat -> overlaps(bounds, seat))).isEmpty();
        boolean submitAboveHand = submitBounds.bottom() < handBounds.top();
        boolean headerVisible =
                ui.hasText(bidding, "Whist · Descending")
                        && ui.hasText(bidding, "TRUMP")
                        && ui.hasText(bidding, "♠")
                        && !ui.hasText(bidding, "NO TURNED CARD")
                        && ui.hasDescriptionContaining(bidding, "Trump suit only, no turned card: spades");
        Path screenshot =
                checkpointEvidence.stream()
                        .filter(
                                path ->
                                        path.toString()
                                                .toLowerCase(java.util.Locale.ROOT)
                                                .endsWith(".png"))
                        .findFirst()
                        .orElseThrow();
        java.awt.image.BufferedImage captured =
                javax.imageio.ImageIO.read(screenshot.toFile());
        boolean fullResolutionCapture =
                captured != null
                        && physicalCaptureWidth > 0
                        && captured.getWidth() == physicalCaptureWidth
                        && captured.getHeight() == physicalCaptureHeight;
        String displayOutput = adb.run("shell", "wm", "size").output().trim();
        boolean logicalDisplayApplied =
                (profile.width() + "x" + profile.height())
                        .equals(effectiveDisplaySize(displayOutput));
        boolean densityApplied = Math.abs(densityScale * 160 - profile.density()) < 0.01;
        String diagnostic =
                "profile="
                        + profile.name()
                        + "; display="
                        + displayOutput
                        + "; logicalProfileApplied="
                        + logicalDisplayApplied
                        + "; hand bounds="
                        + handBounds
                        + "; bid values="
                        + scan.bids()
                        + "; layout="
                        + (strip.isPresent() ? "horizontal strip" : "grid")
                        + "; bid bounds="
                        + bidBounds
                        + "; submit="
                        + submitBounds
                        + "; seats="
                        + seats
                        + "; table="
                        + boardBounds
                        + "; physicalScreenshot="
                        + (captured == null
                                ? "unreadable"
                                : captured.getWidth() + "x" + captured.getHeight());
        boolean profilePass =
                allBidsAccessible
                        && scan.fixed()
                        && scan.returned()
                        && bidTargetsRemainAccessible
                        && submitRemainsCompact
                        && submitAboveHand
                        && seatsFit
                        && allControlsInsideTable
                        && controlsAvoidSeats
                        && headerVisible
                        && logicalDisplayApplied
                        && densityApplied
                        && fullResolutionCapture;
        checkpoint(
                trace,
                "TEST BODY",
                index == 0 ? AtfGherkinKeyword.GIVEN : AtfGherkinKeyword.AND,
                "Show and audit the bidding table for a thirteen-card hand at " + profile.name(),
                "Four-player Descending · hand 13 · legal bids 0–13",
                checkpointEvidence,
                "Inspect the bid controls, fixed player seats, header and physical display capture",
                "Bids 0–13 can be fully exposed; targets and seat geometry stay within the table",
                diagnostic,
                Duration.ofNanos(System.nanoTime() - started).toMillis(),
                List.of(
                        new AtfAssertion(
                                strip.isPresent() ? "The complete bid strip is reachable" : "The entire bid grid fits",
                                "0 through 13 fully visible", scan.bids().toString(), allBidsAccessible),
                        new AtfAssertion(
                                "Bid strip restores its initial position with fixed table geometry",
                                "Fixed Confirm, seats, table and hand; return to bid 0 within the strip",
                                strip.isPresent() ? "fixed=" + scan.fixed() + "; returned=" + scan.returned()
                                        : "Grid uses no horizontal strip",
                                scan.fixed() && scan.returned()),
                        new AtfAssertion(
                                "All bid choices preserve 48 dp hit targets",
                                "minimum 48 dp",
                                minimumBidWidth
                                        + "x"
                                        + minimumBidHeight
                                        + " px; density="
                                        + String.format(
                                                java.util.Locale.ROOT,
                                                "%.2f",
                                                densityScale),
                                bidTargetsRemainAccessible),
                        new AtfAssertion(
                                "Seat and bid geometry stays clear inside the table",
                                "four seats; controls inside bounds; zero overlaps",
                                "seats="
                                        + seats.size()
                                        + "; controlsInside="
                                        + allControlsInsideTable
                                        + "; overlaps="
                                        + (controlsAvoidSeats ? 0 : 1),
                                seatsFit && allControlsInsideTable && controlsAvoidSeats),
                        new AtfAssertion(
                                "Place bid stays compact and above the hand",
                                "119 dp wide; >=48 dp high; above hand",
                                submitSize.widthPixels()
                                        + "x"
                                        + submitSize.heightPixels()
                                        + " px; above="
                                        + submitAboveHand,
                                submitRemainsCompact && submitAboveHand),
                        new AtfAssertion(
                                "Variant and trump stay visible",
                                "Whist · Descending; TRUMP; ♠; full accessible trump identity; no status footer",
                                "variant/trump=" + headerVisible,
                                headerVisible),
                        new AtfAssertion(
                                "Requested logical display and density are effective",
                                profile.width()
                                        + "x"
                                        + profile.height()
                                        + "; "
                                        + profile.density()
                                        + " dpi",
                                effectiveDisplaySize(displayOutput)
                                        + "; "
                                        + Math.round(densityScale * 160)
                                        + " dpi",
                                logicalDisplayApplied && densityApplied),
                        new AtfAssertion(
                                "Report image preserves the complete display resolution",
                                "physical "
                                        + physicalCaptureWidth
                                        + "x"
                                        + physicalCaptureHeight
                                        + "; logical "
                                        + profile.width()
                                        + "x"
                                        + profile.height(),
                                captured == null
                                        ? "unreadable"
                                        : captured.getWidth() + "x" + captured.getHeight(),
                                fullResolutionCapture)),
                profilePass ? AtfReportStatus.PASS : AtfReportStatus.FAIL);
        assertTrue(
                allBidsAccessible && scan.fixed() && scan.returned(),
                "The complete 0–13 bid domain and stable anchors could not be verified at "
                        + profile.name() + "; " + diagnostic + "; fixed=" + scan.fixed()
                        + "; returned=" + scan.returned());
        assertTrue(
                bidTargetsRemainAccessible,
                "A bid target is below 48 dp at "
                        + profile.name()
                        + "; min="
                        + minimumBidWidth
                        + "x"
                        + minimumBidHeight
                        + " px; density="
                        + densityScale);
        assertTrue(
                submitRemainsCompact && submitAboveHand,
                "Place bid must be compact, accessible, and above the 13-card hand at "
                        + profile.name()
                        + "; bounds="
                        + submitBounds
                        + "; size="
                        + submitSize
                        + "; hand="
                        + handBounds);
        assertTrue(
                seatsFit && allControlsInsideTable && controlsAvoidSeats,
                "13-card bid controls or seats escape/overlap the table at "
                        + profile.name()
                        + "; seats="
                        + seats
                        + "; bids="
                        + bidBounds
                        + "; submit="
                        + submitBounds
                        + "; table="
                        + boardBounds);
        assertTrue(
                headerVisible,
                "Game variant or trump is missing at "
                        + profile.name()
                        + "; labels="
                        + ui.texts(bidding));
        assertTrue(
                logicalDisplayApplied && densityApplied,
                "Requested display profile was not applied: "
                        + profile.name()
                        + "; "
                        + displayOutput
                        + "; density="
                        + densityScale * 160);
        assertTrue(
                fullResolutionCapture,
                "Checkpoint PNG is not full-display for "
                        + profile.name()
                        + "; actual="
                        + (captured == null
                                ? "unreadable"
                                : captured.getWidth() + "x" + captured.getHeight()));

        int faceHeight = (int) Math.round(ResponsiveDisplayProfile.HAND_CARD_FACE_HEIGHT_DP * densityScale);
        var captureProfile = new ResponsiveDisplayProfile(profile.width(), profile.height(), profile.density());
        ThirteenCardHandScroll.inspect(adb, ui, scan.hierarchy(), faceHeight,
                "whist-lab-thirteen-card-hand-" + profile.fileKey(), Set.of(), (view, capture, checks) -> {
                    evidence.addAll(capture);
                    checkCaptureSize(adb, capture, captureProfile, checks);
                    publishCheckpoint(ui, trace, captureProfile, "Inspect the thirteen-card hand, view " + view,
                            capture, checks);
                });
    }

    private record BidAnchors(Bounds board, Bounds hand, Bounds submit, List<Bounds> seats) {}

    private record BidStripScan(List<Integer> bids, List<Bounds> bounds, boolean fixed, boolean returned,
            String hierarchy) {}

    private static BidAnchors anchors(AndroidUiDriver ui, String xml) throws Exception {
        var board = ui.boundsForDescription(xml, BOARD);
        var hand = ui.boundsForDescription(xml, HAND, "android.widget.HorizontalScrollView");
        var submit = ui.boundsForText(xml, SUBMIT);
        List<Bounds> seats = new ArrayList<>();
        for (String description : ui.descriptions(xml)) {
            if (description.contains(". Bid ") && description.contains(". Score ")) {
                seats.add(ui.boundsForDescription(xml, description));
            }
        }
        return new BidAnchors(board, hand, submit, List.copyOf(seats));
    }

    private static Optional<Bounds> bidStrip(String xml, BidAnchors anchors) throws Exception {
        for (var node : HierarchyDocument.nodes(xml)) {
            if (!node.className().equals("android.widget.HorizontalScrollView") || !node.scrollable()) continue;
            var strip = HierarchyDocument.toBounds(node.bounds());
            if (contains(anchors.board(), strip) && strip.right() <= anchors.submit().left()
                    && strip.top() <= anchors.submit().top() && strip.bottom() >= anchors.submit().bottom()) {
                return Optional.of(strip);
            }
        }
        return Optional.empty();
    }

    private static BidStripScan inspectBidGrid(AndroidUiDriver ui, String xml) throws Exception {
        List<Integer> visible = ui.numericButtonValues(xml);
        List<Bounds> bounds = new ArrayList<>();
        for (int bid : visible) bounds.add(ui.buttonBounds(xml, Integer.toString(bid)));
        return new BidStripScan(visible, bounds, true, true, xml);
    }

    private static BidStripScan inspectBidStrip(AdbClient adb, AndroidUiDriver ui, String initial, Bounds strip,
            BidAnchors anchors, List<Integer> expected, double density, String key, List<Path> evidence)
            throws Exception {
        Map<Integer, Bounds> witnessed = new LinkedHashMap<>();
        boolean fixed = true;
        String xml = initial;
        int first = expected.getFirst(), last = expected.getLast();
        int fullTarget = (int) Math.round(48 * density);
        for (int swipe = 0; swipe < MAX_STRIP_SWIPES && !fullBids(xml, strip, fullTarget).containsKey(first); swipe++) {
            xml = swipeStrip(adb, ui, strip, false);
            fixed &= fixedStrip(ui, xml, anchors, strip);
        }
        if (!xml.equals(initial)) xml = captureHierarchy(ui, key + "-strip-start", evidence);
        fixed &= fixedStrip(ui, xml, anchors, strip);
        Map<Integer, Bounds> start = fullBids(xml, strip, fullTarget);
        witnessed.putAll(start);
        for (int swipe = 0; swipe < MAX_STRIP_SWIPES && !witnessed.containsKey(last); swipe++) {
            xml = swipeStrip(adb, ui, strip, true);
            fixed &= fixedStrip(ui, xml, anchors, strip);
            witnessed.putAll(fullBids(xml, strip, fullTarget));
        }
        xml = captureHierarchy(ui, key + "-strip-end", evidence);
        fixed &= fixedStrip(ui, xml, anchors, strip);
        witnessed.putAll(fullBids(xml, strip, fullTarget));
        for (int swipe = 0; swipe < MAX_STRIP_SWIPES && !start.equals(fullBids(xml, strip, fullTarget)); swipe++) {
            xml = swipeStrip(adb, ui, strip, false);
            fixed &= fixedStrip(ui, xml, anchors, strip);
        }
        xml = captureHierarchy(ui, key + "-strip-return", evidence);
        fixed &= fixedStrip(ui, xml, anchors, strip);
        boolean returned = start.containsKey(first) && start.equals(fullBids(xml, strip, fullTarget));
        return new BidStripScan(witnessed.keySet().stream().sorted().toList(), List.copyOf(witnessed.values()),
                fixed, returned, xml);
    }

    private static Map<Integer, Bounds> fullBids(String xml, Bounds strip, int target) throws Exception {
        Map<Integer, Bounds> bids = new LinkedHashMap<>();
        for (var node : HierarchyDocument.nodes(xml)) {
            if (!node.className().equals("android.widget.Button") || !node.text().matches("[0-9]{1,2}")) continue;
            var button = HierarchyDocument.toBounds(node.bounds());
            if (contains(strip, button) && width(button) >= target && height(button) >= target) {
                bids.put(Integer.parseInt(node.text()), button);
            }
        }
        return bids;
    }

    private static boolean fixedStrip(AndroidUiDriver ui, String xml, BidAnchors expected, Bounds strip)
            throws Exception {
        BidAnchors current = anchors(ui, xml);
        return expected.equals(current) && bidStrip(xml, current).filter(strip::equals).isPresent();
    }

    private static String swipeStrip(AdbClient adb, AndroidUiDriver ui, Bounds strip, boolean forward) throws Exception {
        int left = strip.left() + width(strip) / 4;
        int right = strip.right() - width(strip) / 4;
        int y = strip.top() + height(strip) / 2;
        long started = System.nanoTime();
        adb.run("shell", "input", "swipe", Integer.toString(forward ? right : left), Integer.toString(y),
                Integer.toString(forward ? left : right), Integer.toString(y), "450").requireSuccess();
        ui.recordAction("Swipe", "Bid strip", forward ? "Expose higher bids" : "Return to the first bid",
                "Horizontal gesture accepted", Duration.ofNanos(System.nanoTime() - started).toMillis(),
                AtfReportStatus.PASS);
        return ui.dump();
    }

    private static String captureHierarchy(AndroidUiDriver ui, String key, List<Path> evidence) throws Exception {
        List<Path> capture = ui.capture(key);
        evidence.addAll(capture);
        return Files.readString(capture.stream().filter(path -> path.toString().endsWith(".xml"))
                .findFirst().orElseThrow());
    }
}
