package ro.cardtable.ui.table;

import org.junit.Test;
import ro.cardtable.ui.table.trump.TrumpTileMetrics;
import static org.junit.Assert.*;

/** The original density/font/glyph oracle, without a platform or report producer. */
public class TrumpTileTextFitTest {
    @Test public void narrowerTrumpTileFitsLongValuesWithoutEnlargingTheFrame() {

        assertEquals("TrumpTileMetrics.WIDTH_DP must equal 57", 57, TrumpTileMetrics.WIDTH_DP);
        for (float density : new float[]{1, 1.5f, 2.625f, 2.75f, 3.5f}) {
            int available = Math.round(57 * density) - 2 * Math.round(4 * density)
                    - 2 * Math.round(5 * density);
            for (float fontScale : new float[]{1, 1.3f, 1.5f, 2}) {
                float nominal = 20 * fontScale * density;
                for (float measuredGlyphWidth : new float[]{20, 35, 48}) {
                    float measured = measuredGlyphWidth * fontScale * density;
                    float fitted = TrumpTileMetrics.fitTextSizePx(nominal, measured, available);
                    assertTrue("fitted <= nominal must hold", fitted <= nominal);
                    assertTrue("measured * fitted / nominal <= available + 0.01F must hold", measured * fitted / nominal <= available + 0.01f);
                    assertEquals("Repeated layout must start from the nominal size", fitted,
                            TrumpTileMetrics.fitTextSizePx(nominal, measured, available), 0);
                }
            }
        }
    }

    @Test public void aCommonFrameReservesTwoCompleteLinesAtEachDensityAndTextScale() {
        assertEquals(57, TrumpTileMetrics.WIDTH_DP);
        for (float density : new float[]{1f, 1.5f, 2.25f, 2.625f, 2.75f, 3f, 3.5f, 4f}) {
            for (float scale : new float[]{1f, 1.15f, 1.3f, 1.5f, 2f}) {
                int heading = (int) Math.ceil(11 * density * scale);
                int value = (int) Math.ceil(24 * density * scale);
                int height = TrumpTileMetrics.heightPx(density, heading, value);
                int padding = Math.round(4 * density);
                int gap = Math.round(2 * density);
                String profile = "density=" + density + ", text scale=" + scale;
                assertTrue(profile, height >= Math.round(48 * density));
                assertTrue(profile, height - 2 * padding - gap >= heading + value);
            }
        }
        assertEquals(48, TrumpTileMetrics.heightPx(1f, 11, 24));
        assertEquals(80, TrumpTileMetrics.heightPx(1f, 22, 48));
    }

    @Test public void longValuesFitTheFrameWithoutChangingItsWidthOrGrowingSmallText() {
        for (float density : new float[]{1f, 2.25f, 2.75f, 3.5f}) {
            int available = Math.round(57 * density) - 2 * Math.round(4 * density);
            for (float nominal : new float[]{9f, 20f, 30f, 40f}) {
                float size = nominal * density;
                for (float measured : new float[]{8f, 35f, 68f, 140f}) {
                    float width = measured * density;
                    float fitted = TrumpTileMetrics.fitTextSizePx(size, width, available);
                    String profile = "density=" + density + ", nominal height=" + nominal
                            + ", measured width=" + measured;
                    assertTrue(profile, fitted > 0 && fitted <= size);
                    assertTrue(profile, width * fitted / size <= available + 0.001f);
                    if (width <= available) assertEquals(profile, size, fitted, 0f);
                }
            }
        }
    }

    @Test public void invalidMeasurementsFailBeforeAnUnusableFrameIsDeclared() {
        for (float density : new float[]{0f, -1f, Float.NaN, Float.POSITIVE_INFINITY}) {
            assertThrows(IllegalArgumentException.class, () -> TrumpTileMetrics.heightPx(density, 11, 24));
        }
        assertThrows(IllegalArgumentException.class, () -> TrumpTileMetrics.heightPx(1f, 0, 24));
        assertThrows(IllegalArgumentException.class, () -> TrumpTileMetrics.heightPx(1f, 11, -1));
    }

}
