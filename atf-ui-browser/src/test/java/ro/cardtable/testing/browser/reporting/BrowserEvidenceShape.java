package ro.cardtable.testing.browser.reporting;

import atf.reporting.contract.AtfAssertion;
import atf.reporting.contract.AtfGherkinKeyword;
import atf.reporting.contract.AtfReportStatus;
import atf.reporting.model.ReportScreenshot;
import atf.reporting.ui.model.AtfUiEvidenceSource;
import com.fasterxml.jackson.databind.JsonNode;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Set;

/** Admits recorded owners, capture files and step evidence before rendering. */
final class BrowserEvidenceShape {
    record CheckedStep(List<AtfAssertion> assertions, AtfReportStatus outcome) { }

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

    static List<ReportScreenshot> captures(JsonNode test, Path directory) throws IOException {
        var captures = new ArrayList<ReportScreenshot>();
        for (var image : images(test)) {
            Path png = directory.resolve(image.required("file").asText()).toRealPath();
            if (!png.getParent().equals(directory)) throw new IllegalArgumentException("Image escaped evidence root");
            String payload = Base64.getEncoder().encodeToString(Files.readAllBytes(png));
            if (!ReportScreenshot.hasPngSignature(payload)) throw new IllegalArgumentException("Invalid PNG: " + png.getFileName());
            captures.add(new ReportScreenshot(image.required("title").asText(), payload));
        }
        return List.copyOf(captures);
    }

    static JsonNode steps(JsonNode test) {
        var steps = test.path("steps");
        if (test.has("steps") && (!steps.isArray() || steps.isEmpty()))
            throw new IllegalArgumentException("Recorded steps must be a nonempty array");
        return steps;
    }

    static CheckedStep checkStep(JsonNode step, Set<String> ids, boolean passingCase) {
        if (!ids.add(text(step, "id"))) throw new IllegalArgumentException("Duplicate step ID");
        text(step, "name");
        text(step, "action");
        text(step, "url");
        AtfGherkinKeyword.valueOf(text(step, "keyword"));
        AtfUiEvidenceSource.valueOf(text(step, "source"));
        var duration = step.required("durationMillis");
        if (!duration.isIntegralNumber() || !duration.canConvertToLong() || duration.longValue() < 0)
            throw new IllegalArgumentException("Observed step duration is required");
        step.required("before").requireNonNull();
        step.required("after").requireNonNull();
        var rows = step.required("assertions");
        if (!rows.isArray() || rows.isEmpty())
            throw new IllegalArgumentException("Each step requires captured assertions");

        var assertions = new ArrayList<AtfAssertion>();
        for (var row : rows) {
            if (!row.required("passed").isBoolean()) throw new IllegalArgumentException("Assertion verdict must be Boolean");
            assertions.add(new AtfAssertion(text(row, "name"), display(row.required("expected").requireNonNull()),
                    display(row.required("observed").requireNonNull()), row.get("passed").booleanValue()));
        }
        var outcome = assertions.stream().allMatch(AtfAssertion::passed) ? AtfReportStatus.PASS : AtfReportStatus.FAIL;
        if (!outcome.name().equals(text(step, "status"))) throw new IllegalArgumentException("Step outcome contradicts assertions");
        if (passingCase && outcome != AtfReportStatus.PASS)
            throw new IllegalArgumentException("Passing case contains a failed step");
        return new CheckedStep(List.copyOf(assertions), outcome);
    }

    static String text(JsonNode input, String field) {
        var value = input.required(field);
        if (!value.isTextual() || value.asText().isBlank()) throw new IllegalArgumentException("Nonempty text required: " + field);
        return value.asText();
    }

    static String display(JsonNode value) {
        return value.isTextual() ? value.asText() : value.toPrettyString();
    }
}
