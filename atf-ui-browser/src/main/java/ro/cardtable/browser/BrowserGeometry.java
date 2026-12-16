package ro.cardtable.browser;

import java.util.Map;
import ro.cardtable.ui.hand.HandLayoutMetrics;
import ro.cardtable.ui.table.TableGeometry;
import ro.cardtable.ui.table.TableSizing;
import ro.cardtable.ui.table.TableViewportPolicy;
import ro.cardtable.ui.table.PlayedCardMetrics;
import ro.cardtable.ui.seat.PlayerSeatMetrics;

/** The DOM supplies measurements. The same pure geometry lays out Android and browser tables. */
final class BrowserGeometry {
    private static final int MAX_LAYOUT_DIMENSION = 2400;

    private BrowserGeometry() { }

    record Layout(TableGeometry.Plan board, HandLayoutMetrics.Fan hand, int boardHeight, int minimumBoardHeight,
                  PlayedCardMetrics.Layout played, BrowserGame.BidControls bids, Map<String, Integer> playedStyle) { }

    static Layout measure(BrowserGame game, Map<String, String> inputs) {
        int width = number(inputs, "width", 1, MAX_LAYOUT_DIMENSION);
        int height = number(inputs, "height", 1, MAX_LAYOUT_DIMENSION);
        int seatHeight = number(inputs, "seatHeight", 1, 240);
        int measuredClearance = inputs.containsKey("actorClearance") ? number(inputs, "actorClearance", 0, 120) : 0;
        int actorClearance = game.usesMeasuredSeatFrames() ? measuredClearance : 0;
        int viewport = number(inputs, "viewport", 1, MAX_LAYOUT_DIMENSION);
        int players = number(inputs, "players", 2, 6);
        int cards = number(inputs, "cards", 0, 17);
        int handWidth = number(inputs, "handWidth", 1, MAX_LAYOUT_DIMENSION);
        int handIndexWidth = inputs.containsKey("handIndexWidth")
                ? number(inputs, "handIndexWidth", 1, HandLayoutMetrics.CARD_WIDTH_DP)
                : HandLayoutMetrics.DENSE_HAND_MIN_ADVANCE_DP;
        float fontScale = Float.parseFloat(inputs.getOrDefault("fontScale", "1"));
        if (!Float.isFinite(fontScale) || fontScale < 0.5f || fontScale > 3f)
            throw new IllegalArgumentException("Geometry font scale out of range");
        var policy = new TableViewportPolicy(viewport, fontScale);
        int bidOptions = inputs.containsKey("bidOptions") ? number(inputs, "bidOptions", 0, 18) : 0;
        TableGeometry.Plan board = null;
        PlayedCardMetrics.Layout played = null;
        BrowserGame.BidControls bids = null;
        int minimumBoardHeight = 0;
        if (players >= 3 && width >= 240) {
            var profile = game.boardProfile(inputs.getOrDefault("mode", "ROMANIAN_WHIST"), players, width, bidOptions, policy, fontScale);
            var center = profile.center();
            played = profile.playedCards();
            bids = profile.bids();
            if (inputs.containsKey("seatNaturalHeight")) {
                int natural = number(inputs,"seatNaturalHeight",1,240);
                int name = number(inputs,"seatNameHeight",1,120);
                int heading = policy.isCompact() ? PlayerSeatMetrics.COMPACT_NAME_REGION_DP
                        : name + PlayerSeatMetrics.ROOMY_HEADING_RESERVE_DP;
                if (game.usesMeasuredSeatFrames())
                    seatHeight = PlayerSeatMetrics.frameHeightPx(PlayerSeatMetrics.referenceFrameHeightPx(natural,name,heading));
            }
            var spec = new TableGeometry.BoardSpec(players, TableSizing.seatWidthDp(width, policy.isCompact()),
                    seatHeight + actorClearance, center, policy.regionGapDp(), policy.minimumBoardHeightDp(),
                    profile.handClearance(), true);
            minimumBoardHeight = spec.requiredHeight(0);
            height = Math.max(height, minimumBoardHeight);
            var plan = spec.plan(width, height, 0);
            int centerWidth = center.fullWidth() ? width : Math.min(width, center.width());
            var frames = plan.seats().stream().map(cell -> new TableGeometry.Rect(
                    cell.left(), cell.top() + actorClearance, cell.right(), cell.bottom())).toList();
            board = new TableGeometry.Plan(frames, spec.content(plan, centerWidth, center.reservedHeight()));
        }
        var hand = cards == 0 ? null : HandLayoutMetrics.fan(cards, handWidth, 1, fontScale, handIndexWidth);
        var style = played == null ? Map.<String, Integer>of() : Map.of(
                "faceWidth", played.cardWidthDp(),
                "faceHeight", played.cardHeightDp(),
                "faceTextSp", played.cardFaceTextSizeSp(), "playerTextSp", played.playerLabelTextSizeSp(),
                "verticalPaddingDp", played.itemVerticalPaddingDp() / 2);
        return new Layout(board, hand, height, minimumBoardHeight, played, bids, style);
    }

    private static int number(Map<String, String> fields, String key, int minimum, int maximum) {
        int number = Integer.parseInt(fields.getOrDefault(key, ""));
        if (number < minimum || number > maximum) throw new IllegalArgumentException("Geometry input out of range");
        return number;
    }
}
