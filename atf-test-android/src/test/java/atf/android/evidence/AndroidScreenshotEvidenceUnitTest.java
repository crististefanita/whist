package atf.android.evidence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import atf.reporting.model.ReportScreenshot;
import atf.testkit.AtfUnitTest;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

@AtfUnitTest
class AndroidScreenshotEvidenceUnitTest {
    @Test
    void mapsPngBytesAndFileNameToTheSharedInlineScreenshotContract(@TempDir Path directory)
            throws Exception {
        byte[] png;
        try (var bytes = new ByteArrayOutputStream()) {
            ImageIO.write(new BufferedImage(2, 2, BufferedImage.TYPE_INT_ARGB), "png", bytes);
            png = bytes.toByteArray();
        }
        Path capture = Files.write(directory.resolve("main-menu.png"), png);
        ReportScreenshot screenshot = AndroidScreenshotEvidence.from("main-menu.png", png);
        ReportScreenshot fromFile = AndroidScreenshotEvidence.from(capture);

        assertEquals("main-menu.png", screenshot.title());
        assertEquals(Base64.getEncoder().encodeToString(png), screenshot.base64Png());
        assertTrue(ReportScreenshot.hasPngSignature(screenshot.base64Png()));
        assertEquals(screenshot.title(), fromFile.title());
        assertEquals(screenshot.base64Png(), fromFile.base64Png());
    }

    @Test
    void rejectsPayloadsThatAreNotPng() {
        assertThrows(IllegalArgumentException.class,
                () -> AndroidScreenshotEvidence.from("broken.png", new byte[] {1, 2, 3}));
    }
}
