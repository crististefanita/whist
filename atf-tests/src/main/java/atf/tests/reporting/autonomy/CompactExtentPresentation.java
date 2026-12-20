package atf.tests.reporting.autonomy;

import atf.reporting.publication.ReportPublicationCoordinator;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.regex.Pattern;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.parser.Parser;

/** Lossless companion for finalized Whist Extent reports. The original remains the audit artifact. */
public final class CompactExtentPresentation {
    private static final String PROPERTY = "atf.game.report.presentation";
    private static final String OWNED_BODY = "#test-view .test-item details.atf-observation-evidence pre.atf-observation-body";
    private static final String PREFIX = "atf-compact-";
    private static final String TEMPLATE_PREFIX = PREFIX + "body-";
    private static final String START = "<!--atf-compact-start-->";
    private static final String END = "<!--atf-compact-end-->";
    private static final Pattern REFERENCE = Pattern.compile("<span data-atf-compact-ref=\"([1-9][0-9]*)\"></span>");
    private static final String RESOLVER = """
            document.addEventListener('DOMContentLoaded', () => {
                for (const reference of document.querySelectorAll('pre.atf-observation-body > span[data-atf-compact-ref]')) {
                    const template = document.getElementById('atf-compact-body-' + reference.dataset.atfCompactRef);
                    reference.replaceWith(document.createTextNode(template.content.firstElementChild.textContent));
                }
            });
            """;

    private CompactExtentPresentation() { }

    public static boolean requested() {
        return switch (System.getProperty(PROPERTY, "original")) {
            case "original" -> false;
            case "compact" -> true;
            default -> throw new IllegalArgumentException(PROPERTY + " must be original or compact");
        };
    }

    public static Path publish(Path original) throws IOException {
        String source = Files.readString(original);
        Path directory = original.toAbsolutePath().normalize().getParent().resolve("compact").resolve(sha256(source));
        Path target = directory.resolve(original.getFileName());
        String presentation = render(source);
        Files.createDirectories(directory);
        Path pending = Files.createTempFile(directory, ".extent-", ".html");
        try {
            Files.writeString(pending, presentation);
            verify(original, pending);
            ReportPublicationCoordinator.publishAtomic(pending, target);
            return target;
        } finally {
            Files.deleteIfExists(pending);
        }
    }

    public static void verify(Path original, Path presentation) throws IOException {
        String source = Files.readString(presentation);
        int start = source.indexOf(START);
        int end = source.indexOf(END, start + START.length());
        require(start >= 0 && end >= 0 && source.lastIndexOf(START) == start && source.lastIndexOf(END) == end,
                "Invalid compact presentation boundaries");
        var document = trackedDocument(source);
        StandaloneReportContract.verifyReferences(document);
        var resolver = document.select("script#atf-compact-resolver");
        require(resolver.size() == 1 && resolver.first().data().equals(RESOLVER), "Compact body reader changed");
        var bodies = new LinkedHashMap<String, String>();
        var entries = new StringBuilder();
        for (var entry : document.select("#atf-compact-store > template")) {
            require(entry.id().startsWith(TEMPLATE_PREFIX), "Invalid compact body identifier");
            String id = entry.id().substring(TEMPLATE_PREFIX.length());
            require(id.matches("[1-9][0-9]*") && entry.childrenSize() == 1 && entry.child(0).normalName().equals("pre"),
                    "Invalid compact body entry");
            String text = contents(source, entry.child(0)).value();
            require(!text.contains("<") && bodies.putIfAbsent(id, text) == null, "Invalid or duplicate compact body");
            entries.append(template(id, text));
        }
        var references = new LinkedHashMap<String, Integer>();
        var edits = new ArrayList<Span>();
        edits.add(new Span(start, end + END.length(), ""));
        long originalBodyBytes = 0, compactBodyBytes = bodies.values().stream().mapToLong(CompactExtentPresentation::bytes).sum();
        for (var owner : document.select(OWNED_BODY)) {
            var span = contents(source, owner);
            var reference = REFERENCE.matcher(span.value());
            if (!reference.matches()) {
                int size = bytes(span.value());
                originalBodyBytes += size;
                compactBodyBytes += size;
                continue;
            }
            String id = reference.group(1);
            require(bodies.containsKey(id), "Missing compact body target");
            references.merge(id, 1, Integer::sum);
            String text = bodies.get(id);
            originalBodyBytes += bytes(text);
            edits.add(new Span(span.start(), span.end(), text));
        }
        require(references.keySet().equals(bodies.keySet()) && references.values().stream().allMatch(count -> count > 1),
                "Invalid compact body ownership");
        String restored = replace(source, edits);
        require(restored.equals(Files.readString(original)), "Compact report differs from the original audit artifact");
        require(source.substring(start, end + END.length()).equals(presentation(entries, bytes(restored), originalBodyBytes,
                compactBodyBytes, inlinePngBytes(document), bodies.size(), edits.size() - 1)), "Compact presentation metadata changed");
    }

    private static String render(String source) throws IOException {
        var document = trackedDocument(source);
        require(document.select("[id^=" + PREFIX + "], [data-atf-compact-ref]").isEmpty()
                        && !source.contains(START) && !source.contains(END), "Compact report namespace already used");
        var overview = document.getElementById("dashboard-view");
        require(overview != null && overview.endSourceRange().isTracked(), "Extent Overview is required");
        var groups = new LinkedHashMap<String, List<Span>>();
        long bodyBytes = 0;
        for (var owner : document.select(OWNED_BODY)) {
            var body = contents(source, owner);
            bodyBytes += bytes(body.value());
            // Only already-escaped plain text is eligible, even if formatted HTML happens to repeat.
            if (!body.value().contains("<")) groups.computeIfAbsent(body.value(), ignored -> new ArrayList<>()).add(body);
        }
        var entries = new StringBuilder();
        var edits = new ArrayList<Span>();
        long compactBodyBytes = bodyBytes;
        int nextId = 1;
        for (var group : groups.entrySet()) {
            int occurrences = group.getValue().size();
            if (occurrences < 2) continue;
            String body = group.getKey();
            String reference = "<span data-atf-compact-ref=\"" + nextId + "\"></span>";
            int bodySize = bytes(body);
            String template = template(Integer.toString(nextId), body);
            long saved = (occurrences - 1L) * bodySize;
            if (saved <= occurrences * (long) bytes(reference) + bytes(template) - bodySize) continue;
            entries.append(template);
            for (var owned : group.getValue()) edits.add(new Span(owned.start(), owned.end(), reference));
            compactBodyBytes -= saved;
            nextId++;
        }
        int insert = overview.endSourceRange().start().pos();
        edits.add(new Span(insert, insert, presentation(entries, bytes(source), bodyBytes, compactBodyBytes,
                inlinePngBytes(document), nextId - 1, edits.size())));
        return replace(source, edits);
    }

    private static String presentation(CharSequence entries, long originalBytes, long bodyBytes, long compactBodyBytes,
                                       long pngBytes, int sharedBodies, int references) {
        String summary = """
                <details id="atf-compact-summary"><summary>Compact report size</summary><dl>
                <dt>Observation bodies (original / compact)</dt><dd>%d / %d bytes</dd>
                <dt>Inline PNG URLs</dt><dd>%d bytes</dd>
                <dt>Other original report content</dt><dd>%d bytes</dd>
                <dt>Shared bodies / owner references</dt><dd>%d / %d</dd>
                </dl></details>
                """.formatted(bodyBytes, compactBodyBytes, pngBytes, originalBytes - bodyBytes - pngBytes, sharedBodies, references);
        return START + summary + "<div id=\"atf-compact-store\" hidden>" + entries + "</div>"
                + "<script id=\"atf-compact-resolver\">" + RESOLVER + "</script>" + END;
    }

    private static String template(String id, String body) {
        return "<template id=\"" + TEMPLATE_PREFIX + id + "\"><pre>" + body + "</pre></template>";
    }

    private static long inlinePngBytes(Document document) {
        return document.select("a[href^='data:image/png;base64,'], img[src^='data:image/png;base64,']").stream()
                .mapToLong(node -> node.attr(node.hasAttr("src") ? "src" : "href").length()).sum();
    }

    private record Span(int start, int end, String value) { }

    private static Document trackedDocument(String html) {
        return Jsoup.parse(html, "", Parser.htmlParser().setTrackPosition(true));
    }

    private static Span contents(String source, Element tag) throws IOException {
        require(tag.sourceRange().isTracked() && tag.endSourceRange().isTracked(), "Unclosed compact report body");
        int start = tag.sourceRange().end().pos();
        int end = tag.endSourceRange().start().pos();
        require(start <= end, "Invalid compact report body boundaries");
        return new Span(start, end, source.substring(start, end));
    }

    private static String replace(String source, List<Span> edits) throws IOException {
        edits.sort(Comparator.comparingInt(Span::start));
        var result = new StringBuilder(source.length());
        int previous = 0;
        for (var edit : edits) {
            require(previous <= edit.start(), "Overlapping compact report edits");
            result.append(source, previous, edit.start()).append(edit.value());
            previous = edit.end();
        }
        return result.append(source, previous, source.length()).toString();
    }

    private static String sha256(String value) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException impossible) { throw new IllegalStateException(impossible); }
    }

    private static int bytes(String value) { return value.getBytes(StandardCharsets.UTF_8).length; }

    private static void require(boolean valid, String message) throws IOException {
        if (!valid) throw new IOException(message);
    }
}
