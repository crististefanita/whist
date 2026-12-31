package atf.tests.learning.selection;

import atf.android.evidence.component.ComponentInputs;
import atf.testkit.AtfComponentTest;
import atf.tests.governance.support.GovernanceProject;
import atf.tests.learning.*;
import atf.tests.reporting.GameReportAudit;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import static atf.testkit.assertions.AuditedAssertions.*;

@AtfComponentTest @ExtendWith(GameReportAudit.class)
class EvidenceSelectionComponentTest {
    @TempDir Path root;

    @Test void boundedPopulationsReadEachCaptureOnceAndKeepAllMandatoryOutcomes(ComponentInputs inputs) throws Exception {
        var profile = SelectionFixture.JSON.readTree(GovernanceProject.locateProjectRoot().resolve("config/report-selection-profile.json").toFile());
        inputs.add("Declared selector resource profile", profile.toPrettyString());
        inputs.add("Preconditions and oracle", "Immutable receipts with reversed IDs, three passing families, configured collections, quality gates, all outcomes, Unicode context and repeated optional fingerprints. Independent literals define the selected IDs and captured interval totals.");
        int heapMiB = profile.path("childHeapMiB").asInt();
        int processors = profile.path("childActiveProcessors").asInt();
        int timeoutSeconds = profile.path("timeoutSeconds").asInt();
        String executable = System.getProperty("os.name").startsWith("Windows") ? "java.exe" : "java";
        String java = Path.of(System.getProperty("java.home"), "bin", executable).toString();
        for (var size : profile.path("populations")) {
            int population = size.asInt();
            for (boolean mostlyFailed : new boolean[]{false, true}) {
                var log = root.resolve("population-" + population + "-" + mostlyFailed + ".log");
                var child = new ProcessBuilder(java, "-Xmx" + heapMiB + "m", "-XX:ActiveProcessorCount=" + processors,
                        "-cp", System.getProperty("java.class.path"), SelectionCostProbe.class.getName(),
                        size.asText(), Boolean.toString(mostlyFailed)).redirectErrorStream(true).redirectOutput(log.toFile()).start();
                boolean completed;
                try {
                    completed = child.waitFor(timeoutSeconds, TimeUnit.SECONDS);
                } finally {
                    if (child.isAlive()) {
                        child.destroyForcibly();
                        child.waitFor(10, TimeUnit.SECONDS);
                    }
                }
                String profileName = population + "/mostlyFailed=" + mostlyFailed;
                String output = Files.readString(log);
                inputs.add("Original child " + profileName, output);
                assertTrue(completed, "Independent selector child completed for " + profileName);
                assertEquals(0, child.exitValue(), "Independent selection oracle completed for " + profileName);
                var observed = SelectionFixture.JSON.readTree(output.trim());
                assertEquals(List.of("PASS", population, Boolean.toString(mostlyFailed)),
                        List.of(observed.path("status").asText(), observed.path("population").asInt(), observed.path("mostlyFailed").asText()),
                        "Child verdict, population and composition for " + profileName);
                assertEquals(List.of(population, observed.path("expectedRetained").asInt(), observed.path("expectedIdsSha256").asText()),
                        List.of(observed.path("snapshots").asInt(), observed.path("retained").asInt(), observed.path("actualIdsSha256").asText()),
                        "Snapshot count, retained count and ordered selection hash for " + profileName);
                long maximumHeap = observed.path("maximumHeapBytes").asLong();
                assertTrue(maximumHeap > 0 && maximumHeap <= heapMiB * 1024L * 1024L, "Child heap stays within its declared limit");
                assertTrue(observed.path("retained").asLong() >= observed.path("mandatory").asLong(), "Every failure, gate and required collection stays selected");
            }
        }
    }

    @Test void completeCompositionKeepsOriginalValuesAndRejectsChangedCaptures(ComponentInputs inputs) throws Exception {
        var fixture = SelectionFixture.population(8, true);
        var manifest = SelectionFixture.JSON.createObjectNode().put("schemaVersion", 1).put("capturedInvocations", 8);
        var rows = manifest.putArray("receipts");
        for (var input : fixture.inputs()) {
            String file = input.source().getFileName().toString();
            byte[] bytes = SelectionFixture.JSON.writeValueAsBytes(input.receipt());Files.write(root.resolve(file), bytes);
            rows.addObject().put("file", file).put("invocationId", input.receipt().path("invocationId").asText()).put("sha256", LearningRunReport.hash(bytes));
        }
        Path manifestPath = root.resolve("manifest.json");Files.write(manifestPath, SelectionFixture.JSON.writeValueAsBytes(manifest));
        var loaded = LearningRunReport.load(root, manifestPath);
        var selection = EvidenceSelection.choose(loaded, SelectionFixture.policy(EvidencePolicy.DetailLevel.FULL));
        inputs.add("Preconditions", "Eight constructed receipt files, mostly failed; original integer comparisons and Unicode context. FULL keeps every invocation; tiny optional fingerprint budget never truncates required inputs. Generated HTML is a temporary inspection fixture, not extra test evidence.");
        inputs.add("Original selected IDs, verdicts and hashes", SelectionFixture.JSON.writeValueAsString(loaded.stream().map(i -> Map.of("id", i.receipt().path("invocationId").asText(), "status", i.receipt().path("status").asText(), "sha256", i.sha256())).toList()));
        Path report = root.resolve("constructed-report.html");
        LearningRunReport.publish(report, selection);
        assertEquals(8L, LearningReportHtmlAudit.verify(report, loaded), "Each original comparison, context, cause, status and timing survives real rendering");
        LearningReportHtmlAudit.verifyScope(report, selection);
        assertEquals(8, selection.inputs().size(), "Optional budgets never remove mandatory FULL invocations");
        var document = org.jsoup.Jsoup.parse(Files.readString(report));
        var context = document.select("pre").stream().filter(e -> e.wholeText().contains("Ω <literal>")).findFirst().orElseThrow();
        context.text(context.wholeText().replace("Ω <literal>", "CHANGED"));
        Path mutant = root.resolve("changed-report.html");Files.writeString(mutant, document.outerHtml());
        assertThrows(IllegalArgumentException.class, () -> LearningReportHtmlAudit.verify(mutant, loaded), "Changed mandatory context cannot pass the original-value oracle");

        var truncated = manifest.deepCopy();
        truncated.remove("capturedInvocations");
        truncated.put("capturedGameplayInvocations", 7).put("capturedQualityInvocations", 1);
        truncated.withArray("receipts").remove(7);
        Path truncatedPath = root.resolve("truncated-manifest.json");
        Files.write(truncatedPath, SelectionFixture.JSON.writeValueAsBytes(truncated));
        var refusal = assertThrows(IllegalArgumentException.class, () -> LearningRunReport.load(root, truncatedPath));
        assertEquals("Selected invocation inventory changed", refusal.getMessage());

        Files.writeString(root.resolve(rows.get(0).path("file").asText()), "changed capture");
        assertThrows(IllegalArgumentException.class, () -> LearningRunReport.load(root, manifestPath), "Changed source bytes are refused before composition");
        Path refusedReport = root.resolve("refused-changed-source.html");
        var changed = assertThrows(IllegalArgumentException.class, () -> LearningRunReport.publish(refusedReport, selection));
        assertEquals("Changed or repeated source invocation", changed.getMessage());
        assertFalse(Files.exists(refusedReport), "A changed source cannot leave a partial report");
        inputs.add("Changed source refusal", "Manifest loading and publication from the admitted selection both refuse the changed receipt; no new HTML was written.");
    }
}
