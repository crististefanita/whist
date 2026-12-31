package ro.cardtable.ui.hand;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public final class HandLayoutMetricsTest {
    @Test public void longerHandsPreserveTheEightCardPitchAtFractionalDensities() {
        int[] widthsDp = {280, 313, 353, 560};
        float[] densities = {1f, 1.5f, 2.25f, 2.625f, 2.75f, 3.5f};
        for (int widthDp : widthsDp) {
            for (float density : densities) {
                int viewport = Math.round(widthDp * density);
                int indexWidth = Math.round(17 * density);
                var reference = HandLayoutMetrics.fan(8, viewport, density, 1f, indexWidth);
                for (int count = 9; count <= 17; count++) {
                    var fan = HandLayoutMetrics.fan(count, viewport, density, 1f, indexWidth);
                    String profile = " at width " + widthDp + ", density " + density + ", cards " + count;
                    int content = reference.cardWidth() + (count - 1) * reference.advance();
                    assertEquals("Eight-card face width" + profile, reference.cardWidth(), fan.cardWidth());
                    assertEquals("Eight-card pitch" + profile, reference.advance(), fan.advance());
                    assertEquals("Full scrollable hand width" + profile, Math.max(viewport, content), fan.width());
                    assertTrue("Complete last face" + profile, fan.left(count - 1) + fan.cardWidth() <= fan.width());
                    for (int card = 1; card < count; card++) {
                        assertTrue("Readable index at gap " + card + profile,
                                fan.left(card) - fan.left(card - 1) >= indexWidth);
                    }
                }
            }
        }
    }
}
