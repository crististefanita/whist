package ro.whistlab.app.table;

import java.util.Optional;
import ro.cardtable.ui.table.TableGeometry;
import ro.cardtable.ui.table.TableSizing;
import ro.cardtable.ui.table.TableViewportPolicy;

/** Uses the portable policies consumed by Android BoardLayout, without Android Views. */
public final class NativePhaseAdapter implements TablePhaseContract.Adapter {
    private final boolean denseAndroidMatch;

    /** The portable phase witness is also used by the browser parity suite. */
    public NativePhaseAdapter() { this(false); }

    NativePhaseAdapter(boolean denseAndroidMatch) { this.denseAndroidMatch = denseAndroidMatch; }

    @Override public TableGeometry.Plan measure(TablePhaseContract.Case fixture, TablePhaseContract.State state) {
        var viewport = new TableViewportPolicy(fixture.viewport(), fixture.font());
        Optional<TableLayoutMetrics.CenterReservation> compact = denseAndroidMatch
                ? TableLayoutMetrics.compactMatchReservation(fixture.mode(), fixture.players(),
                        fixture.width(), fixture.viewport(), fixture.font(), viewport) : Optional.empty();
        var reservation = compact.orElseGet(() -> TableLayoutMetrics.matchCenterReservation(
                fixture.mode(), fixture.players(), fixture.width(), fixture.font(), viewport));
        boolean bidding = state.phase() == TablePhaseContract.Phase.BIDDING;
        var center = reservation.center(fixture.width(), fixture.font(), bidding, bidding ? fixture.cards() + 1 : 0);
        var board = new TableGeometry.BoardSpec(fixture.players(), TableSizing.seatWidthDp(fixture.width(), viewport.isCompact()),
                Math.round(52 + 30 * fixture.font()), center, viewport.regionGapDp(), viewport.minimumBoardHeightDp(),
                TableLayoutMetrics.HUMAN_HAND_CLEARANCE_DP, true);
        int height = Math.max(Math.max(200, fixture.viewport() - 280), board.requiredHeight(0));
        return board.plan(fixture.width(), height, 0);
    }
}
