package ro.whistlab.app.table;

import atf.gradle.audit.input.CapturedValue;

import atf.gradle.audit.matrix.ExhaustiveMatrixChecks;

import static atf.gradle.audit.assertions.GradleAssertions.assertEquals;
import static atf.gradle.audit.assertions.GradleAssertions.assertFalse;
import static atf.gradle.audit.assertions.GradleAssertions.assertTrue;

import org.junit.Test;

public final class TrickCardMetricsComponentTest extends atf.gradle.audit.GradleAuditedTest {
    @Test public void shorterCardFacesKeepSeatAnchorsAndAvoidSeatsAcrossWidthsAndTextScales() {
        var matrixChecks = new ExhaustiveMatrixChecks();
        atf.gradle.audit.GradleInputs.fixture("Exhaustive matrix scope", "scenario", "shorterCardFacesKeepSeatAnchorsAndAvoidSeatsAcrossWidthsAndTextScales", "expected pairs", 3780);
        for (int width : new int[]{240, 280, 313, 353, 560, 760}) {
            for (int players = 3; players <= 6; players++) {
                for (float fontScale : new float[]{1f, 1.3f, 1.5f}) {
                    TrickCardMetrics.Layout layout = TrickCardMetrics.forTable(players, width, fontScale);
                    int expectedRows = players == 4 ? 3 : 2;

                    matrixChecks.at(CapturedValue.text(new Object[]{"Fixture before first assertion", "expectedRows", expectedRows, "fontScale", fontScale, "layout", layout, "players", players, "width", width}));
                    matrixChecks.equal("Played-card faces retain the requested reduced height", 70, layout.cardHeightDp());
                    matrixChecks.equal("layout.cardWidthDp() >= TrickCardMetrics.MIN_CARD_WIDTH_DP must hold", true, layout.cardWidthDp() >= TrickCardMetrics.MIN_CARD_WIDTH_DP);
                    matrixChecks.equal("layout.cardWidthDp() <= TrickCardMetrics.MAX_CARD_WIDTH_DP must hold", true, layout.cardWidthDp() <= TrickCardMetrics.MAX_CARD_WIDTH_DP);
                    matrixChecks.equal("layout.centerWidthDp() must equal width", width, layout.centerWidthDp());
                    matrixChecks.equal("layout.safeCenterWidthDp() <= width must hold", true, layout.safeCenterWidthDp() <= width);
                    matrixChecks.equal("layout.rows() must equal expectedRows", expectedRows, layout.rows());
                    matrixChecks.equal("layout.centerHeightDp() must equal layout.rows() * (layout.cardHeightDp() + layout.playerLabelHeightDp() + layout.itemVerticalPaddingDp())", layout.rows() * (layout.cardHeightDp() + layout.playerLabelHeightDp()
                                    + layout.itemVerticalPaddingDp()), layout.centerHeightDp());
                    matrixChecks.equal("layout.playerLabelHeightDp() >= Math.ceil(TrickCardMetrics.PLAYER_LABEL_HEIGHT_DP * fontScale) must hold", true, layout.playerLabelHeightDp()
                            >= Math.ceil(TrickCardMetrics.PLAYER_LABEL_HEIGHT_DP * fontScale));

                    int seatHeight = ro.whistlab.app.seat.PlayerSeatMetrics.arrange(
                            (int) Math.ceil(70 * fontScale), (int) Math.ceil(12 * fontScale), 3).heightPx();
                    int gap = 8;
                    int safeCenterWidth = layout.safeCenterWidthDp();
                    int boardHeight = TableGeometry.minimumHeight(players, seatHeight,
                            layout.centerHeightDp(), gap);
                    TableGeometry.Plan plan = TableGeometry.arrange(width, boardHeight, players,
                            TableLayoutMetrics.seatWidthDp(width), seatHeight,
                            safeCenterWidth, layout.centerHeightDp(), gap, true);

                    var seats = plan.seats();
                    for (int first = 0; first < layout.slots().size(); first++) {
                        TrickCardMetrics.Slot slot = layout.slotForSeat(first);
                        matrixChecks.equal("slot.seat() must equal first", first, slot.seat());
                        matrixChecks.equal("slot.row() >= 0 && slot.row() < layout.rows() must hold", true, slot.row() >= 0 && slot.row() < layout.rows());
                        matrixChecks.equal("slot.leftDp() >= 0 must hold", true, slot.leftDp() >= 0);
                        matrixChecks.equal("slot.leftDp() + layout.cardWidthDp() <= width must hold", true, slot.leftDp() + layout.cardWidthDp() <= width);
                        TableGeometry.Rect cardAndLabel = new TableGeometry.Rect(slot.leftDp(),
                                plan.center().top() + slot.row() * layout.cellHeightDp(),
                                slot.leftDp() + layout.cardWidthDp(),
                                plan.center().top() + (slot.row() + 1) * layout.cellHeightDp());
                        for (TableGeometry.Rect seat : seats) {
                            matrixChecks.equal("Played card or player label covers a seat at " + width
                                            + " dp, " + players + " players, font " + fontScale, false, cardAndLabel.overlaps(seat));
                        }
                        for (int second = first + 1; second < layout.slots().size(); second++) {
                            TrickCardMetrics.Slot other = layout.slotForSeat(second);
                            if (slot.row() != other.row()) continue;
                            TableGeometry.Rect otherCard = new TableGeometry.Rect(other.leftDp(),
                                    plan.center().top() + other.row() * layout.cellHeightDp(),
                                    other.leftDp() + layout.cardWidthDp(),
                                    plan.center().top() + (other.row() + 1) * layout.cellHeightDp());
                            matrixChecks.equal("Two cards share a slot at " + width + " dp, players="
                                            + players + ", seats=" + first + "/" + second, false, cardAndLabel.overlaps(otherCard));
                        }
                    }
                    matrixChecks.equal("layout.slotForSeat(0).row() must equal layout.rows() - 1", layout.rows() - 1, layout.slotForSeat(0).row());
                    matrixChecks.within("The player's card remains centered at the bottom", (width - layout.cardWidthDp()) / 2, layout.slotForSeat(0).leftDp(), 1);
                }
            }
        }
        assertEquals("The original matrix population remains complete", 3780L, matrixChecks.checkedPairs());
        matrixChecks.publish();
    }
}
