package atf.tests.reporting.acceptance.heap;

import atf.android.evidence.component.ComponentInputs;
import atf.testkit.AtfComponentTest;
import atf.tests.governance.support.GovernanceProject;
import atf.tests.reporting.GameReportAudit;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import static atf.testkit.assertions.AuditedAssertions.*;

@AtfComponentTest @ExtendWith(GameReportAudit.class)
class ReportHeapComponentTest {
    private static final List<String> PUBLICATION_STAGES = List.of("RENDER_AND_FINALIZE", "VERIFY", "PROMOTE");

    @TempDir Path root;

    static atf.reporting.contract.AtfReportPorts.Session openFixtureRenderer(Path report,
            atf.reporting.configuration.ReportingSettings settings) {
        return new atf.reporting.extent.session.ExtentReportSession(report, settings);
    }

    @Test void orthogonalConsumerProfilesRetainEveryFailureAndValueUnderTheDeclaredHeap(ComponentInputs inputs) throws Exception {
        var source = GovernanceProject.locateProjectRoot();
        var profile = new ObjectMapper().readTree(source.resolve("config/report-heap-profile.json").toFile());
        inputs.add("Declared resource profile", profile.toPrettyString());
        inputs.add("Independent expected population", "Every profile contains comparisons rows, exactly capturedFailures deliberate mismatches and mediaImages inline PNG comparisons. Each full body is owner=i; value=x repeated valueCharacters times; final=i;. Synthetic rows are not extra JUnit tests.");
        assertOrthogonalProfileMatrix(profile);
        inputs.add("Qualification limits", "Real pinned Reporting JAR; isolated child per consumer profile; comparison count, body size, failure density and capture count vary independently, followed by a combined envelope profile. Synthetic PNG bytes only; no product screenshots, emulator or APK. Rendering and navigation remain one combined opaque library phase; pool peaks are cumulative upper bounds, not isolated phase measurements.");
        inputs.add("Allocation measurement", "JVM allocation-counter deltas on the publication thread for composition, session close and artifact verification. Counts exclude other threads and describe allocations, not retained or peak heap.");
        for (JsonNode candidate : profile.path("profiles")) verifyPopulation(inputs, profile, candidate);
    }

    @Test void invalidProfileCouplingIsRejectedBeforeAnyChildStarts(ComponentInputs inputs) throws Exception {
        var source = GovernanceProject.locateProjectRoot();
        var profile = (ObjectNode) new ObjectMapper().readTree(source.resolve("config/report-heap-profile.json").toFile());
        var bodyVolume = (ObjectNode) profile.path("profiles").get(2);
        bodyVolume.put("comparisons", profile.path("baseline").path("comparisons").asInt() * 2);
        inputs.add("Negative profile mutation", "The body-volume profile changes comparison count as well as value size; reject the coupled axis before spawning any renderer child.");
        inputs.add("Mutated profile", profile.toPrettyString());
        assertThrows(AssertionError.class, () -> assertOrthogonalProfileMatrix(profile),
                "A profile may vary exactly one declared resource axis from the baseline");
    }

    private static void assertOrthogonalProfileMatrix(JsonNode profile) {
        assertEquals("WHIST_REPORT_HEAP_QUALIFICATION", profile.path("kind").asText());
        assertEquals(6, profile.path("profiles").size(), "Baseline, four isolated resource axes and one combined envelope are declared");
        assertTrue(profile.path("childHeapMiB").asInt() > 0 && profile.path("childHeapMiB").asInt() <= 768,
                "The profile cannot silently increase the suite heap");
        assertEquals(atf.android.evidence.component.publication.ComponentReportPublication.DEFAULT_MAX_BYTES,
                profile.path("maximumReportBytes").asLong(), "The fixture qualifies the actual default artifact guard");
        JsonNode baseline = profile.path("baseline");
        assertTrue(baseline.path("comparisons").asInt() > 0 && baseline.path("valueCharacters").asInt() > 0,
                "The baseline is positive");
        assertEquals(1, baseline.path("capturedFailures").asInt(), "The baseline keeps one failure");
        assertEquals(2, baseline.path("mediaImages").asInt(), "The baseline keeps two inline captures");
        var names = new java.util.HashSet<String>();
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

    private void verifyPopulation(ComponentInputs inputs, JsonNode profile, JsonNode candidate) throws Exception {
        String name = candidate.path("name").asText();
        int population = candidate.path("comparisons").asInt();
        int characters = candidate.path("valueCharacters").asInt();
        int failures = candidate.path("capturedFailures").asInt();
        int imageCount = candidate.path("mediaImages").asInt();
        Path directory = Files.createDirectory(root.resolve(name));
        Path log = directory.resolve("child.log");
        String java = Path.of(System.getProperty("java.home"), "bin",
                System.getProperty("os.name").startsWith("Windows") ? "java.exe" : "java").toString();
        var process = new ProcessBuilder(java, "-Xmx" + profile.path("childHeapMiB").asInt() + "m", "-XX:ActiveProcessorCount=2",
                "-Djava.io.tmpdir=" + directory, "-cp", System.getProperty("java.class.path"), BoundedReportProbe.class.getName(),
                directory.toString(), Integer.toString(population), Integer.toString(characters), Integer.toString(failures),
                Integer.toString(imageCount),
                profile.path("maximumReportBytes").asText(), profile.path("bodyPartCharacters").asText())
                .redirectErrorStream(true).redirectOutput(log.toFile()).start();
        boolean finished;
        try {
            finished = process.waitFor(profile.path("timeoutSeconds").asInt(), TimeUnit.SECONDS);
        } finally {
            if (process.isAlive()) process.destroyForcibly();
        }
        if (!finished) process.waitFor(10, TimeUnit.SECONDS);

        String original = Files.readString(log);
        inputs.add("Original isolated child output — " + name, original);
        assertTrue(finished, "The child remains within its declared time budget; original output is captured");
        assertEquals(0, process.exitValue(), "The declared heap completes " + name + " publication and verification: " + original);

        String line = original.lines().filter(value -> value.startsWith("{\"status\":\"PASS\""))
                .reduce((left, right) -> right).orElseThrow();
        JsonNode observed = new ObjectMapper().readTree(line);
        assertEquals(name, observed.path("profile").asText());
        assertEquals(population, observed.path("comparisons").asInt());
        assertEquals(failures, observed.path("capturedFailures").asInt(), "Every deliberate mismatch remains visible");
        assertEquals(imageCount, observed.path("mediaComparisons").asInt(), "Synthetic PNG validations have their own authored assertion owners");
        assertEquals(imageCount, observed.path("mediaImages").asInt(), "The physical HTML retains the declared image population");
        assertTrue(observed.path("inlinePngCharacters").asLong() > 0, "The report records the inline payload volume");
        assertTrue(observed.path("profileParity").asBoolean(), "All authored comparison identities and body labels remain in the physical HTML");
        assertTrue(observed.path("mandatoryPngRetained").asBoolean(), "The original synthetic PNG remains inline after finalization");
        assertEquals(population, observed.path("completeValuesVerified").asInt(),
                "A streaming independent oracle verifies each full original value across body parts");

        JsonNode allocated = observed.path("publicationThreadAllocatedBytes");
        assertEquals(3, allocated.size(), "Composition, session close and verification have independent accounting");
        for (String stage : List.of("composition", "sessionClose", "verification")) {
            var bytes = allocated.path(stage);
            assertTrue(bytes.isIntegralNumber() && bytes.asLong() > 0,
                    "The publication thread allocated bytes during " + stage + " for " + name);
        }

        JsonNode publication = observed.path("publication");
        assertEquals("PASS", publication.path("status").asText());
        assertTrue(publication.path("maximumHeapBytes").asLong() <= profile.path("childHeapMiB").asLong() * 1024 * 1024,
                "The child heap is actually bounded");
        assertPublicationStages(publication.path("stages"));
        assertTrue(publication.path("bytes").asLong() < profile.path("maximumReportBytes").asLong(),
                "The accepted artifact is within the declared byte limit");
    }

    private static void assertPublicationStages(JsonNode stages) {
        var names = new ArrayList<String>();
        for (JsonNode stage : stages) names.add(stage.path("name").asText());
        assertEquals(PUBLICATION_STAGES, names, "The receipt names rendering/finalization, verification and promotion separately");
        for (JsonNode stage : stages) {
            assertEquals("PASS", stage.path("status").asText(), "Every publication stage is individually accepted");
            assertTrue(stage.path("elapsedNanos").asLong() > 0, "Every stage has a measured duration");
            assertTrue(stage.path("cumulativePoolPeakUpperBound").asLong() > 0,
                    "The receipt retains its cumulative pool bound without presenting it as an isolated phase peak");
        }
    }
}
