package atf.tests.governance.source.quality;

import atf.android.evidence.component.ComponentInputs;
import atf.testkit.AtfComponentTest;
import atf.testkit.assertions.AuditedAssertions;
import atf.tests.governance.support.GovernanceProject;
import atf.tests.reporting.GameReportAudit;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.lang.ArchRule;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

@AtfComponentTest
@ExtendWith(GameReportAudit.class)
class ArchitectureBytecodeGovernanceTest {
    @Test
    void compiledMavenOwnersRespectTheirProductionBoundaries(ComponentInputs inputs) throws Exception {
        var root = GovernanceProject.locateProjectRoot();
        var policy = GovernanceProject.policy(root);
        for (var module : policy.required("mavenModules")) {
            String owner = module.asText();
            Path bytecode = root.resolve(owner + "/target/classes");
            AuditedAssertions.assertTrue(Files.isDirectory(bytecode), "Compile the owned Maven production output before checking " + owner);
            var classes = new ClassFileImporter().importPath(bytecode);
            AuditedAssertions.assertFalse(classes.isEmpty(), "An empty bytecode import cannot prove " + owner);
            var forbidden = new ArrayList<String>();
            policy.required("productionForbiddenNamespaces").required(owner).forEach(value -> forbidden.add(value.asText() + ".."));
            inputs.add("Compiled owner " + owner, "Production classes=" + classes.size() + "; forbidden namespaces=" + forbidden);
            var evaluation = boundary(owner, forbidden).evaluate(classes);
            inputs.add("Dependency evaluation " + owner, evaluation.getFailureReport().toString());
            AuditedAssertions.assertFalse(evaluation.hasViolation(),
                    "Production bytecode respects the same owners as source governance: " + owner + ": " + evaluation.getFailureReport());
        }
    }

    @Test
    void aConcreteTestDependencyLeakIsRejectedAndTheNeutralContractRepairsIt(ComponentInputs inputs) {
        var rule = boundary("fixture", List.of("org.junit.."));
        inputs.add("Injected bytecode defect", "A test-only interface refers to org.junit.jupiter.api.Test; the repaired contract returns String");
        var failure = AuditedAssertions.assertThrows(AssertionError.class,
                () -> rule.check(new ClassFileImporter().importClasses(TestDependencyLeak.class)));
        AuditedAssertions.assertTrue(failure.getMessage().contains("TestDependencyLeak"), "The diagnostic identifies the actual compiled leak");
        AuditedAssertions.assertFalse(rule.evaluate(new ClassFileImporter().importClasses(NeutralContract.class)).hasViolation(),
                "A neutral compiled contract passes the same rule");
    }

    private static ArchRule boundary(String owner, List<String> forbidden) {
        return noClasses().should().dependOnClassesThat().resideInAnyPackage(forbidden.toArray(String[]::new))
                .because("BYTECODE-BOUNDARY " + owner + ": keep runtime dependencies in their owners; see docs/governance/ATF_StaticAnalysis.md");
    }

    private interface TestDependencyLeak {
        org.junit.jupiter.api.Test dependency();
    }

    private interface NeutralContract {
        String observation();
    }
}
