package ro.whistlab.core.ai.simulation;

import java.util.EnumMap;
import java.util.Map;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

public class SearchWorkUnitTest {
    @Test
    public void metricsOwnTheCallerEvents() {
        var callerEvents = new EnumMap<SearchWork.Event, Long>(SearchWork.Event.class);
        callerEvents.put(SearchWork.Event.SAMPLE, 1L);
        var metrics = new SearchWork.Metrics(1, callerEvents, "NONE", 0);

        callerEvents.put(SearchWork.Event.SAMPLE, 2L);
        callerEvents.put(SearchWork.Event.WORLD, 1L);

        assertEquals(Map.of(SearchWork.Event.SAMPLE, 1L), metrics.events());
        assertThrows(UnsupportedOperationException.class, () -> metrics.events().clear());
    }

    @Test
    public void snapshotRetainsWorkAndEventsAfterLaterCheckpoints() {
        try (var scope = SearchWork.measure(2)) {
            SearchCancellation.check();
            SearchWork.event(SearchWork.Event.SAMPLE);
            var snapshot = scope.snapshot();

            SearchCancellation.check();
            SearchWork.event(SearchWork.Event.SAMPLE);

            assertEquals(1, snapshot.workUnits());
            assertEquals(Long.valueOf(1), snapshot.events().get(SearchWork.Event.SAMPLE));
            assertThrows(UnsupportedOperationException.class, () -> snapshot.events().clear());
        }
    }
}
