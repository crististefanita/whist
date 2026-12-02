package atf.tests.governance.source.spacing;

import atf.android.evidence.component.ComponentInputs;
import atf.testkit.AtfComponentTest;
import atf.testkit.assertions.AuditedAssertions;
import atf.tests.jvm.JvmArchitecture;
import atf.tests.jvm.cli.JvmInventoryCli;
import atf.tests.reporting.GameReportAudit;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;

@AtfComponentTest
@ExtendWith(GameReportAudit.class)
class JavaMethodSpacingComponentTest {
    private static final String JAVA = "module/src/main/java/example/Card.java";
    private static final String GRADLE = "android/src/test/java/example/CardTest.java";

    @Test
    void rejectsUnseparatedMavenAndGradleMethodsWithTheSameCliDiagnostics(@TempDir Path root, ComponentInputs inputs)
            throws Exception {
        checkout(root);
        String invalid = "package example;\nclass Card {\n void first() {}\n void next() {}\n}\n";
        write(root, JAVA, invalid);
        write(root, GRADLE, invalid.replace("class Card", "class CardTest"));
        inputs.add("Declared Maven/Gradle source and injected missing separators", invalid);
        var expected = List.of(GRADLE + ":4: GOV-METHOD-SPACING: insert a blank line before next and its comments or annotations",
                JAVA + ":4: GOV-METHOD-SPACING: insert a blank line before next and its comments or annotations");
        AuditedAssertions.assertEquals(expected, JvmArchitecture.inspect(root).diagnostics(),
                "Both owned source sets reject the missing blank line at the exact source line");
        var output = new ByteArrayOutputStream();
        var error = new ByteArrayOutputStream();
        try (var out = new PrintStream(output, true, StandardCharsets.UTF_8);
             var errors = new PrintStream(error, true, StandardCharsets.UTF_8)) {
            AuditedAssertions.assertEquals(2, JvmInventoryCli.run(new String[]{"--root", root.toString()}, out, errors),
                    "CLI returns BLOCKED rather than hiding a source-quality deviation");
        }
        var report = new ObjectMapper().readTree(output.toByteArray());
        AuditedAssertions.assertEquals(new ObjectMapper().valueToTree(expected), report.get("diagnostics"),
                "CLI and suite retain the same relative paths, lines and rule diagnostics");
        AuditedAssertions.assertEquals("", error.toString(StandardCharsets.UTF_8), "Rule deviations use the structured result");
    }

    @Test
    void acceptsRepairedDeclarationsWithoutInspectingGeneratedOutput(@TempDir Path root, ComponentInputs inputs)
            throws Exception {
        checkout(root);
        String valid = "package example;\nclass Card {\n void first() {}\n\n /** next owner */\n @Deprecated\n void next() {}\n}\n";
        write(root, JAVA, valid);
        write(root, GRADLE, valid.replace("class Card", "class CardTest"));
        write(root, "module/target/generated/Invalid.java", "class Invalid { void broken( }");
        inputs.add("Repaired source and generated-output boundary", valid);
        var report = JvmArchitecture.inspect(root);
        AuditedAssertions.assertEquals(2, report.files(), "Only the two declared Maven/Gradle sources belong to the check");
        AuditedAssertions.assertEquals(List.of(), report.diagnostics(), "A real blank line preserves Javadoc and annotations");
    }

    @Test
    void malformedOwnedSourceFailsClosed(@TempDir Path root, ComponentInputs inputs) throws Exception {
        checkout(root);
        String invalid = "package example; class Card { void broken( }";
        write(root, JAVA, invalid);
        inputs.add("Malformed governed source", invalid);
        var failure = AuditedAssertions.assertThrows(IllegalArgumentException.class, () -> JvmArchitecture.inspect(root));
        AuditedAssertions.assertTrue(failure.getMessage().contains("GOV-JAVA-SYNTAX"),
                "A parse failure cannot be reported as a successful empty inventory");
    }

    private static void checkout(Path root) throws IOException {
        write(root, "pom.xml", "<project><modules><module>module</module></modules></project>");
        write(root, "module/pom.xml", "<project/>");
        write(root, GRADLE, "package example; class CardTest {}\n");
        write(root, "config/atf-governance-policy.json", """
                {"mavenModules":["module"],"packageLimit":8,
                 "additionalSourceRoots":[{"module":"android","path":"android/src/test/java","test":true}],
                 "productionForbiddenNamespaces":{"module":[]},"productionBoundaryAdapters":{},"reviewedPackages":{}}
                """);
    }

    private static void write(Path root, String relative, String content) throws IOException {
        Path file = root.resolve(relative);
        Files.createDirectories(file.getParent());
        Files.writeString(file, content);
    }
}
