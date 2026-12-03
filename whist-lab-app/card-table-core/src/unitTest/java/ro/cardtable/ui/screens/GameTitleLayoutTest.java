package ro.cardtable.ui.screens;

import org.junit.Test;
import static org.junit.Assert.assertEquals;

public final class GameTitleLayoutTest {
    @Test public void wrapsTheTitleBeforeMovingTheControlAndKeepsTheExactWidthBoundary() {
        assertEquals("An exact fit keeps the checkbox beside the title", new GameTitleLayout(56, 172, true),
                GameTitleLayout.measure(320, 48, 8, 172, 84));
        assertEquals("One less pixel keeps the checkbox inline while the wrapped title remains readable",
                new GameTitleLayout(56, 171, true),
                GameTitleLayout.measure(319, 48, 8, 172, 84));
        assertEquals("The checkbox moves below the title only when its useful width is too narrow",
                new GameTitleLayout(56, 163, false), GameTitleLayout.measure(219, 48, 8, 172, 84));
        assertEquals("The minimum useful wrapped width keeps the checkbox inline",
                new GameTitleLayout(56, 72, true), GameTitleLayout.measure(220, 48, 8, 172, 84));
        assertEquals("A settled hand keeps the full title width", new GameTitleLayout(56, 264, false),
                GameTitleLayout.measure(320, 48, 8, 172, 0));
    }
}
