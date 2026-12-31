package atf.tests.reporting.autonomy;

import atf.testkit.AtfUnitTest;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import org.jsoup.Jsoup;
import org.junit.jupiter.api.Test;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@AtfUnitTest
public class StandaloneReportReferencesUnitTest {
    @Test void detachedXmlLinkCannotSubstituteForInlineEvidence() {
        assertRefusal("<a href='details.xml'>Original input</a>", "REPORT_EXTERNAL_EVIDENCE_LINK: details.xml");
    }

    @Test void resourceTagsCannotLoadExternalImagesScriptsOrStylesheets() {
        assertRefusal("<img src='https://example.invalid/frame.png'>",
                "REPORT_EXTERNAL_RESOURCE: https://example.invalid/frame.png");
        assertRefusal("<script src='script.js'></script>", "REPORT_EXTERNAL_RESOURCE: script.js");
        assertRefusal("<link rel='stylesheet' href='remote.css'>", "REPORT_EXTERNAL_RESOURCE: remote.css");
    }

    @Test void inlineStylesCannotLoadAnExternalResource() {
        assertRefusal("<style>.value{background:url(https://example.invalid/image)}</style>",
                "REPORT_EXTERNAL_STYLE_RESOURCE: https://example.invalid/image");
    }

    @Test void screenshotReferenceNeedsABoundInlineCapture() {
        assertRefusal("<a data-atf-screenshot-ref='lost' href='#lost'>Original frame</a>",
                "REPORT_MISSING_INLINE_CAPTURE: lost");
    }

    @Test void frameContentCannotIntroduceAnIndirectResource() {
        assertRefusal("<iframe srcdoc='remote content'></iframe>", "REPORT_INDIRECT_RESOURCE");
    }

    @Test void untrustedSealIsRejectedBeforeLookingForDetachedBytes() {
        Path directory = Path.of(".");
        for (String seal : Arrays.asList(null, "", "a".repeat(63), "g".repeat(64), "A".repeat(64))) {
            var refusal = assertThrows(IOException.class, () -> StandaloneReportContract.verify(directory, seal));
            assertEquals("REPORT_ORIGINAL_SEAL_REQUIRED", refusal.getMessage());
        }
    }

    @Test void sealedBytesRejectChangedValuesOwnersAndFreshExternalLinks() throws IOException {
        String original = "<p>Original comparison: actual 42</p>";
        String originalSeal = "23095f38db2011679a2aa84874a610bcbb4aec72bddafade89130eb1c4e8cfe9";
        assertEquals("Original comparison: actual 42",
                StandaloneReportContract.readSealedDocument(original.getBytes(UTF_8), originalSeal).text());

        for (String changed : List.of(original.replace("actual 42", "actual 41"),
                original.replace("Original comparison", "Another invocation's comparison"))) {
            var refusal = assertThrows(IOException.class,
                    () -> StandaloneReportContract.readSealedDocument(changed.getBytes(UTF_8), originalSeal));
            assertEquals("REPORT_BYTES_CHANGED", refusal.getMessage());
        }

        String linked = original + "<a href=\"details.xml\">Original input</a>";
        String freshSeal = "1a63ce35d435c8afa6759e50cd0d9d88766f3390049c7114787bd33d24d36f82";
        var refusal = assertThrows(IOException.class,
                () -> StandaloneReportContract.readSealedDocument(linked.getBytes(UTF_8), freshSeal));
        assertEquals("REPORT_EXTERNAL_EVIDENCE_LINK: details.xml", refusal.getMessage());
    }

    private static void assertRefusal(String html, String diagnostic) {
        var document = Jsoup.parseBodyFragment(html);
        var refusal = assertThrows(IOException.class, () -> StandaloneReportContract.verifyReferences(document));
        assertEquals(diagnostic, refusal.getMessage());
    }
}
