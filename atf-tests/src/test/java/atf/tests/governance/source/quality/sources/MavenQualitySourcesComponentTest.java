package atf.tests.governance.source.quality.sources;

import atf.android.evidence.component.ComponentInputs;
import atf.testkit.AtfComponentTest;
import atf.testkit.assertions.AuditedAssertions;
import atf.tests.quality.MavenQualitySources;
import atf.tests.reporting.GameReportAudit;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;

@AtfComponentTest
@ExtendWith(GameReportAudit.class)
class MavenQualitySourcesComponentTest {
    @Test
    void declaredSharedSourcesRetainTheirMavenAnalysisRole(@TempDir Path root, ComponentInputs inputs) throws Exception {
        fixture(root, "${project.basedir}/../engine/src/main/java");
        inputs.add("Source declarations", "Maven main/test roots plus an explicitly declared engine root compiled as test input by build-helper");
        var actual = MavenQualitySources.inspect(root, "adapter");
        AuditedAssertions.assertEquals(3, actual.size(), "The bridge does not disappear behind the default Maven roots");
        var bridge = actual.stream().filter(value -> value.declaration().equals("DECLARED_BUILD_HELPER_BRIDGE")).findFirst().orElseThrow();
        AuditedAssertions.assertEquals(root.resolve("engine/src/main/java"), bridge.path(), "The original engine source path is preserved");
        AuditedAssertions.assertEquals("test", bridge.sourceSet(), "The native Maven compilation role remains explicit");
    }

    @Test
    void unknownEscapingAndDynamicSourceBridgesCannotHideInputs(@TempDir Path root, ComponentInputs inputs) throws Exception {
        inputs.add("Negative controls", "Undeclared sibling, escaping root, unresolved property and unknown module");
        for (String invalid : List.of("${project.basedir}/../../outside", "${unknown}/engine", "${project.basedir}/../unowned")) {
            fixture(root, invalid);
            AuditedAssertions.assertThrows(IOException.class, () -> MavenQualitySources.inspect(root, "adapter"));
        }
        fixture(root, "${project.basedir}/../engine/src/main/java");
        AuditedAssertions.assertThrows(IOException.class, () -> MavenQualitySources.inspect(root, "unknown"));
        AuditedAssertions.assertEquals(3, MavenQualitySources.inspect(root, "adapter").size(), "The repaired declaration remains admissible");
    }

    private static void fixture(Path root, String bridge) throws IOException {
        for (String directory : List.of("adapter/src/main/java", "adapter/src/test/java", "engine/src/main/java", "config")) {
            Files.createDirectories(root.resolve(directory));
        }
        Files.writeString(root.resolve("pom.xml"), "<project><modules><module>adapter</module></modules></project>");
        Files.writeString(root.resolve("config/atf-governance-policy.json"), """
                {"mavenModules":["adapter"],"additionalSourceRoots":[
                  {"module":"engine","path":"engine/src/main/java","test":false}]}
                """);
        Files.writeString(root.resolve("adapter/pom.xml"), """
                <project><build><plugins><plugin><groupId>org.codehaus.mojo</groupId>
                <artifactId>build-helper-maven-plugin</artifactId><executions><execution>
                <phase>generate-test-sources</phase><goals><goal>add-test-source</goal></goals>
                <configuration><sources><source>%s</source></sources></configuration>
                </execution></executions></plugin></plugins></build></project>
                """.formatted(bridge));
    }
}
