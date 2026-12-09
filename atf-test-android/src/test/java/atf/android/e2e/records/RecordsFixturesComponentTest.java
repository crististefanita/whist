package atf.android.e2e.records;

import atf.android.component.AndroidComponentAudit;
import atf.android.e2e.records.history.HistoryCellObservation;
import org.junit.jupiter.api.extension.RegisterExtension;

import atf.testkit.AtfComponentTest;
import java.util.List;
import org.junit.jupiter.api.Test;
import ro.whistlab.core.session.GamePhase;
import static atf.testkit.assertions.AuditedAssertions.assertEquals;
import static atf.testkit.assertions.AuditedAssertions.assertFalse;
import static atf.testkit.assertions.AuditedAssertions.assertThrows;
import static atf.testkit.assertions.AuditedAssertions.assertTrue;

/** Validates declared E2E preconditions without accessing Android or user files. */
@AtfComponentTest
class RecordsFixturesComponentTest {
    @RegisterExtension static final AndroidComponentAudit AUDIT = AndroidComponentAudit.extension();
    @Test void everyActiveSeatHasALegalDiagnosticBiddingAndPlayingPrecondition() {
        for(int seat=0;seat<4;seat++)for(boolean bidding:List.of(true,false)) {
            var fixture=RecordsFixtures.activeTurn(seat,bidding);var state=fixture.game().snapshot();
            assertEquals(bidding?GamePhase.BIDDING:GamePhase.PLAYING,state.phase());
            assertEquals(seat,bidding?state.biddingSeat():state.currentSeat());
            assertEquals(bidding?seat:4,state.bidsSubmitted());
            assertFalse(fixture.json().path("rankingEligible").asBoolean());
            assertEquals(state,ro.whistlab.core.session.GameSession.restoreComplete(fixture.game().saveState()).snapshot());
        }
    }

    @Test void completeHistoryIsDiagnosticAndOwnsEverySeatAndHand() {
        var fixture=RecordsFixtures.history();var state=fixture.json();
        assertEquals(GamePhase.SCORE,fixture.game().snapshot().phase());
        assertTrue(fixture.game().snapshot().finalHand());
        assertEquals(24,state.path("scores").path("hands").size());
        assertEquals(24,state.path("scores").path("bids").size());
        for(var row:state.path("scores").path("hands"))assertEquals(4,row.size());
        assertFalse(state.path("rankingEligible").asBoolean());
    }

    @Test void firstHandHistoryReadsOneNamedCellInBothLocales() throws Exception {
        var seat = HistoryCellObservation.firstHand(hierarchy(
                "Ana | Bid: 0 | Tricks won: 0 | Hand: +5 | Total: 5",
                "You | Bid: 1 | Tricks won: 0 | Hand: -1 | Total: -1"), "You");
        assertEquals(new HistoryCellObservation.FirstHand("You", 1, 0, -1, -1), seat);
        assertEquals("You, Hand 1, Bid 1, Missed contract, Points -1, Total -1", seat.expectedCell(false));
        assertEquals("Tu, Mână 1, Licitat 1, Contract ratat, Puncte -1, Total -1", seat.expectedCell(true));
        assertEquals(List.of(seat.expectedCell(false)), seat.observedCells(hierarchy(
                "Ana, Hand 1, Bid 0, Contract made, Points +5, Total 5", seat.expectedCell(false)), false));
        assertEquals(List.of(seat.expectedCell(true)), seat.observedCells(hierarchy(seat.expectedCell(true)), true));
    }

    @Test void firstHandHistoryRejectsWrongSeatWrongTotalAndStaleHand() throws Exception {
        var seat = HistoryCellObservation.firstHand(hierarchy(
                "Cristi | Bid: 1 | Tricks won: 1 | Hand: +6 | Total: 6"), "Cristi");
        String expected = "Cristi, Mână 1, Licitat 1, Contract realizat, Puncte +6, Total 6";
        assertEquals(expected, seat.expectedCell(true));
        assertTrue(seat.observedCells(hierarchy(expected.replace("Cristi", "Ana")), true).isEmpty());
        assertTrue(seat.observedCells(hierarchy(expected.replace("Mână 1", "Mână 2")), true).isEmpty());
        assertTrue(seat.observedCells(hierarchy("1"), true).isEmpty());

        String wrongTotal = expected.replace("Total 6", "Total 5");
        var observed = seat.observedCells(hierarchy(wrongTotal), true);
        assertEquals(List.of(wrongTotal), observed);
        assertFalse(List.of(expected).equals(observed));
    }

    @Test void firstHandHistoryRequiresAnUnambiguousSettlementAndOneCellAfterResume() throws Exception {
        String settlement = "You | Bid: 1 | Tricks won: 1 | Hand: +6 | Total: 6";
        assertThrows(IllegalStateException.class,
                () -> HistoryCellObservation.firstHand(hierarchy(settlement, settlement), "You"));
        assertThrows(IllegalStateException.class,
                () -> HistoryCellObservation.firstHand(hierarchy(settlement.replace("Bid: 1", "Bid: 2")), "You"));

        var seat = HistoryCellObservation.firstHand(hierarchy(settlement), "You");
        String romanianCell = "Tu, Mână 1, Licitat 1, Contract realizat, Puncte +6, Total 6";
        assertEquals(romanianCell, seat.expectedCell(true));
        assertEquals(List.of(romanianCell), seat.observedCells(hierarchy(romanianCell), true));
        assertEquals(List.of(romanianCell, romanianCell),
                seat.observedCells(hierarchy(romanianCell, romanianCell), true));
    }

    private static String hierarchy(String... descriptions) {
        var xml = new StringBuilder("<hierarchy><node class=\"android.widget.TextView\" text=\"1\"/>");
        for (String description : descriptions) {
            xml.append("<node class=\"android.widget.LinearLayout\" content-desc=\"")
                    .append(description).append("\"/>");
        }
        return xml.append("</hierarchy>").toString();
    }

    @Test void finalRankingFixtureStillRequiresExactlyOneActualHumanCard() {
        var fixture=RecordsFixtures.finalHumanCard();var state=fixture.json();
        assertEquals(GamePhase.PLAYING,fixture.game().snapshot().phase());
        assertEquals(0,state.path("currentSeat").asInt());
        assertEquals(23,state.path("scores").path("hands").size());
        assertEquals(3,state.path("currentTrick").size());
        assertEquals(1,state.path("players").get(0).path("hand").size());
        assertTrue(state.path("rankingEligible").asBoolean());
        for(var card:state.path("currentTrick")) {
            assertTrue(card.has("seat")&&card.has("suit")&&card.has("rank"));
            assertFalse(card.has("card"));
        }
        RecordsFixtures.playFirst(fixture.game());
        assertEquals(GamePhase.SCORE,fixture.game().snapshot().phase());
        assertEquals(24,fixture.game().scoreHistory().completedHands());
    }

    @Test void bothSeriesFixturesReachLiteralSymmetricPaymentsFromLegalCards() {
        for(int magnitude:List.of(5,10)) {
            var fixture=RecordsFixtures.series(magnitude);
            assertEquals(7,fixture.json().path("version").asInt());
            assertEquals(magnitude,fixture.json().path("streakPenaltyPoints").asInt());
            RecordsFixtures.finishHand(fixture.game());var state=fixture.game().snapshot();
            assertEquals(GamePhase.SCORE,state.phase());
            assertEquals(List.of(7+magnitude,5+magnitude,5,-1-magnitude),
                    state.players().stream().map(player->player.totalScore()).toList());
            assertEquals(List.of(magnitude,magnitude,0,-magnitude),
                    state.players().stream().map(player->player.streakPoints()).toList());
            assertEquals(List.of(0,0,1,0),state.players().stream().map(player->player.streak()).toList());
            var paid=RecordsFixtures.encode(fixture.game(),false);
            for(boolean romanian:List.of(false,true)) {
                assertTrue(NameHistoryScenarios.description(paid,20,0,romanian).endsWith(
                        (romanian?"Bonus de serie +":"Series bonus +")+magnitude));
                assertTrue(NameHistoryScenarios.description(paid,20,3,romanian).endsWith(
                        (romanian?"Penalizare de serie -":"Series penalty -")+magnitude));
                assertFalse(NameHistoryScenarios.description(paid,20,2,romanian).contains(romanian?"de serie":"Series "));
            }
        }
    }
}
