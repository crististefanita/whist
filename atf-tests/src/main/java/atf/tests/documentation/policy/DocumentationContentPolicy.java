package atf.tests.documentation.policy;

import atf.tests.distribution.ApkDownloadTarget;
import atf.tests.distribution.ReleaseDownloadSelection;
import atf.tests.distribution.ReleasePaths;
import atf.tests.testchange.TestChangeControls;
import atf.tests.documentation.DocumentationGovernanceSupport.Violation;
import atf.tests.documentation.DocumentationInventory;
import atf.governance.documentation.links.MarkdownAnchorIndex;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.JsonNode;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.regex.Pattern;

import static atf.tests.documentation.DocumentationGovernanceSupport.violation;

/** Content conventions that depend on the project's declared publication and stable documentation. */
public final class DocumentationContentPolicy {
    private static final String CONFIG = "config/atf-governance-policy.json";
    private static final Pattern HISTORICAL_VERIFICATION = Pattern.compile("ATF_Reporting_J[0-9]+_Verification\\.md");
    private static final Pattern PROJECT_IDENTIFIER = Pattern.compile("(?i)\\b(?:atf[_-]j[0-9]+|J[0-9]+)\\b");

    private static final Pattern REPORTING_CONTROL_LINK = Pattern.compile(
            "\\]\\((diagnostics/reporting-(j\\d+)/result\\.json)\\)");

    public record Context(String repository, ApkDownloadTarget advertised, String language) {
        public static Context load(Path root) throws IOException {
            ObjectMapper mapper = new ObjectMapper();
            var policy = mapper.readTree(root.resolve(CONFIG).toFile());
            String language = documentationLanguage(policy);
            String repository = policy.path("publicRepository").asText("");
            if (repository.isEmpty()) return new Context("", null, language);
            if (!repository.matches("https://github\\.com/[A-Za-z0-9_.-]+/[A-Za-z0-9_.-]+"))
                throw new IOException("DOC-CONTENT-CONFIG: repository must be a GitHub URL");
            var index = mapper.readTree(root.resolve("artifacts/index.json").toFile());
            String version = ReleasePaths.relative(index.path("candidateVersion").asText(index.path("currentVersion").asText()));
            Path manifest = index.path("candidateVersion").isTextual() ? root.resolve("artifacts/candidate.json")
                    : root.resolve("artifacts").resolve(version).resolve("release-validation.json");
            return new Context(repository, ReleaseDownloadSelection.select("advertised",
                    repository.substring("https://github.com/".length()), index, mapper.readTree(manifest.toFile())), language);
        }
    }

    public static String documentationLanguage(Path root) throws IOException {
        Path policy = root.resolve(CONFIG);
        return Files.exists(policy) ? documentationLanguage(new ObjectMapper().readTree(policy.toFile())) : "ro";
    }

    private static String documentationLanguage(JsonNode policy) throws IOException {
        if (policy == null || !policy.isObject()) throw new IOException("DOC-CONTENT-CONFIG: expected object policy");
        JsonNode language = policy.get("documentationLanguage");
        if (language == null) return "ro";
        if (!language.isTextual() || !List.of("en", "ro").contains(language.textValue()))
            throw new IOException("DOC-CONTENT-CONFIG: invalid documentation language");
        return language.textValue();
    }

    public static void validate(Path file, Path root, List<String> lines, Context context, List<Violation> violations) throws IOException {
        if (HISTORICAL_VERIFICATION.matcher(file.getFileName().toString()).matches())
            violations.add(violation("DOC-RELEASE-VERIFICATION-NAME", root, file, 1,
                    "file name captures an individual release verification",
                    "release chronology belongs in the external archive", "move the verification beside the release evidence"));
        String source = String.join("\n", lines);
        boolean english = context.language().equals("en");
        boolean ownerGuide = DocumentationInventory.isReadme(file) || DocumentationInventory.isLibraryGuide(root, file);
        boolean reportIndex = DocumentationInventory.isReleaseReportIndex(root, file);
        int foreignLine = DocumentationLanguageRules.firstForeignLine(source, context.language());
        if (foreignLine > 0 && !reportIndex) {
            String required = english ? "English" : "Romanian";
            violations.add(violation(ownerGuide ? "DOC-README-LANGUAGE" : "DOC-DOCUMENT-LANGUAGE", root, file, foreignLine,
                    "document contains prose outside " + required,
                    "all Markdown documents follow the configured branch language",
                    "translate the explanations and keep API names intact"));
        }
        String relative = root.relativize(file).toString().replace('\\', '/');
        String prose = historicalReleaseProse(relative, publicReleaseProse(deploymentProse(librarySourceProse(relative, source)), context.repository(), context.advertised()),
                context.repository());
        if (reportIndex) prose = reportingControlMetadata(file, prose);
        if (PROJECT_IDENTIFIER.matcher(prose).find())
            violations.add(violation("DOC-PROJECT-IDENTIFIER", root, file, 1, "prose contains an external project identifier",
                    "documentation refers to local contracts", "name the owning contract and link to its stable documentation"));
    }

    /** A linked, passed local Reporting receipt identifies a package version in a sealed report index. */
    private static String reportingControlMetadata(Path index, String source) throws IOException {
        var links = REPORTING_CONTROL_LINK.matcher(source);
        String prose = source;
        while (links.find()) {
            String version = links.group(2);
            Path receipt = index.getParent().resolve(links.group(1));
            if (!Files.isRegularFile(receipt)) continue;
            var proof = new ObjectMapper().readTree(receipt.toFile());
            String kind = "WHIST_REPORTING_" + version.toUpperCase(java.util.Locale.ROOT) + "_LIVE_INTEGRATION";
            if (proof.path("status").asText().equals("PASS") && proof.path("kind").asText().equals(kind)) {
                prose = prose.replaceAll("\\bReporting " + version + "\\b", "Reporting <package-version>")
                        .replace("](" + links.group(1) + ")", "](<reporting-control>)");
            }
        }
        return prose;
    }

    /** Stable publication URIs of the declared project are technical data. Link labels remain prose. */
    public static String publicReleaseProse(String source, String repository) {
        return publicReleaseProse(source, repository, null);
    }

    public static String publicReleaseProse(String source, String repository, atf.tests.distribution.ApkDownloadTarget published) {
        if (published != null && !repository.equals("https://github.com/" + published.repository()))
            throw new IllegalArgumentException("Published technical data must belong to the declared repository");
        if (repository.isEmpty()) return source;
        if (!repository.matches("https://github\\.com/[A-Za-z0-9_.-]+/[A-Za-z0-9_.-]+")
                || !java.net.URI.create(repository).normalize().toString().equals(repository))
            throw new IllegalArgumentException("Expected a canonical public GitHub repository URI");
        var path = java.net.URI.create(repository).getPath().substring(1).split("/");
        String pages = "https://" + path[0].toLowerCase(java.util.Locale.ROOT) + ".github.io/" + path[1] + "/";
        var links = java.util.regex.Pattern.compile("(?<!!)\\[([^\\]\\r\\n]*)\\]\\(([^)\\s]+)\\)").matcher(source);
        var result = new StringBuffer();
        while (links.find()) {
            String replacement = (links.group(2).equals(repository + "/releases/latest")
                    || links.group(2).equals(pages)
                    || published != null && (links.group(2).equals(published.releasePageUrl())
                            || links.group(2).equals(published.publicUrl())
                            || links.group(2).equals(published.publicUrl() + ".sha256")))
                    ? "[" + links.group(1) + "](<resursă-publică>)" : links.group();
            links.appendReplacement(result, java.util.regex.Matcher.quoteReplacement(replacement));
        }
        return links.appendTail(result).toString();
    }

    /** Historical release READMEs may link to their own tagged asset; visible labels remain governed prose. */
    public static String historicalReleaseProse(String relative, String source, String repository) {
        var archive = java.util.regex.Pattern.compile(
                "^artifacts/([0-9]+\\.[0-9]+(?:\\.[0-9]+)?)/README\\.md$").matcher(relative.replace('\\', '/'));
        if (!archive.matches() || repository.isEmpty()) return source;
        String version = archive.group(1);
        String page = repository + "/releases/tag/v" + version;
        String apk = repository + "/releases/download/v" + version + "/WhistLab-" + version + ".apk";
        String checksum = apk + ".sha256";
        var links = java.util.regex.Pattern.compile("(?<!!)\\[([^\\]\\r\\n]*)\\]\\(([^)\\s]+)\\)").matcher(source);
        var result = new StringBuffer();
        while (links.find()) {
            String replacement = links.group(2).equals(repository)
                    || links.group(2).equals(page) || links.group(2).equals(apk) || links.group(2).equals(checksum)
                    ? "[" + links.group(1) + "](<resursă-publică>)" : links.group();
            links.appendReplacement(result, java.util.regex.Matcher.quoteReplacement(replacement));
        }
        return links.appendTail(result).toString();
    }

    /** Only the identity of a well-formed change control is technical data, not editorial prose. */
    public static String deploymentProse(String source) {
        return TestChangeControls.editorialProse(source);
    }

    /** Only a marked, canonical library-source note is navigation rather than project prose. */
    public static String librarySourceProse(String relative, String source) {
        var guide = Pattern.compile("^lib/(README(?:\\.(?:Core|Reporting|Console|Mock|TestKit))?\\.md)$")
                .matcher(relative.replace('\\', '/'));
        if (!guide.matches()) return source;
        String marker = "<a id=\"shared-library-source\"></a>";
        var lines = new java.util.ArrayList<>(source.lines().toList());
        var visible = MarkdownAnchorIndex.withoutFences(lines);
        if (visible.stream().filter(marker::equals).count() != 1) return source;
        String file = guide.group(1);
        boolean catalog = file.equals("README.md");
        String name = catalog ? "Catalog" : file.substring(7, file.length() - 3).replace("TestKit", "Test Kit");
        String link = "[" + name + " · ATF J0](https://github.com/crististefanita/atf_j0/blob/HEAD/lib/" + file + ").";
        String english = "> **" + (catalog ? "Library sources" : "Library source") + ":** " + link;
        String romanian = "> **" + (catalog ? "Sursa bibliotecilor" : "Sursa bibliotecii") + ":** " + link;
        int index = visible.indexOf(marker) + 2;
        if (index < visible.size() && visible.get(index - 1).isBlank()
                && (visible.get(index).equals(english) || visible.get(index).equals(romanian))) {
            lines.set(index, "");
            return String.join("\n", lines);
        }
        return source;
    }


    public static boolean hasEnglishReadmeProse(String source) {
        return DocumentationLanguageRules.firstForeignLine(source, "ro") > 0;
    }

    public static boolean hasRomanianReadmeProse(String source) {
        return DocumentationLanguageRules.firstForeignLine(source, "en") > 0;
    }

    private DocumentationContentPolicy() { }
}
