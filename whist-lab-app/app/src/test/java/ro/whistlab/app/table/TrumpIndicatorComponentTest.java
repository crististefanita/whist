package ro.whistlab.app.table;

import atf.gradle.audit.input.CapturedValue;

import atf.gradle.audit.matrix.ExhaustiveMatrixChecks;

import static atf.gradle.audit.assertions.GradleAssertions.*;

import java.util.Map;
import java.util.Properties;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import org.junit.Test;
import ro.cardtable.ui.screens.GameTitleBar;
import ro.cardtable.ui.table.trump.TrumpTileMetrics;
import ro.cardtable.ui.hand.HandLayoutMetrics;
import ro.whistlab.app.theme.GameHeaderTypography;
import ro.whistlab.app.theme.TrumpTileStyle;
import ro.whistlab.app.localization.WhistUiText;
import ro.whistlab.core.config.AiDifficulty;
import ro.whistlab.core.config.GameConfig;
import ro.whistlab.core.model.Card;
import ro.whistlab.core.model.Suit;
import ro.whistlab.core.model.Trump;
import ro.whistlab.core.rules.GameMode;
import ro.whistlab.core.rules.HowToPlay;
import ro.whistlab.core.session.GameSession;

/** Presentation projections and injected font measurements, without an Android device. */
public final class TrumpIndicatorComponentTest extends atf.gradle.audit.GradleAuditedTest {
    @Test public void nativeHeaderFollowsTheReferenceConsumedByBrowserTests() throws Exception {
        var reference = new Properties();
        try (var input = getClass().getResourceAsStream("/whist-header-presentation.properties")) {
            reference.load(java.util.Objects.requireNonNull(input));
        }
        var nativeHeader = Map.ofEntries(Map.entry("titleSp", GameHeaderTypography.TITLE_SP),
                Map.entry("progressSp", GameHeaderTypography.PROGRESS_SP), Map.entry("bidSp", GameHeaderTypography.BID_SUMMARY_SP),
                Map.entry("menuTouchDp", (float) GameTitleBar.TOUCH_TARGET_DP),
                Map.entry("trumpWidthDp", (float) TrumpTileMetrics.WIDTH_DP),
                Map.entry("trumpFrameRadiusDp", (float) TrumpTileStyle.FRAME_RADIUS_DP),
                Map.entry("trumpFrameStrokeDp", (float) TrumpTileStyle.FRAME_STROKE_DP),
                Map.entry("trumpMinHeightDp", (float) TrumpTileMetrics.MIN_HEIGHT_DP),
                Map.entry("trumpPaddingDp", (float) TrumpTileMetrics.PADDING_DP),
                Map.entry("trumpGapDp", (float) TrumpTileMetrics.VALUE_GAP_DP),
                Map.entry("trumpHeadingSp", (float) TrumpTileMetrics.HEADING_SP),
                Map.entry("trumpValueSp", (float) TrumpTileMetrics.VALUE_SP),
                Map.entry("trumpCardInsetDp", (float) TrumpTileMetrics.CARD_INSET_DP),
                Map.entry("trumpCardRadiusDp", (float) TrumpTileMetrics.CARD_RADIUS_DP),
                Map.entry("handLabelSp", (float) HandLayoutMetrics.cardLabelSizeSp()),
                Map.entry("handWidthDp", (float) HandLayoutMetrics.CARD_WIDTH_DP),
                Map.entry("handHeightDp", (float) HandLayoutMetrics.CARD_HEIGHT_DP));
        atf.gradle.audit.GradleInputs.fixture("Common header reference", "reference", reference, "android", nativeHeader);
        assertEquals("All shared roles have a native counterpart", reference.stringPropertyNames(), nativeHeader.keySet());
        nativeHeader.forEach((role, size) -> assertEquals(role,
                Float.parseFloat(reference.getProperty(role)), size, .001f));
    }

    @Test public void trumpPaletteAndContrastMatchTheSharedReference() throws Exception {
        var palette = new Properties();
        try (var input = getClass().getResourceAsStream("/whist-trump-palette.properties")) {
            palette.load(java.util.Objects.requireNonNull(input));
        }
        var observed = Map.of("trump-fill", TrumpTileStyle.FILL, "trump-line", TrumpTileStyle.LINE,
                "trump-ink", TrumpTileStyle.INK, "trump-card-fill", TrumpTileStyle.CARD_FILL,
                "trump-red-ink", TrumpTileStyle.RED_INK);
        atf.gradle.audit.GradleInputs.fixture("Shared reference palette", "fixture", palette, "native", observed);
        assertEquals("Same color roles", palette.stringPropertyNames(), observed.keySet());
        observed.forEach((role, color) -> assertEquals(role, palette.getProperty(role),
                String.format("#%06x", color & 0xffffff)));
        var expected = Map.of(Suit.HEARTS, 0xff9d2d36, Suit.DIAMONDS, 0xff9d2d36,
                Suit.SPADES, 0xff29362e, Suit.CLUBS, 0xff29362e);
        atf.gradle.audit.GradleInputs.fixture("Contrast reference for the fixed trump tile", "suitInk", expected,
                "turnedCardFill", 0xfffffef8);
        for (var entry : expected.entrySet()) {
            assertEquals(entry.getKey().name(), entry.getValue().intValue(), TrumpTileStyle.valueInk(entry.getKey()));
        }
        assertEquals("No trump uses the dark text", 0xff29362e, TrumpTileStyle.valueInk(null));
        assertEquals("Turned cards use the ivory background", 0xfffffef8, TrumpTileStyle.CARD_FILL);
    }

    @Test public void nativeAndBrowserUseTheSameTextFitCases() throws Exception {
        var fixture = java.util.Objects.requireNonNull(getClass().getResourceAsStream("/whist-trump-text-fit.tsv"));
        try (var reader = new BufferedReader(new InputStreamReader(fixture, StandardCharsets.UTF_8))) {
            var rows = reader.lines().skip(1).toList();
            atf.gradle.audit.GradleInputs.fixture("Shared Android and Web glyph measurements", "rows", rows);
            assertFalse("The shared oracle contains cases", rows.isEmpty());
            for (String row : rows) {
                var fields = row.split("\t");
                float nominal = Float.parseFloat(fields[1]);
                float measured = Float.parseFloat(fields[2]);
                int width = Integer.parseInt(fields[3]);
                float expected = Float.parseFloat(fields[4]);
                assertEquals(fields[0], expected, TrumpTileMetrics.fitTextSizePx(nominal, measured, width), .001f);
            }
        }
    }

    @Test public void everyModeUsesOneSuitOrTurnedCardValueInBothLanguages() {
        var matrixChecks = new ExhaustiveMatrixChecks();
        atf.gradle.audit.GradleInputs.fixture("Exhaustive matrix scope", "scenario", "everyModeUsesOneSuitOrTurnedCardValueInBothLanguages", "expected pairs", 960);
        for (GameMode mode : GameMode.values()) {
            var base = GameSession.newGame(atf.gradle.audit.GradleInputs.created("Game configuration before creation", new GameConfig(4, mode, AiDifficulty.NORMAL, 417))).snapshot();
            for (HowToPlay.Language language : HowToPlay.Language.values()) {
                var copy = new WhistUiText(language);
                for (Trump trump : Trump.values()) {
                    if (trump.suit().isEmpty()) continue;
                    var suit = trump.suit().orElseThrow();
                    var suitOnly = withTrump(base, trump, null);

                    matrixChecks.at(CapturedValue.text(new Object[]{"Fixture before first assertion", "base", base, "copy", copy, "language", language, "mode", mode, "suit", suit, "suitOnly", suitOnly, "trump", trump}));
                    matrixChecks.equal(mode + " " + language, suit.symbol(), copy.trumpIndicatorValue(suitOnly));
                    matrixChecks.equal("copy.trumpAccessibility(suitOnly).contains(copy.suitName(suit)) must hold", true, copy.trumpAccessibility(suitOnly).contains(copy.suitName(suit)));
                    for (int rank : new int[]{7, 10, 11, 12, 13, 14}) {
                        var card = new Card(suit, rank);
                        var turned = withTrump(base, trump, card);
                        matrixChecks.equal("copy.trumpIndicatorValue(turned) must equal card.shortLabel()", card.shortLabel(), copy.trumpIndicatorValue(turned));
                        matrixChecks.equal("copy.trumpAccessibility(turned).endsWith(copy.cardLabel(card)) must hold", true, copy.trumpAccessibility(turned).endsWith(copy.cardLabel(card)));
                        matrixChecks.equal("Turned-card and suit-only descriptions differ", false,
                                copy.trumpAccessibility(suitOnly).equals(copy.trumpAccessibility(turned)));
                    }
                }
            }
        }
        assertEquals("The original matrix population remains complete", 960L, matrixChecks.checkedPairs());
        matrixChecks.publish();
    }

    @Test public void noTrumpHasAnExplicitLocalizedValueInsteadOfAnExtraStatusRow() {
        for (GameMode mode : GameMode.values()) {
            var base = GameSession.newGame(atf.gradle.audit.GradleInputs.created("Game configuration before creation", new GameConfig(4, mode, AiDifficulty.NORMAL, 418))).snapshot();
            var state = withTrump(base, Trump.NO_TRUMP, null);
            var english = new WhistUiText(HowToPlay.Language.EN);
            var romanian = new WhistUiText(HowToPlay.Language.RO);

            atf.gradle.audit.GradleInputs.fixture("Fixture before first assertion", "base", base, "english", english, "mode", mode, "romanian", romanian, "state", state);
            assertEquals("english.trumpIndicatorValue(state) must equal \"NO TRUMP\"", "NO TRUMP", english.trumpIndicatorValue(state));
            assertEquals("romanian.trumpIndicatorValue(state) must equal \"F\\u0102R\\u0102 ATU\"", "FĂRĂ ATU", romanian.trumpIndicatorValue(state));
            assertEquals("english.trumpAccessibility(state) must equal english.noTrump()", english.noTrump(), english.trumpAccessibility(state));
            assertEquals("romanian.trumpAccessibility(state) must equal romanian.noTrump()", romanian.noTrump(), romanian.trumpAccessibility(state));
        }
    }

    private static GameSession.Snapshot withTrump(GameSession.Snapshot base, Trump trump, Card turned) {
        return new GameSession.Snapshot(base.phase(), base.handIndex(), base.handNumber(), base.handSize(),
                trump, base.dealerSeat(), base.biddingSeat(), base.currentSeat(), base.bidsSubmitted(),
                base.bidTotal(), base.players(), base.currentTrick(), base.lastTrick(), base.lastTrickWinnerSeat(),
                base.finalHand(), base.mode(), base.history(), turned, base.streakBonuses(),
                base.streakBonusPoints(), base.streakPenaltyPoints());
    }
}
