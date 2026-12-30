package ro.cardtable.testing.browser.reporting;

import com.fasterxml.jackson.databind.JsonNode;

/** Validates the recorded case owner and capture inventory before any image is read. */
final class BrowserEvidenceShape {
    private BrowserEvidenceShape() { }

    static String suite(String layer) {
        return switch (layer) {
            case "component" -> "Browser components";
            case "ui" -> "Browser UI";
            case "android-component" -> "Android components";
            case "android-comparison" -> "Android and Web comparison";
            default -> throw new IllegalArgumentException("Unknown evidence layer: " + layer);
        };
    }

    static JsonNode images(JsonNode test) {
        var images = test.path("images");
        if (test.has("images") && !images.isArray())
            throw new IllegalArgumentException("Captured images must be an array");
        return images;
    }
}
