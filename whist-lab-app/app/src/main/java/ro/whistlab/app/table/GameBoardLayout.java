package ro.whistlab.app.table;

import android.content.Context;
import ro.whistlab.app.bidding.BidGridMetrics;

/** Whist keeps ownership of the central mode while the board measures neutral occupied regions. */
final class GameBoardLayout extends ro.cardtable.ui.table.android.BoardLayout {
    private final int renderedCenterHeightPx;

    GameBoardLayout(Context context, int players, TableViewportPolicy viewport,
            ro.cardtable.ui.table.TableGeometry.CenterSpec center,
            TableLayoutMetrics.CenterReservation reservation, int handClearanceDp) {
        super(context, players, center.width(), viewport, center.fullWidth(), center.reservedHeight(), true,
                center.alignment(), handClearanceDp);
        renderedCenterHeightPx = renderedCenterHeightPx(reservation,
                context.getResources().getDisplayMetrics().density);
    }

    @Override protected int reservedCenterHeightPx() {
        return Math.max(super.reservedCenterHeightPx(), renderedCenterHeightPx);
    }

    static int renderedCenterHeightPx(TableLayoutMetrics.CenterReservation reservation, float density) {
        // Match the rounded individual bid rows and the rounded last trick row and offset.
        var trick = reservation.trickLayout();
        int playing = Math.round((trick.rows() - 1) * trick.rowStrideDp() * density)
                + Math.round(trick.cellHeightDp() * density);
        var grid = reservation.compactBidGrid();
        if (grid != null) {
            int choices = grid.rows() * Math.round(grid.rowHeightDp() * density);
            int submit = Math.round(BidGridMetrics.SUBMIT_TARGET_DP * density);
            int bidding = grid.submitBelow() ? choices + submit : Math.max(choices, submit);
            return Math.max(playing, bidding);
        }
        int bidRows = (reservation.biddingHeightDp() - BidGridMetrics.SUBMIT_TARGET_DP)
                / BidGridMetrics.CHOICE_ROW_DP;
        int bidding = bidRows * Math.round(BidGridMetrics.CHOICE_ROW_DP * density)
                + Math.round(BidGridMetrics.SUBMIT_TARGET_DP * density);
        return Math.max(bidding, playing);
    }
}
