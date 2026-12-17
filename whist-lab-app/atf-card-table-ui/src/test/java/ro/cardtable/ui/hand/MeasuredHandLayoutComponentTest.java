package ro.cardtable.ui.hand;

import atf.gradle.audit.GradleAuditedTest;
import atf.gradle.audit.GradleInputs;
import org.junit.Test;

import static atf.gradle.audit.assertions.GradleAssertions.assertEquals;
import static atf.gradle.audit.assertions.GradleAssertions.assertTrue;

public final class MeasuredHandLayoutComponentTest extends GradleAuditedTest {
    @Test public void fitsTheTallViewportAndKeepsNarrowHandsPannable() {
        int[] bands = {54, 86, 56, 55, 86, 53, 56, 86, 55, 57, 55, 86, 54};
        int viewport = 970;
        int cardWidth = 173;
        int minimumAdvance = 50;
        GradleInputs.fixture("Tall native viewport with four double-digit ranks",
                "viewportPx", viewport, "cardWidthPx", cardWidth, "minimumAdvancePx", minimumAdvance,
                "indexBandsPx", bands);
        int[] fitted = MeasuredHandLayout.fit(viewport, cardWidth, minimumAdvance, bands);
        assertEquals("All thirteen positions fit", bands.length, fitted.length);
        int rightInset = viewport - fitted[bands.length - 1] - cardWidth;
        assertTrue("The whole hand fits with symmetric insets", fitted[0] >= 0
                && rightInset >= fitted[0] && rightInset - fitted[0] <= 1);
        for (int i = 0; i < fitted.length - 1; i++) {
            assertEquals("Each card exposes the measured index and the minimum touch lane",
                    Math.max(minimumAdvance, bands[i]), fitted[i + 1] - fitted[i]);
        }
        assertEquals("The same bands keep horizontal panning on a narrow screen", 0,
                MeasuredHandLayout.fit(700, cardWidth, minimumAdvance, bands).length);
    }
}
