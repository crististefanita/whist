package atf.tests.reporting;

import atf.reporting.configuration.ReportingSettings;
import atf.reporting.contract.AtfAssertion;
import atf.reporting.contract.AtfReportPorts;
import atf.reporting.contract.AtfReportStatus;
import atf.reporting.model.ReportField;
import atf.reporting.model.ReportObservation;
import atf.testkit.AtfUnitTest;
import atf.tests.learning.EvidencePolicy;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@AtfUnitTest
class GameReportPresentationUnitTest {
    @Test void typedSettingsRejectUnlimitedBodyOrBelowMinimumAssertionWidth() {
        var evidence = new EvidencePolicy(EvidencePolicy.DetailLevel.AUTO, 2, 2, 100, 1, 100);
        assertThrows(IllegalArgumentException.class, () -> GameReportConfiguration.from(evidence,
                new ReportingSettings(240, 0)));
        assertThrows(IllegalArgumentException.class, () -> GameReportConfiguration.from(evidence,
                new ReportingSettings(239, 100)));
    }

    @Test void loadedPolicyDoesNotChangeAfterYamlMutation(@TempDir Path directory) throws Exception {
        String yaml = """
                detailLevel: %s
                maxDetailedInvocations: 64
                maxDetailedComparisons: 10000
                maxDetailedContextCharacters: 250000
                passingExamplesPerFamily: 1
                optionalContextBudgetCharacters: 65536
                rowsPerGroup: %d
                """;
        Path file = directory.resolve("game.yaml");
        var settings = new ReportingSettings(240, 512);
        Files.writeString(file, yaml.formatted("SUMMARY", 7));
        var captured = GameReportConfiguration.load(file, settings);

        Files.writeString(file, yaml.formatted("FULL", 50));
        var current = GameReportConfiguration.load(file, settings);

        assertEquals(EvidencePolicy.DetailLevel.SUMMARY, captured.policy().mode());
        assertEquals(7, captured.policy().rowsPerGroup());
        assertEquals(512, captured.settings().bodyMaxDisplayCharacters());
        assertEquals(240, captured.settings().assertionMaxDisplayCharacters());
        assertEquals(EvidencePolicy.DetailLevel.FULL, current.policy().mode());
        assertEquals(50, current.policy().rowsPerGroup());
    }

    @Test void optionalBudgetHasExactBoundaryAndNeverUsesRawSensitiveValues() {
        for (var mode : EvidencePolicy.DetailLevel.values()) for (int length : new int[] { 7, 8, 9 }) {
            var p = new GameReportPresentation(new GameReportPolicy(mode, 2, 2, 512, 1, 8));
            var evidence = observation("x".repeat(length));
            if (mode == EvidencePolicy.DetailLevel.FULL && length > 8)
                assertThrows(IllegalArgumentException.class, () -> p.retainOptional(evidence));
            else assertEquals(mode != EvidencePolicy.DetailLevel.SUMMARY && length <= 8, p.retainOptional(evidence));
            assertEquals(length, p.originalCharacters);
        }
        var p = new GameReportPresentation(new GameReportPolicy(EvidencePolicy.DetailLevel.AUTO, 2, 2, 512, 1, 14));
        var secret = new ReportObservation("secret", List.of(
                new ReportField("password", "sensitive-value-that-must-never-be-counted-as-retained")),
                List.of(), List.of());
        assertTrue(p.retainOptional(secret));
        assertEquals(14, p.retainedCharacters);
    }

    @Test void requiredFieldsAreGroupedInOrderAndKeepTheFullLastValue() {
        var presentation = new GameReportPresentation(new GameReportPolicy(
                EvidencePolicy.DetailLevel.AUTO, 2, 2, 512, 2, 8));
        String last = "complete-".repeat(35) + "tail";
        var fields = List.of(
                new ReportField("North", "12"),
                new ReportField("East", "7"),
                new ReportField("South", "-2"),
                new ReportField("West", "0"),
                new ReportField("Hand details", last));
        var groups = presentation.required(new ReportObservation("Captured table", fields, List.of(), List.of()));

        assertEquals(List.of(2, 2, 1), groups.stream().map(group -> group.fields().size()).toList());
        var projected = groups.stream().flatMap(group -> group.fields().stream()).toList();
        assertEquals(List.of("North", "East", "South", "West", "Hand details"),
                projected.stream().map(ReportField::name).toList());
        assertEquals(List.of("12", "7", "-2", "0", last),
                projected.stream().map(ReportField::value).toList());
        var bodies = groups.stream().flatMap(group -> group.bodies().stream()).toList();
        assertEquals(1, bodies.size());
        assertEquals(last, bodies.getFirst().text());
    }

    @Test void mandatoryEvidenceDoesNotConsumeTheOptionalItemOrCharacterBudget() {
        var presentation = new GameReportPresentation(new GameReportPolicy(
                EvidencePolicy.DetailLevel.AUTO, 2, 2, 512, 2, 8));
        assertTrue(presentation.retainOptional(observation("1234567")));
        var required = new ReportObservation("Required table state",
                List.of(new ReportField("Full state", "x".repeat(300))), List.of(), List.of());
        presentation.required(required);
        assertTrue(presentation.retainOptional(observation("8")));
        assertFalse(presentation.retainOptional(observation("omitted")));

        assertEquals(List.of("3 / 2 / 1", "15 / 8 / 7"),
                presentation.inventory().fields().stream().limit(2).map(ReportField::value).toList());
    }

    @Test void capturedSelectionAndPresentationShareOneOptionalBudget() {
        var presentation = new GameReportPresentation(new GameReportPolicy(
                EvidencePolicy.DetailLevel.AUTO, 2, 2, 512, 2, 8));
        assertThrows(IllegalArgumentException.class, () -> presentation.reserveOptionalContext(2, 1, 11, 9));

        presentation.reserveOptionalContext(2, 1, 11, 7);
        assertThrows(IllegalStateException.class, () -> presentation.reserveOptionalContext(2, 1, 11, 7));
        assertTrue(presentation.retainOptional(observation("A")));
        assertFalse(presentation.retainOptional(observation("SHOULD-OMIT")));

        assertEquals(List.of("4 / 2 / 2", "23 / 8 / 15"),
                presentation.inventory().fields().stream().limit(2).map(ReportField::value).toList());
    }

    @Test void autoAndSummaryAccountForOptionalContextAcrossOwners() {
        var auto = new GameReportPresentation(new GameReportPolicy(
                EvidencePolicy.DetailLevel.AUTO, 2, 20, 512, 3, 8));
        assertOwner(observeOwner(auto, "North", "12"), "North", "12", true, "1 / 1 / 0", "5 / 5 / 0");
        assertOwner(observeOwner(auto, "East", "-3"), "East", "-3", false, "2 / 1 / 1", "9 / 5 / 4");

        var summary = new GameReportPresentation(new GameReportPolicy(
                EvidencePolicy.DetailLevel.SUMMARY, 2, 20, 512, 3, 8));
        assertOwner(observeOwner(summary, "North", "12"), "North", "12", false, "1 / 0 / 1", "5 / 0 / 5");
        assertOwner(observeOwner(summary, "East", "-3"), "East", "-3", false, "2 / 0 / 2", "9 / 0 / 9");
    }

    @Test void singleOwnerKeepsOrderedAssertionGroupsAndCompleteFailureOperands() {
        var observations = new ArrayList<ReportObservation>();
        var groups = new ArrayList<RecordedGroup>();
        var projection = new GameReportPresentation(new GameReportPolicy(
                EvidencePolicy.DetailLevel.AUTO, 2, 20, 512, 10, 32));
        String expected = "x".repeat(300) + "expected-final";
        String actual = "x".repeat(300) + "actual-final";
        var rows = List.of(new AtfAssertion("First", "0", "0", true),
                new AtfAssertion("Second", "-1", "-1", true),
                new AtfAssertion("Third", "-2", "-2", true),
                new AtfAssertion("Fourth", "-3", "-3", true),
                new AtfAssertion("Final comparison", expected, actual, false));
        String title = "Captured game comparisons";
        try (var phase = new GameReportPhase(new RecordingPhase(observations, groups), projection);
             var step = phase.startAssertionStep(title)) {
            step.assertions(rows);
            step.complete(AtfReportStatus.FAIL);
        }

        assertEquals(List.of(
                new RecordedGroup(rows.subList(0, 2), AtfReportStatus.PASS),
                new RecordedGroup(rows.subList(2, 4), AtfReportStatus.PASS),
                new RecordedGroup(rows.subList(4, 5), AtfReportStatus.FAIL)), groups);
        assertEquals(1, observations.size());
        var completeValues = observations.getFirst();
        assertEquals(List.of(new ReportField("Original assertion group", title)), completeValues.fields());
        assertEquals(List.of(
                new ReportObservation.Body("Comparison 5 · expected", expected, ReportObservation.Format.TEXT),
                new ReportObservation.Body("Comparison 5 · actual", actual, ReportObservation.Format.TEXT)),
                completeValues.bodies());
    }

    @Test void fullKeepsBothOwnersWithOneRunBudget() {
        var presentation = new GameReportPresentation(new GameReportPolicy(
                EvidencePolicy.DetailLevel.FULL, 2, 20, 512, 3, 9));

        assertOwner(observeOwner(presentation, "North", "12"), "North", "12", true, "1 / 1 / 0", "5 / 5 / 0");
        assertOwner(observeOwner(presentation, "East", "-3"), "East", "-3", true, "2 / 2 / 0", "9 / 9 / 0");

        var refusal = assertThrows(IllegalArgumentException.class, () -> observeOwner(presentation, "South", "7"));
        assertTrue(refusal.getMessage().contains("FULL optional evidence exceeds the configured run budget"));
        assertSame(refusal, presentation.refusal);
    }

    @Test void standaloneFullRetainsBothOriginalOptionalObservations() {
        var observations = new ArrayList<ReportObservation>();
        var presentation = new GameReportPresentation(new GameReportPolicy(
                EvidencePolicy.DetailLevel.FULL, 2, 20, 512, 10, 4096));
        String small = "SMALL-OPTIONAL";
        String large = "LARGE-OPTIONAL-" + "x".repeat(100);

        try (var phase = new GameReportPhase(new RecordingPhase(observations, new ArrayList<>()), presentation)) {
            GameReportPhase.optional(phase, observation(small));
            GameReportPhase.optional(phase, observation(large));
            phase.complete(AtfReportStatus.INFO);
        }

        assertEquals(3, observations.size());
        assertEquals(List.of(small, large), observations.subList(0, 2).stream()
                .map(item -> item.fields().getFirst().value()).toList());
        assertEquals(List.of("2 / 2 / 0", "129 / 129 / 0"), observations.getLast().fields().stream()
                .limit(2).map(ReportField::value).toList());
    }

    @Test void fullRequiredJsonHasItsOwnBoundaryAfterOptionalOverflow() {
        var presentation = new GameReportPresentation(new GameReportPolicy(
                EvidencePolicy.DetailLevel.FULL, 2, 2, 256, 1, 8));
        String template = "\"%s\"";
        int payloadBudget = 256 - template.formatted("").length();
        assertTrue(presentation.retainOptional(observation("x".repeat(8))));
        var optional = assertThrows(IllegalArgumentException.class,
                () -> presentation.retainOptional(observation("x")));
        assertTrue(optional.getMessage().contains("FULL optional evidence exceeds the configured run budget"));

        String exact = template.formatted("x".repeat(payloadBudget));
        assertEquals(exact, presentation.required(requiredJson(exact)).getFirst().bodies().getFirst().text());
        var required = assertThrows(IllegalArgumentException.class,
                () -> presentation.required(requiredJson(template.formatted("x".repeat(payloadBudget + 1)))));
        assertTrue(required.getMessage().contains("Required JSON scalar exceeds body budget"));
        assertEquals(List.of("2 / 1 / 1", "9 / 8 / 1"),
                presentation.inventory().fields().stream().limit(2).map(ReportField::value).toList());
    }

    private static List<ReportObservation> observeOwner(GameReportPresentation presentation, String owner, String score) {
        var observations = new ArrayList<ReportObservation>();
        try (var phase = new GameReportPhase(new RecordingPhase(observations, new ArrayList<>()), presentation)) {
            phase.observation(new ReportObservation(owner + " state",
                    List.of(new ReportField("Score", score)), List.of(), List.of()));
            GameReportPhase.optional(phase, observation(owner));
            phase.complete(AtfReportStatus.PASS);
        }
        return observations;
    }

    private static void assertOwner(List<ReportObservation> observations, String owner, String score,
                                    boolean optionalRetained, String items, String characters) {
        String inventory = "Optional game context — cumulative run inventory";
        var titles = optionalRetained ? List.of(owner + " state", "optional", inventory)
                : List.of(owner + " state", inventory);
        assertEquals(titles, observations.stream().map(ReportObservation::title).toList());
        assertEquals(score, observations.getFirst().fields().getFirst().value());
        if (optionalRetained) {
            assertEquals(owner, observations.get(1).fields().getFirst().value());
        }
        assertEquals(List.of(items, characters), observations.getLast().fields().stream()
                .limit(2).map(ReportField::value).toList());
    }

    private record RecordedGroup(List<AtfAssertion> rows, AtfReportStatus status) { }

    private record RecordingPhase(List<ReportObservation> observations, List<RecordedGroup> groups)
            implements AtfReportPorts.Phase {
        @Override public void observation(ReportObservation observation) { observations.add(observation); }

        @Override public AtfReportPorts.AssertionStep startAssertionStep(String title) {
            return new AtfReportPorts.AssertionStep() {
                private final List<AtfAssertion> rows = new ArrayList<>();

                @Override public void assertions(Collection<AtfAssertion> values) { rows.addAll(values); }

                @Override public void complete(AtfReportStatus status) { groups.add(new RecordedGroup(List.copyOf(rows), status)); }

                @Override public void close() { }
            };
        }

        @Override public AtfReportPorts.Request startRequest(String title, String method, String path) {
            throw new UnsupportedOperationException("The phase records observations and assertions only");
        }

        @Override public void complete(AtfReportStatus status) { }

        @Override public void close() { }
    }

    private static ReportObservation requiredJson(String value) {
        return new ReportObservation("Required state", List.of(),
                List.of(new ReportObservation.Body("Required state", value, ReportObservation.Format.JSON)), List.of());
    }

    private static ReportObservation observation(String value) {
        return new ReportObservation("optional", List.of(new ReportField("note", value)),
                List.of(), List.of());
    }
}
