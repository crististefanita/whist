package ro.cardtable.browser;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import ro.cardtable.ui.hand.HandInput;
import ro.cardtable.ui.table.TableGeometry;
import ro.cardtable.ui.table.TableSizing;
import ro.cardtable.ui.table.TableViewportPolicy;
import ro.whistlab.app.cards.WhistCardFace;
import ro.whistlab.app.table.TableLayoutMetrics;
import ro.whistlab.browser.presentation.WhistBoardAdapter;
import ro.whistlab.core.model.Card;
import ro.whistlab.core.model.Suit;
import ro.whistlab.core.rules.GameMode;

/** Exercises production ports with measured fixtures; it does not simulate Android View rendering. */
public final class WhistSurfaceContract {
    private static final BrowserGame WEB = new BrowserGame() {
        public String title() { return "Whist"; }
        public boolean usesMeasuredSeatFrames() { return true; }
        public List<Field> fields() { return List.of(); }
        public Match start(Map<String, String> configuration) { throw new UnsupportedOperationException("Geometry only"); }
        @Override public BoardProfile boardProfile(String mode, int players, int width, int options,
                                                    TableViewportPolicy viewport, float fontScale) {
            return WhistBoardAdapter.profile(mode, players, width, options, viewport, fontScale);
        }
    };

    public static void main(String[] args) throws Exception {
        var results = new ArrayList<Map<String, Object>>();
        results.add(geometry());
        results.add(faces());
        results.add(feedback(Path.of(args[0])));
        var samples = ro.cardtable.ui.animation.TrickCollectionMotion.keyframes();
        var frames = samples.stream().map(sample -> ro.cardtable.ui.animation.TrickCollectionMotion.frame(
                new ro.cardtable.ui.animation.TrickCollectionMotion.Point(0, 0),
                new ro.cardtable.ui.animation.TrickCollectionMotion.Point(100, -60), sample.offset())).toList();
        results.add(Map.of("name", "Native collection curve", "status", "PASS", "samples", samples, "frames", frames));
        System.out.println(BrowserJson.encode(Map.of("status", "PASS", "cases", results,
                "boundary", "Portable adapters and measured inputs; native pixels and font rasterization are not executed")));
    }

    private static Map<String, Object> geometry() {
        int samples = 0;
        var examples = new ArrayList<Map<String, Object>>();
        for (var mode : GameMode.values()) for (int players = 3; players <= 6; players++)
            for (int width : new int[]{280, 320, 360, 414, 560, 760})
                for (float scale : new float[]{1f, 1.3f, 2f}) for (int cards : new int[]{1, 4, 8, 17})
                    for (int viewportHeight : new int[]{568, 896, 1280}) {
                    var values = new HashMap<String, String>(Map.of("mode", mode.name(), "players", "" + players,
                            "width", "" + width, "height", "" + Math.max(200, viewportHeight - 280), "seatHeight", "" + Math.round(50 * scale),
                            "viewport", "" + viewportHeight, "cards", "" + cards, "handWidth", "" + width,
                            "handIndexWidth", "" + Math.round(22 * scale), "fontScale", "" + scale));
                    values.put("bidOptions", "" + (cards + 1));
                    var bidding = BrowserGeometry.measure(WEB, values);
                    values.put("bidOptions", "0");
                    var playing = BrowserGeometry.measure(WEB, values);
                    equal(bidding.minimumBoardHeight(),playing.minimumBoardHeight(),"Phase-independent native minimum");
                    equal(bidding.board().seats(), playing.board().seats(), "Phase-stable Web seat rectangles");
                    var viewport = new TableViewportPolicy(viewportHeight, scale);
                    var reservation = TableLayoutMetrics.matchCenterReservation(mode, players, width, scale, viewport);
                    var center = reservation.center(width, scale, false, 0);
                    for (float density : new float[]{1f, 1.5f, 2.75f, 3.5f}) {
                        var nativeCenter = new TableGeometry.CenterSpec(Math.round(center.width() * density),
                                Math.round(center.reservedHeight() * density), center.fullWidth(), center.alignment());
                        var nativeBoard = new TableGeometry.BoardSpec(players,
                                Math.round(TableSizing.seatWidthDp(width, viewport.isCompact()) * density),
                                Math.round(Math.round(50 * scale) * density), nativeCenter,
                                Math.round(viewport.regionGapDp() * density), Math.round(viewport.minimumBoardHeightDp() * density),
                                Math.round(TableLayoutMetrics.HUMAN_HAND_CLEARANCE_DP * density), true);
                        // BoardLayout.onMeasure reserves its own rounded physical minimum before onLayout.
                        int nativeHeight = Math.max(nativeBoard.requiredHeight(0), Math.round(playing.boardHeight() * density));
                        var nativePlan = nativeBoard.plan(Math.round(width * density), nativeHeight, 0);
                        // Inset/placement integer divisions lose up to two layout units in each renderer.
                        // Dimension errors below accumulate only where the board actually repeats them.
                        float bound = density == 1f ? 0f : 2f + 2f / density
                                + 2 * Math.abs(nativeBoard.seatHeight() / density - Math.round(50 * scale))
                                + Math.abs(nativeCenter.reservedHeight() / density - center.reservedHeight())
                                + (players >= 5 ? 6 : 4) * Math.abs(nativeBoard.gap() / density - viewport.regionGapDp())
                                + Math.abs(nativeBoard.handClearance() / density - TableLayoutMetrics.HUMAN_HAND_CLEARANCE_DP);
                        if (mode == GameMode.ROMANIAN_WHIST && players == 4 && width == 414 && cards == 4
                                && scale == 1f && density == 2.75f)
                            examples.add(Map.of("viewportHeight", viewportHeight, "web", playing.board(), "nativePixels", nativePlan,
                                    "density", density, "roundingBoundDp", bound, "biddingSeats", bidding.board().seats()));
                        for (int seat = 0; seat < players; seat++) {
                            var expected = playing.board().seats().get(seat);
                            var observed = nativePlan.seats().get(seat);
                            close(expected.left(), observed.left() / density, bound);
                            close(expected.top(), observed.top() / density, bound);
                            close(expected.right(), observed.right() / density, bound);
                            close(expected.bottom(), observed.bottom() / density, bound);
                        }
                        close(playing.board().center().left(), nativePlan.center().left() / density, bound);
                        close(playing.board().center().top(), nativePlan.center().top() / density, bound);
                        close(playing.board().center().right(), nativePlan.center().right() / density, bound);
                        close(playing.board().center().bottom(), nativePlan.center().bottom() / density, bound);
                    }
                    var nativeHand = ro.whistlab.app.hand.HandLayoutMetrics.fan(cards, width, 1f, scale, Math.round(22 * scale));
                    equal(nativeHand.width(), playing.hand().width(), "Hand width");
                    equal(nativeHand.advance(), playing.hand().advance(), "Hand advance");
                    equal(nativeHand.cardWidth(), playing.hand().cardWidth(), "Hand card width");
                    samples++;
                }
        var invalid = new HashMap<>(Map.of("width", "414", "height", "600", "seatHeight", "60", "viewport", "896",
                "players", "4", "cards", "4", "handWidth", "414"));
        for (String value : List.of("NaN", "Infinity", "0", "-1", "4")) {
            invalid.put("fontScale", value);
            try { BrowserGeometry.measure(WEB, invalid); throw new AssertionError("Accepted invalid font scale"); }
            catch (IllegalArgumentException expected) { }
        }
        var result = new HashMap<String,Object>(Map.of("name", "Web reference and native geometry adapter", "samples", samples, "actionBands", actionBands(),
                "viewportHeights", List.of(568, 896, 1280), "widths", List.of(280, 320, 360, 414, 560, 760), "examples", examples,
                "densities", List.of(1, 1.5, 2.75, 3.5), "fontScales", List.of(1, 1.3, 2),
                "expected", "Equal logical regions, phase stability, complete fan and bounded physical rounding", "status", "PASS"));
        result.put("intrinsicFrames",intrinsicFrames());
        result.put("legacyFrames",legacyFrames());
        result.put("wideViewportWidths", wideViewportWidths());
        var minimumInputs=new HashMap<>(Map.of("width","280","height","1","seatHeight","70","viewport","568",
                "players","4","cards","1","handWidth","280","mode","ROMANIAN_WHIST"));
        var minimum=BrowserGeometry.measure(WEB,minimumInputs);
        equal(minimum.boardHeight(),minimum.minimumBoardHeight(),"Minimum allocation uses the native requirement");
        minimumInputs.put("height","2000");var allocated=BrowserGeometry.measure(WEB,minimumInputs);
        equal(minimum.minimumBoardHeight(),allocated.minimumBoardHeight(),"Allocated slack cannot alter the minimum");
        equal(2000,allocated.boardHeight(),"Actual allocation remains independently available");
        result.put("minimumProtocol",Map.of("jvm",BrowserJson.encode(allocated),"pages",BrowserJson.encode(BrowserLayoutJson.fields(allocated))));
        return Map.copyOf(result);
    }

    private static List<Integer> wideViewportWidths() {
        var observed = new HashMap<>(Map.ofEntries(
                Map.entry("width", "1240"), Map.entry("handWidth", "1240"), Map.entry("height", "487"),
                Map.entry("seatHeight", "70"), Map.entry("seatNaturalHeight", "56"), Map.entry("seatNameHeight", "20"),
                Map.entry("actorClearance", "18"), Map.entry("fontScale", "1.3"), Map.entry("bidOptions", "18"),
                Map.entry("players", "3"), Map.entry("viewport", "720"), Map.entry("cards", "17"),
                Map.entry("handIndexWidth", "32"), Map.entry("mode", "DESCENDING")));
        var widths = List.of(1240, 1880, 2400);
        for (int width : widths) {
            observed.put("width", Integer.toString(width));
            observed.put("handWidth", Integer.toString(width));
            var layout = BrowserGeometry.measure(WEB, observed);
            equal(3, layout.board().seats().size(), "All seats have frames");
            equal(width, layout.hand().width(), "The whole measured hand viewport is used");
        }
        for (String dimension : List.of("width", "handWidth")) {
            for (String invalid : List.of("0", "2401")) {
                var invalidInput = new HashMap<>(observed);
                invalidInput.put(dimension, invalid);
                try {
                    BrowserGeometry.measure(WEB, invalidInput);
                    throw new AssertionError("Accepted " + dimension + "=" + invalid);
                } catch (IllegalArgumentException expected) { }
            }
        }
        return widths;
    }

    private static int legacyFrames() {
        var legacy = new BrowserGame() {
            public String title() { return "Consumer"; }
            public String surface() { return "whist"; }
            public List<Field> fields() { return List.of(); }
            public Match start(Map<String,String> values) { throw new UnsupportedOperationException("Geometry only"); }
        };
        equal(false,legacy.usesMeasuredSeatFrames(),"Existing adapters retain raw geometry by default");
        equal(true,WEB.usesMeasuredSeatFrames(),"The native-frame adapter explicitly selects measured frames");
        int count=0;
        for(int players=3;players<=6;players++)for(int width:new int[]{280,414,760})for(int viewport:new int[]{568,896}){
            var values=new HashMap<>(Map.of("players",""+players,"width",""+width,"height","400","seatHeight","66",
                    "viewport",""+viewport,"cards","8","handWidth",""+width));
            var expected=BrowserGeometry.measure(legacy,values);
            values.put("actorClearance","24");values.put("seatNaturalHeight","43");values.put("seatNameHeight","15");
            var observed=BrowserGeometry.measure(legacy,values);
            equal(expected.board(),observed.board(),"Unselected native measurements never move legacy seats or centers");
            equal(expected.hand(),observed.hand(),"Frame policy does not alter the consumer hand");count++;
        }
        return count;
    }

    private static int intrinsicFrames() {
        int count = 0;
        for (int viewport : new int[]{568,896}) for (int players=3;players<=6;players++) {
            boolean compact=viewport==568;
            var values=new HashMap<>(Map.of("mode","OH_HELL","players",""+players,"width","414",
                    "height","400","seatHeight","50","viewport",""+viewport,"cards","17","handWidth","414"));
            values.put("seatNaturalHeight",compact?"43":"56");values.put("seatNameHeight",compact?"15":"18");
            values.put("actorClearance","15");values.put("bidOptions","18");
            var bidding=BrowserGeometry.measure(WEB,values);
            for(var frame:bidding.board().seats())equal(compact?60:90,frame.bottom()-frame.top(),"Intrinsic native frame includes heading reserve and 25 percent expansion");
            values.put("bidOptions","0");
            equal(bidding.board().seats(),BrowserGeometry.measure(WEB,values).board().seats(),"Measured native frames remain phase stable");
            values.put("seatNameHeight","0");
            try { BrowserGeometry.measure(WEB,values);throw new AssertionError("Invalid intrinsic heading accepted"); }
            catch(IllegalArgumentException expected) { }
            count++;
        }
        return count;
    }

    private static int actionBands() {
        int samples = 0;
        for (var mode : GameMode.values()) for (int players = 3; players <= 6; players++)
            for (int width : new int[]{280, 320, 414, 760}) for (float scale : new float[]{1f, 1.3f, 2f}) {
                int frameHeight = Math.round(50 * scale), clearance = Math.round(14 * scale);
                var inputs = new HashMap<>(Map.of("mode", mode.name(), "players", "" + players,
                        "width", "" + width, "height", "600", "seatHeight", "" + frameHeight,
                        "actorClearance", "" + clearance, "viewport", "896", "cards", "17", "handWidth", "" + width));
                inputs.put("fontScale", "" + scale); inputs.put("bidOptions", "18");
                var web = BrowserGeometry.measure(WEB, inputs);
                var viewport = new TableViewportPolicy(896, scale);
                var center = TableLayoutMetrics.matchCenterReservation(mode, players, width, scale, viewport).center(width, scale, true, 18);
                var nativeSpec = new TableGeometry.BoardSpec(players, TableSizing.seatWidthDp(width, viewport.isCompact()),
                        frameHeight + clearance, center, viewport.regionGapDp(), viewport.minimumBoardHeightDp(),
                        TableLayoutMetrics.HUMAN_HAND_CLEARANCE_DP, true);
                var nativePlan = nativeSpec.plan(width, web.boardHeight(), 0);
                for (int seat = 0; seat < players; seat++) {
                    var cell = nativePlan.seats().get(seat); var frame = web.board().seats().get(seat);
                    equal(cell.top() + clearance, frame.top(), "Native badge slot above the Web frame");
                    equal(cell.bottom(), frame.bottom(), "The badge does not enlarge the visible player frame");
                    var badge = new TableGeometry.Rect(frame.left(), cell.top(), frame.right(), frame.top());
                    if (badge.overlaps(web.board().center())) throw new AssertionError("Action label intersects bidding controls");
                    for (int other = 0; other < players; other++) if (other != seat && badge.overlaps(web.board().seats().get(other)))
                        throw new AssertionError("Action label intersects another player's frame");
                }
                inputs.put("bidOptions", "0");
                equal(web.board().seats(), BrowserGeometry.measure(WEB, inputs).board().seats(), "Badge reservation remains phase-stable");
                samples++;
            }
        return samples;
    }

    private static Map<String, Object> faces() {
        int count = 0;
        for (var suit : Suit.values()) for (int rank = 2; rank <= 14; rank++) {
            var card = new Card(suit, rank);
            var nativeFace = WhistCardFace.from(card);
            var web = new BrowserGame.Card(card.rankLabel(), suit.symbol(), card.shortLabel(), "play");
            equal(nativeFace, BrowserHandAdapter.cards(List.of(web)).getFirst().face(), "All 52 native/Web card marks");
            for (int height : new int[]{40, 62, 88}) {
                equal(ro.whistlab.app.cards.CardFaceMetrics.atHeight(height).widthDp(),
                        ro.cardtable.ui.cards.CardFaceMetrics.atHeight(height).widthDp(), "Role changes scale, not face proportion");
            }
            count++;
        }
        return Map.of("name", "Card-face adapter", "faces", count, "status", "PASS",
                "expected", "2–A and four suits retain rank, symbol, ink and proportions across roles");
    }

    private static Map<String, Object> feedback(Path scenario) throws Exception {
        var cards = List.of(new BrowserGame.Card("A", "♠", "First", "play:1"), new BrowserGame.Card("10", "♥", "Second", "play:2"),
                new BrowserGame.Card("2", "♦", "Wrong", ""), new BrowserGame.Card("J", "♣", "Other", ""));
        var aliases = Map.of("first", "A♠", "second", "10♥", "wrong", "2♦", "other", "J♣");
        var header = new BrowserGame.Header("ROMANIAN_WHIST", "Whist", "", "", "", "", 16, 12, 12);
        var view = new BrowserGame.View("", "", "", List.of(), cards, List.of(), List.of(), List.of(), BrowserGame.History.EMPTY, header, null);
        var nativeInput = new HandInput(BrowserHandAdapter.cards(cards), true);
        var state = new HandInput.State("", false, 0);
        int commands = 0;
        for (String line : Files.readAllLines(scenario)) {
            if (line.isBlank() || line.startsWith("#")) continue;
            var row = line.split("\\|", -1);
            String card = row[0].equals("tap") ? aliases.get(row[1]) : "";
            String action;
            if (row[0].equals("tap")) action = nativeInput.tap(card).name();
            else { nativeInput.clearHint(Long.parseLong(row[1])); action = "IGNORE"; }
            var fields = Map.of("operation", row[0], "card", card, "expires", row[0].equals("clear") ? row[1] : "-1",
                    "rejected", state.rejected(), "selected", "" + state.selected(), "hintRevision", "" + state.revision());
            var web = BrowserHandAdapter.apply(view, fields);
            equal(row[2], action, "Independent TSV action");equal(action, web.action(), "Same adapter command");
            equal(nativeInput.state().rejected(), web.rejected(), "Rejected face");
            equal(nativeInput.state().selected(), web.selected(), "Single accepted deposit");
            equal(nativeInput.state().revision(), web.revision(), "Stale callback protection");
            equal(nativeInput.suggestions(), web.suggestions(), "Legal-card highlights");
            state = new HandInput.State(web.rejected(), web.selected(), web.revision());commands++;
        }
        return Map.of("name", "Shared native/Web gesture fixture", "commands", commands, "status", "PASS",
                "expected", "Rejected taps, stale expiry, legal highlights and single deposit follow the same state machine");
    }

    private static void close(float expected, float actual, float bound) {
        if (Math.abs(expected - actual) > bound + .0001f)
            throw new AssertionError("Density conversion: " + expected + " != " + actual + ", derived rounding bound " + bound);
    }
    private static void equal(Object expected, Object actual, String label) {
        if (!expected.equals(actual)) throw new AssertionError(label + ": " + expected + " != " + actual);
    }
}
