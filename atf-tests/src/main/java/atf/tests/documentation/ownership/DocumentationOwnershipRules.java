package atf.tests.documentation.ownership;

import atf.tests.documentation.DocumentationGovernanceSupport;
import atf.tests.documentation.DocumentationGovernanceSupport.Violation;
import atf.tests.documentation.links.MarkdownAnchorIndex;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.regex.Pattern;

/** Makes entry-to-mechanism navigation an executable project contract. */
public final class DocumentationOwnershipRules {
    public static final String CONFIG = "config/documentation-ownership.json";
    private static final Pattern LINK = Pattern.compile("\\[[^]\\r\\n]+]\\(([^)#]+)\\)");
    public record Mechanism(String id, String entry, String owner) { }
    public record Context(List<Mechanism> mechanisms, List<Violation> diagnostics) {
        public Context {
            mechanisms = List.copyOf(mechanisms);
            diagnostics = List.copyOf(diagnostics);
        }
    }

    public static Context load(Path root) throws IOException {
        var json = new ObjectMapper();
        var policy = json.readTree(root.resolve("config/atf-governance-policy.json").toFile());
        if (!policy.has("documentationOwnership")) return new Context(List.of(), List.of());
        var mechanisms = new ArrayList<Mechanism>();
        var diagnostics = new ArrayList<Violation>();
        try {
            if (!CONFIG.equals(policy.path("documentationOwnership").asText())) throw new IllegalArgumentException("non-canonical registry");
            var registry = json.readTree(root.resolve(CONFIG).toFile());
            if (registry == null || registry.path("schemaVersion").asInt() != 1 || !registry.path("mechanisms").isArray()
                    || registry.path("mechanisms").isEmpty()) throw new IllegalArgumentException("invalid or empty registry");
            var ids = new HashSet<String>();
            var owners = new HashSet<String>();
            for (var item : registry.path("mechanisms")) {
                String id = item.path("id").asText(), entry = item.path("entry").asText(), owner = item.path("owner").asText();
                if (!id.matches("[a-z][a-z0-9-]+") || !ids.add(id) || !owners.add(owner) || entry.equals(owner))
                    throw new IllegalArgumentException("duplicate or ambiguous mechanism ownership");
                requireDocument(root, entry); requireDocument(root, owner);
                mechanisms.add(new Mechanism(id, entry, owner));
            }
        } catch (IOException | IllegalArgumentException invalid) {
            diagnostics.add(DocumentationGovernanceSupport.violation("DOC-OWNER-CONFIG", root, root.resolve(CONFIG), 1,
                    invalid.getMessage(), "each mechanism has one unique canonical owner and a readable entry guide",
                    "restore the registry, remove duplicate identities and keep regular Markdown paths inside the checkout"));
        }
        return new Context(diagnostics.isEmpty() ? mechanisms : List.of(), diagnostics);
    }

    public static void validate(Path root, Path file, List<String> lines, Context context, List<Violation> diagnostics) {
        String relative = root.relativize(file).toString().replace('\\', '/');
        for (var mechanism : context.mechanisms()) {
            String destination = relative.equals(mechanism.entry()) ? mechanism.owner()
                    : relative.equals(mechanism.owner()) ? mechanism.entry() : null;
            if (destination == null) continue;
            boolean linked = MarkdownAnchorIndex.withoutFences(lines).stream()
                    .map(line -> line.replaceAll("`+[^`]*`+", "code"))
                    .flatMap(line -> LINK.matcher(line).results())
                    .anyMatch(match -> file.getParent().resolve(match.group(1)).normalize().equals(root.resolve(destination)));
            if (!linked) diagnostics.add(DocumentationGovernanceSupport.violation("DOC-OWNER-ROUTE", root, file, 1,
                    mechanism.id() + " has no direct route to " + destination,
                    "entry and owner guides link directly to each other's overview",
                    "restore a project-relative Markdown link to the responsible document"));
        }
    }

    private static void requireDocument(Path root, String value) throws IOException {
        if (!value.endsWith(".md") || value.contains("\\") || value.contains(":") || value.startsWith("/")
                || java.util.Arrays.stream(value.split("/", -1)).anyMatch(part -> part.isEmpty() || part.equals(".") || part.equals("..")))
            throw new IllegalArgumentException("non-canonical document path: " + value);
        Path file = root.resolve(value);
        if (!Files.isRegularFile(file) || !file.toRealPath().equals(file)) throw new IllegalArgumentException("missing or aliased document: " + value);
    }

    private DocumentationOwnershipRules() { }
}
