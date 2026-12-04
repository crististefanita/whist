package atf.tests.governance.source.quality;

import atf.android.evidence.component.ComponentInputs;
import atf.testkit.AtfComponentTest;
import atf.testkit.assertions.AuditedAssertions;
import atf.tests.governance.support.GovernanceProject;
import atf.tests.jvm.JvmSourceInventory;
import atf.tests.quality.cli.QualityAuditCli;
import atf.tests.reporting.GameReportAudit;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.lang.ArchRule;
import java.net.URI;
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
        Path buildRoot = compiledReactor(QualityAuditCli.class);
        var modules = policy.required("mavenModules");
        AuditedAssertions.assertFalse(modules.isEmpty(), "The Maven architecture check requires production owners");
        for (var module : modules) {
            String owner = module.asText();
            Path bytecode = JvmSourceInventory.safeDirectory(buildRoot, owner + "/target/classes");
            var classes = new ClassFileImporter().importPath(bytecode);
            AuditedAssertions.assertFalse(classes.isEmpty(), "An empty bytecode import cannot prove " + owner);
            var forbidden = new ArrayList<String>();
            policy.required("productionForbiddenNamespaces").required(owner).forEach(value -> forbidden.add(value.asText() + ".."));
            inputs.add("Compiled owner " + owner, "Production classes=" + classes.size() + "; forbidden namespaces=" + forbidden
                    + "; compiler output outside policy snapshot=" + !bytecode.startsWith(root));
            var evaluation = boundary(owner, forbidden).evaluate(classes);
            inputs.add("Dependency evaluation " + owner, evaluation.getFailureReport().toString());
            AuditedAssertions.assertFalse(evaluation.hasViolation(),
                    "Production bytecode respects the same owners as source governance: " + owner + ": " + evaluation.getFailureReport());
        }
    }

    private static Path compiledReactor(Class<?> anchor) throws Exception {
        // The JVM can load admitted compiler outputs from a different workspace than the policy snapshot.
        var source = anchor.getProtectionDomain().getCodeSource();
        AuditedAssertions.assertNotNull(source, "The production anchor has a class-loading location");
        URI location = source.getLocation().toURI();
        AuditedAssertions.assertEquals("file", location.getScheme(), "The Maven compiler output is local");
        Path output = Path.of(location).toRealPath();
        Path expected = Path.of("atf-tests", "target", "classes");
        Path classFile = output.resolve(anchor.getName().replace('.', '/') + ".class");
        AuditedAssertions.assertTrue(output.endsWith(expected) && Files.isRegularFile(classFile),
                "The anchor must load from the compiled production directory " + expected);
        return output.getParent().getParent().getParent();
    }

    @Test
    void aConcreteTestDependencyLeakIsRejectedAndTheNeutralContractRepairsIt(ComponentInputs inputs) {
        AuditedAssertions.assertThrows(AssertionError.class, () -> compiledReactor(TestDependencyLeak.class),
                "A class loaded from the test output cannot stand in for production bytecode");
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
                .because("BYTECODE-BOUNDARY " + owner + ": keep runtime dependencies in their owners; see docs/governance/source/ATF_StaticAnalysis.md");
    }

    private interface TestDependencyLeak {
        org.junit.jupiter.api.Test dependency();
    }

    private interface NeutralContract {
        String observation();
    }
}
