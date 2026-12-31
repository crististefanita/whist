package atf.android.e2e.gameplay.presentation.fan;

import static atf.android.e2e.display.profile.ResponsiveDisplayProfile.HAND_CARD_FACE_HEIGHT_DP;
import static atf.android.e2e.display.profile.ResponsiveDisplayProfile.HAND_CARD_FACE_WIDTH_DP;
import static atf.android.e2e.display.support.GameplayDisplay.effectiveDensityScale;
import static atf.android.e2e.display.support.ScreenGeometry.centerX;
import static atf.android.e2e.display.support.ScreenGeometry.centerY;
import static atf.android.e2e.display.support.ScreenGeometry.height;
import static atf.android.e2e.display.support.ScreenGeometry.width;
import static atf.android.e2e.support.flow.UiFlowCheckpoint.checkpoint;
import static atf.android.e2e.support.flow.WhistLabScenario.PACKAGE;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import atf.android.AdbClient;
import atf.android.e2e.display.flow.responsive.ThirteenCardHandScroll;
import atf.android.e2e.driver.AndroidUiDriver;
import atf.android.e2e.support.AndroidUiFlowTrace;
import atf.reporting.contract.AtfAssertion;
import atf.reporting.contract.AtfGherkinKeyword;
import atf.reporting.contract.AtfReportStatus;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** Prepares the deterministic hand and verifies geometry before a tap. */
final class FanSetupPhase {
    record InitialState(String hierarchy, AndroidUiDriver.Bounds humanSeat) {}

    private FanSetupPhase() {}

    static InitialState open(AdbClient adb, AndroidUiDriver ui, AndroidUiFlowTrace trace, List<Path> evidence,
            List<AtfAssertion> assertions) throws Exception {
        long started = System.nanoTime();
        String before =
                ui.restartToActivity(
                        PACKAGE,
                        ".MainActivity",
                        "--ez",
                        "debug_hand_fan_fixture",
                        "true",
                        "--ez",
                        "debug_hold_ai_turns",
                        "true",
                        "--es",
                        "debug_language",
                        "EN");
        before = ui.awaitDescriptionContaining("Your hand, 13 cards.", Duration.ofSeconds(12));
        AndroidUiDriver.Bounds handBoundsBefore =
                ui.boundsForDescription(
                        before, "Your hand, 13 cards.", "android.widget.HorizontalScrollView");
        String trumpDescription =
                ui.descriptions(before).stream()
                        .filter(value -> value.startsWith("Trump"))
                        .findFirst()
                        .orElse("");
        boolean suitOnlyTrumpIsExplicit =
                ui.hasText(before, "♠")
                        && !ui.hasText(before, "NO TURNED CARD")
                        && trumpDescription.startsWith("Trump suit only, no turned card: ");
        boolean identityAndTrump =
                ui.hasText(before, "Whist · Descending") && suitOnlyTrumpIsExplicit;
        boolean seatSignalsAreVisible =
                ui.hasText(before, "PLAY NOW")
                        && ui.hasDescriptionContaining(before, ". Bid 0")
                        && ui.hasDescriptionContaining(before, ". Tricks won 0");
        AndroidUiDriver.Bounds playingSurfaceBefore =
                ui.boundsForDescription(before, "Playing surface");
        AndroidUiDriver.Bounds gamePanelBefore =
                ui.boundsForDescription(before, "Game table, 4 players.");
        double presentationCenterY =
                (playingSurfaceBefore.top() + handBoundsBefore.bottom()) / 2.0;
        double gamePanelCenterY = centerY(gamePanelBefore);
        double verticalBalanceTolerance = height(playingSurfaceBefore) * 0.08;
        boolean tableAndHandVerticallyBalanced =
                Math.abs(presentationCenterY - gamePanelCenterY) <= verticalBalanceTolerance;
        AndroidUiDriver.Bounds humanSeatBefore =
                ui.boundsForDescriptionContaining(before, "You. ");
        String tableSnapshot = before;
        List<AndroidUiDriver.Bounds> fourPlayerSeats =
                ui.descriptions(before).stream()
                        .filter(value -> value.contains(". Bid ") && value.contains(". Score "))
                        .map(
                                description -> {
                                    try {
                                        return ui.boundsForDescription(
                                                tableSnapshot, description);
                                    } catch (Exception failure) {
                                        throw new IllegalStateException(failure);
                                    }
                                })
                        .toList();
        double fourPlayerCenterX =
                playingSurfaceBefore.left() + width(playingSurfaceBefore) / 2.0;
        boolean humanSeatIsSouth =
                Math.abs(centerX(humanSeatBefore) - fourPlayerCenterX)
                                <= width(playingSurfaceBefore) * 0.16
                        && (humanSeatBefore.top() - playingSurfaceBefore.top())
                                >= height(playingSurfaceBefore) * 0.78;
        long northSeats =
                fourPlayerSeats.stream()
                        .filter(
                                bounds ->
                                        (bounds.top() - playingSurfaceBefore.top())
                                                        <= height(playingSurfaceBefore) * 0.12
                                                && Math.abs(centerX(bounds) - fourPlayerCenterX)
                                                        <= width(playingSurfaceBefore) * 0.16)
                        .count();
        long westSeats =
                fourPlayerSeats.stream()
                        .filter(
                                bounds -> {
                                    double x =
                                            (centerX(bounds) - playingSurfaceBefore.left())
                                                    / (double) width(playingSurfaceBefore);
                                    double y =
                                            (bounds.top() - playingSurfaceBefore.top())
                                                    / (double) height(playingSurfaceBefore);
                                    return x <= 0.32 && y >= 0.30 && y <= 0.65;
                                })
                        .count();
        long eastSeats =
                fourPlayerSeats.stream()
                        .filter(
                                bounds -> {
                                    double x =
                                            (centerX(bounds) - playingSurfaceBefore.left())
                                                    / (double) width(playingSurfaceBefore);
                                    double y =
                                            (bounds.top() - playingSurfaceBefore.top())
                                                    / (double) height(playingSurfaceBefore);
                                    return x >= 0.68 && y >= 0.30 && y <= 0.65;
                                })
                        .count();
        boolean fourPlayerMockRingRendered =
                fourPlayerSeats.size() == 4
                        && humanSeatIsSouth
                        && northSeats == 1
                        && westSeats == 1
                        && eastSeats == 1;
        assertions.add(
                new AtfAssertion(
                        "Variant and trump stay visible in the header",
                        "Whist · Descending; trump tile",
                        (ui.hasText(before, "Whist · Descending")
                                        ? "Whist · Descending; "
                                        : "variant missing; ")
                                + trumpDescription,
                        identityAndTrump));
        assertions.add(
                new AtfAssertion(
                        "A full-deck hand shows the trump suit without a redundant status footer",
                        "♠ visible; full accessible suit identity; no status footer",
                        "suit=" + ui.hasText(before, "♠") + "; redundant footer="
                                + ui.hasText(before, "NO TURNED CARD")
                                + "; "
                                + trumpDescription,
                        suitOnlyTrumpIsExplicit));
        assertions.add(
                new AtfAssertion(
                        "Turn badge and seat bid/result stay visible",
                        "PLAY NOW; Bid 0; Won 0",
                        "PLAY NOW="
                                + ui.hasText(before, "PLAY NOW")
                                + "; Bid 0="
                                + ui.hasDescriptionContaining(before, ". Bid 0")
                                + "; Won 0="
                                + ui.hasDescriptionContaining(before, ". Tricks won 0"),
                        seatSignalsAreVisible));
        assertions.add(
                new AtfAssertion(
                        "Four player seats follow the approved oval",
                        "4 seats; N/W/E/S",
                        "seats="
                                + fourPlayerSeats.size()
                                + "; N="
                                + northSeats
                                + "; W="
                                + westSeats
                                + "; E="
                                + eastSeats
                                + "; south="
                                + humanSeatIsSouth,
                        fourPlayerMockRingRendered));
        assertions.add(
                new AtfAssertion(
                        "Table and hand are vertically balanced in the game viewport",
                        "surface-to-hand center within "
                                + Math.round(verticalBalanceTolerance)
                                + " px of panel center",
                        "center delta="
                                + Math.round(Math.abs(presentationCenterY - gamePanelCenterY))
                                + " px; limit="
                                + Math.round(verticalBalanceTolerance)
                                + " px",
                        tableAndHandVerticallyBalanced));
        double density = effectiveDensityScale(adb.run("shell", "wm", "density").output());
        int faceHeight = (int) Math.round(HAND_CARD_FACE_HEIGHT_DP * density);
        int faceWidth = (int) Math.round(HAND_CARD_FACE_WIDTH_DP * density);
        Set<String> legalCards = new LinkedHashSet<>();
        var terminalFace = new ThirteenCardHandScroll.TerminalFace("10♦", faceWidth);
        ThirteenCardHandScroll.inspect(adb, ui, before, faceHeight, terminalFace,
                "whist-lab-thirteen-card-fan-before-play", Set.of(), (view, capture, checks) -> {
                    Path hierarchy = capture.stream()
                            .filter(path -> path.toString().endsWith(".xml"))
                            .findFirst().orElseThrow();
                    legalCards.addAll(ui.legalCardDescriptions(Files.readString(hierarchy)));
                    evidence.addAll(capture);
                    var recorded = new ArrayList<>(checks);
                    if (view == 1) recorded.addAll(assertions);
                    boolean passed = recorded.stream().allMatch(AtfAssertion::passed);
                    checkpoint(trace, "SETUP",
                            view == 1 ? AtfGherkinKeyword.GIVEN : AtfGherkinKeyword.WHEN,
                            "Inspect the thirteen-card hand, view " + view,
                            "debug_hand_fan_fixture; AI turns held", capture,
                            "capture the hand and table inside the same viewport",
                            "one readable row; every card reachable; fixed seats and table",
                            legalCards.size() + " distinct legal cards observed",
                            Duration.ofNanos(System.nanoTime() - started).toMillis(),
                            recorded, passed ? AtfReportStatus.PASS : AtfReportStatus.FAIL);
                    assertions.addAll(checks);
                    for (AtfAssertion check : recorded) {
                        assertTrue(check.passed(), check.name() + ": " + check.actual());
                    }
                });
        assertEquals(13, legalCards.size(),
                "Expected thirteen distinct clickable cards across hand views: " + legalCards);
        trace.beginPhase("TEST BODY");
        return new InitialState(ui.dump(), humanSeatBefore);
    }
}
