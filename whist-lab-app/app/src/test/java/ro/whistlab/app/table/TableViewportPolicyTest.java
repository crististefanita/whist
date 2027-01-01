package ro.whistlab.app.table;

import atf.gradle.audit.input.CapturedValue;

import atf.gradle.audit.matrix.ExhaustiveMatrixChecks;

import ro.whistlab.app.bidding.BidGridMetrics;
import ro.whistlab.app.hand.HandLayoutMetrics;

import static atf.gradle.audit.assertions.GradleAssertions.*;
import org.junit.Test;

public class TableViewportPolicyTest extends atf.gradle.audit.GradleAuditedTest {
    @Test public void tallPortraitsReclaimDecorationWhenLargerTextExhaustsTheRoomyBudget() {

        atf.gradle.audit.GradleInputs.fixture("Fixture before first assertion", "declared constant 1", 818, "declared constant 2", 1f, "declared constant 3", 1.3f, "declared constant 4", 1.5f, "declared constant 5", "Only the physical short-window threshold changes card height", "declared constant 6", 70, "declared constant 7", 3, "declared constant 8", 6, "declared constant 9", 353, "declared constant 10", 42, "declared constant 11", 16, "declared constant 12", 20, "declared constant 13", 13, "declared constant 14", 90, "declared constant 15", 4, "declared constant 16", "Larger text retains the hand and all seat/action regions", "declared constant 17", true, "declared constant 18", 0, "declared constant 19", -1);
        for(float fontScale:new float[]{1.3f,1.5f}) {
            var viewport=new TableViewportPolicy(818,fontScale);
            for(int players=3;players<=6;players++) {
                var trick=TrickCardMetrics.forTable(players,353,fontScale,viewport);
                int reference=ro.whistlab.app.seat.PlayerSeatMetrics.referenceFrameHeightPx(
                        (int)Math.ceil(42*fontScale),(int)Math.ceil(16*fontScale),20);
                int seat=ro.whistlab.app.seat.PlayerSeatMetrics.arrange(reference,(int)Math.ceil(13*fontScale),3).heightPx();
                int available=818-(int)Math.ceil(90*fontScale)-HandLayoutMetrics.reservedHandHeightDp()-4;
                int minimum=TableGeometry.minimumHeight(players,seat,trick.centerHeightDp(),viewport.regionGapDp());
                assertTrue("Larger text retains the hand and all seat/action regions",minimum<=available);
                var plan=TableGeometry.arrangeDisplay(353,available,players,
                        TableLayoutMetrics.seatWidthDp(353,true),seat,trick.safeCenterWidthDp(),trick.centerHeightDp(),
                        viewport.regionGapDp(),true,TableGeometry.CenterAlignment.BALANCED);
                assertEquals("plan.seats().getFirst().bottom() must equal available", available,plan.seats().getFirst().bottom());
            }
        }
    }

    @Test public void shortWindowsReclaimDecorationAndReduceOnlyThePlayedCardFaces() {
        var compact = new TableViewportPolicy(497);
        atf.gradle.audit.GradleInputs.fixture("Whist adapter with compact shared policy", "heightDp", 497,
                "handHeightDp", HandLayoutMetrics.cardHeightDp(), "bidTargetDp", BidGridMetrics.CHOICE_TARGET_DP);
        assertEquals("The private hand keeps its original card height", 88, HandLayoutMetrics.cardHeightDp());
        assertEquals("Bidding keeps its original touch target", 48, BidGridMetrics.CHOICE_TARGET_DP);
        assertEquals("Whist consumes the neutral compact played-card height", 64,
                TrickCardMetrics.forTable(4, 353, 1f, compact).cardHeightDp());
    }

    @Test public void compactHandTrickAndEverySeatFitOneViewportWithoutIntersections() {
        var matrixChecks = new ExhaustiveMatrixChecks();
        atf.gradle.audit.GradleInputs.fixture("Exhaustive matrix scope", "scenario", "compactHandTrickAndEverySeatFitOneViewportWithoutIntersections", "expected pairs", 606);
        var viewport = new TableViewportPolicy(497);
        int availableBoard = 497 - 4 - 60 - 2 * viewport.outerVerticalPaddingDp()
                - HandLayoutMetrics.reservedHandHeightDp();
        for (int width : new int[]{280, 313, 353}) for (int players = 3; players <= 6; players++) {
            var trick = TrickCardMetrics.forTable(players, width, 1f, viewport);
            int seatWidth = TableLayoutMetrics.seatWidthDp(width, true);
            int reference = ro.whistlab.app.seat.PlayerSeatMetrics.referenceFrameHeightPx(43, 15, 20);
            int seatHeight = ro.whistlab.app.seat.PlayerSeatMetrics.arrange(reference, 12, 3).heightPx();
            int minimum = TableGeometry.minimumHeight(
                    players, seatHeight, trick.centerHeightDp(), viewport.regionGapDp());

            matrixChecks.at(CapturedValue.text(new Object[]{"Fixture before first assertion", "availableBoard", availableBoard, "minimum", minimum, "players", players, "reference", reference, "seatHeight", seatHeight, "seatWidth", seatWidth, "trick", trick, "viewport", viewport, "width", width}));
            matrixChecks.equal("The whole table must fit a 497 dp viewport: " + players + " players", true, minimum <= availableBoard);
            var plan = TableGeometry.arrangeDisplay(width, availableBoard, players, seatWidth, seatHeight,
                    trick.safeCenterWidthDp(), trick.centerHeightDp(), viewport.regionGapDp(), true,
                    TableGeometry.CenterAlignment.BALANCED);
            var occupied = new java.util.ArrayList<>(plan.seats());
            for (var slot : trick.slots()) {
                int top = plan.center().top() + slot.row() * trick.rowStrideDp();
                occupied.add(new TableGeometry.Rect(slot.leftDp(), top,
                        slot.leftDp() + trick.cardWidthDp(), top + trick.cellHeightDp()));
            }
            for (int first = 0; first < occupied.size(); first++) {
                var box = occupied.get(first);
                matrixChecks.equal("box.top() >= 0 && box.bottom() <= availableBoard must hold", true, box.top() >= 0 && box.bottom() <= availableBoard);
                for (int second = first + 1; second < occupied.size(); second++) {
                    matrixChecks.equal("Compact regions intersect at " + width + " dp, " + players + " players", false, box.overlaps(occupied.get(second)));
                }
            }
            matrixChecks.equal("trick.cardHeightDp() must equal 64", 64, trick.cardHeightDp());
            matrixChecks.equal("Names remain in the seat frames and accessible card descriptions", 0, trick.playerLabelHeightDp());
        }
        assertEquals("The original matrix population remains complete", 606L, matrixChecks.checkedPairs());
        matrixChecks.publish();
    }
}
