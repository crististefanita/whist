package atf.tests.governance.source;

import atf.testkit.assertions.AuditedAssertions;

import atf.testkit.AtfComponentTest;
import atf.tests.governance.support.GovernanceProject;
import org.junit.jupiter.api.Test;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

@AtfComponentTest
class ModuleBoundaryGovernanceTest {
    @Test void theReactorAndBinaryBoundaryMatchTheDeclaredAndroidPerimeter() throws Exception {
        Path root = GovernanceProject.locateProjectRoot();
        var modules = atf.governance.maven.MavenProject.read(root.resolve("pom.xml")).modules();
        var expected = new ArrayList<String>();
        GovernanceProject.policy(root).required("mavenModules").forEach(value -> expected.add(value.asText()));
        AuditedAssertions.assertEquals(expected, modules, "The source reactor must match the reviewed governance perimeter");
        for (String module : modules) AuditedAssertions.assertTrue(Files.isRegularFile(root.resolve(module).resolve("pom.xml")));
        for (String binary : List.of("atf-core", "atf-reporting", "atf-console", "atf-mock", "atf-reporting-tests", "atf-governance-kit"))
            AuditedAssertions.assertFalse(Files.exists(root.resolve(binary)), () -> "Binary consumers must not retain producer source/harness: " + binary);
    }
}
