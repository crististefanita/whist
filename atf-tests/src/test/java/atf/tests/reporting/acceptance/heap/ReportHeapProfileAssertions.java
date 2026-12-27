package atf.tests.reporting.acceptance.heap;

import atf.android.evidence.component.publication.ComponentReportPublication;
import com.fasterxml.jackson.databind.JsonNode;
import java.util.HashSet;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

final class ReportHeapProfileAssertions {
    private ReportHeapProfileAssertions() {}

    static void assertOrthogonalProfileMatrix(JsonNode profile) {
        assertEquals("WHIST_REPORT_HEAP_QUALIFICATION", profile.path("kind").asText());
        assertEquals(6, profile.path("profiles").size(), "Baseline, four isolated resource axes and one combined envelope are declared");
        assertTrue(profile.path("childHeapMiB").asInt() > 0 && profile.path("childHeapMiB").asInt() <= 768,
                "The profile cannot silently increase the suite heap");
        assertEquals(ComponentReportPublication.DEFAULT_MAX_BYTES,
                profile.path("maximumReportBytes").asLong(), "The fixture qualifies the actual default artifact guard");
        JsonNode baseline = profile.path("baseline");
        assertTrue(baseline.path("comparisons").asInt() > 0 && baseline.path("valueCharacters").asInt() > 0,
                "The baseline is positive");
        assertEquals(1, baseline.path("capturedFailures").asInt(), "The baseline keeps one failure");
        assertEquals(2, baseline.path("mediaImages").asInt(), "The baseline keeps two inline captures");
        var names = new HashSet<String>();
        for (JsonNode candidate : profile.path("profiles")) {
            String name = candidate.path("name").asText();
            assertTrue(names.add(name), "Profile names are unique");
            int comparisons = candidate.path("comparisons").asInt();
            int characters = candidate.path("valueCharacters").asInt();
            int failures = candidate.path("capturedFailures").asInt();
            int images = candidate.path("mediaImages").asInt();
            assertTrue(comparisons > 0 && failures > 0 && failures <= comparisons && characters > 0,
                    "Each profile has a valid independent population: " + name);
            assertTrue(images > 0 && images <= 64, "Each profile keeps a bounded, positive inline capture population: " + name);
            if (name.equals("baseline")) {
                assertEquals(baseline.path("comparisons").asInt(), comparisons);
                assertEquals(baseline.path("valueCharacters").asInt(), characters);
                assertEquals(baseline.path("capturedFailures").asInt(), failures);
                assertEquals(baseline.path("mediaImages").asInt(), images);
            } else if (name.equals("comparison-volume")) {
                assertTrue(comparisons > baseline.path("comparisons").asInt());
                assertEquals(baseline.path("valueCharacters").asInt(), characters);
                assertEquals(baseline.path("capturedFailures").asInt(), failures);
                assertEquals(baseline.path("mediaImages").asInt(), images);
            } else if (name.equals("body-volume")) {
                assertEquals(baseline.path("comparisons").asInt(), comparisons);
                assertTrue(characters > baseline.path("valueCharacters").asInt());
                assertEquals(baseline.path("capturedFailures").asInt(), failures);
                assertEquals(baseline.path("mediaImages").asInt(), images);
            } else if (name.equals("failure-density")) {
                assertEquals(baseline.path("comparisons").asInt(), comparisons);
                assertEquals(baseline.path("valueCharacters").asInt(), characters);
                assertTrue(failures > baseline.path("capturedFailures").asInt());
                assertEquals(baseline.path("mediaImages").asInt(), images);
            } else if (name.equals("capture-volume")) {
                assertEquals(baseline.path("comparisons").asInt(), comparisons);
                assertEquals(baseline.path("valueCharacters").asInt(), characters);
                assertEquals(baseline.path("capturedFailures").asInt(), failures);
                assertTrue(images > baseline.path("mediaImages").asInt());
            } else if (name.equals("combined-envelope")) {
                assertTrue(comparisons > baseline.path("comparisons").asInt());
                assertTrue(characters > baseline.path("valueCharacters").asInt());
                assertTrue(failures > baseline.path("capturedFailures").asInt());
                assertTrue(images > baseline.path("mediaImages").asInt());
            } else throw new AssertionError("Unowned consumer profile axis: " + name);
        }
        assertEquals(List.of("baseline", "body-volume", "capture-volume", "combined-envelope", "comparison-volume", "failure-density"),
                names.stream().sorted().toList(), "Every declared axis has exactly one owner");
    }
}
