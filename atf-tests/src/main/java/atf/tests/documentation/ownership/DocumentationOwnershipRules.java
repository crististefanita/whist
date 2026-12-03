package atf.tests.documentation.ownership;

import atf.tests.documentation.DocumentationGovernanceSupport;
import atf.tests.documentation.DocumentationGovernanceSupport.Violation;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/** Makes entry-to-mechanism navigation an executable project contract. */
public final class DocumentationOwnershipRules {
    public static final String CONFIG = "config/documentation-ownership.json";
    private static final atf.governance.documentation.profiled.DocumentationOwnerRegistry.Profile PROFILE =
            new atf.governance.documentation.profiled.DocumentationOwnerRegistry.Profile(Pattern.compile("[a-z][a-z0-9-]+"), ".md", true);
    public record Mechanism(String id, String entry, String owner) { }
    public record Context(List<Mechanism> mechanisms, List<Violation> diagnostics) {
        public Context {
            mechanisms = List.copyOf(mechanisms);
            diagnostics = List.copyOf(diagnostics);
        }
    }

    public static Context load(Path root) throws IOException {
        var json = new ObjectMapper().enable(JsonParser.Feature.STRICT_DUPLICATE_DETECTION);
        Path inspected = root.resolve("config/atf-governance-policy.json");
        var mechanisms = new ArrayList<Mechanism>();
        var diagnostics = new ArrayList<Violation>();
        try {
            var policy = json.readTree(inspected.toFile());
            if (policy == null || !policy.isObject()) throw new IllegalArgumentException("expected a policy object");
            if (!policy.has("documentationOwnership")) {
                if (!Files.exists(root.resolve(CONFIG), java.nio.file.LinkOption.NOFOLLOW_LINKS))
                    return new Context(List.of(), List.of());
                throw new IllegalArgumentException("existing ownership registry has no policy declaration");
            }
            if (!CONFIG.equals(policy.path("documentationOwnership").asText())) throw new IllegalArgumentException("non-canonical registry");
            inspected = root.resolve(CONFIG);
            var registry = json.readTree(inspected.toFile());
            if (registry == null || !registry.path("schemaVersion").isIntegralNumber()
                    || !registry.path("schemaVersion").canConvertToInt() || registry.path("schemaVersion").intValue() != 1
                    || !registry.path("mechanisms").isArray()
                    || registry.path("mechanisms").isEmpty()) throw new IllegalArgumentException("invalid or empty registry");
            for (var item : registry.path("mechanisms")) {
                if (!item.path("id").isTextual() || !item.path("entry").isTextual() || !item.path("owner").isTextual())
                    throw new IllegalArgumentException("mechanism id, entry and owner must be text");
                String id = item.path("id").asText(), entry = item.path("entry").asText(), owner = item.path("owner").asText();
                mechanisms.add(new Mechanism(id, entry, owner));
            }
            atf.governance.documentation.profiled.DocumentationOwnerRegistry.admit(root, shared(mechanisms), PROFILE);
        } catch (IOException | IllegalArgumentException invalid) {
            int line = invalid instanceof JsonProcessingException syntax && syntax.getLocation() != null
                    ? Math.max(1, syntax.getLocation().getLineNr()) : 1;
            diagnostics.add(DocumentationGovernanceSupport.violation("DOC-OWNER-CONFIG", root, inspected, line,
                    invalid.getMessage(), "each mechanism has one unique canonical owner and a readable entry guide",
                    "restore the registry, remove duplicate identities and keep regular Markdown paths inside the checkout"));
        }
        return new Context(diagnostics.isEmpty() ? mechanisms : List.of(), diagnostics);
    }

    public static void validate(Path root, Path file, List<String> lines, Context context, List<Violation> diagnostics) {
        var source = atf.governance.markdown.MarkdownSource.parse(String.join("\n", lines));
        atf.governance.documentation.profiled.DocumentationOwnerRegistry.routes(root, file, source, shared(context.mechanisms()))
                .forEach(check -> diagnostics.add(DocumentationGovernanceSupport.violation(check.code(), root, file, check.line(),
                        check.observed(), "entry and owner guides link directly to each other", check.hint())));
    }

    private static List<atf.governance.documentation.profiled.DocumentationOwnerRegistry.Mechanism> shared(List<Mechanism> mechanisms) {
        return mechanisms.stream().map(item -> new atf.governance.documentation.profiled.DocumentationOwnerRegistry.Mechanism(
                item.id(), item.entry(), item.owner())).toList();
    }

    private DocumentationOwnershipRules() { }
}
