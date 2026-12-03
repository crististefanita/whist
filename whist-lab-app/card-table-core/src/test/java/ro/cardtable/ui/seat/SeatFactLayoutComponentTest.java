package ro.cardtable.ui.seat;

import atf.gradle.audit.GradleAuditedTest;
import atf.gradle.audit.GradleInputs;
import java.util.List;
import org.junit.Test;
import static atf.gradle.audit.assertions.GradleAssertions.assertEquals;

public final class SeatFactLayoutComponentTest extends GradleAuditedTest {
    @Test public void keepsLayoutStableWhileTheReservedValueWidthCanStillFitLargerAmounts() {
        GradleInputs.fixture("One through four displayed digits", "available", 99, "label", 54,
                "reserved width", 42, "gap", 4);
        for (int value : List.of(11, 22, 33, 42)) {
            assertEquals("Changing an amount within its reserved range preserves a stacked row", true,
                    SeatFactLayout.stacks(99, 54, value, 42, 4));
        }
        assertEquals("The reserved range can fit at its exact boundary", false,
                SeatFactLayout.stacks(100, 54, 11, 42, 4));
        assertEquals("A longer value can exceed its reserved width", true,
                SeatFactLayout.stacks(100, 54, 43, 42, 4));
    }
}
