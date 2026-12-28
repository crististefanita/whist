package atf.tests.reporting.acceptance;

import atf.testkit.assertions.AuditedAssertions;

import atf.reporting.contract.AtfReportStatus;
import atf.testkit.AtfComponentTest;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.xml.sax.SAXParseException;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@AtfComponentTest
class NativeModuleResultsComponentTest {
    @Test
    void aggregationKeepsFailuresErrorsSkipsDurationsAndSourceFiles(@TempDir Path root)
            throws Exception {
        List<String> modules = List.of("fixture-module");
        Path module = Files.createDirectories(root.resolve(modules.getFirst()));
        var missing = AuditedAssertions.assertThrows(
                AssertionError.class, () -> NativeModuleResults.readAll(root, modules));
        AuditedAssertions.assertTrue(missing.getMessage().contains("No Surefire XML results found for fixture-module"));

        Files.writeString(
                module.resolve("TEST-first.xml"),
                "<testsuite tests=\"2\" failures=\"1\" errors=\"0\" skipped=\"1\" time=\"0.500\"/>");
        Files.writeString(
                module.resolve("TEST-second.xml"),
                "<testsuite tests=\"3\" failures=\"0\" errors=\"1\" skipped=\"0\" time=\"1.250\"/>");
        Files.writeString(module.resolve("console.txt"), "retained native diagnostic");
        var summary = NativeModuleResults.readAll(root, modules).getFirst();
        AuditedAssertions.assertEquals(5, summary.tests());
        AuditedAssertions.assertEquals(AtfReportStatus.FAIL, summary.status());
        AuditedAssertions.assertEquals(Set.of("TEST-first.xml", "TEST-second.xml"), names(summary.xmlFiles()));
        AuditedAssertions.assertEquals(
                Set.of("TEST-first.xml", "TEST-second.xml", "console.txt"), names(summary.resultFiles()));

        Files.writeString(
                module.resolve("TEST-invalid.xml"),
                "<!DOCTYPE testsuite><testsuite tests=\"1\" failures=\"0\" errors=\"0\" skipped=\"0\" time=\"0\"/>");
        var refusal = AuditedAssertions.assertThrows(
                SAXParseException.class, () -> NativeModuleResults.readAll(root, modules));
        AuditedAssertions.assertTrue(refusal.getMessage().contains("disallow-doctype-decl"));
    }

    private static Set<String> names(List<Path> files) {
        return files.stream().map(path -> path.getFileName().toString()).collect(Collectors.toSet());
    }

}
