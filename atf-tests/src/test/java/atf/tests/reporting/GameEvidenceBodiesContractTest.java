package atf.tests.reporting;

import atf.android.evidence.component.ComponentInputs;
import atf.testkit.AtfComponentTest;
import atf.tests.learning.EvidenceSelectionPolicyUnitTest;
import atf.tests.learning.InlineComparisonValuesUnitTest;
import atf.tests.learning.LearningReceiptAdmissionUnitTest;
import atf.tests.reporting.acceptance.heap.ReportHeapProfileUnitTest;
import atf.tests.reporting.text.ReportTextValueMatcherTest;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.junit.platform.engine.support.descriptor.MethodSource;
import org.junit.platform.launcher.EngineFilter;
import org.junit.platform.launcher.TagFilter;
import org.junit.platform.launcher.TestIdentifier;
import org.junit.platform.launcher.TestPlan;
import org.junit.platform.launcher.core.LauncherConfig;
import org.junit.platform.launcher.core.LauncherDiscoveryRequestBuilder;
import org.junit.platform.launcher.core.LauncherFactory;
import org.junit.platform.launcher.listeners.SummaryGeneratingListener;

import static atf.testkit.assertions.AuditedAssertions.assertEquals;
import static java.util.stream.Collectors.counting;
import static java.util.stream.Collectors.groupingBy;
import static org.junit.platform.engine.discovery.DiscoverySelectors.selectClass;

/** Reporting qualification requires independent Jupiter results for pure report values, presentation and selection. */
@AtfComponentTest
class GameEvidenceBodiesContractTest {
    @RegisterExtension static final GameReportAudit AUDIT = new GameReportAudit();

    @Test void reportBodyUnitsPass(ComponentInputs inputs) {
        var bodyUnits = GameEvidenceBodiesUnitTest.class;
        var matcherUnits = ReportTextValueMatcherTest.class;
        var textAuditUnits = GameReportTextAuditContractTest.class;
        var selectionUnits = EvidenceSelectionPolicyUnitTest.class;
        var presentationUnits = GameReportPresentationUnitTest.class;
        var interningUnits = InlineComparisonValuesUnitTest.class;
        var receiptUnits = LearningReceiptAdmissionUnitTest.class;
        var heapProfileUnits = ReportHeapProfileUnitTest.class;
        var request = LauncherDiscoveryRequestBuilder.request()
                .selectors(selectClass(bodyUnits), selectClass(matcherUnits), selectClass(textAuditUnits),
                        selectClass(selectionUnits), selectClass(presentationUnits), selectClass(interningUnits),
                        selectClass(receiptUnits), selectClass(heapProfileUnits))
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
        assertEquals(Map.of(bodyUnits.getName(), 8L, matcherUnits.getName(), 3L, textAuditUnits.getName(), 3L,
                selectionUnits.getName(), 4L, presentationUnits.getName(), 2L, interningUnits.getName(), 1L,
                receiptUnits.getName(), 2L, heapProfileUnits.getName(), 1L),
                counts, "Discover every report unit case");
        long discovered = identities.size();
        assertEquals(discovered, summary.getTestsFoundCount(), "Execute the discovered report unit population");
        assertEquals(discovered, summary.getTestsSucceededCount(), "Every report unit case must succeed");
        assertEquals(0L, summary.getContainersSkippedCount() + summary.getContainersAbortedCount(),
                "The report unit containers must complete");
    }
}
