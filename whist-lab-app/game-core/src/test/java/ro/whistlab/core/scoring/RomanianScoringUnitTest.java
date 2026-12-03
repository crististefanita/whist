package ro.whistlab.core.scoring;

import java.util.List;
import org.junit.Test;
import ro.whistlab.core.rules.RomanianScoring;

import static org.junit.Assert.assertEquals;

public class RomanianScoringUnitTest {
    @Test
    public void everyLegalOutcomePaysTheSelectedMagnitudeInBothDirections() {
        int comparisons = 0;
        for (int magnitude : List.of(5, 10)) {
            for (int size = 1; size <= 8; size++) {
                for (int won = 0; won <= size; won++) {
                    for (int bid = 0; bid <= size; bid++) {
                        for (int prior = -4; prior <= 4; prior++) {
                            var expected = expectedResult(won, bid, size, prior, magnitude);
                            var actual = RomanianScoring.score(won, bid, size, prior, magnitude, magnitude);
                            assertEquals("size=" + size + ", bid=" + bid + ", won=" + won
                                    + ", prior=" + prior + ", magnitude=" + magnitude, expected, actual);
                            comparisons++;
                        }
                    }
                }
            }
        }
        assertEquals("Every legal combination was compared", 5_112, comparisons);
    }

    private static RomanianScoring.Result expectedResult(int won, int bid, int size, int prior, int magnitude) {
        // Model the two independent series counters before encoding them as one signed value.
        boolean exact = won == bid;
        int increment = size > 1 ? 1 : 0;
        int wins = exact ? Math.max(prior, 0) + increment : 0;
        int misses = exact ? 0 : Math.max(-prior, 0) + increment;
        int bonus = wins == 5 ? magnitude : misses == 5 ? -magnitude : 0;
        int next = bonus == 0 ? wins - misses : 0;
        int base = exact ? 5 + won : -Math.abs(won - bid);
        return new RomanianScoring.Result(base, bonus, next);
    }
}
