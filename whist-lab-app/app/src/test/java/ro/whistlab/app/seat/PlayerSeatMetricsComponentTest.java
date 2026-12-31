package ro.whistlab.app.seat;

import atf.gradle.audit.matrix.ExhaustiveMatrixChecks;

import java.util.List;
import static atf.gradle.audit.assertions.GradleAssertions.assertEquals;
import org.junit.Test;
import ro.whistlab.app.localization.WhistUiText;
import ro.whistlab.core.rules.HowToPlay;

/** Inject wrapped glyph extents; actual Android font rendering keeps its native sanity check. */
public final class PlayerSeatMetricsComponentTest extends atf.gradle.audit.GradleAuditedTest {
    @Test public void fullLocalizedActionsStayAboveNamesAcrossCommonResolutionsAndFontScales() {
        int[][] profiles = {{720, 1280, 360}, {1080, 1920, 440}, {1080, 2448, 440},
                {1200, 1920, 320}, {1440, 2560, 560}};
        List<BadgeLayoutCase> expected = new java.util.ArrayList<>(), observed = new java.util.ArrayList<>();
        for (int[] profile : profiles) for (int players = 3; players <= 6; players++) {
            float density = profile[2] / 160f;
            boolean compact = profile[1] / density < 760;
            int widthDp = Math.round(profile[0] / density) - 40;
            int seatWidthPx = Math.round(Math.min(116, Math.min(Math.round(widthDp * (compact ? 0.25f : 0.29f)),
                    (widthDp - 16) / 3)) * density);
            for (float fontScale : new float[]{1, 1.3f, 1.5f, 2}) {
                for (var language : HowToPlay.Language.values()) {
                    List<BadgePhaseCase> expectedPhases = new java.util.ArrayList<>(), observedPhases = new java.util.ArrayList<>();
                    int nameHeight = (int) Math.ceil(16 * fontScale * density);
                    int headingHeight = compact ? Math.round(20 * density) : nameHeight + Math.round(16 * density);
                    int naturalFrameHeight = (int) Math.ceil(42 * fontScale * density);
                    int referenceHeight = PlayerSeatMetrics.referenceFrameHeightPx(
                            naturalFrameHeight, nameHeight, headingHeight);
                    int gap = Math.round(3 * density);
                    for (boolean bidding : new boolean[]{true, false}) {
                        String action = new WhistUiText(language).seatTurnBadge(bidding);
                        int glyphExtent = (int) Math.ceil(action.length() * 7 * fontScale * density);
                        int lines = (glyphExtent + seatWidthPx - 1) / seatWidthPx;
                        int measuredBadgeHeight = lines * (int) Math.ceil(13 * fontScale * density);
                        var plan = PlayerSeatMetrics.arrange(referenceHeight, measuredBadgeHeight, gap);
                        int expectedFrameHeight = (int) Math.ceil(referenceHeight * 1.25);
                        var expectedPlan = new PlayerSeatMetrics.Plan(measuredBadgeHeight,
                                measuredBadgeHeight + gap, expectedFrameHeight,
                                measuredBadgeHeight + gap + expectedFrameHeight);
                        expectedPhases.add(new BadgePhaseCase(bidding, true, expectedPlan));
                        observedPhases.add(new BadgePhaseCase(bidding, !action.isBlank(), plan));
                    }
                    expected.add(new BadgeLayoutCase(profile[0], profile[1], profile[2], players,
                            fontScale, language, expectedPhases));
                    observed.add(new BadgeLayoutCase(profile[0], profile[1], profile[2], players,
                            fontScale, language, observedPhases));
                }
            }
        }
        atf.gradle.audit.GradleInputs.fixture("Localized action layout matrix", "profiles", profiles.length,
                "playerCounts", List.of(3, 4, 5, 6), "fontScales", List.of(1f, 1.3f, 1.5f, 2f),
                "languages", List.of(HowToPlay.Language.values()), "scenarios", observed.size());
        var checks = new ExhaustiveMatrixChecks();
        assertEquals("All five profiles, four seat counts, four font scales and both languages remain covered", 160, observed.size());
        assertEquals("The independent oracle covers the complete population", expected.size(), observed.size());
        for (int index = 0; index < expected.size(); index++) {
            checks.at("Localized action case " + index);
            checks.equal("Every full phase label fits above its reference frame without clipping",
                    expected.get(index), observed.get(index));
        }
        assertEquals("Every planned action case was evaluated", 160L, checks.checkedPairs());
        checks.publish();
    }

    @Test public void longestLocalizedPhaseBadgeKeepsSeatFrameStableAcrossProfiles() {
        int[][] profiles = {{720, 1280, 360}, {1080, 1920, 440}, {1080, 2448, 440},
                {1200, 1920, 320}, {1440, 2560, 560}};
        List<StableBadgeCase> expected = new java.util.ArrayList<>(), observed = new java.util.ArrayList<>();
        for (int[] profile : profiles) for (float fontScale : new float[]{1f, 1.3f, 1.5f, 2f})
            for (var language : HowToPlay.Language.values()) {
                float density = profile[2] / 160f;
                int tableWidthDp = Math.min(760, Math.round(profile[0] / density) - 40);
                int seatWidthPx = Math.round(ro.cardtable.ui.table.TableSizing.seatWidthDp(
                        tableWidthDp, profile[1] / density < 760 * Math.max(1f, fontScale)) * density);
                var copy = new WhistUiText(language);
                int biddingHeight = estimatedBadgeHeight(copy.seatTurnBadge(true), seatWidthPx,
                        density, fontScale);
                int playingHeight = estimatedBadgeHeight(copy.seatTurnBadge(false), seatWidthPx,
                        density, fontScale);
                int reservedHeight = PlayerSeatMetrics.stableBadgeHeightPx(biddingHeight, playingHeight);
                int naturalFrame = Math.round(43 * fontScale * density);
                int nameHeight = Math.round(16 * fontScale * density);
                boolean compact = profile[1] / density < 760 * Math.max(1f, fontScale);
                int headingHeight = compact ? Math.round(20 * density) : nameHeight + Math.round(16 * density);
                int reference = PlayerSeatMetrics.referenceFrameHeightPx(naturalFrame, nameHeight, headingHeight);
                int gap = Math.max(1, Math.round(3 * density));
                var bidding = PlayerSeatMetrics.arrange(reference, Math.max(biddingHeight, reservedHeight), gap);
                var playing = PlayerSeatMetrics.arrange(reference, Math.max(playingHeight, reservedHeight), gap);
                var expectedPlan = PlayerSeatMetrics.arrange(reference,
                        Math.max(biddingHeight, playingHeight), gap);
                expected.add(new StableBadgeCase(profile[0], profile[1], profile[2], fontScale, language,
                        Math.max(biddingHeight, playingHeight), expectedPlan, expectedPlan));
                observed.add(new StableBadgeCase(profile[0], profile[1], profile[2], fontScale, language,
                        reservedHeight, bidding, playing));
            }
        atf.gradle.audit.GradleInputs.fixture("Stable phase badge matrix", "profiles", profiles.length,
                "fontScales", List.of(1f, 1.3f, 1.5f, 2f), "languages",
                List.of(HowToPlay.Language.values()), "scenarios", observed.size());
        assertEquals("One measured slot keeps each seat frame identical between bidding and play",
                expected, observed);
    }

    private static int estimatedBadgeHeight(String text, int widthPx, float density, float fontScale) {
        int glyphWidth = (int) Math.ceil(text.length() * 7 * fontScale * density);
        int lines = Math.max(1, (glyphWidth + widthPx - 1) / widthPx);
        return lines * (int) Math.ceil(13 * fontScale * density);
    }

    private record BadgePhaseCase(boolean bidding, boolean labelPresent, PlayerSeatMetrics.Plan plan) { }
    private record BadgeLayoutCase(int widthPx, int heightPx, int densityDpi, int players,
            float fontScale, HowToPlay.Language language, List<BadgePhaseCase> phases) { }
    private record StableBadgeCase(int widthPx, int heightPx, int densityDpi, float fontScale,
            HowToPlay.Language language, int reservedHeight, PlayerSeatMetrics.Plan bidding,
            PlayerSeatMetrics.Plan playing) { }
}
