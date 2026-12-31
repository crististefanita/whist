package atf.android.e2e.display.flow.responsive;

import static atf.android.e2e.display.flow.responsive.ResponsiveEvidence.check;
import static atf.android.e2e.display.flow.responsive.ResponsiveTableState.seatBounds;
import static atf.android.e2e.display.support.ResponsiveGeometry.box;
import static atf.android.e2e.display.support.ResponsiveGeometry.contains;

import atf.android.AdbClient;
import atf.android.e2e.display.support.ScreenGeometry;
import atf.android.e2e.driver.AndroidUiDriver;
import atf.android.e2e.driver.hierarchy.HierarchyDocument;
import atf.android.whist.evidence.HandIndexAudit;
import atf.reporting.contract.AtfAssertion;
import atf.reporting.contract.AtfReportStatus;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import javax.imageio.ImageIO;

/** Audits the full hand through paired snapshots taken inside a bounded horizontal sweep. */
public final class ThirteenCardHandScroll {
    private static final String HAND = "Your hand, 13 cards.";
    private static final int LAST_VIEW = 4;

    private ThirteenCardHandScroll() {}

    @FunctionalInterface
    public interface Checkpoint {
        void record(int view, List<Path> capture, List<AtfAssertion> checks) throws Exception;
    }

    public record TerminalFace(String label, int width) {}

    public static void inspect(AdbClient adb, AndroidUiDriver ui, String initial, int expectedFaceHeight,
            String capturePrefix, Set<String> requiredCards, Checkpoint observer) throws Exception {
        inspect(adb, ui, initial, expectedFaceHeight, null, capturePrefix, requiredCards, observer);
    }

    public static void inspect(AdbClient adb, AndroidUiDriver ui, String initial, int expectedFaceHeight,
            TerminalFace terminalFace, String capturePrefix, Set<String> requiredCards,
            Checkpoint observer) throws Exception {
        var viewport = ui.boundsForDescription(initial, HAND);
        var board = ui.boundsForDescription(initial, "Playing surface");
        var seats = seatBounds(ui, initial);
        int[] display = AndroidUiDriver.displayDimensions(adb.run("shell", "wm", "size").output());
        Set<String> audited = new LinkedHashSet<>();
        Set<Integer> baselines = new LinkedHashSet<>();
        boolean terminalFaceSeen = terminalFace == null;
        for (int page = 0; page <= LAST_VIEW; page++) {
            if (page > 0) scrollHand(adb, ui, viewport, page > 1);
            List<Path> capture = ui.capture(capturePrefix + "-" + (page + 1));
            Path hierarchy = capture.stream().filter(path -> path.toString().endsWith(".xml"))
                    .findFirst().orElseThrow();
            Path screenshot = capture.stream().filter(path -> path.toString().endsWith(".png"))
                    .findFirst().orElseThrow();
            String xml = Files.readString(hierarchy);
            BufferedImage image = ImageIO.read(screenshot.toFile());
            var labels = Set.copyOf(ui.bottomRowCardLabels(xml));
            List<AtfAssertion> checks = new ArrayList<>();
            for (var node : HierarchyDocument.nodes(xml)) {
                if (node.text().isEmpty() || node.bounds().isEmpty()) continue;
                var index = HierarchyDocument.toBounds(node.bounds());
                if (!labels.contains(new AndroidUiDriver.CardLabel(node.text(), index.top()))
                        || !contains(viewport, index)
                        || index.right() <= index.left() || index.bottom() <= index.top()) continue;
                var face = HierarchyDocument.toBounds(node.parentBounds());
                if (Math.abs(ScreenGeometry.height(face) - expectedFaceHeight) > 1) continue;
                if (!HandIndexAudit.inspect(image, display[0], display[1], box(index), box(face)).readable()) {
                    continue;
                }
                if (audited.add(node.text())) {
                    baselines.add(index.top());
                    checks.add(check("Readable rank and suit: " + node.text(), "full-height card", true));
                }
                if (terminalFace != null && terminalFace.label().equals(node.text())
                        && contains(viewport, face) && Math.abs(ScreenGeometry.width(face) - terminalFace.width()) <= 1) {
                    terminalFaceSeen = true;
                }
            }
            checks.add(check("Hand viewport stays fixed", viewport, ui.boundsForDescription(xml, HAND)));
            checks.add(check("Playing surface stays fixed", board, ui.boundsForDescription(xml, "Playing surface")));
            checks.add(check("Seat rectangles stay fixed", seats, seatBounds(ui, xml)));
            if (!audited.isEmpty() || page == LAST_VIEW) {
                checks.add(check("Indices share one baseline", 1, baselines.size()));
            }
            if (page == 0 && audited.size() == 13) {
                var faces = ui.handCardFaceBounds(xml);
                int left = faces.stream().mapToInt(AndroidUiDriver.Bounds::left).min().orElseThrow();
                int right = faces.stream().mapToInt(AndroidUiDriver.Bounds::right).max().orElseThrow();
                double centerError = Math.abs(left + right - viewport.left() - viewport.right()) / 2.0;
                checks.add(check("Fully visible hand is centered", "within one pixel", centerError, centerError <= 1));
            }
            boolean complete = audited.size() == 13 && terminalFaceSeen;
            if (complete || page == LAST_VIEW) {
                checks.add(check("All thirteen card indices are reachable", 13, audited.size()));
                if (terminalFace != null) {
                    checks.add(check("The final face is fully visible", terminalFace.label() + " at " + terminalFace.width() + " px",
                            terminalFaceSeen));
                }
            }
            if (!requiredCards.isEmpty() && (complete || page == LAST_VIEW)) {
                checks.add(check("Required card indices are reachable", requiredCards,
                        audited.stream().filter(requiredCards::contains).collect(Collectors.toSet())));
            }
            observer.record(page + 1, capture, checks);
            if (complete) return;
        }
    }

    private static void scrollHand(AdbClient adb, AndroidUiDriver ui, AndroidUiDriver.Bounds hand,
            boolean towardEnd) throws Exception {
        int inset = (hand.right() - hand.left()) / 5;
        int left = hand.left() + inset;
        int right = hand.right() - inset;
        int y = (hand.top() + hand.bottom()) / 2;
        long started = System.nanoTime();
        adb.run("shell", "input", "swipe", Integer.toString(towardEnd ? right : left), Integer.toString(y),
                Integer.toString(towardEnd ? left : right), Integer.toString(y), "450").requireSuccess();
        ui.recordAction("Swipe", "Player hand", "Expose the " + (towardEnd ? "last" : "first") + " cards",
                "Horizontal gesture accepted", Duration.ofNanos(System.nanoTime() - started).toMillis(),
                AtfReportStatus.PASS);
    }
}
