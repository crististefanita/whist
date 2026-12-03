package ro.cardtable.ui.seat;

import java.util.List;
import org.junit.Test;
import static org.junit.Assert.assertEquals;

public final class SeatFactLayoutTest {
    private record Widths(int available, int label, int value, boolean stacked) { }

    @Test public void fitsExactWidthAndStacksOnlyWhenContentNeedsMoreSpace() {
        var cases = List.of(new Widths(100, 54, 42, false), new Widths(99, 54, 42, true),
                new Widths(100, 40, 48, false), new Widths(100, 59, 48, true),
                new Widths(156, 81, 71, false), new Widths(155, 81, 71, true));
        for (var widths : cases) {
            assertEquals("Stack without clipping when actual text exceeds the available width: " + widths,
                    widths.stacked(), SeatFactLayout.stacks(widths.available(), widths.label(), widths.value(), 0, 4));
        }
    }
}
