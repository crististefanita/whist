package atf.tests.reporting.autonomy;

import atf.testkit.AtfUnitTest;
import java.io.IOException;
import org.jsoup.Jsoup;
import org.junit.jupiter.api.Test;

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

    private static void assertRefusal(String html, String diagnostic) {
        var document = Jsoup.parseBodyFragment(html);
        var refusal = assertThrows(IOException.class, () -> StandaloneReportContract.verifyReferences(document));
        assertEquals(diagnostic, refusal.getMessage());
    }
}
