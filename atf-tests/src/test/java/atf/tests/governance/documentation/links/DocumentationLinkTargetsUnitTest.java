package atf.tests.governance.documentation.links;

import atf.testkit.AtfUnitTest;
import atf.governance.documentation.links.DocumentationLinkTargets;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

@AtfUnitTest
class DocumentationLinkTargetsUnitTest {
    private static final Path ROOT = Path.of("link-workspace").toAbsolutePath();
    private static final Path SOURCE = ROOT.resolve("docs/README.md");

    @ParameterizedTest
    @CsvSource(value = {"Guide%20name.md#scope|docs/Guide name.md|scope", "<Guide.md>|docs/Guide.md|''",
            "Guide+name.md|docs/Guide+name.md|''", "#section|docs/README.md|section", "../README.md|README.md|''",
            "Guide.md#p%C4%83r%C8%9Bi|docs/Guide.md|părți"}, delimiter = '|')
    void localDestinationsRetainUriAndCheckoutSemantics(String link, String file, String anchor) {
        var target = DocumentationLinkTargets.resolve(ROOT, SOURCE, link).orElseThrow();
        assertEquals(ROOT.resolve(file), target.file());
        assertEquals(anchor, target.anchor());
    }

    @ParameterizedTest
    @ValueSource(strings = {"https://example.com/Guide.md", "http://example.com/Guide.md", "mailto:owner@example.com",
            "${EvidenceRoot}/report.html", "<configured-report-path>"})
    void externalAndConfiguredReferencesAreNotLocalOwnership(String link) {
        assertTrue(DocumentationLinkTargets.resolve(ROOT, SOURCE, link).isEmpty());
    }

    @ParameterizedTest
    @ValueSource(strings = {"../../outside.md", "%2e%2e/%2e%2e/outside.md", "C:/outside.md", "/outside.md",
            "file:///outside.md", "\\\\server\\outside.md"})
    void machinePathsAndCheckoutEscapesRemainNonPortable(String link) {
        assertThrows(DocumentationLinkTargets.NonPortable.class, () -> DocumentationLinkTargets.resolve(ROOT, SOURCE, link));
    }

    @Test void malformedPercentEscapesRemainInvalid() {
        assertThrows(IllegalArgumentException.class, () -> DocumentationLinkTargets.resolve(ROOT, SOURCE, "Guide%XX.md"));
    }
}
