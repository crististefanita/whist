package atf.tests.reporting;

import atf.android.evidence.component.ComponentInputs;
import atf.testkit.AtfComponentTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.junit.platform.launcher.EngineFilter;
import org.junit.platform.launcher.TagFilter;
import org.junit.platform.launcher.TestIdentifier;
import org.junit.platform.launcher.TestPlan;
import org.junit.platform.launcher.core.LauncherConfig;
import org.junit.platform.launcher.core.LauncherDiscoveryRequestBuilder;
import org.junit.platform.launcher.core.LauncherFactory;
import org.junit.platform.launcher.listeners.SummaryGeneratingListener;

import static atf.testkit.assertions.AuditedAssertions.assertEquals;
import static org.junit.platform.engine.discovery.DiscoverySelectors.selectClass;

/** Reporting qualification requires independent Jupiter results for the pure report-body cases. */
@AtfComponentTest
class GameEvidenceBodiesContractTest {
    @RegisterExtension static final GameReportAudit AUDIT = new GameReportAudit();

    @Test void reportBodyUnitsPass(ComponentInputs inputs) {
        var request = LauncherDiscoveryRequestBuilder.request().selectors(selectClass(GameEvidenceBodiesUnitTest.class))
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
        var identities = plan.getRoots().stream().flatMap(root -> plan.getDescendants(root).stream())
                .filter(TestIdentifier::isTest).map(TestIdentifier::getUniqueId).sorted().toList();
        var outcomes = "found=%d passed=%d failed=%d skipped=%d aborted=%d".formatted(
                summary.getTestsFoundCount(), summary.getTestsSucceededCount(), summary.getTestsFailedCount(),
                summary.getTestsSkippedCount(), summary.getTestsAbortedCount());
        inputs.add("Report body unit gate", outcomes + "\n" + String.join("\n", identities));

        if (!summary.getFailures().isEmpty()) {
            var failure = new IllegalStateException("Report body unit qualification failed");
            for (var result : summary.getFailures()) failure.addSuppressed(result.getException());
            throw failure;
        }
        assertEquals(8, identities.size(), "Discover every report-body unit case");
        assertEquals(8L, summary.getTestsFoundCount(), "Execute the discovered report-body unit population");
        assertEquals(8L, summary.getTestsSucceededCount(), "Every report-body unit case must succeed");
        assertEquals(0L, summary.getContainersSkippedCount() + summary.getContainersAbortedCount(),
                "The report-body unit container must complete");
    }
}
