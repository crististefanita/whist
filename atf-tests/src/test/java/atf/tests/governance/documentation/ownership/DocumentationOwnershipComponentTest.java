package atf.tests.governance.documentation.ownership;

import atf.android.evidence.component.ComponentInputs;
import atf.testkit.AtfComponentTest;
import atf.tests.documentation.DocumentationGovernance;
import atf.tests.documentation.cli.DocumentationGovernanceCli;
import atf.tests.documentation.ownership.DocumentationOwnershipRules;
import atf.tests.governance.support.GovernanceProject;
import atf.tests.reporting.GameReportAudit;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static atf.testkit.assertions.AuditedAssertions.*;

@AtfComponentTest
@ExtendWith(GameReportAudit.class)
class DocumentationOwnershipComponentTest {
    private static final String ENTRY = "docs/Index.md", OWNER = "docs/Mechanism.md";
    private static final String REGISTRY = """
            {"schemaVersion":1,"mechanisms":[{"id":"mechanism","entry":"docs/Index.md","owner":"docs/Mechanism.md"}]}
            """;
    @TempDir Path temporary;

    @Test void projectMechanismsHaveOneOwnerAndDirectReturnRoutes(ComponentInputs inputs) throws Exception {
        Path root = GovernanceProject.locateProjectRoot();
        inputs.add("Given: project ownership registry", DocumentationOwnershipRules.CONFIG);
        var context = DocumentationOwnershipRules.load(root);
        assertEquals(List.of(), context.diagnostics());
        assertEquals(List.of("release-evidence", "qualification-execution", "collection-execution", "browser-presentation"),
                context.mechanisms().stream().map(DocumentationOwnershipRules.Mechanism::id).toList());
        assertEquals(List.of(), DocumentationGovernance.scanProject(root, DocumentationGovernance.Rule.OWNERSHIP).violations());
    }

    @Test void aMissingEntryRouteHasIdenticalSelectedAndFullCliDiagnostics(ComponentInputs inputs) throws Exception {
        prepare();
        Files.writeString(temporary.resolve(ENTRY), "# Index\n\n## Overview\n\nThe route is missing.\n");
        inputs.add("Given: isolated entry guide without its owner link", Files.readString(temporary.resolve(ENTRY)));
        var expected = DocumentationGovernance.scanFile(temporary, ENTRY, DocumentationGovernance.Rule.OWNERSHIP).violations();
        var selected = cli(ENTRY);
        var full = cli(null);
        inputs.add("Observed: selected CLI", selected.toPrettyString());
        assertEquals("DOC-OWNER-ROUTE", expected.getFirst().code());
        assertEquals(1, expected.getFirst().line());
        var chosen = selected.path("diagnostics");
        assertEquals(1, chosen.size());
        assertEquals(chosen, full.path("diagnostics"));
        assertEquals(ENTRY, chosen.get(0).path("file").asText());
        assertEquals(expected.getFirst().code(), chosen.get(0).path("code").asText());
        Files.writeString(temporary.resolve(ENTRY), "# Index\n\n## Overview\n\n[Owner](Mechanism.md)\n");
        assertEquals("PASS", cli(ENTRY).path("status").asText());
    }

    @ParameterizedTest
    @ValueSource(strings = {"```markdown\n[Owner](Mechanism.md)\n```", "`[Owner](Mechanism.md)`", "[Wrong](Missing.md)"})
    void examplesAndWrongDestinationsCannotSatisfyOwnership(String content, ComponentInputs inputs) throws Exception {
        prepare(); inputs.add("Given: non-authoritative navigation", content);
        Files.writeString(temporary.resolve(ENTRY), "# Index\n\n## Overview\n\n" + content + "\n");
        assertEquals("DOC-OWNER-ROUTE", DocumentationGovernance.scanFile(temporary, ENTRY,
                DocumentationGovernance.Rule.OWNERSHIP).violations().getFirst().code());
    }

    @ParameterizedTest
    @ValueSource(strings = {"missing", "null", "schema", "duplicate", "shared-owner", "escape", "self", "owner"})
    void invalidRegistriesAreRejectedBeforeTheirClaimsAreUsed(String mutation, ComponentInputs inputs) throws Exception {
        prepare(); Path registry = temporary.resolve(DocumentationOwnershipRules.CONFIG);
        var json = new ObjectMapper(); var value = json.readTree(REGISTRY);
        switch (mutation) {
            case "missing" -> Files.delete(registry);
            case "null" -> Files.writeString(registry, "null");
            case "schema" -> Files.writeString(registry, REGISTRY.replace("\"schemaVersion\":1", "\"schemaVersion\":9"));
            case "duplicate" -> { ((com.fasterxml.jackson.databind.node.ArrayNode)value.path("mechanisms")).add(value.path("mechanisms").get(0).deepCopy()); Files.writeString(registry, value.toString()); }
            case "shared-owner" -> {
                var second = value.path("mechanisms").get(0).deepCopy();
                ((com.fasterxml.jackson.databind.node.ObjectNode)second).put("id", "another-mechanism");
                ((com.fasterxml.jackson.databind.node.ArrayNode)value.path("mechanisms")).add(second);
                Files.writeString(registry, value.toString());
            }
            case "escape" -> Files.writeString(registry, REGISTRY.replace(OWNER, "../outside.md"));
            case "self" -> Files.writeString(registry, REGISTRY.replace(OWNER, ENTRY));
            case "owner" -> Files.delete(temporary.resolve(OWNER));
            default -> throw new IllegalArgumentException(mutation);
        }
        inputs.add("Given: invalid registry control", mutation);
        var context = DocumentationOwnershipRules.load(temporary);
        assertEquals("DOC-OWNER-CONFIG", context.diagnostics().getFirst().code());
        assertEquals(List.of(), context.mechanisms(), "A rejected registry cannot expose a partially admitted plan");
    }

    @Test void theOwnerMustLinkBackToTheEntryGuide(ComponentInputs inputs) throws Exception {
        prepare(); inputs.add("Given: owner without the return route", OWNER);
        Files.writeString(temporary.resolve(OWNER), "# Mechanism\n\n## Overview\n\nA bounded contract.\n");
        assertEquals(OWNER, DocumentationGovernance.scanProject(temporary, DocumentationGovernance.Rule.OWNERSHIP)
                .violations().getFirst().file().toString().replace('\\', '/'));
    }

    private void prepare() throws Exception {
        Files.createDirectories(temporary.resolve("config")); Files.createDirectories(temporary.resolve("docs"));
        Files.writeString(temporary.resolve("pom.xml"), "<project/>");
        Files.writeString(temporary.resolve("README.md"), "# Project\n\n## Overview\n\nA local contract.\n");
        Files.writeString(temporary.resolve("config/atf-governance-policy.json"),
                "{\"documentationLanguage\":\"en\",\"documentationOwnership\":\"config/documentation-ownership.json\"}");
        Files.writeString(temporary.resolve(DocumentationOwnershipRules.CONFIG), REGISTRY);
        Files.writeString(temporary.resolve(ENTRY), "# Index\n\n## Overview\n\n[Owner](Mechanism.md)\n");
        Files.writeString(temporary.resolve(OWNER), "# Mechanism\n\n## Overview\n\n[Entry](Index.md)\n");
    }

    @Test void anExistingRegistryCannotBeSilentlyDisabledByRemovingItsDeclaration(ComponentInputs inputs) throws Exception {
        prepare();
        Files.writeString(temporary.resolve("config/atf-governance-policy.json"), "{\"documentationLanguage\":\"en\"}");
        inputs.add("Given: a registry remains after its declaration is removed", DocumentationOwnershipRules.CONFIG);
        var context = DocumentationOwnershipRules.load(temporary);
        assertEquals(1, context.diagnostics().size());
        assertEquals("DOC-OWNER-CONFIG", context.diagnostics().getFirst().code());
        assertEquals(List.of(), context.mechanisms());
        assertEquals("BLOCKED", cli(ENTRY).path("status").asText());
    }

    @ParameterizedTest
    @ValueSource(strings = {"policy", "registry"})
    void duplicateKeysCannotReplaceARejectedIdentity(String source, ComponentInputs inputs) throws Exception {
        prepare();
        Path file = temporary.resolve(source.equals("policy") ? "config/atf-governance-policy.json" : DocumentationOwnershipRules.CONFIG);
        String invalid = source.equals("policy")
                ? "{\n\"documentationLanguage\":\"en\",\n\"documentationOwnership\":\"other.json\",\n\"documentationOwnership\":\"config/documentation-ownership.json\"\n}"
                : REGISTRY.replace("\"schemaVersion\":1", "\"schemaVersion\":9,\"schemaVersion\":1");
        Files.writeString(file, invalid);
        inputs.add("Given: duplicate JSON keys", invalid);
        var context = DocumentationOwnershipRules.load(temporary);
        assertEquals(1, context.diagnostics().size());
        assertEquals("DOC-OWNER-CONFIG", context.diagnostics().getFirst().code());
        assertEquals(temporary.relativize(file), context.diagnostics().getFirst().file());
        assertEquals(source.equals("policy") ? 4 : 1, context.diagnostics().getFirst().line());
        assertEquals(List.of(), context.mechanisms());
        assertEquals(invalid, Files.readString(file));
    }

    @ParameterizedTest
    @ValueSource(strings = {"1.5", "\"1\"", "true"})
    void schemaVersionMustBeAnIntegerRatherThanACoercibleValue(String value, ComponentInputs inputs) throws Exception {
        prepare(); inputs.add("Given: non-integer schemaVersion", value);
        Files.writeString(temporary.resolve(DocumentationOwnershipRules.CONFIG), REGISTRY.replace("\"schemaVersion\":1", "\"schemaVersion\":" + value));
        assertEquals("DOC-OWNER-CONFIG", DocumentationOwnershipRules.load(temporary).diagnostics().getFirst().code());
    }

    @ParameterizedTest
    @ValueSource(strings = {"true", "null"})
    void aMechanismIdentityMustBeText(String value, ComponentInputs inputs) throws Exception {
        prepare(); inputs.add("Given: non-text mechanism identity", value);
        Files.writeString(temporary.resolve(DocumentationOwnershipRules.CONFIG), REGISTRY.replace("\"id\":\"mechanism\"", "\"id\":" + value));
        assertEquals("DOC-OWNER-CONFIG", DocumentationOwnershipRules.load(temporary).diagnostics().getFirst().code());
    }

    @Test void externalReferencesBeforeTheOwnerRouteAreValidMarkdown(ComponentInputs inputs) throws Exception {
        prepare();
        String text = "# Index\n\n## Overview\n\n[Reference](https://example.com/reference)\n\n[Owner](Mechanism.md)\n";
        Files.writeString(temporary.resolve(ENTRY), text);
        inputs.add("Given: an external reference precedes the local route", text);
        assertEquals(List.of(), DocumentationGovernance.scanFile(temporary, ENTRY, DocumentationGovernance.Rule.OWNERSHIP).violations());
        assertEquals("PASS", cli(ENTRY).path("status").asText());
    }

    @Test void anExternalReferenceAloneDoesNotSatisfyOwnershipOrCrashTheCli(ComponentInputs inputs) throws Exception {
        prepare();
        Files.writeString(temporary.resolve(ENTRY), "# Index\n\n## Overview\n\n[Reference](https://example.com/reference)\n");
        inputs.add("Given: only an external reference", "https://example.com/reference");
        assertEquals("DOC-OWNER-ROUTE", DocumentationGovernance.scanFile(temporary, ENTRY,
                DocumentationGovernance.Rule.OWNERSHIP).violations().getFirst().code());
        assertEquals("BLOCKED", cli(ENTRY).path("status").asText());
    }

    @ParameterizedTest
    @ValueSource(strings = {"encoded", "anchor"})
    void localNavigationUsesTheSameUriRulesAsTheLinkValidator(String kind, ComponentInputs inputs) throws Exception {
        prepare();
        String link;
        if (kind.equals("encoded")) {
            Files.move(temporary.resolve(OWNER), temporary.resolve("docs/Mechanism guide.md"));
            Files.writeString(temporary.resolve(DocumentationOwnershipRules.CONFIG), REGISTRY.replace(OWNER, "docs/Mechanism guide.md"));
            link = "Mechanism%20guide.md";
        } else link = "Mechanism.md#overview";
        Files.writeString(temporary.resolve(ENTRY), "# Index\n\n## Overview\n\n[Owner](" + link + ")\n");
        inputs.add("Given: a valid local URI", link);
        assertEquals(List.of(), DocumentationGovernance.scanFile(temporary, ENTRY, DocumentationGovernance.Rule.OWNERSHIP).violations());
        assertEquals("PASS", cli(ENTRY).path("status").asText());
    }

    private com.fasterxml.jackson.databind.JsonNode cli(String file) throws Exception {
        var output = new ByteArrayOutputStream(); var errors = new ByteArrayOutputStream();
        var args = new java.util.ArrayList<>(List.of("--root", temporary.toString(), "--json"));
        if (file != null) args.addAll(List.of("--file", file));
        int code = DocumentationGovernanceCli.run(args.toArray(String[]::new), new PrintStream(output, true, StandardCharsets.UTF_8),
                new PrintStream(errors, true, StandardCharsets.UTF_8));
        assertTrue(code == 0 || code == 2, errors.toString(StandardCharsets.UTF_8));
        return new ObjectMapper().readTree(output.toByteArray());
    }
}
