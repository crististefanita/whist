package ro.whistlab.app.table;

import org.junit.Test;
import ro.whistlab.app.bidding.BidGridMetrics;
import ro.whistlab.core.rules.GameMode;
import ro.whistlab.core.rules.GameRules;
import static atf.gradle.audit.assertions.GradleAssertions.*;

/** A hand keeps the same measured table anchors while the center changes from bid to trick. */
public final class GameTablePhaseGeometryComponentTest extends atf.gradle.audit.GradleAuditedTest {
    @Test public void seatsStayAtIdenticalCoordinatesFromBiddingThroughPlay() {
        var result = TablePhaseContract.verify(new NativePhaseAdapter(true));
        atf.gradle.audit.GradleInputs.fixture("Native match schedule and phase contract", "observed", result);
        assertEquals("All six game schedules participate", 6, result.modes().size());
        assertTrue("All legal hand sizes and viewport combinations participate", result.configurations() > 10000);
        assertTrue("Every actor and collection winner retains every seat", result.seatComparisons() > 100000);
    }

    @Test public void compactThreeSeatBoardFitsThePhysicalWindowAndKeepsItsPhaseAnchors() {
        int widthPx = 720;
        int heightPx = 1280;
        float density = 2.75f;
        var frame = TableLayoutMetrics.horizontalFrame((int) (widthPx / density));
        int boardWidth = frame.boardWidthDp();
        int mountedWidthPx = Math.round(boardWidth * density)
                + 2 * (Math.round(frame.pageGutterDp() * density) + Math.round(frame.panelGutterDp() * density));
        atf.gradle.audit.GradleInputs.fixture("Three-seat compact Android frame", "widthPx", widthPx,
                "heightPx", heightPx, "density", density, "frame", frame, "mountedWidthPx", mountedWidthPx);
        assertEquals("Only the needed decorative gutters are reclaimed",
                new TableLayoutMetrics.HorizontalFrame(10, 0, 241), frame);
        assertTrue("The board and both rounded gutters fit the physical window", mountedWidthPx <= widthPx);
        assertEquals("A regular window keeps its existing gutters", new TableLayoutMetrics.HorizontalFrame(12, 8, 320),
                TableLayoutMetrics.horizontalFrame(360));

        assertDenseCompactFirstView(3, 17, density, boardWidth, new TableViewportPolicy((int) (heightPx / density)));
    }

    @Test public void compactDenseFourSeatHandKeepsAllFramesAndABidTargetInTheFirstViewport() {
        float density = 2.75f;
        int tableWidth = TableLayoutMetrics.horizontalFrame((int) (720 / density)).boardWidthDp();
        var viewport = new TableViewportPolicy((int) (1280 / density));
        assertDenseCompactFirstView(4, 13, density, tableWidth, viewport);
        assertTrue("Six standard public faces cannot fit without overlap at this width",
                TrickCardMetrics.compactRowIfFits(6, tableWidth, 1f, viewport).isEmpty());
        assertTrue("A normal eight-card match keeps its original composition",
                TableLayoutMetrics.compactMatchReservation(GameMode.ROMANIAN_WHIST, 4, tableWidth, (int) (1280 / density), 1f, viewport).isEmpty());
    }

    @Test public void compactDenseFiveSeatHandKeepsAllFramesAndABidTargetInTheFirstViewport() {
        float density = 2.75f;
        int tableWidth = TableLayoutMetrics.horizontalFrame((int) (720 / density)).boardWidthDp();
        var viewport = new TableViewportPolicy((int) (1280 / density));
        assertDenseCompactFirstView(5, 10, density, tableWidth, viewport);
        var grid = TableLayoutMetrics.compactMatchReservation(GameMode.DESCENDING, 5, tableWidth, (int) (1280 / density), 1f, viewport)
                .orElseThrow().compactBidGrid();
        assertEquals("Eleven choices fit in two rows within the center band", 2, grid.rows());
    }

    @Test public void compactSixSeatEightCardHandFitsWithoutHidingSeatFramesOrBidConfirm() {
        float density = 2.75f;
        int tableWidth = TableLayoutMetrics.horizontalFrame((int) (720 / density)).boardWidthDp();
        var viewport = new TableViewportPolicy((int) (1280 / density));
        assertDenseCompactFirstView(6, 8, density, tableWidth, viewport, 55);
    }

    private static void assertDenseCompactFirstView(int players, int cards, float density, int tableWidth,
            TableViewportPolicy viewport) {
        assertDenseCompactFirstView(players, cards, density, tableWidth, viewport, viewport.playedCardFaceHeightDp());
    }

    private static void assertDenseCompactFirstView(int players, int cards, float density, int tableWidth,
            TableViewportPolicy viewport, int publicFaceHeight) {
        assertEquals("Descending begins with the requested maximum deal",
                cards, GameRules.handSizes(GameMode.DESCENDING, players).getFirst().intValue());
        var reservation = TableLayoutMetrics.compactMatchReservation(GameMode.DESCENDING, players, tableWidth, (int) (1280 / density), 1f, viewport)
                .orElseThrow();
        var trick = reservation.playedCards();
        int playableHeight = 791;
        int handHeight = TableLayoutMetrics.privateHandHeightPx(density);
        int boardWidth = Math.round(tableWidth * density);
        int visibleBoardHeight = playableHeight - handHeight;
        int boardGap = Math.round(viewport.regionGapDp() * density);
        int naturalSeatHeight = 118;
        int badgeHeight = 33;
        var seat = ro.cardtable.ui.seat.PlayerSeatMetrics.arrange(naturalSeatHeight, badgeHeight,
                Math.round(density), 0, false);
        int centerHeight = GameBoardLayout.renderedCenterHeightPx(reservation, density);
        int boardHeight = Math.max(visibleBoardHeight, TableGeometry.minimumHeight(players,
                seat.heightPx(), centerHeight, boardGap));
        int seatWidth = Math.round(ro.cardtable.ui.table.TableSizing.seatWidthDp(tableWidth, true) * density);
        var bids = TableGeometry.arrangeDisplay(boardWidth, boardHeight, players, seatWidth, seat.heightPx(),
                Math.round(reservation.center(tableWidth, 1f, true, cards + 1).width() * density),
                centerHeight, boardGap, true, TableGeometry.CenterAlignment.TOWARD_HUMAN,
                Math.round(TableLayoutMetrics.humanHandClearanceDp() * density));
        var playing = TableGeometry.arrangeDisplay(boardWidth, boardHeight, players, seatWidth, seat.heightPx(),
                Math.round(reservation.center(tableWidth, 1f, false, 0).width() * density),
                centerHeight, boardGap, true, TableGeometry.CenterAlignment.BALANCED,
                Math.round(TableLayoutMetrics.humanHandClearanceDp() * density));
        int offset = boardHeight - visibleBoardHeight;
        var grid = reservation.compactBidGrid();
        int choiceWidth = TableLayoutMetrics.inlineBidChoiceWidthDp(tableWidth);

        atf.gradle.audit.GradleInputs.fixture("Dense native table at 720 by 1280 and density 440",
                "players", players, "cards", cards, "viewportPx", playableHeight,
                "frameHeightPx", naturalSeatHeight, "badgeHeightPx", badgeHeight,
                "handHeightPx", handHeight, "boardWidthPx", boardWidth, "boardHeightPx", boardHeight,
                "initialOffsetPx", offset, "choiceWidthDp", choiceWidth, "bid grid", grid, "playing", playing);
        assertEquals("Bidding and play keep every seat region at the same board position", bids.seats(), playing.seats());
        assertTrue("Every full seat frame fits above the complete hand after initial positioning",
                playing.seats().size() == players && playing.seats().stream()
                        .allMatch(rect -> rect.top() + seat.frameTopPx() >= offset && rect.bottom() <= offset + visibleBoardHeight));
        assertEquals("The private hand keeps the full 319 px face and lift area", 319, handHeight);
        assertTrue("Every scheduled bid fits the fixed grid beside its full-sized confirmation",
                !reservation.useBidStrip() && grid != null && !grid.submitBelow() && grid.rows() * grid.columns() >= cards + 1
                        && grid.columns() * (grid.choiceWidthDp() + BidGridMetrics.COMPACT_GRID_GAP_DP) <= choiceWidth
                        && tableWidth - choiceWidth >= BidGridMetrics.SUBMIT_WIDTH_DP
                        && reservation.biddingHeightDp() >= BidGridMetrics.SUBMIT_TARGET_DP);
        assertEquals("Every full-size public face fits in the same row", 1, trick.rows());
        assertEquals("The public row has one slot per player", players, trick.slots().size());
        var leftEdges = trick.slots().stream().mapToInt(ro.cardtable.ui.table.PlayedCardMetrics.Slot::leftDp)
                .sorted().toArray();
        assertTrue("The public faces stay inside the table and keep their minimum gap",
                leftEdges[0] >= 0 && leftEdges[leftEdges.length - 1] + trick.cardWidthDp() <= tableWidth
                        && java.util.stream.IntStream.range(1, leftEdges.length).allMatch(index ->
                                leftEdges[index] - leftEdges[index - 1] >= trick.cardWidthDp() + viewport.regionGapDp()));
        assertEquals("The public card face uses the intended height", publicFaceHeight, trick.cardHeightDp());
        assertEquals("The public face preserves the portrait ratio",
                ro.cardtable.ui.cards.CardFaceMetrics.atHeight(publicFaceHeight).widthDp(), trick.cardWidthDp());
    }

    @Test public void fourCardTableKeepsTheHumanHandClearanceAcrossViewportAndDensityChanges() {
        int[] widths = {280, 313, 353, 560, 760};
        int[] spareHeightsDp = {0, 8, 24, 72};
        float[] densities = {1f, 1.5f, 2f, 2.75f, 3.5f};
        float[] fontScales = {1f, 1.3f, 1.5f, 2f};
        var checks = new atf.gradle.audit.matrix.ExhaustiveMatrixChecks();
        atf.gradle.audit.GradleInputs.fixture("Four-card four-seat phase matrix", "widthsDp", widths,
                "spareHeightsDp", spareHeightsDp, "densities", densities, "fontScales", fontScales, "expectedPairs", 2000);
        for (int width : widths) for (float density : densities) for (float fontScale : fontScales) {
            var viewport = new TableViewportPolicy(569, fontScale);
            var reservation = TableLayoutMetrics.centerReservation(4, 4, width, fontScale, viewport);
            var bids = BidGridMetrics.actionLayout(5, width, fontScale);
            var trick = TrickCardMetrics.forTable(4, width, fontScale, viewport);
            int pixelWidth = Math.round(width * density);
            int seatWidth = Math.round(ro.cardtable.ui.table.TableSizing.seatWidthDp(width, viewport.isCompact()) * density);
            int seatHeight = Math.round((52 + 30 * fontScale) * density);
            int centerHeight = Math.round(reservation.reservedHeightDp() * density);
            int gap = Math.round(viewport.regionGapDp() * density);
            int minimum = TableGeometry.minimumHeight(4, seatHeight, centerHeight, gap);
            int requestedClearance = Math.round(TableLayoutMetrics.humanHandClearanceDp() * density);
            for (int spareDp : spareHeightsDp) {
                int sparePx = Math.round(spareDp * density), height = minimum + sparePx;
                var bidding = TableGeometry.arrangeDisplay(pixelWidth, height, 4, seatWidth, seatHeight,
                        Math.round(bids.centerWidthDp() * density), centerHeight, gap, true,
                        TableGeometry.CenterAlignment.TOWARD_HUMAN, requestedClearance);
                var playing = TableGeometry.arrangeDisplay(pixelWidth, height, 4, seatWidth, seatHeight,
                        Math.round(trick.safeCenterWidthDp() * density), centerHeight, gap, true,
                        TableGeometry.CenterAlignment.BALANCED, requestedClearance);
                checks.at("width=" + width + ", density=" + density + ", font=" + fontScale
                        + ", spare=" + spareDp + ", bidding=" + bidding + ", playing=" + playing);
                int actualClearance = Math.min(requestedClearance, sparePx);
                checks.equal("Bidding and playing preserve every seat rectangle", bidding.seats(), playing.seats());
                checks.equal("Only measured slack supplies the hand gap", actualClearance, height - playing.seats().getFirst().bottom());
                checks.equal("The playing center stays above the hand clearance", true, playing.center().bottom() <= height - actualClearance);
                checks.equal("The playing center remains clear of every seat", true, playing.seats().stream().noneMatch(playing.center()::overlaps));
                checks.equal("The whole table stays inside the viewport", true,
                        playing.seats().stream().allMatch(seat -> seat.top() >= 0 && seat.bottom() <= height)
                                && playing.center().top() >= 0 && playing.center().bottom() <= height);
            }
        }
        assertEquals("All 400 phase fixtures retain five independent invariants", 2000L, checks.checkedPairs());
        checks.publish();
    }

    @Test public void theFullPrivateFaceAndLiftFitInTheSameBandAcrossBothPhases() {
        for (float density : new float[]{1f, 1.5f, 2.25f, 2.625f, 2.75f, 3.5f}) {
            int expectedFace = Math.round(88 * density);
            int expectedLiftSpace = Math.round(28 * density);
            int band = TableLayoutMetrics.privateHandHeightPx(density);
            atf.gradle.audit.GradleInputs.fixture("Private card face and lift in the fixed hand region",
                    "density", density, "facePx", expectedFace, "liftSpacePx", expectedLiftSpace);
            assertEquals("A full face and its top clearance fit with native pixel rounding",
                    expectedFace + expectedLiftSpace, band);
        }
    }

    @Test public void theLargerHandGapRaisesTheHumanSeatAcrossPlayerCountsAndDensities() {
        for (float density : new float[]{1f, 1.5f, 2f, 2.75f, 3.5f})
            for (int players = 3; players <= 6; players++) {
                int width = Math.round(353 * density);
                int seatWidth = Math.round(ro.cardtable.ui.table.TableSizing.seatWidthDp(353, true) * density);
                int seatHeight = Math.round(82 * density);
                int centerHeight = Math.round(145 * density);
                int gap = Math.max(1, Math.round(density));
                int minimum = TableGeometry.minimumHeight(players, seatHeight, centerHeight, gap);
                int height = minimum + Math.round(96 * density);
                int centerWidth = Math.round(170 * density);
                var previous = TableGeometry.arrangeDisplay(width, height, players, seatWidth,
                        seatHeight, centerWidth, centerHeight, gap, true,
                        TableGeometry.CenterAlignment.BALANCED, Math.round(16 * density));
                var raised = TableGeometry.arrangeDisplay(width, height, players, seatWidth,
                        seatHeight, centerWidth, centerHeight, gap, true,
                        TableGeometry.CenterAlignment.BALANCED,
                        Math.round(TableLayoutMetrics.humanHandClearanceDp() * density));

                atf.gradle.audit.GradleInputs.fixture("The larger card gap raises seats only into available space",
                        "players", players, "density", density, "previous", previous, "raised", raised);
                assertEquals("The south seat rises by the additional twelve dp",
                        Math.round(12 * density), previous.seats().getFirst().bottom()
                                - raised.seats().getFirst().bottom());
                for (int seat = 1; seat < players; seat++) {
                    assertTrue("No other seat moves lower when the south seat rises",
                            raised.seats().get(seat).top() <= previous.seats().get(seat).top()
                                    && raised.seats().get(seat).bottom() <= previous.seats().get(seat).bottom());
                }
                assertTrue("The raised seats remain clear of the trick area",
                        raised.seats().stream().noneMatch(raised.center()::overlaps));
            }
    }

    @Test public void aHandReservesTheLargerOfItsMaximumBidGridAndTrickBand() {
        for (int players = 3; players <= 6; players++) for (int handSize : new int[]{1, 8, 13}) {
            int width = 353;
            var viewport = new TableViewportPolicy(569);
            var reservation = TableLayoutMetrics.centerReservation(players, handSize, width, 1f, viewport);
            int expectedBid = BidGridMetrics.actionLayout(handSize + 1, width, 1f).centerHeightDp();
            int expectedPlay = TrickCardMetrics.forTable(players, width, 1f, viewport).centerHeightDp();
            atf.gradle.audit.GradleInputs.fixture("Phase-independent center reservation",
                    "players", players, "hand size", handSize, "reservation", reservation,
                    "expected bid height", expectedBid, "expected play height", expectedPlay);
            assertEquals("The reserved band is the larger measured phase", Math.max(expectedBid, expectedPlay),
                    reservation.reservedHeightDp());
            assertEquals("The bid band's source measurement remains explicit", expectedBid,
                    reservation.biddingHeightDp());
            assertEquals("The play band's source measurement remains explicit", expectedPlay,
                    reservation.playingHeightDp());
        }
    }

    @Test public void threePlayerSchedulesKeepAnchorsStableAcrossEveryModeAndHandSize() {
        var matrix = new atf.gradle.audit.matrix.ExhaustiveMatrixChecks();
        int[] widths = {280, 360, 393};
        int[] heights = {440, 560, 620};
        float[] fontScales = {1f, 1.5f, 2f};
        atf.gradle.audit.GradleInputs.fixture("Complete matrix domains", "widthDp", java.util.Arrays.toString(widths),
                "heightDp", java.util.Arrays.toString(heights), "fontScale", java.util.Arrays.toString(fontScales), "players", 3,
                "schedules", java.util.Arrays.stream(GameMode.values()).collect(java.util.stream.Collectors.toMap(
                        Enum::name, mode -> GameRules.handSizes(mode, 3))));
        for (GameMode mode : GameMode.values()) {
            var schedule = GameRules.handSizes(mode, 3);
            int largestHand = schedule.stream().mapToInt(Integer::intValue).max().orElseThrow();
            for (int width : widths) for (int height : heights) for (float fontScale : fontScales) {
                var viewport = new TableViewportPolicy(height, fontScale);
                var reservation = TableLayoutMetrics.matchCenterReservation(mode, 3, width,
                        fontScale, viewport);
                var trick = reservation.useBidStrip()
                        ? TrickCardMetrics.compactThreePlayer(width, fontScale, viewport)
                        : TrickCardMetrics.forTable(3, width, fontScale, viewport);
                int seatWidth = ro.cardtable.ui.table.TableSizing.seatWidthDp(width, viewport.isCompact());
                int seatHeight = Math.round(64 * Math.max(1f, fontScale));
                int gap = viewport.regionGapDp();
                int boardHeight = Math.max(height - 170,
                        TableGeometry.minimumHeight(3, seatHeight, reservation.reservedHeightDp(), gap));
                var baseline = TableGeometry.arrangeDisplay(width, boardHeight, 3, seatWidth, seatHeight,
                        width, reservation.reservedHeightDp(), gap, true,
                        TableGeometry.CenterAlignment.BALANCED,
                        TableLayoutMetrics.humanHandClearanceDp());

                matrixAt(matrix, "Three-player complete schedule geometry",
                        "mode", mode, "schedule", schedule, "widthDp", width,
                        "heightDp", height, "fontScale", fontScale,
                        "largestHand", largestHand, "reservation", reservation, "baseline", baseline);
                matrix.equal("The reservation covers the largest bid controls in the full schedule",
                        BidGridMetrics.actionLayout(largestHand + 1, width, fontScale, reservation.useBidStrip())
                                .centerHeightDp(), reservation.biddingHeightDp());
                matrix.equal("The reservation covers the current table's complete trick",
                        trick.centerHeightDp(), reservation.playingHeightDp());

                for (int handSize : schedule) {
                    matrix.at("mode=" + mode + "; width=" + width + "; height=" + height + "; font=" + fontScale + "; hand=" + handSize + "; baseline=" + baseline);
                    var bids = BidGridMetrics.actionLayout(handSize + 1, width, fontScale, reservation.useBidStrip());
                    matrix.equal("The active choices fit the phase-independent center band", true,
                            bids.centerHeightDp() <= reservation.reservedHeightDp());
                    var bidding = TableGeometry.arrangeDisplay(width, boardHeight, 3, seatWidth, seatHeight,
                            bids.centerWidthDp(), reservation.reservedHeightDp(), gap, true,
                            TableGeometry.CenterAlignment.TOWARD_HUMAN,
                            TableLayoutMetrics.humanHandClearanceDp());
                    var playing = TableGeometry.arrangeDisplay(width, boardHeight, 3, seatWidth, seatHeight,
                            trick.safeCenterWidthDp(), reservation.reservedHeightDp(), gap, true,
                            TableGeometry.CenterAlignment.BALANCED,
                            TableLayoutMetrics.humanHandClearanceDp());
                    matrix.equal("Every scheduled hand preserves all three seat anchors",
                            baseline.seats(), bidding.seats());
                    matrix.equal("The table stays fixed between bidding and playing",
                            bidding.seats(), playing.seats());
                    matrix.equal("The bid selector stays clear of the seats", true,
                            bidding.seats().stream().noneMatch(bidding.center()::overlaps));
                    matrix.equal("The trick stays clear of the seats", true,
                            playing.seats().stream().noneMatch(playing.center()::overlaps));
                }
            }
        }
            matrix.publish();
    }

    @Test public void fivePlayerReverseOhHellKeepsItsAnchorsAcrossTheMatchSchedule() {
        var matrix = new atf.gradle.audit.matrix.ExhaustiveMatrixChecks();
        int[] widths = {280, 360, 393};
        int[] heights = {440, 560, 620};
        float[] fontScales = {1f, 2f};
        var schedule = GameRules.handSizes(GameMode.REVERSE_OH_HELL, 5);
        int largestHand = schedule.stream().mapToInt(Integer::intValue).max().orElseThrow();
        atf.gradle.audit.GradleInputs.fixture("Complete matrix domains", "widthDp", java.util.Arrays.toString(widths),
                "heightDp", java.util.Arrays.toString(heights), "fontScale", java.util.Arrays.toString(fontScales),
                "players", 5, "mode", GameMode.REVERSE_OH_HELL, "schedule", schedule);
        for (int width : widths) for (int height : heights) for (float fontScale : fontScales) {
            var viewport = new TableViewportPolicy(height, fontScale);
            var reservation = TableLayoutMetrics.matchCenterReservation(GameMode.REVERSE_OH_HELL,
                    5, width, fontScale, viewport);
            var trick = TrickCardMetrics.forTable(5, width, fontScale, viewport);
            int seatWidth = ro.cardtable.ui.table.TableSizing.seatWidthDp(width, viewport.isCompact());
            int seatHeight = Math.round(64 * Math.max(1f, fontScale));
            int gap = viewport.regionGapDp();
            int boardHeight = Math.max(height - 170,
                    TableGeometry.minimumHeight(5, seatHeight, reservation.reservedHeightDp(), gap));
            var baseline = TableGeometry.arrangeDisplay(width, boardHeight, 5, seatWidth, seatHeight,
                    width, reservation.reservedHeightDp(), gap, true,
                    TableGeometry.CenterAlignment.BALANCED,
                    TableLayoutMetrics.humanHandClearanceDp());

            matrixAt(matrix, "Five-player Reverse Oh Hell schedule geometry",
                    "schedule", schedule, "widthDp", width, "boardHeightDp", boardHeight,
                    "fontScale", fontScale, "reservation", reservation, "baseline", baseline);
            matrix.equal("All five seats reserve the maximum scheduled bid grid",
                    BidGridMetrics.actionLayout(largestHand + 1, width, fontScale).centerHeightDp(),
                    reservation.biddingHeightDp());
            matrix.equal("All five seats reserve the complete trick band",
                    trick.centerHeightDp(), reservation.playingHeightDp());

            for (int handSize : schedule) {
                    matrix.at("mode=" + GameMode.REVERSE_OH_HELL + "; width=" + width + "; height=" + height + "; font=" + fontScale + "; hand=" + handSize + "; baseline=" + baseline);
                var bids = BidGridMetrics.actionLayout(handSize + 1, width, fontScale);
                var bidding = TableGeometry.arrangeDisplay(width, boardHeight, 5, seatWidth, seatHeight,
                        bids.centerWidthDp(), reservation.reservedHeightDp(), gap, true,
                        TableGeometry.CenterAlignment.TOWARD_HUMAN,
                        TableLayoutMetrics.humanHandClearanceDp());
                var playing = TableGeometry.arrangeDisplay(width, boardHeight, 5, seatWidth, seatHeight,
                        trick.safeCenterWidthDp(), reservation.reservedHeightDp(), gap, true,
                        TableGeometry.CenterAlignment.BALANCED,
                        TableLayoutMetrics.humanHandClearanceDp());
                matrix.equal("Every scheduled hand preserves the five seat anchors",
                        baseline.seats(), bidding.seats());
                matrix.equal("The same player frames remain during bidding and play",
                        bidding.seats(), playing.seats());
            }
        }
            matrix.publish();
    }

    @Test public void maximumHandFitsBelowTheBidControlsAt720By1280() {
        float density = 2.25f;
        int boardWidthDp = 280;
        int contentBelowHeaderPx = 1167 - 288;
        int windowHeightDp = 494;
        var viewport = new TableViewportPolicy(windowHeightDp);
        var reservation = TableLayoutMetrics.compactMatchReservation(GameMode.DOWN_AND_UP,
                3, boardWidthDp, windowHeightDp, 1f, viewport).orElseThrow();
        int seatHeightPx = 167;
        int seatWidthPx = 158;
        int boardWidthPx = Math.round(boardWidthDp * density);
        int gapPx = Math.round(viewport.regionGapDp() * density);
        int handPx = TableLayoutMetrics.privateHandHeightPx(density);
        int reservePx = GameBoardLayout.renderedCenterHeightPx(reservation, density);
        int boardHeightPx = contentBelowHeaderPx - handPx;
        var oldTrick = TrickCardMetrics.forTable(3, boardWidthDp, 1f, viewport);
        int oldTrickPx = Math.round(oldTrick.cellHeightDp() * density)
                + Math.round(oldTrick.rowStrideDp() * density);
        var trick = reservation.trickLayout();
        int minimumBoardPx = TableGeometry.minimumHeight(3, seatHeightPx, reservePx, gapPx);
        int clearancePx = Math.round(TableLayoutMetrics.humanHandClearanceDp() * density);
        var bid = TableGeometry.arrangeDisplay(boardWidthPx, boardHeightPx, 3, seatWidthPx, seatHeightPx,
                boardWidthPx, reservePx, gapPx, true, TableGeometry.CenterAlignment.TOWARD_HUMAN, clearancePx);
        var play = TableGeometry.arrangeDisplay(boardWidthPx, boardHeightPx, 3, seatWidthPx, seatHeightPx,
                boardWidthPx, reservePx, gapPx, true, TableGeometry.CenterAlignment.BALANCED, clearancePx);

        atf.gradle.audit.GradleInputs.fixture("720 × 1280, 360 dpi, Down & Up maximum deal",
                "content below header in px", contentBelowHeaderPx, "seat including badge in px", seatHeightPx,
                "hand and lift in px", handPx, "two-row trick height in px", oldTrickPx,
                "board minimum in px", minimumBoardPx, "reservation", reservation);
        assertTrue("The two-row trick alone clipped the hand even after compacting the bid choices",
                TableGeometry.minimumHeight(3, seatHeightPx, oldTrickPx, gapPx) > boardHeightPx);
        assertTrue("The compact reservation leaves room for the hand and its lift",
                minimumBoardPx <= boardHeightPx);
        assertEquals("Seat positions are identical within the actual pixel budget", bid.seats(), play.seats());
        assertEquals("The played cards occupy one row", 1, trick.rows());
        assertEquals("The displayed public cards keep their original height", oldTrick.cardHeightDp(), trick.cardHeightDp());
        assertTrue("The public cards follow left, human, right seat order with space between them",
                trick.slotForSeat(1).leftDp() + trick.cardWidthDp() <= trick.slotForSeat(0).leftDp() &&
                trick.slotForSeat(0).leftDp() + trick.cardWidthDp() <= trick.slotForSeat(2).leftDp());
        var grid = reservation.compactBidGrid();
        assertEquals("All eighteen bid choices fit in two centered rows", 9, grid.columns());
        for (int players : new int[]{3, 5, 6}) {
            int cards = GameRules.handSizes(GameMode.DESCENDING, players).getFirst();
            var compact = TableLayoutMetrics.compactMatchReservation(GameMode.DESCENDING, players,
                    boardWidthDp, windowHeightDp, 1f, viewport).orElseThrow();
            var choices = compact.compactBidGrid();
            int choiceHeight = choices.rows() * Math.round(choices.rowHeightDp() * density);
            int confirmHeight = Math.round(BidGridMetrics.SUBMIT_TARGET_DP * density);
            int centerHeight = GameBoardLayout.renderedCenterHeightPx(compact, density);
            atf.gradle.audit.GradleInputs.fixture("Stacked native bidding on the normal compact viewport",
                    "players", players, "cards", cards, "grid", choices, "board height", boardHeightPx,
                    "choices height", choiceHeight, "confirmation height", confirmHeight);
            assertTrue("All legal bids fit on two fixed rows across the board",
                    !compact.useBidStrip() && choices.rows() == 2 && choices.columns() * choices.rows() >= cards + 1
                            && choices.columns() * (choices.choiceWidthDp() + BidGridMetrics.COMPACT_GRID_GAP_DP)
                                    <= boardWidthDp);
            assertTrue("The full confirmation is below the grid and included in the reserved band",
                    choices.submitBelow() && choiceHeight + confirmHeight <= centerHeight);
            assertTrue("Lower seats and the complete hand fit with the stacked controls",
                    TableGeometry.minimumHeight(players, seatHeightPx, centerHeight, gapPx) <= boardHeightPx);
            var plan = TableGeometry.arrangeDisplay(boardWidthPx, boardHeightPx, players, seatWidthPx, seatHeightPx,
                    boardWidthPx, centerHeight, gapPx, true, TableGeometry.CenterAlignment.TOWARD_HUMAN, clearancePx);
            assertTrue("The full bidding band stays between the seat regions and above the private hand",
                    plan.seats().stream().noneMatch(plan.center()::overlaps)
                            && plan.seats().stream().allMatch(seat -> seat.top() >= 0 && seat.bottom() <= boardHeightPx));
        }
    }

    @Test public void portableThreePlayerLayoutAcceptsSeventeenCardsAndRejectsEighteen() {
        var viewport = new TableViewportPolicy(569);
        var largest = TableLayoutMetrics.centerReservation(3, 17, 353, 1f, viewport);
        atf.gradle.audit.GradleInputs.fixture("Three-player legal maximum hand", "cards", 17,
                "bid strip", BidGridMetrics.actionLayout(18, 353, 1f, true), "reservation", largest);
        assertTrue("The portable browser table keeps its existing maximum-deal strip", largest.useBidStrip());
        assertEquals("The maximum legal three-player hand reserves the measured strip",
                BidGridMetrics.CHOICE_ROW_DP + BidGridMetrics.SUBMIT_TARGET_DP, largest.biddingHeightDp());
        assertFalse("A tall viewport keeps the grid", TableLayoutMetrics
                .centerReservation(3, 17, 353, 1f, new TableViewportPolicy(800)).useBidStrip());
        assertFalse("An ordinary hand keeps the grid", TableLayoutMetrics
                .centerReservation(4, 13, 353, 1f, viewport).useBidStrip());
        assertThrows("An eighteen-card selector is outside a 52-card deal to three players",
                IllegalArgumentException.class,
                () -> TableLayoutMetrics.centerReservation(3, 18, 353, 1f, viewport));
    }

    private static void matrixAt(atf.gradle.audit.matrix.ExhaustiveMatrixChecks matrix, Object... inputs) {
        matrix.at(java.util.Arrays.deepToString(inputs));
    }
}
