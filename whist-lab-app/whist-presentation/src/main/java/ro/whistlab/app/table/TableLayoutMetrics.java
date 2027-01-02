package ro.whistlab.app.table;

import java.util.Optional;
import ro.cardtable.ui.table.TableSizing;
import ro.whistlab.app.bidding.BidGridMetrics;
import ro.whistlab.core.rules.GameMode;
import ro.whistlab.core.rules.GameRules;

/** Seat dimensions; played-card sizing belongs to TrickCardMetrics. */
public final class TableLayoutMetrics {
    private static final int PAGE_GUTTER_DP = 12;
    private static final int PANEL_GUTTER_DP = 8;
    private static final int MAX_BOARD_WIDTH_DP = 760;
    static final int INLINE_BID_GAP_DP = 4;
    private static final int MIN_STACKED_BID_WINDOW_HEIGHT_DP = 480;

    public record HorizontalFrame(int pageGutterDp, int panelGutterDp, int boardWidthDp) { }

    public record CenterReservation(int biddingHeightDp, int reservedHeightDp, boolean useBidStrip,
            TrickCardMetrics.Layout trickLayout, BidGridMetrics.CompactGrid compactBidGrid) {
        CenterReservation(int biddingHeightDp, int reservedHeightDp, boolean useBidStrip,
                TrickCardMetrics.Layout trickLayout) {
            this(biddingHeightDp, reservedHeightDp, useBidStrip, trickLayout, null);
        }

        int playingHeightDp() { return trickLayout.centerHeightDp(); }

        public ro.cardtable.ui.table.PlayedCardMetrics.Layout playedCards() { return trickLayout.shared(); }

        public ro.cardtable.ui.table.TableGeometry.CenterSpec center(int tableWidthDp, float fontScale,
                boolean bidding, int bidOptions) {
            int width = trickLayout.safeCenterWidthDp();
            if (bidding) {
                width = compactBidGrid != null ? tableWidthDp
                        : BidGridMetrics.actionLayout(bidOptions, tableWidthDp, fontScale, useBidStrip).centerWidthDp();
            }
            var alignment = bidding ? ro.cardtable.ui.table.TableGeometry.CenterAlignment.TOWARD_HUMAN
                    : ro.cardtable.ui.table.TableGeometry.CenterAlignment.BALANCED;
            return new ro.cardtable.ui.table.TableGeometry.CenterSpec(width, reservedHeightDp, !bidding, alignment);
        }
    }
    public static final int HUMAN_HAND_CLEARANCE_DP = 28;

    /** Keeps the normal edge gutters where space allows and spends the panel gutter first. */
    public static HorizontalFrame horizontalFrame(int windowWidthDp) {
        int sideBudget = Math.max(0, Math.min(PAGE_GUTTER_DP + PANEL_GUTTER_DP,
                (windowWidthDp - TableSizing.MIN_TABLE_WIDTH_DP) / 2));
        int pageGutter = Math.min(PAGE_GUTTER_DP, sideBudget);
        int boardWidth = Math.max(1, Math.min(MAX_BOARD_WIDTH_DP, windowWidthDp - 2 * sideBudget));
        return new HorizontalFrame(pageGutter, sideBudget - pageGutter, boardWidth);
    }

    static int topInsetPx(int boardHeightPx) { return ro.cardtable.ui.table.TableSizing.topInsetPx(boardHeightPx); }

    static CenterReservation centerReservation(int players, int handSize, int tableWidthDp,
            float fontScale, ro.cardtable.ui.table.TableViewportPolicy viewport) {
        if (players < 3 || players > 6 || handSize < 1 || handSize > 17) {
            throw new IllegalArgumentException("A table reservation needs 3–6 players and a 1–17 card hand");
        }
        boolean useBidStrip = players == 3 && viewport.isCompact() && handSize > 13;
        int biddingHeight = BidGridMetrics.actionLayout(handSize + 1, tableWidthDp, fontScale, useBidStrip)
                .centerHeightDp();
        var trick = useBidStrip ? TrickCardMetrics.compactThreePlayer(tableWidthDp, fontScale, viewport)
                : TrickCardMetrics.forTable(players, tableWidthDp, fontScale, viewport);
        return new CenterReservation(biddingHeight, Math.max(biddingHeight, trick.centerHeightDp()), useBidStrip, trick);
    }

    /** Keeps the Android board band stable across a compact match and all of its bid grids. */
    static Optional<CenterReservation> compactMatchReservation(GameMode mode, int players, int tableWidthDp,
            int windowHeightDp, float fontScale, ro.cardtable.ui.table.TableViewportPolicy viewport) {
        int choiceWidth = inlineBidChoiceWidthDp(tableWidthDp);
        if (!viewport.isCompact() || choiceWidth < BidGridMetrics.CHOICE_TARGET_DP) {
            return Optional.empty();
        }
        int largest = largestHand(mode, players);
        if (largest < 8 || (largest == 8 && players != 6)) {
            return Optional.empty();
        }
        var row = players == 6 ? TrickCardMetrics.compactSixSeatRowIfFits(tableWidthDp, fontScale, viewport)
                : TrickCardMetrics.compactRowIfFits(players, tableWidthDp, fontScale, viewport);
        // Keep short windows inline so the header, seats and hand retain their visible space.
        boolean roomBelow = windowHeightDp >= MIN_STACKED_BID_WINDOW_HEIGHT_DP * Math.max(1f, fontScale);
        var stacked = roomBelow ? BidGridMetrics.stackedGrid(largest + 1, tableWidthDp, fontScale)
                : Optional.<BidGridMetrics.CompactGrid>empty();
        return row.map(trick -> {
            var grid = stacked.orElseGet(() -> BidGridMetrics.compactGrid(
                    largest + 1, choiceWidth, trick.centerHeightDp(), fontScale));
            int biddingHeight = grid.heightDp();
            return new CenterReservation(biddingHeight,
                    Math.max(biddingHeight, trick.centerHeightDp()), false, trick, grid);
        });
    }

    static int inlineBidChoiceWidthDp(int tableWidthDp) {
        return tableWidthDp - BidGridMetrics.SUBMIT_WIDTH_DP - INLINE_BID_GAP_DP;
    }

    /** Reserves the same center band for every hand in the selected match schedule. */
    public static CenterReservation matchCenterReservation(GameMode mode, int players, int tableWidthDp,
            float fontScale, ro.cardtable.ui.table.TableViewportPolicy viewport) {
        return centerReservation(players, largestHand(mode, players), tableWidthDp, fontScale, viewport);
    }

    private static int largestHand(GameMode mode, int players) {
        return GameRules.handSizes(mode, players).stream().mapToInt(Integer::intValue).max()
                .orElseThrow(() -> new IllegalArgumentException("A table schedule must contain a hand"));
    }

    /** The bid and play screens reserve one full face plus its complete lift region. */
    static int privateHandHeightPx(float density) {
        return ro.cardtable.ui.hand.HandLayoutMetrics.slotHeightPx(
                density, ro.whistlab.app.hand.HandLayoutMetrics.LIFT_CLEARANCE_DP);
    }

    private TableLayoutMetrics() { }

    static int humanHandClearanceDp() { return HUMAN_HAND_CLEARANCE_DP; }

    static int centerPlayWidthDp(int tableWidthDp) {
        return centerPlayWidthDp(tableWidthDp, false);
    }

    static int centerPlayWidthDp(int tableWidthDp, boolean compact) {
        return Math.min(320, tableWidthDp - 2 * seatWidthDp(tableWidthDp, compact) - 20);
    }

    static int seatWidthDp(int tableWidthDp) {
        return seatWidthDp(tableWidthDp, false);
    }

    static int seatWidthDp(int tableWidthDp, boolean compact) {
        return ro.cardtable.ui.table.TableSizing.seatWidthDp(tableWidthDp, compact);
    }
}
