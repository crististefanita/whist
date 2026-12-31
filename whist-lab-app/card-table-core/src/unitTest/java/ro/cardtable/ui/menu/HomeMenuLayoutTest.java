package ro.cardtable.ui.menu;

import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public final class HomeMenuLayoutTest {
    @Test
    public void shortAndroidViewportUsesCompactHeaderAtDefaultTextScale() {
        assertTrue(HomeMenuLayout.useCompactHeader(262, 393, 1f));
    }

    @Test
    public void tallerAndroidViewportKeepsTheStandardHeader() {
        assertFalse(HomeMenuLayout.useCompactHeader(393, 626, 1f));
        assertFalse(HomeMenuLayout.useCompactHeader(320, 497, 1f));
    }

    @Test
    public void largerTextKeepsTheReadableScrollableHeader() {
        assertFalse(HomeMenuLayout.useCompactHeader(262, 393, 1.3f));
    }
}
