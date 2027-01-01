package atf.tests.reporting;

import atf.android.evidence.component.ComponentInputs;
import atf.testkit.AtfComponentTest;
import atf.tests.learning.EvidenceSelectionPolicyUnitTest;
import atf.tests.learning.InlineComparisonValuesUnitTest;
import atf.tests.learning.LearningReceiptAdmissionUnitTest;
import atf.tests.learning.LearningReportHtmlAuditUnitTest;
import atf.tests.reporting.acceptance.ComponentPublicationRefusalUnitTest;
import atf.tests.reporting.acceptance.NativeModuleResultsUnitTest;
import atf.tests.reporting.acceptance.heap.ReportHeapProfileUnitTest;
import atf.tests.reporting.autonomy.DetachedReviewUnitTest;
import atf.tests.reporting.autonomy.StandaloneReportReferencesUnitTest;
import atf.tests.reporting.text.ReportTextValueMatcherTest;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.junit.platform.engine.discovery.DiscoverySelectors;
import org.junit.platform.engine.support.descriptor.MethodSource;
import org.junit.platform.launcher.EngineFilter;
import org.junit.platform.launcher.TagFilter;
import org.junit.platform.launcher.TestIdentifier;
import org.junit.platform.launcher.TestPlan;
import org.junit.platform.launcher.core.LauncherConfig;
import org.junit.platform.launcher.core.LauncherDiscoveryRequestBuilder;
import org.junit.platform.launcher.core.LauncherFactory;
import org.junit.platform.launcher.listeners.SummaryGeneratingListener;
import ro.cardtable.testing.browser.reporting.BrowserEvidenceShapeUnitTest;
import ro.cardtable.testing.browser.reporting.BrowserFlowBudgetUnitTest;

import static atf.testkit.assertions.AuditedAssertions.assertEquals;
import static java.util.Map.entry;
import static java.util.stream.Collectors.counting;
import static java.util.stream.Collectors.groupingBy;
import static java.util.stream.Collectors.toMap;

/** Reporting qualification requires independent Jupiter results for pure report values, presentation and selection. */
@AtfComponentTest
class GameEvidenceBodiesContractTest {
    @RegisterExtension static final GameReportAudit AUDIT = new GameReportAudit();

    @Test void reportBodyUnitsPass(ComponentInputs inputs) {
        Map<Class<?>, Long> unitPopulation = Map.ofEntries(
                entry(GameEvidenceBodiesUnitTest.class, 8L),
                entry(ReportTextValueMatcherTest.class, 3L),
                entry(GameReportTextAuditContractTest.class, 3L),
                entry(EvidenceSelectionPolicyUnitTest.class, 15L),
                entry(GameReportPresentationUnitTest.class, 10L),
                entry(DetachedReviewUnitTest.class, 1L),
                entry(StandaloneReportReferencesUnitTest.class, 7L),
                entry(InlineComparisonValuesUnitTest.class, 2L),
                entry(LearningReceiptAdmissionUnitTest.class, 8L),
                entry(LearningReportHtmlAuditUnitTest.class, 7L),
                entry(ReportHeapProfileUnitTest.class, 1L),
                entry(NativeModuleResultsUnitTest.class, 4L),
                entry(ComponentPublicationRefusalUnitTest.class, 5L),
                entry(BrowserFlowBudgetUnitTest.class, 7L),
                entry(BrowserEvidenceShapeUnitTest.class, 16L));
        var request = LauncherDiscoveryRequestBuilder.request()
                .selectors(unitPopulation.keySet().stream().map(Class::getName).sorted()
                        .map(DiscoverySelectors::selectClass).toList())
                .filters(EngineFilter.includeEngines("junit-jupiter"), TagFilter.includeTags("unit"))
                .configurationParameter("junit.jupiter.extensions.autodetection.enabled", "false")
                .configurationParameter("junit.jupiter.execution.parallel.enabled", "false")
                .build();
        var config = LauncherConfig.builder().enableTestExecutionListenerAutoRegistration(false).build();
        var listener = new SummaryGeneratingListener();
        TestPlan plan;
        try (var session = LauncherFactory.openSession(config)) {
            var launcher = session.getLauncher();
            plan = launcher.discover(request);
            launcher.execute(plan, listener);
        }
        var summary = listener.getSummary();
        var tests = plan.getRoots().stream().flatMap(root -> plan.getDescendants(root).stream())
                .filter(TestIdentifier::isTest).toList();
        var counts = tests.stream().collect(groupingBy(
                test -> ((MethodSource) test.getSource().orElseThrow()).getClassName(), counting()));
        var identities = tests.stream().map(TestIdentifier::getUniqueId).sorted().toList();
        var outcomes = "found=%d passed=%d failed=%d skipped=%d aborted=%d".formatted(
                summary.getTestsFoundCount(), summary.getTestsSucceededCount(), summary.getTestsFailedCount(),
                summary.getTestsSkippedCount(), summary.getTestsAbortedCount());
        inputs.add("Report unit gate", outcomes + "\n" + String.join("\n", identities));

        if (!summary.getFailures().isEmpty()) {
            var failure = new IllegalStateException("Report unit qualification failed");
            for (var result : summary.getFailures()) failure.addSuppressed(result.getException());
            throw failure;
        }
        var expectedCounts = unitPopulation.entrySet().stream().collect(
                toMap(row -> row.getKey().getName(), Map.Entry::getValue));
        var discrepancies = Stream.concat(expectedCounts.keySet().stream(), counts.keySet().stream()).distinct().sorted()
                .filter(owner -> !expectedCounts.getOrDefault(owner, 0L).equals(counts.getOrDefault(owner, 0L)))
                .map(owner -> "%s: expected %d, discovered %d".formatted(owner,
                        expectedCounts.getOrDefault(owner, 0L), counts.getOrDefault(owner, 0L)))
                .toList();
        assertEquals(List.of(), discrepancies, "Discover every report unit case under its declared owner");

        long discovered = identities.size();
        assertEquals(discovered, summary.getTestsFoundCount(), "Execute the discovered report unit population");
        assertEquals(discovered, summary.getTestsSucceededCount(), "Every report unit case must succeed");
        assertEquals(0L, summary.getContainersSkippedCount() + summary.getContainersAbortedCount(),
                "The report unit containers must complete");
    }
}
